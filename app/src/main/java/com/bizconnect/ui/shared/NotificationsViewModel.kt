// Screen 18 — Notifications (ViewModel) · Owner: Almaha Alwadie
package com.bizconnect.ui.shared

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.AppNotification
import com.bizconnect.domain.repository.NotificationRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class NotificationsUiState(
    val isLoading: Boolean = true,
    val notifications: List<AppNotification> = emptyList()
) {
    val hasUnread: Boolean get() = notifications.any { !it.isRead }
}

sealed interface NotificationsEvent {
    data class Opened(val id: Long) : NotificationsEvent
    data object MarkAllRead : NotificationsEvent
}

/** Reads the logged-in user's notifications from Room; tapping one marks it as read. */
class NotificationsViewModel(private val repository: NotificationRepository) : ViewModel() {

    val uiState: StateFlow<NotificationsUiState> = repository.observeNotifications()
        .map { NotificationsUiState(isLoading = false, notifications = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NotificationsUiState())

    fun onEvent(event: NotificationsEvent) {
        viewModelScope.launch {
            // A failed write only leaves the dot visible; it must never close the app.
            try {
                when (event) {
                    is NotificationsEvent.Opened -> repository.markRead(event.id)
                    NotificationsEvent.MarkAllRead -> repository.markAllRead()
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // ignored on purpose
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { NotificationsViewModel(bizConnectContainer().notificationRepository) }
        }
    }
}
