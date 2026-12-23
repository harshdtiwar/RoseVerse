package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.StopCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.ElevenLabsService
import com.example.data.RoseMusicMood
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseTopBar
import com.example.ui.theme.BackdropStyle
import com.example.ui.theme.BubblegumFontFamily
import com.example.ui.theme.CosmicVideoBackdrop
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.shimmerSweep
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private data class BirthdayTheme(
    val name: String,
    val bgTop: Color,
    val bgBottom: Color,
    val accent: Color,
    val accentSecondary: Color,
    val border: Color
)

private val BIRTHDAY_THEMES = listOf(
    BirthdayTheme("Cosmic Party", Color(0xFF28104B), Color(0xFF140B29), Color(0xFFFF66B2), Color(0xFFFFD166), Color(0xFFFF9BD2)),
    BirthdayTheme("Rose Glow", Color(0xFF5A163C), Color(0xFF280B20), Color(0xFFFFB2D2), Color(0xFFFFE58F), Color(0xFFFF82B2)),
    BirthdayTheme("Golden Royal", Color(0xFF472C08), Color(0xFF1E1308), Color(0xFFFFD166), Color(0xFFFF8FA3), Color(0xFFFFE28A)),
    BirthdayTheme("Rainbow Candy", Color(0xFF15325B), Color(0xFF2F1246), Color(0xFF4CC9F0), Color(0xFF80FFDB), Color(0xFFA78BFA))
)

private val TEACHER_ROYAL_THEME = BirthdayTheme(
    name = "Royal Teacher",
    bgTop = Color(0xFF430C27),
    bgBottom = Color(0xFF19082A),
    accent = Color(0xFFFFD166),
    accentSecondary = Color(0xFFFFE99C),
    border = Color(0xFFFFD166)
)

private val STUDENT_BIRTHDAY_MESSAGE =
    "Wishing you a sparkling year full of smiles, fun memories, big dreams, and top grades in Class 7 – Rose!"

private val TEACHER_BIRTHDAY_MESSAGE =
    "Thank you for guiding Class 7 – Rose with kindness, patience, and wisdom every single day. May your birthday shine as brightly as the inspiration you bring to all of us!"

private val TEACHER_PRESET_MESSAGES = listOf(
    "Thank you for guiding Class 7 – Rose with kindness, patience, and wisdom every single day. May your birthday shine as brightly as the inspiration you bring to all of us!",
    "To our wonderful teacher: your lessons spark curiosity, your smile brightens our classroom, and your belief helps us grow. Wishing you endless joy, health, and happiness!",
    "Happy Birthday to the best mentor in our RoseVerse! Thank you for making every class magical, encouraging our dreams, and always cheering us on!"
)

@Composable
fun BirthdayCardScreen(
    senderDefaultName: String,
    initialTeacherSpecial: Boolean = false,
    initialRecipientName: String = "",
    onCelebrate: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current

    var isTeacherSpecial by remember(initialTeacherSpecial) { mutableStateOf(initialTeacherSpecial) }
    var recipientName by remember(initialRecipientName, initialTeacherSpecial) {
        mutableStateOf(
            when {
                initialRecipientName.isNotBlank() -> initialRecipientName
                initialTeacherSpecial -> "Dear Teacher"
                else -> "RoseVerse Star"
            }
        )
    }
    var wishHeadline by remember(initialTeacherSpecial) {
        mutableStateOf(if (initialTeacherSpecial) "Happy Birthday, Dear Teacher!" else "Happy Birthday!")
    }
    var message by remember(initialTeacherSpecial) {
        mutableStateOf(if (initialTeacherSpecial) TEACHER_BIRTHDAY_MESSAGE else STUDENT_BIRTHDAY_MESSAGE)
    }
    var senderName by remember { mutableStateOf(senderDefaultName.ifBlank { "Class 7 – Rose" }) }
    var themeIdx by remember { mutableIntStateOf(if (initialTeacherSpecial) 2 else 0) }
    var musicPlaying by remember { mutableStateOf(false) }
    var audioNote by remember { mutableStateOf<String?>(null) }

    DisposableEffect(Unit) {
        onDispose {
            ElevenLabsService.stopMusic()
            ElevenLabsService.stopVoice()
        }
    }

    val theme = if (isTeacherSpecial) TEACHER_ROYAL_THEME else BIRTHDAY_THEMES[themeIdx]
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = theme.accent,
        unfocusedBorderColor = Color(0xFF6B5A94),
        focusedContainerColor = Color(0xFF20153A),
        unfocusedContainerColor = Color(0xFF1B1231),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = theme.accentSecondary,
        unfocusedLabelColor = Color(0xFFD8CCFF)
    )

    Box(modifier = Modifier.fillMaxSize()) {
        CosmicVideoBackdrop(style = BackdropStyle.BIRTHDAY)

        Column(modifier = Modifier.fillMaxSize().navigationBarsPadding()) {
            RoseTopBar(
                title = "Birthday Video Card",
                subtitle = "Create, play music & share magic!",
                onBack = onBack
            )

            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Mode Switcher: Student / Friend vs Royal Teacher Special
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (!isTeacherSpecial) Color(0xFFFF66B2) else Color(0xFF241840),
                            border = BorderStroke(
                                2.dp,
                                if (!isTeacherSpecial) Color.White else Color(0xFFFF9BD2).copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    if (isTeacherSpecial) {
                                        isTeacherSpecial = false
                                        wishHeadline = "Happy Birthday!"
                                        if (recipientName == "Dear Teacher") recipientName = "RoseVerse Star"
                                        if (message in TEACHER_PRESET_MESSAGES) message = STUDENT_BIRTHDAY_MESSAGE
                                        RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                                    }
                                }
                                .testTag("bday_mode_student_btn")
                        ) {
                            Text(
                                "🎂 Student / Friend",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (!isTeacherSpecial) Color(0xFF230824) else Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (isTeacherSpecial) Color(0xFFFFD166) else Color(0xFF2B1835),
                            border = BorderStroke(
                                2.dp,
                                if (isTeacherSpecial) Color.White else Color(0xFFFFD166).copy(alpha = 0.65f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    if (!isTeacherSpecial) {
                                        isTeacherSpecial = true
                                        wishHeadline = "Happy Birthday, Dear Teacher!"
                                        if (recipientName == "RoseVerse Star") recipientName = "Dear Teacher"
                                        if (message == STUDENT_BIRTHDAY_MESSAGE) message = TEACHER_BIRTHDAY_MESSAGE
                                        RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                                    }
                                }
                                .testTag("bday_mode_teacher_btn")
                        ) {
                            Text(
                                "👑 Teacher Special",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (isTeacherSpecial) Color(0xFF2C1022) else Color(0xFFFFE99C),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
                            )
                        }
                    }
                }

                // Live Animated Video Card Preview
                item {
                    Surface(
                        shape = RoundedCornerShape(30.dp),
                        border = BorderStroke(if (isTeacherSpecial) 3.5.dp else 3.dp, theme.border),
                        shadowElevation = 16.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(if (isTeacherSpecial) 388.dp else 340.dp)
                            .shimmerSweep(
                                durationMs = if (isTeacherSpecial) 2200 else 2600,
                                color = (if (isTeacherSpecial) Color(0xFFFFE99C) else Color.White).copy(alpha = 0.24f)
                            )
                    ) {
                        BirthdayAnimatedCardStage(
                            theme = theme,
                            headline = wishHeadline.ifBlank {
                                if (isTeacherSpecial) "Happy Birthday, Dear Teacher!" else "Happy Birthday!"
                            },
                            recipient = recipientName.ifBlank {
                                if (isTeacherSpecial) "Dear Teacher" else "Dear Friend"
                            },
                            message = message,
                            sender = senderName.ifBlank { "Class 7 – Rose" },
                            isTeacherSpecial = isTeacherSpecial,
                            reducedMotion = motion.reducedMotion
                        )
                    }
                }

                // Music & Voice Controls Row
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Playful3DButton(
                            text = if (musicPlaying) "Stop Song" else "Play Music",
                            icon = if (musicPlaying) Icons.Rounded.StopCircle else Icons.Rounded.MusicNote,
                            containerColor = Color(0xFFD93F87),
                            shadowColor = Color(0xFF8C1C54),
                            onClick = {
                                if (musicPlaying) {
                                    ElevenLabsService.stopMusic()
                                    musicPlaying = false
                                    audioNote = null
                                } else {
                                    musicPlaying = true
                                    onCelebrate()
                                    scope.launch {
                                        ElevenLabsService.playMoodMusic(context, RoseMusicMood.BIRTHDAY_PARTY) { status ->
                                            audioNote = status
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Playful3DButton(
                            text = "Speak Wish",
                            icon = Icons.Rounded.RecordVoiceOver,
                            containerColor = Color(0xFF7B57E0),
                            shadowColor = Color(0xFF4B2FA3),
                            onClick = {
                                RoseVerseSfx.sparkle(motion.soundEnabled)
                                scope.launch {
                                    ElevenLabsService.speak(
                                        context,
                                        "$wishHeadline $recipientName! $message With love from $senderName."
                                    ) { status -> audioNote = status }
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (!audioNote.isNullOrBlank()) {
                        Text(
                            audioNote.orEmpty(),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFFE58F),
                            modifier = Modifier.padding(top = 6.dp, start = 4.dp)
                        )
                    }
                }

                // Theme Switcher (or Royal Teacher Tribute Presets)
                item {
                    if (isTeacherSpecial) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Heartfelt Teacher Messages",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color(0xFFFFE99C),
                                modifier = Modifier.padding(start = 4.dp)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val labels = listOf("🌹 Gratitude", "✨ Inspiration", "👑 Best Mentor")
                                labels.forEachIndexed { idx, label ->
                                    val selected = message == TEACHER_PRESET_MESSAGES[idx]
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) Color(0xFFFFD166) else Color(0xFF33142C),
                                        border = BorderStroke(1.5.dp, if (selected) Color.White else Color(0xFFFFD166).copy(alpha = 0.65f)),
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable {
                                                message = TEACHER_PRESET_MESSAGES[idx]
                                                RoseVerseSfx.sparkle(motion.soundEnabled)
                                            }
                                    ) {
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = if (selected) Color(0xFF2D1022) else Color(0xFFFFE99C),
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BIRTHDAY_THEMES.forEachIndexed { idx, t ->
                                val selected = idx == themeIdx
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) t.accent else Color(0xFF281D47),
                                    border = BorderStroke(2.dp, if (selected) Color.White else t.border.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(50))
                                        .clickable {
                                            themeIdx = idx
                                            RoseVerseSfx.bubblePopHeavy(haptic, motion.soundEnabled)
                                        }
                                ) {
                                    Text(
                                        t.name,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = if (selected) Color(0xFF1D0D2E) else Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Custom Message Editor Card
                item {
                    RoseCard(
                        containerColor = Color(0xFF231841),
                        borderColor = theme.border.copy(alpha = 0.65f)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Cake, null, tint = Color(0xFFFFD166))
                                Text("Personalize Your Card", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            OutlinedTextField(
                                value = recipientName,
                                onValueChange = { recipientName = it },
                                label = { Text("Birthday Star Name") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth().testTag("bday_recipient_input")
                            )
                            OutlinedTextField(
                                value = wishHeadline,
                                onValueChange = { wishHeadline = it },
                                label = { Text("Animated Title") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = message,
                                onValueChange = { message = it },
                                label = { Text("Special Message") },
                                minLines = 3,
                                maxLines = 5,
                                shape = RoundedCornerShape(18.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth().testTag("bday_message_input")
                            )
                            OutlinedTextField(
                                value = senderName,
                                onValueChange = { senderName = it },
                                label = { Text("From") },
                                singleLine = true,
                                shape = RoundedCornerShape(18.dp),
                                colors = fieldColors,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Share Buttons
                item {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Playful3DButton(
                            text = "Share Card",
                            icon = Icons.Rounded.Share,
                            containerColor = Color(0xFF1F8F68),
                            shadowColor = Color(0xFF105940),
                            testTag = "bday_share_image_btn",
                            onClick = {
                                RoseVerseSfx.confettiCannon(haptic, motion.soundEnabled)
                                onCelebrate()
                                scope.launch {
                                    shareBirthdayCardImage(
                                        context = context,
                                        theme = theme,
                                        headline = wishHeadline.ifBlank {
                                            if (isTeacherSpecial) "Happy Birthday, Dear Teacher!" else "Happy Birthday!"
                                        },
                                        recipient = recipientName.ifBlank {
                                            if (isTeacherSpecial) "Dear Teacher" else "Dear Friend"
                                        },
                                        message = message,
                                        sender = senderName.ifBlank { "Class 7 – Rose" },
                                        isTeacherSpecial = isTeacherSpecial
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f)
                        )
                        Playful3DButton(
                            text = "Send Wish",
                            icon = Icons.Rounded.Celebration,
                            containerColor = Color(0xFFC87E00),
                            shadowColor = Color(0xFF7D4E00),
                            onClick = {
                                RoseVerseSfx.rockstarFanfare(haptic, motion.soundEnabled)
                                val text = "$wishHeadline ${recipientName.ifBlank { "Friend" }}!\n\n$message\n\n— With wishes from ${senderName.ifBlank { "Class 7 – Rose" }} (RoseVerse)"
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share Birthday Wish"))
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun BirthdayAnimatedCardStage(
    theme: BirthdayTheme,
    headline: String,
    recipient: String,
    message: String,
    sender: String,
    isTeacherSpecial: Boolean,
    reducedMotion: Boolean
) {
    val t = if (reducedMotion) 0.25f else {
        val transition = rememberInfiniteTransition(label = "bday_video_stage")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
            label = "bday_t"
        )
        p
    }
    val balloons = remember {
        val rng = Random(77)
        val palette = listOf(Color(0xFFFF6B9E), Color(0xFFFFD166), Color(0xFF4CC9F0), Color(0xFFA78BFA), Color(0xFF52E5A8))
        List(9) { i -> Triple(0.08f + i * 0.105f, rng.nextFloat(), palette[i % palette.size]) }
    }
    val confetti = remember {
        val rng = Random(99)
        List(if (isTeacherSpecial) 36 else 28) { Triple(rng.nextFloat(), rng.nextFloat(), 3f + rng.nextFloat() * 4.5f) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(theme.bgTop, theme.bgBottom)))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val wave = sin(t * 2f * PI).toFloat()

            // Floating glowing bokeh orbs
            drawCircle(
                Brush.radialGradient(listOf(theme.accent.copy(alpha = 0.28f), Color.Transparent), Offset(w * 0.2f, h * 0.22f), w * 0.5f),
                radius = w * 0.5f,
                center = Offset(w * 0.2f, h * 0.22f)
            )
            drawCircle(
                Brush.radialGradient(listOf(theme.accentSecondary.copy(alpha = 0.25f), Color.Transparent), Offset(w * 0.85f, h * 0.72f), w * 0.5f),
                radius = w * 0.5f,
                center = Offset(w * 0.85f, h * 0.72f)
            )

            if (isTeacherSpecial) {
                // Shimmering royal sunburst rays behind the crown
                val rayCenter = Offset(w * 0.5f, h * 0.16f)
                val rayCount = 12
                for (i in 0 until rayCount) {
                    val angle = (i * (2f * PI / rayCount) + t * 2f * PI * 0.15f).toFloat()
                    val endX = rayCenter.x + cos(angle) * w * 0.9f
                    val endY = rayCenter.y + sin(angle) * h * 0.9f
                    drawLine(
                        color = Color(0xFFFFD166).copy(alpha = 0.10f),
                        start = rayCenter,
                        end = Offset(endX, endY),
                        strokeWidth = 22f
                    )
                }

                // Double royal gold inner frame
                drawRoundRect(
                    color = Color(0xFFFFD166).copy(alpha = 0.45f),
                    topLeft = Offset(18f, 18f),
                    size = Size(w - 36f, h - 36f),
                    cornerRadius = CornerRadius(42f, 42f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                )

                // Falling glowing rose petals
                for (i in 0 until 14) {
                    val pxBase = ((i * 0.079f + 0.05f) % 0.92f) + 0.04f
                    val py = (((i * 0.19f) + t * 1.1f) % 1f) * h
                    val px = w * pxBase + sin(t * 4f * PI + i).toFloat() * 18f
                    val petalColor = when (i % 3) {
                        0 -> Color(0xFFFF6B9E).copy(alpha = 0.78f)
                        1 -> Color(0xFFFF9BD2).copy(alpha = 0.72f)
                        else -> Color(0xFFFFD166).copy(alpha = 0.65f)
                    }
                    drawOval(petalColor, topLeft = Offset(px - 10f, py - 6f), size = Size(20f, 12f))
                }
            } else {
                // Rising animated balloons with strings
                balloons.forEachIndexed { idx, (xFrac, phase, color) ->
                    val yFrac = ((1.22f - ((t + phase) % 1f) * 1.44f))
                    val bx = w * xFrac + sin(t * 4f * PI + idx).toFloat() * 12f
                    val by = h * yFrac
                    drawLine(Color.White.copy(alpha = 0.45f), Offset(bx, by + 22f), Offset(bx - wave * 6f, by + 62f), strokeWidth = 2f)
                    drawOval(color.copy(alpha = 0.82f), topLeft = Offset(bx - 18f, by - 22f), size = Size(36f, 44f))
                    drawCircle(Color.White.copy(alpha = 0.55f), radius = 5f, center = Offset(bx - 6f, by - 10f))
                }
            }

            // Sparkling golden confetti fountain
            confetti.forEachIndexed { idx, (cx, cy, r) ->
                val py = ((cy + t * 1.5f) % 1f) * h
                val px = (cx + sin(t * 4f * PI + idx).toFloat() * 0.03f) * w
                val alpha = (0.5f + 0.5f * cos(t * 8f * PI + idx).toFloat()).coerceIn(0f, 1f)
                val col = when (idx % 3) {
                    0 -> Color(0xFFFFE58F)
                    1 -> if (isTeacherSpecial) Color(0xFFFFC14D) else Color(0xFFFF9BD2)
                    else -> if (isTeacherSpecial) Color(0xFFFF82B2) else Color(0xFF9BE7FF)
                }
                drawCircle(col.copy(alpha = alpha * 0.88f), radius = r, center = Offset(px, py))
            }

            // Cute animated glowing birthday cake at bottom center
            val cakeCx = w * 0.5f
            val cakeBaseY = h * 0.90f
            drawRoundRect(
                if (isTeacherSpecial) Color(0xFFFFD166) else Color(0xFFFFB2D2),
                Offset(cakeCx - 58f, cakeBaseY - 26f),
                Size(116f, 26f),
                CornerRadius(10f, 10f)
            )
            drawRoundRect(
                if (isTeacherSpecial) Color(0xFFFF82B2) else Color(0xFFFFE58F),
                Offset(cakeCx - 42f, cakeBaseY - 46f),
                Size(84f, 22f),
                CornerRadius(9f, 9f)
            )
            for (d in -2..2) {
                drawCircle(Color.White, radius = 7f, center = Offset(cakeCx + d * 17f, cakeBaseY - 46f))
            }
            for (c in -1..1) {
                val cx = cakeCx + c * 22f
                drawRect(if (isTeacherSpecial) Color(0xFFFFE99C) else Color(0xFF8CE0FF), Offset(cx - 3.5f, cakeBaseY - 68f), Size(7f, 22f))
                val flicker = 1f + 0.22f * sin(t * 24f * PI + c * 2f).toFloat()
                val flamePath = Path().apply {
                    moveTo(cx, cakeBaseY - 68f - 18f * flicker)
                    quadraticTo(cx + 7f, cakeBaseY - 72f, cx, cakeBaseY - 67f)
                    quadraticTo(cx - 7f, cakeBaseY - 72f, cx, cakeBaseY - 68f - 18f * flicker)
                }
                drawPath(flamePath, color = Color(0xFFFFD166))
                drawCircle(Color(0xFFFFA500).copy(alpha = 0.35f), radius = 14f * flicker, center = Offset(cx, cakeBaseY - 76f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            if (isTeacherSpecial) {
                Text("👑", fontSize = 32.sp)
                Spacer(Modifier.height(2.dp))
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = theme.accent.copy(alpha = if (isTeacherSpecial) 0.24f else 0.28f),
                border = BorderStroke(1.5.dp, if (isTeacherSpecial) Color(0xFFFFD166) else Color.White.copy(alpha = 0.55f))
            ) {
                Text(
                    text = if (isTeacherSpecial) "TEACHER SPECIAL TRIBUTE" else "ROSEVERSE CELEBRATION CARD",
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp, fontWeight = FontWeight.Bold),
                    color = if (isTeacherSpecial) Color(0xFFFFE99C) else Color.White,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = headline,
                fontFamily = BubblegumFontFamily,
                fontSize = if (isTeacherSpecial) 30.sp else 36.sp,
                lineHeight = if (isTeacherSpecial) 34.sp else 40.sp,
                color = theme.accentSecondary,
                textAlign = TextAlign.Center
            )
            Text(
                text = recipient,
                fontFamily = FredokaFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 26.sp,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.Black.copy(alpha = if (isTeacherSpecial) 0.36f else 0.28f),
                border = BorderStroke(1.dp, (if (isTeacherSpecial) Color(0xFFFFD166) else Color.White).copy(alpha = 0.38f))
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFFF7EC),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (isTeacherSpecial) "With gratitude & respect from $sender" else "With love from $sender",
                style = MaterialTheme.typography.labelLarge,
                color = theme.border,
                textAlign = TextAlign.Center
            )
        }
    }
}

private suspend fun shareBirthdayCardImage(
    context: Context,
    theme: BirthdayTheme,
    headline: String,
    recipient: String,
    message: String,
    sender: String,
    isTeacherSpecial: Boolean
) {
    val file = withContext(Dispatchers.IO) {
        val w = 1080
        val h = 1350
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = android.graphics.LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                theme.bgTop.toArgb(), theme.bgBottom.toArgb(),
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Decorative border (double royal gold frame for Teacher Special)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = if (isTeacherSpecial) 16f else 14f
            color = theme.border.toArgb()
        }
        canvas.drawRoundRect(RectF(40f, 40f, w - 40f, h - 40f), 64f, 64f, borderPaint)
        if (isTeacherSpecial) {
            val innerBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 6f
                color = Color(0xFFFFE99C).toArgb()
            }
            canvas.drawRoundRect(RectF(68f, 68f, w - 68f, h - 68f), 48f, 48f, innerBorder)
            val crownPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = 90f
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("👑", w / 2f, 195f, crownPaint)
            val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color(0xFFFFE99C).toArgb()
                textSize = 36f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText("TEACHER SPECIAL TRIBUTE", w / 2f, 255f, badgePaint)
        }

        // Sparkling stars
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val rng = Random(2026)
        repeat(if (isTeacherSpecial) 55 else 45) { i ->
            starPaint.color = when (i % 3) {
                0 -> Color(0xFFFFE58F).toArgb()
                1 -> Color(0xFFFF9BD2).toArgb()
                else -> if (isTeacherSpecial) Color(0xFFFFD166).toArgb() else Color(0xFF9BE7FF).toArgb()
            }
            canvas.drawCircle(
                70f + rng.nextFloat() * (w - 140f),
                70f + rng.nextFloat() * (h - 140f),
                6f + rng.nextFloat() * 14f,
                starPaint
            )
        }

        // Headline
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentSecondary.toArgb()
            textSize = if (isTeacherSpecial) 72f else 96f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(headline, w / 2f, if (isTeacherSpecial) 355f else 290f, titlePaint)

        // Recipient
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 84f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(recipient, w / 2f, if (isTeacherSpecial) 465f else 420f, namePaint)

        // Wrapped message lines
        val msgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color(0xFFFFF5FC).toArgb()
            textSize = 44f
            textAlign = Paint.Align.CENTER
        }
        val words = message.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (msgPaint.measureText(candidate) > w - 200f) {
                lines.add(current)
                current = word
            } else {
                current = candidate
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        var y = 620f
        lines.take(8).forEach { line ->
            canvas.drawText(line, w / 2f, y, msgPaint)
            y += 66f
        }

        // Sender & RoseVerse footer
        val fromPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.border.toArgb()
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val fromText = if (isTeacherSpecial) "With gratitude & respect from $sender" else "With love from $sender"
        canvas.drawText(fromText, w / 2f, 1130f, fromPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (isTeacherSpecial) Color(0xFFFFE99C).toArgb() else Color(0xFFD8CCFF).toArgb()
            textSize = 36f
            textAlign = Paint.Align.CENTER
        }
        val footerText = if (isTeacherSpecial) {
            "Honoring Our Wonderful Teacher • Class 7 – Rose"
        } else {
            "Made with magic in RoseVerse • Class 7 – Rose"
        }
        canvas.drawText(footerText, w / 2f, 1230f, footerPaint)

        val dir = File(context.cacheDir, "shared_cards").apply { mkdirs() }
        val out = File(dir, "roseverse_birthday_${System.currentTimeMillis()}.png")
        out.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 95, it) }
        bitmap.recycle()
        out
    }

    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val shareText = "$headline $recipient!\n\n$message\n— From $sender (RoseVerse)"
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, shareText)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(intent, "Share Birthday Video Card"))
}
