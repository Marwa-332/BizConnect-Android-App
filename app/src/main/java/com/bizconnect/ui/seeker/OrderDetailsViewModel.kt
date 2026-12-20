// Screen 29 — Order Details ViewModel · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Order
import com.bizconnect.domain.repository.OrderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class OrderDetailsViewModel(
    orders: OrderRepository,
    orderCode: String
) : ViewModel() {

    val uiState: StateFlow<Order?> =
        orders.observeOrder(orderCode)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                null
            )

    companion object {
        fun factory(orderCode: String) = viewModelFactory {
            initializer {
                OrderDetailsViewModel(
                    bizConnectContainer().orderRepository,
                    orderCode
                )
            }
        }
    }
}