package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MaktabiDao {

    // Employees
    @Query("SELECT * FROM employees ORDER BY role ASC, name ASC")
    fun getAllEmployees(): Flow<List<Employee>>

    @Query("SELECT * FROM employees WHERE id = :id LIMIT 1")
    fun getEmployeeById(id: String): Flow<Employee?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllEmployees(employees: List<Employee>)

    @Update
    suspend fun updateEmployee(employee: Employee)

    @Delete
    suspend fun deleteEmployee(employee: Employee)

    // Office Config
    @Query("SELECT * FROM office_config WHERE id = 1 LIMIT 1")
    fun getOfficeConfig(): Flow<OfficeConfig?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveOfficeConfig(config: OfficeConfig)

    // Transactions
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun getAllTransactions(): Flow<List<TransactionRecord>>

    @Query("SELECT * FROM transactions WHERE employeeId = :empId ORDER BY timestamp DESC")
    fun getTransactionsByEmployee(empId: String): Flow<List<TransactionRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllTransactions(transactions: List<TransactionRecord>)

    // Attendance
    @Query("SELECT * FROM attendance_records ORDER BY timestamp DESC")
    fun getAllAttendance(): Flow<List<AttendanceRecord>>

    @Query("SELECT * FROM attendance_records WHERE employeeId = :empId ORDER BY timestamp DESC")
    fun getAttendanceByEmployee(empId: String): Flow<List<AttendanceRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendance(record: AttendanceRecord)

    // Cashbox & Expenses
    @Query("SELECT * FROM cashbox_movements ORDER BY timestamp DESC")
    fun getAllCashboxMovements(): Flow<List<CashboxMovement>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashboxMovement(movement: CashboxMovement)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllCashboxMovements(movements: List<CashboxMovement>)

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY name ASC")
    fun getAllInventory(): Flow<List<InventoryItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItem)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInventory(items: List<InventoryItem>)

    @Update
    suspend fun updateInventoryItem(item: InventoryItem)

    // Audit Logs
    @Query("SELECT * FROM audit_logs ORDER BY timestamp DESC")
    fun getAllAuditLogs(): Flow<List<AuditLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: AuditLog)
}
