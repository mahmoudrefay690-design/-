package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Employee
import com.example.data.InventoryItem
import com.example.data.OfficeConfig
import com.example.ui.theme.MaktabiEmerald
import com.example.ui.theme.MaktabiNavy
import com.example.ui.theme.MaktabiRed

@Composable
fun AdjustCapitalDialog(
    config: OfficeConfig?,
    onDismiss: () -> Unit,
    onConfirm: (Double, Double, String) -> Unit
) {
    var capitalText by remember { mutableStateOf((config?.initialCapital ?: 100000.0).toString()) }
    var cashboxText by remember { mutableStateOf((config?.currentCashbox ?: 50000.0).toString()) }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تعديل رصيد الخزينة ورأس المال", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "يتم تسجيل هذا التعديل في سجل المراجعة (Audit Log) فوراً لحفظ توازن الحسابات.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = capitalText,
                    onValueChange = { capitalText = it },
                    label = { Text("رأس المال الأساسي (ج.م)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("capital_input")
                )
                OutlinedTextField(
                    value = cashboxText,
                    onValueChange = { cashboxText = it },
                    label = { Text("الرصيد الفعلي للخزينة (ج.م)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("cashbox_input")
                )
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("سبب التعديل أو الملاحظات") },
                    placeholder = { Text("مثال: توريد نقدي إضافي للخزينة") },
                    modifier = Modifier.fillMaxWidth().testTag("reason_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cap = capitalText.toDoubleOrNull() ?: (config?.initialCapital ?: 0.0)
                    val cash = cashboxText.toDoubleOrNull() ?: (config?.currentCashbox ?: 0.0)
                    onConfirm(cap, cash, reason)
                },
                modifier = Modifier.testTag("confirm_adjust_btn")
            ) {
                Text("حفظ التعديل")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddEmployeeDialog(
    onDismiss: () -> Unit,
    onConfirm: (Employee) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var jobTitle by remember { mutableStateOf("كاشير وخدمات مالية") }
    var salaryText by remember { mutableStateOf("5000") }
    var role by remember { mutableStateOf("EMPLOYEE") }
    var pin by remember { mutableStateOf("1111") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة موظف جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الموظف بالكامل") },
                    modifier = Modifier.fillMaxWidth().testTag("emp_name_input")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("رقم الهاتف") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = jobTitle,
                    onValueChange = { jobTitle = it },
                    label = { Text("المسمى الوظيفي") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = salaryText,
                    onValueChange = { salaryText = it },
                    label = { Text("الراتب الشهري الأساسي (ج.م)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text("رمز الدخول السري (PIN)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val id = "EMP-${(100..999).random()}"
                        val emp = Employee(
                            id = id,
                            name = name,
                            role = role,
                            phone = phone.ifBlank { "01000000000" },
                            email = email.ifBlank { "$id@maktabi.eg" },
                            pinCode = pin.ifBlank { "1111" },
                            jobTitle = jobTitle,
                            baseSalary = salaryText.toDoubleOrNull() ?: 5000.0,
                            hourlyRate = (salaryText.toDoubleOrNull() ?: 5000.0) / (30 * 8)
                        )
                        onConfirm(emp)
                    }
                },
                modifier = Modifier.testTag("submit_employee_btn")
            ) {
                Text("إضافة الموظف")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun SalaryCalculationDialog(
    employee: Employee,
    onDismiss: () -> Unit
) {
    var overtimeHours by remember { mutableStateOf("5") }
    var bonuses by remember { mutableStateOf("200") }
    var deductions by remember { mutableStateOf("100") }
    var advances by remember { mutableStateOf("300") }

    val baseSalary = employee.baseSalary
    val hourlyRate = employee.hourlyRate
    val otValue = (overtimeHours.toDoubleOrNull() ?: 0.0) * (hourlyRate * 1.5)
    val bonusVal = bonuses.toDoubleOrNull() ?: 0.0
    val dedVal = deductions.toDoubleOrNull() ?: 0.0
    val advVal = advances.toDoubleOrNull() ?: 0.0

    // Net = Base + Overtime + Bonuses - Deductions - Advances
    val netSalary = baseSalary + otValue + bonusVal - dedVal - advVal

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("كشف حساب الراتب: ${employee.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "المعادلة: الراتب الأساسي + الإضافي + المكافآت - الخصومات - السلف",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(8.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Text("الراتب الأساسي: $baseSalary ج.م", fontWeight = FontWeight.Medium)

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = overtimeHours,
                        onValueChange = { overtimeHours = it },
                        label = { Text("ساعات إضافي") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = bonuses,
                        onValueChange = { bonuses = it },
                        label = { Text("مكافآت (ج.م)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = deductions,
                        onValueChange = { deductions = it },
                        label = { Text("خصومات (ج.م)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = advances,
                        onValueChange = { advances = it },
                        label = { Text("سلف (ج.م)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    color = MaktabiEmerald.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(text = "صافي الراتب المستحق للصرف:", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "${String.format("%.1f", netSalary)} ج.م",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaktabiEmerald
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) { Text("إغلاق وطباعة الكشف") }
        }
    )
}

@Composable
fun GeofenceSettingsDialog(
    config: OfficeConfig?,
    onDismiss: () -> Unit,
    onSave: (Float, Double, Double) -> Unit
) {
    var radius by remember { mutableFloatStateOf(config?.geofenceRadiusMeters ?: 200f) }
    var latText by remember { mutableStateOf((config?.latitude ?: 30.0444).toString()) }
    var lngText by remember { mutableStateOf((config?.longitude ?: 31.2357).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ضبط النطاق الجغرافي للمكتب", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "حدد نصف القطر المسموح به للموظف لتسجيل الحضور والانصراف حول المكتب:",
                    style = MaterialTheme.typography.bodySmall
                )

                // Radius Radio Options: 100m, 200m, 500m
                listOf(100f, 200f, 500f).forEach { r ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        RadioButton(
                            selected = (radius == r),
                            onClick = { radius = r }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = "${r.toInt()} متر (محيط ${if (r == 100f) "المكتب المباشر" else if (r == 200f) "المبنى والشارع" else "المنطقة المحيطة"})")
                    }
                }

                OutlinedTextField(
                    value = latText,
                    onValueChange = { latText = it },
                    label = { Text("خط العرض (Latitude)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )

                OutlinedTextField(
                    value = lngText,
                    onValueChange = { lngText = it },
                    label = { Text("خط الطول (Longitude)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lat = latText.toDoubleOrNull() ?: (config?.latitude ?: 30.0444)
                    val lng = lngText.toDoubleOrNull() ?: (config?.longitude ?: 31.2357)
                    onSave(radius, lat, lng)
                },
                modifier = Modifier.testTag("save_geofence_btn")
            ) {
                Text("حفظ النطاق")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun StocktakeDialog(
    item: InventoryItem,
    onDismiss: () -> Unit,
    onConfirm: (Int, String) -> Unit
) {
    var countedQtyText by remember { mutableStateOf(item.currentQuantity.toString()) }
    var reason by remember { mutableStateOf("") }

    val countedQty = countedQtyText.toIntOrNull() ?: item.currentQuantity
    val diff = countedQty - item.currentQuantity

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("جرد الصنف: ${item.name}", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = "الكمية المسجلة دفترياً في النظام: ${item.currentQuantity} قطعة")
                OutlinedTextField(
                    value = countedQtyText,
                    onValueChange = { countedQtyText = it },
                    label = { Text("الكمية الفعلية الموجودة بالدرج/المخزن") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("counted_qty_input")
                )

                Surface(
                    color = when {
                        diff == 0 -> MaktabiEmerald.copy(alpha = 0.2f)
                        diff > 0 -> MaktabiNavy.copy(alpha = 0.2f)
                        else -> MaktabiRed.copy(alpha = 0.2f)
                    },
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = when {
                            diff == 0 -> "الدرج مطابق تماماً بدون عجز أو زيادة"
                            diff > 0 -> "توجد زيادة في الجرد بمقدار +$diff قطعة"
                            else -> "يوجد عجز في الجرد بمقدار $diff قطعة"
                        },
                        modifier = Modifier.padding(10.dp),
                        fontWeight = FontWeight.Bold,
                        color = when {
                            diff == 0 -> MaktabiEmerald
                            diff > 0 -> MaktabiNavy
                            else -> MaktabiRed
                        }
                    )
                }

                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("سبب الفارق أو ملاحظات الجرد") },
                    placeholder = { Text("مثال: تم العثور على بكرات إضافية") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(countedQty, reason) },
                modifier = Modifier.testTag("confirm_stocktake_btn")
            ) {
                Text("تسجيل نتيجة الجرد")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, Double, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("مصروفات تشغيل") }
    var amountText by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val categories = listOf("مصروفات تشغيل", "إيجار", "فواتير كهرباء وإنترنت", "بوفيه ومستلزمات", "صيانة", "أخرى")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("تسجيل مصروف مكتبي جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("عنوان أو بيان المصروف") },
                    placeholder = { Text("مثال: شراء كراتين مياه وضيافة") },
                    modifier = Modifier.fillMaxWidth().testTag("expense_title_input")
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("المبلغ المالي (ج.م)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                )
                Text("التصنيف:", style = MaterialTheme.typography.bodySmall)
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = (category == cat),
                            onClick = { category = cat },
                            label = { Text(cat, fontSize = 11.sp) }
                        )
                    }
                }
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات إضافية") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toDoubleOrNull() ?: 0.0
                    if (title.isNotBlank() && amount > 0) {
                        onConfirm(title, category, amount, notes)
                    }
                },
                modifier = Modifier.testTag("submit_expense_btn")
            ) {
                Text("خصم من الخزينة وحفظ")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}

@Composable
fun AddNewProductDialog(
    onDismiss: () -> Unit,
    onConfirm: (InventoryItem) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var supplier by remember { mutableStateOf("") }
    var qtyText by remember { mutableStateOf("20") }
    var minQtyText by remember { mutableStateOf("5") }
    var costText by remember { mutableStateOf("15") }
    var priceText by remember { mutableStateOf("25") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة صنف مخزون جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الصنف (مثال: كروت شحن وي فئة 20)") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = supplier,
                    onValueChange = { supplier = it },
                    label = { Text("اسم المورد / الشركة") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it },
                        label = { Text("الكمية المشتراة") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = minQtyText,
                        onValueChange = { minQtyText = it },
                        label = { Text("حد التنبيه الأدنى") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = costText,
                        onValueChange = { costText = it },
                        label = { Text("سعر التكلفة (ج.م)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it },
                        label = { Text("سعر البيع (ج.م)") },
                        modifier = Modifier.weight(1f),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val item = InventoryItem(
                            name = name,
                            supplierName = supplier.ifBlank { "مورد محلي" },
                            currentQuantity = qtyText.toIntOrNull() ?: 20,
                            minQuantity = minQtyText.toIntOrNull() ?: 5,
                            unitCost = costText.toDoubleOrNull() ?: 15.0,
                            sellingPrice = priceText.toDoubleOrNull() ?: 25.0,
                            lastStocktakeCount = qtyText.toIntOrNull() ?: 20
                        )
                        onConfirm(item)
                    }
                }
            ) {
                Text("إضافة للمخزن")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
