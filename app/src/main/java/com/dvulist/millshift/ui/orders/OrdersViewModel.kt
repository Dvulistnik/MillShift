package com.dvulist.millshift.ui.orders

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dvulist.millshift.client.ProductionApi
import com.dvulist.millshift.contract.ProductionOrderDto
import com.dvulist.millshift.contract.BatchRequest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface OrdersState {
    data object Loading : OrdersState
    data object Failed : OrdersState
    data class Ready(val orders: List<ProductionOrderDto>) : OrdersState
}

class OrdersViewModel(private val api: ProductionApi) : ViewModel() {
    private val _state = MutableStateFlow<OrdersState>(OrdersState.Loading)
    val state = _state.asStateFlow()

    init { load() }

    suspend fun validate(batch: BatchRequest) = api.validateBatch(batch)

    suspend fun register(batch: BatchRequest) {
        val updated = api.registerBatch(batch)
        val state = _state.value as? OrdersState.Ready ?: return
        _state.value = OrdersState.Ready(state.orders.map {
            if (it.orderId == updated.orderId) updated else it
        })
    }

    fun load() {
        _state.value = OrdersState.Loading
        viewModelScope.launch {
            try {
                _state.value = OrdersState.Ready(api.getOrders())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e("MillShift", "Loading production orders failed", e)
                _state.value = OrdersState.Failed
            }
        }
    }
}
