package com.navin.electrohub.domain.repository

import com.navin.electrohub.domain.model.RecentlyViewed
import kotlinx.coroutines.flow.Flow

interface RecentlyViewedRepository {
    fun getRecentlyViewed(): Flow<List<RecentlyViewed>>
    suspend fun addRecentlyViewed(productId: String)
    suspend fun clearRecentlyViewed()
}
