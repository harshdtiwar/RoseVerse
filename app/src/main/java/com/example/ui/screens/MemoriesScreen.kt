package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DirectionsBus
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BookmarkItem
import com.example.data.HashUtils
import com.example.data.ImageUtils
import com.example.data.LoadState
import com.example.data.MEMORY_CATEGORIES
import com.example.data.Memory
import com.example.data.UserProfile
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.Scaffold
import androidx.compose.material3.minimumInteractiveComponentSize
import com.example.ui.components.AnimatedPillTab
import com.example.ui.components.HashtagChipsRow
import com.example.ui.components.MentionHashtagText
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseErrorState
import com.example.ui.components.RoseTopBar
import com.example.ui.components.SafeAvatarImage
import com.example.ui.components.SafeMediaImage
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SparkleBurstOverlay
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.shimmerSweep
import kotlinx.coroutines.launch

@Composable
fun MemoriesScreen(
    profile: UserProfile,
    memoriesState: LoadState<List<Memory>>,
    bookmarks: List<BookmarkItem>,
    onTeacherCreateMemory: () -> Unit,
    onStudentSubmitMemory: (caption: String, category: String, mediaData: String?) -> Unit,
    onReact: (String) -> Unit,
    onToggleBookmark: (String, String) -> Unit,
    onDeleteMemory: (String) -> Unit,
    onHashtagClick: (String) -> Unit
) {
    val isTeacher = profile.role == "teacher"
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    var selectedCategory by remember { mutableStateOf("All") }
    var showStudentSubmit by remember { mutableStateOf(false) }

    val savedIds = remember(bookmarks) {
        bookmarks.filter { it.targetType == "memory" }.map { it.targetId }.toSet()
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    RoseVerseSfx.pop(haptic, motion.soundEnabled)
                    if (isTeacher) onTeacherCreateMemory() else showStudentSubmit = true
                },
                shape = CircleShape,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = if (isTeacher) "Add Memory" else "Submit Memory", modifier = Modifier.size(28.dp))
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding())) {
            RoseTopBar(
                title = "Memories",
                subtitle = if (isTeacher) "Class 7 – Rose Scrapbook" else "Relive & submit our favourite moments"
            )

            // Edge-to-edge scrolling glossy 3D Pill Filter Tabs
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(MEMORY_CATEGORIES) { cat ->
                    val active = selectedCategory == cat
                    val (catIcon, catColor) = memoryCategoryStyle(cat, extra.lavender)
                    AnimatedPillTab(
                        label = cat,
                        selected = active,
                        accentColor = if (active) MaterialTheme.colorScheme.primary else catColor,
                        selectedShadow = extra.roseDeep,
                        icon = catIcon,
                        onClick = { selectedCategory = cat }
                    )
                }
            }

            when (memoriesState) {
                is LoadState.Loading -> Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ShimmerCardPlaceholder(height = 200.dp)
                    ShimmerCardPlaceholder(height = 200.dp)
                }
                is LoadState.Error -> RoseErrorState(memoriesState.message)
                is LoadState.Success -> {
                    val filtered = memoriesState.data.filter {
                        selectedCategory == "All" || it.category.equals(selectedCategory, ignoreCase = true)
                    }
                    if (filtered.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            RoseEmptyState(
                                title = "No memories here yet!",
                                subtitle = if (isTeacher) {
                                    "Tap + to upload class photos and special moments to the scrapbook."
                                } else {
                                    "Share your favourite Class 7 – Rose photos for teacher approval!"
                                },
                                illustrationRes = R.drawable.img_rose_mascot,
                                actionLabel = if (isTeacher) "Add Memory" else "Submit Memory",
                                actionIcon = Icons.Rounded.AddPhotoAlternate,
                                accentColor = MaterialTheme.colorScheme.primary,
                                shadowColor = extra.roseDeep,
                                onAction = {
                                    if (isTeacher) onTeacherCreateMemory() else showStudentSubmit = true
                                }
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 110.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            items(filtered, key = { it.id }) { mem ->
                                val isSaved = savedIds.contains(mem.id)
                                val isLiked = profile.userId in mem.likedByUids
                                val canDelete = isTeacher || mem.authorUid == profile.userId
                                SpringEntrance(delayMillis = 40) {
                                    MemoryScrapbookCard(
                                        memory = mem,
                                        isLiked = isLiked,
                                        canDelete = canDelete,
                                        isSaved = isSaved,
                                        onReact = { onReact(mem.id) },
                                        onToggleBookmark = { onToggleBookmark(mem.id, mem.caption.take(40)) },
                                        onDelete = { onDeleteMemory(mem.id) },
                                        onHashtagClick = onHashtagClick
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showStudentSubmit) {
        StudentMemorySubmitDialog(
            onDismiss = { showStudentSubmit = false },
            onSubmit = { caption, category, mediaData ->
                onStudentSubmitMemory(caption, category, mediaData)
                showStudentSubmit = false
            }
        )
    }
}

@Composable
private fun MemoryScrapbookCard(
    memory: Memory,
    isLiked: Boolean,
    canDelete: Boolean,
    isSaved: Boolean,
    onReact: () -> Unit,
    onToggleBookmark: () -> Unit,
    onDelete: () -> Unit,
    onHashtagClick: (String) -> Unit
) {
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    val scope = rememberCoroutineScope()
    val heartScale = remember { Animatable(1f) }
    var likeSparkleTrigger by remember { mutableIntStateOf(0) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    RoseCard(modifier = Modifier.fillMaxWidth()) {
        Box {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (memory.mediaData.isNotBlank()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SafeMediaImage(
                        mediaData = memory.mediaData,
                        contentDescription = memory.caption,
                        modifier = Modifier.fillMaxWidth().height(210.dp)
                    )
                    // Corner golden Teacher badge matching Image 1 panel 8!
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extra.goldContainer.copy(alpha = 0.95f),
                        border = BorderStroke(1.5.dp, extra.gold),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .shimmerSweep(durationMs = 2800, color = Color.White.copy(alpha = 0.3f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, null, tint = extra.gold, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Teacher",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFFE58F)
                            )
                        }
                    }
                }
            }

            MentionHashtagText(memory.caption, onHashtagClick = onHashtagClick)
            HashtagChipsRow(memory.hashtags, onTagClick = onHashtagClick)

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Schedule, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "${HashUtils.formatDate(memory.createdAt?.toDate())} • ${memory.category}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (memory.location.isNotBlank()) {
                        Spacer(Modifier.width(8.dp))
                        Icon(Icons.Rounded.LocationOn, null, tint = extra.peach, modifier = Modifier.size(14.dp))
                        Text(memory.location, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                if (canDelete) {
                    IconButton(onClick = { showDeleteConfirm = true }) {
                        Icon(Icons.Rounded.DeleteOutline, "Delete memory", tint = Color(0xFFFF8BA4))
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SafeAvatarImage(memory.authorName, memory.authorPhoto, size = 28.dp, borderColor = extra.gold)
                    Spacer(Modifier.width(6.dp))
                    Text(memory.authorName, style = MaterialTheme.typography.labelSmall, color = Color.White)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (isLiked) Color(0xFF6B1E47) else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(
                            1.5.dp,
                            if (isLiked) Color(0xFFFF82B2) else extra.cardBorder
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .graphicsLayer { scaleX = heartScale.value; scaleY = heartScale.value }
                            .clickable {
                                likeSparkleTrigger += 1
                                RoseVerseSfx.crystalChime(motion.soundEnabled)
                                RoseVerseSfx.heart(haptic, motion.soundEnabled)
                                scope.launch {
                                    heartScale.snapTo(1.32f)
                                    heartScale.animateTo(1f, spring(dampingRatio = 0.42f))
                                }
                                onReact()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (isLiked) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isLiked) "Unlike memory" else "Like memory",
                                tint = if (isLiked) Color(0xFFFF82B2) else Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                memory.reactionCount.toString(),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                    IconButton(onClick = {
                        RoseVerseSfx.pop(haptic, motion.soundEnabled)
                        onToggleBookmark()
                    }) {
                        Icon(
                            if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                            contentDescription = "Save memory",
                            tint = if (isSaved) extra.lavender else Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            }
        }
        SparkleBurstOverlay(
            triggerKey = likeSparkleTrigger,
            accentColor = Color(0xFFFF82B2),
            modifier = Modifier.matchParentSize()
        )
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Memory?", color = Color.White) },
            text = { Text("This will remove this memory from the Class 7 – Rose scrapbook.", color = MaterialTheme.colorScheme.onSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { showDeleteConfirm = false; onDelete() }) {
                    Text("Delete", color = Color(0xFFFF8BA4))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel", color = Color.White) }
            }
        )
    }
}

@Composable
private fun StudentMemorySubmitDialog(
    onDismiss: () -> Unit,
    onSubmit: (caption: String, category: String, mediaData: String?) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var caption by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Events") }
    var mediaData by remember { mutableStateOf<String?>(null) }
    var loadingImg by remember { mutableStateOf(false) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                loadingImg = true
                mediaData = ImageUtils.uriToDataUri(context, uri)
                loadingImg = false
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit a Class Memory") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Your submission will be sent to your teacher for approval before appearing in Memories.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = caption,
                    onValueChange = { caption = it },
                    label = { Text("Caption / Story") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(MEMORY_CATEGORIES.filter { it != "All" }) { cat ->
                        val (_, col) = memoryCategoryStyle(cat, RoseVerseTokens.extra.lavender)
                        AnimatedPillTab(
                            label = cat,
                            selected = category == cat,
                            accentColor = col,
                            onClick = { category = cat }
                        )
                    }
                }
                if (mediaData != null) {
                    SafeMediaImage(mediaData, "Selected photo", Modifier.fillMaxWidth().height(120.dp))
                }
                TextButton(
                    onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                ) {
                    if (loadingImg) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                    else Icon(Icons.Rounded.AddPhotoAlternate, null)
                    Spacer(Modifier.width(6.dp))
                    Text(if (mediaData == null) "Attach Photo (Optional)" else "Change Photo")
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSubmit(caption, category, mediaData) },
                enabled = caption.trim().length >= 3 && !loadingImg
            ) { Text("Send for Approval") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun memoryCategoryStyle(category: String, fallback: Color): Pair<ImageVector, Color> = when (category.lowercase()) {
    "all" -> Icons.Rounded.AutoAwesome to Color(0xFFFF88BE)
    "trips" -> Icons.Rounded.DirectionsBus to Color(0xFF66C7FF)
    "events" -> Icons.Rounded.Event to Color(0xFFCBB2FF)
    "activities" -> Icons.Rounded.Groups to Color(0xFF5BF2C2)
    "birthdays" -> Icons.Rounded.Cake to Color(0xFFFF9EC7)
    "sports" -> Icons.Rounded.SportsSoccer to Color(0xFFFFD166)
    "fun" -> Icons.Rounded.Celebration to Color(0xFFFFB088)
    else -> Icons.Rounded.AutoAwesome to fallback
}
