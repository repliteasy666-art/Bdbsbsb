package com.skinai.app.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.skinai.app.AppContainer
import com.skinai.app.data.db.ProgressEntryEntity
import kotlinx.coroutines.flow.collectLatest

/**
 * Renders a simple line chart of average severity over time using historical
 * [ProgressEntryEntity] rows. No external charting lib needed — we draw on a Canvas.
 */
@Composable
fun ProgressScreen(app: AppContainer, onBack: () -> Unit) {
    var entries by remember { mutableStateOf<List<ProgressEntryEntity>>(emptyList()) }
    LaunchedEffect(Unit) {
        app.progress.observeAll().collectLatest { entries = it }
    }

    Scaffold(
        topBar = {
            @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
            TopAppBar(title = { Text("Progress") })
        }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp)
        ) {
            Text("Average severity (lower is better)",
                style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(20.dp)) {
                if (entries.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                        Text("No data yet — run a scan to start tracking.")
                    }
                } else {
                    LineChart(
                        values = entries.map { it.averageScore },
                        modifier = Modifier.fillMaxWidth().height(220.dp).padding(12.dp)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Top concern severity", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Card(shape = RoundedCornerShape(20.dp)) {
                if (entries.isEmpty()) {
                    Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                        Text("—")
                    }
                } else {
                    LineChart(
                        values = entries.map { it.topConcernScore },
                        color = Color(0xFFE07A5F),
                        modifier = Modifier.fillMaxWidth().height(160.dp).padding(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun LineChart(
    values: List<Int>,
    color: Color = Color(0xFF0E7C7B),
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        if (values.isEmpty()) return@Canvas
        val w = size.width; val h = size.height
        val minV = 0f; val maxV = 100f
        val stepX = if (values.size > 1) w / (values.size - 1) else w
        val points = values.mapIndexed { i, v ->
            val x = i * stepX
            val y = h - ((v - minV) / (maxV - minV)).coerceIn(0f, 1f) * h
            Offset(x, y)
        }
        // Grid
        for (g in 0..4) {
            val y = h * g / 4f
            drawLine(Color.Gray.copy(alpha = 0.18f), Offset(0f, y), Offset(w, y))
        }
        // Polyline
        for (i in 0 until points.size - 1) {
            drawLine(color, points[i], points[i + 1], strokeWidth = 4f)
        }
        // Dots
        for (p in points) drawCircle(color, radius = 5f, center = p)
    }
}
