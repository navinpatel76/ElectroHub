package com.navin.electrohub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "banners")
data class BannerEntity(
    @PrimaryKey val id: String,
    val imageUrl: String,
    val title: String,
    val linkType: String,
    val linkId: String?,
    val displayOrder: Int,
    val cachedAt: Long = System.currentTimeMillis(),
)
