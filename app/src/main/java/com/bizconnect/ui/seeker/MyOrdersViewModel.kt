// Screen 28 — My Orders ViewModel · Owner: Maha Alharbi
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

class MyOrdersViewModel(
    orders: OrderRepository
) : ViewModel() {

    val uiState: StateFlow<List<Order>> =
        orders.observeMyOrders()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                MyOrdersViewModel(
                    bizConnectContainer().orderRepository
                )
            }
        }
    }
}