package com.navin.electrohub.domain.usecase.product

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.repository.ProductRepository
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchProductsUseCase @Inject constructor(
    private val productRepository: ProductRepository,
) {
    operator fun invoke(query: String): Flow<AppResult<List<Product>>> {
        val trimmedQuery = query.trim()
        if (trimmedQuery.isBlank()) {
            return kotlinx.coroutines.flow.flowOf(AppResult.Success(emptyList()))
        }
        return productRepository.searchProducts(trimmedQuery)
    }
}
