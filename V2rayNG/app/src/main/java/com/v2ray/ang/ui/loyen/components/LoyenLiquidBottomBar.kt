package com.v2ray.ang.ui.loyen.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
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
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

data class LoyenTabSpec(
    val key: String,
    val label: String,
    val icon: ImageVector,
)

/**
 * Exact iOS 26/27 draggable & press-zooming Liquid Glass capsule tab bar.
 * - Press / hold: active droplet lens inflates (~1.38x) with refractive chromatic aberration.
 * - Drag left / right: smooth finger tracking (RTL-aware), rubber-band outer capsule drift,
 *   velocity-driven droplet squash & stretch, live icon magnification underneath the lens,
 *   and crisp haptic snap when crossing tab boundaries.
 */
@Composable
fun LoyenLiquidBottomBar(
    tabs: List<LoyenTabSpec>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    backdrop: Backdrop,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLoyenPalette.current
    val haptic = LocalHapticFeedback.current
    val tabsCount = tabs.size
    val accentColor = palette.accent
    val containerColor = palette.dockBase.copy(alpha = palette.dockAlpha)
    val tabsBackdrop = rememberLayerBackdrop()

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart,
    ) {
        val density = LocalDensity.current
        val maxWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val tabWidth = with(density) { (maxWidthPx - 8f.dp.toPx()) / tabsCount }
        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val scope = rememberCoroutineScope()

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density, maxWidthPx) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / maxWidthPx).fastCoerceIn(-1f, 1f)
                with(density) { 4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction)) }
            }
        }

        var currentIndex by remember { mutableIntStateOf(selectedIndex) }
        var lastHapticIndex by remember { mutableIntStateOf(selectedIndex) }

        val dampedDrag = remember(scope, tabsCount, tabWidth, isLtr) {
            LoyenDampedDragAnimation(
                animationScope = scope,
                initialValue = selectedIndex.toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 76f / 56f,
                onDragStarted = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                },
                onDragStopped = {
                    val target = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    currentIndex = target
                    animateToValue(target.toFloat())
                    scope.launch { offsetAnimation.animateTo(0f, spring(1f, 300f, 0.5f)) }
                },
                onDrag = { _, dragAmount ->
                    val next = (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                        .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    updateValue(next)
                    val nearest = next.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    if (nearest != lastHapticIndex) {
                        lastHapticIndex = nearest
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onTabSelected(nearest)
                    }
                    scope.launch { offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x) }
                },
            )
        }

        LaunchedEffect(selectedIndex) {
            currentIndex = selectedIndex
            lastHapticIndex = selectedIndex
            dampedDrag.animateToValue(selectedIndex.toFloat())
        }
        LaunchedEffect(dampedDrag) {
            snapshotFlow { currentIndex }.drop(1).collectLatest { idx ->
                dampedDrag.animateToValue(idx.toFloat())
                onTabSelected(idx)
            }
        }

        val interactiveHighlight = remember(scope, isLtr, tabWidth) {
            LoyenInteractiveHighlight(
                animationScope = scope,
                position = { size, _ ->
                    Offset(
                        if (isLtr) (dampedDrag.value + 0.5f) * tabWidth + panelOffset
                        else size.width - (dampedDrag.value + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f,
                    )
                },
            )
        }

        // Layer 1: Outer floating Liquid Glass capsule holding base muted tabs
        Row(
            modifier = Modifier
                .graphicsLayer { translationX = panelOffset }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        vibrancy()
                        blur(12f.dp.toPx())
                        lens(22f.dp.toPx(), 24f.dp.toPx())
                    },
                    highlight = { Highlight.Default.copy(alpha = if (palette.isLight) 0.72f else 0.90f) },
                    shadow = { Shadow(radius = 20.dp, color = Color.Black.copy(alpha = if (palette.isLight) 0.14f else 0.36f)) },
                    layerBlock = {
                        val p = dampedDrag.pressProgress
                        val s = lerp(1f, 1f + 14f.dp.toPx() / size.width.coerceAtLeast(1f), p)
                        scaleX = s
                        scaleY = s
                    },
                    onDrawSurface = { drawRect(containerColor) },
                )
                .then(interactiveHighlight.modifier)
                .height(66.dp)
                .fillMaxWidth()
                .padding(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEachIndexed { idx, tab ->
                val isSelected = idx == selectedIndex
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                currentIndex = idx
                                lastHapticIndex = idx
                                dampedDrag.animateToValue(idx.toFloat())
                                onTabSelected(idx)
                            },
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (isSelected) accentColor else palette.textMuted,
                        modifier = Modifier.size(21.dp),
                    )
                    Text(
                        text = tab.label,
                        color = if (isSelected) accentColor else palette.textMuted,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        // Layer 2: Hidden tinted + magnified tabs snapshot sampled by the floating convex lens
        Row(
            modifier = Modifier
                .clearAndSetSemantics {}
                .alpha(0f)
                .layerBackdrop(tabsBackdrop)
                .graphicsLayer { translationX = panelOffset }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        val p = dampedDrag.pressProgress
                        vibrancy()
                        blur(10f.dp.toPx())
                        lens(22f.dp.toPx() * p, 24f.dp.toPx() * p)
                    },
                    onDrawSurface = { drawRect(containerColor) },
                )
                .height(58.dp)
                .fillMaxWidth()
                .padding(horizontal = 4.dp)
                .graphicsLayer(colorFilter = ColorFilter.tint(accentColor)),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val magScale = lerp(1f, 1.24f, dampedDrag.pressProgress)
            tabs.forEach { tab ->
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .graphicsLayer {
                            scaleX = magScale
                            scaleY = magScale
                        },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically),
                ) {
                    Icon(tab.icon, contentDescription = null, modifier = Modifier.size(21.dp))
                    Text(tab.label, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }

        // Layer 3: Draggable & press-zooming convex refractive glass droplet lens
        Box(
            modifier = Modifier
                .padding(horizontal = 4.dp)
                .graphicsLayer {
                    translationX = if (isLtr) dampedDrag.value * tabWidth + panelOffset
                    else size.width - (dampedDrag.value + 1f) * tabWidth + panelOffset
                }
                .then(interactiveHighlight.gestureModifier)
                .then(dampedDrag.modifier)
                .drawBackdrop(
                    backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
                    shape = { Capsule() },
                    effects = {
                        val p = dampedDrag.pressProgress
                        lens(
                            refractionHeight = 10f.dp.toPx() * p,
                            refractionAmount = 14f.dp.toPx() * p,
                            chromaticAberration = true,
                        )
                    },
                    highlight = { Highlight.Default.copy(alpha = dampedDrag.pressProgress.coerceAtLeast(0.28f)) },
                    shadow = { Shadow(radius = 12.dp, alpha = dampedDrag.pressProgress) },
                    innerShadow = { InnerShadow(radius = 8.dp * dampedDrag.pressProgress, alpha = dampedDrag.pressProgress) },
                    layerBlock = {
                        scaleX = dampedDrag.scaleX
                        scaleY = dampedDrag.scaleY
                        val vel = dampedDrag.velocity / 10f
                        scaleX /= 1f - (vel * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                        scaleY *= 1f - (vel * 0.25f).fastCoerceIn(-0.2f, 0.2f)
                    },
                    onDrawSurface = {
                        val p = dampedDrag.pressProgress
                        val restTint = if (palette.isLight) Color.Black.copy(0.08f) else Color.White.copy(0.11f)
                        drawRect(restTint, alpha = 1f - p * 0.85f)
                        drawRect(accentColor.copy(alpha = 0.08f * (1f - p)))
                    },
                )
                .height(58.dp)
                .fillMaxWidth(1f / tabsCount)
        )
    }
}
