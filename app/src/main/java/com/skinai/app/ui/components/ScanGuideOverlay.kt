package com.skinai.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke

/** Camera scan oval guide — purely cosmetic. Color reflects current scan readiness. */
@Composable
fun ScanGuideOverlay(ready: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width; val h = size.height
        val color = if (ready) Color(0xFF7DD3A8) else Color.White.copy(alpha = 0.7f)
        drawOval(
            color = color,
            topLeft = Offset(w * 0.15f, h * 0.20f),
            size = Size(w * 0.70f, h * 0.55f),
            style = Stroke(width = 4f)
        )
    }
}
