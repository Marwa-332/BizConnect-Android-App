// Screen 28 — My Orders · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.components.StatusBadge
import com.bizconnect.ui.components.displayName
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.StatusError
import com.bizconnect.ui.theme.StatusInfo
import com.bizconnect.ui.theme.StatusSuccess
import com.bizconnect.ui.theme.StatusWarning
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

fun RequestStatus.color() = when (this) {
    RequestStatus.RECEIVED -> StatusWarning
    RequestStatus.IN_PROGRESS -> StatusInfo
    RequestStatus.DELIVERED,
    RequestStatus.COMPLETED -> StatusSuccess
    RequestStatus.CANCELLED -> StatusError
}

@Composable
fun MyOrdersRoute(
    onOrder: (String) -> Unit,
    viewModel: MyOrdersViewModel = viewModel(
        factory = MyOrdersViewModel.Factory
    )
) {
    val orders by viewModel.uiState.collectAsStateWithLifecycle()

    MyOrdersScreen(
        orders = orders,
        onOrder = onOrder
    )
}

// Keeps the existing navigation compatible.
@Composable
fun MyOrdersScreen(onOrder: (String) -> Unit) {
    MyOrdersRoute(onOrder = onOrder)
}

@Composable
fun MyOrdersScreen(
    orders: List<Order>,
    onOrder: (String) -> Unit
) {
    ScreenColumn {

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = stringResource(
                R.string.my_orders_my_applications
            ),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = stringResource(
                R.string.my_orders_follow_services_booked_their
            ),
            color = BizMuted,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (orders.isEmpty()) {
            Text(
                text = stringResource(
                    R.string.my_orders_no_orders_here
                ),
                color = BizMuted
            )
        }

        orders.forEach { o ->

            BizCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOrder(o.code) }
            ) {

                Column(
                    modifier = Modifier.fillMaxWidth(),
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
                                    color = MaterialTheme.colorScheme.primary.copy(
                                        alpha = 0.09f
                                    ),
                                    shape = RoundedCornerShape(18.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = stringResource(
                                    R.string.my_orders_service_provider
                                ),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = o.service,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = o.providerName,
                                fontSize = 12.sp,
                                color = BizMuted
                            )
                        }

                        StatusBadge(
                            o.status.displayName(),
                            o.status.color()
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outline.copy(
                            alpha = 0.3f
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = stringResource(
                                    R.string.my_orders_payment
                                ),
                                fontSize = 13.sp,
                                color = BizMuted
                            )

                            Text(
                                text = stringResource(
                                    if (o.paid)
                                        R.string.my_orders_paid
                                    else
                                        R.string.my_orders_unpaid
                                ),
                                fontSize = 13.sp,
                                color = if (o.paid)
                                    StatusSuccess
                                else
                                    StatusWarning
                            )
                        }

                        Text(
                            text = stringResource(
                                R.string.my_orders_sar,
                                o.price.toString()
                            ),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = stringResource(
                                R.string.my_orders_order_details
                            ),
                            tint = BizMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun MyOrdersPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        MyOrdersScreen(
            orders = SampleData.orders,
            onOrder = {}
        )
    }
}