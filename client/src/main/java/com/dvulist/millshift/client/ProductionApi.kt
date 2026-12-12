package com.dvulist.millshift.client

import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue

interface ProductionApi {
    suspend fun getOrders(): List<ProductionOrderDto>
    suspend fun validateBatch(batch: BatchRequest): List<QualityIssue>
    suspend fun registerBatch(batch: BatchRequest): ProductionOrderDto
}
