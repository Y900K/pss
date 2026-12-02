package com.example

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ConcorPyqSection
import com.example.data.NetworkConnectivityObserver
import com.example.data.UserProfile
import com.example.data.configureAppCheck
import com.example.ui.components.BannerSeverity
import com.example.ui.components.LocalAdaptiveSpacing
import com.example.ui.screens.CbtScoreTrendExplorerScreen
import com.example.ui.components.SubtleRecoveryBanner
import com.example.ui.components.adaptiveSpacingForWidth
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.AppHealthConsoleScreen
import com.example.ui.screens.ExamLockDialog
import com.example.ui.screens.GamificationArenaScreen
import com.example.ui.screens.GoogleAuthScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.PracticeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.TodayScreen
import com.example.ui.screens.performGoogleSignOut
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.PsuPulseTheme
import com.example.viewmodel.StudyHubViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory Firebase App Check wiring BEFORE Compose UI or ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            PsuPulseTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PsuPulseRootGate()
                }
            }
        }
    }
}

@Composable
private fun PsuPulseRootGate() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var currentUser by remember { mutableStateOf(runCatching { Firebase.auth.currentUser }.getOrNull()) }
    var offlineLocalModeAccepted by rememberSaveable { mutableStateOf(false) }

    val authNetworkObserver = remember { NetworkConnectivityObserver(context) }
    val authNetworkStatus by authNetworkObserver.status.collectAsStateWithLifecycle()

    DisposableEffect(Unit) {
        authNetworkObserver.start()
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                offlineLocalModeAccepted = false
            }
        }
        val authInstance = runCatching { Firebase.auth }.getOrNull()
        authInstance?.addAuthStateListener(listener)
        onDispose {
            authInstance?.removeAuthStateListener(listener)
            authNetworkObserver.stop()
        }
    }

    if (currentUser == null && !offlineLocalModeAccepted) {
        GoogleAuthScreen(
            isOnline = authNetworkStatus.isOnline,
            onContinueOfflineLocalOnly = { offlineLocalModeAccepted = true }
        )
    } else {
        val sessionKey = currentUser?.uid ?: "local_offline_session"
        key(sessionKey) {
            PsuPulsePersonalShell(
                sessionKey = sessionKey,
                onRequestGoogleSignIn = { offlineLocalModeAccepted = false },
                onSignOutGoogle = {
                    scope.launch {
                        performGoogleSignOut(context)
                        offlineLocalModeAccepted = false
                    }
                }
            )
        }
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

@Composable
private fun PsuPulsePersonalShell(
    sessionKey: String,
    onRequestGoogleSignIn: () -> Unit,
    onSignOutGoogle: () -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val vm: StudyHubViewModel = viewModel(
        key = sessionKey,
        factory = StudyHubViewModel.factory(application)
    )

    // Midnight rollover & live diagnostic refresh whenever user returns to the app
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        vm.refreshDateBoundaryIfNeeded()
        vm.refreshDiagnostics(context)
    }

    // Auto-pause active CBT mock timer & checkpoint draft immediately when phone locks or app backgrounds
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) {
        vm.onAppBackgrounded()
    }

    val profile by vm.profile.collectAsStateWithLifecycle()
    val topics by vm.syllabusTopics.collectAsStateWithLifecycle()
    val cachedLessons by vm.cachedVisualLessons.collectAsStateWithLifecycle()
    val mocks by vm.mockTests.collectAsStateWithLifecycle()
    val appliedExams by vm.appliedExams.collectAsStateWithLifecycle()
    val todayBriefing by vm.todayBriefing.collectAsStateWithLifecycle()
    val weeklySprints by vm.weeklySprints.collectAsStateWithLifecycle()
    val trackedUniqueQuizCount by vm.trackedUniqueQuizCount.collectAsStateWithLifecycle()

    val levelStatus by vm.levelStatus.collectAsStateWithLifecycle()
    val badgeProgressList by vm.badgeProgressList.collectAsStateWithLifecycle()
    val dailyStreakState by vm.dailyStreakState.collectAsStateWithLifecycle()
    val dailyGoalWidgetState by vm.dailyGoalWidgetState.collectAsStateWithLifecycle()
    val psuJobNotifications by vm.psuJobNotifications.collectAsStateWithLifecycle()
    val jobAlertReminders by vm.jobAlertReminders.collectAsStateWithLifecycle()
    val coreHrFlashcards by vm.coreHrFlashcards.collectAsStateWithLifecycle()
    val difficultFlashcards by vm.difficultFlashcards.collectAsStateWithLifecycle()
    val analyticsState by vm.analyticsState.collectAsStateWithLifecycle()
    val forecastState by vm.forecastState.collectAsStateWithLifecycle()
    val forecastAiState by vm.forecastAiState.collectAsStateWithLifecycle()
    val systemHealth by vm.systemHealth.collectAsStateWithLifecycle()
    val networkStatus by vm.networkStatus.collectAsStateWithLifecycle()
    val cloudSyncState by vm.cloudSyncState.collectAsStateWithLifecycle()
    val diagnosticsReport by vm.diagnosticsReport.collectAsStateWithLifecycle()
    val appUpdateState by vm.appUpdateState.collectAsStateWithLifecycle()

    val briefingAiState by vm.briefingAiState.collectAsStateWithLifecycle()
    val lessonAiState by vm.lessonAiState.collectAsStateWithLifecycle()
    val quizAiState by vm.quizAiState.collectAsStateWithLifecycle()
    val reportAiState by vm.reportAiState.collectAsStateWithLifecycle()
    val examLockSyncState by vm.examLockSyncState.collectAsStateWithLifecycle()
    val liveReportText by vm.liveReportText.collectAsStateWithLifecycle()
    val liveReportProvider by vm.liveReportProvider.collectAsStateWithLifecycle()
    val activeQuiz by vm.activeQuiz.collectAsStateWithLifecycle()
    val savedQuizDraft by vm.savedQuizDraft.collectAsStateWithLifecycle()
    val dualAiHealth by vm.dualAiHealth.collectAsStateWithLifecycle()

    val statusBanner by vm.statusBanner.collectAsStateWithLifecycle()
    val errorBanner by vm.errorBanner.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showGamificationArena by rememberSaveable { mutableStateOf(false) }
    var showHealthConsole by rememberSaveable { mutableStateOf(false) }
    var showTrendExplorer by rememberSaveable { mutableStateOf(false) }
    var showExamLockDialog by remember { mutableStateOf(false) }
    var offlinePillDismissed by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(networkStatus.isOnline) {
        if (networkStatus.isOnline) {
            offlinePillDismissed = false
        }
    }

    val activeProfile = profile ?: UserProfile()

    BackHandler(enabled = selectedTab != 0 && activeQuiz == null && !showGamificationArena && !showHealthConsole && !showTrendExplorer) {
        selectedTab = 0
    }

    LaunchedEffect(statusBanner) {
        statusBanner?.let {
            snackbarHostState.showSnackbar(it)
            vm.clearStatusBanner()
        }
    }

    val tabs = remember {
        listOf(
            NavTab("Today", Icons.Filled.WbSunny, Icons.Outlined.WbSunny),
            NavTab("Learn", Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook),
            NavTab("Practice", Icons.Filled.Quiz, Icons.Outlined.Quiz),
            NavTab("Analytics", Icons.AutoMirrored.Filled.TrendingUp, Icons.AutoMirrored.Outlined.TrendingUp),
            NavTab("Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val hideChrome = activeQuiz != null || showGamificationArena || showHealthConsole || showTrendExplorer

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val adaptive = adaptiveSpacingForWidth(maxWidth)
        val useRail = maxWidth >= 600.dp

        CompositionLocalProvider(LocalAdaptiveSpacing provides adaptive) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (!useRail && !hideChrome) {
                        NavigationBar {
                            tabs.forEachIndexed { idx, tab ->
                                NavigationBarItem(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    icon = {
                                        Icon(
                                            imageVector = if (selectedTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (useRail && !hideChrome) {
                        NavigationRail(modifier = Modifier.fillMaxHeight()) {
                            tabs.forEachIndexed { idx, tab ->
                                NavigationRailItem(
                                    selected = selectedTab == idx,
                                    onClick = { selectedTab = idx },
                                    icon = {
                                        Icon(
                                            imageVector = if (selectedTab == idx) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Column(
                            modifier = Modifier
                                .widthIn(max = adaptive.maxContentWidth)
                                .fillMaxSize()
                        ) {
                            // Slim 1-line Dismissible Offline Status Pill (auto-reappears on next offline drop)
                            AnimatedVisibility(visible = !networkStatus.isOnline && !offlinePillDismissed) {
                                Surface(
                                    color = AmberWarning.copy(alpha = 0.16f),
                                    shape = RoundedCornerShape(999.dp),
                                    border = androidx.compose.foundation.BorderStroke(
                                        width = 1.dp,
                                        color = AmberWarning.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            start = adaptive.screenPaddingH,
                                            end = adaptive.screenPaddingH,
                                            top = 6.dp,
                                            bottom = 2.dp
                                        )
                                        .testTag("live_offline_banner")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.WifiOff,
                                            contentDescription = "Offline mode",
                                            tint = AmberWarning,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "Offline • On-device study active",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(
                                            onClick = { offlinePillDismissed = true },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .testTag("dismiss_offline_pill_btn")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Close,
                                                contentDescription = "Dismiss offline notice",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(15.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            SubtleRecoveryBanner(
                                visible = !errorBanner.isNullOrBlank(),
                                message = errorBanner.orEmpty(),
                                severity = BannerSeverity.ERROR,
                                onAutoHeal = {
                                    vm.clearErrorBanner()
                                    vm.runSystemIntegrityRepair()
                                },
                                onDismiss = { vm.clearErrorBanner() },
                                testTagPrefix = "global_recovery_banner",
                                modifier = Modifier.padding(
                                    start = adaptive.screenPaddingH,
                                    end = adaptive.screenPaddingH,
                                    top = if (!errorBanner.isNullOrBlank()) 6.dp else 0.dp
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                when {
                                    showHealthConsole -> {
                                        AppHealthConsoleScreen(
                                            report = diagnosticsReport,
                                            updateState = appUpdateState,
                                            onRefresh = { vm.refreshDiagnostics(context) },
                                            onCheckForUpdate = { vm.checkForAppUpdate() },
                                            onSyncCloudNow = { vm.syncCloudNow() },
                                            onOpenGoogleSignIn = {
                                                showHealthConsole = false
                                                onRequestGoogleSignIn()
                                            },
                                            onRunIntegrityRepair = {
                                                vm.runSystemIntegrityRepair()
                                                vm.refreshDiagnostics(context)
                                            },
                                            onClearCrashReport = { vm.clearCrashReport(context) },
                                            onBack = { showHealthConsole = false }
                                        )
                                    }
                                    showTrendExplorer -> {
                                        CbtScoreTrendExplorerScreen(
                                            mocks = mocks,
                                            onStartConcorPyq = {
                                                showTrendExplorer = false
                                                selectedTab = 2
                                                vm.launchConcorPyqMock(
                                                    section = ConcorPyqSection.FULL_PAPER,
                                                    negativeMarking = activeProfile.lockedExamNegativeMarking
                                                )
                                            },
                                            onBack = { showTrendExplorer = false }
                                        )
                                    }
                                    showGamificationArena -> {
                                        GamificationArenaScreen(
                                            profile = activeProfile,
                                            levelStatus = levelStatus,
                                            badges = badgeProgressList,
                                            weeklySprints = weeklySprints,
                                            analytics = analyticsState,
                                            onBack = { showGamificationArena = false }
                                        )
                                    }
                                    else -> {
                                        when (selectedTab) {
                                            0 -> TodayScreen(
                                                profile = profile,
                                                topics = topics,
                                                mocks = mocks,
                                                appliedExams = appliedExams,
                                                todayBriefing = todayBriefing,
                                                dailyStreakState = dailyStreakState,
                                                dailyGoalWidgetState = dailyGoalWidgetState,
                                                psuJobNotifications = psuJobNotifications,
                                                jobAlertReminders = jobAlertReminders,
                                                levelStatus = levelStatus,
                                                badges = badgeProgressList,
                                                briefingAiState = briefingAiState,
                                                examLockSyncState = examLockSyncState,
                                                onCheckInDailyStreak = { vm.checkInDailyStreak() },
                                                onGenerateBriefing = { vm.generateMorningBriefing() },
                                                onToggleBriefingItem = { vm.toggleBriefingItem(it) },
                                                onOpenLearnTab = { selectedTab = 1 },
                                                onOpenPracticeTab = { selectedTab = 2 },
                                                onOpenTrendExplorer = { showTrendExplorer = true },
                                                onOpenGamificationArena = { showGamificationArena = true },
                                                onOpenExamLockDialog = { showExamLockDialog = true },
                                                onTrackJobAlert = { alert, lockImmediately ->
                                                    vm.trackJobAlertAsExam(alert, lockImmediately)
                                                },
                                                onScheduleJobAlertReminder = { alert, preset ->
                                                    vm.scheduleJobAlertReminder(context, alert, preset)
                                                },
                                                onCancelJobAlertReminder = { alertId, shortOrg ->
                                                    vm.cancelJobAlertReminder(context, alertId, shortOrg)
                                                },
                                                onSendMockJobAlertPreview = { alert ->
                                                    vm.sendMockJobAlertPreview(context, alert)
                                                },
                                                onSaveCustomJobAlert = { org, cat, role, vac, pay, dl, portal, syl, advt ->
                                                    vm.saveCustomJobAlert(
                                                        organization = org,
                                                        psuCategory = cat,
                                                        roleTitle = role,
                                                        vacanciesLabel = vac,
                                                        payScale = pay,
                                                        deadlineDate = dl,
                                                        portalHint = portal,
                                                        syllabusOverlap = syl,
                                                        advtRef = advt
                                                    )
                                                },
                                                onDeleteCustomJobAlert = { alertId, shortOrg ->
                                                    vm.deleteCustomJobAlert(context, alertId, shortOrg)
                                                },
                                                onAutoHeal = { vm.runSystemIntegrityRepair() }
                                            )
                                            1 -> LearnScreen(
                                                topics = topics,
                                                cachedLessons = cachedLessons,
                                                coreHrFlashcards = coreHrFlashcards,
                                                difficultFlashcards = difficultFlashcards,
                                                lockedExamCohortKey = activeProfile.lockedExamCohortKey,
                                                lockedExamTitle = activeProfile.lockedExamTitle,
                                                lessonAiState = lessonAiState,
                                                resolveLesson = { vm.resolveVisualLesson(it) },
                                                computeTopicDifficulty = { vm.computeTopicDifficulty(it) },
                                                onGenerateVisualLesson = { vm.generateDeepVisualLesson(it) },
                                                onUpdateTopicStatus = { t, st -> vm.updateSyllabusTopicStatus(t, st) },
                                                onQuickCheckCorrect = { vm.awardQuickCheckXp() },
                                                onToggleDifficultFlashcard = { card -> vm.toggleDifficultFlashcard(card) },
                                                onMasterFlashcard = { card, awardXp -> vm.masterFlashcard(card, awardXp) },
                                                onAddCustomTopic = { d, t, tag -> vm.addCustomTopic(d, t, tag) },
                                                onQuizTopic = { topic ->
                                                    selectedTab = 2
                                                    vm.launchAiQuiz(
                                                        domain = topic.domain,
                                                        focusTopic = topic.title,
                                                        examBlueprint = "LOCKED_EXAM",
                                                        difficulty = "AUTO",
                                                        questionCount = 5,
                                                        negativeMarking = activeProfile.lockedExamNegativeMarking
                                                    )
                                                },
                                                onAutoHeal = { vm.runSystemIntegrityRepair() }
                                            )
                                            2 -> PracticeScreen(
                                                profile = profile,
                                                topics = topics,
                                                mocks = mocks,
                                                trackedUniqueQuizCount = trackedUniqueQuizCount,
                                                activeQuiz = activeQuiz,
                                                savedQuizDraft = savedQuizDraft,
                                                quizAiState = quizAiState,
                                                computeDomainDifficulty = { vm.computeDomainDifficulty(it) },
                                                onLaunchAiQuiz = { dom, focus, bp, diff, count, neg ->
                                                    vm.launchAiQuiz(dom, focus, bp, diff, count, neg)
                                                },
                                                onLaunchConcorPyq = { section, neg ->
                                                    vm.launchConcorPyqMock(section, neg)
                                                },
                                                onResumeSavedDraft = { vm.resumeSavedQuizDraft() },
                                                onDiscardSavedDraft = { vm.discardSavedQuizDraft() },
                                                onTogglePauseQuiz = { vm.togglePauseActiveQuiz() },
                                                onSelectAnswer = { qIdx, oIdx -> vm.selectQuizAnswer(qIdx, oIdx) },
                                                onClearAnswer = { qIdx -> vm.clearQuizAnswer(qIdx) },
                                                onToggleMarkReview = { qIdx -> vm.toggleMarkForReview(qIdx) },
                                                onGoToQuestion = { qIdx -> vm.goToQuizQuestion(qIdx) },
                                                onSubmitQuiz = { vm.submitActiveQuiz() },
                                                onCloseQuiz = { vm.closeActiveQuiz() },
                                                onLogExternalMock = { title, bp, dom, tot, corr, wr, neg, mins, weak, notes ->
                                                    vm.logExternalMock(title, bp, dom, tot, corr, wr, neg, mins, weak, notes)
                                                },
                                                onDeleteMock = { vm.deleteMock(it) },
                                                onAutoHeal = { vm.runSystemIntegrityRepair() }
                                            )
                                            3 -> AnalyticsScreen(
                                                topics = topics,
                                                analytics = analyticsState,
                                                forecastState = forecastState,
                                                forecastAiState = forecastAiState,
                                                todayBriefing = todayBriefing,
                                                reportAiState = reportAiState,
                                                liveReportText = liveReportText,
                                                liveReportProvider = liveReportProvider,
                                                onGenerateTrendReport = { vm.generateImprovementTrendReport() },
                                                onSelectForecastCohort = { vm.selectForecastCohort(it) },
                                                onSelectForecastHorizon = { vm.selectForecastHorizon(it) },
                                                onSelectBacktestSplit = { vm.selectBacktestSplit(it) },
                                                onSaveBacktestSnapshot = { vm.runAndSaveBacktest() },
                                                onGenerateAiForecastBrief = { vm.generateAiForecastBrief() },
                                                onDrillWeakDomain = { weakDomain ->
                                                    selectedTab = 2
                                                    vm.launchAiQuiz(
                                                        domain = weakDomain,
                                                        focusTopic = "Weak-Area Remedial Drill",
                                                        examBlueprint = "LOCKED_EXAM",
                                                        difficulty = "AUTO",
                                                        questionCount = 5,
                                                        negativeMarking = activeProfile.lockedExamNegativeMarking
                                                    )
                                                },
                                                onDrillPredictedDomain = { domain, focusTheme ->
                                                    selectedTab = 2
                                                    val bp = if (forecastState.selectedCohortKey == "BHEL_ET_HR_2026") {
                                                        "BHEL_ET_HR_2026"
                                                    } else {
                                                        "LOCKED_EXAM"
                                                    }
                                                    vm.launchAiQuiz(
                                                        domain = domain,
                                                        focusTopic = focusTheme,
                                                        examBlueprint = bp,
                                                        difficulty = "AUTO",
                                                        questionCount = 5,
                                                        negativeMarking = activeProfile.lockedExamNegativeMarking
                                                    )
                                                },
                                                onReviewLearnTab = { selectedTab = 1 },
                                                onOpenTrendExplorer = { showTrendExplorer = true },
                                                onExportPdf = { vm.exportPdfReport(context) },
                                                onExportCsv = { vm.exportCsvData(context) },
                                                onAutoHeal = { vm.runSystemIntegrityRepair() }
                                            )
                                            4 -> ProfileScreen(
                                                profile = profile,
                                                appliedExams = appliedExams,
                                                dualAiHealth = dualAiHealth,
                                                systemHealth = systemHealth,
                                                cloudSyncState = cloudSyncState,
                                                diagnosticsReport = diagnosticsReport,
                                                onSyncCloudNow = { vm.syncCloudNow() },
                                                onOpenGoogleSignIn = onRequestGoogleSignIn,
                                                onSignOutGoogle = onSignOutGoogle,
                                                onOpenHealthConsole = {
                                                    vm.refreshDiagnostics(context)
                                                    showHealthConsole = true
                                                },
                                                onVerifyDualAi = { vm.verifyDualAiProviders() },
                                                onRunNvidiaFallbackTest = { vm.runNvidiaFallbackDrill() },
                                                onRunIntegrityRepair = { vm.runSystemIntegrityRepair() },
                                                onOpenExamLockDialog = { showExamLockDialog = true },
                                                onLockAppliedExam = { vm.lockExamAndSyncEcosystem(it) },
                                                onSaveProfile = { name, disc, exp, qual, cat, focus, psus, goal, bEn, bHr, bMin, jobEn ->
                                                    vm.saveCandidateProfile(
                                                        context, name, disc, exp, qual, cat, focus, psus, goal, bEn, bHr, bMin, jobEn
                                                    )
                                                },
                                                onSendTestNotification = { vm.sendTestBriefingNotification(context) },
                                                onSaveAppliedExam = { vm.saveAppliedExam(it) },
                                                onDeleteAppliedExam = { vm.deleteAppliedExam(it) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (showExamLockDialog) {
                ExamLockDialog(
                    currentLockedCohortKey = activeProfile.lockedExamCohortKey,
                    onDismiss = { showExamLockDialog = false },
                    onLockPreset = { preset -> vm.lockPresetExam(preset) },
                    onLockCustomExam = { exam -> vm.lockExamAndSyncEcosystem(exam) }
                )
            }
        }
    }
}
