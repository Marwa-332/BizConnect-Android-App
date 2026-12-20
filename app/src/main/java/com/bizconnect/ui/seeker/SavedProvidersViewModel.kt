// Screen 32 — Saved Providers ViewModel · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.repository.ServiceProviderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class SavedProvidersViewModel(
    repository: ServiceProviderRepository
) : ViewModel() {

    val uiState: StateFlow<List<ServiceProvider>> =
        repository.observeSaved()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SavedProvidersViewModel(
                    bizConnectContainer().serviceProviderRepository
                )
            }
        }
    }
}