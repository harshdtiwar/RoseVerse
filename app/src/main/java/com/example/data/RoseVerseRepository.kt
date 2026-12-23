package com.example.data

import android.content.Context
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Date
import java.util.Locale
import java.util.UUID

private data class LocalClassroomSnapshot(
    val profiles: List<UserProfile> = emptyList(),
    val privateInfos: List<UserPrivateInfo> = emptyList(),
    val announcements: List<Announcement> = emptyList(),
    val memories: List<Memory> = emptyList(),
    val submissions: List<MemorySubmission> = emptyList(),
    val spotlights: List<Spotlight> = emptyList(),
    val reports: List<MonthlyReport> = emptyList(),
    val studyMaterials: List<StudyMaterial> = emptyList(),
    val events: List<ClassEvent> = emptyList(),
    val funItems: List<FunItem> = emptyList(),
    val funResponses: List<FunResponse> = emptyList(),
    val capsuleConfig: TimeCapsuleConfig? = null,
    val capsuleEntries: List<TimeCapsuleEntry> = emptyList(),
    val notifications: List<NotificationItem> = emptyList(),
    val bookmarks: List<BookmarkItem> = emptyList(),
    val appreciations: List<AppreciationNote> = emptyList(),
    val rojRockstars: List<RojRockstar> = emptyList(),
    val chatGroups: List<ChatGroup> = emptyList(),
    val chatMessages: List<ChatMessage> = emptyList(),
    val safetyReports: List<String> = emptyList()
)

/**
 * Fully local, persistent, zero-error RoseVerseRepository powered by LocalAccountStore (DataStore)
 * and atomic JSON file storage inside internal app storage (handles Base64 photos smoothly!).
 */
class RoseVerseRepository(private val appContext: Context) {

    private val accountStore = LocalAccountStore.getInstance(appContext)
    private val storageFile = File(appContext.filesDir, "roseverse_classroom.json")

    companion object {
        private val lock = Any()
        private val sharedState = MutableStateFlow<LocalClassroomSnapshot?>(null)
    }

    init {
        ensureLoadedSync()
    }

    private fun ensureLoadedSync(): LocalClassroomSnapshot {
        sharedState.value?.let { return it }
        synchronized(lock) {
            sharedState.value?.let { return it }
            val loaded = if (storageFile.exists()) {
                runCatching { decodeSnapshot(storageFile.readText()) }.getOrDefault(LocalClassroomSnapshot())
            } else {
                LocalClassroomSnapshot()
            }
            sharedState.value = loaded
            return loaded
        }
    }

    private suspend fun updateState(transform: (LocalClassroomSnapshot) -> LocalClassroomSnapshot) {
        withContext(Dispatchers.IO) {
            synchronized(lock) {
                val next = transform(ensureLoadedSync())
                sharedState.value = next
                runCatching {
                    val tmp = File(appContext.filesDir, "roseverse_classroom.json.tmp")
                    tmp.writeText(encodeSnapshot(next))
                    if (!tmp.renameTo(storageFile)) {
                        storageFile.writeText(encodeSnapshot(next))
                        tmp.delete()
                    }
                }
            }
        }
    }

    private fun newId(): String = UUID.randomUUID().toString().replace("-", "").take(16)
    private fun nowTs(): Timestamp = Timestamp(Date())

    private var cachedEmail: String = ""
    private var cachedAdmin: Boolean = false

    fun currentEmail(): String = cachedEmail
    fun isOwnerAdminEmail(): Boolean = cachedAdmin

    private suspend fun requireAccount(): LocalAccount {
        val acc = accountStore.getCurrentAccount()
            ?: throw IllegalStateException("Please log in to continue.")
        cachedEmail = acc.email
        cachedAdmin = acc.isAdmin || acc.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true)
        return acc
    }

    // ---- Reactive Flows ----

    fun observeMyProfile(): Flow<UserProfile?> =
        combine(accountStore.currentSessionUidFlow, accountStore.accountsFlow, sharedState) { uid, accounts, snap ->
            if (uid == null) return@combine null
            val acc = accounts.firstOrNull { it.userId == uid } ?: return@combine null
            cachedEmail = acc.email
            cachedAdmin = acc.isAdmin || acc.email.equals(OWNER_ADMIN_EMAIL, ignoreCase = true)
            snap?.profiles?.firstOrNull { it.userId == uid }
                ?: UserProfile(
                    id = acc.userId,
                    userId = acc.userId,
                    displayName = acc.displayName,
                    role = acc.role,
                    classId = CLASS_ID_ROSE,
                    createdAt = Timestamp(Date(acc.createdAtMs)),
                    updatedAt = Timestamp(Date(acc.createdAtMs))
                )
        }

    fun observeMyPrivateInfo(): Flow<UserPrivateInfo?> =
        combine(accountStore.currentSessionUidFlow, accountStore.accountsFlow, sharedState) { uid, accounts, snap ->
            if (uid == null) return@combine null
            val acc = accounts.firstOrNull { it.userId == uid } ?: return@combine null
            snap?.privateInfos?.firstOrNull { it.userId == uid }
                ?: UserPrivateInfo(
                    id = "info",
                    userId = acc.userId,
                    dob = acc.dob,
                    email = acc.email,
                    consentAccepted = true
                )
        }

    fun observeClassRoster(): Flow<List<ClassRosterEntry>> =
        combine(accountStore.accountsFlow, sharedState) { accounts, snap ->
            val profiles = snap?.profiles.orEmpty().associateBy { it.userId }
            accounts.map { acc ->
                val p = profiles[acc.userId]
                ClassRosterEntry(
                    id = acc.userId,
                    userId = acc.userId,
                    displayName = p?.displayName?.ifBlank { acc.displayName } ?: acc.displayName,
                    role = acc.role,
                    classId = CLASS_ID_ROSE,
                    photoData = p?.photoData.orEmpty(),
                    favouriteSubject = p?.favouriteSubject.orEmpty(),
                    hobbies = p?.hobbies.orEmpty(),
                    dob = acc.dob,
                    createdAt = p?.createdAt ?: Timestamp(Date(acc.createdAtMs))
                )
            }.sortedBy { it.displayName.lowercase(Locale.ROOT) }
        }

    fun observeAnnouncements(): Flow<List<Announcement>> = sharedState.map { s ->
        s?.announcements.orEmpty().sortedWith(
            compareByDescending<Announcement> { it.pinned }
                .thenByDescending { it.createdAt?.seconds ?: 0L }
        )
    }

    fun observeMemories(): Flow<List<Memory>> = sharedState.map { s ->
        s?.memories.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    fun observeMemorySubmissions(isTeacher: Boolean): Flow<List<MemorySubmission>> =
        combine(accountStore.currentSessionUidFlow, sharedState) { uid, s ->
            val all = s?.submissions.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
            if (isTeacher) all else all.filter { it.submitterUid == uid }
        }

    fun observeSpotlights(): Flow<List<Spotlight>> = sharedState.map { s ->
        s?.spotlights.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    fun observeReports(isTeacher: Boolean): Flow<List<MonthlyReport>> =
        combine(accountStore.currentSessionUidFlow, sharedState) { uid, s ->
            val all = s?.reports.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
            if (isTeacher) all else all.filter { it.studentUid == uid && it.shared }
        }

    fun observeStudyMaterials(): Flow<List<StudyMaterial>> = sharedState.map { s ->
        s?.studyMaterials.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    fun observeEvents(): Flow<List<ClassEvent>> = sharedState.map { s ->
        s?.events.orEmpty().sortedBy { it.eventDateEpochMs }
    }

    fun observeFunItems(): Flow<List<FunItem>> = sharedState.map { s ->
        s?.funItems.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    fun observeTimeCapsuleConfig(): Flow<TimeCapsuleConfig?> = sharedState.map { it?.capsuleConfig }

    fun observeTimeCapsuleEntries(): Flow<List<TimeCapsuleEntry>> = sharedState.map { s ->
        s?.capsuleEntries.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    fun observeNotifications(): Flow<List<NotificationItem>> =
        combine(accountStore.currentSessionUidFlow, sharedState) { uid, s ->
            s?.notifications.orEmpty()
                .filter { it.userId == uid }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeBookmarks(): Flow<List<BookmarkItem>> =
        combine(accountStore.currentSessionUidFlow, sharedState) { uid, s ->
            s?.bookmarks.orEmpty()
                .filter { it.userId == uid }
                .sortedByDescending { it.createdAt?.seconds ?: 0L }
        }

    fun observeAppreciations(isTeacher: Boolean): Flow<List<AppreciationNote>> =
        combine(accountStore.currentSessionUidFlow, sharedState) { uid, s ->
            val all = s?.appreciations.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
            if (isTeacher) all else all.filter { it.approved || it.authorUid == uid }
        }

    fun observeTeacherCodes(): Flow<List<TeacherCodeDoc>> = accountStore.teacherCodesFlow

    fun observeRojRockstars(): Flow<List<RojRockstar>> = sharedState.map { s ->
        s?.rojRockstars.orEmpty().sortedByDescending { it.createdAt?.seconds ?: 0L }
    }

    fun observeChatGroups(): Flow<List<ChatGroup>> =
        combine(accountStore.currentSessionUidFlow, sharedState) { uid, s ->
            val list = s?.chatGroups.orEmpty()
            val withDefault = if (list.isEmpty()) {
                listOf(defaultClassGroup())
            } else list
            withDefault.filter { g ->
                g.isDefaultClassGroup || uid == null || g.memberUids.isEmpty() ||
                    uid in g.memberUids || g.createdByUid == uid
            }.sortedWith(
                compareByDescending<ChatGroup> { it.isDefaultClassGroup }
                    .thenByDescending { it.lastMessageAtMs.coerceAtLeast(it.createdAtMs) }
            )
        }

    fun observeChatMessages(groupId: String): Flow<List<ChatMessage>> = sharedState.map { s ->
        s?.chatMessages.orEmpty()
            .filter { it.groupId == groupId }
            .sortedBy { it.createdAtMs }
    }

    private fun defaultClassGroup(): ChatGroup = ChatGroup(
        id = "class_7_rose_main",
        name = "Class 7 – Rose Lounge",
        description = "Our official classroom hangout for notes, photos, voice clips, polls & fun!",
        emoji = "🌹",
        themeKey = "rose",
        isDefaultClassGroup = true,
        lastMessagePreview = "Say hi or share a note!",
        lastMessageAtMs = 0L,
        createdAtMs = 1L
    )

    // ---- Profile & Account Mutations ----

    suspend fun registerStudent(
        fullName: String,
        dob: String,
        favouriteSubject: String,
        hobbies: String,
        consentAccepted: Boolean
    ): Result<Unit> = runCatching {
        val acc = requireAccount()
        val cleanName = fullName.trim()
        require(cleanName.length >= 2) { "Full name must be at least 2 characters." }
        require(consentAccepted) { "Please accept the kindness pledge to join Class 7 – Rose." }
        accountStore.updateAccountName(acc.userId, cleanName)
        val ts = nowTs()
        val profile = UserProfile(
            id = acc.userId,
            userId = acc.userId,
            displayName = cleanName,
            role = "student",
            classId = CLASS_ID_ROSE,
            favouriteSubject = favouriteSubject.trim(),
            hobbies = hobbies.trim(),
            createdAt = ts,
            updatedAt = ts
        )
        val priv = UserPrivateInfo(
            id = "info",
            userId = acc.userId,
            dob = dob.trim(),
            email = acc.email,
            consentAccepted = true,
            createdAt = ts,
            updatedAt = ts
        )
        updateState { s ->
            s.copy(
                profiles = s.profiles.filterNot { it.userId == acc.userId } + profile,
                privateInfos = s.privateInfos.filterNot { it.userId == acc.userId } + priv
            )
        }
    }

    suspend fun registerTeacher(teacherName: String, secretCode: String, dob: String = ""): Result<Unit> = runCatching {
        val acc = requireAccount()
        val cleanName = teacherName.trim()
        val cleanDob = dob.trim().ifBlank { acc.dob }
        require(cleanName.length >= 2) { "Teacher name must be at least 2 characters." }
        accountStore.updateAccountName(acc.userId, cleanName)
        if (cleanDob.isNotBlank()) accountStore.updateAccountDob(acc.userId, cleanDob)
        val ts = nowTs()
        val profile = UserProfile(
            id = acc.userId,
            userId = acc.userId,
            displayName = cleanName,
            role = "teacher",
            classId = CLASS_ID_ROSE,
            createdAt = ts,
            updatedAt = ts
        )
        val priv = UserPrivateInfo(
            id = "info",
            userId = acc.userId,
            dob = cleanDob,
            email = acc.email,
            consentAccepted = true,
            createdAt = ts,
            updatedAt = ts
        )
        updateState { s ->
            s.copy(
                profiles = s.profiles.filterNot { it.userId == acc.userId } + profile,
                privateInfos = s.privateInfos.filterNot { it.userId == acc.userId } + priv
            )
        }
    }

    suspend fun updateProfile(
        displayName: String,
        favouriteSubject: String,
        hobbies: String,
        photoData: String? = null,
        nickname: String? = null,
        bio: String? = null,
        statusTag: String? = null,
        mascotMood: String? = null,
        avatarFrame: String? = null,
        profileTheme: String? = null,
        showBirthdayBanner: Boolean? = null
    ): Result<Unit> = runCatching {
        val acc = requireAccount()
        val cleanName = displayName.trim().ifBlank { acc.displayName }
        accountStore.updateAccountName(acc.userId, cleanName)
        updateState { s ->
            val existing = s.profiles.firstOrNull { it.userId == acc.userId }
            val updated = UserProfile(
                id = acc.userId,
                userId = acc.userId,
                displayName = cleanName,
                role = acc.role,
                classId = CLASS_ID_ROSE,
                photoData = photoData ?: existing?.photoData.orEmpty(),
                favouriteSubject = favouriteSubject.trim(),
                hobbies = hobbies.trim(),
                nickname = (nickname ?: existing?.nickname.orEmpty()).trim(),
                bio = (bio ?: existing?.bio.orEmpty()).trim(),
                statusTag = (statusTag ?: existing?.statusTag.orEmpty()).trim(),
                mascotMood = (mascotMood ?: existing?.mascotMood.orEmpty()).ifBlank { "happy" },
                avatarFrame = (avatarFrame ?: existing?.avatarFrame.orEmpty()).ifBlank { "rose" },
                profileTheme = (profileTheme ?: existing?.profileTheme.orEmpty()).ifBlank { "rose" },
                showBirthdayBanner = showBirthdayBanner ?: existing?.showBirthdayBanner ?: true,
                createdAt = existing?.createdAt ?: nowTs(),
                updatedAt = nowTs()
            )
            s.copy(profiles = s.profiles.filterNot { it.userId == acc.userId } + updated)
        }
    }

    suspend fun deleteMyAccountData(): Result<Unit> = runCatching {
        val acc = requireAccount()
        updateState { s ->
            s.copy(
                profiles = s.profiles.filterNot { it.userId == acc.userId },
                privateInfos = s.privateInfos.filterNot { it.userId == acc.userId },
                notifications = s.notifications.filterNot { it.userId == acc.userId },
                bookmarks = s.bookmarks.filterNot { it.userId == acc.userId }
            )
        }
        accountStore.deleteAccount(acc.userId)
    }

    // ---- Teacher Secret Codes ----

    suspend fun createTeacherCode(label: String, rawCode: String): Result<Unit> {
        val acc = accountStore.getCurrentAccount()
            ?: return Result.failure(IllegalStateException("Please log in first."))
        return accountStore.createTeacherCode(label, rawCode, acc.displayName)
    }

    suspend fun toggleTeacherCode(codeHash: String, label: String, active: Boolean): Result<Unit> =
        accountStore.toggleTeacherCode(codeHash, label, active)

    suspend fun deleteTeacherCode(codeHash: String): Result<Unit> =
        accountStore.deleteTeacherCode(codeHash)

    // ---- Content Publishing ----

    suspend fun publishAnnouncement(
        author: UserProfile,
        title: String,
        body: String,
        category: String,
        pinned: Boolean,
        mentionedUids: List<String>,
        hashtags: List<String>
    ): Result<Unit> = runCatching {
        require(author.role == "teacher") { "Only teachers can publish announcements." }
        val id = newId()
        val ts = nowTs()
        val ann = Announcement(
            id = id,
            authorUid = author.userId,
            authorName = author.displayName,
            authorPhoto = author.photoData,
            title = title.trim(),
            body = body.trim(),
            category = category,
            pinned = pinned,
            mentionedUids = mentionedUids,
            hashtags = hashtags.map { it.lowercase(Locale.ROOT).removePrefix("#") }.distinct(),
            createdAt = ts,
            updatedAt = ts
        )
        val notifs = mentionedUids.distinct().map { uid ->
            NotificationItem(
                id = newId(),
                userId = uid,
                title = "New Class Update",
                body = "${author.displayName} mentioned you in: ${ann.title}",
                category = "announcement",
                targetId = id,
                createdAt = ts
            )
        }
        updateState { s ->
            s.copy(
                announcements = listOf(ann) + s.announcements,
                notifications = notifs + s.notifications
            )
        }
    }

    suspend fun deleteAnnouncement(id: String): Result<Unit> = runCatching {
        updateState { s -> s.copy(announcements = s.announcements.filterNot { it.id == id }) }
    }

    suspend fun publishMemory(
        author: UserProfile,
        caption: String,
        album: String,
        category: String,
        location: String,
        eventDate: String,
        mediaData: String?,
        mentionedUids: List<String>,
        hashtags: List<String>
    ): Result<Unit> = runCatching {
        val id = newId()
        val ts = nowTs()
        val mem = Memory(
            id = id,
            authorUid = author.userId,
            authorName = author.displayName,
            authorPhoto = author.photoData,
            caption = caption.trim(),
            album = album.trim().ifBlank { "Class Moments" },
            category = category,
            location = location.trim(),
            eventDate = eventDate,
            mediaData = mediaData.orEmpty(),
            mentionedUids = mentionedUids,
            hashtags = hashtags.map { it.lowercase(Locale.ROOT).removePrefix("#") }.distinct(),
            createdAt = ts,
            updatedAt = ts
        )
        updateState { s -> s.copy(memories = listOf(mem) + s.memories) }
    }

    suspend fun deleteMemory(id: String): Result<Unit> = runCatching {
        updateState { s -> s.copy(memories = s.memories.filterNot { it.id == id }) }
    }

    suspend fun submitMemoryForApproval(
        user: UserProfile,
        caption: String,
        category: String,
        mediaData: String?
    ): Result<Unit> = runCatching {
        val sub = MemorySubmission(
            id = newId(),
            submitterUid = user.userId,
            submitterName = user.displayName,
            submitterPhoto = user.photoData,
            caption = caption.trim(),
            category = category,
            mediaData = mediaData.orEmpty(),
            status = "pending",
            createdAt = nowTs(),
            updatedAt = nowTs()
        )
        updateState { s -> s.copy(submissions = listOf(sub) + s.submissions) }
    }

    suspend fun reviewMemorySubmission(
        teacher: UserProfile,
        submission: MemorySubmission,
        approve: Boolean
    ): Result<Unit> = runCatching {
        val ts = nowTs()
        updateState { s ->
            val updatedSubs = s.submissions.map {
                if (it.id == submission.id) it.copy(status = if (approve) "approved" else "declined", updatedAt = ts)
                else it
            }
            val newMem = if (approve) {
                listOf(
                    Memory(
                        id = newId(),
                        authorUid = teacher.userId,
                        authorName = "${teacher.displayName} (Shared by ${submission.submitterName})",
                        authorPhoto = teacher.photoData,
                        caption = submission.caption,
                        album = "Student Submissions",
                        category = submission.category,
                        mediaData = submission.mediaData,
                        hashtags = listOf("class7rose", "memories"),
                        createdAt = ts,
                        updatedAt = ts
                    )
                )
            } else emptyList()
            val notif = NotificationItem(
                id = newId(),
                userId = submission.submitterUid,
                title = if (approve) "Memory Approved!" else "Memory Update",
                body = if (approve) "Your photo memory is now live in the scrapbook!" else "Your memory submission was not published.",
                category = "memory",
                targetId = submission.id,
                createdAt = ts
            )
            s.copy(
                submissions = updatedSubs,
                memories = newMem + s.memories,
                notifications = listOf(notif) + s.notifications
            )
        }
    }

    suspend fun publishSpotlight(
        author: UserProfile,
        achievementType: String,
        achievementTitle: String,
        message: String,
        weekLabel: String,
        mentionedStudents: List<ClassRosterEntry>,
        hashtags: List<String>,
        mediaData: String?
    ): Result<Unit> = runCatching {
        val id = newId()
        val ts = nowTs()
        val sp = Spotlight(
            id = id,
            authorUid = author.userId,
            authorName = author.displayName,
            achievementType = achievementType,
            achievementTitle = achievementTitle.trim(),
            message = message.trim(),
            weekLabel = weekLabel.trim().ifBlank { HashUtils.currentWeekLabel() },
            mentionedUids = mentionedStudents.map { it.userId },
            mentionedNames = mentionedStudents.map { it.displayName },
            hashtags = hashtags.map { it.lowercase(Locale.ROOT).removePrefix("#") }.distinct(),
            mediaData = mediaData.orEmpty(),
            createdAt = ts,
            updatedAt = ts
        )
        val notifs = mentionedStudents.map { st ->
            NotificationItem(
                id = newId(),
                userId = st.userId,
                title = "You're in Rose Spotlight!",
                body = "${author.displayName} celebrated you as $achievementType!",
                category = "spotlight",
                targetId = id,
                createdAt = ts
            )
        }
        updateState { s ->
            s.copy(
                spotlights = listOf(sp) + s.spotlights,
                notifications = notifs + s.notifications
            )
        }
    }

    suspend fun deleteSpotlight(id: String): Result<Unit> = runCatching {
        updateState { s -> s.copy(spotlights = s.spotlights.filterNot { it.id == id }) }
    }

    suspend fun publishReport(
        teacher: UserProfile,
        student: ClassRosterEntry,
        monthLabel: String,
        weeklyAchievements: String,
        academicProgress: String,
        participation: String,
        creativity: String,
        positiveQualities: String,
        areasToImprove: String,
        teacherMessage: String,
        shared: Boolean
    ): Result<Unit> = runCatching {
        val id = newId()
        val ts = nowTs()
        val report = MonthlyReport(
            id = id,
            studentUid = student.userId,
            studentName = student.displayName,
            studentPhoto = student.photoData,
            teacherUid = teacher.userId,
            teacherName = teacher.displayName,
            monthLabel = monthLabel.trim(),
            weeklyAchievements = weeklyAchievements.trim(),
            academicProgress = academicProgress.trim(),
            participation = participation.trim(),
            creativity = creativity.trim(),
            positiveQualities = positiveQualities.trim(),
            areasToImprove = areasToImprove.trim(),
            teacherMessage = teacherMessage.trim(),
            shared = shared,
            createdAt = ts,
            updatedAt = ts
        )
        val notif = if (shared) listOf(
            NotificationItem(
                id = newId(),
                userId = student.userId,
                title = "Monthly Report Card Ready!",
                body = "${teacher.displayName} shared your $monthLabel certificate!",
                category = "report",
                targetId = id,
                createdAt = ts
            )
        ) else emptyList()
        updateState { s ->
            s.copy(reports = listOf(report) + s.reports, notifications = notif + s.notifications)
        }
    }

    suspend fun deleteReport(id: String): Result<Unit> = runCatching {
        updateState { s -> s.copy(reports = s.reports.filterNot { it.id == id }) }
    }

    suspend fun publishStudyMaterial(
        author: UserProfile,
        subject: String,
        title: String,
        chapter: String,
        description: String,
        resourceType: String,
        resourceUrl: String
    ): Result<Unit> = runCatching {
        val mat = StudyMaterial(
            id = newId(),
            authorUid = author.userId,
            authorName = author.displayName,
            subject = subject,
            title = title.trim(),
            chapter = chapter.trim(),
            description = description.trim(),
            resourceType = resourceType,
            resourceUrl = resourceUrl.trim(),
            createdAt = nowTs(),
            updatedAt = nowTs()
        )
        updateState { s -> s.copy(studyMaterials = listOf(mat) + s.studyMaterials) }
    }

    suspend fun deleteStudyMaterial(id: String): Result<Unit> = runCatching {
        updateState { s -> s.copy(studyMaterials = s.studyMaterials.filterNot { it.id == id }) }
    }

    suspend fun createEvent(
        title: String,
        description: String,
        category: String,
        eventDateEpochMs: Long
    ): Result<Unit> = runCatching {
        val acc = requireAccount()
        val ev = ClassEvent(
            id = newId(),
            authorUid = acc.userId,
            title = title.trim(),
            description = description.trim(),
            category = category,
            eventDateEpochMs = eventDateEpochMs,
            createdAt = nowTs(),
            updatedAt = nowTs()
        )
        updateState { s -> s.copy(events = s.events + ev) }
    }

    suspend fun deleteEvent(id: String): Result<Unit> = runCatching {
        updateState { s -> s.copy(events = s.events.filterNot { it.id == id }) }
    }

    suspend fun publishFunItem(
        author: UserProfile,
        kind: String,
        prompt: String,
        options: List<String>,
        answerHint: String
    ): Result<Unit> = runCatching {
        val item = FunItem(
            id = newId(),
            authorUid = author.userId,
            authorName = author.displayName,
            kind = kind,
            prompt = prompt.trim(),
            options = options,
            answerHint = answerHint.trim(),
            createdAt = nowTs(),
            updatedAt = nowTs()
        )
        updateState { s -> s.copy(funItems = listOf(item) + s.funItems) }
    }

    suspend fun submitFunResponse(itemId: String, option: String): Result<Unit> = runCatching {
        val acc = requireAccount()
        val resp = FunResponse(id = "${itemId}_${acc.userId}", userId = acc.userId, selectedOption = option, createdAt = nowTs())
        updateState { s ->
            s.copy(funResponses = s.funResponses.filterNot { it.id == resp.id } + resp)
        }
    }

    suspend fun deleteFunItem(id: String): Result<Unit> = runCatching {
        updateState { s ->
            s.copy(
                funItems = s.funItems.filterNot { it.id == id },
                funResponses = s.funResponses.filterNot { it.id.startsWith("${id}_") }
            )
        }
    }

    suspend fun publishRojRockstar(
        author: UserProfile,
        studentNames: List<String>,
        badgeTitle: String,
        reason: String
    ): Result<Unit> = runCatching {
        val cleanNames = studentNames.map { it.trim() }.filter { it.isNotBlank() }.distinct()
        require(cleanNames.isNotEmpty()) { "Please enter at least one daily star student name!" }
        val ts = nowTs()
        val id = newId()
        val dateLabel = java.text.SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date())
        val star = RojRockstar(
            id = id,
            dateLabel = dateLabel,
            studentNames = cleanNames,
            badgeTitle = badgeTitle.ifBlank { "Roj Rockstar" },
            reason = reason.trim().ifBlank { "Shining bright in Class 7 – Rose today!" },
            authorUid = author.userId,
            authorName = author.displayName,
            createdAt = ts
        )
        val namesLabel = cleanNames.joinToString(", ")
        val notif = NotificationItem(
            id = newId(),
            userId = author.userId,
            title = "Roj Rockstar: $namesLabel!",
            body = "${badgeTitle.ifBlank { "Daily Star" }} — ${star.reason}",
            category = "rockstar",
            targetId = id,
            createdAt = ts
        )
        updateState { s ->
            s.copy(
                rojRockstars = listOf(star) + s.rojRockstars,
                notifications = listOf(notif) + s.notifications
            )
        }
        RoseVerseNotificationHelper.showNotification(
            appContext,
            title = "Roj Rockstar! $namesLabel",
            body = "${badgeTitle.ifBlank { "Daily Star" }} — ${star.reason}"
        )
    }

    suspend fun deleteRojRockstar(id: String): Result<Unit> = runCatching {
        updateState { s -> s.copy(rojRockstars = s.rojRockstars.filterNot { it.id == id }) }
    }

    suspend fun pushSystemAndInAppNotification(userId: String, title: String, body: String, category: String = "general"): Result<Unit> = runCatching {
        val notif = NotificationItem(
            id = newId(),
            userId = userId,
            title = title,
            body = body,
            category = category,
            createdAt = nowTs()
        )
        updateState { s -> s.copy(notifications = listOf(notif) + s.notifications) }
        RoseVerseNotificationHelper.showNotification(appContext, title = title, body = body)
    }

    suspend fun saveTimeCapsuleConfig(title: String, openingEpochMs: Long): Result<Unit> = runCatching {
        val acc = requireAccount()
        val cfg = TimeCapsuleConfig(
            id = TIME_CAPSULE_DOC_ID,
            title = title.trim().ifBlank { "Letters to Our Future Selves" },
            openingEpochMs = openingEpochMs,
            updatedBy = acc.displayName,
            updatedAt = nowTs()
        )
        updateState { s -> s.copy(capsuleConfig = cfg) }
    }

    suspend fun addTimeCapsuleEntry(user: UserProfile, wishTitle: String, message: String): Result<Unit> = runCatching {
        val entry = TimeCapsuleEntry(
            id = newId(),
            authorUid = user.userId,
            authorName = user.displayName,
            authorRole = user.role,
            wishTitle = wishTitle.trim(),
            message = message.trim(),
            createdAt = nowTs()
        )
        updateState { s -> s.copy(capsuleEntries = listOf(entry) + s.capsuleEntries) }
    }

    suspend fun toggleReaction(collection: String, targetId: String): Result<Unit> = runCatching {
        val uid = accountStore.getCurrentAccount()?.userId ?: "anon"
        updateState { s ->
            when (collection) {
                "announcements" -> s.copy(announcements = s.announcements.map {
                    if (it.id == targetId) it.copy(reactionCount = it.reactionCount + 1) else it
                })
                "memories" -> s.copy(memories = s.memories.map {
                    if (it.id == targetId) {
                        val liked = uid in it.likedByUids
                        val nextUids = if (liked) it.likedByUids - uid else it.likedByUids + uid
                        val nextCount = (if (liked) it.reactionCount - 1L else it.reactionCount + 1L).coerceAtLeast(0L)
                        it.copy(likedByUids = nextUids, reactionCount = nextCount)
                    } else it
                })
                "spotlights" -> s.copy(spotlights = s.spotlights.map {
                    if (it.id == targetId) it.copy(reactionCount = it.reactionCount + 1) else it
                })
                "funItems" -> s.copy(funItems = s.funItems.map {
                    if (it.id == targetId) {
                        val liked = uid in it.likedByUids
                        val nextUids = if (liked) it.likedByUids - uid else it.likedByUids + uid
                        val nextCount = (if (liked) it.reactionCount - 1L else it.reactionCount + 1L).coerceAtLeast(0L)
                        it.copy(likedByUids = nextUids, reactionCount = nextCount)
                    } else it
                })
                "appreciations" -> s.copy(appreciations = s.appreciations.map {
                    if (it.id == targetId) {
                        val liked = uid in it.likedByUids
                        val nextUids = if (liked) it.likedByUids - uid else it.likedByUids + uid
                        val nextCount = (if (liked) it.reactionCount - 1L else it.reactionCount + 1L).coerceAtLeast(0L)
                        it.copy(likedByUids = nextUids, reactionCount = nextCount)
                    } else it
                })
                "rojRockstars" -> s.copy(rojRockstars = s.rojRockstars.map {
                    if (it.id == targetId) {
                        val liked = uid in it.likedByUids
                        val nextUids = if (liked) it.likedByUids - uid else it.likedByUids + uid
                        val nextCount = (if (liked) it.reactionCount - 1L else it.reactionCount + 1L).coerceAtLeast(0L)
                        it.copy(likedByUids = nextUids, reactionCount = nextCount)
                    } else it
                })
                else -> s
            }
        }
    }

    suspend fun toggleBookmark(targetType: String, targetId: String, title: String): Result<Boolean> = runCatching {
        val acc = requireAccount()
        var savedNow = false
        updateState { s ->
            val existing = s.bookmarks.firstOrNull {
                it.userId == acc.userId && it.targetType == targetType && it.targetId == targetId
            }
            if (existing != null) {
                savedNow = false
                s.copy(bookmarks = s.bookmarks.filterNot { it.id == existing.id })
            } else {
                savedNow = true
                val b = BookmarkItem(id = newId(), userId = acc.userId, targetType = targetType, targetId = targetId, title = title, createdAt = nowTs())
                s.copy(bookmarks = listOf(b) + s.bookmarks)
            }
        }
        savedNow
    }

    suspend fun markNotificationRead(notifId: String): Result<Unit> = runCatching {
        updateState { s ->
            s.copy(notifications = s.notifications.map { if (it.id == notifId) it.copy(read = true) else it })
        }
    }

    suspend fun markAllNotificationsRead(items: List<NotificationItem>): Result<Unit> = runCatching {
        val ids = items.map { it.id }.toSet()
        updateState { s ->
            s.copy(notifications = s.notifications.map { if (it.id in ids) it.copy(read = true) else it })
        }
    }

    suspend fun submitAppreciation(user: UserProfile, recipientName: String, message: String): Result<Unit> = runCatching {
        val note = AppreciationNote(
            id = newId(),
            authorUid = user.userId,
            authorName = user.displayName,
            recipientName = recipientName.trim(),
            message = message.trim(),
            approved = user.role == "teacher",
            createdAt = nowTs()
        )
        updateState { s -> s.copy(appreciations = listOf(note) + s.appreciations) }
    }

    suspend fun approveAppreciation(id: String): Result<Unit> = runCatching {
        updateState { s ->
            s.copy(appreciations = s.appreciations.map { if (it.id == id) it.copy(approved = true) else it })
        }
    }

    suspend fun deleteAppreciation(id: String): Result<Unit> = runCatching {
        updateState { s ->
            s.copy(appreciations = s.appreciations.filterNot { it.id == id })
        }
    }

    suspend fun submitModerationReport(targetType: String, targetId: String, reason: String): Result<Unit> = runCatching {
        updateState { s ->
            s.copy(safetyReports = s.safetyReports + "$targetType:$targetId:$reason")
        }
    }

    // ---- RoseVerse Chat Groups, Media, Reactions, Delete & Polls ----

    private fun saveChatMediaBytes(displayName: String, bytes: ByteArray): String {
        val dir = File(appContext.filesDir, "chat_media").apply { mkdirs() }
        val ext = displayName.substringAfterLast('.', "").filter { it.isLetterOrDigit() }.take(8)
        val fileName = if (ext.isNotBlank()) "msg_${newId()}.$ext" else "msg_${newId()}.bin"
        val out = File(dir, fileName)
        out.writeBytes(bytes)
        return out.absolutePath
    }

    suspend fun saveChatGroup(
        groupId: String?,
        name: String,
        description: String,
        emoji: String,
        themeKey: String,
        iconData: String?,
        memberUids: List<String>,
        author: UserProfile
    ): Result<String> = runCatching {
        val cleanName = name.trim()
        require(cleanName.length >= 2) { "Group name must be at least 2 characters." }
        val id = groupId?.takeIf { it.isNotBlank() } ?: newId()
        val now = System.currentTimeMillis()
        updateState { s ->
            val currentList = if (s.chatGroups.isEmpty()) listOf(defaultClassGroup()) else s.chatGroups
            val existing = currentList.firstOrNull { it.id == id }
            val updatedMembers = (memberUids + author.userId).distinct()
            val savedGroup = if (existing != null) {
                existing.copy(
                    name = cleanName,
                    description = description.trim(),
                    emoji = emoji.ifBlank { existing.emoji },
                    themeKey = themeKey.ifBlank { existing.themeKey },
                    iconData = iconData ?: existing.iconData,
                    memberUids = if (existing.isDefaultClassGroup) emptyList() else updatedMembers
                )
            } else {
                ChatGroup(
                    id = id,
                    name = cleanName,
                    description = description.trim(),
                    emoji = emoji.ifBlank { "✨" },
                    themeKey = themeKey.ifBlank { "cosmic" },
                    iconData = iconData.orEmpty(),
                    memberUids = updatedMembers,
                    createdByUid = author.userId,
                    createdByName = author.displayName,
                    isDefaultClassGroup = false,
                    lastMessagePreview = "Group created!",
                    lastMessageAtMs = now,
                    createdAtMs = now
                )
            }
            val nextGroups = if (existing != null) {
                currentList.map { if (it.id == id) savedGroup else it }
            } else {
                currentList + savedGroup
            }
            s.copy(chatGroups = nextGroups)
        }
        id
    }

    suspend fun deleteChatGroup(groupId: String): Result<Unit> = runCatching {
        if (groupId == "class_7_rose_main") return@runCatching
        updateState { s ->
            s.copy(
                chatGroups = s.chatGroups.filterNot { it.id == groupId },
                chatMessages = s.chatMessages.filterNot { it.groupId == groupId }
            )
        }
    }

    suspend fun sendChatMessage(
        groupId: String,
        author: UserProfile,
        kind: String,
        text: String,
        attachmentName: String = "",
        attachmentMime: String = "",
        attachmentBytes: ByteArray? = null,
        attachmentSizeLabel: String = "",
        isWhisper: Boolean = false,
        whisperTargetUid: String = "",
        whisperTargetName: String = "",
        specialEffect: String = ""
    ): Result<Unit> = runCatching {
        val cleanText = text.trim()
        require(cleanText.isNotEmpty() || attachmentBytes != null || specialEffect.isNotBlank()) { "Write a message or attach a file." }
        val savedPath = if (attachmentBytes != null) {
            withContext(Dispatchers.IO) { saveChatMediaBytes(attachmentName.ifBlank { "file" }, attachmentBytes) }
        } else ""
        val now = System.currentTimeMillis()
        val msg = ChatMessage(
            id = newId(),
            groupId = groupId,
            senderUid = author.userId,
            senderName = author.displayName,
            senderRole = author.role,
            senderPhoto = author.photoData,
            kind = kind,
            text = cleanText,
            attachmentName = attachmentName,
            attachmentMime = attachmentMime,
            attachmentPath = savedPath,
            attachmentSizeLabel = attachmentSizeLabel,
            isWhisper = isWhisper,
            whisperTargetUid = whisperTargetUid,
            whisperTargetName = whisperTargetName,
            specialEffect = specialEffect,
            createdAtMs = now
        )
        val preview = when {
            isWhisper -> "🔒 Private whisper"
            specialEffect == "roseburst" -> "🌸 Rose petal burst!"
            specialEffect == "crown" -> "👑 Royal shoutout!"
            specialEffect == "confetti" -> "🎉 Party confetti!"
            specialEffect == "magic" -> "✨ Sparkle spell!"
            specialEffect == "sticker" -> cleanText.ifBlank { "Mascot sticker" }
            kind == "image" -> "📷 Photo${if (cleanText.isNotBlank()) ": $cleanText" else ""}"
            kind == "video" -> "🎥 Video${if (cleanText.isNotBlank()) ": $cleanText" else ""}"
            kind == "audio" -> "🎵 Audio${if (cleanText.isNotBlank()) ": $cleanText" else ""}"
            kind == "note" -> "📝 Note: ${cleanText.ifBlank { attachmentName }}"
            else -> cleanText
        }.take(64)

        updateState { s ->
            val baseGroups = if (s.chatGroups.isEmpty()) listOf(defaultClassGroup()) else s.chatGroups
            val nextGroups = baseGroups.map { g ->
                if (g.id == groupId) g.copy(lastMessagePreview = preview, lastMessageAtMs = now) else g
            }
            s.copy(chatGroups = nextGroups, chatMessages = s.chatMessages + msg)
        }
    }

    suspend fun sendChatPoll(
        groupId: String,
        author: UserProfile,
        question: String,
        rawOptions: List<String>
    ): Result<Unit> = runCatching {
        val cleanQ = question.trim()
        val cleanOpts = rawOptions.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(6)
        require(cleanQ.length >= 3) { "Please enter a poll question." }
        require(cleanOpts.size >= 2) { "Add at least 2 poll options." }
        val now = System.currentTimeMillis()
        val pollOpts = cleanOpts.mapIndexed { idx, txt -> ChatPollOption(id = "opt_$idx", text = txt) }
        val msg = ChatMessage(
            id = newId(),
            groupId = groupId,
            senderUid = author.userId,
            senderName = author.displayName,
            senderRole = author.role,
            senderPhoto = author.photoData,
            kind = "poll",
            text = cleanQ,
            pollQuestion = cleanQ,
            pollOptions = pollOpts,
            createdAtMs = now
        )
        updateState { s ->
            val baseGroups = if (s.chatGroups.isEmpty()) listOf(defaultClassGroup()) else s.chatGroups
            val nextGroups = baseGroups.map { g ->
                if (g.id == groupId) g.copy(lastMessagePreview = "📊 Poll: ${cleanQ.take(44)}", lastMessageAtMs = now) else g
            }
            s.copy(chatGroups = nextGroups, chatMessages = s.chatMessages + msg)
        }
    }

    suspend fun voteChatPoll(messageId: String, optionId: String, userId: String): Result<Unit> = runCatching {
        updateState { s ->
            s.copy(
                chatMessages = s.chatMessages.map { msg ->
                    if (msg.id != messageId || msg.deleted || msg.kind != "poll") msg
                    else {
                        val updatedOpts = msg.pollOptions.map { opt ->
                            val without = opt.voterUids - userId
                            if (opt.id == optionId) {
                                if (userId in opt.voterUids) opt.copy(voterUids = without)
                                else opt.copy(voterUids = without + userId)
                            } else opt.copy(voterUids = without)
                        }
                        msg.copy(pollOptions = updatedOpts)
                    }
                }
            )
        }
    }

    suspend fun toggleChatReaction(messageId: String, emoji: String, userId: String): Result<Unit> = runCatching {
        updateState { s ->
            s.copy(
                chatMessages = s.chatMessages.map { msg ->
                    if (msg.id != messageId || msg.deleted) msg
                    else {
                        val next = msg.reactions.toMutableMap()
                        val existing = next[emoji].orEmpty()
                        val updated = if (userId in existing) existing - userId else existing + userId
                        if (updated.isEmpty()) next.remove(emoji) else next[emoji] = updated
                        msg.copy(reactions = next)
                    }
                }
            )
        }
    }

    suspend fun deleteChatMessage(messageId: String): Result<Unit> = runCatching {
        var fileToDelete: String? = null
        updateState { s ->
            s.copy(
                chatMessages = s.chatMessages.map { msg ->
                    if (msg.id == messageId) {
                        fileToDelete = msg.attachmentPath.takeIf { it.isNotBlank() }
                        msg.copy(
                            deleted = true,
                            text = "This message was deleted",
                            attachmentName = "",
                            attachmentMime = "",
                            attachmentPath = "",
                            attachmentSizeLabel = "",
                            reactions = emptyMap(),
                            pollOptions = emptyList()
                        )
                    } else msg
                }
            )
        }
        fileToDelete?.let { path -> runCatching { File(path).delete() } }
    }

    // ---- Lightweight JSON Serialization ----

    private fun tsToMs(ts: Timestamp?): Long = ts?.toDate()?.time ?: System.currentTimeMillis()
    private fun msToTs(ms: Long): Timestamp = Timestamp(Date(ms))
    private fun List<String>.toJsonArr(): JSONArray = JSONArray().apply { forEach { put(it) } }
    private fun JSONArray?.toStrList(): List<String> =
        if (this == null) emptyList() else List(length()) { optString(it) }

    private fun encodeSnapshot(s: LocalClassroomSnapshot): String = JSONObject().apply {
        put("profiles", JSONArray().apply {
            s.profiles.forEach { p -> put(JSONObject().apply {
                put("userId", p.userId); put("displayName", p.displayName); put("role", p.role)
                put("photoData", p.photoData); put("favouriteSubject", p.favouriteSubject)
                put("hobbies", p.hobbies); put("nickname", p.nickname); put("bio", p.bio)
                put("statusTag", p.statusTag); put("mascotMood", p.mascotMood)
                put("avatarFrame", p.avatarFrame); put("profileTheme", p.profileTheme)
                put("showBirthdayBanner", p.showBirthdayBanner)
                put("createdAt", tsToMs(p.createdAt))
            }) }
        })
        put("announcements", JSONArray().apply {
            s.announcements.forEach { a -> put(JSONObject().apply {
                put("id", a.id); put("authorUid", a.authorUid); put("authorName", a.authorName)
                put("authorPhoto", a.authorPhoto); put("title", a.title); put("body", a.body)
                put("category", a.category); put("pinned", a.pinned)
                put("mentionedUids", a.mentionedUids.toJsonArr()); put("hashtags", a.hashtags.toJsonArr())
                put("reactionCount", a.reactionCount); put("createdAt", tsToMs(a.createdAt))
            }) }
        })
        put("memories", JSONArray().apply {
            s.memories.forEach { m -> put(JSONObject().apply {
                put("id", m.id); put("authorUid", m.authorUid); put("authorName", m.authorName)
                put("authorPhoto", m.authorPhoto); put("caption", m.caption); put("album", m.album)
                put("category", m.category); put("location", m.location); put("eventDate", m.eventDate)
                put("mediaData", m.mediaData); put("mentionedUids", m.mentionedUids.toJsonArr())
                put("hashtags", m.hashtags.toJsonArr()); put("reactionCount", m.reactionCount)
                put("likedByUids", m.likedByUids.toJsonArr())
                put("createdAt", tsToMs(m.createdAt))
            }) }
        })
        put("submissions", JSONArray().apply {
            s.submissions.forEach { m -> put(JSONObject().apply {
                put("id", m.id); put("submitterUid", m.submitterUid); put("submitterName", m.submitterName)
                put("submitterPhoto", m.submitterPhoto); put("caption", m.caption)
                put("category", m.category); put("mediaData", m.mediaData); put("status", m.status)
                put("createdAt", tsToMs(m.createdAt))
            }) }
        })
        put("spotlights", JSONArray().apply {
            s.spotlights.forEach { sp -> put(JSONObject().apply {
                put("id", sp.id); put("authorUid", sp.authorUid); put("authorName", sp.authorName)
                put("achievementType", sp.achievementType); put("achievementTitle", sp.achievementTitle)
                put("message", sp.message); put("weekLabel", sp.weekLabel)
                put("mentionedUids", sp.mentionedUids.toJsonArr()); put("mentionedNames", sp.mentionedNames.toJsonArr())
                put("hashtags", sp.hashtags.toJsonArr()); put("mediaData", sp.mediaData)
                put("reactionCount", sp.reactionCount); put("createdAt", tsToMs(sp.createdAt))
            }) }
        })
        put("reports", JSONArray().apply {
            s.reports.forEach { r -> put(JSONObject().apply {
                put("id", r.id); put("studentUid", r.studentUid); put("studentName", r.studentName)
                put("studentPhoto", r.studentPhoto); put("teacherUid", r.teacherUid); put("teacherName", r.teacherName)
                put("monthLabel", r.monthLabel); put("weeklyAchievements", r.weeklyAchievements)
                put("academicProgress", r.academicProgress); put("participation", r.participation)
                put("creativity", r.creativity); put("positiveQualities", r.positiveQualities)
                put("areasToImprove", r.areasToImprove); put("teacherMessage", r.teacherMessage)
                put("shared", r.shared); put("createdAt", tsToMs(r.createdAt))
            }) }
        })
        put("study", JSONArray().apply {
            s.studyMaterials.forEach { m -> put(JSONObject().apply {
                put("id", m.id); put("authorUid", m.authorUid); put("authorName", m.authorName)
                put("subject", m.subject); put("title", m.title); put("chapter", m.chapter)
                put("description", m.description); put("resourceType", m.resourceType)
                put("resourceUrl", m.resourceUrl); put("createdAt", tsToMs(m.createdAt))
            }) }
        })
        put("events", JSONArray().apply {
            s.events.forEach { e -> put(JSONObject().apply {
                put("id", e.id); put("authorUid", e.authorUid); put("title", e.title)
                put("description", e.description); put("category", e.category)
                put("eventDateEpochMs", e.eventDateEpochMs); put("createdAt", tsToMs(e.createdAt))
            }) }
        })
        put("funItems", JSONArray().apply {
            s.funItems.forEach { f -> put(JSONObject().apply {
                put("id", f.id); put("authorUid", f.authorUid); put("authorName", f.authorName)
                put("kind", f.kind); put("prompt", f.prompt); put("options", f.options.toJsonArr())
                put("answerHint", f.answerHint)
                put("reactionCount", f.reactionCount); put("likedByUids", f.likedByUids.toJsonArr())
                put("createdAt", tsToMs(f.createdAt))
            }) }
        })
        s.capsuleConfig?.let { c ->
            put("capsuleConfig", JSONObject().apply {
                put("title", c.title); put("openingEpochMs", c.openingEpochMs); put("updatedBy", c.updatedBy)
            })
        }
        put("capsuleEntries", JSONArray().apply {
            s.capsuleEntries.forEach { e -> put(JSONObject().apply {
                put("id", e.id); put("authorUid", e.authorUid); put("authorName", e.authorName)
                put("authorRole", e.authorRole); put("wishTitle", e.wishTitle)
                put("message", e.message); put("createdAt", tsToMs(e.createdAt))
            }) }
        })
        put("notifications", JSONArray().apply {
            s.notifications.forEach { n -> put(JSONObject().apply {
                put("id", n.id); put("userId", n.userId); put("title", n.title)
                put("body", n.body); put("category", n.category); put("targetId", n.targetId)
                put("read", n.read); put("createdAt", tsToMs(n.createdAt))
            }) }
        })
        put("bookmarks", JSONArray().apply {
            s.bookmarks.forEach { b -> put(JSONObject().apply {
                put("id", b.id); put("userId", b.userId); put("targetType", b.targetType)
                put("targetId", b.targetId); put("title", b.title); put("createdAt", tsToMs(b.createdAt))
            }) }
        })
        put("appreciations", JSONArray().apply {
            s.appreciations.forEach { a -> put(JSONObject().apply {
                put("id", a.id); put("authorUid", a.authorUid); put("authorName", a.authorName)
                put("recipientName", a.recipientName); put("message", a.message)
                put("approved", a.approved)
                put("reactionCount", a.reactionCount); put("likedByUids", a.likedByUids.toJsonArr())
                put("createdAt", tsToMs(a.createdAt))
            }) }
        })
        put("rojRockstars", JSONArray().apply {
            s.rojRockstars.forEach { r -> put(JSONObject().apply {
                put("id", r.id); put("dateLabel", r.dateLabel)
                put("studentNames", r.studentNames.toJsonArr())
                put("badgeTitle", r.badgeTitle); put("reason", r.reason)
                put("authorUid", r.authorUid); put("authorName", r.authorName)
                put("reactionCount", r.reactionCount); put("likedByUids", r.likedByUids.toJsonArr())
                put("createdAt", tsToMs(r.createdAt))
            }) }
        })
        put("chatGroups", JSONArray().apply {
            s.chatGroups.forEach { g -> put(JSONObject().apply {
                put("id", g.id); put("name", g.name); put("description", g.description)
                put("emoji", g.emoji); put("themeKey", g.themeKey); put("iconData", g.iconData)
                put("memberUids", g.memberUids.toJsonArr())
                put("createdByUid", g.createdByUid); put("createdByName", g.createdByName)
                put("isDefaultClassGroup", g.isDefaultClassGroup)
                put("lastMessagePreview", g.lastMessagePreview)
                put("lastMessageAtMs", g.lastMessageAtMs); put("createdAtMs", g.createdAtMs)
            }) }
        })
        put("chatMessages", JSONArray().apply {
            s.chatMessages.forEach { m -> put(JSONObject().apply {
                put("id", m.id); put("groupId", m.groupId)
                put("senderUid", m.senderUid); put("senderName", m.senderName)
                put("senderRole", m.senderRole); put("senderPhoto", m.senderPhoto)
                put("kind", m.kind); put("text", m.text)
                put("attachmentName", m.attachmentName); put("attachmentMime", m.attachmentMime)
                put("attachmentPath", m.attachmentPath); put("attachmentSizeLabel", m.attachmentSizeLabel)
                put("pollQuestion", m.pollQuestion)
                put("pollOptions", JSONArray().apply {
                    m.pollOptions.forEach { opt -> put(JSONObject().apply {
                        put("id", opt.id); put("text", opt.text)
                        put("voterUids", opt.voterUids.toJsonArr())
                    }) }
                })
                put("reactions", JSONObject().apply {
                    m.reactions.forEach { (emoji, uids) -> put(emoji, uids.toJsonArr()) }
                })
                put("isWhisper", m.isWhisper); put("whisperTargetUid", m.whisperTargetUid)
                put("whisperTargetName", m.whisperTargetName); put("specialEffect", m.specialEffect)
                put("deleted", m.deleted); put("createdAtMs", m.createdAtMs)
            }) }
        })
    }.toString()

    private fun decodeSnapshot(raw: String): LocalClassroomSnapshot {
        val root = JSONObject(raw)
        fun <T> readList(key: String, mapFn: (JSONObject) -> T): List<T> {
            val arr = root.optJSONArray(key) ?: return emptyList()
            return List(arr.length()) { i -> mapFn(arr.getJSONObject(i)) }
        }
        return LocalClassroomSnapshot(
            profiles = readList("profiles") { o ->
                UserProfile(
                    id = o.optString("userId"), userId = o.optString("userId"),
                    displayName = o.optString("displayName"), role = o.optString("role", "student"),
                    photoData = o.optString("photoData"), favouriteSubject = o.optString("favouriteSubject"),
                    hobbies = o.optString("hobbies"), nickname = o.optString("nickname"),
                    bio = o.optString("bio"), statusTag = o.optString("statusTag"),
                    mascotMood = o.optString("mascotMood", "happy").ifBlank { "happy" },
                    avatarFrame = o.optString("avatarFrame", "rose").ifBlank { "rose" },
                    profileTheme = o.optString("profileTheme", "rose").ifBlank { "rose" },
                    showBirthdayBanner = o.optBoolean("showBirthdayBanner", true),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            announcements = readList("announcements") { o ->
                Announcement(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    authorName = o.optString("authorName"), authorPhoto = o.optString("authorPhoto"),
                    title = o.optString("title"), body = o.optString("body"),
                    category = o.optString("category", "General"), pinned = o.optBoolean("pinned"),
                    mentionedUids = o.optJSONArray("mentionedUids").toStrList(),
                    hashtags = o.optJSONArray("hashtags").toStrList(),
                    reactionCount = o.optLong("reactionCount"), createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            memories = readList("memories") { o ->
                Memory(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    authorName = o.optString("authorName"), authorPhoto = o.optString("authorPhoto"),
                    caption = o.optString("caption"), album = o.optString("album"),
                    category = o.optString("category"), location = o.optString("location"),
                    eventDate = o.optString("eventDate"), mediaData = o.optString("mediaData"),
                    mentionedUids = o.optJSONArray("mentionedUids").toStrList(),
                    hashtags = o.optJSONArray("hashtags").toStrList(),
                    reactionCount = o.optLong("reactionCount"),
                    likedByUids = o.optJSONArray("likedByUids").toStrList(),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            submissions = readList("submissions") { o ->
                MemorySubmission(
                    id = o.optString("id"), submitterUid = o.optString("submitterUid"),
                    submitterName = o.optString("submitterName"), submitterPhoto = o.optString("submitterPhoto"),
                    caption = o.optString("caption"), category = o.optString("category"),
                    mediaData = o.optString("mediaData"), status = o.optString("status", "pending"),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            spotlights = readList("spotlights") { o ->
                Spotlight(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    authorName = o.optString("authorName"), achievementType = o.optString("achievementType"),
                    achievementTitle = o.optString("achievementTitle"), message = o.optString("message"),
                    weekLabel = o.optString("weekLabel"),
                    mentionedUids = o.optJSONArray("mentionedUids").toStrList(),
                    mentionedNames = o.optJSONArray("mentionedNames").toStrList(),
                    hashtags = o.optJSONArray("hashtags").toStrList(), mediaData = o.optString("mediaData"),
                    reactionCount = o.optLong("reactionCount"), createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            reports = readList("reports") { o ->
                MonthlyReport(
                    id = o.optString("id"), studentUid = o.optString("studentUid"),
                    studentName = o.optString("studentName"), studentPhoto = o.optString("studentPhoto"),
                    teacherUid = o.optString("teacherUid"), teacherName = o.optString("teacherName"),
                    monthLabel = o.optString("monthLabel"), weeklyAchievements = o.optString("weeklyAchievements"),
                    academicProgress = o.optString("academicProgress"), participation = o.optString("participation"),
                    creativity = o.optString("creativity"), positiveQualities = o.optString("positiveQualities"),
                    areasToImprove = o.optString("areasToImprove"), teacherMessage = o.optString("teacherMessage"),
                    shared = o.optBoolean("shared"), createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            studyMaterials = readList("study") { o ->
                StudyMaterial(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    authorName = o.optString("authorName"), subject = o.optString("subject"),
                    title = o.optString("title"), chapter = o.optString("chapter"),
                    description = o.optString("description"), resourceType = o.optString("resourceType"),
                    resourceUrl = o.optString("resourceUrl"), createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            events = readList("events") { o ->
                ClassEvent(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    title = o.optString("title"), description = o.optString("description"),
                    category = o.optString("category"), eventDateEpochMs = o.optLong("eventDateEpochMs"),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            funItems = readList("funItems") { o ->
                FunItem(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    authorName = o.optString("authorName"), kind = o.optString("kind"),
                    prompt = o.optString("prompt"), options = o.optJSONArray("options").toStrList(),
                    answerHint = o.optString("answerHint"),
                    reactionCount = o.optLong("reactionCount"),
                    likedByUids = o.optJSONArray("likedByUids").toStrList(),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            capsuleConfig = root.optJSONObject("capsuleConfig")?.let { c ->
                TimeCapsuleConfig(
                    id = TIME_CAPSULE_DOC_ID,
                    title = c.optString("title"),
                    openingEpochMs = c.optLong("openingEpochMs"),
                    updatedBy = c.optString("updatedBy")
                )
            },
            capsuleEntries = readList("capsuleEntries") { o ->
                TimeCapsuleEntry(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    authorName = o.optString("authorName"), authorRole = o.optString("authorRole"),
                    wishTitle = o.optString("wishTitle"), message = o.optString("message"),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            notifications = readList("notifications") { o ->
                NotificationItem(
                    id = o.optString("id"), userId = o.optString("userId"),
                    title = o.optString("title"), body = o.optString("body"),
                    category = o.optString("category"), targetId = o.optString("targetId"),
                    read = o.optBoolean("read"), createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            bookmarks = readList("bookmarks") { o ->
                BookmarkItem(
                    id = o.optString("id"), userId = o.optString("userId"),
                    targetType = o.optString("targetType"), targetId = o.optString("targetId"),
                    title = o.optString("title"), createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            appreciations = readList("appreciations") { o ->
                AppreciationNote(
                    id = o.optString("id"), authorUid = o.optString("authorUid"),
                    authorName = o.optString("authorName"), recipientName = o.optString("recipientName"),
                    message = o.optString("message"), approved = o.optBoolean("approved"),
                    reactionCount = o.optLong("reactionCount"),
                    likedByUids = o.optJSONArray("likedByUids").toStrList(),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            rojRockstars = readList("rojRockstars") { o ->
                RojRockstar(
                    id = o.optString("id"), dateLabel = o.optString("dateLabel"),
                    studentNames = o.optJSONArray("studentNames").toStrList(),
                    badgeTitle = o.optString("badgeTitle", "Roj Rockstar"),
                    reason = o.optString("reason"),
                    authorUid = o.optString("authorUid"), authorName = o.optString("authorName"),
                    reactionCount = o.optLong("reactionCount"),
                    likedByUids = o.optJSONArray("likedByUids").toStrList(),
                    createdAt = msToTs(o.optLong("createdAt"))
                )
            },
            chatGroups = readList("chatGroups") { o ->
                ChatGroup(
                    id = o.optString("id"), name = o.optString("name"),
                    description = o.optString("description"), emoji = o.optString("emoji", "🌹"),
                    themeKey = o.optString("themeKey", "rose"), iconData = o.optString("iconData"),
                    memberUids = o.optJSONArray("memberUids").toStrList(),
                    createdByUid = o.optString("createdByUid"), createdByName = o.optString("createdByName"),
                    isDefaultClassGroup = o.optBoolean("isDefaultClassGroup"),
                    lastMessagePreview = o.optString("lastMessagePreview"),
                    lastMessageAtMs = o.optLong("lastMessageAtMs"),
                    createdAtMs = o.optLong("createdAtMs")
                )
            },
            chatMessages = readList("chatMessages") { o ->
                val pollArr = o.optJSONArray("pollOptions")
                val opts = if (pollArr == null) emptyList() else List(pollArr.length()) { i ->
                    val po = pollArr.getJSONObject(i)
                    ChatPollOption(
                        id = po.optString("id"),
                        text = po.optString("text"),
                        voterUids = po.optJSONArray("voterUids").toStrList()
                    )
                }
                val reactObj = o.optJSONObject("reactions")
                val reactMap = mutableMapOf<String, List<String>>()
                if (reactObj != null) {
                    val keys = reactObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        reactMap[k] = reactObj.optJSONArray(k).toStrList()
                    }
                }
                ChatMessage(
                    id = o.optString("id"), groupId = o.optString("groupId"),
                    senderUid = o.optString("senderUid"), senderName = o.optString("senderName"),
                    senderRole = o.optString("senderRole", "student"), senderPhoto = o.optString("senderPhoto"),
                    kind = o.optString("kind", "text"), text = o.optString("text"),
                    attachmentName = o.optString("attachmentName"), attachmentMime = o.optString("attachmentMime"),
                    attachmentPath = o.optString("attachmentPath"), attachmentSizeLabel = o.optString("attachmentSizeLabel"),
                    pollQuestion = o.optString("pollQuestion"), pollOptions = opts,
                    reactions = reactMap,
                    isWhisper = o.optBoolean("isWhisper", false),
                    whisperTargetUid = o.optString("whisperTargetUid"),
                    whisperTargetName = o.optString("whisperTargetName"),
                    specialEffect = o.optString("specialEffect"),
                    deleted = o.optBoolean("deleted"),
                    createdAtMs = o.optLong("createdAtMs")
                )
            }
        )
    }
}
