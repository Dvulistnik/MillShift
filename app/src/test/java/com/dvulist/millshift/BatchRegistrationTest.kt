package com.dvulist.millshift

import com.dvulist.millshift.client.KtorProductionApi
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.QualityIssue
import com.dvulist.millshift.server.AbapRuntime
import com.dvulist.millshift.server.MillShiftServer
import com.dvulist.millshift.server.ShiftSession
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class BatchRegistrationTest {
    private val runtime = object : AbapRuntime {
        override suspend fun getOrders() =
            listOf(ProductionOrderDto("100045", "Офсетная бумага", 80, 120, 94.0))

        override suspend fun validateBatch(grade: Int, batch: BatchRequest): List<QualityIssue> {
            check(grade == 80)
            return if (batch.moisture == 7.8) listOf(QualityIssue.MOISTURE) else emptyList()
        }

        override suspend fun calculateRemaining(planned: Int, produced: Int): Int = error("Unused")
    }

    private val session = ShiftSession(runtime)

    private suspend fun <T> request(block: suspend (KtorProductionApi) -> T): T {
        val server = MillShiftServer(session)
        try {
            return KtorProductionApi(server.start(), server.sessionToken).use { block(it) }
        } finally {
            server.stop()
        }
    }

    @Test
    fun qualityHoldAndRetryDoNotIncreaseActualProduction() = runBlocking {
        val wet = BatchRequest("1", "100045", 10_250, 81.0, 105.0, 7.8)
        val accepted = wet.copy(requestId = "2", moisture = 6.0)
        assertEquals(listOf(QualityIssue.MOISTURE), request { it.validateBatch(wet) })
        assertEquals(0, request { it.getOrders() }.single().batches.size)
        assertEquals(94.0, request { it.registerBatch(wet) }.produced, 0.0)
        repeat(2) {
            assertEquals(104.25, request { it.registerBatch(accepted) }.produced, 0.0)
        }
        val order = request { it.getOrders() }.single()
        assertEquals(listOf(wet, accepted), order.batches.map { it.request })
        assertEquals(listOf(QualityIssue.MOISTURE), order.batches.first().issues)
        assertEquals(104.25, order.produced, 0.0)
    }
}
