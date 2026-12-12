package com.dvulist.millshift.abap_runtime

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AndroidAbapRuntimeTest {

    private val context = InstrumentationRegistry
        .getInstrumentation()
        .targetContext

    private val runtime = AndroidAbapRuntime(context)

    @Test
    fun shouldReturnProductionOrders() = runBlocking {
        val orders = runtime.getOrders()

        orders.size shouldBe 3

        val order = orders.first()

        order.orderId shouldBe "100045"
        order.productName shouldBe "Офсетная бумага"
        order.basisWeight shouldBe 80
        order.planned shouldBe 120
        order.produced shouldBe 94.0

        Unit
    }

    @Test
    fun shouldCalculateRemainingQuantity() = runBlocking {
        runtime.calculateRemaining(120, 94) shouldBe 26

        Unit
    }

    @Test
    fun shouldReturnZeroWhenPlanExceeded() = runBlocking {
        runtime.calculateRemaining(120, 135) shouldBe 0

        Unit
    }
}
