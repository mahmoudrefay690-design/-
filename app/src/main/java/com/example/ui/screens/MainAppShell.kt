package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.MaktabiViewModel
import com.example.ui.UserRole
import com.example.ui.components.DigitalReceiptDialog
import com.example.ui.theme.MaktabiEmerald
import com.example.ui.theme.MaktabiNavy
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppShell(
    viewModel: MaktabiViewModel,
    modifier: Modifier = Modifier
) {
    // Collect data streams reactively
    val currentRole by viewModel.currentRole.collectAsStateWithLifecycle()
    val activeEmployee by viewModel.selectedEmployee.collectAsStateWithLifecycle()
    val officeConfig by viewModel.officeConfig.collectAsStateWithLifecycle()
    val employees by viewModel.employees.collectAsStateWithLifecycle()
    val transactions by viewModel.transactions.collectAsStateWithLifecycle()
    val attendanceRecords by viewModel.attendanceRecords.collectAsStateWithLifecycle()
    val inventoryItems by viewModel.inventoryItems.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val activeReceipt by viewModel.activeReceipt.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    var showPinDialog by remember { mutableStateOf(false) }
    var enteredPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf(false) }

    // Auto dismiss status message after 4 seconds
    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(4000)
            viewModel.clearStatusMessage()
        }
    }

    // Force RTL layout for authentic Arabic fintech experience
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            topBar = {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "مكتبي",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = if (currentRole == UserRole.OWNER) "واجهة المالك (التحكم العام)" else "واجهة الموظف (${activeEmployee?.name ?: "كاشير"})",
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    },
                    navigationIcon = {
                        // Current role badge indicator
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (currentRole == UserRole.OWNER) MaktabiEmerald else Color.White.copy(alpha = 0.2f),
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .testTag("role_badge_indicator")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (currentRole == UserRole.OWNER) Icons.Default.Shield else Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (currentRole == UserRole.OWNER) "المالك" else "موظف",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    },
                    actions = {
                        // Role switcher button
                        Button(
                            onClick = {
                                if (currentRole == UserRole.OWNER) {
                                    // Switch directly to employee
                                    viewModel.switchToEmployeeRole()
                                } else {
                                    // Prompt for owner PIN
                                    enteredPin = ""
                                    pinError = false
                                    showPinDialog = true
                                }
                            },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = Color.White.copy(alpha = 0.25f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .testTag("role_switch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.SwapHoriz,
                                contentDescription = "تبديل الواجهة",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (currentRole == UserRole.OWNER) "واجهة الموظف" else "واجهة المالك",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaktabiNavy
                    )
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(MaterialTheme.colorScheme.background)
            ) {
                // Main Screens based on active role
                if (currentRole == UserRole.OWNER) {
                    OwnerScreen(
                        viewModel = viewModel,
                        config = officeConfig,
                        employees = employees,
                        transactions = transactions,
                        attendanceRecords = attendanceRecords,
                        inventoryItems = inventoryItems,
                        auditLogs = auditLogs,
                        onShowReceipt = { txn -> viewModel.showReceipt(txn) }
                    )
                } else {
                    val todayStart = remember {
                        val cal = java.util.Calendar.getInstance()
                        cal.set(java.util.Calendar.HOUR_OF_DAY, 0)
                        cal.set(java.util.Calendar.MINUTE, 0)
                        cal.set(java.util.Calendar.SECOND, 0)
                        cal.timeInMillis
                    }
                    val myShiftTransactions = transactions.filter {
                        it.employeeId == (activeEmployee?.id ?: "EMP-101") && it.timestamp >= todayStart
                    }
                    val myAttendanceToday = attendanceRecords.filter {
                        it.employeeId == (activeEmployee?.id ?: "EMP-101") && it.timestamp >= todayStart
                    }

                    EmployeeScreen(
                        viewModel = viewModel,
                        employee = activeEmployee,
                        config = officeConfig,
                        attendanceToday = myAttendanceToday,
                        myTransactions = myShiftTransactions,
                        onLockToOwner = {
                            enteredPin = ""
                            pinError = false
                            showPinDialog = true
                        },
                        onShowReceipt = { txn -> viewModel.showReceipt(txn) }
                    )
                }

                // Floating Banner for feedback/status
                AnimatedVisibility(
                    visible = statusMessage != null,
                    enter = slideInVertically() + fadeIn(),
                    exit = slideOutVertically() + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaktabiNavy,
                        tonalElevation = 8.dp,
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { viewModel.clearStatusMessage() }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = MaktabiEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = statusMessage ?: "",
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            IconButton(
                                onClick = { viewModel.clearStatusMessage() },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "إغلاق",
                                    tint = Color.White.copy(alpha = 0.7f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Digital Receipt Dialog if active
        activeReceipt?.let { txn ->
            DigitalReceiptDialog(
                transaction = txn,
                config = officeConfig,
                onDismiss = { viewModel.dismissReceipt() }
            )
        }

        // PIN Lock Dialog for switching to Owner
        if (showPinDialog) {
            AlertDialog(
                onDismissRequest = { showPinDialog = false },
                title = { Text("الدخول لواجهة المالك الخاصة", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "أدخل رمز مرور المالك العام (رمز الحماية الافتراضي: 1234)",
                            style = MaterialTheme.typography.bodySmall
                        )
                        OutlinedTextField(
                            value = enteredPin,
                            onValueChange = {
                                enteredPin = it
                                pinError = false
                            },
                            label = { Text("رمز المرور (PIN)") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            isError = pinError,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("owner_pin_input")
                        )
                        if (pinError) {
                            Text(
                                text = "رمز المرور غير صحيح! الرمز الافتراضي 1234",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val success = viewModel.switchToOwnerRole(enteredPin)
                            if (success) {
                                showPinDialog = false
                            } else {
                                pinError = true
                            }
                        },
                        modifier = Modifier.testTag("submit_pin_btn")
                    ) {
                        Text("دخول")
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showPinDialog = false }) {
                        Text("إلغاء")
                    }
                }
            )
        }
    }
}
