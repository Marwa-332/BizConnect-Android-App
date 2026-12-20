// Screen 25 — Booking / Request Service · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role
import java.text.DateFormat
import java.util.Calendar
import java.util.Date

@Composable
fun BookingScreen(
    providerId: Long,
    onBack: () -> Unit,
    onContinue: (BookingDraft) -> Unit
) {
    BookingRoute(
        providerId = providerId,
        onBack = onBack,
        onContinue = onContinue
    )
}

@Composable
fun BookingRoute(
    providerId: Long,
    onBack: () -> Unit,
    onContinue: (BookingDraft) -> Unit
) {
    val vm: BookingViewModel = viewModel(
        key = "booking_$providerId",
        factory = BookingViewModel.factory(providerId)
    )

    val state by vm.uiState.collectAsState()
    val provider = state.provider

    when {
        state.isLoading -> {
            Column(Modifier.fillMaxSize()) {
                BizTopBar(
                    title = stringResource(
                        R.string.booking_service_request_details
                    ),
                    onBack = onBack
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }

        state.hasError || provider == null ||
                state.basicPackage == null -> {
            Column(Modifier.fillMaxSize()) {
                BizTopBar(
                    title = stringResource(
                        R.string.booking_service_request_details
                    ),
                    onBack = onBack
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        stringResource(
                            if (state.hasError || provider == null)
                                R.string.provider_details_not_found
                            else
                                R.string.provider_details_no_package
                        )
                    )
                }
            }
        }

        else -> {
            BookingContent(
                providerName = provider.name,
                providerSpecialty = provider.specialty,
                form = state.form,
                canContinue = state.canContinue,
                onDetailsChange = vm::updateDetails,
                onDateChange = vm::updateDate,
                onContactChange = vm::updateContact,
                onBack = onBack,
                onContinue = {
                    state.toDraft()?.let(onContinue)
                }
            )
        }
    }
}

@Composable
private fun contactLabel(
    method: BookingContactMethod
): String {
    return stringResource(
        when (method) {
            BookingContactMethod.APP_CHAT ->
                R.string.booking_app_chat

            BookingContactMethod.PHONE_CALL ->
                R.string.booking_phone_call

            BookingContactMethod.EMAIL ->
                R.string.booking_email
        }
    )
}

@Composable
private fun BookingContent(
    providerName: String,
    providerSpecialty: String,
    form: BookingFormState,
    canContinue: Boolean,
    onDetailsChange: (String) -> Unit,
    onDateChange: (Long) -> Unit,
    onContactChange: (BookingContactMethod) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit
) {
    val context = LocalContext.current
    val colors = MaterialTheme.colorScheme

    var expanded by remember {
        mutableStateOf(false)
    }

    val locale =
        context.resources.configuration.locales[0]

    val formattedDate = form.preferredDate?.let {
        DateFormat.getDateInstance(
            DateFormat.MEDIUM,
            locale
        ).format(Date(it))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        BizTopBar(
            title = stringResource(
                R.string.booking_service_request_details
            ),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(17.dp))

            // Provider card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colors.primaryContainer,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(14.dp),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .background(
                            colors.surface,
                            RoundedCornerShape(15.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Person,
                        contentDescription = stringResource(
                            R.string.booking_service_provider
                        ),
                        tint = colors.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column {
                    Text(
                        providerName,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onPrimaryContainer
                    )

                    Spacer(Modifier.height(5.dp))

                    Text(
                        providerSpecialty,
                        fontSize = 12.sp,
                        color = colors.onPrimaryContainer
                            .copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            // Request details
            Text(
                stringResource(
                    R.string.booking_what_do_need
                ),
                fontSize = 16.sp,
                color = colors.onSurface
            )

            Spacer(Modifier.height(10.dp))

            OutlinedTextField(
                value = form.details,
                onValueChange = onDetailsChange,
                placeholder = {
                    Text(
                        stringResource(
                            R.string.booking_describe_request_result_want
                        ),
                        fontSize = 14.sp,
                        color = colors.onSurfaceVariant
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(138.dp),
                shape = RoundedCornerShape(18.dp),
                textStyle = LocalTextStyle.current.copy(
                    textAlign = TextAlign.Start,
                    fontSize = 15.sp
                ),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.primary,
                    unfocusedBorderColor = colors.outline,
                    focusedContainerColor = colors.surface,
                    unfocusedContainerColor = colors.surface,
                    cursorColor = colors.primary
                )
            )

            Spacer(Modifier.height(25.dp))

            // Delivery date
            Text(
                stringResource(
                    R.string.booking_preferred_delivery_date
                ),
                fontSize = 16.sp,
                color = colors.onSurface
            )

            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(
                        colors.surface,
                        RoundedCornerShape(17.dp)
                    )
                    .border(
                        1.dp,
                        colors.outline,
                        RoundedCornerShape(17.dp)
                    )
                    .clickable {
                        val calendar = Calendar.getInstance()

                        form.preferredDate?.let {
                            calendar.timeInMillis = it
                        }

                        val picker = DatePickerDialog(
                            context,
                            { _, year, month, day ->
                                val selected =
                                    Calendar.getInstance().apply {
                                        clear()
                                        set(year, month, day)
                                    }

                                onDateChange(
                                    selected.timeInMillis
                                )
                            },
                            calendar.get(Calendar.YEAR),
                            calendar.get(Calendar.MONTH),
                            calendar.get(Calendar.DAY_OF_MONTH)
                        )

                        val today =
                            Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, 0)
                                set(Calendar.MINUTE, 0)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }

                        picker.datePicker.minDate =
                            today.timeInMillis

                        picker.show()
                    }
                    .padding(horizontal = 18.dp),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {
                Icon(
                    Icons.Filled.DateRange,
                    contentDescription = stringResource(
                        R.string.booking_choose_date
                    ),
                    tint = colors.onSurface,
                    modifier = Modifier.size(20.dp)
                )

                Text(
                    formattedDate ?: stringResource(
                        R.string.booking_choose_date
                    ),
                    fontSize = 15.sp,
                    color = colors.onSurface
                )
            }

            Spacer(Modifier.height(22.dp))

            // Contact method
            Text(
                stringResource(
                    R.string.booking_contact_method
                ),
                fontSize = 16.sp,
                color = colors.onSurface
            )

            Spacer(Modifier.height(10.dp))

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .background(
                            colors.surface,
                            RoundedCornerShape(17.dp)
                        )
                        .border(
                            1.dp,
                            colors.outline,
                            RoundedCornerShape(17.dp)
                        )
                        .clickable { expanded = true }
                        .padding(horizontal = 16.dp),
                    verticalAlignment =
                        Alignment.CenterVertically,
                    horizontalArrangement =
                        Arrangement.SpaceBetween
                ) {
                    Text(
                        contactLabel(form.contactMethod),
                        fontSize = 15.sp,
                        color = colors.onSurface
                    )

                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(
                            R.string.booking_contact_method
                        ),
                        tint = colors.onSurface
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = {
                        expanded = false
                    },
                    modifier = Modifier.background(
                        colors.surface
                    )
                ) {
                    BookingContactMethod.values().forEach {
                            option ->

                        DropdownMenuItem(
                            text = {
                                Text(
                                    contactLabel(option),
                                    color = colors.onSurface
                                )
                            },
                            onClick = {
                                onContactChange(option)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(22.dp))

            // Payment notice
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colors.primaryContainer,
                        RoundedCornerShape(20.dp)
                    )
                    .padding(
                        horizontal = 16.dp,
                        vertical = 19.dp
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    stringResource(
                        R.string.booking_amount_only_transferred_provider
                    ),
                    fontSize = 13.sp,
                    color = colors.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    lineHeight = 22.sp
                )
            }

            Spacer(Modifier.height(20.dp))

            // Continue to payment
            Button(
                onClick = onContinue,
                enabled = canContinue,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        if (canContinue) 8.dp else 0.dp,
                        RoundedCornerShape(18.dp)
                    ),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    disabledContainerColor =
                        colors.primary.copy(alpha = 0.4f),
                    disabledContentColor =
                        colors.onPrimary.copy(alpha = 0.7f)
                )
            ) {
                Text(
                    stringResource(
                        R.string.booking_continue_payment
                    ),
                    fontSize = 16.sp
                )
            }

            Spacer(Modifier.height(30.dp))
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun BookingPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        BookingContent(
            providerName = "Noura Al Salem",
            providerSpecialty = "Graphic Design",
            form = BookingFormState(),
            canContinue = false,
            onDetailsChange = {},
            onDateChange = {},
            onContactChange = {},
            onBack = {},
            onContinue = {}
        )
    }
}
