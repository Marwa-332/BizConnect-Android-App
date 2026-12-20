package com.bizconnect.ui.company

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Candidate
import com.bizconnect.domain.repository.NotificationRepository
import com.bizconnect.domain.repository.ServiceProviderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

class CompanyDashboardViewModel(
    notifications: NotificationRepository,
    private val serviceProviders: ServiceProviderRepository
) : ViewModel() {

    val unreadCount: StateFlow<Int> = notifications.observeUnreadCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000L), 0)

    fun observeCandidates(ids: List<Long>): Flow<Map<Long, Candidate>> {
        val candidateIds = ids.distinct()
        if (candidateIds.isEmpty()) return flowOf(emptyMap())

        return combine(candidateIds.map { serviceProviders.observeCandidate(it) }) { candidates ->
            candidates.filterNotNull().associateBy { it.id }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = bizConnectContainer()
                CompanyDashboardViewModel(
                    notifications = container.notificationRepository,
                    serviceProviders = container.serviceProviderRepository
                )
            }
        }
    }
}