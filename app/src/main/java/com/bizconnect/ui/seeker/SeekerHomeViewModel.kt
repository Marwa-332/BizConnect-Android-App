// Screen 22 — Seeker Home · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.ProviderFilter
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.repository.AuthRepository
import com.bizconnect.domain.repository.ServiceProviderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

data class SeekerHomeUiState(
    val userName: String = "",
    val providers: List<ServiceProvider> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

class SeekerHomeViewModel(
    authRepository: AuthRepository,
    serviceProviderRepository: ServiceProviderRepository
) : ViewModel() {

    val uiState = combine(
        authRepository.observeCurrentUser(),
        serviceProviderRepository.searchProviders(
            query = "",
            filter = ProviderFilter()
        )
    ) { user, providers ->

        SeekerHomeUiState(
            userName = user?.fullName.orEmpty(),
            providers = providers,
            isLoading = false
        )

    }.catch {
        emit(
            SeekerHomeUiState(
                isLoading = false,
                hasError = true
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SeekerHomeUiState()
    )

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = bizConnectContainer()

                SeekerHomeViewModel(
                    authRepository = container.authRepository,
                    serviceProviderRepository =
                        container.serviceProviderRepository
                )
            }
        }
    }
}