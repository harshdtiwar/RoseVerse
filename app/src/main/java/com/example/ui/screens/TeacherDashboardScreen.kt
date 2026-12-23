package com.example.ui.screens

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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assessment
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Announcement
import com.example.data.ClassRosterEntry
import com.example.data.LoadState
import com.example.data.Memory
import com.example.data.MemorySubmission
import com.example.data.Spotlight
import com.example.data.UserProfile
import com.example.ui.components.AskRiaHeaderChip
import com.example.ui.components.GlowingIconMedallion
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoleBadgeChip
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseSectionHeader
import com.example.ui.components.SafeMediaImage
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.ShootingStarOverlay
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.rememberMascotBob
import com.example.ui.theme.shimmerSweep

@Composable
fun TeacherDashboardScreen(
    profile: UserProfile,
    rosterState: LoadState<List<ClassRosterEntry>>,
    announcementsState: LoadState<List<Announcement>>,
    memoriesState: LoadState<List<Memory>>,
    spotlightsState: LoadState<List<Spotlight>>,
    submissionsState: LoadState<List<MemorySubmission>>,
    unreadCount: Int,
    isOwnerAdmin: Boolean,
    onOpenNotifications: () -> Unit,
    onOpenCreatePost: (initialMode: Int) -> Unit,
    onOpenSpotlight: () -> Unit,
    onOpenMemories: () -> Unit,
    onOpenStudents: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenStudy: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenAnnouncements: () -> Unit,
    onOpenFunZone: () -> Unit,
    onOpenTimeCapsule: () -> Unit,
    onOpenGames: () -> Unit = {},
    onOpenBirthdayCard: () -> Unit = {},
    onOpenTeacherBirthday: () -> Unit = {},
    onOpenChat: () -> Unit = {},
    onAddRojRockstar: (List<String>, String, String) -> Unit = { _, _, _ -> },
    onOpenHashtags: (String) -> Unit,
    onOpenTeacherCodes: () -> Unit,
    onOpenRia: () -> Unit,
    onReviewSubmission: (MemorySubmission, Boolean) -> Unit
) {
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    var showRockstarDialog by remember { mutableStateOf(false) }
    val rosterList = (rosterState as? LoadState.Success)?.data.orEmpty()
    val bobY = rememberMascotBob(amplitudeDp = 5f, durationMs = 2100)
    val studentCount = (rosterState as? LoadState.Success)?.data?.count { it.role == "student" } ?: 0
    val spotlightCount = (spotlightsState as? LoadState.Success)?.data?.size ?: 0
    val memoryCount = (memoriesState as? LoadState.Success)?.data?.size ?: 0
    val annCount = (announcementsState as? LoadState.Success)?.data?.size ?: 0
    val pendingSubs = (submissionsState as? LoadState.Success)?.data?.filter { it.status == "pending" }.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ===== PASTEL SCHOOLHOUSE TEACHER HERO (Exact Match to Image 1 bottom row!) =====
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(206.dp)
                    .clip(RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp))
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_twilight_sky),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF281948).copy(0.4f), Color(0xFF1A1030).copy(0.65f))
                            )
                        )
                )
                ShootingStarOverlay()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleBadgeChip("teacher")
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            AskRiaHeaderChip(
                                onClick = onOpenRia,
                                compact = true
                            )
                            IconButton(onClick = {
                                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                onOpenNotifications()
                            }) {
                                BadgedBox(badge = {
                                    if (unreadCount > 0) Badge(containerColor = Color(0xFFFF4081)) { Text(unreadCount.coerceAtMost(9).toString()) }
                                }) {
                                    Icon(
                                        Icons.Rounded.Notifications,
                                        contentDescription = "Notifications",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Welcome back,",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFDAE9)
                            )
                            Text(
                                text = "${profile.displayName}!",
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 27.sp,
                                lineHeight = 31.sp,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Class 7 – Rose • $studentCount Students",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFFE6DAFF)
                            )
                        }
                        com.example.ui.components.AnimatedRoseMascot(
                            size = 94.dp,
                            mood = com.example.ui.components.MascotMood.BOOKWORM,
                            showGlasses = true,
                            showBook = true,
                            contentDescriptionText = "Teacher Rose Mascot"
                        )
                    }
                }
            }
        }

        // ===== BIG GLOSSY PINK 3D CREATE POST & ROJ ROCKSTAR BUTTONS =====
        item {
            SpringEntrance(delayMillis = 60, modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Playful3DButton(
                        text = "Create Post",
                        icon = Icons.Rounded.Edit,
                        containerColor = MaterialTheme.colorScheme.primary,
                        shadowColor = extra.roseDeep,
                        shimmer = true,
                        testTag = "teacher_create_post_btn",
                        onClick = { onOpenCreatePost(0) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Playful3DButton(
                        text = "Pick Roj Rockstar",
                        icon = Icons.Rounded.AutoAwesome,
                        containerColor = Color(0xFFC87E00),
                        shadowColor = Color(0xFF8A5400),
                        contentColor = Color.White,
                        shimmer = true,
                        testTag = "teacher_roj_rockstar_btn",
                        onClick = {
                            RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                            showRockstarDialog = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // ===== 3 PASTEL QUICK ACTIONS =====
        item {
            SpringEntrance(delayMillis = 120, modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoseSectionHeader(
                        title = "Quick Actions",
                        subtitle = "Create notes, memories & class events"
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TeacherQuickAction("Upload Notes", Icons.Rounded.AutoStories, extra.mintContainer, extra.mint, onOpenStudy, Modifier.weight(1f))
                        TeacherQuickAction("Add Memory", Icons.Rounded.PhotoLibrary, extra.peachContainer, extra.peach, { onOpenCreatePost(2) }, Modifier.weight(1f))
                        TeacherQuickAction("Create Event", Icons.Rounded.Event, extra.skyContainer, extra.sky, onOpenEvents, Modifier.weight(1f))
                    }
                }
            }
        }

        // ===== PENDING STUDENT SUBMISSIONS =====
        if (pendingSubs.isNotEmpty()) {
            item {
                Text("Pending Submissions (${pendingSubs.size})", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
            }
            items(pendingSubs, key = { it.id }) { sub ->
                RoseCard(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    borderColor = extra.gold
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (sub.mediaData.isNotBlank()) {
                                SafeMediaImage(sub.mediaData, sub.caption, Modifier.size(64.dp))
                                Spacer(Modifier.width(12.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text("Photo Memory", style = MaterialTheme.typography.titleSmall)
                                Text("from ${sub.submitterName} • ${sub.category}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(sub.caption, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Playful3DButton(
                                text = "Approve",
                                icon = Icons.Rounded.CheckCircle,
                                containerColor = extra.mint,
                                shadowColor = Color(0xFF1F7A56),
                                onClick = { onReviewSubmission(sub, true) },
                                modifier = Modifier.weight(1f)
                            )
                            Playful3DButton(
                                text = "Decline",
                                icon = Icons.Rounded.Close,
                                containerColor = MaterialTheme.colorScheme.error,
                                shadowColor = Color(0xFF9E1F39),
                                onClick = { onReviewSubmission(sub, false) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // ===== STUDIO GRID =====
        item {
            SpringEntrance(delayMillis = 180, modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoseSectionHeader(
                        title = "Teacher Studio",
                        subtitle = "Manage Class 7 – Rose spaces"
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioGridCard("Spotlight", "$spotlightCount stars", Icons.Rounded.Star, extra.goldContainer, extra.goldDeep, onOpenSpotlight, Modifier.weight(1f))
                        StudioGridCard("Students", "$studentCount joined", Icons.Rounded.Groups, extra.lavenderContainer, extra.lavender, onOpenStudents, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioGridCard("Report Cards", "Monthly awards", Icons.Rounded.Assessment, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.primary, onOpenReports, Modifier.weight(1f))
                        StudioGridCard("Updates", "$annCount posted", Icons.Rounded.Campaign, extra.skyContainer, extra.sky, onOpenAnnouncements, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioGridCard("Memories", "$memoryCount saved", Icons.Rounded.PhotoLibrary, extra.peachContainer, extra.peach, onOpenMemories, Modifier.weight(1f))
                        StudioGridCard("Fun Zone", "Polls & riddles", Icons.Rounded.Celebration, extra.mintContainer, extra.mint, onOpenFunZone, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioGridCard("Games & Quiz", "AI Quiz & Arcade", Icons.Rounded.SportsEsports, Color(0xFF163A5C), Color(0xFF4CC9F0), onOpenGames, Modifier.weight(1f))
                        StudioGridCard("Birthday Card", "Animated & Share", Icons.Rounded.Cake, Color(0xFF4E1A3C), Color(0xFFFF66B2), onOpenBirthdayCard, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioGridCard("Class Chat", "Groups & Polls", Icons.Rounded.Chat, Color(0xFF4F2C58), Color(0xFFFFA5C7), onOpenChat, Modifier.weight(1f))
                        StudioGridCard("Teacher Card", "Royal Tribute", Icons.Rounded.WorkspacePremium, Color(0xFF5A2A3E), Color(0xFFFFD166), onOpenTeacherBirthday, Modifier.weight(1f))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        StudioGridCard("Time Capsule", "Future letters", Icons.Rounded.HourglassTop, extra.lavenderContainer, extra.lavender, onOpenTimeCapsule, Modifier.weight(1f))
                        StudioGridCard("#Hashtags", "Browse tags", Icons.Rounded.Tag, extra.skyContainer, extra.sky, { onOpenHashtags("class7rose") }, Modifier.weight(1f))
                    }
                    if (isOwnerAdmin) {
                        Playful3DButton(
                            text = "Manage Secret Teacher Codes",
                            icon = Icons.Rounded.Key,
                            containerColor = extra.lavender,
                            shadowColor = extra.lavenderDeep,
                            onClick = onOpenTeacherCodes,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }

    if (showRockstarDialog) {
        RojRockstarComposerDialog(
            roster = rosterList,
            onDismiss = { showRockstarDialog = false },
            onPublish = { names, badge, reason ->
                onAddRojRockstar(names, badge, reason)
                showRockstarDialog = false
            }
        )
    }
}

@Composable
private fun TeacherQuickAction(
    label: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.48f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                onClick()
            }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GlowingIconMedallion(
                icon = icon,
                contentDescription = label,
                accentColor = accent,
                iconTint = Color.White,
                size = 42.dp,
                iconSize = 21.dp,
                shape = CircleShape
            )
            Text(label, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun StudioGridCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                RoseVerseSfx.tap(haptic, motion.soundEnabled)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlowingIconMedallion(
                icon = icon,
                contentDescription = title,
                accentColor = accent,
                iconTint = Color.White,
                size = 42.dp,
                iconSize = 21.dp
            )
            Spacer(Modifier.width(10.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE6DCFF), maxLines = 1)
            }
        }
    }
}
