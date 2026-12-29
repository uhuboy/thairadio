package com.voidfullstack.thairadio.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.radioPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "thai_radio_prefs"
)

class RadioPreferencesRepository(private val context: Context) {

    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_station_ids")
        val RECENT_IDS = stringPreferencesKey("recent_station_ids")
        val LAST_PLAYED_ID = stringPreferencesKey("last_played_station_id")
    }

    val favoriteIds: Flow<Set<String>> = context.radioPreferencesDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS] ?: emptySet()
    }

    val recentIds: Flow<List<String>> = context.radioPreferencesDataStore.data.map { prefs ->
        val raw = prefs[Keys.RECENT_IDS].orEmpty()
        if (raw.isBlank()) emptyList() else raw.split(",").filter { it.isNotBlank() }
    }

    val lastPlayedId: Flow<String?> = context.radioPreferencesDataStore.data.map { prefs ->
        prefs[Keys.LAST_PLAYED_ID]
    }

    suspend fun toggleFavorite(stationId: String) {
        context.radioPreferencesDataStore.edit { prefs ->
            val current = prefs[Keys.FAVORITE_IDS] ?: emptySet()
            prefs[Keys.FAVORITE_IDS] = if (stationId in current) {
                current - stationId
            } else {
                current + stationId
            }
        }
    }

    suspend fun recordRecent(stationId: String) {
        context.radioPreferencesDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_IDS]
                .orEmpty()
                .split(",")
                .filter { it.isNotBlank() && it != stationId }
            val updated = (listOf(stationId) + current).take(MAX_RECENTS)
            prefs[Keys.RECENT_IDS] = updated.joinToString(",")
            prefs[Keys.LAST_PLAYED_ID] = stationId
        }
    }

    companion object {
        private const val MAX_RECENTS = 10
    }
}
