package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BookmarkItem
import com.example.data.HashUtils
import com.example.data.LoadState
import com.example.data.STUDY_SUBJECTS
import com.example.data.StudyMaterial
import androidx.compose.ui.graphics.graphicsLayer
import com.example.ui.components.AnimatedPillTab
import com.example.ui.components.AskRiaHeaderChip
import com.example.ui.components.GlowingIconMedallion
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseErrorState
import com.example.ui.components.RoseSectionHeader
import com.example.ui.components.RoseTopBar
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.theme.BalooFontFamily
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SpringEntrance
import com.example.ui.theme.shimmerSweep

@Composable
fun StudyZoneScreen(
    isTeacher: Boolean,
    materialsState: LoadState<List<StudyMaterial>>,
    bookmarks: List<BookmarkItem>,
    onBack: (() -> Unit)? = null,
    onAddMaterial: (subject: String, title: String, chapter: String, description: String, type: String, url: String) -> Unit,
    onDeleteMaterial: (String) -> Unit,
    onToggleBookmark: (String, String) -> Unit,
    onOpenRia: () -> Unit
) {
    val extra = RoseVerseTokens.extra
    val haptic = LocalHapticFeedback.current
    val motion = LocalMotionSettings.current
    var query by remember { mutableStateOf("") }
    var selectedSubject by remember { mutableStateOf("All") }
    var showAddDialog by remember { mutableStateOf(false) }

    val savedIds = remember(bookmarks) {
        bookmarks.filter { it.targetType == "study" }.map { it.targetId }.toSet()
    }

    Scaffold(
        containerColor = Color.Transparent,
        floatingActionButton = {
            if (isTeacher) {
                FloatingActionButton(
                    onClick = {
                        RoseVerseSfx.pop(haptic, motion.soundEnabled)
                        showAddDialog = true
                    },
                    shape = CircleShape,
                    containerColor = extra.sky,
                    contentColor = Color.White,
                    modifier = Modifier
                        .padding(bottom = if (onBack == null) 14.dp else 8.dp)
                        .border(2.dp, Color.White.copy(alpha = 0.45f), CircleShape)
                ) {
                    Icon(Icons.Rounded.Add, "Add study note", modifier = Modifier.size(26.dp))
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 110.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                RoseTopBar(
                    title = "Study Zone",
                    subtitle = "Class 7 – Rose Notes & Exam Prep",
                    onBack = onBack,
                    actions = {
                        AskRiaHeaderChip(
                            onClick = onOpenRia,
                            compact = true
                        )
                    }
                )
            }

            // Rounded pill search bar matching Image 1 panel 9!
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search notes, chapters, subjects...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = extra.lavender) },
                    singleLine = true,
                    shape = RoundedCornerShape(50),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = extra.lavender,
                        unfocusedBorderColor = extra.cardBorder,
                        focusedContainerColor = Color(0xFF2B1F48),
                        unfocusedContainerColor = Color(0xFF22173B)
                    ),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }

            // Glossy 3D 2-column subject grid
            item {
                SpringEntrance(delayMillis = 70, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        val gridSubjects = listOf(
                            Triple("Mathematics", Icons.Rounded.Calculate, Color(0xFF1D4D7B) to Color(0xFF66C7FF)),
                            Triple("Science", Icons.Rounded.Science, Color(0xFF155147) to Color(0xFF5BF2C2)),
                            Triple("English", Icons.Rounded.MenuBook, Color(0xFF422E78) to Color(0xFFCBB2FF)),
                            Triple("Hindi", Icons.Rounded.Language, Color(0xFF693524) to Color(0xFFFFB088)),
                            Triple("Social Science", Icons.Rounded.Public, Color(0xFF1A4F38) to Color(0xFF7BF0B0)),
                            Triple("Others", Icons.Rounded.MoreHoriz, Color(0xFF6A234E) to Color(0xFFFF88BE))
                        )
                        gridSubjects.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                pair.forEach { (name, icon, colors) ->
                                    val selected = selectedSubject == name
                                    val interactionSource = remember { MutableInteractionSource() }
                                    val pressed by interactionSource.collectIsPressedAsState()
                                    val pressScale by animateFloatAsState(
                                        targetValue = if (pressed && !motion.reducedMotion) 0.95f else 1f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                        label = "subj_scale"
                                    )
                                    val pressOffset by animateDpAsState(
                                        targetValue = if (pressed) 3.dp else 0.dp,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessHigh),
                                        label = "subj_offset"
                                    )
                                    val baseBg = colors.first
                                    val accent = colors.second
                                    val topBg = Color(
                                        red = (baseBg.red + 0.10f).coerceAtMost(1f),
                                        green = (baseBg.green + 0.10f).coerceAtMost(1f),
                                        blue = (baseBg.blue + 0.12f).coerceAtMost(1f),
                                        alpha = 1f
                                    )
                                    val bevel = Color(
                                        red = (baseBg.red * 0.52f).coerceAtLeast(0f),
                                        green = (baseBg.green * 0.52f).coerceAtLeast(0f),
                                        blue = (baseBg.blue * 0.56f).coerceAtLeast(0f),
                                        alpha = 1f
                                    )
                                    val shape = RoundedCornerShape(22.dp)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
                                            .clip(shape)
                                            .clickable(interactionSource = interactionSource, indication = null) {
                                                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                                selectedSubject = if (selected) "All" else name
                                            }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .padding(top = 4.dp)
                                                .clip(shape)
                                                .background(if (selected) accent.copy(alpha = 0.5f) else bevel)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .offset(y = pressOffset)
                                                .padding(bottom = 4.dp)
                                                .clip(shape)
                                                .background(Brush.verticalGradient(listOf(topBg, baseBg)))
                                                .then(
                                                    if (selected && !motion.reducedMotion) {
                                                        Modifier.shimmerSweep(durationMs = 2600, color = Color.White.copy(alpha = 0.2f))
                                                    } else Modifier
                                                )
                                                .border(
                                                    if (selected) 2.25.dp else 1.5.dp,
                                                    if (selected) Color.White.copy(alpha = 0.85f) else accent.copy(alpha = 0.65f),
                                                    shape
                                                )
                                                .padding(horizontal = 12.dp, vertical = 13.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            GlowingIconMedallion(
                                                icon = icon,
                                                contentDescription = name,
                                                accentColor = accent,
                                                size = 40.dp,
                                                iconSize = 21.dp,
                                                shape = RoundedCornerShape(13.dp)
                                            )
                                            Spacer(Modifier.width(10.dp))
                                            Text(
                                                text = if (name == "Mathematics") "Maths" else name,
                                                fontFamily = BalooFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = Color.White,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Sleek compact Exam Prep prompt strip
            item {
                SpringEntrance(delayMillis = 120, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.25.dp, extra.lavender.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF472A7E), Color(0xFF2D1B54))))
                            .shimmerSweep(durationMs = 3100, color = Color.White.copy(alpha = 0.18f))
                            .clickable {
                                RoseVerseSfx.sparkle(motion.soundEnabled)
                                onOpenRia()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_ria_avatar),
                                contentDescription = "RIA AI Helper",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(38.dp).clip(CircleShape)
                            )
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Exam Prep with RIA",
                                    fontFamily = BalooFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color.White
                                )
                                Text(
                                    "Tap to quiz yourself or ask chapter doubts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFDDD1FF)
                                )
                            }
                            Icon(Icons.Rounded.AutoAwesome, null, tint = extra.gold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            item {
                RoseSectionHeader(
                    title = if (selectedSubject == "All") "Recent Files" else "$selectedSubject Notes",
                    actionLabel = if (selectedSubject != "All") "Show All" else null,
                    accentColor = extra.sky,
                    onAction = if (selectedSubject != "All") ({ selectedSubject = "All" }) else null,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            when (materialsState) {
                is LoadState.Loading -> items(2) {
                    ShimmerCardPlaceholder(modifier = Modifier.padding(horizontal = 16.dp), height = 84.dp)
                }
                is LoadState.Error -> item { RoseErrorState(materialsState.message) }
                is LoadState.Success -> {
                    val filtered = materialsState.data.filter { item ->
                        (selectedSubject == "All" || item.subject.equals(selectedSubject, true)) &&
                            (query.isBlank() || item.title.contains(query, true) || item.chapter.contains(query, true))
                    }
                    if (filtered.isEmpty()) {
                        item {
                            RoseEmptyState(
                                title = "No study notes yet",
                                subtitle = if (isTeacher) "Tap + to share notes, worksheets, or exam prep guides." else "Ask RIA for study help while your teacher uploads notes!",
                                illustrationRes = R.drawable.img_teacher_hero_art,
                                actionLabel = if (isTeacher) "Add Material" else "Ask RIA",
                                actionIcon = if (isTeacher) Icons.Rounded.Add else Icons.Rounded.AutoAwesome,
                                accentColor = if (isTeacher) extra.sky else Color(0xFF8B5CF6),
                                shadowColor = if (isTeacher) Color(0xFF1A5A88) else Color(0xFF4C28A8),
                                onAction = if (isTeacher) ({ showAddDialog = true }) else onOpenRia
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { mat ->
                            val isSaved = savedIds.contains(mat.id)
                            RoseCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    GlowingIconMedallion(
                                        icon = Icons.Rounded.AutoStories,
                                        contentDescription = mat.subject,
                                        accentColor = extra.sky,
                                        size = 46.dp,
                                        iconSize = 24.dp
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(Modifier.weight(1f)) {
                                        Text(mat.title, style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "${mat.subject}${if (mat.chapter.isNotBlank()) " • ${mat.chapter}" else ""} • ${HashUtils.formatDate(mat.createdAt?.toDate())}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (mat.description.isNotBlank()) {
                                            Text(mat.description, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                                        }
                                    }
                                    IconButton(onClick = {
                                        RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                        onToggleBookmark(mat.id, mat.title)
                                    }) {
                                        Icon(
                                            if (isSaved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                            contentDescription = "Save note",
                                            tint = if (isSaved) extra.lavender else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    if (isTeacher) {
                                        IconButton(onClick = { onDeleteMaterial(mat.id) }) {
                                            Icon(Icons.Rounded.DeleteOutline, "Delete", tint = MaterialTheme.colorScheme.error)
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

    if (showAddDialog) {
        var subject by remember { mutableStateOf(STUDY_SUBJECTS.first()) }
        var title by remember { mutableStateOf("") }
        var chapter by remember { mutableStateOf("") }
        var description by remember { mutableStateOf("") }
        var resourceType by remember { mutableStateOf("Notes") }
        var resourceUrl by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Publish Study Material") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(STUDY_SUBJECTS) { s ->
                            AnimatedPillTab(
                                label = s,
                                selected = subject == s,
                                accentColor = extra.sky,
                                onClick = { subject = s }
                            )
                        }
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Short Summary / Homework") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = resourceUrl, onValueChange = { resourceUrl = it }, label = { Text("Link (Optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onAddMaterial(subject, title, chapter, description, resourceType, resourceUrl)
                        showAddDialog = false
                    },
                    enabled = title.trim().length >= 2
                ) { Text("Publish") }
            },
            dismissButton = { TextButton({ showAddDialog = false }) { Text("Cancel") } }
        )
    }
}
