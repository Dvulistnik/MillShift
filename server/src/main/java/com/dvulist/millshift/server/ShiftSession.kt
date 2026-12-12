package com.dvulist.millshift.server

import com.dvulist.millshift.contract.BatchDto
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.QualityIssue
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.math.BigDecimal

/** Shared by the short-lived HTTP servers for one demo session. */
class ShiftSession(private val runtime: AbapRuntime) {
    private val mutex = Mutex()
    private var orders: List<ProductionOrderDto>? = null

    private suspend fun current() = orders ?: runtime.getOrders().also { orders = it }

    suspend fun getOrders() = mutex.withLock { current() }

    private suspend fun orderFor(batch: BatchRequest): ProductionOrderDto {
        require(batch.requestId.isNotBlank() && batch.requestId.length <= 64)
        require(batch.quantityKg in 1..999_999_999)
        for (number in listOf(batch.weight, batch.thickness, batch.moisture)) {
            require(number > 0 && number < 1_000_000 && number.toBigDecimal().stripTrailingZeros().scale() <= 3)
        }
        require(batch.moisture <= 100)
        return requireNotNull(current().find { it.orderId == batch.orderId })
    }

    suspend fun validate(batch: BatchRequest): List<QualityIssue> = mutex.withLock {
        runtime.validateBatch(orderFor(batch).basisWeight, batch)
    }

    suspend fun register(batch: BatchRequest): ProductionOrderDto = mutex.withLock {
        val order = orderFor(batch)
        // A retry after a lost response must not credit the same batch twice.
        val existing = order.batches.find { it.request.requestId == batch.requestId }
        if (existing != null) {
            require(existing.request == batch)
            return@withLock order
        }
        val issues = runtime.validateBatch(order.basisWeight, batch)
        require(QualityIssue.UNKNOWN_GRADE !in issues)
        val accepted = if (issues.isEmpty()) batch.quantityKg else 0
        val updated = order.copy(
            produced = (order.produced.toBigDecimal() + BigDecimal.valueOf(accepted.toLong(), 3)).toDouble(),
            batches = order.batches + BatchDto(batch, issues, System.currentTimeMillis())
        )
        orders = current().map { if (it.orderId == updated.orderId) updated else it }
        updated
    }
}
