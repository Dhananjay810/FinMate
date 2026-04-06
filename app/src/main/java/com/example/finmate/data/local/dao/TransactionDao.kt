// data/local/dao/TransactionDao.kt
// DAO = Data Access Object
// This is where we write all database queries for Transactions
// Room reads these and creates the actual SQL behind the scenes

package com.example.finmate.data.local.dao

import androidx.room.*
import com.example.finmate.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    // INSERT — Add a new transaction
    // OnConflictStrategy.REPLACE = if same ID exists, replace it (used for edits)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity)

    // UPDATE — Edit an existing transaction
    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    // DELETE — Remove a transaction
    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    // SELECT ALL — Get all transactions, newest first
    // Flow<List<...>> means the UI will auto-update when data changes
    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<TransactionEntity>>

    // SELECT by TYPE — Get only income or only expenses
    @Query("SELECT * FROM transactions WHERE type = :type ORDER BY date DESC")
    fun getTransactionsByType(type: String): Flow<List<TransactionEntity>>

    // SUM — Calculate total income
    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = 'INCOME'")
    fun getTotalIncome(): Flow<Double>

    // SUM — Calculate total expenses
    @Query("SELECT COALESCE(SUM(amount), 0.0) FROM transactions WHERE type = 'EXPENSE'")
    fun getTotalExpense(): Flow<Double>

    // GET by category — for insights breakdown
    @Query("SELECT * FROM transactions WHERE category = :category ORDER BY date DESC")
    fun getTransactionsByCategory(category: String): Flow<List<TransactionEntity>>

    // SEARCH — Search transactions by title keyword
    @Query("SELECT * FROM transactions WHERE title LIKE '%' || :query || '%' ORDER BY date DESC")
    fun searchTransactions(query: String): Flow<List<TransactionEntity>>

    // GET transactions within a date range (for weekly/monthly insights)
    @Query("SELECT * FROM transactions WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun getTransactionsBetweenDates(startDate: Long, endDate: Long): Flow<List<TransactionEntity>>
}