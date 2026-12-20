// Screen 27 — Request Confirmed · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.data.repository.SampleData
import com.bizconnect.domain.model.Order
import com.bizconnect.ui.components.BigIconCircle
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.components.displayName
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role


@Composable
fun RequestConfirmedRoute(
    orderCode: String,
    onOrders: () -> Unit,
    onHome: () -> Unit,
    viewModel: RequestConfirmedViewModel = viewModel(
        key = orderCode,
        factory = RequestConfirmedViewModel.factory(orderCode)
    )
) {
    val order by viewModel.uiState.collectAsStateWithLifecycle()

    RequestConfirmedScreen(
        order = order,
        onOrders = onOrders,
        onHome = onHome
    )
}

@Composable
fun RequestConfirmedScreen(
    providerId: Long,
    onOrders: () -> Unit,
    onHome: () -> Unit,
    orderCode: String? = null
) {
    if (!orderCode.isNullOrBlank()) {
        RequestConfirmedRoute(
            orderCode = orderCode,
            onOrders = onOrders,
            onHome = onHome
        )
    } else {
        RequestConfirmedScreen(
            order = null,
            onOrders = onOrders,
            onHome = onHome
        )
    }
}

@Composable
fun RequestConfirmedScreen(
    order: Order?,
    onOrders: () -> Unit,
    onHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(
            20.dp,
            Alignment.CenterVertically
        )
    ) {
        if (order != null && order.paid) {
            BigIconCircle(Icons.Filled.Check)

            Text(
                text = stringResource(
                    R.string.request_confirmed_payment_done_order_confirmed
                ),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(
                    R.string.request_confirmed_order_details_were_sent,
                    order.providerName
                ),
                color = BizMuted,
                fontSize = 14.sp,
                lineHeight = 25.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            BizCard(Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.request_confirmed_transaction_no_pay_2048,
                            order.code
                        ),
                        color = BizMuted,
                        fontSize = 12.sp
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.request_confirmed_amount_paid
                            ),
                            fontSize = 14.sp
                        )

                        Text(
                            text = stringResource(
                                R.string.request_confirmed_sar,
                                order.price.toString()
                            ),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(
                                R.string.request_confirmed_order_status
                            ),
                            fontSize = 14.sp
                        )

                        StatusBadge(
                            order.status.displayName(),
                            order.status.color()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        PrimaryButton(
            stringResource(
                R.string.request_confirmed_track_my_applications
            ),
            onClick = onOrders
        )

        TextButton(onClick = onHome) {
            Text(
                text = stringResource(
                    R.string.request_confirmed_back_home
                ),
                color = MaterialTheme.colorScheme.primary,
                fontSize = 16.sp
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun RequestConfirmedPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        RequestConfirmedScreen(
            order = SampleData.orders.firstOrNull { it.paid },
            onOrders = {},
            onHome = {}
        )
    }
}