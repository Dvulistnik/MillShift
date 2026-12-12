package com.dvulist.millshift.abap_runtime

import android.content.Context
import androidx.javascriptengine.JavaScriptSandbox
import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue
import com.dvulist.millshift.server.AbapRuntime
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

class AndroidAbapRuntime(context: Context) : AbapRuntime {

    private val appContext = context.applicationContext

    private val mutex = Mutex()

    private val bundle by lazy {
        appContext.assets.open("millshift.js")
            .bufferedReader()
            .use { it.readText() }
    }

    override suspend fun getOrders(): List<ProductionOrderDto> {
        val result = evaluate("getOrders()")
        return Json.decodeFromString<List<ProductionOrderDto>>(result)
    }

    override suspend fun validateBatch(grade: Int, batch: BatchRequest): List<QualityIssue> {
        val result = evaluate("validateBatch($grade, ${batch.weight}, ${batch.thickness}, ${batch.moisture})")
        return Json.decodeFromString<List<QualityIssue>>(result)
    }

    override suspend fun calculateRemaining(
        planned: Int,
        produced: Int
    ): Int {
        return evaluate(
            "calculateRemaining($planned, $produced)"
        ).toInt()
    }

    private suspend fun evaluate(script: String): String =
        mutex.withLock {
            withContext(Dispatchers.IO) {
                check(JavaScriptSandbox.isSupported()) {
                    "JavaScriptSandbox is not supported"
                }

                JavaScriptSandbox.createConnectedInstanceAsync(appContext)
                    .get(10, TimeUnit.SECONDS)
                    .use { sandbox ->
                        check(
                            sandbox.isFeatureSupported(
                                JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN
                            )
                        )

                        sandbox.createIsolate().use { isolate ->
                            isolate.evaluateJavaScriptAsync(bundle)
                                .get(10, TimeUnit.SECONDS)

                            isolate.evaluateJavaScriptAsync(script)
                                .get(5, TimeUnit.SECONDS)
                        }
                    }
            }
        }
}
