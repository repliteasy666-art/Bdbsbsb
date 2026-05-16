package com.skinai.app.ai

import android.graphics.Bitmap
import com.skinai.app.domain.model.SkinProfile

/**
 * Pluggable interface for the skin analysis engine.
 *
 * Two implementations are planned:
 *  - [HeuristicSkinAnalyzer] (default, on-device, image stats + questionnaire)
 *  - TFLiteSkinAnalyzer (drop-in: feed crop into a multi-head classification model)
 *
 * The contract is intentionally simple: take an optional face crop + an optional
 * questionnaire, and return a fully populated [SkinProfile].
 */
interface SkinAnalyzer {

    suspend fun analyze(
        faceBitmap: Bitmap?,
        questionnaire: Questionnaire? = null,
        lighting: LightingDetector.Report? = null
    ): SkinProfile
}
