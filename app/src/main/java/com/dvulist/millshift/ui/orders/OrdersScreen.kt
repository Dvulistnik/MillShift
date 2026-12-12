package com.dvulist.millshift.ui.orders

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.ui.theme.*
import java.util.Locale

private enum class Filter(val title: String) {
    All("Все"), Active("В работе"), Done("Выполнены")
}

@Composable
fun OrdersScreen(state: OrdersState, retry: () -> Unit, openOrder: (String) -> Unit) {
    Scaffold { padding ->
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            when (state) {
                OrdersState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                OrdersState.Failed -> Column(
                    Modifier.align(Alignment.Center).padding(padding).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Не удалось загрузить заказы", style = MaterialTheme.typography.titleMedium)
                    Text("Проверьте, обновлён ли Android System WebView.")
                    Button(onClick = retry) { Text("Повторить") }
                }
                is OrdersState.Ready -> OrderList(state.orders, padding, openOrder)
            }
        }
    }
}

@Composable
private fun OrderList(
    orders: List<ProductionOrderDto>,
    insets: PaddingValues,
    openOrder: (String) -> Unit
) {
    val direction = LocalLayoutDirection.current
    var filter by rememberSaveable { mutableStateOf(Filter.All) }
    val visible = orders.filter {
        when (filter) {
            Filter.All -> true
            Filter.Active -> it.produced < it.planned
            Filter.Done -> it.produced >= it.planned
        }
    }
    LazyColumn(
        modifier = Modifier
            .widthIn(max = 680.dp)
            .fillMaxSize()
            .consumeWindowInsets(insets),
        contentPadding = PaddingValues(
            start = insets.calculateStartPadding(direction) + 18.dp,
            top = insets.calculateTopPadding() + 16.dp,
            end = insets.calculateEndPadding(direction) + 18.dp,
            bottom = insets.calculateBottomPadding() + 16.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Canvas(Modifier.size(28.dp).clip(RoundedCornerShape(8.dp)).background(Pine)) {
                    repeat(3) { i ->
                        val y = size.height * (.36f + i * .17f)
                        drawLine(Mint, Offset(size.width * .22f, y), Offset(size.width * .78f, y - size.height * .13f), size.width * .08f)
                    }
                }
                Spacer(Modifier.width(9.dp))
                Text("MillShift", fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("Демо", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            ShiftSummary(orders)
            Spacer(Modifier.height(22.dp))
            Text("Заказы на смену", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Row(
                Modifier.horizontalScroll(rememberScrollState()).selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Filter.entries.forEach { option ->
                    val active = option == filter
                    Box(
                        Modifier.heightIn(min = 48.dp).selectable(active, role = Role.Tab) { filter = option },
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(option.title, Modifier.padding(horizontal = 15.dp, vertical = 8.dp),
                                style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
        if (visible.isEmpty()) item { Text("Нет заказов для этого фильтра") }
        items(visible, key = { it.orderId }) { order ->
            OrderCard(order) { openOrder(order.orderId) }
        }
    }
}

@Composable
private fun ShiftSummary(orders: List<ProductionOrderDto>) {
    val total = orders.sumOf { it.planned }
    val produced = orders.sumOf { it.produced.toBigDecimal() }.toDouble()
    val done = orders.count { it.produced >= it.planned }
    Surface(shape = RoundedCornerShape(24.dp), color = Pine, contentColor = Color.White) {
        Box(Modifier.fillMaxWidth()) {
            Canvas(Modifier.align(Alignment.TopEnd).size(130.dp, 100.dp)) {
                repeat(12) {
                    drawCircle(Mint.copy(alpha = .18f), radius = (14 + it * 5).dp.toPx(),
                        center = Offset(size.width * .86f, size.height * .16f), style = Stroke(1.dp.toPx()))
                }
            }
            Column(Modifier.padding(20.dp)) {
                Text("Выполнение плана", color = OnPine, style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.height(8.dp))
                Text(percent(produced, total), fontSize = 38.sp, lineHeight = 44.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(12.dp))
                Progress(produced, total, Mint, Color.White.copy(alpha = .18f))
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${produced.display()} из $total т", fontWeight = FontWeight.Medium)
                    Text("Готово $done из ${orders.size}", color = OnPine)
                }
            }
        }
    }
}

@Composable
internal fun OrderStatus(completed: Boolean) {
    val colors = MaterialTheme.colorScheme
    Surface(
        color = if (completed) colors.primaryContainer else colors.secondaryContainer,
        contentColor = if (completed) colors.onPrimaryContainer else colors.onSecondaryContainer,
        shape = CircleShape
    ) {
        Text(if (completed) "Выполнен" else "В работе",
            Modifier.padding(horizontal = 10.dp, vertical = 4.dp), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun OrderCard(order: ProductionOrderDto, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("№ ${order.orderId}", Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelLarge)
                OrderStatus(order.produced >= order.planned)
                Text("›", Modifier.padding(start = 12.dp), fontSize = 24.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            Text("${order.productName} · ${order.basisWeight} г/м²", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${order.produced.display()} из ${order.planned} т", style = MaterialTheme.typography.bodyMedium)
                Text(percent(order.produced, order.planned), style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.height(8.dp))
            Progress(order.produced, order.planned)
        }
    }
}

internal fun Double.display() = toBigDecimal().stripTrailingZeros().toPlainString().replace('.', ',')

internal fun percent(actual: Double, plan: Int): String {
    if (plan <= 0) return "—"
    return String.format(Locale.forLanguageTag("ru"), "%.1f", 100.0 * actual / plan).removeSuffix(",0") + " %"
}

@Composable
internal fun Progress(
    actual: Double, plan: Int,
    color: Color = MaterialTheme.colorScheme.primary,
    track: Color = MaterialTheme.colorScheme.surfaceVariant
) {
    LinearProgressIndicator(
        progress = { if (plan > 0) (actual.toFloat() / plan).coerceIn(0f, 1f) else 0f },
        modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
        color = color, trackColor = track, gapSize = 0.dp, drawStopIndicator = {}
    )
}

@Preview
@Composable
private fun OrdersPreview() {
    MillShiftTheme {
        OrdersScreen(OrdersState.Ready(listOf(
            ProductionOrderDto("100045", "Офсетная бумага", 80, 120, 94.0),
            ProductionOrderDto("100046", "Офсетная бумага", 65, 85, 85.0)
        )), {}) {}
    }
}
