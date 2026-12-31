package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.themeDataStore by preferencesDataStore(name = "ict_preferences")

class ThemePreferences(private val context: Context) {
    private val themeIndexKey = intPreferencesKey("theme_index")

    val themeIndexFlow: Flow<Int> = context.themeDataStore.data.map { prefs ->
        prefs[themeIndexKey] ?: 0
    }

    suspend fun setThemeIndex(index: Int) {
        context.themeDataStore.edit { prefs ->
            prefs[themeIndexKey] = index.coerceIn(0, 15)
        }
    }
}
