package com.navin.electrohub.data.local.mapper

import com.navin.electrohub.data.local.entity.BannerEntity
import com.navin.electrohub.data.local.entity.CategoryEntity
import com.navin.electrohub.data.local.entity.ProductEntity
import com.navin.electrohub.data.local.entity.RecentlyViewedEntity
import com.navin.electrohub.data.remote.model.BannerDto
import com.navin.electrohub.data.remote.model.CategoryDto
import com.navin.electrohub.data.remote.model.ProductDto
import com.navin.electrohub.data.remote.model.toDomain
import com.navin.electrohub.domain.model.Banner
import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.RecentlyViewed
import com.navin.electrohub.domain.model.StockStatus
import com.navin.electrohub.data.util.CatalogImageResolver

// ── Product ──────────────────────────────────────────────────────────────────

fun ProductEntity.toDomain(): Product = Product(
    id = id,
    name = name,
    brand = brand,
    categoryId = categoryId,
    categoryName = categoryName,
    price = price,
    originalPrice = originalPrice,
    description = description,
    specifications = specifications,
    images = CatalogImageResolver.productGallery(id, categoryId, thumbnailUrl, images),
    thumbnailUrl = CatalogImageResolver.productThumbnail(id, categoryId, thumbnailUrl, images),
    stockStatus = runCatching { StockStatus.valueOf(stockStatus) }
        .getOrDefault(StockStatus.IN_STOCK),
    rating = rating,
    reviewCount = reviewCount,
    isFeatured = isFeatured,
    isNewArrival = isNewArrival,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun Product.toEntity(): ProductEntity = ProductEntity(
    id = id,
    name = name,
    brand = brand,
    categoryId = categoryId,
    categoryName = categoryName,
    price = price,
    originalPrice = originalPrice,
    description = description,
    specifications = specifications,
    images = images,
    thumbnailUrl = thumbnailUrl,
    stockStatus = stockStatus.name,
    rating = rating,
    reviewCount = reviewCount,
    isFeatured = isFeatured,
    isNewArrival = isNewArrival,
    tags = tags,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun ProductDto.toEntity(): ProductEntity = toDomain().toEntity()

// ── Category ─────────────────────────────────────────────────────────────────

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    iconUrl = CatalogImageResolver.categoryIcon(id, iconUrl),
    bannerUrl = CatalogImageResolver.categoryBanner(id, bannerUrl, iconUrl),
    displayOrder = displayOrder,
    productCount = productCount,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    iconUrl = iconUrl,
    bannerUrl = bannerUrl,
    displayOrder = displayOrder,
    productCount = productCount,
)

fun CategoryDto.toEntity(): CategoryEntity = toDomain().toEntity()

// ── Banner ───────────────────────────────────────────────────────────────────

fun BannerEntity.toDomain(): Banner = Banner(
    id = id,
    imageUrl = CatalogImageResolver.bannerImage(id, imageUrl),
    title = title,
    linkType = linkType,
    linkId = linkId,
    displayOrder = displayOrder,
)

fun Banner.toEntity(): BannerEntity = BannerEntity(
    id = id,
    imageUrl = imageUrl,
    title = title,
    linkType = linkType,
    linkId = linkId,
    displayOrder = displayOrder,
)

fun BannerDto.toEntity(): BannerEntity = toDomain().toEntity()

// ── Recently Viewed ────────────────────────────────────────────────────────────

fun RecentlyViewedEntity.toDomain(): RecentlyViewed = RecentlyViewed(
    productId = productId,
    viewedAt = viewedAt,
)
