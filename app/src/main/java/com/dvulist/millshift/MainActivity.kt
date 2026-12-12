package com.dvulist.millshift

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dvulist.millshift.di.LocalProductionApi
import com.dvulist.millshift.navigation.MillShiftNavDisplay
import com.dvulist.millshift.ui.orders.OrdersViewModel
import com.dvulist.millshift.ui.theme.MillShiftTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MillShiftTheme {
                val model = viewModel { OrdersViewModel(LocalProductionApi(applicationContext)) }
                val state by model.state.collectAsStateWithLifecycle()
                MillShiftNavDisplay(state, model::load, model::validate, model::register)
            }
        }
    }
}
