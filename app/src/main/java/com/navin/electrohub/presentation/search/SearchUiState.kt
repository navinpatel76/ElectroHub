package com.navin.electrohub.presentation.search

import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.domain.model.Product

data class SearchUiState(
    val searchQuery: String = "",
    val searchResults: List<Product> = emptyList(),
    val recentSearches: List<String> = emptyList(),
    val suggestedCategories: List<Category> = emptyList(),
    val isSearching: Boolean = false,
)
