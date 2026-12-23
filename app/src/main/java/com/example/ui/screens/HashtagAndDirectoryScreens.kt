package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.Announcement
import com.example.data.ClassRosterEntry
import com.example.data.LoadState
import com.example.data.Memory
import com.example.data.SUGGESTED_HASHTAGS
import com.example.data.Spotlight
import com.example.ui.components.AnimatedPillTab
import com.example.ui.components.AskRiaHeaderChip
import com.example.ui.components.MentionHashtagText
import com.example.ui.components.RoleBadgeChip
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseEmptyState
import com.example.ui.components.RoseErrorState
import com.example.ui.components.RoseTopBar
import com.example.ui.components.SafeAvatarImage
import com.example.ui.components.SafeMediaImage
import com.example.ui.components.ShimmerCardPlaceholder
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.SpringEntrance

@Composable
fun HashtagFeedScreen(
    activeTag: String,
    announcements: List<Announcement>,
    memories: List<Memory>,
    spotlights: List<Spotlight>,
    onSelectTag: (String) -> Unit,
    onBack: () -> Unit
) {
    BackHandler { onBack() }
    val extra = RoseVerseTokens.extra
    val cleanTag = activeTag.removePrefix("#").lowercase()

    val matchingAnns = announcements.filter { it.hashtags.any { t -> t.equals(cleanTag, true) } }
    val matchingMems = memories.filter { it.hashtags.any { t -> t.equals(cleanTag, true) } }
    val matchingSpots = spotlights.filter { it.hashtags.any { t -> t.equals(cleanTag, true) } }
    val totalPosts = matchingAnns.size + matchingMems.size + matchingSpots.size

    val allTags = remember(announcements, memories, spotlights) {
        (SUGGESTED_HASHTAGS.map { it.lowercase() } +
            announcements.flatMap { it.hashtags } +
            memories.flatMap { it.hashtags } +
            spotlights.flatMap { it.hashtags })
            .distinct()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        RoseTopBar(title = "Hashtags", subtitle = "Private Class 7 – Rose tags", onBack = onBack)

        // Hero Banner for Active Hashtag
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(24.dp),
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(extra.lavenderDeep, extra.lavender)))
                    .padding(18.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(shape = RoundedCornerShape(16.dp), color = Color.White.copy(alpha = 0.2f)) {
                    Icon(Icons.Rounded.Tag, null, tint = Color.White, modifier = Modifier.padding(12.dp).size(28.dp))
                }
                Spacer(Modifier.width(14.dp))
                Column {
                    Text("#$cleanTag", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    Text(
                        "$totalPosts ${if (totalPosts == 1) "post" else "posts"} in Class 7 – Rose",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // Popular Tag Chips
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(allTags, key = { it }) { tag ->
                AnimatedPillTab(
                    label = "#$tag",
                    icon = Icons.Rounded.Tag,
                    selected = tag.equals(cleanTag, true),
                    accentColor = extra.lavender,
                    onClick = { onSelectTag(tag) }
                )
            }
        }

        if (totalPosts == 0) {
            Box(
                modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                contentAlignment = Alignment.Center
            ) {
                RoseEmptyState(
                    title = "No posts found for #$cleanTag",
                    subtitle = "When teachers publish announcements, memories, or spotlights with #$cleanTag, they will appear here.",
                    illustrationRes = R.drawable.img_star_empty
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(matchingSpots, key = { "sp_${it.id}" }) { sp ->
                    SpringEntrance(delayMillis = 35) {
                        RoseCard(modifier = Modifier.fillMaxWidth(), borderColor = extra.gold) {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.Star, null, tint = extra.goldDeep, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("${sp.achievementType}: ${sp.mentionedNames.joinToString(", ")}", style = MaterialTheme.typography.titleSmall)
                                }
                                MentionHashtagText(sp.message, onHashtagClick = onSelectTag)
                            }
                        }
                    }
                }
                items(matchingMems, key = { "mem_${it.id}" }) { mem ->
                    SpringEntrance(delayMillis = 35) {
                        RoseCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (mem.mediaData.isNotBlank()) {
                                    SafeMediaImage(mem.mediaData, mem.caption, Modifier.fillMaxWidth().height(160.dp))
                                }
                                MentionHashtagText(mem.caption, onHashtagClick = onSelectTag)
                                Text("Memory by ${mem.authorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
                items(matchingAnns, key = { "ann_${it.id}" }) { ann ->
                    SpringEntrance(delayMillis = 35) {
                        RoseCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(ann.title, style = MaterialTheme.typography.titleSmall)
                                MentionHashtagText(ann.body, onHashtagClick = onSelectTag)
                                Text("Notice by ${ann.authorName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StudentDirectoryScreen(
    rosterState: LoadState<List<ClassRosterEntry>>,
    spotlights: List<Spotlight>,
    onBack: (() -> Unit)? = null,
    onOpenRia: (() -> Unit)? = null
) {
    var query by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<ClassRosterEntry?>(null) }
    val extra = RoseVerseTokens.extra

    Column(modifier = Modifier.fillMaxSize()) {
        RoseTopBar(
            title = "Our Students",
            subtitle = "Registered Class 7 – Rose Directory",
            onBack = onBack,
            actions = {
                if (onOpenRia != null) {
                    AskRiaHeaderChip(compact = true, onClick = onOpenRia)
                }
            }
        )

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search classmates...", color = Color(0xFFBBAED9)) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = extra.lavender) },
            trailingIcon = {
                if (query.isNotBlank()) {
                    IconButton(onClick = { query = "" }) {
                        Icon(Icons.Rounded.Clear, contentDescription = "Clear search", tint = Color(0xFFD8CCFF))
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(50),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF21163B),
                unfocusedContainerColor = Color(0xFF1A1130),
                focusedBorderColor = extra.lavender,
                unfocusedBorderColor = Color(0xFF5D4B8C).copy(alpha = 0.65f),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
        )

        Spacer(Modifier.height(10.dp))

        when (rosterState) {
            is LoadState.Loading -> Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ShimmerCardPlaceholder(height = 84.dp)
                ShimmerCardPlaceholder(height = 84.dp)
            }
            is LoadState.Error -> RoseErrorState(message = rosterState.message)
            is LoadState.Success -> {
                val students = rosterState.data.filter {
                    it.role == "student" && (query.isBlank() || it.displayName.contains(query, true))
                }
                if (students.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize().padding(bottom = 72.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        RoseEmptyState(
                            title = if (query.isNotBlank()) "No matching classmates" else "No classmates have joined yet.",
                            subtitle = if (query.isNotBlank()) "Try a shorter name or clear your search filter."
                            else "As soon as students register in RoseVerse, they will appear here securely with no DOB or email exposed.",
                            illustrationRes = R.drawable.img_rose_mascot
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 104.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(students, key = { it.userId }) { st ->
                            val starCount = spotlights.count { st.userId in it.mentionedUids }
                            SpringEntrance(delayMillis = 35) {
                                RoseCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    onClick = { selectedStudent = st }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        SafeAvatarImage(st.displayName, st.photoData, size = 48.dp, borderColor = extra.lavender)
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(st.displayName, style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                buildString {
                                                    append("Class 7 – Rose")
                                                    if (st.favouriteSubject.isNotBlank()) append(" • Loves ${st.favouriteSubject}")
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        if (starCount > 0) {
                                            Surface(shape = RoundedCornerShape(50), color = extra.goldContainer) {
                                                Row(Modifier.padding(horizontal = 8.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                                    Icon(Icons.Rounded.Star, null, tint = extra.goldDeep, modifier = Modifier.size(14.dp))
                                                    Text(" $starCount", style = MaterialTheme.typography.labelSmall, color = extra.goldDeep)
                                                }
                                            }
                                        }
                                        Icon(Icons.Rounded.ChevronRight, null)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    selectedStudent?.let { st ->
        val studentSpots = spotlights.filter { st.userId in it.mentionedUids }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { selectedStudent = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SafeAvatarImage(st.displayName, st.photoData, size = 46.dp, borderColor = RoseVerseTokens.extra.gold)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(st.displayName, style = MaterialTheme.typography.titleMedium)
                        RoleBadgeChip("student")
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (st.favouriteSubject.isNotBlank()) {
                        Text("Favourite Subject: ${st.favouriteSubject}", style = MaterialTheme.typography.bodyMedium)
                    }
                    if (st.hobbies.isNotBlank()) {
                        Text("Hobbies: ${st.hobbies}", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text("Achievements (${studentSpots.size})", style = MaterialTheme.typography.titleSmall)
                    if (studentSpots.isEmpty()) {
                        Text("No Rose Spotlights yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        studentSpots.forEach { sp ->
                            Text("• ${sp.achievementType}: ${sp.achievementTitle} (${sp.weekLabel})", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = { selectedStudent = null }) { Text("Close") }
            }
        )
    }
}

