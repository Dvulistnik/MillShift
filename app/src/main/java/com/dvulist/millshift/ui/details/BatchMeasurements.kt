package com.dvulist.millshift.ui.details

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue
import com.dvulist.millshift.contract.SpecificationDto
import com.dvulist.millshift.ui.orders.display

internal val SpecificationDto.weightRange get() = "$minWeight–$maxWeight г"
internal val SpecificationDto.thicknessRange get() = "$minThickness–$maxThickness мкм"
internal val SpecificationDto.moistureRange get() = "${minMoisture.display()}–${maxMoisture.display()} %"

@Composable
internal fun BatchMeasurements(request: BatchRequest, spec: SpecificationDto?, issues: List<QualityIssue>) {
    Column {
        MeasurementRow("Показатель", "Факт", "Допуск", header = true)
        HorizontalDivider()
        MeasurementRow("Объём выпуска", "${(request.quantityKg / 1000.0).display()} т", "—")
        MeasurementRow("Масса 1 м²", "${request.weight.display()} г", spec?.weightRange,
            flagged = QualityIssue.WEIGHT in issues)
        MeasurementRow("Толщина", "${request.thickness.display()} мкм", spec?.thicknessRange,
            flagged = QualityIssue.THICKNESS in issues)
        MeasurementRow("Влажность", "${request.moisture.display()} %", spec?.moistureRange,
            flagged = QualityIssue.MOISTURE in issues)
    }
}

@Composable
private fun MeasurementRow(
    label: String, actual: String, range: String?, flagged: Boolean = false, header: Boolean = false
) {
    val colors = MaterialTheme.colorScheme
    val style = when {
        header -> MaterialTheme.typography.labelMedium.copy(color = colors.onSurfaceVariant)
        flagged -> MaterialTheme.typography.bodySmall.copy(
            color = colors.onSecondaryContainer, fontWeight = FontWeight.SemiBold
        )
        else -> MaterialTheme.typography.bodySmall
    }
    Row(
        modifier = Modifier.fillMaxWidth()
            .then(if (flagged) Modifier.background(colors.secondaryContainer, RoundedCornerShape(8.dp)) else Modifier)
            .padding(horizontal = 6.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, Modifier.weight(0.38f), style = style)
        Text(actual, Modifier.weight(0.25f), style = style, textAlign = TextAlign.End)
        Text(range ?: "—", Modifier.weight(0.37f), style = style, textAlign = TextAlign.End)
    }
}
