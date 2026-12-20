// Screen 15 — Application Submitted · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.domain.model.ApplicationStatus
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.theme.BizMuted

/** Owns the state: reads the saved application through the ViewModel. */
@Composable
fun ApplicationSubmittedRoute(
    opportunityId: Long,
    onApplications: () -> Unit,
    onHome: () -> Unit,
    viewModel: ApplicationSubmittedViewModel = viewModel(
        key = "submitted_$opportunityId",
        factory = ApplicationSubmittedViewModel.factory(opportunityId)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ApplicationSubmittedScreen(state = state, onApplications = onApplications, onHome = onHome)
}

/** Stateless: draws what the state says. */
@Composable
fun ApplicationSubmittedScreen(state: ApplicationSubmittedUiState, onApplications: () -> Unit, onHome: () -> Unit) {
    val o = state.opportunity
    if (o == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            if (state.isLoading) CircularProgressIndicator()
        }
        return
    }
    val status = state.application?.status ?: ApplicationStatus.UNDER_REVIEW

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(Modifier.height(24.dp))
        SuccessMark()
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.application_submitted_application_was_sent_successfully),
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center
        )
        Text(
            stringResource(R.string.application_submitted_application_reached_notify_as, o.organization),
            color = BizMuted,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(4.dp))

        BizCard {
            Text(
                stringResource(R.string.application_submitted_application_no, state.reference ?: "—"),
                fontSize = 12.sp,
                color = BizMuted
            )
            Text(o.title, style = MaterialTheme.typography.titleSmall)
            HorizontalDivider(Modifier.padding(vertical = 4.dp), color = Color(0xFFF1F5F9))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.application_submitted_status), fontSize = 13.sp, color = BizMuted, modifier = Modifier.weight(1f))
                StatusBadge(stringResource(status.labelRes()), status.color())
            }
        }

        Spacer(Modifier.height(4.dp))
        PrimaryButton(stringResource(R.string.application_submitted_track_my_applications), onClick = onApplications)
        TextButton(onClick = onHome) {
            Text(
                stringResource(R.string.application_submitted_back_home),
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

/** Check mark in a soft lime circle inside a dashed ring, as in the prototype. */
@Composable
private fun SuccessMark() {
    val ringColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
    Box(
        Modifier
            .size(140.dp)
            .drawBehind {
                drawCircle(
                    color = ringColor,
                    style = Stroke(width = 1.5.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f)))
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Box(
            Modifier
                .size(110.dp)
                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Decorative: the title below says the application was sent.
            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(52.dp))
        }
    }
}
