package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Announcement
import com.example.data.AppreciationNote
import com.example.data.ClassEvent
import com.example.data.EVENT_CATEGORIES
import com.example.data.FunItem
import com.example.data.HashUtils
import com.example.data.LoadState
import com.example.data.TimeCapsuleConfig
import com.example.data.TimeCapsuleEntry
import com.example.ui.components.AnimatedPillTab
import com.example.ui.components.HashtagChipsRow
import com.example.ui.components.MentionHashtagText
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseTopBar
import com.example.ui.components.SafeAvatarImage
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SpringEntrance
import kotlinx.coroutines.launch
import java.util.Date

@Composable
fun AnnouncementsScreen(
    isTeacher: Boolean,
    announcementsState: LoadState<List<Announcement>>,
    onBack: () -> Unit,
    onCreate: () -> Unit,
    onReact: (String) -> Unit,
    onDelete: (String) -> Unit,
    onHashtagClick: (String) -> Unit
) {
    BackHandler { onBack() }
    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isTeacher) {
                FloatingActionButton(onClick = onCreate, containerColor = MaterialTheme.colorScheme.primary, contentColor = Color.White) {
                    Icon(Icons.Rounded.Add, "New Notice")
                }
            }
        }
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {
            RoseTopBar("Class Updates", subtitle = "Official announcements from teachers", onBack = onBack)
            val list = (announcementsState as? LoadState.Success)?.data.orEmpty()
            if (list.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RoseEmptyState(
                        title = "No new announcements right now.",
                        subtitle = "Important notices, homework, and timetable updates will appear here.",
                        illustrationRes = R.drawable.img_teacher_owl
                    )
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(list, key = { it.id }) { ann ->
                        SpringEntrance(delayMillis = 35) {
                        RoseCard(
                            modifier = Modifier.fillMaxWidth(),
                            borderColor = if (ann.pinned) MaterialTheme.colorScheme.primary else RoseVerseTokens.extra.lavender.copy(alpha = 0.45f),
                            borderWidth = if (ann.pinned) 2.dp else 1.5.dp
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SafeAvatarImage(ann.authorName, ann.authorPhoto, size = 34.dp, borderColor = RoseVerseTokens.extra.gold)
                                    Spacer(Modifier.width(8.dp))
                                    Column(Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (ann.pinned) {
                                                Icon(Icons.Rounded.PushPin, "Pinned", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                                Spacer(Modifier.width(4.dp))
                                            }
                                            Text(ann.title, style = MaterialTheme.typography.titleMedium)
                                        }
                                        Text("${ann.authorName} • ${ann.category} • ${HashUtils.formatDate(ann.createdAt?.toDate())}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (isTeacher) {
                                        IconButton(onClick = { onDelete(ann.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = MaterialTheme.colorScheme.error)
                                        }
                                    }
                                }
                                MentionHashtagText(ann.body, onHashtagClick = onHashtagClick)
                                HashtagChipsRow(ann.hashtags, onTagClick = onHashtagClick)
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.clickable { onReact(ann.id) }
                                ) {
                                    Row(Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Rounded.Favorite, "React", tint = Color(0xFFFFB2D2), modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text(ann.reactionCount.toString(), style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EventsScreen(
    isTeacher: Boolean,
    eventsState: LoadState<List<ClassEvent>>,
    onBack: () -> Unit,
    onCreateEvent: (title: String, description: String, category: String, epochMs: Long) -> Unit,
    onDeleteEvent: (String) -> Unit
) {
    BackHandler { onBack() }
    var showAdd by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isTeacher) {
                FloatingActionButton(onClick = { showAdd = true }, containerColor = RoseVerseTokens.extra.mint, contentColor = Color.White) {
                    Icon(Icons.Rounded.Add, "Add Event")
                }
            }
        }
    ) { inner ->
        Column(Modifier.fillMaxSize().padding(inner)) {
            RoseTopBar("Events & Calendar", subtitle = "Countdowns for Class 7 – Rose", onBack = onBack)
            val list = (eventsState as? LoadState.Success)?.data.orEmpty()
            if (list.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                    contentAlignment = Alignment.Center
                ) {
                    RoseEmptyState(
                        title = "No events scheduled yet",
                        subtitle = "Trips, Annual Day, Sports Day, deadlines, and celebrations will count down here.",
                        illustrationRes = R.drawable.img_star_empty,
                        actionLabel = if (isTeacher) "Add Event" else null,
                        onAction = if (isTeacher) ({ showAdd = true }) else null
                    )
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(list, key = { it.id }) { ev ->
                        val daysLeft = ((ev.eventDateEpochMs - System.currentTimeMillis()) / 86_400_000L)
                        SpringEntrance(delayMillis = 35) {
                        RoseCard(modifier = Modifier.fillMaxWidth()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(shape = RoundedCornerShape(16.dp), color = RoseVerseTokens.extra.peachContainer) {
                                    Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = if (daysLeft >= 0) "$daysLeft" else "Done",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = RoseVerseTokens.extra.peach
                                        )
                                        if (daysLeft >= 0) Text("days", style = MaterialTheme.typography.labelSmall, color = RoseVerseTokens.extra.peach)
                                    }
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(ev.title, style = MaterialTheme.typography.titleMedium)
                                    Text("${ev.category} • ${HashUtils.formatDate(Date(ev.eventDateEpochMs))}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (ev.description.isNotBlank()) Text(ev.description, style = MaterialTheme.typography.bodySmall)
                                }
                                if (isTeacher) {
                                    IconButton(onClick = { onDeleteEvent(ev.id) }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete event", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        var title by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf(EVENT_CATEGORIES.first()) }
        var daysFromNow by remember { mutableStateOf("7") }

        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Class Event") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Event Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(desc, { desc = it }, label = { Text("Details (Optional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(daysFromNow, { daysFromNow = it.filter(Char::isDigit) }, label = { Text("Days from today") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(EVENT_CATEGORIES) { c ->
                            AnimatedPillTab(
                                label = c,
                                selected = cat == c,
                                accentColor = RoseVerseTokens.extra.mint,
                                onClick = { cat = c }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val days = daysFromNow.toLongOrNull() ?: 7L
                        onCreateEvent(title, desc, cat, System.currentTimeMillis() + days * 86_400_000L)
                        showAdd = false
                    },
                    enabled = title.trim().length >= 2
                ) { Text("Add") }
            },
            dismissButton = { TextButton({ showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun FunZoneScreen(
    isTeacher: Boolean,
    currentUserId: String,
    funState: LoadState<List<FunItem>>,
    appreciationsState: LoadState<List<AppreciationNote>>,
    onBack: () -> Unit,
    onAddFunItem: (kind: String, prompt: String, options: List<String>, hint: String) -> Unit,
    onRespond: (itemId: String, option: String) -> Unit,
    onLikeFunItem: (String) -> Unit,
    onDeleteFunItem: (String) -> Unit,
    onSubmitAppreciation: (recipient: String, message: String) -> Unit,
    onApproveAppreciation: (String) -> Unit,
    onLikeAppreciation: (String) -> Unit,
    onDeleteAppreciation: (String) -> Unit,
    onOpenRia: () -> Unit
) {
    BackHandler { onBack() }
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val scope = rememberCoroutineScope()
    var showAddFun by remember { mutableStateOf(false) }
    var showAppreciation by remember { mutableStateOf(false) }
    var pendingDeleteFun by remember { mutableStateOf<FunItem?>(null) }
    var pendingDeleteNote by remember { mutableStateOf<AppreciationNote?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isTeacher) {
                FloatingActionButton(
                    onClick = { showAddFun = true },
                    containerColor = Color(0xFF1F8F68),
                    contentColor = Color.White
                ) {
                    Icon(Icons.Rounded.Add, "Add Fun Activity")
                }
            }
        }
    ) { inner ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(inner),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { RoseTopBar("Class Fun Zone", subtitle = "Riddles, polls, trivia & kindness wall", onBack = onBack) }
            item {
                RoseCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = extra.lavenderContainer,
                    borderColor = extra.lavender.copy(alpha = 0.7f),
                    onClick = onOpenRia
                ) {
                    Text(
                        "Want a fresh daily riddle right now? Tap to ask RIA!",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color(0xFFF2ECFF)
                    )
                }
            }

            val items = (funState as? LoadState.Success)?.data.orEmpty()
            if (items.isEmpty()) {
                item {
                    RoseEmptyState(
                        title = "Fun Zone is warming up!",
                        subtitle = if (isTeacher) "Post a friendly riddle, quiz, or poll for Class 7 – Rose." else "Check back soon for teacher-hosted polls and riddles.",
                        illustrationRes = R.drawable.img_rose_mascot
                    )
                }
            } else {
                items(items, key = { it.id }) { item ->
                    var showHint by remember { mutableStateOf(false) }
                    val heartScale = remember { Animatable(1f) }
                    val isLiked = currentUserId in item.likedByUids
                    val canDelete = isTeacher || item.authorUid == currentUserId
                    RoseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extra.mintContainer,
                                    border = BorderStroke(1.25.dp, extra.mint.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        item.kind.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFD0FFE8),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                                if (canDelete) {
                                    IconButton(onClick = { pendingDeleteFun = item }) {
                                        Icon(Icons.Rounded.DeleteOutline, "Delete activity", tint = Color(0xFFFF8BA4))
                                    }
                                }
                            }
                            Text(item.prompt, style = MaterialTheme.typography.titleMedium, color = Color.White)
                            item.options.forEach { opt ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.5.dp, extra.cardBorder),
                                    modifier = Modifier.fillMaxWidth().clickable {
                                        RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                        onRespond(item.id, opt)
                                    }
                                ) {
                                    Text(opt, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodyMedium, color = Color.White)
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (item.answerHint.isNotBlank()) {
                                    Text(
                                        if (showHint) "Hint: ${item.answerHint}" else "Tap to reveal hint",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE7DAFF),
                                        modifier = Modifier.clickable {
                                            RoseVerseSfx.tap(haptic, motion.soundEnabled)
                                            showHint = !showHint
                                        }
                                    )
                                } else {
                                    Spacer(Modifier.width(1.dp))
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isLiked) Color(0xFF6B1E47) else MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.5.dp, if (isLiked) Color(0xFFFF82B2) else extra.cardBorder),
                                    modifier = Modifier
                                        .graphicsLayer { scaleX = heartScale.value; scaleY = heartScale.value }
                                        .clickable {
                                            RoseVerseSfx.heart(haptic, motion.soundEnabled)
                                            scope.launch {
                                                heartScale.snapTo(1.32f)
                                                heartScale.animateTo(1f, spring(dampingRatio = 0.42f))
                                            }
                                            onLikeFunItem(item.id)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = if (isLiked) "Unlike" else "Like",
                                            tint = if (isLiked) Color(0xFFFF82B2) else Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("${item.reactionCount}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Appreciation Wall", style = MaterialTheme.typography.titleLarge, color = Color.White)
                    TextButton(onClick = { showAppreciation = true }) {
                        Text("Send Note", color = Color(0xFFFFD8B8))
                    }
                }
            }
            val notes = (appreciationsState as? LoadState.Success)?.data.orEmpty()
            items(notes, key = { it.id }) { note ->
                val heartScale = remember { Animatable(1f) }
                val isLiked = currentUserId in note.likedByUids
                val canDelete = isTeacher || note.authorUid == currentUserId
                RoseCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = extra.peachContainer,
                    borderColor = extra.peach.copy(alpha = 0.55f)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("To ${note.recipientName}", style = MaterialTheme.typography.titleSmall, color = Color(0xFFFFE5D0))
                            if (canDelete) {
                                IconButton(onClick = { pendingDeleteNote = note }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete note", tint = Color(0xFFFF8BA4))
                                }
                            }
                        }
                        Text(note.message, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("From ${note.authorName}", style = MaterialTheme.typography.labelSmall, color = Color(0xFFF7DCC8))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (isTeacher && !note.approved) {
                                    Text(
                                        "Approve",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = extra.mint,
                                        modifier = Modifier.clickable { onApproveAppreciation(note.id) }
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (isLiked) Color(0xFF6B1E47) else Color(0xFF332028),
                                    border = BorderStroke(1.5.dp, if (isLiked) Color(0xFFFF82B2) else extra.peach.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .graphicsLayer { scaleX = heartScale.value; scaleY = heartScale.value }
                                        .clickable {
                                            RoseVerseSfx.heart(haptic, motion.soundEnabled)
                                            scope.launch {
                                                heartScale.snapTo(1.32f)
                                                heartScale.animateTo(1f, spring(dampingRatio = 0.42f))
                                            }
                                            onLikeAppreciation(note.id)
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                            contentDescription = if (isLiked) "Unlike note" else "Like note",
                                            tint = if (isLiked) Color(0xFFFF82B2) else Color.White,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text("${note.reactionCount}", style = MaterialTheme.typography.labelMedium, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDeleteFun?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingDeleteFun = null },
            title = { Text("Delete Activity?", color = Color.White) },
            text = { Text("Remove \"${item.prompt.take(48)}\" from Fun Zone?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { onDeleteFunItem(item.id); pendingDeleteFun = null }) {
                    Text("Delete", color = Color(0xFFFF8BA4))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteFun = null }) { Text("Cancel", color = Color.White) }
            }
        )
    }

    pendingDeleteNote?.let { note ->
        AlertDialog(
            onDismissRequest = { pendingDeleteNote = null },
            title = { Text("Delete Note?", color = Color.White) },
            text = { Text("Remove this appreciation note for ${note.recipientName}?", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { onDeleteAppreciation(note.id); pendingDeleteNote = null }) {
                    Text("Delete", color = Color(0xFFFF8BA4))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteNote = null }) { Text("Cancel", color = Color.White) }
            }
        )
    }

    if (showAddFun) {
        var kind by remember { mutableStateOf("poll") }
        var prompt by remember { mutableStateOf("") }
        var opts by remember { mutableStateOf("") }
        var hint by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddFun = false },
            title = { Text("Add Fun Activity") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(listOf("poll", "riddle", "trivia", "challenge")) { k ->
                            AnimatedPillTab(
                                label = k,
                                selected = kind == k,
                                accentColor = extra.mint,
                                onClick = { kind = k }
                            )
                        }
                    }
                    OutlinedTextField(prompt, { prompt = it }, label = { Text("Question / Riddle") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(opts, { opts = it }, label = { Text("Options (comma separated)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(hint, { hint = it }, label = { Text("Answer / Hint (Optional)") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddFunItem(kind, prompt, opts.split(",").map { it.trim() }.filter { it.isNotEmpty() }, hint)
                        showAddFun = false
                    },
                    enabled = prompt.trim().length >= 2
                ) { Text("Post") }
            },
            dismissButton = { TextButton({ showAddFun = false }) { Text("Cancel") } }
        )
    }

    if (showAppreciation) {
        var recipient by remember { mutableStateOf("") }
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAppreciation = false },
            title = { Text("Send Appreciation") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(recipient, { recipient = it }, label = { Text("Classmate or Teacher Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(msg, { msg = it }, label = { Text("Kind message") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSubmitAppreciation(recipient, msg)
                        showAppreciation = false
                    },
                    enabled = recipient.isNotBlank() && msg.trim().length >= 2
                ) { Text("Send") }
            },
            dismissButton = { TextButton({ showAppreciation = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun TimeCapsuleScreen(
    isTeacher: Boolean,
    config: TimeCapsuleConfig?,
    entries: List<TimeCapsuleEntry>,
    onBack: () -> Unit,
    onSaveConfig: (title: String, openingEpochMs: Long) -> Unit,
    onAddEntry: (wishTitle: String, message: String) -> Unit
) {
    BackHandler { onBack() }
    val extra = RoseVerseTokens.extra
    val isUnlocked = config != null && System.currentTimeMillis() >= config.openingEpochMs
    val daysLeft = config?.let { ((it.openingEpochMs - System.currentTimeMillis()) / 86_400_000L).coerceAtLeast(0L) }

    var showWrite by remember { mutableStateOf(false) }
    var showConfig by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        RoseTopBar("Time Capsule", subtitle = "Letters to Our Future Selves", onBack = onBack)

        LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                RoseCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (isUnlocked) extra.goldContainer else extra.lavenderContainer,
                    borderColor = if (isUnlocked) extra.gold else extra.lavender
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            if (isUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.HourglassTop,
                            null,
                            tint = if (isUnlocked) extra.goldDeep else extra.lavender,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(config?.title ?: "Letters to Our Future Selves", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            when {
                                config == null -> "Teacher hasn't set an opening date yet — you can still seal your letter!"
                                isUnlocked -> "The Time Capsule is OPEN! Read every memory below."
                                else -> "Opens in $daysLeft ${if (daysLeft == 1L) "day" else "days"} (${HashUtils.formatDate(Date(config.openingEpochMs))})"
                            },
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Playful3DButton("Write a Letter", onClick = { showWrite = true }, modifier = Modifier.weight(1f))
                            if (isTeacher) {
                                Playful3DButton(
                                    "Set Date",
                                    onClick = { showConfig = true },
                                    containerColor = extra.lavender,
                                    shadowColor = extra.lavenderDeep,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            if (entries.isEmpty()) {
                item {
                    RoseEmptyState(
                        title = "The capsule is waiting for your wishes",
                        subtitle = "Write a memory or wish for your future self in Class 7 – Rose.",
                        illustrationRes = R.drawable.img_star_empty
                    )
                }
            } else {
                items(entries, key = { it.id }) { entry ->
                    RoseCard(modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                entry.wishTitle.ifBlank { "Letter from ${entry.authorName}" },
                                style = MaterialTheme.typography.titleSmall
                            )
                            Text(
                                text = if (isUnlocked || isTeacher) entry.message
                                else "Sealed until ${HashUtils.formatDate(Date(config?.openingEpochMs ?: 0L))}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isUnlocked || isTeacher) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text("By ${entry.authorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showWrite) {
        var wishTitle by remember { mutableStateOf("") }
        var msg by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showWrite = false },
            title = { Text("Seal a Letter") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(wishTitle, { wishTitle = it }, label = { Text("Title (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(msg, { msg = it }, label = { Text("Dear Future Self...") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton({ onAddEntry(wishTitle, msg); showWrite = false }, enabled = msg.trim().length >= 2) { Text("Seal Letter") }
            },
            dismissButton = { TextButton({ showWrite = false }) { Text("Cancel") } }
        )
    }

    if (showConfig) {
        var title by remember { mutableStateOf(config?.title ?: "Letters to Our Future Selves") }
        var daysAhead by remember { mutableStateOf("90") }
        AlertDialog(
            onDismissRequest = { showConfig = false },
            title = { Text("Configure Time Capsule") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("Capsule Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(daysAhead, { daysAhead = it.filter(Char::isDigit) }, label = { Text("Open in how many days? (0 = now)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton({
                    val d = daysAhead.toLongOrNull() ?: 90L
                    onSaveConfig(title, System.currentTimeMillis() + d * 86_400_000L)
                    showConfig = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton({ showConfig = false }) { Text("Cancel") } }
        )
    }
}
