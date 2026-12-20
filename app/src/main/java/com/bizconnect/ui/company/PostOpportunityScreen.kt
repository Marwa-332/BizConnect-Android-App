// Screen 35 — Post Opportunity · Owner: Haiat Bahawi
package com.bizconnect.ui.company

import android.app.DatePickerDialog
import android.database.sqlite.SQLiteException
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.data.local.OpportunityEntity
import com.bizconnect.data.repository.SampleData
import com.bizconnect.ui.components.BizTextField
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.SecondaryButton
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusSuccess
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeParseException
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun PostOpportunityRoute(
    onBack: () -> Unit,
    onPublish: () -> Unit,
    draftId: Long? = null,
    activeOpportunityId: Long? = null
) {
    val companyViewModel: CompanyViewModel = viewModel()
    val saveState by companyViewModel.opportunityFormSave.collectAsStateWithLifecycle()

    val editId = activeOpportunityId ?: draftId
    val isEditingActive = activeOpportunityId != null
    val editTitle = if (isEditingActive) {
        R.string.post_opportunity_edit_active
    } else {
        R.string.post_opportunity_edit_draft
    }

    var draft by remember(editId, isEditingActive) { mutableStateOf<OpportunityEntity?>(null) }
    var loadError by remember(editId, isEditingActive) { mutableStateOf<Int?>(null) }

    LaunchedEffect(editId, isEditingActive) {
        val id = editId ?: return@LaunchedEffect

        try {
            draft = if (isEditingActive) {
                companyViewModel.loadActiveOpportunity(id)
            } else {
                companyViewModel.loadDraft(id)
            }
            if (draft == null) {
                loadError = if (isEditingActive) {
                    R.string.post_opportunity_active_unavailable
                } else {
                    R.string.post_opportunity_couldn_open_draft_may
                }
            }
        } catch (_: SQLiteException) {
            loadError = if (isEditingActive) {
                R.string.post_opportunity_active_unavailable
            } else {
                R.string.post_opportunity_couldn_load_draft_please
            }
        }
    }

    val loadedDraft = draft
    if (editId != null && loadedDraft == null) {
        Column {
            BizTopBar(title = stringResource(editTitle), onBack = onBack)
            ScreenColumn {
                Text(
                    text = stringResource(
                        loadError ?: if (isEditingActive) {
                            R.string.post_opportunity_loading_active
                        } else {
                            R.string.post_opportunity_loading_draft
                        }
                    ),
                    color = if (loadError == null) BizMuted else StatusError
                )
            }
        }
        return
    }

    key(editId, isEditingActive) {
        OpportunityForm(
            saveState = saveState,
            onSave = companyViewModel::saveOpportunityForm,
            onConsumeSave = companyViewModel::consumeOpportunityFormSave,
            draft = loadedDraft,
            isEditingActive = isEditingActive,
            editTitle = editTitle,
            onBack = onBack,
            onPublish = onPublish
        )
    }
}

@Composable
private fun OpportunityForm(
    saveState: OpportunityFormSaveState,
    onSave: (
        edited: OpportunityEntity?,
        isEditingActive: Boolean,
        title: String,
        category: String,
        workMode: String,
        budget: String,
        deadline: String,
        description: String,
        requirements: String,
        asDraft: Boolean
    ) -> Unit,
    onConsumeSave: (OpportunityFormSaveState) -> Unit,
    draft: OpportunityEntity?,
    isEditingActive: Boolean,
    editTitle: Int,
    onBack: () -> Unit,
    onPublish: () -> Unit
) {
    val context = LocalContext.current
    val isEditing = draft != null

    val originalDeadline = remember(draft) {
        draft?.deadline?.takeIf { it != 0L }?.let {
            Instant.ofEpochMilli(it)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()
                .toString()
        }.orEmpty()
    }

    var title by rememberSaveable { mutableStateOf(draft?.title.orEmpty()) }
    var category by rememberSaveable { mutableStateOf(draft?.category ?: "التصميم") }
    var description by rememberSaveable { mutableStateOf(draft?.description.orEmpty()) }
    var requirements by rememberSaveable { mutableStateOf(draft?.requirements.orEmpty()) }
    var workMode by rememberSaveable {
        mutableStateOf(
            when (draft?.workMode) {
                "ONSITE" -> "حضوري"
                "HYBRID" -> "هجين"
                else -> "عن بُعد"
            }
        )
    }
    val budgetPresets = listOf(1000.0 to 2000.0, 2000.0 to 5000.0, 5000.0 to 10000.0)
    val draftBudget = draft?.let { it.budgetMin to it.budgetMax }
    var selectedBudget by rememberSaveable { mutableStateOf(draftBudget ?: budgetPresets[1]) }
    var deadline by rememberSaveable { mutableStateOf(originalDeadline) }
    var errorMessage by remember { mutableStateOf<Int?>(null) }
    var successMessage by remember { mutableStateOf<Int?>(null) }
    val isSaving = saveState.isSaving
    val savingAsDraft = saveState.asDraft

    LaunchedEffect(saveState) {
        val result = saveState
        val saved = result.saved ?: return@LaunchedEffect
        if (!saved) {
            errorMessage = if (isEditing && !isEditingActive && !result.failedWithException) {
                R.string.post_opportunity_couldn_save_changes_draft
            } else {
                R.string.post_opportunity_couldn_save_opportunity_please
            }
        } else if (!isEditingActive && (isEditing || result.asDraft)) {
            successMessage = if (isEditing) {
                R.string.post_opportunity_draft_changes_saved
            } else {
                R.string.post_opportunity_opportunity_saved_as_draft
            }
        }
        onConsumeSave(result)
        if (saved && successMessage == null) onPublish()
    }

    LaunchedEffect(successMessage) {
        if (successMessage != null) {
            delay(1_500)
            onBack()
        }
    }

    fun saveOpportunity(asDraft: Boolean) {
        if (isSaving || successMessage != null) return

        errorMessage = when {
            title.isBlank() -> R.string.post_opportunity_please_enter_opportunity_title
            (isEditingActive || (!isEditing && !asDraft)) && description.isBlank() ->
                R.string.post_opportunity_please_write_opportunity_description
            else -> null
        }
        if (errorMessage != null) return

        val amounts = selectedBudget
        val budgetRange = "${amounts.first} - ${amounts.second} ر.س"

        val deadlineText = deadline.trim()
        val zone = ZoneId.systemDefault()
        val closingDay = try {
            deadlineText.takeIf { it.isNotEmpty() }?.let { LocalDate.parse(it) }
        } catch (_: DateTimeParseException) {
            errorMessage = R.string.post_opportunity_please_enter_closing_date
            return
        }

        if (!isEditing && !asDraft && closingDay?.isBefore(LocalDate.now(zone)) == true) {
            errorMessage = R.string.post_opportunity_application_deadline_entered_has
            return
        }

        val closingDate = when {
            draft != null && deadlineText == originalDeadline -> draft.deadline
            closingDay == null -> 0L
            else -> closingDay.atStartOfDay(zone).toInstant().toEpochMilli()
        }

        val edited = draft?.copy(
            title = title,
            category = category,
            description = description,
            requirements = requirements,
            requiredSkills = if (category == draft.category) {
                draft.requiredSkills
            } else {
                listOf(category)
            },
            workMode = when (workMode) {
                "حضوري" -> "ONSITE"
                "هجين" -> "HYBRID"
                else -> "REMOTE"
            },
            budgetMin = amounts.first,
            budgetMax = amounts.second,
            deadline = closingDate
        )
        onSave(
            edited,
            isEditingActive,
            title,
            category,
            workMode,
            budgetRange,
            deadlineText,
            description,
            requirements,
            asDraft
        )
    }

    Column {
        BizTopBar(
            title = stringResource(
                if (isEditing) editTitle else R.string.post_opportunity_post_opportunity
            ),
            onBack = { if (!isSaving) onBack() }
        )

        ScreenColumn(spacing = 14.dp) {
            BizTextField(
                label = stringResource(R.string.post_opportunity_opportunity_title),
                value = title,
                onValueChange = {
                    title = it
                    errorMessage = null
                },
                placeholder = stringResource(R.string.post_opportunity_e_g_brand_identity)
            )

            OpportunityDropdown(
                label = stringResource(R.string.post_opportunity_opportunity_field),
                value = category,
                options = SampleData.categories.drop(1),
                onSelected = { category = it }
            )

            BizTextField(
                label = stringResource(R.string.post_opportunity_opportunity_description),
                value = description,
                onValueChange = {
                    description = it
                    errorMessage = null
                },
                placeholder = stringResource(R.string.post_opportunity_explain_scope_work_expected),
                minLines = 4
            )

            BizTextField(
                label = stringResource(R.string.post_opportunity_requirements),
                value = requirements,
                onValueChange = { requirements = it },
                placeholder = stringResource(R.string.post_opportunity_required_skills_experience),
                minLines = 3
            )

            var budgetMenuExpanded by remember { mutableStateOf(false) }
            var showCustomRange by remember { mutableStateOf(false) }
            val customRangeLabel = stringResource(R.string.post_opportunity_custom_range)
            val budgetLabel = stringResource(R.string.post_opportunity_budget_range)
            val presetLabels = budgetPresets.map { budget -> opportunityBudgetLabel(budget) }
            val selectedBudgetLabel = opportunityBudgetLabel(selectedBudget)

            if (showCustomRange) {
                OpportunityCustomRangeDialog(
                    initialBudget = selectedBudget,
                    onDismiss = { showCustomRange = false },
                    onConfirm = { budget ->
                        selectedBudget = budget
                        errorMessage = null
                        showCustomRange = false
                    }
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(budgetLabel, style = MaterialTheme.typography.labelLarge)
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = selectedBudgetLabel,
                        onValueChange = {},
                        readOnly = true,
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                        trailingIcon = {
                            IconButton(onClick = { budgetMenuExpanded = true }) {
                                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = budgetLabel)
                            }
                        }
                    )

                    DropdownMenu(
                        expanded = budgetMenuExpanded,
                        onDismissRequest = { budgetMenuExpanded = false }
                    ) {
                        budgetPresets.forEachIndexed { index, budget ->
                            DropdownMenuItem(
                                text = { Text(presetLabels[index]) },
                                onClick = {
                                    selectedBudget = budget
                                    errorMessage = null
                                    budgetMenuExpanded = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(customRangeLabel) },
                            onClick = {
                                budgetMenuExpanded = false
                                showCustomRange = true
                            }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OpportunityDropdown(
                    label = stringResource(R.string.post_opportunity_work_mode),
                    value = workMode,
                    options = listOf("عن بُعد", "حضوري", "هجين"),
                    onSelected = { workMode = it },
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.post_opportunity_application_deadline),
                    style = MaterialTheme.typography.labelLarge
                )
                val calendarLabel = stringResource(R.string.post_opportunity_choose_deadline)
                OutlinedTextField(
                    value = deadline,
                    onValueChange = {
                        deadline = it
                        errorMessage = null
                    },
                    placeholder = { Text("\u20662026-12-15\u2069") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(
                            enabled = !isSaving,
                            onClick = {
                                val initialDate = try {
                                    LocalDate.parse(deadline.trim())
                                } catch (_: DateTimeParseException) {
                                    LocalDate.now()
                                }

                                DatePickerDialog(
                                    context,
                                    { _, year, month, day ->
                                        deadline = LocalDate.of(year, month + 1, day).toString()
                                        errorMessage = null
                                    },
                                    initialDate.year,
                                    initialDate.monthValue - 1,
                                    initialDate.dayOfMonth
                                ).show()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DateRange,
                                contentDescription = calendarLabel
                            )
                        }
                    }
                )
            }

            errorMessage?.let { message ->
                OpportunityFeedback(
                    message = stringResource(message),
                    textColor = StatusError,
                    backgroundColor = Color(0xFFFFF0F0)
                )
            }

            Spacer(Modifier.height(8.dp))

            if (isEditing) {
                if (successMessage == null) {
                    PrimaryButton(
                        text = if (isSaving) stringResource(R.string.post_opportunity_saving) else stringResource(R.string.post_opportunity_save_changes),
                        onClick = { saveOpportunity(asDraft = true) },
                        enabled = !isSaving
                    )
                }
            } else {
                PrimaryButton(
                    text = if (isSaving && !savingAsDraft) stringResource(R.string.post_opportunity_publishing) else stringResource(R.string.post_opportunity_publish_opportunity),
                    onClick = { saveOpportunity(asDraft = false) },
                    enabled = !isSaving && successMessage == null
                )

                if (successMessage == null) {
                    SecondaryButton(
                        text = if (isSaving && savingAsDraft) stringResource(R.string.post_opportunity_saving) else stringResource(R.string.post_opportunity_save_as_draft),
                        onClick = { saveOpportunity(asDraft = true) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            successMessage?.let { message ->
                OpportunityFeedback(
                    message = stringResource(message),
                    textColor = StatusSuccess,
                    backgroundColor = Color(0xFFF0FDF4)
                )
            }
        }
    }
}

@Composable
private fun OpportunityFeedback(
    message: String,
    textColor: Color,
    backgroundColor: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = textColor,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun OpportunityDropdown(
    label: String,
    value: String,
    options: List<String>,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val optionLabels = options.map { option -> opportunityOptionLabel(option) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge)

        Box(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(Color.White, shape)
                    .border(1.dp, BizBorder, shape)
                    .clickable { expanded = true }
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    tint = BizMuted
                )
                Spacer(Modifier.weight(1f))
                Text(opportunityOptionLabel(value), fontSize = 13.sp)
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                options.forEachIndexed { index, option ->
                    DropdownMenuItem(
                        text = { Text(optionLabels[index]) },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun opportunityOptionLabel(value: String): String {
    return when (value) {
        "التصميم" -> stringResource(R.string.post_opportunity_design)
        "التقنية" -> stringResource(R.string.post_opportunity_technology)
        "التسويق" -> stringResource(R.string.post_opportunity_marketing)
        "التصوير" -> stringResource(R.string.post_opportunity_photography)
        "عن بُعد" -> stringResource(R.string.post_opportunity_remote)
        "حضوري" -> stringResource(R.string.post_opportunity_site)
        "هجين" -> stringResource(R.string.post_opportunity_hybrid)
        else -> {
            val amounts = value.removeSuffix(" ر.س").split(" - ", limit = 2)
            if (value.endsWith(" ر.س") && amounts.size == 2) {
                stringResource(R.string.post_opportunity_sar, amounts[0], amounts[1])
            } else {
                value
            }
        }
    }
}

private fun parseOpportunityBudget(input: String): Double? {
    val normalized = input.trim().map { character ->
        when (character) {
            '.', ',', '٫' -> '.'
            else -> character.digitToIntOrNull()?.digitToChar() ?: character
        }
    }.joinToString("")

    if (!normalized.matches(Regex("[0-9]+(\\.[0-9]+)?"))) return null
    return normalized.toDoubleOrNull()?.takeIf { it.isFinite() }
}

@Composable
private fun opportunityBudgetLabel(budget: Pair<Double, Double>): String {
    val formatter = NumberFormat.getNumberInstance(Locale.US)
    return stringResource(
        R.string.post_opportunity_sar,
        formatter.format(budget.first),
        formatter.format(budget.second)
    )
}

@Composable
private fun OpportunityCustomRangeDialog(
    initialBudget: Pair<Double, Double>,
    onDismiss: () -> Unit,
    onConfirm: (Pair<Double, Double>) -> Unit
) {
    var minimumText by remember { mutableStateOf(initialBudget.first.toString()) }
    var maximumText by remember { mutableStateOf(initialBudget.second.toString()) }
    var showError by remember { mutableStateOf(false) }
    val keyboard = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    val rangeTitle = stringResource(R.string.post_opportunity_custom_range)
    val minimumLabel = stringResource(R.string.post_opportunity_minimum_budget)
    val maximumLabel = stringResource(R.string.post_opportunity_maximum_budget)
    val validationLabel = stringResource(R.string.post_opportunity_invalid_budget_range)
    val confirmLabel = stringResource(R.string.post_opportunity_confirm_custom_range)
    val cancelLabel = stringResource(R.string.company_profile_cancel)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(rangeTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = minimumText,
                    onValueChange = {
                        minimumText = it
                        showError = false
                    },
                    label = { Text(minimumLabel) },
                    keyboardOptions = keyboard,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maximumText,
                    onValueChange = {
                        maximumText = it
                        showError = false
                    },
                    label = { Text(maximumLabel) },
                    keyboardOptions = keyboard,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (showError) {
                    Text(
                        text = validationLabel,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val minimum = parseOpportunityBudget(minimumText)
                val maximum = parseOpportunityBudget(maximumText)
                if (minimum == null || maximum == null || minimum <= 0 || maximum < minimum) {
                    showError = true
                } else {
                    onConfirm(minimum to maximum)
                }
            }) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(cancelLabel)
            }
        }
    )
}