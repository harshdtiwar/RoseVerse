package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens

enum class RoseTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    STUDY("study", "Study", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories),
    STUDENTS("students", "Students", Icons.Rounded.Groups, Icons.Outlined.Groups),
    MEMORIES("memories", "Memories", Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary),
    SPOTLIGHT("spotlight", "Spotlight", Icons.Rounded.Star, Icons.Outlined.StarOutline),
    PROFILE("profile", "Profile", Icons.Rounded.Person, Icons.Outlined.Person)
}

fun tabsForRole(isTeacher: Boolean): List<RoseTab> = if (isTeacher) {
    listOf(RoseTab.HOME, RoseTab.STUDENTS, RoseTab.MEMORIES, RoseTab.SPOTLIGHT, RoseTab.PROFILE)
} else {
    listOf(RoseTab.HOME, RoseTab.STUDY, RoseTab.MEMORIES, RoseTab.SPOTLIGHT, RoseTab.PROFILE)
}

@Composable
fun RoseBottomNavBar(
    tabs: List<RoseTab>,
    selectedTab: RoseTab,
    isTeacher: Boolean,
    onSelect: (RoseTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeAccent = if (isTeacher) RoseVerseTokens.extra.lavender else MaterialTheme.colorScheme.primary
    val activePillBg = if (isTeacher) RoseVerseTokens.extra.lavenderContainer else MaterialTheme.colorScheme.primaryContainer
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        color = Color.Transparent,
        shadowElevation = 18.dp,
        border = BorderStroke(1.5.dp, activeAccent.copy(alpha = 0.42f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF2B1C4B).copy(alpha = 0.97f), Color(0xFF150E27).copy(alpha = 0.99f))
                    )
                )
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            // Subtle top specular hairline glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.5.dp)
                    .padding(horizontal = 32.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, activeAccent.copy(alpha = 0.55f), Color.Transparent)
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = tab == selectedTab
                    val tint by animateColorAsState(
                        if (selected) Color.White else Color(0xFFB5A6D6),
                        label = "nav_tint"
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (selected && !motion.reducedMotion) 1.18f else 1f,
                        animationSpec = spring(dampingRatio = 0.48f, stiffness = Spring.StiffnessMedium),
                        label = "nav_bounce"
                    )
                    val liftY by animateFloatAsState(
                        targetValue = if (selected && !motion.reducedMotion) -4f else 0f,
                        animationSpec = spring(dampingRatio = 0.58f, stiffness = Spring.StiffnessMedium),
                        label = "nav_lift"
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("nav_${tab.route}")
                            .clip(RoundedCornerShape(18.dp))
                            .clickable {
                                RoseVerseSfx.tabSwitch(haptic, motion.soundEnabled)
                                onSelect(tab)
                            }
                            .padding(vertical = 3.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .graphicsLayer { translationY = liftY }
                                .widthIn(min = 54.dp)
                                .height(34.dp)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (selected) Brush.horizontalGradient(
                                        listOf(activeAccent.copy(alpha = 0.42f), activePillBg, activeAccent.copy(alpha = 0.30f))
                                    ) else Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                                )
                                .then(
                                    if (selected) Modifier.border(1.5.dp, activeAccent.copy(alpha = 0.85f), RoundedCornerShape(50))
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                contentDescription = tab.label,
                                tint = if (selected) Color.White else Color(0xFFB5A6D6),
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                        }
                        Spacer(Modifier.height(3.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium
                            ),
                            color = tint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (selected) {
                            Spacer(Modifier.height(2.dp))
                            Box(
                                modifier = Modifier
                                    .size(width = 16.dp, height = 3.dp)
                                    .clip(CircleShape)
                                    .background(activeAccent)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoseNavigationRail(
    tabs: List<RoseTab>,
    selectedTab: RoseTab,
    onSelect: (RoseTab) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    NavigationRail(
        containerColor = Color(0xFF1D1333),
        modifier = Modifier.padding(top = 12.dp)
    ) {
        tabs.forEach { tab ->
            val selected = tab == selectedTab
            NavigationRailItem(
                selected = selected,
                onClick = {
                    RoseVerseSfx.tabSwitch(haptic, motion.soundEnabled)
                    onSelect(tab)
                },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label
                    )
                },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag("rail_${tab.route}")
            )
        }
    }
}
