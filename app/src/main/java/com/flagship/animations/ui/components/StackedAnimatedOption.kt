package com.flagship.animations.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Tight GPU-only cascading entrance for list/card items.
 * Stagger is capped at the first 6 visible items; items >= 6 snap directly to 1f.
 */
fun Modifier.premiumCascadeEntry(
    index: Int,
    animateOnceKey: Any = Unit
): Modifier = composed {
    val shouldAnimate = index < 6
    val progress = remember(animateOnceKey, index) { Animatable(if (shouldAnimate) 0f else 1f) }
    val alphaAnim = remember(animateOnceKey, index) { Animatable(if (shouldAnimate) 0f else 1f) }
    val travelPx = with(LocalDensity.current) { 18.dp.toPx() }

    LaunchedEffect(animateOnceKey, index) {
        if (shouldAnimate) {
            delay(index * 32L)
            launch {
                progress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.85f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                alphaAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 190)
                )
            }
        }
    }

    this.graphicsLayer {
        val p = progress.value
        translationY = (1f - p) * travelPx
        val s = 0.965f + (0.035f * p)
        scaleX = s
        scaleY = s
        alpha = alphaAnim.value
    }
}

/**
 * Progressive depth curve for overlapping/stacked deck cards.
 * depth = 0f is front/expanded; clamped to 0..3.
 */
fun Modifier.stackedCardDepth(
    depth: Int,
    shape: Shape = RoundedCornerShape(22.dp)
): Modifier = composed {
    val clampedDepth = depth.coerceIn(0, 3).toFloat()
    val animatedDepth by animateFloatAsState(
        targetValue = clampedDepth,
        animationSpec = spring(
            dampingRatio = 0.80f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "stacked_card_depth"
    )
    val peekPx = with(LocalDensity.current) { (animatedDepth * 14f).dp.toPx() }
    val borderAlpha = if (depth == 0) 0.16f else 0.06f

    this
        .zIndex(10f - animatedDepth)
        .border(1.dp, Color.White.copy(alpha = borderAlpha), shape)
        .graphicsLayer {
            transformOrigin = TransformOrigin(0.5f, 0f)
            val s = 1f - (animatedDepth * 0.045f)
            scaleX = s
            scaleY = s
            translationY = peekPx
            alpha = (1f - (animatedDepth * 0.16f)).coerceIn(0.4f, 1f)
        }
}

/**
 * Scroll-driven stacked card animation for option cards in Tweaks and Optimize.
 * Combines a crisp staggered entrance with live scroll-position tracking so cards
 * compress, scale, tuck, and fade smoothly like a physical deck as you scroll.
 */
@Composable
fun StackedAnimatedOption(
    index: Int,
    modifier: Modifier = Modifier,
    animateOnceKey: Any = Unit,
    content: @Composable () -> Unit
) {
    val shouldAnimateEntrance = index < 6
    val entrance = remember(animateOnceKey, index) { Animatable(if (shouldAnimateEntrance) 0f else 1f) }
    val entranceAlpha = remember(animateOnceKey, index) { Animatable(if (shouldAnimateEntrance) 0f else 1f) }
    var scrollFactor by remember { mutableFloatStateOf(1f) }
    var edgeDirection by remember { mutableFloatStateOf(0f) }

    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.toPx() }.coerceAtLeast(1f)
    val entranceTravelPx = with(density) { 20.dp.toPx() }
    val stackTuckPx = with(density) { 22.dp.toPx() }

    LaunchedEffect(animateOnceKey, index) {
        if (shouldAnimateEntrance) {
            delay(index * 32L)
            launch {
                entrance.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioLowBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }
            launch {
                entranceAlpha.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 190)
                )
            }
        }
    }

    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                val y = coords.positionInWindow().y
                val h = coords.size.height.toFloat().coerceAtLeast(1f)
                val centerY = y + h * 0.5f

                // Normalize position: 0f = top edge, 1f = bottom edge
                val norm = (centerY / screenHeightPx).coerceIn(-0.2f, 1.2f)

                // Cards near the top (< 0.22) or bottom (> 0.78) compress into a stack
                val topDist = ((0.22f - norm) / 0.24f).coerceIn(0f, 1f)
                val bottomDist = ((norm - 0.78f) / 0.24f).coerceIn(0f, 1f)
                val edgeDist = maxOf(topDist, bottomDist)

                val newFactor = 1f - edgeDist
                val newDir = when {
                    topDist > 0f -> -1f
                    bottomDist > 0f -> 1f
                    else -> 0f
                }
                if (kotlin.math.abs(newFactor - scrollFactor) > 0.004f) {
                    scrollFactor = newFactor
                }
                if (newDir != edgeDirection) {
                    edgeDirection = newDir
                }
            }
            .graphicsLayer {
                val e = entrance.value
                val s = scrollFactor
                val scale = (0.965f + 0.035f * e) * (0.82f + 0.18f * s)
                scaleX = scale.coerceIn(0.80f, 1f)
                scaleY = scale.coerceIn(0.80f, 1f)
                translationY = ((1f - e) * entranceTravelPx) + ((1f - s) * stackTuckPx * -edgeDirection)
                alpha = (entranceAlpha.value * (0.34f + 0.66f * s)).coerceIn(0.30f, 1f)
                transformOrigin = TransformOrigin(0.5f, if (edgeDirection < 0f) 1f else 0f)
            }
    ) {
        content()
    }
}
