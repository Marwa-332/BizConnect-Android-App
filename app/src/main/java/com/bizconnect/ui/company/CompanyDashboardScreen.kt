// Screen 33 — Company Dashboard · Owner: Haiat Bahawi
package com.bizconnect.ui.company

import com.bizconnect.R
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.domain.model.Candidate
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.InitialAvatar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SectionTitle
import com.bizconnect.ui.components.StatBox
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusSuccess

@Composable
fun CompanyDashboardRoute(
    onPostOpportunity: () -> Unit,
    onAllCandidates: () -> Unit,
    onCandidate: (candidateId: Long, applicationId: Long?) -> Unit,
    onNotifications: () -> Unit,
    onManageOpportunities: () -> Unit = {},
    onViewOpportunityCandidates: (Long) -> Unit = {}
) {
    val companyViewModel: CompanyViewModel = viewModel()
    val uiState by companyViewModel.uiState.collectAsStateWithLifecycle()
    val dashboardViewModel: CompanyDashboardViewModel =
        viewModel(factory = CompanyDashboardViewModel.Factory)
    val unreadCount by dashboardViewModel.unreadCount.collectAsStateWithLifecycle()

    val opportunityIds = uiState.opportunities.map { it.id }.toSet()
    val candidateIds = uiState.applications
        .filter { it.opportunityId in opportunityIds }
        .map { it.candidateId }
        .distinct()
    val candidateFlow = remember(dashboardViewModel, candidateIds) {
        dashboardViewModel.observeCandidates(candidateIds)
    }
    val candidatesById by candidateFlow.collectAsStateWithLifecycle(initialValue = emptyMap())

    CompanyDashboardScreen(
        uiState = uiState,
        unreadCount = unreadCount,
        candidatesById = candidatesById,
        onPostOpportunity = onPostOpportunity,
        onAllCandidates = onAllCandidates,
        onCandidate = onCandidate,
        onNotifications = onNotifications,
        onManageOpportunities = onManageOpportunities,
        onViewOpportunityCandidates = onViewOpportunityCandidates
    )
}

@Composable
private fun CompanyDashboardScreen(
    uiState: CompanyUiState,
    unreadCount: Int,
    candidatesById: Map<Long, Candidate>,
    onPostOpportunity: () -> Unit,
    onAllCandidates: () -> Unit,
    onCandidate: (candidateId: Long, applicationId: Long?) -> Unit,
    onNotifications: () -> Unit,
    onManageOpportunities: () -> Unit,
    onViewOpportunityCandidates: (Long) -> Unit
) {
    val profile = uiState.profile
    val activeOpps = uiState.opportunities.filter { it.status == "نشطة" }
    val companyOpportunityIds = uiState.opportunities.map { it.id }.toSet()
    val companyApplications = uiState.applications.filter {
        it.opportunityId in companyOpportunityIds
    }
    val interviewInviteCount = companyApplications.count {
        it.status == "تمت الدعوة لمقابلة"
    }

    ScreenColumn {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(Color.White.copy(alpha = 0.15f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(onClick = onNotifications) {
                        Icon(
                            Icons.Outlined.Notifications,
                            contentDescription = stringResource(R.string.company_dashboard_notifications),
                            tint = Color.White
                        )
                    }
                    if (unreadCount > 0) {
                        Badge(modifier = Modifier.align(Alignment.TopEnd)) {
                            Text(if (unreadCount > 99) "99+" else unreadCount.toString())
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.company_dashboard_company_dashboard),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Text(
                        stringResource(R.string.company_dashboard_hello, profile.name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }

                Spacer(Modifier.width(12.dp))
                InitialAvatar(profile.name, size = 48.dp, background = Color(0xFFF4EAD4))
            }

            Text(
                stringResource(R.string.company_dashboard_manage_opportunities_applicants_one),
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 13.sp
            )
        }

        BizCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                StatBox(activeOpps.size.toString(), stringResource(R.string.company_dashboard_active_opportunities), Modifier.weight(1f))
                StatBox(
                    companyApplications.size.toString(),
                    stringResource(R.string.company_dashboard_total_applications),
                    Modifier.weight(1f)
                )
                StatBox(
                    interviewInviteCount.toString(),
                    stringResource(R.string.company_dashboard_interview_invitations),
                    Modifier.weight(1f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                stringResource(R.string.company_dashboard_find_right_talent_next),
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = onPostOpportunity,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(stringResource(R.string.company_dashboard_post_new_opportunity), fontWeight = FontWeight.Bold)
            }
        }

        SectionTitle(stringResource(R.string.company_dashboard_applications), stringResource(R.string.company_dashboard_view_all), onAllCandidates)

        companyApplications
            .mapNotNull { application ->
                candidatesById[application.candidateId]
                    ?.let { candidate -> application to candidate }
            }
            .take(3)
            .forEach { (application, candidate) ->
                CandidateRow(
                    c = candidate,
                    onClick = { onCandidate(candidate.id, application.id) },
                    status = application.status
                )
            }

        SectionTitle(stringResource(R.string.company_dashboard_active_opportunities), stringResource(R.string.company_dashboard_manage_opportunities), onManageOpportunities)

        activeOpps.forEach { opportunity ->
            val applicantCount = companyApplications.count {
                it.opportunityId == opportunity.id
            }

            BizCard(onClick = onManageOpportunities) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusBadge(stringResource(R.string.company_dashboard_active), StatusSuccess)
                    Spacer(Modifier.weight(1f))

                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            opportunity.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            companyOpportunityCreatedText(opportunity.createdAt),
                            fontSize = 12.sp,
                            color = BizMuted
                        )
                    }

                    Spacer(Modifier.width(10.dp))
                    InitialAvatar(
                        opportunity.organization,
                        size = 42.dp,
                        background = Color(0xFFF4EAD4)
                    )
                }

                Spacer(Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFFF2E8))
                            .clickable { onViewOpportunityCandidates(opportunity.id) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            stringResource(R.string.company_dashboard_view_applicants),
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
                        Text(stringResource(R.string.company_dashboard_applicants, applicantCount), fontSize = 12.sp, color = BizMuted)
                    }
                }
            }
        }
    }
}