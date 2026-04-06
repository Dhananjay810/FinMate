// utils/PreferencesManager.kt
// Handles saving simple user preferences using DataStore
// Used to check if user has seen onboarding or not

package com.example.finmate.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Extension property — creates a single DataStore instance for the app
// "user_prefs" is the name of the preferences file stored on device
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

class PreferencesManager(private val context: Context) {

    companion object {
        // Key to store whether onboarding has been shown
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }

    // Read whether onboarding is done (returns a Flow so UI auto-updates)
    val isOnboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { preferences ->
            preferences[ONBOARDING_COMPLETED] ?: false // Default = not completed
        }

    // Mark onboarding as done (called after user taps Get Started)
    suspend fun setOnboardingCompleted() {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETED] = true
        }
    }
}