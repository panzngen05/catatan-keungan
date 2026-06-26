package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.FinanceDatabase
import com.example.data.model.CategoryMetadata
import com.example.data.model.Transaction
import com.example.data.repository.FinanceRepository
import com.example.ui.components.AddEditTransactionDialog
import com.example.ui.components.BudgetSection
import com.example.ui.components.CustomDonutChart
import com.example.ui.components.FinancialSummaryCard
import com.example.ui.components.Formatters
import com.example.ui.components.TransactionItem
import com.example.ui.theme.MyApplicationTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize Database and Repository
        val database = FinanceDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = FinanceRepository(database.transactionDao(), database.budgetDao())
        val viewModelFactory = com.example.ui.viewmodel.FinanceViewModelFactory(repository)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: com.example.ui.viewmodel.FinanceViewModel = viewModel(factory = viewModelFactory)
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MainScreen(viewModel: com.example.ui.viewmodel.FinanceViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    // Header date display
    val todayDateStr = remember {
        SimpleDateFormat("EEEE, dd MMMM yyyy", Locale("in", "ID")).format(Date())
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            // High-fidelity dynamic header row with premium styling
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = when (selectedTab) {
                                0 -> "Selamat pagi,"
                                else -> todayDateStr
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when (selectedTab) {
                                0 -> "Andi Pratama"
                                1 -> "Catatan Transaksi"
                                else -> "Kelola Anggaran"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 22.sp
                        )
                    }

                    // A round logo placeholder for a financial profile
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = Color(0xFFE0E7FF), // Indigo 100
                        shadowElevation = 2.dp
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text(
                                text = "AP",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFF4F46E5), // Indigo 600
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            // FAB displayed on Summary and Transactions tab to add items
            if (selectedTab == 0 || selectedTab == 1) {
                FloatingActionButton(
                    onClick = { viewModel.openAddTransactionSheet(null) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .navigationBarsPadding()
                        .padding(bottom = 12.dp)
                        .testTag("add_transaction_fab")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Tambah Catatan",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        },
        bottomBar = {
            // High-fidelity bottom navigation
            NavigationBar(
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(imageVector = Icons.Default.Home, contentDescription = "Ringkasan") },
                    label = { Text("Ringkasan", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_summary")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(imageVector = Icons.Default.List, contentDescription = "Transaksi") },
                    label = { Text("Transaksi", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_transactions")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(imageVector = Icons.Default.Warning, contentDescription = "Anggaran") },
                    label = { Text("Anggaran", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("tab_budgets")
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (selectedTab) {
                0 -> SummaryTab(
                    uiState = uiState,
                    onTimeframeSelect = { filter -> viewModel.setTimeFilter(filter) },
                    onTransactionClick = { tx -> viewModel.openAddTransactionSheet(tx) },
                    onNavigateToTransactions = { selectedTab = 1 }
                )
                1 -> TransactionsTab(
                    uiState = uiState,
                    onSearchQueryChange = { q -> viewModel.setSearchQuery(q) },
                    onTypeSelect = { t -> viewModel.setTypeFilter(t) },
                    onCategorySelect = { c -> viewModel.setCategoryFilter(c) },
                    onTransactionClick = { tx -> viewModel.openAddTransactionSheet(tx) }
                )
                2 -> BudgetTab(
                    uiState = uiState,
                    onSaveBudget = { category, amount -> viewModel.saveBudget(category, amount) },
                    onDeleteBudget = { b -> viewModel.deleteBudget(b) }
                )
            }
        }
    }

    // Modal Add / Edit Transaction
    if (uiState.isAddTransactionSheetOpen) {
        AddEditTransactionDialog(
            transaction = uiState.transactionToEdit,
            onDismiss = { viewModel.closeAddTransactionSheet() },
            onSave = { id, title, amount, type, category, date, note ->
                viewModel.saveTransaction(id, title, amount, type, category, date, note)
            },
            onDelete = { tx ->
                viewModel.deleteTransaction(tx)
            }
        )
    }
}

// Adjust padding slightly to prevent overlapping
private fun editTxPadding(selectedTab: Int): Modifier = Modifier

@Composable
fun SummaryTab(
    uiState: com.example.ui.viewmodel.FinanceUiState,
    onTimeframeSelect: (String) -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onNavigateToTransactions: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("summary_tab_content")
    ) {
        // Financial Balance Card
        val timeframeLabel = when (uiState.selectedTimeFilter) {
            "HARI_INI" -> "Hari Ini"
            "MINGGU_INI" -> "7 Hari Terakhir"
            "BULAN_INI" -> "Bulan Ini"
            else -> "Semua"
        }
        item {
            FinancialSummaryCard(
                totalBalance = uiState.totalBalance,
                totalIncome = uiState.totalIncome,
                totalExpense = uiState.totalExpense,
                timeframeLabel = timeframeLabel
            )
        }

        // Timeframe selector row
        item {
            TimeframeSelectorRow(
                selectedTimeFilter = uiState.selectedTimeFilter,
                onTimeframeSelect = onTimeframeSelect
            )
        }

        // Visual chart card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Distribusi Pengeluaran",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CustomDonutChart(categorySpendMap = uiState.categorySpendMap)
                }
            }
        }

        // Financial Advisor Tip
        item {
            FinancialTipsCard(totalIncome = uiState.totalIncome, totalExpense = uiState.totalExpense)
        }

        // Recent Transactions Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transaksi Terbaru",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Lihat Semua",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { onNavigateToTransactions() }
                )
            }
        }

        // Recent Transactions list (Limit to 3)
        val recentTransactions = uiState.transactions.take(3)
        if (recentTransactions.isEmpty()) {
            item {
                Text(
                    text = "Belum ada transaksi tercatat. Ketuk tombol '+' untuk menambah.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            items(recentTransactions) { tx ->
                TransactionItem(
                    transaction = tx,
                    onClick = { onTransactionClick(tx) }
                )
            }
        }

        // Bottom space spacer
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun TimeframeSelectorRow(
    selectedTimeFilter: String,
    onTimeframeSelect: (String) -> Unit
) {
    val options = listOf(
        "HARI_INI" to "Hari Ini",
        "MINGGU_INI" to "Minggu Ini",
        "BULAN_INI" to "Bulan Ini",
        "SEMUA" to "Semua"
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options) { (filterKey, label) ->
            val isSelected = selectedTimeFilter == filterKey
            val chipBg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            val chipTextCol = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(chipBg)
                    .clickable { onTimeframeSelect(filterKey) }
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .testTag("timeframe_chip_$filterKey"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = chipTextCol
                )
            }
        }
    }
}

@Composable
fun TransactionsTab(
    uiState: com.example.ui.viewmodel.FinanceUiState,
    onSearchQueryChange: (String) -> Unit,
    onTypeSelect: (String) -> Unit,
    onCategorySelect: (String) -> Unit,
    onTransactionClick: (Transaction) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("transactions_tab_content")
    ) {
        // Custom search field
        OutlinedTextField(
            value = uiState.searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = { Text("Cari deskripsi atau catatan...") },
            leadingIcon = { Icon(imageVector = Icons.Default.Search, contentDescription = "Cari") },
            trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(imageVector = Icons.Default.Clear, contentDescription = "Clear")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("transaction_search")
        )

        // Type filter chips (Semua, Pemasukan, Pengeluaran)
        val typeOptions = listOf(
            "SEMUA" to "Semua",
            Transaction.TYPE_INCOME to "Pemasukan",
            Transaction.TYPE_EXPENSE to "Pengeluaran"
        )
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(typeOptions) { (key, label) ->
                val isSelected = uiState.selectedTypeFilter == key
                val bg = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                val textCol = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .clickable { onTypeSelect(key) }
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                        .testTag("type_filter_$key"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = textCol
                    )
                }
            }
        }

        // Category filter chips
        val allCategories = listOf("SEMUA") + CategoryMetadata.Categories.map { it.name }
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(allCategories) { categoryName ->
                val isSelected = uiState.selectedCategoryFilter == categoryName
                val categoryColor = if (categoryName == "SEMUA") MaterialTheme.colorScheme.primary else CategoryMetadata.getCategoryColor(categoryName)
                val bg = if (isSelected) categoryColor.copy(alpha = 0.15f) else Color.Transparent
                val border = if (isSelected) categoryColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
                val textCol = if (isSelected) categoryColor else MaterialTheme.colorScheme.onSurfaceVariant

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(bg)
                        .clickable { onCategorySelect(categoryName) }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                        .testTag("category_filter_$categoryName")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(2.dp)
                    ) {
                        if (categoryName != "SEMUA") {
                            Surface(
                                modifier = Modifier.size(6.dp),
                                shape = CircleShape,
                                color = categoryColor
                            ) {}
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = categoryName,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = textCol
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Group transactions by Date for beautiful structured sections
        val groupedTransactions = remember(uiState.filteredTransactions) {
            uiState.filteredTransactions.groupBy { tx -> Formatters.formatDate(tx.date) }
        }

        if (groupedTransactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Tidak Ada Transaksi Ditemukan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Coba ubah filter pencarian atau jenis kategori Anda.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                groupedTransactions.forEach { (dateStr, txList) ->
                    item {
                        Text(
                            text = dateStr,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        )
                    }
                    items(txList) { tx ->
                        TransactionItem(
                            transaction = tx,
                            onClick = { onTransactionClick(tx) }
                        )
                    }
                }
                item { Spacer(modifier = Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun BudgetTab(
    uiState: com.example.ui.viewmodel.FinanceUiState,
    onSaveBudget: (category: String, amount: Double) -> Unit,
    onDeleteBudget: (com.example.data.model.Budget) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("budget_tab_content")
    ) {
        // High fidelity advice card
        item {
            FinancialTipsCard(totalIncome = uiState.totalIncome, totalExpense = uiState.totalExpense)
        }

        // Budget list section
        item {
            BudgetSection(
                budgets = uiState.budgets,
                categorySpendMap = uiState.categorySpendMap,
                onSaveBudget = onSaveBudget,
                onDeleteBudget = onDeleteBudget
            )
        }

        // Spacing
        item { Spacer(modifier = Modifier.height(24.dp)) }
    }
}

@Composable
fun FinancialTipsCard(
    totalIncome: Double,
    totalExpense: Double,
    modifier: Modifier = Modifier
) {
    val tipMessage = remember(totalIncome, totalExpense) {
        when {
            totalExpense == 0.0 -> {
                "Asisten: Belum ada pengeluaran tercatat bulan ini. Mulailah mencatat transaksi belanja harian Anda secara tertib!"
            }
            totalIncome == 0.0 -> {
                "Asisten: Anda hanya mencatat pengeluaran. Harap masukkan data pendapatan sampingan atau gaji pokok agar kalkulasi saldo tetap akurat."
            }
            totalExpense > totalIncome -> {
                "Peringatan: Pengeluaran Anda melebihi pemasukan bulan ini! Segera rem belanja non-esensial dan buat catatan prioritas kebutuhan pokok."
            }
            totalExpense > 0.7 * totalIncome -> {
                "Waspada: Pengeluaran Anda sudah melebihi 70% dari total pendapatan (${String.format("%.1f", (totalExpense / totalIncome) * 100)}%). Kurangi belanja impulsif!"
            }
            totalExpense <= 0.3 * totalIncome -> {
                "Luar Biasa: Anda berhasil menabung dan berinvestasi lebih dari 70% pendapatan Anda bulan ini. Ini performa finansial yang sangat mengagumkan!"
            }
            else -> {
                "Tips: Pengeluaran terkendali dengan baik (sekitar ${String.format("%.0f", (totalExpense / totalIncome) * 100)}% dari pemasukan). Sisihkan minimal 20% langsung ke instrumen reksa dana atau tabungan berjangka."
            }
        }
    }

    val isAlert = totalExpense > totalIncome || (totalExpense > 0.7 * totalIncome && totalIncome > 0.0)
    val cardBg = if (isAlert) Color(0xFFFFEBEE) else Color(0xFFE8F5E9)
    val contentCol = if (isAlert) Color(0xFFC62828) else Color(0xFF2E7D32)
    val icon = if (isAlert) Icons.Default.Warning else Icons.Default.Info

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "Tips Finansial",
                tint = contentCol,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Asisten Finansial Pintar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = contentCol
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = tipMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = contentCol.copy(alpha = 0.9f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}
