package com.navin.electrohub.domain.usecase.product

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.SortOption
import javax.inject.Inject

class SortProductsUseCase @Inject constructor() {

    operator fun invoke(products: List<Product>, sortOption: SortOption): List<Product> =
        when (sortOption) {
            SortOption.PRICE_LOW_HIGH -> products.sortedBy { it.price }
            SortOption.PRICE_HIGH_LOW -> products.sortedByDescending { it.price }
            SortOption.NEWEST -> products.sortedByDescending { it.createdAt }
            SortOption.POPULAR -> products.sortedByDescending { it.reviewCount }
            SortOption.RATING -> products.sortedByDescending { it.rating }
        }
}
