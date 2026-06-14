package com.navin.electrohub.data.repository

import com.navin.electrohub.data.local.dao.ProductDao
import com.navin.electrohub.data.local.dao.WishlistDao
import com.navin.electrohub.data.local.entity.WishlistEntity
import com.navin.electrohub.data.local.mapper.toDomain
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.WishlistItem
import com.navin.electrohub.domain.repository.WishlistRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Wishlist is a local-only Room feature — no Firestore sync. */
@Singleton
class WishlistRepositoryImpl @Inject constructor(
    private val wishlistDao: WishlistDao,
    private val productDao: ProductDao,
) : WishlistRepository {

    override fun getWishlist(): Flow<List<WishlistItem>> =
        wishlistDao.getWishlist().flatMapLatest { items ->
            if (items.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    items.map { item ->
                        productDao.getProductById(item.productId).map { entity ->
                            entity?.let {
                                WishlistItem(
                                    productId = it.id,
                                    productName = it.name,
                                    thumbnailUrl = it.thumbnailUrl,
                                    price = it.price,
                                    addedAt = item.addedAt,
                                )
                            }
                        }
                    },
                ) { wishlistItems -> wishlistItems.filterNotNull() }
            }
        }.flowOn(Dispatchers.IO)

    override fun getWishlistProducts(): Flow<List<Product>> =
        wishlistDao.getWishlist().flatMapLatest { items ->
            if (items.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    items.map { item ->
                        productDao.getProductById(item.productId).map { entity ->
                            entity?.toDomain()
                        }
                    },
                ) { products -> products.filterNotNull() }
            }
        }.flowOn(Dispatchers.IO)

    override fun isInWishlist(productId: String): Flow<Boolean> =
        wishlistDao.isInWishlist(productId).flowOn(Dispatchers.IO)

    override suspend fun addToWishlist(productId: String) {
        wishlistDao.addToWishlist(WishlistEntity(productId = productId))
    }

    override suspend fun removeFromWishlist(productId: String) {
        wishlistDao.removeFromWishlist(productId)
    }
}
