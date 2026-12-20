// Screen 30 — Reviews ViewModel · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Review
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.repository.ServiceProviderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ReviewsViewModel(
    private val repository: ServiceProviderRepository,
    private val providerId: Long
) : ViewModel() {

    val provider: StateFlow<ServiceProvider?> =
        repository.observeProvider(providerId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                null
            )

    val reviews: StateFlow<List<Review>> =
        repository.observeReviews(providerId)
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                emptyList()
            )

    fun addReview(
        rating: Int,
        comment: String,
        onResult: (Boolean) -> Unit
    ) {
        viewModelScope.launch {
            val success = repository.addReview(
                providerId,
                rating,
                comment
            )
            onResult(success)
        }
    }

    companion object {
        fun factory(providerId: Long) = viewModelFactory {
            initializer {
                ReviewsViewModel(
                    bizConnectContainer().serviceProviderRepository,
                    providerId
                )
            }
        }
    }
}