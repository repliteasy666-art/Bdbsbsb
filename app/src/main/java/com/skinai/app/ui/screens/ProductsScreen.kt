package com.skinai.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.skinai.app.domain.model.Product
import com.skinai.app.product.ProductIntelligence
import com.skinai.app.ui.components.DisclaimerBar
import com.skinai.app.viewmodel.ProductsViewModel

@Composable
fun ProductsScreen(vm: ProductsViewModel, onBack: () -> Unit) {
    val products by vm.all.collectAsState()
    val tagged by vm.tagged.collectAsState()
    val byId = tagged.associateBy { it.product.id }

    Scaffold(
        topBar = {
            @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
            TopAppBar(title = { Text("My Products") })
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Text(
                "Tap to mark products you already own.",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(16.dp)
            )
            LazyColumn(
                modifier = Modifier.weight(1f).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(products) { p ->
                    ProductRow(p, byId[p.id]) { vm.toggleOwned(p) }
                }
            }
            DisclaimerBar()
        }
    }
}

@Composable
private fun ProductRow(
    p: Product,
    tagged: ProductIntelligence.Tagged?,
    onToggle: () -> Unit
) {
    Card(shape = RoundedCornerShape(14.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = p.owned, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                Text(p.name, fontWeight = FontWeight.SemiBold)
                Text("${p.brand} • ${p.category.displayName}",
                    style = MaterialTheme.typography.bodySmall)
                Text(p.keyIngredients.joinToString(", ") { it.replace('_', ' ') },
                    style = MaterialTheme.typography.labelSmall)
                if (p.owned && tagged != null) {
                    val (text, color) = when (tagged.tag) {
                        ProductIntelligence.Tag.OK -> "✔ Compatible" to Color(0xFF7DD3A8)
                        ProductIntelligence.Tag.INCOMPATIBLE -> "⚠ ${tagged.reason}" to Color(0xFFE07A5F)
                        ProductIntelligence.Tag.REDUNDANT -> "⚠ ${tagged.reason}" to Color(0xFFF4C26B)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(text, color = color, style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }
}

// end of file
