// viewmodel/TransactionViewModel.kt
// ViewModel holds UI-related data and survives screen rotations
// It fetches data from Repository and prepares it for the UI

package com.example.finmate.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finmate.data.local.FinMateDatabase
import com.example.finmate.data.local.entity.TransactionEntity
import com.example.finmate.data.repository.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TransactionViewModel(application: Application) : AndroidViewModel(application) {

    // Set up database → DAO → Repository chain
    private val repository = TransactionRepository(
        FinMateDatabase.getDatabase(application).transactionDao()
    )

    // ── State for search and filter ───────────────────────────
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _filterType = MutableStateFlow("ALL") // "ALL", "INCOME", "EXPENSE"
    val filterType: StateFlow<String> = _filterType

    // ── All transactions (filtered + searched) ────────────────
    // combine() watches multiple flows and reacts when any of them change
    val transactions: StateFlow<List<TransactionEntity>> = combine(
        repository.getAllTransactions(),
        _searchQuery,
        _filterType
    ) { allTransactions, query, filter ->

        // First filter by type
        val filtered = when (filter) {
            "INCOME" -> allTransactions.filter { it.type == "INCOME" }
            "EXPENSE" -> allTransactions.filter { it.type == "EXPENSE" }
            else -> allTransactions
        }

        // Then filter by search query (case insensitive)
        if (query.isBlank()) filtered
        else filtered.filter {
            it.title.contains(query, ignoreCase = true) ||
                    it.category.contains(query, ignoreCase = true)
        }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // ── Summary stats for Home screen ─────────────────────────
    val totalIncome: StateFlow<Double> = repository.getTotalIncome()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpense: StateFlow<Double> = repository.getTotalExpense()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Balance = Income - Expense (calculated automatically)
    val balance: StateFlow<Double> = combine(totalIncome, totalExpense) { income, expense ->
        income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // ── Category breakdown for Insights ───────────────────────
    // Groups transactions by category and sums the amounts
    val categoryBreakdown: StateFlow<Map<String, Double>> = repository.getAllTransactions()
        .map { list ->
            list.filter { it.type == "EXPENSE" }
                .groupBy { it.category }
                .mapValues { (_, transactions) -> transactions.sumOf { it.amount } }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // ── CRUD Operations ───────────────────────────────────────

    fun addTransaction(transaction: TransactionEntity) {
        // viewModelScope.launch = run this in background coroutine
        viewModelScope.launch {
            repository.insertTransaction(transaction)
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.updateTransaction(transaction)
        }
    }

    fun deleteTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // ── Search & Filter ───────────────────────────────────────

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: String) {
        _filterType.value = type
    }
}