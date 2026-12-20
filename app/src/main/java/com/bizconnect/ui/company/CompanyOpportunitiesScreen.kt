// Screen 34 — Company Opportunities · Owner: Haiat Bahawi
package com.bizconnect.ui.company

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import com.bizconnect.data.local.OpportunityEntity
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.PrimaryButton
import java.text.NumberFormat
import java.util.Locale
import com.bizconnect.R
import androidx.compose.ui.res.stringResource
import android.database.sqlite.SQLiteException
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.data.repository.CompanyOpportunityItem
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTextField
import com.bizconnect.ui.components.InitialAvatar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SelectChip
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusSuccess
import com.bizconnect.ui.theme.StatusWarning
import java.time.Instant
import java.time.ZoneId

@Composable
fun CompanyOpportunitiesRoute(
    onPostOpportunity: () -> Unit,
    onViewCandidates: (Long) -> Unit = {}
) {
    val companyViewModel: CompanyViewModel = viewModel()
    val uiState by companyViewModel.uiState.collectAsStateWithLifecycle()
    val opportunityAction by companyViewModel.opportunityAction.collectAsStateWithLifecycle()

    CompanyOpportunitiesScreen(
        uiState = uiState,
        opportunityAction = opportunityAction,
        onChangeOpportunity = companyViewModel::changeOpportunity,
        onConsumeOpportunityAction = companyViewModel::consumeOpportunityAction,
        loadOpportunityDetails = companyViewModel::loadCompanyOpportunityDetails,
        onPostOpportunity = onPostOpportunity,
        onViewCandidates = onViewCandidates
    )
}

@Composable
private fun CompanyOpportunitiesScreen(
    uiState: CompanyUiState,
    opportunityAction: OpportunityActionState,
    onChangeOpportunity: (Long, OpportunityAction) -> Unit,
    onConsumeOpportunityAction: (OpportunityActionState) -> Unit,
    loadOpportunityDetails: suspend (Long) -> OpportunityEntity?,
    onPostOpportunity: () -> Unit,
    onViewCandidates: (Long) -> Unit
) {
    val context = LocalContext.current

    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var opportunityToClose by remember { mutableStateOf<CompanyOpportunityItem?>(null) }
    val isClosing = opportunityAction.action != null
    var draftToDeleteId by rememberSaveable { mutableStateOf<Long?>(null) }
    var closeError by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(opportunityAction) {
        val result = opportunityAction
        val action = result.action ?: return@LaunchedEffect
        if (result.isSaving) return@LaunchedEffect

        val error = result.errorMessage
        if (error != null) {
            if (action == OpportunityAction.CLOSE) {
                closeError = context.getString(error)
            } else {
                Toast.makeText(
                    context,
                    context.getString(error),
                    if (action == OpportunityAction.PUBLISH_DRAFT) Toast.LENGTH_LONG
                    else Toast.LENGTH_SHORT
                ).show()
            }
        } else {
            when (action) {
                OpportunityAction.CLOSE -> opportunityToClose = null
                OpportunityAction.PUBLISH_DRAFT -> selectedTab = 1
                OpportunityAction.DELETE_DRAFT -> draftToDeleteId = null
                else -> Unit
            }
        }
        onConsumeOpportunityAction(result)
    }
    var editingDraftId by remember { mutableStateOf<Long?>(null) }

    var detailsId by rememberSaveable { mutableStateOf<Long?>(null) }
    var editingActiveId by rememberSaveable { mutableStateOf<Long?>(null) }

    val activeEditId = editingActiveId
    if (activeEditId != null) {
        BackHandler { editingActiveId = null }
        PostOpportunityRoute(
            activeOpportunityId = activeEditId,
            onBack = { editingActiveId = null },
            onPublish = { editingActiveId = null }
        )
        return
    }

    val draftId = editingDraftId
    if (draftId != null) {
        BackHandler { editingDraftId = null }

        PostOpportunityRoute(
            onBack = { editingDraftId = null },
            onPublish = { editingDraftId = null },
            draftId = draftId
        )
        return
    }

    val selectedId = detailsId
    if (selectedId != null) {
        BackHandler { detailsId = null }
        CompanyOpportunityDetails(
            opportunityId = selectedId,
            loadOpportunityDetails = loadOpportunityDetails,
            onBack = { detailsId = null },
            onEdit = { isDraft ->
                if (isDraft) {
                    editingDraftId = selectedId
                } else {
                    editingActiveId = selectedId
                }
            }
        )
        return
    }


    val allOpps = uiState.opportunities
    val filteredList = when (selectedTab) {
        1 -> allOpps.filter { it.status == "نشطة" }
        2 -> allOpps.filter { it.status == "مسودة" }
        3 -> allOpps.filter { it.status == "مغلقة" }
        4 -> allOpps.filter { it.status == "موقوفة مؤقتًا" }
        else -> allOpps
    }

    val query = searchQuery.trim()
    val visibleOpportunities = filteredList.filter { opportunity ->
        opportunity.title.contains(query, ignoreCase = true)
    }

    opportunityToClose?.let { opportunity ->
        AlertDialog(
            onDismissRequest = {
                if (!isClosing) opportunityToClose = null
            },
            title = { Text(stringResource(R.string.company_opportunities_close_opportunity)) },
            text = {
                Text(
                    text = closeError
                        ?: stringResource(R.string.company_opportunities_close_opportunity_applications_will, opportunity.title),
                    color = if (closeError == null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.error
                    }
                )
            },
            confirmButton = {
                TextButton(
                    enabled = !isClosing,
                    onClick = {
                        closeError = null
                        onChangeOpportunity(opportunity.id, OpportunityAction.CLOSE)
                    }
                ) {
                    Text(if (isClosing) stringResource(R.string.company_opportunities_closing) else stringResource(R.string.company_opportunities_confirm_closing))
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isClosing,
                    onClick = { opportunityToClose = null }
                ) {
                    Text(stringResource(R.string.company_opportunities_cancel))
                }
            }
        )
    }

    ScreenColumn {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                Text(
                    text = stringResource(R.string.company_opportunities_my_posted_opportunities),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.company_opportunities_manage_opportunities_track_their),
                    fontSize = 12.sp,
                    color = BizMuted
                )
            }

            Spacer(Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = onPostOpportunity) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.company_opportunities_post_new_opportunity),
                        tint = Color.White
                    )
                }
            }
        }

        BizTextField(
            label = stringResource(R.string.company_opportunities_search_opportunities),
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = stringResource(R.string.company_opportunities_search_by_opportunity_title)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectChip(stringResource(R.string.company_opportunities_all), selectedTab == 0) { selectedTab = 0 }
            SelectChip(stringResource(R.string.company_opportunities_active_opportunities), selectedTab == 1) { selectedTab = 1 }
            SelectChip(stringResource(R.string.company_opportunities_draft), selectedTab == 2) { selectedTab = 2 }
            SelectChip(stringResource(R.string.company_opportunities_closed), selectedTab == 3) { selectedTab = 3 }
            SelectChip(stringResource(R.string.company_opportunities_paused), selectedTab == 4) {
                selectedTab = 4
            }
        }

        if (query.isNotEmpty() && visibleOpportunities.isEmpty()) {
            Text(
                text = stringResource(R.string.company_opportunities_no_opportunities_match_search),
                color = BizMuted
            )
        }

        visibleOpportunities.forEach { opportunity ->
            key(opportunity.id) {
                val statusColor = when (opportunity.status) {
                    "موقوفة مؤقتًا" -> StatusWarning
                    "نشطة" -> StatusSuccess
                    "مسودة" -> Color(0xFF64748B)
                    else -> BizMuted
                }
                val applicantCount = uiState.applications.count {
                    it.opportunityId == opportunity.id
                }

                BizCard(onClick = { detailsId = opportunity.id }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val statusLabel = when (opportunity.status) {
                            "موقوفة مؤقتًا" -> stringResource(R.string.company_opportunities_paused)
                            "نشطة" -> stringResource(R.string.company_dashboard_active)
                            "مسودة" -> stringResource(R.string.company_opportunities_draft)
                            "مغلقة" -> stringResource(R.string.company_opportunities_closed)
                            else -> opportunity.status
                        }
                        InitialAvatar(
                            opportunity.organization,
                            size = 46.dp,
                            background = Color(0xFFF4EAD4)
                        )

                        Spacer(Modifier.width(10.dp))

                        Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.Start) {
                            Text(
                                text = opportunity.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = companyOpportunityCreatedText(opportunity.createdAt),
                                fontSize = 12.sp,
                                color = BizMuted
                            )
                        }

                        Spacer(Modifier.width(8.dp))
                        StatusBadge(statusLabel, statusColor)
                    }

                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFFF2E8))
                                .clickable { onViewCandidates(opportunity.id) }
                                .padding(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.company_opportunities_view_applicants),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(Modifier.weight(1f))

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Outlined.Groups,
                                contentDescription = null,
                                tint = BizMuted,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.company_opportunities_applicants, applicantCount),
                                fontSize = 12.sp,
                                color = BizMuted
                            )
                        }
                    }

                    val isPaused = opportunity.status == "موقوفة مؤقتًا"
                    if (opportunity.status == "نشطة" || isPaused) {
                        val actionLabel = stringResource(
                            if (isPaused) R.string.company_opportunities_resume
                            else R.string.company_opportunities_pause_temporarily
                        )
                        TextButton(
                            enabled = !isClosing,
                            onClick = {
                                onChangeOpportunity(
                                    opportunity.id,
                                    if (isPaused) OpportunityAction.RESUME else OpportunityAction.PAUSE
                                )
                            }
                        ) {
                            Text(actionLabel)
                        }
                    }

                    if (opportunity.status == "نشطة") {
                        TextButton(
                            enabled = !isClosing,
                            onClick = {
                                closeError = null
                                opportunityToClose = opportunity
                            }
                        ) {
                            Text(stringResource(R.string.company_opportunities_close_opportunity), color = MaterialTheme.colorScheme.error)
                        }
                    } else if (opportunity.status == "مسودة") {

                        TextButton(
                            enabled = !isClosing,
                            onClick = { editingDraftId = opportunity.id }
                        ) {
                            Text(stringResource(R.string.company_opportunities_edit_draft))
                        }

                        TextButton(
                            enabled = !isClosing,
                            onClick = publishDraft@{
                                if (opportunity.title.isBlank() || opportunity.description.isBlank()) {
                                    Toast.makeText(
                                        context,
                                        context.getString(R.string.company_opportunities_enter_opportunity_title_description),
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@publishDraft
                                }

                                onChangeOpportunity(
                                    opportunity.id,
                                    OpportunityAction.PUBLISH_DRAFT
                                )
                            }
                        ) {
                            Text(stringResource(R.string.company_opportunities_publish_draft))
                        }

                        TextButton(
                            enabled = !isClosing,
                            onClick = { draftToDeleteId = opportunity.id }
                        ) {
                            Text(stringResource(R.string.company_opportunities_delete_draft), color = MaterialTheme.colorScheme.error)
                        }

                        if (draftToDeleteId == opportunity.id) {
                            val deleteDraftTitle = stringResource(R.string.company_opportunities_delete_draft)
                            val deleteDraftMessage = stringResource(R.string.company_opportunities_delete_draft_can_undone, opportunity.title)
                            val confirmDeletionLabel = stringResource(R.string.company_opportunities_confirm_deletion)
                            val cancelDeletionLabel = stringResource(R.string.company_opportunities_cancel)

                            AlertDialog(
                                onDismissRequest = {
                                    if (!isClosing) draftToDeleteId = null
                                },
                                title = { Text(deleteDraftTitle) },
                                text = {
                                    Text(deleteDraftMessage)
                                },
                                confirmButton = {
                                    TextButton(
                                        enabled = !isClosing,
                                        onClick = {
                                            onChangeOpportunity(
                                                opportunity.id,
                                                OpportunityAction.DELETE_DRAFT
                                            )
                                        }
                                    ) {
                                        Text(
                                            confirmDeletionLabel,
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                dismissButton = {
                                    TextButton(
                                        enabled = !isClosing,
                                        onClick = { draftToDeleteId = null }
                                    ) {
                                        Text(cancelDeletionLabel)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CompanyOpportunityDetails(
    opportunityId: Long,
    loadOpportunityDetails: suspend (Long) -> OpportunityEntity?,
    onBack: () -> Unit,
    onEdit: (Boolean) -> Unit
) {
    var opportunity by remember(opportunityId) { mutableStateOf<OpportunityEntity?>(null) }
    var isLoading by remember(opportunityId) { mutableStateOf(true) }

    LaunchedEffect(opportunityId) {
        try {
            opportunity = loadOpportunityDetails(opportunityId)
        } catch (_: SQLiteException) {
            opportunity = null
        } finally {
            isLoading = false
        }
    }

    Column {
        BizTopBar(
            title = stringResource(R.string.company_opportunities_details),
            onBack = onBack
        )
        ScreenColumn {
            val item = opportunity
            if (item == null) {
                Text(
                    stringResource(
                        if (isLoading) R.string.post_opportunity_loading_active
                        else R.string.company_opportunities_couldn_save_change_please
                    )
                )
            } else {
                val formatter = NumberFormat.getNumberInstance(Locale.getDefault())
                val budget = stringResource(
                    R.string.post_opportunity_sar,
                    formatter.format(item.budgetMin),
                    formatter.format(item.budgetMax)
                )
                val deadline = item.deadline.takeIf { it != 0L }?.let {
                    Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDate().toString()
                }
                val workMode = stringResource(
                    when (item.workMode) {
                        "ONSITE" -> R.string.post_opportunity_site
                        "HYBRID" -> R.string.post_opportunity_hybrid
                        else -> R.string.post_opportunity_remote
                    }
                )

                Text(item.title, style = MaterialTheme.typography.headlineSmall)
                BizCard {
                    OpportunityDetail(R.string.post_opportunity_opportunity_description, item.description)
                    OpportunityDetail(R.string.post_opportunity_requirements, item.requirements)
                    OpportunityDetail(R.string.post_opportunity_budget_range, budget)
                    OpportunityDetail(R.string.post_opportunity_work_mode, workMode)
                    OpportunityDetail(R.string.post_opportunity_application_deadline, deadline)
                }
                if (item.status == "ACTIVE" || item.status == "DRAFT") {
                    val isDraft = item.status == "DRAFT"
                    PrimaryButton(
                        text = stringResource(
                            if (isDraft) R.string.company_opportunities_edit_draft
                            else R.string.post_opportunity_edit_active
                        ),
                        onClick = { onEdit(isDraft) }
                    )
                }
            }
        }
    }
}

@Composable
private fun OpportunityDetail(label: Int, value: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(stringResource(label), style = MaterialTheme.typography.titleSmall)
        Text(value?.takeIf { it.isNotBlank() } ?: "—", color = BizMuted)
    }
}
