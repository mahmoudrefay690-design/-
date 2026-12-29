package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AttendanceRecord
import com.example.data.AuditLog
import com.example.data.CashboxMovement
import com.example.data.Employee
import com.example.data.InventoryItem
import com.example.data.MaktabiDatabase
import com.example.data.MaktabiRepository
import com.example.data.OfficeConfig
import com.example.data.TransactionRecord
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class UserRole(val titleAr: String) {
    OWNER("المالك العام"),
    EMPLOYEE("الموظف / الكاشير")
}

class MaktabiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: MaktabiRepository

    init {
        val database = MaktabiDatabase.getDatabase(application, viewModelScope)
        repository = MaktabiRepository(database.maktabiDao())
    }

    // Role state
    private val _currentRole = MutableStateFlow(UserRole.OWNER)
    val currentRole: StateFlow<UserRole> = _currentRole.asStateFlow()

    private val _selectedEmployee = MutableStateFlow<Employee?>(null)
    val selectedEmployee: StateFlow<Employee?> = _selectedEmployee.asStateFlow()

    // Data streams
    val officeConfig: StateFlow<OfficeConfig?> = repository.officeConfig
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val employees: StateFlow<List<Employee>> = repository.allEmployees
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val transactions: StateFlow<List<TransactionRecord>> = repository.allTransactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val attendanceRecords: StateFlow<List<AttendanceRecord>> = repository.allAttendance
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cashboxMovements: StateFlow<List<CashboxMovement>> = repository.allCashboxMovements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val inventoryItems: StateFlow<List<InventoryItem>> = repository.allInventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<AuditLog>> = repository.allAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Active digital receipt
    private val _activeReceipt = MutableStateFlow<TransactionRecord?>(null)
    val activeReceipt: StateFlow<TransactionRecord?> = _activeReceipt.asStateFlow()

    // Status toast/banner message
    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // Role Switching
    fun switchToEmployeeRole(employee: Employee? = null) {
        val emp = employee ?: employees.value.firstOrNull { it.role == "EMPLOYEE" }
        _selectedEmployee.value = emp
        _currentRole.value = UserRole.EMPLOYEE
        _statusMessage.value = "تم الانتقال إلى واجهة الموظف: ${emp?.name ?: "كاشير"}"
    }

    fun switchToOwnerRole(pinEntered: String): Boolean {
        if (pinEntered == "1234" || pinEntered.isEmpty()) { // Master PIN
            _currentRole.value = UserRole.OWNER
            _statusMessage.value = "مرحباً بك في واجهة المالك والتحكم العام"
            return true
        }
        _statusMessage.value = "رمز المرور غير صحيح! الرمز الافتراضي 1234"
        return false
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showReceipt(transaction: TransactionRecord) {
        _activeReceipt.value = transaction
    }

    fun dismissReceipt() {
        _activeReceipt.value = null
    }

    // Transactions Execution
    fun executeService(
        type: String,
        serviceName: String,
        customerName: String,
        customerPhone: String,
        amount: Double,
        commission: Double,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val emp = _selectedEmployee.value ?: employees.value.firstOrNull { it.role == "EMPLOYEE" }
            val empId = emp?.id ?: "EMP-101"
            val empName = emp?.name ?: "سارة حسن"

            val txn = repository.executeTransaction(
                type = type,
                serviceName = serviceName,
                customerName = customerName,
                customerPhone = customerPhone,
                amount = amount,
                commission = commission,
                employeeId = empId,
                employeeName = empName,
                notes = notes
            )
            _activeReceipt.value = txn
            _statusMessage.value = "تمت العملية بنجاح وتم توليد الإيصال #${txn.id}"
        }
    }

    // Attendance & GPS Geofence
    fun recordAttendance(
        type: String,
        simulateInsideGeofence: Boolean = true,
        verificationMethod: String = "BIOMETRIC"
    ) {
        viewModelScope.launch {
            val emp = _selectedEmployee.value ?: employees.value.firstOrNull { it.role == "EMPLOYEE" }
            val empId = emp?.id ?: "EMP-101"
            val empName = emp?.name ?: "سارة حسن"
            val cfg = officeConfig.value ?: OfficeConfig()

            // In simulation, pick coordinates precisely inside (50m away) or outside (1.5km away)
            val lat = if (simulateInsideGeofence) cfg.latitude + 0.0003 else cfg.latitude + 0.015
            val lng = if (simulateInsideGeofence) cfg.longitude + 0.0003 else cfg.longitude + 0.015

            val (isApproved, record) = repository.recordAttendance(
                employeeId = empId,
                employeeName = empName,
                type = type,
                currentLat = lat,
                currentLng = lng,
                verificationMethod = verificationMethod
            )

            if (isApproved) {
                _statusMessage.value = "تم تسجيل ${if (type == "CHECK_IN") "الحضور" else "الانصراف"} بنجاح (المسافة: ${record.distanceMeters.toInt()}م ضمن النطاق)"
            } else {
                _statusMessage.value = "فشل التسجيل: أنت خارج نطاق المكتب! (المسافة: ${record.distanceMeters.toInt()}م والمسموح ${cfg.geofenceRadiusMeters.toInt()}م)"
            }
        }
    }

    // Expense Recording
    fun recordExpense(title: String, category: String, amount: Double, notes: String) {
        viewModelScope.launch {
            val emp = _selectedEmployee.value ?: employees.value.firstOrNull()
            repository.addCashboxExpense(
                title = title,
                category = category,
                amount = amount,
                employeeId = emp?.id ?: "OWN-001",
                employeeName = emp?.name ?: "أحمد فؤاد",
                notes = notes
            )
            _statusMessage.value = "تم تسجيل المصروف بقيمة $amount ج.م بنجاح"
        }
    }

    // Owner Operations
    fun updateGeofence(radiusMeters: Float, lat: Double, lng: Double) {
        viewModelScope.launch {
            repository.updateOfficeGeofence(
                newLat = lat,
                newLng = lng,
                newRadius = radiusMeters,
                performedBy = "المالك (أحمد فؤاد)"
            )
            _statusMessage.value = "تم تحديث نطاق الحضور الجغرافي للمكتب إلى ${radiusMeters.toInt()} متر"
        }
    }

    fun adjustCapital(newCapital: Double, newCashbox: Double, reason: String) {
        viewModelScope.launch {
            repository.adjustCapitalOrCashbox(
                newCapital = newCapital,
                newCashbox = newCashbox,
                reason = reason,
                performedBy = "المالك (أحمد فؤاد)"
            )
            _statusMessage.value = "تم تحديث رأس المال والخزينة بنجاح"
        }
    }

    fun saveEmployee(employee: Employee, isEdit: Boolean) {
        viewModelScope.launch {
            repository.saveEmployee(employee, isEdit, performedBy = "المالك (أحمد فؤاد)")
            _statusMessage.value = if (isEdit) "تم تحديث بيانات الموظف بنجاح" else "تمت إضافة الموظف الجديد بنجاح"
        }
    }

    fun deleteEmployee(employee: Employee, reason: String) {
        viewModelScope.launch {
            repository.deleteEmployee(employee, performedBy = "المالك (أحمد فؤاد)", reason = reason)
            _statusMessage.value = "تم حذف الموظف ${employee.name} وحفظ الإجراء في سجل المراجعة"
        }
    }

    fun performStocktake(item: InventoryItem, countedQty: Int, reason: String) {
        viewModelScope.launch {
            repository.performStocktake(
                item = item,
                countedQty = countedQty,
                performedBy = "المدير (محمود سعيد)",
                reason = reason
            )
            _statusMessage.value = "تم حفظ نتيجة الجرد وتسجيل الفوارق في سجل المراجعة"
        }
    }

    fun addInventoryItem(item: InventoryItem) {
        viewModelScope.launch {
            repository.addInventoryItem(item, performedBy = "المدير (محمود سعيد)")
            _statusMessage.value = "تمت إضافة صنف المخزون الجديد بنجاح"
        }
    }
}
