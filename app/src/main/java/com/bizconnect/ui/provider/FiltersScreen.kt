
// Screen 11 — Filters · Owner: Rania Alotaibi
package com.bizconnect.ui.provider

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.domain.model.Opportunity
import com.bizconnect.domain.model.WorkMode
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SecondaryButton
import com.bizconnect.ui.components.SelectChip
import java.io.Serializable

data class ExploreFilters(
    val category: String = "",
    val mode: String = "",
    val city: String = "",
    val minBudget: Int = 500,
    val maxBudget: Int = 10000,
    val minMatch: Int = 0
) : Serializable

private val filterCities = listOf(
    "الدمام",
    "الخبر",
    "الظهران",
    "الرياض",
    "جدة",
    "مكة المكرمة"
)

private fun normalizePlace(value: String): String =
    value.replace(Regex("[\\u064B-\\u065F]"), "")

fun Opportunity.matchesAdvancedFilters(
    filters: ExploreFilters
): Boolean {

    val location = normalizePlace(place)

    val remote = location.contains("عن بعد") ||
            location.contains("remote", ignoreCase = true)

    val hybrid = location.contains("هجين") ||
            location.contains("hybrid", ignoreCase = true)

    val onsite = location.contains("حضوري") ||
            location.contains("on-site", ignoreCase = true) ||
            (!remote && !hybrid &&
                    filterCities.any { location.contains(it) })

    val modeMatches = when (filters.mode) {
        "REMOTE" -> remote
        "ONSITE" -> onsite
        "HYBRID" -> hybrid
        else -> true
    }

    val cityMatches = filters.city.isBlank() ||
            location.contains(filters.city, ignoreCase = true)

    val amounts = Regex(
        "[0-9٠-٩۰-۹]+(?:[,٬][0-9٠-٩۰-۹]{3})*"
    ).findAll(budget).mapNotNull { match ->
        match.value
            .filter { it.isDigit() }
            .map { Character.digit(it, 10) }
            .joinToString("")
            .toIntOrNull()
    }.toList()

    val budgetMatches =
        if (filters.minBudget == 500 &&
            filters.maxBudget == 10000
        ) {
            true
        } else {
            amounts.isNotEmpty() &&
                    amounts.minOrNull()!! <= filters.maxBudget &&
                    amounts.maxOrNull()!! >= filters.minBudget
        }

    return modeMatches &&
            cityMatches &&
            budgetMatches &&
            matchPercent >= filters.minMatch
}

@OptIn(
    ExperimentalLayoutApi::class,
    ExperimentalMaterial3Api::class
)
@Composable
fun FiltersScreen(
    onBack: () -> Unit,
    onApply: (ExploreFilters) -> Unit,
    initialFilters: ExploreFilters = ExploreFilters()
) {
    val vm: ExploreViewModel =
        viewModel(factory = ExploreViewModel.Factory)

    val opportunities by vm.opportunities.collectAsState()

    var draft by rememberSaveable(initialFilters) {
        mutableStateOf(initialFilters)
    }

    val categories = opportunities
        .map { it.category }
        .filter { it.isNotBlank() && it != "الكل" }
        .distinct()

    val cityLabels = listOf(
        stringResource(R.string.provider_setup_dammam),
        stringResource(R.string.provider_setup_khobar),
        stringResource(R.string.provider_setup_dhahran),
        stringResource(R.string.provider_setup_riyadh),
        stringResource(R.string.provider_setup_jeddah),
        stringResource(R.string.provider_setup_makkah)
    )

    val allLabel = stringResource(R.string.explore_all)

    Column {
        BizTopBar(
            title = stringResource(
                R.string.filters_search_filter
            ),
            onBack = onBack
        )

        ScreenColumn(spacing = 12.dp) {

            Text(
                stringResource(
                    R.string.filters_opportunity_field
                ),
                style = MaterialTheme.typography.titleSmall
            )

            FlowRow(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                SelectChip(
                    allLabel,
                    draft.category.isBlank()
                ) {
                    draft = draft.copy(category = "")
                }

                categories.forEach { category ->
                    SelectChip(
                        category,
                        draft.category == category
                    ) {
                        draft = draft.copy(category = category)
                    }
                }
            }

            Text(
                stringResource(R.string.filters_work_mode),
                style = MaterialTheme.typography.titleSmall
            )

            FlowRow(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                SelectChip(
                    allLabel,
                    draft.mode.isBlank()
                ) {
                    draft = draft.copy(mode = "")
                }

                WorkMode.entries.forEach { mode ->

                    val label = when (mode) {
                        WorkMode.REMOTE ->
                            stringResource(R.string.filters_remote)

                        WorkMode.ONSITE ->
                            stringResource(R.string.filters_onsite)

                        WorkMode.HYBRID ->
                            stringResource(R.string.filters_hybrid)
                    }

                    SelectChip(
                        label,
                        draft.mode == mode.name
                    ) {
                        draft = draft.copy(mode = mode.name)
                    }
                }
            }

            Text(
                stringResource(R.string.filters_city),
                style = MaterialTheme.typography.titleSmall
            )

            FlowRow(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                SelectChip(
                    allLabel,
                    draft.city.isBlank()
                ) {
                    draft = draft.copy(city = "")
                }

                filterCities.forEachIndexed { index, city ->
                    SelectChip(
                        cityLabels[index],
                        draft.city == city
                    ) {
                        draft = draft.copy(city = city)
                    }
                }
            }

            Text(
                text = stringResource(
                    R.string.filters_budget_sar,
                    draft.minBudget.toString(),
                    draft.maxBudget.toString()
                ),
                style = MaterialTheme.typography.titleSmall
            )

            RangeSlider(
                value = draft.minBudget.toFloat()..
                        draft.maxBudget.toFloat(),
                onValueChange = {
                    draft = draft.copy(
                        minBudget = it.start.toInt(),
                        maxBudget = it.endInclusive.toInt()
                    )
                },
                valueRange = 500f..10000f
            )

            Text(
                stringResource(
                    R.string.filters_match_percentage
                ),
                style = MaterialTheme.typography.titleSmall
            )

            FlowRow(
                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {
                SelectChip(
                    allLabel,
                    draft.minMatch == 0
                ) {
                    draft = draft.copy(minMatch = 0)
                }

                listOf(70, 80, 90).forEach { percent ->
                    SelectChip(
                        "$percent%+",
                        draft.minMatch == percent
                    ) {
                        draft = draft.copy(minMatch = percent)
                    }
                }
            }

            Row(
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {
                PrimaryButton(
                    stringResource(
                        R.string.filters_show_results
                    ),
                    onClick = { onApply(draft) },
                    modifier = Modifier.weight(1f)
                )

                SecondaryButton(
                    stringResource(R.string.filters_reset),
                    onClick = { draft = ExploreFilters() },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
