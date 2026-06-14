package com.navin.electrohub.domain.repository

import com.navin.electrohub.domain.model.Banner
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow

interface StoreRepository {
    fun getStoreInfo(): Flow<AppResult<StoreInfo>>
    fun getBanners(): Flow<AppResult<List<Banner>>>
    suspend fun refreshStoreInfo()
}
