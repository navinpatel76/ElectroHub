package com.navin.electrohub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val iconUrl: String,
    val bannerUrl: String?,
    val displayOrder: Int,
    val productCount: Int,
    val cachedAt: Long = System.currentTimeMillis(),
)
