// Screen 29 — Order Details · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.data.repository.SampleData
import com.bizconnect.domain.model.Order
import com.bizconnect.domain.model.RequestStatus
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.components.displayName
import com.bizconnect.ui.theme.BizBorder
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

@Composable
fun OrderDetailsRoute(
    orderCode: String,
    onBack: () -> Unit,
    onRate: (Long) -> Unit,
    viewModel: OrderDetailsViewModel = viewModel(
        key = orderCode,
        factory = OrderDetailsViewModel.factory(orderCode)
    )
) {
    val order by viewModel.uiState.collectAsStateWithLifecycle()

    OrderDetailsScreen(
        order = order,
        onBack = onBack,
        onRate = onRate
    )
}

// Keeps the existing navigation compatible.
@Composable
fun OrderDetailsScreen(
    orderCode: String,
    onBack: () -> Unit,
    onRate: (Long) -> Unit
) {
    OrderDetailsRoute(
        orderCode = orderCode,
        onBack = onBack,
        onRate = onRate
    )
}

@Composable
fun OrderDetailsScreen(
    order: Order?,
    onBack: () -> Unit,
    onRate: (Long) -> Unit
) {
    if (order == null) {
        Column(Modifier.fillMaxSize()) {
            BizTopBar(
                title = stringResource(
                    R.string.order_details_order_details
                ),
                onBack = onBack
            )
        }
        return
    }

    val primary = MaterialTheme.colorScheme.primary

    val cancelled = order.status == RequestStatus.CANCELLED

    val started = order.status in listOf(
        RequestStatus.IN_PROGRESS,
        RequestStatus.DELIVERED,
        RequestStatus.COMPLETED
    )

    val delivered = order.status in listOf(
        RequestStatus.DELIVERED,
        RequestStatus.COMPLETED
    )

    var showMessage by rememberSaveable {
        mutableStateOf(false)
    }

    Column(Modifier.fillMaxSize()) {

        BizTopBar(
            title = stringResource(
                R.string.order_details_order_details
            ),
            onBack = onBack
        )

        ScreenColumn {

            BizCard(Modifier.fillMaxWidth()) {

                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .background(
                                    primary.copy(alpha = 0.09f),
                                    RoundedCornerShape(18.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = stringResource(
                                    R.string.order_details_service_provider
                                ),
                                tint = primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = stringResource(
                                    R.string.order_details_order,
                                    order.code
                                ),
                                color = BizMuted,
                                fontSize = 12.sp
                            )

                            Text(
                                text = order.service,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = order.providerName,
                                color = BizMuted,
                                fontSize = 13.sp
                            )
                        }

                        StatusBadge(
                            order.status.displayName(),
                            order.status.color()
                        )
                    }

                    HorizontalDivider(
                        color = BizBorder.copy(alpha = 0.5f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(
                                    R.string.order_details_order_amount
                                ),
                                color = BizMuted,
                                fontSize = 13.sp
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                stringResource(
                                    R.string.order_details_sar,
                                    order.price.toString()
                                ),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                        }

                        Column(Modifier.weight(1f)) {
                            Text(
                                stringResource(
                                    R.string.order_details_delivery_date
                                ),
                                color = BizMuted,
                                fontSize = 13.sp
                            )

                            Spacer(Modifier.height(5.dp))

                            Text(
                                order.deliveryDate,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            Text(
                text = stringResource(
                    R.string.order_details_order_status
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )

            BizCard(Modifier.fillMaxWidth()) {

                Column {

                    OrderTimelineStep(
                        title = stringResource(
                            R.string.order_details_order_received
                        ),
                        subtitle = stringResource(
                            R.string.order_details_service_request_was_registered
                        ),
                        completed = !cancelled,
                        last = false
                    )

                    OrderTimelineStep(
                        title = stringResource(
                            if (order.paid)
                                R.string.order_details_payment_confirmed
                            else
                                R.string.order_details_waiting_payment
                        ),
                        subtitle = stringResource(
                            if (order.paid)
                                R.string.order_details_paid_successfully
                            else
                                R.string.order_details_payment_not_confirmed
                        ),
                        completed = order.paid,
                        last = false
                    )

                    OrderTimelineStep(
                        title = stringResource(
                            R.string.order_details_progress
                        ),
                        subtitle = stringResource(
                            if (started)
                                R.string.order_details_provider_has_started_working
                            else
                                R.string.order_details_waiting_start
                        ),
                        completed = started,
                        last = false
                    )

                    OrderTimelineStep(
                        title = stringResource(
                            R.string.order_details_delivery_review
                        ),
                        subtitle = stringResource(
                            R.string.order_details_expected,
                            order.deliveryDate
                        ),
                        completed = delivered,
                        last = true
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    onClick = { showMessage = true },
                    enabled = !cancelled,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.order_details_message_provider
                        ),
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = { onRate(order.providerId) },
                    enabled = delivered && order.providerId > 0L,
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    contentPadding = PaddingValues(horizontal = 6.dp)
                ) {
                    Text(
                        text = stringResource(
                            R.string.order_details_rate_after_delivery
                        ),
                        fontSize = 12.sp
                    )
                }
            }

            if (!delivered && !cancelled) {
                Text(
                    text = stringResource(
                        R.string.order_details_can_rate_service_after
                    ),
                    color = BizMuted,
                    fontSize = 12.sp
                )
            }
        }
    }

    if (showMessage) {
        AlertDialog(
            onDismissRequest = { showMessage = false },
            title = {
                Text(
                    stringResource(
                        R.string.order_details_message_provider
                    )
                )
            },
            text = {
                Text(
                    stringResource(
                        R.string.order_details_messaging_will_available_next
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = { showMessage = false }
                ) {
                    Text(
                        stringResource(
                            R.string.order_details_ok
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun OrderTimelineStep(
    title: String,
    subtitle: String,
    completed: Boolean,
    last: Boolean
) {
    val primary = MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(
                        if (completed) primary
                        else Color.Transparent,
                        CircleShape
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (completed) primary else BizBorder,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                if (completed) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(
                            R.string.order_details_done
                        ),
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(BizBorder, CircleShape)
                    )
                }
            }

            if (!last) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(42.dp)
                        .background(
                            if (completed) primary else BizBorder
                        )
                )
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(top = 3.dp, bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {

            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp
            )

            Text(
                text = subtitle,
                color = BizMuted,
                fontSize = 12.sp
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun OrderDetailsPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        OrderDetailsScreen(
            order = SampleData.orders.firstOrNull(),
            onBack = {},
            onRate = {}
        )
    }
}