
// Screen 10 — Explore Opportunities · Owner: Rania Alotaibi
package com.bizconnect.ui.provider

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
import com.bizconnect.domain.repository.OpportunityRepository
import com.bizconnect.ui.components.BizTextField
import com.bizconnect.ui.components.OpportunityCard
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SelectChip
import com.bizconnect.ui.theme.BizMuted
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ExploreViewModel(
    private val repository: OpportunityRepository
) : ViewModel() {

    val opportunities = repository.getOpportunities(null)
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val savedIds = repository.observeSavedIds()
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptySet()
        )

    var saveError by mutableStateOf(false)
        private set

    fun toggleSaved(id: Long) {
        viewModelScope.launch {
            try {
                saveError = false
                repository.toggleSaved(id)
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
                ExploreViewModel(
                    bizConnectContainer().opportunityRepository
                )
            }
        }
    }
}

@Composable
fun ExploreScreen(
    onOpenOpportunity: (Long) -> Unit,
    onFilters: () -> Unit,
    filters: ExploreFilters = ExploreFilters(),
    onCategoryChange: (String) -> Unit = {}
) {
    val vm: ExploreViewModel =
        viewModel(factory = ExploreViewModel.Factory)

    val opportunities by vm.opportunities.collectAsState()
    val savedIds by vm.savedIds.collectAsState()

    var query by rememberSaveable { mutableStateOf("") }
    val category = filters.category

    val categories = opportunities
        .map { it.category }
        .filter { it.isNotBlank() && it != "الكل" }
        .distinct()

    val results = opportunities.filter {
        (category.isBlank() || it.category == category) &&
                (
                        query.isBlank() ||
                                it.title.contains(query.trim(), ignoreCase = true) ||
                                it.organization.contains(query.trim(), ignoreCase = true)
                        ) &&
                it.matchesAdvancedFilters(filters)
    }

    ScreenColumn {

        Text(
            text = stringResource(
                R.string.explore_explore_opportunities
            ),
            style = MaterialTheme.typography.headlineSmall
        )

        Text(
            text = stringResource(
                R.string.explore_hand_picked_opportunities_that
            ),
            color = BizMuted
        )

        Row(
            verticalAlignment = Alignment.Bottom
        ) {
            Row(Modifier.weight(1f)) {
                BizTextField(
                    "",
                    query,
                    { query = it },
                    placeholder = stringResource(
                        R.string.explore_opportunity_title_or_organization
                    )
                )
            }

            Spacer(Modifier.width(8.dp))

            IconButton(
                onClick = onFilters,
                modifier = Modifier
                    .size(56.dp)
                    .background(
                        MaterialTheme.colorScheme.primary,
                        RoundedCornerShape(16.dp)
                    )
            ) {
                Icon(
                    imageVector = Icons.Outlined.Tune,
                    contentDescription = stringResource(
                        R.string.explore_filters
                    ),
                    tint = Color.White
                )
            }
        }

        Row(
            modifier = Modifier.horizontalScroll(
                rememberScrollState()
            ),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SelectChip(
                stringResource(R.string.explore_all),
                category.isBlank()
            ) {
                onCategoryChange("")
            }

            categories.forEach { item ->
                SelectChip(
                    item,
                    item == category
                ) {
                    onCategoryChange(item)
                }
            }
        }

        Row {
            Text(
                text = stringResource(
                    R.string.explore_opportunities_available,
                    results.size.toString()
                ),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = stringResource(
                    R.string.explore_newest_first
                ),
                fontSize = 12.sp,
                color = BizMuted
            )
        }

        if (vm.saveError) {
            Text(
                text = stringResource(
                    R.string.provider_home_save_error
                ),
                color = MaterialTheme.colorScheme.error
            )
        }

        if (results.isEmpty()) {
            Text(
                text = stringResource(
                    R.string.explore_no_results
                ),
                color = BizMuted
            )
        }

        results.forEach { opportunity ->
            OpportunityCard(
                opportunity,
                saved = opportunity.id in savedIds,
                onToggleSave = {
                    vm.toggleSaved(opportunity.id)
                },
                onClick = {
                    onOpenOpportunity(opportunity.id)
                }
            )
        }
    }
}
