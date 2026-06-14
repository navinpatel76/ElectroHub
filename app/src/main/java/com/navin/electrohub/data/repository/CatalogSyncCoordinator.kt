package com.navin.electrohub.data.repository

import com.navin.electrohub.data.local.dao.BannerDao
import com.navin.electrohub.data.local.dao.CategoryDao
import com.navin.electrohub.data.local.dao.ProductDao
import com.navin.electrohub.data.local.mapper.toEntity
import com.navin.electrohub.data.remote.firebase.FirestoreProductSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Syncs Firestore catalog → Room cache.
 * Called on app launch and pull-to-refresh.
 */
@Singleton
class CatalogSyncCoordinator @Inject constructor(
    private val productDao: ProductDao,
    private val categoryDao: CategoryDao,
    private val bannerDao: BannerDao,
    private val firestoreProductSource: FirestoreProductSource,
) {
    suspend fun syncCatalog(): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val lastSyncTime = productDao.getLastSyncTime()

            val products = if (lastSyncTime == 0L) {
                firestoreProductSource.getAllProducts()
            } else {
                firestoreProductSource.getProductsUpdatedSince(lastSyncTime)
            }

            if (lastSyncTime == 0L) {
                if (products.isNotEmpty()) {
                    productDao.clearAll()
                    productDao.insertAll(products.map { it.toEntity() })
                }
            } else if (products.isNotEmpty()) {
                productDao.insertAll(products.map { it.toEntity() })
            }

            val categories = firestoreProductSource.getCategories()
            if (categories.isNotEmpty()) {
                categoryDao.clearAll()
                categoryDao.insertAll(categories.map { it.toEntity() })
            }

            val banners = firestoreProductSource.getBanners()
            if (banners.isNotEmpty()) {
                bannerDao.clearAll()
                bannerDao.insertAll(banners.map { it.toEntity() })
            }
        }
    }
}
