package com.navin.electrohub.domain.model

data class Product(
    val id: String,
    val name: String,
    val brand: String,
    val categoryId: String,
    val categoryName: String,
    val price: Double,
    val originalPrice: Double? = null,
    val description: String,
    val specifications: Map<String, String> = emptyMap(),
    val images: List<String> = emptyList(),
    val thumbnailUrl: String,
    val stockStatus: StockStatus = StockStatus.IN_STOCK,
    val rating: Float = 0f,
    val reviewCount: Int = 0,
    val isFeatured: Boolean = false,
    val isNewArrival: Boolean = false,
    val tags: List<String> = emptyList(),
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L,
) {
    val discountPercent: Int?
        get() = if (originalPrice != null && originalPrice > price) {
            ((originalPrice - price) / originalPrice * 100).toInt()
        } else {
            null
        }

    val isOnSale: Boolean
        get() = (discountPercent ?: 0) > 0

    val isAvailable: Boolean
        get() = stockStatus == StockStatus.IN_STOCK || stockStatus == StockStatus.FEW_LEFT
}
