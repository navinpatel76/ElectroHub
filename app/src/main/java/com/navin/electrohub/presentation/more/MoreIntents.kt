package com.navin.electrohub.presentation.more

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.navin.electrohub.domain.model.StoreInfo
import com.navin.electrohub.util.IntentUtils

object MoreIntents {

    fun dialPhone(context: Context, phoneNumber: String) {
        IntentUtils.dialPhone(context, phoneNumber)
    }

    fun openWhatsApp(
        context: Context,
        whatsappNumber: String,
        message: String = "Hi, I have a question about ElectroHub.",
    ) {
        IntentUtils.openWhatsApp(context, whatsappNumber, message)
    }

    fun composeEmail(context: Context, email: String, subject: String = "ElectroHub Enquiry") {
        if (email.isBlank()) return
        val uri = Uri.parse("mailto:$email?subject=${Uri.encode(subject)}")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_SENDTO, uri))
        }
    }

    fun openDirections(context: Context, storeInfo: StoreInfo) {
        IntentUtils.openDirections(
            context = context,
            latitude = storeInfo.mapLatitude,
            longitude = storeInfo.mapLongitude,
            label = storeInfo.storeName,
        )
    }

    fun openGoogleMaps(context: Context, storeInfo: StoreInfo) {
        val latitude = storeInfo.mapLatitude
        val longitude = storeInfo.mapLongitude
        val label = Uri.encode(storeInfo.storeName)
        val uri = Uri.parse(
            "https://www.google.com/maps/search/?api=1&query=$latitude,$longitude($label)",
        )
        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
    }

    fun openSocialLink(context: Context, url: String) {
        if (url.isBlank()) return
        val normalized = if (url.startsWith("http")) url else "https://$url"
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(normalized)))
    }

    fun shareText(context: Context, title: String, text: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun shareApp(context: Context, appName: String = "ElectroHub") {
        shareText(
            context = context,
            title = "Share $appName",
            text = "Check out $appName — browse electronics and visit our store! " +
                "https://play.google.com/store/apps/details?id=com.navin.electrohub",
        )
    }

    fun rateApp(context: Context, packageName: String = "com.navin.electrohub") {
        val marketUri = Uri.parse("market://details?id=$packageName")
        val intent = Intent(Intent.ACTION_VIEW, marketUri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }.onFailure {
            val webUri = Uri.parse("https://play.google.com/store/apps/details?id=$packageName")
            context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    fun openPrivacyPolicy(context: Context, url: String) {
        if (url.isBlank()) return
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }
}
