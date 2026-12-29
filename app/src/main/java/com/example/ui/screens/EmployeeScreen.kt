package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AttendanceRecord
import com.example.data.Employee
import com.example.data.OfficeConfig
import com.example.data.TransactionRecord
import com.example.ui.MaktabiViewModel
import com.example.ui.components.AttendanceGeofenceCard
import com.example.ui.components.EmployeeHeaderCard
import com.example.ui.components.EmployeeShiftHistoryCard
import com.example.ui.components.ExecuteServiceDialog
import com.example.ui.components.ServiceItem
import com.example.ui.components.ServicesListCard

@Composable
fun EmployeeScreen(
    viewModel: MaktabiViewModel,
    employee: Employee?,
    config: OfficeConfig?,
    attendanceToday: List<AttendanceRecord>,
    myTransactions: List<TransactionRecord>,
    onLockToOwner: () -> Unit,
    onShowReceipt: (TransactionRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeServiceToExecute by remember { mutableStateOf<ServiceItem?>(null) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("employee_screen_lazy_column"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Employee Header & Lock to Owner
        item {
            EmployeeHeaderCard(
                employee = employee,
                config = config,
                onLockToOwner = onLockToOwner
            )
        }

        // Attendance & Geofence Check-in Card
        item {
            AttendanceGeofenceCard(
                config = config,
                attendanceToday = attendanceToday,
                onCheckIn = { simulateInside ->
                    viewModel.recordAttendance(type = "CHECK_IN", simulateInsideGeofence = simulateInside)
                },
                onCheckOut = { simulateInside ->
                    viewModel.recordAttendance(type = "CHECK_OUT", simulateInsideGeofence = simulateInside)
                }
            )
        }

        // All Comprehensive Financial & Payment Services (Vertical list cards)
        item {
            ServicesListCard(
                onSelectService = { service ->
                    activeServiceToExecute = service
                }
            )
        }

        // Current Shift Operations History Card
        item {
            EmployeeShiftHistoryCard(
                transactions = myTransactions,
                onShowReceipt = onShowReceipt
            )
        }
    }

    // Interactive Service Execution Dialog
    activeServiceToExecute?.let { service ->
        ExecuteServiceDialog(
            serviceType = service.id,
            initialServiceName = service.subServices.firstOrNull() ?: service.title,
            subServices = service.subServices,
            onDismiss = { activeServiceToExecute = null },
            onConfirm = { serviceName, custName, custPhone, amount, commission, notes ->
                viewModel.executeService(
                    type = service.id,
                    serviceName = serviceName,
                    customerName = custName,
                    customerPhone = custPhone,
                    amount = amount,
                    commission = commission,
                    notes = notes
                )
                activeServiceToExecute = null
            }
        )
    }
}
