// data/local/FinMateDatabase.kt
// This is the actual Room database
// Think of this as the "database file" that holds all our tables

package com.example.finmate.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.finmate.data.local.dao.GoalDao
import com.example.finmate.data.local.dao.TransactionDao
import com.example.finmate.data.local.entity.GoalEntity
import com.example.finmate.data.local.entity.TransactionEntity

// @Database — tells Room which tables (entities) exist and the version number
// If you add/remove a table, increase the version number
@Database(
    entities = [TransactionEntity::class, GoalEntity::class],
    version = 1,
    exportSchema = false
)
abstract class FinMateDatabase : RoomDatabase() {

    // Abstract functions — Room implements these automatically
    abstract fun transactionDao(): TransactionDao
    abstract fun goalDao(): GoalDao

    companion object {
        // @Volatile = changes to this variable are visible to all threads immediately
        @Volatile
        private var INSTANCE: FinMateDatabase? = null

        // Singleton pattern — we only ever create ONE database instance
        fun getDatabase(context: Context): FinMateDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    FinMateDatabase::class.java,
                    "finmate_database"  // Name of the .db file on device
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}