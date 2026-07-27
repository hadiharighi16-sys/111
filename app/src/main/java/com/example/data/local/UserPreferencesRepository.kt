package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "vibeat_settings")

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_THEME = booleanPreferencesKey("dynamic_theme")
        val CROSSFADE_SECONDS = intPreferencesKey("crossfade_seconds")
        val GAPLESS_PLAYBACK = booleanPreferencesKey("gapless_playback")
        val LOUDNESS_NORMALIZATION = booleanPreferencesKey("loudness_normalization")
        val EQUALIZER_PRESET = intPreferencesKey("equalizer_preset")
        val EQUALIZER_BANDS = stringPreferencesKey("equalizer_bands")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val LAST_SONG_ID = longPreferencesKey("last_song_id")
        val LAST_POSITION_MS = longPreferencesKey("last_position_ms")
    }

    val themeMode: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.THEME_MODE] ?: "DARK"
    }

    val dynamicThemeEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.DYNAMIC_THEME] ?: true
    }

    val crossfadeSeconds: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.CROSSFADE_SECONDS] ?: 3
    }

    val gaplessPlayback: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.GAPLESS_PLAYBACK] ?: true
    }

    val loudnessNormalization: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.LOUDNESS_NORMALIZATION] ?: true
    }

    val equalizerPreset: Flow<Int> = context.dataStore.data.map { prefs ->
        prefs[Keys.EQUALIZER_PRESET] ?: 0
    }

    val equalizerBands: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.EQUALIZER_BANDS] ?: "0,0,0,0,0"
    }

    val appLanguage: Flow<String> = context.dataStore.data.map { prefs ->
        prefs[Keys.APP_LANGUAGE] ?: "system"
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { prefs -> prefs[Keys.THEME_MODE] = mode }
    }

    suspend fun setDynamicThemeEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.DYNAMIC_THEME] = enabled }
    }

    suspend fun setCrossfadeSeconds(seconds: Int) {
        context.dataStore.edit { prefs -> prefs[Keys.CROSSFADE_SECONDS] = seconds }
    }

    suspend fun setGaplessPlayback(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.GAPLESS_PLAYBACK] = enabled }
    }

    suspend fun setLoudnessNormalization(enabled: Boolean) {
        context.dataStore.edit { prefs -> prefs[Keys.LOUDNESS_NORMALIZATION] = enabled }
    }

    suspend fun setEqualizerPreset(presetId: Int) {
        context.dataStore.edit { prefs -> prefs[Keys.EQUALIZER_PRESET] = presetId }
    }

    suspend fun setEqualizerBands(bandsCsv: String) {
        context.dataStore.edit { prefs -> prefs[Keys.EQUALIZER_BANDS] = bandsCsv }
    }

    suspend fun setAppLanguage(langCode: String) {
        context.dataStore.edit { prefs -> prefs[Keys.APP_LANGUAGE] = langCode }
    }

    suspend fun saveLastState(songId: Long, positionMs: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LAST_SONG_ID] = songId
            prefs[Keys.LAST_POSITION_MS] = positionMs
        }
    }
}
