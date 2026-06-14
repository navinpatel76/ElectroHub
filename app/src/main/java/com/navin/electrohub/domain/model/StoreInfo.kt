package com.navin.electrohub.domain.model

data class StoreInfo(
    val storeName: String,
    val storeAddress: String,
    val phoneNumber: String,
    val whatsappNumber: String,
    val email: String,
    val storeHours: String,
    val mapLatitude: Double = 0.0,
    val mapLongitude: Double = 0.0,
    val socialLinks: Map<String, String> = emptyMap(),
)
