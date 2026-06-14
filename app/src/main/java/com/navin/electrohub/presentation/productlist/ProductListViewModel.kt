package com.navin.electrohub.presentation.productlist

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.SortOption
import com.navin.electrohub.domain.model.StockStatus
import com.navin.electrohub.domain.usecase.category.GetCategoryByIdUseCase
import com.navin.electrohub.domain.usecase.product.GetProductsByCategoryUseCase
import com.navin.electrohub.domain.usecase.product.SortProductsUseCase
import com.navin.electrohub.domain.usecase.wishlist.AddToWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.GetWishlistUseCase
import com.navin.electrohub.domain.usecase.wishlist.RemoveFromWishlistUseCase
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max

@HiltViewModel
class ProductListViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getProductsByCategoryUseCase: GetProductsByCategoryUseCase,
    private val getCategoryByIdUseCase: GetCategoryByIdUseCase,
    private val sortProductsUseCase: SortProductsUseCase,
    private val addToWishlistUseCase: AddToWishlistUseCase,
    private val removeFromWishlistUseCase: RemoveFromWishlistUseCase,
    getWishlistUseCase: GetWishlistUseCase,
) : ViewModel() {

    private val categoryId: String = savedStateHandle.toRoute<Screen.CategoryProducts>().categoryId

    private val _uiState = MutableStateFlow(ProductListUiState())
    val uiState: StateFlow<ProductListUiState> = _uiState.asStateFlow()

    val wishlistProductIds: StateFlow<Set<String>> = getWishlistUseCase()
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    init {
        viewModelScope.launch {
            getCategoryByIdUseCase(categoryId).collect { result ->
                if (result is AppResult.Success) {
                    _uiState.update { recompute(it.copy(categoryName = result.data.name)) }
                }
            }
        }

        viewModelScope.launch {
            getProductsByCategoryUseCase(categoryId).collect { result ->
                when (result) {
                    is AppResult.Success -> {
                        _uiState.update { current ->
                            recompute(current.withProducts(result.data))
                        }
                    }
                    is AppResult.Loading -> {
                        if (_uiState.value.products.isEmpty()) {
                            _uiState.update { it.copy(isLoading = true) }
                        }
                    }
                    is AppResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                error = result.message,
                            )
                        }
                    }
                }
            }
        }
    }

    fun setSortOption(sortOption: SortOption) {
        _uiState.update { recompute(it.copy(sortOption = sortOption)) }
    }

    fun applyFilters(
        selectedBrands: Set<String>,
        selectedPriceRange: ClosedFloatingPointRange<Float>,
        showInStockOnly: Boolean,
    ) {
        _uiState.update { current ->
            recompute(
                current.copy(
                    selectedBrands = selectedBrands,
                    selectedPriceRange = selectedPriceRange,
                    showInStockOnly = showInStockOnly,
                ),
            )
        }
    }

    fun clearFilters() {
        _uiState.update { current ->
            recompute(
                current.copy(
                    selectedBrands = emptySet(),
                    selectedPriceRange = current.priceRange,
                    showInStockOnly = false,
                ),
            )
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

    private fun ProductListUiState.withProducts(products: List<Product>): ProductListUiState {
        val brands = products.map { it.brand }.distinct().sorted()
        val minPrice = products.minOfOrNull { it.price }?.toFloat() ?: 0f
        val maxPrice = products.maxOfOrNull { it.price }?.toFloat() ?: 0f
        val safeMax = max(minPrice, maxPrice)
        val fullRange = minPrice..safeMax

        val selectedRange = if (priceRange == 0f..0f || selectedPriceRange == priceRange) {
            fullRange
        } else {
            selectedPriceRange.start.coerceIn(minPrice, safeMax)..
                selectedPriceRange.endInclusive.coerceIn(minPrice, safeMax)
        }

        return copy(
            products = products,
            availableBrands = brands,
            priceRange = fullRange,
            selectedPriceRange = selectedRange,
            isLoading = false,
            error = null,
        )
    }

    private fun recompute(state: ProductListUiState): ProductListUiState {
        val filtered = applyFiltersAndSort(state.products, state)
        return state.copy(
            filteredProducts = filtered,
            activeFilterCount = countActiveFilters(state),
        )
    }

    private fun applyFiltersAndSort(
        products: List<Product>,
        state: ProductListUiState,
    ): List<Product> {
        val filtered = products.filter { product ->
            val brandMatch = state.selectedBrands.isEmpty() || product.brand in state.selectedBrands
            val price = product.price.toFloat()
            val priceMatch = price in state.selectedPriceRange
            val stockMatch = !state.showInStockOnly ||
                (product.stockStatus != StockStatus.OUT_OF_STOCK &&
                    product.stockStatus != StockStatus.COMING_SOON)
            brandMatch && priceMatch && stockMatch
        }
        return sortProductsUseCase(filtered, state.sortOption)
    }

    private fun countActiveFilters(state: ProductListUiState): Int {
        var count = 0
        if (state.selectedBrands.isNotEmpty()) count++
        if (state.showInStockOnly) count++
        if (state.priceRange != 0f..0f && state.selectedPriceRange != state.priceRange) count++
        return count
    }
}
