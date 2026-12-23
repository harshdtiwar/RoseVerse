package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ElevenLabsService
import com.example.data.MAX_RIA_ATTACHMENT_BYTES
import com.example.data.RiaAttachment
import com.example.data.RiaClassroomContext
import com.example.data.RiaMessage
import com.example.ui.components.RoseTopBar
import com.example.ui.theme.BackdropStyle
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.CosmicVideoBackdrop
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.SunburstRaysOverlay
import com.example.ui.theme.rememberMascotBob
import com.example.ui.theme.shimmerSweep
import com.example.viewmodel.RiaUiState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class RiaQuickPrompt(
    val label: String,
    val prompt: String,
    val icon: ImageVector,
    val accent: Color,
    val container: Color
)

private suspend fun readAttachmentFromUri(context: Context, uri: Uri): Result<RiaAttachment> =
    withContext(Dispatchers.IO) {
        runCatching {
            val cr = context.contentResolver
            var name = "attachment"
            var reportedSize = -1L
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = c.getColumnIndex(OpenableColumns.SIZE)
                    if (nameIdx >= 0) name = c.getString(nameIdx) ?: name
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) reportedSize = c.getLong(sizeIdx)
                }
            }
            if (reportedSize > MAX_RIA_ATTACHMENT_BYTES) {
                throw IllegalArgumentException("File is too large (${reportedSize / (1024 * 1024)} MB). Please pick a file under 18 MB!")
            }
            val bytes = cr.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Could not open that file.")
            if (bytes.size > MAX_RIA_ATTACHMENT_BYTES) {
                throw IllegalArgumentException("File is too large (${bytes.size / (1024 * 1024)} MB). Please pick a file under 18 MB!")
            }
            val mime = cr.getType(uri) ?: guessMimeFromName(name)
            val sizeLabel = if (bytes.size >= 1024 * 1024) {
                "%.1f MB".format(bytes.size / (1024f * 1024f))
            } else {
                "${(bytes.size / 1024).coerceAtLeast(1)} KB"
            }
            RiaAttachment(
                displayName = name,
                mimeType = mime,
                bytes = bytes,
                sizeLabel = sizeLabel
            )
        }
    }

private fun guessMimeFromName(name: String): String {
    val lower = name.lowercase()
    return when {
        lower.endsWith(".jpg") || lower.endsWith(".jpeg") -> "image/jpeg"
        lower.endsWith(".png") -> "image/png"
        lower.endsWith(".webp") -> "image/webp"
        lower.endsWith(".mp4") -> "video/mp4"
        lower.endsWith(".mov") -> "video/quicktime"
        lower.endsWith(".pdf") -> "application/pdf"
        lower.endsWith(".mp3") -> "audio/mpeg"
        lower.endsWith(".txt") || lower.endsWith(".md") -> "text/plain"
        lower.endsWith(".csv") -> "text/csv"
        lower.endsWith(".json") -> "application/json"
        else -> "application/octet-stream"
    }
}

@Composable
fun RiaChatScreen(
    messages: List<RiaMessage>,
    uiState: RiaUiState,
    classroomContext: RiaClassroomContext,
    onSend: (String, RiaAttachment?, Boolean) -> Unit,
    onRetry: () -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = RoseVerseTokens.extra
    val motion = LocalMotionSettings.current
    val haptic = LocalHapticFeedback.current
    val clipboard = LocalClipboardManager.current
    val bobY = rememberMascotBob(amplitudeDp = 3.5f, durationMs = 1900)
    var input by remember { mutableStateOf("") }
    var pendingAttachment by remember { mutableStateOf<RiaAttachment?>(null) }
    var attachmentNotice by remember { mutableStateOf<String?>(null) }
    var explainCarefully by remember { mutableStateOf(true) }
    var copiedMsgId by remember { mutableStateOf<String?>(null) }
    var speakingMsgId by remember { mutableStateOf<String?>(null) }
    var voiceStatus by remember { mutableStateOf<String?>(null) }
    val listState = rememberLazyListState()

    DisposableEffect(Unit) {
        onDispose { ElevenLabsService.stopVoice() }
    }

    val handlePickedUri: (Uri?) -> Unit = { uri ->
        if (uri != null) {
            scope.launch {
                attachmentNotice = "Loading file..."
                readAttachmentFromUri(context, uri)
                    .onSuccess { att ->
                        pendingAttachment = att
                        attachmentNotice = null
                        RoseVerseSfx.fileAttach(haptic, motion.soundEnabled)
                    }
                    .onFailure {
                        attachmentNotice = "Something went wrong"
                        RoseVerseSfx.softError(haptic, motion.soundEnabled)
                    }
            }
        }
    }

    val anyFilePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), handlePickedUri)
    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), handlePickedUri)
    val videoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument(), handlePickedUri)

    val isTeacher = classroomContext.isTeacher
    val userBubbleColor = if (isTeacher) Color(0xFF7B57E0) else Color(0xFFD93F87)
    val userBubbleShadow = if (isTeacher) Color(0xFF4B2FA3) else Color(0xFF8C1C54)

    LaunchedEffect(messages.size, messages.lastOrNull()?.text?.length, uiState) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val quickPrompts = remember(isTeacher) {
        if (isTeacher) {
            listOf(
                RiaQuickPrompt("Schedule", "Summarize our upcoming class schedule and announcements step by step.", Icons.Rounded.CalendarMonth, Color(0xFF8CE0FF), Color(0xFF1A3A54)),
                RiaQuickPrompt("Explain Topic", "Explain Fractions and Decimals for Class 7 carefully step by step with an example.", Icons.AutoMirrored.Rounded.MenuBook, Color(0xFF8EFFD2), Color(0xFF163D34)),
                RiaQuickPrompt("Quick Quiz", "Give me one fun Class 7 Science quiz question with a step-by-step explanation after I answer.", Icons.Rounded.Quiz, Color(0xFFFFB2D2), Color(0xFF4E1F3A)),
                RiaQuickPrompt("App Guide", "Explain all RoseVerse features including Roj Rockstar, Birthday Cards, and Games Arcade.", Icons.AutoMirrored.Rounded.HelpOutline, Color(0xFFE0D1FF), Color(0xFF33265A))
            )
        } else {
            listOf(
                RiaQuickPrompt("Explain Slowly", "Explain how Photosynthesis works carefully step by step like a story for Class 7!", Icons.Rounded.Psychology, Color(0xFF8EFFD2), Color(0xFF163D34)),
                RiaQuickPrompt("My Schedule", "What is coming up in our class schedule, events, and announcements?", Icons.Rounded.CalendarMonth, Color(0xFF8CE0FF), Color(0xFF1A3A54)),
                RiaQuickPrompt("Riddle", "Tell me a fun Class 7 riddle and explain how to think about it without spoiling it yet!", Icons.Rounded.Lightbulb, Color(0xFFFFE58F), Color(0xFF4B370E)),
                RiaQuickPrompt("Quiz Me", "Give me a fun Class 7 Maths quiz question and wait for my guess before explaining carefully!", Icons.Rounded.Quiz, Color(0xFFFFB2D2), Color(0xFF4E1F3A))
            )
        }
    }

    val isBusy = uiState == RiaUiState.Thinking || uiState == RiaUiState.Streaming

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop(style = BackdropStyle.COSMIC)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
                .align(Alignment.TopCenter)
                .imePadding()
                .navigationBarsPadding()
        ) {
            RoseTopBar(
                title = "RIA • AI Tutor",
                subtitle = when (uiState) {
                    RiaUiState.Thinking -> "Reading carefully..."
                    RiaUiState.Streaming -> "Explaining step-by-step..."
                    is RiaUiState.Error -> "Connection paused"
                    else -> "Image, Video & File Helper"
                },
                onBack = onBack,
                actions = {
                    IconButton(
                        onClick = {
                            RoseVerseSfx.tap(haptic, motion.soundEnabled)
                            ElevenLabsService.stopVoice()
                            speakingMsgId = null
                            onClear()
                        },
                        modifier = Modifier.testTag("ria_clear_button")
                    ) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear conversation", tint = Color(0xFFE0D1FF))
                    }
                }
            )

            // Hero strip with Step-by-Step toggle
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFF281C4B).copy(alpha = 0.88f),
                border = BorderStroke(2.dp, Color(0xFFA78BFA).copy(alpha = 0.7f)),
                shadowElevation = 6.dp
            ) {
                Box(modifier = Modifier.shimmerSweep(durationMs = 3400, color = Color.White.copy(alpha = 0.14f))) {
                    SunburstRaysOverlay(modifier = Modifier.matchParentSize().alpha(0.08f), rayColor = Color.White, rayCount = 10)
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_ria_avatar),
                            contentDescription = "RIA Avatar",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .offset(y = bobY.dp)
                                .clip(CircleShape)
                                .border(2.5.dp, Color(0xFFFFB2D2), CircleShape)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isTeacher) "Teacher AI + File Vision" else "Step-by-Step AI Tutor",
                                fontFamily = BalooFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = Color.White
                            )
                            Text(
                                text = "Send photos, videos, PDFs or notes for careful explanations!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFE6DCFF),
                                maxLines = 2
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (explainCarefully) Color(0xFF1F8F68) else Color(0xFF3E3166),
                            border = BorderStroke(1.5.dp, if (explainCarefully) Color(0xFF8EFFD2) else Color(0xFF9F90CC)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    explainCarefully = !explainCarefully
                                    RoseVerseSfx.toggle(haptic, explainCarefully, motion.soundEnabled)
                                }
                        ) {
                            Text(
                                text = if (explainCarefully) "Careful\nON" else "Quick\nMode",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Messages
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(messages, key = { _, m -> m.id }) { index, msg ->
                    SpringEntrance(delayMillis = if (index < 3) index * 40 else 0) {
                        RiaMessageBubble(
                            msg = msg,
                            userBubbleColor = userBubbleColor,
                            userBubbleShadow = userBubbleShadow,
                            copied = copiedMsgId == msg.id,
                            speaking = speakingMsgId == msg.id,
                            onCopy = {
                                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                clipboard.setText(AnnotatedString(msg.text))
                                copiedMsgId = msg.id
                            },
                            onListen = {
                                if (speakingMsgId == msg.id) {
                                    ElevenLabsService.stopVoice()
                                    speakingMsgId = null
                                    voiceStatus = null
                                } else {
                                    RoseVerseSfx.aiExplain(motion.soundEnabled)
                                    speakingMsgId = msg.id
                                    scope.launch {
                                        ElevenLabsService.speak(context, msg.text) { status ->
                                            voiceStatus = status
                                        }
                                    }
                                }
                            }
                        )
                    }
                }
                if (uiState == RiaUiState.Thinking) {
                    item(key = "ria_typing_indicator") {
                        RiaTypingBubble(bobY = bobY)
                    }
                }
            }

            // Voice status hint
            AnimatedVisibility(visible = voiceStatus != null) {
                Text(
                    text = voiceStatus.orEmpty(),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFB5E0FF),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 2.dp)
                )
            }

            // Error Banner
            AnimatedVisibility(
                visible = uiState is RiaUiState.Error,
                enter = fadeIn() + slideInVertically { it / 2 },
                exit = fadeOut()
            ) {
                val errMsg = (uiState as? RiaUiState.Error)?.message.orEmpty()
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFF4F1D2C),
                    border = BorderStroke(1.5.dp, Color(0xFFFF7A9A))
                ) {
                    Row(
                        modifier = Modifier.padding(start = 14.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(errMsg, style = MaterialTheme.typography.bodySmall, color = Color.White, modifier = Modifier.weight(1f))
                        IconButton(
                            onClick = {
                                RoseVerseSfx.tap(haptic, motion.soundEnabled)
                                onRetry()
                            },
                            modifier = Modifier.testTag("ria_retry_button")
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Retry", tint = Color(0xFFFFB2C6))
                        }
                    }
                }
            }

            // Attachment upload notice / preview chip
            AnimatedVisibility(visible = attachmentNotice != null) {
                Text(
                    text = attachmentNotice.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFFFE58F),
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 4.dp)
                )
            }

            AnimatedVisibility(visible = pendingAttachment != null) {
                pendingAttachment?.let { att ->
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = Color(0xFF2B224D),
                        border = BorderStroke(2.dp, Color(0xFF4CC9F0))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                when {
                                    att.isImage -> Icons.Rounded.Image
                                    att.isVideo -> Icons.Rounded.Videocam
                                    else -> Icons.Rounded.Description
                                },
                                contentDescription = null,
                                tint = Color(0xFF8CE0FF),
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Column(Modifier.weight(1f)) {
                                Text(att.displayName, style = MaterialTheme.typography.labelMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${att.kindLabel} • ${att.sizeLabel} ready for RIA", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8CE0FF))
                            }
                            IconButton(onClick = { pendingAttachment = null }) {
                                Icon(Icons.Rounded.Close, "Remove attachment", tint = Color(0xFFFFB2D2))
                            }
                        }
                    }
                }
            }

            // Quick Prompt Pills
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                quickPrompts.forEach { qp ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = qp.container,
                        border = BorderStroke(1.5.dp, qp.accent.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable(enabled = !isBusy) {
                                RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                                onSend(qp.prompt, pendingAttachment, explainCarefully)
                                pendingAttachment = null
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(qp.icon, contentDescription = null, tint = qp.accent, modifier = Modifier.size(18.dp))
                            Text(qp.label, style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                    }
                }
            }

            // Multimodal Upload Pills Row (Photo / Video / Any File)
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                UploadChip("Photo", Icons.Rounded.Image, Color(0xFFFF82B2), Color(0xFF4B1F3B)) {
                    RoseVerseSfx.tap(haptic, motion.soundEnabled)
                    imagePicker.launch(arrayOf("image/*"))
                }
                UploadChip("Video", Icons.Rounded.Videocam, Color(0xFF72D6FF), Color(0xFF163852)) {
                    RoseVerseSfx.tap(haptic, motion.soundEnabled)
                    videoPicker.launch(arrayOf("video/*"))
                }
                UploadChip("Any File", Icons.Rounded.AttachFile, Color(0xFFFFD166), Color(0xFF463210)) {
                    RoseVerseSfx.tap(haptic, motion.soundEnabled)
                    anyFilePicker.launch(arrayOf("*/*"))
                }
            }

            // Composer Bar
            Surface(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                shape = RoundedCornerShape(28.dp),
                color = Color(0xFF23183F),
                border = BorderStroke(2.dp, extra.lavender.copy(alpha = 0.65f)),
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = input,
                        onValueChange = { input = it },
                        placeholder = {
                            Text(
                                "Ask anything or explain attached file...",
                                color = Color(0xFFCBBEEA),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        singleLine = false,
                        maxLines = 4,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(color = Color.White),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f).testTag("ria_chat_input")
                    )
                    Spacer(Modifier.width(6.dp))
                    val canSend = (input.isNotBlank() || pendingAttachment != null) && !isBusy
                    val btnTop = if (canSend) userBubbleColor else Color(0xFF3E3160)
                    val btnShadow = if (canSend) userBubbleShadow else Color(0xFF241B3B)
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .clickable(enabled = canSend) {
                                val text = input
                                val att = pendingAttachment
                                input = ""
                                pendingAttachment = null
                                RoseVerseSfx.aiExplain(motion.soundEnabled)
                                onSend(text, att, explainCarefully)
                            }
                            .testTag("ria_send_button")
                    ) {
                        Box(Modifier.fillMaxSize().padding(top = 3.dp).clip(CircleShape).background(btnShadow))
                        Box(
                            Modifier.fillMaxSize().padding(bottom = 3.dp).clip(CircleShape).background(btnTop),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send to RIA", tint = Color.White, modifier = Modifier.size(22.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UploadChip(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = bg,
        border = BorderStroke(1.5.dp, tint.copy(alpha = 0.7f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = Color.White)
        }
    }
}

@Composable
private fun RiaMessageBubble(
    msg: RiaMessage,
    userBubbleColor: Color,
    userBubbleShadow: Color,
    copied: Boolean,
    speaking: Boolean,
    onCopy: () -> Unit,
    onListen: () -> Unit
) {
    val bubbleShape = RoundedCornerShape(
        topStart = 22.dp,
        topEnd = 22.dp,
        bottomStart = if (msg.fromUser) 22.dp else 6.dp,
        bottomEnd = if (msg.fromUser) 6.dp else 22.dp
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        if (!msg.fromUser) {
            Image(
                painter = painterResource(R.drawable.img_ria_avatar),
                contentDescription = "RIA",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(36.dp).clip(CircleShape).border(2.dp, Color(0xFFC4ADFF), CircleShape)
            )
            Spacer(Modifier.width(8.dp))
        }

        Column(horizontalAlignment = if (msg.fromUser) Alignment.End else Alignment.Start) {
            Box(modifier = Modifier.widthIn(max = 310.dp)) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(top = 3.dp)
                        .clip(bubbleShape)
                        .background(if (msg.fromUser) userBubbleShadow else Color(0xFF1A1330))
                )
                Surface(
                    shape = bubbleShape,
                    color = if (msg.fromUser) userBubbleColor else Color(0xFF281D46),
                    border = if (msg.fromUser) BorderStroke(1.5.dp, Color.White.copy(0.28f)) else BorderStroke(1.5.dp, Color(0xFF7B66B8)),
                    modifier = Modifier.padding(bottom = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!msg.attachmentSummary.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color.Black.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        when (msg.attachmentKind) {
                                            "Image" -> Icons.Rounded.Image
                                            "Video" -> Icons.Rounded.Videocam
                                            else -> Icons.Rounded.Description
                                        },
                                        contentDescription = null,
                                        tint = Color(0xFFFFE58F),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(msg.attachmentSummary, style = MaterialTheme.typography.labelSmall, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        Text(
                            text = if (msg.fromUser) AnnotatedString(msg.text) else formatRiaText(msg.text),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White
                        )
                    }
                }
            }

            if (!msg.fromUser && msg.text.length > 16) {
                Row(
                    modifier = Modifier.padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (speaking) Color(0xFF1F8F68) else Color(0xFF2B204B),
                        border = BorderStroke(1.dp, if (speaking) Color(0xFF8EFFD2) else Color(0xFF7B66B8)),
                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable(onClick = onListen)
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(if (speaking) Icons.Rounded.StopCircle else Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Listen", tint = Color.White, modifier = Modifier.size(15.dp))
                            Text(if (speaking) "Stop" else "Listen", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF2B204B),
                        border = BorderStroke(1.dp, Color(0xFF7B66B8)),
                        modifier = Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable(onClick = onCopy)
                    ) {
                        Row(Modifier.padding(horizontal = 10.dp, vertical = 5.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy", tint = if (copied) Color(0xFF8EFFD2) else Color.White, modifier = Modifier.size(14.dp))
                            Text(if (copied) "Copied!" else "Copy", style = MaterialTheme.typography.labelSmall, color = if (copied) Color(0xFF8EFFD2) else Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RiaTypingBubble(bobY: Float) {
    val motion = LocalMotionSettings.current
    val transition = rememberInfiniteTransition(label = "ria_typing_dots")

    Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Image(
            painter = painterResource(R.drawable.img_ria_avatar),
            contentDescription = "RIA is thinking",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(36.dp).offset(y = bobY.dp).clip(CircleShape).border(2.dp, Color(0xFFC4ADFF), CircleShape)
        )
        Surface(
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 6.dp, bottomEnd = 20.dp),
            color = Color(0xFF2D2152),
            border = BorderStroke(1.5.dp, Color(0xFFA78BFA))
        ) {
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(Color(0xFFC4ADFF), Color(0xFFFF82B2), Color(0xFF72D6FF)).forEachIndexed { idx, color ->
                    val bounce = if (motion.reducedMotion) 0f else {
                        val value by transition.animateFloat(
                            initialValue = 0f,
                            targetValue = -6f,
                            animationSpec = infiniteRepeatable(tween(420, delayMillis = idx * 140, easing = LinearEasing), RepeatMode.Reverse),
                            label = "dot_$idx"
                        )
                        value
                    }
                    Box(Modifier.offset(y = bounce.dp).size(9.dp).clip(CircleShape).background(color))
                }
                Spacer(Modifier.width(4.dp))
                Text("Thinking carefully...", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
    }
}

private fun formatRiaText(raw: String): AnnotatedString = buildAnnotatedString {
    val lines = raw.split("\n")
    lines.forEachIndexed { lineIdx, line ->
        val normalized = when {
            line.startsWith("- ") -> "• " + line.removePrefix("- ")
            line.startsWith("* ") -> "• " + line.removePrefix("* ")
            else -> line
        }
        var cursor = 0
        while (cursor < normalized.length) {
            val startBold = normalized.indexOf("**", cursor)
            if (startBold == -1) {
                append(normalized.substring(cursor))
                break
            }
            val endBold = normalized.indexOf("**", startBold + 2)
            if (endBold == -1) {
                append(normalized.substring(cursor))
                break
            }
            if (startBold > cursor) append(normalized.substring(cursor, startBold))
            withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFFFFE58F))) {
                append(normalized.substring(startBold + 2, endBold))
            }
            cursor = endBold + 2
        }
        if (lineIdx < lines.lastIndex) append("\n")
    }
}
