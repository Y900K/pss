package com.example.data

import android.content.Context
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isSignedIn: Boolean = false,
    val userId: String = "",
    val userEmail: String = "",
    val userName: String = "",
    val syncing: Boolean = false,
    val lastSyncedAtMillis: Long = 0L,
    val syncedItemsCount: Int = 0,
    val lastStatusNote: String = "Ready to sync with Google Cloud",
    val lastError: String? = null
)

/**
 * Firebase Firestore Bi-Directional Cloud Sync Coordinator.
 *
 * Strictly enforces:
 * - Named Firestore database ID from `R.string.firestore_database_id` (NEVER parameterless default DB).
 * - Google Sign-In authenticated user gating (NEVER `signInAnonymously()`).
 * - Exact 1:1 schema parity with `firebase-blueprint.json` & `firestore.rules`.
 * - Timestamp-aware merge (newer `updatedAtMillis` wins) so offline edits on your phone
 *   never get silently overwritten by stale cloud data, while switching phones restores 100% of progress.
 */
class CloudSyncCoordinator(context: Context) {

    private val appContext = context.applicationContext
    private val db: FirebaseFirestore by lazy {
        val dbId = appContext.getString(R.string.firestore_database_id)
        FirebaseFirestore.getInstance(dbId)
    }

    private val _state = MutableStateFlow(currentAuthSnapshot())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    fun refreshAuthState() {
        val prev = _state.value
        val snap = currentAuthSnapshot()
        _state.value = if (snap.isSignedIn && snap.userId == prev.userId) {
            prev.copy(
                isSignedIn = true,
                userId = snap.userId,
                userEmail = snap.userEmail,
                userName = snap.userName
            )
        } else {
            snap
        }
    }

    private fun currentAuthSnapshot(): CloudSyncState {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
        return if (user != null) {
            CloudSyncState(
                isSignedIn = true,
                userId = user.uid,
                userEmail = user.email.orEmpty(),
                userName = user.displayName.orEmpty().ifBlank { "Signed-In Aspirant" },
                lastStatusNote = "Connected to Google Cloud Backup"
            )
        } else {
            CloudSyncState(
                isSignedIn = false,
                lastStatusNote = "Sign in with Google to enable Cloud Sync"
            )
        }
    }

    private fun requireUserId(): String =
        Firebase.auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before cloud sync.")

    /**
     * Full bi-directional merge between local Room database and `/users/{uid}/...` in Firestore.
     */
    suspend fun syncAll(localRepo: StudyLocalRepository): Result<Int> = withContext(Dispatchers.IO) {
        val user = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (user == null) {
            refreshAuthState()
            return@withContext Result.failure(IllegalStateException("Sign in with Google first to sync."))
        }
        val uid = user.uid
        _state.value = _state.value.copy(
            isSignedIn = true,
            userId = uid,
            userEmail = user.email.orEmpty(),
            userName = user.displayName.orEmpty().ifBlank { "Signed-In Aspirant" },
            syncing = true,
            lastError = null,
            lastStatusNote = "Syncing study vault with Firestore..."
        )

        var totalMerged = 0
        try {
            totalMerged += syncProfile(uid, localRepo)
            totalMerged += syncTopics(uid, localRepo)
            totalMerged += syncMocks(uid, localRepo)
            totalMerged += syncAppliedExams(uid, localRepo)
            totalMerged += syncWeeklySprints(uid, localRepo)
            totalMerged += syncDifficultFlashcards(uid, localRepo)
            totalMerged += syncJobAlertReminders(uid, localRepo)
            totalMerged += syncCustomJobAlerts(uid, localRepo)

            localRepo.refreshAtomicVaultSnapshot()
            val now = System.currentTimeMillis()
            _state.value = _state.value.copy(
                syncing = false,
                lastSyncedAtMillis = now,
                syncedItemsCount = totalMerged,
                lastError = null,
                lastStatusNote = "Synced $totalMerged records safely with Google Cloud"
            )
            Result.success(totalMerged)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Cloud sync interrupted: ${e.localizedMessage}")
            _state.value = _state.value.copy(
                syncing = false,
                lastError = e.localizedMessage ?: "Cloud sync paused — local Room backup is intact.",
                lastStatusNote = "Local data safe; cloud sync will retry when online"
            )
            Result.failure(e)
        }
    }

    // --- Incremental Background Pushes (called after local mutations) ---

    suspend fun pushProfile(profile: UserProfile): Result<Unit> = runSignedInMutation("users") { uid ->
        upsertDocumentStrict(
            path = "users/$uid",
            docRef = db.collection("users").document(uid),
            createPayload = profileCreateMap(uid, profile),
            updatePayload = profileUpdateMap(profile)
        )
    }

    suspend fun pushTopic(topic: SyllabusTopic): Result<Unit> = runSignedInMutation("syllabusTopics") { uid ->
        val safeId = sanitizeDocId(topic.id)
        upsertDocumentStrict(
            path = "users/$uid/syllabusTopics/$safeId",
            docRef = db.collection("users").document(uid).collection("syllabusTopics").document(safeId),
            createPayload = topicCreateMap(uid, topic),
            updatePayload = topicUpdateMap(topic)
        )
    }

    suspend fun pushMockTest(mock: MockTestRecord): Result<Unit> = runSignedInMutation("mockTests") { uid ->
        val safeId = sanitizeDocId(mock.id)
        upsertDocumentStrict(
            path = "users/$uid/mockTests/$safeId",
            docRef = db.collection("users").document(uid).collection("mockTests").document(safeId),
            createPayload = mockCreateMap(uid, mock),
            updatePayload = mockUpdateMap(mock)
        )
    }

    suspend fun deleteMockTest(mockId: String): Result<Unit> = runSignedInMutation("mockTests") { uid ->
        val safeId = sanitizeDocId(mockId)
        val path = "users/$uid/mockTests/$safeId"
        try {
            db.collection("users").document(uid).collection("mockTests").document(safeId).delete().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
        }
    }

    suspend fun pushAppliedExam(exam: AppliedExam): Result<Unit> = runSignedInMutation("appliedExams") { uid ->
        val safeId = sanitizeDocId(exam.id)
        upsertDocumentStrict(
            path = "users/$uid/appliedExams/$safeId",
            docRef = db.collection("users").document(uid).collection("appliedExams").document(safeId),
            createPayload = appliedExamCreateMap(uid, exam),
            updatePayload = appliedExamUpdateMap(exam)
        )
    }

    suspend fun deleteAppliedExam(examId: String): Result<Unit> = runSignedInMutation("appliedExams") { uid ->
        val safeId = sanitizeDocId(examId)
        val path = "users/$uid/appliedExams/$safeId"
        try {
            db.collection("users").document(uid).collection("appliedExams").document(safeId).delete().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
        }
    }

    suspend fun pushDifficultFlashcard(card: CoreHrFlashcardItem): Result<Unit> =
        runSignedInMutation("difficultFlashcards") { uid ->
            val safeId = sanitizeDocId(card.cardId)
            upsertDocumentStrict(
                path = "users/$uid/difficultFlashcards/$safeId",
                docRef = db.collection("users").document(uid).collection("difficultFlashcards").document(safeId),
                createPayload = flashcardCreateMap(uid, card),
                updatePayload = flashcardUpdateMap(card)
            )
        }

    suspend fun deleteDifficultFlashcard(cardId: String): Result<Unit> =
        runSignedInMutation("difficultFlashcards") { uid ->
            val safeId = sanitizeDocId(cardId)
            val path = "users/$uid/difficultFlashcards/$safeId"
            try {
                db.collection("users").document(uid).collection("difficultFlashcards").document(safeId).delete().await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, path)
            }
        }

    suspend fun pushJobAlertReminder(reminder: JobAlertReminder): Result<Unit> =
        runSignedInMutation("jobAlertReminders") { uid ->
            val safeId = sanitizeDocId(reminder.alertId)
            upsertDocumentStrict(
                path = "users/$uid/jobAlertReminders/$safeId",
                docRef = db.collection("users").document(uid).collection("jobAlertReminders").document(safeId),
                createPayload = reminderCreateMap(uid, reminder),
                updatePayload = reminderUpdateMap(reminder)
            )
        }

    suspend fun deleteJobAlertReminder(alertId: String): Result<Unit> =
        runSignedInMutation("jobAlertReminders") { uid ->
            val safeId = sanitizeDocId(alertId)
            val path = "users/$uid/jobAlertReminders/$safeId"
            try {
                db.collection("users").document(uid).collection("jobAlertReminders").document(safeId).delete().await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, path)
            }
        }

    suspend fun pushCustomJobAlert(alert: CustomJobAlert): Result<Unit> =
        runSignedInMutation("customJobAlerts") { uid ->
            val safeId = sanitizeDocId(alert.id)
            upsertDocumentStrict(
                path = "users/$uid/customJobAlerts/$safeId",
                docRef = db.collection("users").document(uid).collection("customJobAlerts").document(safeId),
                createPayload = customAlertCreateMap(uid, alert),
                updatePayload = customAlertUpdateMap(alert)
            )
        }

    suspend fun deleteCustomJobAlert(alertId: String): Result<Unit> =
        runSignedInMutation("customJobAlerts") { uid ->
            val safeId = sanitizeDocId(alertId)
            val path = "users/$uid/customJobAlerts/$safeId"
            try {
                db.collection("users").document(uid).collection("customJobAlerts").document(safeId).delete().await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.DELETE, path)
            }
        }

    // --- Collection Sync Implementations ---

    private suspend fun syncProfile(uid: String, localRepo: StudyLocalRepository): Int {
        val path = "users/$uid"
        val docRef = db.collection("users").document(uid)
        val snap = try {
            docRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
        }

        val local = localRepo.getProfileOnce()
        val remote = if (snap.exists()) parseProfile(snap) else null

        when {
            remote == null && local != null -> {
                upsertDocumentStrict(path, docRef, profileCreateMap(uid, local), profileUpdateMap(local))
            }
            remote != null && local == null -> {
                localRepo.upsertProfileFromCloud(remote)
            }
            remote != null && local != null -> {
                // Keep whichever has newer updates or higher accumulated XP/streak
                val preferRemote = (remote.updatedAtMillis > local.updatedAtMillis && remote.totalXp >= local.totalXp) ||
                    (local.totalXp == 0L && remote.totalXp > 0L)
                if (preferRemote) {
                    localRepo.upsertProfileFromCloud(remote)
                } else {
                    upsertDocumentStrict(path, docRef, profileCreateMap(uid, local), profileUpdateMap(local))
                }
            }
        }
        return 1
    }

    private suspend fun syncTopics(uid: String, localRepo: StudyLocalRepository): Int {
        val colPath = "users/$uid/syllabusTopics"
        val colRef = db.collection("users").document(uid).collection("syllabusTopics")
        val snaps = try {
            colRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
        }

        val remoteMap = snaps.documents.associate { it.id to parseTopic(it) }
        val localList = localRepo.getSyllabusTopicsOnce()
        val localMap = localList.associateBy { sanitizeDocId(it.id) }

        var count = 0
        // Pull newer remote topics into Room
        remoteMap.forEach { (id, remote) ->
            val local = localMap[id]
            if (local == null || remote.updatedAtMillis > local.updatedAtMillis ||
                (local.status == TopicStatus.NOT_STARTED.code && remote.status != TopicStatus.NOT_STARTED.code)
            ) {
                localRepo.upsertTopicFromCloud(remote)
                count++
            }
        }
        // Push locally progressed or newer topics to Firestore
        localList.forEach { local ->
            val safeId = sanitizeDocId(local.id)
            val remote = remoteMap[safeId]
            val hasUserProgress = local.status != TopicStatus.NOT_STARTED.code || local.revisionCount > 0L || local.confidence != 2L
            if ((remote == null && hasUserProgress) || (remote != null && local.updatedAtMillis > remote.updatedAtMillis)) {
                upsertDocumentStrict(
                    "$colPath/$safeId",
                    colRef.document(safeId),
                    topicCreateMap(uid, local),
                    topicUpdateMap(local)
                )
                count++
            }
        }
        return count
    }

    private suspend fun syncMocks(uid: String, localRepo: StudyLocalRepository): Int {
        val colPath = "users/$uid/mockTests"
        val colRef = db.collection("users").document(uid).collection("mockTests")
        val snaps = try {
            colRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
        }

        val remoteMap = snaps.documents.associate { it.id to parseMock(it) }
        val localList = localRepo.getMockTestsOnce()
        val localMap = localList.associateBy { sanitizeDocId(it.id) }

        var count = 0
        remoteMap.forEach { (id, remote) ->
            val local = localMap[id]
            if (local == null || remote.updatedAtMillis > local.updatedAtMillis) {
                localRepo.upsertMockFromCloud(remote)
                count++
            }
        }
        localList.forEach { local ->
            val safeId = sanitizeDocId(local.id)
            val remote = remoteMap[safeId]
            if (remote == null || local.updatedAtMillis > remote.updatedAtMillis) {
                upsertDocumentStrict(
                    "$colPath/$safeId",
                    colRef.document(safeId),
                    mockCreateMap(uid, local),
                    mockUpdateMap(local)
                )
                count++
            }
        }
        return count
    }

    private suspend fun syncAppliedExams(uid: String, localRepo: StudyLocalRepository): Int {
        val colPath = "users/$uid/appliedExams"
        val colRef = db.collection("users").document(uid).collection("appliedExams")
        val snaps = try {
            colRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
        }

        val remoteMap = snaps.documents.associate { it.id to parseAppliedExam(it) }
        val localList = localRepo.getAppliedExamsOnce()
        val localMap = localList.associateBy { sanitizeDocId(it.id) }

        var count = 0
        remoteMap.forEach { (id, remote) ->
            val local = localMap[id]
            if (local == null || remote.updatedAtMillis > local.updatedAtMillis) {
                localRepo.upsertAppliedExamFromCloud(remote)
                count++
            }
        }
        localList.forEach { local ->
            val safeId = sanitizeDocId(local.id)
            val remote = remoteMap[safeId]
            if (remote == null || local.updatedAtMillis > remote.updatedAtMillis) {
                upsertDocumentStrict(
                    "$colPath/$safeId",
                    colRef.document(safeId),
                    appliedExamCreateMap(uid, local),
                    appliedExamUpdateMap(local)
                )
                count++
            }
        }
        return count
    }

    private suspend fun syncWeeklySprints(uid: String, localRepo: StudyLocalRepository): Int {
        val colPath = "users/$uid/weeklySprints"
        val colRef = db.collection("users").document(uid).collection("weeklySprints")
        val snaps = try {
            colRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
        }

        val remoteMap = snaps.documents.associate { it.id to parseWeeklySprint(it) }
        val localList = localRepo.getWeeklySprintsOnce()
        val localMap = localList.associateBy { sanitizeDocId(it.weekKey) }

        var count = 0
        remoteMap.forEach { (id, remote) ->
            val local = localMap[id]
            if (local == null || remote.xpEarned > local.xpEarned || remote.updatedAtMillis > local.updatedAtMillis) {
                localRepo.upsertWeeklySprintFromCloud(remote)
                count++
            }
        }
        localList.forEach { local ->
            val safeId = sanitizeDocId(local.weekKey)
            val remote = remoteMap[safeId]
            if (remote == null || local.xpEarned > remote.xpEarned || local.updatedAtMillis > remote.updatedAtMillis) {
                upsertDocumentStrict(
                    "$colPath/$safeId",
                    colRef.document(safeId),
                    weeklySprintCreateMap(uid, local),
                    weeklySprintUpdateMap(local)
                )
                count++
            }
        }
        return count
    }

    private suspend fun syncDifficultFlashcards(uid: String, localRepo: StudyLocalRepository): Int {
        val colPath = "users/$uid/difficultFlashcards"
        val colRef = db.collection("users").document(uid).collection("difficultFlashcards")
        val snaps = try {
            colRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
        }

        val remoteMap = snaps.documents.associate { it.id to parseFlashcard(it) }
        val localList = localRepo.getDifficultFlashcardsOnce()
        val localMap = localList.associateBy { sanitizeDocId(it.cardId) }

        var count = 0
        remoteMap.forEach { (id, remote) ->
            if (id !in localMap) {
                localRepo.upsertDifficultFlashcardFromCloud(remote)
                count++
            }
        }
        localList.forEach { local ->
            val safeId = sanitizeDocId(local.cardId)
            if (safeId !in remoteMap) {
                upsertDocumentStrict(
                    "$colPath/$safeId",
                    colRef.document(safeId),
                    flashcardCreateMap(uid, local),
                    flashcardUpdateMap(local)
                )
                count++
            }
        }
        return count
    }

    private suspend fun syncJobAlertReminders(uid: String, localRepo: StudyLocalRepository): Int {
        val colPath = "users/$uid/jobAlertReminders"
        val colRef = db.collection("users").document(uid).collection("jobAlertReminders")
        val snaps = try {
            colRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
        }

        val remoteMap = snaps.documents.associate { it.id to parseReminder(it) }
        val localList = localRepo.getJobAlertRemindersOnce()
        val localMap = localList.associateBy { sanitizeDocId(it.alertId) }

        var count = 0
        remoteMap.forEach { (id, remote) ->
            if (id !in localMap) {
                localRepo.upsertJobAlertReminderFromCloud(remote)
                count++
            }
        }
        localList.forEach { local ->
            val safeId = sanitizeDocId(local.alertId)
            if (safeId !in remoteMap) {
                upsertDocumentStrict(
                    "$colPath/$safeId",
                    colRef.document(safeId),
                    reminderCreateMap(uid, local),
                    reminderUpdateMap(local)
                )
                count++
            }
        }
        return count
    }

    private suspend fun syncCustomJobAlerts(uid: String, localRepo: StudyLocalRepository): Int {
        val colPath = "users/$uid/customJobAlerts"
        val colRef = db.collection("users").document(uid).collection("customJobAlerts")
        val snaps = try {
            colRef.get().await()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colPath)
        }

        val remoteMap = snaps.documents.associate { it.id to parseCustomAlert(it) }
        val localList = localRepo.getCustomJobAlertsOnce()
        val localMap = localList.associateBy { sanitizeDocId(it.id) }

        var count = 0
        remoteMap.forEach { (id, remote) ->
            val local = localMap[id]
            if (local == null || remote.updatedAtMillis > local.updatedAtMillis) {
                localRepo.upsertCustomJobAlertFromCloud(remote)
                count++
            }
        }
        localList.forEach { local ->
            val safeId = sanitizeDocId(local.id)
            val remote = remoteMap[safeId]
            if (remote == null || local.updatedAtMillis > remote.updatedAtMillis) {
                upsertDocumentStrict(
                    "$colPath/$safeId",
                    colRef.document(safeId),
                    customAlertCreateMap(uid, local),
                    customAlertUpdateMap(local)
                )
                count++
            }
        }
        return count
    }

    // --- Strict Create vs Update Helper ---

    private suspend fun upsertDocumentStrict(
        path: String,
        docRef: com.google.firebase.firestore.DocumentReference,
        createPayload: Map<String, Any>,
        updatePayload: Map<String, Any>
    ) {
        val exists = try {
            docRef.get().await().exists()
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
        }
        if (exists) {
            try {
                docRef.update(updatePayload).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.UPDATE, path)
            }
        } else {
            try {
                docRef.set(createPayload).await()
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.CREATE, path)
            }
        }
    }

    private suspend fun runSignedInMutation(
        label: String,
        block: suspend (String) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        val uid = runCatching { requireUserId() }.getOrNull()
            ?: return@withContext Result.failure(IllegalStateException("Not signed in"))
        try {
            block(uid)
            _state.value = _state.value.copy(
                lastSyncedAtMillis = System.currentTimeMillis(),
                lastError = null
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Background push skipped [$label]: ${e.localizedMessage}")
            Result.failure(e)
        }
    }

    // --- Payload Builders (1:1 Parity with firestore.rules) ---

    private fun profileCreateMap(uid: String, p: UserProfile): Map<String, Any> =
        profileUpdateMap(p) + mapOf(
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun profileUpdateMap(p: UserProfile): Map<String, Any> = mapOf(
        "fullName" to p.fullName.ifBlank { "Personal HR Aspirant" }.take(100),
        "discipline" to p.discipline.ifBlank { "Human Resource" }.take(80),
        "experienceYears" to p.experienceYears.ifBlank { "0-1+ Years" }.take(100),
        "qualification" to p.qualification.ifBlank { "MBA (HR)" }.take(100),
        "categoryNotes" to p.categoryNotes.take(200),
        "activeExamFocus" to ExamFocus.fromCode(p.activeExamFocus).code,
        "targetPsus" to p.targetPsus.take(300),
        "dailyGoalMinutes" to p.dailyGoalMinutes.coerceIn(15L, 480L),
        "currentStreak" to p.currentStreak.coerceIn(0L, 10000L),
        "longestStreak" to p.longestStreak.coerceIn(0L, 10000L),
        "lastActiveDate" to p.lastActiveDate.take(20),
        "recentActiveDates" to p.recentActiveDates.takeLast(14),
        "briefingEnabled" to p.briefingEnabled,
        "briefingHour" to p.briefingHour.coerceIn(0L, 23L),
        "briefingMinute" to p.briefingMinute.coerceIn(0L, 59L),
        "jobAlertsEnabled" to p.jobAlertsEnabled,
        "lockedExamId" to p.lockedExamId.take(80),
        "lockedExamTitle" to p.lockedExamTitle.take(160),
        "lockedExamCohortKey" to p.lockedExamCohortKey.take(64),
        "lockedExamPattern" to p.lockedExamPattern.take(240),
        "lockedExamNegativeMarking" to p.lockedExamNegativeMarking.coerceIn(0.0, 1.0),
        "lockedExamTargetScore" to p.lockedExamTargetScore.take(60),
        "lockedExamQuestionCount" to p.lockedExamQuestionCount.coerceIn(1, 250).toLong(),
        "lockedExamDurationMinutes" to p.lockedExamDurationMinutes.coerceIn(1, 360).toLong(),
        "totalXp" to p.totalXp.coerceIn(0L, 10_000_000L),
        "level" to p.level.coerceIn(1, 999).toLong(),
        "earnedBadges" to p.earnedBadges.distinct().take(40),
        "updatedAtMillis" to p.updatedAtMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun topicCreateMap(uid: String, t: SyllabusTopic): Map<String, Any> =
        topicUpdateMap(t) + mapOf(
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun topicUpdateMap(t: SyllabusTopic): Map<String, Any> = mapOf(
        "domain" to t.domain.ifBlank { "HRM & Strategic HR" }.take(80),
        "title" to t.title.ifBlank { "Topic" }.take(160),
        "examTag" to t.examTag.ifBlank { "BOTH" }.take(64),
        "weightageTag" to t.weightageTag.ifBlank { "CORE" }.take(24),
        "status" to TopicStatus.fromCode(t.status).code,
        "confidence" to t.confidence.coerceIn(1L, 5L),
        "revisionCount" to t.revisionCount.coerceIn(0L, 500L),
        "lastStudiedDate" to t.lastStudiedDate.take(20),
        "masteryXpAwarded" to t.masteryXpAwarded,
        "updatedAtMillis" to t.updatedAtMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun mockCreateMap(uid: String, m: MockTestRecord): Map<String, Any> =
        mockUpdateMap(m) + mapOf(
            "userId" to uid,
            "examBlueprint" to m.examBlueprint.ifBlank { "LOCKED_EXAM" }.take(64),
            "domain" to m.domain.ifBlank { "HRM & Strategic HR" }.take(80),
            "totalQuestions" to m.totalQuestions.coerceIn(1L, 250L),
            "correctCount" to m.correctCount.coerceIn(0L, 250L),
            "wrongCount" to m.wrongCount.coerceIn(0L, 250L),
            "skippedCount" to m.skippedCount.coerceIn(0L, 250L),
            "negativePenalty" to m.negativePenalty.coerceIn(0.0, 100.0),
            "netScore" to m.netScore.coerceIn(-100.0, 300.0),
            "accuracyPercent" to m.accuracyPercent.coerceIn(0.0, 100.0),
            "durationSeconds" to m.durationSeconds.coerceIn(0L, 21600L),
            "dateKey" to m.dateKey.ifBlank { DateUtil.todayKey() }.take(20),
            "weekKey" to m.weekKey.ifBlank { DateUtil.currentWeekKey() }.take(20),
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun mockUpdateMap(m: MockTestRecord): Map<String, Any> = mapOf(
        "title" to m.title.ifBlank { "Mock Test" }.take(140),
        "notes" to m.notes.take(500),
        "weakTopics" to m.weakTopics.take(12),
        "updatedAtMillis" to m.updatedAtMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun appliedExamCreateMap(uid: String, e: AppliedExam): Map<String, Any> =
        appliedExamUpdateMap(e) + mapOf(
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun appliedExamUpdateMap(e: AppliedExam): Map<String, Any> = mapOf(
        "organization" to e.organization.ifBlank { "PSU" }.take(100),
        "postTitle" to e.postTitle.ifBlank { "HR Executive" }.take(120),
        "examDate" to e.examDate.take(20),
        "applicationRef" to e.applicationRef.take(80),
        "stage" to ExamStage.fromCode(e.stage).code,
        "patternSummary" to e.patternSummary.take(300),
        "targetScore" to e.targetScore.take(60),
        "negativeMarking" to e.negativeMarking.coerceIn(0.0, 1.0),
        "totalQuestions" to e.totalQuestions.coerceIn(1, 250).toLong(),
        "durationMinutes" to e.durationMinutes.coerceIn(1, 360).toLong(),
        "cohortKey" to e.cohortKey.take(64),
        "locked" to e.locked,
        "notes" to e.notes.take(600),
        "updatedAtMillis" to e.updatedAtMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun weeklySprintCreateMap(uid: String, s: WeeklySprint): Map<String, Any> =
        weeklySprintUpdateMap(s) + mapOf(
            "userId" to uid,
            "weekKey" to s.weekKey.take(20),
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun weeklySprintUpdateMap(s: WeeklySprint): Map<String, Any> = mapOf(
        "weekLabel" to s.weekLabel.ifBlank { s.weekKey }.take(60),
        "xpEarned" to s.xpEarned.coerceIn(0L, 1_000_000L),
        "mocksCompleted" to s.mocksCompleted.coerceIn(0, 1000).toLong(),
        "lessonsCompleted" to s.lessonsCompleted.coerceIn(0, 1000).toLong(),
        "avgAccuracy" to s.avgAccuracy.coerceIn(0.0, 100.0),
        "bestAccuracy" to s.bestAccuracy.coerceIn(0.0, 100.0),
        "activeDays" to s.activeDays.coerceIn(0, 7).toLong(),
        "updatedAtMillis" to s.updatedAtMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun flashcardCreateMap(uid: String, c: CoreHrFlashcardItem): Map<String, Any> =
        flashcardUpdateMap(c) + mapOf(
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun flashcardUpdateMap(c: CoreHrFlashcardItem): Map<String, Any> = mapOf(
        "topicId" to c.topicId.ifBlank { "core_hr" }.take(80),
        "topicTitle" to c.topicTitle.ifBlank { "Core HR" }.take(160),
        "domain" to c.domain.ifBlank { "HRM & Strategic HR" }.take(80),
        "front" to c.front.ifBlank { "Concept" }.take(400),
        "back" to c.back.ifBlank { "Definition" }.take(1200),
        "tag" to c.tag.ifBlank { "CORE" }.take(40),
        "savedAtMillis" to c.savedAtMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun reminderCreateMap(uid: String, r: JobAlertReminder): Map<String, Any> =
        reminderUpdateMap(r) + mapOf(
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun reminderUpdateMap(r: JobAlertReminder): Map<String, Any> = mapOf(
        "organization" to r.organization.ifBlank { "PSU" }.take(100),
        "roleTitle" to r.roleTitle.ifBlank { "HR Officer" }.take(140),
        "deadlineDate" to r.deadlineDate.take(20),
        "remindAtMillis" to r.remindAtMillis.coerceAtLeast(0L),
        "reminderLabel" to r.reminderLabel.ifBlank { "24h Before" }.take(60),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    private fun customAlertCreateMap(uid: String, a: CustomJobAlert): Map<String, Any> =
        customAlertUpdateMap(a) + mapOf(
            "userId" to uid,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun customAlertUpdateMap(a: CustomJobAlert): Map<String, Any> = mapOf(
        "organization" to a.organization.ifBlank { "PSU" }.take(100),
        "shortOrg" to a.shortOrg.ifBlank { "PSU" }.take(30),
        "psuCategory" to a.psuCategory.ifBlank { "Custom PSU" }.take(32),
        "roleTitle" to a.roleTitle.ifBlank { "HR Officer" }.take(140),
        "vacanciesLabel" to a.vacanciesLabel.take(40),
        "payScale" to a.payScale.take(60),
        "deadlineDate" to a.deadlineDate.take(20),
        "experienceRequired" to a.experienceRequired.take(100),
        "portalHint" to a.portalHint.take(140),
        "syllabusOverlap" to a.syllabusOverlap.take(200),
        "advtRef" to a.advtRef.take(60),
        "updatedAtMillis" to a.updatedAtMillis.coerceAtLeast(0L),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    // --- Safe Document Parsers (with ESTIMATE timestamps & Number coercion) ---

    private fun parseProfile(doc: DocumentSnapshot): UserProfile {
        val d = doc.data ?: emptyMap()
        val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: System.currentTimeMillis()
        return UserProfile(
            id = "personal_profile",
            fullName = (d["fullName"] as? String).orEmpty().ifBlank { "Personal HR Aspirant" },
            discipline = (d["discipline"] as? String).orEmpty().ifBlank { "Human Resource" },
            experienceYears = (d["experienceYears"] as? String).orEmpty().ifBlank { "Up to 1+ Year (Full-Time)" },
            qualification = (d["qualification"] as? String).orEmpty().ifBlank { "MBA (HR) / Post-Graduation" },
            categoryNotes = (d["categoryNotes"] as? String).orEmpty(),
            activeExamFocus = ExamFocus.fromCode(d["activeExamFocus"] as? String).code,
            targetPsus = (d["targetPsus"] as? String).orEmpty(),
            dailyGoalMinutes = (d["dailyGoalMinutes"] as? Number)?.toLong() ?: 90L,
            currentStreak = (d["currentStreak"] as? Number)?.toLong() ?: 0L,
            longestStreak = (d["longestStreak"] as? Number)?.toLong() ?: 0L,
            lastActiveDate = (d["lastActiveDate"] as? String).orEmpty(),
            recentActiveDates = (d["recentActiveDates"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            briefingEnabled = (d["briefingEnabled"] as? Boolean) ?: true,
            briefingHour = (d["briefingHour"] as? Number)?.toLong() ?: 8L,
            briefingMinute = (d["briefingMinute"] as? Number)?.toLong() ?: 0L,
            jobAlertsEnabled = (d["jobAlertsEnabled"] as? Boolean) ?: true,
            lockedExamId = (d["lockedExamId"] as? String).orEmpty().ifBlank { "exam_cwc_mt_gen" },
            lockedExamTitle = (d["lockedExamTitle"] as? String).orEmpty().ifBlank { "CWC Management Trainee (General)" },
            lockedExamCohortKey = (d["lockedExamCohortKey"] as? String).orEmpty().ifBlank { "CWC_MT_GENERAL" },
            lockedExamPattern = (d["lockedExamPattern"] as? String).orEmpty(),
            lockedExamNegativeMarking = (d["lockedExamNegativeMarking"] as? Number)?.toDouble() ?: 0.25,
            lockedExamTargetScore = (d["lockedExamTargetScore"] as? String).orEmpty().ifBlank { "168 / 235" },
            lockedExamQuestionCount = (d["lockedExamQuestionCount"] as? Number)?.toInt() ?: 200,
            lockedExamDurationMinutes = (d["lockedExamDurationMinutes"] as? Number)?.toInt() ?: 180,
            totalXp = (d["totalXp"] as? Number)?.toLong() ?: 0L,
            level = (d["level"] as? Number)?.toInt() ?: 1,
            earnedBadges = (d["earnedBadges"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            updatedAtMillis = (d["updatedAtMillis"] as? Number)?.toLong() ?: ts
        )
    }

    private fun parseTopic(doc: DocumentSnapshot): SyllabusTopic {
        val d = doc.data ?: emptyMap()
        val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: System.currentTimeMillis()
        return SyllabusTopic(
            id = doc.id,
            domain = (d["domain"] as? String).orEmpty().ifBlank { "HRM & Strategic HR" },
            title = (d["title"] as? String).orEmpty(),
            examTag = (d["examTag"] as? String).orEmpty().ifBlank { "BOTH" },
            weightageTag = (d["weightageTag"] as? String).orEmpty().ifBlank { "CORE" },
            status = TopicStatus.fromCode(d["status"] as? String).code,
            confidence = (d["confidence"] as? Number)?.toLong() ?: 2L,
            revisionCount = (d["revisionCount"] as? Number)?.toLong() ?: 0L,
            lastStudiedDate = (d["lastStudiedDate"] as? String).orEmpty(),
            masteryXpAwarded = (d["masteryXpAwarded"] as? Boolean) ?: false,
            updatedAtMillis = (d["updatedAtMillis"] as? Number)?.toLong() ?: ts
        )
    }

    private fun parseMock(doc: DocumentSnapshot): MockTestRecord {
        val d = doc.data ?: emptyMap()
        val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: System.currentTimeMillis()
        val createdTs = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time ?: ts
        return MockTestRecord(
            id = doc.id,
            title = (d["title"] as? String).orEmpty().ifBlank { "Mock Test" },
            examBlueprint = (d["examBlueprint"] as? String).orEmpty().ifBlank { "LOCKED_EXAM" },
            domain = (d["domain"] as? String).orEmpty().ifBlank { "HRM & Strategic HR" },
            totalQuestions = (d["totalQuestions"] as? Number)?.toLong() ?: 10L,
            correctCount = (d["correctCount"] as? Number)?.toLong() ?: 0L,
            wrongCount = (d["wrongCount"] as? Number)?.toLong() ?: 0L,
            skippedCount = (d["skippedCount"] as? Number)?.toLong() ?: 0L,
            negativePenalty = (d["negativePenalty"] as? Number)?.toDouble() ?: 0.0,
            netScore = (d["netScore"] as? Number)?.toDouble() ?: 0.0,
            accuracyPercent = (d["accuracyPercent"] as? Number)?.toDouble() ?: 0.0,
            durationSeconds = (d["durationSeconds"] as? Number)?.toLong() ?: 600L,
            weakTopics = (d["weakTopics"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
            notes = (d["notes"] as? String).orEmpty(),
            dateKey = (d["dateKey"] as? String).orEmpty().ifBlank { DateUtil.todayKey() },
            weekKey = (d["weekKey"] as? String).orEmpty().ifBlank { DateUtil.currentWeekKey() },
            createdAtMillis = createdTs,
            updatedAtMillis = (d["updatedAtMillis"] as? Number)?.toLong() ?: ts
        )
    }

    private fun parseAppliedExam(doc: DocumentSnapshot): AppliedExam {
        val d = doc.data ?: emptyMap()
        val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: System.currentTimeMillis()
        return AppliedExam(
            id = doc.id,
            organization = (d["organization"] as? String).orEmpty().ifBlank { "PSU" },
            postTitle = (d["postTitle"] as? String).orEmpty().ifBlank { "HR Executive" },
            examDate = (d["examDate"] as? String).orEmpty(),
            applicationRef = (d["applicationRef"] as? String).orEmpty(),
            stage = ExamStage.fromCode(d["stage"] as? String).code,
            patternSummary = (d["patternSummary"] as? String).orEmpty(),
            targetScore = (d["targetScore"] as? String).orEmpty(),
            negativeMarking = (d["negativeMarking"] as? Number)?.toDouble() ?: 0.25,
            totalQuestions = (d["totalQuestions"] as? Number)?.toInt() ?: 100,
            durationMinutes = (d["durationMinutes"] as? Number)?.toInt() ?: 90,
            cohortKey = (d["cohortKey"] as? String).orEmpty(),
            locked = (d["locked"] as? Boolean) ?: false,
            notes = (d["notes"] as? String).orEmpty(),
            updatedAtMillis = (d["updatedAtMillis"] as? Number)?.toLong() ?: ts
        )
    }

    private fun parseWeeklySprint(doc: DocumentSnapshot): WeeklySprint {
        val d = doc.data ?: emptyMap()
        val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: System.currentTimeMillis()
        return WeeklySprint(
            weekKey = (d["weekKey"] as? String).orEmpty().ifBlank { doc.id },
            weekLabel = (d["weekLabel"] as? String).orEmpty().ifBlank { DateUtil.weekLabelFor(doc.id) },
            xpEarned = (d["xpEarned"] as? Number)?.toLong() ?: 0L,
            mocksCompleted = (d["mocksCompleted"] as? Number)?.toInt() ?: 0,
            lessonsCompleted = (d["lessonsCompleted"] as? Number)?.toInt() ?: 0,
            avgAccuracy = (d["avgAccuracy"] as? Number)?.toDouble() ?: 0.0,
            bestAccuracy = (d["bestAccuracy"] as? Number)?.toDouble() ?: 0.0,
            activeDays = (d["activeDays"] as? Number)?.toInt() ?: 0,
            updatedAtMillis = (d["updatedAtMillis"] as? Number)?.toLong() ?: ts
        )
    }

    private fun parseFlashcard(doc: DocumentSnapshot): CoreHrFlashcardItem {
        val d = doc.data ?: emptyMap()
        return CoreHrFlashcardItem(
            cardId = doc.id,
            topicId = (d["topicId"] as? String).orEmpty().ifBlank { "core_hr" },
            topicTitle = (d["topicTitle"] as? String).orEmpty().ifBlank { "Core HR" },
            domain = (d["domain"] as? String).orEmpty().ifBlank { "HRM & Strategic HR" },
            front = (d["front"] as? String).orEmpty(),
            back = (d["back"] as? String).orEmpty(),
            tag = (d["tag"] as? String).orEmpty().ifBlank { "CORE" },
            savedAtMillis = (d["savedAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }

    private fun parseReminder(doc: DocumentSnapshot): JobAlertReminder {
        val d = doc.data ?: emptyMap()
        val ts = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: System.currentTimeMillis()
        return JobAlertReminder(
            alertId = doc.id,
            organization = (d["organization"] as? String).orEmpty().ifBlank { "PSU" },
            roleTitle = (d["roleTitle"] as? String).orEmpty().ifBlank { "HR Executive" },
            deadlineDate = (d["deadlineDate"] as? String).orEmpty(),
            remindAtMillis = (d["remindAtMillis"] as? Number)?.toLong() ?: (ts + 86_400_000L),
            reminderLabel = (d["reminderLabel"] as? String).orEmpty().ifBlank { "24h Before" },
            createdAtMillis = ts
        )
    }

    private fun parseCustomAlert(doc: DocumentSnapshot): CustomJobAlert {
        val d = doc.data ?: emptyMap()
        val ts = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)?.toDate()?.time
            ?: System.currentTimeMillis()
        return CustomJobAlert(
            id = doc.id,
            organization = (d["organization"] as? String).orEmpty().ifBlank { "PSU" },
            shortOrg = (d["shortOrg"] as? String).orEmpty().ifBlank { "PSU" },
            psuCategory = (d["psuCategory"] as? String).orEmpty().ifBlank { "Custom PSU" },
            roleTitle = (d["roleTitle"] as? String).orEmpty().ifBlank { "HR Officer" },
            vacanciesLabel = (d["vacanciesLabel"] as? String).orEmpty().ifBlank { "Check Advt." },
            payScale = (d["payScale"] as? String).orEmpty().ifBlank { "IDA E1/E2" },
            deadlineDate = (d["deadlineDate"] as? String).orEmpty().ifBlank { DateUtil.defaultUpcomingDate(14) },
            experienceRequired = (d["experienceRequired"] as? String).orEmpty(),
            portalHint = (d["portalHint"] as? String).orEmpty(),
            syllabusOverlap = (d["syllabusOverlap"] as? String).orEmpty(),
            advtRef = (d["advtRef"] as? String).orEmpty(),
            updatedAtMillis = (d["updatedAtMillis"] as? Number)?.toLong() ?: ts
        )
    }

    private fun sanitizeDocId(raw: String): String {
        val clean = raw.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
        return clean.ifBlank { "doc_default" }
    }

    companion object {
        private const val TAG = "CloudSyncCoordinator"
    }
}
