package com.example.orientationcontrol.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {

    private val dataStore = context.dataStore

    private object PreferencesKeys {
        val IS_SERVICE_ENABLED = booleanPreferencesKey("is_service_enabled")
        val SINGLE_CLICK_PRIMARY = intPreferencesKey("single_click_primary")
        val SINGLE_CLICK_SECONDARY = intPreferencesKey("single_click_secondary")
        val ALLOWED_ORIENTATIONS = stringSetPreferencesKey("allowed_orientations")
    }

    val appSettings: Flow<AppSettings> = dataStore.data
        .map { preferences ->
            val isServiceEnabled = preferences[PreferencesKeys.IS_SERVICE_ENABLED] ?: false
            val singleClickPrimary = preferences[PreferencesKeys.SINGLE_CLICK_PRIMARY] ?: 0
            val singleClickSecondary = preferences[PreferencesKeys.SINGLE_CLICK_SECONDARY] ?: 1
            val allowedOrientations = preferences[PreferencesKeys.ALLOWED_ORIENTATIONS]?.map { it.toInt() }?.toSet() ?: setOf(0, 1, 2, 3)

            AppSettings(
                isServiceEnabled = isServiceEnabled,
                singleClickPrimary = singleClickPrimary,
                singleClickSecondary = singleClickSecondary,
                allowedOrientations = allowedOrientations
            )
        }

    suspend fun updateIsServiceEnabled(isEnabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_SERVICE_ENABLED] = isEnabled
        }
    }

    suspend fun updateSingleClickPrimary(orientation: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SINGLE_CLICK_PRIMARY] = orientation
        }
    }

    suspend fun updateSingleClickSecondary(orientation: Int) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.SINGLE_CLICK_SECONDARY] = orientation
        }
    }

    suspend fun updateAllowedOrientations(orientations: Set<Int>) {
        dataStore.edit { preferences ->
            preferences[PreferencesKeys.ALLOWED_ORIENTATIONS] = orientations.map { it.toString() }.toSet()
        }
    }
}