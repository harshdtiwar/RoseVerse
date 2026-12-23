package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Report
import androidx.compose.material.icons.rounded.SentimentVerySatisfied
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.WavingHand
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Palette
import com.example.data.BookmarkItem
import com.example.data.ImageUtils
import com.example.data.PROFILE_ACCENT_THEMES
import com.example.data.PROFILE_AVATAR_FRAMES
import com.example.data.PROFILE_STATUS_TAGS
import com.example.data.RoseVersePrefs
import com.example.data.Spotlight
import com.example.data.TeacherCodeDoc
import com.example.data.UserPrivateInfo
import com.example.data.UserProfile
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.components.AnimatedPillTab
import com.example.ui.components.AnimatedRoseMascot
import com.example.ui.components.GlowingIconMedallion
import com.example.ui.components.MascotMood
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoleBadgeChip
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseTopBar
import com.example.ui.components.SafeAvatarImage
import com.example.ui.components.mascotMoodFromKey
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.SunburstRaysOverlay
import com.example.ui.theme.shimmerSweep
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun ProfileSettingsScreen(
    profile: UserProfile,
    privateInfo: UserPrivateInfo?,
    prefs: RoseVersePrefs,
    spotlights: List<Spotlight>,
    bookmarks: List<BookmarkItem>,
    isOwnerAdmin: Boolean,
    onUpdateProfile: (
        name: String,
        subject: String,
        hobbies: String,
        photoData: String?,
        nickname: String?,
        bio: String?,
        statusTag: String?,
        mascotMood: String?,
        avatarFrame: String?,
        profileTheme: String?,
        showBirthdayBanner: Boolean?
    ) -> Unit,
    onToggleReducedMotion: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleUiSounds: (Boolean) -> Unit,
    onToggleNotificationSounds: (Boolean) -> Unit,
    onToggleCelebrationSounds: (Boolean) -> Unit,
    onUiVolumeChange: (Float) -> Unit,
    onNotificationVolumeChange: (Float) -> Unit,
    onCelebrationVolumeChange: (Float) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenReports: () -> Unit,
    onOpenTeacherCodes: () -> Unit,
    onSubmitSafetyReport: (targetType: String, targetId: String, reason: String) -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val extra = RoseVerseTokens.extra

    var uploadingPhoto by remember { mutableStateOf(false) }
    var selectedSection by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showSafetyReport by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                uploadingPhoto = true
                val dataUri = ImageUtils.uriToDataUri(context, uri, maxDimension = 380, quality = 72, maxBase64Chars = 280_000)
                if (dataUri != null) {
                    onUpdateProfile(
                        profile.displayName,
                        profile.favouriteSubject,
                        profile.hobbies,
                        dataUri,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null,
                        null
                    )
                }
                uploadingPhoto = false
            }
        }
    }

    val mySpotlights = spotlights.filter { profile.userId in it.mentionedUids }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { RoseTopBar("Profile & Settings", subtitle = "Customize your RoseVerse experience") }

        // Hero Profile Card with Photo Upload Button & Animated Mascot Companion
        item {
            val frameColor = profileFrameColor(profile.avatarFrame)
            val themeAccent = profileAccentColor(profile.profileTheme)
            RoseCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = themeAccent
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(contentAlignment = Alignment.BottomEnd) {
                            SafeAvatarImage(
                                name = profile.displayName,
                                photoData = profile.photoData,
                                size = 100.dp,
                                borderColor = frameColor,
                                borderWidth = 4.dp
                            )
                            if (uploadingPhoto) {
                                CircularProgressIndicator(modifier = Modifier.size(34.dp).align(Alignment.Center))
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                    .clickable {
                                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    }
                                    .testTag("upload_profile_photo_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.CameraAlt, "Upload profile photo", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    Brush.verticalGradient(
                                        listOf(themeAccent.copy(alpha = 0.28f), themeAccent.copy(alpha = 0.08f))
                                    )
                                )
                                .border(2.dp, frameColor.copy(alpha = 0.85f), RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            SunburstRaysOverlay(
                                modifier = Modifier.size(92.dp).alpha(0.28f),
                                rayColor = frameColor,
                                rayCount = 10
                            )
                            AnimatedRoseMascot(
                                size = 80.dp,
                                mood = mascotMoodFromKey(profile.mascotMood),
                                contentDescriptionText = "Your companion flower mascot"
                            )
                        }
                    }

                    Text(profile.displayName, style = MaterialTheme.typography.headlineMedium)
                    if (profile.nickname.isNotBlank()) {
                        Text(
                            "\"${profile.nickname}\"",
                            style = MaterialTheme.typography.labelLarge,
                            color = frameColor
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleBadgeChip(profile.role)
                        if (profile.statusTag.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = themeAccent.copy(alpha = 0.2f),
                                border = BorderStroke(1.2.dp, themeAccent.copy(alpha = 0.7f))
                            ) {
                                Text(
                                    profile.statusTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFFFAFC),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (profile.bio.isNotBlank()) {
                        Text(
                            profile.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFEDE0F7)
                        )
                    }

                    if (profile.favouriteSubject.isNotBlank() || profile.hobbies.isNotBlank()) {
                        Text(
                            listOfNotNull(
                                profile.favouriteSubject.takeIf { it.isNotBlank() }?.let { "Loves $it" },
                                profile.hobbies.takeIf { it.isNotBlank() }
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (!privateInfo?.dob.isNullOrBlank()) {
                        Text(
                            "DOB (private to you): ${privateInfo?.dob}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Playful3DButton(
                            text = "Upload Photo",
                            icon = Icons.Rounded.CameraAlt,
                            shimmer = true,
                            onClick = { avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            modifier = Modifier.weight(1f)
                        )
                        Playful3DButton(
                            text = "Edit",
                            icon = Icons.Rounded.Edit,
                            containerColor = Color(0xFF7B57E0),
                            shadowColor = Color(0xFF4E30A8),
                            contentColor = Color.White,
                            onClick = { showEditDialog = true },
                            modifier = Modifier.weight(0.75f)
                        )
                    }
                }
            }
        }

        // Segmented Section Switcher (Overview | Customize | Audio & Account)
        item {
            val primaryColor = MaterialTheme.colorScheme.primary
            val sectionTabs = remember(primaryColor, extra.lavender, extra.sky) {
                listOf(
                    Triple("Overview", Icons.Rounded.Dashboard, primaryColor),
                    Triple("Customize", Icons.Rounded.Palette, extra.lavender),
                    Triple("Audio & Account", Icons.Rounded.GraphicEq, extra.sky)
                )
            }
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(sectionTabs.size) { idx ->
                    val (label, icon, accent) = sectionTabs[idx]
                    AnimatedPillTab(
                        label = label,
                        icon = icon,
                        selected = selectedSection == idx,
                        accentColor = accent,
                        onClick = { selectedSection = idx },
                        testTag = "profile_section_tab_$idx"
                    )
                }
            }
        }

        if (selectedSection == 1) {
        // Rich Profile Customization Card
        item {
            SpringEntrance(delayMillis = 40) {
            RoseCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = profileAccentColor(profile.profileTheme).copy(alpha = 0.7f),
                borderWidth = 2.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Palette, null, tint = profileAccentColor(profile.profileTheme))
                        Text("Customize Profile", style = MaterialTheme.typography.titleMedium)
                    }

                    // Companion Mascot Mood (vector icon chips instead of emoji text!)
                    Text("Companion Mood", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(MascotMood.entries, key = { it.key }) { mood ->
                            val selected = profile.mascotMood.equals(mood.key, ignoreCase = true)
                            AnimatedPillTab(
                                label = mood.label,
                                icon = mascotMoodIcon(mood),
                                selected = selected,
                                accentColor = profileAccentColor(profile.profileTheme),
                                onClick = {
                                    RoseVerseSfx.mascotGiggle(haptic, prefs.soundEnabled)
                                    onUpdateProfile(
                                        profile.displayName, profile.favouriteSubject, profile.hobbies,
                                        null, null, null, null, mood.key, null, null, null
                                    )
                                }
                            )
                        }
                    }

                    // Avatar Frame Color
                    Text("Avatar Frame", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PROFILE_AVATAR_FRAMES, key = { it.first }) { (key, label) ->
                            val selected = profile.avatarFrame == key
                            val c = profileFrameColor(key)
                            ProfileOptionChip(
                                label = label,
                                selected = selected,
                                accent = c,
                                showColorDot = c,
                                onClick = {
                                    RoseVerseSfx.pop(haptic, prefs.soundEnabled)
                                    onUpdateProfile(
                                        profile.displayName, profile.favouriteSubject, profile.hobbies,
                                        null, null, null, null, null, key, null, null
                                    )
                                }
                            )
                        }
                    }

                    // Status / Mood Tag with vector icons
                    Text("Status Chip", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PROFILE_STATUS_TAGS, key = { it }) { tag ->
                            val selected = profile.statusTag == tag
                            AnimatedPillTab(
                                label = tag,
                                icon = statusTagIcon(tag),
                                selected = selected,
                                accentColor = extra.lavender,
                                onClick = {
                                    RoseVerseSfx.pop(haptic, prefs.soundEnabled)
                                    val nextTag = if (selected) "" else tag
                                    onUpdateProfile(
                                        profile.displayName, profile.favouriteSubject, profile.hobbies,
                                        null, null, null, nextTag, null, null, null, null
                                    )
                                }
                            )
                        }
                    }

                    // Profile Accent Theme
                    Text("Card Accent Theme", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(PROFILE_ACCENT_THEMES, key = { it.first }) { (key, label) ->
                            val selected = profile.profileTheme == key
                            val c = profileAccentColor(key)
                            ProfileOptionChip(
                                label = label,
                                selected = selected,
                                accent = c,
                                showColorDot = c,
                                onClick = {
                                    RoseVerseSfx.pop(haptic, prefs.soundEnabled)
                                    onUpdateProfile(
                                        profile.displayName, profile.favouriteSubject, profile.hobbies,
                                        null, null, null, null, null, null, key, null
                                    )
                                }
                            )
                        }
                    }

                    SettingToggleRow(
                        title = "Show My Birthday Banner",
                        subtitle = "Let Class 7 – Rose celebrate your special day",
                        icon = Icons.Rounded.Cake,
                        checked = profile.showBirthdayBanner,
                        onCheckedChange = { enabled ->
                            RoseVerseSfx.toggle(haptic, enabled, prefs.soundEnabled)
                            onUpdateProfile(
                                profile.displayName, profile.favouriteSubject, profile.hobbies,
                                null, null, null, null, null, null, null, enabled
                            )
                        }
                    )
                }
            }
            }
        }
        }

        if (selectedSection == 0) {
        // Balanced 3D Stat Cards
        item {
            SpringEntrance(delayMillis = 40) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                RoseCard(
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFF42300F),
                    borderColor = extra.gold.copy(alpha = 0.7f),
                    borderWidth = 1.75.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlowingIconMedallion(
                            icon = Icons.Rounded.Star,
                            contentDescription = "Spotlights",
                            accentColor = extra.gold,
                            size = 38.dp,
                            iconSize = 20.dp,
                            shape = CircleShape
                        )
                        Text(
                            "${mySpotlights.size}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FredokaFontFamily),
                            color = Color(0xFFFFE58F)
                        )
                        Text("Spotlights", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                    }
                }
                RoseCard(
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFF1A3A5C),
                    borderColor = extra.sky.copy(alpha = 0.7f),
                    borderWidth = 1.75.dp,
                    contentPadding = PaddingValues(12.dp),
                    onClick = onOpenReports
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlowingIconMedallion(
                            icon = Icons.Rounded.EmojiEvents,
                            contentDescription = "Report Cards",
                            accentColor = extra.sky,
                            size = 38.dp,
                            iconSize = 20.dp,
                            shape = CircleShape
                        )
                        Text(
                            "Open",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FredokaFontFamily),
                            color = Color(0xFFB5E0FF)
                        )
                        Text("Reports", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                    }
                }
                RoseCard(
                    modifier = Modifier.weight(1f),
                    containerColor = Color(0xFF15443C),
                    borderColor = extra.mint.copy(alpha = 0.7f),
                    borderWidth = 1.75.dp,
                    contentPadding = PaddingValues(12.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlowingIconMedallion(
                            icon = Icons.Rounded.Bookmark,
                            contentDescription = "Saved",
                            accentColor = extra.mint,
                            size = 38.dp,
                            iconSize = 20.dp,
                            shape = CircleShape
                        )
                        Text(
                            "${bookmarks.size}",
                            style = MaterialTheme.typography.headlineSmall.copy(fontFamily = FredokaFontFamily),
                            color = Color(0xFFB0FCE0)
                        )
                        Text("Saved", style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1)
                    }
                }
            }
            }
        }

        if (isOwnerAdmin) {
            item {
                RoseCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = extra.goldContainer,
                    borderColor = extra.gold,
                    onClick = onOpenTeacherCodes
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Key, null, tint = extra.gold)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Teacher Access Codes", style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text("Create or revoke hashed Secret Teacher Codes", style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFECC0))
                        }
                    }
                }
            }
        }

        // General Settings Switches (Persisted in DataStore Preferences!)
        item {
            RoseCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Preferences", style = MaterialTheme.typography.titleMedium)
                    SettingToggleRow(
                        title = "Notifications",
                        subtitle = "Show alerts & badges",
                        icon = Icons.Rounded.Notifications,
                        checked = prefs.notificationsEnabled,
                        onCheckedChange = {
                            RoseVerseSfx.toggle(haptic, it, prefs.soundEnabled)
                            onToggleNotifications(it)
                        }
                    )
                    SettingToggleRow(
                        title = "Reduced Motion",
                        subtitle = "Calm down VFX cutscenes & floating animations",
                        icon = Icons.Rounded.AccessibilityNew,
                        checked = prefs.reducedMotion,
                        onCheckedChange = {
                            RoseVerseSfx.toggle(haptic, it, prefs.soundEnabled)
                            onToggleReducedMotion(it)
                        }
                    )
                }
            }
        }

        // Support, About & Safety
        item {
            RoseCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SettingsActionRow("About RoseVerse", Icons.Rounded.Info, extra.sky) { showAbout = true }
                    SettingsActionRow("Help & Support", Icons.Rounded.HelpOutline, extra.lavender) { showHelp = true }
                    SettingsActionRow("Report a Concern", Icons.Rounded.Report, extra.peach) { showSafetyReport = true }
                }
            }
        }
        }

        if (selectedSection == 2) {
        // Dedicated Sound Settings Card
        item {
            SpringEntrance(delayMillis = 40) {
            RoseCard(
                modifier = Modifier.fillMaxWidth(),
                borderColor = extra.lavender.copy(alpha = 0.65f),
                borderWidth = 2.dp
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = extra.lavenderContainer,
                            border = BorderStroke(1.5.dp, extra.lavender.copy(alpha = 0.55f)),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.GraphicEq, null, tint = extra.lavenderDeep, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Sound Settings", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Respects your device's silent & vibrate mode.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    SettingToggleRow(
                        title = "Master Sound Effects",
                        subtitle = "Turn all cute RoseVerse sounds on or off",
                        icon = Icons.Rounded.VolumeUp,
                        checked = prefs.soundEnabled,
                        onCheckedChange = { enabled ->
                            onToggleSound(enabled)
                            if (enabled) RoseVerseSfx.toggle(haptic, true, true)
                        }
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                    SoundCategoryControl(
                        title = "UI Interaction Sounds",
                        subtitle = "Bubbly pops, tabs, switches & card opens",
                        icon = Icons.Rounded.TouchApp,
                        accent = MaterialTheme.colorScheme.primary,
                        enabled = prefs.soundEnabled && prefs.uiSoundsEnabled,
                        checked = prefs.uiSoundsEnabled,
                        masterEnabled = prefs.soundEnabled,
                        volume = prefs.uiVolume,
                        testTagPrefix = "ui_sound",
                        onToggle = {
                            onToggleUiSounds(it)
                            if (it) RoseVerseSfx.toggle(haptic, true, prefs.soundEnabled)
                        },
                        onVolumeChange = onUiVolumeChange,
                        onPreview = { RoseVerseSfx.previewUi(haptic) }
                    )

                    SoundCategoryControl(
                        title = "Notification Sounds",
                        subtitle = "Gentle chimes for announcements, events & study",
                        icon = Icons.Rounded.NotificationsActive,
                        accent = extra.sky,
                        enabled = prefs.soundEnabled && prefs.notificationSoundsEnabled,
                        checked = prefs.notificationSoundsEnabled,
                        masterEnabled = prefs.soundEnabled,
                        volume = prefs.notificationVolume,
                        testTagPrefix = "notif_sound",
                        onToggle = {
                            onToggleNotificationSounds(it)
                            if (it) RoseVerseSfx.toggle(haptic, true, prefs.soundEnabled)
                        },
                        onVolumeChange = onNotificationVolumeChange,
                        onPreview = { RoseVerseSfx.previewNotification() }
                    )

                    SoundCategoryControl(
                        title = "Celebration Sounds",
                        subtitle = "Sparkles, Star of the Week & milestone flourishes",
                        icon = Icons.Rounded.Celebration,
                        accent = extra.goldDeep,
                        enabled = prefs.soundEnabled && prefs.celebrationSoundsEnabled,
                        checked = prefs.celebrationSoundsEnabled,
                        masterEnabled = prefs.soundEnabled,
                        volume = prefs.celebrationVolume,
                        testTagPrefix = "celeb_sound",
                        onToggle = {
                            onToggleCelebrationSounds(it)
                            if (it) RoseVerseSfx.toggle(haptic, true, prefs.soundEnabled)
                        },
                        onVolumeChange = onCelebrationVolumeChange,
                        onPreview = { RoseVerseSfx.previewCelebration(haptic) }
                    )
                }
            }
            }
        }

        // Logout & Delete Account
        item {
            Playful3DButton(
                text = "Log Out",
                icon = Icons.AutoMirrored.Rounded.Logout,
                containerColor = Color(0xFF7B57E0),
                shadowColor = Color(0xFF4E30A8),
                contentColor = Color.White,
                shimmer = true,
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                testTag = "logout_button"
            )
        }
        item {
            Playful3DButton(
                text = "Delete Account",
                icon = Icons.Rounded.DeleteForever,
                containerColor = Color(0xFFD6365C),
                shadowColor = Color(0xFF941B3A),
                contentColor = Color.White,
                onClick = { showDeleteConfirm = true },
                modifier = Modifier.fillMaxWidth(),
                testTag = "delete_account_button"
            )
        }
        }
    }

    if (showEditDialog) {
        var name by remember { mutableStateOf(profile.displayName) }
        var nickname by remember { mutableStateOf(profile.nickname) }
        var bio by remember { mutableStateOf(profile.bio) }
        var subject by remember { mutableStateOf(profile.favouriteSubject) }
        var hobbies by remember { mutableStateOf(profile.hobbies) }
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Profile") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(name, { name = it }, label = { Text("Display Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(nickname, { nickname = it }, label = { Text("Nickname / Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bio, { bio = it }, label = { Text("Bio / About Me") }, minLines = 2, maxLines = 3, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(subject, { subject = it }, label = { Text("Favourite Subject") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(hobbies, { hobbies = it }, label = { Text("Hobbies") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onUpdateProfile(name, subject, hobbies, null, nickname, bio, null, null, null, null, null)
                        showEditDialog = false
                    },
                    enabled = name.trim().length >= 2
                ) {
                    Text("Save")
                }
            },
            dismissButton = { TextButton({ showEditDialog = false }) { Text("Cancel") } }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Account?") },
            text = { Text("This permanently deletes your RoseVerse profile, private DOB record, bookmarks, and notifications. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; onDeleteAccount() }) {
                    Text("Delete Permanently", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton({ showDeleteConfirm = false }) { Text("Cancel") } }
        )
    }

    if (showSafetyReport) {
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showSafetyReport = false },
            title = { Text("Report a Safety Concern") },
            text = {
                OutlinedTextField(reason, { reason = it }, label = { Text("Describe the issue for your teacher") }, minLines = 3, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                TextButton({ onSubmitSafetyReport("general", "app", reason); showSafetyReport = false }, enabled = reason.trim().length >= 2) {
                    Text("Send Report")
                }
            },
            dismissButton = { TextButton({ showSafetyReport = false }) { Text("Cancel") } }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("About RoseVerse") },
            text = {
                Text("RoseVerse — \"Our Little Universe\"\n\nTeach • Inspire • Grow\nA private, joyful digital classroom community dedicated to Class 7 – Rose. Version 1.0.0.")
            },
            confirmButton = { TextButton({ showAbout = false }) { Text("Close") } }
        )
    }

    if (showHelp) {
        AlertDialog(
            onDismissRequest = { showHelp = false },
            title = { Text("Help & Support") },
            text = {
                Text("• Use Ask RIA on the Home or Study screens for friendly app guidance and study help.\n• Students can submit memories for teacher review from the Memories tab.\n• Teachers can tag students with @ and organize posts with #.")
            },
            confirmButton = { TextButton({ showHelp = false }) { Text("Got it") } }
        )
    }
}

@Composable
private fun SoundCategoryControl(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    enabled: Boolean,
    checked: Boolean,
    masterEnabled: Boolean,
    volume: Float,
    testTagPrefix: String,
    onToggle: (Boolean) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onPreview: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
            .border(1.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f), RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = accent.copy(alpha = 0.14f),
                border = BorderStroke(1.25.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, tint = accent, modifier = Modifier.size(18.dp))
                }
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(
                checked = checked,
                onCheckedChange = onToggle,
                enabled = masterEnabled,
                modifier = Modifier.testTag("${testTagPrefix}_toggle")
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Slider(
                value = volume,
                onValueChange = onVolumeChange,
                enabled = enabled,
                valueRange = 0f..1f,
                colors = SliderDefaults.colors(
                    thumbColor = accent,
                    activeTrackColor = accent
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_slider")
            )
            Text(
                text = "${(volume * 100).roundToInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(34.dp)
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = if (enabled) accent.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant,
                border = BorderStroke(1.5.dp, if (enabled) accent else MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable(enabled = enabled, onClick = onPreview)
                    .testTag("${testTagPrefix}_preview")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        Icons.Rounded.PlayArrow,
                        contentDescription = "Preview $title",
                        tint = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        "Preview",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlowingIconMedallion(
            icon = icon,
            contentDescription = null,
            accentColor = MaterialTheme.colorScheme.primary,
            size = 38.dp,
            iconSize = 19.dp,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun SettingsActionRow(
    title: String,
    icon: ImageVector,
    accent: Color = RoseVerseTokens.extra.lavender,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "action_row_scale"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(16.dp))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GlowingIconMedallion(
            icon = icon,
            contentDescription = null,
            accentColor = accent,
            size = 38.dp,
            iconSize = 19.dp,
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = accent.copy(alpha = 0.8f))
    }
}

/**
 * Owner-admin screen to create, enable/disable, or delete hashed Secret Teacher Codes.
 * Raw codes are never stored in plain text — only SHA-256 hashes!
 */
@Composable
fun TeacherCodesScreen(
    codes: List<TeacherCodeDoc>,
    onBack: () -> Unit,
    onCreateCode: (label: String, rawCode: String) -> Unit,
    onToggleCode: (TeacherCodeDoc) -> Unit,
    onDeleteCode: (String) -> Unit
) {
    BackHandler { onBack() }
    var label by remember { mutableStateOf("") }
    var rawCode by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        RoseTopBar("Teacher Access Codes", subtitle = "Stored as SHA-256 hashes on this device", onBack = onBack)

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                RoseCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Add Secret Teacher Code", style = MaterialTheme.typography.titleMedium)
                        OutlinedTextField(label, { label = it }, label = { Text("Label (e.g. Science Faculty)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(rawCode, { rawCode = it }, label = { Text("Secret Code (min 4 chars)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                        Playful3DButton(
                            text = "Activate Code",
                            containerColor = RoseVerseTokens.extra.lavender,
                            shadowColor = RoseVerseTokens.extra.lavenderDeep,
                            enabled = label.trim().length >= 2 && rawCode.trim().length >= 4,
                            onClick = {
                                onCreateCode(label, rawCode)
                                label = ""
                                rawCode = ""
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
            items(codes, key = { it.id }) { code ->
                RoseCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(code.label, style = MaterialTheme.typography.titleSmall)
                            Text("Hash: ${code.id.take(12)}...", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(checked = code.active, onCheckedChange = { onToggleCode(code) })
                        IconButton(onClick = { onDeleteCode(code.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, "Delete code", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

private fun profileFrameColor(key: String): Color = when (key) {
    "gold" -> Color(0xFFFFD87A)
    "lilac" -> Color(0xFFCBB2FF)
    "peach" -> Color(0xFFFFB599)
    "sage" -> Color(0xFF8FD9B6)
    "cream" -> Color(0xFFFFF1E6)
    else -> Color(0xFFFF88BE)
}

private fun profileAccentColor(key: String): Color = when (key) {
    "lavender" -> Color(0xFFCBB2FF)
    "gold" -> Color(0xFFFFD87A)
    "peach" -> Color(0xFFFFB599)
    "sage" -> Color(0xFF8FD9B6)
    else -> Color(0xFFFF88BE)
}

private fun mascotMoodIcon(mood: MascotMood): ImageVector = when (mood) {
    MascotMood.HAPPY -> Icons.Rounded.SentimentVerySatisfied
    MascotMood.BOOKWORM -> Icons.Rounded.MenuBook
    MascotMood.WAVE -> Icons.Rounded.WavingHand
    MascotMood.GUIDE -> Icons.Rounded.AutoAwesome
    MascotMood.CELEBRATE -> Icons.Rounded.Celebration
    MascotMood.THINK -> Icons.Rounded.Psychology
    MascotMood.CHAT -> Icons.Rounded.ChatBubbleOutline
}

private fun statusTagIcon(tag: String): ImageVector = when (tag.lowercase()) {
    "studying" -> Icons.Rounded.MenuBook
    "happy" -> Icons.Rounded.Mood
    "quiz time" -> Icons.Rounded.Quiz
    "art mode" -> Icons.Rounded.Brush
    "chilling" -> Icons.Rounded.Weekend
    "need notes" -> Icons.Rounded.StickyNote2
    else -> Icons.Rounded.AutoAwesome
}

@Composable
private fun ProfileOptionChip(
    label: String,
    selected: Boolean,
    accent: Color,
    showColorDot: Color? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val motion = LocalMotionSettings.current
    val scale by animateFloatAsState(
        targetValue = when {
            pressed && !motion.reducedMotion -> 0.93f
            selected && !motion.reducedMotion -> 1.03f
            else -> 1f
        },
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "profile_chip_scale"
    )
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.25.dp,
            color = if (selected) accent else Color(0xFF5D4B8C).copy(alpha = 0.7f)
        ),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(50))
            .background(
                Brush.verticalGradient(
                    if (selected) listOf(accent.copy(alpha = 0.36f), accent.copy(alpha = 0.18f))
                    else listOf(Color(0xFF2B1F48), Color(0xFF201638))
                )
            )
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (showColorDot != null) {
                Box(
                    modifier = Modifier
                        .size(13.dp)
                        .clip(CircleShape)
                        .background(showColorDot)
                        .border(1.25.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color(0xFFFFFAFC) else Color(0xFFEDE0F7)
            )
        }
    }
}
