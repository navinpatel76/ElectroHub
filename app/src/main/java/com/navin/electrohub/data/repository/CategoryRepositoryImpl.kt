package com.navin.electrohub.data.repository

import com.navin.electrohub.data.local.dao.CategoryDao
import com.navin.electrohub.data.local.mapper.toDomain
import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.domain.repository.CategoryRepository
import com.navin.electrohub.domain.util.AppResult
import com.navin.electrohub.domain.util.success
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val catalogSyncCoordinator: CatalogSyncCoordinator,
) : CategoryRepository {

    /** Room is the single source of truth. */
    fun observeCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories()
            .map { entities -> entities.map { it.toDomain() } }
            .flowOn(Dispatchers.IO)

    fun observeCategoryById(categoryId: String): Flow<Category?> =
        categoryDao.getCategoryById(categoryId)
            .map { it?.toDomain() }
            .flowOn(Dispatchers.IO)

    // ── Domain interface ─────────────────────────────────────────────────────

    override fun getCategories(): Flow<AppResult<List<Category>>> =
        observeCategories()
            .map { success(it) }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load categories", it)) }

    override fun getCategoryById(categoryId: String): Flow<AppResult<Category>> =
        observeCategoryById(categoryId)
            .map { category ->
                if (category != null) success(category)
                else AppResult.Error("Category not found")
            }
            .catch { emit(AppResult.Error(it.message ?: "Failed to load category", it)) }

    override suspend fun refreshCategories() {
        catalogSyncCoordinator.syncCatalog().getOrThrow()
    }
}
