package com.dvulist.millshift.contract

import kotlinx.serialization.Serializable

@Serializable
data class ProductionOrderDto(
    val orderId: String,
    val productName: String,
    val basisWeight: Int,
    val planned: Int,
    val produced: Double,
    val specification: SpecificationDto? = null,
    val batches: List<BatchDto> = emptyList()
)

@Serializable
data class SpecificationDto(
    val minWeight: Int,
    val maxWeight: Int,
    val minThickness: Int,
    val maxThickness: Int,
    val minMoisture: Double,
    val maxMoisture: Double
)

@Serializable
data class BatchRequest(
    val requestId: String,
    val orderId: String,
    val quantityKg: Int,
    val weight: Double,
    val thickness: Double,
    val moisture: Double
)

@Serializable
enum class QualityIssue { WEIGHT, THICKNESS, MOISTURE, UNKNOWN_GRADE }

@Serializable
data class BatchDto(
    val request: BatchRequest,
    val issues: List<QualityIssue>,
    val registeredAt: Long
)
