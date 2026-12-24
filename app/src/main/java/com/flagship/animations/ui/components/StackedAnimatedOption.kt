package com.flagship.animations.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Stacked card entrance & depth spring animation for option cards in Tweaks and Optimize.
 */
@Composable
fun StackedAnimatedOption(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progress = remember { Animatable(0f) }

    LaunchedEffect(index) {
        delay((index.coerceAtMost(8) * 42L))
        launch {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        }
    }

    val p = progress.value
    Box(
        modifier = modifier.graphicsLayer {
            val inv = (1f - p).coerceIn(0f, 1f)
            translationY = inv * 28f
            val scale = 0.94f + (0.06f * p)
            scaleX = scale
            scaleY = scale
            alpha = (0.25f + 0.75f * p).coerceIn(0f, 1f)
        }
    ) {
        content()
    }
}
