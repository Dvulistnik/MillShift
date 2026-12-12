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
import android.util.Log
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue
import com.dvulist.millshift.contract.SpecificationDto
import com.dvulist.millshift.ui.orders.display
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.UUID
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun BatchPreviewSheet(
    order: ProductionOrderDto,
    spec: SpecificationDto,
    validate: suspend (BatchRequest) -> List<QualityIssue>,
    register: suspend (BatchRequest) -> Unit,
    dismiss: () -> Unit
) {
    var quantity by rememberSaveable { mutableStateOf("") }
    var weight by rememberSaveable { mutableStateOf("") }
    var thickness by rememberSaveable { mutableStateOf("") }
    var moisture by rememberSaveable { mutableStateOf("") }
    var requestId by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
    var issues by remember { mutableStateOf<List<QualityIssue>?>(null) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()
    val tonnes = quantity.decimal()
    val mass = weight.decimal()
    val microns = thickness.decimal()
    val humidity = moisture.decimal()
    val request = if (tonnes != null && mass != null && microns != null && humidity != null &&
        listOf(tonnes, mass, microns, humidity).all { it.signum() > 0 } && humidity <= BigDecimal(100)
    ) {
        BatchRequest(requestId, order.orderId, tonnes.movePointRight(3).intValueExact(),
            mass.toDouble(), microns.toDouble(), humidity.toDouble())
    } else null

    ModalBottomSheet(
        onDismissRequest = { if (!busy) dismiss() },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true,
            confirmValueChange = { !busy || it != SheetValue.Hidden }),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val result = issues
            Text(if (result == null) "Новая партия" else "Результат проверки", style = MaterialTheme.typography.headlineSmall)
            Text("Заказ № ${order.orderId} · ${order.basisWeight} г/м²", color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (result == null) {
                Measurement("Объём выпуска", "т", quantity, { quantity = it }, enabled = !busy)
                Measurement("Масса 1 м²", "г", weight, { weight = it }, "${spec.minWeight}–${spec.maxWeight} г", enabled = !busy)
                Measurement("Толщина", "мкм", thickness, { thickness = it },
                    "${spec.minThickness}–${spec.maxThickness} мкм", enabled = !busy)
                Measurement("Влажность", "%", moisture, { moisture = it },
                    "${spec.minMoisture.display()}–${spec.maxMoisture.display()} %", max = 100, enabled = !busy)
            } else if (request != null) {
                val passed = result.isEmpty()
                val colors = MaterialTheme.colorScheme
                Text("$quantity т · $weight г/м² · $thickness мкм · $moisture %")
                Surface(
                    modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp),
                    color = if (passed) colors.primaryContainer else colors.secondaryContainer,
                    contentColor = if (passed) colors.onPrimaryContainer else colors.onSecondaryContainer
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(if (passed) "Показатели в пределах нормы" else "Требуется проверка",
                            style = MaterialTheme.typography.titleMedium)
                        if (passed) {
                            val total = order.produced.toBigDecimal() + BigDecimal.valueOf(request.quantityKg.toLong(), 3)
                            val remaining = (order.planned.toBigDecimal() - total).max(BigDecimal.ZERO)
                            Text("После приёмки — ${total.formatTons()} т из ${order.planned} т")
                            Text("Останется выпустить ${remaining.formatTons()} т")
                        } else {
                            Text("Отклонения: ${result.joinToString { it.label() }}. Объём не войдёт в выполнение плана.")
                        }
                    }
                }
            }
            error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                enabled = !busy && request != null && result?.contains(QualityIssue.UNKNOWN_GRADE) != true,
                modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
                onClick = {
                    if (request == null || busy) return@Button
                    busy = true
                    error = null
                    scope.launch {
                        try {
                            if (result == null) {
                                issues = validate(request)
                            } else {
                                register(request)
                                dismiss()
                            }
                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            Log.e("MillShift", "Batch operation failed", e)
                            error = "Не удалось получить ответ сервера. Повторите попытку."
                        } finally {
                            busy = false
                        }
                    }
                }
            ) {
                Text(when {
                    busy -> "Обработка…"
                    result == null -> "Проверить партию"
                    result.isEmpty() -> "Зарегистрировать выпуск"
                    else -> "Отправить на проверку"
                })
            }
            TextButton(
                enabled = !busy,
                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                onClick = {
                    if (result == null) dismiss() else {
                        issues = null
                        error = null
                        requestId = UUID.randomUUID().toString()
                    }
                }
            ) { Text(if (result == null) "Отмена" else "Изменить данные") }
        }
    }
}

private fun String.decimal() = replace(',', '.').toBigDecimalOrNull()
private fun BigDecimal.formatTons() = stripTrailingZeros().toPlainString().replace('.', ',')
private val decimalInput = Regex("""[0-9]{0,6}([.,][0-9]{0,3})?""")

@Composable
private fun Measurement(
    label: String, unit: String, value: String, update: (String) -> Unit,
    range: String? = null, max: Int? = null, enabled: Boolean
) {
    val number = value.decimal()
    val error = value.isNotBlank() && (number == null || number.signum() <= 0 ||
        (max != null && number > max.toBigDecimal()))
    OutlinedTextField(
        value = value,
        onValueChange = { if (decimalInput.matches(it)) update(it) },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = enabled,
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
