package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studioDataStore: DataStore<Preferences> by preferencesDataStore(name = "hur_studio_prefs")

data class StudioSettings(
    val themeMode: ThemeMode = ThemeMode.DARK,
    val creatorName: String = "Creator",
    val defaultPlatform: String = "YouTube Shorts",
    val defaultLanguage: String = "English",
    val exportQuality: String = "1080p"
)

class StudioPreferences(private val context: Context) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CREATOR_NAME = stringPreferencesKey("creator_name")
        val DEFAULT_PLATFORM = stringPreferencesKey("default_platform")
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val EXPORT_QUALITY = stringPreferencesKey("export_quality")
    }

    val settingsFlow: Flow<StudioSettings> = context.studioDataStore.data.map { prefs ->
        val theme = runCatching {
            ThemeMode.valueOf(prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name)
        }.getOrDefault(ThemeMode.DARK)
        StudioSettings(
            themeMode = theme,
            creatorName = prefs[Keys.CREATOR_NAME] ?: "Creator",
            defaultPlatform = prefs[Keys.DEFAULT_PLATFORM] ?: "YouTube Shorts",
            defaultLanguage = prefs[Keys.DEFAULT_LANGUAGE] ?: "English",
            exportQuality = prefs[Keys.EXPORT_QUALITY] ?: "1080p"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.studioDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCreatorName(name: String) {
        context.studioDataStore.edit { it[Keys.CREATOR_NAME] = name.ifBlank { "Creator" } }
    }

    suspend fun setDefaultPlatform(platform: String) {
        context.studioDataStore.edit { it[Keys.DEFAULT_PLATFORM] = platform }
    }

    suspend fun setDefaultLanguage(language: String) {
        context.studioDataStore.edit { it[Keys.DEFAULT_LANGUAGE] = language }
    }

    suspend fun setExportQuality(quality: String) {
        context.studioDataStore.edit { it[Keys.EXPORT_QUALITY] = quality }
    }
}
