package com.navin.electrohub.presentation.productlist

import com.navin.electrohub.domain.model.SortOption

fun SortOption.displayLabel(): String = when (this) {
    SortOption.PRICE_LOW_HIGH -> "Price: Low to High"
    SortOption.PRICE_HIGH_LOW -> "Price: High to Low"
    SortOption.NEWEST -> "Newest First"
    SortOption.POPULAR -> "Most Popular"
    SortOption.RATING -> "Highest Rated"
}

val sortOptions = SortOption.entries.toList()
