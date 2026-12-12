package com.dvulist.millshift.server

import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue

interface AbapRuntime {

    suspend fun getOrders(): List<ProductionOrderDto>

    suspend fun validateBatch(grade: Int, batch: BatchRequest): List<QualityIssue>

    suspend fun calculateRemaining(
        planned: Int,
        produced: Int
    ): Int
}
