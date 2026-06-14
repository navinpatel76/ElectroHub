package com.navin.electrohub.domain.repository

import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {
    fun getCategories(): Flow<AppResult<List<Category>>>
    fun getCategoryById(categoryId: String): Flow<AppResult<Category>>
    suspend fun refreshCategories()
}
