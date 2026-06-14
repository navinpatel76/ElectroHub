package com.navin.electrohub.domain.repository

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.WishlistItem
import kotlinx.coroutines.flow.Flow

interface WishlistRepository {
    fun getWishlist(): Flow<List<WishlistItem>>
    fun getWishlistProducts(): Flow<List<Product>>
    fun isInWishlist(productId: String): Flow<Boolean>
    suspend fun addToWishlist(productId: String)
    suspend fun removeFromWishlist(productId: String)
}
