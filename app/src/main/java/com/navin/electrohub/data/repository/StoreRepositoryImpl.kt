package com.navin.electrohub.data.repository

import com.navin.electrohub.data.local.dao.BannerDao
import com.navin.electrohub.data.local.mapper.toDomain
import com.navin.electrohub.data.remote.firebase.RemoteConfigSource
import com.navin.electrohub.domain.model.Banner
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.domain.repository.StoreRepository
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.domain.util.success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class StoreRepositoryImpl @Inject constructor(
    private val remoteConfigSource: RemoteConfigSource,
    private val bannerDao: BannerDao,
) : StoreRepository {

    private val storeInfoRefreshTrigger = MutableSharedFlow<Unit>(replay = 1).apply {
        tryEmit(Unit)
    }

    fun observeStoreInfo(): Flow<StoreInfo> =
        storeInfoRefreshTrigger.flatMapLatest {
            flow { emit(remoteConfigSource.fetchStoreInfo()) }
        }.flowOn(Dispatchers.IO)

    fun observeBanners(): Flow<List<Banner>> =
        bannerDao.getAllBanners()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    override fun getStoreInfo(): Flow<AppResult<StoreInfo>> =
        observeStoreInfo()
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load store info", it)) }

    override fun getBanners(): Flow<AppResult<List<Banner>>> =
        observeBanners()
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load banners", it)) }

    override suspend fun refreshStoreInfo() {
        withContext(Dispatchers.IO) {
            remoteConfigSource.fetchAndActivate()
        }
        storeInfoRefreshTrigger.emit(Unit)
    }
}
