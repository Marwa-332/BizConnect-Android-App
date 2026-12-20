// Screen 04 — Login ViewModel · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.AccountType
import com.bizconnect.domain.model.AuthResult
import com.bizconnect.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val loading: Boolean = false,
    val wrongCredentials: Boolean = false,
    val loggedInAs: AccountType? = null,
)

class LoginViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun login(email: String, password: String) {
        if (_uiState.value.loading) return
        _uiState.value = LoginUiState(loading = true)
        viewModelScope.launch {
            _uiState.value = when (val result = auth.login(email, password)) {
                is AuthResult.Success -> LoginUiState(loggedInAs = result.user.accountType)
                else -> LoginUiState(wrongCredentials = true)
            }
        }
    }

    fun clearError() {
        if (_uiState.value.wrongCredentials) _uiState.value = LoginUiState()
    }

    fun onNavigated() {
        _uiState.value = LoginUiState()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { LoginViewModel(bizConnectContainer().authRepository) }
        }
    }
}
