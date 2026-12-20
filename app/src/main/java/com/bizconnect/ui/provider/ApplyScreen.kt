// Screen 14 — Apply for Opportunity · Owner: Lubna Alamri
package com.bizconnect.ui.provider

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.BizTextField
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.InitialAvatar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.providerImage
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusInfo

/** Owns the state: gets it from the ViewModel, sends user events back to it. */
@Composable
fun ApplyRoute(
    opportunityId: Long,
    onBack: () -> Unit,
    onPortfolio: () -> Unit,
    onSubmit: () -> Unit,
    viewModel: ApplyViewModel = viewModel(
        key = "apply_$opportunityId",
        factory = ApplyViewModel.factory(opportunityId)
    )
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // The ViewModel says the application was saved; the NavHost does the navigation.
    LaunchedEffect(state.submitted) {
        if (state.submitted) onSubmit()
    }

    ApplyScreen(state = state, onEvent = viewModel::onEvent, onBack = onBack, onPortfolio = onPortfolio)
}

/** Stateless: draws what the state says. */
@Composable
fun ApplyScreen(state: ApplyUiState, onEvent: (ApplyEvent) -> Unit, onBack: () -> Unit, onPortfolio: () -> Unit) {
    Column {
        BizTopBar(title = stringResource(R.string.apply_apply_opportunity), onBack = onBack)
        val o = state.opportunity
        if (o == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@Column
        }

        ScreenColumn {
            // Opportunity summary
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(22.dp))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                InitialAvatar(o.organization, size = 48.dp, background = Color(0xFFF2E9DC))
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(o.title, style = MaterialTheme.typography.titleSmall)
                    Text(o.organization, fontSize = 12.sp, color = BizMuted)
                }
            }

            if (state.alreadyApplied) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Decorative: the sentence next to it says everything.
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = StatusInfo, modifier = Modifier.padding(end = 6.dp))
                    Text(stringResource(R.string.apply_already_applied_opportunity_new), fontSize = 12.sp, color = StatusInfo)
                }
            }

            Column {
                BizTextField(
                    stringResource(R.string.apply_cover_letter), state.letter,
                    { onEvent(ApplyEvent.LetterChanged(it)) },
                    placeholder = stringResource(R.string.apply_introduce_yourself_explain_why), minLines = 5
                )
                if (state.triedSubmit && state.letterError) {
                    ErrorText(stringResource(R.string.apply_write_message_at_least, MIN_LETTER_LENGTH))
                }
            }

            Column {
                BizTextField(
                    stringResource(R.string.apply_price_offer_sar), state.price,
                    { onEvent(ApplyEvent.PriceChanged(it)) },
                    placeholder = "2800", keyboardType = KeyboardType.Number
                )
                if (state.triedSubmit && state.priceError) {
                    ErrorText(stringResource(R.string.apply_enter_amount_greater_than))
                } else {
                    Text(
                        stringResource(R.string.apply_opportunity_budget, o.budget),
                        fontSize = 12.sp, color = BizMuted, modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            DurationField(state.days) { onEvent(ApplyEvent.DaysSelected(it)) }

            // Portfolio preview: the first three works saved in the database
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.apply_portfolio), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                    TextButton(onClick = onPortfolio) { Text(stringResource(R.string.apply_edit), color = MaterialTheme.colorScheme.primary) }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.portfolio.take(3).forEach { work ->
                        Image(
                            painter = painterResource(providerImage(work.imageKey)),
                            contentDescription = work.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.1f)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    }
                }
            }

            // Confirmation (the whole row is clickable)
            val confirmError = state.triedSubmit && !state.confirmed
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { onEvent(ApplyEvent.ConfirmToggled) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = state.confirmed,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = if (confirmError) StatusError else BizMuted
                    ),
                    modifier = Modifier.padding(10.dp)
                )
                Text(
                    stringResource(R.string.apply_i_confirm_information_correct),
                    fontSize = 13.sp,
                    color = if (confirmError) StatusError else BizMuted
                )
            }

            if (state.submitFailed) ErrorText(stringResource(R.string.apply_submit_failed))
            PrimaryButton(
                stringResource(R.string.apply_send_application),
                onClick = { onEvent(ApplyEvent.SubmitClicked) },
                enabled = !state.isSubmitting
            )
        }
    }
}

@Composable
private fun ErrorText(text: String) {
    Text(text, fontSize = 12.sp, color = StatusError, modifier = Modifier.padding(top = 4.dp))
}

/** "Expected delivery time" dropdown, same look as the other fields. */
@Composable
private fun DurationField(days: Int, onSelected: (Int) -> Unit) {
    var expanded by remember { mutableStateOf(false) } // only the open/closed menu: UI detail, not app state
    val shape = RoundedCornerShape(16.dp)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(stringResource(R.string.apply_expected_delivery_time), style = MaterialTheme.typography.labelLarge)
        Box(Modifier.fillMaxWidth()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .background(Color.White, shape)
                    .border(1.dp, BizBorder, shape)
                    .clip(shape)
                    .clickable { expanded = true }
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(daysLabel(days), modifier = Modifier.weight(1f))
                // Decorative: the whole row opens the menu and its text already names the field.
                Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, tint = BizMuted)
            }
            DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DURATION_OPTIONS.forEach { d ->
                    DropdownMenuItem(
                        text = { Text(daysLabel(d)) },
                        onClick = {
                            onSelected(d)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

/** Arabic counting: 7 أيام، 10 أيام، 14 يومًا */
@Composable
private fun daysLabel(d: Int): String =
    stringResource(if (d in 3..10) R.string.apply_days else R.string.apply_days_2, d)
