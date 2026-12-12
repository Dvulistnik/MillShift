package com.dvulist.millshift.server

import io.ktor.serialization.kotlinx.json.json
import io.ktor.server.application.install
import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.plugins.contentnegotiation.ContentNegotiation
import io.ktor.server.response.respond
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

class MillShiftServer(
    private val abapRuntime: AbapRuntime
) {
    private val server = embeddedServer(
        factory = CIO,
        host = "127.0.0.1",
        port = 0
    ) {
        install(ContentNegotiation) {
            json()
        }

        routing {
            get("/health") {
                call.respondText("OK")
            }

            get("/orders") {
                call.respond(abapRuntime.getOrders())
            }
        }
    }

    suspend fun start(): Int {
        server.startSuspend(wait = false)

        return server.engine
            .resolvedConnectors()
            .single()
            .port
    }

    suspend fun stop() {
        server.stopSuspend(
            gracePeriodMillis = 100,
            timeoutMillis = 1000
        )
    }
}