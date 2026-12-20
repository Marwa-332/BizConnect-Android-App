
// Screen 12 — Opportunity Details · Owner: Rania Alotaibi
package com.bizconnect.ui.provider

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.bizconnect.R
import com.bizconnect.bizConnectContainer
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.repository.OpportunityRepository
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.InitialAvatar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.TagChip
import com.bizconnect.ui.theme.BizMuted
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class OpportunityDetailsViewModel(
    private val repository: OpportunityRepository,
    private val opportunityId: Long
) : ViewModel() {

    var opportunity by mutableStateOf<Opportunity?>(null)
        private set

    var loading by mutableStateOf(true)
        private set

    var loadError by mutableStateOf(false)
        private set

    var saveError by mutableStateOf(false)
        private set

    var saving by mutableStateOf(false)
        private set

    val savedIds = repository.observeSavedIds()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptySet()
        )

    init {
        viewModelScope.launch {
            try {
                repository.observeOpportunity(opportunityId)
                    .collect {
                        opportunity = it
                        loading = false
                    }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                loadError = true
                loading = false
            }
        }
    }

    fun toggleSaved() {
        if (saving || opportunity == null) return

        saving = true
        saveError = false

        viewModelScope.launch {
            try {
                repository.toggleSaved(opportunityId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                saveError = true
            } finally {
                saving = false
            }
        }
    }

    companion object {
        fun factory(opportunityId: Long) = viewModelFactory {
            initializer {
                OpportunityDetailsViewModel(
                    bizConnectContainer().opportunityRepository,
                    opportunityId
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OpportunityDetailsScreen(
    opportunityId: Long,
    onBack: () -> Unit,
    onApply: () -> Unit
) {
    val vm: OpportunityDetailsViewModel = viewModel(
        key = "opportunity_details_$opportunityId",
        factory = OpportunityDetailsViewModel.factory(opportunityId)
    )

    val savedIds by vm.savedIds.collectAsState()
    val saved = opportunityId in savedIds
    val o = vm.opportunity

    Column(Modifier.fillMaxSize()) {

        BizTopBar(
            title = stringResource(
                R.string.opportunity_details_opportunity_details
            ),
            onBack = onBack,
            action = {
                IconButton(
                    onClick = { vm.toggleSaved() },
                    enabled = o != null && !vm.saving
                ) {
                    Icon(
                        imageVector = if (saved)
                            Icons.Filled.Bookmark
                        else
                            Icons.Outlined.BookmarkBorder,
                        contentDescription = stringResource(
                            if (saved)
                                R.string.provider_home_remove_saved
                            else
                                R.string.opportunity_details_save
                        ),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        )

        when {
            vm.loading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            vm.loadError || o == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(
                            R.string.opportunity_details_unavailable
                        ),
                        color = BizMuted
                    )
                }
            }

            else -> {
                ScreenColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        InitialAvatar(
                            o.organization,
                            size = 64.dp,
                            background = Color(0xFFF2E9DC)
                        )

                        Spacer(Modifier.width(12.dp))

                        Column {
                            Text(
                                o.organization,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp
                            )

                            Text(
                                o.title,
                                style = MaterialTheme.typography.titleLarge
                            )
                        }
                    }

                    BizCard {
                        Row(
                            horizontalArrangement =
                                Arrangement.SpaceEvenly,
                            modifier = Modifier.padding(4.dp)
                        ) {
                            InfoItem(
                                Icons.Outlined.LocationOn,
                                o.place,
                                Modifier.weight(1f)
                            )

                            InfoItem(
                                Icons.Outlined.WorkOutline,
                                o.budget,
                                Modifier.weight(1f)
                            )

                            InfoItem(
                                Icons.Outlined.CalendarMonth,
                                o.deadline,
                                Modifier.weight(1f)
                            )
                        }
                    }

                    if (vm.saveError) {
                        Text(
                            text = stringResource(
                                R.string.provider_home_save_error
                            ),
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Text(
                        stringResource(
                            R.string.opportunity_details_about_opportunity
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        o.description,
                        color = BizMuted,
                        lineHeight = 24.sp
                    )

                    Text(
                        stringResource(
                            R.string.opportunity_details_tasks_requirements
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )

                    o.requirements.forEach { requirement ->
                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp)
                            )

                            Spacer(Modifier.width(8.dp))

                            Text(
                                requirement,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Text(
                        stringResource(
                            R.string.opportunity_details_required_skills
                        ),
                        style = MaterialTheme.typography.titleMedium
                    )

                    FlowRow(
                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {
                        o.tags.forEach {
                            TagChip(it)
                        }
                    }
                }

                PrimaryButton(
                    stringResource(
                        R.string.opportunity_details_apply_opportunity
                    ),
                    onClick = onApply,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }
    }
}

@Composable
private fun InfoItem(
    icon: ImageVector,
    text: String,
    modifier: Modifier
) {
    Column(
        modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary
        )

        Text(
            text,
            fontSize = 12.sp
        )
    }
}
