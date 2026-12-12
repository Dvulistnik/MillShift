package com.dvulist.millshift.di

import android.content.Context
import com.dvulist.millshift.abap_runtime.AndroidAbapRuntime
import com.dvulist.millshift.client.KtorProductionApi
import com.dvulist.millshift.client.ProductionApi
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.server.MillShiftServer
import com.dvulist.millshift.server.ShiftSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

class LocalProductionApi(context: Context) : ProductionApi {
    private val session = ShiftSession(AndroidAbapRuntime(context.applicationContext))

    override suspend fun getOrders() = request { it.getOrders() }
    override suspend fun validateBatch(batch: BatchRequest) = request { it.validateBatch(batch) }
    override suspend fun registerBatch(batch: BatchRequest) = request { it.registerBatch(batch) }

    private suspend fun <T> request(block: suspend (ProductionApi) -> T): T = withContext(Dispatchers.IO) {
        val server = MillShiftServer(session)
        try {
            KtorProductionApi(server.start(), server.sessionToken).use { block(it) }
        } finally {
            withContext(NonCancellable) { server.stop() }
        }
    }
}
