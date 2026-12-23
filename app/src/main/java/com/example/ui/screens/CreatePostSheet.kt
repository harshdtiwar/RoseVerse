package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tag
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ACHIEVEMENT_TYPES
import com.example.data.ANNOUNCEMENT_CATEGORIES
import com.example.data.ClassRosterEntry
import com.example.data.HashUtils
import com.example.data.ImageUtils
import com.example.data.MEMORY_CATEGORIES
import com.example.data.SUGGESTED_HASHTAGS
import com.example.data.UserProfile
import com.example.ui.components.HashtagChipsRow
import com.example.ui.components.HashtagDropdown
import com.example.ui.components.MentionHashtagText
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseCard
import com.example.ui.components.RoseTopBar
import com.example.ui.components.SafeAvatarImage
import com.example.ui.components.SafeMediaImage
import com.example.ui.components.SelectedMentionChipsRow
import com.example.ui.components.StudentMentionDropdown
import com.example.ui.theme.RoseVerseTokens
import kotlinx.coroutines.launch

/**
 * Unified Teacher Create Post Editor supporting:
 * Tab 0: Post (Announcement)
 * Tab 1: Spotlight (Star of the Week with automatic real student profile photos)
 * Tab 2: Memory (Class Scrapbook with Photo Picker)
 */
@Composable
fun CreatePostScreen(
    initialTab: Int = 0,
    author: UserProfile,
    roster: List<ClassRosterEntry>,
    existingHashtags: List<String>,
    isSubmitting: Boolean,
    onBack: () -> Unit,
    onPublishAnnouncement: (title: String, body: String, category: String, pinned: Boolean, mentionedUids: List<String>, hashtags: List<String>) -> Unit,
    onPublishSpotlight: (type: String, title: String, message: String, week: String, students: List<ClassRosterEntry>, hashtags: List<String>, mediaData: String?) -> Unit,
    onPublishMemory: (caption: String, album: String, category: String, location: String, mediaData: String?, mentionedUids: List<String>, hashtags: List<String>) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val extra = RoseVerseTokens.extra

    var tab by remember { mutableIntStateOf(initialTab) }
    var titleOrAlbum by remember { mutableStateOf("") }
    var bodyText by remember { mutableStateOf("") }
    var locationText by remember { mutableStateOf("") }
    var weekLabel by remember { mutableStateOf(HashUtils.currentWeekLabel()) }
    var pinned by remember { mutableStateOf(false) }

    var annCategory by remember { mutableStateOf(ANNOUNCEMENT_CATEGORIES.first()) }
    var memCategory by remember { mutableStateOf("Activities") }
    var achievementType by remember { mutableStateOf(ACHIEVEMENT_TYPES.first()) }

    var selectedStudents by remember { mutableStateOf<List<ClassRosterEntry>>(emptyList()) }
    var selectedHashtags by remember { mutableStateOf(listOf("class7rose")) }

    var showMentionMenu by remember { mutableStateOf(false) }
    var mentionQuery by remember { mutableStateOf("") }
    var showHashtagMenu by remember { mutableStateOf(false) }
    var hashtagQuery by remember { mutableStateOf("") }
    var previewVisible by remember { mutableStateOf(false) }

    var pickedMediaData by remember { mutableStateOf<String?>(null) }
    var encodingImage by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                encodingImage = true
                pickedMediaData = ImageUtils.uriToDataUri(context, uri, maxDimension = 640, quality = 70, maxBase64Chars = 480_000)
                encodingImage = false
            }
        }
    }

    val allTagSuggestions = remember(existingHashtags) {
        (SUGGESTED_HASHTAGS + existingHashtags).distinctBy { it.lowercase() }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        RoseTopBar(title = "Create Post", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Segmented Tabs: Post / Spotlight / Memory
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Post", "Spotlight", "Memory").forEachIndexed { idx, label ->
                    val active = tab == idx
                    Surface(
                        modifier = Modifier.weight(1f).clip(RoundedCornerShape(50)).clickable {
                            tab = idx
                            localError = null
                        },
                        shape = RoundedCornerShape(50),
                        color = if (active) extra.lavender else MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (active) extra.lavenderDeep else extra.cardBorder)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 10.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            // Title / Album / Achievement Title
            when (tab) {
                0 -> OutlinedTextField(
                    value = titleOrAlbum,
                    onValueChange = { titleOrAlbum = it },
                    label = { Text("Announcement Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                1 -> OutlinedTextField(
                    value = titleOrAlbum,
                    onValueChange = { titleOrAlbum = it },
                    label = { Text("Achievement Title (e.g. Great Effort in Maths)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                else -> OutlinedTextField(
                    value = titleOrAlbum,
                    onValueChange = { titleOrAlbum = it },
                    label = { Text("Album Name (e.g. Science Day)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Message / Caption with live @ and # detection
            OutlinedTextField(
                value = bodyText,
                onValueChange = { newText ->
                    bodyText = newText
                    val lastWord = newText.substringAfterLast(' ').substringAfterLast('\n')
                    when {
                        lastWord.startsWith("@") -> {
                            mentionQuery = lastWord.removePrefix("@")
                            showMentionMenu = true
                            showHashtagMenu = false
                        }
                        lastWord.startsWith("#") -> {
                            hashtagQuery = lastWord.removePrefix("#")
                            showHashtagMenu = true
                            showMentionMenu = false
                        }
                        else -> {
                            showMentionMenu = false
                            showHashtagMenu = false
                        }
                    }
                },
                label = {
                    Text(
                        when (tab) {
                            1 -> "Teacher's message (type @ to tag student)"
                            2 -> "Write a memory caption (type @ or #)"
                            else -> "Write something wonderful... (@ and # supported)"
                        }
                    )
                },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth().testTag("create_post_body_input")
            )

            // Quick @ Mention & # Add Tag pill buttons
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extra.lavenderContainer,
                    border = BorderStroke(1.dp, extra.lavender.copy(alpha = 0.4f)),
                    modifier = Modifier.clickable {
                        showMentionMenu = !showMentionMenu
                        showHashtagMenu = false
                        mentionQuery = ""
                    }
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.AlternateEmail, null, tint = extra.lavender, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Mention", style = MaterialTheme.typography.labelMedium, color = extra.lavender)
                    }
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.clickable {
                        showHashtagMenu = !showHashtagMenu
                        showMentionMenu = false
                        hashtagQuery = ""
                    }
                ) {
                    Row(Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Tag, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add Tag", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Live @StudentName Autocomplete Dropdown
            StudentMentionDropdown(
                visible = showMentionMenu,
                query = mentionQuery,
                students = roster,
                onSelectStudent = { student ->
                    if (selectedStudents.none { it.userId == student.userId }) {
                        selectedStudents = selectedStudents + student
                    }
                    val tagText = "@${student.displayName.substringBefore(" ")} "
                    bodyText = if (bodyText.endsWith("@$mentionQuery")) {
                        bodyText.removeSuffix("@$mentionQuery") + tagText
                    } else {
                        if (bodyText.isBlank() || bodyText.endsWith(" ")) "$bodyText$tagText" else "$bodyText $tagText"
                    }
                    showMentionMenu = false
                }
            )

            // Live #Hashtag Autocomplete Dropdown
            HashtagDropdown(
                visible = showHashtagMenu,
                query = hashtagQuery,
                suggestions = allTagSuggestions,
                selectedTags = selectedHashtags,
                onSelectTag = { tag ->
                    if (tag !in selectedHashtags) selectedHashtags = selectedHashtags + tag
                    if (hashtagQuery.isNotEmpty() && bodyText.endsWith("#$hashtagQuery")) {
                        bodyText = bodyText.removeSuffix("#$hashtagQuery") + "#$tag "
                    }
                    showHashtagMenu = false
                }
            )

            // Selected Student Mentions (showing REAL uploaded avatars!)
            SelectedMentionChipsRow(
                students = selectedStudents,
                onRemove = { s -> selectedStudents = selectedStudents.filterNot { it.userId == s.userId } }
            )

            // Selected Hashtags
            HashtagChipsRow(
                tags = selectedHashtags,
                removable = true,
                onTagClick = { t -> selectedHashtags = selectedHashtags.filterNot { it.equals(t, true) } }
            )

            // Category chips
            val categories = when (tab) {
                0 -> ANNOUNCEMENT_CATEGORIES
                1 -> ACHIEVEMENT_TYPES
                else -> MEMORY_CATEGORIES.filter { it != "All" }
            }
            val selectedCategory = when (tab) { 0 -> annCategory; 1 -> achievementType; else -> memCategory }
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = {
                            when (tab) {
                                0 -> annCategory = cat
                                1 -> achievementType = cat
                                else -> memCategory = cat
                            }
                        },
                        label = { Text(cat) }
                    )
                }
            }

            if (tab == 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PushPin, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(8.dp))
                        Text("Pin important notice to top", style = MaterialTheme.typography.bodyMedium)
                    }
                    Switch(checked = pinned, onCheckedChange = { pinned = it })
                }
            }

            if (tab == 1) {
                OutlinedTextField(
                    value = weekLabel,
                    onValueChange = { weekLabel = it },
                    label = { Text("Reporting Week") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (tab == 2) {
                OutlinedTextField(
                    value = locationText,
                    onValueChange = { locationText = it },
                    label = { Text("Location (Optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Photo Upload Picker for Spotlight & Memory
            if (tab != 0) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
                    border = BorderStroke(1.5.dp, extra.lavender.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth().clickable {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    if (encodingImage) {
                        Box(Modifier.fillMaxWidth().height(120.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    } else if (pickedMediaData != null) {
                        Box(Modifier.fillMaxWidth().height(180.dp)) {
                            SafeMediaImage(pickedMediaData, "Selected photo", Modifier.fillMaxSize())
                            IconButton(
                                onClick = { pickedMediaData = null },
                                modifier = Modifier.align(Alignment.TopEnd).padding(6.dp)
                                    .clip(RoundedCornerShape(50)).background(Color.Black.copy(alpha = 0.55f))
                            ) {
                                Icon(Icons.Rounded.Close, "Remove photo", tint = Color.White)
                            }
                        }
                    } else {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, tint = extra.lavender, modifier = Modifier.size(34.dp))
                            Text(
                                text = if (tab == 1) "Add optional celebration photo" else "Add photo from gallery",
                                style = MaterialTheme.typography.titleSmall,
                                color = extra.lavender
                            )
                            Text(
                                text = "For Spotlights, mentioned students' real profile photos appear automatically!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Preview Card toggle
            Row(
                modifier = Modifier.fillMaxWidth().clickable { previewVisible = !previewVisible }.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.Visibility, null, tint = extra.lavender, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    if (previewVisible) "Hide Preview" else "Preview Post",
                    style = MaterialTheme.typography.labelLarge,
                    color = extra.lavender
                )
            }

            AnimatedVisibility(visible = previewVisible) {
                RoseCard(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = if (tab == 1) extra.goldContainer else MaterialTheme.colorScheme.surface,
                    borderColor = if (tab == 1) extra.gold else extra.lavender
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (tab == 1) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Star, null, tint = extra.goldDeep)
                                Spacer(Modifier.width(6.dp))
                                Text(achievementType, style = MaterialTheme.typography.titleMedium, color = extra.goldDeep)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                selectedStudents.forEach { s ->
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        SafeAvatarImage(s.displayName, s.photoData, size = 56.dp, borderColor = extra.gold, borderWidth = 3.dp)
                                        Text(s.displayName.substringBefore(" "), style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                        if (titleOrAlbum.isNotBlank()) {
                            Text(titleOrAlbum, style = MaterialTheme.typography.titleMedium)
                        }
                        MentionHashtagText(bodyText.ifBlank { "Your message preview appears here." })
                        HashtagChipsRow(selectedHashtags, onTagClick = {})
                        Text("Visible to Class 7 – Rose • By ${author.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (localError != null) {
                Text(localError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            if (isSubmitting) {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else {
                Playful3DButton(
                    text = when (tab) { 1 -> "Publish Spotlight"; 2 -> "Publish Memory"; else -> "Publish Post" },
                    icon = Icons.Rounded.Send,
                    containerColor = extra.lavender,
                    shadowColor = extra.lavenderDeep,
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "publish_post_button",
                    onClick = {
                        val inlineTags = HashUtils.extractHashtags(bodyText)
                        val allTags = (selectedHashtags + inlineTags).distinct().take(15)
                        val (matchedUids, _) = HashUtils.extractMatchedMentionUids(bodyText, roster)
                        val combinedUids = (selectedStudents.map { it.userId } + matchedUids).distinct().take(20)
                        when (tab) {
                            0 -> {
                                if (titleOrAlbum.trim().length < 2 || bodyText.trim().length < 2) {
                                    localError = "Please enter both a title and a message."
                                } else {
                                    localError = null
                                    onPublishAnnouncement(titleOrAlbum, bodyText, annCategory, pinned, combinedUids, allTags)
                                }
                            }
                            1 -> {
                                val combinedStudents = (selectedStudents + roster.filter { it.userId in matchedUids })
                                    .distinctBy { it.userId }
                                if (combinedStudents.isEmpty()) {
                                    localError = "Type @ and pick at least one registered student!"
                                } else if (titleOrAlbum.trim().length < 2 || bodyText.trim().length < 2) {
                                    localError = "Please add an achievement title and teacher message."
                                } else {
                                    localError = null
                                    onPublishSpotlight(achievementType, titleOrAlbum, bodyText, weekLabel, combinedStudents, allTags, pickedMediaData)
                                }
                            }
                            else -> {
                                if (bodyText.trim().isEmpty()) {
                                    localError = "Please add a caption for this memory."
                                } else {
                                    localError = null
                                    onPublishMemory(bodyText, titleOrAlbum, memCategory, locationText, pickedMediaData, combinedUids, allTags)
                                }
                            }
                        }
                    }
                )
            }
            Spacer(Modifier.height(40.dp))
        }
    }
}
