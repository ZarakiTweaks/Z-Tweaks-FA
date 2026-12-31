package com.flagship.animations.ui.components

import android.graphics.RenderEffect as AndroidRenderEffect
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import com.flagship.animations.core.DockConfig
import com.flagship.animations.ui.theme.LocalIsDarkTheme
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

enum class DockTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    TWEAKS("Tweaks", Icons.Default.AutoFixHigh),
    OPTIMIZATION("Optimize", Icons.Default.Tune),
    SETTINGS("Settings", Icons.Default.Settings)
}

/**
 * TrueColorOS / Kyant AndroidLiquidGlass-inspired LiquidBottomTabs floating dock.
 *
 * Uses Compose's GraphicsLayer backdrop capture + RenderEffect blur (API 31+) to render
 * real-time refracted frosted glass of the scrolling content beneath the dock, paired with
 * a damped drag-to-switch capsule lens, interactive press glow, and directional specular rim.
 * Gracefully falls back to a high-contrast translucent tinted pill on API < 31.
 */
@Composable
fun LiquidFloatingDock(
    selectedTab: DockTab,
    pageOffset: Float,
    onSelectTab: (DockTab) -> Unit,
    modifier: Modifier = Modifier,
    backdropLayer: GraphicsLayer? = null,
    backdropOriginInRoot: Offset = Offset.Zero,
    backdropInvalidateKey: () -> Int = { 0 },
    dockConfig: DockConfig = DockConfig()
) {
    val tabs = DockTab.entries
    val accentColor = MaterialTheme.colorScheme.primary
    val isDark = LocalIsDarkTheme.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current

    val onSelectTabState by rememberUpdatedState(onSelectTab)
    val selectedTabState by rememberUpdatedState(selectedTab)
    val supportsRealBlur = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val dockShape = remember(dockConfig.cornerRadiusDp) { RoundedCornerShape(dockConfig.cornerRadiusDp.dp) }

    // Track dock top-left in root coordinates so the backdrop slice aligns pixel-for-pixel
    var dockOriginInRoot by remember { mutableStateOf(Offset.Zero) }
    var dockMeasured by remember { mutableStateOf(false) }

    // Damped drag/press state (mirrors TrueColorOS DampedDragAnimation + InteractiveHighlight)
    var isDragging by remember { mutableStateOf(false) }
    var isPressed by remember { mutableStateOf(false) }
    var touchPosition by remember { mutableStateOf(Offset.Zero) }
    var lastHapticTab by remember { mutableIntStateOf(selectedTab.ordinal) }
    val dragIndex = remember { Animatable(selectedTab.ordinal.toFloat()) }
    var dragFraction by remember { mutableFloatStateOf(selectedTab.ordinal.toFloat()) }

    val pagerContinuousIndex = (selectedTab.ordinal + pageOffset).coerceIn(0f, (tabs.lastIndex).toFloat())

    // Keep dragIndex synced when not actively dragging
    LaunchedEffect(pagerContinuousIndex, isDragging) {
        if (!isDragging) {
            dragIndex.snapTo(pagerContinuousIndex)
        }
    }

    val activeIndex = if (isDragging) dragFraction else dragIndex.value

    // Subtle lift & capsule stretch while pressed/dragging
    val dockPressScale by animateFloatAsState(
        targetValue = if (isPressed) 1.015f else 1f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid_dock_scale"
    )
    val lensScaleX by animateFloatAsState(
        targetValue = if (isDragging) 1.12f else if (isPressed) 1.06f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "liquid_lens_sx"
    )
    val lensScaleY by animateFloatAsState(
        targetValue = if (isDragging) 1.18f else if (isPressed) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.62f, stiffness = Spring.StiffnessMedium),
        label = "liquid_lens_sy"
    )
    val highlightAlpha by animateFloatAsState(
        targetValue = if (isPressed || isDragging) 0.28f else 0f,
        animationSpec = spring(dampingRatio = 0.8f, stiffness = Spring.StiffnessMediumLow),
        label = "liquid_touch_glow"
    )

    val blurRadiusPx = with(density) { dockConfig.blurRadiusDp.dp.toPx() }
    val backdropBlurEffect = remember(supportsRealBlur, blurRadiusPx) {
        if (supportsRealBlur && blurRadiusPx >= 0.5f) {
            AndroidRenderEffect.createBlurEffect(
                blurRadiusPx,
                blurRadiusPx,
                Shader.TileMode.CLAMP
            ).asComposeRenderEffect()
        } else {
            null
        }
    }

    val fillAlpha = if (supportsRealBlur) {
        (1f - dockConfig.transparency).coerceIn(0.05f, 1f)
    } else {
        (1f - dockConfig.transparency * 0.45f).coerceIn(0.65f, 0.96f)
    }
    val baseGlassColor = remember(isDark, dockConfig.autoThemeColor, dockConfig.customBgColorArgb) {
        if (dockConfig.autoThemeColor || dockConfig.customBgColorArgb == null) {
            if (isDark) Color(0xFF141720) else Color(0xFFF7F8FD)
        } else {
            Color(dockConfig.customBgColorArgb)
        }
    }
    val glassTint = baseGlassColor.copy(alpha = fillAlpha)
    val rimBaseColor = if (isDark) Color.White else Color(0xFF181B28)
    val outerRimBrush = remember(rimBaseColor, dockConfig.borderOpacity) {
        val op = dockConfig.borderOpacity.coerceIn(0f, 1f)
        Brush.verticalGradient(
            0f to rimBaseColor.copy(alpha = op),
            0.35f to rimBaseColor.copy(alpha = op * 0.28f),
            0.70f to rimBaseColor.copy(alpha = op * 0.18f),
            1f to rimBaseColor.copy(alpha = op * 0.62f)
        )
    }
    val glowColor = remember(accentColor, dockConfig.edgeGlowColorArgb) {
        dockConfig.edgeGlowColorArgb?.let { Color(it) } ?: accentColor
    }
    val innerSheenBrush = remember(isDark) {
        val sheenColor = if (isDark) Color.White else Color.White
        val topAlpha = if (isDark) 0.14f else 0.42f
        Brush.verticalGradient(
            0f to sheenColor.copy(alpha = topAlpha),
            0.40f to sheenColor.copy(alpha = 0.03f),
            1f to Color.Transparent
        )
    }
    val lensFillBrush = remember(accentColor, isDark) {
        if (isDark) {
            Brush.verticalGradient(
                0f to Color.White.copy(alpha = 0.22f),
                0.55f to accentColor.copy(alpha = 0.18f),
                1f to Color.White.copy(alpha = 0.08f)
            )
        } else {
            Brush.verticalGradient(
                0f to accentColor.copy(alpha = 0.18f),
                0.55f to accentColor.copy(alpha = 0.12f),
                1f to Color.White.copy(alpha = 0.35f)
            )
        }
    }
    val lensRimBrush = remember(accentColor, isDark) {
        val edge = if (isDark) Color.White else accentColor
        Brush.verticalGradient(
            0f to edge.copy(alpha = 0.48f),
            0.5f to accentColor.copy(alpha = 0.22f),
            1f to edge.copy(alpha = 0.26f)
        )
    }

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
                .onGloballyPositioned { coords ->
                    val pos = coords.positionInRoot()
                    if (!dockMeasured || abs(pos.x - dockOriginInRoot.x) > 0.5f || abs(pos.y - dockOriginInRoot.y) > 0.5f) {
                        dockOriginInRoot = pos
                        dockMeasured = true
                    }
                }
                .graphicsLayer {
                    scaleX = dockPressScale
                    scaleY = dockPressScale
                }
                .shadow(
                    elevation = if (dockConfig.edgeGlowEnabled) (10 + dockConfig.edgeGlowIntensity * 14).dp else 20.dp,
                    shape = dockShape,
                    ambientColor = if (dockConfig.edgeGlowEnabled) glowColor.copy(alpha = dockConfig.edgeGlowIntensity * 0.50f) else Color.Black.copy(alpha = if (isDark) 0.58f else 0.18f),
                    spotColor = if (dockConfig.edgeGlowEnabled) glowColor.copy(alpha = dockConfig.edgeGlowIntensity * 0.62f) else Color.Black.copy(alpha = if (isDark) 0.65f else 0.22f)
                )
                .clip(dockShape)
                .then(
                    if (dockConfig.borderThicknessDp > 0.05f && dockConfig.borderOpacity > 0.01f) {
                        Modifier.border(width = dockConfig.borderThicknessDp.dp, brush = outerRimBrush, shape = dockShape)
                    } else {
                        Modifier
                    }
                )
                .then(
                    if (dockConfig.edgeGlowEnabled && dockConfig.edgeGlowIntensity > 0.01f) {
                        Modifier.border(
                            width = dockConfig.edgeGlowWidthDp.dp,
                            color = glowColor.copy(alpha = (dockConfig.edgeGlowIntensity * (if (isDark) 0.55f else 0.65f)).coerceIn(0f, 1f)),
                            shape = dockShape
                        )
                    } else {
                        Modifier
                    }
                )
        ) {
            // Layer 1: Live blurred backdrop captured from scrolling content behind the dock
            if (backdropLayer != null && supportsRealBlur && backdropBlurEffect != null && dockMeasured) {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            renderEffect = backdropBlurEffect
                            clip = true
                        }
                ) {
                    // Read draw-phase tick so this canvas redraws on every vertical/horizontal scroll frame
                    val frameKey = backdropInvalidateKey()
                    if (frameKey != Int.MIN_VALUE && size.width > 0f && size.height > 0f) {
                        val dx = backdropOriginInRoot.x - dockOriginInRoot.x
                        val dy = backdropOriginInRoot.y - dockOriginInRoot.y
                        clipRect {
                            translate(left = dx, top = dy) {
                                drawLayer(backdropLayer)
                            }
                        }
                    }
                }
            }

            // Layer 2: Restrained liquid glass tint
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(glassTint)
            )

            // Layer 3: Directional top specular sheen
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(innerSheenBrush)
            )

            // Layer 4: Interactive press/drag radial glow (TrueColorOS InteractiveHighlight)
            if (highlightAlpha > 0.005f) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val radius = size.height * 1.45f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = highlightAlpha),
                                accentColor.copy(alpha = highlightAlpha * 0.45f),
                                Color.Transparent
                            ),
                            center = touchPosition,
                            radius = radius
                        ),
                        radius = radius,
                        center = touchPosition
                    )
                }
            }

            // Layer 5: Interactive capsule lens + tabs
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp)
                    .pointerInput(tabs.size) {
                        val slotWidthPx = (size.width.toFloat() / tabs.size).coerceAtLeast(1f)
                        awaitEachGesture {
                            var moved = false
                            val down = awaitFirstDown(requireUnconsumed = false)
                            try {
                                isPressed = true
                                touchPosition = down.position
                                val startX = down.position.x
                                lastHapticTab = ((startX / slotWidthPx).toInt()).coerceIn(0, tabs.lastIndex)

                                do {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    touchPosition = change.position
                                    val deltaX = abs(change.position.x - startX)
                                    if (deltaX > 10f) {
                                        moved = true
                                        isDragging = true
                                    }
                                    if (isDragging) {
                                        val frac = ((change.position.x / slotWidthPx) - 0.5f)
                                            .coerceIn(0f, tabs.lastIndex.toFloat())
                                        dragFraction = frac
                                        val hoveredTab = frac.roundToInt().coerceIn(0, tabs.lastIndex)
                                        if (hoveredTab != lastHapticTab) {
                                            lastHapticTab = hoveredTab
                                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        }
                                    }
                                    change.consume()
                                } while (event.changes.any { it.pressed })

                                val targetIndex = if (moved) {
                                    dragFraction.roundToInt().coerceIn(0, tabs.lastIndex)
                                } else {
                                    (down.position.x / slotWidthPx).toInt().coerceIn(0, tabs.lastIndex)
                                }

                                val currentTabIndex = selectedTabState.ordinal
                                if (targetIndex != currentTabIndex) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    if (moved) {
                                        scope.launch { dragIndex.snapTo(dragFraction) }
                                    }
                                } else if (moved) {
                                    scope.launch {
                                        dragIndex.snapTo(dragFraction)
                                        dragIndex.animateTo(
                                            targetValue = targetIndex.toFloat(),
                                            animationSpec = spring(
                                                dampingRatio = 0.72f,
                                                stiffness = Spring.StiffnessMediumLow
                                            )
                                        )
                                    }
                                }
                                onSelectTabState(tabs[targetIndex])
                            } finally {
                                isPressed = false
                                isDragging = false
                            }
                        }
                    }
            ) {
                val tabWidthPx = with(density) { (maxWidth / tabs.size).toPx() }
                val tabWidthDp = maxWidth / tabs.size

                // Single sliding liquid lens capsule
                Box(
                    modifier = Modifier
                        .width(tabWidthDp)
                        .fillMaxHeight()
                        .graphicsLayer {
                            translationX = activeIndex * tabWidthPx
                            scaleX = lensScaleX
                            scaleY = lensScaleY
                        }
                        .clip(CircleShape)
                        .background(lensFillBrush)
                        .border(width = 0.85.dp, brush = lensRimBrush, shape = CircleShape)
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    tabs.forEach { tab ->
                        val isSelected = tab == selectedTab
                        val proximity = (1f - abs(activeIndex - tab.ordinal)).coerceIn(0f, 1f)
                        val iconScale = 0.96f + (0.08f * proximity)
                        val activeTint = if (isDark) Color.White else accentColor
                        val inactiveTint = if (isDark) Color.White.copy(alpha = 0.58f) else Color(0xFF3E445A)
                        val tint by animateColorAsState(
                            targetValue = if (isSelected || proximity > 0.55f) activeTint else inactiveTint,
                            label = "liquid_tab_tint_${tab.name}"
                        )

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .semantics {
                                    role = Role.Tab
                                    selected = isSelected
                                }
                                .graphicsLayer {
                                    scaleX = iconScale
                                    scaleY = iconScale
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
                                fontWeight = if (isSelected || proximity > 0.55f) FontWeight.SemiBold else FontWeight.Medium,
                                color = tint,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}
