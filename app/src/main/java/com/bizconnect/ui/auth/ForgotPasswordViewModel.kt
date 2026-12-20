// Screen 05 — Forgot Password ViewModel · Owner: Marwa Abdulaziz
// Also used by "Change password" in the provider, seeker and company profiles (fromProfile = true).
package com.bizconnect.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Seconds before the (simulated) reset link "opens" and the new password form appears. */
const val RESET_LINK_SECONDS = 10

data class ForgotPasswordUiState(
    val prefillEmail: String = "",
    val loading: Boolean = false,
    val emailNotFound: Boolean = false,
    val linkSent: Boolean = false,
    val sentTo: String = "",
    val secondsLeft: Int = 0,
    val linkOpened: Boolean = false,
    val saving: Boolean = false,
    val saveFailed: Boolean = false,
    val passwordChanged: Boolean = false,
)

class ForgotPasswordViewModel(
    private val auth: AuthRepository,
    fromProfile: Boolean,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ForgotPasswordUiState())
    val uiState: StateFlow<ForgotPasswordUiState> = _uiState.asStateFlow()

    private var countdown: Job? = null

    init {
        // From a profile the user is logged in, so we already know the email.
        if (fromProfile) {
            viewModelScope.launch {
                val email = try { auth.observeCurrentUser().first()?.email.orEmpty() } catch (e: CancellationException) { throw e } catch (e: Exception) { "" }
                _uiState.update { it.copy(prefillEmail = email) }
            }
        }
    }

    fun sendResetLink(email: String) {
        if (_uiState.value.loading) return
        _uiState.update { it.copy(loading = true, emailNotFound = false) }
        viewModelScope.launch {
            if (auth.emailExists(email)) {
                delay(900) // The app has no server, so sending the email is simulated.
                _uiState.update {
                    it.copy(loading = false, linkSent = true, sentTo = email.trim(), secondsLeft = RESET_LINK_SECONDS)
                }
                startCountdown()
            } else {
                _uiState.update { it.copy(loading = false, emailNotFound = true) }
            }
        }
    }

    /** Kept in the ViewModel so it keeps running when the screen rotates. */
    private fun startCountdown() {
        countdown?.cancel()
        countdown = viewModelScope.launch {
            while (_uiState.value.secondsLeft > 0) {
                delay(1000)
                _uiState.update { it.copy(secondsLeft = it.secondsLeft - 1) }
            }
            // After 10 seconds we act as if the user opened the link from the email.
            _uiState.update { it.copy(linkOpened = true) }
        }
    }

    fun setNewPassword(newPassword: String) {
        val state = _uiState.value
        if (state.saving || !state.linkOpened || newPassword.length < 8) return
        _uiState.update { it.copy(saving = true, saveFailed = false) }
        viewModelScope.launch {
            val ok = try {
                auth.resetPassword(state.sentTo, newPassword)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                false
            }
            _uiState.update { it.copy(saving = false, saveFailed = !ok, passwordChanged = ok) }
        }
    }

    fun clearError() {
        if (_uiState.value.emailNotFound) _uiState.update { it.copy(emailNotFound = false) }
    }

    /** "Use a different email" */
    fun reset() {
        countdown?.cancel()
        _uiState.update { ForgotPasswordUiState(prefillEmail = it.prefillEmail) }
    }

    companion object {
        fun factory(fromProfile: Boolean) = viewModelFactory {
            initializer { ForgotPasswordViewModel(bizConnectContainer().authRepository, fromProfile) }
        }

        val Factory = factory(fromProfile = false)
    }
}
