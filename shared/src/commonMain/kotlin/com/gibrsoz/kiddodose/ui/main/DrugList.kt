package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.data.models.DrugSection
import com.gibrsoz.kiddodose.ui.components.SectionHeader

@Composable
fun DrugList(
    sections: List<DrugSection>,
    weightKg: Double,
    favorites: Set<String>,
    onToggleFavorite: (id: String, newFavorite: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val total = sections.sumOf { it.drugs.size }
    if (total == 0) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No drugs found.\nTry a different search or filter.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }
    LazyColumn(modifier = modifier, contentPadding = PaddingValues(8.dp, 8.dp)) {
        sections.forEach { section ->
            if (section.isNotEmpty) {
                item(key = "header_${section.title}") {
                    SectionHeader(title = section.title, count = section.drugs.size)
                }
                items(section.drugs, key = { it.id }) { drug ->
                    DrugCard(
                        drug = drug,
                        weightKg = weightKg,
                        isFavorite = drug.id in favorites,
                        onToggleFavorite = onToggleFavorite
                    )
                    Spacer(Modifier.size(height = 8.dp, width = 0.dp))
                }
            }
        }
    }
}
