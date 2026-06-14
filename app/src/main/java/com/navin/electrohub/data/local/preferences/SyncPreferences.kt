package com.navin.electrohub.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SyncPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    suspend fun getLastSyncTime(): Long =
        dataStore.data.map { prefs -> prefs[KEY_LAST_SYNC_TIME] ?: 0L }.first()

    suspend fun setLastSyncTime(timestampMillis: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_SYNC_TIME] = timestampMillis
        }
    }

    suspend fun isFirstLaunch(): Boolean =
        dataStore.data.map { prefs -> prefs[KEY_IS_FIRST_LAUNCH] ?: true }.first()

    suspend fun setFirstLaunchComplete() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_FIRST_LAUNCH] = false
        }
    }

    companion object {
        private val KEY_LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
        private val KEY_IS_FIRST_LAUNCH = booleanPreferencesKey("is_first_launch")
        const val SYNC_INTERVAL_MS = 6 * 60 * 60 * 1000L
    }
}
