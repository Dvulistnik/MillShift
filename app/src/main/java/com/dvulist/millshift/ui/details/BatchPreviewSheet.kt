package com.dvulist.millshift.ui.details

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dvulist.millshift.contract.ProductionOrderDto
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BatchPreviewSheet(
    order: ProductionOrderDto,
    spec: Specification,
    dismiss: () -> Unit
) {
    var quantity by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }
    var thickness by rememberSaveable { mutableStateOf("") }
    var moisture by rememberSaveable { mutableStateOf("") }

    val tonnes = quantity.decimal()
    val mass = weight.decimal()
    val microns = thickness.decimal()
    val humidity = moisture.decimal()
    val valid = listOf(tonnes, mass, microns, humidity).all { it != null && it.signum() > 0 } &&
        humidity != null && humidity <= BigDecimal(100)

    val issues = buildList {
        if (mass != null && !spec.weight.accepts(mass)) add("масса 1 м²")
        if (microns != null && !spec.thickness.accepts(microns)) add("толщина")
        if (humidity != null && humidity !in BigDecimal("4.5")..BigDecimal("7.0")) add("влажность")
    }

    ModalBottomSheet(
        onDismissRequest = dismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Проверка партии", style = MaterialTheme.typography.headlineSmall)
            Text("Заказ № ${order.orderId} · ${order.basisWeight} г/м²", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Measurement("Объём выпуска", "т", quantity, { quantity = it })
            Measurement("Масса 1 м²", "г", weight, { weight = it }, "${spec.weight.first}–${spec.weight.last} г")
            Measurement("Толщина", "мкм", thickness, { thickness = it },
                "${spec.thickness.first}–${spec.thickness.last} мкм")
            Measurement("Влажность", "%", moisture, { moisture = it }, "4,5–7,0 %", max = 100)

            if (valid && tonnes != null) {
                val passed = issues.isEmpty()
                val colors = MaterialTheme.colorScheme
                Surface(
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    color = if (passed) colors.primaryContainer else colors.secondaryContainer,
                    contentColor = if (passed) colors.onPrimaryContainer else colors.onSecondaryContainer
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(if (passed) "Показатели в пределах нормы" else "Требуется проверка",
                            style = MaterialTheme.typography.titleMedium)
                        if (passed) {
                            val total = order.produced.toBigDecimal() + tonnes
                            val remaining = (order.planned.toBigDecimal() - total).max(BigDecimal.ZERO)
                            Text("После приёмки — ${total.formatTons()} т из ${order.planned} т")
                            Text("Останется выпустить ${remaining.formatTons()} т")
                        } else {
                            Text("За пределами допуска: ${issues.joinToString()}.")
                        }
                    }
                }
            }
            Text("Предпросмотр. Партия не сохраняется и не меняет выполнение плана.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Button(onClick = dismiss, modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)) {
                Text("Закрыть")
            }
        }
    }
}

private fun String.decimal() = replace(',', '.').toBigDecimalOrNull()
private fun BigDecimal.formatTons() = stripTrailingZeros().toPlainString().replace('.', ',')
private fun IntRange.accepts(value: BigDecimal) = value in first.toBigDecimal()..last.toBigDecimal()
private val decimalInput = Regex("""[0-9]{0,6}([.,][0-9]{0,3})?""")

@Composable
private fun Measurement(
    label: String, unit: String, value: String, update: (String) -> Unit,
    range: String? = null, max: Int? = null
) {
    val number = value.decimal()
    val error = value.isNotBlank() && (number == null || number.signum() <= 0 ||
        (max != null && number > max.toBigDecimal()))
    OutlinedTextField(
        value = value,
        onValueChange = { if (decimalInput.matches(it)) update(it) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        label = { Text(label) },
        suffix = { Text(unit) },
        isError = error,
        supportingText = if (error || range != null) {
            { Text(if (error) {
                if (max == null) "Введите число больше нуля" else "Введите значение больше 0 и до $max"
            } else "Допуск $range") }
        } else null,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    )
}
