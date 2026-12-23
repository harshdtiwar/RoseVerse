package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.roseVerseDataStore: DataStore<Preferences> by preferencesDataStore(name = "roseverse_prefs")

data class RoseVersePrefs(
    val darkMode: Boolean = true,
    val reducedMotion: Boolean = false,
    val soundEnabled: Boolean = true, // Master audio toggle
    val uiSoundsEnabled: Boolean = true,
    val notificationSoundsEnabled: Boolean = true,
    val celebrationSoundsEnabled: Boolean = true,
    val uiVolume: Float = 0.8f,
    val notificationVolume: Float = 0.85f,
    val celebrationVolume: Float = 0.9f,
    val notificationsEnabled: Boolean = true,
    val preferredRole: String = "student",
    val lastOpenedHashtag: String = ""
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val UI_SOUNDS_ENABLED = booleanPreferencesKey("ui_sounds_enabled")
        val NOTIF_SOUNDS_ENABLED = booleanPreferencesKey("notification_sounds_enabled")
        val CELEB_SOUNDS_ENABLED = booleanPreferencesKey("celebration_sounds_enabled")
        val UI_VOLUME = floatPreferencesKey("ui_volume")
        val NOTIF_VOLUME = floatPreferencesKey("notification_volume")
        val CELEB_VOLUME = floatPreferencesKey("celebration_volume")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val PREFERRED_ROLE = stringPreferencesKey("preferred_role")
        val LAST_HASHTAG = stringPreferencesKey("last_hashtag")
    }

    val prefsFlow: Flow<RoseVersePrefs> = context.roseVerseDataStore.data.map { p ->
        RoseVersePrefs(
            darkMode = true,
            reducedMotion = p[Keys.REDUCED_MOTION] ?: false,
            soundEnabled = p[Keys.SOUND_ENABLED] ?: true,
            uiSoundsEnabled = p[Keys.UI_SOUNDS_ENABLED] ?: true,
            notificationSoundsEnabled = p[Keys.NOTIF_SOUNDS_ENABLED] ?: true,
            celebrationSoundsEnabled = p[Keys.CELEB_SOUNDS_ENABLED] ?: true,
            uiVolume = (p[Keys.UI_VOLUME] ?: 0.8f).coerceIn(0f, 1f),
            notificationVolume = (p[Keys.NOTIF_VOLUME] ?: 0.85f).coerceIn(0f, 1f),
            celebrationVolume = (p[Keys.CELEB_VOLUME] ?: 0.9f).coerceIn(0f, 1f),
            notificationsEnabled = p[Keys.NOTIFICATIONS_ENABLED] ?: true,
            preferredRole = p[Keys.PREFERRED_ROLE] ?: "student",
            lastOpenedHashtag = p[Keys.LAST_HASHTAG] ?: ""
        )
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.roseVerseDataStore.edit { it[Keys.DARK_MODE] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.roseVerseDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.roseVerseDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setUiSoundsEnabled(enabled: Boolean) {
        context.roseVerseDataStore.edit { it[Keys.UI_SOUNDS_ENABLED] = enabled }
    }

    suspend fun setNotificationSoundsEnabled(enabled: Boolean) {
        context.roseVerseDataStore.edit { it[Keys.NOTIF_SOUNDS_ENABLED] = enabled }
    }

    suspend fun setCelebrationSoundsEnabled(enabled: Boolean) {
        context.roseVerseDataStore.edit { it[Keys.CELEB_SOUNDS_ENABLED] = enabled }
    }

    suspend fun setUiVolume(value: Float) {
        context.roseVerseDataStore.edit { it[Keys.UI_VOLUME] = value.coerceIn(0f, 1f) }
    }

    suspend fun setNotificationVolume(value: Float) {
        context.roseVerseDataStore.edit { it[Keys.NOTIF_VOLUME] = value.coerceIn(0f, 1f) }
    }

    suspend fun setCelebrationVolume(value: Float) {
        context.roseVerseDataStore.edit { it[Keys.CELEB_VOLUME] = value.coerceIn(0f, 1f) }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.roseVerseDataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setPreferredRole(role: String) {
        context.roseVerseDataStore.edit { it[Keys.PREFERRED_ROLE] = role }
    }

    suspend fun setLastHashtag(tag: String) {
        context.roseVerseDataStore.edit { it[Keys.LAST_HASHTAG] = tag }
    }
}
