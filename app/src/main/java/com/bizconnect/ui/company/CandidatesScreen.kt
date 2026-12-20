// Screen 36 — Candidates · Owner: Haiat Bahawi
package com.bizconnect.ui.company

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.data.repository.CompanyApplicationItem
import com.bizconnect.domain.model.Candidate
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusInfo
import kotlinx.coroutines.delay

@Composable
fun CandidatesRoute(
    opportunityId: Long? = null,
    onBack: (() -> Unit)? = null,
    onCandidate: (candidateId: Long, applicationId: Long?) -> Unit
) {
    val companyViewModel: CompanyViewModel = viewModel()
    val uiState by companyViewModel.uiState.collectAsStateWithLifecycle()
    val candidateDataViewModel: CompanyDashboardViewModel =
        viewModel(factory = CompanyDashboardViewModel.Factory)
    val statusSave by companyViewModel.applicationStatusSave.collectAsStateWithLifecycle()

    val opportunityTitles = uiState.opportunities.associate { opportunity ->
        opportunity.id to opportunity.title
    }
    val relevantApps = uiState.applications.filter { app ->
        app.opportunityId in opportunityTitles &&
            (opportunityId == null || app.opportunityId == opportunityId)
    }

    val candidateIds = relevantApps.map { it.candidateId }.distinct()
    val candidateFlow = remember(candidateDataViewModel, candidateIds) {
        candidateDataViewModel.observeCandidates(candidateIds)
    }
    val candidatesById by candidateFlow.collectAsStateWithLifecycle(initialValue = emptyMap())

    CandidatesScreen(
        opportunityId = opportunityId,
        opportunityTitles = opportunityTitles,
        relevantApps = relevantApps,
        candidatesById = candidatesById,
        statusSave = statusSave,
        onSaveStatus = companyViewModel::saveApplicationStatus,
        onConsumeStatusSave = companyViewModel::consumeApplicationStatusSave,
        onBack = onBack,
        onCandidate = onCandidate
    )
}

@Composable
private fun CandidatesScreen(
    opportunityId: Long?,
    opportunityTitles: Map<Long, String>,
    relevantApps: List<CompanyApplicationItem>,
    candidatesById: Map<Long, Candidate>,
    statusSave: ApplicationStatusSaveState,
    onSaveStatus: (Long, String, String) -> Unit,
    onConsumeStatusSave: (ApplicationStatusSaveState) -> Unit,
    onBack: (() -> Unit)?,
    onCandidate: (candidateId: Long, applicationId: Long?) -> Unit
) {
    val context = LocalContext.current

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var applicationToReject by remember { mutableStateOf<CompanyApplicationItem?>(null) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var feedbackIsError by remember { mutableStateOf(false) }
    var feedbackVersion by remember { mutableIntStateOf(0) }
    val isSavingStatus = statusSave.isSaving

    LaunchedEffect(feedbackVersion) {
        if (feedbackMessage != null && !feedbackIsError) {
            val shownVersion = feedbackVersion
            delay(3_000L)
            if (feedbackVersion == shownVersion) {
                feedbackMessage = null
            }
        }
    }

    LaunchedEffect(statusSave) {
        val saved = statusSave.saved ?: return@LaunchedEffect
        feedbackIsError = !saved
        feedbackMessage = if (saved) {
            statusSave.successMessage
        } else {
            context.getString(R.string.candidates_couldn_save_application_status)
        }
        feedbackVersion++
        applicationToReject = null
        onConsumeStatusSave(statusSave)
    }

    fun saveStatus(applicationId: Long, status: String, successMessage: String) {
        if (isSavingStatus) return
        feedbackMessage = null
        feedbackVersion++
        onSaveStatus(applicationId, status, successMessage)
    }

    val selectedTitle = opportunityId?.let { opportunityTitles[it] }
    val subtitle = selectedTitle?.let { stringResource(R.string.candidates_applicants, it) }
        ?: if (opportunityId == null) stringResource(R.string.candidates_all_applicants_opportunities) else stringResource(R.string.candidates_applicants_opportunity)

    val displayList = relevantApps.mapNotNull { app ->
        candidatesById[app.candidateId]?.let { candidate ->
            app to candidate
        }
    }.filter { (_, candidate) ->
        searchQuery.isEmpty() ||
                candidate.name.contains(searchQuery) ||
                candidate.title.contains(searchQuery)
    }

    Column {
        if (onBack != null) {
            BizTopBar(title = stringResource(R.string.candidates_applicants_2), onBack = onBack)
        }

        ScreenColumn {
            if (onBack == null) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        stringResource(R.string.candidates_applicants_2),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(subtitle, fontSize = 13.sp, color = BizMuted)
                }
            } else {
                Text(subtitle, fontSize = 13.sp, color = BizMuted)
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(stringResource(R.string.candidates_search_applicants), color = BizMuted, fontSize = 13.sp)
                },
                trailingIcon = {
                    Icon(Icons.Outlined.Search, contentDescription = stringResource(R.string.candidates_search), tint = BizMuted)
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = BizBorder
                ),
                modifier = Modifier.fillMaxWidth()
            )

            feedbackMessage?.let { message ->
                val feedbackColor = if (feedbackIsError) StatusError else StatusInfo
                val backgroundColor = if (feedbackIsError) {
                    Color(0xFFFFF0F0)
                } else {
                    Color(0xFFEFF6FF)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(backgroundColor)
                        .border(1.dp, feedbackColor.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = message,
                        color = feedbackColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (displayList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = when {
                            searchQuery.isNotBlank() -> stringResource(R.string.candidates_no_results_match_search)
                            opportunityId != null ->
                                stringResource(R.string.candidates_no_applicants_opportunity_yet)
                            else -> stringResource(R.string.candidates_no_applicants_yet)
                        },
                        color = BizMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            } else {
                displayList.forEach { (app, candidate) ->
                    CandidateRow(
                        c = candidate,
                        onClick = { onCandidate(candidate.id, app.id) },
                        showActions = true,
                        status = app.status,
                        opportunityTitle = opportunityTitles[app.opportunityId],
                        onReview = { onCandidate(candidate.id, app.id) },
                        onInvite = {
                            saveStatus(
                                applicationId = app.id,
                                status = "تمت الدعوة لمقابلة",
                                successMessage = context.getString(R.string.candidates_was_invited_interview, candidate.name)
                            )
                        },
                        onReject = {
                            if (!isSavingStatus) {
                                applicationToReject = app
                            }
                        }
                    )
                }
            }
        }
    }

    applicationToReject?.let { app ->
        val candidateName = candidatesById[app.candidateId]?.name
            ?: stringResource(R.string.candidates_applicant)

        val rejectionDialogTitle = stringResource(R.string.candidates_confirm_rejection)
        val rejectionDialogMessage = stringResource(R.string.candidates_do_want_reject_application, candidateName)
        val rejectionConfirmLabel = stringResource(R.string.candidates_confirm_rejection_2)
        val rejectionCancelLabel = stringResource(R.string.candidates_cancel)
        val rejectionSavingLabel = stringResource(R.string.candidates_saving)

        AlertDialog(
            onDismissRequest = {
                if (!isSavingStatus) {
                    applicationToReject = null
                }
            },
            title = { Text(rejectionDialogTitle, fontWeight = FontWeight.Bold) },
            text = { Text(rejectionDialogMessage) },
            confirmButton = {
                Button(
                    enabled = !isSavingStatus,
                    onClick = {
                        saveStatus(
                            applicationId = app.id,
                            status = "مرفوض",
                            successMessage = context.getString(R.string.candidates_application_was_rejected, candidateName)
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = StatusError)
                ) {
                    Text(
                        text = if (isSavingStatus) rejectionSavingLabel else rejectionConfirmLabel,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    enabled = !isSavingStatus,
                    onClick = { applicationToReject = null }
                ) {
                    Text(rejectionCancelLabel)
                }
            }
        )
    }
}