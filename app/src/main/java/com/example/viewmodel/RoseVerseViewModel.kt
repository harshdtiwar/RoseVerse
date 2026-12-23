package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Announcement
import com.example.data.AppreciationNote
import com.example.data.BookmarkItem
import com.example.data.ChatGroup
import com.example.data.ChatMessage
import com.example.data.ClassEvent
import com.example.data.ClassRosterEntry
import com.example.data.FunItem
import com.example.data.LoadState
import com.example.data.Memory
import com.example.data.MemorySubmission
import com.example.data.MonthlyReport
import com.example.data.NotificationItem
import com.example.data.PreferencesStore
import com.example.data.RojRockstar
import com.example.data.RoseVersePrefs
import com.example.data.RoseVerseRepository
import com.example.data.Spotlight
import com.example.data.StudyMaterial
import com.example.data.TeacherCodeDoc
import com.example.data.TimeCapsuleConfig
import com.example.data.TimeCapsuleEntry
import com.example.data.UserPrivateInfo
import com.example.data.UserProfile
import com.example.data.friendlyFirestoreMessage
import com.example.data.sanitizeUserError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class RoseVerseViewModel(
    val repository: RoseVerseRepository,
    private val prefsStore: PreferencesStore
) : ViewModel() {

    val prefs: StateFlow<RoseVersePrefs> = prefsStore.prefsFlow.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000L),
        RoseVersePrefs()
    )

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _celebrationCount = MutableStateFlow(0)
    val celebrationCount: StateFlow<Int> = _celebrationCount.asStateFlow()

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    val isOwnerAdmin: Boolean get() = repository.isOwnerAdminEmail()
    val currentEmail: String get() = repository.currentEmail()

    private fun <T> Flow<T>.asLoadState(fallbackError: String): StateFlow<LoadState<T>> =
        map<T, LoadState<T>> { LoadState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                emit(LoadState.Error(friendlyFirestoreMessage(error, fallbackError)))
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LoadState.Loading)

    val profileState: StateFlow<LoadState<UserProfile?>> =
        repository.observeMyProfile().asLoadState("Unable to load your RoseVerse profile.")

    val privateInfoState: StateFlow<LoadState<UserPrivateInfo?>> =
        repository.observeMyPrivateInfo().asLoadState("Unable to load private settings.")

    private val activeProfileFlow: Flow<UserProfile?> = profileState.map {
        (it as? LoadState.Success)?.data
    }

    val rosterState: StateFlow<LoadState<List<ClassRosterEntry>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeClassRoster()
        }.asLoadState("Could not load Class 7 – Rose directory.")

    val announcementsState: StateFlow<LoadState<List<Announcement>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeAnnouncements()
        }.asLoadState("Could not load announcements.")

    val memoriesState: StateFlow<LoadState<List<Memory>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeMemories()
        }.asLoadState("Could not load class memories.")

    val submissionsState: StateFlow<LoadState<List<MemorySubmission>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList())
            else repository.observeMemorySubmissions(isTeacher = p.role == "teacher")
        }.asLoadState("Could not load memory submissions.")

    val spotlightsState: StateFlow<LoadState<List<Spotlight>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeSpotlights()
        }.asLoadState("Could not load Rose Spotlight.")

    val reportsState: StateFlow<LoadState<List<MonthlyReport>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList())
            else repository.observeReports(isTeacher = p.role == "teacher")
        }.asLoadState("Could not load report cards.")

    val studyMaterialsState: StateFlow<LoadState<List<StudyMaterial>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeStudyMaterials()
        }.asLoadState("Could not load Study Zone materials.")

    val eventsState: StateFlow<LoadState<List<ClassEvent>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeEvents()
        }.asLoadState("Could not load class events.")

    val funItemsState: StateFlow<LoadState<List<FunItem>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeFunItems()
        }.asLoadState("Could not load Fun Zone activities.")

    val capsuleConfigState: StateFlow<LoadState<TimeCapsuleConfig?>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(null) else repository.observeTimeCapsuleConfig()
        }.asLoadState("Could not load Time Capsule.")

    val capsuleEntriesState: StateFlow<LoadState<List<TimeCapsuleEntry>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeTimeCapsuleEntries()
        }.asLoadState("Could not load Time Capsule letters.")

    val notificationsState: StateFlow<LoadState<List<NotificationItem>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeNotifications()
        }.asLoadState("Could not load notifications.")

    val bookmarksState: StateFlow<LoadState<List<BookmarkItem>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeBookmarks()
        }.asLoadState("Could not load saved items.")

    val appreciationsState: StateFlow<LoadState<List<AppreciationNote>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList())
            else repository.observeAppreciations(isTeacher = p.role == "teacher")
        }.asLoadState("Could not load appreciation notes.")

    val teacherCodesState: StateFlow<LoadState<List<TeacherCodeDoc>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p != null && repository.isOwnerAdminEmail()) repository.observeTeacherCodes()
            else flowOf(emptyList())
        }.asLoadState("Could not load teacher invite codes.")

    val rojRockstarsState: StateFlow<LoadState<List<RojRockstar>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeRojRockstars()
        }.asLoadState("Something went wrong")

    val chatGroupsState: StateFlow<LoadState<List<ChatGroup>>> =
        activeProfileFlow.flatMapLatest { p ->
            if (p == null) flowOf(emptyList()) else repository.observeChatGroups()
        }.asLoadState("Something went wrong")

    fun observeChatMessages(groupId: String): Flow<List<ChatMessage>> =
        repository.observeChatMessages(groupId)

    // ---- Helper feedback ----
    fun clearToast() { _toastMessage.value = null }
    fun showToast(msg: String) { _toastMessage.value = msg }
    fun triggerCelebration() { _celebrationCount.value += 1 }

    // ---- Preferences (DataStore) ----
    fun toggleDarkMode(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setDarkMode(enabled) }
    }

    fun toggleReducedMotion(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setReducedMotion(enabled) }
    }

    fun toggleSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setSoundEnabled(enabled) }
    }

    fun toggleUiSounds(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setUiSoundsEnabled(enabled) }
    }

    fun toggleNotificationSounds(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setNotificationSoundsEnabled(enabled) }
    }

    fun toggleCelebrationSounds(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setCelebrationSoundsEnabled(enabled) }
    }

    fun setUiVolume(value: Float) {
        viewModelScope.launch { prefsStore.setUiVolume(value) }
    }

    fun setNotificationVolume(value: Float) {
        viewModelScope.launch { prefsStore.setNotificationVolume(value) }
    }

    fun setCelebrationVolume(value: Float) {
        viewModelScope.launch { prefsStore.setCelebrationVolume(value) }
    }

    fun toggleNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsStore.setNotificationsEnabled(enabled) }
    }

    // ---- Onboarding & Profile ----
    private fun launchMutation(
        successMessage: String? = null,
        celebrate: Boolean = false,
        onSuccess: (() -> Unit)? = null,
        block: suspend () -> Result<Unit>
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = block()
            _isSubmitting.value = false
            res.onSuccess {
                if (celebrate) triggerCelebration()
                if (successMessage != null) _toastMessage.value = successMessage
                onSuccess?.invoke()
            }.onFailure { err ->
                _toastMessage.value = sanitizeUserError(err)
            }
        }
    }

    fun registerStudent(
        fullName: String,
        dob: String,
        favouriteSubject: String,
        hobbies: String,
        consentAccepted: Boolean
    ) = launchMutation("Welcome to RoseVerse, Class 7 – Rose!", celebrate = true) {
        repository.registerStudent(fullName, dob, favouriteSubject, hobbies, consentAccepted)
    }

    fun registerTeacher(teacherName: String, secretCode: String, dob: String = "") =
        launchMutation("Welcome, Teacher! Your studio is ready.", celebrate = true) {
            repository.registerTeacher(teacherName, secretCode, dob)
        }

    fun updateProfile(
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
        showBirthdayBanner: Boolean? = null,
        onDone: () -> Unit = {}
    ) = launchMutation("Profile saved on device.", onSuccess = onDone) {
        repository.updateProfile(
            displayName = displayName,
            favouriteSubject = favouriteSubject,
            hobbies = hobbies,
            photoData = photoData,
            nickname = nickname,
            bio = bio,
            statusTag = statusTag,
            mascotMood = mascotMood,
            avatarFrame = avatarFrame,
            profileTheme = profileTheme,
            showBirthdayBanner = showBirthdayBanner
        )
    }

    fun deleteAccount(onComplete: () -> Unit) =
        launchMutation("Your account data has been removed.", onSuccess = onComplete) {
            repository.deleteMyAccountData()
        }

    // ---- Teacher Codes (Owner Admin) ----
    fun createTeacherCode(label: String, rawCode: String, onDone: () -> Unit = {}) =
        launchMutation("Teacher Secret Code activated.", onSuccess = onDone) {
            repository.createTeacherCode(label, rawCode)
        }

    fun toggleTeacherCode(code: TeacherCodeDoc) = launchMutation {
        repository.toggleTeacherCode(code.id, code.label, !code.active)
    }

    fun deleteTeacherCode(codeHash: String) = launchMutation("Teacher code removed.") {
        repository.deleteTeacherCode(codeHash)
    }

    // ---- Content Publishing ----
    fun publishAnnouncement(
        author: UserProfile,
        title: String,
        body: String,
        category: String,
        pinned: Boolean,
        mentionedUids: List<String>,
        hashtags: List<String>,
        onDone: () -> Unit = {}
    ) = launchMutation("Announcement published to Class 7 – Rose!", celebrate = true, onSuccess = onDone) {
        repository.publishAnnouncement(author, title, body, category, pinned, mentionedUids, hashtags)
    }

    fun deleteAnnouncement(id: String) = launchMutation("Announcement deleted.") {
        repository.deleteAnnouncement(id)
    }

    fun publishMemory(
        author: UserProfile,
        caption: String,
        album: String,
        category: String,
        location: String,
        eventDate: String,
        mediaData: String?,
        mentionedUids: List<String>,
        hashtags: List<String>,
        onDone: () -> Unit = {}
    ) = launchMutation("Memory added to the scrapbook!", celebrate = true, onSuccess = onDone) {
        repository.publishMemory(author, caption, album, category, location, eventDate, mediaData, mentionedUids, hashtags)
    }

    fun deleteMemory(id: String) = launchMutation("Memory removed.") {
        repository.deleteMemory(id)
    }

    fun submitMemory(
        user: UserProfile,
        caption: String,
        category: String,
        mediaData: String?,
        onDone: () -> Unit = {}
    ) = launchMutation("Memory submitted for teacher approval!", onSuccess = onDone) {
        repository.submitMemoryForApproval(user, caption, category, mediaData)
    }

    fun reviewSubmission(teacher: UserProfile, submission: MemorySubmission, approve: Boolean) =
        launchMutation(
            if (approve) "Memory approved and published!" else "Submission declined.",
            celebrate = approve
        ) {
            repository.reviewMemorySubmission(teacher, submission, approve)
        }

    fun publishSpotlight(
        author: UserProfile,
        achievementType: String,
        achievementTitle: String,
        message: String,
        weekLabel: String,
        mentionedStudents: List<ClassRosterEntry>,
        hashtags: List<String>,
        mediaData: String?,
        onDone: () -> Unit = {}
    ) = launchMutation("Rose Spotlight published!", celebrate = true, onSuccess = onDone) {
        repository.publishSpotlight(author, achievementType, achievementTitle, message, weekLabel, mentionedStudents, hashtags, mediaData)
    }

    fun deleteSpotlight(id: String) = launchMutation("Spotlight removed.") {
        repository.deleteSpotlight(id)
    }

    fun publishReport(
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
        shared: Boolean,
        onDone: () -> Unit = {}
    ) = launchMutation("Monthly Report Card published for ${student.displayName}!", celebrate = true, onSuccess = onDone) {
        repository.publishReport(
            teacher, student, monthLabel, weeklyAchievements, academicProgress,
            participation, creativity, positiveQualities, areasToImprove, teacherMessage, shared
        )
    }

    fun deleteReport(id: String) = launchMutation("Report card deleted.") {
        repository.deleteReport(id)
    }

    fun publishStudyMaterial(
        author: UserProfile,
        subject: String,
        title: String,
        chapter: String,
        description: String,
        resourceType: String,
        resourceUrl: String,
        onDone: () -> Unit = {}
    ) = launchMutation("Study material published!", onSuccess = onDone) {
        repository.publishStudyMaterial(author, subject, title, chapter, description, resourceType, resourceUrl)
    }

    fun deleteStudyMaterial(id: String) = launchMutation("Study material deleted.") {
        repository.deleteStudyMaterial(id)
    }

    fun createEvent(
        title: String,
        description: String,
        category: String,
        eventDateEpochMs: Long,
        onDone: () -> Unit = {}
    ) = launchMutation("Event added to Class Calendar!", onSuccess = onDone) {
        repository.createEvent(title, description, category, eventDateEpochMs)
    }

    fun deleteEvent(id: String) = launchMutation("Event removed.") {
        repository.deleteEvent(id)
    }

    fun publishFunItem(
        author: UserProfile,
        kind: String,
        prompt: String,
        options: List<String>,
        answerHint: String,
        onDone: () -> Unit = {}
    ) = launchMutation("Added to Class Fun Zone!", onSuccess = onDone) {
        repository.publishFunItem(author, kind, prompt, options, answerHint)
    }

    fun submitFunResponse(itemId: String, option: String) = launchMutation("Response recorded!") {
        repository.submitFunResponse(itemId, option)
    }

    fun saveTimeCapsuleConfig(title: String, openingEpochMs: Long, onDone: () -> Unit = {}) =
        launchMutation("Time Capsule date updated!", onSuccess = onDone) {
            repository.saveTimeCapsuleConfig(title, openingEpochMs)
        }

    fun addTimeCapsuleEntry(user: UserProfile, wishTitle: String, message: String, onDone: () -> Unit = {}) =
        launchMutation("Letter sealed in the Time Capsule!", celebrate = true, onSuccess = onDone) {
            repository.addTimeCapsuleEntry(user, wishTitle, message)
        }

    fun toggleReaction(collection: String, targetId: String) {
        viewModelScope.launch {
            repository.toggleReaction(collection, targetId)
                .onFailure { _toastMessage.value = sanitizeUserError(it) }
        }
    }

    fun toggleBookmark(targetType: String, targetId: String, title: String) {
        viewModelScope.launch {
            repository.toggleBookmark(targetType, targetId, title)
                .onSuccess { saved -> _toastMessage.value = if (saved) "Saved to bookmarks." else "Removed from bookmarks." }
                .onFailure { _toastMessage.value = sanitizeUserError(it) }
        }
    }

    fun markNotificationRead(notifId: String) {
        viewModelScope.launch { repository.markNotificationRead(notifId) }
    }

    fun markAllNotificationsRead(items: List<NotificationItem>) {
        viewModelScope.launch { repository.markAllNotificationsRead(items) }
    }

    fun submitAppreciation(user: UserProfile, recipientName: String, message: String, onDone: () -> Unit = {}) =
        launchMutation(
            if (user.role == "teacher") "Appreciation note published!" else "Sent for teacher approval!",
            onSuccess = onDone
        ) {
            repository.submitAppreciation(user, recipientName, message)
        }

    fun approveAppreciation(id: String) = launchMutation("Appreciation approved!") {
        repository.approveAppreciation(id)
    }

    fun deleteFunItem(id: String) = launchMutation("Fun Zone activity deleted.") {
        repository.deleteFunItem(id)
    }

    fun deleteAppreciation(id: String) = launchMutation("Appreciation note deleted.") {
        repository.deleteAppreciation(id)
    }

    fun publishRojRockstar(
        author: UserProfile,
        studentNames: List<String>,
        badgeTitle: String,
        reason: String,
        onDone: () -> Unit = {}
    ) = launchMutation("Roj Rockstar published to Class 7 – Rose!", celebrate = true, onSuccess = onDone) {
        repository.publishRojRockstar(author, studentNames, badgeTitle, reason)
    }

    fun deleteRojRockstar(id: String) = launchMutation("Roj Rockstar removed.") {
        repository.deleteRojRockstar(id)
    }

    fun sendNotificationAlert(userId: String, title: String, body: String, category: String = "general") {
        viewModelScope.launch {
            repository.pushSystemAndInAppNotification(userId, title, body, category)
                .onSuccess { _toastMessage.value = "Notification sent!" }
        }
    }

    fun saveChatGroup(
        groupId: String?,
        name: String,
        description: String,
        emoji: String,
        themeKey: String,
        iconData: String?,
        memberUids: List<String>,
        author: UserProfile,
        onSaved: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            val res = repository.saveChatGroup(groupId, name, description, emoji, themeKey, iconData, memberUids, author)
            _isSubmitting.value = false
            res.onSuccess { id ->
                _toastMessage.value = if (groupId == null) "Group created!" else "Group updated!"
                onSaved(id)
            }.onFailure {
                _toastMessage.value = sanitizeUserError(it)
            }
        }
    }

    fun deleteChatGroup(groupId: String, onDone: () -> Unit = {}) =
        launchMutation("Group deleted.", onSuccess = onDone) {
            repository.deleteChatGroup(groupId)
        }

    fun sendChatMessage(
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
        specialEffect: String = "",
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.sendChatMessage(
                groupId = groupId,
                author = author,
                kind = kind,
                text = text,
                attachmentName = attachmentName,
                attachmentMime = attachmentMime,
                attachmentBytes = attachmentBytes,
                attachmentSizeLabel = attachmentSizeLabel,
                isWhisper = isWhisper,
                whisperTargetUid = whisperTargetUid,
                whisperTargetName = whisperTargetName,
                specialEffect = specialEffect
            ).onSuccess {
                onDone()
            }.onFailure {
                _toastMessage.value = sanitizeUserError(it)
            }
        }
    }

    fun sendChatPoll(
        groupId: String,
        author: UserProfile,
        question: String,
        options: List<String>,
        onDone: () -> Unit = {}
    ) = launchMutation("Poll posted in chat!", onSuccess = onDone) {
        repository.sendChatPoll(groupId, author, question, options)
    }

    fun voteChatPoll(messageId: String, optionId: String, userId: String) {
        viewModelScope.launch {
            repository.voteChatPoll(messageId, optionId, userId)
                .onFailure { _toastMessage.value = sanitizeUserError(it) }
        }
    }

    fun toggleChatReaction(messageId: String, emoji: String, userId: String) {
        viewModelScope.launch {
            repository.toggleChatReaction(messageId, emoji, userId)
                .onFailure { _toastMessage.value = sanitizeUserError(it) }
        }
    }

    fun deleteChatMessage(messageId: String) {
        viewModelScope.launch {
            repository.deleteChatMessage(messageId)
                .onSuccess { _toastMessage.value = "Message deleted." }
                .onFailure { _toastMessage.value = sanitizeUserError(it) }
        }
    }

    fun submitSafetyReport(targetType: String, targetId: String, reason: String, onDone: () -> Unit = {}) =
        launchMutation("Report sent securely to your teacher.", onSuccess = onDone) {
            repository.submitModerationReport(targetType, targetId, reason)
        }
}
