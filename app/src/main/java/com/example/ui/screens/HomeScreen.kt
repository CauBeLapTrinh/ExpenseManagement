package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoGraph
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.TransactionEntity
import com.example.model.Category
import com.example.model.TransactionType
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.components.BudgetSettingsDialog
import com.example.ui.components.FinancialSummaryCard
import com.example.ui.components.MonthSelectorHeader
import com.example.ui.components.TransactionItemCard
import com.example.ui.components.charts.CategoryRankingList
import com.example.ui.components.charts.DailyBarChart
import com.example.ui.components.charts.InteractiveDonutChart
import com.example.ui.components.charts.WeeklyComparisonChart
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.IncomeGreen
import com.example.ui.util.CurrencyUtils
import com.example.ui.viewmodel.ExpenseViewModel
import com.example.ui.viewmodel.SortOrder

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ExpenseViewModel,
    modifier: Modifier = Modifier
) {
    val selectedMonth by viewModel.selectedMonth.collectAsStateWithLifecycle()
    val analytics by viewModel.monthlyAnalytics.collectAsStateWithLifecycle()
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val selectedCategorySlice by viewModel.selectedCategorySlice.collectAsStateWithLifecycle()
    val selectedDayStat by viewModel.selectedDayStat.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val sortOrder by viewModel.sortOrder.collectAsStateWithLifecycle()

    val showAddEditSheet by viewModel.showAddEditSheet.collectAsStateWithLifecycle()
    val editingTransaction by viewModel.editingTransaction.collectAsStateWithLifecycle()
    val showBudgetDialog by viewModel.showBudgetDialog.collectAsStateWithLifecycle()

    var selectedTabIndex by remember { mutableIntStateOf(0) }
    var showResetDialog by remember { mutableStateOf(false) }
    var transactionToDelete by remember { mutableStateOf<TransactionEntity?>(null) }
    var showSortMenu by remember { mutableStateOf(false) }
    var isDonutIncomeMode by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Sổ Thu Chi",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Quản lý & Thống kê tài chính cá nhân",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row {
                        IconButton(
                            onClick = { showResetDialog = true },
                            modifier = Modifier.testTag("reset_data_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Xóa toàn bộ dữ liệu",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Month Selector
                MonthSelectorHeader(
                    selectedMonth = selectedMonth,
                    onPreviousMonth = { viewModel.previousMonth() },
                    onNextMonth = { viewModel.nextMonth() },
                    onSelectMonthYear = { year, month -> viewModel.setMonth(year, month) }
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Primary Tabs (Thống Kê, Lịch Sử, Kế Hoạch)
                PrimaryTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    indicator = {
                        TabRowDefaults.PrimaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(selectedTabIndex),
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                ) {
                    Tab(
                        selected = selectedTabIndex == 0,
                        onClick = { selectedTabIndex = 0 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.PieChart,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Thống Kê", fontWeight = FontWeight.Bold)
                            }
                        },
                        modifier = Modifier.testTag("tab_statistics")
                    )
                    Tab(
                        selected = selectedTabIndex == 1,
                        onClick = { selectedTabIndex = 1 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.ReceiptLong,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Lịch Sử", fontWeight = FontWeight.Bold)
                            }
                        },
                        modifier = Modifier.testTag("tab_history")
                    )
                    Tab(
                        selected = selectedTabIndex == 2,
                        onClick = { selectedTabIndex = 2 },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Tune,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Ngân Sách", fontWeight = FontWeight.Bold)
                            }
                        },
                        modifier = Modifier.testTag("tab_budget")
                    )
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.openAddTransactionSheet() },
                containerColor = EmeraldPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .testTag("add_transaction_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Thêm giao dịch")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Giao Dịch", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTabIndex) {
                0 -> StatisticsTabContent(
                    analytics = analytics,
                    selectedCategorySlice = selectedCategorySlice,
                    onCategorySliceSelected = { viewModel.selectCategorySlice(it) },
                    selectedDayStat = selectedDayStat,
                    onDaySelected = { viewModel.selectDayStat(it) },
                    onBudgetClick = { viewModel.openBudgetDialog() },
                    isIncomeMode = isDonutIncomeMode,
                    onToggleDonutMode = { isDonutIncomeMode = it },
                    onViewHistoryTab = { selectedTabIndex = 1 }
                )
                1 -> HistoryTabContent(
                    transactions = filteredTransactions,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { viewModel.setSearchQuery(it) },
                    selectedTypeFilter = selectedTypeFilter,
                    onTypeFilterChange = { viewModel.setTypeFilter(it) },
                    selectedCategoryFilter = selectedCategoryFilter,
                    onCategoryFilterChange = { viewModel.setCategoryFilter(it) },
                    sortOrder = sortOrder,
                    onSortOrderChange = { viewModel.setSortOrder(it) },
                    showSortMenu = showSortMenu,
                    onShowSortMenu = { showSortMenu = it },
                    onEditTransaction = { viewModel.openEditTransactionSheet(it) },
                    onDeleteTransaction = { transactionToDelete = it },
                    onAddNewTransaction = { viewModel.openAddTransactionSheet() }
                )
                2 -> BudgetTabContent(
                    analytics = analytics,
                    onEditBudget = { viewModel.openBudgetDialog() }
                )
            }
        }
    }

    // Add/Edit Transaction Bottom Sheet
    if (showAddEditSheet) {
        AddEditTransactionSheet(
            existingTransaction = editingTransaction,
            onDismiss = { viewModel.closeAddEditSheet() },
            onSave = { title, amount, type, category, note, timestamp ->
                viewModel.saveTransaction(title, amount, type, category, note, timestamp)
            }
        )
    }

    // Budget Settings Dialog
    if (showBudgetDialog) {
        BudgetSettingsDialog(
            currentBudget = analytics.budgetAmount,
            monthYear = selectedMonth,
            onDismiss = { viewModel.closeBudgetDialog() },
            onSaveBudget = { newBudget -> viewModel.setBudget(newBudget) }
        )
    }

    // Delete Confirmation Dialog
    if (transactionToDelete != null) {
        val tx = transactionToDelete!!
        AlertDialog(
            onDismissRequest = { transactionToDelete = null },
            title = { Text("Xác nhận xóa giao dịch") },
            text = {
                Text("Bạn có chắc chắn muốn xóa giao dịch \"${tx.title}\" với số tiền ${CurrencyUtils.formatVnd(tx.amount)}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteTransaction(tx)
                        transactionToDelete = null
                    }
                ) {
                    Text("Xóa", color = ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { transactionToDelete = null }) {
                    Text("Hủy")
                }
            }
        )
    }

    // Clear Data Confirmation Dialog
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Xóa toàn bộ dữ liệu") },
            text = {
                Text("Thao tác này sẽ xóa tất cả giao dịch và ngân sách đã lưu trên máy này.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.clearAllData()
                        showResetDialog = false
                    }
                ) {
                    Text("Xóa", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }
}

// ---------------- TAB 1: THỐNG KÊ & BIỂU ĐỒ TRỰC QUAN ----------------

@Composable
fun StatisticsTabContent(
    analytics: com.example.ui.viewmodel.MonthlyAnalytics,
    selectedCategorySlice: com.example.ui.viewmodel.CategoryStat?,
    onCategorySliceSelected: (com.example.ui.viewmodel.CategoryStat?) -> Unit,
    selectedDayStat: com.example.ui.viewmodel.DailyStat?,
    onDaySelected: (com.example.ui.viewmodel.DailyStat?) -> Unit,
    onBudgetClick: () -> Unit,
    isIncomeMode: Boolean,
    onToggleDonutMode: (Boolean) -> Unit,
    onViewHistoryTab: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Hero Financial Overview Card
        item {
            FinancialSummaryCard(
                analytics = analytics,
                onBudgetClick = onBudgetClick
            )
        }

        // Section 1: Donut Chart Breakdown
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Section header + Switcher for Expense vs Income Donut
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.PieChart,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Cơ Cấu Danh Mục",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Toggle Chi tiêu / Thu nhập Donut
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .padding(2.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (!isIncomeMode) ExpenseRed else Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleDonutMode(false) }
                            ) {
                                Text(
                                    text = "Chi",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (!isIncomeMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isIncomeMode) IncomeGreen else Color.Transparent,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onToggleDonutMode(true) }
                            ) {
                                Text(
                                    text = "Thu",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isIncomeMode) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val displayStats = if (isIncomeMode) analytics.incomeCategoryStats else analytics.categoryStats
                    val displayTotal = if (isIncomeMode) analytics.totalIncome else analytics.totalExpense

                    InteractiveDonutChart(
                        categoryStats = displayStats,
                        totalAmount = displayTotal,
                        selectedCategory = selectedCategorySlice,
                        onCategorySelected = onCategorySliceSelected,
                        isIncomeChart = isIncomeMode
                    )
                }
            }
        }

        // Section 2: Daily Spending Fluctuations Bar Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AutoGraph,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Biến Động Chi Tiêu Hàng Ngày",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    DailyBarChart(
                        dailyStats = analytics.dailyStats,
                        dailyAverage = analytics.dailyAvgExpense,
                        selectedDay = selectedDayStat,
                        onDaySelected = onDaySelected
                    )
                }
            }
        }

        // Section 3: Weekly Income vs Expense Comparison Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "So Sánh Thu - Chi Theo Tuần",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    WeeklyComparisonChart(weeklyStats = analytics.weeklyStats)
                }
            }
        }

        // Section 4: Top Ranked Expense Categories
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Xếp Hạng Danh Mục Chi Tiêu",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${analytics.categoryStats.size} mục",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    if (analytics.categoryStats.isNotEmpty()) {
                        CategoryRankingList(
                            categoryStats = analytics.categoryStats,
                            selectedCategory = selectedCategorySlice,
                            onCategoryClick = onCategorySliceSelected
                        )
                    } else {
                        Text(
                            text = "Chưa có giao dịch chi tiêu trong tháng này.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }
    }
}

// ---------------- TAB 2: LỊCH SỬ GIAO DỊCH ----------------

@Composable
fun HistoryTabContent(
    transactions: List<TransactionEntity>,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedTypeFilter: TransactionType?,
    onTypeFilterChange: (TransactionType?) -> Unit,
    selectedCategoryFilter: String?,
    onCategoryFilterChange: (String?) -> Unit,
    sortOrder: SortOrder,
    onSortOrderChange: (SortOrder) -> Unit,
    showSortMenu: Boolean,
    onShowSortMenu: (Boolean) -> Unit,
    onEditTransaction: (TransactionEntity) -> Unit,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    onAddNewTransaction: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Search Bar with Clear Button
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Tìm kiếm theo tên, danh mục, ghi chú...") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Default.Clear, contentDescription = "Xóa tìm kiếm")
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("search_bar_input"),
            shape = RoundedCornerShape(14.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                focusedContainerColor = MaterialTheme.colorScheme.surface
            )
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filters and Sort Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // All filter
            FilterChipItem(
                label = "Tất cả",
                isSelected = selectedTypeFilter == null,
                onClick = { onTypeFilterChange(null) }
            )

            // Expense filter
            FilterChipItem(
                label = "Chi tiêu",
                isSelected = selectedTypeFilter == TransactionType.EXPENSE,
                onClick = { onTypeFilterChange(TransactionType.EXPENSE) },
                activeColor = ExpenseRed
            )

            // Income filter
            FilterChipItem(
                label = "Thu nhập",
                isSelected = selectedTypeFilter == TransactionType.INCOME,
                onClick = { onTypeFilterChange(TransactionType.INCOME) },
                activeColor = IncomeGreen
            )

            // Sort Dropdown Button
            Box {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onShowSortMenu(true) }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sort,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = sortOrder.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { onShowSortMenu(false) }
                ) {
                    SortOrder.values().forEach { order ->
                        DropdownMenuItem(
                            text = { Text(order.label) },
                            onClick = {
                                onSortOrderChange(order)
                                onShowSortMenu(false)
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Transaction List Grouped by Date
        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = 90.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = if (searchQuery.isNotEmpty()) "Không tìm thấy giao dịch phù hợp" else "Chưa có giao dịch trong tháng này",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onAddNewTransaction) {
                        Text("+ Thêm giao dịch đầu tiên", fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            val grouped = remember(transactions) {
                transactions.groupBy { it.dateString }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 90.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grouped.forEach { (dateStr, itemsForDate) ->
                    val dailyExpenseSum = itemsForDate.filter { it.type == "EXPENSE" }.sumOf { it.amount }
                    val dailyIncomeSum = itemsForDate.filter { it.type == "INCOME" }.sumOf { it.amount }

                    item(key = "header_$dateStr") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp, horizontal = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = CurrencyUtils.formatGroupDateHeader(dateStr),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )

                            Row {
                                if (dailyIncomeSum > 0) {
                                    Text(
                                        text = "+${CurrencyUtils.formatVndCompact(dailyIncomeSum)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = IncomeGreen
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                }
                                if (dailyExpenseSum > 0) {
                                    Text(
                                        text = "-${CurrencyUtils.formatVndCompact(dailyExpenseSum)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ExpenseRed
                                    )
                                }
                            }
                        }
                    }

                    items(
                        items = itemsForDate,
                        key = { it.id }
                    ) { tx ->
                        TransactionItemCard(
                            transaction = tx,
                            onEdit = { onEditTransaction(tx) },
                            onDelete = { onDeleteTransaction(tx) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FilterChipItem(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    activeColor: Color = MaterialTheme.colorScheme.primary
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isSelected) activeColor else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

// ---------------- TAB 3: KẾ HOẠCH & NGÂN SÁCH ----------------

@Composable
fun BudgetTabContent(
    analytics: com.example.ui.viewmodel.MonthlyAnalytics,
    onEditBudget: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Budget Deep Dive Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hạn Mức Ngân Sách Tháng",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Thiết lập & kiểm soát chi tiêu",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onEditBudget,
                            modifier = Modifier.testTag("edit_budget_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Tune,
                                contentDescription = "Thay đổi hạn mức",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = CurrencyUtils.formatVnd(analytics.budgetAmount),
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Key Budget Metrics Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BudgetStatBox(
                            title = "Đã chi tiêu",
                            value = CurrencyUtils.formatVndCompact(analytics.totalExpense),
                            color = ExpenseRed,
                            modifier = Modifier.weight(1f)
                        )
                        BudgetStatBox(
                            title = "Còn lại",
                            value = CurrencyUtils.formatVndCompact(analytics.budgetRemaining),
                            color = if (analytics.isOverBudget) ExpenseRed else IncomeGreen,
                            modifier = Modifier.weight(1f)
                        )
                        BudgetStatBox(
                            title = "Đã dùng",
                            value = "${String.format("%.0f", analytics.budgetSpentPercent)}%",
                            color = if (analytics.isOverBudget) ExpenseRed else EmeraldPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Financial Insights / Tips Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Lightbulb,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Thông Tin & Lời Khuyên Tài Chính",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Safe Daily Spend Limit
                    InsightRow(
                        title = "Hạn mức chi an toàn mỗi ngày còn lại:",
                        detail = if (analytics.isOverBudget) "Bạn đã vượt hạn mức ngân sách tháng!"
                        else "~${CurrencyUtils.formatVnd(analytics.safeDailySpendRemaining)} / ngày",
                        isHighlight = !analytics.isOverBudget
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Peak Day
                    analytics.peakSpendingDay?.let { peak ->
                        InsightRow(
                            title = "Ngày chi tiêu cao nhất:",
                            detail = "Ngày ${peak.dayOfMonth} (${peak.dayOfWeek}) với ${CurrencyUtils.formatVnd(peak.totalExpense)}",
                            isHighlight = false
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Top Spending Category
                    analytics.topSpendingCategory?.let { topCat ->
                        InsightRow(
                            title = "Danh mục tốn nhiều tiền nhất:",
                            detail = "${topCat.name} chiếm ${String.format("%.1f", topCat.percentage)}% (${CurrencyUtils.formatVnd(topCat.totalAmount)})",
                            isHighlight = false
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    // Savings Rate
                    InsightRow(
                        title = "Tỷ lệ tích lũy & tiết kiệm:",
                        detail = "${String.format("%.1f", analytics.savingsRate)}% từ tổng thu nhập tháng này",
                        isHighlight = analytics.savingsRate > 20f
                    )
                }
            }
        }
    }
}

@Composable
fun BudgetStatBox(
    title: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun InsightRow(
    title: String,
    detail: String,
    isHighlight: Boolean
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isHighlight) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = detail,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
