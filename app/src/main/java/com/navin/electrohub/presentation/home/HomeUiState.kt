package com.navin.electrohub.presentation.home

import com.navin.electrohub.domain.model.Banner
import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StoreInfo

data class HomeUiState(
    val banners: List<Banner> = emptyList(),
    val featuredProducts: List<Product> = emptyList(),
    val newArrivals: List<Product> = emptyList(),
    val categories: List<Category> = emptyList(),
    val storeInfo: StoreInfo? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isOffline: Boolean = false,
    val snackbarMessage: String? = null,
) {
    val hasContent: Boolean
        get() = banners.isNotEmpty() ||
            featuredProducts.isNotEmpty() ||
            newArrivals.isNotEmpty() ||
            categories.isNotEmpty()
}
