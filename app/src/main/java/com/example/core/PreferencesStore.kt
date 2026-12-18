package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.studyPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "study_ai_prefs")

data class LocalAppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val voiceSpeed: Float = 1.0f,
    val voiceMuted: Boolean = false,
    val lastChapterId: String = "c10_math_1"
)

class PreferencesStore(private val context: Context) {
    private val themeModeKey = stringPreferencesKey("theme_mode")
    private val voiceSpeedKey = floatPreferencesKey("voice_speed")
    private val voiceMutedKey = booleanPreferencesKey("voice_muted")
    private val lastChapterIdKey = stringPreferencesKey("last_chapter_id")

    val settingsFlow: Flow<LocalAppSettings> = context.studyPrefsDataStore.data.map { prefs ->
        val mode = ThemeMode.entries.firstOrNull { it.name == prefs[themeModeKey] } ?: ThemeMode.SYSTEM
        LocalAppSettings(
            themeMode = mode,
            voiceSpeed = (prefs[voiceSpeedKey] ?: 1.0f).coerceIn(0.75f, 1.5f),
            voiceMuted = prefs[voiceMutedKey] ?: false,
            lastChapterId = prefs[lastChapterIdKey] ?: "c10_math_1"
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.studyPrefsDataStore.edit { it[themeModeKey] = mode.name }
    }

    suspend fun setVoiceSpeed(speed: Float) {
        context.studyPrefsDataStore.edit { it[voiceSpeedKey] = speed.coerceIn(0.75f, 1.5f) }
    }

    suspend fun setVoiceMuted(muted: Boolean) {
        context.studyPrefsDataStore.edit { it[voiceMutedKey] = muted }
    }

    suspend fun setLastChapterId(chapterId: String) {
        context.studyPrefsDataStore.edit { it[lastChapterIdKey] = chapterId }
    }
}
