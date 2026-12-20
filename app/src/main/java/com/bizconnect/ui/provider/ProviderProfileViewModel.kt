// Screen 19 — Service Provider Profile (ViewModel) · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.repository.ApplicationRepository
import com.bizconnect.domain.repository.ProviderProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class ProviderProfileUiState(
    val isLoading: Boolean = true,
    val providerId: Long = 0L,
    val name: String = "",
    val title: String = "",
    val city: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val worksCount: Int = 0,        // works in the portfolio, shown as "projects"
    val applicationsCount: Int = 0,
    val completion: Int = 0         // 0–100
)

class ProviderProfileViewModel(
    profile: ProviderProfileRepository,
    applications: ApplicationRepository
) : ViewModel() {

    val uiState: StateFlow<ProviderProfileUiState> = combine(
        profile.observeMyProfile(),
        profile.observeMySkills(),
        profile.observeMyPortfolio(),
        applications.observeMyApplications()
    ) { me, skills, portfolio, myApplications ->
        if (me == null) {
            ProviderProfileUiState(isLoading = false)
        } else {
            // Profile completion = how many of these five things are filled in.
            val filled = listOf(
                me.specialty.isNotBlank(),
                me.city.isNotBlank(),
                me.about.isNotBlank(),
                skills.isNotEmpty(),
                portfolio.isNotEmpty()
            ).count { it }
            ProviderProfileUiState(
                isLoading = false,
                providerId = me.id,
                name = me.name,
                title = me.specialty,
                city = me.city,
                rating = me.rating,
                reviewCount = me.reviewCount,
                worksCount = portfolio.size,
                applicationsCount = myApplications.size,
                completion = filled * 100 / 5
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProviderProfileUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = bizConnectContainer()
                ProviderProfileViewModel(container.providerProfileRepository, container.applicationRepository)
            }
        }
    }
}
