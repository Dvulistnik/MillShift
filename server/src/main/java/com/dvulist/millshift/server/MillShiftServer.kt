package com.dvulist.millshift.server

import io.ktor.server.cio.CIO
import io.ktor.server.engine.embeddedServer
import io.ktor.server.response.respondText
import io.ktor.server.routing.get
import io.ktor.server.routing.routing

class MillShiftServer {
    private val server = embeddedServer(
        factory = CIO,
        host = "127.0.0.1",
        port = 0
    ) {
        routing {
            get("/health") {
                call.respondText("OK")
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