// Screen 31 — Seeker Profile ViewModel · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.UserProfile
import com.bizconnect.domain.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SeekerProfileViewModel(
    private val repository: AuthRepository
) : ViewModel() {

    val uiState: StateFlow<UserProfile?> =
        repository.observeCurrentUser()
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                null
            )

    fun updateProfile(
        name: String,
        city: String
    ) {
        val user = uiState.value ?: return

        viewModelScope.launch {
            repository.updateProfile(
                fullName = name.trim(),
                city = city.trim(),
                phone = user.phone
            )
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                SeekerProfileViewModel(
                    bizConnectContainer().authRepository
                )
            }
        }
    }
}