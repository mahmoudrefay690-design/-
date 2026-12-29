package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey val id: String,
    val name: String,
    val role: String, // "OWNER", "MANAGER", "EMPLOYEE"
    val phone: String,
    val email: String,
    val pinCode: String,
    val jobTitle: String,
    val baseSalary: Double,
    val hourlyRate: Double,
    val isActive: Boolean = true,
    val avatarColorHex: String = "#1E40AF"
)

@Entity(tableName = "office_config")
data class OfficeConfig(
    @PrimaryKey val id: Int = 1,
    val officeName: String = "مكتب مكتبي للخدمات والدفع",
    val officeAddress: String = "شارع الجمهورية - التحرير، القاهرة",
    val latitude: Double = 30.0444,
    val longitude: Double = 31.2357,
    val geofenceRadiusMeters: Float = 200f,
    val openingHour: Int = 8,
    val closingHour: Int = 22,
    val initialCapital: Double = 100000.0,
    val currentCashbox: Double = 65420.0
)

@Entity(tableName = "transactions")
data class TransactionRecord(
    @PrimaryKey val id: String, // e.g. TXN-2026-0001
    val type: String, // "WITHDRAWAL", "DEPOSIT", "BILL_PAYMENT", "TOPUP", "WALLET_TRANSFER", "TICKET"
    val serviceName: String,
    val customerName: String,
    val customerPhone: String,
    val amount: Double,
    val commission: Double,
    val totalAmount: Double,
    val employeeId: String,
    val employeeName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val status: String = "SUCCESS", // "SUCCESS", "FAILED"
    val notes: String = ""
)

@Entity(tableName = "attendance_records")
data class AttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val employeeId: String,
    val employeeName: String,
    val type: String, // "CHECK_IN", "CHECK_OUT"
    val timestamp: Long = System.currentTimeMillis(),
    val latitude: Double,
    val longitude: Double,
    val isWithinGeofence: Boolean,
    val distanceMeters: Float,
    val verificationMethod: String, // "BIOMETRIC", "PIN", "FACE_UNLOCK"
    val status: String // "APPROVED", "REJECTED_OUT_OF_BOUNDS"
)

@Entity(tableName = "cashbox_movements")
data class CashboxMovement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // "CAPITAL_INJECTION", "EXPENSE", "REVENUE_COLLECTION", "ADJUSTMENT"
    val title: String,
    val category: String, // "مصروفات تشغيل", "إيجار", "بوفيه ومستلزمات", "فواتير كهرباء", "صيانة", "أخرى"
    val amount: Double,
    val employeeId: String,
    val employeeName: String,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)

@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val supplierName: String,
    val currentQuantity: Int,
    val minQuantity: Int,
    val unitCost: Double,
    val sellingPrice: Double,
    val lastStocktakeCount: Int,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "audit_logs")
data class AuditLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val action: String, // "UPDATE_INVENTORY", "CHANGE_SALARY", "GEOFENCE_ADJUSTMENT", "CASHBOX_ADJUSTMENT"
    val targetEntity: String,
    val oldValue: String,
    val newValue: String,
    val performedBy: String,
    val userRole: String,
    val reason: String,
    val timestamp: Long = System.currentTimeMillis()
)
