package com.navin.electrohub.data.remote.model

import com.navin.electrohub.domain.model.StoreInfo

data class StoreInfoDto(
    val storeName: String = "ElectroHub",
    val storeAddress: String = "",
    val phoneNumber: String = "",
    val whatsappNumber: String = "",
    val email: String = "",
    val storeHours: String = "",
    val mapLatitude: Double = 0.0,
    val mapLongitude: Double = 0.0,
    val socialLinks: Map<String, String> = emptyMap(),
)

fun StoreInfoDto.toDomain(): StoreInfo = StoreInfo(
    storeName = storeName,
    storeAddress = storeAddress,
    phoneNumber = phoneNumber,
    whatsappNumber = whatsappNumber,
    email = email,
    storeHours = storeHours,
    mapLatitude = mapLatitude,
    mapLongitude = mapLongitude,
    socialLinks = socialLinks,
)
