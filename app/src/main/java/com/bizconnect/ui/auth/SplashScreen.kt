// Screen 01 — Splash · Owner: Marwa Abdulaziz
package com.bizconnect.ui.auth

import androidx.compose.ui.res.stringResource
import com.bizconnect.R
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Splash: the logo pops in, radar rings pulse out from it (the "target" idea of the app),
 * the tagline fades up and a thin progress line fills. Calls [onFinished] when done.
 */
@Composable
fun SplashScreen(onFinished: () -> Unit) {
    val currentOnFinished by rememberUpdatedState(onFinished)
    val progress = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.4f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    val transition = rememberInfiniteTransition(label = "radar")
    val radar by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing)),
        label = "radarPhase",
    )

    LaunchedEffect(Unit) {
        launch { logoAlpha.animateTo(1f, tween(400)) }
        launch { logoScale.animateTo(1f, spring(dampingRatio = 0.5f, stiffness = 200f)) }
        launch {
            delay(600)
            textAlpha.animateTo(1f, tween(700))
        }
        progress.animateTo(1f, tween(2600, easing = FastOutSlowInEasing))
        delay(250)
        currentOnFinished()
    }

    AuthScaffold(
        background = AuthColors.Forest,
        darkChrome = true,
        backdrop = { SplashBackdrop() },
    ) {
        Column(
            Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(Modifier.size(96.dp), contentAlignment = Alignment.Center) {
                // Radar rings + soft glow (drawn larger than the logo box on purpose)
                Canvas(Modifier.requiredSize(640.dp)) {
                    val c = center
                    drawCircle(
                        brush = Brush.radialGradient(
                            listOf(AuthColors.Lime.copy(alpha = 0.20f), Color.Transparent),
                            center = c,
                            radius = 130.dp.toPx(),
                        ),
                        radius = 130.dp.toPx(),
                        center = c,
                    )
                    repeat(3) { i ->
                        val p = (radar + i / 3f) % 1f
                        drawCircle(
                            color = AuthColors.Lime.copy(alpha = (1f - p) * 0.22f),
                            radius = 56.dp.toPx() + p * 260.dp.toPx(),
                            center = c,
                            style = Stroke(width = 2.dp.toPx()),
                        )
                    }
                }
                AuthLogoMark(
                    markSize = 96.dp,
                    container = AuthColors.Lime,
                    ink = AuthColors.Forest,
                    modifier = Modifier.graphicsLayer {
                        scaleX = logoScale.value
                        scaleY = logoScale.value
                        alpha = logoAlpha.value
                    },
                )
            }

            Spacer(Modifier.height(28.dp))

            Text(
                "BizConnect",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = (1f - textAlpha.value) * 16.dp.toPx()
                },
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.splash_nearest_opportunity_starts_here),
                color = Color.White.copy(alpha = 0.62f),
                fontSize = 18.sp,
                modifier = Modifier.graphicsLayer {
                    alpha = textAlpha.value
                    translationY = (1f - textAlpha.value) * 16.dp.toPx()
                },
            )
        }

        // Progress line
        Box(
            Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 40.dp)
                .width(160.dp)
                .height(4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.15f)),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress.value)
                    .clip(CircleShape)
                    .background(AuthColors.Lime),
            )
        }
    }
}

@Composable
private fun BoxScope.SplashBackdrop() {
    Canvas(Modifier.fillMaxSize()) {
        // Big ring, top corner
        val topStroke = size.width * 0.123f
        drawCircle(
            color = Color.White.copy(alpha = 0.055f),
            radius = size.width * 0.37f - topStroke / 2f,
            center = Offset(size.width * 0.92f, size.height * 0.10f),
            style = Stroke(topStroke),
        )
        // Big ring, bottom corner
        val bottomStroke = size.width * 0.128f
        drawCircle(
            color = AuthColors.Lime.copy(alpha = 0.06f),
            radius = size.width * 0.41f - bottomStroke / 2f,
            center = Offset(size.width * 0.12f, size.height * 0.89f),
            style = Stroke(bottomStroke),
        )
    }
}
