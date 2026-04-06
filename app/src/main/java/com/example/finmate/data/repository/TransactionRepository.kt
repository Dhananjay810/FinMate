// data/repository/TransactionRepository.kt
// Repository acts as the "middleman" between ViewModel and Database
// ViewModel never talks to the database directly — always goes through Repository

package com.example.finmate.data.repository

import com.example.finmate.data.local.dao.TransactionDao
import com.example.finmate.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

class TransactionRepository(private val dao: TransactionDao) {

    // Expose all queries from DAO to ViewModel
    // ViewModel will call these functions

    fun getAllTransactions(): Flow<List<TransactionEntity>> =
        dao.getAllTransactions()

    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>> =
        dao.getTransactionsByType(type)

    fun getTotalIncome(): Flow<Double> = dao.getTotalIncome()

    fun getTotalExpense(): Flow<Double> = dao.getTotalExpense()

    fun searchTransactions(query: String): Flow<List<TransactionEntity>> =
        dao.searchTransactions(query)

    fun getTransactionsBetweenDates(start: Long, end: Long): Flow<List<TransactionEntity>> =
        dao.getTransactionsBetweenDates(start, end)

    // suspend = this function runs in background (not on main UI thread)
    // Prevents the app from freezing while saving data
    suspend fun insertTransaction(transaction: TransactionEntity) =
        dao.insertTransaction(transaction)

    suspend fun updateTransaction(transaction: TransactionEntity) =
        dao.updateTransaction(transaction)

    suspend fun deleteTransaction(transaction: TransactionEntity) =
        dao.deleteTransaction(transaction)
}