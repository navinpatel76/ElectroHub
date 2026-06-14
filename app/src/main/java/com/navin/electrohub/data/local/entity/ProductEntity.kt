package com.navin.electrohub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val name: String,
    val brand: String,
    val categoryId: String,
    val categoryName: String,
    val price: Double,
    val originalPrice: Double?,
    val description: String,
    val specifications: Map<String, String>,
    val images: List<String>,
    val thumbnailUrl: String,
    val stockStatus: String,
    val rating: Float,
    val reviewCount: Int,
    val isFeatured: Boolean,
    val isNewArrival: Boolean,
    val tags: List<String>,
    val createdAt: Long,
    val updatedAt: Long,
    val cachedAt: Long = System.currentTimeMillis(),
)
