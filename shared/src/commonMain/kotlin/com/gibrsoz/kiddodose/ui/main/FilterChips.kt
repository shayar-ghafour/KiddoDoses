package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.data.models.DrugCategory

/**
 * One-tap filters. "Saved" shows favorites only; the three categories are
 * plain text so the row stays scannable on a busy ward.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilterChips(
    selected: DrugCategory?,
    onSelect: (DrugCategory?) -> Unit,
    favoritesOnly: Boolean = false,
    onToggleFavoritesOnly: (Boolean) -> Unit = {},
    favoritesCount: Int = 0,
    modifier: Modifier = Modifier,
    wrap: Boolean = false
) {
    val chips: @Composable () -> Unit = {
        FilterChip(
            selected = !favoritesOnly && selected == null,
            onClick = {
                onToggleFavoritesOnly(false)
                onSelect(null)
            },
            label = { Text("All") },
            colors = chipColors()
        )
        FilterChip(
            selected = favoritesOnly,
            onClick = { onToggleFavoritesOnly(!favoritesOnly) },
            label = { Text(if (favoritesCount > 0) "Saved · $favoritesCount" else "Saved") },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null
                )
            },
            colors = chipColors()
        )
        DrugCategory.entries.forEach { category ->
            FilterChip(
                selected = !favoritesOnly && selected == category,
                onClick = {
                    onToggleFavoritesOnly(false)
                    onSelect(category)
                },
                label = { Text(category.label) },
                colors = chipColors()
            )
        }
    }

    if (wrap) {
        FlowRow(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            chips()
        }
    } else {
        LazyRow(
            modifier = modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
        ) {
            item(key = "all") {
                FilterChip(
                    selected = !favoritesOnly && selected == null,
                    onClick = {
                        onToggleFavoritesOnly(false)
                        onSelect(null)
                    },
                    label = { Text("All") },
                    colors = chipColors()
                )
            }
            item(key = "saved") {
                FilterChip(
                    selected = favoritesOnly,
                    onClick = { onToggleFavoritesOnly(!favoritesOnly) },
                    label = { Text(if (favoritesCount > 0) "Saved · $favoritesCount" else "Saved") },
                    leadingIcon = { Icon(Icons.Filled.Star, contentDescription = null) },
                    colors = chipColors()
                )
            }
            items(DrugCategory.entries, key = { it.name }) { category ->
                FilterChip(
                    selected = !favoritesOnly && selected == category,
                    onClick = {
                        onToggleFavoritesOnly(false)
                        onSelect(category)
                    },
                    label = { Text(category.label) },
                    colors = chipColors()
                )
            }
        }
    }
}

@Composable
private fun chipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
)
