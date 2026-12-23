package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

const val CLASS_ID_ROSE = "class_7_rose"
const val OWNER_ADMIN_EMAIL = "harshdtiwari479@gmail.com"
const val TIME_CAPSULE_DOC_ID = "main"

val STUDY_SUBJECTS = listOf(
    "Mathematics",
    "Science",
    "English",
    "Hindi",
    "Social Science",
    "Others"
)

val ANNOUNCEMENT_CATEGORIES = listOf(
    "Important",
    "Homework",
    "Examination",
    "Holiday",
    "Event",
    "Timetable",
    "General"
)

val MEMORY_CATEGORIES = listOf(
    "All",
    "Trips",
    "Events",
    "Activities",
    "Birthdays",
    "Sports",
    "Fun"
)

val ACHIEVEMENT_TYPES = listOf(
    "Star of the Week",
    "Most Improved",
    "Creative Star",
    "Helpful Classmate",
    "Subject Excellence",
    "Sports Achievement",
    "Special Achievement"
)

val EVENT_CATEGORIES = listOf(
    "Birthday",
    "School Trip",
    "Annual Day",
    "Sports Day",
    "Exam",
    "Holiday",
    "Deadline",
    "Activity"
)

val SUGGESTED_HASHTAGS = listOf(
    "Class7Rose",
    "Achievement",
    "Memories",
    "CreativeStar",
    "Sports",
    "Helpful",
    "SpecialMoment",
    "StarOfTheWeek"
)

val PROFILE_STATUS_TAGS = listOf(
    "Studying",
    "Happy",
    "Quiz Time",
    "Art Mode",
    "Chilling",
    "Need Notes"
)

val PROFILE_AVATAR_FRAMES = listOf(
    "rose" to "Rose Glow",
    "gold" to "Butter Gold",
    "lilac" to "Soft Lilac",
    "peach" to "Peach Bloom",
    "sage" to "Mint Leaf",
    "cream" to "Cream Pearl"
)

val PROFILE_ACCENT_THEMES = listOf(
    "rose" to "Rose",
    "lavender" to "Lavender",
    "gold" to "Gold",
    "peach" to "Peach",
    "sage" to "Sage"
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = "student",
    val classId: String = CLASS_ID_ROSE,
    val photoData: String = "",
    val favouriteSubject: String = "",
    val hobbies: String = "",
    val nickname: String = "",
    val bio: String = "",
    val statusTag: String = "",
    val mascotMood: String = "happy",
    val avatarFrame: String = "rose",
    val profileTheme: String = "rose",
    val showBirthdayBanner: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserPrivateInfo(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dob: String = "",
    val email: String = "",
    val consentAccepted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TeacherCodeDoc(
    @DocumentId val id: String = "",
    val label: String = "",
    val active: Boolean = true,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassRosterEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val role: String = "student",
    val classId: String = CLASS_ID_ROSE,
    val photoData: String = "",
    val favouriteSubject: String = "",
    val hobbies: String = "",
    val dob: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Announcement(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhoto: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "General",
    val pinned: Boolean = false,
    val mentionedUids: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val reactionCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Memory(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val authorName: String = "",
    val authorPhoto: String = "",
    val caption: String = "",
    val album: String = "Class Moments",
    val category: String = "Activities",
    val location: String = "",
    val eventDate: String = "",
    val mediaData: String = "",
    val mentionedUids: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val reactionCount: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MemorySubmission(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val submitterUid: String = "",
    val submitterName: String = "",
    val submitterPhoto: String = "",
    val caption: String = "",
    val category: String = "Activities",
    val mediaData: String = "",
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Spotlight(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val authorName: String = "",
    val achievementType: String = "Star of the Week",
    val achievementTitle: String = "",
    val message: String = "",
    val weekLabel: String = "",
    val mentionedUids: List<String> = emptyList(),
    val mentionedNames: List<String> = emptyList(),
    val hashtags: List<String> = emptyList(),
    val mediaData: String = "",
    val reactionCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MonthlyReport(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val studentUid: String = "",
    val studentName: String = "",
    val studentPhoto: String = "",
    val teacherUid: String = "",
    val teacherName: String = "",
    val monthLabel: String = "",
    val weeklyAchievements: String = "",
    val academicProgress: String = "",
    val participation: String = "",
    val creativity: String = "",
    val positiveQualities: String = "",
    val areasToImprove: String = "",
    val teacherMessage: String = "",
    val shared: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class StudyMaterial(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val authorName: String = "",
    val subject: String = "Mathematics",
    val title: String = "",
    val chapter: String = "",
    val description: String = "",
    val resourceType: String = "Notes",
    val resourceUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ClassEvent(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "Activity",
    val eventDateEpochMs: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FunItem(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val authorName: String = "",
    val kind: String = "riddle",
    val prompt: String = "",
    val options: List<String> = emptyList(),
    val answerHint: String = "",
    val reactionCount: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class FunResponse(
    @DocumentId val id: String = "",
    val userId: String = "",
    val selectedOption: String = "",
    val note: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TimeCapsuleConfig(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val title: String = "Letters to Our Future Selves",
    val openingEpochMs: Long = 0L,
    val updatedBy: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TimeCapsuleEntry(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val authorName: String = "",
    val authorRole: String = "student",
    val message: String = "",
    val wishTitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NotificationItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val body: String = "",
    val category: String = "general",
    val targetId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BookmarkItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val targetType: String = "study",
    val targetId: String = "",
    val title: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppreciationNote(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val authorUid: String = "",
    val authorName: String = "",
    val message: String = "",
    val recipientName: String = "",
    val approved: Boolean = false,
    val reactionCount: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

val ROJ_BADGE_TITLES = listOf(
    "Roj Rockstar",
    "Homework Hero",
    "Super Helper",
    "Kindness Champ",
    "Quiz Wizard",
    "Creative Spark",
    "Neat Notebook",
    "Active Speaker"
)

@Keep
@IgnoreExtraProperties
data class RojRockstar(
    @DocumentId val id: String = "",
    val classId: String = CLASS_ID_ROSE,
    val dateLabel: String = "",
    val studentNames: List<String> = emptyList(),
    val badgeTitle: String = "Roj Rockstar",
    val reason: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val reactionCount: Long = 0L,
    val likedByUids: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null
)

val CHAT_REACTION_EMOJIS = listOf("❤️", "👍", "😂", "😮", "🎉", "🙏")

val CHAT_GROUP_THEMES = listOf(
    "cosmic" to "Cosmic",
    "rose" to "Rose",
    "gold" to "Royal Gold",
    "ocean" to "Ocean",
    "mint" to "Mint"
)

@Keep
@IgnoreExtraProperties
data class ChatGroup(
    @DocumentId val id: String = "",
    val name: String = "",
    val description: String = "",
    val emoji: String = "🌹",
    val themeKey: String = "cosmic",
    val iconData: String = "",
    val memberUids: List<String> = emptyList(),
    val createdByUid: String = "",
    val createdByName: String = "",
    val isDefaultClassGroup: Boolean = false,
    val lastMessagePreview: String = "",
    val lastMessageAtMs: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Keep
@IgnoreExtraProperties
data class ChatPollOption(
    val id: String = "",
    val text: String = "",
    val voterUids: List<String> = emptyList()
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val groupId: String = "",
    val senderUid: String = "",
    val senderName: String = "",
    val senderRole: String = "student",
    val senderPhoto: String = "",
    /** "text", "note", "image", "video", "audio", "poll", "whisper" */
    val kind: String = "text",
    val text: String = "",
    val attachmentName: String = "",
    val attachmentMime: String = "",
    /** Internal file path inside filesDir/chat_media/ or data URI */
    val attachmentPath: String = "",
    val attachmentSizeLabel: String = "",
    val pollQuestion: String = "",
    val pollOptions: List<ChatPollOption> = emptyList(),
    /** Map of emoji -> list of userIds who reacted */
    val reactions: Map<String, List<String>> = emptyMap(),
    val isWhisper: Boolean = false,
    val whisperTargetUid: String = "",
    val whisperTargetName: String = "",
    val specialEffect: String = "",
    val deleted: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Success<T>(val data: T) : LoadState<T>
    data class Error(val message: String) : LoadState<Nothing>
}
