package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.provider.OpenableColumns
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.CHAT_GROUP_THEMES
import com.example.data.ChatGroup
import com.example.data.ChatMessage
import com.example.data.ClassRosterEntry
import com.example.ui.components.Playful3DButton
import com.example.ui.theme.BubblegumFontFamily
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

const val MAX_CHAT_MEDIA_BYTES = 18 * 1024 * 1024

val CHAT_GROUP_EMOJIS = listOf("🌹", "📚", "🚀", "🎨", "⚽", "🎵", "⭐", "🧪", "💖", "🏆", "🦋", "🎮")

data class ChatThemePalette(
    val accent: Color,
    val bubbleOut: Color,
    val bubbleOutBorder: Color,
    val surfaceTint: Color
)

fun paletteForTheme(key: String): ChatThemePalette = when (key) {
    "rose" -> ChatThemePalette(Color(0xFFFF88BE), Color(0xFF7D2A58), Color(0xFFFFB2D6), Color(0xFF42213A))
    "gold" -> ChatThemePalette(Color(0xFFFFD87A), Color(0xFF6B4E1A), Color(0xFFFFEAA8), Color(0xFF3E2E17))
    "ocean" -> ChatThemePalette(Color(0xFFB5C7FF), Color(0xFF324173), Color(0xFFD5E0FF), Color(0xFF282E52))
    "mint" -> ChatThemePalette(Color(0xFF8FD9B6), Color(0xFF235644), Color(0xFFBCEBD4), Color(0xFF203B34))
    else -> ChatThemePalette(Color(0xFFCBB2FF), Color(0xFF4D357D), Color(0xFFE3D4FF), Color(0xFF35244E))
}

data class PickedChatMedia(
    val kind: String,
    val name: String,
    val mime: String,
    val bytes: ByteArray,
    val sizeLabel: String
)

suspend fun readChatMediaFromUri(context: Context, uri: Uri, defaultKind: String): Result<PickedChatMedia> =
    withContext(Dispatchers.IO) {
        runCatching {
            val cr = context.contentResolver
            var name = "file"
            var reportedSize = -1L
            cr.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst()) {
                    val ni = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val si = c.getColumnIndex(OpenableColumns.SIZE)
                    if (ni >= 0) name = c.getString(ni) ?: name
                    if (si >= 0 && !c.isNull(si)) reportedSize = c.getLong(si)
                }
            }
            if (reportedSize > MAX_CHAT_MEDIA_BYTES) {
                throw IllegalArgumentException("Something went wrong")
            }
            val bytes = cr.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("Something went wrong")
            if (bytes.size > MAX_CHAT_MEDIA_BYTES) {
                throw IllegalArgumentException("Something went wrong")
            }
            val mime = cr.getType(uri).orEmpty().ifBlank {
                when (defaultKind) {
                    "image" -> "image/jpeg"
                    "video" -> "video/mp4"
                    "audio" -> "audio/mpeg"
                    else -> "application/octet-stream"
                }
            }
            val kind = when {
                mime.startsWith("image/") -> "image"
                mime.startsWith("video/") -> "video"
                mime.startsWith("audio/") -> "audio"
                else -> "note"
            }
            val sizeLabel = if (bytes.size >= 1024 * 1024) {
                String.format("%.1f MB", bytes.size / (1024f * 1024f))
            } else {
                "${(bytes.size / 1024).coerceAtLeast(1)} KB"
            }
            PickedChatMedia(kind = kind, name = name, mime = mime, bytes = bytes, sizeLabel = sizeLabel)
        }
    }

fun openChatAttachmentExternally(context: Context, msg: ChatMessage) {
    val file = File(msg.attachmentPath)
    if (!file.exists()) return
    runCatching {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, msg.attachmentMime.ifBlank { "*/*" })
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Open ${msg.attachmentName.ifBlank { "file" }}"))
    }
}

object ChatAudioPlayer {
    private var player: MediaPlayer? = null
    var activeMessageId: String? = null

    fun play(msg: ChatMessage, onComplete: () -> Unit) {
        stop()
        val file = File(msg.attachmentPath)
        if (!file.exists()) return
        runCatching {
            player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(file.absolutePath)
                setOnCompletionListener {
                    stop()
                    onComplete()
                }
                prepare()
                start()
            }
            activeMessageId = msg.id
        }
    }

    fun stop() {
        runCatching {
            player?.stop()
            player?.release()
        }
        player = null
        activeMessageId = null
    }
}

@Composable
fun GroupAvatarBadge(
    group: ChatGroup,
    sizeDp: Int = 50
) {
    val palette = paletteForTheme(group.themeKey)
    val bitmap = remember(group.iconData) {
        if (group.iconData.isBlank()) null
        else runCatching {
            val clean = group.iconData.substringAfter("base64,")
            val bytes = Base64.decode(clean, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        }.getOrNull()
    }
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(palette.surfaceTint)
            .border(2.dp, palette.accent, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = group.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(group.emoji.ifBlank { "🌹" }, fontSize = (sizeDp * 0.46f).sp)
        }
    }
}

@Composable
fun LocalChatImagePreview(
    path: String,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(path) {
        if (path.isBlank()) null
        else runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier.background(Color(0xFF281D46)), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Image, contentDescription, tint = Color(0xFFBBA8FF), modifier = Modifier.size(30.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatGroupEditorDialog(
    existing: ChatGroup?,
    roster: List<ClassRosterEntry>,
    currentUserId: String,
    canDelete: Boolean,
    onDismiss: () -> Unit,
    onDelete: () -> Unit,
    onSave: (name: String, desc: String, emoji: String, themeKey: String, iconData: String?, members: List<String>) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var name by remember(existing) { mutableStateOf(existing?.name.orEmpty()) }
    var desc by remember(existing) { mutableStateOf(existing?.description.orEmpty()) }
    var emoji by remember(existing) { mutableStateOf(existing?.emoji ?: "✨") }
    var themeKey by remember(existing) { mutableStateOf(existing?.themeKey ?: "cosmic") }
    var iconData by remember(existing) { mutableStateOf<String?>(existing?.iconData?.takeIf { it.isNotBlank() }) }
    val selectedMembers = remember(existing) {
        mutableStateListOf<String>().apply {
            addAll(existing?.memberUids.orEmpty().ifEmpty { roster.map { it.userId } })
            if (currentUserId !in this) add(currentUserId)
        }
    }
    var errText by remember { mutableStateOf<String?>(null) }

    val iconPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                readChatMediaFromUri(context, uri, "image").onSuccess { picked ->
                    if (picked.bytes.size <= 350_000) {
                        val b64 = Base64.encodeToString(picked.bytes, Base64.NO_WRAP)
                        iconData = "data:${picked.mime};base64,$b64"
                    } else {
                        errText = "Please pick a smaller group icon image."
                    }
                }.onFailure {
                    errText = "Something went wrong"
                }
            }
        }
    }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = paletteForTheme(themeKey).accent,
        unfocusedBorderColor = Color(0xFF6B5A94),
        focusedContainerColor = Color(0xFF1D1436),
        unfocusedContainerColor = Color(0xFF17102C),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = paletteForTheme(themeKey).accent,
        unfocusedLabelColor = Color(0xFFD8CCFF)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF23183F),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Groups, null, tint = paletteForTheme(themeKey).accent)
                Text(
                    if (existing == null) "Create Group" else "Customize Group",
                    fontFamily = BubblegumFontFamily,
                    fontSize = 24.sp,
                    color = Color.White
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 440.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errText = null },
                    label = { Text("Group Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth().testTag("chat_group_name_input")
                )
                OutlinedTextField(
                    value = desc,
                    onValueChange = { desc = it },
                    label = { Text("Group Description") },
                    maxLines = 2,
                    shape = RoundedCornerShape(18.dp),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Emoji Badge", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE6DCFF))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CHAT_GROUP_EMOJIS.forEach { e ->
                        val active = e == emoji
                        Surface(
                            shape = CircleShape,
                            color = if (active) paletteForTheme(themeKey).accent else Color(0xFF312257),
                            border = BorderStroke(1.5.dp, if (active) Color.White else Color(0xFF6B5A94)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable { emoji = e }
                        ) {
                            Text(e, fontSize = 20.sp, modifier = Modifier.padding(8.dp))
                        }
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF312257),
                        border = BorderStroke(1.dp, paletteForTheme(themeKey).accent),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { iconPicker.launch(arrayOf("image/*")) }
                    ) {
                        Row(
                            Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Image, null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Text(if (iconData != null) "Change Icon Photo" else "Add Icon Photo", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                    if (iconData != null) {
                        IconButton(onClick = { iconData = "" }) {
                            Icon(Icons.Rounded.Close, "Clear icon", tint = Color(0xFFFF8FA3))
                        }
                    }
                }

                Text("Color Theme", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE6DCFF))
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CHAT_GROUP_THEMES.forEach { (key, label) ->
                        val p = paletteForTheme(key)
                        val active = key == themeKey
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) p.accent else Color(0xFF312257),
                            border = BorderStroke(1.5.dp, if (active) Color.White else p.accent.copy(0.6f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { themeKey = key }
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (active) Color(0xFF190E2B) else Color.White,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (existing?.isDefaultClassGroup != true && roster.isNotEmpty()) {
                    Text("Members (${selectedMembers.size})", style = MaterialTheme.typography.labelMedium, color = Color(0xFFE6DCFF))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        roster.forEach { member ->
                            val isSelf = member.userId == currentUserId
                            val picked = member.userId in selectedMembers || isSelf
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (picked) paletteForTheme(themeKey).bubbleOut else Color(0xFF2B204B),
                                border = BorderStroke(1.dp, if (picked) paletteForTheme(themeKey).accent else Color(0xFF6B5A94)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(50))
                                    .clickable(enabled = !isSelf) {
                                        if (picked) selectedMembers.remove(member.userId)
                                        else selectedMembers.add(member.userId)
                                    }
                            ) {
                                Row(
                                    Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (picked) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                    Text(
                                        member.displayName + if (member.role == "teacher") " ★" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                if (errText != null) {
                    Text(errText!!, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF8FA3))
                }
                if (canDelete && existing != null && !existing.isDefaultClassGroup) {
                    TextButton(onClick = onDelete) {
                        Icon(Icons.Rounded.DeleteOutline, null, tint = Color(0xFFFF7A9A), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Delete Group", color = Color(0xFFFF7A9A))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.trim().length < 2) {
                        errText = "Please enter a group name (2+ letters)."
                        return@TextButton
                    }
                    onSave(name.trim(), desc.trim(), emoji, themeKey, iconData, selectedMembers.toList())
                }
            ) {
                Text(if (existing == null) "Create" else "Save", color = paletteForTheme(themeKey).accent, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFFD8CCFF)) }
        }
    )
}

@Composable
fun ChatPollCreatorDialog(
    onDismiss: () -> Unit,
    onCreate: (question: String, options: List<String>) -> Unit
) {
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }
    var err by remember { mutableStateOf<String?>(null) }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFF8BE9FD),
        unfocusedBorderColor = Color(0xFF6B5A94),
        focusedContainerColor = Color(0xFF1D1436),
        unfocusedContainerColor = Color(0xFF17102C),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color(0xFF8BE9FD),
        unfocusedLabelColor = Color(0xFFD8CCFF)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF23183F),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Poll, null, tint = Color(0xFF8BE9FD))
                Text("Create Chat Poll", fontFamily = BubblegumFontFamily, fontSize = 24.sp, color = Color.White)
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 380.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it; err = null },
                    label = { Text("Ask a question") },
                    colors = colors,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth().testTag("chat_poll_question_input")
                )
                options.forEachIndexed { idx, opt ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = opt,
                            onValueChange = { options[idx] = it; err = null },
                            label = { Text("Option ${idx + 1}") },
                            singleLine = true,
                            colors = colors,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.weight(1f)
                        )
                        if (options.size > 2) {
                            IconButton(onClick = { options.removeAt(idx) }) {
                                Icon(Icons.Rounded.Close, "Remove option", tint = Color(0xFFFF8FA3))
                            }
                        }
                    }
                }
                if (options.size < 6) {
                    TextButton(onClick = { options.add("") }) {
                        Icon(Icons.Rounded.Add, null, tint = Color(0xFF8EFFD2))
                        Spacer(Modifier.width(4.dp))
                        Text("Add Option", color = Color(0xFF8EFFD2))
                    }
                }
                if (err != null) Text(err!!, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF8FA3))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val cleaned = options.map { it.trim() }.filter { it.isNotBlank() }
                if (question.trim().length < 3 || cleaned.size < 2) {
                    err = "Enter a question and at least 2 options."
                    return@TextButton
                }
                onCreate(question.trim(), cleaned)
            }) { Text("Post Poll", color = Color(0xFF8BE9FD), fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFFD8CCFF)) } }
    )
}

@Composable
fun ChatNoteComposerDialog(
    onDismiss: () -> Unit,
    onPostNote: (title: String, body: String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var err by remember { mutableStateOf<String?>(null) }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Color(0xFFFFE58F),
        unfocusedBorderColor = Color(0xFF6B5A94),
        focusedContainerColor = Color(0xFF281F3D),
        unfocusedContainerColor = Color(0xFF201733),
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedLabelColor = Color(0xFFFFE58F),
        unfocusedLabelColor = Color(0xFFD8CCFF)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF23183F),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.StickyNote2, null, tint = Color(0xFFFFE58F))
                Text("Share Study Note", fontFamily = BubblegumFontFamily, fontSize = 24.sp, color = Color.White)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; err = null },
                    label = { Text("Note Heading (e.g. Maths Formula)") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = body,
                    onValueChange = { body = it; err = null },
                    label = { Text("Write your note...") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(18.dp),
                    colors = colors,
                    modifier = Modifier.fillMaxWidth()
                )
                if (err != null) Text(err!!, style = MaterialTheme.typography.bodySmall, color = Color(0xFFFF8FA3))
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (body.trim().isEmpty() && title.trim().isEmpty()) {
                    err = "Write a heading or note message."
                    return@TextButton
                }
                val combined = if (title.isNotBlank()) "${title.trim()}\n${body.trim()}".trim() else body.trim()
                onPostNote(title.trim().ifBlank { "Class Note" }, combined)
            }) { Text("Send Note", color = Color(0xFFFFE58F), fontWeight = FontWeight.Bold) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Color(0xFFD8CCFF)) } }
    )
}
