package com.dvulist.millshift

import androidx.test.ext.junit.runners.AndroidJUnit4
import com.dvulist.millshift.server.MillShiftServer
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.Test
import org.junit.runner.RunWith
import java.net.HttpURLConnection
import java.net.URL

@RunWith(AndroidJUnit4::class)
class MillShiftServerTest {
    @Test
    fun serverShouldHandleRepeatedStartAndStop() = runBlocking(Dispatchers.IO) {
        repeat(3) {
            verifyServerHealth()
        }
    }

    private suspend fun verifyServerHealth() = withContext(Dispatchers.IO) {
        val server = MillShiftServer()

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