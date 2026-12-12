package com.dvulist.millshift.abap_runtime

import androidx.javascriptengine.JavaScriptSandbox
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import io.kotest.matchers.shouldBe
import org.json.JSONArray
import org.junit.Test
import org.junit.runner.RunWith
import java.util.concurrent.TimeUnit

@RunWith(AndroidJUnit4::class)
class JavaScriptSandboxTest {

    @Test
    fun sandboxShouldExecuteTranspiledAbap() = withSandbox { sandbox ->
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val bundle = context.assets
            .open("millshift.js")
            .bufferedReader()
            .use { it.readText() }

        sandbox.createIsolate().use { isolate ->
            isolate.evaluateJavaScriptAsync(bundle)
                .get(10, TimeUnit.SECONDS)

            val result = isolate.evaluateJavaScriptAsync(
                "calculateRemaining(120, 94)"
            ).get(5, TimeUnit.SECONDS)

            result shouldBe "26"
        }
    }

    @Test
    fun sandboxShouldExecuteJavaScript() = withSandbox { sandbox ->
        sandbox.createIsolate().use { isolate ->
            val result = isolate.evaluateJavaScriptAsync(
                "String(120 - 94)"
            ).get(5, TimeUnit.SECONDS)

            result shouldBe "26"
        }
    }

    @Test
    fun sandboxShouldResolvePromise() = withSandbox { sandbox ->
        sandbox.isFeatureSupported(
            JavaScriptSandbox.JS_FEATURE_PROMISE_RETURN
        ) shouldBe true

        sandbox.createIsolate().use { isolate ->
            val script = """
            (async () => {
                const planned = 120;
                const produced = await Promise.resolve(94);

                return String(planned - produced);
            })()
        """.trimIndent()

            val result = isolate.evaluateJavaScriptAsync(script)
                .get(5, TimeUnit.SECONDS)

            result shouldBe "26"
        }
    }

    @Test
    fun sandboxShouldReturnProductionOrders() = withSandbox { sandbox ->
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        val bundle = context.assets
            .open("millshift.js")
            .bufferedReader()
            .use { it.readText() }

        sandbox.createIsolate().use { isolate ->
            isolate.evaluateJavaScriptAsync(bundle)
                .get(10, TimeUnit.SECONDS)

            val result = isolate.evaluateJavaScriptAsync(
                "getOrders()"
            ).get(5, TimeUnit.SECONDS)

            val orders = JSONArray(result)

            orders.length() shouldBe 3
            orders.getJSONObject(0).getString("orderId") shouldBe "100045"
            orders.getJSONObject(0).getString("productName") shouldBe "Офсетная бумага"
            orders.getJSONObject(0).getInt("planned") shouldBe 120
        }
    }

    private fun withSandbox(block: (JavaScriptSandbox) -> Unit) {
        val context = InstrumentationRegistry
            .getInstrumentation()
            .targetContext

        JavaScriptSandbox.isSupported() shouldBe true

        JavaScriptSandbox.createConnectedInstanceAsync(context)
            .get(10, TimeUnit.SECONDS)
            .use(block)
    }
}