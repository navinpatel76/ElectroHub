package com.navin.electrohub.presentation.productlist

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.SortOption

data class ProductListUiState(
    val categoryName: String = "",
    val products: List<Product> = emptyList(),
    val filteredProducts: List<Product> = emptyList(),
    val sortOption: SortOption = SortOption.POPULAR,
    val selectedBrands: Set<String> = emptySet(),
    val availableBrands: List<String> = emptyList(),
    val priceRange: ClosedFloatingPointRange<Float> = 0f..0f,
    val selectedPriceRange: ClosedFloatingPointRange<Float> = 0f..0f,
    val showInStockOnly: Boolean = false,
    val isLoading: Boolean = true,
    val error: String? = null,
    val activeFilterCount: Int = 0,
)
