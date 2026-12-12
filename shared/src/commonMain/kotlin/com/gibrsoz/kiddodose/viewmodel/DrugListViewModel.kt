package com.gibrsoz.kiddodose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gibrsoz.kiddodose.data.DatasetUpdater
import com.gibrsoz.kiddodose.data.buildDrugSections
import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugSection
import com.gibrsoz.kiddodose.data.store.AppPrefs
import com.gibrsoz.kiddodose.data.toDomain
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrugListViewModel(
    private val appPrefs: AppPrefs,
    private val updater: DatasetUpdater
) : ViewModel() {

    private val _drugs = MutableStateFlow<List<Drug>>(emptyList())
    val drugs: StateFlow<List<Drug>> = _drugs.asStateFlow()

    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search.asStateFlow()

    private val _categoryFilter = MutableStateFlow<DrugCategory?>(null)
    val categoryFilter: StateFlow<DrugCategory?> = _categoryFilter.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _favoritesOnly = MutableStateFlow(false)
    val favoritesOnly: StateFlow<Boolean> = _favoritesOnly.asStateFlow()

    val sections: StateFlow<List<DrugSection>> =
        combine(_drugs, search, categoryFilter, favorites, favoritesOnly) { drugs, query, category, favs, favOnly ->
            buildDrugSections(
                drugs = drugs,
                favorites = favs,
                searchQuery = query,
                categoryFilter = category,
                favoritesOnly = favOnly
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch { appPrefs.favorites.collect { _favorites.value = it } }
        // V2: bundled JSON is the unconditional fallback; a validated cached
        // dataset wins when present. Remote check runs in the background.
        viewModelScope.launch {
            updater.dataset.collect { dataset ->
                _drugs.value = dataset?.toDomain() ?: emptyList()
            }
        }
        viewModelScope.launch { updater.loadInitial() }
        viewModelScope.launch { updater.checkForUpdates() }
    }

    fun setSearch(query: String) {
        _search.value = query
    }

    fun setCategoryFilter(category: DrugCategory?) {
        _categoryFilter.value = category
    }

    fun setFavoritesOnly(enabled: Boolean) {
        _favoritesOnly.value = enabled
    }

    fun toggleFavorite(id: String, enabled: Boolean) {
        viewModelScope.launch { appPrefs.setFavorite(id, enabled) }
    }
}
