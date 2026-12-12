package com.dvulist.millshift.navigation

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.dvulist.millshift.contract.BatchRequest
import com.dvulist.millshift.contract.QualityIssue
import com.dvulist.millshift.ui.details.OrderDetailsScreen
import com.dvulist.millshift.ui.orders.OrdersScreen
import com.dvulist.millshift.ui.orders.OrdersState
import kotlinx.serialization.Serializable

@Serializable
private data object Orders : NavKey

@Serializable
private data class Details(val orderId: String) : NavKey

@Composable
fun MillShiftNavDisplay(
    state: OrdersState,
    retry: () -> Unit,
    validate: suspend (BatchRequest) -> List<QualityIssue>,
    register: suspend (BatchRequest) -> Unit
) {
    val backStack = rememberNavBackStack(Orders)
    val back: () -> Unit = { if (backStack.size > 1) backStack.removeAt(backStack.lastIndex) }

    NavDisplay(
        backStack = backStack,
        onBack = back,
        entryProvider = entryProvider {
            entry<Orders> {
                OrdersScreen(state, retry) { id ->
                    if (backStack.lastOrNull() == Orders) backStack.add(Details(id))
                }
            }
            entry<Details> { key ->
                val order = (state as? OrdersState.Ready)?.orders?.find { it.orderId == key.orderId }
                if (order != null) {
                    OrderDetailsScreen(order, back, validate, register)
                } else if (state is OrdersState.Ready) {
                    androidx.compose.runtime.LaunchedEffect(key) { back() }
                } else {
                    OrdersScreen(state, retry) {}
                }
            }
        }
    )
}
