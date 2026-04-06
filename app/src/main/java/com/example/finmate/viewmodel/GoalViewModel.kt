// viewmodel/GoalViewModel.kt

package com.example.finmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finmate.data.local.FinMateDatabase
import com.example.finmate.data.local.entity.GoalEntity
import com.example.finmate.data.repository.GoalRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class GoalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GoalRepository(
        FinMateDatabase.getDatabase(application).goalDao()
    )

    // All goals list
    val allGoals: StateFlow<List<GoalEntity>> = repository.getAllGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Only active (not completed) goals
    val activeGoals: StateFlow<List<GoalEntity>> = repository.getActiveGoals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addGoal(goal: GoalEntity) {
        viewModelScope.launch { repository.insertGoal(goal) }
    }

    fun updateGoal(goal: GoalEntity) {
        viewModelScope.launch { repository.updateGoal(goal) }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch { repository.deleteGoal(goal) }
    }

    // Add money to an existing goal's saved amount
    fun addToGoal(goal: GoalEntity, amount: Double) {
        viewModelScope.launch {
            val newSaved = goal.savedAmount + amount
            val isCompleted = newSaved >= goal.targetAmount
            repository.updateGoal(
                goal.copy(
                    savedAmount = newSaved.coerceAtMost(goal.targetAmount), // can't exceed target
                    isCompleted = isCompleted
                )
            )
        }
    }
}