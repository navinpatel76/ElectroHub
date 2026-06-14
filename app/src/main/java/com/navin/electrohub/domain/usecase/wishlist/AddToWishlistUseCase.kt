package com.navin.electrohub.domain.usecase.wishlist

import com.navin.electrohub.domain.repository.WishlistRepository
import javax.inject.Inject

class AddToWishlistUseCase @Inject constructor(
    private val wishlistRepository: WishlistRepository,
) {
    suspend operator fun invoke(productId: String) {
        wishlistRepository.addToWishlist(productId)
    }
}
