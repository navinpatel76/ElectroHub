package com.navin.electrohub.presentation.wishlist

import com.navin.electrohub.domain.model.Product

data class WishlistUiState(
    val wishlistItems: List<Product> = emptyList(),
    val isLoading: Boolean = true,
)
