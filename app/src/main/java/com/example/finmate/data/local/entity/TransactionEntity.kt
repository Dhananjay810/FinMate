// data/local/entity/TransactionEntity.kt
// This is the "Transaction" table in our local database
// Each field = one column in the table

package com.example.finmate.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity tells Room this is a database table
@Entity(tableName = "transactions")
data class TransactionEntity(

    // @PrimaryKey with autoGenerate = Room will auto assign IDs (1, 2, 3...)
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,           // e.g. "Lunch at cafe"
    val amount: Double,          // e.g. 250.0
    val type: String,            // "INCOME" or "EXPENSE"
    val category: String,        // e.g. "Food", "Transport", "Shopping"
    val date: Long,              // Stored as timestamp (milliseconds since 1970)
    val note: String = ""        // Optional note, defaults to empty string
)