package com.navin.electrohub.data.repository

import com.navin.electrohub.data.local.dao.RecentlyViewedDao
import com.navin.electrohub.data.local.entity.RecentlyViewedEntity
import com.navin.electrohub.data.local.mapper.toDomain
import com.navin.electrohub.domain.model.RecentlyViewed
import com.navin.electrohub.domain.repository.RecentlyViewedRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecentlyViewedRepositoryImpl @Inject constructor(
    private val recentlyViewedDao: RecentlyViewedDao,
) : RecentlyViewedRepository {

    override fun getRecentlyViewed(): Flow<List<RecentlyViewed>> =
        recentlyViewedDao.getRecentlyViewed(limit = 10).map { entities ->
            entities.map { it.toDomain() }
        }

    override suspend fun addRecentlyViewed(productId: String) {
        recentlyViewedDao.insertOrUpdate(
            RecentlyViewedEntity(
                productId = productId,
                viewedAt = System.currentTimeMillis(),
            ),
        )
        recentlyViewedDao.pruneOld()
    }

    override suspend fun clearRecentlyViewed() {
        recentlyViewedDao.clearAll()
    }
}
