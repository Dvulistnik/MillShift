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
import com.dvulist.millshift.ui.orders.OrderStatus
import com.dvulist.millshift.ui.orders.Progress
import com.dvulist.millshift.ui.orders.percent

internal data class Specification(val weight: IntRange, val thickness: IntRange)

// Demo specifications for the three paper grades in the ABAP order list.
internal fun specification(weight: Int): Specification? = when (weight) {
    65 -> Specification(63..67, 81..89)
    80 -> Specification(77..83, 102..110)
    120 -> Specification(115..125, 156..168)
    else -> null
}

@Composable
fun OrderDetailsScreen(order: ProductionOrderDto, onBack: () -> Unit) {
    val spec = specification(order.basisWeight)
    var preview by rememberSaveable(order.orderId) { mutableStateOf(false) }
    if (preview && spec != null) {
        BatchPreviewSheet(order, spec) { preview = false }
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
                            Metric("План", order.planned)
                            Metric("Факт", order.produced)
                            Metric("Остаток", (order.planned - order.produced).coerceAtLeast(0))
                        }
                    }
                }
                if (spec != null) {
                    Text("Параметры качества", style = MaterialTheme.typography.titleLarge)
                    Surface(shape = RoundedCornerShape(20.dp)) {
                        Column(Modifier.padding(horizontal = 18.dp)) {
                            Parameter("Масса 1 м²", "${spec.weight.first}–${spec.weight.last} г")
                            HorizontalDivider()
                            Parameter("Толщина", "${spec.thickness.first}–${spec.thickness.last} мкм")
                            HorizontalDivider()
                            Parameter("Влажность", "4,5–7,0 %")
                        }
                    }
                    Button(
                        onClick = { preview = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
                    ) { Text("Проверить партию") }
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: Int) {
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
