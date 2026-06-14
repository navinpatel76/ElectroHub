package com.navin.electrohub.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotifyMePreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    fun observeProductIds(): Flow<Set<String>> =
        dataStore.data.map { prefs ->
            prefs[KEY_NOTIFY_PRODUCT_IDS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toSet()
                ?: emptySet()
        }

    suspend fun isSubscribed(productId: String): Boolean =
        observeProductIds().first().contains(productId)

    suspend fun toggleNotify(productId: String): Boolean {
        var nowSubscribed = false
        dataStore.edit { prefs ->
            val current = prefs[KEY_NOTIFY_PRODUCT_IDS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableSet()
                ?: mutableSetOf()

            nowSubscribed = if (productId in current) {
                current.remove(productId)
                false
            } else {
                current.add(productId)
                true
            }
            prefs[KEY_NOTIFY_PRODUCT_IDS] = current.joinToString(",")
        }
        return nowSubscribed
    }

    companion object {
        private val KEY_NOTIFY_PRODUCT_IDS = stringPreferencesKey("notify_me_product_ids")
    }
}
