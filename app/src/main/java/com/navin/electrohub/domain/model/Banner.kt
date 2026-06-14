package com.navin.electrohub.domain.model

data class Banner(
    val id: String,
    val imageUrl: String,
    val title: String,
    val linkType: String,
    val linkId: String? = null,
    val displayOrder: Int = 0,
) {
    companion object {
        const val LINK_TYPE_CATEGORY = "category"
        const val LINK_TYPE_PRODUCT = "product"
        const val LINK_TYPE_NONE = "none"
    }

    val hasLink: Boolean
        get() = linkType != LINK_TYPE_NONE && !linkId.isNullOrBlank()
}
