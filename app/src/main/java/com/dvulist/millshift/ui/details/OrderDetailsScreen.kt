package com.dvulist.millshift.ui.details

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue
import com.dvulist.millshift.ui.orders.display
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.dvulist.millshift.ui.orders.OrderStatus
import com.dvulist.millshift.ui.orders.Progress
import com.dvulist.millshift.ui.orders.percent

internal fun QualityIssue.label() = when (this) {
    QualityIssue.WEIGHT -> "масса 1 м²"
    QualityIssue.THICKNESS -> "толщина"
    QualityIssue.MOISTURE -> "влажность"
    QualityIssue.UNKNOWN_GRADE -> "нет нормативов"
}

@Composable
fun OrderDetailsScreen(
    order: ProductionOrderDto,
    onBack: () -> Unit,
    validate: suspend (BatchRequest) -> List<QualityIssue>,
    register: suspend (BatchRequest) -> Unit
) {
    val spec = order.specification
    var preview by rememberSaveable(order.orderId) { mutableStateOf(false) }
    if (preview && spec != null) {
        BatchPreviewSheet(order, spec, validate, register) { preview = false }
    }
    val color = MaterialTheme.colorScheme.onBackground
    Scaffold { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding)
                .consumeWindowInsets(padding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                Modifier.widthIn(max = 680.dp).fillMaxWidth().padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack, modifier = Modifier.semantics { contentDescription = "К заказам" }) {
                        Canvas(Modifier.size(24.dp)) {
                            val start = Offset(4.dp.toPx(), center.y)
                            for (end in listOf(Offset(20f, 12f), Offset(11f, 5f), Offset(11f, 19f))) {
                                drawLine(color, start, end * density, 2.dp.toPx(), StrokeCap.Round)
                            }
                        }
                    }
                    Text("№ ${order.orderId}", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    OrderStatus(order.produced >= order.planned)
                }
                Column {
                    Text(order.productName, fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold)
                    Text("${order.basisWeight} г/м²", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Surface(shape = RoundedCornerShape(20.dp)) {
                    Column(Modifier.fillMaxWidth().padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(percent(order.produced, order.planned), fontSize = 34.sp, lineHeight = 40.sp,
                            fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Progress(order.produced, order.planned)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Metric("План", order.planned.toString())
                            Metric("Факт", order.produced.display())
                            val remaining = order.planned.toBigDecimal() - order.produced.toBigDecimal()
                            Metric("Остаток", remaining.toDouble().coerceAtLeast(0.0).display())
                        }
                    }
                }
                if (spec != null) {
                    Text("Параметры качества", style = MaterialTheme.typography.titleLarge)
                    Surface(shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(horizontal = 18.dp)) {
                            Parameter("Масса 1 м²", "${spec.minWeight}–${spec.maxWeight} г")
                            HorizontalDivider()
                            Parameter("Толщина", "${spec.minThickness}–${spec.maxThickness} мкм")
                            HorizontalDivider()
                            Parameter("Влажность", "${spec.minMoisture.display()}–${spec.maxMoisture.display()} %")
                        }
                    }
                    Button(
                        onClick = { preview = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("Новая партия") }
                } else {
                    Text("Для этой бумаги нет нормативов. Регистрация недоступна.")
                }
                Text("Партии за сеанс", style = MaterialTheme.typography.titleLarge)
                Text(
                    if (order.batches.isEmpty()) "Новых партий пока нет. При перезапуске демо данные сбрасываются."
                    else "В план входят только принятые партии. При перезапуске демо данные сбрасываются.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                order.batches.asReversed().forEachIndexed { index, batch ->
                    val input = batch.request
                    val time = SimpleDateFormat("HH:mm", Locale.ROOT).format(Date(batch.registeredAt))
                    val passed = batch.issues.isEmpty()
                    Surface(shape = RoundedCornerShape(16.dp)) {
                        Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("№ ${order.batches.size - index}  ·  $time  ·  ${(input.quantityKg / 1000.0).display()} т",
                                style = MaterialTheme.typography.titleMedium)
                            Text(if (passed) "Принята" else "На проверке · " + batch.issues.joinToString { it.label() },
                                color = if (passed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                            Text("${input.weight.display()} г/м² · ${input.thickness.display()} мкм · ${input.moisture.display()} %",
                                style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String) {
    Column {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        Text("$value т", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
internal fun Parameter(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}
