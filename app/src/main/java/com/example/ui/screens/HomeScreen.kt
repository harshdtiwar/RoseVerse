package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.PushPin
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.data.ClassEvent
import com.example.data.ClassRosterEntry
import com.example.data.HashUtils
import com.example.data.LoadState
import com.example.data.Memory
import com.example.data.MonthlyReport
import com.example.data.RojRockstar
import com.example.data.Spotlight
import com.example.data.StudyMaterial
import com.example.data.UserProfile
import com.example.ui.components.AnimatedRoseMascot
import com.example.ui.components.AskRiaHeaderChip
import com.example.ui.components.GlowingIconMedallion
import com.example.ui.components.MentionHashtagText
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseSectionHeader
import com.example.ui.components.SafeAvatarImage
import com.example.ui.components.SafeMediaImage
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.components.isBirthdayToday
import com.example.ui.components.mascotMoodFromKey
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.BubblegumFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.ShootingStarOverlay
import com.example.ui.theme.SparkleBurstOverlay
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.rememberBreathingScale
import com.example.ui.theme.rememberGentleTilt
import com.example.ui.theme.rememberMascotBob
import com.example.ui.theme.shimmerSweep
import java.util.Date

@Composable
fun StudentHomeScreen(
    profile: UserProfile,
    roster: List<ClassRosterEntry>,
    announcementsState: LoadState<List<Announcement>>,
    spotlightsState: LoadState<List<Spotlight>>,
    rojRockstarsState: LoadState<List<RojRockstar>> = LoadState.Success(emptyList()),
    memoriesState: LoadState<List<Memory>>,
    reportsState: LoadState<List<MonthlyReport>>,
    eventsState: LoadState<List<ClassEvent>>,
    studyState: LoadState<List<StudyMaterial>>,
    unreadCount: Int,
    onOpenNotifications: () -> Unit,
    onOpenSpotlight: () -> Unit,
    onLikeRojRockstar: (String) -> Unit = {},
    onOpenAnnouncements: () -> Unit,
    onOpenMemories: () -> Unit,
    onOpenStudy: () -> Unit,
    onOpenEvents: () -> Unit,
    onOpenReports: () -> Unit,
    onOpenFunZone: () -> Unit,
    onOpenTimeCapsule: () -> Unit,
    onOpenGames: () -> Unit = {},
    onOpenBirthdayCard: () -> Unit = {},
    onOpenTeacherBirthday: (String) -> Unit = {},
    onOpenChat: () -> Unit = {},
    onOpenHashtags: (String) -> Unit,
    onOpenRia: () -> Unit
) {
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val bobY = rememberMascotBob(amplitudeDp = 5f, durationMs = 2000)
    val trophyTilt = rememberGentleTilt(maxDegrees = 6f, durationMs = 1700)
    val starScale = rememberBreathingScale(0.94f, 1.08f, 1500)
    val firstName = profile.displayName.substringBefore(" ").ifBlank { profile.displayName }

    val spotlights = (spotlightsState as? LoadState.Success)?.data.orEmpty()
    val rojRockstars = (rojRockstarsState as? LoadState.Success)?.data.orEmpty()
    val announcements = (announcementsState as? LoadState.Success)?.data.orEmpty()
    val memories = (memoriesState as? LoadState.Success)?.data.orEmpty()
    val reports = (reportsState as? LoadState.Success)?.data.orEmpty()
    val events = (eventsState as? LoadState.Success)?.data.orEmpty()
    val studyItems = (studyState as? LoadState.Success)?.data.orEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // ===== TWILIGHT STARLIT SKY HERO =====
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(198.dp)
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
                                    listOf(
                                        Color(0xFF1A1033).copy(alpha = 0.28f),
                                        Color(0xFF3E225D).copy(alpha = 0.34f)
                                    )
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
                        // Top action pills (Zero-overlap Ask RIA chip + Notifications)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))
                            ) {
                                Text(
                                    text = "Class 7 – Rose",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AskRiaHeaderChip(
                                    onClick = onOpenRia,
                                    compact = false
                                )
                                IconButton(
                                    onClick = {
                                        RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                        onOpenNotifications()
                                    },
                                    modifier = Modifier.testTag("home_notif_btn")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            if (unreadCount > 0) {
                                                Badge(containerColor = Color(0xFFFF4081)) {
                                                    Text(unreadCount.coerceAtMost(9).toString())
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Rounded.Notifications,
                                            contentDescription = "Notifications",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(2.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Hey, $firstName!",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 27.sp,
                                    lineHeight = 31.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Welcome to RoseVerse",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFFFDAE9)
                                )
                            }
                            AnimatedRoseMascot(
                                size = 86.dp,
                                mood = mascotMoodFromKey(profile.mascotMood),
                                contentDescriptionText = "RoseVerse Flower Mascot"
                            )
                        }
                    }
                }

                // ===== OVERLAPPING ROSE SPOTLIGHT SHIMMER CARD =====
                SpringEntrance(
                    delayMillis = 60,
                    modifier = Modifier
                        .padding(top = 166.dp, start = 16.dp, end = 16.dp)
                        .fillMaxWidth()
                ) {
                    val featured = spotlights.firstOrNull()
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.Transparent,
                        shadowElevation = 6.dp,
                        border = BorderStroke(2.dp, if (extra.isDark) extra.gold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.horizontalGradient(
                                    if (extra.isDark) listOf(Color(0xFF4D2448), Color(0xFF3A245C))
                                    else listOf(Color(0xFFFFD6E9), Color(0xFFFFEBF4), Color(0xFFEDE0FF))
                                )
                            )
                            .shimmerSweep(durationMs = 2600, color = Color.White.copy(alpha = 0.36f))
                            .clickable {
                                RoseVerseSfx.sparkle(motion.soundEnabled)
                                onOpenSpotlight()
                            }
                            .testTag("home_spotlight_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = extra.goldContainer,
                                shadowElevation = 4.dp,
                                modifier = Modifier.graphicsLayer {
                                    scaleX = starScale
                                    scaleY = starScale
                                }
                            ) {
                                Icon(
                                    Icons.Rounded.Star,
                                    contentDescription = "Spotlight Star",
                                    tint = extra.goldDeep,
                                    modifier = Modifier.padding(10.dp).size(26.dp)
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Rose Spotlight",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = if (extra.isDark) Color(0xFFFFE58F) else Color(0xFF6A1B4D)
                                )
                                Text(
                                    text = featured?.let {
                                        "This Week: ${it.mentionedNames.joinToString(", ")}"
                                    } ?: "Tap to see our Class Stars!",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (extra.isDark) Color(0xFFEBD9FF) else Color(0xFF7B4469),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (featured != null) {
                                val firstPhoto = roster.firstOrNull {
                                    it.userId == featured.mentionedUids.firstOrNull()
                                }?.photoData.orEmpty()
                                SafeAvatarImage(
                                    name = featured.mentionedNames.firstOrNull() ?: "Star",
                                    photoData = firstPhoto,
                                    size = 50.dp,
                                    borderColor = extra.gold
                                )
                            } else {
                                Icon(
                                    Icons.Rounded.ChevronRight,
                                    contentDescription = null,
                                    tint = extra.lavender
                                )
                            }
                        }
                    }
                }
            }
        }

        // ===== AUTO-DETECTED TEACHER BIRTHDAY ROYAL BANNER =====
        val birthdayTeachers = roster.filter { it.role == "teacher" && isBirthdayToday(it.dob) }
        if (birthdayTeachers.isNotEmpty()) {
            val bdayTeacher = birthdayTeachers.first()
            item {
                SpringEntrance(delayMillis = 90, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(26.dp),
                        color = Color.Transparent,
                        border = BorderStroke(2.5.dp, Color(0xFFFFD166)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(26.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF5A1132), Color(0xFF3E1248), Color(0xFF28123F))
                                )
                            )
                            .shimmerSweep(durationMs = 2000, color = Color(0xFFFFE99C).copy(alpha = 0.28f))
                            .clickable {
                                RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                                onOpenTeacherBirthday(bdayTeacher.displayName)
                            }
                            .testTag("home_teacher_birthday_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlowingIconMedallion(
                                icon = Icons.Rounded.WorkspacePremium,
                                contentDescription = "Royal Birthday",
                                accentColor = Color(0xFFFFD166),
                                containerTop = Color(0xFF8C5A10),
                                containerBottom = Color(0xFF4D2E05),
                                iconTint = Color(0xFFFFF3B0),
                                borderColor = Color(0xFFFFE58F),
                                size = 48.dp,
                                iconSize = 26.dp,
                                shape = CircleShape
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Today is ${bdayTeacher.displayName}'s Birthday!",
                                    fontFamily = FredokaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = Color(0xFFFFE99C)
                                )
                                Text(
                                    text = "Tap to send our Royal Teacher Special Card!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White
                                )
                            }
                            Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFFFFD166))
                        }
                    }
                }
            }
        }

        // ===== CLASS PULSE (Notice & Roj Rockstar) =====
        item {
            SpringEntrance(delayMillis = 120, modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    RoseSectionHeader(
                        title = "Class Pulse",
                        subtitle = "Latest notices & daily stars",
                        actionLabel = "See all",
                        onAction = onOpenAnnouncements
                    )
                    when (announcementsState) {
                        is LoadState.Loading -> ShimmerCardPlaceholder(height = 84.dp)
                        else -> {
                            val latest = announcements.firstOrNull()
                            if (latest == null) {
                                RoseCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = onOpenAnnouncements
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GlowingIconMedallion(
                                            icon = Icons.Rounded.Campaign,
                                            contentDescription = "Updates",
                                            accentColor = MaterialTheme.colorScheme.primary,
                                            size = 46.dp,
                                            iconSize = 24.dp
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text("No new updates yet", style = MaterialTheme.typography.titleSmall)
                                            Text("Homework & class notices appear here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        }
                                    }
                                }
                            } else {
                                RoseCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    borderColor = if (latest.pinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f) else extra.cardBorder,
                                    onClick = onOpenAnnouncements
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        GlowingIconMedallion(
                                            icon = Icons.Rounded.Campaign,
                                            contentDescription = "Latest update",
                                            accentColor = MaterialTheme.colorScheme.primary,
                                            size = 48.dp,
                                            iconSize = 25.dp
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(latest.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            MentionHashtagText(
                                                latest.body,
                                                onHashtagClick = onOpenHashtags
                                            )
                                            Text(
                                                "${latest.category} • ${HashUtils.formatDate(latest.createdAt?.toDate())}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (latest.pinned) {
                                            Icon(
                                                Icons.Rounded.PushPin,
                                                contentDescription = "Pinned",
                                                tint = Color(0xFFE53935),
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // ===== ROJ ROCKSTAR (DAILY STAR KIDS) GOLDEN BANNER =====
        item {
            val latestRockstar = rojRockstars.firstOrNull()
            var rockstarSparkleTrigger by remember { mutableIntStateOf(0) }
            SpringEntrance(delayMillis = 155, modifier = Modifier.padding(horizontal = 16.dp)) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.75.dp, Color(0xFFFFD166).copy(alpha = 0.85f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4F3108), Color(0xFF3E1C49), Color(0xFF281948))
                            )
                        )
                        .shimmerSweep(durationMs = 2800, color = Color(0xFFFFE58F).copy(alpha = 0.22f))
                        .clickable {
                            RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                            onOpenSpotlight()
                        }
                        .testTag("home_roj_rockstar_card")
                ) {
                    Box {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            GlowingIconMedallion(
                                icon = Icons.Rounded.AutoAwesome,
                                contentDescription = "Roj Rockstar",
                                accentColor = Color(0xFFFFD166),
                                containerTop = Color(0xFF9C6610),
                                containerBottom = Color(0xFF5A3706),
                                iconTint = Color(0xFFFFF3B0),
                                borderColor = Color(0xFFFFE58F),
                                size = 46.dp,
                                iconSize = 24.dp,
                                shape = CircleShape
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    text = "Roj Rockstar • Daily Stars",
                                    fontFamily = BubblegumFontFamily,
                                    fontSize = 18.sp,
                                    color = Color(0xFFFFE58F)
                                )
                                Text(
                                    text = latestRockstar?.let {
                                        "${it.studentNames.joinToString(", ")} • ${it.badgeTitle}"
                                    } ?: "Tap to cheer today's shining stars!",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (latestRockstar != null && latestRockstar.reason.isNotBlank()) {
                                    Text(
                                        text = latestRockstar.reason,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFEBD9FF),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (latestRockstar != null) {
                                val liked = latestRockstar.likedByUids.contains(profile.userId)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (liked) Color(0xFF6F1F48) else Color(0xFF2D1B4E),
                                    border = BorderStroke(1.2.dp, Color(0xFFFF82B2)),
                                    modifier = Modifier.clickable {
                                        rockstarSparkleTrigger += 1
                                        RoseVerseSfx.crystalChime(motion.soundEnabled)
                                        RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                                        onLikeRojRockstar(latestRockstar.id)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            if (liked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = "Cheer Roj Rockstar",
                                            tint = Color(0xFFFF82B2),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            "${latestRockstar.reactionCount}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = Color.White
                                        )
                                    }
                                }
                            } else {
                                Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFFFFE58F))
                            }
                        }
                        SparkleBurstOverlay(
                            triggerKey = rockstarSparkleTrigger,
                            accentColor = Color(0xFFFFD166),
                            modifier = Modifier.matchParentSize()
                        )
                    }
                }
            }
        }

        // ===== EXPLORE ROSEVERSE BENTO GRID =====
        item {
            SpringEntrance(delayMillis = 190, modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    RoseSectionHeader(
                        title = "Explore RoseVerse",
                        subtitle = "Notes, studios & class spaces"
                    )

                    // Row 1: 3 Quick Tiles
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickTile3D(
                            label = "Notes",
                            sub = "${studyItems.size} files",
                            icon = Icons.Rounded.AutoStories,
                            bg = extra.skyContainer,
                            accent = extra.sky,
                            onClick = onOpenStudy,
                            modifier = Modifier.weight(1f)
                        )
                        QuickTile3D(
                            label = "Memories",
                            sub = "${memories.size} posts",
                            icon = Icons.Rounded.PhotoLibrary,
                            bg = extra.peachContainer,
                            accent = extra.peach,
                            onClick = onOpenMemories,
                            modifier = Modifier.weight(1f)
                        )
                        QuickTile3D(
                            label = "Events",
                            sub = "${events.size} soon",
                            icon = Icons.Rounded.Event,
                            bg = MaterialTheme.colorScheme.primaryContainer,
                            accent = MaterialTheme.colorScheme.primary,
                            onClick = onOpenEvents,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Row 2: Games & Quiz + Birthday Card
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.75.dp, Color(0xFF4CC9F0).copy(alpha = 0.8f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF1F4F7D), Color(0xFF12304D))
                                    )
                                )
                                .shimmerSweep(durationMs = 3400, color = Color(0xFF8BE9FD).copy(alpha = 0.14f))
                                .clickable {
                                    RoseVerseSfx.gameWin(haptic, motion.soundEnabled)
                                    onOpenGames()
                                }
                                .testTag("home_games_arcade_btn")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlowingIconMedallion(
                                    icon = Icons.Rounded.SportsEsports,
                                    contentDescription = "Games & Quiz Arcade",
                                    accentColor = Color(0xFF4CC9F0),
                                    containerTop = Color(0xFF3385B8),
                                    containerBottom = Color(0xFF1A4E75),
                                    iconTint = Color(0xFFE0F9FF),
                                    borderColor = Color(0xFF8BE9FD),
                                    size = 44.dp,
                                    iconSize = 23.dp
                                )
                                Text("Games & Quiz", fontFamily = BubblegumFontFamily, fontSize = 18.sp, color = Color.White, maxLines = 1)
                                Text("AI Quiz • Puzzles", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8ECFF), maxLines = 1)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.75.dp, Color(0xFFFF66B2).copy(alpha = 0.8f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF6B2150), Color(0xFF3F1230))
                                    )
                                )
                                .shimmerSweep(durationMs = 3600, color = Color(0xFFFFB2D8).copy(alpha = 0.14f))
                                .clickable {
                                    RoseVerseSfx.confettiCannon(haptic, motion.soundEnabled)
                                    onOpenBirthdayCard()
                                }
                                .testTag("home_birthday_card_btn")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlowingIconMedallion(
                                    icon = Icons.Rounded.Cake,
                                    contentDescription = "Birthday Video Card",
                                    accentColor = Color(0xFFFF66B2),
                                    containerTop = Color(0xFFA83578),
                                    containerBottom = Color(0xFF5D1B44),
                                    iconTint = Color(0xFFFFE5F2),
                                    borderColor = Color(0xFFFFB2D8),
                                    size = 44.dp,
                                    iconSize = 23.dp
                                )
                                Text("Birthday Card", fontFamily = BubblegumFontFamily, fontSize = 18.sp, color = Color.White, maxLines = 1)
                                Text("Animated & Share", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD0E8), maxLines = 1)
                            }
                        }
                    }

                    // Row 3: Class Chat & Report Card Bento pair
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.75.dp, Color(0xFFFFA5C7).copy(alpha = 0.8f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF59316B), Color(0xFF361E47))
                                    )
                                )
                                .clickable {
                                    RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                                    onOpenChat()
                                }
                                .testTag("home_class_chat_btn")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GlowingIconMedallion(
                                    icon = Icons.Rounded.Chat,
                                    contentDescription = "Class Chat & Groups",
                                    accentColor = Color(0xFFFFA5C7),
                                    containerTop = Color(0xFF8C4580),
                                    containerBottom = Color(0xFF542859),
                                    iconTint = Color(0xFFFFEBF3),
                                    borderColor = Color(0xFFFFCFE2),
                                    size = 44.dp,
                                    iconSize = 23.dp
                                )
                                Text("Class Chat", fontFamily = BubblegumFontFamily, fontSize = 18.sp, color = Color.White, maxLines = 1)
                                Text("Groups • Polls", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE4EE), maxLines = 1)
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.75.dp, extra.gold.copy(alpha = 0.85f)),
                            shadowElevation = 6.dp,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(Color(0xFF4C3612), Color(0xFF2B213A))
                                    )
                                )
                                .shimmerSweep(durationMs = 3000, color = Color(0xFFFFE082).copy(alpha = 0.16f))
                                .clickable {
                                    RoseVerseSfx.celebrate(haptic, motion.soundEnabled)
                                    onOpenReports()
                                }
                                .testTag("home_report_card")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    GlowingIconMedallion(
                                        icon = Icons.Rounded.WorkspacePremium,
                                        contentDescription = "Monthly Report Card",
                                        accentColor = extra.gold,
                                        containerTop = Color(0xFF9C6610),
                                        containerBottom = Color(0xFF5A3706),
                                        iconTint = Color(0xFFFFF3B0),
                                        borderColor = Color(0xFFFFE58F),
                                        size = 44.dp,
                                        iconSize = 23.dp
                                    )
                                    Image(
                                        painter = painterResource(R.drawable.ic_golden_trophy_art),
                                        contentDescription = "Golden Trophy",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(38.dp)
                                            .graphicsLayer { rotationZ = trophyTilt }
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                }
                                Text("Report Card", fontFamily = BalooFontFamily, fontWeight = FontWeight.ExtraBold, fontSize = 17.sp, color = Color(0xFFFFE082), maxLines = 1)
                                Text(
                                    text = if (reports.isNotEmpty()) "${reports.size} ready" else "Monthly awards",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFEBB0),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Row 4: Fun Zone, Time Capsule & Hashtags
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MiniExplorePill("Fun Zone", Icons.Rounded.Celebration, extra.mintContainer, extra.mint, onOpenFunZone, Modifier.weight(1f))
                        MiniExplorePill("Capsule", Icons.Rounded.HourglassTop, extra.lavenderContainer, extra.lavender, onOpenTimeCapsule, Modifier.weight(1f))
                        MiniExplorePill("#Tags", Icons.Rounded.Tag, extra.skyContainer, extra.sky, { onOpenHashtags("class7rose") }, Modifier.weight(1f))
                    }
                }
            }
        }

        // ===== HIGHLIGHTS HEADER =====
        if (memories.isNotEmpty() || events.isNotEmpty()) {
            item {
                SpringEntrance(delayMillis = 230, modifier = Modifier.padding(horizontal = 16.dp)) {
                    RoseSectionHeader(
                        title = "Class Highlights",
                        actionLabel = "Calendar",
                        onAction = onOpenEvents
                    )
                }
            }
        }

        // ===== RECENT MEMORY PREVIEW =====
        if (memories.isNotEmpty()) {
            val topMem = memories.first()
            item {
                SpringEntrance(delayMillis = 340, modifier = Modifier.padding(horizontal = 16.dp)) {
                    RoseCard(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = onOpenMemories
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Latest Memory", style = MaterialTheme.typography.titleMedium)
                                Text(topMem.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (topMem.mediaData.isNotBlank()) {
                                SafeMediaImage(topMem.mediaData, topMem.caption, Modifier.fillMaxWidth().height(150.dp))
                            }
                            MentionHashtagText(topMem.caption, onHashtagClick = onOpenHashtags)
                        }
                    }
                }
            }
        }

        // Upcoming Events snippet
        if (events.isNotEmpty()) {
            val nextEv = events.first()
            val days = ((nextEv.eventDateEpochMs - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L)
            item {
                SpringEntrance(delayMillis = 370, modifier = Modifier.padding(horizontal = 16.dp)) {
                    RoseCard(
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = extra.peachContainer,
                        borderColor = extra.peach.copy(alpha = 0.5f),
                        onClick = onOpenEvents
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = extra.peach.copy(alpha = 0.20f),
                                border = BorderStroke(1.5.dp, extra.peach.copy(alpha = 0.65f))
                            ) {
                                Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("$days", style = MaterialTheme.typography.titleLarge, color = Color(0xFFFFD8BD))
                                    Text("days", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(nextEv.title, style = MaterialTheme.typography.titleSmall)
                                Text(HashUtils.formatDate(Date(nextEv.eventDateEpochMs)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Icon(Icons.Rounded.ChevronRight, null, tint = extra.peach)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickTile3D(
    label: String,
    sub: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !motion.reducedMotion) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "quick_tile_scale"
    )
    val pressOffset by animateDpAsState(
        targetValue = if (pressed) 3.dp else 0.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
        label = "quick_tile_depth"
    )
    val topBg = Color(
        red = (bg.red + 0.10f).coerceAtMost(1f),
        green = (bg.green + 0.09f).coerceAtMost(1f),
        blue = (bg.blue + 0.12f).coerceAtMost(1f),
        alpha = 1f
    )
    val bevel = Color(
        red = (bg.red * 0.58f).coerceAtLeast(0f),
        green = (bg.green * 0.58f).coerceAtLeast(0f),
        blue = (bg.blue * 0.62f).coerceAtLeast(0f),
        alpha = 1f
    )
    val shape = RoundedCornerShape(24.dp)

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .clickable(interactionSource = interactionSource, indication = null) {
                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                onClick()
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 4.dp)
                .clip(shape)
                .background(bevel)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .offset(y = pressOffset)
                .padding(bottom = 4.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topBg, bg)))
                .border(1.75.dp, accent.copy(alpha = 0.65f), shape)
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GlowingIconMedallion(
                icon = icon,
                contentDescription = label,
                accentColor = accent,
                iconTint = Color.White,
                size = 46.dp,
                iconSize = 24.dp,
                shape = CircleShape
            )
            Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, maxLines = 1)
            Text(sub, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE6DCFF), maxLines = 1)
        }
    }
}

@Composable
private fun MiniExplorePill(
    label: String,
    icon: ImageVector,
    bg: Color,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !motion.reducedMotion) 0.93f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "mini_tile_scale"
    )
    val topBg = Color(
        red = (bg.red + 0.12f).coerceAtMost(1f),
        green = (bg.green + 0.10f).coerceAtMost(1f),
        blue = (bg.blue + 0.14f).coerceAtMost(1f),
        alpha = 1f
    )
    val bevel = Color(
        red = (bg.red * 0.58f).coerceAtLeast(0f),
        green = (bg.green * 0.58f).coerceAtLeast(0f),
        blue = (bg.blue * 0.62f).coerceAtLeast(0f),
        alpha = 1f
    )
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .clickable(interactionSource = interactionSource, indication = null) {
                RoseVerseSfx.tap(haptic, motion.soundEnabled)
                onClick()
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = 3.dp)
                .clip(shape)
                .background(bevel)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 3.dp)
                .clip(shape)
                .background(Brush.verticalGradient(listOf(topBg, bg)))
                .border(1.5.dp, accent.copy(alpha = 0.72f), shape)
                .padding(horizontal = 8.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            GlowingIconMedallion(
                icon = icon,
                contentDescription = label,
                accentColor = accent,
                iconTint = Color.White,
                size = 38.dp,
                iconSize = 20.dp,
                shape = CircleShape
            )
            Text(
                label,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = Color.White,
                maxLines = 1
            )
        }
    }
}
