package com.dvulist.millshift.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        backStack = backStack,
        onBack = back,
        transitionSpec = {
            slideInHorizontally(tween(260)) { it } togetherWith
                slideOutHorizontally(tween(260)) { -it / 4 }
        },
        popTransitionSpec = {
            slideInHorizontally(tween(220)) { -it / 4 } togetherWith
                slideOutHorizontally(tween(220)) { it }
        },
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
