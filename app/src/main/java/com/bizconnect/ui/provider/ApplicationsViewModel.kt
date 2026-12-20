// Screen 16 — My Applications (ViewModel) · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.ApplicationStatus
import com.bizconnect.domain.model.JobApplication
import com.bizconnect.domain.repository.ApplicationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/** Chips from the prototype. "Interview" shows under "All" only, matching the prototype counts (3 / 1 / 1). */
enum class ApplicationsFilter(val statuses: Set<ApplicationStatus>?) {
    ALL(null),
    UNDER_REVIEW(setOf(ApplicationStatus.UNDER_REVIEW)),
    COMPLETED(setOf(ApplicationStatus.ACCEPTED, ApplicationStatus.REJECTED));

    fun matches(status: ApplicationStatus) = statuses == null || status in statuses
}

data class ApplicationsUiState(
    val isLoading: Boolean = true,
    val applications: List<JobApplication> = emptyList(),
    val filter: ApplicationsFilter = ApplicationsFilter.ALL
) {
    val visible: List<JobApplication> get() = applications.filter { filter.matches(it.status) }
    fun count(f: ApplicationsFilter): Int = applications.count { f.matches(it.status) }
}

sealed interface ApplicationsEvent {
    data class FilterSelected(val filter: ApplicationsFilter) : ApplicationsEvent
}

class ApplicationsViewModel(applications: ApplicationRepository) : ViewModel() {

    private val filter = MutableStateFlow(ApplicationsFilter.ALL)

    val uiState: StateFlow<ApplicationsUiState> = combine(
        applications.observeMyApplications(),
        filter
    ) { list, selected ->
        ApplicationsUiState(isLoading = false, applications = list, filter = selected)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ApplicationsUiState())

    fun onEvent(event: ApplicationsEvent) {
        when (event) {
            is ApplicationsEvent.FilterSelected -> filter.value = event.filter
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { ApplicationsViewModel(bizConnectContainer().applicationRepository) }
        }
    }
}
