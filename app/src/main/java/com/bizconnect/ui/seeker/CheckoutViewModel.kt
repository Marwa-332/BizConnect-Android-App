// Screen 26 — Checkout · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.model.ServicePackage
import com.bizconnect.domain.repository.ServiceProviderRepository
import com.bizconnect.domain.repository.OrderRepository
import com.bizconnect.domain.usecase.PriceCalculator
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CheckoutPaymentMethod(
    val databaseValue: String
) {
    MADA("بطاقة مدى"),
    CREDIT_CARD("بطاقة ائتمانية"),
    APPLE_PAY("Apple Pay"),
    BANK_TRANSFER("تحويل بنكي")
}

data class CheckoutPaymentState(
    val method: CheckoutPaymentMethod =
        CheckoutPaymentMethod.MADA,
    val isSubmitting: Boolean = false,
    val hasError: Boolean = false,
    val orderCode: String? = null
)

data class CheckoutUiState(
    val provider: ServiceProvider? = null,
    val basicPackage: ServicePackage? = null,
    val payment: CheckoutPaymentState =
        CheckoutPaymentState(),
    val isLoading: Boolean = true,
    val hasError: Boolean = false
) {
    val quote
        get() = basicPackage?.let {
            PriceCalculator.quote(it.price)
        }

    val canPay: Boolean
        get() = !isLoading &&
                !hasError &&
                provider != null &&
                basicPackage != null &&
                !payment.isSubmitting &&
                payment.orderCode == null
}

class CheckoutViewModel(
    private val draft: BookingDraft,
    providerRepository: ServiceProviderRepository,
    private val orderRepository: OrderRepository
) : ViewModel() {

    private val paymentState =
        MutableStateFlow(CheckoutPaymentState())

    val uiState = combine(
        providerRepository.observeProvider(
            draft.providerId
        ),
        providerRepository.observePackages(
            draft.providerId
        ),
        paymentState
    ) { provider, packages, payment ->

        CheckoutUiState(
            provider = provider,
            basicPackage = packages.minByOrNull {
                it.price
            },
            payment = payment,
            isLoading = false
        )

    }.catch {
        emit(
            CheckoutUiState(
                isLoading = false,
                hasError = true
            )
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CheckoutUiState()
    )

    fun selectPaymentMethod(
        method: CheckoutPaymentMethod
    ) {
        paymentState.update {
            if (it.isSubmitting || it.orderCode != null) {
                it
            } else {
                it.copy(
                    method = method,
                    hasError = false
                )
            }
        }
    }

    fun placeOrder() {
        val payment = paymentState.value

        if (!uiState.value.canPay ||
            payment.isSubmitting ||
            payment.orderCode != null ||
            draft.details.isBlank() ||
            draft.preferredDate <= 0L
        ) return

        paymentState.update {
            it.copy(
                isSubmitting = true,
                hasError = false
            )
        }

        viewModelScope.launch {
            try {
                val contactMethod = when (
                    draft.contactMethod
                ) {
                    BookingContactMethod.APP_CHAT ->
                        "محادثة داخل التطبيق"

                    BookingContactMethod.PHONE_CALL ->
                        "مكالمة هاتفية"

                    BookingContactMethod.EMAIL ->
                        "البريد الإلكتروني"
                }

                val code = orderRepository.placeOrder(
                    providerId = draft.providerId,
                    details = draft.details,
                    preferredDate = draft.preferredDate,
                    contactMethod = contactMethod,
                    paymentMethod =
                        payment.method.databaseValue
                )

                paymentState.update {
                    it.copy(
                        isSubmitting = false,
                        orderCode = code
                    )
                }

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                paymentState.update {
                    it.copy(
                        isSubmitting = false,
                        hasError = true
                    )
                }
            }
        }
    }

    companion object {

        fun factory(draft: BookingDraft) =
            viewModelFactory {
                initializer {
                    val container =
                        bizConnectContainer()

                    CheckoutViewModel(
                        draft = draft,
                        providerRepository =
                            container.serviceProviderRepository,
                        orderRepository =
                            container.orderRepository
                    )
                }
            }
    }
}
