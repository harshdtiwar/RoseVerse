package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ClassRosterEntry
import com.example.data.HashUtils
import com.example.ui.theme.RoseVerseTokens

/**
 * Autocomplete dropdown for @StudentName mentions showing real registered Class 7 – Rose profiles.
 */
@Composable
fun StudentMentionDropdown(
    visible: Boolean,
    query: String,
    students: List<ClassRosterEntry>,
    onSelectStudent: (ClassRosterEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanQuery = query.trim().lowercase()
    val filtered = students.filter {
        it.role == "student" && (cleanQuery.isEmpty() || it.displayName.lowercase().contains(cleanQuery))
    }.take(8)

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, RoseVerseTokens.extra.lavender.copy(alpha = 0.5f)),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (filtered.isEmpty()) {
                Text(
                    text = if (students.none { it.role == "student" })
                        "No registered students have joined Class 7 – Rose yet."
                    else
                        "No student matches \"@$query\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(14.dp)
                )
            } else {
                LazyColumn(modifier = Modifier.heightIn(max = 220.dp)) {
                    items(filtered, key = { it.userId }) { student ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectStudent(student) }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SafeAvatarImage(
                                name = student.displayName,
                                photoData = student.photoData,
                                size = 36.dp,
                                borderColor = RoseVerseTokens.extra.lavender
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = student.displayName,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "@${student.displayName.substringBefore(" ")} • Class 7 – Rose",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = RoseVerseTokens.extra.lavender
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = "Mention ${student.displayName}",
                                tint = RoseVerseTokens.extra.lavender,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Autocomplete dropdown for #Hashtags supporting suggested tags, previously used tags, and custom tag creation.
 */
@Composable
fun HashtagDropdown(
    visible: Boolean,
    query: String,
    suggestions: List<String>,
    selectedTags: List<String>,
    onSelectTag: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val cleanQuery = query.trim().removePrefix("#").lowercase()
    val filtered = suggestions
        .filter { it.lowercase().contains(cleanQuery) && it.lowercase() !in selectedTags }
        .take(8)
    val customTag = HashUtils.sanitizeHashtag(cleanQuery)
    val canCreateCustom = customTag != null && customTag !in selectedTags && filtered.none { it.equals(customTag, true) }

    AnimatedVisibility(
        visible = visible,
        enter = expandVertically(),
        exit = shrinkVertically(),
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                if (canCreateCustom && customTag != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTag(customTag) }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Add, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Create #$customTag",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                filtered.forEach { tag ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelectTag(tag.lowercase()) }
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Tag, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "#$tag",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }
                if (!canCreateCustom && filtered.isEmpty()) {
                    Text(
                        text = "Type letters to add a custom safe hashtag.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SelectedMentionChipsRow(
    students: List<ClassRosterEntry>,
    onRemove: (ClassRosterEntry) -> Unit
) {
    if (students.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        students.forEach { s ->
            Surface(
                shape = RoundedCornerShape(50),
                color = RoseVerseTokens.extra.lavenderContainer,
                border = BorderStroke(1.dp, RoseVerseTokens.extra.lavender.copy(alpha = 0.4f)),
                modifier = Modifier.clickable { onRemove(s) }
            ) {
                Row(
                    modifier = Modifier.padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SafeAvatarImage(name = s.displayName, photoData = s.photoData, size = 24.dp)
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "@${s.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = RoseVerseTokens.extra.lavender,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Remove ${s.displayName}",
                        tint = RoseVerseTokens.extra.lavender,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HashtagChipsRow(
    tags: List<String>,
    onTagClick: (String) -> Unit,
    removable: Boolean = false
) {
    if (tags.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tags.forEach { raw ->
            val clean = raw.removePrefix("#")
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.clickable { onTagClick(clean.lowercase()) }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "#$clean",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (removable) {
                        Spacer(Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Remove #$clean",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}
