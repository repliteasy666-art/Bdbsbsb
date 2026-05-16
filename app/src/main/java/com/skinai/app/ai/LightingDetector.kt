package com.skinai.app.ai

import android.graphics.Bitmap
import androidx.core.graphics.get
import kotlin.math.abs

/**
 * Lightweight on-device lighting QA. Computes mean luminance, standard
 * deviation (contrast / glare), and left/right balance to flag uneven light.
 *
 * All computation runs on a downscaled bitmap so this is safe to call
 * from the camera analysis thread without dropping frames.
 */
object LightingDetector {

    data class Report(
        val luminance: Float,         // 0..255
        val contrast: Float,          // stddev
        val sideImbalance: Float,     // 0 (balanced) .. 1 (extreme)
        val quality: Quality,
        val message: String,
        /** 0..1 score used downstream by SkinAnalyzer to discount confidence. */
        val confidence: Float
    )

    enum class Quality { LOW, HIGH, UNEVEN, GOOD }

    fun analyze(bitmap: Bitmap, sample: Int = 24): Report {
        val w = bitmap.width
        val h = bitmap.height
        if (w == 0 || h == 0) return badReport("No image")

        val stepX = (w / sample).coerceAtLeast(1)
        val stepY = (h / sample).coerceAtLeast(1)

        var sum = 0.0
        var sumSq = 0.0
        var leftSum = 0.0
        var rightSum = 0.0
        var leftCount = 0
        var rightCount = 0
        var n = 0

        var y = 0
        while (y < h) {
            var x = 0
            while (x < w) {
                val c = bitmap[x, y]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                val lum = 0.2126 * r + 0.7152 * g + 0.0722 * b
                sum += lum
                sumSq += lum * lum
                if (x < w / 2) { leftSum += lum; leftCount++ } else { rightSum += lum; rightCount++ }
                n++
                x += stepX
            }
            y += stepY
        }

        if (n == 0) return badReport("Empty sample")

        val mean = sum / n
        val variance = (sumSq / n) - (mean * mean)
        val stddev = if (variance > 0) Math.sqrt(variance) else 0.0
        val leftMean = if (leftCount > 0) leftSum / leftCount else mean
        val rightMean = if (rightCount > 0) rightSum / rightCount else mean
        val imbalance = (abs(leftMean - rightMean) / 255.0).toFloat().coerceIn(0f, 1f)

        return when {
            mean < 60 -> Report(
                mean.toFloat(), stddev.toFloat(), imbalance,
                Quality.LOW, "Move to brighter, even light", confidence = 0.35f
            )
            mean > 215 -> Report(
                mean.toFloat(), stddev.toFloat(), imbalance,
                Quality.HIGH, "Reduce direct light / glare", confidence = 0.45f
            )
            imbalance > 0.18f -> Report(
                mean.toFloat(), stddev.toFloat(), imbalance,
                Quality.UNEVEN, "Lighting is uneven on face", confidence = 0.55f
            )
            else -> Report(
                mean.toFloat(), stddev.toFloat(), imbalance,
                Quality.GOOD, "Lighting looks good",
                confidence = (0.85f + (1f - imbalance) * 0.15f).coerceAtMost(1f)
            )
        }
    }

    private fun badReport(msg: String) = Report(0f, 0f, 0f, Quality.LOW, msg, 0f)
}
