package com.navin.electrohub.data.repository

import com.navin.electrohub.data.local.dao.ProductDao
import com.navin.electrohub.data.local.mapper.toDomain
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.repository.ProductRepository
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.domain.util.success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao,
    private val catalogSyncCoordinator: CatalogSyncCoordinator,
) : ProductRepository {

    fun observeProducts(): Flow<List<Product>> =
        productDao.getAllProducts()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    fun observeFeaturedProducts(): Flow<List<Product>> =
        productDao.getFeaturedProducts()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    fun observeNewArrivals(): Flow<List<Product>> =
        productDao.getNewArrivals()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    fun observeProductsByCategory(categoryId: String): Flow<List<Product>> =
        productDao.getProductsByCategory(categoryId)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    fun observeProductById(productId: String): Flow<Product?> =
        productDao.getProductById(productId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    fun observeSearchProducts(query: String): Flow<List<Product>> =
        productDao.searchProducts(query)
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    suspend fun refreshCatalog(): Result<Unit> = withContext(Dispatchers.IO) {
        catalogSyncCoordinator.syncCatalog()
    }

    override fun getProducts(): Flow<AppResult<List<Product>>> =
        observeProducts()
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load products", it)) }

    override fun getProductsByCategory(categoryId: String): Flow<AppResult<List<Product>>> =
        observeProductsByCategory(categoryId)
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load category products", it)) }

    override fun getFeaturedProducts(): Flow<AppResult<List<Product>>> =
        observeFeaturedProducts()
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load featured products", it)) }

    override fun getNewArrivals(): Flow<AppResult<List<Product>>> =
        observeNewArrivals()
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load new arrivals", it)) }

    override fun getProductById(productId: String): Flow<AppResult<Product>> =
        observeProductById(productId)
            .map { product ->
                if (product != null) success(product)
                else AppResult.Error("Product not found")
            }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load product", it)) }

    override fun searchProducts(query: String): Flow<AppResult<List<Product>>> =
        observeSearchProducts(query)
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Search failed", it)) }

    override suspend fun refreshProducts() {
        refreshCatalog().getOrThrow()
    }
}
