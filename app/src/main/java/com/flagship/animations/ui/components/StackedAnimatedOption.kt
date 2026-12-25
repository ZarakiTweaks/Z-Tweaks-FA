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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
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

@Composable
fun StackedAnimatedOption(
    index: Int,
    modifier: Modifier = Modifier,
    animateOnceKey: Any = Unit,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.premiumCascadeEntry(index = index, animateOnceKey = animateOnceKey)
    ) {
        content()
    }
}
