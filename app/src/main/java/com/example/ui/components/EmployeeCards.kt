package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AttendanceRecord
import com.example.data.Employee
import com.example.data.OfficeConfig
import com.example.data.TransactionRecord
import com.example.ui.theme.MaktabiAmber
import com.example.ui.theme.MaktabiEmerald
import com.example.ui.theme.MaktabiNavy
import com.example.ui.theme.MaktabiRed
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EmployeeHeaderCard(
    employee: Employee?,
    config: OfficeConfig?,
    onLockToOwner: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("employee_header_card"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaktabiEmerald.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "الموظف",
                        tint = MaktabiEmerald
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = employee?.name ?: "سارة حسن",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = MaktabiEmerald.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = "كاشير نشط",
                                color = MaktabiEmerald,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${employee?.jobTitle ?: "مسؤول المدفوعات"} • ${config?.officeName ?: "مكتب مكتبي"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            OutlinedButton(
                onClick = onLockToOwner,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.testTag("lock_to_owner_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "قفل",
                    modifier = Modifier.size(16.dp),
                    tint = MaktabiNavy
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("واجهة المالك", fontSize = 12.sp, color = MaktabiNavy)
            }
        }
    }
}

@Composable
fun AttendanceGeofenceCard(
    config: OfficeConfig?,
    attendanceToday: List<AttendanceRecord>,
    onCheckIn: (Boolean) -> Unit,
    onCheckOut: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var simulateInside by remember { mutableStateOf(true) }
    val lastRecord = attendanceToday.firstOrNull()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("attendance_geofence_card"),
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "تسجيل الحضور والانصراف الذكي",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "مطابقة البصمة مع النطاق الجغرافي للمكتب",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Office Geofence Radius Info
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "نطاق المكتب المسموح: ${config?.geofenceRadiusMeters?.toInt() ?: 200}م",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (lastRecord != null) {
                                "آخر تسجيل: ${if (lastRecord.type == "CHECK_IN") "حضور" else "انصراف"} (${if (lastRecord.isWithinGeofence) "داخل النطاق" else "مرفوض - خارج النطاق"})"
                            } else {
                                "لم يتم تسجيل الحضور اليوم بعد"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (lastRecord?.isWithinGeofence == true) MaktabiEmerald else MaktabiAmber
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = if (simulateInside) MaktabiEmerald else MaktabiRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Simulation switch for testing geofence
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (simulateInside) "موقع الاختبار: داخل نطاق المكتب (50م)" else "موقع الاختبار: خارج النطاق (1.5 كم)",
                    fontSize = 12.sp,
                    color = if (simulateInside) MaktabiEmerald else MaktabiRed,
                    fontWeight = FontWeight.Medium
                )
                Switch(
                    checked = simulateInside,
                    onCheckedChange = { simulateInside = it },
                    modifier = Modifier.testTag("geofence_simulation_switch")
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { onCheckIn(simulateInside) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("check_in_button"),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaktabiEmerald)
                ) {
                    Icon(imageVector = Icons.Default.Fingerprint, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تسجيل حضور")
                }

                OutlinedButton(
                    onClick = { onCheckOut(simulateInside) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("check_out_button"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("تسجيل انصراف")
                }
            }
        }
    }
}

data class ServiceItem(
    val id: String,
    val title: String,
    val description: String,
    val icon: ImageVector,
    val color: Color,
    val subServices: List<String>
)

@Composable
fun ServicesListCard(
    onSelectService: (ServiceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val services = listOf(
        ServiceItem(
            id = "BILL_PAYMENT",
            title = "دفع الفواتير والخدمات الحكومية",
            description = "فواتير كهرباء، مياه، غاز طبيعي، وتليفون أرضي",
            icon = Icons.Default.ElectricBolt,
            color = MaktabiNavy,
            subServices = listOf("فاتورة كهرباء جنوب القاهرة", "فاتورة مياه الشرب", "فاتورة غاز بتروتريد", "فاتورة المصرية للاتصالات WE")
        ),
        ServiceItem(
            id = "TOPUP",
            title = "شحن الرصيد وباقات الإنترنت",
            description = "فودافون، أورنج، اتصالات، المصرية للاتصالات WE",
            icon = Icons.Default.PhoneAndroid,
            color = MaktabiAmber,
            subServices = listOf("شحن فودافون", "شحن أورنج", "شحن اتصالات مصر", "شحن WE إنترنت منزلي")
        ),
        ServiceItem(
            id = "WALLET_TRANSFER",
            title = "تحويل وإيداع المحافظ الإلكترونية",
            description = "فودافون كاش، أورنج كاش، اتصالات كاش، إنستاباي",
            icon = Icons.Default.Send,
            color = MaktabiEmerald,
            subServices = listOf("إيداع فودافون كاش", "إيداع إنستاباي InstaPay", "إيداع أورنج كاش", "تحويل محفظة إلكترونية")
        ),
        ServiceItem(
            id = "WITHDRAWAL",
            title = "سحب نقدي فوري",
            description = "صرف نقدي فوري للعملاء من البطاقات والمحافظ",
            icon = Icons.Default.MoneyOff,
            color = MaktabiRed,
            subServices = listOf("سحب نقدي محفظة فودافون", "سحب كاش فوري", "صرف حوالة نقدية")
        ),
        ServiceItem(
            id = "DEPOSIT",
            title = "إيداع نقدي بالخزينة",
            description = "توريد أموال نقدية أو شحن حسابات العملاء",
            icon = Icons.Default.AccountBalanceWallet,
            color = MaktabiNavy,
            subServices = listOf("إيداع نقدي مباشر", "توريد كاش حساب عميل", "شحن رصيد فرع")
        ),
        ServiceItem(
            id = "TICKET",
            title = "حجوزات التذاكر والسفر والطيران",
            description = "قطارات سكك حديد مصر، أتوبيسات جو باص، رحلات طيران",
            icon = Icons.Default.Flight,
            color = MaterialTheme.colorScheme.primary,
            subServices = listOf("قطار تالجو VIP (القاهرة - الإسكندرية)", "قطار نوم (القاهرة - أسوان)", "حافلة جو باص (شرم الشيخ)", "رحلة طيران داخلية (مصر للطيران)")
        )
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("services_list_card"),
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
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payment,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "قائمة الخدمات والمدفوعات الشاملة",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "اضغط على أي خدمة لتنفيذ العملية وإصدار الإيصال",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Vertical list of services
            services.forEach { service ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 5.dp)
                        .clickable { onSelectService(service) }
                        .testTag("service_item_${service.id}"),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(service.color.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = service.icon,
                                contentDescription = null,
                                tint = service.color,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = service.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = service.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Button(
                            onClick = { onSelectService(service) },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = service.color)
                        ) {
                            Text("تنفيذ", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmployeeShiftHistoryCard(
    transactions: List<TransactionRecord>,
    onShowReceipt: (TransactionRecord) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalShiftVolume = transactions.sumOf { it.totalAmount }
    val totalShiftCommission = transactions.sumOf { it.commission }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("employee_shift_history_card"),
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
                    Icon(imageVector = Icons.Default.Receipt, contentDescription = null, tint = MaktabiEmerald)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "عمليات ورديتي اليوم",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Badge(containerColor = MaktabiEmerald) {
                    Text("${transactions.size}")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Shift quick stats
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "إجمالي التحصيلات", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "${String.format(Locale.US, "%,.1f", totalShiftVolume)} ج.م",
                            fontWeight = FontWeight.Bold,
                            color = MaktabiNavy
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "عمولات العمليات", style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = "+${String.format(Locale.US, "%,.1f", totalShiftCommission)} ج.م",
                            fontWeight = FontWeight.Bold,
                            color = MaktabiEmerald
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val dateFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

            if (transactions.isEmpty()) {
                Text(
                    text = "لم تقم بتنفيذ معاملات بعد في هذه الوردية",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                transactions.take(10).forEach { txn ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                        onClick = { onShowReceipt(txn) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = txn.serviceName, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    text = "العميل: ${txn.customerName} • ${dateFormat.format(Date(txn.timestamp))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(text = "${txn.totalAmount} ج.م", fontWeight = FontWeight.Bold, color = MaktabiEmerald)
                                Text(text = "إيصال #${txn.id.takeLast(4)}", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }
    }
}
