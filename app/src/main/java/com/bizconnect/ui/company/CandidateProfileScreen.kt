// Screen 37 — Candidate Profile · Owner: Haiat Bahawi
package com.bizconnect.ui.company

import com.bizconnect.R
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.data.local.ApplicationEntity
import com.bizconnect.data.repository.CompanyApplicationItem
import com.bizconnect.domain.model.Candidate
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.MatchBadge
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SecondaryButton
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusInfo
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun CandidateProfileRoute(
    candidateId: Long,
    applicationId: Long? = null,
    onBack: () -> Unit
) {
    val companyViewModel: CompanyViewModel = viewModel()
    val uiState by companyViewModel.uiState.collectAsStateWithLifecycle()
    val statusSave by companyViewModel.applicationStatusSave.collectAsStateWithLifecycle()

    val candidateDataViewModel: CompanyDashboardViewModel =
        viewModel(factory = CompanyDashboardViewModel.Factory)
    val candidateFlow = remember(candidateDataViewModel, candidateId) {
        candidateDataViewModel.observeCandidates(listOf(candidateId))
    }
    val candidatesById by androidx.compose.runtime.key(candidateId) {
        candidateFlow.collectAsStateWithLifecycle<Map<Long, Candidate>?>(initialValue = null)
    }
    val candidate = candidatesById?.get(candidateId)

    if (candidate == null) {
        Column(Modifier.fillMaxSize()) {
            BizTopBar(
                title = stringResource(R.string.candidate_profile_applicant_profile),
                onBack = onBack
            )
            ScreenColumn {
                Text(
                    stringResource(
                        if (candidatesById == null) R.string.candidate_profile_loading
                        else R.string.candidate_profile_unavailable
                    )
                )
            }
        }
        return
    }
    val app = uiState.applications.firstOrNull { application ->
        application.candidateId == candidateId &&
                (applicationId == null || application.id == applicationId)
    }
    val requestId = applicationId ?: app?.id

    val loadedRequest by produceState<ApplicationEntity?>(
        initialValue = null,
        key1 = requestId,
        key2 = candidateId
    ) {
        value = null
        value = requestId?.let { id ->
            companyViewModel.loadApplication(id, candidateId)
        }
    }

    val request = loadedRequest?.takeIf {
        it.id == requestId && it.providerId == candidateId
    }

    val ratingState = remember(companyViewModel, request, app?.status) {
        request?.takeIf {
            app?.id == it.id && app?.status == "تم القبول"
        }?.let {
            companyViewModel.applicantRating(it)
        }
    }

    CandidateProfileScreen(
        rating = ratingState?.rating ?: 0,
        note = ratingState?.note.orEmpty(),
        onRate = { ratingState?.onRate(it) },
        onNoteChange = { ratingState?.onNoteChange(it) },
        candidateId = candidateId,
        candidate = candidate,
        app = app,
        requestId = requestId,
        request = request,
        statusSave = statusSave,
        onSaveStatus = companyViewModel::saveApplicationStatus,
        onConsumeStatusSave = companyViewModel::consumeApplicationStatusSave,
        onBack = onBack
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CandidateProfileScreen(
    rating: Int,
    note: String,
    onRate: (Int) -> Unit,
    onNoteChange: (String) -> Unit,
    candidateId: Long,
    candidate: Candidate,
    app: CompanyApplicationItem?,
    requestId: Long?,
    request: ApplicationEntity?,
    statusSave: ApplicationStatusSaveState,
    onSaveStatus: (Long, String, String) -> Unit,
    onConsumeStatusSave: (ApplicationStatusSaveState) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val status = app?.status

    val priceText = request?.let {
        val amount = NumberFormat.getNumberInstance(Locale.US).apply {
            maximumFractionDigits = 2
        }.format(it.priceOffer)
        stringResource(R.string.candidate_profile_sar, amount)
    } ?: "—"

    val durationText = request?.let {
        when (it.durationDays) {
            1 -> stringResource(R.string.candidate_profile_1_day)
            2 -> stringResource(R.string.candidate_profile_2_days)
            in 3..10 -> stringResource(R.string.candidate_profile_days, it.durationDays.toString())
            else -> stringResource(R.string.candidate_profile_days_2, it.durationDays.toString())
        }
    } ?: "—"

    var showRejectDialog by remember(candidateId, requestId) { mutableStateOf(false) }
    var feedbackText by remember(candidateId, requestId) { mutableStateOf<String?>(null) }
    var feedbackIsError by remember(candidateId, requestId) { mutableStateOf(false) }
    var feedbackVersion by remember(candidateId, requestId) { mutableIntStateOf(0) }
    val isSavingStatus = statusSave.isSaving

    LaunchedEffect(candidateId, requestId, feedbackVersion) {
        if (feedbackText != null && !feedbackIsError) {
            val shownVersion = feedbackVersion
            delay(3_000L)
            if (feedbackVersion == shownVersion) {
                feedbackText = null
            }
        }
    }

    LaunchedEffect(statusSave) {
        val saved = statusSave.saved ?: return@LaunchedEffect
        feedbackIsError = !saved
        feedbackText = if (saved) {
            statusSave.successMessage
        } else {
            context.getString(R.string.candidate_profile_couldn_save_application_status)
        }
        feedbackVersion++
        showRejectDialog = false
        onConsumeStatusSave(statusSave)
    }

    fun saveStatus(newStatus: String, successMessage: String) {
        val target = app ?: return
        if (isSavingStatus) return
        feedbackText = null
        feedbackVersion++
        onSaveStatus(target.id, newStatus, successMessage)
    }

    Column(Modifier.fillMaxSize()) {
        BizTopBar(
            title = stringResource(R.string.candidate_profile_applicant_profile),
            onBack = { if (!isSavingStatus) onBack() }
        )

        ScreenColumn(modifier = Modifier.weight(1f)) {
            BizCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFFEEF5D8)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Person,
                            contentDescription = null,
                            tint = Color(0xFF713F2C),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Text(
                        text = candidate.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.candidate_profile_years_experience, candidate.title, candidate.experienceYears.toString()),
                        color = BizMuted,
                        fontSize = 13.sp
                    )

                    request?.let { MatchBadge(it.matchScore) }

                    when (status) {
                        "تمت الدعوة لمقابلة" -> StatusBadge(stringResource(R.string.candidate_profile_invited_interview), StatusInfo)
                        "مرفوض" -> StatusBadge(stringResource(R.string.candidate_profile_rejected), StatusError)
                        else -> Unit
                    }
                }
            }

            if (request != null && app?.id == request.id && status == "تم القبول") {
                AcceptedApplicantRating(
                    rating = rating,
                    note = note,
                    onRate = onRate,
                    onNoteChange = onNoteChange
                )
            }

            feedbackText?.let { feedback ->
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
                        text = feedback,
                        color = feedbackColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Text(
                stringResource(R.string.candidate_profile_professional_summary),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = candidate.bio,
                color = BizMuted,
                lineHeight = 22.sp,
                fontSize = 13.sp
            )

            Text(
                stringResource(R.string.candidate_profile_application_summary),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BizCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.candidate_profile_price_offer), fontSize = 11.sp, color = BizMuted)
                        Spacer(Modifier.height(4.dp))
                        Text(priceText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }

                BizCard(modifier = Modifier.weight(1f)) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(stringResource(R.string.candidate_profile_delivery_time), fontSize = 11.sp, color = BizMuted)
                        Spacer(Modifier.height(4.dp))
                        Text(durationText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }

            Text(
                stringResource(R.string.candidate_profile_skills_experience),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                candidate.skills.ifEmpty { listOf("—") }.forEach { tag ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFFF2E8))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = tag,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(
                stringResource(R.string.candidate_profile_applicant_message),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            BizCard {
                Text(
                    text = request?.coverMessage?.takeIf { it.isNotBlank() } ?: "—",
                    color = BizMuted,
                    fontSize = 13.sp,
                    lineHeight = 20.sp
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PrimaryButton(
                text = if (status == "تمت الدعوة لمقابلة") {
                    stringResource(R.string.candidate_profile_invited_interview_2)
                } else {
                    stringResource(R.string.candidate_profile_invite_interview)
                },
                onClick = {
                    saveStatus(
                        newStatus = "تمت الدعوة لمقابلة",
                        successMessage = context.getString(R.string.candidate_profile_was_invited_interview, candidate.name)
                    )
                },
                enabled = app != null && !isSavingStatus && status != "تمت الدعوة لمقابلة",
                modifier = Modifier.weight(1f)
            )

            SecondaryButton(
                text = if (status == "مرفوض") stringResource(R.string.candidate_profile_rejected_2) else stringResource(R.string.candidate_profile_reject),
                onClick = {
                    if (app != null && !isSavingStatus && status != "مرفوض") {
                        showRejectDialog = true
                    }
                },
                modifier = Modifier.weight(1f)
            )
        }
    }

    if (showRejectDialog) {
        val rejectionDialogTitle = stringResource(R.string.candidate_profile_confirm_rejection)
        val rejectionDialogMessage = stringResource(R.string.candidate_profile_do_want_reject_application, candidate.name)
        val rejectionConfirmLabel = stringResource(R.string.candidate_profile_confirm_rejection_2)
        val rejectionCancelLabel = stringResource(R.string.candidate_profile_cancel)
        val rejectionSavingLabel = stringResource(R.string.candidate_profile_saving)

        AlertDialog(
            onDismissRequest = {
                if (!isSavingStatus) {
                    showRejectDialog = false
                }
            },
            title = { Text(rejectionDialogTitle, fontWeight = FontWeight.Bold) },
            text = { Text(rejectionDialogMessage) },
            confirmButton = {
                Button(
                    enabled = !isSavingStatus,
                    onClick = {
                        saveStatus(
                            newStatus = "مرفوض",
                            successMessage = context.getString(R.string.candidate_profile_application_was_rejected, candidate.name)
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
                    onClick = { showRejectDialog = false }
                ) {
                    Text(rejectionCancelLabel)
                }
            }
        )
    }
}

@Composable
private fun AcceptedApplicantRating(
    rating: Int,
    note: String,
    onRate: (Int) -> Unit,
    onNoteChange: (String) -> Unit
) {
    BizCard {
        Text(
            text = stringResource(R.string.candidate_profile_rating_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = if (rating == 0) {
                stringResource(R.string.candidate_profile_rating_prompt)
            } else {
                stringResource(R.string.candidate_profile_rating_saved, rating)
            },
            color = BizMuted,
            fontSize = 13.sp
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            for (stars in 1..5) {
                val label = stringResource(
                    R.string.candidate_profile_rating_option,
                    stars
                )

                androidx.compose.material3.IconButton(
                    onClick = { onRate(stars) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = label,
                        tint = if (stars <= rating) {
                            Color(0xFFFFC107)
                        } else {
                            BizMuted.copy(alpha = 0.4f)
                        }
                    )
                }
            }
        }

        if (rating > 0) {
            androidx.compose.material3.OutlinedTextField(
                value = note,
                onValueChange = onNoteChange,
                label = {
                    Text(
                        stringResource(
                            R.string.candidate_profile_rating_note
                        )
                    )
                },
                maxLines = 3,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
