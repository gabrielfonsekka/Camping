package com.example.game

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.campingDataStore by preferencesDataStore(name = "camping_settings")

class CampingPreferences(private val context: Context) {
    private val keyQuickTapPlay = booleanPreferencesKey("quick_tap_play")

    val quickTapPlayFlow: Flow<Boolean> = context.campingDataStore.data.map { prefs ->
        prefs[keyQuickTapPlay] ?: false
    }

    suspend fun setQuickTapPlay(enabled: Boolean) {
        context.campingDataStore.edit { prefs ->
            prefs[keyQuickTapPlay] = enabled
        }
    }
}
