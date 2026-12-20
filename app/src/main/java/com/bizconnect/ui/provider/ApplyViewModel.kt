// Screen 14 — Apply for Opportunity (ViewModel) · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.model.PortfolioWork
import com.bizconnect.domain.repository.ApplicationRepository
import com.bizconnect.domain.repository.OpportunityRepository
import com.bizconnect.domain.repository.ProviderProfileRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal const val MIN_LETTER_LENGTH = 20
internal val DURATION_OPTIONS = listOf(7, 10, 14, 21, 30)

data class ApplyUiState(
    val opportunity: Opportunity? = null,
    val alreadyApplied: Boolean = false,
    val portfolio: List<PortfolioWork> = emptyList(),
    val letter: String = "",
    val price: String = "",
    val days: Int = DURATION_OPTIONS.first(),
    val confirmed: Boolean = false,
    val triedSubmit: Boolean = false, // errors show only after the first tap on "Send"
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val submitFailed: Boolean = false // the repository refused (opportunity paused, closed or removed)
) {
    val letterError: Boolean get() = letterTooShort(letter)
    val priceError: Boolean get() = priceInvalid(price)
}

sealed interface ApplyEvent {
    data class LetterChanged(val text: String) : ApplyEvent
    data class PriceChanged(val text: String) : ApplyEvent
    data class DaysSelected(val days: Int) : ApplyEvent
    data object ConfirmToggled : ApplyEvent
    data object SubmitClicked : ApplyEvent
}

/** What the user typed and chose; the rest of the screen state comes from the repositories. */
private data class ApplyForm(
    val letter: String = "",
    val price: String = "",
    val days: Int = DURATION_OPTIONS.first(),
    val confirmed: Boolean = false,
    val triedSubmit: Boolean = false,
    val isSubmitting: Boolean = false,
    val submitted: Boolean = false,
    val submitFailed: Boolean = false
)

class ApplyViewModel(
    private val opportunityId: Long,
    opportunities: OpportunityRepository,
    private val applications: ApplicationRepository,
    profile: ProviderProfileRepository
) : ViewModel() {

    private val form = MutableStateFlow(ApplyForm())

    val uiState: StateFlow<ApplyUiState> = combine(
        opportunities.observeOpportunity(opportunityId),
        applications.observeApplicationFor(opportunityId).map { it != null },
        profile.observeMyPortfolio(),
        form
    ) { opportunity, alreadyApplied, portfolio, f ->
        ApplyUiState(
            opportunity = opportunity,
            alreadyApplied = alreadyApplied,
            portfolio = portfolio,
            letter = f.letter,
            price = f.price,
            days = f.days,
            confirmed = f.confirmed,
            triedSubmit = f.triedSubmit,
            isSubmitting = f.isSubmitting,
            submitted = f.submitted,
            submitFailed = f.submitFailed
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ApplyUiState())

    fun onEvent(event: ApplyEvent) {
        when (event) {
            is ApplyEvent.LetterChanged -> form.update { it.copy(letter = event.text.take(500)) }
            is ApplyEvent.PriceChanged ->
                form.update { it.copy(price = event.text.toWesternDigits().filter(Char::isDigit).take(7)) }
            is ApplyEvent.DaysSelected -> form.update { it.copy(days = event.days) }
            ApplyEvent.ConfirmToggled -> form.update { it.copy(confirmed = !it.confirmed) }
            ApplyEvent.SubmitClicked -> submit()
        }
    }

    private fun submit() {
        val f = form.value
        form.update { it.copy(triedSubmit = true) }
        if (f.isSubmitting || letterTooShort(f.letter) || priceInvalid(f.price) || !f.confirmed) return

        form.update { it.copy(isSubmitting = true, submitFailed = false) }
        viewModelScope.launch {
            // Saves the application in Room (replaces an older one) and adds a notification.
            // submit() throws when the opportunity is no longer ACTIVE, so the app shows an error instead of closing.
            val saved = try {
                applications.submit(opportunityId, f.letter.trim(), f.price.toInt(), f.days)
                true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            form.update { it.copy(isSubmitting = false, submitted = saved, submitFailed = !saved) }
        }
    }

    companion object {
        fun factory(opportunityId: Long) = viewModelFactory {
            initializer {
                val container = bizConnectContainer()
                ApplyViewModel(
                    opportunityId,
                    container.opportunityRepository,
                    container.applicationRepository,
                    container.providerProfileRepository
                )
            }
        }
    }
}

private fun letterTooShort(letter: String) = letter.trim().length < MIN_LETTER_LENGTH

private fun priceInvalid(price: String) = (price.toIntOrNull() ?: 0) <= 0

/** The Arabic keyboard types ٠١٢…٩; toIntOrNull() only understands 0–9. */
private fun String.toWesternDigits(): String = map { c ->
    when (c) {
        in '٠'..'٩' -> '0' + (c - '٠')
        in '۰'..'۹' -> '0' + (c - '۰')
        else -> c
    }
}.joinToString("")
