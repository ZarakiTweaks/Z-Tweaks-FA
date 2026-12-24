package com.flagship.animations.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Scroll-driven stacked card animation for option cards in Tweaks and Optimize.
 * Cards compress, scale, and tuck like a physical stack as you scroll up or down.
 */
@Composable
fun StackedAnimatedOption(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val entrance = remember { Animatable(0f) }
    var scrollFactor by remember { mutableFloatStateOf(1f) }
    var edgeDirection by remember { mutableFloatStateOf(0f) }

    val density = LocalDensity.current
    val screenHeightPx = with(density) { LocalConfiguration.current.screenHeightDp.dp.toPx() }.coerceAtLeast(1f)

    LaunchedEffect(index) {
        delay((index.coerceAtMost(8) * 35L))
        launch {
            entrance.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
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

                // Cards near the top (< 0.22) or bottom (> 0.78) compress into a deeper stack
                val topDist = ((0.22f - norm) / 0.24f).coerceIn(0f, 1f)
                val bottomDist = ((norm - 0.78f) / 0.24f).coerceIn(0f, 1f)
                val edgeDist = maxOf(topDist, bottomDist)

                scrollFactor = 1f - edgeDist
                edgeDirection = when {
                    topDist > 0f -> -1f
                    bottomDist > 0f -> 1f
                    else -> 0f
                }
            }
            .graphicsLayer {
                val e = entrance.value
                val s = scrollFactor
                val combined = (e * (0.80f + 0.20f * s)).coerceIn(0.78f, 1f)
                scaleX = combined
                scaleY = combined
                // Pronounced stack tuck toward the center when scrolling past top/bottom edges
                translationY = ((1f - e) * 24f) + ((1f - s) * 28f * -edgeDirection)
                alpha = (e * (0.30f + 0.70f * s)).coerceIn(0.28f, 1f)
                transformOrigin = TransformOrigin(0.5f, if (edgeDirection < 0f) 1f else 0f)
            }
    ) {
        content()
    }
}
