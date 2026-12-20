// Screen 15 — Application Submitted (ViewModel) · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.JobApplication
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.repository.ApplicationRepository
import com.bizconnect.domain.repository.OpportunityRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ApplicationSubmittedUiState(
    val isLoading: Boolean = true,
    val opportunity: Opportunity? = null,
    val application: JobApplication? = null
) {
    /** Application number shown to the user, e.g. "APP-110" (APP- so it never looks like an order number BC-2048). */
    val reference: String? get() = application?.let { "APP-${it.id}" }
}

class ApplicationSubmittedViewModel(
    opportunityId: Long,
    opportunities: OpportunityRepository,
    applications: ApplicationRepository
) : ViewModel() {

    val uiState: StateFlow<ApplicationSubmittedUiState> = combine(
        opportunities.observeOpportunity(opportunityId),
        applications.observeApplicationFor(opportunityId)
    ) { opportunity, application ->
        ApplicationSubmittedUiState(isLoading = false, opportunity = opportunity, application = application)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ApplicationSubmittedUiState())

    companion object {
        fun factory(opportunityId: Long) = viewModelFactory {
            initializer {
                val container = bizConnectContainer()
                ApplicationSubmittedViewModel(opportunityId, container.opportunityRepository, container.applicationRepository)
            }
        }
    }
}
