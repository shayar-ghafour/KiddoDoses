package com.gibrsoz.kiddodose.data

import com.gibrsoz.kiddodose.data.models.Drug
import com.gibrsoz.kiddodose.data.models.DrugCategory
import com.gibrsoz.kiddodose.data.models.DrugSection

/** Filters drugs, sorts favorites first → category → alphabetical, groups into sections. */
fun buildDrugSections(
    drugs: List<Drug>,
    favorites: Set<String> = emptySet(),
    searchQuery: String = "",
    categoryFilter: DrugCategory? = null,
    favoritesOnly: Boolean = false
): List<DrugSection> {
    val filtered = drugs.filter { drug ->
        (categoryFilter == null || drug.category == categoryFilter) &&
            (!favoritesOnly || drug.id in favorites) &&
            (searchQuery.isBlank() || drug.matchesQuery(searchQuery))
    }
    val sorted = filtered.sortedWith(
        compareBy<Drug> { favorites.contains(it.id).not() }
            .thenBy { it.category }
            .thenBy { it.displayName.lowercase() }
            .thenBy { it.id }
    )
    return DrugCategory.entries.map { category ->
        val members = sorted.filter { it.category == category }
        if (members.isNotEmpty()) DrugSection(category.label, members) else null
    }.filterNotNull()
}