package com.navin.electrohub.domain.usecase.product

import com.navin.electrohub.domain.repository.ProductRepository
import com.navin.electrohub.domain.repository.StoreRepository
import com.navin.electrohub.domain.util.AppResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class RefreshCatalogUseCase @Inject constructor(
    private val productRepository: ProductRepository,
    private val storeRepository: StoreRepository,
) {
    suspend operator fun invoke(): AppResult<Unit> = withContext(Dispatchers.IO) {
        try {
            productRepository.refreshProducts()
            storeRepository.refreshStoreInfo()
            AppResult.Success(Unit)
        } catch (e: Exception) {
            AppResult.Error(
                message = e.message ?: "Failed to refresh catalog",
                cause = e,
            )
        }
    }
}
