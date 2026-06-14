package com.navin.electrohub.data.local.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val recentSearches: Flow<List<String>> = dataStore.data.map { prefs ->
        prefs[KEY_RECENT_SEARCHES]
            ?.split(DELIMITER)
            ?.filter { it.isNotBlank() }
            ?: emptyList()
    }

    suspend fun addRecentSearch(query: String) {
        val trimmed = query.trim()
        if (trimmed.length < 2) return

        dataStore.edit { prefs ->
            val current = prefs[KEY_RECENT_SEARCHES]
                ?.split(DELIMITER)
                ?.filter { it.isNotBlank() }
                ?: emptyList()

            val updated = listOf(trimmed) +
                current.filterNot { it.equals(trimmed, ignoreCase = true) }
            prefs[KEY_RECENT_SEARCHES] = updated.take(MAX_RECENT_SEARCHES).joinToString(DELIMITER)
        }
    }

    suspend fun removeRecentSearch(query: String) {
        dataStore.edit { prefs ->
            val current = prefs[KEY_RECENT_SEARCHES]
                ?.split(DELIMITER)
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val updated = current.filterNot { it.equals(query, ignoreCase = true) }
            if (updated.isEmpty()) {
                prefs.remove(KEY_RECENT_SEARCHES)
            } else {
                prefs[KEY_RECENT_SEARCHES] = updated.joinToString(DELIMITER)
            }
        }
    }

    suspend fun clearRecentSearches() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_RECENT_SEARCHES)
        }
    }

    companion object {
        private val KEY_RECENT_SEARCHES = stringPreferencesKey("recent_searches")
        private const val DELIMITER = "\u001E"
        const val MAX_RECENT_SEARCHES = 5
    }
}
