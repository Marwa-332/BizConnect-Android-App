// Screen 03 — Sign Up ViewModel · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.AuthResult
import com.bizconnect.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class SignUpUiState(
    val loading: Boolean = false,
    val emailAlreadyUsed: Boolean = false,
    val accountCreated: Boolean = false,
)

class SignUpViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(SignUpUiState())
    val uiState: StateFlow<SignUpUiState> = _uiState.asStateFlow()

    fun signUp(name: String, email: String, password: String) {
        if (_uiState.value.loading) return
        _uiState.value = SignUpUiState(loading = true)
        viewModelScope.launch {
            _uiState.value = when (auth.signUp(name, email, password)) {
                is AuthResult.Success -> SignUpUiState(accountCreated = true)
                else -> SignUpUiState(emailAlreadyUsed = true)
            }
        }
    }

    fun clearError() {
        if (_uiState.value.emailAlreadyUsed) _uiState.value = SignUpUiState()
    }

    fun onNavigated() {
        _uiState.value = SignUpUiState()
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { SignUpViewModel(bizConnectContainer().authRepository) }
        }
    }
}
