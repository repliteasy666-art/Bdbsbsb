package com.skinai.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.skinai.app.R
import com.skinai.app.ui.components.DisclaimerBar

@Composable
fun HomeScreen(
    onScan: () -> Unit,
    onQuestionnaire: () -> Unit,
    onRoutine: () -> Unit,
    onProducts: () -> Unit,
    onProgress: () -> Unit
) {
    Scaffold(
        topBar = {
            @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))
            Text(stringResource(R.string.tagline), style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(20.dp))

            Card(
                Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    Modifier.fillMaxWidth().padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "Get a personalized skincare routine in under a minute.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Button(
                        onClick = onScan,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.cta_scan)) }
                    OutlinedButton(
                        onClick = onQuestionnaire,
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(stringResource(R.string.cta_questionnaire)) }
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = onRoutine) { Text(stringResource(R.string.cta_view_routine)) }
                TextButton(onClick = onProducts) { Text(stringResource(R.string.cta_my_products)) }
                TextButton(onClick = onProgress) { Text(stringResource(R.string.cta_progress)) }
            }

            Spacer(Modifier.weight(1f))
            DisclaimerBar()
        }
    }
}
