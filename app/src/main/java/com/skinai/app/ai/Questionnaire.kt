package com.skinai.app.ai

/**
 * Manual self-report fallback used when image scan is unavailable
 * or to augment image-based scoring.
 */
data class Questionnaire(
    val oilyTZone: Boolean = false,
    val tightAfterCleansing: Boolean = false,
    val flakyPatches: Boolean = false,
    val stingsWithActives: Boolean = false,
    val frequentBreakouts: Boolean = false,
    val hormonalChinJaw: Boolean = false,
    val maskAcne: Boolean = false,
    val sunExposureHigh: Boolean = false,
    val visibleDarkSpots: Boolean = false,
    val rednessFlushing: Boolean = false,
    val finelinesAround30Plus: Boolean = false,
    val recentlyOverExfoliated: Boolean = false,
    val ageBracket: AgeBracket = AgeBracket.A_25_34
) {
    enum class AgeBracket { UNDER_18, A_18_24, A_25_34, A_35_44, A_45_PLUS }
}
