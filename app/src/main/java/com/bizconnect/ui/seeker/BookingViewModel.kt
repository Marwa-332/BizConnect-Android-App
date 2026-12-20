// Screen 25 — Booking · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.model.ServicePackage
import com.bizconnect.domain.repository.ServiceProviderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class BookingContactMethod {
    APP_CHAT,
    PHONE_CALL,
    EMAIL
}

data class BookingDraft(
    val providerId: Long,
    val details: String,
    val preferredDate: Long,
    val contactMethod: BookingContactMethod
)

data class BookingFormState(
    val details: String = "",
    val preferredDate: Long? = null,
    val contactMethod: BookingContactMethod =
        BookingContactMethod.APP_CHAT
)

data class BookingUiState(
    val provider: ServiceProvider? = null,
    val basicPackage: ServicePackage? = null,
    val form: BookingFormState = BookingFormState(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false
) {
    val canContinue: Boolean
        get() = !isLoading &&
                !hasError &&
                provider != null &&
                basicPackage != null &&
                form.details.isNotBlank() &&
                form.preferredDate != null

    fun toDraft(): BookingDraft? {
        if (!canContinue) return null

        return BookingDraft(
            providerId = provider?.id ?: return null,
            details = form.details.trim(),
            preferredDate = form.preferredDate ?: return null,
            contactMethod = form.contactMethod
        )
    }
}

class BookingViewModel(
    providerId: Long,
    repository: ServiceProviderRepository
) : ViewModel() {

    private val formState =
        MutableStateFlow(BookingFormState())

    val uiState = combine(
        repository.observeProvider(providerId),
        repository.observePackages(providerId),
        formState
    ) { provider, packages, form ->

        BookingUiState(
            provider = provider,
            basicPackage = packages.minByOrNull {
                it.price
            },
            form = form,
            isLoading = false
        )

    }.catch {
        emit(
            BookingUiState(
                isLoading = false,
                hasError = true
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BookingUiState()
    )

    fun updateDetails(value: String) {
        formState.update {
            it.copy(details = value)
        }
    }

    fun updateDate(value: Long) {
        formState.update {
            it.copy(preferredDate = value)
        }
    }

    fun updateContact(value: BookingContactMethod) {
        formState.update {
            it.copy(contactMethod = value)
        }
    }

    companion object {

        fun factory(providerId: Long) = viewModelFactory {
            initializer {
                BookingViewModel(
                    providerId = providerId,
                    repository = bizConnectContainer()
                        .serviceProviderRepository
                )
            }
        }
    }
}