package com.example.me_vs_me.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/**
 * Manages app settings persisted in DataStore.
 *
 * - targetDate: Timestamp for the user's goal date (milliseconds since epoch)
 * - notificationTime: Time for daily reminder in "HH:MM" format (24-hour)
 * - notificationsEnabled: Whether daily notifications are on
 */
class SettingsDataStore(private val context: Context) {

    private object Keys {
        val TARGET_DATE = longPreferencesKey("target_date")
        val NOTIFICATION_TIME = stringPreferencesKey("notification_time")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    val targetDate: Flow<Long?> = context.dataStore.data.map { prefs ->
        prefs[Keys.TARGET_DATE]
    }

    val notificationTime: Flow<String?> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATION_TIME]
    }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[Keys.NOTIFICATIONS_ENABLED] ?: false
    }

    suspend fun setTargetDate(timestamp: Long) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TARGET_DATE] = timestamp
        }
    }

    suspend fun setNotificationTime(time: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATION_TIME] = time
        }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    suspend fun clearTargetDate() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.TARGET_DATE)
        }
    }
}
