package com.dvulist.millshift.server

import com.dvulist.millshift.contract.BatchRequest
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.routing.post
import java.util.UUID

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
    private val session: ShiftSession
) {
    constructor(runtime: AbapRuntime) : this(ShiftSession(runtime))

    val sessionToken = UUID.randomUUID().toString()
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
                call.respond(session.getOrders())
            }

            for (path in listOf("/batches/validate", "/batches")) {
                post(path) {
                    if (call.request.headers["X-MillShift-Session"] != sessionToken) {
                        call.respond(HttpStatusCode.Forbidden)
                        return@post
                    }
                    val batch = call.receive<BatchRequest>()
                    try {
                        if (path == "/batches") {
                            call.respond(session.register(batch))
                        } else {
                            call.respond(session.validate(batch))
                        }
                    } catch (_: IllegalArgumentException) {
                        call.respond(HttpStatusCode.BadRequest)
                    }
                }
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
