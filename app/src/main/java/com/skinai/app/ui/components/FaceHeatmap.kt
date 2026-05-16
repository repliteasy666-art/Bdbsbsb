package com.skinai.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import com.skinai.app.domain.model.FaceRegion

/**
 * Stylized face overlay that paints per-region severity as a soft radial blob.
 *
 * Inputs are [regionScores] in 0..100. Empty map = render a blank face guide.
 */
@Composable
fun FaceHeatmap(
    regionScores: Map<FaceRegion, Int>,
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(0.75f) // face is taller than wide
    ) {
        val w = size.width
        val h = size.height

        // Face oval guide
        drawOval(
            color = Color(0xFF0E7C7B).copy(alpha = 0.5f),
            topLeft = Offset(w * 0.10f, h * 0.05f),
            size = Size(w * 0.80f, h * 0.92f),
            style = Stroke(width = 2.5f)
        )

        // Region centers (normalized)
        val centers = mapOf(
            FaceRegion.FOREHEAD to Offset(w * 0.50f, h * 0.18f),
            FaceRegion.TEMPLES to Offset(w * 0.20f, h * 0.28f),
            FaceRegion.LEFT_CHEEK to Offset(w * 0.28f, h * 0.55f),
            FaceRegion.RIGHT_CHEEK to Offset(w * 0.72f, h * 0.55f),
            FaceRegion.NOSE to Offset(w * 0.50f, h * 0.48f),
            FaceRegion.UNDER_EYE to Offset(w * 0.50f, h * 0.40f),
            FaceRegion.CHIN to Offset(w * 0.50f, h * 0.85f),
            FaceRegion.JAWLINE to Offset(w * 0.50f, h * 0.78f)
        )

        for ((region, score) in regionScores) {
            val center = centers[region] ?: continue
            val intensity = (score / 100f).coerceIn(0f, 1f)
            if (intensity < 0.05f) continue
            val radius = w * (0.10f + intensity * 0.10f)
            val color = when {
                score >= 70 -> Color(0xFFE07A5F)
                score >= 35 -> Color(0xFFF4C26B)
                else -> Color(0xFF7DD3A8)
            }
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color.copy(alpha = 0.55f), color.copy(alpha = 0.0f)),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )
        }
    }
}
