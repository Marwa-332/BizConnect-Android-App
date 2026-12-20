// Screen 23 — Service Providers · Owner: Lena Aldossary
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.BizConnectApp
import com.bizconnect.R
import com.bizconnect.ui.components.ProviderCard
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

@Composable
fun ServiceProvidersRoute(
    onProviderClick: (Long) -> Unit
) {
    val app = LocalContext.current.applicationContext
        as BizConnectApp

    val vm: ServiceProvidersViewModel = viewModel(
        factory = ServiceProvidersViewModel.factory(
            app.container.searchProvidersUseCase,
            app.container.serviceProviderRepository
        )
    )

    val state by vm.uiState.collectAsStateWithLifecycle()

    ServiceProvidersContent(
        state = state,
        onEvent = { event ->
            vm.onEvent(event)

            if (event is ServiceProvidersEvent.ProviderClicked) {
                onProviderClick(event.providerId)
            }
        }
    )
}

// Compatibility with the existing NavHost.
@Composable
fun ServiceProvidersScreen(
    onProviderClick: (Long) -> Unit
) {
    ServiceProvidersRoute(
        onProviderClick = onProviderClick
    )
}

@Composable
fun ServiceProvidersContent(
    state: ServiceProvidersUiState,
    onEvent: (ServiceProvidersEvent) -> Unit
) {
    val colors = MaterialTheme.colorScheme

    var showFilters by rememberSaveable {
        mutableStateOf(false)
    }

    // Database category values and translated labels.
    val categories = listOf(
        "الكل" to stringResource(
            R.string.service_providers_all
        ),
        "التصميم" to stringResource(
            R.string.seeker_home_design
        ),
        "التقنية" to stringResource(
            R.string.seeker_home_tech
        ),
        "التسويق" to stringResource(
            R.string.seeker_home_marketing
        ),
        "التصوير" to stringResource(
            R.string.seeker_home_photography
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
                .padding(
                    horizontal = 20.dp,
                    vertical = 24.dp
                )
        ) {

            // Page title
            Text(
                stringResource(
                    R.string.service_providers_service_providers
                ),
                fontSize = 27.sp,
                fontWeight = FontWeight.Medium,
                color = colors.onSurface
            )

            Spacer(Modifier.height(5.dp))

            Text(
                stringResource(
                    R.string.service_providers_choose_trusted_professional_request
                ),
                color = colors.onSurfaceVariant,
                fontSize = 15.sp
            )

            Spacer(Modifier.height(22.dp))

            // Search and filter
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = state.query,
                    onValueChange = {
                        onEvent(
                            ServiceProvidersEvent.QueryChanged(it)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    placeholder = {
                        Text(
                            stringResource(
                                R.string.service_providers_search_service_or_skill
                            ),
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant
                        )
                    },
                    leadingIcon = {
                        Icon(
                            Icons.Outlined.Search,
                            contentDescription = stringResource(
                                R.string.service_providers_search
                            ),
                            tint = colors.onSurfaceVariant
                        )
                    },
                    singleLine = true,
                    textStyle = LocalTextStyle.current.copy(
                        textAlign = TextAlign.Start,
                        fontSize = 14.sp
                    ),
                    shape = RoundedCornerShape(17.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = colors.primary,
                        unfocusedBorderColor = colors.outline,
                        focusedContainerColor = colors.surface,
                        unfocusedContainerColor = colors.surface,
                        cursorColor = colors.primary
                    )
                )

                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            colors.primary,
                            RoundedCornerShape(15.dp)
                        )
                        .clickable {
                            showFilters = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.FilterList,
                        contentDescription = stringResource(
                            R.string.service_providers_filter
                        ),
                        tint = colors.onPrimary
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Categories
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                categories.forEach { (category, label) ->

                    val selected =
                        category == state.selectedCategory

                    Box(
                        modifier = Modifier
                            .background(
                                if (selected)
                                    colors.primary
                                else
                                    colors.surface,
                                RoundedCornerShape(50.dp)
                            )
                            .border(
                                1.dp,
                                if (selected)
                                    colors.primary
                                else
                                    colors.outline,
                                RoundedCornerShape(50.dp)
                            )
                            .clickable {
                                onEvent(
                                    ServiceProvidersEvent.CategorySelected(
                                        category
                                    )
                                )
                            }
                            .padding(
                                horizontal = 18.dp,
                                vertical = 12.dp
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            label,
                            fontSize = 14.sp,
                            color = if (selected)
                                colors.onPrimary
                            else
                                colors.onSurface
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Provider results
            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = colors.primary
                        )
                    }
                }

                state.errorMessage != null -> {
                    Text(
                        stringResource(
                            R.string.service_providers_something_went_wrong
                        ),
                        color = colors.error
                    )

                    TextButton(
                        onClick = {
                            onEvent(
                                ServiceProvidersEvent.Retry
                            )
                        }
                    ) {
                        Text(
                            stringResource(
                                R.string.service_providers_try_again
                            )
                        )
                    }
                }

                state.providers.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(30.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            stringResource(
                                R.string.service_providers_no_providers_match_search
                            ),
                            color = colors.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement =
                            Arrangement.spacedBy(18.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        state.providers.forEach { provider ->

                            ProviderCard(
                                provider,
                                onClick = {
                                    onEvent(
                                        ServiceProvidersEvent.ProviderClicked(
                                            provider.id
                                        )
                                    )
                                },
                                modifier = Modifier.fillMaxWidth(0.76f)
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }

    // Filter dialog
    if (showFilters) {
        AlertDialog(
            onDismissRequest = {
                showFilters = false
            },
            title = {
                Text(
                    stringResource(
                        R.string.service_providers_filter_services
                    )
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(
                        rememberScrollState()
                    )
                ) {
                    categories.forEach { (category, label) ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onEvent(
                                        ServiceProvidersEvent.CategorySelected(
                                            category
                                        )
                                    )
                                    showFilters = false
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = category ==
                                    state.selectedCategory,
                                onClick = {
                                    onEvent(
                                        ServiceProvidersEvent.CategorySelected(
                                            category
                                        )
                                    )
                                    showFilters = false
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = colors.primary
                                )
                            )

                            Text(label)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showFilters = false
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.service_providers_close
                        ),
                        color = colors.primary
                    )
                }
            }
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ServiceProvidersPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        ServiceProvidersContent(
            state = ServiceProvidersUiState(),
            onEvent = {}
        )
    }
}