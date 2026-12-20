// Screen 22 — Individual Home · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.ProviderCard
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

@Composable
fun SeekerHomeRoute(
    onExplore: () -> Unit,
    onProvider: (Long) -> Unit,
    onNotifications: () -> Unit,
    viewModel: SeekerHomeViewModel = viewModel(
        factory = SeekerHomeViewModel.Factory
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SeekerHomeScreen(
        state = state,
        onExplore = onExplore,
        onProvider = onProvider,
        onNotifications = onNotifications
    )
}

// Compatibility with the existing NavHost.
@Composable
fun SeekerHomeScreen(
    onExplore: () -> Unit,
    onProvider: (Long) -> Unit,
    onNotifications: () -> Unit
) {
    SeekerHomeRoute(
        onExplore = onExplore,
        onProvider = onProvider,
        onNotifications = onNotifications
    )
}

@Composable
fun SeekerHomeScreen(
    state: SeekerHomeUiState,
    onExplore: () -> Unit,
    onProvider: (Long) -> Unit,
    onNotifications: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val categories = listOf(
        Icons.Outlined.Palette to stringResource(
            R.string.seeker_home_design
        ),
        Icons.Outlined.WorkOutline to stringResource(
            R.string.seeker_home_tech
        ),
        Icons.Outlined.StarBorder to stringResource(
            R.string.seeker_home_photography
        ),
        Icons.Outlined.PeopleOutline to stringResource(
            R.string.seeker_home_marketing
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        ) {

            // Welcome
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        stringResource(
                            R.string.seeker_home_welcome
                        ),
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        text = state.userName,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )
                }

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            colors.surface,
                            RoundedCornerShape(15.dp)
                        )
                        .border(
                            1.dp,
                            colors.outline,
                            RoundedCornerShape(15.dp)
                        )
                        .clickable { onNotifications() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Notifications,
                        contentDescription = stringResource(
                            R.string.seeker_home_notifications
                        ),
                        tint = colors.onSurface,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Hero card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colors.primary,
                        RoundedCornerShape(30.dp)
                    )
                    .padding(20.dp)
            ) {
                Text(
                    stringResource(
                        R.string.seeker_home_trusted_services_demand
                    ),
                    color = colors.onPrimary.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    stringResource(
                        R.string.seeker_home_find_right_professional_get
                    ),
                    color = colors.onPrimary,
                    fontSize = 27.sp,
                    lineHeight = 39.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(22.dp))

                Button(
                    onClick = onExplore,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.secondary,
                        contentColor = colors.onSecondary
                    ),
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    )
                ) {
                    Text(
                        stringResource(
                            R.string.seeker_home_explore_service_providers
                        ),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Search
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .background(
                        colors.surface,
                        RoundedCornerShape(18.dp)
                    )
                    .border(
                        1.dp,
                        colors.outline,
                        RoundedCornerShape(18.dp)
                    )
                    .clickable { onExplore() }
                    .padding(
                        horizontal = 18.dp,
                        vertical = 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = stringResource(
                        R.string.seeker_home_search
                    ),
                    tint = colors.onSurfaceVariant
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    stringResource(
                        R.string.seeker_home_search_service_or_provider
                    ),
                    color = colors.onSurfaceVariant,
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                stringResource(
                    R.string.seeker_home_what_do_need
                ),
                color = colors.onSurface,
                fontSize = 21.sp,
                fontWeight = FontWeight.Medium
            )

            Spacer(Modifier.height(20.dp))

            // Categories
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                categories.forEach { (icon, label) ->

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onExplore() }
                    ) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(
                                    colors.primaryContainer,
                                    RoundedCornerShape(17.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                icon,
                                contentDescription = label,
                                tint = colors.onPrimaryContainer,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Spacer(Modifier.height(8.dp))

                        Text(
                            label,
                            color = colors.onSurface,
                            fontSize = 12.sp,
                            textAlign =
                                androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

            // Recommended providers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    stringResource(
                        R.string.seeker_home_recommended_service_providers
                    ),
                    modifier = Modifier.weight(1f),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )

                Text(
                    stringResource(
                        R.string.seeker_home_view_all
                    ),
                    fontSize = 15.sp,
                    color = colors.primary,
                    modifier = Modifier.clickable {
                        onExplore()
                    }
                )
            }

            Spacer(Modifier.height(18.dp))

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.hasError -> {
                    Text(
                        stringResource(
                            R.string.service_providers_something_went_wrong
                        ),
                        color = colors.error
                    )
                }

                state.providers.isEmpty() -> {
                    Text(
                        stringResource(
                            R.string.service_providers_no_providers_match_search
                        ),
                        color = colors.onSurfaceVariant
                    )
                }

                else -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(
                                rememberScrollState()
                            ),
                        horizontalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {
                        state.providers.forEach { provider ->
                            ProviderCard(
                                provider,
                                onClick = {
                                    onProvider(provider.id)
                                },
                                modifier = Modifier.width(260.dp)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun SeekerHomePreview() {
    BizConnectTheme(role = Role.SEEKER) {
        SeekerHomeScreen(
            state = SeekerHomeUiState(
                userName = stringResource(
                    R.string.seeker_home_mohammed_alotaibi
                ),
                isLoading = false
            ),
            onExplore = {},
            onProvider = {},
            onNotifications = {}
        )
    }
}