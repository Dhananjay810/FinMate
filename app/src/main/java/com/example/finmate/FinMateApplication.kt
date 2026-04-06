// FinMateApplication.kt
// Custom Application class
// Runs before MainActivity — good place to initialize global things

package com.example.finmate

import android.app.Application
import com.example.finmate.data.local.FinMateDatabase

class FinMateApplication : Application() {

    // Initialize the database when the app starts
    // by lazy = only created when first accessed (lazy loading)
    val database: FinMateDatabase by lazy {
        FinMateDatabase.getDatabase(this)
    }

    override fun onCreate() {
        super.onCreate()
        // You can initialize other global things here like:
        // - Analytics
        // - Crash reporting
        // - Notification channels
    }
}