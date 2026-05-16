package com.skinai.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.skinai.app.domain.model.ConcernCategory
import com.skinai.app.domain.model.SkinConcern
import com.skinai.app.ui.components.DisclaimerBar
import com.skinai.app.ui.components.FaceHeatmap
import com.skinai.app.ui.components.ScoreBar
import com.skinai.app.viewmodel.ResultsViewModel

@Composable
fun ResultsScreen(
    profileId: Long?,
    vm: ResultsViewModel,
    onSeeRoutine: () -> Unit,
    onBack: () -> Unit
) {
    LaunchedEffect(profileId) { vm.load(profileId) }
    val profile by vm.profile.collectAsState()

    Scaffold(
        topBar = {
            @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
            TopAppBar(title = { Text("Skin Analysis") })
        }
    ) { padding ->
        if (profile == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No analysis yet — run a scan first.")
            }
            return@Scaffold
        }
        val p = profile!!

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header summary
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(16.dp)) {
                    Text("Skin type: ${p.skinType.displayName}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(4.dp))
                    Text("Confidence: ${(p.confidence * 100).toInt()}%   " +
                        "Lighting: ${(p.lightingQuality * 100).toInt()}%",
                        style = MaterialTheme.typography.bodyMedium)
                }
            }

            Spacer(Modifier.height(16.dp))
            Text("Concern heatmap", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Card(shape = RoundedCornerShape(20.dp)) {
                FaceHeatmap(
                    regionScores = p.regionScores,
                    modifier = Modifier.fillMaxWidth().padding(12.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
            Text("Top concerns", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(8.dp))
            Card(shape = RoundedCornerShape(20.dp)) {
                Column(Modifier.padding(12.dp)) {
                    p.topConcerns.take(5).forEach { c ->
                        ScoreBar(label = c.label, value = p.severityFor(c))
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            ConcernCategory.entries.forEach { cat ->
                CategoryBlock(category = cat, profile = p)
                Spacer(Modifier.height(12.dp))
            }

            DisclaimerBar()
            Spacer(Modifier.height(8.dp))
            Button(onClick = onSeeRoutine, modifier = Modifier.fillMaxWidth()) {
                Text("See my routine")
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Back") }
        }
    }
}

@Composable
private fun CategoryBlock(category: ConcernCategory, profile: com.skinai.app.domain.model.SkinProfile) {
    val items = SkinConcern.entries.filter { it.category == category }
    Card(shape = RoundedCornerShape(20.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(category.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(6.dp))
            items.forEach { c ->
                ScoreBar(label = c.label, value = profile.severityFor(c))
            }
        }
    }
}
