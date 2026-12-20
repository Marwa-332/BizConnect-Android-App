
// Screen 09 — Service Provider Home · Owner: Rania Alotaibi
package com.bizconnect.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.R
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.repository.AuthRepository
import com.bizconnect.domain.repository.OpportunityRepository
import com.bizconnect.domain.repository.ProviderProfileRepository
import com.bizconnect.domain.repository.NotificationRepository
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizMuted
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProviderHomeViewModel(
    authRepository: AuthRepository,
    private val opportunityRepository: OpportunityRepository,
    profileRepository: ProviderProfileRepository,
    notificationRepository: NotificationRepository
) : ViewModel() {

    val user = authRepository.observeCurrentUser()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    val opportunities = opportunityRepository.getOpportunities(null)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val savedIds = opportunityRepository.observeSavedIds()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptySet()
        )

    val profile = profileRepository.observeMyProfile()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    val skills = profileRepository.observeMySkills()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val unreadCount = notificationRepository.observeUnreadCount()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    var saveError by mutableStateOf(false)
        private set

    fun toggleSaved(id: Long) {
        viewModelScope.launch {
            try {
                saveError = false
                opportunityRepository.toggleSaved(id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                saveError = true
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val container = bizConnectContainer()

                ProviderHomeViewModel(
                    container.authRepository,
                    container.opportunityRepository,
                    container.providerProfileRepository,
                    container.notificationRepository
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProviderHomeScreen(
    onOpenOpportunity: (Long) -> Unit,
    onSearch: () -> Unit,
    onNotifications: () -> Unit,
    onCompleteProfile: () -> Unit = {}
) {
    val vm: ProviderHomeViewModel =
        viewModel(factory = ProviderHomeViewModel.Factory)

    val user by vm.user.collectAsState()
    val opportunities by vm.opportunities.collectAsState()
    val savedIds by vm.savedIds.collectAsState()
    val profile by vm.profile.collectAsState()
    val skills by vm.skills.collectAsState()
    val unreadCount by vm.unreadCount.collectAsState()

    val profileCompletion = listOf(
        !profile?.specialty.isNullOrBlank(),
        !profile?.city.isNullOrBlank(),
        !profile?.about.isNullOrBlank(),
        skills.size >= 3
    ).count { it } * 25

    val recommended = opportunities
        .sortedByDescending { it.matchPercent }
        .take(3)

    val darkGreenBanner = Color(0xFF14362B)
    val limePillColor = Color(0xFFD9F275)
    val cardBorderColor = Color(0xFFE5EAE7)

    ScreenColumn {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(
                        R.string.provider_home_good_morning
                    ),
                    fontSize = 12.sp,
                    color = BizMuted
                )

                Text(
                    text = user?.fullName.orEmpty(),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Box {
                IconButton(onClick = onNotifications) {
                    Icon(
                        imageVector = Icons.Outlined.Notifications,
                        contentDescription = stringResource(
                            R.string.provider_home_notifications
                        )
                    )
                }

                if (unreadCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 10.dp, end = 11.dp)
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFE5484D))
                    )
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(darkGreenBanner)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = stringResource(
                    R.string.provider_home_profile_completion,
                    profileCompletion
                ),
                color = Color.White.copy(alpha = 0.75f),
                fontSize = 12.sp
            )

            Text(
                text = stringResource(
                    if (profileCompletion == 100)
                        R.string.provider_home_profile_completed
                    else
                        R.string.provider_home_complete_profile_reach_more
                ),
                color = Color.White,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            if (profileCompletion < 100) {
                Button(
                    onClick = onCompleteProfile,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = limePillColor,
                        contentColor = darkGreenBanner
                    ),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.provider_home_complete_profile
                        ),
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color.White)
                .border(
                    1.dp,
                    cardBorderColor,
                    RoundedCornerShape(18.dp)
                )
                .clickable { onSearch() }
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = BizMuted
            )

            Spacer(Modifier.width(8.dp))

            Text(
                text = stringResource(
                    R.string.provider_home_search_opportunity_or_organization
                ),
                color = BizMuted
            )
        }

        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(
                    R.string.provider_home_recommended
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            TextButton(onClick = onSearch) {
                Text(
                    text = stringResource(
                        R.string.provider_home_view_all
                    ),
                    color = BizMuted
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        if (vm.saveError) {
            Text(
                text = stringResource(
                    R.string.provider_home_save_error
                ),
                color = MaterialTheme.colorScheme.error
            )
        }

        if (recommended.isEmpty()) {
            Text(
                text = stringResource(
                    R.string.provider_home_no_opportunities
                ),
                color = BizMuted
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            recommended.forEach { opportunity ->

                val isSaved = opportunity.id in savedIds

                BizCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onOpenOpportunity(opportunity.id)
                        }
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            IconButton(
                                onClick = {
                                    vm.toggleSaved(opportunity.id)
                                }
                            ) {
                                Icon(
                                    imageVector = if (isSaved)
                                        Icons.Filled.Bookmark
                                    else
                                        Icons.Outlined.BookmarkBorder,
                                    contentDescription = stringResource(
                                        if (isSaved)
                                            R.string.provider_home_remove_saved
                                        else
                                            R.string.provider_home_save_opportunity
                                    ),
                                    tint = if (isSaved)
                                        darkGreenBanner
                                    else BizMuted
                                )
                            }

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 8.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                Text(
                                    text = opportunity.organization,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BizMuted
                                )

                                Text(
                                    text = opportunity.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFF2F5F3)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = opportunity.organization.take(1),
                                    fontWeight = FontWeight.Bold,
                                    color = darkGreenBanner
                                )
                            }
                        }

                        FlowRow(
                            horizontalArrangement =
                                Arrangement.spacedBy(6.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(6.dp)
                        ) {
                            opportunity.tags.forEach { tag ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFF6F8F7))
                                        .padding(
                                            horizontal = 10.dp,
                                            vertical = 4.dp
                                        )
                                ) {
                                    Text(
                                        text = tag,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = BizMuted
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        limePillColor.copy(alpha = 0.65f)
                                    )
                                    .padding(
                                        horizontal = 10.dp,
                                        vertical = 4.dp
                                    )
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.provider_home_match,
                                        opportunity.matchPercent
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = darkGreenBanner
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement =
                                Arrangement.SpaceBetween,
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Text(
                                text = opportunity.postedAgo,
                                style = MaterialTheme.typography.bodySmall,
                                color = BizMuted,
                                modifier = Modifier.weight(1f)
                            )

                            Text(
                                text = opportunity.budget,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector =
                                        Icons.Outlined.LocationOn,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = BizMuted
                                )

                                Spacer(Modifier.width(2.dp))

                                Text(
                                    text = opportunity.place,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = BizMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
