package com.navin.electrohub.domain.repository

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow

interface ProductRepository {
    fun getProducts(): Flow<AppResult<List<Product>>>
    fun getProductsByCategory(categoryId: String): Flow<AppResult<List<Product>>>
    fun getFeaturedProducts(): Flow<AppResult<List<Product>>>
    fun getNewArrivals(): Flow<AppResult<List<Product>>>
    fun getProductById(productId: String): Flow<AppResult<Product>>
    fun searchProducts(query: String): Flow<AppResult<List<Product>>>
    suspend fun refreshProducts()
}
