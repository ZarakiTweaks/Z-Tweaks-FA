package com.flagship.animations.ui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PointMode
import kotlin.random.Random
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp

enum class DockTab(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    HOME("Home", Icons.Default.Home),
    TWEAKS("Tweaks", Icons.Default.AutoFixHigh),
    OPTIMIZATION("Optimize", Icons.Default.Tune),
    SETTINGS("Settings", Icons.Default.Settings)
}

@Composable
fun LiquidFloatingDock(
    selectedTab: DockTab,
    pageOffset: Float,
    onSelectTab: (DockTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    val tabs = DockTab.entries
    val accent = MaterialTheme.colorScheme.primary
    Box(modifier.navigationBarsPadding().padding(horizontal = 18.dp, vertical = 12.dp)) {
        Box(
            Modifier.fillMaxWidth().height(64.dp)
                .shadow(12.dp, shape).clip(shape)
                .background(Brush.verticalGradient(listOf(
                    Color(0xCC454B59), Color(0xB8171B25)
                )))
                .drawWithCache {
                    val random = Random(42)
                    val points = List(1200) {
                        Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
                    }
                    onDrawWithContent {
                        drawContent()
                        drawPoints(points, PointMode.Points, Color.White.copy(alpha = .045f), strokeWidth = 1f)
                    }
                }
                .background(Brush.verticalGradient(listOf(
                    Color.White.copy(alpha = .12f), Color.Transparent
                )))
                .border(1.dp, Brush.verticalGradient(listOf(
                    Color.White.copy(alpha = .38f), Color.White.copy(alpha = .08f)
                )), shape)
        ) {
            BoxWithConstraints(Modifier.fillMaxSize().padding(5.dp)) {
                val width = maxWidth / tabs.size
                val position = (selectedTab.ordinal + pageOffset).coerceIn(0f, (tabs.size - 1).toFloat())
                val x by animateDpAsState(width * position, animationSpec = spring(), label = "dock")
                val pill = RoundedCornerShape(24.dp)
                Box(Modifier.offset(x = x).width(width).fillMaxHeight().clip(pill)
                    .background(Brush.verticalGradient(listOf(accent.copy(alpha = .38f), accent.copy(alpha = .16f))))
                    .border(1.dp, Color.White.copy(alpha = .12f), pill))
                Row(Modifier.fillMaxSize()) {
                    tabs.forEach { tab ->
                        val selected = tab == selectedTab
                        val tint = if (selected) Color.White else Color.White.copy(alpha = .68f)
                        Column(
                            Modifier.weight(1f).fillMaxHeight()
                                .selectable(selected = selected, role = Role.Tab) { onSelectTab(tab) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(tab.icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                            Text(tab.label, color = tint, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}

