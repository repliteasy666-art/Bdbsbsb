package com.skinai.app.ai

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.get
import com.skinai.app.domain.model.FaceRegion
import com.skinai.app.domain.model.SkinConcern
import com.skinai.app.domain.model.SkinProfile
import com.skinai.app.domain.model.SkinType
import kotlin.math.abs
import kotlin.math.min

/**
 * Default on-device analyzer. Designed to run in <150ms on a 240×240 face crop.
 *
 * Strategy:
 *  1. Sample face regions (forehead, cheeks, nose, chin, jawline, under-eye, temples).
 *  2. Per region compute: meanR, meanG, meanB, saturation variance, edge density (proxy
 *     for texture/pores), redness ratio (R - G), highlight density (very bright px proxy
 *     for oil/shine).
 *  3. Map region statistics to concern scores using clamped linear mappings.
 *  4. Blend with questionnaire flags (each adds a deterministic boost).
 *  5. Discount confidence by lighting quality.
 *
 * This is *not* a medical model — it produces plausible directional scores so the rest
 * of the app (routine builder, heatmap, progress) is fully functional. A real ML model
 * can replace this class without changing any caller.
 */
class HeuristicSkinAnalyzer : SkinAnalyzer {

    override suspend fun analyze(
        faceBitmap: Bitmap?,
        questionnaire: Questionnaire?,
        lighting: LightingDetector.Report?
    ): SkinProfile {
        val regionStats: Map<FaceRegion, RegionStats> = if (faceBitmap != null) {
            sampleRegions(faceBitmap)
        } else {
            FaceRegion.entries.associateWith { RegionStats.NEUTRAL }
        }

        val concernScores = mutableMapOf<SkinConcern, Int>()
        val regionScores = mutableMapOf<FaceRegion, Int>()

        // ----- Texture & pores (driven by edge density + highlights on T-zone) -----
        val tZoneEdge = avg(
            regionStats[FaceRegion.FOREHEAD]?.edge,
            regionStats[FaceRegion.NOSE]?.edge
        )
        val tZoneShine = avg(
            regionStats[FaceRegion.FOREHEAD]?.shine,
            regionStats[FaceRegion.NOSE]?.shine
        )
        concernScores[SkinConcern.ENLARGED_PORES] = score(tZoneEdge * 1.4f + tZoneShine * 0.6f)
        concernScores[SkinConcern.VISIBLE_PORES] = score(tZoneEdge * 1.1f)
        concernScores[SkinConcern.CLOGGED_PORES] = score(tZoneEdge * 1.0f + tZoneShine * 0.4f)
        concernScores[SkinConcern.SEBACEOUS_FILAMENTS] = score(regionStats[FaceRegion.NOSE]?.edge ?: 0f)
        concernScores[SkinConcern.UNEVEN_TEXTURE] = score(globalEdge(regionStats))
        concernScores[SkinConcern.BUMPY_SKIN] = score(globalEdge(regionStats) * 0.85f)
        concernScores[SkinConcern.OPEN_COMEDONES] = score(regionStats[FaceRegion.NOSE]?.edge ?: 0f)
        concernScores[SkinConcern.BLACKHEADS] = score((regionStats[FaceRegion.NOSE]?.edge ?: 0f) * 1.1f)
        concernScores[SkinConcern.WHITEHEADS] = score(tZoneEdge * 0.9f)

        // ----- Acne mapping per region (edge density + redness as inflammation proxy) -----
        concernScores[SkinConcern.FOREHEAD_ACNE] = regionAcneScore(regionStats[FaceRegion.FOREHEAD])
        concernScores[SkinConcern.CHEEK_ACNE] = max(
            regionAcneScore(regionStats[FaceRegion.LEFT_CHEEK]),
            regionAcneScore(regionStats[FaceRegion.RIGHT_CHEEK])
        )
        concernScores[SkinConcern.CHIN_ACNE] = regionAcneScore(regionStats[FaceRegion.CHIN])
        concernScores[SkinConcern.JAWLINE_ACNE] = regionAcneScore(regionStats[FaceRegion.JAWLINE])
        concernScores[SkinConcern.NOSE_ACNE] = regionAcneScore(regionStats[FaceRegion.NOSE])
        concernScores[SkinConcern.CYSTIC_ACNE] = score(globalRed(regionStats) * 0.8f)
        concernScores[SkinConcern.STRESS_ACNE] = 0
        concernScores[SkinConcern.SWEAT_ACNE] = 0
        concernScores[SkinConcern.RECURRENT_BREAKOUTS] = 0
        concernScores[SkinConcern.UNDER_SKIN_BUMPS] = score(globalEdge(regionStats) * 0.6f)

        // ----- Pigmentation & tone -----
        val toneVariance = toneVariance(regionStats)
        concernScores[SkinConcern.POST_ACNE_PIE] = score(globalRed(regionStats) * 0.7f)
        concernScores[SkinConcern.POST_ACNE_PIH] = score(toneVariance * 0.7f)
        concernScores[SkinConcern.DARK_SPOTS] = score(toneVariance)
        concernScores[SkinConcern.UNEVEN_TONE] = score(toneVariance * 1.1f)
        concernScores[SkinConcern.REDNESS] = score(globalRed(regionStats))
        concernScores[SkinConcern.MELASMA] = score(toneVariance * 0.5f)
        concernScores[SkinConcern.SUN_DAMAGE] = 0

        // ----- Barrier & sensitivity (driven mostly by questionnaire) -----
        concernScores[SkinConcern.IRRITATED_REACTIVE] = 0
        concernScores[SkinConcern.BURNING_STINGING] = 0
        concernScores[SkinConcern.OVER_EXFOLIATION] = 0
        concernScores[SkinConcern.DEHYDRATION_LINES] = 0
        concernScores[SkinConcern.FLAKY_PEELING] = 0
        concernScores[SkinConcern.BARRIER_DAMAGE] = 0

        // ----- Aging (questionnaire-driven baseline; image edges add a touch) -----
        concernScores[SkinConcern.FINE_LINES] = 0
        concernScores[SkinConcern.LOSS_OF_FIRMNESS] = 0
        concernScores[SkinConcern.SAGGING] = 0
        concernScores[SkinConcern.UNDER_EYE_BAGS] = score(regionStats[FaceRegion.UNDER_EYE]?.edge ?: 0f)
        concernScores[SkinConcern.CREPEY_SKIN] = 0

        // ----- Apply questionnaire boosts -----
        questionnaire?.let { applyQuestionnaire(concernScores, it) }

        // ----- Region heatmap scores (max acne-like signal per region) -----
        for (region in FaceRegion.entries) {
            val rs = regionStats[region] ?: continue
            regionScores[region] = score(rs.edge * 0.8f + rs.red * 0.6f + rs.shine * 0.3f)
        }

        // ----- Skin type classification -----
        val skinType = classifySkinType(regionStats, questionnaire)

        // ----- Top concerns (severity × clinical priority weight) -----
        val topConcerns = concernScores.entries
            .sortedByDescending { (concern, value) -> value * priorityWeight(concern) }
            .take(6)
            .map { it.key }

        val confidence = (lighting?.confidence ?: 0.7f).coerceIn(0.2f, 1f)

        return SkinProfile(
            skinType = skinType,
            concernScores = concernScores,
            regionScores = regionScores,
            topConcerns = topConcerns,
            lightingQuality = lighting?.confidence ?: 0.7f,
            confidence = confidence
        )
    }

    // ---------- Region sampling ----------

    private data class RegionStats(
        val red: Float,    // 0..1 redness proxy
        val shine: Float,  // 0..1 highlight density
        val edge: Float,   // 0..1 edge density (texture)
        val tone: Float    // mean luminance 0..1
    ) {
        companion object { val NEUTRAL = RegionStats(0.2f, 0.2f, 0.2f, 0.5f) }
    }

    private val regionBoxes: Map<FaceRegion, FloatArray> = mapOf(
        // boxes as (left, top, right, bottom) in normalized 0..1 face space
        FaceRegion.FOREHEAD to floatArrayOf(0.20f, 0.05f, 0.80f, 0.25f),
        FaceRegion.TEMPLES to floatArrayOf(0.05f, 0.15f, 0.20f, 0.35f),
        FaceRegion.LEFT_CHEEK to floatArrayOf(0.12f, 0.45f, 0.42f, 0.70f),
        FaceRegion.RIGHT_CHEEK to floatArrayOf(0.58f, 0.45f, 0.88f, 0.70f),
        FaceRegion.NOSE to floatArrayOf(0.42f, 0.30f, 0.58f, 0.65f),
        FaceRegion.UNDER_EYE to floatArrayOf(0.20f, 0.32f, 0.80f, 0.42f),
        FaceRegion.CHIN to floatArrayOf(0.35f, 0.78f, 0.65f, 0.95f),
        FaceRegion.JAWLINE to floatArrayOf(0.10f, 0.70f, 0.90f, 0.88f)
    )

    private fun sampleRegions(bmp: Bitmap): Map<FaceRegion, RegionStats> {
        val w = bmp.width; val h = bmp.height
        return regionBoxes.mapValues { (_, box) ->
            val x0 = (box[0] * w).toInt().coerceIn(0, w - 1)
            val y0 = (box[1] * h).toInt().coerceIn(0, h - 1)
            val x1 = (box[2] * w).toInt().coerceIn(x0 + 1, w)
            val y1 = (box[3] * h).toInt().coerceIn(y0 + 1, h)
            sampleBox(bmp, x0, y0, x1, y1)
        }
    }

    private fun sampleBox(bmp: Bitmap, x0: Int, y0: Int, x1: Int, y1: Int): RegionStats {
        val stepX = ((x1 - x0) / 12).coerceAtLeast(1)
        val stepY = ((y1 - y0) / 12).coerceAtLeast(1)
        var n = 0
        var sumLum = 0.0
        var sumRed = 0.0
        var shineCount = 0
        var edge = 0.0
        var prevLum = -1.0
        var y = y0
        while (y < y1) {
            var x = x0
            while (x < x1) {
                val c = bmp[x, y]
                val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
                val lum = (0.2126 * r + 0.7152 * g + 0.0722 * b)
                sumLum += lum
                sumRed += (r - (g + b) / 2.0).coerceAtLeast(0.0)
                if (lum > 220) shineCount++
                if (prevLum >= 0) edge += abs(lum - prevLum)
                prevLum = lum
                n++
                x += stepX
            }
            prevLum = -1.0
            y += stepY
        }
        if (n == 0) return RegionStats.NEUTRAL
        val meanLum = sumLum / n
        val redProxy = (sumRed / n / 80.0).coerceIn(0.0, 1.0)
        val shine = (shineCount.toDouble() / n).coerceIn(0.0, 1.0)
        val edgeNorm = (edge / n / 30.0).coerceIn(0.0, 1.0)
        return RegionStats(
            red = redProxy.toFloat(),
            shine = shine.toFloat(),
            edge = edgeNorm.toFloat(),
            tone = (meanLum / 255.0).toFloat()
        )
    }

    // ---------- Helpers ----------

    private fun avg(a: Float?, b: Float?): Float = ((a ?: 0f) + (b ?: 0f)) / 2f
    private fun max(a: Int, b: Int) = if (a > b) a else b
    private fun score(x: Float) = (x * 100f).toInt().coerceIn(0, 100)

    private fun globalEdge(stats: Map<FaceRegion, RegionStats>): Float =
        stats.values.map { it.edge }.average().toFloat()

    private fun globalRed(stats: Map<FaceRegion, RegionStats>): Float =
        stats.values.map { it.red }.average().toFloat()

    private fun toneVariance(stats: Map<FaceRegion, RegionStats>): Float {
        val tones = stats.values.map { it.tone }
        if (tones.isEmpty()) return 0f
        val m = tones.average()
        val v = tones.map { (it - m) * (it - m) }.average()
        return min(1.0, Math.sqrt(v) * 4.0).toFloat()
    }

    private fun regionAcneScore(s: RegionStats?): Int {
        if (s == null) return 0
        return score(s.red * 0.6f + s.edge * 0.6f)
    }

    private fun classifySkinType(
        stats: Map<FaceRegion, RegionStats>,
        q: Questionnaire?
    ): SkinType {
        val tShine = avg(stats[FaceRegion.FOREHEAD]?.shine, stats[FaceRegion.NOSE]?.shine)
        val cheekShine = avg(stats[FaceRegion.LEFT_CHEEK]?.shine, stats[FaceRegion.RIGHT_CHEEK]?.shine)
        val redness = globalRed(stats)
        val edge = globalEdge(stats)

        if (q?.stingsWithActives == true || q?.rednessFlushing == true || redness > 0.55f)
            return SkinType.SENSITIVE
        if (q?.tightAfterCleansing == true && q.flakyPatches) return SkinType.DRY
        if (q?.tightAfterCleansing == true) return SkinType.DEHYDRATED
        if (tShine > 0.45f && cheekShine < 0.25f) return SkinType.COMBINATION
        if (tShine > 0.45f && cheekShine > 0.40f) return SkinType.OILY
        if (edge > 0.55f && tShine < 0.20f) return SkinType.DRY
        return SkinType.NORMAL
    }

    private fun priorityWeight(c: SkinConcern): Float = when (c) {
        SkinConcern.BARRIER_DAMAGE, SkinConcern.IRRITATED_REACTIVE,
        SkinConcern.BURNING_STINGING -> 1.6f
        SkinConcern.CYSTIC_ACNE, SkinConcern.RECURRENT_BREAKOUTS -> 1.4f
        SkinConcern.MELASMA, SkinConcern.DARK_SPOTS, SkinConcern.SUN_DAMAGE -> 1.2f
        SkinConcern.FINE_LINES, SkinConcern.SAGGING, SkinConcern.LOSS_OF_FIRMNESS -> 1.1f
        else -> 1.0f
    }

    private fun applyQuestionnaire(scores: MutableMap<SkinConcern, Int>, q: Questionnaire) {
        fun bump(c: SkinConcern, by: Int) {
            scores[c] = ((scores[c] ?: 0) + by).coerceAtMost(100)
        }
        if (q.oilyTZone) { bump(SkinConcern.ENLARGED_PORES, 25); bump(SkinConcern.VISIBLE_PORES, 20) }
        if (q.tightAfterCleansing) bump(SkinConcern.DEHYDRATION_LINES, 30)
        if (q.flakyPatches) { bump(SkinConcern.FLAKY_PEELING, 35); bump(SkinConcern.BARRIER_DAMAGE, 20) }
        if (q.stingsWithActives) { bump(SkinConcern.IRRITATED_REACTIVE, 40); bump(SkinConcern.BURNING_STINGING, 35) }
        if (q.recentlyOverExfoliated) { bump(SkinConcern.OVER_EXFOLIATION, 50); bump(SkinConcern.BARRIER_DAMAGE, 35) }
        if (q.frequentBreakouts) { bump(SkinConcern.RECURRENT_BREAKOUTS, 40); bump(SkinConcern.CHEEK_ACNE, 15) }
        if (q.hormonalChinJaw) { bump(SkinConcern.CHIN_ACNE, 35); bump(SkinConcern.JAWLINE_ACNE, 30) }
        if (q.maskAcne) bump(SkinConcern.SWEAT_ACNE, 35)
        if (q.sunExposureHigh) { bump(SkinConcern.SUN_DAMAGE, 35); bump(SkinConcern.DARK_SPOTS, 20) }
        if (q.visibleDarkSpots) { bump(SkinConcern.DARK_SPOTS, 30); bump(SkinConcern.POST_ACNE_PIH, 20) }
        if (q.rednessFlushing) bump(SkinConcern.REDNESS, 35)
        if (q.finelinesAround30Plus) { bump(SkinConcern.FINE_LINES, 30); bump(SkinConcern.LOSS_OF_FIRMNESS, 15) }
        when (q.ageBracket) {
            Questionnaire.AgeBracket.A_35_44 -> { bump(SkinConcern.FINE_LINES, 15); bump(SkinConcern.LOSS_OF_FIRMNESS, 10) }
            Questionnaire.AgeBracket.A_45_PLUS -> {
                bump(SkinConcern.FINE_LINES, 30); bump(SkinConcern.SAGGING, 25); bump(SkinConcern.CREPEY_SKIN, 20)
            }
            else -> Unit
        }
    }
}
