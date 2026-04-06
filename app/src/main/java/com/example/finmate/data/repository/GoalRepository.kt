// data/repository/GoalRepository.kt

package com.example.finmate.data.repository

import com.example.finmate.data.local.dao.GoalDao
import com.example.finmate.data.local.entity.GoalEntity
import kotlinx.coroutines.flow.Flow

class GoalRepository(private val dao: GoalDao) {

    fun getAllGoals(): Flow<List<GoalEntity>> = dao.getAllGoals()

    fun getActiveGoals(): Flow<List<GoalEntity>> = dao.getActiveGoals()

    suspend fun insertGoal(goal: GoalEntity) = dao.insertGoal(goal)

    suspend fun updateGoal(goal: GoalEntity) = dao.updateGoal(goal)

    suspend fun deleteGoal(goal: GoalEntity) = dao.deleteGoal(goal)
}