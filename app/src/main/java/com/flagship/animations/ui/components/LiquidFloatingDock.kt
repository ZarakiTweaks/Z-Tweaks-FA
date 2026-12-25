package com.flagship.animations.ui.components

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.graphics.BitmapShader
import android.graphics.Shader
import kotlin.random.Random

enum class DockTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    TWEAKS("Tweaks", Icons.Default.AutoFixHigh),
    OPTIMIZATION("Optimize", Icons.Default.Tune),
    SETTINGS("Settings", Icons.Default.Settings)
}

/**
 * Generates a tileable monochrome grain noise bitmap for the matte Acrylic texture.
 */
private fun createAcrylicNoiseBitmap(size: Int = 128): Bitmap {
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val rng = Random(42)
    val pixels = IntArray(size * size)
    for (i in pixels.indices) {
        val alpha = rng.nextInt(8, 22) // subtle matte grain (~3%–8% opacity)
        val shade = if (rng.nextBoolean()) 255 else 0
        pixels[i] = (alpha shl 24) or (shade shl 16) or (shade shl 8) or shade
    }
    bmp.setPixels(pixels, 0, size, 0, 0, size, size)
    return bmp
}

@Composable
fun LiquidFloatingDock(
    selectedTab: DockTab,
    pageOffset: Float,
    onSelectTab: (DockTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val accentColor = MaterialTheme.colorScheme.primary
    val haptics = LocalHapticFeedback.current
    val tabs = DockTab.entries

    val dockShape = remember { RoundedCornerShape(28.dp) }
    val acrylicTint = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Color(0xFF14161D).copy(alpha = 0.72f)
        } else {
            Color(0xFF14161D).copy(alpha = 0.88f)
        }
    }
    val acrylicBorderColor = remember { Color.White.copy(alpha = 0.12f) }
    val acrylicLuminosityOverlay = remember { Color(0xFF20232E).copy(alpha = 0.24f) }
    val noiseBrush = remember {
        val bmp = createAcrylicNoiseBitmap(128)
        ShaderBrush(BitmapShader(bmp, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT))
    }
    val pillFillColor = remember(accentColor) { accentColor.copy(alpha = 0.20f) }
    val pillBorderColor = remember { Color.White.copy(alpha = 0.10f) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
                .shadow(
                    elevation = 16.dp,
                    shape = dockShape,
                    ambientColor = Color.Black.copy(alpha = 0.55f),
                    spotColor = Color.Black.copy(alpha = 0.60f)
                )
                .clip(dockShape)
                .border(width = 1.dp, color = acrylicBorderColor, shape = dockShape)
        ) {
            // Acrylic Layer 1: Static gaussian blur + translucent base tint
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Modifier.blur(radius = 28.dp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
                        } else {
                            Modifier
                        }
                    )
                    .background(acrylicTint)
            )

            // Acrylic Layer 2: Luminosity tint for matte depth
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(acrylicLuminosityOverlay)
            )

            // Acrylic Layer 3: Subtle tiled noise/grain texture overlay
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(brush = noiseBrush, alpha = 0.65f)
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(5.dp)
            ) {
                val tabWidth = maxWidth / tabs.size
                val targetX = tabWidth * (selectedTab.ordinal + pageOffset).coerceIn(0f, (tabs.size - 1).toFloat())
                val indicatorOffset by animateDpAsState(
                    targetValue = targetX,
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "acrylic_pill_offset"
                )

                // Matte acrylic active tab indicator
                Box(
                    modifier = Modifier
                        .offset(x = indicatorOffset)
                        .width(tabWidth)
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(pillFillColor)
                        .border(width = 0.75.dp, color = pillBorderColor, shape = CircleShape)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val selected = tab == selectedTab
                        val interactionSource = remember { MutableInteractionSource() }
                        val pressed by interactionSource.collectIsPressedAsState()

                        val scale by animateFloatAsState(
                            targetValue = when {
                                pressed -> 0.90f
                                selected -> 1.03f
                                else -> 0.97f
                            },
                            animationSpec = spring(
                                dampingRatio = 0.72f,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "dock_scale_${tab.name}"
                        )
                        val tint by animateColorAsState(
                            targetValue = if (selected) Color.White else Color.White.copy(alpha = 0.56f),
                            label = "dock_tint_${tab.name}"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = null
                                ) {
                                    if (!selected) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                    onSelectTab(tab)
                                },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.label,
                                tint = tint,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint
                            )
                        }
                    }
                }
            }
        }
    }
}
