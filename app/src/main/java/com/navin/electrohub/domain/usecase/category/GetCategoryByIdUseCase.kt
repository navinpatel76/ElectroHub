package com.navin.electrohub.domain.usecase.category

import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.domain.repository.CategoryRepository
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCategoryByIdUseCase @Inject constructor(
    private val categoryRepository: CategoryRepository,
) {
    operator fun invoke(categoryId: String): Flow<AppResult<Category>> =
        categoryRepository.getCategoryById(categoryId)
}
