package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gibrsoz.kiddodose.viewmodel.DrugListViewModel
import com.gibrsoz.kiddodose.viewmodel.WeightViewModel
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val weightViewModel: WeightViewModel = koinViewModel()
    val drugListViewModel: DrugListViewModel = koinViewModel()

    val search by drugListViewModel.search.collectAsState()
    val categoryFilter by drugListViewModel.categoryFilter.collectAsState()
    val favorites by drugListViewModel.favorites.collectAsState()
    val favoritesOnly by drugListViewModel.favoritesOnly.collectAsState()
    val sections by drugListViewModel.sections.collectAsState()

    val weight by weightViewModel.weightKg.collectAsState()

    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = search,
                    onValueChange = drugListViewModel::setSearch,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Search drugs") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { drugListViewModel.setSearch("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp)
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                }
            }
        },
        modifier = modifier.windowInsetsPadding(WindowInsets.statusBars)
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Two-pane layout for tablets, foldables and desktop-sized windows.
            if (maxWidth >= 700.dp) {
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .width(360.dp)
                            .padding(bottom = 16.dp)
                    ) {
                        WeightInput(weightViewModel = weightViewModel)
                        FilterChips(
                            selected = categoryFilter,
                            onSelect = drugListViewModel::setCategoryFilter,
                            favoritesOnly = favoritesOnly,
                            onToggleFavoritesOnly = drugListViewModel::setFavoritesOnly,
                            favoritesCount = favorites.size,
                            wrap = true
                        )
                        Spacer(Modifier.weight(1f))
                        DisclaimerCard()
                    }
                    VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DrugList(
                        sections = sections,
                        weightKg = weight,
                        favorites = favorites,
                        onToggleFavorite = drugListViewModel::toggleFavorite,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 8.dp)
                    )
                }
            } else {
                Column(modifier = Modifier.fillMaxSize()) {
                    WeightInput(weightViewModel = weightViewModel)
                    FilterChips(
                        selected = categoryFilter,
                        onSelect = drugListViewModel::setCategoryFilter,
                        favoritesOnly = favoritesOnly,
                        onToggleFavoritesOnly = drugListViewModel::setFavoritesOnly,
                        favoritesCount = favorites.size
                    )
                    DrugList(
                        sections = sections,
                        weightKg = weight,
                        favorites = favorites,
                        onToggleFavorite = drugListViewModel::toggleFavorite,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DisclaimerCard() {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Reference, not a protocol",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Confirm every dose against your local protocol before prescribing.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
