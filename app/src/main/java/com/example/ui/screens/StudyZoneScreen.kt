package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseErrorState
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
                    containerColor = extra.sky,
                    contentColor = Color.White,
                    modifier = Modifier.padding(bottom = if (onBack == null) 14.dp else 8.dp)
                ) {
                    Icon(Icons.Rounded.Add, "Add study note")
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
                RoseTopBar(title = "Study Zone", subtitle = "Class 7 – Rose Notes & Exam Prep", onBack = onBack)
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
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                )
            }

            // Colorful 2-column PASTEL SUBJECT GRID matching Image 1 panel 9!
            item {
                SpringEntrance(delayMillis = 70, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val gridSubjects = listOf(
                            Triple("Mathematics", Icons.Rounded.Calculate, extra.skyContainer to extra.sky),
                            Triple("Science", Icons.Rounded.Science, extra.mintContainer to extra.mint),
                            Triple("English", Icons.Rounded.MenuBook, extra.lavenderContainer to extra.lavender),
                            Triple("Hindi", Icons.Rounded.Language, extra.peachContainer to extra.peach),
                            Triple("Social Science", Icons.Rounded.Public, Color(0xFF193C2D) to Color(0xFF7BF0B0)),
                            Triple("Others", Icons.Rounded.MoreHoriz, MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.primary)
                        )
                        gridSubjects.chunked(2).forEach { pair ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                pair.forEach { (name, icon, colors) ->
                                    val selected = selectedSubject == name
                                    Surface(
                                        shape = RoundedCornerShape(22.dp),
                                        color = colors.first,
                                        border = BorderStroke(
                                            if (selected) 2.5.dp else 1.75.dp,
                                            if (selected) colors.second else colors.second.copy(alpha = 0.55f)
                                        ),
                                        shadowElevation = if (selected) 6.dp else 2.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable {
                                                RoseVerseSfx.pop(haptic, motion.soundEnabled)
                                                selectedSubject = if (selected) "All" else name
                                            }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.second.copy(alpha = 0.18f),
                                                border = BorderStroke(1.5.dp, colors.second.copy(alpha = 0.55f))
                                            ) {
                                                Icon(icon, name, tint = colors.second, modifier = Modifier.padding(8.dp).size(22.dp))
                                            }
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

            // EXAM PREP — Ask RIA Banner matching Image 1 panel 9!
            item {
                SpringEntrance(delayMillis = 150, modifier = Modifier.padding(horizontal = 16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        shadowElevation = 6.dp,
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(24.dp))
                            .background(Brush.horizontalGradient(listOf(Color(0xFF7B57D1), Color(0xFFB388FF))))
                            .shimmerSweep(durationMs = 2900, color = Color.White.copy(alpha = 0.25f))
                            .clickable {
                                RoseVerseSfx.sparkle(motion.soundEnabled)
                                onOpenRia()
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    "Exam Prep with RIA!",
                                    fontFamily = BalooFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp,
                                    color = Color.White
                                )
                                Text(
                                    "Be Ready for Exams — Tap to quiz or ask doubts!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFFEDE6FF)
                                )
                            }
                            Spacer(Modifier.width(10.dp))
                            Image(
                                painter = painterResource(R.drawable.img_ria_avatar),
                                contentDescription = "RIA AI Helper",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(64.dp).clip(CircleShape)
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (selectedSubject == "All") "Recent Files" else "$selectedSubject Notes",
                        style = MaterialTheme.typography.titleLarge
                    )
                    if (selectedSubject != "All") {
                        Text(
                            "Show All",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { selectedSubject = "All" }
                        )
                    }
                }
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
                                onAction = if (isTeacher) ({ showAddDialog = true }) else onOpenRia
                            )
                        }
                    } else {
                        items(filtered, key = { it.id }) { mat ->
                            val isSaved = savedIds.contains(mat.id)
                            RoseCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.errorContainer) {
                                        Icon(Icons.Rounded.AutoStories, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.padding(10.dp).size(24.dp))
                                    }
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
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        STUDY_SUBJECTS.forEach { s ->
                            FilterChip(selected = subject == s, onClick = { subject = s }, label = { Text(s) })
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
