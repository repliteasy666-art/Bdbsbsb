package com.skinai.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.skinai.app.ai.Questionnaire

@Composable
fun QuestionnaireScreen(
    onSubmit: (Questionnaire) -> Unit,
    onBack: () -> Unit
) {
    var oily by remember { mutableStateOf(false) }
    var tight by remember { mutableStateOf(false) }
    var flaky by remember { mutableStateOf(false) }
    var stings by remember { mutableStateOf(false) }
    var breakouts by remember { mutableStateOf(false) }
    var hormonal by remember { mutableStateOf(false) }
    var mask by remember { mutableStateOf(false) }
    var sun by remember { mutableStateOf(false) }
    var darkSpots by remember { mutableStateOf(false) }
    var redness by remember { mutableStateOf(false) }
    var fineLines by remember { mutableStateOf(false) }
    var overExfo by remember { mutableStateOf(false) }
    var ageBracket by remember { mutableStateOf(Questionnaire.AgeBracket.A_25_34) }

    Scaffold(
        topBar = {
            @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
            TopAppBar(title = { Text("Self-Report") })
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Tell us how your skin feels lately.", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))

            Toggle("Oily T-zone by midday", oily) { oily = it }
            Toggle("Tightness after cleansing", tight) { tight = it }
            Toggle("Flaky / peeling patches", flaky) { flaky = it }
            Toggle("Stings or burns with active ingredients", stings) { stings = it }
            Toggle("Frequent breakouts", breakouts) { breakouts = it }
            Toggle("Breakouts on chin / jawline", hormonal) { hormonal = it }
            Toggle("Acne where the mask sits", mask) { mask = it }
            Toggle("High daily sun exposure", sun) { sun = it }
            Toggle("Visible dark spots / PIH", darkSpots) { darkSpots = it }
            Toggle("Redness or flushing", redness) { redness = it }
            Toggle("Fine lines starting to show", fineLines) { fineLines = it }
            Toggle("Recently over-exfoliated", overExfo) { overExfo = it }

            Spacer(Modifier.height(8.dp))
            Text("Age range", style = MaterialTheme.typography.titleSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Questionnaire.AgeBracket.entries.forEach { b ->
                    AssistChip(
                        onClick = { ageBracket = b },
                        label = { Text(label(b)) },
                        leadingIcon = null
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    onSubmit(
                        Questionnaire(
                            oilyTZone = oily,
                            tightAfterCleansing = tight,
                            flakyPatches = flaky,
                            stingsWithActives = stings,
                            frequentBreakouts = breakouts,
                            hormonalChinJaw = hormonal,
                            maskAcne = mask,
                            sunExposureHigh = sun,
                            visibleDarkSpots = darkSpots,
                            rednessFlushing = redness,
                            finelinesAround30Plus = fineLines,
                            recentlyOverExfoliated = overExfo,
                            ageBracket = ageBracket
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Generate routine") }

            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Back") }
        }
    }
}

@Composable
private fun Toggle(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

private fun label(b: Questionnaire.AgeBracket): String = when (b) {
    Questionnaire.AgeBracket.UNDER_18 -> "<18"
    Questionnaire.AgeBracket.A_18_24 -> "18-24"
    Questionnaire.AgeBracket.A_25_34 -> "25-34"
    Questionnaire.AgeBracket.A_35_44 -> "35-44"
    Questionnaire.AgeBracket.A_45_PLUS -> "45+"
}
