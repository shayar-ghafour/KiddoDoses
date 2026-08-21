package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.gibrsoz.kiddodose.data.models.DrugSection
import com.gibrsoz.kiddodose.ui.components.SectionHeader

@Composable
fun DrugList(
    sections: List<DrugSection>,
    weightKg: Double,
    ageMonths: Int?,
    favorites: Set<String>,
    onToggleFavorite: (id: String, newFavorite: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(modifier = modifier) {
        sections.forEach { section ->
            if (section.isNotEmpty) {
                item(key = "header_${section.title}") {
                    SectionHeader(title = section.title, count = section.drugs.size)
                }
                items(section.drugs, key = { it.id }) { drug ->
                    DrugCard(
                        drug = drug,
                        weightKg = weightKg,
                        ageMonths = ageMonths,
                        isFavorite = drug.id in favorites,
                        onToggleFavorite = onToggleFavorite
                    )
                }
            }
        }
    }
}