package com.s.pirate.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class UserPreferences(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode")
    private val defaultFeedKey = intPreferencesKey("default_feed_index")

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[darkModeKey] ?: false
    }

    val defaultFeedIndex: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[defaultFeedKey] ?: 0
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[darkModeKey] = enabled
        }
    }

    suspend fun setDefaultFeedIndex(index: Int) {
        context.dataStore.edit { prefs ->
            prefs[defaultFeedKey] = index
        }
    }
}
