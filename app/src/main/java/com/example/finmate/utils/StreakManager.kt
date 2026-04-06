// utils/StreakManager.kt
// Tracks how many consecutive days the user has logged a transaction
// This is the "daily streak" feature shown on the Goals screen

package com.example.finmate.utils

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.*

class StreakManager(private val context: Context) {

    companion object {
        val STREAK_COUNT = intPreferencesKey("streak_count")           // Number of consecutive days
        val LAST_LOG_DATE = longPreferencesKey("last_log_date")        // Timestamp of last transaction
    }

    // Observe the current streak count
    val streakCount: Flow<Int> = context.dataStore.data
        .map { prefs -> prefs[STREAK_COUNT] ?: 0 }

    // Call this every time user adds a transaction
    suspend fun recordTransaction() {
        context.dataStore.edit { prefs ->
            val lastLogDate = prefs[LAST_LOG_DATE] ?: 0L
            val today = getStartOfDay(System.currentTimeMillis())
            val yesterday = getStartOfDay(System.currentTimeMillis() - 86_400_000L) // 24h ago

            val currentStreak = prefs[STREAK_COUNT] ?: 0

            when {
                lastLogDate == today -> {
                    // Already logged today — don't change streak
                }
                lastLogDate == yesterday -> {
                    // Logged yesterday — extend streak
                    prefs[STREAK_COUNT] = currentStreak + 1
                    prefs[LAST_LOG_DATE] = today
                }
                else -> {
                    // Missed a day — reset streak to 1
                    prefs[STREAK_COUNT] = 1
                    prefs[LAST_LOG_DATE] = today
                }
            }
        }
    }

    // Returns midnight timestamp for a given day
    private fun getStartOfDay(timestamp: Long): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}