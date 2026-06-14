package com.navin.electrohub.domain.usecase.wishlist

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWishlistProductsUseCase @Inject constructor(
    private val wishlistRepository: WishlistRepository,
) {
    operator fun invoke(): Flow<List<Product>> =
        wishlistRepository.getWishlistProducts()
}
