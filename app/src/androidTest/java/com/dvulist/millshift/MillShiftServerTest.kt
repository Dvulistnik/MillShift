package com.dvulist.millshift

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.dvulist.millshift.abap_runtime.AndroidAbapRuntime
import com.dvulist.millshift.client.KtorProductionApi
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue
import com.dvulist.millshift.di.LocalProductionApi
import com.dvulist.millshift.server.MillShiftServer
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.junit.Test
import org.junit.runner.RunWith
import java.net.HttpURLConnection
import java.net.URL

@RunWith(AndroidJUnit4::class)
class MillShiftServerTest {
    @Test
    fun batchRegistrationUsesAbapAndSurvivesServerRestart() {
        runBlocking(Dispatchers.IO) {
            val api = LocalProductionApi(InstrumentationRegistry.getInstrumentation().targetContext)
            val order = api.getOrders().first { it.orderId == "100045" }
            order.specification?.minMoisture shouldBe 4.5
            val wet = BatchRequest("wet", order.orderId, 10_000, 81.0, 105.0, 7.8)
            api.validateBatch(wet) shouldBe listOf(QualityIssue.MOISTURE)
            api.registerBatch(wet).produced shouldBe 94.0
            val dry = wet.copy(requestId = "dry", moisture = 6.0)
            api.registerBatch(dry).produced shouldBe 104.0
            val updated = api.getOrders().first { it.orderId == order.orderId }
            updated.batches.size shouldBe 2
            updated.produced shouldBe 104.0
        }
    }

    @Test
    fun serverShouldHandleRepeatedStartAndStop() = runBlocking(Dispatchers.IO) {
        repeat(3) {
            verifyServerHealth()
        }
    }

    @Test
    fun serverShouldReturnProductionOrders() = runBlocking(Dispatchers.IO) {
        val server = MillShiftServer(runtime)

        try {
            val port = server.start()
            val url = URL("http://127.0.0.1:$port/orders")

            val connection = url.openConnection() as HttpURLConnection

            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 15_000

                connection.responseCode shouldBe HttpURLConnection.HTTP_OK

                val body = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val orders = JSONArray(body)

                orders.length() shouldBe 3

                val order = orders.getJSONObject(0)

                order.getString("orderId") shouldBe "100045"
                order.getString("productName") shouldBe "Офсетная бумага"
                order.getInt("basisWeight") shouldBe 80
                order.getInt("planned") shouldBe 120
                order.getInt("produced") shouldBe 94
            } finally {
                connection.disconnect()
            }
        } finally {
            server.stop()
        }

        Unit
    }

    @Test
    fun clientShouldRetrieveProductionOrders() = runBlocking(Dispatchers.IO) {
        val server = MillShiftServer(runtime)

        try {
            val port = server.start()

            KtorProductionApi(port, server.sessionToken).use { api ->
                val orders = api.getOrders()

                orders.size shouldBe 3

                val order = orders.first()

                order.orderId shouldBe "100045"
                order.productName shouldBe "Офсетная бумага"
                order.basisWeight shouldBe 80
                order.planned shouldBe 120
                order.produced shouldBe 94.0
            }
        } finally {
            server.stop()
        }

        Unit
    }

    private val runtime = AndroidAbapRuntime(
        InstrumentationRegistry.getInstrumentation().targetContext
    )

    private suspend fun verifyServerHealth() = withContext(Dispatchers.IO) {
        val server = MillShiftServer(runtime)

        try {
            val port = server.start()
            val url = URL("http://127.0.0.1:$port/health")

            val connection = url.openConnection() as HttpURLConnection

            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000

                connection.responseCode shouldBe HttpURLConnection.HTTP_OK

                val body = connection.inputStream.bufferedReader().use { it.readText() }

                body shouldBe "OK"
            } finally {
                connection.disconnect()
            }
        } finally {
            server.stop()
        }
    }


}
