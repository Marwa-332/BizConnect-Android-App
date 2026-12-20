// Screen 18 — Notifications · Owner: Almaha Alwadie
package com.bizconnect.ui.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.NotificationsNone
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.domain.model.AppNotification
import com.bizconnect.domain.model.NotificationType
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.provider.EmptyState
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusInfo
import com.bizconnect.ui.theme.StatusSuccess
import com.bizconnect.ui.theme.StatusWarning

/** Owns the state: the list comes from Room through the ViewModel. */
@Composable
fun NotificationsRoute(
    onBack: () -> Unit,
    viewModel: NotificationsViewModel = viewModel(factory = NotificationsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    NotificationsScreen(state = state, onEvent = viewModel::onEvent, onBack = onBack)
}

/** Stateless: draws what the state says, sends taps up as events. */
@Composable
fun NotificationsScreen(state: NotificationsUiState, onEvent: (NotificationsEvent) -> Unit, onBack: () -> Unit) {
    Column {
        BizTopBar(
            title = stringResource(R.string.notifications_notifications),
            onBack = onBack,
            action = {
                TextButton(onClick = { onEvent(NotificationsEvent.MarkAllRead) }, enabled = state.hasUnread) {
                    Text(
                        stringResource(R.string.notifications_mark_all_as_read),
                        color = if (state.hasUnread) MaterialTheme.colorScheme.primary else BizMuted
                    )
                }
            }
        )
        ScreenColumn(spacing = 10.dp) {
            if (!state.isLoading && state.notifications.isEmpty()) {
                EmptyState(
                    Icons.Outlined.NotificationsNone,
                    stringResource(R.string.notifications_no_notifications),
                    stringResource(R.string.notifications_updates_about_applications_new)
                )
            }
            state.notifications.forEach { n ->
                NotificationCard(n, onClick = { onEvent(NotificationsEvent.Opened(n.id)) })
            }
        }
    }
}

@Composable
private fun NotificationCard(n: AppNotification, onClick: () -> Unit) {
    val (icon, tint, background) = n.type.style()
    BizCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.Top) {
            Box(
                Modifier
                    .size(48.dp)
                    .background(background, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                // Decorative: the title next to it says what the notification is about.
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    n.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (n.isRead) FontWeight.Medium else FontWeight.Bold
                )
                Text(n.body, fontSize = 13.sp, color = BizMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(n.timeAgo, fontSize = 11.sp, color = BizMuted, modifier = Modifier.padding(top = 4.dp))
            }
            if (!n.isRead) {
                Box(
                    Modifier
                        .padding(top = 6.dp)
                        .size(8.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                )
            }
        }
    }
}

private data class NotificationStyle(val icon: ImageVector, val tint: Color, val background: Color)

/** Icon and colour per type, as in the prototype (accepted = green check, new match = briefcase, interview = chat). */
@Composable
private fun NotificationType.style(): NotificationStyle = when (this) {
    NotificationType.APPLICATION -> NotificationStyle(Icons.Filled.Check, StatusSuccess, StatusSuccess.copy(alpha = 0.12f))
    NotificationType.MATCH -> NotificationStyle(Icons.Outlined.WorkOutline, MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f))
    NotificationType.INTERVIEW -> NotificationStyle(Icons.Outlined.ChatBubbleOutline, StatusInfo, StatusInfo.copy(alpha = 0.12f))
    NotificationType.ORDER -> NotificationStyle(Icons.Outlined.ShoppingBag, StatusWarning, StatusWarning.copy(alpha = 0.12f))
    NotificationType.SYSTEM -> NotificationStyle(Icons.Outlined.Notifications, BizMuted, BizMuted.copy(alpha = 0.12f))
}
