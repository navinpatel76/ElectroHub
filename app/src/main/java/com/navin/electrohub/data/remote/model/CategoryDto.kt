package com.navin.electrohub.data.remote.model

import com.google.firebase.firestore.PropertyName
import com.navin.electrohub.domain.model.Category
import com.navin.electrohub.data.util.CatalogImageResolver

data class CategoryDto(
    @get:PropertyName("id") @set:PropertyName("id")
    var id: String = "",
    @get:PropertyName("name") @set:PropertyName("name")
    var name: String = "",
    @get:PropertyName("iconUrl") @set:PropertyName("iconUrl")
    var iconUrl: String = "",
    @get:PropertyName("bannerUrl") @set:PropertyName("bannerUrl")
    var bannerUrl: String? = null,
    @get:PropertyName("displayOrder") @set:PropertyName("displayOrder")
    var displayOrder: Int = 0,
    @get:PropertyName("productCount") @set:PropertyName("productCount")
    var productCount: Int = 0,
)

fun CategoryDto.toDomain(): Category = Category(
    id = id,
    name = name,
    iconUrl = CatalogImageResolver.categoryIcon(id, iconUrl),
    bannerUrl = CatalogImageResolver.categoryBanner(id, bannerUrl, iconUrl),
    displayOrder = displayOrder,
    productCount = productCount,
)
