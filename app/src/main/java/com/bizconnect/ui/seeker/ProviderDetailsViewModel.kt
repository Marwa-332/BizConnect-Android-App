// Screen 24 — Provider Details · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.model.ServicePackage
import com.bizconnect.domain.model.Review
import com.bizconnect.domain.repository.ServiceProviderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn

data class ProviderDetailsUiState(
    val provider: ServiceProvider? = null,
    val basicPackage: ServicePackage? = null,
    val reviews: List<Review> = emptyList(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false
)

class ProviderDetailsViewModel(
    providerId: Long,
    repository: ServiceProviderRepository
) : ViewModel() {

    val uiState = combine(
        repository.observeProvider(providerId),
        repository.observePackages(providerId),
        repository.observeReviews(providerId)
    ) { provider, packages, reviews ->

        ProviderDetailsUiState(
            provider = provider,
            basicPackage = packages.minByOrNull { it.price },
            reviews = reviews,
            isLoading = false
        )

    }.catch {
        emit(
            ProviderDetailsUiState(
                isLoading = false,
                hasError = true
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProviderDetailsUiState()
    )

    companion object {

        fun factory(providerId: Long) = viewModelFactory {
            initializer {
                ProviderDetailsViewModel(
                    providerId = providerId,
                    repository = bizConnectContainer()
                        .serviceProviderRepository
                )
            }
        }
    }
}