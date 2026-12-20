package com.v2ray.ang.ui.loyen.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.v2ray.ang.R
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class LoyenConnectionState {
    DISCONNECTED,
    CONNECTING,
    CONNECTED,
    DISCONNECTING,
}

private data class StarParticle(
    val baseAngle: Float,
    val baseRadiusFrac: Float,
    val sizeDp: Float,
    val speedFactor: Float,
    val alpha: Float,
    val accentTinted: Boolean,
)

/**
 * Signature LOYEN VPN central glass orb with the user's laser-etched geometric L logo
 * (R.drawable.loyen_logo_etched) surrounded by GPU-conscious liquid wave rings & galaxy particles.
 */
@Composable
fun LoyenConnectionOrb(
    state: LoyenConnectionState,
    backdrop: Backdrop,
    contentDescriptionText: String,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val highlight = remember(scope) { LoyenInteractiveHighlight(scope) }

    val targetEnergy = when (state) {
        LoyenConnectionState.DISCONNECTED -> 0f
        LoyenConnectionState.CONNECTING -> 0.68f
        LoyenConnectionState.CONNECTED -> 1f
        LoyenConnectionState.DISCONNECTING -> 0.30f
    }
    val energy by animateFloatAsState(
        targetValue = targetEnergy,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 95f),
        label = "orbEnergy",
    )

    val phase = if (palette.ambientMotion) {
        val infinite = rememberInfiniteTransition(label = "orbGalaxy")
        val p by infinite.animateFloat(
            initialValue = 0f,
            targetValue = (PI * 2.0).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = when (state) {
                        LoyenConnectionState.CONNECTING -> 3800
                        LoyenConnectionState.CONNECTED -> 7800
                        LoyenConnectionState.DISCONNECTING -> 6500
                        LoyenConnectionState.DISCONNECTED -> 16000
                    },
                    easing = LinearEasing,
                ),
                repeatMode = RepeatMode.Restart,
            ),
            label = "orbPhase",
        )
        p
    } else {
        0f
    }

    val stars = remember {
        val rng = Random(42)
        List(32) { idx ->
            StarParticle(
                baseAngle = rng.nextFloat() * (PI * 2f).toFloat(),
                baseRadiusFrac = 0.56f + rng.nextFloat() * 0.42f,
                sizeDp = 0.9f + rng.nextFloat() * 1.7f,
                speedFactor = (if (idx % 2 == 0) 1f else -1f) * (0.4f + rng.nextFloat() * 0.9f),
                alpha = 0.25f + rng.nextFloat() * 0.65f,
                accentTinted = idx % 4 == 0,
            )
        }
    }

    Box(
        modifier = modifier.size(286.dp),
        contentAlignment = Alignment.Center,
    ) {
        // Isolated layer keeps 60-120fps galaxy rings from invalidating sibling UI
        Canvas(modifier = Modifier.fillMaxSize().graphicsLayer { }) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxR = size.minDimension / 2f

            // Ambient radial halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        palette.glow.copy(alpha = 0.06f + energy * 0.22f),
                        palette.glow.copy(alpha = 0.01f + energy * 0.06f),
                        Color.Transparent,
                    ),
                    center = center,
                    radius = maxR * 0.98f,
                ),
                radius = maxR * 0.98f,
                center = center,
            )

            // 3 liquid wave glass rings
            val wavePath = Path()
            for (i in 0..2) {
                wavePath.reset()
                val baseR = maxR * (0.64f + i * 0.115f + energy * 0.03f)
                val segments = 36
                for (s in 0..segments) {
                    val a = (s.toFloat() / segments) * (PI * 2f).toFloat()
                    val wave = sin(a * (3 + i) + phase * (1 + i % 2)) * (1.5f + energy * 5.2f) +
                        sin(phase - i) * (2f + energy * 6.5f)
                    val rr = baseR + wave
                    val px = center.x + cos(a) * rr
                    val py = center.y + sin(a) * rr
                    if (s == 0) wavePath.moveTo(px, py) else wavePath.lineTo(px, py)
                }
                wavePath.close()
                val ringAlpha = ((if (palette.isLight) 0.18f else 0.10f) + energy * 0.28f - i * 0.035f).coerceAtLeast(0.02f)
                drawPath(
                    path = wavePath,
                    color = palette.glow.copy(alpha = ringAlpha),
                    style = Stroke(width = if (i == 0) 2.2f else 1.2f),
                )
            }

            // Subtle orbital ellipses when active
            if (energy > 0.14f) {
                rotate(degrees = -24f + phase * 6f, pivot = center) {
                    drawOval(
                        color = palette.glow.copy(alpha = energy * 0.22f),
                        topLeft = Offset(center.x - maxR * 0.88f, center.y - maxR * 0.30f),
                        size = Size(maxR * 1.76f, maxR * 0.60f),
                        style = Stroke(width = 1.25f),
                    )
                }
                rotate(degrees = 26f - phase * 4f, pivot = center) {
                    drawOval(
                        color = (if (palette.isLight) Color(0xFF0C1118) else Color.White).copy(alpha = energy * 0.14f),
                        topLeft = Offset(center.x - maxR * 0.78f, center.y - maxR * 0.26f),
                        size = Size(maxR * 1.56f, maxR * 0.52f),
                        style = Stroke(width = 1f),
                    )
                }
            }

            // Star particles adapting inward on CONNECTING, orbital on CONNECTED, outward on DISCONNECTING
            val normProgress = (phase / (PI * 2f).toFloat()).coerceIn(0f, 1f)
            stars.forEach { star ->
                val radiusFrac = when (state) {
                    LoyenConnectionState.CONNECTING -> {
                        val pull = (normProgress * star.speedFactor.let { kotlin.math.abs(it) } + star.baseRadiusFrac) % 1f
                        lerp(0.96f, 0.44f, pull)
                    }
                    LoyenConnectionState.DISCONNECTING -> {
                        lerp(star.baseRadiusFrac, 0.99f, 0.35f)
                    }
                    else -> star.baseRadiusFrac
                }
                val angle = star.baseAngle + phase * star.speedFactor * (0.4f + energy * 1.1f)
                val sx = center.x + cos(angle) * (maxR * radiusFrac)
                val sy = center.y + sin(angle) * (maxR * radiusFrac * if (state == LoyenConnectionState.CONNECTED) 0.85f else 1f)
                val particleAlpha = (star.alpha * (0.28f + energy * 0.72f)).coerceIn(0.05f, 1f)
                val starColor = when {
                    star.accentTinted -> palette.glow.copy(alpha = particleAlpha)
                    palette.isLight -> Color(0xFF15202E).copy(alpha = particleAlpha * 0.65f)
                    else -> Color.White.copy(alpha = particleAlpha)
                }
                drawCircle(
                    color = starColor,
                    radius = star.sizeDp.dp.toPx(),
                    center = Offset(sx, sy),
                )
            }
        }

        // Convex Liquid Glass Central Button housing the laser-etched L logo
        Box(
            modifier = Modifier
                .size(182.dp)
                .semantics { contentDescription = contentDescriptionText }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { CircleShape },
                    effects = {
                        vibrancy()
                        blur(if (energy > 0.1f) 10f.dp.toPx() else 6f.dp.toPx())
                        lens(18f.dp.toPx(), 24f.dp.toPx(), depthEffect = true, chromaticAberration = energy > 0.1f)
                    },
                    highlight = { Highlight.Default.copy(alpha = if (palette.isLight) 0.82f else 0.96f) },
                    shadow = {
                        Shadow(
                            radius = (24 + energy * 22).dp,
                            color = palette.glow.copy(alpha = 0.08f + energy * 0.28f),
                        )
                    },
                    innerShadow = {
                        InnerShadow(
                            radius = 16.dp,
                            color = palette.glow.copy(alpha = 0.06f + energy * 0.22f),
                        )
                    },
                    layerBlock = {
                        val press = highlight.pressProgress
                        val breath = if (state == LoyenConnectionState.CONNECTING && palette.ambientMotion) {
                            1f + sin(phase * 2f) * 0.028f
                        } else 1f
                        val s = lerp(breath, 0.92f, press)
                        scaleX = s
                        scaleY = s
                    },
                    onDrawSurface = {
                        drawRect(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = if (palette.isLight) 0.56f else 0.24f),
                                    Color.White.copy(alpha = if (palette.isLight) 0.16f else 0.05f),
                                    Color.Black.copy(alpha = if (palette.isLight) 0.04f else 0.24f),
                                ),
                                center = Offset(size.width * 0.32f, size.height * 0.22f),
                                radius = size.width * 0.85f,
                            )
                        )
                    },
                )
                .clip(CircleShape)
                .clickable(
                    interactionSource = null,
                    indication = null,
                    role = Role.Button,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onToggle()
                    },
                )
                .then(highlight.modifier)
                .then(highlight.gestureModifier),
            contentAlignment = Alignment.Center,
        ) {
            // Subtle specular crescent highlight on top dome edge + traveling laser sweep when active
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (palette.isLight) 0.65f else 0.34f),
                            Color.Transparent,
                        ),
                        startY = 0f,
                        endY = size.height * 0.42f,
                    ),
                    radius = size.width * 0.38f,
                    center = Offset(size.width / 2f, size.height * 0.20f),
                )
                if (energy > 0.25f && palette.ambientMotion) {
                    val sweepX = lerp(-size.width, size.width * 2f, (phase / (PI * 2f).toFloat()))
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.20f * energy), palette.glow.copy(alpha = 0.16f * energy), Color.Transparent),
                            start = Offset(sweepX - 70f, 0f),
                            end = Offset(sweepX + 70f, size.height),
                        ),
                        blendMode = BlendMode.Plus,
                    )
                }
            }

            // Soft glow halo tucked directly beneath the laser-etched L when connected
            if (energy > 0.15f) {
                Canvas(modifier = Modifier.size(128.dp)) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.glow.copy(alpha = 0.34f * energy), Color.Transparent),
                        )
                    )
                }
            }

            // User's official geometric L logo, laser-etched inside the glass
            Image(
                painter = painterResource(R.drawable.loyen_logo_etched),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                colorFilter = if (palette.isLight) ColorFilter.tint(Color(0xFF1F2B38).copy(alpha = 0.78f), BlendMode.SrcAtop) else null,
                modifier = Modifier
                    .size(110.dp)
                    .graphicsLayer {
                        val s = lerp(1f, 1.045f, energy)
                        scaleX = s
                        scaleY = s
                        alpha = lerp(0.86f, 1f, energy)
                    },
            )
        }
    }
}
