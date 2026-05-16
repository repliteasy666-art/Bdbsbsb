package com.skinai.app.domain.model

/**
 * The full output of one analysis run.
 *
 * @param skinType primary classification
 * @param concernScores 0..100 severity per concern
 * @param regionScores 0..100 severity per face region (for heatmap overlay)
 * @param topConcerns concerns sorted by priority (severity × clinical weight)
 * @param lightingQuality 0..1 lighting confidence at scan time (0 = bad)
 * @param confidence 0..1 overall analysis confidence
 * @param createdAt epoch millis
 */
data class SkinProfile(
    val id: Long = 0,
    val skinType: SkinType,
    val concernScores: Map<SkinConcern, Int>,
    val regionScores: Map<FaceRegion, Int>,
    val topConcerns: List<SkinConcern>,
    val lightingQuality: Float,
    val confidence: Float,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun severityFor(concern: SkinConcern): Int = concernScores[concern] ?: 0

    fun severityBucket(score: Int): SeverityBucket = when {
        score >= 70 -> SeverityBucket.HIGH
        score >= 35 -> SeverityBucket.MEDIUM
        else -> SeverityBucket.LOW
    }
}

enum class SeverityBucket { LOW, MEDIUM, HIGH }
