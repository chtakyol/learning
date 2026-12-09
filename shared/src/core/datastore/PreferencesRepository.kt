package com.cihatakyol.learning.core.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import com.cihatakyol.learning.core.dispatchers.DispatcherProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map

object PreferenceKeys {
    val firstLaunchCompleted = booleanPreferencesKey("first_launch_completed")
    const val firstLaunchCompletedDefault = false
}

/** Typed, observable access to the app's preferences file. */
class PreferencesRepository(
    private val dataStore: DataStore<Preferences>,
    private val dispatchers: DispatcherProvider,
) {
    val firstLaunchCompleted: Flow<Boolean> = dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { preferences ->
            preferences[PreferenceKeys.firstLaunchCompleted]
                ?: PreferenceKeys.firstLaunchCompletedDefault
        }
        .flowOn(dispatchers.io)

    suspend fun setFirstLaunchCompleted(completed: Boolean) {
        dataStore.edit { preferences ->
            preferences[PreferenceKeys.firstLaunchCompleted] = completed
        }
    }
}
