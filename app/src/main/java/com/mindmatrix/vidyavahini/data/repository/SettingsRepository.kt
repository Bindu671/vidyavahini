package com.mindmatrix.vidyavahini.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("vidya_settings")

class SettingsRepository(private val context: Context) {
    private val languageKey = stringPreferencesKey("language")
    private val darkModeKey = booleanPreferencesKey("dark_mode")

    val language = context.dataStore.data.map { it[languageKey].orEmpty() }
    val darkMode = context.dataStore.data.map { it[darkModeKey] ?: false }

    suspend fun setLanguage(language: String) {
        context.dataStore.edit { it[languageKey] = language }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[darkModeKey] = enabled }
    }
}
