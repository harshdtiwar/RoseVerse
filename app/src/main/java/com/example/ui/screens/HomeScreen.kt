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
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.ui.components.MentionHashtagText
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseCard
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
        // ===== TWILIGHT STARLIT SKY HERO (Exact Match to Image 1 panel 5!) =====
        item {
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(212.dp)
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
                                        Color(0xFF1A1033).copy(alpha = 0.25f),
                                        Color(0xFF3E225D).copy(alpha = 0.30f)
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
                        // Top action icons
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.32f))
                            ) {
                                Text(
                                    text = "Class 7 – Rose",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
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

                        Spacer(Modifier.height(4.dp))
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
                                    fontSize = 28.sp,
                                    lineHeight = 32.sp,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Welcome to RoseVerse",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = Color(0xFFFFDAE9)
                                )
                            }
                            AnimatedRoseMascot(
                                size = 94.dp,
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
                        .padding(top = 180.dp, start = 16.dp, end = 16.dp)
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
                            Text("👑", fontSize = 32.sp)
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

        // ===== LATEST UPDATES (with megaphone & red pushpin matching Image 1!) =====
        item {
            SpringEntrance(delayMillis = 120, modifier = Modifier.padding(horizontal = 16.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Latest Updates", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "See all ›",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable {
                                RoseVerseSfx.tap(haptic, motion.soundEnabled)
                                onOpenAnnouncements()
                            }.padding(4.dp)
                        )
                    }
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
                                        Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                            Icon(Icons.Rounded.Campaign, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(10.dp).size(24.dp))
                                        }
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
                                        Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.primaryContainer) {
                                            Icon(Icons.Rounded.Campaign, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(12.dp).size(26.dp))
                                        }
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

        // ===== 3 PASTEL QUICK ACTION TILES (Notes Blue, Memories Peach, Events Pink — EXACT Image 1!) =====
        item {
            SpringEntrance(delayMillis = 180, modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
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
            }
        }

        // ===== ROJ ROCKSTAR (DAILY STAR KIDS) GOLDEN BANNER =====
        item {
            val latestRockstar = rojRockstars.firstOrNull()
            SpringEntrance(delayMillis = 205, modifier = Modifier.padding(horizontal = 16.dp)) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(2.dp, Color(0xFFFFD166).copy(alpha = 0.85f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4F3108), Color(0xFF3E1C49), Color(0xFF281948))
                            )
                        )
                        .shimmerSweep(durationMs = 2600, color = Color(0xFFFFE58F).copy(alpha = 0.25f))
                        .clickable {
                            RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                            onOpenSpotlight()
                        }
                        .testTag("home_roj_rockstar_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF6B4308),
                            border = BorderStroke(1.5.dp, Color(0xFFFFD166))
                        ) {
                            Icon(
                                Icons.Rounded.AutoAwesome,
                                contentDescription = "Roj Rockstar",
                                tint = Color(0xFFFFE58F),
                                modifier = Modifier.padding(10.dp).size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Roj Rockstar • Daily Stars",
                                fontFamily = BubblegumFontFamily,
                                fontSize = 19.sp,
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
                }
            }
        }

        // ===== GAMES & QUIZ ARCADE + BIRTHDAY VIDEO CARD ROW =====
        item {
            SpringEntrance(delayMillis = 225, modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF163A5C),
                        border = BorderStroke(2.dp, Color(0xFF4CC9F0).copy(alpha = 0.8f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                RoseVerseSfx.gameWin(haptic, motion.soundEnabled)
                                onOpenGames()
                            }
                            .testTag("home_games_arcade_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(shape = CircleShape, color = Color(0xFF21527E)) {
                                Icon(
                                    Icons.Rounded.SportsEsports,
                                    contentDescription = "Games & Quiz Arcade",
                                    tint = Color(0xFF8BE9FD),
                                    modifier = Modifier.padding(9.dp).size(24.dp)
                                )
                            }
                            Text("Games & Quiz", fontFamily = BubblegumFontFamily, fontSize = 18.sp, color = Color.White, maxLines = 1)
                            Text("AI Quiz • Puzzles", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8ECFF), maxLines = 1)
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF4E1A3C),
                        border = BorderStroke(2.dp, Color(0xFFFF66B2).copy(alpha = 0.8f)),
                        shadowElevation = 6.dp,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable {
                                RoseVerseSfx.confettiCannon(haptic, motion.soundEnabled)
                                onOpenBirthdayCard()
                            }
                            .testTag("home_birthday_card_btn")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(shape = CircleShape, color = Color(0xFF702456)) {
                                Icon(
                                    Icons.Rounded.Cake,
                                    contentDescription = "Birthday Video Card",
                                    tint = Color(0xFFFFB2D8),
                                    modifier = Modifier.padding(9.dp).size(24.dp)
                                )
                            }
                            Text("Birthday Card", fontFamily = BubblegumFontFamily, fontSize = 18.sp, color = Color.White, maxLines = 1)
                            Text("Animated & Share", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFD0E8), maxLines = 1)
                        }
                    }
                }
            }
        }

        // ===== CLASS CHAT & GROUPS BANNER =====
        item {
            SpringEntrance(delayMillis = 232, modifier = Modifier.padding(horizontal = 16.dp)) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    border = BorderStroke(2.dp, Color(0xFFFFA5C7).copy(alpha = 0.85f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF4F2C58), Color(0xFF3E2960), Color(0xFF56324B))
                            )
                        )
                        .clickable {
                            RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                            onOpenChat()
                        }
                        .testTag("home_class_chat_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFF6B3A66),
                            border = BorderStroke(1.5.dp, Color(0xFFFFB2CF))
                        ) {
                            Icon(
                                Icons.Rounded.Chat,
                                contentDescription = "Class Chat & Groups",
                                tint = Color(0xFFFFE4EE),
                                modifier = Modifier.padding(10.dp).size(26.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Class Chat & Groups",
                                fontFamily = BubblegumFontFamily,
                                fontSize = 20.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Notes, Photos, Videos, Audio, Polls & Whispers",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFFFE4EE),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, null, tint = Color(0xFFFFB2CF))
                    }
                }
            }
        }

        // ===== MONTHLY REPORT CARD GOLDEN TROPHY CARD (Exact Image 1!) =====
        item {
            SpringEntrance(delayMillis = 240, modifier = Modifier.padding(horizontal = 16.dp)) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = Color.Transparent,
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.dp, extra.gold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.horizontalGradient(
                                if (extra.isDark) listOf(Color(0xFF3E2D12), Color(0xFF2B213A))
                                else listOf(Color(0xFFFFF4CC), Color(0xFFFFEAB0), Color(0xFFFFF8E1))
                            )
                        )
                        .shimmerSweep(durationMs = 2800, color = Color.White.copy(alpha = 0.35f))
                        .clickable {
                            RoseVerseSfx.celebrate(haptic, motion.soundEnabled)
                            onOpenReports()
                        }
                        .testTag("home_report_card")
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                text = "Monthly Report Card",
                                fontFamily = BalooFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = if (extra.isDark) Color(0xFFFFE082) else Color(0xFF5D3A00)
                            )
                            Text(
                                text = if (reports.isNotEmpty()) "${reports.size} certificate ready!" else "Your teacher progress card awaits",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (extra.isDark) Color(0xFFFFEBB0) else Color(0xFF7D5308)
                            )
                            Spacer(Modifier.height(10.dp))
                            Playful3DButton(
                                text = "View",
                                containerColor = Color(0xFFC87E00),
                                shadowColor = Color(0xFF8A5400),
                                contentColor = Color.White,
                                onClick = onOpenReports,
                                modifier = Modifier.width(116.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Image(
                            painter = painterResource(R.drawable.ic_golden_trophy_art),
                            contentDescription = "Golden Trophy",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(82.dp)
                                .graphicsLayer { rotationZ = trophyTilt }
                                .clip(RoundedCornerShape(20.dp))
                        )
                    }
                }
            }
        }

        // ===== FUN ZONE, TIME CAPSULE & HASHTAGS ROW =====
        item {
            SpringEntrance(delayMillis = 300, modifier = Modifier.padding(horizontal = 16.dp)) {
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
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.35f)),
        shadowElevation = 4.dp,
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .clickable {
                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                onClick()
            }
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.18f),
                border = BorderStroke(1.5.dp, accent.copy(alpha = 0.6f))
            ) {
                Icon(icon, label, tint = accent, modifier = Modifier.padding(9.dp).size(24.dp))
            }
            Text(label, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1)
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
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.55f)),
        modifier = modifier.clickable {
            RoseVerseSfx.tap(haptic, motion.soundEnabled)
            onClick()
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, label, tint = accent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1)
        }
    }
}
