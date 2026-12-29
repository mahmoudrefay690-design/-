package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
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
import com.example.ui.theme.MaktabiEmerald
import com.example.ui.theme.MaktabiNavy

@Composable
fun ExecuteServiceDialog(
    serviceType: String,
    initialServiceName: String,
    subServices: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, Double, Double, String) -> Unit
) {
    var selectedService by remember { mutableStateOf(initialServiceName) }
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("100") }
    var commissionText by remember { mutableStateOf("10") }
    var extraNotes by remember { mutableStateOf("") }

    val amount = amountText.toDoubleOrNull() ?: 0.0
    val commission = commissionText.toDoubleOrNull() ?: 0.0
    val total = amount + commission

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "تنفيذ معاملة: $selectedService",
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (subServices.isNotEmpty()) {
                    Text("اختر الخدمة الفرعية:", style = MaterialTheme.typography.bodySmall)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(subServices) { sub ->
                            FilterChip(
                                selected = (selectedService == sub),
                                onClick = { selectedService = sub },
                                label = { Text(sub, fontSize = 12.sp) }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("اسم العميل") },
                    placeholder = { Text("مثال: أحمد عبد الله") },
                    modifier = Modifier.fillMaxWidth().testTag("service_customer_name_input")
                )

                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("رقم هاتف العميل") },
                    placeholder = { Text("010xxxxxxx") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("service_customer_phone_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = {
                            amountText = it
                            val amt = it.toDoubleOrNull() ?: 0.0
                            // Suggest dynamic commission
                            commissionText = when {
                                amt > 1000 -> "25"
                                amt > 500 -> "15"
                                amt > 100 -> "10"
                                else -> "5"
                            }
                        },
                        label = { Text("المبلغ (ج.م)") },
                        modifier = Modifier.weight(1f).testTag("service_amount_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(
                        value = commissionText,
                        onValueChange = { commissionText = it },
                        label = { Text("العمولة (ج.م)") },
                        modifier = Modifier.weight(1f).testTag("service_commission_input"),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }

                OutlinedTextField(
                    value = extraNotes,
                    onValueChange = { extraNotes = it },
                    label = { Text("رقم العداد / رقم الحجز / تفاصيل") },
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "الإجمالي المطلوب من العميل:", fontWeight = FontWeight.Medium, fontSize = 13.sp)
                        Text(
                            text = "$total ج.م",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaktabiNavy
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (amount > 0) {
                        onConfirm(selectedService, customerName, customerPhone, amount, commission, extraNotes)
                    }
                },
                modifier = Modifier.testTag("submit_service_btn")
            ) {
                Text("تأكيد العملية وطباعة الإيصال")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) { Text("إلغاء") }
        }
    )
}
