package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Employee::class,
        OfficeConfig::class,
        TransactionRecord::class,
        AttendanceRecord::class,
        CashboxMovement::class,
        InventoryItem::class,
        AuditLog::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MaktabiDatabase : RoomDatabase() {

    abstract fun maktabiDao(): MaktabiDao

    companion object {
        @Volatile
        private var INSTANCE: MaktabiDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): MaktabiDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MaktabiDatabase::class.java,
                    "maktabi_database"
                )
                    .addCallback(MaktabiDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class MaktabiDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateInitialData(database.maktabiDao())
                }
            }
        }

        private suspend fun populateInitialData(dao: MaktabiDao) {
            // Seed Office Config
            dao.saveOfficeConfig(
                OfficeConfig(
                    id = 1,
                    officeName = "مكتب مكتبي للخدمات والدفع",
                    officeAddress = "شارع الجمهورية - وسط البلد، القاهرة",
                    latitude = 30.0444,
                    longitude = 31.2357,
                    geofenceRadiusMeters = 200f,
                    initialCapital = 100000.0,
                    currentCashbox = 48750.0
                )
            )

            // Seed Employees
            dao.insertAllEmployees(
                listOf(
                    Employee(
                        id = "OWN-001",
                        name = "أحمد فؤاد (المالك)",
                        role = "OWNER",
                        phone = "01001234567",
                        email = "owner@maktabi.eg",
                        pinCode = "1234",
                        jobTitle = "المالك والمدير العام",
                        baseSalary = 0.0,
                        hourlyRate = 0.0,
                        avatarColorHex = "#0F2942"
                    ),
                    Employee(
                        id = "MGR-002",
                        name = "محمود سعيد (مدير التشغيل)",
                        role = "MANAGER",
                        phone = "01123456789",
                        email = "manager@maktabi.eg",
                        pinCode = "2222",
                        jobTitle = "مدير المشتريات والمخزون",
                        baseSalary = 8500.0,
                        hourlyRate = 45.0,
                        avatarColorHex = "#1E40AF"
                    ),
                    Employee(
                        id = "EMP-101",
                        name = "سارة حسن (كاشير وخدمات)",
                        role = "EMPLOYEE",
                        phone = "01234567890",
                        email = "sara@maktabi.eg",
                        pinCode = "1111",
                        jobTitle = "مسؤولة المدفوعات والخدمات المالية",
                        baseSalary = 5200.0,
                        hourlyRate = 30.0,
                        avatarColorHex = "#059669"
                    ),
                    Employee(
                        id = "EMP-102",
                        name = "كريم النجار (كاشير وحجوزات)",
                        role = "EMPLOYEE",
                        phone = "01512345678",
                        email = "kareem@maktabi.eg",
                        pinCode = "3333",
                        jobTitle = "مسؤول الحجوزات والمعاملات السريعة",
                        baseSalary = 5000.0,
                        hourlyRate = 28.0,
                        avatarColorHex = "#D97706"
                    )
                )
            )

            // Seed Transactions
            val now = System.currentTimeMillis()
            dao.insertAllTransactions(
                listOf(
                    TransactionRecord(
                        id = "TXN-2026-0001",
                        type = "BILL_PAYMENT",
                        serviceName = "فاتورة كهرباء جنوب القاهرة",
                        customerName = "محمد عبد الرحيم",
                        customerPhone = "01019988776",
                        amount = 450.0,
                        commission = 15.0,
                        totalAmount = 465.0,
                        employeeId = "EMP-101",
                        employeeName = "سارة حسن",
                        timestamp = now - 3600000 * 2,
                        notes = "تم الدفع واستخراج الإيصال"
                    ),
                    TransactionRecord(
                        id = "TXN-2026-0002",
                        type = "WALLET_TRANSFER",
                        serviceName = "إيداع محفظة فودافون كاش",
                        customerName = "هند عادل",
                        customerPhone = "01099881122",
                        amount = 1200.0,
                        commission = 20.0,
                        totalAmount = 1220.0,
                        employeeId = "EMP-101",
                        employeeName = "سارة حسن",
                        timestamp = now - 3600000 * 4
                    ),
                    TransactionRecord(
                        id = "TXN-2026-0003",
                        type = "TICKET",
                        serviceName = "تذكرة قطار إسباني VIP (القاهرة - الإسكندرية)",
                        customerName = "عمر الشناوي",
                        customerPhone = "01144332211",
                        amount = 180.0,
                        commission = 20.0,
                        totalAmount = 200.0,
                        employeeId = "EMP-102",
                        employeeName = "كريم النجار",
                        timestamp = now - 3600000 * 5,
                        notes = "عربة 4 مقعد 22"
                    ),
                    TransactionRecord(
                        id = "TXN-2026-0004",
                        type = "WITHDRAWAL",
                        serviceName = "سحب نقدي فوري",
                        customerName = "إبراهيم خليل",
                        customerPhone = "01288776655",
                        amount = 800.0,
                        commission = 15.0,
                        totalAmount = 815.0,
                        employeeId = "EMP-101",
                        employeeName = "سارة حسن",
                        timestamp = now - 3600000 * 7
                    )
                )
            )

            // Seed Inventory
            dao.insertAllInventory(
                listOf(
                    InventoryItem(
                        name = "بكرات ورق فوري حراري 80mm",
                        supplierName = "شركة النصر للمطبوعات",
                        currentQuantity = 45,
                        minQuantity = 15,
                        unitCost = 12.0,
                        sellingPrice = 20.0,
                        lastStocktakeCount = 45
                    ),
                    InventoryItem(
                        name = "كروت شحن فودافون فئة 50ج",
                        supplierName = "موزع الاتصالات المعتمد",
                        currentQuantity = 8,
                        minQuantity = 20,
                        unitCost = 48.0,
                        sellingPrice = 50.0,
                        lastStocktakeCount = 8
                    ),
                    InventoryItem(
                        name = "كروت شحن أورنج فئة 25ج",
                        supplierName = "موزع الاتصالات المعتمد",
                        currentQuantity = 12,
                        minQuantity = 15,
                        unitCost = 24.0,
                        sellingPrice = 25.0,
                        lastStocktakeCount = 12
                    ),
                    InventoryItem(
                        name = "أحبار طابعات إيصالات Epson",
                        supplierName = "دلتا سيستمز",
                        currentQuantity = 6,
                        minQuantity = 4,
                        unitCost = 130.0,
                        sellingPrice = 180.0,
                        lastStocktakeCount = 6
                    )
                )
            )

            // Seed Cashbox & Expenses
            dao.insertAllCashboxMovements(
                listOf(
                    CashboxMovement(
                        type = "EXPENSE",
                        title = "شراء مستلزمات بوفيه وضيافة",
                        category = "بوفيه ومستلزمات",
                        amount = 220.0,
                        employeeId = "EMP-101",
                        employeeName = "سارة حسن",
                        timestamp = now - 3600000 * 3,
                        notes = "شاي وسكر ومياه معدنية للمكتب"
                    ),
                    CashboxMovement(
                        type = "EXPENSE",
                        title = "فاتورة إنترنت فايبر مكتبي",
                        category = "فواتير مكتب",
                        amount = 450.0,
                        employeeId = "MGR-002",
                        employeeName = "محمود سعيد",
                        timestamp = now - 86400000 * 2,
                        notes = "اشتراك شهر ديسمبر 200 ميجا"
                    )
                )
            )

            // Seed Audit Log
            dao.insertAuditLog(
                AuditLog(
                    action = "INITIALIZE_SYSTEM",
                    targetEntity = "OfficeConfig",
                    oldValue = "None",
                    newValue = "Capital: 100,000 EGP",
                    performedBy = "أحمد فؤاد",
                    userRole = "OWNER",
                    reason = "تهيئة المكتب وتحديد رأس المال الأساسي والخزينة",
                    timestamp = now - 86400000 * 5
                )
            )
        }
    }
}
