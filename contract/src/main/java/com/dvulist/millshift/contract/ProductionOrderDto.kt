package com.dvulist.millshift.contract

import kotlinx.serialization.Serializable

@Serializable
data class ProductionOrderDto(
    val orderId: String,
    val productName: String,
    val basisWeight: Int,
    val planned: Int,
    val produced: Int
)