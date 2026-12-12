package com.dvulist.millshift.server

import com.dvulist.millshift.contract.ProductionOrderDto

interface AbapRuntime {

    suspend fun getOrders(): List<ProductionOrderDto>

    suspend fun calculateRemaining(
        planned: Int,
        produced: Int
    ): Int
}