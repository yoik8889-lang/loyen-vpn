package com.v2ray.ang.ui.loyen.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceAtMost
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import com.v2ray.ang.ui.loyen.theme.LocalLoyenPalette
import kotlinx.coroutines.flow.collectLatest
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Rich optical ambient background placed inside the root layerBackdrop so every
 * Liquid Glass capsule, card, and tab bar refracts real soft depth gradients.
 */
@Composable
fun LoyenAmbientBackground(
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    Canvas(modifier = modifier.fillMaxSize()) {
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(palette.bgTop, palette.bgMid, palette.bgDeep),
                start = Offset(0f, 0f),
                end = Offset(size.width * 0.65f, size.height),
            )
        )
        // Top-left soft accent bloom for optical glass refraction
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.accent.copy(alpha = if (palette.isLight) 0.18f else 0.14f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.15f, size.height * 0.18f),
                radius = size.width * 0.72f,
            ),
            radius = size.width * 0.72f,
            center = Offset(size.width * 0.15f, size.height * 0.18f),
        )
        // Lower-right orbital glow bloom behind bottom Liquid Glass dock
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    palette.glow.copy(alpha = if (palette.isLight) 0.16f else 0.13f),
                    Color.Transparent,
                ),
                center = Offset(size.width * 0.85f, size.height * 0.82f),
                radius = size.width * 0.75f,
            ),
            radius = size.width * 0.75f,
            center = Offset(size.width * 0.85f, size.height * 0.82f),
        )
    }
}

/**
 * Authentic iOS 27 Liquid Glass surface card.
 * Uses real AGSL backdrop lensing on Android 13+ with graceful translucent Fresnel rim on API 24-32.
 */
@Composable
fun LoyenGlassCard(
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    tintOverride: Color = Color.Unspecified,
    interactive: Boolean = false,
    useBackdropShader: Boolean = false,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val palette = LocalLoyenPalette.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val highlight = remember(scope) { LoyenInteractiveHighlight(scope) }
    val shape = RoundedCornerShape(cornerRadius)
    val surfaceColor = if (tintOverride.isSpecified) tintOverride else palette.glassTint.copy(alpha = palette.glassAlpha)
    val surfaceBrush = Brush.linearGradient(
        colors = listOf(
            surfaceColor.copy(alpha = (surfaceColor.alpha * 1.38f).coerceAtMost(0.92f)),
            surfaceColor.copy(alpha = (surfaceColor.alpha * 0.62f).coerceAtLeast(0.03f)),
            surfaceColor,
        ),
        start = Offset.Zero,
        end = Offset(500f, 500f),
    )
    val rimBrush = Brush.linearGradient(
        colors = listOf(
            palette.rimTop,
            palette.rimTop.copy(alpha = 0.08f),
            Color.Transparent,
            palette.rimBottom,
        ),
        start = Offset.Zero,
        end = Offset(600f, 600f),
    )

    Box(
        modifier = modifier
            .then(
                if (interactive || onClick != null) {
                    Modifier.graphicsLayer {
                        val scale = lerp(1f, 0.968f, highlight.pressProgress)
                        scaleX = scale
                        scaleY = scale
                    }
                } else Modifier
            )
            .then(
                if (useBackdropShader) {
                    Modifier.drawBackdrop(
                        backdrop = backdrop,
                        shape = { shape },
                        effects = {
                            vibrancy()
                            blur((palette.glassBlurDp * 0.55f).dp.toPx())
                            lens(8f.dp.toPx(), 14f.dp.toPx())
                        },
                        highlight = { Highlight.Default.copy(alpha = if (palette.isLight) 0.55f else 0.72f) },
                        shadow = {
                            Shadow(
                                radius = 12.dp,
                                color = Color.Black.copy(alpha = if (palette.isLight) 0.08f else 0.22f),
                            )
                        },
                        onDrawSurface = { drawRect(surfaceColor) },
                    )
                } else {
                    // Zero-overdraw hardware glass for 60-120fps scrolling cards & lists
                    Modifier.background(surfaceBrush, shape)
                }
            )
            .border(0.75.dp, rimBrush, shape)
            .clip(shape)
            .then(
                if (onClick != null) {
                    Modifier
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            role = Role.Button,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onClick()
                            },
                        )
                        .then(highlight.modifier)
                        .then(highlight.gestureModifier)
                } else if (interactive) {
                    Modifier
                        .then(highlight.modifier)
                        .then(highlight.gestureModifier)
                } else Modifier
            ),
        content = content,
    )
}

/**
 * iOS 27 tactile Liquid Glass pill button with magnetic spring expansion and touch-following bloom.
 */
@Composable
fun LoyenLiquidButton(
    onClick: () -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
    tint: Color = Color.Unspecified,
    surfaceColor: Color = Color.Unspecified,
    height: Dp = 44.dp,
    shape: Shape = Capsule(),
    horizontalPadding: Dp = 16.dp,
    content: @Composable RowScope.() -> Unit,
) {
    val palette = LocalLoyenPalette.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val highlight = remember(scope) { LoyenInteractiveHighlight(scope) }

    val effectiveSurface = if (surfaceColor.isSpecified) surfaceColor else palette.glassTint.copy(alpha = (palette.glassAlpha * 1.45f).coerceAtMost(0.85f))
    val rimBrush = Brush.linearGradient(
        colors = listOf(palette.rimTop, palette.rimTop.copy(alpha = 0.12f), palette.rimBottom),
        start = Offset.Zero,
        end = Offset(300f, 300f),
    )

    Row(
        modifier = modifier
            .graphicsLayer {
                val width = size.width
                val heightPx = size.height
                val progress = highlight.pressProgress
                val baseScale = lerp(1f, 1f + 2.5f.dp.toPx() / heightPx.coerceAtLeast(1f), progress)
                val maxOffset = size.minDimension.coerceAtLeast(1f)
                val off = highlight.offset
                translationX = maxOffset * tanh(0.045f * off.x / maxOffset)
                translationY = maxOffset * tanh(0.045f * off.y / maxOffset)
                val maxDragScale = 3f.dp.toPx() / heightPx.coerceAtLeast(1f)
                val angle = atan2(off.y, off.x)
                scaleX = baseScale + maxDragScale * abs(cos(angle) * off.x / size.maxDimension.coerceAtLeast(1f)) * (width / heightPx).fastCoerceAtMost(1f)
                scaleY = baseScale + maxDragScale * abs(sin(angle) * off.y / size.maxDimension.coerceAtLeast(1f)) * (heightPx / width).fastCoerceAtMost(1f)
            }
            .clip(shape)
            .background(
                if (tint.isSpecified) tint.copy(alpha = 0.34f) else effectiveSurface,
                shape,
            )
            .border(0.75.dp, rimBrush, shape)
            .clickable(
                interactionSource = null,
                indication = null,
                role = Role.Button,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                },
            )
            .then(highlight.modifier)
            .then(highlight.gestureModifier)
            .height(height)
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

/**
 * Exact iOS 27 draggable Liquid Glass Toggle Switch (supports RTL automatically).
 */
@Composable
fun LoyenLiquidToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    val haptic = LocalHapticFeedback.current
    val accentColor = palette.accent
    val trackColor = if (palette.isLight) Color(0xFF787878).copy(0.22f) else Color(0xFF787880).copy(0.36f)
    val density = LocalDensity.current
    val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val dragWidth = with(density) { 20f.dp.toPx() }
    val scope = rememberCoroutineScope()
    var didDrag by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(if (checked) 1f else 0f) }

    val anim = remember(scope) {
        LoyenDampedDragAnimation(
            animationScope = scope,
            initialValue = fraction,
            valueRange = 0f..1f,
            visibilityThreshold = 0.001f,
            initialScale = 1f,
            pressedScale = 1.42f,
            onDragStopped = {
                val next = if (didDrag) targetValue >= 0.5f else !checked
                fraction = if (next) 1f else 0f
                didDrag = false
                if (next != checked) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCheckedChange(next)
                }
            },
            onDrag = { _, dragAmount ->
                if (!didDrag) didDrag = dragAmount.x != 0f
                val delta = dragAmount.x / dragWidth
                fraction = if (isLtr) (fraction + delta).fastCoerceIn(0f, 1f) else (fraction - delta).fastCoerceIn(0f, 1f)
            },
        )
    }

    LaunchedEffect(anim) {
        snapshotFlow { fraction }.collectLatest { anim.updateValue(it) }
    }
    LaunchedEffect(checked) {
        val target = if (checked) 1f else 0f
        if (target != fraction) {
            fraction = target
            anim.animateToValue(target)
        }
    }

    val trackBackdrop = rememberLayerBackdrop()
    Box(modifier = modifier, contentAlignment = Alignment.CenterStart) {
        Box(
            Modifier
                .layerBackdrop(trackBackdrop)
                .clip(Capsule())
                .drawBehind { drawRect(lerp(trackColor, accentColor, anim.value)) }
                .size(56.dp, 28.dp)
        )
        Box(
            Modifier
                .graphicsLayer {
                    val pad = 2f.dp.toPx()
                    translationX = if (isLtr) lerp(pad, pad + dragWidth, anim.value) else lerp(-pad, -(pad + dragWidth), anim.value)
                }
                .semantics { role = Role.Switch }
                .then(anim.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(
                        backdrop,
                        rememberBackdrop(trackBackdrop) { drawBackdrop ->
                            val p = anim.pressProgress
                            scale(lerp(2f / 3f, 0.75f, p), lerp(0f, 0.75f, p)) { drawBackdrop() }
                        },
                    ),
                    shape = { Capsule() },
                    effects = {
                        val p = anim.pressProgress
                        blur(6f.dp.toPx() * (1f - p))
                        lens(5f.dp.toPx() * p, 10f.dp.toPx() * p, chromaticAberration = true)
                    },
                    highlight = {
                        Highlight.Ambient.copy(
                            width = Highlight.Ambient.width / 1.5f,
                            blurRadius = Highlight.Ambient.blurRadius / 1.5f,
                            alpha = anim.pressProgress,
                        )
                    },
                    shadow = { Shadow(radius = 4.dp, color = Color.Black.copy(alpha = 0.08f)) },
                    innerShadow = { InnerShadow(radius = 4.dp * anim.pressProgress, alpha = anim.pressProgress) },
                    layerBlock = {
                        scaleX = anim.scaleX
                        scaleY = anim.scaleY
                        val v = anim.velocity / 50f
                        scaleX /= 1f - (v * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (v * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 1f - anim.pressProgress * 0.85f)) },
                )
                .size(32.dp, 24.dp)
        )
    }
}
