package com.navin.electrohub.domain.usecase.wishlist

import com.navin.electrohub.domain.model.WishlistItem
import com.navin.electrohub.domain.repository.WishlistRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetWishlistUseCase @Inject constructor(
    private val wishlistRepository: WishlistRepository,
) {
    operator fun invoke(): Flow<List<WishlistItem>> =
        wishlistRepository.getWishlist()
}
