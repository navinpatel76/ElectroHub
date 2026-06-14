package com.navin.electrohub.domain.usecase.recent

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.repository.ProductRepository
import com.navin.electrohub.domain.repository.RecentlyViewedRepository
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetRecentlyViewedProductsUseCase @Inject constructor(
    private val recentlyViewedRepository: RecentlyViewedRepository,
    private val productRepository: ProductRepository,
) {
    operator fun invoke(): Flow<List<Product>> =
        recentlyViewedRepository.getRecentlyViewed().flatMapLatest { items ->
            if (items.isEmpty()) {
                flowOf(emptyList())
            } else {
                combine(
                    items.map { recent ->
                        productRepository.getProductById(recent.productId).map { result ->
                            when (result) {
                                is AppResult.Success -> result.data
                                else -> null
                            }
                        }
                    },
                ) { products -> products.filterNotNull() }
            }
        }
}
