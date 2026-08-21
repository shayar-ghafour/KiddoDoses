package com.gibrsoz.kiddodose.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContent
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
    val sections by drugListViewModel.sections.collectAsState()

    val weight by weightViewModel.weightKg.collectAsState()
    val useAgeBased by weightViewModel.useAgeBased.collectAsState()
    val ageMonths by weightViewModel.ageMonths.collectAsState()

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
                    singleLine = true
                )
                IconButton(onClick = onOpenSettings) {
                    Icon(Icons.Outlined.Settings, contentDescription = "Settings")
                }
            }
        },
        modifier = Modifier
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            WeightInput(weightViewModel = weightViewModel)
            FilterChips(selected = categoryFilter, onSelect = drugListViewModel::setCategoryFilter)
            DrugList(
                sections = sections,
                weightKg = weight,
                ageMonths = if (useAgeBased) ageMonths else null,
                favorites = favorites,
                onToggleFavorite = drugListViewModel::toggleFavorite,
                modifier = Modifier.weight(1f)
            )
        }
    }
}