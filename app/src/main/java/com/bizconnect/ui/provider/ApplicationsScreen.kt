// Screen 16 — My Applications · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.domain.model.ApplicationStatus
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.InitialAvatar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SelectChip
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusInfo
import com.bizconnect.ui.theme.StatusSuccess
import com.bizconnect.ui.theme.StatusWarning

fun ApplicationStatus.color() = when (this) {
    ApplicationStatus.UNDER_REVIEW -> StatusWarning
    ApplicationStatus.INTERVIEW -> StatusInfo
    ApplicationStatus.ACCEPTED -> StatusSuccess
    ApplicationStatus.REJECTED -> StatusError
}

/** Translated name of a status (the shared strings_common.xml has one for each). */
@StringRes
internal fun ApplicationStatus.labelRes(): Int = when (this) {
    ApplicationStatus.UNDER_REVIEW -> R.string.status_under_review
    ApplicationStatus.INTERVIEW -> R.string.status_interview
    ApplicationStatus.ACCEPTED -> R.string.status_accepted
    ApplicationStatus.REJECTED -> R.string.status_rejected
}

@StringRes
private fun ApplicationsFilter.labelRes(): Int = when (this) {
    ApplicationsFilter.ALL -> R.string.applications_all
    ApplicationsFilter.UNDER_REVIEW -> R.string.applications_under_review
    ApplicationsFilter.COMPLETED -> R.string.applications_completed
}

/** Owns the state: the list and the selected chip come from the ViewModel. */
@Composable
fun ApplicationsRoute(
    onOpenOpportunity: (Long) -> Unit,
    viewModel: ApplicationsViewModel = viewModel(factory = ApplicationsViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ApplicationsScreen(state = state, onEvent = viewModel::onEvent, onOpenOpportunity = onOpenOpportunity)
}

/** Stateless: draws what the state says. */
@Composable
fun ApplicationsScreen(state: ApplicationsUiState, onEvent: (ApplicationsEvent) -> Unit, onOpenOpportunity: (Long) -> Unit) {
    ScreenColumn {
        Text(stringResource(R.string.applications_my_applications), style = MaterialTheme.typography.headlineSmall)
        Text(stringResource(R.string.applications_track_status_opportunities_applied), color = BizMuted)

        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ApplicationsFilter.entries.forEach { f ->
                SelectChip("${stringResource(f.labelRes())} ${state.count(f)}", state.filter == f) {
                    onEvent(ApplicationsEvent.FilterSelected(f))
                }
            }
        }

        val visible = state.visible
        when {
            state.isLoading -> Unit
            state.applications.isEmpty() -> EmptyState(
                Icons.Outlined.WorkOutline,
                stringResource(R.string.applications_no_applications_yet),
                stringResource(R.string.applications_apply_opportunity_that_fits)
            )
            visible.isEmpty() -> EmptyState(
                Icons.Outlined.WorkOutline,
                stringResource(R.string.applications_no_applications_status),
                stringResource(R.string.applications_try_choosing_another_status)
            )
            else -> visible.forEach { a ->
                BizCard(onClick = { onOpenOpportunity(a.opportunity.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialAvatar(a.opportunity.organization, size = 48.dp, background = Color(0xFFF2E9DC))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.opportunity.organization, fontSize = 12.sp, color = BizMuted)
                            Text(a.opportunity.title, style = MaterialTheme.typography.titleSmall)
                        }
                        // Decorative: the whole card is the button and its text names the opportunity.
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = BizBorder)
                    }
                    HorizontalDivider(color = Color(0xFFF1F5F9))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusBadge(stringResource(a.status.labelRes()), a.status.color())
                        Spacer(Modifier.weight(1f))
                        Text(stringResource(R.string.applications_last_update, a.updated), fontSize = 12.sp, color = BizMuted)
                    }
                }
            }
        }
    }
}

/** Empty list message with an icon (also used by Saved Opportunities). */
@Composable
internal fun EmptyState(icon: ImageVector, title: String, message: String) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .size(84.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
            contentAlignment = Alignment.Center
        ) { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(36.dp)) }
        Text(title, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Center)
        Text(message, fontSize = 13.sp, color = BizMuted, textAlign = TextAlign.Center)
    }
}
