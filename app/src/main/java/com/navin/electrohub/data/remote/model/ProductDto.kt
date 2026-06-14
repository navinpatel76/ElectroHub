package com.navin.electrohub.data.remote.model

import com.google.firebase.firestore.PropertyName
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StockStatus
import com.navin.electrohub.data.util.CatalogImageResolver

data class ProductDto(
    @get:PropertyName("id") @set:PropertyName("id")
    var id: String = "",
    @get:PropertyName("name") @set:PropertyName("name")
    var name: String = "",
    @get:PropertyName("brand") @set:PropertyName("brand")
    var brand: String = "",
    @get:PropertyName("categoryId") @set:PropertyName("categoryId")
    var categoryId: String = "",
    @get:PropertyName("categoryName") @set:PropertyName("categoryName")
    var categoryName: String = "",
    @get:PropertyName("price") @set:PropertyName("price")
    var price: Double = 0.0,
    @get:PropertyName("originalPrice") @set:PropertyName("originalPrice")
    var originalPrice: Double? = null,
    @get:PropertyName("description") @set:PropertyName("description")
    var description: String = "",
    @get:PropertyName("specifications") @set:PropertyName("specifications")
    var specifications: Map<String, String> = emptyMap(),
    @get:PropertyName("images") @set:PropertyName("images")
    var images: List<String> = emptyList(),
    @get:PropertyName("thumbnailUrl") @set:PropertyName("thumbnailUrl")
    var thumbnailUrl: String = "",
    @get:PropertyName("stockStatus") @set:PropertyName("stockStatus")
    var stockStatus: String = StockStatus.IN_STOCK.name,
    @get:PropertyName("rating") @set:PropertyName("rating")
    var rating: Float = 0f,
    @get:PropertyName("reviewCount") @set:PropertyName("reviewCount")
    var reviewCount: Int = 0,
    @get:PropertyName("isFeatured") @set:PropertyName("isFeatured")
    var isFeatured: Boolean = false,
    @get:PropertyName("isNewArrival") @set:PropertyName("isNewArrival")
    var isNewArrival: Boolean = false,
    @get:PropertyName("tags") @set:PropertyName("tags")
    var tags: List<String> = emptyList(),
    @get:PropertyName("createdAt") @set:PropertyName("createdAt")
    var createdAt: Long = 0L,
    @get:PropertyName("updatedAt") @set:PropertyName("updatedAt")
    var updatedAt: Long = 0L,
)

fun ProductDto.toDomain(): Product {
    val resolvedImages = CatalogImageResolver.productGallery(
        productId = id,
        categoryId = categoryId,
        thumbnailUrl = thumbnailUrl,
        images = images,
    )
    val resolvedThumbnail = CatalogImageResolver.productThumbnail(
        productId = id,
        categoryId = categoryId,
        thumbnailUrl = thumbnailUrl,
        images = resolvedImages,
    )
    val resolvedStockStatus = runCatching { StockStatus.valueOf(stockStatus) }
        .getOrDefault(StockStatus.IN_STOCK)

    return Product(
        id = id,
        name = name,
        brand = brand,
        categoryId = categoryId,
        categoryName = categoryName,
        price = price,
        originalPrice = originalPrice,
        description = description,
        specifications = specifications,
        images = resolvedImages,
        thumbnailUrl = resolvedThumbnail,
        stockStatus = resolvedStockStatus,
        rating = rating,
        reviewCount = reviewCount,
        isFeatured = isFeatured,
        isNewArrival = isNewArrival,
        tags = tags,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
}
