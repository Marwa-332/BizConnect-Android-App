// Screen 26 — Checkout · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.domain.usecase.PriceCalculator
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

@Composable
fun CheckoutScreen(
    draft: BookingDraft,
    onBack: () -> Unit,
    onPay: (String) -> Unit
) {
    CheckoutRoute(
        draft = draft,
        onBack = onBack,
        onPay = onPay
    )
}

@Composable
fun CheckoutRoute(
    draft: BookingDraft,
    onBack: () -> Unit,
    onPay: (String) -> Unit
) {
    val vm: CheckoutViewModel = viewModel(
        key = "checkout_${draft.providerId}",
        factory = CheckoutViewModel.factory(draft)
    )

    val state by vm.uiState.collectAsState()
    val provider = state.provider
    val basicPackage = state.basicPackage
    val quote = state.quote

    val currentOnPay by rememberUpdatedState(onPay)

    LaunchedEffect(state.payment.orderCode) {
        state.payment.orderCode?.let {
            currentOnPay(it)
        }
    }

    BackHandler(
        enabled = state.payment.isSubmitting
    ) {}

    when {
        state.isLoading -> {
            Column(Modifier.fillMaxSize()) {
                BizTopBar(
                    title = stringResource(
                        R.string.checkout_review_pay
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

        state.hasError ||
                provider == null ||
                basicPackage == null ||
                quote == null -> {
            Column(Modifier.fillMaxSize()) {
                BizTopBar(
                    title = stringResource(
                        R.string.checkout_review_pay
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
            CheckoutContent(
                providerName = provider.name,
                packageTitle = basicPackage.title,
                price = quote.price,
                fee = quote.fee,
                vat = quote.vat,
                total = quote.total,
                method = state.payment.method,
                isSubmitting = state.payment.isSubmitting,
                hasError = state.payment.hasError,
                canPay = state.canPay,
                onMethodChange = vm::selectPaymentMethod,
                onBack = {
                    if (!state.payment.isSubmitting &&
                        state.payment.orderCode == null
                    ) {
                        onBack()
                    }
                },
                onPay = vm::placeOrder
            )
        }
    }
}

@Composable
private fun paymentLabel(
    method: CheckoutPaymentMethod
): String {
    return when (method) {
        CheckoutPaymentMethod.MADA ->
            stringResource(R.string.checkout_mada_card)

        CheckoutPaymentMethod.CREDIT_CARD ->
            stringResource(R.string.checkout_credit_card)

        CheckoutPaymentMethod.APPLE_PAY ->
            "Apple Pay"

        CheckoutPaymentMethod.BANK_TRANSFER ->
            stringResource(R.string.checkout_bank_transfer)
    }
}

@Composable
private fun CheckoutContent(
    providerName: String,
    packageTitle: String,
    price: Int,
    fee: Int,
    vat: Int,
    total: Int,
    method: CheckoutPaymentMethod,
    isSubmitting: Boolean,
    hasError: Boolean,
    canPay: Boolean,
    onMethodChange: (CheckoutPaymentMethod) -> Unit,
    onBack: () -> Unit,
    onPay: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    var showMethods by rememberSaveable {
        mutableStateOf(false)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
    ) {
        BizTopBar(
            title = stringResource(
                R.string.checkout_review_pay
            ),
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement =
                Arrangement.spacedBy(22.dp)
        ) {
            // Selected service
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colors.surface,
                        RoundedCornerShape(26.dp)
                    )
                    .border(
                        1.dp,
                        colors.outline.copy(alpha = 0.4f),
                        RoundedCornerShape(26.dp)
                    )
                    .padding(16.dp),
                verticalAlignment =
                    Alignment.CenterVertically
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
                        Icons.Outlined.Person,
                        contentDescription = null,
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(27.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        stringResource(
                            R.string.checkout_selected_service
                        ),
                        color = colors.onSurfaceVariant,
                        fontSize = 11.sp
                    )

                    Text(
                        packageTitle,
                        color = colors.onSurface,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Text(
                        providerName,
                        color = colors.onSurfaceVariant,
                        fontSize = 13.sp
                    )
                }
            }

            // Payment method
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(
                            R.string.checkout_payment_method
                        ),
                        fontSize = 19.sp,
                        color = colors.onSurface
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        stringResource(
                            R.string.checkout_change
                        ),
                        color = colors.primary,
                        fontSize = 15.sp,
                        modifier = Modifier.clickable(
                            enabled = canPay
                        ) {
                            showMethods = true
                        }
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            colors.surface,
                            RoundedCornerShape(18.dp)
                        )
                        .border(
                            2.dp,
                            colors.primary,
                            RoundedCornerShape(18.dp)
                        )
                        .clickable(enabled = canPay) {
                            showMethods = true
                        }
                        .padding(18.dp),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp, 42.dp)
                            .background(
                                colors.primary,
                                RoundedCornerShape(10.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            when (method) {
                                CheckoutPaymentMethod.MADA ->
                                    stringResource(
                                        R.string.checkout_mada
                                    )

                                CheckoutPaymentMethod.CREDIT_CARD ->
                                    "CARD"

                                CheckoutPaymentMethod.APPLE_PAY ->
                                    "Pay"

                                CheckoutPaymentMethod.BANK_TRANSFER ->
                                    stringResource(
                                        R.string.checkout_bank
                                    )
                            },
                            color = colors.onPrimary,
                            fontSize = 12.sp
                        )
                    }

                    Spacer(Modifier.width(12.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement =
                            Arrangement.spacedBy(5.dp)
                    ) {
                        Text(
                            paymentLabel(method),
                            color = colors.onSurface,
                            fontSize = 16.sp
                        )

                        Text(
                            stringResource(
                                R.string.checkout_selected_payment_method
                            ),
                            color = colors.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    }

                    Icon(
                        Icons.Filled.Check,
                        contentDescription = stringResource(
                            R.string.checkout_selected
                        ),
                        tint = colors.primary,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }

            // Payment summary
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        colors.surface,
                        RoundedCornerShape(28.dp)
                    )
                    .padding(20.dp),
                verticalArrangement =
                    Arrangement.spacedBy(15.dp)
            ) {
                Text(
                    stringResource(
                        R.string.checkout_payment_summary
                    ),
                    fontSize = 20.sp,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Medium
                )

                CheckoutPriceRow(
                    stringResource(
                        R.string.checkout_service_price
                    ),
                    price
                )

                CheckoutPriceRow(
                    stringResource(
                        R.string.checkout_platform_fee
                    ),
                    fee
                )

                CheckoutPriceRow(
                    stringResource(
                        R.string.checkout_vat
                    ),
                    vat
                )

                HorizontalDivider(
                    color = colors.outline,
                    thickness = 1.dp
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        stringResource(
                            R.string.checkout_total
                        ),
                        color = colors.onSurface,
                        fontSize = 19.sp
                    )

                    Spacer(Modifier.weight(1f))

                    Text(
                        stringResource(
                            R.string.checkout_sar,
                            total.toString()
                        ),
                        color = colors.primary,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Payment protection note
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.Check,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(17.dp)
                )

                Spacer(Modifier.width(8.dp))

                Text(
                    stringResource(
                        R.string.checkout_payment_model_bizconnect_holds
                    ),
                    color = colors.onSurfaceVariant,
                    fontSize = 11.sp,
                    lineHeight = 19.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            // Demo payment notice
            Text(
                stringResource(
                    R.string.checkout_demo_payment
                ),
                color = colors.onSurfaceVariant,
                fontSize = 12.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            if (hasError) {
                Text(
                    stringResource(
                        R.string.checkout_order_error
                    ),
                    color = colors.error,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Pay button
            Button(
                onClick = onPay,
                enabled = canPay,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(
                        if (canPay) 8.dp else 0.dp,
                        RoundedCornerShape(18.dp)
                    ),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(
                            R.string.checkout_pay_confirm_order
                        ),
                        fontSize = 17.sp
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }

    // Change payment method dialog
    if (showMethods && canPay) {
        AlertDialog(
            onDismissRequest = {
                showMethods = false
            },
            containerColor = colors.surface,
            title = {
                Text(
                    stringResource(
                        R.string.checkout_choose_payment_method
                    ),
                    color = colors.onSurface
                )
            },
            text = {
                Column {
                    CheckoutPaymentMethod.values().forEach {
                            item ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onMethodChange(item)
                                    showMethods = false
                                },
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = method == item,
                                onClick = {
                                    onMethodChange(item)
                                    showMethods = false
                                },
                                colors =
                                    RadioButtonDefaults.colors(
                                        selectedColor = colors.primary
                                    )
                            )

                            Text(
                                paymentLabel(item),
                                color = colors.onSurface
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showMethods = false
                    }
                ) {
                    Text(
                        stringResource(
                            R.string.checkout_close
                        ),
                        color = colors.primary
                    )
                }
            }
        )
    }
}

@Composable
private fun CheckoutPriceRow(
    label: String,
    value: Int
) {
    val colors = MaterialTheme.colorScheme

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment =
            Alignment.CenterVertically
    ) {
        Text(
            label,
            fontSize = 15.sp,
            color = colors.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )

        Text(
            stringResource(
                R.string.checkout_sar,
                value.toString()
            ),
            fontSize = 15.sp,
            color = colors.onSurfaceVariant,
            textAlign = TextAlign.End
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun CheckoutPreview() {
    val quote = PriceCalculator.quote(450)

    BizConnectTheme(role = Role.SEEKER) {
        CheckoutContent(
            providerName = "Noura Al Salem",
            packageTitle = "Basic Package",
            price = quote.price,
            fee = quote.fee,
            vat = quote.vat,
            total = quote.total,
            method = CheckoutPaymentMethod.MADA,
            isSubmitting = false,
            hasError = false,
            canPay = true,
            onMethodChange = {},
            onBack = {},
            onPay = {}
        )
    }
}
