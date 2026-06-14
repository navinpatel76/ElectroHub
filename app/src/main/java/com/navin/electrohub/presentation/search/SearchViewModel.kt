package com.navin.electrohub.presentation.search

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.navin.electrohub.data.local.preferences.SearchPreferences
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.usecase.category.GetCategoriesUseCase
import com.navin.electrohub.domain.usecase.product.SearchProductsUseCase
import com.navin.electrohub.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(FlowPreview::class)
@HiltViewModel
class SearchViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val searchProductsUseCase: SearchProductsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val searchPreferences: SearchPreferences,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    getWishlistUseCase: GetWishlistUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    val wishlistProductIds: StateFlow<Set<String>> = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        val initialQuery = savedStateHandle.toRoute<Screen.Search>().initialQuery
        if (initialQuery.isNotBlank()) {
            onQueryChange(initialQuery)
        }

        viewModelScope.launch {
            searchPreferences.recentSearches.collect { recent ->
                _uiState.update { it.copy(recentSearches = recent) }
            }
        }

        viewModelScope.launch {
            getCategoriesUseCase().collect { result ->
                if (result is AppResult.Success) {
                    _uiState.update {
                        it.copy(
                            suggestedCategories = result.data
                                .sortedBy { category -> category.displayOrder }
                                .take(SUGGESTED_CATEGORY_LIMIT),
                        )
                    }
                }
            }
        }

        viewModelScope.launch {
            searchQueryFlow
                .debounce(SEARCH_DEBOUNCE_MS)
                .distinctUntilChanged()
                .flatMapLatest { query ->
                    val trimmed = query.trim()
                    if (trimmed.isBlank()) {
                        flowOf(emptyList<Product>())
                    } else {
                        searchProductsUseCase(trimmed).map { result ->
                            when (result) {
                                is AppResult.Success -> result.data
                                else -> emptyList()
                            }
                        }
                    }
                }
                .collect { results ->
                    val trimmedQuery = searchQueryFlow.value.trim()
                    if (results.isNotEmpty() && trimmedQuery.isNotBlank()) {
                        searchPreferences.addRecentSearch(trimmedQuery)
                    }
                    _uiState.update {
                        it.copy(
                            searchResults = results,
                            isSearching = false,
                        )
                    }
                }
        }
    }

    fun onQueryChange(query: String) {
        searchQueryFlow.value = query
        _uiState.update {
            it.copy(
                searchQuery = query,
                isSearching = query.trim().isNotEmpty(),
            )
        }
    }

    fun onRecentSearchClick(query: String) {
        onQueryChange(query)
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            searchPreferences.removeRecentSearch(query)
        }
    }

    fun clearRecentSearches() {
        viewModelScope.launch {
            searchPreferences.clearRecentSearches()
        }
    }

    fun toggleWishlist(productId: String) {
        viewModelScope.launch {
            if (productId in wishlistProductIds.value) {
                removeFromWishlistUseCase(productId)
            } else {
                addToWishlistUseCase(productId)
            }
        }
    }

    companion object {
        private const val SEARCH_DEBOUNCE_MS = 300L
        private const val SUGGESTED_CATEGORY_LIMIT = 8
    }
}
