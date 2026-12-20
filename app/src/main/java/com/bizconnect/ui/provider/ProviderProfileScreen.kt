// Screen 19 — Service Provider Profile · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.MenuRow
import com.bizconnect.ui.components.StatBox
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import java.util.Locale

/**
 * Owns the state: the profile comes from the ViewModel (Room).
 * onEditProfile and onSkills have default values so existing calls keep working.
 */
@Composable
fun ProviderProfileRoute(
    onPortfolio: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit = {},
    onSkills: () -> Unit = {},
    onReviews: (Long) -> Unit = {},
    viewModel: ProviderProfileViewModel = viewModel(factory = ProviderProfileViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ProviderProfileScreen(
        state = state,
        onPortfolio = onPortfolio,
        onChangePassword = onChangePassword,
        onLogout = onLogout,
        onEditProfile = onEditProfile,
        onSkills = onSkills,
        onReviews = { onReviews(state.providerId) }
    )
}

/** Stateless: draws what the state says. */
@Composable
fun ProviderProfileScreen(
    state: ProviderProfileUiState,
    onPortfolio: () -> Unit,
    onChangePassword: () -> Unit,
    onLogout: () -> Unit,
    onEditProfile: () -> Unit,
    onSkills: () -> Unit,
    onReviews: () -> Unit = {}
) {
    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }
    // Only the open/closed dialog lives here: a UI detail that survives rotation.
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        // Dark header with the profile card overlapping it
        Box(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Column(Modifier.padding(horizontal = 20.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 20.dp, bottom = 18.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(stringResource(R.string.provider_profile_my_profile), fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
                        Text(state.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    }
                    TextButton(onClick = onEditProfile) {
                        Text(
                            stringResource(R.string.provider_profile_edit),
                            color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold, fontSize = 15.sp
                        )
                    }
                }
                ProfileCard(state, onReviews)
            }
        }

        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            // Profile completion
            Row {
                Text(stringResource(R.string.provider_profile_profile_completion), style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text("${state.completion}%", style = MaterialTheme.typography.titleSmall)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFF1F5F9))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(state.completion / 100f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.secondary)
                )
            }
            if (state.completion < 100) {
                Text(stringResource(R.string.provider_profile_add_photo_short_bio), fontSize = 12.sp, color = BizMuted)
            }

            BizCard {
                MenuRow(Icons.Outlined.Person, stringResource(R.string.provider_profile_edit_profile), onEditProfile)
                MenuRow(Icons.Outlined.TrackChanges, stringResource(R.string.provider_profile_my_skills_preferences), onSkills)
                MenuRow(Icons.Outlined.WorkOutline, stringResource(R.string.provider_profile_portfolio), onPortfolio)
                MenuRow(Icons.Outlined.StarOutline, stringResource(R.string.provider_profile_my_reviews), onReviews)
                MenuRow(Icons.Outlined.Lock, stringResource(R.string.provider_profile_change_password), onChangePassword)
                MenuRow(
                    Icons.AutoMirrored.Outlined.Logout,
                    stringResource(R.string.provider_profile_log_out),
                    { showLogoutDialog = true },
                    tint = StatusError
                )
            }
        }
    }

    // Confirmation before logging out (destructive action)
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.provider_profile_log_out_2)) },
            text = { Text(stringResource(R.string.provider_profile_will_logged_out_account)) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) { Text(stringResource(R.string.provider_profile_log_out), color = StatusError, fontWeight = FontWeight.Bold) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text(stringResource(R.string.provider_profile_cancel)) }
            }
        )
    }
}

@Composable
private fun ProfileCard(state: ProviderProfileUiState, onReviews: () -> Unit = {}) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(26.dp))
            .border(1.dp, Color(0xFFF0F2F4), RoundedCornerShape(26.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            Modifier
                .size(84.dp)
                .border(4.dp, Color.White, RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(24.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Outlined.Person,
                contentDescription = stringResource(R.string.provider_profile_my_profile),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(36.dp)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(state.title, style = MaterialTheme.typography.titleLarge)
        Row(verticalAlignment = Alignment.CenterVertically) {
            // Decorative: the city name is written next to it.
            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = BizMuted, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(state.city, fontSize = 13.sp, color = BizMuted)
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFFF8FAFC), RoundedCornerShape(18.dp))
                .padding(vertical = 14.dp)
        ) {
            StatBox("${state.worksCount}", stringResource(R.string.provider_profile_projects), Modifier.weight(1f))
            // Tap the rating to see who rated and how many stars
            StatBox(
                "%.1f".format(Locale.US, state.rating),
                stringResource(R.string.provider_profile_rating),
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).clickable(onClick = onReviews)
            )
            StatBox("${state.applicationsCount}", stringResource(R.string.provider_profile_applications), Modifier.weight(1f))
        }
    }
}
