package com.example.ledgerapp.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.userSettingsDataStore by preferencesDataStore(name = "user_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val budgetReminderEnabledKey: Preferences.Key<Boolean> =
        booleanPreferencesKey("budget_reminder_enabled")
    private val autoRecordEnabledKey: Preferences.Key<Boolean> =
        booleanPreferencesKey("auto_record_enabled")
    private val budgetNotificationStateKey: Preferences.Key<String> =
        stringPreferencesKey("budget_notification_state")
    private val autoRecordFingerprintsKey: Preferences.Key<Set<String>> =
        stringSetPreferencesKey("auto_record_fingerprints")

    fun observeBudgetReminderEnabled(): Flow<Boolean> {
        return context.userSettingsDataStore.data.map { preferences ->
            preferences[budgetReminderEnabledKey] ?: true
        }
    }

    suspend fun setBudgetReminderEnabled(enabled: Boolean) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[budgetReminderEnabledKey] = enabled
        }
    }

    fun observeAutoRecordEnabled(): Flow<Boolean> {
        return context.userSettingsDataStore.data.map { preferences ->
            preferences[autoRecordEnabledKey] ?: false
        }
    }

    suspend fun setAutoRecordEnabled(enabled: Boolean) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[autoRecordEnabledKey] = enabled
        }
    }

    suspend fun isAutoRecordEnabled(): Boolean {
        return observeAutoRecordEnabled().first()
    }

    suspend fun isBudgetReminderEnabled(): Boolean {
        return observeBudgetReminderEnabled().first()
    }

    suspend fun getBudgetNotificationState(): String {
        return context.userSettingsDataStore.data.first()[budgetNotificationStateKey].orEmpty()
    }

    suspend fun setBudgetNotificationState(state: String) {
        context.userSettingsDataStore.edit { preferences ->
            preferences[budgetNotificationStateKey] = state
        }
    }

    suspend fun hasAutoRecordFingerprint(fingerprint: String): Boolean {
        return context.userSettingsDataStore.data.first()[autoRecordFingerprintsKey]
            ?.contains(fingerprint) == true
    }

    suspend fun rememberAutoRecordFingerprint(fingerprint: String) {
        context.userSettingsDataStore.edit { preferences ->
            val existing = preferences[autoRecordFingerprintsKey].orEmpty()
            val updated = linkedSetOf(fingerprint).apply {
                addAll(existing)
            }.take(50).toSet()
            preferences[autoRecordFingerprintsKey] = updated
        }
    }
}

