package com.example.data

import android.location.Location
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

class MaktabiRepository(private val dao: MaktabiDao) {

    val allEmployees: Flow<List<Employee>> = dao.getAllEmployees()
    val officeConfig: Flow<OfficeConfig?> = dao.getOfficeConfig()
    val allTransactions: Flow<List<TransactionRecord>> = dao.getAllTransactions()
    val allAttendance: Flow<List<AttendanceRecord>> = dao.getAllAttendance()
    val allCashboxMovements: Flow<List<CashboxMovement>> = dao.getAllCashboxMovements()
    val allInventory: Flow<List<InventoryItem>> = dao.getAllInventory()
    val allAuditLogs: Flow<List<AuditLog>> = dao.getAllAuditLogs()

    fun getTransactionsForEmployee(empId: String): Flow<List<TransactionRecord>> {
        return dao.getTransactionsByEmployee(empId)
    }

    fun getAttendanceForEmployee(empId: String): Flow<List<AttendanceRecord>> {
        return dao.getAttendanceByEmployee(empId)
    }

    suspend fun executeTransaction(
        type: String,
        serviceName: String,
        customerName: String,
        customerPhone: String,
        amount: Double,
        commission: Double,
        employeeId: String,
        employeeName: String,
        notes: String
    ): TransactionRecord {
        val totalAmount = amount + commission
        val datePrefix = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Date())
        val randomSuffix = Random.nextInt(1000, 9999)
        val txnId = "TXN-$datePrefix-$randomSuffix"

        val transaction = TransactionRecord(
            id = txnId,
            type = type,
            serviceName = serviceName,
            customerName = customerName.ifBlank { "عميل عام" },
            customerPhone = customerPhone.ifBlank { "01000000000" },
            amount = amount,
            commission = commission,
            totalAmount = totalAmount,
            employeeId = employeeId,
            employeeName = employeeName,
            timestamp = System.currentTimeMillis(),
            status = "SUCCESS",
            notes = notes
        )

        dao.insertTransaction(transaction)

        // Update Cashbox based on transaction type
        val currentConfig = dao.getOfficeConfig().firstOrNull() ?: OfficeConfig()
        val updatedCashbox = when (type) {
            "DEPOSIT" -> currentConfig.currentCashbox + amount + commission
            "WITHDRAWAL" -> currentConfig.currentCashbox - amount + commission
            "BILL_PAYMENT", "TOPUP", "WALLET_TRANSFER", "TICKET" -> currentConfig.currentCashbox + commission
            else -> currentConfig.currentCashbox + commission
        }

        dao.saveOfficeConfig(currentConfig.copy(currentCashbox = updatedCashbox))

        return transaction
    }

    suspend fun recordAttendance(
        employeeId: String,
        employeeName: String,
        type: String, // "CHECK_IN", "CHECK_OUT"
        currentLat: Double,
        currentLng: Double,
        verificationMethod: String = "BIOMETRIC"
    ): Pair<Boolean, AttendanceRecord> {
        val config = dao.getOfficeConfig().firstOrNull() ?: OfficeConfig()
        val results = FloatArray(1)
        Location.distanceBetween(
            currentLat, currentLng,
            config.latitude, config.longitude,
            results
        )
        val distanceMeters = results[0]
        val isWithinGeofence = distanceMeters <= config.geofenceRadiusMeters

        val status = if (isWithinGeofence) "APPROVED" else "REJECTED_OUT_OF_BOUNDS"

        val record = AttendanceRecord(
            employeeId = employeeId,
            employeeName = employeeName,
            type = type,
            timestamp = System.currentTimeMillis(),
            latitude = currentLat,
            longitude = currentLng,
            isWithinGeofence = isWithinGeofence,
            distanceMeters = distanceMeters,
            verificationMethod = verificationMethod,
            status = status
        )

        dao.insertAttendance(record)
        return Pair(isWithinGeofence, record)
    }

    suspend fun addCashboxExpense(
        title: String,
        category: String,
        amount: Double,
        employeeId: String,
        employeeName: String,
        notes: String
    ) {
        val movement = CashboxMovement(
            type = "EXPENSE",
            title = title,
            category = category,
            amount = amount,
            employeeId = employeeId,
            employeeName = employeeName,
            timestamp = System.currentTimeMillis(),
            notes = notes
        )
        dao.insertCashboxMovement(movement)

        val config = dao.getOfficeConfig().firstOrNull() ?: OfficeConfig()
        dao.saveOfficeConfig(config.copy(currentCashbox = config.currentCashbox - amount))

        dao.insertAuditLog(
            AuditLog(
                action = "RECORD_EXPENSE",
                targetEntity = "CashboxMovement",
                oldValue = "Cashbox: ${config.currentCashbox}",
                newValue = "Cashbox: ${config.currentCashbox - amount}",
                performedBy = employeeName,
                userRole = "EMPLOYEE",
                reason = "تسجيل مصروف: $title بمبلغ $amount ج.م ($category)"
            )
        )
    }

    suspend fun updateOfficeGeofence(
        newLat: Double,
        newLng: Double,
        newRadius: Float,
        performedBy: String
    ) {
        val config = dao.getOfficeConfig().firstOrNull() ?: OfficeConfig()
        val oldStr = "Lat:${config.latitude}, Lng:${config.longitude}, R:${config.geofenceRadiusMeters}m"
        val newStr = "Lat:$newLat, Lng:$newLng, R:${newRadius}m"

        dao.saveOfficeConfig(
            config.copy(
                latitude = newLat,
                longitude = newLng,
                geofenceRadiusMeters = newRadius
            )
        )

        dao.insertAuditLog(
            AuditLog(
                action = "GEOFENCE_ADJUSTMENT",
                targetEntity = "OfficeConfig",
                oldValue = oldStr,
                newValue = newStr,
                performedBy = performedBy,
                userRole = "OWNER",
                reason = "تعديل إحداثيات ونطاق الحضور الجغرافي للمكتب"
            )
        )
    }

    suspend fun adjustCapitalOrCashbox(
        newCapital: Double,
        newCashbox: Double,
        reason: String,
        performedBy: String
    ) {
        val config = dao.getOfficeConfig().firstOrNull() ?: OfficeConfig()
        val oldStr = "Capital:${config.initialCapital}, Cashbox:${config.currentCashbox}"
        val newStr = "Capital:$newCapital, Cashbox:$newCashbox"

        dao.saveOfficeConfig(
            config.copy(
                initialCapital = newCapital,
                currentCashbox = newCashbox
            )
        )

        dao.insertAuditLog(
            AuditLog(
                action = "CASHBOX_ADJUSTMENT",
                targetEntity = "OfficeConfig",
                oldValue = oldStr,
                newValue = newStr,
                performedBy = performedBy,
                userRole = "OWNER",
                reason = reason.ifBlank { "تعديل رصيد الخزينة ورأس المال" }
            )
        )
    }

    suspend fun saveEmployee(employee: Employee, isEdit: Boolean, performedBy: String) {
        dao.insertEmployee(employee)
        dao.insertAuditLog(
            AuditLog(
                action = if (isEdit) "UPDATE_EMPLOYEE" else "ADD_EMPLOYEE",
                targetEntity = "Employee:${employee.id}",
                oldValue = if (isEdit) "تحديث بيانات الموظف" else "جديد",
                newValue = "الاسم: ${employee.name}, الوظيفة: ${employee.jobTitle}, الراتب: ${employee.baseSalary}",
                performedBy = performedBy,
                userRole = "OWNER",
                reason = if (isEdit) "تعديل بيانات وصلاحيات الموظف" else "إضافة موظف جديد للمكتب"
            )
        )
    }

    suspend fun deleteEmployee(employee: Employee, performedBy: String, reason: String) {
        dao.deleteEmployee(employee)
        dao.insertAuditLog(
            AuditLog(
                action = "DELETE_EMPLOYEE",
                targetEntity = "Employee:${employee.id}",
                oldValue = employee.name,
                newValue = "DELETED",
                performedBy = performedBy,
                userRole = "OWNER",
                reason = reason.ifBlank { "إنهاء خدمة وحذف حساب الموظف" }
            )
        )
    }

    suspend fun performStocktake(
        item: InventoryItem,
        countedQty: Int,
        performedBy: String,
        reason: String
    ) {
        val diff = countedQty - item.currentQuantity
        val oldVal = "الكمية المسجلة: ${item.currentQuantity}"
        val newVal = "الكمية الفعلية: $countedQty (الفارق: ${if (diff >= 0) "+$diff" else "$diff"})"

        dao.updateInventoryItem(
            item.copy(
                currentQuantity = countedQty,
                lastStocktakeCount = countedQty,
                lastUpdated = System.currentTimeMillis()
            )
        )

        dao.insertAuditLog(
            AuditLog(
                action = "STOCKTAKE_AUDIT",
                targetEntity = "Inventory:${item.name}",
                oldValue = oldVal,
                newValue = newVal,
                performedBy = performedBy,
                userRole = "MANAGER",
                reason = reason.ifBlank { "جرد دوري للمخزون ومطابقة الفعلي بالدفترى" }
            )
        )
    }

    suspend fun addInventoryItem(item: InventoryItem, performedBy: String) {
        dao.insertInventoryItem(item)
        dao.insertAuditLog(
            AuditLog(
                action = "ADD_INVENTORY",
                targetEntity = "Inventory:${item.name}",
                oldValue = "جديد",
                newValue = "الكمية: ${item.currentQuantity}, سعر الشراء: ${item.unitCost}",
                performedBy = performedBy,
                userRole = "MANAGER",
                reason = "إضافة صنف مخزون جديد من المورد: ${item.supplierName}"
            )
        )
    }
}
