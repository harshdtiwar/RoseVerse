package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AuthHelper
import com.example.data.LoadState
import com.example.data.LocalAccountStore
import com.example.data.PreferencesStore
import com.example.data.QuizQuestionItem
import com.example.data.RiaAttachment
import com.example.data.RiaClassroomContext
import com.example.data.RojRockstar
import com.example.data.RoseVerseNotificationHelper
import com.example.data.RoseVersePrefs
import com.example.data.RoseVerseRepository
import com.example.data.SUGGESTED_HASHTAGS
import com.example.data.UserProfile
import com.example.ui.components.AnimatedRoseMascot
import com.example.ui.components.MascotMood
import com.example.ui.components.Playful3DButton
import com.example.ui.components.RoseBottomNavBar
import com.example.ui.components.RoseErrorState
import com.example.ui.components.RoseNavigationRail
import com.example.ui.components.RoseTab
import com.example.ui.components.tabsForRole
import com.example.ui.screens.AnnouncementsScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.BirthdayCardScreen
import com.example.ui.screens.ClassChatScreen
import com.example.ui.screens.CompleteProfileScreen
import com.example.ui.screens.CreatePostScreen
import com.example.ui.screens.EventsScreen
import com.example.ui.screens.FunZoneScreen
import com.example.ui.screens.GamesArcadeScreen
import com.example.ui.screens.HashtagFeedScreen
import com.example.ui.screens.MemoriesScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ReportCardScreen
import com.example.ui.screens.RiaChatScreen
import com.example.ui.screens.SplashUniverseScreen
import com.example.ui.screens.SpotlightScreen
import com.example.ui.screens.StudentDirectoryScreen
import com.example.ui.screens.StudentHomeScreen
import com.example.ui.screens.StudyZoneScreen
import com.example.ui.screens.TeacherCodesScreen
import com.example.ui.screens.TeacherDashboardScreen
import com.example.ui.screens.TimeCapsuleScreen
import com.example.ui.theme.ConfettiBurstOverlay
import com.example.ui.theme.CosmicVideoBackdrop
import com.example.ui.theme.FloatingUniverseBackdrop
import com.example.ui.theme.LocalMotionSettings
import com.example.ui.theme.MotionSettings
import com.example.ui.theme.RoseVerseSfx
import com.example.ui.theme.RoseVerseTheme
import com.example.ui.theme.RoseVerseTokens
import com.example.ui.theme.VfxCutsceneOverlay
import com.example.ui.theme.rememberMascotBob
import com.example.ui.theme.shimmerSweep
import com.example.viewmodel.RiaViewModel
import com.example.viewmodel.RoseVerseViewModel
import kotlinx.coroutines.launch

sealed interface RoseVerseSubScreen {
    data class CreatePost(val initialTab: Int = 0) : RoseVerseSubScreen
    data object Reports : RoseVerseSubScreen
    data object Announcements : RoseVerseSubScreen
    data object Events : RoseVerseSubScreen
    data object FunZone : RoseVerseSubScreen
    data object TimeCapsule : RoseVerseSubScreen
    data class Hashtags(val tag: String) : RoseVerseSubScreen
    data object Notifications : RoseVerseSubScreen
    data object TeacherCodes : RoseVerseSubScreen
    data object RiaChat : RoseVerseSubScreen
    data object Study : RoseVerseSubScreen
    data object Students : RoseVerseSubScreen
    data class BirthdayCard(val isTeacherSpecial: Boolean = false, val recipientName: String = "") : RoseVerseSubScreen
    data object GamesArcade : RoseVerseSubScreen
    data object ClassChat : RoseVerseSubScreen
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        RoseVerseNotificationHelper.ensureChannel(applicationContext)
        RoseVerseSfx.init(applicationContext)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        val prefsStore = PreferencesStore(applicationContext)

        setContent {
            val prefs by prefsStore.prefsFlow.collectAsStateWithLifecycle(initialValue = RoseVersePrefs())
            val motionSettings = remember(prefs) {
                MotionSettings(
                    reducedMotion = prefs.reducedMotion,
                    soundEnabled = prefs.soundEnabled,
                    uiSoundsEnabled = prefs.uiSoundsEnabled,
                    notificationSoundsEnabled = prefs.notificationSoundsEnabled,
                    celebrationSoundsEnabled = prefs.celebrationSoundsEnabled,
                    uiVolume = prefs.uiVolume,
                    notificationVolume = prefs.notificationVolume,
                    celebrationVolume = prefs.celebrationVolume
                )
            }
            LaunchedEffect(motionSettings) {
                RoseVerseSfx.updateSettings(motionSettings)
            }

            RoseVerseTheme(darkTheme = true) {
                CompositionLocalProvider(LocalMotionSettings provides motionSettings) {
                    RoseVerseRootApp(
                        prefsStore = prefsStore,
                        prefs = prefs
                    )
                }
            }
        }
    }
}

@Composable
private fun RoseVerseRootApp(
    prefsStore: PreferencesStore,
    prefs: RoseVersePrefs
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accountStore = remember(context) { LocalAccountStore.getInstance(context.applicationContext) }

    var showSplash by remember { mutableStateOf(true) }
    val sessionUid by accountStore.currentSessionUidFlow.collectAsStateWithLifecycle(initialValue = null)
    val accounts by accountStore.accountsFlow.collectAsStateWithLifecycle(initialValue = emptyList())
    val currentAccount = remember(sessionUid, accounts) {
        sessionUid?.let { uid -> accounts.firstOrNull { it.userId == uid } }
    }

    if (showSplash) {
        SplashUniverseScreen(onFinished = { showSplash = false })
        return
    }

    if (currentAccount == null) {
        AuthScreen()
        return
    }

    key(currentAccount.userId) {
        val appContext = context.applicationContext
        val roseVm: RoseVerseViewModel = viewModel(
            key = "rose_${currentAccount.userId}",
            factory = viewModelFactory {
                initializer {
                    RoseVerseViewModel(
                        repository = RoseVerseRepository(appContext),
                        prefsStore = prefsStore
                    )
                }
            }
        )
        val riaVm: RiaViewModel = viewModel(
            key = "ria_${currentAccount.userId}",
            factory = viewModelFactory {
                initializer { RiaViewModel() }
            }
        )

        AuthenticatedRoseVerseShell(
            defaultDisplayName = currentAccount.displayName,
            initialPickedRole = currentAccount.role,
            roseVm = roseVm,
            riaVm = riaVm,
            prefs = prefs,
            onSignOut = {
                scope.launch { AuthHelper.signOut(appContext) }
            }
        )
    }
}

@Composable
private fun AuthenticatedRoseVerseShell(
    defaultDisplayName: String,
    initialPickedRole: String,
    roseVm: RoseVerseViewModel,
    riaVm: RiaViewModel,
    prefs: RoseVersePrefs,
    onSignOut: () -> Unit
) {
    val profileState by roseVm.profileState.collectAsStateWithLifecycle()
    val privateInfoState by roseVm.privateInfoState.collectAsStateWithLifecycle()
    val rosterState by roseVm.rosterState.collectAsStateWithLifecycle()
    val announcementsState by roseVm.announcementsState.collectAsStateWithLifecycle()
    val memoriesState by roseVm.memoriesState.collectAsStateWithLifecycle()
    val submissionsState by roseVm.submissionsState.collectAsStateWithLifecycle()
    val spotlightsState by roseVm.spotlightsState.collectAsStateWithLifecycle()
    val rojRockstarsState by roseVm.rojRockstarsState.collectAsStateWithLifecycle()
    val reportsState by roseVm.reportsState.collectAsStateWithLifecycle()
    val studyState by roseVm.studyMaterialsState.collectAsStateWithLifecycle()
    val eventsState by roseVm.eventsState.collectAsStateWithLifecycle()
    val funState by roseVm.funItemsState.collectAsStateWithLifecycle()
    val capsuleConfigState by roseVm.capsuleConfigState.collectAsStateWithLifecycle()
    val capsuleEntriesState by roseVm.capsuleEntriesState.collectAsStateWithLifecycle()
    val notificationsState by roseVm.notificationsState.collectAsStateWithLifecycle()
    val bookmarksState by roseVm.bookmarksState.collectAsStateWithLifecycle()
    val appreciationsState by roseVm.appreciationsState.collectAsStateWithLifecycle()
    val teacherCodesState by roseVm.teacherCodesState.collectAsStateWithLifecycle()
    val chatGroupsState by roseVm.chatGroupsState.collectAsStateWithLifecycle()

    val isSubmitting by roseVm.isSubmitting.collectAsStateWithLifecycle()
    val toastMessage by roseVm.toastMessage.collectAsStateWithLifecycle()
    val celebrationCount by roseVm.celebrationCount.collectAsStateWithLifecycle()

    val riaMessages by riaVm.messages.collectAsStateWithLifecycle()
    val riaUiState by riaVm.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val haptic = LocalHapticFeedback.current

    LaunchedEffect(toastMessage) {
        val msg = toastMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        roseVm.clearToast()
    }

    LaunchedEffect(celebrationCount) {
        if (celebrationCount > 0) {
            RoseVerseSfx.celebrate(haptic, prefs.soundEnabled)
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        when (val state = profileState) {
            is LoadState.Loading -> {
                RoseVerseLoadingScreen()
            }

            is LoadState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    RoseErrorState(message = state.message)
                    Spacer(Modifier.height(12.dp))
                    Playful3DButton(
                        text = "Sign Out",
                        onClick = onSignOut,
                        modifier = Modifier.width(200.dp)
                    )
                }
            }

            is LoadState.Success -> {
                val profile = state.data
                if (profile == null) {
                    CompleteProfileScreen(
                        initialRole = initialPickedRole,
                        initialTeacherCode = "",
                        defaultDisplayName = defaultDisplayName,
                        isOwnerAdmin = roseVm.isOwnerAdmin,
                        isSubmitting = isSubmitting,
                        onRegisterStudent = { fullName, dob, favSubject, hobbies, consent ->
                            roseVm.registerStudent(fullName, dob, favSubject, hobbies, consent)
                        },
                        onRegisterTeacher = { teacherName, secretCode, dob ->
                            roseVm.registerTeacher(teacherName, secretCode, dob)
                        },
                        onSignOut = onSignOut
                    )
                } else {
                    MainSignedInWorkspace(
                        profile = profile,
                        privateInfoState = privateInfoState,
                        rosterState = rosterState,
                        announcementsState = announcementsState,
                        memoriesState = memoriesState,
                        submissionsState = submissionsState,
                        spotlightsState = spotlightsState,
                        rojRockstarsState = rojRockstarsState,
                        reportsState = reportsState,
                        studyState = studyState,
                        eventsState = eventsState,
                        funState = funState,
                        capsuleConfigState = capsuleConfigState,
                        capsuleEntriesState = capsuleEntriesState,
                        notificationsState = notificationsState,
                        bookmarksState = bookmarksState,
                        appreciationsState = appreciationsState,
                        teacherCodesState = teacherCodesState,
                        chatGroupsState = chatGroupsState,
                        isSubmitting = isSubmitting,
                        prefs = prefs,
                        roseVm = roseVm,
                        riaMessages = riaMessages,
                        riaUiState = riaUiState,
                        onSyncRiaContext = riaVm::syncClassroomContext,
                        onRiaSend = riaVm::sendMessage,
                        onRiaRetry = riaVm::retryLast,
                        onRiaClear = riaVm::clearConversation,
                        onGenerateAiQuiz = riaVm::generateQuizQuestion,
                        onSignOut = onSignOut
                    )
                }
            }
        }

        // Celebration VFX cutscene & confetti overlay
        VfxCutsceneOverlay(
            triggerKey = celebrationCount,
            title = "RoseVerse Magic! ✨",
            subtitle = "Class 7 – Rose Milestone",
            modifier = Modifier.fillMaxSize()
        )
        ConfettiBurstOverlay(
            triggerKey = celebrationCount,
            modifier = Modifier.fillMaxSize()
        )

        // Floating toast snackbar banner
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 86.dp, start = 16.dp, end = 16.dp)
        )
    }
}

@Composable
private fun RoseVerseLoadingScreen() {
    val bobY = rememberMascotBob(amplitudeDp = 7f, durationMs = 1500)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        FloatingUniverseBackdrop(density = 12)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AnimatedRoseMascot(
                size = 124.dp,
                mood = MascotMood.THINK,
                contentDescriptionText = "Loading RoseVerse"
            )
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(30.dp)
            )
            Text(
                text = "Opening Our Little Universe...",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
        }
    }
}

@Composable
private fun MainSignedInWorkspace(
    profile: UserProfile,
    privateInfoState: LoadState<com.example.data.UserPrivateInfo?>,
    rosterState: LoadState<List<com.example.data.ClassRosterEntry>>,
    announcementsState: LoadState<List<com.example.data.Announcement>>,
    memoriesState: LoadState<List<com.example.data.Memory>>,
    submissionsState: LoadState<List<com.example.data.MemorySubmission>>,
    spotlightsState: LoadState<List<com.example.data.Spotlight>>,
    rojRockstarsState: LoadState<List<RojRockstar>>,
    reportsState: LoadState<List<com.example.data.MonthlyReport>>,
    studyState: LoadState<List<com.example.data.StudyMaterial>>,
    eventsState: LoadState<List<com.example.data.ClassEvent>>,
    funState: LoadState<List<com.example.data.FunItem>>,
    capsuleConfigState: LoadState<com.example.data.TimeCapsuleConfig?>,
    capsuleEntriesState: LoadState<List<com.example.data.TimeCapsuleEntry>>,
    notificationsState: LoadState<List<com.example.data.NotificationItem>>,
    bookmarksState: LoadState<List<com.example.data.BookmarkItem>>,
    appreciationsState: LoadState<List<com.example.data.AppreciationNote>>,
    teacherCodesState: LoadState<List<com.example.data.TeacherCodeDoc>>,
    chatGroupsState: LoadState<List<com.example.data.ChatGroup>>,
    isSubmitting: Boolean,
    prefs: RoseVersePrefs,
    roseVm: RoseVerseViewModel,
    riaMessages: List<com.example.data.RiaMessage>,
    riaUiState: com.example.viewmodel.RiaUiState,
    onSyncRiaContext: (RiaClassroomContext) -> Unit,
    onRiaSend: (String, RiaAttachment?, Boolean) -> Unit,
    onRiaRetry: () -> Unit,
    onRiaClear: () -> Unit,
    onGenerateAiQuiz: suspend (String) -> Result<QuizQuestionItem>,
    onSignOut: () -> Unit
) {
    val isTeacher = profile.role == "teacher"
    val tabs = remember(isTeacher) { tabsForRole(isTeacher) }
    var selectedTab by remember { mutableStateOf(RoseTab.HOME) }
    var subStack by remember { mutableStateOf<List<RoseVerseSubScreen>>(emptyList()) }

    val activeSub = subStack.lastOrNull()
    val pushSub: (RoseVerseSubScreen) -> Unit = { screen ->
        RoseVerseSfx.navigate(prefs.soundEnabled)
        subStack = subStack + screen
    }
    val popSub: () -> Unit = {
        if (subStack.isNotEmpty()) {
            RoseVerseSfx.popupClose(prefs.soundEnabled)
            subStack = subStack.dropLast(1)
        }
    }

    val rosterList = (rosterState as? LoadState.Success)?.data.orEmpty()
    val announcementsList = (announcementsState as? LoadState.Success)?.data.orEmpty()
    val memoriesList = (memoriesState as? LoadState.Success)?.data.orEmpty()
    val submissionsList = (submissionsState as? LoadState.Success)?.data.orEmpty()
    val spotlightsList = (spotlightsState as? LoadState.Success)?.data.orEmpty()
    val studyList = (studyState as? LoadState.Success)?.data.orEmpty()
    val eventsList = (eventsState as? LoadState.Success)?.data.orEmpty()
    val notificationsList = (notificationsState as? LoadState.Success)?.data.orEmpty()
    val bookmarksList = (bookmarksState as? LoadState.Success)?.data.orEmpty()
    val privateInfo = (privateInfoState as? LoadState.Success)?.data
    val capsuleConfig = (capsuleConfigState as? LoadState.Success)?.data
    val capsuleEntries = (capsuleEntriesState as? LoadState.Success)?.data.orEmpty()
    val teacherCodes = (teacherCodesState as? LoadState.Success)?.data.orEmpty()

    val riaContext = remember(
        profile,
        rosterList,
        announcementsList,
        eventsList,
        studyList,
        spotlightsList,
        memoriesList,
        bookmarksList,
        submissionsList
    ) {
        val pendingSubs = if (isTeacher) submissionsList.filter { it.status == "pending" } else emptyList()
        RiaClassroomContext(
            userName = profile.displayName,
            role = profile.role,
            rosterCount = rosterList.size,
            studentCount = rosterList.count { it.role != "teacher" },
            teacherCount = rosterList.count { it.role == "teacher" },
            announcements = announcementsList,
            events = eventsList,
            studyMaterials = studyList,
            spotlights = spotlightsList,
            memoryCount = memoriesList.size,
            recentMemoryCaptions = memoriesList.take(4).map { it.caption }.filter { it.isNotBlank() },
            bookmarkTitles = bookmarksList.map { it.title }.filter { it.isNotBlank() },
            pendingSubmissionCount = pendingSubs.size,
            pendingSubmissionCaptions = pendingSubs.take(5).map { "${it.submitterName}: ${it.caption}" }
        )
    }

    LaunchedEffect(riaContext) {
        onSyncRiaContext(riaContext)
    }

    val unreadCount = remember(notificationsList) { notificationsList.count { !it.read } }
    val allExistingHashtags = remember(announcementsList, memoriesList, spotlightsList) {
        (SUGGESTED_HASHTAGS.map { it.lowercase() } +
            announcementsList.flatMap { it.hashtags } +
            memoriesList.flatMap { it.hashtags } +
            spotlightsList.flatMap { it.hashtags }).distinct()
    }

    // Back press from a secondary tab returns to Home first
    BackHandler(enabled = activeSub == null && selectedTab != RoseTab.HOME) {
        selectedTab = RoseTab.HOME
    }

    if (activeSub != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            CosmicVideoBackdrop()
            Box(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            AnimatedContent(
                targetState = activeSub,
                transitionSpec = {
                    (fadeIn(tween(200)) + scaleIn(initialScale = 0.97f, animationSpec = tween(200))) togetherWith fadeOut(tween(150))
                },
                label = "sub_screen_transition"
            ) { screen ->
                when (screen) {
                    is RoseVerseSubScreen.CreatePost -> CreatePostScreen(
                        initialTab = screen.initialTab,
                        author = profile,
                        roster = rosterList,
                        existingHashtags = allExistingHashtags,
                        isSubmitting = isSubmitting,
                        onBack = popSub,
                        onPublishAnnouncement = { title, body, category, pinned, mentionedUids, hashtags ->
                            RoseVerseSfx.teacherPublish(prefs.soundEnabled)
                            roseVm.publishAnnouncement(
                                author = profile,
                                title = title,
                                body = body,
                                category = category,
                                pinned = pinned,
                                mentionedUids = mentionedUids,
                                hashtags = hashtags,
                                onDone = popSub
                            )
                        },
                        onPublishSpotlight = { type, title, message, week, students, hashtags, mediaData ->
                            RoseVerseSfx.notifySpotlight(prefs.soundEnabled)
                            roseVm.publishSpotlight(
                                author = profile,
                                achievementType = type,
                                achievementTitle = title,
                                message = message,
                                weekLabel = week,
                                mentionedStudents = students,
                                hashtags = hashtags,
                                mediaData = mediaData,
                                onDone = popSub
                            )
                        },
                        onPublishMemory = { caption, album, category, location, mediaData, mentionedUids, hashtags ->
                            RoseVerseSfx.memoryUploaded(prefs.soundEnabled)
                            roseVm.publishMemory(
                                author = profile,
                                caption = caption,
                                album = album,
                                category = category,
                                location = location,
                                eventDate = com.example.data.HashUtils.currentWeekLabel(),
                                mediaData = mediaData,
                                mentionedUids = mentionedUids,
                                hashtags = hashtags,
                                onDone = popSub
                            )
                        }
                    )

                    RoseVerseSubScreen.Reports -> ReportCardScreen(
                        isTeacher = isTeacher,
                        reportsState = reportsState,
                        roster = rosterList,
                        onBack = popSub,
                        onPublishReport = { student, monthLabel, weekly, academic, participation, creativity, positive, improve, message, shared ->
                            roseVm.publishReport(
                                teacher = profile,
                                student = student,
                                monthLabel = monthLabel,
                                weeklyAchievements = weekly,
                                academicProgress = academic,
                                participation = participation,
                                creativity = creativity,
                                positiveQualities = positive,
                                areasToImprove = improve,
                                teacherMessage = message,
                                shared = shared
                            )
                        },
                        onDeleteReport = roseVm::deleteReport,
                        onCelebrateReveal = roseVm::triggerCelebration
                    )

                    RoseVerseSubScreen.Announcements -> AnnouncementsScreen(
                        isTeacher = isTeacher,
                        announcementsState = announcementsState,
                        onBack = popSub,
                        onCreate = { pushSub(RoseVerseSubScreen.CreatePost(initialTab = 0)) },
                        onReact = { id -> roseVm.toggleReaction("announcements", id) },
                        onDelete = roseVm::deleteAnnouncement,
                        onHashtagClick = { tag -> pushSub(RoseVerseSubScreen.Hashtags(tag)) }
                    )

                    RoseVerseSubScreen.Events -> EventsScreen(
                        isTeacher = isTeacher,
                        eventsState = eventsState,
                        onBack = popSub,
                        onCreateEvent = { title, desc, cat, epochMs ->
                            RoseVerseSfx.eventCreated(prefs.soundEnabled)
                            roseVm.createEvent(title, desc, cat, epochMs)
                        },
                        onDeleteEvent = roseVm::deleteEvent
                    )

                    RoseVerseSubScreen.FunZone -> FunZoneScreen(
                        isTeacher = isTeacher,
                        currentUserId = profile.userId,
                        funState = funState,
                        appreciationsState = appreciationsState,
                        onBack = popSub,
                        onAddFunItem = { kind, prompt, opts, hint ->
                            roseVm.publishFunItem(profile, kind, prompt, opts, hint)
                        },
                        onRespond = { itemId, opt -> roseVm.submitFunResponse(itemId, opt) },
                        onLikeFunItem = { id -> roseVm.toggleReaction("funItems", id) },
                        onDeleteFunItem = roseVm::deleteFunItem,
                        onSubmitAppreciation = { recipient, msg ->
                            roseVm.submitAppreciation(profile, recipient, msg)
                        },
                        onApproveAppreciation = roseVm::approveAppreciation,
                        onLikeAppreciation = { id -> roseVm.toggleReaction("appreciations", id) },
                        onDeleteAppreciation = roseVm::deleteAppreciation,
                        onOpenRia = { pushSub(RoseVerseSubScreen.RiaChat) }
                    )

                    RoseVerseSubScreen.TimeCapsule -> TimeCapsuleScreen(
                        isTeacher = isTeacher,
                        config = capsuleConfig,
                        entries = capsuleEntries,
                        onBack = popSub,
                        onSaveConfig = { title, epochMs -> roseVm.saveTimeCapsuleConfig(title, epochMs) },
                        onAddEntry = { wishTitle, msg -> roseVm.addTimeCapsuleEntry(profile, wishTitle, msg) }
                    )

                    is RoseVerseSubScreen.Hashtags -> HashtagFeedScreen(
                        activeTag = screen.tag,
                        announcements = announcementsList,
                        memories = memoriesList,
                        spotlights = spotlightsList,
                        onSelectTag = { newTag ->
                            subStack = subStack.dropLast(1) + RoseVerseSubScreen.Hashtags(newTag)
                        },
                        onBack = popSub
                    )

                    RoseVerseSubScreen.Notifications -> NotificationsScreen(
                        notificationsState = notificationsState,
                        onMarkRead = roseVm::markNotificationRead,
                        onMarkAllRead = roseVm::markAllNotificationsRead,
                        onSendTestNotification = {
                            roseVm.sendNotificationAlert(
                                userId = profile.userId,
                                title = "RoseVerse Bell Alert ⭐",
                                body = "Class 7 – Rose notifications and chimes are active!",
                                category = "rockstar"
                            )
                        },
                        onBack = popSub
                    )

                    RoseVerseSubScreen.TeacherCodes -> TeacherCodesScreen(
                        codes = teacherCodes,
                        onBack = popSub,
                        onCreateCode = { label, rawCode -> roseVm.createTeacherCode(label, rawCode) },
                        onToggleCode = roseVm::toggleTeacherCode,
                        onDeleteCode = roseVm::deleteTeacherCode
                    )

                    RoseVerseSubScreen.RiaChat -> RiaChatScreen(
                        messages = riaMessages,
                        uiState = riaUiState,
                        classroomContext = riaContext,
                        onSend = onRiaSend,
                        onRetry = onRiaRetry,
                        onClear = onRiaClear,
                        onBack = popSub
                    )

                    RoseVerseSubScreen.Study -> {
                        BackHandler { popSub() }
                        StudyZoneScreen(
                            isTeacher = isTeacher,
                            materialsState = studyState,
                            bookmarks = bookmarksList,
                            onBack = popSub,
                            onAddMaterial = { subject, title, chapter, desc, type, url ->
                                roseVm.publishStudyMaterial(profile, subject, title, chapter, desc, type, url)
                            },
                            onDeleteMaterial = roseVm::deleteStudyMaterial,
                            onToggleBookmark = { id, title -> roseVm.toggleBookmark("study", id, title) },
                            onOpenRia = { pushSub(RoseVerseSubScreen.RiaChat) }
                        )
                    }

                    RoseVerseSubScreen.Students -> {
                        BackHandler { popSub() }
                        StudentDirectoryScreen(
                            rosterState = rosterState,
                            spotlights = spotlightsList,
                            onBack = popSub
                        )
                    }

                    is RoseVerseSubScreen.BirthdayCard -> BirthdayCardScreen(
                        senderDefaultName = profile.displayName,
                        initialTeacherSpecial = screen.isTeacherSpecial,
                        initialRecipientName = screen.recipientName,
                        onCelebrate = roseVm::triggerCelebration,
                        onBack = popSub
                    )

                    RoseVerseSubScreen.GamesArcade -> GamesArcadeScreen(
                        onGenerateAiQuiz = onGenerateAiQuiz,
                        onCelebrate = roseVm::triggerCelebration,
                        onBack = popSub
                    )

                    RoseVerseSubScreen.ClassChat -> ClassChatScreen(
                        profile = profile,
                        roster = rosterList,
                        groupsState = chatGroupsState,
                        observeMessages = roseVm::observeChatMessages,
                        onSaveGroup = { id, name, desc, emoji, theme, iconData, members, onDone ->
                            roseVm.saveChatGroup(id, name, desc, emoji, theme, iconData, members, profile, onDone)
                        },
                        onDeleteGroup = roseVm::deleteChatGroup,
                        onSendMessage = { groupId, kind, text, attName, attMime, attBytes, attSize, isWhisper, targetUid, targetName, fx ->
                            roseVm.sendChatMessage(
                                groupId = groupId,
                                author = profile,
                                kind = kind,
                                text = text,
                                attachmentName = attName,
                                attachmentMime = attMime,
                                attachmentBytes = attBytes,
                                attachmentSizeLabel = attSize,
                                isWhisper = isWhisper,
                                whisperTargetUid = targetUid,
                                whisperTargetName = targetName,
                                specialEffect = fx
                            )
                        },
                        onSendPoll = { groupId, question, options ->
                            roseVm.sendChatPoll(groupId, profile, question, options)
                        },
                        onVotePoll = { messageId, optionId ->
                            roseVm.voteChatPoll(messageId, optionId, profile.userId)
                        },
                        onToggleReaction = { messageId, emoji ->
                            roseVm.toggleChatReaction(messageId, emoji, profile.userId)
                        },
                        onDeleteMessage = roseVm::deleteChatMessage,
                        onBack = popSub
                    )
                }
            }
            }
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                RoseNavigationRail(
                    tabs = tabs,
                    selectedTab = selectedTab,
                    onSelect = { selectedTab = it }
                )
            }

            Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                CosmicVideoBackdrop()

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    bottomBar = {
                        if (!useRail) {
                            RoseBottomNavBar(
                                tabs = tabs,
                                selectedTab = selectedTab,
                                isTeacher = isTeacher,
                                onSelect = { selectedTab = it }
                            )
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(bottom = innerPadding.calculateBottomPadding())
                    ) {
                        val contentModifier = if (selectedTab == RoseTab.HOME) {
                            Modifier.fillMaxSize()
                        } else {
                            Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.statusBars)
                        }

                        Box(
                            modifier = contentModifier
                                .widthIn(max = 760.dp)
                                .align(Alignment.TopCenter)
                        ) {
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    (fadeIn(tween(180)) + scaleIn(initialScale = 0.98f, animationSpec = tween(180))) togetherWith fadeOut(tween(130))
                                },
                                label = "tab_content"
                            ) { tab ->
                                when (tab) {
                                    RoseTab.HOME -> {
                                        if (isTeacher) {
                                            TeacherDashboardScreen(
                                                profile = profile,
                                                rosterState = rosterState,
                                                announcementsState = announcementsState,
                                                memoriesState = memoriesState,
                                                spotlightsState = spotlightsState,
                                                submissionsState = submissionsState,
                                                unreadCount = unreadCount,
                                                isOwnerAdmin = roseVm.isOwnerAdmin,
                                                onOpenNotifications = { pushSub(RoseVerseSubScreen.Notifications) },
                                                onOpenCreatePost = { mode -> pushSub(RoseVerseSubScreen.CreatePost(mode)) },
                                                onOpenSpotlight = { selectedTab = RoseTab.SPOTLIGHT },
                                                onOpenMemories = { selectedTab = RoseTab.MEMORIES },
                                                onOpenStudents = { selectedTab = RoseTab.STUDENTS },
                                                onOpenReports = { pushSub(RoseVerseSubScreen.Reports) },
                                                onOpenStudy = { pushSub(RoseVerseSubScreen.Study) },
                                                onOpenEvents = { pushSub(RoseVerseSubScreen.Events) },
                                                onOpenAnnouncements = { pushSub(RoseVerseSubScreen.Announcements) },
                                                onOpenFunZone = { pushSub(RoseVerseSubScreen.FunZone) },
                                                onOpenTimeCapsule = { pushSub(RoseVerseSubScreen.TimeCapsule) },
                                                onOpenGames = { pushSub(RoseVerseSubScreen.GamesArcade) },
                                                onOpenBirthdayCard = { pushSub(RoseVerseSubScreen.BirthdayCard()) },
                                                onOpenTeacherBirthday = { pushSub(RoseVerseSubScreen.BirthdayCard(isTeacherSpecial = true, recipientName = "Dear Teacher")) },
                                                onOpenChat = { pushSub(RoseVerseSubScreen.ClassChat) },
                                                onAddRojRockstar = { names, badge, reason ->
                                                    roseVm.publishRojRockstar(profile, names, badge, reason)
                                                },
                                                onOpenHashtags = { tag -> pushSub(RoseVerseSubScreen.Hashtags(tag)) },
                                                onOpenTeacherCodes = { pushSub(RoseVerseSubScreen.TeacherCodes) },
                                                onOpenRia = { pushSub(RoseVerseSubScreen.RiaChat) },
                                                onReviewSubmission = { sub, approve ->
                                                    roseVm.reviewSubmission(profile, sub, approve)
                                                }
                                            )
                                        } else {
                                            StudentHomeScreen(
                                                profile = profile,
                                                roster = rosterList,
                                                announcementsState = announcementsState,
                                                spotlightsState = spotlightsState,
                                                rojRockstarsState = rojRockstarsState,
                                                memoriesState = memoriesState,
                                                reportsState = reportsState,
                                                eventsState = eventsState,
                                                studyState = studyState,
                                                unreadCount = unreadCount,
                                                onOpenNotifications = { pushSub(RoseVerseSubScreen.Notifications) },
                                                onOpenSpotlight = { selectedTab = RoseTab.SPOTLIGHT },
                                                onLikeRojRockstar = { id -> roseVm.toggleReaction("rojRockstars", id) },
                                                onOpenAnnouncements = { pushSub(RoseVerseSubScreen.Announcements) },
                                                onOpenMemories = { selectedTab = RoseTab.MEMORIES },
                                                onOpenStudy = { selectedTab = RoseTab.STUDY },
                                                onOpenEvents = { pushSub(RoseVerseSubScreen.Events) },
                                                onOpenReports = { pushSub(RoseVerseSubScreen.Reports) },
                                                onOpenFunZone = { pushSub(RoseVerseSubScreen.FunZone) },
                                                onOpenTimeCapsule = { pushSub(RoseVerseSubScreen.TimeCapsule) },
                                                onOpenGames = { pushSub(RoseVerseSubScreen.GamesArcade) },
                                                onOpenBirthdayCard = { pushSub(RoseVerseSubScreen.BirthdayCard()) },
                                                onOpenTeacherBirthday = { teacherName ->
                                                    pushSub(RoseVerseSubScreen.BirthdayCard(isTeacherSpecial = true, recipientName = teacherName))
                                                },
                                                onOpenChat = { pushSub(RoseVerseSubScreen.ClassChat) },
                                                onOpenHashtags = { tag -> pushSub(RoseVerseSubScreen.Hashtags(tag)) },
                                                onOpenRia = { pushSub(RoseVerseSubScreen.RiaChat) }
                                            )
                                        }
                                    }

                                    RoseTab.STUDY -> StudyZoneScreen(
                                        isTeacher = isTeacher,
                                        materialsState = studyState,
                                        bookmarks = bookmarksList,
                                        onAddMaterial = { subject, title, chapter, desc, type, url ->
                                            roseVm.publishStudyMaterial(profile, subject, title, chapter, desc, type, url)
                                        },
                                        onDeleteMaterial = roseVm::deleteStudyMaterial,
                                        onToggleBookmark = { id, title -> roseVm.toggleBookmark("study", id, title) },
                                        onOpenRia = { pushSub(RoseVerseSubScreen.RiaChat) }
                                    )

                                    RoseTab.STUDENTS -> StudentDirectoryScreen(
                                        rosterState = rosterState,
                                        spotlights = spotlightsList
                                    )

                                    RoseTab.MEMORIES -> MemoriesScreen(
                                        profile = profile,
                                        memoriesState = memoriesState,
                                        bookmarks = bookmarksList,
                                        onTeacherCreateMemory = { pushSub(RoseVerseSubScreen.CreatePost(initialTab = 2)) },
                                        onStudentSubmitMemory = { caption, category, mediaData ->
                                            roseVm.submitMemory(profile, caption, category, mediaData)
                                        },
                                        onReact = { id -> roseVm.toggleReaction("memories", id) },
                                        onToggleBookmark = { id, title -> roseVm.toggleBookmark("memory", id, title) },
                                        onDeleteMemory = roseVm::deleteMemory,
                                        onHashtagClick = { tag -> pushSub(RoseVerseSubScreen.Hashtags(tag)) }
                                    )

                                    RoseTab.SPOTLIGHT -> SpotlightScreen(
                                        isTeacher = isTeacher,
                                        currentUserId = profile.userId,
                                        spotlightsState = spotlightsState,
                                        rojRockstarsState = rojRockstarsState,
                                        roster = rosterList,
                                        onCreateSpotlight = { pushSub(RoseVerseSubScreen.CreatePost(initialTab = 1)) },
                                        onCreateRojRockstar = { names, badge, reason ->
                                            roseVm.publishRojRockstar(profile, names, badge, reason)
                                        },
                                        onLikeRojRockstar = { id -> roseVm.toggleReaction("rojRockstars", id) },
                                        onDeleteRojRockstar = roseVm::deleteRojRockstar,
                                        onReact = { id -> roseVm.toggleReaction("spotlights", id) },
                                        onDelete = roseVm::deleteSpotlight,
                                        onHashtagClick = { tag -> pushSub(RoseVerseSubScreen.Hashtags(tag)) },
                                        onStudentClick = { pushSub(RoseVerseSubScreen.Students) }
                                    )

                                    RoseTab.PROFILE -> ProfileSettingsScreen(
                                        profile = profile,
                                        privateInfo = privateInfo,
                                        prefs = prefs,
                                        spotlights = spotlightsList,
                                        bookmarks = bookmarksList,
                                        isOwnerAdmin = roseVm.isOwnerAdmin,
                                        onUpdateProfile = { name, subject, hobbies, photoData, nickname, bio, statusTag, mascotMood, avatarFrame, profileTheme, showBirthday ->
                                            roseVm.updateProfile(
                                                displayName = name,
                                                favouriteSubject = subject,
                                                hobbies = hobbies,
                                                photoData = photoData,
                                                nickname = nickname,
                                                bio = bio,
                                                statusTag = statusTag,
                                                mascotMood = mascotMood,
                                                avatarFrame = avatarFrame,
                                                profileTheme = profileTheme,
                                                showBirthdayBanner = showBirthday
                                            )
                                        },
                                        onToggleReducedMotion = roseVm::toggleReducedMotion,
                                        onToggleSound = roseVm::toggleSoundEnabled,
                                        onToggleUiSounds = roseVm::toggleUiSounds,
                                        onToggleNotificationSounds = roseVm::toggleNotificationSounds,
                                        onToggleCelebrationSounds = roseVm::toggleCelebrationSounds,
                                        onUiVolumeChange = roseVm::setUiVolume,
                                        onNotificationVolumeChange = roseVm::setNotificationVolume,
                                        onCelebrationVolumeChange = roseVm::setCelebrationVolume,
                                        onToggleNotifications = roseVm::toggleNotificationsEnabled,
                                        onOpenReports = { pushSub(RoseVerseSubScreen.Reports) },
                                        onOpenTeacherCodes = { pushSub(RoseVerseSubScreen.TeacherCodes) },
                                        onSubmitSafetyReport = { targetType, targetId, reason ->
                                            roseVm.submitSafetyReport(targetType, targetId, reason)
                                        },
                                        onSignOut = onSignOut,
                                        onDeleteAccount = {
                                            roseVm.deleteAccount(onComplete = onSignOut)
                                        }
                                    )
                                }
                            }
                        }

                        // Compact floating "Ask RIA" AI companion pill on HOME, STUDY & STUDENTS tabs
                        if (selectedTab == RoseTab.HOME || selectedTab == RoseTab.STUDY || selectedTab == RoseTab.STUDENTS) {
                            AskRiaFloatingButton(
                                onClick = { pushSub(RoseVerseSubScreen.RiaChat) },
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 16.dp, bottom = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AskRiaFloatingButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bobY = rememberMascotBob(amplitudeDp = 3.5f, durationMs = 1900)
    val extra = RoseVerseTokens.extra
    val motion = LocalMotionSettings.current

    Surface(
        shape = RoundedCornerShape(50),
        color = Color.Transparent,
        border = BorderStroke(1.75.dp, extra.lavender.copy(alpha = 0.9f)),
        shadowElevation = 10.dp,
        modifier = modifier
            .offset(y = bobY.dp)
            .testTag("ask_ria_fab")
            .clip(RoundedCornerShape(50))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF42287A), Color(0xFF28194E))
                )
            )
            .then(
                if (!motion.reducedMotion) Modifier.shimmerSweep(durationMs = 3000, color = Color.White.copy(alpha = 0.18f))
                else Modifier
            )
            .clickable {
                RoseVerseSfx.sparkle(motion.soundEnabled)
                onClick()
            }
    ) {
        Row(
            modifier = Modifier.padding(start = 5.dp, end = 14.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.img_ria_avatar),
                contentDescription = "Ask RIA AI Assistant",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
            )
            Spacer(Modifier.width(7.dp))
            Text(
                text = "Ask RIA",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White
            )
            Spacer(Modifier.width(5.dp))
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = extra.gold,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
