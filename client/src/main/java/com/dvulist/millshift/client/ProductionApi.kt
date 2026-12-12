package com.dvulist.millshift.client

import com.dvulist.millshift.contract.ProductionOrderDto

interface ProductionApi {
    suspend fun getOrders(): List<ProductionOrderDto>
}