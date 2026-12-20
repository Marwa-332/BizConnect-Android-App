// Screen 21 — Change Password · Owner: Lena Aldossary
package com.bizconnect.ui.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.repository.AuthRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class PasswordResult {
    NONE,
    SUCCESS,
    INVALID_CURRENT,
    ERROR
}

data class ChangePasswordUiState(
    val current: String = "",
    val newPassword: String = "",
    val confirm: String = "",
    val isSaving: Boolean = false,
    val result: PasswordResult = PasswordResult.NONE
) {
    val hasLength: Boolean
        get() = newPassword.length >= 8

    val hasNumber: Boolean
        get() = newPassword.any { it.isDigit() }

    val hasSymbol: Boolean
        get() = newPassword.any {
            !it.isLetterOrDigit() && !it.isWhitespace()
        }

    val mismatch: Boolean
        get() = confirm.isNotEmpty() &&
                confirm != newPassword

    val valid: Boolean
        get() = current.isNotEmpty() &&
                hasLength && hasNumber && hasSymbol &&
                newPassword == confirm &&
                !isSaving
}

class ChangePasswordViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ChangePasswordUiState())

    val uiState = _uiState.asStateFlow()

    fun updateCurrent(value: String) {
        if (_uiState.value.isSaving) return

        _uiState.value = _uiState.value.copy(
            current = value,
            result = PasswordResult.NONE
        )
    }

    fun updateNewPassword(value: String) {
        if (_uiState.value.isSaving) return

        _uiState.value = _uiState.value.copy(
            newPassword = value,
            result = PasswordResult.NONE
        )
    }

    fun updateConfirm(value: String) {
        if (_uiState.value.isSaving) return

        _uiState.value = _uiState.value.copy(
            confirm = value,
            result = PasswordResult.NONE
        )
    }

    fun savePassword() {
        val state = _uiState.value

        if (!state.valid) return

        _uiState.value = state.copy(
            isSaving = true,
            result = PasswordResult.NONE
        )

        viewModelScope.launch {
            try {
                val success = repository.changePassword(
                    currentPassword = state.current,
                    newPassword = state.newPassword
                )

                if (success) {
                    _uiState.value = ChangePasswordUiState(
                        result = PasswordResult.SUCCESS
                    )
                } else {
                    _uiState.value = state.copy(
                        current = "",
                        isSaving = false,
                        result = PasswordResult.INVALID_CURRENT
                    )
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = state.copy(
                    isSaving = false,
                    result = PasswordResult.ERROR
                )
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                ChangePasswordViewModel(
                    bizConnectContainer().authRepository
                )
            }
        }
    }
}