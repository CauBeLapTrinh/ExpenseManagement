package com.example.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BudgetEntity
import com.example.data.local.TransactionEntity
import com.example.data.repository.ExpenseRepository
import com.example.model.Category
import com.example.model.TransactionType
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CategoryStat(
    val categoryId: String,
    val name: String,
    val iconName: String,
    val colorHex: String,
    val totalAmount: Double,
    val percentage: Float,
    val count: Int,
    val type: TransactionType = TransactionType.EXPENSE
) {
    val composeColor: Color
        get() = try {
            Color(android.graphics.Color.parseColor(colorHex))
        } catch (e: Exception) {
            Color(0xFF00796B)
        }
}

data class DailyStat(
    val dayOfMonth: Int,
    val dateString: String,
    val dayOfWeek: String,
    val totalExpense: Double,
    val totalIncome: Double,
    val isPeakDay: Boolean = false,
    val isToday: Boolean = false
)

data class WeeklyStat(
    val weekNumber: Int,
    val weekLabel: String,
    val dateRangeLabel: String,
    val totalExpense: Double,
    val totalIncome: Double
)

data class MonthlyAnalytics(
    val totalIncome: Double = 0.0,
    val totalExpense: Double = 0.0,
    val netBalance: Double = 0.0,
    val savingsRate: Float = 0.0f,
    val dailyAvgExpense: Double = 0.0,
    val budgetAmount: Double = 15000000.0,
    val budgetSpentPercent: Float = 0.0f,
    val budgetRemaining: Double = 15000000.0,
    val isOverBudget: Boolean = false,
    val categoryStats: List<CategoryStat> = emptyList(),
    val incomeCategoryStats: List<CategoryStat> = emptyList(),
    val dailyStats: List<DailyStat> = emptyList(),
    val weeklyStats: List<WeeklyStat> = emptyList(),
    val topSpendingCategory: CategoryStat? = null,
    val peakSpendingDay: DailyStat? = null,
    val safeDailySpendRemaining: Double = 0.0
)

enum class SortOrder(val label: String) {
    NEWEST("Mới nhất"),
    OLDEST("Cũ nhất"),
    HIGHEST_AMOUNT("Số tiền cao nhất"),
    LOWEST_AMOUNT("Số tiền thấp nhất")
}

class ExpenseViewModel(private val repository: ExpenseRepository) : ViewModel() {

    private val monthFormat = SimpleDateFormat("yyyy-MM", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // Selected Month-Year (e.g. "2026-08")
    private val _selectedMonth = MutableStateFlow(monthFormat.format(Date()))
    val selectedMonth: StateFlow<String> = _selectedMonth.asStateFlow()

    // Search query & Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow<TransactionType?>(null)
    val selectedTypeFilter: StateFlow<TransactionType?> = _selectedTypeFilter.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<String?>(null)
    val selectedCategoryFilter: StateFlow<String?> = _selectedCategoryFilter.asStateFlow()

    private val _sortOrder = MutableStateFlow(SortOrder.NEWEST)
    val sortOrder: StateFlow<SortOrder> = _sortOrder.asStateFlow()

    // Selected slice in Donut Chart for interactive breakdown
    private val _selectedCategorySlice = MutableStateFlow<CategoryStat?>(null)
    val selectedCategorySlice: StateFlow<CategoryStat?> = _selectedCategorySlice.asStateFlow()

    // Selected Day in Daily Bar Chart for tooltip/detail
    private val _selectedDayStat = MutableStateFlow<DailyStat?>(null)
    val selectedDayStat: StateFlow<DailyStat?> = _selectedDayStat.asStateFlow()

    // Active bottom sheet / dialog UI state
    private val _editingTransaction = MutableStateFlow<TransactionEntity?>(null)
    val editingTransaction: StateFlow<TransactionEntity?> = _editingTransaction.asStateFlow()

    private val _showAddEditSheet = MutableStateFlow(false)
    val showAddEditSheet: StateFlow<Boolean> = _showAddEditSheet.asStateFlow()

    private val _showBudgetDialog = MutableStateFlow(false)
    val showBudgetDialog: StateFlow<Boolean> = _showBudgetDialog.asStateFlow()

    // Raw monthly transactions from DB
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentMonthTransactions: StateFlow<List<TransactionEntity>> = _selectedMonth
        .flatMapLatest { month -> repository.getTransactionsByMonth(month) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Current month budget from DB
    @OptIn(ExperimentalCoroutinesApi::class)
    val currentMonthBudget: StateFlow<BudgetEntity?> = _selectedMonth
        .flatMapLatest { month -> repository.getBudgetForMonth(month) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    // Computed Monthly Analytics for Charts & Overview
    val monthlyAnalytics: StateFlow<MonthlyAnalytics> = combine(
        currentMonthTransactions,
        currentMonthBudget,
        _selectedMonth
    ) { txList, budgetEntity, monthStr ->
        calculateAnalytics(txList, budgetEntity?.monthlyBudget ?: 15000000.0, monthStr)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MonthlyAnalytics()
    )

    // Filtered & Sorted Transaction List for History Tab
    val filteredTransactions: StateFlow<List<TransactionEntity>> = combine(
        currentMonthTransactions,
        _searchQuery,
        _selectedTypeFilter,
        _selectedCategoryFilter,
        _sortOrder
    ) { list, query, typeFilter, catFilter, sort ->
        var result = list

        if (query.isNotBlank()) {
            val q = query.trim().lowercase(Locale.getDefault())
            result = result.filter {
                it.title.lowercase(Locale.getDefault()).contains(q) ||
                it.categoryName.lowercase(Locale.getDefault()).contains(q) ||
                it.note.lowercase(Locale.getDefault()).contains(q)
            }
        }

        if (typeFilter != null) {
            val typeStr = if (typeFilter == TransactionType.INCOME) "INCOME" else "EXPENSE"
            result = result.filter { it.type == typeStr }
        }

        if (catFilter != null) {
            result = result.filter { it.categoryId == catFilter }
        }

        when (sort) {
            SortOrder.NEWEST -> result.sortedByDescending { it.timestamp }
            SortOrder.OLDEST -> result.sortedBy { it.timestamp }
            SortOrder.HIGHEST_AMOUNT -> result.sortedByDescending { it.amount }
            SortOrder.LOWEST_AMOUNT -> result.sortedBy { it.amount }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Helper to calculate all statistical metrics
    private fun calculateAnalytics(
        transactions: List<TransactionEntity>,
        budgetAmount: Double,
        monthStr: String
    ): MonthlyAnalytics {
        var totalIncome = 0.0
        var totalExpense = 0.0

        val expenseCategoryMap = mutableMapOf<String, MutableList<TransactionEntity>>()
        val incomeCategoryMap = mutableMapOf<String, MutableList<TransactionEntity>>()

        transactions.forEach { tx ->
            if (tx.type == "INCOME") {
                totalIncome += tx.amount
                incomeCategoryMap.getOrPut(tx.categoryId) { mutableListOf() }.add(tx)
            } else {
                totalExpense += tx.amount
                expenseCategoryMap.getOrPut(tx.categoryId) { mutableListOf() }.add(tx)
            }
        }

        val netBalance = totalIncome - totalExpense
        val savingsRate = if (totalIncome > 0) {
            ((totalIncome - totalExpense) / totalIncome * 100f).toFloat().coerceIn(0f, 100f)
        } else 0f

        val budgetSpentPercent = if (budgetAmount > 0) {
            ((totalExpense / budgetAmount) * 100f).toFloat()
        } else 0f
        val budgetRemaining = budgetAmount - totalExpense
        val isOverBudget = totalExpense > budgetAmount

        // Category breakdown for Expenses
        val expenseCategoryStats = expenseCategoryMap.map { (catId, list) ->
            val total = list.sumOf { it.amount }
            val first = list.first()
            val percent = if (totalExpense > 0) (total / totalExpense * 100.0).toFloat() else 0f
            CategoryStat(
                categoryId = catId,
                name = first.categoryName,
                iconName = first.categoryIcon,
                colorHex = first.categoryColorHex,
                totalAmount = total,
                percentage = percent,
                count = list.size,
                type = TransactionType.EXPENSE
            )
        }.sortedByDescending { it.totalAmount }

        // Category breakdown for Income
        val incomeCategoryStats = incomeCategoryMap.map { (catId, list) ->
            val total = list.sumOf { it.amount }
            val first = list.first()
            val percent = if (totalIncome > 0) (total / totalIncome * 100.0).toFloat() else 0f
            CategoryStat(
                categoryId = catId,
                name = first.categoryName,
                iconName = first.categoryIcon,
                colorHex = first.categoryColorHex,
                totalAmount = total,
                percentage = percent,
                count = list.size,
                type = TransactionType.INCOME
            )
        }.sortedByDescending { it.totalAmount }

        // Daily stats computation for the month
        val parts = monthStr.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: (Calendar.getInstance().get(Calendar.MONTH) + 1)) - 1

        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        val currentCal = Calendar.getInstance()
        val isCurrentMonth = currentCal.get(Calendar.YEAR) == year && currentCal.get(Calendar.MONTH) == month
        val todayDay = currentCal.get(Calendar.DAY_OF_MONTH)

        val dailyExpenseMap = mutableMapOf<Int, Double>()
        val dailyIncomeMap = mutableMapOf<Int, Double>()

        transactions.forEach { tx ->
            val txCal = Calendar.getInstance().apply { timeInMillis = tx.timestamp }
            val day = txCal.get(Calendar.DAY_OF_MONTH)
            if (tx.type == "INCOME") {
                dailyIncomeMap[day] = (dailyIncomeMap[day] ?: 0.0) + tx.amount
            } else {
                dailyExpenseMap[day] = (dailyExpenseMap[day] ?: 0.0) + tx.amount
            }
        }

        var maxExpense = 0.0
        for (d in 1..daysInMonth) {
            val exp = dailyExpenseMap[d] ?: 0.0
            if (exp > maxExpense) {
                maxExpense = exp
            }
        }

        val dailyStatsList = (1..daysInMonth).map { day ->
            cal.set(Calendar.DAY_OF_MONTH, day)
            val dateStr = dateFormat.format(cal.time)
            val dayOfWeek = when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.MONDAY -> "T2"
                Calendar.TUESDAY -> "T3"
                Calendar.WEDNESDAY -> "T4"
                Calendar.THURSDAY -> "T5"
                Calendar.FRIDAY -> "T6"
                Calendar.SATURDAY -> "T7"
                Calendar.SUNDAY -> "CN"
                else -> ""
            }
            val exp = dailyExpenseMap[day] ?: 0.0
            val inc = dailyIncomeMap[day] ?: 0.0
            DailyStat(
                dayOfMonth = day,
                dateString = dateStr,
                dayOfWeek = dayOfWeek,
                totalExpense = exp,
                totalIncome = inc,
                isPeakDay = exp > 0 && exp == maxExpense,
                isToday = isCurrentMonth && day == todayDay
            )
        }

        // Weekly stats computation (5 weeks)
        val weeklyStatsList = (1..5).map { week ->
            val startDay = (week - 1) * 7 + 1
            val endDay = (week * 7).coerceAtMost(daysInMonth)
            val weekExpenses = (startDay..endDay).sumOf { dailyExpenseMap[it] ?: 0.0 }
            val weekIncomes = (startDay..endDay).sumOf { dailyIncomeMap[it] ?: 0.0 }
            WeeklyStat(
                weekNumber = week,
                weekLabel = "Tuần $week",
                dateRangeLabel = "$startDay - $endDay thg ${month + 1}",
                totalExpense = weekExpenses,
                totalIncome = weekIncomes
            )
        }

        // Daily average based on elapsed days or full month
        val elapsedDays = if (isCurrentMonth) todayDay.coerceAtLeast(1) else daysInMonth
        val dailyAvg = if (elapsedDays > 0) totalExpense / elapsedDays else 0.0

        // Remaining safe daily spending budget
        val remainingDays = if (isCurrentMonth) (daysInMonth - todayDay + 1).coerceAtLeast(1) else 1
        val safeDaily = if (budgetRemaining > 0) budgetRemaining / remainingDays else 0.0

        return MonthlyAnalytics(
            totalIncome = totalIncome,
            totalExpense = totalExpense,
            netBalance = netBalance,
            savingsRate = savingsRate,
            dailyAvgExpense = dailyAvg,
            budgetAmount = budgetAmount,
            budgetSpentPercent = budgetSpentPercent,
            budgetRemaining = budgetRemaining,
            isOverBudget = isOverBudget,
            categoryStats = expenseCategoryStats,
            incomeCategoryStats = incomeCategoryStats,
            dailyStats = dailyStatsList,
            weeklyStats = weeklyStatsList,
            topSpendingCategory = expenseCategoryStats.firstOrNull(),
            peakSpendingDay = dailyStatsList.filter { it.totalExpense > 0 }.maxByOrNull { it.totalExpense },
            safeDailySpendRemaining = safeDaily
        )
    }

    // Actions
    fun previousMonth() {
        val cal = Calendar.getInstance()
        val parts = _selectedMonth.value.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1

        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.add(Calendar.MONTH, -1)

        _selectedMonth.value = monthFormat.format(cal.time)
        _selectedCategorySlice.value = null
        _selectedDayStat.value = null
    }

    fun nextMonth() {
        val cal = Calendar.getInstance()
        val parts = _selectedMonth.value.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: cal.get(Calendar.YEAR)
        val month = (parts.getOrNull(1)?.toIntOrNull() ?: (cal.get(Calendar.MONTH) + 1)) - 1

        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, month)
        cal.add(Calendar.MONTH, 1)

        _selectedMonth.value = monthFormat.format(cal.time)
        _selectedCategorySlice.value = null
        _selectedDayStat.value = null
    }

    fun setMonth(year: Int, monthIndex: Int) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, monthIndex)
        _selectedMonth.value = monthFormat.format(cal.time)
        _selectedCategorySlice.value = null
        _selectedDayStat.value = null
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTypeFilter(type: TransactionType?) {
        _selectedTypeFilter.value = type
    }

    fun setCategoryFilter(categoryId: String?) {
        _selectedCategoryFilter.value = categoryId
    }

    fun setSortOrder(order: SortOrder) {
        _sortOrder.value = order
    }

    fun selectCategorySlice(stat: CategoryStat?) {
        _selectedCategorySlice.value = if (_selectedCategorySlice.value == stat) null else stat
    }

    fun selectDayStat(stat: DailyStat?) {
        _selectedDayStat.value = if (_selectedDayStat.value == stat) null else stat
    }

    fun openAddTransactionSheet() {
        _editingTransaction.value = null
        _showAddEditSheet.value = true
    }

    fun openEditTransactionSheet(tx: TransactionEntity) {
        _editingTransaction.value = tx
        _showAddEditSheet.value = true
    }

    fun closeAddEditSheet() {
        _showAddEditSheet.value = false
        _editingTransaction.value = null
    }

    fun openBudgetDialog() {
        _showBudgetDialog.value = true
    }

    fun closeBudgetDialog() {
        _showBudgetDialog.value = false
    }

    fun saveTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: Category,
        note: String,
        timestamp: Long
    ) {
        viewModelScope.launch {
            val dateStr = dateFormat.format(Date(timestamp))
            val monthStr = monthFormat.format(Date(timestamp))

            val existing = _editingTransaction.value
            if (existing != null) {
                val updated = existing.copy(
                    title = title,
                    amount = amount,
                    type = type.name,
                    categoryId = category.id,
                    categoryName = category.nameVi,
                    categoryIcon = category.iconName,
                    categoryColorHex = category.colorHex,
                    note = note,
                    timestamp = timestamp,
                    dateString = dateStr,
                    monthYear = monthStr
                )
                repository.updateTransaction(updated)
            } else {
                val newTx = TransactionEntity(
                    title = title,
                    amount = amount,
                    type = type.name,
                    categoryId = category.id,
                    categoryName = category.nameVi,
                    categoryIcon = category.iconName,
                    categoryColorHex = category.colorHex,
                    note = note,
                    timestamp = timestamp,
                    dateString = dateStr,
                    monthYear = monthStr
                )
                repository.insertTransaction(newTx)
            }
            closeAddEditSheet()
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch {
            repository.deleteTransaction(tx)
        }
    }

    fun setBudget(budgetAmount: Double) {
        viewModelScope.launch {
            repository.setBudgetForMonth(_selectedMonth.value, budgetAmount)
            closeBudgetDialog()
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }
}

class ExpenseViewModelFactory(private val repository: ExpenseRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            return ExpenseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
