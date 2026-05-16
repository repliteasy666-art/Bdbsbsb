package com.skinai.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.skinai.app.domain.model.Ownership
import com.skinai.app.domain.model.RoutinePhase
import com.skinai.app.domain.model.RoutineStep
import com.skinai.app.ui.components.DisclaimerBar
import com.skinai.app.viewmodel.ResultsViewModel

@Composable
fun RoutineScreen(vm: ResultsViewModel, onBack: () -> Unit) {
    LaunchedEffect(Unit) { vm.load(null) }
    val routine by vm.routine.collectAsState()

    var phase by remember { mutableStateOf(RoutinePhase.AM) }

    Scaffold(
        topBar = {
            @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
            TopAppBar(title = { Text("My Routine") })
        }
    ) { padding ->
        if (routine == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Run a scan or questionnaire to build your routine.")
            }
            return@Scaffold
        }
        val r = routine!!
        val steps = if (phase == RoutinePhase.AM) r.amSteps else r.pmSteps

        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = phase == RoutinePhase.AM,
                    onClick = { phase = RoutinePhase.AM },
                    label = { Text("Morning") }
                )
                FilterChip(
                    selected = phase == RoutinePhase.PM,
                    onClick = { phase = RoutinePhase.PM },
                    label = { Text("Night") }
                )
            }
            Spacer(Modifier.height(12.dp))

            steps.forEach { step ->
                RoutineStepCard(step)
                Spacer(Modifier.height(8.dp))
            }
            Spacer(Modifier.height(8.dp))
            DisclaimerBar()
        }
    }
}

@Composable
private fun RoutineStepCard(step: RoutineStep) {
    Card(shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "${step.order + 1}. ${step.category.displayName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                OwnershipChip(step.ownership)
            }
            Spacer(Modifier.height(2.dp))
            Text(step.purpose, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(6.dp))
            Text("Focus: " + step.ingredientFocus.joinToString(", ") { it.replace('_', ' ') },
                style = MaterialTheme.typography.bodySmall)
            step.suggestedProduct?.let {
                Spacer(Modifier.height(6.dp))
                Text("Suggested: ${it.brand} — ${it.name}",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun OwnershipChip(o: Ownership) {
    val (label, color) = when (o) {
        Ownership.OWNED -> "✔ Owned" to Color(0xFF7DD3A8)
        Ownership.RECOMMENDED -> "➕ Recommended" to Color(0xFFF4C26B)
        Ownership.INCOMPATIBLE -> "⚠ Not compatible" to Color(0xFFE07A5F)
        Ownership.REDUNDANT -> "⚠ Redundant" to Color(0xFFE07A5F)
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = color
    )
}
