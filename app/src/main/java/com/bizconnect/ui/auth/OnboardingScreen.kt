// Screen 02 — Welcome / Onboarding · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth

import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import android.content.res.Configuration
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

// ───────────────────────── Content ─────────────────────────

private data class HeroChip(val lead: String, val bold: String, val tail: String = "")

private data class OnboardingSlide(
    val titleTop: String,
    val titleAccent: String,
    val body: String,
    val topChip: HeroChip,
    val bottomChip: HeroChip,
    val bubbleColors: List<Color>,
)

@Composable
private fun onboardingSlides(): List<OnboardingSlide> = listOf(
    OnboardingSlide(
        titleTop = stringResource(R.string.onboarding_skills_deserve),
        titleAccent = stringResource(R.string.onboarding_right_opportunity),
        body = stringResource(R.string.onboarding_connect_local_opportunities_projects),
        topChip = HeroChip(stringResource(R.string.onboarding_new_opportunity), "+120"),
        bottomChip = HeroChip(stringResource(R.string.onboarding_match), "94%"),
        bubbleColors = listOf(AuthColors.Lime, Color.White, AuthColors.Mint),
    ),
    OnboardingSlide(
        titleTop = stringResource(R.string.onboarding_find),
        titleAccent = stringResource(R.string.onboarding_right_expert),
        body = stringResource(R.string.onboarding_browse_nearby_service_providers),
        topChip = HeroChip(stringResource(R.string.onboarding_rating), "4.9★"),
        bottomChip = HeroChip(stringResource(R.string.onboarding_away), stringResource(R.string.onboarding_2_km)),
        bubbleColors = listOf(Color.White, AuthColors.Lime, AuthColors.Mint),
    ),
    OnboardingSlide(
        titleTop = stringResource(R.string.onboarding_post_opportunity),
        titleAccent = stringResource(R.string.onboarding_receive_offers),
        body = stringResource(R.string.onboarding_companies_post_opportunities_receive),
        topChip = HeroChip(stringResource(R.string.onboarding_new_offer), "+12"),
        bottomChip = HeroChip(stringResource(R.string.onboarding_reply_within), stringResource(R.string.onboarding_2_hours)),
        bubbleColors = listOf(AuthColors.Mint, Color.White, AuthColors.Lime),
    ),
)

// ───────────────────────── Screen ─────────────────────────

/**
 * Onboarding with 3 swipeable slides. The first slide matches the Figma design.
 * [onSkip] and [onStart] normally go to Sign Up; [onLogin] goes to Login.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    onStart: () -> Unit,
    onLogin: () -> Unit,
    onSkip: () -> Unit = onStart,
) {
    val slides = onboardingSlides()
    val pagerState = rememberPagerState(pageCount = { slides.size })
    val scope = rememberCoroutineScope()
    val isLast = pagerState.currentPage == slides.lastIndex

    // In landscape the screen is short, so the whole column scrolls and the pager gets a fixed height.
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    val scrollState = rememberScrollState()

    AuthScaffold {
        Column(
            Modifier
                .fillMaxSize()
                .then(if (landscape) Modifier.verticalScroll(scrollState) else Modifier)
                .padding(horizontal = 24.dp),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuthLogoLockup()
                Text(
                    stringResource(R.string.onboarding_skip),
                    color = AuthColors.Teal,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onSkip)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                )
            }

            Spacer(Modifier.height(20.dp))

            HorizontalPager(
                state = pagerState,
                modifier = if (landscape) Modifier.height(300.dp) else Modifier.weight(1f),
                pageSpacing = 16.dp,
            ) { page ->
                SlidePage(slides[page])
            }

            PageDots(current = pagerState.currentPage, count = slides.size)
            Spacer(Modifier.height(20.dp))

            AuthPrimaryButton(
                text = if (isLast) stringResource(R.string.onboarding_get_started) else stringResource(R.string.onboarding_next),
                onClick = {
                    if (isLast) onStart()
                    else scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                },
            )
            Spacer(Modifier.height(12.dp))
            AuthBottomLink(
                prefix = stringResource(R.string.onboarding_already_have_account),
                action = stringResource(R.string.onboarding_log),
                onClick = onLogin,
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SlidePage(slide: OnboardingSlide) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        OnboardingHero(slide)
        Spacer(Modifier.height(26.dp))
        Text(
            slide.titleTop,
            color = AuthColors.Ink,
            fontSize = 30.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Text(
            slide.titleAccent,
            color = AuthColors.Teal,
            fontSize = 30.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(14.dp))
        Text(
            slide.body,
            color = AuthColors.Muted,
            fontSize = 16.sp,
            lineHeight = 27.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun PageDots(current: Int, count: Int) {
    Row(
        Modifier.fillMaxWidth().padding(top = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { index ->
            val width by animateDpAsState(if (index == current) 26.dp else 8.dp, label = "dotWidth")
            val color by animateColorAsState(
                if (index == current) AuthColors.Forest else AuthColors.Border,
                label = "dotColor",
            )
            Box(
                Modifier
                    .padding(horizontal = 3.dp)
                    .height(8.dp)
                    .width(width)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

// ───────────────────────── Hero illustration (no image files needed) ─────────────────────────

@Composable
private fun OnboardingHero(slide: OnboardingSlide, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "hero")
    val wave by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3400, easing = LinearEasing)),
        label = "wave",
    )
    val bob by transition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(2000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob",
    )

    val description = stringResource(R.string.onboarding_hero_description)
    Box(
        modifier
            .semantics { contentDescription = description }
            .fillMaxWidth()
            .height(290.dp)
            .clip(RoundedCornerShape(40.dp))
            .background(AuthColors.Mint),
    ) {
        // Arch with expanding rings
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(0.84f)
                .fillMaxHeight(0.86f)
                .clip(RoundedCornerShape(topStartPercent = 50, topEndPercent = 50))
                .background(Brush.verticalGradient(listOf(AuthColors.Teal, AuthColors.Forest)))
                .drawBehind {
                    val c = Offset(size.width / 2f, size.height * 0.52f)
                    repeat(4) { i ->
                        val p = (wave + i / 4f) % 1f
                        drawCircle(
                            color = AuthColors.Lime.copy(alpha = (1f - p) * 0.30f),
                            radius = 40.dp.toPx() + p * size.width * 0.75f,
                            center = c,
                            style = Stroke(1.5.dp.toPx()),
                        )
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            AuthLogoMark(84.dp, AuthColors.Lime, AuthColors.Forest)
        }

        // Floating people
        HeroBubble(
            slide.bubbleColors[0],
            bob = { bob },
            modifier = Modifier.align(Alignment.TopStart).padding(start = 30.dp, top = 84.dp),
        )
        HeroBubble(
            slide.bubbleColors[1],
            bob = { -bob },
            modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp, top = 56.dp),
        )
        HeroBubble(
            slide.bubbleColors[2],
            bob = { bob },
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 52.dp, bottom = 44.dp),
        )

        // Info chips
        HeroChipView(
            slide.topChip,
            dark = false,
            modifier = Modifier.align(Alignment.TopEnd).padding(top = 22.dp, end = 20.dp),
        )
        HeroChipView(
            slide.bottomChip,
            dark = true,
            modifier = Modifier.align(Alignment.BottomStart).padding(start = 16.dp, bottom = 34.dp),
        )
    }
}

@Composable
private fun HeroBubble(color: Color, bob: () -> Float, modifier: Modifier = Modifier) {
    Box(
        modifier
            .graphicsLayer { translationY = bob().dp.toPx() }
            .size(52.dp)
            .shadow(8.dp, CircleShape)
            .background(color, CircleShape)
            .border(3.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Icon(Icons.Default.Person, contentDescription = null, tint = AuthColors.Forest, modifier = Modifier.size(26.dp))
    }
}

@Composable
private fun HeroChipView(chip: HeroChip, dark: Boolean, modifier: Modifier = Modifier) {
    val bg = if (dark) AuthColors.Forest else Color.White
    val fg = if (dark) Color.White else AuthColors.Ink
    Row(
        modifier
            .shadow(10.dp, CircleShape)
            .background(bg)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (dark) AuthTargetGlyph(16.dp, AuthColors.Lime)
        Text(
            buildAnnotatedString {
                append(chip.lead)
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(chip.bold) }
                append(chip.tail)
            },
            color = fg,
            fontSize = 14.sp,
        )
    }
}
