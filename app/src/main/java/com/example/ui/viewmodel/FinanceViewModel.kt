package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Budget
import com.example.data.model.Transaction
import com.example.data.repository.FinanceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class FinanceUiState(
    val transactions: List<Transaction> = emptyList(),
    val budgets: List<Budget> = emptyList(),
    val filteredTransactions: List<Transaction> = emptyList(),
    val searchQuery: String = "",
    val selectedTypeFilter: String = "SEMUA", // "SEMUA", "PEMASUKAN", "PENGELUARAN"
    val selectedCategoryFilter: String = "SEMUA", // "SEMUA" or category name
    val selectedTimeFilter: String = "BULAN_INI", // "HARI_INI", "MINGGU_INI", "BULAN_INI", "SEMUA"
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val totalBalance: Double = 0.0,
    val categorySpendMap: Map<String, Double> = emptyMap(),
    val categoryBudgetMap: Map<String, Double> = emptyMap(),
    val isAddTransactionSheetOpen: Boolean = false,
    val transactionToEdit: Transaction? = null
)

class FinanceViewModel(private val repository: FinanceRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedTypeFilter = MutableStateFlow("SEMUA")
    private val _selectedCategoryFilter = MutableStateFlow("SEMUA")
    private val _selectedTimeFilter = MutableStateFlow("BULAN_INI")
    private val _isAddTransactionSheetOpen = MutableStateFlow(false)
    private val _transactionToEdit = MutableStateFlow<Transaction?>(null)

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.allTransactions,
        repository.allBudgets,
        _searchQuery,
        _selectedTypeFilter,
        _selectedCategoryFilter,
        _selectedTimeFilter,
        _isAddTransactionSheetOpen,
        _transactionToEdit
    ) { args: Array<Any?> ->
        @Suppress("UNCHECKED_CAST")
        val allTransactions = args[0] as List<Transaction>
        @Suppress("UNCHECKED_CAST")
        val allBudgets = args[1] as List<Budget>
        val search = args[2] as String
        val type = args[3] as String
        val category = args[4] as String
        val timeFilter = args[5] as String
        val sheetOpen = args[6] as Boolean
        @Suppress("UNCHECKED_CAST")
        val editTx = args[7] as Transaction?

        // Apply filters
        val filtered = allTransactions.filter { tx ->
            val matchesSearch = tx.title.contains(search, ignoreCase = true) ||
                    tx.note.contains(search, ignoreCase = true) ||
                    tx.category.contains(search, ignoreCase = true)

            val matchesType = type == "SEMUA" || tx.type == type

            val matchesCategory = category == "SEMUA" || tx.category == category

            val matchesTime = when (timeFilter) {
                "HARI_INI" -> isToday(tx.date)
                "MINGGU_INI" -> isThisWeek(tx.date)
                "BULAN_INI" -> isThisMonth(tx.date)
                else -> true // SEMUA
            }

            matchesSearch && matchesType && matchesCategory && matchesTime
        }

        // Calculate statistics based on the dynamic timeframe/type filter selection
        // Let's compute them over the general transactions (or matching time filter) for summary cards
        val timeframeTransactions = allTransactions.filter { tx ->
            when (timeFilter) {
                "HARI_INI" -> isToday(tx.date)
                "MINGGU_INI" -> isThisWeek(tx.date)
                "BULAN_INI" -> isThisMonth(tx.date)
                else -> true
            }
        }

        val totalIncome = timeframeTransactions
            .filter { it.type == Transaction.TYPE_INCOME }
            .sumOf { it.amount }

        val totalExpense = timeframeTransactions
            .filter { it.type == Transaction.TYPE_EXPENSE }
            .sumOf { it.amount }

        val totalBalance = totalIncome - totalExpense

        // Calculate category spending map (Expenses only)
        val spendMap = timeframeTransactions
            .filter { it.type == Transaction.TYPE_EXPENSE }
            .groupBy { it.category }
            .mapValues { entry -> entry.value.sumOf { it.amount } }

        // Compile budget map (current month budgets)
        val currentMonthYear = getCurrentMonthYearString()
        val budgetMap = allBudgets
            .filter { it.monthYear == currentMonthYear }
            .associate { it.category to it.amount }

        FinanceUiState(
            transactions = allTransactions,
            budgets = allBudgets,
            filteredTransactions = filtered,
            searchQuery = search,
            selectedTypeFilter = type,
            selectedCategoryFilter = category,
            selectedTimeFilter = timeFilter,
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            totalBalance = totalBalance,
            categorySpendMap = spendMap,
            categoryBudgetMap = budgetMap,
            isAddTransactionSheetOpen = sheetOpen,
            transactionToEdit = editTx
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinanceUiState()
    )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypeFilter(type: String) {
        _selectedTypeFilter.value = type
    }

    fun setCategoryFilter(category: String) {
        _selectedCategoryFilter.value = category
    }

    fun setTimeFilter(timeFilter: String) {
        _selectedTimeFilter.value = timeFilter
    }

    fun openAddTransactionSheet(tx: Transaction? = null) {
        _transactionToEdit.value = tx
        _isAddTransactionSheetOpen.value = true
    }

    fun closeAddTransactionSheet() {
        _isAddTransactionSheetOpen.value = false
        _transactionToEdit.value = null
    }

    // Transaction Operations
    fun saveTransaction(
        id: Int = 0,
        title: String,
        amount: Double,
        type: String,
        category: String,
        date: Long,
        note: String
    ) {
        viewModelScope.launch {
            val transaction = Transaction(
                id = id,
                title = title,
                amount = amount,
                type = type,
                category = category,
                date = date,
                note = note
            )
            if (id == 0) {
                repository.insertTransaction(transaction)
            } else {
                repository.updateTransaction(transaction)
            }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            repository.deleteTransaction(transaction)
        }
    }

    // Budget Operations
    fun saveBudget(category: String, amount: Double) {
        viewModelScope.launch {
            val currentMonthYear = getCurrentMonthYearString()
            // Check if there is an existing budget for this category and month
            val existingBudget = uiState.value.budgets.find {
                it.category.equals(category, ignoreCase = true) && it.monthYear == currentMonthYear
            }

            val budget = Budget(
                id = existingBudget?.id ?: 0,
                category = category,
                amount = amount,
                monthYear = currentMonthYear
            )
            repository.insertBudget(budget)
        }
    }

    fun deleteBudget(budget: Budget) {
        viewModelScope.launch {
            repository.deleteBudget(budget)
        }
    }

    // Helper functions
    private fun isToday(timestamp: Long): Boolean {
        val today = Calendar.getInstance()
        val other = Calendar.getInstance().apply { timeInMillis = timestamp }
        return today.get(Calendar.YEAR) == other.get(Calendar.YEAR) &&
                today.get(Calendar.DAY_OF_YEAR) == other.get(Calendar.DAY_OF_YEAR)
    }

    private fun isThisWeek(timestamp: Long): Boolean {
        val limit = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -7)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return timestamp >= limit
    }

    private fun isThisMonth(timestamp: Long): Boolean {
        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        return timestamp >= startOfMonth
    }

    fun getCurrentMonthYearString(): String {
        val calendar = Calendar.getInstance()
        val month = calendar.get(Calendar.MONTH) + 1
        val year = calendar.get(Calendar.YEAR)
        return String.format("%02d-%d", month, year)
    }
}

class FinanceViewModelFactory(private val repository: FinanceRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FinanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FinanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
