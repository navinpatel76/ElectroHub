package com.navin.electrohub.domain.model

data class Enquiry(
    val id: String = "",
    val productId: String,
    val productName: String,
    val customerName: String,
    val customerPhone: String,
    val message: String,
    val status: String = STATUS_NEW,
    val createdAt: Long = System.currentTimeMillis(),
) {
    companion object {
        const val STATUS_NEW = "new"
    }
}
