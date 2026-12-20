// Screen 38 — Company Profile · Owner: Haiat Bahawi
package com.bizconnect.ui.company

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.BusinessCenter
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTextField
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.InitialAvatar
import com.bizconnect.ui.components.MenuRow
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SecondaryButton
import com.bizconnect.ui.components.StatBox
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusSuccess

data class DemoTeamMember(
    val name: String,
    val roleTitle: String,
    val status: String
)

@Composable
fun CompanyProfileRoute(
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    val companyViewModel: CompanyViewModel = viewModel()
    val uiState by companyViewModel.uiState.collectAsStateWithLifecycle()

    CompanyProfileScreen(
        uiState = uiState,
        onUpdateProfile = companyViewModel::updateProfile,
        onSaveNotificationPreferences = companyViewModel::saveNotificationPreferences,
        onChangePassword = onChangePassword,
        onLogout = onLogout
    )
}

@Composable
private fun CompanyProfileScreen(
    uiState: CompanyUiState,
    onUpdateProfile: (String, String, String, String) -> Unit,
    onSaveNotificationPreferences: (Boolean, Boolean, Boolean, Boolean) -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit
) {
    val profile = uiState.profile

    var isEditing by rememberSaveable { mutableStateOf(false) }
    var editName by rememberSaveable { mutableStateOf(profile.name) }
    var editTitle by rememberSaveable { mutableStateOf(profile.title) }
    var editLocation by rememberSaveable { mutableStateOf(profile.location) }
    var editDescription by rememberSaveable { mutableStateOf(profile.description) }

    var showTeamMembersDialog by remember { mutableStateOf(false) }
    var showNotificationSettingsDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }
    var notificationSavedFeedback by remember { mutableStateOf<String?>(null) }
    val notificationSavedMessage = stringResource(R.string.company_profile_notification_preferences_saved)

    var tempNewApplicantAlerts by remember { mutableStateOf(uiState.newApplicantAlerts) }
    var tempInterviewReminders by remember { mutableStateOf(uiState.interviewReminders) }
    var tempMarketingUpdates by remember { mutableStateOf(uiState.marketingUpdates) }
    var tempEmailDigest by remember { mutableStateOf(uiState.emailDigest) }

    val teamMembers = listOf(
        DemoTeamMember(
            profile.name,
            stringResource(R.string.company_profile_account_owner_ceo),
            stringResource(R.string.company_profile_active)
        )
    )


    val startEditing = {
        editName = profile.name
        editTitle = profile.title
        editLocation = profile.location
        editDescription = profile.description
        isEditing = true
    }

    var showCompanyMap by rememberSaveable {
        mutableStateOf(false)
    }

    if (isEditing && showCompanyMap) {
        CompanyMapPicker(
            initialLocation = editLocation,
            onBack = { showCompanyMap = false },
            onConfirm = { location ->
                editLocation = location
                showCompanyMap = false
            }
        )
        return
    }

    if (isEditing) {
        BackHandler { isEditing = false }
        Column {
            BizTopBar(
                title = stringResource(R.string.company_profile_edit_company_details),
                onBack = { isEditing = false }
            )
            ScreenColumn {
                BizCard {
                    BizTextField(stringResource(R.string.company_profile_company_name), editName, { editName = it })
                    BizTextField(stringResource(R.string.company_profile_company_description_field), editTitle, { editTitle = it })
                    if (companyCoordinates(editLocation) != null) {
                        CompanyLocationPreview(editLocation)

                        androidx.compose.material3.TextButton(
                            onClick = { editLocation = "" }
                        ) {
                            Text(stringResource(R.string.haiat_address_manual))
                        }
                    } else {
                        BizTextField(
                            stringResource(R.string.company_profile_location),
                            editLocation,
                            { editLocation = it }
                        )
                    }

                    OutlinedButton(
                        onClick = { showCompanyMap = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.haiat_map_title))
                    }
                    BizTextField(stringResource(R.string.company_profile_about_company), editDescription, { editDescription = it }, minLines = 3)

                    Spacer(Modifier.height(4.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PrimaryButton(
                            text = stringResource(R.string.company_profile_save_changes),
                            onClick = {
                                onUpdateProfile(editName, editTitle, editLocation, editDescription)
                                isEditing = false
                            },
                            modifier = Modifier.weight(1f)
                        )

                        SecondaryButton(
                            text = stringResource(R.string.company_profile_cancel),
                            onClick = { isEditing = false },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
        return
    }

    ScreenColumn {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.company_profile_edit),
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable { startEditing() }
                )

                Spacer(Modifier.weight(1f))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        stringResource(R.string.company_profile_company_profile),
                        fontSize = 12.sp,
                        color = Color.White.copy(alpha = 0.75f)
                    )
                    Text(
                        profile.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }

        notificationSavedFeedback?.let { feedback ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF0FDF4))
                    .padding(12.dp)
            ) {
                Text(
                    text = feedback,
                    color = StatusSuccess,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        BizCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                InitialAvatar(profile.name, size = 72.dp, background = Color(0xFFF4EAD4))
                Text(
                    profile.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                CompanyLocationPreview(profile.location)

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFF8FAFC))
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    val publishedCount = uiState.opportunities.count {
                        it.status != "مسودة"
                    }

                    StatBox(publishedCount.toString(), stringResource(R.string.company_profile_opportunities), Modifier.weight(1f))
                    StatBox(profile.rating, stringResource(R.string.company_profile_rating), Modifier.weight(1f))
                }
            }
        }

        BizCard {
            Text(
                stringResource(R.string.company_profile_about_company),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(profile.description, fontSize = 13.sp, color = BizMuted, lineHeight = 20.sp)
        }

        BizCard {
            MenuRow(
                Icons.Outlined.BusinessCenter,
                stringResource(R.string.company_profile_company_details),
                onClick = { startEditing() }
            )

            MenuRow(
                Icons.Outlined.Group,
                stringResource(R.string.company_profile_team_members),
                onClick = { showTeamMembersDialog = true }
            )

            MenuRow(
                Icons.Outlined.Notifications,
                stringResource(R.string.company_profile_notification_settings),
                onClick = {
                    tempNewApplicantAlerts = uiState.newApplicantAlerts
                    tempInterviewReminders = uiState.interviewReminders
                    tempMarketingUpdates = uiState.marketingUpdates
                    tempEmailDigest = uiState.emailDigest
                    showNotificationSettingsDialog = true
                }
            )

            MenuRow(
                Icons.Outlined.Info,
                stringResource(R.string.company_profile_help_support),
                onClick = { showHelpDialog = true }
            )

            MenuRow(Icons.Outlined.CheckCircleOutline, stringResource(R.string.company_profile_change_password), onChangePassword)
            MenuRow(Icons.AutoMirrored.Outlined.Logout, stringResource(R.string.company_profile_log_out), { showLogoutDialog = true }, tint = StatusError)
        }
    }

    if (showLogoutDialog) {
        val dialog_company_profile_confirm_logout_message = stringResource(R.string.company_profile_confirm_logout_message)
        val dialog_company_profile_log_out = stringResource(R.string.company_profile_log_out)
        val dialog_company_profile_cancel = stringResource(R.string.company_profile_cancel)

        val logOutLabel = dialog_company_profile_log_out
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(logOutLabel) },
            text = { Text(dialog_company_profile_confirm_logout_message) },
            confirmButton = {
                Button(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text(logOutLabel)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showLogoutDialog = false }) {
                    Text(dialog_company_profile_cancel)
                }
            }
        )
    }

    if (showTeamMembersDialog) {
        val dialog_company_profile_close = stringResource(R.string.company_profile_close)
        val dialog_company_profile_team_members = stringResource(R.string.company_profile_team_members)

        AlertDialog(
            onDismissRequest = { showTeamMembersDialog = false },
            title = {
                Text(
                    dialog_company_profile_team_members,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    teamMembers.forEach { member ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFFF8FAFC))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusBadge(member.status, StatusSuccess)
                            Spacer(Modifier.weight(1f))

                            Column(horizontalAlignment = Alignment.End) {
                                Text(member.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(member.roleTitle, fontSize = 11.sp, color = BizMuted)
                            }

                            Spacer(Modifier.width(10.dp))
                            InitialAvatar(
                                member.name,
                                size = 40.dp,
                                background = Color(0xFFF4EAD4)
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showTeamMembersDialog = false }) {
                    Text(dialog_company_profile_close)
                }
            }
        )
    }

    if (showNotificationSettingsDialog) {
        val dialog_company_profile_send_weekly_report_opportunities = stringResource(R.string.company_profile_send_weekly_report_opportunities)
        val dialog_company_profile_new_applicant_notifications = stringResource(R.string.company_profile_new_applicant_notifications)
        val dialog_company_profile_alert_when_new_candidate = stringResource(R.string.company_profile_alert_when_new_candidate)
        val dialog_company_profile_interview_reminders = stringResource(R.string.company_profile_interview_reminders)
        val dialog_company_profile_tips_improve_posted_opportunities = stringResource(R.string.company_profile_tips_improve_posted_opportunities)
        val dialog_company_profile_notification_settings = stringResource(R.string.company_profile_notification_settings)
        val dialog_company_profile_save_changes = stringResource(R.string.company_profile_save_changes)
        val dialog_company_profile_cancel = stringResource(R.string.company_profile_cancel)
        val dialog_company_profile_updates_tips = stringResource(R.string.company_profile_updates_tips)
        val dialog_company_profile_alerts_upcoming_interviews = stringResource(R.string.company_profile_alerts_upcoming_interviews)
        val dialog_company_profile_email_summary = stringResource(R.string.company_profile_email_summary)

        AlertDialog(
            onDismissRequest = { showNotificationSettingsDialog = false },
            title = {
                Text(
                    dialog_company_profile_notification_settings,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CompanyNotificationSetting(
                        title = dialog_company_profile_new_applicant_notifications,
                        description = dialog_company_profile_alert_when_new_candidate,
                        checked = tempNewApplicantAlerts,
                        onCheckedChange = { tempNewApplicantAlerts = it }
                    )

                    HorizontalDivider(color = BizBorder)

                    CompanyNotificationSetting(
                        title = dialog_company_profile_interview_reminders,
                        description = dialog_company_profile_alerts_upcoming_interviews,
                        checked = tempInterviewReminders,
                        onCheckedChange = { tempInterviewReminders = it }
                    )

                    HorizontalDivider(color = BizBorder)

                    CompanyNotificationSetting(
                        title = dialog_company_profile_email_summary,
                        description = dialog_company_profile_send_weekly_report_opportunities,
                        checked = tempEmailDigest,
                        onCheckedChange = { tempEmailDigest = it }
                    )

                    HorizontalDivider(color = BizBorder)

                    CompanyNotificationSetting(
                        title = dialog_company_profile_updates_tips,
                        description = dialog_company_profile_tips_improve_posted_opportunities,
                        checked = tempMarketingUpdates,
                        onCheckedChange = { tempMarketingUpdates = it }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveNotificationPreferences(
                            tempNewApplicantAlerts,
                            tempInterviewReminders,
                            tempMarketingUpdates,
                            tempEmailDigest
                        )
                        notificationSavedFeedback = notificationSavedMessage
                        showNotificationSettingsDialog = false
                    }
                ) {
                    Text(dialog_company_profile_save_changes, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showNotificationSettingsDialog = false }) {
                    Text(dialog_company_profile_cancel)
                }
            }
        )
    }

    if (showHelpDialog) {
        val dialog_company_profile_close = stringResource(R.string.company_profile_close)
        val dialog_company_profile_view_applications = stringResource(R.string.company_profile_view_applications)
        val dialog_company_profile_can_add_opportunity_from = stringResource(R.string.company_profile_can_add_opportunity_from)
        val dialog_company_profile_edit_company_details = stringResource(R.string.company_profile_edit_company_details)
        val dialog_company_profile_can_edit_details_edit = stringResource(R.string.company_profile_can_edit_details_edit)
        val dialog_company_profile_post_opportunity_or_save = stringResource(R.string.company_profile_post_opportunity_or_save)
        val dialog_company_profile_help_support = stringResource(R.string.company_profile_help_support)
        val dialog_company_profile_open_applications_from_view = stringResource(R.string.company_profile_open_applications_from_view)

        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = {
                Text(
                    dialog_company_profile_help_support,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CompanyHelpTopic(
                        title = dialog_company_profile_post_opportunity_or_save,
                        description = dialog_company_profile_can_add_opportunity_from
                    )

                    HorizontalDivider(color = BizBorder)

                    CompanyHelpTopic(
                        title = dialog_company_profile_view_applications,
                        description = dialog_company_profile_open_applications_from_view
                    )

                    HorizontalDivider(color = BizBorder)

                    CompanyHelpTopic(
                        title = dialog_company_profile_edit_company_details,
                        description = dialog_company_profile_can_edit_details_edit
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text(dialog_company_profile_close)
                }
            }
        )
    }
}

@Composable
private fun CompanyNotificationSetting(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MaterialTheme.colorScheme.primary
            )
        )

        Spacer(Modifier.weight(1f))

        Column(horizontalAlignment = Alignment.End) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            Text(description, fontSize = 10.sp, color = BizMuted)
        }
    }
}

@Composable
private fun CompanyHelpTopic(
    title: String,
    description: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        Text(description, fontSize = 12.sp, color = BizMuted, lineHeight = 18.sp)
    }
}