package com.navin.electrohub.presentation.productdetail

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StoreInfo

data class ProductDetailUiState(
    val product: Product? = null,
    val isInWishlist: Boolean = false,
    val relatedProducts: List<Product> = emptyList(),
    val selectedImageIndex: Int = 0,
    val isLoading: Boolean = true,
    val error: String? = null,
    val storeInfo: StoreInfo? = null,
    val isEnquirySubmitting: Boolean = false,
    val isEnquirySuccess: Boolean = false,
    val enquiryError: String? = null,
    val isNotifySubscribed: Boolean = false,
    val notifyMessage: String? = null,
)
