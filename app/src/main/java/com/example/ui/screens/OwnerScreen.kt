package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Employee
import com.example.data.InventoryItem
import com.example.data.TransactionRecord
import com.example.ui.MaktabiViewModel
import com.example.ui.components.AddEmployeeDialog
import com.example.ui.components.AddExpenseDialog
import com.example.ui.components.AddNewProductDialog
import com.example.ui.components.AdjustCapitalDialog
import com.example.ui.components.AuditLogsCard
import com.example.ui.components.EmployeesListCard
import com.example.ui.components.FinancialOverviewCard
import com.example.ui.components.GeofenceSettingsCard
import com.example.ui.components.GeofenceSettingsDialog
import com.example.ui.components.InventoryStocktakeCard
import com.example.ui.components.SalaryCalculationDialog
import com.example.ui.components.StocktakeDialog
import com.example.ui.theme.MaktabiEmerald
import com.example.ui.theme.MaktabiNavy
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OwnerScreen(
    viewModel: MaktabiViewModel,
    config: com.example.data.OfficeConfig?,
    employees: List<Employee>,
    transactions: List<TransactionRecord>,
    attendanceRecords: List<com.example.data.AttendanceRecord>,
    inventoryItems: List<InventoryItem>,
    auditLogs: List<com.example.data.AuditLog>,
    onShowReceipt: (TransactionRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    // Dialog states
    var showAdjustCapital by remember { mutableStateOf(false) }
    var showAddEmployee by remember { mutableStateOf(false) }
    var selectedEmployeeForSalary by remember { mutableStateOf<Employee?>(null) }
    var showGeofenceDialog by remember { mutableStateOf(false) }
    var selectedItemForStocktake by remember { mutableStateOf<InventoryItem?>(null) }
    var showAddExpense by remember { mutableStateOf(false) }
    var showAddProduct by remember { mutableStateOf(false) }

    // Filter state for transactions
    var selectedFilter by remember { mutableStateOf("ALL") }

    // Filter today's figures
    val todayStart = remember {
        val cal = java.util.Calendar.getInstance()
        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
        cal.set(java.util.Calendar.MINUTE, 0)
        cal.set(java.util.Calendar.SECOND, 0)
        cal.timeInMillis
    }

    val todayTransactions = transactions.filter { it.timestamp >= todayStart }
    val todayRevenues = todayTransactions.sumOf { it.commission }
    val todayExpenses = viewModel.cashboxMovements.value.filter { it.timestamp >= todayStart }.sumOf { it.amount }

    val filteredTransactions = when (selectedFilter) {
        "BILLS" -> transactions.filter { it.type == "BILL_PAYMENT" }
        "TRANSFERS" -> transactions.filter { it.type in listOf("DEPOSIT", "WITHDRAWAL", "WALLET_TRANSFER") }
        "TICKETS" -> transactions.filter { it.type == "TICKET" }
        else -> transactions
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("owner_screen_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Owner Identity Header
        item {
            OwnerHeaderCard(config = config)
        }

        // Financial Overview Card
        item {
            FinancialOverviewCard(
                config = config,
                todayRevenues = todayRevenues,
                todayExpenses = todayExpenses,
                onAdjustCapital = { showAdjustCapital = true },
                onAddExpense = { showAddExpense = true }
            )
        }

        // Employees List & Payroll Card
        item {
            EmployeesListCard(
                employees = employees,
                attendanceToday = attendanceRecords.filter { it.timestamp >= todayStart },
                onAddEmployee = { showAddEmployee = true },
                onCalculateSalary = { emp -> selectedEmployeeForSalary = emp },
                onDeleteEmployee = { emp -> viewModel.deleteEmployee(emp, "طلب المالك حذف حساب الموظف") }
            )
        }

        // Geofence Card
        item {
            GeofenceSettingsCard(
                config = config,
                onOpenSettings = { showGeofenceDialog = true }
            )
        }

        // Inventory & Stocktake Card
        item {
            InventoryStocktakeCard(
                items = inventoryItems,
                onStocktake = { item -> selectedItemForStocktake = item },
                onAddNewProduct = { showAddProduct = true }
            )
        }

        // Audit Logs Card
        item {
            AuditLogsCard(logs = auditLogs)
        }

        // General Transactions Ledger Section
        item {
            TransactionsLedgerCard(
                transactions = filteredTransactions,
                selectedFilter = selectedFilter,
                onFilterChanged = { selectedFilter = it },
                onShowReceipt = onShowReceipt
            )
        }
    }

    // Dialogs
    if (showAdjustCapital) {
        AdjustCapitalDialog(
            config = config,
            onDismiss = { showAdjustCapital = false },
            onConfirm = { cap, cash, reason ->
                viewModel.adjustCapital(cap, cash, reason)
                showAdjustCapital = false
            }
        )
    }

    if (showAddEmployee) {
        AddEmployeeDialog(
            onDismiss = { showAddEmployee = false },
            onConfirm = { emp ->
                viewModel.saveEmployee(emp, isEdit = false)
                showAddEmployee = false
            }
        )
    }

    selectedEmployeeForSalary?.let { emp ->
        SalaryCalculationDialog(
            employee = emp,
            onDismiss = { selectedEmployeeForSalary = null }
        )
    }

    if (showGeofenceDialog) {
        GeofenceSettingsDialog(
            config = config,
            onDismiss = { showGeofenceDialog = false },
            onSave = { radius, lat, lng ->
                viewModel.updateGeofence(radius, lat, lng)
                showGeofenceDialog = false
            }
        )
    }

    selectedItemForStocktake?.let { item ->
        StocktakeDialog(
            item = item,
            onDismiss = { selectedItemForStocktake = null },
            onConfirm = { counted, reason ->
                viewModel.performStocktake(item, counted, reason)
                selectedItemForStocktake = null
            }
        )
    }

    if (showAddExpense) {
        AddExpenseDialog(
            onDismiss = { showAddExpense = false },
            onConfirm = { title, cat, amt, notes ->
                viewModel.recordExpense(title, cat, amt, notes)
                showAddExpense = false
            }
        )
    }

    if (showAddProduct) {
        AddNewProductDialog(
            onDismiss = { showAddProduct = false },
            onConfirm = { item ->
                viewModel.addInventoryItem(item)
                showAddProduct = false
            }
        )
    }
}

@Composable
private fun OwnerHeaderCard(config: com.example.data.OfficeConfig?) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaktabiNavy),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = "المالك",
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "واجهة المالك السيادية",
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 17.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = MaktabiEmerald,
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "صلاحيات كاملة",
                            color = Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = config?.officeName ?: "مكتب مكتبي للخدمات والدفع",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
                Text(
                    text = config?.officeAddress ?: "شارع الجمهورية، القاهرة",
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun TransactionsLedgerCard(
    transactions: List<TransactionRecord>,
    selectedFilter: String,
    onFilterChanged: (String) -> Unit,
    onShowReceipt: (TransactionRecord) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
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
                        imageVector = Icons.Default.Receipt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "دفتر العمليات الشامل",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Badge(containerColor = MaterialTheme.colorScheme.primary) {
                    Text("${transactions.size}")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = (selectedFilter == "ALL"),
                        onClick = { onFilterChanged("ALL") },
                        label = { Text("الكل (${transactions.size})") }
                    )
                }
                item {
                    FilterChip(
                        selected = (selectedFilter == "BILLS"),
                        onClick = { onFilterChanged("BILLS") },
                        label = { Text("الفواتير") }
                    )
                }
                item {
                    FilterChip(
                        selected = (selectedFilter == "TRANSFERS"),
                        onClick = { onFilterChanged("TRANSFERS") },
                        label = { Text("سحب وإيداع") }
                    )
                }
                item {
                    FilterChip(
                        selected = (selectedFilter == "TICKETS"),
                        onClick = { onFilterChanged("TICKETS") },
                        label = { Text("التذاكر") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val dateFormat = SimpleDateFormat("MM/dd HH:mm", Locale.getDefault())

            if (transactions.isEmpty()) {
                Text(
                    text = "لا توجد معاملات مسجلة في هذا التصنيف",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                transactions.take(15).forEach { txn ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        onClick = { onShowReceipt(txn) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = txn.serviceName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "العميل: ${txn.customerName} (${txn.customerPhone}) • الموظف: ${txn.employeeName}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${txn.id} • ${dateFormat.format(Date(txn.timestamp))}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "${txn.totalAmount} ج.م",
                                    fontWeight = FontWeight.Bold,
                                    color = MaktabiEmerald,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "+عمولة: ${txn.commission}ج",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
