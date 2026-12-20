// Screen 30 — Reviews · Owner: Maha Alharbi
package com.bizconnect.ui.seeker

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.bizconnect.domain.model.Review
import com.bizconnect.domain.model.ServiceProvider
import com.bizconnect.ui.components.BizCard
import com.bizconnect.ui.components.BizTextField
import com.bizconnect.ui.components.BizTopBar
import com.bizconnect.ui.components.PrimaryButton
import com.bizconnect.ui.components.ScreenColumn
import com.bizconnect.ui.theme.BizMuted
import com.bizconnect.ui.theme.BizConnectTheme
import com.bizconnect.ui.theme.Role

private val Gold = Color(0xFFFFB800)

@Composable
fun ReviewsRoute(
    providerId: Long,
    onBack: () -> Unit,
    canReview: Boolean = true, // false: the provider reading her own reviews
    viewModel: ReviewsViewModel = viewModel(
        key = "reviews_$providerId",
        factory = ReviewsViewModel.factory(providerId)
    )
) {
    val provider by viewModel.provider.collectAsStateWithLifecycle()
    val reviews by viewModel.reviews.collectAsStateWithLifecycle()

    ReviewsScreen(
        provider = provider,
        reviews = reviews,
        onBack = onBack,
        onAddReview = viewModel::addReview,
        canReview = canReview
    )
}

// Keeps the existing navigation compatible.
@Composable
fun ReviewsScreen(
    providerId: Long,
    onBack: () -> Unit
) {
    ReviewsRoute(
        providerId = providerId,
        onBack = onBack
    )
}

@Composable
fun ReviewsScreen(
    provider: ServiceProvider?,
    reviews: List<Review>,
    onBack: () -> Unit,
    onAddReview: (Int, String, (Boolean) -> Unit) -> Unit,
    canReview: Boolean = true
) {
    val primary = MaterialTheme.colorScheme.primary

    var rating by rememberSaveable(provider?.id) {
        mutableIntStateOf(0)
    }

    var comment by rememberSaveable(provider?.id) {
        mutableStateOf("")
    }

    var submitting by remember {
        mutableStateOf(false)
    }

    var reviewRejected by rememberSaveable(provider?.id) {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val rejectionMessage = stringResource(R.string.reviews_rejected)

    LaunchedEffect(reviewRejected) {
        if (reviewRejected) {
            snackbarHostState.showSnackbar(rejectionMessage)
            reviewRejected = false
        }
    }

    Box(Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            BizTopBar(
                title = stringResource(
                    R.string.reviews_ratings_reviews
                ),
                onBack = onBack
            )

            val p = provider

            if (p != null) {

                ScreenColumn(
                    modifier = Modifier.weight(1f)
                ) {

                    // Provider rating summary
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                primary,
                                RoundedCornerShape(28.dp)
                            )
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(58.dp)
                                    .background(
                                        Color.White.copy(alpha = 0.15f),
                                        RoundedCornerShape(18.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.Person,
                                    contentDescription = p.name,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            Spacer(Modifier.width(14.dp))

                            Column {
                                Text(
                                    p.name,
                                    color = Color.White,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    p.basicPackage.title,
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 13.sp
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    "${p.rating}",
                                    color = Color.White,
                                    fontSize = 40.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )

                                Text(
                                    stringResource(
                                        R.string.reviews_verified_reviews,
                                        p.reviewCount.toString()
                                    ),
                                    color = Color.White.copy(alpha = 0.75f),
                                    fontSize = 12.sp
                                )
                            }

                            Row {
                                repeat(5) {
                                    Icon(
                                        Icons.Filled.Star,
                                        contentDescription = null,
                                        tint = Gold,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (canReview) {
                    Spacer(Modifier.height(8.dp))

                    Text(
                        stringResource(
                            R.string.reviews_add_review
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    // Add review
                    BizCard(Modifier.fillMaxWidth()) {

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            (1..5).forEach { i ->
                                IconButton(
                                    onClick = { rating = i },
                                    enabled = !submitting
                                ) {
                                    Icon(
                                        imageVector = if (i <= rating)
                                            Icons.Filled.Star
                                        else
                                            Icons.Outlined.StarOutline,
                                        contentDescription = stringResource(
                                            R.string.reviews_stars,
                                            i.toString()
                                        ),
                                        tint = Gold,
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                        }

                        BizTextField(
                            "",
                            comment,
                            { comment = it },
                            placeholder = stringResource(
                                R.string.reviews_write_about_experience_provider
                            ),
                            minLines = 3
                        )

                        Spacer(Modifier.height(8.dp))

                        PrimaryButton(
                            stringResource(
                                R.string.reviews_post_review
                            ),
                            enabled = rating > 0 && !submitting,
                            onClick = {
                                submitting = true

                                onAddReview(
                                    rating,
                                    comment.ifBlank { "—" }
                                ) { success ->

                                    submitting = false

                                    if (success) {
                                        rating = 0
                                        comment = ""
                                    } else {
                                        reviewRejected = true
                                    }
                                }
                            }
                        )
                    }

                    } // canReview

                    Spacer(Modifier.height(8.dp))

                    Text(
                        stringResource(
                            R.string.reviews_customer_reviews
                        ),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )

                    if (reviews.isEmpty()) {
                        Text(
                            stringResource(R.string.reviews_no_reviews_yet),
                            color = BizMuted,
                            fontSize = 14.sp
                        )
                    }

                    // Customer reviews
                    reviews.forEach { r ->

                        BizCard(Modifier.fillMaxWidth()) {

                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primaryContainer,
                                            RoundedCornerShape(14.dp)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Filled.Person,
                                        contentDescription = r.author,
                                        tint = primary,
                                        modifier = Modifier.size(25.dp)
                                    )
                                }

                                Spacer(Modifier.width(10.dp))

                                Column(Modifier.weight(1f)) {
                                    Text(
                                        r.author,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )

                                    Text(
                                        r.timeAgo,
                                        fontSize = 11.sp,
                                        color = BizMuted
                                    )
                                }

                                Row {
                                    repeat(r.rating.coerceIn(0, 5)) {
                                        Icon(
                                            Icons.Filled.Star,
                                            contentDescription = null,
                                            tint = Gold,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            Text(
                                r.comment,
                                fontSize = 14.sp,
                                color = BizMuted
                            )
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    locale = "ar"
)
@Composable
private fun ReviewsPreview() {
    BizConnectTheme(role = Role.SEEKER) {
        ReviewsScreen(
            provider = SampleData.providers.firstOrNull(),
            reviews = SampleData.reviews,
            onBack = {},
            onAddReview = { _, _, result ->
                result(true)
            }
        )
    }
}