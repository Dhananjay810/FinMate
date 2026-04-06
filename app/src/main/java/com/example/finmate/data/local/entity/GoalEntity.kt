// data/local/entity/GoalEntity.kt
// This is the "Goals" table — stores user savings goals

package com.example.finmate.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val title: String,           // e.g. "Save for iPhone"
    val targetAmount: Double,    // e.g. 80000.0 (goal amount)
    val savedAmount: Double,     // e.g. 35000.0 (how much saved so far)
    val deadline: Long,          // Target date as timestamp
    val isCompleted: Boolean = false  // true when savedAmount >= targetAmount
)