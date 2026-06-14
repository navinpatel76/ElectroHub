package com.navin.electrohub.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast

object IntentUtils {

    fun dialPhone(context: Context, phoneNumber: String) {
        val sanitized = phoneNumber.filter { it.isDigit() || it == '+' }
        if (sanitized.isBlank()) {
            Toast.makeText(context, "Phone number not available", Toast.LENGTH_SHORT).show()
            return
        }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$sanitized"))
        runCatching { context.startActivity(intent) }.onFailure {
            Toast.makeText(context, "Unable to open dialer", Toast.LENGTH_SHORT).show()
        }
    }

    fun openWhatsApp(
        context: Context,
        whatsappNumber: String,
        message: String,
    ) {
        val phoneDigits = whatsappNumber.filter { it.isDigit() }
        if (phoneDigits.isBlank()) {
            Toast.makeText(context, "WhatsApp number not available", Toast.LENGTH_SHORT).show()
            return
        }

        val encodedMessage = Uri.encode(message)
        val appUri = Uri.parse("https://wa.me/$phoneDigits?text=$encodedMessage")
        val appIntent = Intent(Intent.ACTION_VIEW, appUri).apply {
            setPackage("com.whatsapp")
        }

        if (runCatching { context.startActivity(appIntent) }.isSuccess) return

        val webUri = Uri.parse("https://web.whatsapp.com/send?phone=$phoneDigits&text=$encodedMessage")
        val webIntent = Intent(Intent.ACTION_VIEW, webUri)
        runCatching { context.startActivity(webIntent) }.onFailure {
            runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, appUri)) }.onFailure {
                Toast.makeText(context, "Unable to open WhatsApp", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openDirections(context: Context, latitude: Double, longitude: Double, label: String) {
        if (latitude == 0.0 && longitude == 0.0) {
            Toast.makeText(context, "Store location not configured", Toast.LENGTH_SHORT).show()
            return
        }
        val encodedLabel = Uri.encode(label)
        val uri = Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
        runCatching {
            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
        }.onFailure {
            Toast.makeText(context, "Unable to open maps", Toast.LENGTH_SHORT).show()
        }
    }
}
