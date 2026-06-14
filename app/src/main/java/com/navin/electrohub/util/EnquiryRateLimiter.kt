package com.navin.electrohub.util

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnquiryRateLimiter @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    suspend fun canSubmitEnquiry(): Boolean {
        val prefs = dataStore.data.first()
        val timestamps = prefs[ENQUIRY_TIMESTAMPS_KEY]
            ?.split(",")
            ?.mapNotNull { it.toLongOrNull() }
            ?: emptyList()

        val now = System.currentTimeMillis()
        val recentCount = timestamps.count { (now - it) < COOLDOWN_MS }

        return recentCount < MAX_ENQUIRIES_PER_HOUR
    }

    suspend fun recordEnquiry() {
        val now = System.currentTimeMillis()
        dataStore.edit { prefs ->
            val existing = prefs[ENQUIRY_TIMESTAMPS_KEY]
                ?.split(",")
                ?.mapNotNull { it.toLongOrNull() }
                ?: emptyList()

            val pruned = existing.filter { (now - it) < COOLDOWN_MS }
            val updated = (pruned + now).joinToString(",")
            prefs[ENQUIRY_TIMESTAMPS_KEY] = updated
        }
    }

    companion object {
        const val MAX_ENQUIRIES_PER_HOUR = 5
        const val COOLDOWN_MS = 60 * 60 * 1000L
        const val RATE_LIMIT_MESSAGE =
            "Too many enquiries. Please try again later or call us directly."

        private val ENQUIRY_TIMESTAMPS_KEY = stringPreferencesKey("enquiry_timestamps")
    }
}
