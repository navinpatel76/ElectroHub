package com.navin.electrohub.presentation.productdetail

import android.content.Context
import com.navin.electrohub.domain.model.Product
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.util.IntentUtils
import java.util.Locale

object ProductDetailIntents {

    fun dialStorePhone(context: Context, phoneNumber: String) {
        IntentUtils.dialPhone(context, phoneNumber)
    }

    fun openWhatsAppEnquiry(
        context: Context,
        whatsappNumber: String,
        product: Product,
    ) {
        val message = "Hi, I'm interested in ${product.name} " +
            "(${formatPrice(product.price)}). Is it available?"
        IntentUtils.openWhatsApp(context, whatsappNumber, message)
    }

    fun openStoreDirections(context: Context, storeInfo: StoreInfo) {
        IntentUtils.openDirections(
            context = context,
            latitude = storeInfo.mapLatitude,
            longitude = storeInfo.mapLongitude,
            label = storeInfo.storeName,
        )
    }

    private fun formatPrice(price: Double): String =
        "₹${String.format(Locale("en", "IN"), "%,.0f", price)}"
}
