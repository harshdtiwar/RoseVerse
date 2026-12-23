package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClassRosterEntry
import com.example.data.LoadState
import com.example.data.ROJ_BADGE_TITLES
import com.example.data.RojRockstar
import com.example.data.Spotlight
import com.example.ui.components.HashtagChipsRow
import com.example.ui.components.MentionHashtagText
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseErrorState
import com.example.ui.components.RoseTopBar
import com.example.ui.components.SafeAvatarImage
import com.example.ui.components.SafeMediaImage
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.theme.BackdropStyle
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.BubblegumFontFamily
import com.example.ui.theme.CosmicVideoBackdrop
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.GoldenLaurelWreath
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SparkleBurstOverlay
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.SunburstRaysOverlay
import com.example.ui.theme.shimmerSweep

@Composable
fun SpotlightScreen(
    isTeacher: Boolean,
    currentUserId: String,
    spotlightsState: LoadState<List<Spotlight>>,
    rojRockstarsState: LoadState<List<RojRockstar>>,
    roster: List<ClassRosterEntry>,
    onCreateSpotlight: () -> Unit,
    onCreateRojRockstar: (studentNames: List<String>, badgeTitle: String, reason: String) -> Unit,
    onLikeRojRockstar: (String) -> Unit,
    onDeleteRojRockstar: (String) -> Unit,
    onReact: (String) -> Unit,
    onDelete: (String) -> Unit,
    onHashtagClick: (String) -> Unit,
    onStudentClick: (ClassRosterEntry) -> Unit
) {
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    var activeIndex by remember { mutableIntStateOf(0) }
    var sectionTab by remember { mutableIntStateOf(0) } // 0 = Star of the Week, 1 = Roj Rockstar
    var showRockstarComposer by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop(style = if (sectionTab == 1) BackdropStyle.ROCKSTAR else BackdropStyle.COSMIC)
        Image(
            painter = painterResource(R.drawable.bg_spotlight_rays),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize().alpha(0.16f)
        )
        SunburstRaysOverlay(
            modifier = Modifier.fillMaxSize().alpha(0.18f),
            rayColor = Color(0xFFFFD54F),
            rayCount = 16
        )

        Scaffold(
            containerColor = Color.Transparent,
            floatingActionButton = {
                if (isTeacher) {
                    FloatingActionButton(
                        onClick = {
                            if (sectionTab == 1) {
                                RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                                showRockstarComposer = true
                            } else {
                                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                onCreateSpotlight()
                            }
                        },
                        shape = CircleShape,
                        containerColor = Color(0xFFD48806),
                        contentColor = Color.White,
                        modifier = Modifier
                            .padding(bottom = 12.dp)
                            .border(2.dp, Color(0xFFFFE58F).copy(alpha = 0.8f), CircleShape)
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = if (sectionTab == 1) "Add Roj Rockstar" else "Create Spotlight", modifier = Modifier.size(28.dp))
                    }
                }
            }
        ) { innerPadding ->
            Column(modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding())) {
                RoseTopBar(title = "Rose Spotlight", subtitle = "Star of the Week & Roj Rockstar")

                // Glossy 3D Mode Switcher: Star of the Week | Roj Rockstar
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    listOf(
                        Triple(0, "Star of the Week", Icons.Rounded.Star),
                        Triple(1, "Roj Rockstar", Icons.Rounded.AutoAwesome)
                    ).forEach { (idx, label, icon) ->
                        val active = sectionTab == idx
                        com.example.ui.components.AnimatedPillTab(
                            label = label,
                            selected = active,
                            accentColor = Color(0xFFFFB703),
                            selectedShadow = Color(0xFF8C5A00),
                            selectedContentColor = Color(0xFF2B1600),
                            icon = icon,
                            onClick = {
                                sectionTab = idx
                                RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                if (sectionTab == 1) {
                    RojRockstarTabContent(
                        isTeacher = isTeacher,
                        currentUserId = currentUserId,
                        rockstarsState = rojRockstarsState,
                        onOpenComposer = { showRockstarComposer = true },
                        onLike = onLikeRojRockstar,
                        onDelete = onDeleteRojRockstar
                    )
                } else when (spotlightsState) {
                    is LoadState.Loading -> Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ShimmerCardPlaceholder(height = 360.dp)
                    }
                    is LoadState.Error -> RoseErrorState(spotlightsState.message)
                    is LoadState.Success -> {
                        val list = spotlightsState.data
                        if (list.isEmpty()) {
                            Box(
                                modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                RoseEmptyState(
                                    title = "No Star of the Week yet!",
                                    subtitle = if (isTeacher) {
                                        "Tap + to celebrate a student with @mention — their profile photo appears inside the Golden Laurel Wreath automatically!"
                                    } else {
                                        "Keep shining! When your teacher highlights classmates, their Golden Laurel cards will glow right here."
                                    },
                                    illustrationRes = R.drawable.img_star_empty,
                                    actionLabel = if (isTeacher) "Create Spotlight" else null,
                                    actionIcon = Icons.Rounded.Star,
                                    accentColor = Color(0xFFD48806),
                                    shadowColor = Color(0xFF8A5400),
                                    onAction = if (isTeacher) onCreateSpotlight else null
                                )
                            }
                        } else {
                            val safeIndex = activeIndex.coerceIn(0, list.lastIndex)
                            val spotlight = list[safeIndex]

                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                item {
                                    AnimatedContent(
                                        targetState = spotlight,
                                        transitionSpec = {
                                            (slideInHorizontally { it / 2 } + fadeIn()) togetherWith
                                                (slideOutHorizontally { -it / 2 } + fadeOut())
                                        },
                                        label = "spotlight_card_anim"
                                    ) { sp ->
                                        SpotlightLaurelHero(
                                            spotlight = sp,
                                            roster = roster,
                                            isTeacher = isTeacher,
                                            onReact = {
                                                RoseVerseSfx.heart(haptic, motion.soundEnabled)
                                                onReact(sp.id)
                                            },
                                            onDelete = { onDelete(sp.id) },
                                            onHashtagClick = onHashtagClick,
                                            onStudentClick = onStudentClick
                                        )
                                    }
                                }

                                // Page dots + Glossy Magenta Next Button matching Image 1 panel 7!
                                if (list.size > 1) {
                                    item {
                                        Row(
                                            modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 96.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                list.indices.forEach { idx ->
                                                    Box(
                                                        modifier = Modifier
                                                            .size(if (idx == safeIndex) 12.dp else 8.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                if (idx == safeIndex) MaterialTheme.colorScheme.primary
                                                                else extra.rosePetal.copy(alpha = 0.6f)
                                                            )
                                                            .clickable {
                                                                RoseVerseSfx.tabSwitch(haptic, motion.soundEnabled)
                                                                activeIndex = idx
                                                            }
                                                    )
                                                }
                                            }
                                            Playful3DButton(
                                                text = "Next ›",
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                shadowColor = extra.roseDeep,
                                                testTag = "spotlight_next_btn",
                                                onClick = {
                                                    RoseVerseSfx.sparkle(motion.soundEnabled)
                                                    activeIndex = (safeIndex + 1) % list.size
                                                },
                                                modifier = Modifier.width(140.dp)
                                            )
                                        }
                                    }
                                } else {
                                    item { Spacer(Modifier.height(96.dp)) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRockstarComposer) {
        RojRockstarComposerDialog(
            roster = roster,
            onDismiss = { showRockstarComposer = false },
            onPublish = { names, badge, reason ->
                showRockstarComposer = false
                onCreateRojRockstar(names, badge, reason)
            }
        )
    }
}

@Composable
private fun RojRockstarTabContent(
    isTeacher: Boolean,
    currentUserId: String,
    rockstarsState: LoadState<List<RojRockstar>>,
    onOpenComposer: () -> Unit,
    onLike: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val list = (rockstarsState as? LoadState.Success)?.data.orEmpty()
    var confirmDelete by remember { mutableStateOf<RojRockstar?>(null) }

    if (list.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
            contentAlignment = Alignment.Center
        ) {
            RoseEmptyState(
                title = "No Roj Rockstar yet today!",
                subtitle = if (isTeacher) "Tap + to pick today's Daily Star Kids and celebrate their awesome work!"
                else "Check back soon — your teacher spotlights daily star students right here!",
                illustrationRes = R.drawable.img_star_empty,
                actionLabel = if (isTeacher) "Add Roj Rockstar" else null,
                actionIcon = Icons.Rounded.AutoAwesome,
                accentColor = Color(0xFFD48806),
                shadowColor = Color(0xFF8A5400),
                onAction = if (isTeacher) onOpenComposer else null
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 108.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(list, key = { it.id }) { star ->
                val isLiked = currentUserId in star.likedByUids
                var starSparkleTrigger by remember { mutableIntStateOf(0) }
                SpringEntrance(delayMillis = 40) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color(0xFF2D1E14).copy(alpha = 0.94f),
                        border = BorderStroke(2.dp, Color(0xFFFFD166)),
                        shadowElevation = 8.dp,
                        modifier = Modifier.fillMaxWidth().shimmerSweep(durationMs = 3000, color = Color(0xFFFFE58F).copy(alpha = 0.16f))
                    ) {
                        Box {
                            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                    Surface(shape = RoundedCornerShape(50), color = Color(0xFFFFB703)) {
                                        Row(Modifier.padding(horizontal = 12.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(Icons.Rounded.Star, null, tint = Color(0xFF331B00), modifier = Modifier.size(16.dp))
                                            Text(star.badgeTitle, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF2A1600))
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(star.dateLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE58F))
                                        if (isTeacher) {
                                            IconButton(onClick = { confirmDelete = star }) {
                                                Icon(Icons.Rounded.DeleteOutline, "Delete Roj Rockstar", tint = Color(0xFFFF9EB8))
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = star.studentNames.joinToString(" • "),
                                    fontFamily = BubblegumFontFamily,
                                    fontSize = 26.sp,
                                    color = Color.White
                                )
                                Text(
                                    text = star.reason,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFFF3DB)
                                )
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("— ${star.authorName}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD166))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isLiked) Color(0xFF6B1E47) else Color(0xFF3E2B1E),
                                        border = BorderStroke(1.5.dp, if (isLiked) Color(0xFFFF82B2) else Color(0xFFFFD166).copy(alpha = 0.6f)),
                                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable {
                                            starSparkleTrigger += 1
                                            RoseVerseSfx.crystalChime(motion.soundEnabled)
                                            RoseVerseSfx.heart(haptic, motion.soundEnabled)
                                            onLike(star.id)
                                        }
                                    ) {
                                        Row(Modifier.padding(horizontal = 14.dp, vertical = 7.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Icon(if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder, "Cheer", tint = if (isLiked) Color(0xFFFF82B2) else Color.White, modifier = Modifier.size(18.dp))
                                            Text("${star.reactionCount}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                        }
                                    }
                                }
                            }
                            SparkleBurstOverlay(
                                triggerKey = starSparkleTrigger,
                                accentColor = Color(0xFFFFD166),
                                modifier = Modifier.matchParentSize()
                            )
                        }
                    }
                }
            }
        }
    }

    confirmDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Remove Roj Rockstar?", color = Color.White) },
            text = { Text("Remove ${target.studentNames.joinToString(", ")} from today's daily stars?", color = Color(0xFFE6DCFF)) },
            confirmButton = {
                TextButton(onClick = { onDelete(target.id); confirmDelete = null }) { Text("Delete", color = Color(0xFFFF82A8)) }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = null }) { Text("Cancel", color = Color.White) }
            }
        )
    }
}

@Composable
fun RojRockstarComposerDialog(
    roster: List<ClassRosterEntry>,
    onDismiss: () -> Unit,
    onPublish: (studentNames: List<String>, badgeTitle: String, reason: String) -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    var namesInput by remember { mutableStateOf("") }
    var selectedBadge by remember { mutableStateOf(ROJ_BADGE_TITLES.first()) }
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF23183F),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Star, null, tint = Color(0xFFFFD166))
                Text("Add Roj Rockstar", fontFamily = BubblegumFontFamily, fontSize = 24.sp, color = Color.White)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = namesInput,
                    onValueChange = { namesInput = it },
                    label = { Text("Student Name(s) (comma-separated)") },
                    placeholder = { Text("e.g., Aarav, Diya, Kabir") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFD166),
                        unfocusedBorderColor = Color(0xFF7B66B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFFFE58F),
                        unfocusedLabelColor = Color(0xFFD8CCFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                if (roster.isNotEmpty()) {
                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        roster.filter { it.role != "teacher" }.take(12).forEach { st ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xFF33265A),
                                border = BorderStroke(1.dp, Color(0xFFFFD166).copy(alpha = 0.6f)),
                                modifier = Modifier.clip(RoundedCornerShape(50)).clickable {
                                    namesInput = if (namesInput.isBlank()) st.displayName else "$namesInput, ${st.displayName}"
                                    RoseVerseSfx.tap(haptic, motion.soundEnabled)
                                }
                            ) {
                                Text("+ ${st.displayName}", style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                            }
                        }
                    }
                }
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ROJ_BADGE_TITLES.forEach { badge ->
                        val active = badge == selectedBadge
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) Color(0xFFFFB703) else Color(0xFF30244F),
                            border = BorderStroke(1.dp, if (active) Color.White else Color(0xFF7B66B8)),
                            modifier = Modifier.clip(RoundedCornerShape(50)).clickable {
                                selectedBadge = badge
                                RoseVerseSfx.checkbox(haptic, motion.soundEnabled)
                            }
                        ) {
                            Text(badge, style = MaterialTheme.typography.labelSmall, color = if (active) Color(0xFF2B1700) else Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                        }
                    }
                }
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Why are they today's star?") },
                    placeholder = { Text("Great teamwork, neat homework, super kindness!") },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFFFFD166),
                        unfocusedBorderColor = Color(0xFF7B66B8),
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedLabelColor = Color(0xFFFFE58F),
                        unfocusedLabelColor = Color(0xFFD8CCFF)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Playful3DButton(
                text = "Publish!",
                containerColor = Color(0xFFC87E00),
                shadowColor = Color(0xFF7D4E00),
                enabled = namesInput.isNotBlank(),
                onClick = {
                    val parsed = namesInput.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                    onPublish(parsed, selectedBadge, reason)
                },
                modifier = Modifier.width(132.dp)
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color.White) }
        }
    )
}

@Composable
private fun SpotlightLaurelHero(
    spotlight: Spotlight,
    roster: List<ClassRosterEntry>,
    isTeacher: Boolean,
    onReact: () -> Unit,
    onDelete: () -> Unit,
    onHashtagClick: (String) -> Unit,
    onStudentClick: (ClassRosterEntry) -> Unit
) {
    val extra = RoseVerseTokens.extra
    val firstUid = spotlight.mentionedUids.firstOrNull()
    val firstRosterEntry = roster.firstOrNull { it.userId == firstUid }
    val firstPhoto = firstRosterEntry?.photoData.orEmpty()
    val firstName = spotlight.mentionedNames.firstOrNull() ?: "Class Star"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // ===== ORNATE GOLDEN LAUREL WREATH + REAL STUDENT PHOTO + CROWN STAR =====
        Box(
            modifier = Modifier.size(216.dp),
            contentAlignment = Alignment.Center
        ) {
            GoldenLaurelWreath(modifier = Modifier.fillMaxSize())
            Box(
                modifier = Modifier
                    .size(134.dp)
                    .clip(CircleShape)
                    .border(4.dp, Color(0xFFFFD54F), CircleShape)
                    .clickable { firstRosterEntry?.let(onStudentClick) }
            ) {
                SafeAvatarImage(
                    name = firstName,
                    photoData = firstPhoto,
                    size = 134.dp,
                    borderColor = Color(0xFFFFE57F)
                )
            }
            // Gold Ribbon Banner overlapping bottom of laurel wreath!
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Transparent,
                shadowElevation = 8.dp,
                border = BorderStroke(2.dp, Color(0xFFFFF3B0)),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFFB300), Color(0xFFFFD54F), Color(0xFFFFB300))))
                    .shimmerSweep(durationMs = 2200, color = Color.White.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = spotlight.achievementType,
                        fontFamily = FredokaFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF4B2800)
                    )
                    Spacer(Modifier.width(5.dp))
                    Icon(Icons.Rounded.Star, null, tint = Color(0xFF7A4400), modifier = Modifier.size(18.dp))
                }
            }
        }

        // Student Name(s)
        Text(
            text = spotlight.mentionedNames.joinToString(" & ").ifBlank { "Class 7 – Rose Star" },
            fontFamily = BalooFontFamily,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            color = if (extra.isDark) Color(0xFFFFF3B0) else Color(0xFF3E1838),
            textAlign = TextAlign.Center
        )
        if (spotlight.achievementTitle.isNotBlank()) {
            Text(
                text = spotlight.achievementTitle,
                style = MaterialTheme.typography.titleMedium,
                color = if (extra.isDark) Color(0xFFEBD9FF) else Color(0xFF6B3C63),
                textAlign = TextAlign.Center
            )
        }

        // Warm Cream Quoted Teacher Appreciation Card matching Image 1 panel 7!
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = if (extra.isDark) Color(0xFF35284A) else Color(0xFFFFF7E4),
            border = BorderStroke(2.dp, extra.gold.copy(alpha = 0.7f)),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .shimmerSweep(durationMs = 3400, color = Color.White.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                MentionHashtagText(
                    text = "“${spotlight.message}”",
                    baseColor = if (extra.isDark) Color(0xFFFFF3DB) else Color(0xFF4A3114),
                    onHashtagClick = onHashtagClick
                )
                Text(
                    text = "— ${spotlight.authorName}",
                    style = MaterialTheme.typography.titleSmall.copy(fontStyle = FontStyle.Italic),
                    color = if (extra.isDark) extra.gold else Color(0xFF8C5500)
                )
            }
        }

        // Optional attached photo
        if (spotlight.mediaData.isNotBlank()) {
            SafeMediaImage(
                spotlight.mediaData,
                spotlight.achievementTitle,
                Modifier.fillMaxWidth().height(160.dp)
            )
        }

        // Lavender Week Pill matching Image 1 panel 7!
        Surface(
            shape = RoundedCornerShape(50),
            color = extra.lavenderContainer,
            border = BorderStroke(1.5.dp, extra.lavender.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.CalendarMonth, null, tint = extra.lavender, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    spotlight.weekLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = extra.lavenderDeep
                )
            }
        }

        HashtagChipsRow(spotlight.hashtags, onTagClick = onHashtagClick)

        // React & Delete controls
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                modifier = Modifier.clickable(onClick = onReact)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.Favorite, "React", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("${spotlight.reactionCount}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }
            if (isTeacher) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, "Delete spotlight", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}
