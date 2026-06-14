package com.navin.electrohub.presentation.more

import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StoreInfo

data class MoreUiState(
    val storeInfo: StoreInfo? = null,
    val recentlyViewed: List<Product> = emptyList(),
    val lastSyncTime: Long = 0L,
    val isRefreshing: Boolean = false,
    val appVersion: String = "",
    val privacyPolicyUrl: String = "",
    val mapsApiKeyConfigured: Boolean = false,
    val refreshMessage: String? = null,
)
