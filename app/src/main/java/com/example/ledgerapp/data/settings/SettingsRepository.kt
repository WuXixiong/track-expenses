package com.example.ledgerapp.data.settings

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.userSettingsDataStore by preferencesDataStore(name = "user_settings")

@Singleton
class SettingsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val budgetReminderEnabledKey: Preferences.Key<Boolean> =
        booleanPreferencesKey("budget_reminder_enabled")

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
}
