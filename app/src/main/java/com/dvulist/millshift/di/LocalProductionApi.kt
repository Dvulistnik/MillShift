package com.dvulist.millshift.di

import android.content.Context
import com.dvulist.millshift.abap_runtime.AndroidAbapRuntime
import com.dvulist.millshift.client.KtorProductionApi
import com.dvulist.millshift.client.ProductionApi
import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.server.MillShiftServer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class LocalProductionApi(context: Context) : ProductionApi {
    private val runtime = AndroidAbapRuntime(context.applicationContext)

    // One HTTP session per refresh. No listening socket while the UI displays cached data.
    override suspend fun getOrders(): List<ProductionOrderDto> = withContext(Dispatchers.IO) {
        val server = MillShiftServer(runtime)
        try {
            KtorProductionApi(server.start()).use { it.getOrders() }
        } finally {
            withContext(NonCancellable) { server.stop() }
        }
    }
}
