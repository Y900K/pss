# Deep Codebase Audit & Full Remediation Plan

## Executive Summary
Based on a comprehensive line-by-line audit of the PSU Pulse HR codebase and your preferences, this plan addresses **all 6 discovered reliability, offline resilience, cloud sync, widget notification, timer, and data accuracy issues** without disrupting any existing features.

---

## 1. Complete Real-Time Cloud Sync for All Local Mutations (`StudyHubViewModel.kt`)
### Audit Finding
While `submitActiveQuiz`, `saveAppliedExam`, `deleteAppliedExam`, and `saveCustomJobAlert` immediately push to Firestore when signed in, **8 other local mutations** update Room without triggering background Firestore sync:
1. `logExternalMock` (logs external mock to Room, missing `cloudSync.pushMockTest` & profile sync)
2. `deleteMock` (deletes mock from Room, missing `cloudSync.deleteMockTest` & profile sync)
3. `updateSyllabusTopicStatus` (updates topic mastery & XP, missing `cloudSync.pushTopic` & profile sync)
4. `addCustomTopic` (creates custom syllabus topic, missing `cloudSync.pushTopic`)
5. `toggleDifficultFlashcard` & `masterFlashcard` (updates bookmark/XP, missing `cloudSync.pushDifficultFlashcard` / `deleteDifficultFlashcard` & profile sync)
6. `scheduleJobAlertReminder` & `cancelJobAlertReminder` (updates local reminder, missing `cloudSync.pushJobAlertReminder` / `deleteJobAlertReminder`)
7. `checkInDailyStreak`, `toggleBriefingItem`, `awardQuickCheckXp`, `lockExamAndSyncEcosystem`, and `trackJobAlertAsExam` (update profile XP/streak/lockedExam or insert an exam without pushing the updated profile/exam to Firestore)

### Remediation
- Add non-blocking background Firestore sync helpers in `StudyHubViewModel.kt` so every local Room mutation automatically pushes the updated entity (`pushMockTest`, `deleteMockTest`, `pushTopic`, `pushDifficultFlashcard`, `deleteDifficultFlashcard`, `pushJobAlertReminder`, `deleteJobAlertReminder`, `pushAppliedExam`, and `pushCloudProfileInBackground()`) whenever a user is signed in.

---

## 2. 3-Layer Deterministic Offline Fallbacks for All AI Features (`GeminiAiRepository.kt`)
### Audit Finding
`generate2026ForecastBrief` uses a 3-layer architecture (`Gemini 2.5 Flash` → `NVIDIA NIM Llama-3.1` → `Deterministic On-Device Engine`), so it never fails offline. However, three core AI flows throw an exception if both cloud providers are unreachable or offline:
- **`generateDynamicMorningSchedule` (8 AM AI Study Plan)**
- **`generateDeduplicatedQuiz` (Practice CBT Quiz Generator)**
- **`streamImprovementTrendReport` (Analytics AI Coaching Report)**

### Remediation
- **8 AM Study Plan Offline Engine**: Add `buildDeterministicMorningSchedule(...)` in `GeminiAiRepository.kt` that inspects the user's `weakDomains`, `targetExamName`, `daysLeft`, and `dailyGoalMinutes` to synthesize a structured 4-block 8:00 AM schedule (`08:00 AM Concept & Statute Drill`, `09:30 AM Weak-Domain PYQ Sprint`, `02:30 PM Case Law & Numericals`, `07:00 PM Active Recall & Error Log Review`) with provider badge `"Offline Smart Engine"`.
- **Practice Quiz Offline Engine**: Add `buildDeterministicOfflineQuiz(...)` in `GeminiAiRepository.kt` that pulls deduplicated questions matching the requested domain (`CONCOR`, `Industrial Relations`, `Labour Welfare`, `OB & HRM`, `Strategic HR`, `General Aptitude`) from `ConcorPastQuestionsBank.allQuestions()` and `StudySeedData.offlinePracticeQuestions()`, prioritizing unseen hashes and transforming them into `AiQuizQuestion` items with full explanations.
- **Improvement Trend Report Offline Engine**: Add `buildDeterministicImprovementReport(...)` in `GeminiAiRepository.kt` that calculates real accuracy trajectory, negative-marking deduction rate, weakest domain gap, and a 7-day corrective action plan directly from the user's Room `MockTestEntity` and `SyllabusTopicEntity` history.

---

## 3. Live Room-Backed 8 AM Briefing Notification & Desktop Widget Sync (`DailyBriefingReceiver.kt` & `BootRescheduleReceiver.kt`)
### Audit Finding
- When the 8:00 AM alarm fires, `DailyBriefingReceiver.onReceive` only renders static intent strings instead of querying today's actual study plan, locked exam countdown, and daily goal progress from Room, and it does not refresh the pinned Android home screen widget.
- `BootRescheduleReceiver` reschedules alarms on device boot/app update but does not trigger `StudyPlanWidgetUpdater.requestUpdate(appContext)`.

### Remediation
- Upgrade `DailyBriefingReceiver.onReceive` using `goAsync()` + coroutine on `Dispatchers.IO` to:
  1. Read `getWidgetSnapshot()` from `StudyLocalRepository`.
  2. If today's 8 AM briefing hasn't been generated yet, auto-seed today's deterministic 8 AM study plan in Room so the notification and home screen widget immediately show actionable tasks at 8:00 AM.
  3. Post a rich BigText notification showing the locked exam countdown, today's top 8 AM task, and daily goal progress (`earned / goal min`).
  4. Call `StudyPlanWidgetUpdater.requestUpdate(appContext)` so the Android desktop widget updates right at 8:00 AM.
- Update `BootRescheduleReceiver` to also invoke `StudyPlanWidgetUpdater.requestUpdate(appContext)` upon boot or package replacement.

---

## 4. Lifecycle-Aware CBT Mock Timer Auto-Pause & Immediate Checkpoint (`StudyHubViewModel.kt`, `MainActivity.kt`, `PracticeScreen.kt`)
### Audit Finding
During an active CBT mock exam, if the user locks their phone screen or switches to another app, the coroutine loop keeps ticking or drifts, and the draft only checkpoints every 15 seconds.

### Remediation
- Add `onAppBackgrounded()` in `StudyHubViewModel.kt` wired to `Lifecycle.Event.ON_STOP` in `MainActivity.kt`:
  - If an active CBT quiz is running and not paused (`!quiz.isSubmitted && !quiz.isPaused`), automatically pause the timer (`isPaused = true`), immediately persist the draft checkpoint to Room (`persistActiveQuizCheckpoint(pausedState)`), and show a status banner (`"Exam auto-paused & checkpoint saved while app was in background — tap Resume when ready"`).
- Harden `startQuizTimer()` with wall-clock monotonic timestamp tracking (`System.nanoTime()`) so each 1-second tick during active foreground play never accumulates coroutine scheduling drift.

---

## 5. Exact Weekly Sprint Recalculation on Mock Addition & Deletion (`StudyLocalRepository.kt`)
### Audit Finding
`updateCurrentWeeklySprint` computes `avgAccuracy` incrementally and is not called when `deleteMock(testId)` deletes a mock test, leaving stale mock counts and accuracy averages in the current week's sprint card.

### Remediation
- Replace incremental floating-point averaging with `recalculateWeeklySprintForWeek(weekKey: String)` in `StudyLocalRepository.kt`, which queries `dao.getMockTestsOnce().filter { it.weekKey == weekKey }` and computes exact `mocksCompleted`, `avgAccuracy`, and `bestAccuracy`.
- Call `recalculateWeeklySprintForWeek(currentWeekKey)` after both inserting a mock (`saveMockAttempt`) and deleting a mock (`deleteMock`).

---

## 6. Anchored Curated PSU Job Alert Deadlines & Compiler Warning Cleanup (`PsuJobAlertEngine.kt` & `AnalyticsScreen.kt`)
### Audit Finding
- `PsuJobAlertEngine.latestPsuHrNotifications()` calls `DateUtil.defaultUpcomingDate(N)` dynamically on every call, so a curated notification's deadline is always `today + N days` and never counts down as days pass.
- `AnalyticsScreen.kt` uses deprecated `Icons.Filled.CompareArrows` at lines 369 and 533.

### Remediation
- Anchor curated PSU recruitment deadlines in `PsuJobAlertEngine.kt` to a deterministic cycle window derived from the current month/year (so deadlines count down realistically day-by-day and automatically roll forward to the next recruitment cycle window once expired).
- Replace `Icons.Filled.CompareArrows` with `Icons.AutoMirrored.Filled.CompareArrows` in `AnalyticsScreen.kt`.

---

## Verification & Testing Plan
1. **Unit Tests (`PsuPulseCoreEnginesTest.kt`)**:
   - Add tests verifying the deterministic offline 8 AM schedule generator, offline quiz fallback, exact weekly sprint recalculation after mock deletion, and anchored PSU job alert deadline countdowns.
2. **Build & Test Execution**:
   - Run `gradle :app:testDebugUnitTest --tests com.example.PsuPulseCoreEnginesTest`
   - Run `compile_applet` to confirm zero errors and clean compilation.
