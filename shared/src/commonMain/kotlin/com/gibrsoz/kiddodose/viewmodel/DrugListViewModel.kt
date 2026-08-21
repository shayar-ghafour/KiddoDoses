package com.gibrsoz.kiddodose.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gibrsoz.kiddodose.data.allDrugs
import com.gibrsoz.kiddodose.data.buildDrugSections
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugSection
import com.gibrsoz.kiddodose.data.store.AppPrefs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DrugListViewModel(private val appPrefs: AppPrefs) : ViewModel() {

    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search.asStateFlow()

    private val _categoryFilter = MutableStateFlow<DrugCategory?>(null)
    val categoryFilter: StateFlow<DrugCategory?> = _categoryFilter.asStateFlow()

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    val sections: StateFlow<List<DrugSection>> =
        combine(search, categoryFilter, favorites) { query, category, favs ->
            buildDrugSections(
                drugs = allDrugs,
                favorites = favs,
                searchQuery = query,
                categoryFilter = category
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), buildDrugSections(allDrugs))

    init {
        viewModelScope.launch { appPrefs.favorites.collect { _favorites.value = it } }
    }

    fun setSearch(query: String) {
        _search.value = query
    }

    fun setCategoryFilter(category: DrugCategory?) {
        _categoryFilter.value = category
    }

    fun toggleFavorite(id: String, enabled: Boolean) {
        viewModelScope.launch { appPrefs.setFavorite(id, enabled) }
    }
}