package com.example.data.preferences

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

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "murattal_prefs")

data class UserSettings(
    val activeReciterId: String = "ar.alafasy",
    val showTranslation: Boolean = false,
    val arabicFontSizeSp: Int = 29,
    val globalReminderEnabled: Boolean = false,
    val globalReminderHour: Int = 5,
    val globalReminderMinute: Int = 30,
    val lastSyncMillis: Long = 0L
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val ACTIVE_RECITER = stringPreferencesKey("active_reciter_id")
        // Fresh key ensures existing installs with legacy default=true start without translation once.
        val SHOW_TRANSLATION = booleanPreferencesKey("show_translation_v2")
        val ARABIC_FONT_SIZE = intPreferencesKey("arabic_font_size_sp")
        val GLOBAL_REMINDER_ENABLED = booleanPreferencesKey("global_reminder_enabled")
        val GLOBAL_REMINDER_HOUR = intPreferencesKey("global_reminder_hour")
        val GLOBAL_REMINDER_MINUTE = intPreferencesKey("global_reminder_minute")
        val LAST_SYNC_MILLIS = longPreferencesKey("last_sync_millis")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            activeReciterId = prefs[Keys.ACTIVE_RECITER] ?: "ar.alafasy",
            showTranslation = prefs[Keys.SHOW_TRANSLATION] ?: false,
            arabicFontSizeSp = prefs[Keys.ARABIC_FONT_SIZE] ?: 29,
            globalReminderEnabled = prefs[Keys.GLOBAL_REMINDER_ENABLED] ?: false,
            globalReminderHour = prefs[Keys.GLOBAL_REMINDER_HOUR] ?: 5,
            globalReminderMinute = prefs[Keys.GLOBAL_REMINDER_MINUTE] ?: 30,
            lastSyncMillis = prefs[Keys.LAST_SYNC_MILLIS] ?: 0L
        )
    }

    suspend fun setActiveReciter(reciterId: String) {
        context.dataStore.edit { it[Keys.ACTIVE_RECITER] = reciterId }
    }

    suspend fun setShowTranslation(show: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_TRANSLATION] = show }
    }

    suspend fun setArabicFontSize(sizeSp: Int) {
        context.dataStore.edit { it[Keys.ARABIC_FONT_SIZE] = sizeSp.coerceIn(22, 42) }
    }

    suspend fun setGlobalReminder(enabled: Boolean, hour: Int, minute: Int) {
        context.dataStore.edit {
            it[Keys.GLOBAL_REMINDER_ENABLED] = enabled
            it[Keys.GLOBAL_REMINDER_HOUR] = hour.coerceIn(0, 23)
            it[Keys.GLOBAL_REMINDER_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setLastSyncMillis(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_SYNC_MILLIS] = millis }
    }
}
