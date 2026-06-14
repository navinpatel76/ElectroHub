package com.navin.electrohub.domain.model

data class WishlistItem(
    val productId: String,
    val productName: String,
    val thumbnailUrl: String,
    val price: Double,
    val addedAt: Long,
)
