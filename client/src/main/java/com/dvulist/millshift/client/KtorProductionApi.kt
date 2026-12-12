package com.dvulist.millshift.client

import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue
import io.ktor.client.request.post
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.serialization.kotlinx.json.json
import java.io.Closeable

class KtorProductionApi(
    port: Int,
    private val sessionToken: String
) : ProductionApi, Closeable {

    private val baseUrl = "http://127.0.0.1:$port"

    private val client = HttpClient(CIO) {
        expectSuccess = true

        install(ContentNegotiation) {
            json()
        }

        install(HttpTimeout) {
            connectTimeoutMillis = 5_000
            requestTimeoutMillis = 20_000
            socketTimeoutMillis = 15_000
        }
    }

    override suspend fun getOrders(): List<ProductionOrderDto> {
        return client.get("$baseUrl/orders").body()
    }

    override suspend fun validateBatch(batch: BatchRequest): List<QualityIssue> =
        submit("batches/validate", batch)

    override suspend fun registerBatch(batch: BatchRequest): ProductionOrderDto =
        submit("batches", batch)

    private suspend inline fun <reified T> submit(path: String, batch: BatchRequest): T =
        client.post("$baseUrl/$path") {
            header("X-MillShift-Session", sessionToken)
            contentType(ContentType.Application.Json)
            setBody(batch)
        }.body()

    override fun close() {
        client.close()
    }
}
