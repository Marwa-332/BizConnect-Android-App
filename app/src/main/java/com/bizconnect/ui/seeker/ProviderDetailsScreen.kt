// Screen 24 — Provider Details · Owner: Lena Aldossary
package com.bizconnect.ui.seeker

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.bizconnect.R
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.domain.model.ServicePackage
import com.bizconnect.ui.components.providerImage
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

@Composable
fun ProviderDetailsRoute(
    providerId: Long,
    onBack: () -> Unit,
    onBook: () -> Unit,
    onReviews: () -> Unit
) {
    val vm: ProviderDetailsViewModel = viewModel(
        key = "provider_details_$providerId",
        factory = ProviderDetailsViewModel.factory(providerId)
    )

    val state by vm.uiState.collectAsStateWithLifecycle()

    ProviderDetailsContent(
        state = state,
        onBack = onBack,
        onBook = onBook,
        onReviews = onReviews
    )
}

// Compatibility with the existing NavHost.
@Composable
fun ProviderDetailsScreen(
    providerId: Long,
    onBack: () -> Unit,
    onBook: () -> Unit,
    onReviews: () -> Unit
) {
    ProviderDetailsRoute(
        providerId = providerId,
        onBack = onBack,
        onBook = onBook,
        onReviews = onReviews
    )
}

@Composable
fun ProviderDetailsContent(
    state: ProviderDetailsUiState,
    onBack: () -> Unit,
    onBook: () -> Unit,
    onReviews: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val p = state.provider
    val basicPackage = state.basicPackage

    if (state.isLoading || state.hasError || p == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.background)
        ) {
            BizTopBar(
                title = stringResource(
                    R.string.provider_details_service_provider
                ),
                onBack = onBack
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    state.isLoading -> {
                        CircularProgressIndicator()
                    }

                    state.hasError -> {
                        Text(
                            stringResource(
                                R.string.service_providers_something_went_wrong
                            ),
                            color = colors.error
                        )
                    }

                    else -> {
                        Text(
                            stringResource(
                                R.string.provider_details_not_found
                            ),
                            color = colors.onSurfaceVariant
                        )
                    }
                }
            }
        }

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            // Cover and profile information
            Box(
                modifier = Modifier.fillMaxWidth()
            ) {

                Image(
                    painter = painterResource(
                        providerImage(p.imageKey)
                    ),
                    contentDescription = p.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .background(
                            Color.Black.copy(alpha = 0.18f)
                        )
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(top = 12.dp)
                ) {
                    BizTopBar(
                        title = "",
                        onBack = onBack
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 195.dp)
                        .background(
                            colors.background,
                            RoundedCornerShape(
                                topStart = 32.dp,
                                topEnd = 32.dp
                            )
                        )
                        .padding(
                            start = 20.dp,
                            end = 20.dp,
                            top = 24.dp
                        )
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 114.dp)
                    ) {

                        Text(
                            p.name,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Medium,
                            color = colors.onSurface
                        )

                        Spacer(Modifier.height(5.dp))

                        Text(
                            p.specialty,
                            fontSize = 14.sp,
                            color = colors.onSurfaceVariant
                        )

                        Spacer(Modifier.height(10.dp))

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically,
                            modifier = Modifier.clickable {
                                onReviews()
                            }
                        ) {
                            Icon(
                                Icons.Filled.Star,
                                contentDescription = null,
                                tint = Color(0xFFF5B301),
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(Modifier.width(5.dp))

                            Text(
                                stringResource(
                                    R.string.provider_details_reviews,
                                    p.rating.toString(),
                                    p.reviewCount.toString()
                                ),
                                fontSize = 14.sp,
                                color = colors.onSurface
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Statistics
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                colors.surface,
                                RoundedCornerShape(17.dp)
                            )
                            .border(
                                1.dp,
                                colors.outline,
                                RoundedCornerShape(17.dp)
                            )
                            .padding(vertical = 17.dp),
                        horizontalArrangement =
                            Arrangement.SpaceEvenly
                    ) {

                        ProviderDetailStat(
                            stringResource(
                                R.string.provider_details_years,
                                p.experienceYears.toString()
                            ),
                            stringResource(
                                R.string.provider_details_experience
                            )
                        )

                        ProviderDetailStat(
                            "${p.completionRate}%",
                            stringResource(
                                R.string.provider_details_orders_completed
                            )
                        )

                        ProviderDetailStat(
                            "—",
                            stringResource(
                                R.string.provider_details_response_time
                            )
                        )
                    }
                }

                // Overlapping profile icon
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(
                            top = 163.dp,
                            start = 20.dp
                        )
                        .size(98.dp)
                        .shadow(
                            5.dp,
                            RoundedCornerShape(26.dp)
                        )
                        .background(
                            colors.primaryContainer,
                            RoundedCornerShape(26.dp)
                        )
                        .border(
                            4.dp,
                            colors.surface,
                            RoundedCornerShape(26.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Outlined.Person,
                        contentDescription = stringResource(
                            R.string.provider_details_service_provider
                        ),
                        tint = colors.onPrimaryContainer,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
            ) {

                Spacer(Modifier.height(28.dp))

                // About
                Text(
                    stringResource(
                        R.string.provider_details_about_provider
                    ),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    p.about,
                    fontSize = 14.sp,
                    color = colors.onSurfaceVariant,
                    lineHeight = 27.sp
                )

                Spacer(Modifier.height(28.dp))

                // Basic package
                Text(
                    stringResource(
                        R.string.provider_details_basic_package
                    ),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.onSurface
                )

                Spacer(Modifier.height(16.dp))

                if (basicPackage == null) {

                    Text(
                        stringResource(
                            R.string.provider_details_no_package
                        ),
                        color = colors.onSurfaceVariant,
                        fontSize = 14.sp
                    )

                } else {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                colors.surface,
                                RoundedCornerShape(24.dp)
                            )
                            .border(
                                2.dp,
                                colors.primary,
                                RoundedCornerShape(24.dp)
                            )
                            .padding(20.dp)
                    ) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {

                            Column(
                                modifier = Modifier.weight(1f)
                            ) {

                                Text(
                                    basicPackage.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = colors.onSurface
                                )

                                Spacer(Modifier.height(5.dp))

                                Text(
                                    stringResource(
                                        R.string.provider_details_delivery_days,
                                        basicPackage.deliveryDays.toString()
                                    ),
                                    fontSize = 13.sp,
                                    color = colors.onSurfaceVariant
                                )
                            }

                            Text(
                                stringResource(
                                    R.string.provider_details_sar,
                                    basicPackage.price.toString()
                                ),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = colors.primary
                            )
                        }

                        Spacer(Modifier.height(14.dp))

                        basicPackage.inclusions.forEach { item ->

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically,
                                modifier = Modifier.padding(
                                    vertical = 5.dp
                                )
                            ) {
                                Text(
                                    "✓",
                                    color = colors.primary,
                                    fontSize = 17.sp
                                )

                                Spacer(Modifier.width(10.dp))

                                Text(
                                    item,
                                    fontSize = 14.sp,
                                    color = colors.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(26.dp))

                // Reviews
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        stringResource(
                            R.string.provider_details_reviews_2
                        ),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = colors.onSurface
                    )

                    Text(
                        stringResource(
                            R.string.provider_details_view_all
                        ),
                        color = colors.primary,
                        fontSize = 14.sp,
                        modifier = Modifier.clickable {
                            onReviews()
                        }
                    )
                }

                Spacer(Modifier.height(14.dp))

                if (state.reviews.isEmpty()) {

                    Text(
                        stringResource(
                            R.string.provider_details_no_reviews
                        ),
                        color = colors.onSurfaceVariant,
                        fontSize = 14.sp
                    )

                } else {

                    state.reviews.firstOrNull()?.let { r ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    colors.surface,
                                    RoundedCornerShape(18.dp)
                                )
                                .clickable {
                                    onReviews()
                                }
                                .padding(16.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Text(
                                    r.author,
                                    modifier = Modifier.weight(1f),
                                    fontWeight = FontWeight.Medium,
                                    color = colors.onSurface
                                )

                                repeat(r.rating.coerceIn(0, 5)) {
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFF5B301),
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.height(10.dp))

                            Text(
                                r.comment,
                                color = colors.onSurfaceVariant,
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
            }
        }

        // Fixed booking button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.surface)
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                )
        ) {

            Button(
                onClick = onBook,
                enabled = basicPackage != null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                )
            ) {
                Text(
                    stringResource(
                        R.string.provider_details_book_service_now
                    ),
                    fontSize = 16.sp
                )
            }
        }
    }
}

@Composable
private fun ProviderDetailStat(
    value: String,
    label: String
) {
    val colors = MaterialTheme.colorScheme

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            value,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = colors.primary
        )

        Spacer(Modifier.height(6.dp))

        Text(
            label,
            fontSize = 11.sp,
            color = colors.onSurfaceVariant
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true
)
@Composable
private fun ProviderDetailsPreview() {

    val previewPackage = ServicePackage(
        title = "Brand identity",
        price = 450,
        deliveryDays = 5,
        inclusions = listOf(
            "Logo design",
            "Brand colors"
        )
    )

    val previewProvider = ServiceProvider(
        id = 1L,
        name = "Preview Provider",
        specialty = "Graphic Designer",
        category = "Design",
        rating = 4.9,
        reviewCount = 124,
        startingPrice = 450,
        city = "Dammam",
        imageKey = "design",
        experienceYears = 5,
        completionRate = 98,
        about = "Professional graphic designer.",
        basicPackage = previewPackage
    )

    BizConnectTheme(role = Role.SEEKER) {

        ProviderDetailsContent(
            state = ProviderDetailsUiState(
                provider = previewProvider,
                basicPackage = previewPackage,
                isLoading = false
            ),
            onBack = {},
            onBook = {},
            onReviews = {}
        )
    }
}