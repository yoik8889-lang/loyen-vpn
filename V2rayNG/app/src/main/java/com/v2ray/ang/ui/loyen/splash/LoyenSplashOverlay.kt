package com.v2ray.ang.ui.loyen.splash

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette
import kotlinx.coroutines.delay

/**
 * Clean, lightweight startup splash displaying ONLY the laser-etched LOYEN L logo
 * with a soft, subtle ambient glow. Fades cleanly back to solid obsidian before Home
 * is revealed so the splash logo never overlaps the central connection orb.
 */
@Composable
fun LoyenSplashOverlay(
    onReadyToRevealHome: () -> Unit,
    onSplashCompletelyHidden: () -> Unit,
) {
    val palette = LocalLoyenPalette.current
    var revealed by remember { mutableStateOf(false) }
    var isFadingOut by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        revealed = true
        delay(1250L)
        isFadingOut = true
    }

    LaunchedEffect(isFadingOut) {
        if (isFadingOut) {
            delay(320L)
            onReadyToRevealHome()
            delay(180L)
            onSplashCompletelyHidden()
        }
    }

    val logoAlpha by animateFloatAsState(
        targetValue = if (revealed && !isFadingOut) 1f else 0f,
        animationSpec = tween(durationMillis = if (isFadingOut) 280 else 520, easing = FastOutSlowInEasing),
        label = "splashLogoAlpha",
    )
    val logoScale by animateFloatAsState(
        targetValue = if (revealed) 1f else 0.92f,
        animationSpec = tween(durationMillis = 680, easing = FastOutSlowInEasing),
        label = "splashLogoScale",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (revealed && !isFadingOut) 0.42f else 0f,
        animationSpec = tween(durationMillis = if (isFadingOut) 260 else 720, easing = FastOutSlowInEasing),
        label = "splashGlowAlpha",
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF080A0D))
            .clickable(interactionSource = null, indication = null) { isFadingOut = true },
        contentAlignment = Alignment.Center,
    ) {
        // Soft, subtle ambient halo behind the laser-etched L
        Canvas(
            modifier = Modifier
                .size(280.dp)
                .graphicsLayer { alpha = glowAlpha },
        ) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glow.copy(alpha = 0.50f),
                        palette.accent.copy(alpha = 0.14f),
                        Color.Transparent,
                    ),
                ),
            )
        }

        Image(
            painter = painterResource(R.drawable.loyen_logo_etched),
            contentDescription = "LOYEN VPN",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(126.dp)
                .graphicsLayer {
                    alpha = logoAlpha
                    scaleX = logoScale
                    scaleY = logoScale
                },
        )
    }
}
