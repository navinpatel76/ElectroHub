package com.navin.electrohub.domain.usecase.product

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.repository.ProductRepository
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetProductsByCategoryUseCase @Inject constructor(
    private val productRepository: ProductRepository,
) {
    operator fun invoke(categoryId: String): Flow<AppResult<List<Product>>> =
        productRepository.getProductsByCategory(categoryId)
}
