package com.navin.electrohub.domain.usecase.recent

import com.navin.electrohub.domain.repository.RecentlyViewedRepository
import javax.inject.Inject

class AddRecentlyViewedUseCase @Inject constructor(
    private val recentlyViewedRepository: RecentlyViewedRepository,
) {
    suspend operator fun invoke(productId: String) {
        recentlyViewedRepository.addRecentlyViewed(productId)
    }
}
