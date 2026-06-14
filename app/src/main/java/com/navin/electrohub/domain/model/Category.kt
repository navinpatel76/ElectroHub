package com.navin.electrohub.domain.model

data class Category(
    val id: String,
    val name: String,
    val iconUrl: String,
    val bannerUrl: String? = null,
    val displayOrder: Int = 0,
    val productCount: Int = 0,
)
