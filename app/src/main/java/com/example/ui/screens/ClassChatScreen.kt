package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddReaction
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CHAT_REACTION_EMOJIS
import com.example.data.ChatGroup
import com.example.data.ChatMessage
import com.example.data.ClassRosterEntry
import com.example.data.LoadState
import com.example.data.UserProfile
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import kotlin.math.cos
import kotlin.math.sin
import com.example.R
import com.example.ui.components.AnimatedPillTab
import com.example.ui.components.AnimatedRoseMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseSectionHeader
import com.example.ui.components.RoseTopBar
import com.example.ui.theme.BackdropStyle
import com.example.ui.theme.BubblegumFontFamily
import com.example.ui.theme.ConfettiBurstOverlay
import com.example.ui.theme.CosmicVideoBackdrop
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.SpringEntrance
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClassChatScreen(
    profile: UserProfile,
    roster: List<ClassRosterEntry>,
    groupsState: LoadState<List<ChatGroup>>,
    observeMessages: (String) -> Flow<List<ChatMessage>>,
    onSaveGroup: (groupId: String?, name: String, desc: String, emoji: String, themeKey: String, iconData: String?, members: List<String>, onSaved: (String) -> Unit) -> Unit,
    onDeleteGroup: (String, () -> Unit) -> Unit,
    onSendMessage: (
        groupId: String,
        kind: String,
        text: String,
        attName: String,
        attMime: String,
        attBytes: ByteArray?,
        attSize: String,
        isWhisper: Boolean,
        whisperTargetUid: String,
        whisperTargetName: String,
        specialEffect: String
    ) -> Unit,
    onSendPoll: (groupId: String, question: String, options: List<String>) -> Unit,
    onVotePoll: (messageId: String, optionId: String) -> Unit,
    onToggleReaction: (messageId: String, emoji: String) -> Unit,
    onDeleteMessage: (messageId: String) -> Unit,
    onBack: () -> Unit
) {
    val groups = (groupsState as? LoadState.Success)?.data.orEmpty()
    var activeGroupId by remember { mutableStateOf<String?>(null) }
    val activeGroup = groups.firstOrNull { it.id == activeGroupId }

    var showGroupEditor by remember { mutableStateOf(false) }
    var editingGroup by remember { mutableStateOf<ChatGroup?>(null) }

    BackHandler {
        if (activeGroup != null) activeGroupId = null else onBack()
    }

    DisposableEffect(Unit) {
        onDispose { ChatAudioPlayer.stop() }
    }

    if (activeGroup != null) {
        val messagesFlow = remember(activeGroup.id) { observeMessages(activeGroup.id) }
        val messages by messagesFlow.collectAsStateWithLifecycle(initialValue = emptyList())
        ChatConversationView(
            group = activeGroup,
            profile = profile,
            roster = roster,
            messages = messages,
            onBack = {
                ChatAudioPlayer.stop()
                activeGroupId = null
            },
            onEditGroup = {
                editingGroup = activeGroup
                showGroupEditor = true
            },
            onSendMessage = { kind, text, name, mime, bytes, size, isWhisper, targetUid, targetName, fx ->
                onSendMessage(activeGroup.id, kind, text, name, mime, bytes, size, isWhisper, targetUid, targetName, fx)
            },
            onSendPoll = { q, opts -> onSendPoll(activeGroup.id, q, opts) },
            onVotePoll = onVotePoll,
            onToggleReaction = onToggleReaction,
            onDeleteMessage = onDeleteMessage
        )
    } else {
        ChatGroupsListView(
            groups = groups,
            onOpenGroup = { activeGroupId = it.id },
            onCreateGroup = {
                editingGroup = null
                showGroupEditor = true
            },
            onEditGroup = {
                editingGroup = it
                showGroupEditor = true
            },
            onBack = onBack
        )
    }

    if (showGroupEditor) {
        val canDelete = editingGroup != null &&
            !editingGroup!!.isDefaultClassGroup &&
            (profile.role == "teacher" || editingGroup!!.createdByUid == profile.userId)
        ChatGroupEditorDialog(
            existing = editingGroup,
            roster = roster,
            currentUserId = profile.userId,
            canDelete = canDelete,
            onDismiss = { showGroupEditor = false },
            onDelete = {
                val id = editingGroup?.id ?: return@ChatGroupEditorDialog
                showGroupEditor = false
                onDeleteGroup(id) {
                    if (activeGroupId == id) activeGroupId = null
                }
            },
            onSave = { name, desc, emoji, themeKey, iconData, members ->
                onSaveGroup(editingGroup?.id, name, desc, emoji, themeKey, iconData, members) { newId ->
                    showGroupEditor = false
                    if (editingGroup == null) activeGroupId = newId
                }
            }
        )
    }
}

@Composable
private fun ChatGroupsListView(
    groups: List<ChatGroup>,
    onOpenGroup: (ChatGroup) -> Unit,
    onCreateGroup: () -> Unit,
    onEditGroup: (ChatGroup) -> Unit,
    onBack: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop(style = BackdropStyle.COSMIC)

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            RoseTopBar(
                title = "RoseVerse Chat",
                subtitle = "Groups, notes, media & polls",
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                            onCreateGroup()
                        },
                        modifier = Modifier.testTag("chat_new_group_btn")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = "Create Group", tint = Color.White)
                    }
                }
            )

            if (groups.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RoseEmptyState(
                        title = "No chat rooms yet",
                        subtitle = "Create a group to share study notes, polls, and friendly class chatter!",
                        illustrationRes = R.drawable.img_rose_mascot,
                        actionLabel = "Create Group",
                        onAction = onCreateGroup
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp, 8.dp, 16.dp, 100.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        RoseSectionHeader(
                            title = "Class Rooms",
                            subtitle = "${groups.size} active ${if (groups.size == 1) "room" else "rooms"} • Long-press any message to react"
                        )
                    }
                    items(groups, key = { it.id }) { group ->
                        val palette = paletteForTheme(group.themeKey)
                        val timeStr = if (group.lastMessageAtMs > 0L) {
                            SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(group.lastMessageAtMs))
                        } else ""
                        SpringEntrance(delayMillis = 35) {
                        RoseCard(
                            containerColor = Color(0xFF332347),
                            borderColor = palette.accent.copy(alpha = 0.65f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                    onOpenGroup(group)
                                }
                                .testTag("chat_group_card_${group.id}")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                GroupAvatarBadge(group = group, sizeDp = 54)
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            group.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (timeStr.isNotBlank()) {
                                            Text(timeStr, style = MaterialTheme.typography.labelSmall, color = palette.accent)
                                        }
                                    }
                                    Text(
                                        group.lastMessagePreview.ifBlank { group.description.ifBlank { "Tap to chat!" } },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFE6DCFF),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        if (group.isDefaultClassGroup) "Class 7 – Rose • Everyone"
                                        else "${group.memberUids.size.coerceAtLeast(1)} members",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFCBBCEB)
                                    )
                                }
                                IconButton(onClick = { onEditGroup(group) }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit group", tint = palette.accent)
                                }
                            }
                        }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = {
                RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                onCreateGroup()
            },
            containerColor = Color(0xFFD93F87),
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(20.dp)
        ) {
            Icon(Icons.Rounded.Groups, contentDescription = "New Group")
        }
    }
}

@Composable
private fun ChatConversationView(
    group: ChatGroup,
    profile: UserProfile,
    roster: List<ClassRosterEntry>,
    messages: List<ChatMessage>,
    onBack: () -> Unit,
    onEditGroup: () -> Unit,
    onSendMessage: (
        kind: String,
        text: String,
        attName: String,
        attMime: String,
        attBytes: ByteArray?,
        attSize: String,
        isWhisper: Boolean,
        whisperTargetUid: String,
        whisperTargetName: String,
        specialEffect: String
    ) -> Unit,
    onSendPoll: (question: String, options: List<String>) -> Unit,
    onVotePoll: (messageId: String, optionId: String) -> Unit,
    onToggleReaction: (messageId: String, emoji: String) -> Unit,
    onDeleteMessage: (messageId: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val palette = paletteForTheme(group.themeKey)
    val listState = rememberLazyListState()

    var textInput by remember { mutableStateOf("") }
    var pendingWhisperTarget by remember { mutableStateOf<ClassRosterEntry?>(null) }
    var showAttachDock by remember { mutableStateOf(false) }
    var showPollDialog by remember { mutableStateOf(false) }
    var showNoteDialog by remember { mutableStateOf(false) }
    var actionTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var confirmDeleteTarget by remember { mutableStateOf<ChatMessage?>(null) }
    var playingAudioId by remember { mutableStateOf<String?>(null) }
    var mediaNotice by remember { mutableStateOf<String?>(null) }
    var fullscreenImagePath by remember { mutableStateOf<String?>(null) }
    var confettiBurstKey by remember { mutableIntStateOf(0) }
    var petalBurstKey by remember { mutableIntStateOf(0) }

    // Filter private whispers so only sender and recipient can see them
    val visibleMessages = remember(messages, profile.userId) {
        messages.filter { msg ->
            !msg.isWhisper || msg.senderUid == profile.userId || msg.whisperTargetUid == profile.userId
        }
    }

    // Build whisper-only command dropdown (do NOT list undisclosed secret codes!)
    val lowerTrimStart = textInput.trimStart().lowercase()
    val isWhisperRootSuggest = textInput.startsWith("/") &&
        !lowerTrimStart.contains(" ") &&
        "/whisper".startsWith(lowerTrimStart)
    val isWhisperCmdPrefix = lowerTrimStart.startsWith("/whisper ") || lowerTrimStart.startsWith("/shh ")
    val whisperQueryAfterCmd = when {
        lowerTrimStart.startsWith("/whisper ") -> textInput.trimStart().substring(9)
        lowerTrimStart.startsWith("/shh ") -> textInput.trimStart().substring(5)
        else -> ""
    }
    val hasPickedTargetPrefix = pendingWhisperTarget?.let { target ->
        val cleanAfter = whisperQueryAfterCmd.removePrefix("@")
        cleanAfter.startsWith(target.displayName, ignoreCase = true)
    } == true
    val showWhisperMemberDropdown = isWhisperCmdPrefix && !hasPickedTargetPrefix
    val whisperCandidates = remember(roster, profile.userId, whisperQueryAfterCmd, showWhisperMemberDropdown) {
        if (!showWhisperMemberDropdown) emptyList()
        else {
            val q = whisperQueryAfterCmd.removePrefix("@").trim().lowercase()
            val others = roster.filter { it.userId != profile.userId }.ifEmpty { roster }
            others.filter { q.isBlank() || it.displayName.lowercase().contains(q) }.take(6)
        }
    }

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty()) {
            listState.animateScrollToItem(visibleMessages.lastIndex)
        }
    }

    val sendPlainOrCommand: () -> Unit = {
        val raw = textInput.trim()
        if (raw.isNotEmpty()) {
            val lower = raw.lowercase()
            when {
                lower.startsWith("/whisper ") || lower.startsWith("/shh ") -> {
                    val afterCmd = if (lower.startsWith("/whisper ")) raw.substring(9).trim() else raw.substring(5).trim()
                    val picked = pendingWhisperTarget?.takeIf {
                        afterCmd.removePrefix("@").startsWith(it.displayName, ignoreCase = true)
                    }
                    val resolvedTarget: ClassRosterEntry?
                    val secretBody: String
                    if (picked != null) {
                        resolvedTarget = picked
                        secretBody = afterCmd.removePrefix("@").substring(picked.displayName.length).trim()
                    } else {
                        val cleaned = afterCmd.removePrefix("@")
                        val byName = roster.firstOrNull { entry ->
                            cleaned.startsWith(entry.displayName, ignoreCase = true)
                        }
                        if (byName != null) {
                            resolvedTarget = byName
                            secretBody = cleaned.substring(byName.displayName.length).trim()
                        } else {
                            val token = cleaned.substringBefore(' ').trim()
                            resolvedTarget = roster.firstOrNull { it.displayName.equals(token, ignoreCase = true) }
                                ?: roster.firstOrNull { it.displayName.startsWith(token, ignoreCase = true) && token.isNotBlank() }
                            secretBody = cleaned.substringAfter(' ', "").trim()
                        }
                    }
                    if (resolvedTarget != null && secretBody.isNotEmpty()) {
                        onSendMessage(
                            "whisper",
                            secretBody,
                            "",
                            "",
                            null,
                            "",
                            true,
                            resolvedTarget.userId,
                            resolvedTarget.displayName,
                            ""
                        )
                        textInput = ""
                        pendingWhisperTarget = null
                        mediaNotice = null
                        RoseVerseSfx.whisperSecret(haptic, motion.soundEnabled)
                    } else if (resolvedTarget == null) {
                        mediaNotice = "Pick a classmate from the whisper dropdown first."
                        RoseVerseSfx.softError(haptic, motion.soundEnabled)
                    } else {
                        mediaNotice = "Type a private message after the name."
                        RoseVerseSfx.softError(haptic, motion.soundEnabled)
                    }
                }

                lower == "/roseburst" || lower.startsWith("/roseburst ") -> {
                    val body = raw.substringAfter(' ', "").trim().ifBlank { "A shower of Rose petals!" }
                    onSendMessage("text", body, "", "", null, "", false, "", "", "roseburst")
                    textInput = ""
                    mediaNotice = null
                    petalBurstKey += 1
                    RoseVerseSfx.secretBloom(haptic, motion.soundEnabled)
                }

                lower == "/crown" || lower.startsWith("/crown ") -> {
                    val body = raw.substringAfter(' ', "").trim().ifBlank { "Crown worthy moment!" }
                    onSendMessage("text", body, "", "", null, "", false, "", "", "crown")
                    textInput = ""
                    mediaNotice = null
                    RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                }

                lower == "/confetti" || lower.startsWith("/confetti ") -> {
                    val body = raw.substringAfter(' ', "").trim().ifBlank { "Celebration time!" }
                    onSendMessage("text", body, "", "", null, "", false, "", "", "confetti")
                    textInput = ""
                    mediaNotice = null
                    confettiBurstKey += 1
                    RoseVerseSfx.confettiCannon(haptic, motion.soundEnabled)
                }

                lower == "/magic" || lower.startsWith("/magic ") -> {
                    val body = raw.substringAfter(' ', "").trim().ifBlank { "A sprinkle of classroom magic!" }
                    onSendMessage("text", body, "", "", null, "", false, "", "", "magic")
                    textInput = ""
                    mediaNotice = null
                    RoseVerseSfx.magicPortal(motion.soundEnabled)
                }

                lower == "/hoot" -> {
                    onSendMessage("text", "Hoot hoot! Ready to learn!", "", "", null, "", false, "", "", "sticker")
                    textInput = ""
                    mediaNotice = null
                    RoseVerseSfx.mascotGiggle(haptic, motion.soundEnabled)
                }

                lower == "/meow" -> {
                    onSendMessage("text", "Meow! Sending cozy vibes!", "", "", null, "", false, "", "", "sticker")
                    textInput = ""
                    mediaNotice = null
                    RoseVerseSfx.mascotGiggle(haptic, motion.soundEnabled)
                }

                else -> {
                    onSendMessage("text", raw, "", "", null, "", false, "", "", "")
                    textInput = ""
                    pendingWhisperTarget = null
                    mediaNotice = null
                    RoseVerseSfx.pop(haptic, motion.soundEnabled)
                }
            }
        }
    }

    val handleMediaPick: (String, android.net.Uri?) -> Unit = { defaultKind, uri ->
        if (uri != null) {
            scope.launch {
                readChatMediaFromUri(context, uri, defaultKind)
                    .onSuccess { picked ->
                        mediaNotice = null
                        showAttachDock = false
                        onSendMessage(picked.kind, textInput.trim(), picked.name, picked.mime, picked.bytes, picked.sizeLabel, false, "", "", "")
                        textInput = ""
                        RoseVerseSfx.fileAttach(haptic, motion.soundEnabled)
                    }
                    .onFailure {
                        mediaNotice = "Something went wrong"
                        RoseVerseSfx.softError(haptic, motion.soundEnabled)
                    }
            }
        }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { handleMediaPick("image", it) }
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { handleMediaPick("video", it) }
    val audioPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { handleMediaPick("audio", it) }
    val noteFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { handleMediaPick("note", it) }

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop(style = BackdropStyle.COSMIC)

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            // Class chat header bar
            Surface(
                color = Color(0xFF2B1D3E).copy(alpha = 0.95f),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onEditGroup)
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GroupAvatarBadge(group = group, sizeDp = 42)
                        Column {
                            Text(group.name, style = MaterialTheme.typography.titleMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                group.description.ifBlank { "Tap to customize group" },
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFD8CCFF),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    IconButton(onClick = { showPollDialog = true }) {
                        Icon(Icons.Rounded.Poll, contentDescription = "Create poll", tint = Color(0xFFB5C7FF))
                    }
                    IconButton(onClick = onEditGroup) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Group details", tint = palette.accent)
                    }
                }
            }

            if (mediaNotice != null) {
                Surface(
                    color = Color(0xFF5C1E33),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        mediaNotice!!,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            // Messages Stream
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (visibleMessages.isEmpty()) {
                    item {
                        SpringEntrance(delayMillis = 40) {
                            RoseCard(
                                containerColor = Color(0xFF2B1D47),
                                borderColor = palette.accent.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp, horizontal = 6.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    AnimatedRoseMascot(
                                        size = 86.dp,
                                        mood = MascotMood.CHAT,
                                        contentDescriptionText = "Welcome to ${group.name}"
                                    )
                                    Text(
                                        "Welcome to ${group.name}!",
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                        color = Color.White
                                    )
                                    Text(
                                        "Break the ice with a quick message, drop study notes, or start a poll.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFDCD1F5)
                                    )
                                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        val starters = listOf("Hey everyone!", "Anyone need notes?", "Ready for quiz!")
                                        items(starters.size) { idx ->
                                            val starter = starters[idx]
                                            AnimatedPillTab(
                                                label = starter,
                                                icon = Icons.Rounded.AutoAwesome,
                                                selected = false,
                                                accentColor = palette.accent,
                                                onClick = {
                                                    RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                                    onSendMessage("text", starter, "", "", null, "", false, "", "", "")
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                items(visibleMessages, key = { it.id }) { msg ->
                    ChatMessageBubbleRow(
                        msg = msg,
                        isMine = msg.senderUid == profile.userId,
                        currentUserId = profile.userId,
                        palette = palette,
                        isAudioPlaying = playingAudioId == msg.id,
                        onOpenActions = { if (!msg.deleted) actionTarget = msg },
                        onReactionTap = { emoji ->
                            RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                            onToggleReaction(msg.id, emoji)
                        },
                        onVotePoll = { optId ->
                            RoseVerseSfx.pop(haptic, motion.soundEnabled)
                            onVotePoll(msg.id, optId)
                        },
                        onOpenImage = { fullscreenImagePath = msg.attachmentPath },
                        onOpenFile = { openChatAttachmentExternally(context, msg) },
                        onToggleAudio = {
                            if (playingAudioId == msg.id) {
                                ChatAudioPlayer.stop()
                                playingAudioId = null
                            } else {
                                playingAudioId = msg.id
                                ChatAudioPlayer.play(msg) { playingAudioId = null }
                            }
                        }
                    )
                }
            }

            // Attachment Quick Dock
            AnimatedVisibility(visible = showAttachDock) {
                Surface(
                    color = Color(0xFF332347),
                    border = BorderStroke(1.dp, palette.accent.copy(0.5f)),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        AttachOptionTile("Photo", Icons.Rounded.Image, Color(0xFFFF98C8)) { imagePicker.launch(arrayOf("image/*")) }
                        AttachOptionTile("Video", Icons.Rounded.Videocam, Color(0xFFB5C7FF)) { videoPicker.launch(arrayOf("video/*")) }
                        AttachOptionTile("Audio", Icons.Rounded.AudioFile, Color(0xFF8FD9B6)) { audioPicker.launch(arrayOf("audio/*")) }
                        AttachOptionTile("Note", Icons.Rounded.StickyNote2, Color(0xFFFFE599)) { showAttachDock = false; showNoteDialog = true }
                        AttachOptionTile("File", Icons.Rounded.Description, Color(0xFFD8C2FF)) { noteFilePicker.launch(arrayOf("*/*")) }
                        AttachOptionTile("Poll", Icons.Rounded.Poll, Color(0xFF9EE0C0)) { showAttachDock = false; showPollDialog = true }
                    }
                }
            }

            // Clickable /whisper command hint (only /whisper is shown; other secret codes stay hidden!)
            AnimatedVisibility(visible = isWhisperRootSuggest) {
                Surface(
                    color = Color(0xFF3D2859),
                    border = BorderStroke(1.5.dp, Color(0xFFCBB2FF)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .clickable {
                            textInput = "/whisper "
                            pendingWhisperTarget = null
                            RoseVerseSfx.pop(haptic, motion.soundEnabled)
                        }
                        .testTag("chat_cmd_whisper_item")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(Icons.Rounded.Lock, null, tint = Color(0xFFD8C2FF), modifier = Modifier.size(20.dp))
                        Column {
                            Text("/whisper", style = MaterialTheme.typography.titleSmall, color = Color(0xFFFFFAFC))
                            Text(
                                "Send a private message to someone",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFEDE0F7)
                            )
                        }
                    }
                }
            }

            // Clickable roster dropdown for /whisper *username*
            AnimatedVisibility(visible = showWhisperMemberDropdown && whisperCandidates.isNotEmpty()) {
                Surface(
                    color = Color(0xFF392652),
                    border = BorderStroke(1.5.dp, Color(0xFFCBB2FF).copy(alpha = 0.8f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(vertical = 6.dp)) {
                        Text(
                            "Whisper privately to:",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD8C2FF),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(whisperCandidates, key = { it.userId }) { entry ->
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFF4D356B),
                                    border = BorderStroke(1.dp, if (entry.role == "teacher") Color(0xFFFFD87A) else Color(0xFFFF98C8)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            pendingWhisperTarget = entry
                                            textInput = "/whisper @${entry.displayName} "
                                            RoseVerseSfx.whisperSecret(haptic, motion.soundEnabled)
                                        }
                                        .testTag("whisper_target_${entry.userId}")
                                ) {
                                    Text(
                                        text = if (entry.role == "teacher") "★ ${entry.displayName}" else entry.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(0xFFFFFAFC),
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Composer Row
            Surface(
                color = Color(0xFF281B3A),
                border = BorderStroke(1.dp, Color(0xFF6B5085))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = {
                            RoseVerseSfx.tap(haptic, motion.soundEnabled)
                            showAttachDock = !showAttachDock
                        },
                        modifier = Modifier.testTag("chat_attach_btn")
                    ) {
                        Icon(
                            if (showAttachDock) Icons.Rounded.Close else Icons.Rounded.AttachFile,
                            contentDescription = "Attach",
                            tint = palette.accent
                        )
                    }
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = {
                            textInput = it
                            if (!it.trimStart().lowercase().startsWith("/whisper") &&
                                !it.trimStart().lowercase().startsWith("/shh")
                            ) {
                                pendingWhisperTarget = null
                            }
                        },
                        placeholder = { Text("Type a message...", color = Color(0xFFCEBFE0)) },
                        maxLines = 4,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = palette.accent,
                            unfocusedBorderColor = Color(0xFF7D6299),
                            focusedContainerColor = Color(0xFF3E2C56),
                            unfocusedContainerColor = Color(0xFF35254A),
                            focusedTextColor = Color(0xFFFFFAFC),
                            unfocusedTextColor = Color(0xFFFFFAFC)
                        ),
                        modifier = Modifier.weight(1f).testTag("chat_message_input")
                    )
                    Surface(
                        shape = CircleShape,
                        color = palette.accent,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .clickable(onClick = sendPlainOrCommand)
                            .testTag("chat_send_btn")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = Color(0xFF1F122E))
                        }
                    }
                }
            }
        }

        if (confettiBurstKey > 0) {
            ConfettiBurstOverlay(triggerKey = confettiBurstKey)
        }
        if (petalBurstKey > 0) {
            ChatRosePetalBurstOverlay(burstKey = petalBurstKey)
        }
    }

    // Floating Emoji Reactions + Delete Sheet Dialog
    actionTarget?.let { msg ->
        val canDelete = msg.senderUid == profile.userId || profile.role == "teacher"
        AlertDialog(
            onDismissRequest = { actionTarget = null },
            containerColor = Color(0xFF23183F),
            title = { Text("React or Manage", fontFamily = BubblegumFontFamily, fontSize = 22.sp, color = Color.White) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        CHAT_REACTION_EMOJIS.forEach { emoji ->
                            Surface(
                                shape = CircleShape,
                                color = if (profile.userId in msg.reactions[emoji].orEmpty()) palette.bubbleOut else Color(0xFF332459),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        onToggleReaction(msg.id, emoji)
                                        RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                                        actionTarget = null
                                    }
                            ) {
                                Text(emoji, fontSize = 22.sp, modifier = Modifier.padding(8.dp))
                            }
                        }
                    }
                    if (canDelete) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF4F1A2C),
                            border = BorderStroke(1.dp, Color(0xFFFF7A9A)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    confirmDeleteTarget = msg
                                    actionTarget = null
                                }
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Rounded.DeleteOutline, null, tint = Color(0xFFFF9BB2))
                                Text("Delete Message", color = Color.White, style = MaterialTheme.typography.titleSmall)
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { actionTarget = null }) { Text("Close", color = Color(0xFFD8CCFF)) } }
        )
    }

    confirmDeleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { confirmDeleteTarget = null },
            containerColor = Color(0xFF23183F),
            title = { Text("Delete message?", color = Color.White) },
            text = { Text("This will remove the message from this chat.", color = Color(0xFFEDE0F7)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteMessage(target.id)
                    confirmDeleteTarget = null
                }) { Text("Delete", color = Color(0xFFFF7A9A), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { confirmDeleteTarget = null }) { Text("Cancel", color = Color(0xFFD8CCFF)) } }
        )
    }

    if (showPollDialog) {
        ChatPollCreatorDialog(
            onDismiss = { showPollDialog = false },
            onCreate = { q, opts ->
                onSendPoll(q, opts)
                showPollDialog = false
            }
        )
    }

    if (showNoteDialog) {
        ChatNoteComposerDialog(
            onDismiss = { showNoteDialog = false },
            onPostNote = { _, body ->
                onSendMessage("note", body, "", "", null, "", false, "", "", "")
                showNoteDialog = false
                RoseVerseSfx.pop(haptic, motion.soundEnabled)
            }
        )
    }

    fullscreenImagePath?.let { path ->
        AlertDialog(
            onDismissRequest = { fullscreenImagePath = null },
            containerColor = Color(0xFF140D24),
            text = {
                LocalChatImagePreview(
                    path = path,
                    contentDescription = "Full photo preview",
                    modifier = Modifier.fillMaxWidth().height(340.dp).clip(RoundedCornerShape(18.dp))
                )
            },
            confirmButton = { TextButton(onClick = { fullscreenImagePath = null }) { Text("Close", color = Color.White) } }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
private fun ChatMessageBubbleRow(
    msg: ChatMessage,
    isMine: Boolean,
    currentUserId: String,
    palette: ChatThemePalette,
    isAudioPlaying: Boolean,
    onOpenActions: () -> Unit,
    onReactionTap: (String) -> Unit,
    onVotePoll: (String) -> Unit,
    onOpenImage: () -> Unit,
    onOpenFile: () -> Unit,
    onToggleAudio: () -> Unit
) {
    val timeStr = remember(msg.createdAtMs) {
        SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(msg.createdAtMs))
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isMine) 20.dp else 6.dp,
                bottomEnd = if (isMine) 6.dp else 20.dp
            ),
            color = when {
                msg.deleted -> Color(0xFF2B203B)
                msg.isWhisper -> Color(0xFF432A5E)
                msg.specialEffect == "crown" -> Color(0xFF4B3719)
                msg.specialEffect == "roseburst" -> Color(0xFF562542)
                msg.specialEffect == "magic" -> Color(0xFF39275C)
                msg.specialEffect == "confetti" -> Color(0xFF48254A)
                msg.kind == "note" -> Color(0xFF4A381D)
                isMine -> palette.bubbleOut
                else -> Color(0xFF3A2952)
            },
            border = BorderStroke(
                if (msg.isWhisper || msg.specialEffect.isNotBlank()) 1.8.dp else 1.3.dp,
                when {
                    msg.deleted -> Color(0xFF6B5A80)
                    msg.isWhisper -> Color(0xFFCBB2FF)
                    msg.specialEffect == "crown" -> Color(0xFFFFD87A)
                    msg.specialEffect == "roseburst" -> Color(0xFFFF98C8)
                    msg.specialEffect == "magic" -> Color(0xFFD8C2FF)
                    msg.specialEffect == "confetti" -> Color(0xFFFFC09A)
                    msg.kind == "note" -> Color(0xFFFFD87A)
                    isMine -> palette.bubbleOutBorder
                    else -> Color(0xFF83639E)
                }
            ),
            modifier = Modifier
                .widthIn(max = 300.dp)
                .combinedClickable(
                    onClick = {
                        when {
                            msg.deleted -> {}
                            msg.kind == "image" -> onOpenImage()
                            msg.kind == "video" || (msg.kind == "note" && msg.attachmentPath.isNotBlank()) -> onOpenFile()
                            else -> onOpenActions()
                        }
                    },
                    onLongClick = onOpenActions
                )
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (!isMine && !msg.deleted) {
                    Text(
                        msg.senderName + if (msg.senderRole == "teacher") " ★ Teacher" else "",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = if (msg.senderRole == "teacher") Color(0xFFFFE58F) else palette.accent
                    )
                }

                when {
                    msg.deleted -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Block, null, tint = Color(0xFFB3A6CE), modifier = Modifier.size(16.dp))
                            Text(
                                "This message was deleted",
                                style = MaterialTheme.typography.bodySmall.copy(fontStyle = FontStyle.Italic),
                                color = Color(0xFFB3A6CE)
                            )
                        }
                    }

                    msg.kind == "poll" -> {
                        val totalVotes = msg.pollOptions.sumOf { it.voterUids.size }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.Poll, null, tint = Color(0xFF8BE9FD), modifier = Modifier.size(18.dp))
                            Text(msg.pollQuestion, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        }
                        msg.pollOptions.forEach { opt ->
                            val frac = if (totalVotes == 0) 0f else opt.voterUids.size.toFloat() / totalVotes
                            val animatedFrac by animateFloatAsState(frac, label = "poll_bar")
                            val voted = currentUserId in opt.voterUids
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF1A1230),
                                border = BorderStroke(1.dp, if (voted) Color(0xFF8EFFD2) else Color(0xFF5D4D88)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onVotePoll(opt.id) }
                            ) {
                                Box(Modifier.fillMaxWidth()) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth(animatedFrac)
                                            .height(38.dp)
                                            .background(if (voted) Color(0xFF1F6E56) else Color(0xFF3E2D6E))
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            if (voted) Icon(Icons.Rounded.CheckCircle, null, tint = Color(0xFF8EFFD2), modifier = Modifier.size(15.dp))
                                            Text(opt.text, style = MaterialTheme.typography.bodySmall, color = Color.White)
                                        }
                                        Text("${opt.voterUids.size}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE58F))
                                    }
                                }
                            }
                        }
                        Text("$totalVotes vote${if (totalVotes == 1) "" else "s"}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD8CCFF))
                    }

                    msg.kind == "image" -> {
                        LocalChatImagePreview(
                            path = msg.attachmentPath,
                            contentDescription = msg.attachmentName,
                            modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(14.dp))
                        )
                        if (msg.text.isNotBlank()) Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }

                    msg.kind == "video" -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF132944),
                            border = BorderStroke(1.dp, Color(0xFF8BE9FD)),
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenFile)
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Rounded.Videocam, null, tint = Color(0xFF8BE9FD), modifier = Modifier.size(28.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(msg.attachmentName.ifBlank { "Video clip" }, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Tap to play • ${msg.attachmentSizeLabel}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB8ECFF))
                                }
                                Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
                            }
                        }
                        if (msg.text.isNotBlank()) Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }

                    msg.kind == "audio" -> {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Color(0xFF12362E),
                            border = BorderStroke(1.dp, Color(0xFF8EFFD2)),
                            modifier = Modifier.fillMaxWidth().clickable(onClick = onToggleAudio)
                        ) {
                            Row(
                                Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    if (isAudioPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play audio",
                                    tint = Color(0xFF8EFFD2),
                                    modifier = Modifier.size(28.dp)
                                )
                                Column(Modifier.weight(1f)) {
                                    Text(msg.attachmentName.ifBlank { "Audio clip" }, style = MaterialTheme.typography.titleSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(if (isAudioPlaying) "Playing..." else "Tap to play • ${msg.attachmentSizeLabel}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFC4FFE7))
                                }
                            }
                        }
                        if (msg.text.isNotBlank()) Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                    }

                    msg.kind == "note" -> {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Rounded.StickyNote2, null, tint = Color(0xFFFFE58F), modifier = Modifier.size(18.dp))
                            Text(
                                if (msg.attachmentName.isNotBlank()) msg.attachmentName else "Class Note",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFE58F)
                            )
                        }
                        if (msg.text.isNotBlank()) Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        if (msg.attachmentPath.isNotBlank()) {
                            Text("Tap to open file (${msg.attachmentSizeLabel})", style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFE58F))
                        }
                    }

                    msg.isWhisper -> {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, null, tint = Color(0xFFD8C2FF), modifier = Modifier.size(15.dp))
                            Text(
                                text = if (isMine) "Private whisper to ${msg.whisperTargetName}"
                                else "Whisper from ${msg.senderName}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFFD8C2FF)
                            )
                        }
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFFFAFC))
                    }

                    msg.specialEffect == "sticker" -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            AnimatedRoseMascot(size = 84.dp, mood = MascotMood.CELEBRATE)
                            Text(
                                msg.text,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color(0xFFFFE6F0)
                            )
                        }
                    }

                    msg.specialEffect.isNotBlank() -> {
                        val (fxIcon, fxTint, fxLabel) = when (msg.specialEffect) {
                            "crown" -> Triple(Icons.Rounded.WorkspacePremium, Color(0xFFFFD87A), "Royal Shoutout")
                            "roseburst" -> Triple(Icons.Rounded.LocalFlorist, Color(0xFFFF98C8), "Rose Burst")
                            "confetti" -> Triple(Icons.Rounded.AutoAwesome, Color(0xFFFFC09A), "Confetti Cheer")
                            else -> Triple(Icons.Rounded.AutoAwesome, Color(0xFFD8C2FF), "Sparkle Spell")
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(fxIcon, null, tint = fxTint, modifier = Modifier.size(18.dp))
                            Text(
                                fxLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = fxTint
                            )
                        }
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFFFAFC))
                    }

                    else -> {
                        Text(msg.text, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFFFFAFC))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(timeStr, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.72f))
                    if (!msg.deleted) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            Icons.Rounded.AddReaction,
                            contentDescription = "React",
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(15.dp).clickable(onClick = onOpenActions)
                        )
                    }
                }
            }
        }

        // Reaction chips bar
        if (msg.reactions.isNotEmpty() && !msg.deleted) {
            FlowRow(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                msg.reactions.forEach { (emoji, uids) ->
                    val mine = currentUserId in uids
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (mine) palette.bubbleOut else Color(0xFF281D46),
                        border = BorderStroke(1.dp, if (mine) palette.accent else Color(0xFF6B5A94)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onReactionTap(emoji) }
                    ) {
                        Text(
                            "$emoji ${uids.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AttachOptionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 4.dp)
    ) {
        Surface(shape = CircleShape, color = tint.copy(alpha = 0.18f), border = BorderStroke(1.dp, tint)) {
            Icon(icon, label, tint = tint, modifier = Modifier.padding(8.dp).size(20.dp))
        }
        Spacer(Modifier.height(3.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFFFAFC))
    }
}

@Composable
private fun ChatRosePetalBurstOverlay(burstKey: Int) {
    val motion = LocalMotionSettings.current
    if (motion.reducedMotion) return
    val progress = remember(burstKey) { Animatable(0f) }
    LaunchedEffect(burstKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = 1900, easing = LinearEasing))
    }
    if (progress.value >= 1f) return
    val petals = remember(burstKey) {
        List(26) { i ->
            val seed = (i * 37 + burstKey * 19) % 100
            Triple(seed / 100f, 0.08f + (i % 6) * 0.14f, (i % 5) * 45f)
        }
    }
    Canvas(modifier = Modifier.fillMaxSize()) {
        val p = progress.value
        petals.forEachIndexed { idx, (startXFrac, speedMul, baseRot) ->
            val drift = sin(p * 6f + idx) * 28f
            val x = size.width * startXFrac + drift
            val y = -40f + (size.height + 120f) * (p * (0.75f + speedMul)).coerceAtMost(1.1f)
            val alpha = ((1f - p) * 1.2f).coerceIn(0f, 0.95f)
            val color = when (idx % 3) {
                0 -> Color(0xFFFF9EC4).copy(alpha = alpha)
                1 -> Color(0xFFFFBDD8).copy(alpha = alpha)
                else -> Color(0xFFF675A8).copy(alpha = alpha)
            }
            rotate(degrees = baseRot + p * 260f, pivot = Offset(x, y)) {
                drawOval(color = color, topLeft = Offset(x - 14f, y - 9f), size = Size(28f, 18f))
            }
        }
    }
}
