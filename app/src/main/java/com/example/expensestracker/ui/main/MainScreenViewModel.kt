package com.example.expensestracker.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expensestracker.data.Budget
import com.example.expensestracker.data.Category
import com.example.expensestracker.data.ExpenseDatabase
import com.example.expensestracker.data.Transaction
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainScreenViewModel(private val db: ExpenseDatabase) : ViewModel() {

    // Filter states
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _categoryFilter = MutableStateFlow<String?>(null)
    val categoryFilter: StateFlow<String?> = _categoryFilter.asStateFlow()

    private val _typeFilter = MutableStateFlow<String?>(null) // "EXPENSE", "INCOME" or null
    val typeFilter: StateFlow<String?> = _typeFilter.asStateFlow()

    // Database streams
    val allTransactions: StateFlow<List<Transaction>> = db.observeTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val budgets: StateFlow<List<Budget>> = db.observeBudgets()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalIncome: StateFlow<Double> = allTransactions.map { txs ->
        txs.filter { it.type == "INCOME" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val totalExpense: StateFlow<Double> = allTransactions.map { txs ->
        txs.filter { it.type == "EXPENSE" }.sumOf { it.amount }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val netBalance: StateFlow<Double> = combine(totalIncome, totalExpense) { income, expense ->
        income - expense
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    // Filtered transactions stream
    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        allTransactions,
        _searchQuery,
        _categoryFilter,
        _typeFilter
    ) { txs, query, cat, type ->
        txs.filter { tx ->
            val matchesQuery = query.isEmpty() || 
                    tx.note.contains(query, ignoreCase = true) || 
                    Category.getById(tx.category).name.contains(query, ignoreCase = true)
            val matchesCat = cat == null || tx.category == cat
            val matchesType = type == null || tx.type == type
            matchesQuery && matchesCat && matchesType
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Category spent map stream for the current month
    val currentMonthCategorySpend: StateFlow<Map<String, Double>> = allTransactions.map { txs ->
        val startOfMonth = getStartOfCurrentMonth()
        txs.filter { it.type == "EXPENSE" && it.date >= startOfMonth }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    // Actions
    fun addTransaction(amount: Double, type: String, category: String, date: Long, note: String) {
        viewModelScope.launch {
            db.insertTransaction(amount, type, category, date, note)
        }
    }

    fun updateTransaction(id: Int, amount: Double, type: String, category: String, date: Long, note: String) {
        viewModelScope.launch {
            db.updateTransaction(id, amount, type, category, date, note)
        }
    }

    fun deleteTransaction(id: Int) {
        viewModelScope.launch {
            db.deleteTransaction(id)
        }
    }

    fun updateBudget(category: String, limit: Double) {
        viewModelScope.launch {
            db.insertOrUpdateBudget(category, limit)
        }
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: String?) {
        _categoryFilter.value = category
    }

    fun setTypeFilter(type: String?) {
        _typeFilter.value = type
    }

    private fun getStartOfCurrentMonth(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.DAY_OF_MONTH, 1)
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
