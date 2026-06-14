package com.navin.electrohub.data.remote.model

import com.google.firebase.firestore.PropertyName
import com.navin.electrohub.domain.model.Banner
import com.navin.electrohub.data.util.CatalogImageResolver

data class BannerDto(
    @get:PropertyName("id") @set:PropertyName("id")
    var id: String = "",
    @get:PropertyName("imageUrl") @set:PropertyName("imageUrl")
    var imageUrl: String = "",
    @get:PropertyName("title") @set:PropertyName("title")
    var title: String = "",
    @get:PropertyName("linkType") @set:PropertyName("linkType")
    var linkType: String = Banner.LINK_TYPE_NONE,
    @get:PropertyName("linkId") @set:PropertyName("linkId")
    var linkId: String? = null,
    @get:PropertyName("displayOrder") @set:PropertyName("displayOrder")
    var displayOrder: Int = 0,
)

fun BannerDto.toDomain(): Banner = Banner(
    id = id,
    imageUrl = CatalogImageResolver.bannerImage(id, imageUrl),
    title = title,
    linkType = linkType,
    linkId = linkId,
    displayOrder = displayOrder,
)
