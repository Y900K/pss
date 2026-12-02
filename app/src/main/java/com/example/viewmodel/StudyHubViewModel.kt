package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ActiveQuizSession
import com.example.data.AdaptiveDifficultyEngine
import com.example.data.AdaptiveDifficultyProfile
import com.example.data.AnalyticsDashboardState
import com.example.data.AppDiagnosticsEngine
import com.example.data.AppHealthDiagnosticsReport
import com.example.data.AppUpdateCheckState
import com.example.data.AppliedExam
import com.example.data.BacktestSplitMode
import com.example.data.BadgeProgress
import com.example.data.CloudSyncCoordinator
import com.example.data.CloudSyncState
import com.example.data.ConcorPyqCatalog
import com.example.data.ConcorPyqSection
import com.example.data.CoreHrFlashcardItem
import com.example.data.CrashShieldHandler
import com.example.data.CurriculumCatalog
import com.example.data.CustomJobAlert
import com.example.data.DailyBriefing
import com.example.data.DailyStreakDashboardState
import com.example.data.DailyStudyPlanWidgetEngine
import com.example.data.DailyStudyPlanWidgetState
import com.example.data.DateUtil
import com.example.data.DomainAnalyticsSummary
import com.example.data.DualAiHealthReport
import com.example.data.ExamPreset
import com.example.data.ExamStage
import com.example.data.ForecastHorizon
import com.example.data.ForecastStudioState
import com.example.data.GamificationEngine
import com.example.data.GeminiAiRepository
import com.example.data.GitHubUpdateChecker
import com.example.data.HistoricalComparisonStats
import com.example.data.JobAlertReminder
import com.example.data.JobOpeningAlert
import com.example.data.JobReminderPreset
import com.example.data.LevelStatus
import com.example.data.MockTestRecord
import com.example.data.MultiIntervalForecastEngine
import com.example.data.NetworkConnectivityObserver
import com.example.data.NetworkStatus
import com.example.data.PsuJobAlertEngine
import com.example.data.PsuJobNotification
import com.example.data.RepairLogEntry
import com.example.data.SelfHealingVault
import com.example.data.StreakAndFlashcardEngine
import com.example.data.StudyLocalRepository
import com.example.data.SyllabusTopic
import com.example.data.SystemHealthState
import com.example.data.TopicStatus
import com.example.data.UserProfile
import com.example.data.VisualLesson
import com.example.data.WeeklySprint
import com.example.export.ReportExporter
import com.example.notifications.DailyBriefingReceiver
import com.example.notifications.DailyBriefingScheduler
import com.example.widget.StudyPlanWidgetUpdater
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONObject

sealed interface AiTaskState {
    data object Idle : AiTaskState
    data class Loading(val label: String) : AiTaskState
    data class Error(val message: String) : AiTaskState
}

@OptIn(ExperimentalCoroutinesApi::class)
class StudyHubViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val localRepo = StudyLocalRepository(application)
    private val aiRepo = GeminiAiRepository()
    private val networkObserver = NetworkConnectivityObserver(application)
    private val cloudSync = CloudSyncCoordinator(application)

    // Reactive calendar date key (fixes frozen midnight rollover when app stays alive across days)
    private val _currentDateKey = MutableStateFlow(DateUtil.todayKey())
    private val todayKey: String get() = _currentDateKey.value

    val networkStatus: StateFlow<NetworkStatus> = networkObserver.status
    val cloudSyncState: StateFlow<CloudSyncState> = cloudSync.state

    // --- Core Reactive Room StateFlows ---

    val profile: StateFlow<UserProfile?> = localRepo.observeProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val syllabusTopics: StateFlow<List<SyllabusTopic>> = localRepo.observeSyllabusTopics()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val cachedVisualLessons: StateFlow<Map<String, VisualLesson>> = localRepo.observeVisualLessons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val mockTests: StateFlow<List<MockTestRecord>> = localRepo.observeMockTests()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val appliedExams: StateFlow<List<AppliedExam>> = localRepo.observeAppliedExams()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val todayBriefing: StateFlow<DailyBriefing?> = _currentDateKey
        .flatMapLatest { dateKey -> localRepo.observeTodayBriefing(dateKey) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val weeklySprints: StateFlow<List<WeeklySprint>> = localRepo.observeWeeklySprints()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val trackedUniqueQuizCount: StateFlow<Int> = localRepo.observeTrackedQuizQuestionCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val forecastSnapshotsCount: StateFlow<Int> = localRepo.observeForecastSnapshotsCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    private val recentRepairLogs: StateFlow<List<RepairLogEntry>> = localRepo.observeRecentRepairLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val difficultFlashcards: StateFlow<List<CoreHrFlashcardItem>> = localRepo.observeDifficultFlashcards()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val savedQuizDraft: StateFlow<ActiveQuizSession?> = localRepo.observeActiveQuizDraft()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val customJobAlerts: StateFlow<List<CustomJobAlert>> = localRepo.observeCustomJobAlerts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val coreHrFlashcards: StateFlow<List<CoreHrFlashcardItem>> = combine(
        syllabusTopics,
        cachedVisualLessons
    ) { topics, lessons ->
        StreakAndFlashcardEngine.buildCoreHrFlashcards(topics, lessons)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StreakAndFlashcardEngine.buildCoreHrFlashcards(emptyList(), emptyMap())
    )

    val dailyStreakState: StateFlow<DailyStreakDashboardState> = combine(
        profile,
        _currentDateKey
    ) { p, _ ->
        StreakAndFlashcardEngine.computeDailyStreakDashboard(p ?: UserProfile())
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        StreakAndFlashcardEngine.computeDailyStreakDashboard(UserProfile())
    )

    val dailyGoalWidgetState: StateFlow<DailyStudyPlanWidgetState> = combine(
        profile,
        todayBriefing,
        mockTests,
        _currentDateKey
    ) { p, briefing, mocks, dateKey ->
        DailyStudyPlanWidgetEngine.computeState(
            profile = p,
            todayBriefing = briefing,
            mocks = mocks,
            todayKey = dateKey
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        DailyStudyPlanWidgetState()
    )

    val jobAlertReminders: StateFlow<Map<String, JobAlertReminder>> = localRepo.observeJobAlertReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val psuJobNotifications: StateFlow<List<PsuJobNotification>> = combine(
        customJobAlerts,
        _currentDateKey
    ) { custom, _ ->
        PsuJobAlertEngine.mergeCuratedAndCustom(
            curated = PsuJobAlertEngine.latestPsuHrNotifications(),
            customAlerts = custom
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        PsuJobAlertEngine.latestPsuHrNotifications()
    )

    private val _diagnosticsReport = MutableStateFlow(AppHealthDiagnosticsReport())
    val diagnosticsReport: StateFlow<AppHealthDiagnosticsReport> = _diagnosticsReport.asStateFlow()

    private val _appUpdateState = MutableStateFlow(AppUpdateCheckState())
    val appUpdateState: StateFlow<AppUpdateCheckState> = _appUpdateState.asStateFlow()

    // --- Multi-Interval Forecast Studio Controls ---

    private val _selectedForecastCohort = MutableStateFlow("BHEL_ET_HR_2026")
    private val _selectedForecastHorizon = MutableStateFlow(ForecastHorizon.NEXT_2026_27)
    private val _selectedBacktestSplit = MutableStateFlow(BacktestSplitMode.TRAIN_5Y_TEST_1Y)
    private val _forecastBriefText = MutableStateFlow("")
    private val _forecastBriefProvider = MutableStateFlow("")

    private val _forecastAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val forecastAiState: StateFlow<AiTaskState> = _forecastAiState.asStateFlow()

    val forecastState: StateFlow<ForecastStudioState> = combine(
        combine(_selectedForecastCohort, _selectedForecastHorizon, _selectedBacktestSplit) { c, h, s ->
            Triple(c, h, s)
        },
        combine(mockTests, forecastSnapshotsCount, _forecastBriefText, _forecastBriefProvider) { m, cnt, brief, prov ->
            ForecastExtras(m, cnt, brief, prov)
        }
    ) { (cohort, horizon, split), extras ->
        MultiIntervalForecastEngine.buildForecastState(
            cohortKey = cohort,
            horizon = horizon,
            splitMode = split,
            userMocks = extras.mocks,
            savedSnapshotsCount = extras.snapshotsCount,
            aiBrief = extras.briefText,
            aiProvider = extras.provider
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        MultiIntervalForecastEngine.buildForecastState(
            cohortKey = "BHEL_ET_HR_2026",
            horizon = ForecastHorizon.NEXT_2026_27,
            splitMode = BacktestSplitMode.TRAIN_5Y_TEST_1Y,
            userMocks = emptyList(),
            savedSnapshotsCount = 0
        )
    )

    // --- Fault-Isolated System Health & Self-Healing Telemetry ---

    private val _integrityChecking = MutableStateFlow(false)
    private val _lastBackupTick = MutableStateFlow(0L)

    val systemHealth: StateFlow<SystemHealthState> = combine(
        combine(syllabusTopics, mockTests, appliedExams) { t, m, e -> t.size + m.size + e.size + 1 },
        recentRepairLogs,
        _integrityChecking,
        _lastBackupTick
    ) { recordCount, logs, checking, backupTick ->
        val backupTs = maxOf(backupTick, localRepo.getLastBackupTimestamp())
        val autoRepairs = logs.count { it.severity == "AUTO_REPAIRED" || it.severity == "FALLBACK_USED" }
        val headline = when {
            checking -> "Running non-destructive integrity verification..."
            backupTs > 0L -> "Vault Active • Atomic Backup Verified"
            else -> "All Modules Isolated & Healthy"
        }
        SystemHealthState(
            healthy = true,
            statusHeadline = headline,
            lastBackupTimestampMillis = backupTs,
            protectedRecordsCount = recordCount,
            autoRepairsCount = autoRepairs,
            recentEvents = logs,
            checking = checking
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SystemHealthState())

    // --- Derived Gamification & Comprehensive Analytics State ---

    val levelStatus: StateFlow<LevelStatus> = profile.combine(weeklySprints) { p, _ ->
        GamificationEngine.computeLevel(p?.totalXp ?: 0L)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GamificationEngine.computeLevel(0L))

    val badgeProgressList: StateFlow<List<BadgeProgress>> = combine(
        profile, syllabusTopics, mockTests, todayBriefing
    ) { p, topics, mocks, briefing ->
        GamificationEngine.evaluateBadges(
            profile = p ?: UserProfile(),
            topics = topics,
            mocks = mocks,
            todayBriefing = briefing
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val analyticsState: StateFlow<AnalyticsDashboardState> = combine(
        mockTests, syllabusTopics, weeklySprints
    ) { mocks, topics, sprints ->
        computeAnalyticsDashboard(mocks, topics, sprints)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsDashboardState())

    // --- Transient AI, Quiz, Exam-Lock & Notification UI States ---

    private val _briefingAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val briefingAiState: StateFlow<AiTaskState> = _briefingAiState.asStateFlow()

    private val _lessonAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val lessonAiState: StateFlow<AiTaskState> = _lessonAiState.asStateFlow()

    private val _quizAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val quizAiState: StateFlow<AiTaskState> = _quizAiState.asStateFlow()

    private val _reportAiState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val reportAiState: StateFlow<AiTaskState> = _reportAiState.asStateFlow()

    private val _examLockSyncState = MutableStateFlow<AiTaskState>(AiTaskState.Idle)
    val examLockSyncState: StateFlow<AiTaskState> = _examLockSyncState.asStateFlow()

    private val _liveReportText = MutableStateFlow("")
    val liveReportText: StateFlow<String> = _liveReportText.asStateFlow()

    private val _liveReportProvider = MutableStateFlow("")
    val liveReportProvider: StateFlow<String> = _liveReportProvider.asStateFlow()

    private val _activeQuiz = MutableStateFlow<ActiveQuizSession?>(null)
    val activeQuiz: StateFlow<ActiveQuizSession?> = _activeQuiz.asStateFlow()

    private val _dualAiHealth = MutableStateFlow(DualAiHealthReport())
    val dualAiHealth: StateFlow<DualAiHealthReport> = _dualAiHealth.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _errorBanner = MutableStateFlow<String?>(null)
    val errorBanner: StateFlow<String?> = _errorBanner.asStateFlow()

    private var timerJob: Job? = null
    private var autoBriefingChecked = false

    init {
        networkObserver.start()
        viewModelScope.launch {
            SelfHealingVault.runIsolated("AppInit") {
                localRepo.ensureInitialized()
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                cloudSync.refreshAuthState()
                if (cloudSync.state.value.isSignedIn && networkObserver.status.value.isOnline) {
                    cloudSync.syncAll(localRepo)
                }
                val p = localRepo.getProfileOnce()
                if (p != null) {
                    _selectedForecastCohort.value = MultiIntervalForecastEngine.resolveCohortKey(p.lockedExamCohortKey)
                    if (p.briefingEnabled) {
                        DailyBriefingScheduler.scheduleDailyBriefing(
                            getApplication(),
                            p.briefingHour.toInt(),
                            p.briefingMinute.toInt()
                        )
                    }
                }
                if (!autoBriefingChecked) {
                    autoBriefingChecked = true
                    val existingToday = localRepo.getBriefingOnce(todayKey)
                    if (existingToday == null) {
                        generateMorningBriefing(silentOnError = true)
                    }
                }
                refreshDiagnostics(getApplication())
            }.onFailure { err ->
                localRepo.logRepairEvent(
                    module = "StartupInit",
                    issue = err.localizedMessage ?: "Startup task error",
                    action = "Isolated startup error; kept UI & existing data intact",
                    severity = "AUTO_REPAIRED"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        networkObserver.stop()
        timerJob?.cancel()
    }

    fun clearStatusBanner() { _statusBanner.value = null }
    fun clearErrorBanner() { _errorBanner.value = null }

    /**
     * Called on Activity ON_RESUME to handle midnight rollover seamlessly and refresh live diagnostics.
     */
    fun refreshDateBoundaryIfNeeded() {
        val nowKey = DateUtil.todayKey()
        if (_currentDateKey.value != nowKey) {
            _currentDateKey.value = nowKey
            viewModelScope.launch {
                SelfHealingVault.runIsolated("MidnightRollover") {
                    val existing = localRepo.getBriefingOnce(nowKey)
                    if (existing == null) {
                        generateMorningBriefing(silentOnError = true)
                    }
                }
            }
        }
        networkObserver.refreshNow()
        cloudSync.refreshAuthState()
    }

    fun refreshDiagnostics(context: Context) {
        val net = networkObserver.refreshNow()
        cloudSync.refreshAuthState()
        _diagnosticsReport.value = AppDiagnosticsEngine.collectReport(
            context = context,
            networkStatus = net,
            cloudSyncState = cloudSync.state.value,
            activeRemindersCount = jobAlertReminders.value.size,
            customAlertsCount = customJobAlerts.value.size,
            savedQuizDraft = savedQuizDraft.value,
            vaultBackupTimestampMillis = maxOf(_lastBackupTick.value, localRepo.getLastBackupTimestamp()),
            protectedRecordsCount = systemHealth.value.protectedRecordsCount
        )
    }

    fun clearCrashReport(context: Context) {
        CrashShieldHandler.clearCrashReport(context)
        refreshDiagnostics(context)
        _statusBanner.value = "Crash diagnostic log cleared."
    }

    fun syncCloudNow(silent: Boolean = false) {
        viewModelScope.launch {
            if (!networkObserver.refreshNow().isOnline) {
                if (!silent) {
                    _statusBanner.value = "Offline — your progress is safely stored on-device and will sync when back online."
                }
                refreshDiagnostics(getApplication())
                return@launch
            }
            cloudSync.refreshAuthState()
            val res = cloudSync.syncAll(localRepo)
            _lastBackupTick.value = localRepo.getLastBackupTimestamp()
            refreshDiagnostics(getApplication())
            if (!silent) {
                res.onSuccess { merged ->
                    _statusBanner.value = "Cloud sync complete • $merged record(s) backed up to Google Cloud!"
                }.onFailure { err ->
                    _errorBanner.value = err.localizedMessage ?: "Cloud sync paused — local Room backup intact."
                }
            }
        }
    }

    fun onSignedInRefresh() {
        cloudSync.refreshAuthState()
        syncCloudNow(silent = false)
    }

    private fun isCloudSyncReady(): Boolean =
        cloudSync.state.value.isSignedIn && networkObserver.status.value.isOnline

    private fun pushCloudProfileInBackground() {
        if (!isCloudSyncReady()) return
        viewModelScope.launch {
            localRepo.getProfileOnce()?.let { cloudSync.pushProfile(it) }
        }
    }

    // --- Owner-Managed Custom PSU HR Job Alerts ---

    fun saveCustomJobAlert(
        existingId: String = "",
        organization: String,
        psuCategory: String,
        roleTitle: String,
        vacanciesLabel: String,
        payScale: String,
        deadlineDate: String,
        portalHint: String,
        syllabusOverlap: String,
        advtRef: String
    ): String? {
        val validated = PsuJobAlertEngine.validateAndBuildCustomAlert(
            existingId = existingId,
            organization = organization,
            psuCategory = psuCategory,
            roleTitle = roleTitle,
            vacanciesLabel = vacanciesLabel,
            payScale = payScale,
            deadlineDate = deadlineDate,
            portalHint = portalHint,
            syllabusOverlap = syllabusOverlap,
            advtRef = advtRef
        )
        val alert = validated.getOrElse { return it.localizedMessage ?: "Invalid alert details." }
        viewModelScope.launch {
            SelfHealingVault.runIsolated("SaveCustomAlert") {
                localRepo.saveCustomJobAlert(alert)
                if (cloudSync.state.value.isSignedIn && networkObserver.status.value.isOnline) {
                    cloudSync.pushCustomJobAlert(alert)
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                refreshDiagnostics(getApplication())
                _statusBanner.value = "Saved custom alert: ${alert.shortOrg} (closes ${alert.deadlineDate})"
            }
        }
        return null
    }

    fun deleteCustomJobAlert(context: Context, alertId: String, shortOrg: String) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("DeleteCustomAlert") {
                localRepo.deleteCustomJobAlert(alertId)
                localRepo.removeJobAlertReminder(alertId)
                DailyBriefingScheduler.cancelJobAlertReminder(context, alertId)
                if (cloudSync.state.value.isSignedIn && networkObserver.status.value.isOnline) {
                    cloudSync.deleteCustomJobAlert(alertId)
                    cloudSync.deleteJobAlertReminder(alertId)
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                refreshDiagnostics(context)
                _statusBanner.value = "Removed custom PSU alert ($shortOrg)."
            }
        }
    }

    // --- Adaptive Difficulty Computations (Auto-Advance by Accuracy & Exam Countdown) ---

    private fun daysToLockedExam(): Int? {
        val locked = appliedExams.value.firstOrNull { it.locked }
            ?: appliedExams.value.firstOrNull { it.id == profile.value?.lockedExamId }
        return locked?.let { DateUtil.daysUntil(it.examDate) }
    }

    fun computeTopicDifficulty(topic: SyllabusTopic): AdaptiveDifficultyProfile {
        return AdaptiveDifficultyEngine.computeForTopic(
            topic = topic,
            mocks = mockTests.value,
            daysToLockedExam = daysToLockedExam()
        )
    }

    fun computeDomainDifficulty(domain: String): AdaptiveDifficultyProfile {
        return AdaptiveDifficultyEngine.computeForDomain(
            domain = domain,
            topics = syllabusTopics.value,
            mocks = mockTests.value,
            daysToLockedExam = daysToLockedExam()
        )
    }

    // --- Multi-Interval Forecast Studio Actions ---

    fun selectForecastCohort(cohortKey: String) {
        _selectedForecastCohort.value = MultiIntervalForecastEngine.resolveCohortKey(cohortKey)
        _forecastBriefText.value = ""
        _forecastBriefProvider.value = ""
    }

    fun selectForecastHorizon(horizon: ForecastHorizon) {
        _selectedForecastHorizon.value = horizon
    }

    fun selectBacktestSplit(splitMode: BacktestSplitMode) {
        _selectedBacktestSplit.value = splitMode
    }

    fun runAndSaveBacktest() {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("ForecastBacktest") {
                val state = forecastState.value
                val bt = state.backtest ?: return@runIsolated
                val summaryJson = JSONObject().apply {
                    put("exam", state.selectedExamLabel)
                    put("split", bt.splitMode.label)
                    put("mae", bt.maePercent)
                    put("top5Hit", bt.top5HitRatePct)
                    put("directionAcc", bt.directionAccuracyPct)
                }.toString()
                localRepo.saveForecastSnapshot(bt, summaryJson)
                _statusBanner.value = "Backtest saved (${bt.splitMode.label}): MAE ${String.format("%.2f", bt.maePercent)}% • Top-5 Hit ${String.format("%.0f", bt.top5HitRatePct)}%"
            }.onFailure { err ->
                localRepo.logRepairEvent("ForecastStudio", err.localizedMessage ?: "Snapshot error", "Skipped snapshot save safely", "AUTO_REPAIRED")
                _errorBanner.value = "Backtest display intact; snapshot save skipped safely."
            }
        }
    }

    fun generateAiForecastBrief() {
        viewModelScope.launch {
            val state = forecastState.value
            val currentProfile = profile.value ?: UserProfile()
            _forecastAiState.value = AiTaskState.Loading("Synthesizing 5Y→1Y trend & 2026–27 forecast brief...")
            SelfHealingVault.runIsolated("ForecastBriefAI") {
                val res = aiRepo.generate2026ForecastBrief(state, currentProfile)
                _forecastBriefText.value = res.data
                _forecastBriefProvider.value = res.providerUsed
                _forecastAiState.value = AiTaskState.Idle
                if (res.providerUsed == "OFFLINE_HEALED") {
                    localRepo.logRepairEvent(
                        module = "ForecastBriefAI",
                        issue = "Cloud AI providers unavailable",
                        action = "Auto-healed using deterministic multi-interval forecast brief",
                        severity = "FALLBACK_USED"
                    )
                    _statusBanner.value = "2026–27 brief generated via offline self-healing engine!"
                } else {
                    val label = if (res.providerUsed == "NVIDIA_NIM") "NVIDIA NIM Fallback" else "Gemini AI"
                    _statusBanner.value = "2026–27 predictive brief ready via $label!"
                }
            }.onFailure { err ->
                // Final safety net: still show deterministic brief so user is never stuck
                val fallback = MultiIntervalForecastEngine.buildDeterministicForecastSummary(state)
                _forecastBriefText.value = fallback
                _forecastBriefProvider.value = "OFFLINE_HEALED"
                _forecastAiState.value = AiTaskState.Idle
                localRepo.logRepairEvent(
                    module = "ForecastBriefAI",
                    issue = err.localizedMessage ?: "Unexpected AI error",
                    action = "Auto-repaired with deterministic local forecast brief",
                    severity = "AUTO_REPAIRED"
                )
                _statusBanner.value = "Recovered automatically with local 2026–27 forecast brief."
            }
        }
    }

    // --- Self-Healing Integrity Check Action ---

    fun runSystemIntegrityRepair() {
        viewModelScope.launch {
            _integrityChecking.value = true
            SelfHealingVault.runIsolated("ManualIntegrityRepair") {
                val (_, summary) = localRepo.runManualIntegrityRepair()
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                _statusBanner.value = summary
            }.onFailure { err ->
                _errorBanner.value = "Integrity check isolated error: ${err.localizedMessage}"
            }
            _integrityChecking.value = false
        }
    }

    // --- 1. Dynamic Morning 8:00 AM Study Plan & 0-1+ Yr Job Alerts ---

    fun generateMorningBriefing(silentOnError: Boolean = false) {
        viewModelScope.launch {
            val currentProfile = profile.value ?: localRepo.getProfileOnce() ?: UserProfile()
            _briefingAiState.value = AiTaskState.Loading("Building dynamic non-repeating morning schedule...")
            SelfHealingVault.runIsolated("MorningBriefing") {
                val recent14d = localRepo.getRecentStudyTopicTitlesLast14Days()
                val result = aiRepo.generateDynamicMorningSchedule(
                    profile = currentProfile,
                    topics = syllabusTopics.value,
                    recentMocks = mockTests.value,
                    appliedExams = appliedExams.value,
                    recentAssignedTitles14d = recent14d
                )
                localRepo.saveDailyBriefing(result.data)
                localRepo.recordAssignedStudyItems(result.data.studyItems, currentProfile.lockedExamCohortKey)
                StudyPlanWidgetUpdater.requestUpdate(getApplication())
                _briefingAiState.value = AiTaskState.Idle
                val providerLabel = when (result.providerUsed) {
                    "NVIDIA_NIM" -> "NVIDIA NIM Fallback"
                    "OFFLINE_HEALED" -> "Offline Smart Engine"
                    else -> "Gemini AI"
                }
                if (result.providerUsed == "NVIDIA_NIM") {
                    localRepo.logRepairEvent("MorningBriefing", "Gemini primary unavailable", "Auto-switched to NVIDIA NIM fallback", "FALLBACK_USED")
                } else if (result.providerUsed == "OFFLINE_HEALED") {
                    localRepo.logRepairEvent("MorningBriefing", "Cloud AI unavailable", "Auto-built 8 AM schedule via deterministic offline engine", "FALLBACK_USED")
                }
                if (!silentOnError) {
                    _statusBanner.value = "Morning dynamic schedule ready via $providerLabel!"
                }
            }.onFailure { err ->
                localRepo.logRepairEvent(
                    module = "MorningBriefing",
                    issue = err.localizedMessage ?: "Briefing generation failed",
                    action = "Isolated error; previous briefing & data preserved",
                    severity = "AUTO_REPAIRED"
                )
                _briefingAiState.value = if (silentOnError) {
                    AiTaskState.Idle
                } else {
                    AiTaskState.Error(err.localizedMessage ?: "Failed to generate morning schedule.")
                }
            }
        }
    }

    fun toggleBriefingItem(itemId: String) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("BriefingChecklist") {
                val briefing = todayBriefing.value ?: return@runIsolated
                val wasAllDone = briefing.studyItems.isNotEmpty() && briefing.studyItems.all { it.completed }
                val targetItem = briefing.studyItems.firstOrNull { it.id == itemId } ?: return@runIsolated
                val nowCompleted = !targetItem.completed

                val updatedItems = briefing.studyItems.map { item ->
                    if (item.id == itemId) item.copy(completed = nowCompleted) else item
                }
                localRepo.saveDailyBriefing(briefing.copy(studyItems = updatedItems))
                StudyPlanWidgetUpdater.requestUpdate(getApplication())

                if (nowCompleted) {
                    val streakBonus = localRepo.recordDailyStreakActivity()
                    val isDailySweep = !wasAllDone && updatedItems.isNotEmpty() && updatedItems.all { it.completed }
                    val earnedXp = GamificationEngine.XP_DAILY_TASK +
                        if (isDailySweep) GamificationEngine.XP_DAILY_SWEEP_BONUS else 0L
                    val newBadges = localRepo.awardXpAndEvaluateBadges(deltaXp = earnedXp)
                    pushCloudProfileInBackground()
                    _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                    val badgeNote = if (newBadges.isNotEmpty()) " • Badge Unlocked: ${newBadges.first().title}!" else ""
                    val sweepNote = if (isDailySweep) " (+${GamificationEngine.XP_DAILY_SWEEP_BONUS} Daily Sweep!)" else ""
                    val streakNote = if (streakBonus > 0) " (+${streakBonus} Streak)" else ""
                    _statusBanner.value = "+${GamificationEngine.XP_DAILY_TASK} XP$sweepNote$streakNote$badgeNote"
                }
            }
        }
    }

    fun trackJobAlertAsExam(alert: JobOpeningAlert, lockImmediately: Boolean = false) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("TrackJobAlert") {
                val isBhel = alert.organization.contains("BHEL", ignoreCase = true)
                val exam = AppliedExam(
                    id = if (isBhel) "exam_bhel_et_hr_2026" else "",
                    organization = alert.organization,
                    postTitle = alert.roleTitle,
                    examDate = DateUtil.defaultUpcomingDate(if (isBhel) 60 else 45),
                    stage = ExamStage.APPLIED.code,
                    patternSummary = alert.syllabusOverlap,
                    targetScore = if (isBhel) "178 / 240" else "78% Target",
                    negativeMarking = 0.25,
                    totalQuestions = if (isBhel) 240 else 100,
                    durationMinutes = if (isBhel) 150 else 90,
                    cohortKey = if (isBhel) "BHEL_ET_HR_2026" else "",
                    notes = "Eligibility: ${alert.experienceRequired} • Portal: ${alert.portalHint}"
                )
                if (lockImmediately) {
                    lockExamAndSyncEcosystem(exam)
                } else {
                    val savedExam = localRepo.saveAppliedExam(exam)
                    if (isCloudSyncReady()) {
                        cloudSync.pushAppliedExam(savedExam)
                    }
                    _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                    _statusBanner.value = "Added ${alert.organization} to your Applied PSU Exams."
                }
            }
        }
    }

    fun scheduleJobAlertReminder(
        context: Context,
        alert: PsuJobNotification,
        preset: JobReminderPreset
    ) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("JobAlertReminder") {
                val triggerAt = PsuJobAlertEngine.computeTriggerMillis(preset, alert.deadlineDate)
                val reminder = JobAlertReminder(
                    alertId = alert.id,
                    organization = alert.organization,
                    roleTitle = alert.roleTitle,
                    deadlineDate = alert.deadlineDate,
                    remindAtMillis = triggerAt,
                    reminderLabel = preset.shortTag
                )
                localRepo.saveJobAlertReminder(reminder)
                if (isCloudSyncReady()) {
                    cloudSync.pushJobAlertReminder(reminder)
                }

                val notifTitle = "PSU HR Alert: ${alert.shortOrg} (${alert.vacanciesLabel})"
                val notifBody = "${alert.roleTitle} • Closes ${alert.deadlineDate} (${alert.daysUntilDeadline}d left). Portal: ${alert.portalHint}"
                DailyBriefingScheduler.scheduleJobAlertReminder(
                    context = context,
                    alertId = alert.id,
                    title = notifTitle,
                    body = notifBody,
                    triggerAtMillis = triggerAt
                )

                val postedNow = if (preset == JobReminderPreset.INSTANT_AND_24H) {
                    DailyBriefingReceiver.postJobAlertNotification(
                        context = context,
                        notificationId = DailyBriefingScheduler.requestCodeForAlert(alert.id),
                        title = "Reminder Set: ${alert.shortOrg} HR Recruitment",
                        body = "${alert.roleTitle} • Closes ${alert.deadlineDate}. We will alert you before the deadline!"
                    )
                } else {
                    false
                }
                _statusBanner.value = if (postedNow) {
                    "Reminder set for ${alert.shortOrg} (${preset.shortTag}) & alert preview sent!"
                } else {
                    "Reminder saved for ${alert.shortOrg} (${preset.shortTag}) — closes ${alert.deadlineDate}."
                }
            }.onFailure { err ->
                _errorBanner.value = "Could not save reminder: ${err.localizedMessage}"
            }
        }
    }

    fun cancelJobAlertReminder(context: Context, alertId: String, shortOrg: String) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("CancelJobAlertReminder") {
                localRepo.removeJobAlertReminder(alertId)
                DailyBriefingScheduler.cancelJobAlertReminder(context, alertId)
                if (isCloudSyncReady()) {
                    cloudSync.deleteJobAlertReminder(alertId)
                }
                _statusBanner.value = "Cancelled reminder for $shortOrg."
            }
        }
    }

    fun sendMockJobAlertPreview(context: Context, alert: PsuJobNotification) {
        val posted = DailyBriefingReceiver.postJobAlertNotification(
            context = context,
            notificationId = DailyBriefingScheduler.requestCodeForAlert("preview_${alert.id}"),
            title = "New PSU HR Notification: ${alert.shortOrg}",
            body = "${alert.roleTitle} (${alert.vacanciesLabel}, ${alert.payScale}). Closes ${alert.deadlineDate} • ${alert.portalHint}"
        )
        _statusBanner.value = if (posted) {
            "Mock PSU HR push notification sent for ${alert.shortOrg}!"
        } else {
            "Mock Alert Preview: ${alert.shortOrg} — ${alert.roleTitle} (Enable notifications for system tray alerts)"
        }
    }

    // --- 2. Exam Lock Mode (Full Ecosystem Auto-Sync) ---

    fun lockPresetExam(preset: ExamPreset) {
        val existing = appliedExams.value.firstOrNull {
            it.cohortKey.equals(preset.cohortKey, ignoreCase = true) ||
                it.id == preset.id
        }
        val exam = existing?.copy(
            organization = preset.organization,
            postTitle = preset.postTitle,
            patternSummary = preset.patternSummary,
            targetScore = preset.targetScore,
            negativeMarking = preset.negativeMarking,
            totalQuestions = preset.totalQuestions,
            durationMinutes = preset.durationMinutes,
            cohortKey = preset.cohortKey,
            locked = true
        ) ?: AppliedExam(
            id = preset.id,
            organization = preset.organization,
            postTitle = preset.postTitle,
            examDate = DateUtil.defaultUpcomingDate(if (preset.cohortKey.contains("BHEL")) 60 else 40),
            stage = ExamStage.APPLIED.code,
            patternSummary = preset.patternSummary,
            targetScore = preset.targetScore,
            negativeMarking = preset.negativeMarking,
            totalQuestions = preset.totalQuestions,
            durationMinutes = preset.durationMinutes,
            cohortKey = preset.cohortKey,
            locked = true,
            notes = "Locked target (${preset.experienceBand}). Auto-synced syllabus, mocks, Forecast Studio & 8 AM plan."
        )
        lockExamAndSyncEcosystem(exam)
    }

    fun lockExamAndSyncEcosystem(exam: AppliedExam) {
        viewModelScope.launch {
            _examLockSyncState.value = AiTaskState.Loading("Locking ${exam.organization} & syncing syllabus...")
            SelfHealingVault.runIsolated("ExamLockSync") {
                // Step 1: Persist lock on AppliedExams & UserProfile
                val locked = localRepo.lockExam(exam)
                _selectedForecastCohort.value = MultiIntervalForecastEngine.resolveCohortKey(locked.cohortKey)

                // Step 2: Generate non-duplicate exam-specific syllabus topics via Dual-AI (fault-isolated)
                var addedCount = 0
                var insertedTopics: List<SyllabusTopic> = emptyList()
                var syllabusProvider = "GEMINI"
                SelfHealingVault.runIsolated("ExamLockSyllabusAI") {
                    val existingTitles = syllabusTopics.value.map { it.title }
                    val res = aiRepo.generateExamLockSyllabus(locked, existingTitles)
                    syllabusProvider = res.providerUsed
                    insertedTopics = localRepo.addDeduplicatedTopics(res.data)
                    addedCount = insertedTopics.size
                }.onFailure { err ->
                    localRepo.logRepairEvent(
                        module = "ExamLockSyllabus",
                        issue = err.localizedMessage ?: "Syllabus AI sync skipped",
                        action = "Exam lock preserved with core preloaded chapters",
                        severity = "AUTO_REPAIRED"
                    )
                }

                // Step 3: Award Exam Lock XP & evaluate badges
                localRepo.recordDailyStreakActivity()
                val newBadges = localRepo.awardXpAndEvaluateBadges(
                    deltaXp = GamificationEngine.XP_EXAM_LOCK,
                    examLockedAction = true
                )

                if (isCloudSyncReady()) {
                    cloudSync.pushAppliedExam(locked)
                    insertedTopics.forEach { cloudSync.pushTopic(it) }
                    pushCloudProfileInBackground()
                }

                // Step 4: Refresh today's dynamic morning schedule for the newly locked exam (fault-isolated)
                _examLockSyncState.value = AiTaskState.Loading("Syncing 8 AM schedule & CBT blueprint for ${locked.organization}...")
                val freshProfile = localRepo.getProfileOnce() ?: UserProfile()
                SelfHealingVault.runIsolated("ExamLockScheduleAI") {
                    val recent14d = localRepo.getRecentStudyTopicTitlesLast14Days()
                    val scheduleRes = aiRepo.generateDynamicMorningSchedule(
                        profile = freshProfile,
                        topics = syllabusTopics.value,
                        recentMocks = mockTests.value,
                        appliedExams = appliedExams.value,
                        recentAssignedTitles14d = recent14d
                    )
                    localRepo.saveDailyBriefing(scheduleRes.data)
                    localRepo.recordAssignedStudyItems(scheduleRes.data.studyItems, locked.cohortKey)
                }.onFailure { err ->
                    localRepo.logRepairEvent(
                        module = "ExamLockSchedule",
                        issue = err.localizedMessage ?: "Schedule AI sync skipped",
                        action = "Exam lock & previous schedule preserved safely",
                        severity = "AUTO_REPAIRED"
                    )
                }

                StudyPlanWidgetUpdater.requestUpdate(getApplication())
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                _examLockSyncState.value = AiTaskState.Idle
                val providerNote = if (syllabusProvider == "NVIDIA_NIM") " (via NVIDIA Fallback)" else ""
                val badgeNote = if (newBadges.isNotEmpty()) " • Badge: ${newBadges.first().title}!" else ""
                _statusBanner.value = "Locked ${locked.organization}! +$addedCount tailored topics synced$providerNote (+${GamificationEngine.XP_EXAM_LOCK} XP)$badgeNote"
            }.onFailure { err ->
                _examLockSyncState.value = AiTaskState.Error(err.localizedMessage ?: "Failed to lock exam.")
            }
        }
    }

    // --- 3. Progressive Visualized Reading Material & Syllabus ---

    fun resolveVisualLesson(topic: SyllabusTopic): VisualLesson {
        val base = cachedVisualLessons.value[topic.id]
            ?: CurriculumCatalog.fallbackVisualLessonFor(topic)
        val adaptive = computeTopicDifficulty(topic)
        val lockedTitle = profile.value?.lockedExamTitle ?: "BHEL / CWC / CONCOR PSU HR"
        return AdaptiveDifficultyEngine.enrichLessonWithProgressiveContent(
            lesson = base,
            adaptiveProfile = adaptive,
            lockedExamTitle = lockedTitle
        )
    }

    fun generateDeepVisualLesson(topic: SyllabusTopic) {
        viewModelScope.launch {
            val currentProfile = profile.value ?: UserProfile()
            val adaptive = computeTopicDifficulty(topic)
            _lessonAiState.value = AiTaskState.Loading("Building ${adaptive.tier.shortLabel} visual + text lesson...")
            SelfHealingVault.runIsolated("VisualLessonAI") {
                val res = aiRepo.generateVisualLesson(topic, currentProfile, adaptive)
                val enriched = AdaptiveDifficultyEngine.enrichLessonWithProgressiveContent(
                    lesson = res.data,
                    adaptiveProfile = adaptive,
                    lockedExamTitle = currentProfile.lockedExamTitle
                )
                localRepo.saveVisualLesson(enriched)
                _lessonAiState.value = AiTaskState.Idle
                val pLabel = if (res.providerUsed == "NVIDIA_NIM") "NVIDIA NIM Fallback" else "Gemini"
                if (res.providerUsed == "NVIDIA_NIM") {
                    localRepo.logRepairEvent("VisualLessonAI", "Gemini primary unavailable", "Auto-built visual lesson via NVIDIA NIM fallback", "FALLBACK_USED")
                }
                _statusBanner.value = "${adaptive.tier.shortLabel} visual lesson saved via $pLabel!"
            }.onFailure { err ->
                localRepo.logRepairEvent(
                    module = "VisualLessonAI",
                    issue = err.localizedMessage ?: "AI visual lesson failed",
                    action = "Kept offline visual + text lesson intact for uninterrupted study",
                    severity = "AUTO_REPAIRED"
                )
                _lessonAiState.value = AiTaskState.Error(err.localizedMessage ?: "Failed to build visual lesson (offline lesson remains available).")
            }
        }
    }

    fun awardQuickCheckXp() {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("QuickCheckXP") {
                localRepo.recordDailyStreakActivity()
                localRepo.awardXpAndEvaluateBadges(deltaXp = GamificationEngine.XP_QUICK_CHECK_CORRECT)
                pushCloudProfileInBackground()
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                _statusBanner.value = "+${GamificationEngine.XP_QUICK_CHECK_CORRECT} XP • Mastery Check Correct!"
            }
        }
    }

    fun checkInDailyStreak() {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("DailyStreakCheckIn") {
                val (checkedInNow, streakBonusXp, newBadges) = localRepo.checkInDailyStreakManual()
                pushCloudProfileInBackground()
                StudyPlanWidgetUpdater.requestUpdate(getApplication())
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                if (!checkedInNow) {
                    _statusBanner.value = "Already checked in today! Your daily streak is protected."
                } else {
                    val unlocked7Day = newBadges.any { it.code == "STREAK_7" }
                    val badgeNote = when {
                        unlocked7Day -> " • 7-Day Iron Streak Badge Unlocked (+100 XP)!"
                        newBadges.isNotEmpty() -> " • Badge Unlocked: ${newBadges.first().title}!"
                        else -> ""
                    }
                    _statusBanner.value = "Daily Streak Checked In! +${streakBonusXp} Streak XP$badgeNote"
                }
            }.onFailure { err ->
                _errorBanner.value = "Could not log daily check-in: ${err.localizedMessage}"
            }
        }
    }

    fun toggleDifficultFlashcard(card: CoreHrFlashcardItem) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("DifficultFlashcardToggle") {
                val saved = localRepo.toggleDifficultFlashcard(card)
                if (isCloudSyncReady()) {
                    if (saved) {
                        cloudSync.pushDifficultFlashcard(card.copy(savedAtMillis = System.currentTimeMillis()))
                    } else {
                        cloudSync.deleteDifficultFlashcard(card.cardId)
                    }
                }
                _statusBanner.value = if (saved) {
                    "Saved to Difficult Review Deck"
                } else {
                    "Removed from Difficult Review Deck"
                }
            }.onFailure { err ->
                _errorBanner.value = "Could not update Difficult Review Deck: ${err.localizedMessage}"
            }
        }
    }

    fun masterFlashcard(card: CoreHrFlashcardItem, awardXp: Boolean = true) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("FlashcardMastery") {
                val (graduatedFromDifficult, newBadges) = localRepo.graduateDifficultFlashcard(
                    card = card,
                    awardXp = awardXp
                )
                if (isCloudSyncReady()) {
                    if (graduatedFromDifficult) {
                        cloudSync.deleteDifficultFlashcard(card.cardId)
                    }
                    pushCloudProfileInBackground()
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                val xpNote = if (awardXp) " +${GamificationEngine.XP_FLASHCARD_MASTERED} XP" else ""
                val badgeNote = if (newBadges.isNotEmpty()) " • Badge: ${newBadges.first().title}!" else ""
                _statusBanner.value = if (graduatedFromDifficult) {
                    "Graduated from Difficult Review Deck!$xpNote$badgeNote"
                } else if (awardXp) {
                    "Core HR concept mastered!$xpNote$badgeNote"
                } else {
                    "Core HR concept reviewed ✓"
                }
            }.onFailure { err ->
                _errorBanner.value = "Could not record flashcard mastery: ${err.localizedMessage}"
            }
        }
    }

    fun updateSyllabusTopicStatus(topic: SyllabusTopic, newStatus: TopicStatus) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("SyllabusStatus") {
                val nextConf = when (newStatus) {
                    TopicStatus.COVERED -> 4L
                    TopicStatus.NEEDS_REVISION -> 2L
                    TopicStatus.IN_PROGRESS -> 3L
                    TopicStatus.NOT_STARTED -> 1L
                }
                val incrementRev = newStatus == TopicStatus.COVERED || newStatus == TopicStatus.NEEDS_REVISION
                val (shouldAwardXp, updatedTopic) = localRepo.updateTopicStatus(
                    topic = topic,
                    newStatus = newStatus,
                    confidence = nextConf,
                    incrementRevision = incrementRev
                )
                if (newStatus == TopicStatus.COVERED || newStatus == TopicStatus.IN_PROGRESS) {
                    localRepo.recordDailyStreakActivity()
                }
                if (shouldAwardXp) {
                    val newBadges = localRepo.awardXpAndEvaluateBadges(
                        deltaXp = GamificationEngine.XP_TOPIC_COVERED,
                        incrementLessons = true
                    )
                    val badgeNote = if (newBadges.isNotEmpty()) " • Badge: ${newBadges.first().title}!" else ""
                    _statusBanner.value = "Mastered! +${GamificationEngine.XP_TOPIC_COVERED} XP$badgeNote"
                } else {
                    _statusBanner.value = "Updated to ${newStatus.label}"
                }
                if (isCloudSyncReady()) {
                    cloudSync.pushTopic(updatedTopic)
                    pushCloudProfileInBackground()
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
            }
        }
    }

    fun addCustomTopic(domain: String, title: String, examTag: String) {
        if (title.isBlank()) return
        viewModelScope.launch {
            SelfHealingVault.runIsolated("AddCustomTopic") {
                val inserted = localRepo.addDeduplicatedTopics(
                    listOf(
                        SyllabusTopic(
                            domain = domain.ifBlank { CurriculumCatalog.allDomains.first() },
                            title = title.trim(),
                            examTag = examTag.ifBlank { profile.value?.lockedExamCohortKey ?: "BOTH" },
                            weightageTag = "CORE"
                        )
                    )
                )
                if (isCloudSyncReady() && inserted.isNotEmpty()) {
                    inserted.forEach { cloudSync.pushTopic(it) }
                }
                _statusBanner.value = if (inserted.isNotEmpty()) {
                    "Added custom syllabus topic."
                } else {
                    "That topic is already in your syllabus (deduplicated)."
                }
            }
        }
    }

    // --- 4. Zero-Repeat Adaptive CBT Simulator & Quiz Engine ---

    fun launchAiQuiz(
        domain: String,
        focusTopic: String?,
        examBlueprint: String,
        difficulty: String,
        questionCount: Int,
        negativeMarking: Double
    ) {
        viewModelScope.launch {
            val p = profile.value ?: UserProfile()
            val adaptive = computeDomainDifficulty(domain)
            val resolvedDifficulty = if (difficulty.equals("AUTO", ignoreCase = true) || difficulty.isBlank()) {
                adaptive.tier.quizDifficultyPrompt
            } else {
                difficulty
            }
            _quizAiState.value = AiTaskState.Loading("Generating zero-repeat $domain CBT drill (${adaptive.tier.shortLabel})...")
            SelfHealingVault.runIsolated("QuizGenerator") {
                val usedHashes = localRepo.getUsedQuizHashes()
                val recentPreviews = localRepo.getRecentQuizPreviews(domain, limit = 30)
                val result = aiRepo.generateDeduplicatedQuiz(
                    domain = domain,
                    focusTopic = focusTopic,
                    examBlueprint = examBlueprint,
                    lockedExamTitle = p.lockedExamTitle,
                    difficulty = resolvedDifficulty,
                    questionCount = questionCount,
                    usedQuestionHashes = usedHashes,
                    recentQuestionPreviews = recentPreviews
                )
                val (quizTitle, questions) = result.data
                localRepo.recordQuizQuestions(questions, domain, p.lockedExamCohortKey)
                if (result.providerUsed == "NVIDIA_NIM") {
                    localRepo.logRepairEvent("QuizGenerator", "Gemini primary unavailable", "Generated zero-repeat quiz via NVIDIA NIM fallback", "FALLBACK_USED")
                } else if (result.providerUsed == "OFFLINE_HEALED") {
                    localRepo.logRepairEvent("QuizGenerator", "Cloud AI unavailable", "Generated deduplicated drill via offline verified PYQ engine", "FALLBACK_USED")
                    _statusBanner.value = "Loaded deduplicated drill via Offline Smart PYQ Engine!"
                }

                val totalSeconds = (questions.size * 60).coerceIn(180, 3600)
                val newSession = ActiveQuizSession(
                    title = quizTitle,
                    examBlueprint = examBlueprint,
                    domain = domain,
                    negativeMarking = negativeMarking,
                    durationSeconds = totalSeconds,
                    questions = questions,
                    aiProviderUsed = result.providerUsed,
                    remainingSeconds = totalSeconds
                )
                _activeQuiz.value = newSession
                localRepo.saveActiveQuizDraft(newSession)
                _quizAiState.value = AiTaskState.Idle
                startQuizTimer()
            }.onFailure { err ->
                localRepo.logRepairEvent(
                    module = "QuizGenerator",
                    issue = err.localizedMessage ?: "Quiz AI error",
                    action = "Isolated quiz error; prior mock history intact",
                    severity = "AUTO_REPAIRED"
                )
                _quizAiState.value = AiTaskState.Error(err.localizedMessage ?: "Failed to generate quiz.")
            }
        }
    }

    fun launchConcorPyqMock(
        section: ConcorPyqSection,
        negativeMarking: Double = 0.25
    ) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("ConcorPyqLauncher") {
                val questions = ConcorPyqCatalog.questionsForSection(section)
                if (questions.isEmpty()) return@runIsolated
                val totalSeconds = section.durationMinutes * 60
                val newSession = ActiveQuizSession(
                    title = section.label,
                    examBlueprint = "CONCOR_CBT",
                    domain = section.domainName,
                    negativeMarking = negativeMarking,
                    durationSeconds = totalSeconds,
                    questions = questions,
                    aiProviderUsed = "CONCOR 2026 Verified PYQ Bank (Offline)",
                    remainingSeconds = totalSeconds
                )
                _activeQuiz.value = newSession
                localRepo.saveActiveQuizDraft(newSession)
                _quizAiState.value = AiTaskState.Idle
                startQuizTimer()
            }
        }
    }

    fun resumeSavedQuizDraft() {
        val draft = savedQuizDraft.value ?: return
        _activeQuiz.value = draft.copy(paused = false)
        startQuizTimer()
        _statusBanner.value = "Resumed saved CBT mock (${draft.selectedAnswers.size}/${draft.questions.size} answered)."
    }

    fun discardSavedQuizDraft() {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("DiscardQuizDraft") {
                localRepo.clearActiveQuizDraft()
                refreshDiagnostics(getApplication())
                _statusBanner.value = "Discarded saved CBT mock draft."
            }
        }
    }

    /**
     * Toggles manual pause/resume on an active CBT mock session and checkpoints the draft immediately.
     */
    fun togglePauseActiveQuiz() {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        val nextPaused = !session.paused
        val updated = session.copy(paused = nextPaused)
        _activeQuiz.value = updated
        checkpointActiveQuizDraft(updated)
        if (nextPaused) {
            timerJob?.cancel()
            _statusBanner.value = "Exam timer paused & draft saved."
        } else {
            startQuizTimer()
            _statusBanner.value = "Exam timer resumed."
        }
    }

    /**
     * Automatically pauses an active CBT mock timer and checkpoints the draft to Room immediately
     * when the phone screen locks or the user switches apps (Lifecycle ON_STOP).
     */
    fun onAppBackgrounded() {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        timerJob?.cancel()
        val pausedSession = if (session.paused) session else session.copy(paused = true)
        _activeQuiz.value = pausedSession
        checkpointActiveQuizDraft(pausedSession)
        _statusBanner.value = "Exam auto-paused & checkpoint saved while in background — tap Resume when ready."
    }

    private fun checkpointActiveQuizDraft(session: ActiveQuizSession) {
        if (session.submitted) return
        viewModelScope.launch {
            SelfHealingVault.runIsolated("CheckpointQuizDraft") {
                localRepo.saveActiveQuizDraft(session)
            }
        }
    }

    private fun startQuizTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            var tickCount = 0
            var lastTickNano = System.nanoTime()
            while (true) {
                delay(250L)
                val session = _activeQuiz.value ?: break
                if (session.submitted || session.paused) {
                    lastTickNano = System.nanoTime()
                    if (session.submitted) break
                    continue
                }
                val nowNano = System.nanoTime()
                val elapsedSec = ((nowNano - lastTickNano) / 1_000_000_000L).toInt()
                if (elapsedSec >= 1) {
                    lastTickNano += elapsedSec * 1_000_000_000L
                    val nextRemaining = (session.remainingSeconds - elapsedSec).coerceAtLeast(0)
                    if (nextRemaining == 0) {
                        _activeQuiz.value = session.copy(remainingSeconds = 0)
                        submitActiveQuiz()
                        break
                    } else {
                        val next = session.copy(remainingSeconds = nextRemaining)
                        _activeQuiz.value = next
                        tickCount += elapsedSec
                        if (tickCount >= 10) {
                            tickCount = 0
                            localRepo.saveActiveQuizDraft(next)
                        }
                    }
                }
            }
        }
    }

    fun selectQuizAnswer(questionIndex: Int, optionIndex: Int) {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        val updated = session.selectedAnswers.toMutableMap().apply { put(questionIndex, optionIndex) }
        val next = session.copy(selectedAnswers = updated)
        _activeQuiz.value = next
        checkpointActiveQuizDraft(next)
    }

    fun clearQuizAnswer(questionIndex: Int) {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        val updated = session.selectedAnswers.toMutableMap().apply { remove(questionIndex) }
        val next = session.copy(selectedAnswers = updated)
        _activeQuiz.value = next
        checkpointActiveQuizDraft(next)
    }

    fun toggleMarkForReview(questionIndex: Int) {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        val updated = session.markedForReview.toMutableSet().apply {
            if (contains(questionIndex)) remove(questionIndex) else add(questionIndex)
        }
        val next = session.copy(markedForReview = updated)
        _activeQuiz.value = next
        checkpointActiveQuizDraft(next)
    }

    fun goToQuizQuestion(index: Int) {
        val session = _activeQuiz.value ?: return
        val next = session.copy(currentIndex = index.coerceIn(0, session.questions.lastIndex))
        _activeQuiz.value = next
        checkpointActiveQuizDraft(next)
    }

    fun submitActiveQuiz() {
        val session = _activeQuiz.value ?: return
        if (session.submitted) return
        timerJob?.cancel()

        var correct = 0
        var wrong = 0
        var skipped = 0
        val missedSubTopics = mutableListOf<String>()

        session.questions.forEachIndexed { idx, q ->
            val picked = session.selectedAnswers[idx]
            when {
                picked == null -> skipped++
                picked == q.correctIndex -> correct++
                else -> {
                    wrong++
                    if (q.subTopic.isNotBlank()) missedSubTopics.add(q.subTopic)
                }
            }
        }

        val negPenalty = wrong * session.negativeMarking
        val netScore = correct.toDouble() - negPenalty
        val attempted = correct + wrong
        val accuracy = if (attempted > 0) (correct.toDouble() / attempted.toDouble()) * 100.0 else 0.0
        val timeSpent = (session.durationSeconds - session.remainingSeconds).coerceAtLeast(1)

        val (xpEarned, xpNote) = GamificationEngine.calculateMockXp(
            accuracyPercent = accuracy,
            negativePenalty = negPenalty,
            totalQuestions = session.questions.size
        )

        _activeQuiz.value = session.copy(
            paused = false,
            submitted = true,
            earnedXpOnSubmit = xpEarned,
            xpBreakdownNote = xpNote
        )

        viewModelScope.launch {
            SelfHealingVault.runIsolated("SaveQuizMock") {
                val record = MockTestRecord(
                    title = session.title,
                    examBlueprint = session.examBlueprint,
                    domain = session.domain,
                    totalQuestions = session.questions.size.toLong(),
                    correctCount = correct.toLong(),
                    wrongCount = wrong.toLong(),
                    skippedCount = skipped.toLong(),
                    negativePenalty = negPenalty,
                    netScore = netScore,
                    accuracyPercent = accuracy,
                    durationSeconds = timeSpent.toLong(),
                    weakTopics = missedSubTopics.distinct().take(8),
                    notes = "In-app CBT drill via ${session.aiProviderUsed} (-${session.negativeMarking} neg)",
                    dateKey = DateUtil.todayKey(),
                    weekKey = DateUtil.currentWeekKey()
                )
                val savedRecord = localRepo.saveMockTest(record)
                localRepo.clearActiveQuizDraft()
                localRepo.recordDailyStreakActivity()
                val newBadges = localRepo.awardXpAndEvaluateBadges(
                    deltaXp = xpEarned,
                    mockAccuracy = accuracy
                )
                if (isCloudSyncReady()) {
                    cloudSync.pushMockTest(savedRecord)
                    localRepo.getProfileOnce()?.let { cloudSync.pushProfile(it) }
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                StudyPlanWidgetUpdater.requestUpdate(getApplication())
                val badgeNote = if (newBadges.isNotEmpty()) " • Badge Unlocked: ${newBadges.first().title}!" else ""
                _statusBanner.value = "+$xpEarned XP ($xpNote)$badgeNote"
            }
        }
    }

    fun closeActiveQuiz() {
        val current = _activeQuiz.value
        timerJob?.cancel()
        if (current != null && !current.submitted) {
            checkpointActiveQuizDraft(current.copy(paused = true))
            _statusBanner.value = "Paused CBT mock saved — resume anytime from Practice tab."
        }
        _activeQuiz.value = null
    }

    fun logExternalMock(
        title: String,
        blueprint: String,
        domain: String,
        totalQuestions: Int,
        correct: Int,
        wrong: Int,
        negativePerWrong: Double,
        durationMinutes: Int,
        weakTopicsCsv: String,
        notes: String
    ) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("LogExternalMock") {
                val safeTotal = totalQuestions.coerceIn(1, 250)
                val safeCorrect = correct.coerceIn(0, safeTotal)
                val safeWrong = wrong.coerceIn(0, safeTotal - safeCorrect)
                val skipped = (safeTotal - safeCorrect - safeWrong).coerceAtLeast(0)
                val penalty = safeWrong * negativePerWrong.coerceIn(0.0, 1.0)
                val net = safeCorrect.toDouble() - penalty
                val attempted = safeCorrect + safeWrong
                val accuracy = if (attempted > 0) (safeCorrect.toDouble() / attempted) * 100.0 else 0.0
                val weakList = weakTopicsCsv.split(",").map { it.trim() }.filter { it.isNotBlank() }.take(8)

                val record = MockTestRecord(
                    title = title.ifBlank { "$domain External Mock" },
                    examBlueprint = blueprint,
                    domain = domain,
                    totalQuestions = safeTotal.toLong(),
                    correctCount = safeCorrect.toLong(),
                    wrongCount = safeWrong.toLong(),
                    skippedCount = skipped.toLong(),
                    negativePenalty = penalty,
                    netScore = net,
                    accuracyPercent = accuracy,
                    durationSeconds = (durationMinutes.coerceIn(1, 300) * 60).toLong(),
                    weakTopics = weakList,
                    notes = notes,
                    dateKey = DateUtil.todayKey(),
                    weekKey = DateUtil.currentWeekKey()
                )
                val savedMock = localRepo.saveMockTest(record)
                localRepo.recordDailyStreakActivity()
                val (xpEarned, xpNote) = GamificationEngine.calculateMockXp(accuracy, penalty, safeTotal)
                val newBadges = localRepo.awardXpAndEvaluateBadges(deltaXp = xpEarned, mockAccuracy = accuracy)
                if (isCloudSyncReady()) {
                    cloudSync.pushMockTest(savedMock)
                    pushCloudProfileInBackground()
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                StudyPlanWidgetUpdater.requestUpdate(getApplication())
                val badgeNote = if (newBadges.isNotEmpty()) " • Badge: ${newBadges.first().title}!" else ""
                _statusBanner.value = "Mock logged! +$xpEarned XP ($xpNote)$badgeNote"
            }
        }
    }

    fun deleteMock(testId: String) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("DeleteMock") {
                localRepo.deleteMockTest(testId)
                if (isCloudSyncReady()) {
                    cloudSync.deleteMockTest(testId)
                }
                StudyPlanWidgetUpdater.requestUpdate(getApplication())
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                _statusBanner.value = "Mock test record removed."
            }
        }
    }

    // --- 5. Streaming AI Improvement Trend Report & Exports ---

    fun generateImprovementTrendReport() {
        viewModelScope.launch {
            val currentProfile = profile.value ?: UserProfile()
            _reportAiState.value = AiTaskState.Loading("Analyzing mock deltas & historical trends...")
            _liveReportText.value = ""
            _liveReportProvider.value = ""
            SelfHealingVault.runIsolated("TrendReportAI") {
                var finalText = ""
                var providerUsed = "GEMINI"
                aiRepo.streamImprovementTrendReport(
                    profile = currentProfile,
                    topics = syllabusTopics.value,
                    mocks = mockTests.value,
                    appliedExams = appliedExams.value,
                    historical = analyticsState.value.historical
                ).collect { chunk ->
                    finalText = chunk.data
                    providerUsed = chunk.providerUsed
                    _liveReportText.value = finalText
                    _liveReportProvider.value = providerUsed
                }
                if (finalText.isNotBlank()) {
                    localRepo.saveTrendReport(
                        dateKey = todayKey,
                        reportText = finalText,
                        interviewTips = "Included in report",
                        providerUsed = providerUsed
                    )
                }
                _reportAiState.value = AiTaskState.Idle
                val pLabel = when (providerUsed) {
                    "NVIDIA_NIM" -> "NVIDIA NIM Fallback"
                    "OFFLINE_HEALED" -> "Offline Smart Coach"
                    else -> "Gemini"
                }
                if (providerUsed == "NVIDIA_NIM") {
                    localRepo.logRepairEvent("TrendReportAI", "Gemini stream unavailable", "Completed coaching report via NVIDIA NIM fallback", "FALLBACK_USED")
                } else if (providerUsed == "OFFLINE_HEALED") {
                    localRepo.logRepairEvent("TrendReportAI", "Cloud AI unavailable", "Generated 5-section coaching report via deterministic offline engine", "FALLBACK_USED")
                }
                _statusBanner.value = "Trend report ready via $pLabel!"
            }.onFailure { err ->
                localRepo.logRepairEvent("TrendReportAI", err.localizedMessage ?: "Report failed", "Isolated report error; analytics intact", "AUTO_REPAIRED")
                _reportAiState.value = AiTaskState.Error(err.localizedMessage ?: "Failed to generate trend report.")
            }
        }
    }

    fun exportPdfReport(context: android.content.Context) {
        val currentProfile = profile.value ?: UserProfile()
        val reportBody = _liveReportText.value.ifBlank { todayBriefing.value?.trendReport.orEmpty() }
        val res = ReportExporter.exportPdfAndShare(
            context = context,
            profile = currentProfile,
            mocks = mockTests.value,
            topics = syllabusTopics.value,
            appliedExams = appliedExams.value,
            analytics = analyticsState.value,
            trendReportText = reportBody
        )
        res.onSuccess { _statusBanner.value = "PDF ready to share: $it" }
            .onFailure { _errorBanner.value = it.localizedMessage ?: "PDF export failed." }
    }

    fun exportCsvData(context: android.content.Context) {
        val currentProfile = profile.value ?: UserProfile()
        val res = ReportExporter.exportCsvAndShare(
            context = context,
            profile = currentProfile,
            mocks = mockTests.value,
            topics = syllabusTopics.value,
            appliedExams = appliedExams.value
        )
        res.onSuccess { _statusBanner.value = "CSV ready to share: $it" }
            .onFailure { _errorBanner.value = it.localizedMessage ?: "CSV export failed." }
    }

    // --- 6. Dual-AI Health & Fallback Verification ---

    fun verifyDualAiProviders() {
        viewModelScope.launch {
            _dualAiHealth.value = _dualAiHealth.value.copy(
                gemini = _dualAiHealth.value.gemini.copy(state = "CHECKING", detail = "Pinging Firebase AI Logic..."),
                nvidia = _dualAiHealth.value.nvidia.copy(state = "CHECKING", detail = "Pinging NVIDIA NIM API..."),
                checking = true
            )
            SelfHealingVault.runIsolated("VerifyDualAI") {
                val report = aiRepo.verifyBothProviders()
                _dualAiHealth.value = report.copy(fallbackDrillStatus = _dualAiHealth.value.fallbackDrillStatus)
                _statusBanner.value = "Provider check complete: Gemini=${report.gemini.state}, NVIDIA=${report.nvidia.state}"
            }.onFailure { err ->
                _dualAiHealth.value = _dualAiHealth.value.copy(checking = false)
                _errorBanner.value = "Health check error isolated: ${err.localizedMessage}"
            }
        }
    }

    fun runNvidiaFallbackDrill() {
        viewModelScope.launch {
            _dualAiHealth.value = _dualAiHealth.value.copy(
                checking = true,
                fallbackDrillStatus = "Running live NVIDIA NIM fallback test..."
            )
            SelfHealingVault.runIsolated("NvidiaFallbackDrill") {
                val msg = aiRepo.runNvidiaFallbackTest()
                _dualAiHealth.value = _dualAiHealth.value.copy(
                    checking = false,
                    fallbackDrillStatus = msg
                )
                _statusBanner.value = "NVIDIA NIM fallback verified!"
            }.onFailure { err ->
                _dualAiHealth.value = _dualAiHealth.value.copy(
                    checking = false,
                    fallbackDrillStatus = "Fallback test failed: ${err.localizedMessage}"
                )
            }
        }
    }

    fun checkForAppUpdate() {
        viewModelScope.launch {
            if (_appUpdateState.value.checking) return@launch
            _appUpdateState.value = _appUpdateState.value.copy(
                checking = true,
                errorMessage = null,
                statusMessage = "Checking GitHub Releases (Y900K/pss) for latest APK..."
            )
            GitHubUpdateChecker.checkLatestRelease()
                .onSuccess { info ->
                    val sizeLabel = GitHubUpdateChecker.formatSizeMb(info.apkSizeBytes)
                    val remoteLabel = info.remoteBuildNumber?.let { "Build #$it" } ?: info.remoteTag
                    val msg = if (info.updateAvailable) {
                        "Newer APK available: $remoteLabel ($sizeLabel). Tap Download below to upgrade in-place."
                    } else {
                        "Latest release verified: $remoteLabel ($sizeLabel). You are on ${info.currentVersionLabel}."
                    }
                    _appUpdateState.value = AppUpdateCheckState(
                        checking = false,
                        checkedOnce = true,
                        info = info,
                        statusMessage = msg,
                        errorMessage = null
                    )
                }
                .onFailure { err ->
                    _appUpdateState.value = _appUpdateState.value.copy(
                        checking = false,
                        checkedOnce = true,
                        statusMessage = "Could not reach GitHub Releases.",
                        errorMessage = err.localizedMessage ?: "Network unavailable"
                    )
                }
        }
    }

    // --- 7. Personal Profile, Applied Exams & 8 AM Notifications ---

    fun saveCandidateProfile(
        context: android.content.Context,
        fullName: String,
        discipline: String,
        experienceYears: String,
        qualification: String,
        categoryNotes: String,
        activeExamFocus: String,
        targetPsus: String,
        dailyGoalMinutes: Long,
        briefingEnabled: Boolean,
        briefingHour: Long,
        briefingMinute: Long,
        jobAlertsEnabled: Boolean
    ) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("SaveProfile") {
                localRepo.updateProfileDetails(
                    fullName = fullName,
                    discipline = discipline,
                    experienceYears = experienceYears,
                    qualification = qualification,
                    categoryNotes = categoryNotes,
                    activeExamFocus = activeExamFocus,
                    targetPsus = targetPsus,
                    dailyGoalMinutes = dailyGoalMinutes,
                    briefingEnabled = briefingEnabled,
                    briefingHour = briefingHour,
                    briefingMinute = briefingMinute,
                    jobAlertsEnabled = jobAlertsEnabled
                )
                if (briefingEnabled) {
                    DailyBriefingScheduler.scheduleDailyBriefing(
                        context,
                        briefingHour.toInt(),
                        briefingMinute.toInt()
                    )
                } else {
                    DailyBriefingScheduler.cancelDailyBriefing(context)
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                StudyPlanWidgetUpdater.requestUpdate(getApplication())
                pushCloudProfileInBackground()
                _statusBanner.value = "Personal profile & 8:00 AM schedule settings saved!"
            }
        }
    }

    fun sendTestBriefingNotification(context: android.content.Context) {
        val currentProfile = profile.value ?: UserProfile()
        val briefing = todayBriefing.value
        val title = briefing?.headline?.ifBlank { "8:00 AM Study Plan — ${currentProfile.lockedExamTitle}" }
            ?: "8:00 AM Study Plan — ${currentProfile.lockedExamTitle}"
        val topTask = briefing?.studyItems?.firstOrNull()?.let { "${it.timeSlot}: ${it.title}" }
            ?: "Dynamic weak-area revision & locked-exam concepts ready!"
        val topJob = briefing?.jobAlerts?.firstOrNull()?.let {
            "${it.organization} (${it.experienceRequired})"
        } ?: "0–1+ Yr Full-Time PSU HR opportunities refreshed (no intern/apprentice)."
        DailyBriefingReceiver.showBriefingNotification(
            context = context,
            title = title,
            body = "$topTask\nJob Watch: $topJob"
        )
        _statusBanner.value = "Daily 8 AM preview notification sent!"
    }

    fun saveAppliedExam(exam: AppliedExam) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("SaveAppliedExam") {
                val saved = localRepo.saveAppliedExam(exam)
                if (isCloudSyncReady()) {
                    cloudSync.pushAppliedExam(saved)
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                _statusBanner.value = "Saved ${exam.organization} exam tracker."
            }
        }
    }

    fun deleteAppliedExam(examId: String) {
        viewModelScope.launch {
            SelfHealingVault.runIsolated("DeleteAppliedExam") {
                localRepo.deleteAppliedExam(examId)
                if (cloudSync.state.value.isSignedIn && networkObserver.status.value.isOnline) {
                    cloudSync.deleteAppliedExam(examId)
                }
                _lastBackupTick.value = localRepo.getLastBackupTimestamp()
                _statusBanner.value = "Exam removed from tracker."
            }
        }
    }

    // --- Comprehensive Analytics Aggregator ---

    private fun computeAnalyticsDashboard(
        mocks: List<MockTestRecord>,
        topics: List<SyllabusTopic>,
        sprints: List<WeeklySprint>
    ): AnalyticsDashboardState {
        val chronological = mocks.sortedBy { it.createdAtMillis }
        val totalMocks = chronological.size
        val overallAvgAcc = if (totalMocks == 0) 0.0 else chronological.map { it.accuracyPercent }.average()
        val totalNegLoss = chronological.sumOf { it.negativePenalty }

        val topicsByDomain = topics.groupBy { it.domain }
        val mocksByDomain = chronological.groupBy { it.domain }
        val domainSummaries = mocksByDomain.map { (domain, list) ->
            val firstAcc = list.first().accuracyPercent
            val latestAcc = list.last().accuracyPercent
            val domTopics = topicsByDomain[domain].orEmpty()
            DomainAnalyticsSummary(
                domain = domain,
                mockCount = list.size,
                avgAccuracy = list.map { it.accuracyPercent }.average(),
                avgNetScore = list.map { it.netScore }.average(),
                firstAccuracy = firstAcc,
                latestAccuracy = latestAcc,
                deltaAccuracy = latestAcc - firstAcc,
                totalNegativeLoss = list.sumOf { it.negativePenalty },
                coveredTopics = domTopics.count { it.status == TopicStatus.COVERED.code },
                totalTopics = domTopics.size
            )
        }.sortedByDescending { it.avgAccuracy }

        val strengths = domainSummaries.filter { it.avgAccuracy >= 75.0 }
        val developing = domainSummaries.filter { it.avgAccuracy in 55.0..74.999 }
        val weaknesses = domainSummaries.filter { it.avgAccuracy < 55.0 }

        val curWeekKey = DateUtil.currentWeekKey()
        val prevWeekKey = DateUtil.previousWeekKey()
        val thisWeekMocks = chronological.filter { it.weekKey == curWeekKey }
        val lastWeekMocks = chronological.filter { it.weekKey == prevWeekKey }

        val thisWeekXp = sprints.firstOrNull { it.weekKey == curWeekKey }?.xpEarned ?: 0L
        val lastWeekXp = sprints.firstOrNull { it.weekKey == prevWeekKey }?.xpEarned ?: 0L

        val historical = if (thisWeekMocks.isNotEmpty() && lastWeekMocks.isNotEmpty()) {
            val rAcc = thisWeekMocks.map { it.accuracyPercent }.average()
            val eAcc = lastWeekMocks.map { it.accuracyPercent }.average()
            val rNet = thisWeekMocks.map { it.netScore }.average()
            val eNet = lastWeekMocks.map { it.netScore }.average()
            val rNeg = thisWeekMocks.map { it.negativePenalty }.average()
            val eNeg = lastWeekMocks.map { it.negativePenalty }.average()
            HistoricalComparisonStats(
                hasComparison = true,
                comparisonLabel = "This Week vs. Last Week",
                recentAvgAccuracy = rAcc,
                earlierAvgAccuracy = eAcc,
                accuracyDelta = rAcc - eAcc,
                recentAvgNetScore = rNet,
                earlierAvgNetScore = eNet,
                netScoreDelta = rNet - eNet,
                recentAvgNegLoss = rNeg,
                earlierAvgNegLoss = eNeg,
                negLossDelta = rNeg - eNeg,
                personalBestAccuracy = chronological.maxOfOrNull { it.accuracyPercent } ?: 0.0,
                rollingAvgAccuracy = overallAvgAcc,
                personalBestNetScore = chronological.maxOfOrNull { it.netScore } ?: 0.0,
                thisWeekXp = thisWeekXp,
                lastWeekXp = lastWeekXp,
                thisWeekMocks = thisWeekMocks.size,
                lastWeekMocks = lastWeekMocks.size
            )
        } else if (chronological.size >= 2) {
            val split = (chronological.size / 2).coerceAtLeast(1)
            val earlier = chronological.take(split)
            val recent = chronological.drop(split)
            val rAcc = recent.map { it.accuracyPercent }.average()
            val eAcc = earlier.map { it.accuracyPercent }.average()
            val rNet = recent.map { it.netScore }.average()
            val eNet = earlier.map { it.netScore }.average()
            val rNeg = recent.map { it.negativePenalty }.average()
            val eNeg = earlier.map { it.negativePenalty }.average()
            HistoricalComparisonStats(
                hasComparison = true,
                comparisonLabel = "Latest ${recent.size} vs. Earlier ${earlier.size} Mocks",
                recentAvgAccuracy = rAcc,
                earlierAvgAccuracy = eAcc,
                accuracyDelta = rAcc - eAcc,
                recentAvgNetScore = rNet,
                earlierAvgNetScore = eNet,
                netScoreDelta = rNet - eNet,
                recentAvgNegLoss = rNeg,
                earlierAvgNegLoss = eNeg,
                negLossDelta = rNeg - eNeg,
                personalBestAccuracy = chronological.maxOfOrNull { it.accuracyPercent } ?: 0.0,
                rollingAvgAccuracy = overallAvgAcc,
                personalBestNetScore = chronological.maxOfOrNull { it.netScore } ?: 0.0,
                thisWeekXp = thisWeekXp,
                lastWeekXp = lastWeekXp,
                thisWeekMocks = thisWeekMocks.size,
                lastWeekMocks = lastWeekMocks.size
            )
        } else {
            HistoricalComparisonStats(
                hasComparison = false,
                personalBestAccuracy = chronological.maxOfOrNull { it.accuracyPercent } ?: 0.0,
                rollingAvgAccuracy = overallAvgAcc,
                personalBestNetScore = chronological.maxOfOrNull { it.netScore } ?: 0.0,
                thisWeekXp = thisWeekXp,
                lastWeekXp = lastWeekXp,
                thisWeekMocks = thisWeekMocks.size,
                lastWeekMocks = lastWeekMocks.size
            )
        }

        return AnalyticsDashboardState(
            chronologicalMocks = chronological,
            domainSummaries = domainSummaries,
            strengths = strengths,
            developing = developing,
            weaknesses = weaknesses,
            historical = historical,
            totalMocks = totalMocks,
            overallAvgAccuracy = overallAvgAcc,
            totalNegativeLoss = totalNegLoss
        )
    }

    private data class ForecastExtras(
        val mocks: List<MockTestRecord>,
        val snapshotsCount: Int,
        val briefText: String,
        val provider: String
    )

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return StudyHubViewModel(application) as T
                }
            }
    }
}
