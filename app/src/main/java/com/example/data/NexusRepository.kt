package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.math.roundToInt
import org.json.JSONArray
import org.json.JSONObject

class NexusRepository(
    private val db: FirebaseFirestore?,
    private val auth: FirebaseAuth? = runCatching { Firebase.auth }.getOrNull(),
    private val isOnlineProvider: () -> Boolean = { true },
    localContext: Context? = null
) {
    private val localStore: LocalStandaloneStore? =
        if (db == null) LocalStandaloneStore(localContext) else null

    init {
        db?.let { configureFirestoreOfflinePersistence(it) }
    }

    constructor(context: Context) : this(
        db = if (isFirebaseAvailable(context.applicationContext)) {
            runCatching {
                FirebaseFirestore.getInstance(
                    context.applicationContext.getString(R.string.firestore_database_id)
                )
            }.getOrNull()
        } else null,
        auth = getFirebaseAuthOrNull(context.applicationContext),
        isOnlineProvider = { OfflineNetworkMonitor.isOnlineNow(context.applicationContext) },
        localContext = context.applicationContext
    )

    val isCurrentlyOnline: Boolean
        get() = isOnlineProvider()

    val isCloudBacked: Boolean
        get() = db != null

    /**
     * When online, awaits server ack (with a short safety timeout so flaky networks never freeze UI).
     * When offline, Firestore has already committed the write to its durable persistent disk cache
     * and updated all active snapshot listeners immediately, so we return immediately while
     * Firestore queues automatic background cloud sync for when internet returns.
     */
    private suspend fun Task<Void>.awaitWriteOfflineSafe() {
        if (!isOnlineProvider()) return
        withTimeoutOrNull(4_500L) {
            this@awaitWriteOfflineSafe.await()
        }
    }

    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException("Cloud database is not configured in this build.")

    private fun requireUserId(): String =
        auth?.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun userDoc(uid: String) = requireDb().collection("users").document(uid)

    // =========================================================================
    // PROFILE
    // =========================================================================

    fun observeProfile(userId: String): Flow<UserProfile?> {
        localStore?.let { return it.observeProfile() }
        return flow {
            val path = "users/$userId"
            emitAll(
                userDoc(userId)
                    .snapshots()
                    .map { snap ->
                        if (snap.exists()) {
                            snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        } else null
                    }
                    .catch { error -> logFlowError(error, OperationType.GET, path, userId); throw error }
            )
        }
    }

    suspend fun ensureProfileInitialized(userId: String, defaultName: String): Result<Unit> {
        localStore?.let { return it.ensureProfileInitialized(userId, defaultName) }
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile initialization." }
            val ref = userDoc(userId)
            val snap = if (isOnlineProvider()) {
                withTimeoutOrNull(4_500L) { ref.get().await() }
                    ?: runCatching { ref.get(Source.CACHE).await() }.getOrNull()
            } else {
                runCatching { ref.get(Source.CACHE).await() }.getOrNull()
            }
            if (snap == null) {
                // Offline with no cached doc yet: keep app responsive without overwriting cloud profile.
                return Result.success(Unit)
            }
            if (!snap.exists()) {
                val draft = PendingSignUpDraft.peek()
                val safeName = (draft?.displayName?.takeIf { it.isNotBlank() } ?: defaultName)
                    .trim().ifBlank { "Traveler" }.take(50)
                val safeLang = draft?.language?.takeIf { it == "en" || it == "hi" } ?: "en"
                val safeExp = draft?.experienceLevel?.takeIf { it in listOf("beginner", "steady", "experienced") } ?: "beginner"
                val safeGoal = draft?.fitnessGoal?.takeIf {
                    it in listOf("", "build_strength", "improve_endurance", "flexibility_mobility", "steady_weight", "lean_tone", "daily_consistency")
                } ?: ""
                val payload = mutableMapOf<String, Any>(
                    "userId" to userId,
                    "displayName" to safeName,
                    "avatarKey" to "kuro",
                    "language" to safeLang,
                    "experienceLevel" to safeExp,
                    "preferredModes" to listOf("yoga", "fitness"),
                    "preferredDurationMin" to 30,
                    "selectedCharacterId" to "kuro",
                    "totalXp" to 0,
                    "completedSessionsCount" to 0,
                    "dailyCheckIn" to "",
                    "onboardingDone" to false,
                    "darkMode" to false,
                    "reducedMotion" to false,
                    "remindersEnabled" to false,
                    "avoidMovements" to "",
                    "trainingEnvironment" to "home",
                    "activeTemplateId" to "jinwoo_protocol",
                    "preferredWorkoutDays" to listOf("MON", "TUE", "WED", "FRI", "SAT"),
                    "defaultRestSeconds" to 45,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (safeGoal.isNotBlank()) {
                    payload["fitnessGoal"] = safeGoal
                }
                ref.set(payload).awaitWriteOfflineSafe()
            }
            ensureStarterCharacters(userId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileFields(userId: String, updates: Map<String, Any?>): Result<Unit> {
        localStore?.let { return it.updateProfileFields(userId, updates) }
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user profile update." }
            val clean = updates.filterValues { it != null }.toMutableMap()
            clean["updatedAt"] = FieldValue.serverTimestamp()
            userDoc(userId).update(clean).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // SESSIONS & XP PROGRESSION
    // =========================================================================

    fun observeSessions(userId: String): Flow<List<CompletedSession>> {
        localStore?.let { return it.observeSessions() }
        return flow {
            val path = "users/$userId/sessions"
            emitAll(
                userDoc(userId).collection("sessions")
                    .orderBy("completedAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(CompletedSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun logCompletedSession(
        userId: String,
        title: String,
        category: String,
        durationMin: Int,
        xpAwarded: Int,
        notes: String,
        currentTotalXp: Int,
        currentCompletedCount: Int
    ): Result<Int> {
        localStore?.let {
            return it.logCompletedSession(
                title = title,
                category = category,
                durationMin = durationMin,
                xpAwarded = xpAwarded,
                notes = notes,
                currentTotalXp = currentTotalXp,
                currentCompletedCount = currentCompletedCount
            )
        }
        val path = "users/$userId/sessions"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = title.trim().ifBlank { "Movement Session" }.take(100)
            val safeCat = if (category in listOf("yoga", "fitness", "endurance", "recovery")) category else "yoga"
            val safeDur = durationMin.coerceIn(1, 180)
            val safeXp = xpAwarded.coerceIn(0, 1000)
            val safeNotes = notes.trim().take(300)
            val newTotalXp = (currentTotalXp + safeXp).coerceAtMost(10_000_000)
            val newRank = RankSystem.rankForXp(newTotalXp).name

            val sessionRef = userDoc(userId).collection("sessions").document()
            val progressRef = userDoc(userId).collection("progress").document()
            val batch = firestore.batch()
            batch.set(
                sessionRef,
                mapOf(
                    "title" to safeTitle,
                    "category" to safeCat,
                    "durationMin" to safeDur,
                    "xpAwarded" to safeXp,
                    "notes" to safeNotes,
                    "completedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                progressRef,
                mapOf(
                    "activityType" to "session_complete",
                    "label" to "Completed $safeTitle".take(120),
                    "xpDelta" to safeXp,
                    "rankSnapshot" to newRank,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userDoc(userId),
                mapOf(
                    "totalXp" to newTotalXp,
                    "completedSessionsCount" to (currentCompletedCount + 1).coerceAtMost(100_000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().awaitWriteOfflineSafe()
            unlockEligibleCharacters(userId, newTotalXp)
            Result.success(newTotalXp)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSessionNotes(userId: String, sessionId: String, notes: String): Result<Unit> {
        localStore?.let { return it.updateSessionNotes(sessionId, notes) }
        val path = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            check(uid == userId && sessionId.isNotBlank())
            userDoc(userId).collection("sessions").document(sessionId).update(
                mapOf(
                    "notes" to notes.trim().take(300),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteSession(userId: String, sessionId: String): Result<Unit> {
        localStore?.let { return it.deleteSession(sessionId) }
        val path = "users/$userId/sessions/$sessionId"
        return try {
            val uid = requireUserId()
            check(uid == userId && sessionId.isNotBlank())
            userDoc(userId).collection("sessions").document(sessionId).delete().awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // CUSTOM ROUTINES
    // =========================================================================

    fun observeRoutines(userId: String): Flow<List<CustomRoutine>> {
        localStore?.let { return it.observeRoutines() }
        return flow {
            val path = "users/$userId/routines"
            emitAll(
                userDoc(userId).collection("routines")
                    .orderBy("updatedAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(CustomRoutine::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun saveRoutine(
        userId: String,
        title: String,
        description: String,
        steps: List<RoutineStep>,
        preferredDays: List<String>,
        aiGenerated: Boolean
    ): Result<Unit> {
        localStore?.let { return it.saveRoutine(title, description, steps, preferredDays, aiGenerated) }
        val path = "users/$userId/routines"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeTitle = title.trim().ifBlank { "My Custom Routine" }.take(100)
            val safeDesc = description.trim().take(400)
            val stepMaps = steps.take(20).map { s ->
                mapOf(
                    "title" to s.title.trim().ifBlank { "Step" }.take(100),
                    "category" to s.category,
                    "durationMin" to s.durationMin.coerceIn(0, 180),
                    "restDay" to s.restDay
                )
            }
            val safeDays = preferredDays.take(7)
            val docRef = userDoc(userId).collection("routines").document()
            docRef.set(
                mapOf(
                    "title" to safeTitle,
                    "description" to safeDesc,
                    "sessionItems" to stepMaps,
                    "preferredDays" to safeDays,
                    "aiGenerated" to aiGenerated,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateRoutine(
        userId: String,
        routineId: String,
        title: String,
        description: String,
        steps: List<RoutineStep>,
        preferredDays: List<String>
    ): Result<Unit> {
        localStore?.let { return it.updateRoutine(routineId, title, description, steps, preferredDays) }
        val path = "users/$userId/routines/$routineId"
        return try {
            val uid = requireUserId()
            check(uid == userId && routineId.isNotBlank())
            val stepMaps = steps.take(20).map { s ->
                mapOf(
                    "title" to s.title.trim().ifBlank { "Step" }.take(100),
                    "category" to s.category,
                    "durationMin" to s.durationMin.coerceIn(0, 180),
                    "restDay" to s.restDay
                )
            }
            userDoc(userId).collection("routines").document(routineId).update(
                mapOf(
                    "title" to title.trim().ifBlank { "My Routine" }.take(100),
                    "description" to description.trim().take(400),
                    "sessionItems" to stepMaps,
                    "preferredDays" to preferredDays.take(7),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteRoutine(userId: String, routineId: String): Result<Unit> {
        localStore?.let { return it.deleteRoutine(routineId) }
        val path = "users/$userId/routines/$routineId"
        return try {
            val uid = requireUserId()
            check(uid == userId && routineId.isNotBlank())
            userDoc(userId).collection("routines").document(routineId).delete().awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // WEEKLY PLANNER
    // =========================================================================

    fun observeWeeklyPlan(userId: String): Flow<List<WeeklyPlanItem>> {
        localStore?.let { return it.observeWeeklyPlan() }
        return flow {
            val path = "users/$userId/planner"
            emitAll(
                userDoc(userId).collection("planner")
                    .snapshots()
                    .map { it.toObjects(WeeklyPlanItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun addWeeklyPlanItem(
        userId: String,
        dayOfWeek: String,
        title: String,
        category: String,
        durationMin: Int,
        restDay: Boolean
    ): Result<Unit> {
        localStore?.let { return it.addWeeklyPlanItem(dayOfWeek, title, category, durationMin, restDay) }
        val path = "users/$userId/planner"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeDay = if (dayOfWeek in listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")) dayOfWeek else "MON"
            val safeCat = if (category in listOf("yoga", "fitness", "endurance", "recovery", "rest")) category else "yoga"
            userDoc(userId).collection("planner").document().set(
                mapOf(
                    "dayOfWeek" to safeDay,
                    "title" to title.trim().ifBlank { if (restDay) "Rest & Recharge Day" else "Planned Session" }.take(100),
                    "category" to safeCat,
                    "durationMin" to durationMin.coerceIn(0, 180),
                    "restDay" to restDay,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWeeklyPlanItem(
        userId: String,
        planId: String,
        dayOfWeek: String,
        completed: Boolean
    ): Result<Unit> {
        localStore?.let { return it.updateWeeklyPlanItem(planId, dayOfWeek, completed) }
        val path = "users/$userId/planner/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId && planId.isNotBlank())
            userDoc(userId).collection("planner").document(planId).update(
                mapOf(
                    "dayOfWeek" to dayOfWeek,
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWeeklyPlanItem(userId: String, planId: String): Result<Unit> {
        localStore?.let { return it.deleteWeeklyPlanItem(planId) }
        val path = "users/$userId/planner/$planId"
        return try {
            val uid = requireUserId()
            check(uid == userId && planId.isNotBlank())
            userDoc(userId).collection("planner").document(planId).delete().awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // DAILY TASKS
    // =========================================================================

    fun observeDailyTasks(userId: String): Flow<List<DailyTask>> {
        localStore?.let { return it.observeDailyTasks() }
        return flow {
            val path = "users/$userId/tasks"
            emitAll(
                userDoc(userId).collection("tasks")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(DailyTask::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun addDailyTask(
        userId: String,
        title: String,
        description: String,
        category: String,
        estimatedMin: Int,
        xpReward: Int,
        dateKey: String
    ): Result<Unit> {
        localStore?.let { return it.addDailyTask(title, description, category, estimatedMin, xpReward, dateKey) }
        val path = "users/$userId/tasks"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val safeCat = if (category in listOf("yoga", "fitness", "endurance", "recovery", "wellness")) category else "wellness"
            userDoc(userId).collection("tasks").document().set(
                mapOf(
                    "title" to title.trim().ifBlank { "Gentle Movement Break" }.take(120),
                    "description" to description.trim().take(300),
                    "category" to safeCat,
                    "estimatedMin" to estimatedMin.coerceIn(1, 120),
                    "status" to "pending",
                    "xpReward" to xpReward.coerceIn(0, 500),
                    "dateKey" to dateKey.take(20),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateTaskStatus(
        userId: String,
        task: DailyTask,
        newStatus: String,
        currentTotalXp: Int
    ): Result<Int> {
        localStore?.let { return it.updateTaskStatus(task, newStatus, currentTotalXp) }
        val path = "users/$userId/tasks/${task.id}"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId && task.id.isNotBlank())
            val taskRef = userDoc(userId).collection("tasks").document(task.id)
            if (newStatus == "completed" && task.status != "completed") {
                val newTotalXp = (currentTotalXp + task.xpReward).coerceAtMost(10_000_000)
                val newRank = RankSystem.rankForXp(newTotalXp).name
                val progressRef = userDoc(userId).collection("progress").document()
                val batch = firestore.batch()
                batch.update(
                    taskRef,
                    mapOf("status" to "completed", "updatedAt" to FieldValue.serverTimestamp())
                )
                batch.set(
                    progressRef,
                    mapOf(
                        "activityType" to "task_complete",
                        "label" to "Task: ${task.title}".take(120),
                        "xpDelta" to task.xpReward,
                        "rankSnapshot" to newRank,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    userDoc(userId),
                    mapOf("totalXp" to newTotalXp, "updatedAt" to FieldValue.serverTimestamp())
                )
                batch.commit().awaitWriteOfflineSafe()
                unlockEligibleCharacters(userId, newTotalXp)
                Result.success(newTotalXp)
            } else {
                taskRef.update(
                    mapOf("status" to newStatus, "updatedAt" to FieldValue.serverTimestamp())
                ).awaitWriteOfflineSafe()
                Result.success(currentTotalXp)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteDailyTask(userId: String, taskId: String): Result<Unit> {
        localStore?.let { return it.deleteDailyTask(taskId) }
        val path = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireUserId()
            check(uid == userId && taskId.isNotBlank())
            userDoc(userId).collection("tasks").document(taskId).delete().awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // ANIME RPG CHARACTERS
    // =========================================================================

    fun observeCharacters(userId: String): Flow<List<CharacterProgress>> {
        localStore?.let { return it.observeCharacters() }
        return flow {
            val path = "users/$userId/characters"
            emitAll(
                userDoc(userId).collection("characters")
                    .snapshots()
                    .map { it.toObjects(CharacterProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    private suspend fun ensureStarterCharacters(userId: String) {
        val firestore = db ?: return
        val col = userDoc(userId).collection("characters")
        val snap = if (isOnlineProvider()) {
            withTimeoutOrNull(4_000L) { col.get().await() }
                ?: runCatching { col.get(Source.CACHE).await() }.getOrNull()
        } else {
            runCatching { col.get(Source.CACHE).await() }.getOrNull()
        } ?: return
        val existing = snap.documents.map { it.id }.toSet()
        val batch = firestore.batch()
        var writes = 0
        CharacterCatalog.characters.forEach { spec ->
            if (spec.key !in existing) {
                batch.set(
                    col.document(spec.key),
                    mapOf(
                        "characterKey" to spec.key,
                        "unlocked" to (spec.unlockXp == 0),
                        "evolutionStage" to 1,
                        "selected" to (spec.key == "kuro"),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                writes++
            }
        }
        if (writes > 0) batch.commit().awaitWriteOfflineSafe()
    }

    private suspend fun unlockEligibleCharacters(userId: String, totalXp: Int) {
        val firestore = db ?: return
        val col = userDoc(userId).collection("characters")
        val snap = if (isOnlineProvider()) {
            withTimeoutOrNull(4_000L) { col.get().await() }
                ?: runCatching { col.get(Source.CACHE).await() }.getOrNull()
        } else {
            runCatching { col.get(Source.CACHE).await() }.getOrNull()
        } ?: return
        val snaps = snap.toObjects(CharacterProgress::class.java)
        val batch = firestore.batch()
        var updates = 0
        snaps.forEach { charState ->
            val spec = CharacterCatalog.byKey(charState.characterKey)
            if (!charState.unlocked && totalXp >= spec.unlockXp) {
                batch.update(
                    col.document(charState.characterKey),
                    mapOf("unlocked" to true, "updatedAt" to FieldValue.serverTimestamp())
                )
                updates++
            }
        }
        if (updates > 0) batch.commit().awaitWriteOfflineSafe()
    }

    suspend fun selectCharacter(userId: String, characterKey: String): Result<Unit> {
        localStore?.let { return it.selectCharacter(characterKey) }
        val path = "users/$userId/characters/$characterKey"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId)
            val col = userDoc(userId).collection("characters")
            val docs = (if (isOnlineProvider()) {
                withTimeoutOrNull(4_000L) { col.get().await() }
                    ?: runCatching { col.get(Source.CACHE).await() }.getOrNull()
            } else {
                runCatching { col.get(Source.CACHE).await() }.getOrNull()
            })?.documents.orEmpty()
            val batch = firestore.batch()
            docs.forEach { doc ->
                batch.update(
                    doc.reference,
                    mapOf("selected" to (doc.id == characterKey), "updatedAt" to FieldValue.serverTimestamp())
                )
            }
            batch.update(
                userDoc(userId),
                mapOf(
                    "selectedCharacterId" to characterKey,
                    "avatarKey" to characterKey,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun evolveCharacter(userId: String, characterKey: String, nextStage: Int): Result<Unit> {
        localStore?.let { return it.evolveCharacter(characterKey, nextStage) }
        val path = "users/$userId/characters/$characterKey"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val clamped = nextStage.coerceIn(1, 5)
            userDoc(userId).collection("characters").document(characterKey).update(
                mapOf(
                    "unlocked" to true,
                    "evolutionStage" to clamped,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // PROGRESS LEDGER
    // =========================================================================

    fun observeProgress(userId: String): Flow<List<ProgressRecord>> {
        localStore?.let { return it.observeProgress() }
        return flow {
            val path = "users/$userId/progress"
            emitAll(
                userDoc(userId).collection("progress")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(ProgressRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    // =========================================================================
    // BODY METRICS (WEIGHT & BMI LOGS)
    // =========================================================================

    fun observeBodyMetrics(userId: String): Flow<List<BodyMetricEntry>> {
        localStore?.let { return it.observeBodyMetrics() }
        return flow {
            val path = "users/$userId/body_metrics"
            emitAll(
                userDoc(userId).collection("body_metrics")
                    .orderBy("recordedAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(BodyMetricEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun addBodyMetric(
        userId: String,
        weightKg: Double,
        heightCm: Double,
        dateKey: String,
        note: String
    ): Result<Double> {
        localStore?.let { return it.addBodyMetric(weightKg, heightCm, dateKey, note) }
        val path = "users/$userId/body_metrics"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user body metric write." }
            val safeWeight = (weightKg.coerceIn(25.0, 350.0) * 10.0).roundToInt() / 10.0
            val safeHeight = (heightCm.coerceIn(80.0, 250.0) * 10.0).roundToInt() / 10.0
            val computedBmi = BodyMetricsEngine.computeBmi(safeWeight, safeHeight)
            check(computedBmi in 10.0..80.0) { "Computed BMI out of valid bounds." }
            val safeDate = dateKey.trim().ifBlank { "today" }.take(20)
            val safeNote = note.trim().take(140)

            val entryRef = userDoc(userId).collection("body_metrics").document()
            val batch = firestore.batch()
            batch.set(
                entryRef,
                mapOf(
                    "weightKg" to safeWeight,
                    "heightCm" to safeHeight,
                    "bmi" to computedBmi,
                    "dateKey" to safeDate,
                    "note" to safeNote,
                    "recordedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                userDoc(userId),
                mapOf(
                    "heightCm" to safeHeight,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().awaitWriteOfflineSafe()
            Result.success(computedBmi)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteBodyMetric(userId: String, entryId: String): Result<Unit> {
        localStore?.let { return it.deleteBodyMetric(entryId) }
        val path = "users/$userId/body_metrics/$entryId"
        return try {
            val uid = requireUserId()
            check(uid == userId && entryId.isNotBlank())
            userDoc(userId).collection("body_metrics").document(entryId).delete().awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // SUPPORT REQUESTS & ADMIN RBAC
    // =========================================================================

    suspend fun checkIsAdmin(userId: String): Boolean {
        val firestore = db ?: return false
        val user = auth?.currentUser ?: return false
        if (user.email == "gkyadav0491@gmail.com" && user.isEmailVerified) return true
        if (!isOnlineProvider()) return false
        return try {
            withTimeoutOrNull(3_000L) { firestore.collection("admins").document(userId).get().await() }?.exists() == true
        } catch (_: Exception) {
            false
        }
    }

    fun observeUserSupportRequests(userId: String): Flow<List<SupportRequest>> {
        localStore?.let { return it.observeSupportRequests() }
        return flow {
            val firestore = requireDb()
            val path = "support_requests"
            emitAll(
                firestore.collection("support_requests")
                    .whereEqualTo("userId", userId)
                    .snapshots()
                    .map { it.toObjects(SupportRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    fun observeAllSupportRequests(userId: String): Flow<List<SupportRequest>> {
        localStore?.let { return it.observeSupportRequests() }
        return flow {
            val firestore = requireDb()
            val path = "support_requests"
            emitAll(
                firestore.collection("support_requests")
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .snapshots()
                    .map { it.toObjects(SupportRequest::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE) }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun submitSupportRequest(
        userId: String,
        subject: String,
        message: String,
        category: String
    ): Result<Unit> {
        localStore?.let { return it.submitSupportRequest(userId, subject, message, category) }
        val path = "support_requests"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId)
            val safeCat = if (category in listOf("support", "report", "feedback")) category else "support"
            firestore.collection("support_requests").document().set(
                mapOf(
                    "userId" to userId,
                    "subject" to subject.trim().ifBlank { "App Inquiry" }.take(120),
                    "message" to message.trim().ifBlank { "Support message" }.take(1000),
                    "category" to safeCat,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun resolveSupportRequest(requestId: String): Result<Unit> {
        if (localStore != null) return Result.success(Unit)
        val path = "support_requests/$requestId"
        return try {
            val firestore = requireDb()
            requireUserId()
            firestore.collection("support_requests").document(requestId).update(
                mapOf(
                    "status" to "resolved",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeGlobalConfig(userId: String): Flow<AppConfig> {
        localStore?.let { return it.observeGlobalConfig() }
        return flow {
            val firestore = requireDb()
            val path = "app_config/global"
            emitAll(
                firestore.collection("app_config").document("global")
                    .snapshots()
                    .map { snap ->
                        if (snap.exists()) {
                            snap.toObject(AppConfig::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                                ?: AppConfig()
                        } else AppConfig()
                    }
                    .catch { error -> logFlowError(error, OperationType.GET, path, userId); emit(AppConfig()) }
            )
        }
    }

    suspend fun updateGlobalConfig(
        aiCoachEnabled: Boolean,
        characterViewer3dEnabled: Boolean,
        featuredBannerNote: String
    ): Result<Unit> {
        if (localStore != null) return Result.success(Unit)
        val path = "app_config/global"
        return try {
            val firestore = requireDb()
            requireUserId()
            firestore.collection("app_config").document("global").set(
                mapOf(
                    "aiCoachEnabled" to aiCoachEnabled,
                    "characterViewer3dEnabled" to characterViewer3dEnabled,
                    "featuredBannerNote" to featuredBannerNote.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // GLOBAL LEADERBOARD & LIVE PLAYER COMMUNITY CHAT
    // =========================================================================

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> {
        localStore?.let { return it.observeLeaderboard() }
        return flow {
            val firestore = requireDb()
            val path = "leaderboard"
            emitAll(
                firestore.collection("leaderboard")
                    .whereEqualTo("publicEntry", true)
                    .limit(100)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedWith(
                                compareByDescending<LeaderboardEntry> { it.totalXp }
                                    .thenByDescending { it.completedSessionsCount }
                                    .thenByDescending { it.kudosCount }
                            )
                    }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun syncLeaderboardEntry(
        userId: String,
        displayName: String,
        avatarKey: String,
        totalXp: Int,
        completedSessionsCount: Int
    ): Result<Unit> {
        if (localStore != null) return Result.success(Unit)
        val path = "leaderboard/$userId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user leaderboard sync." }
            val ref = firestore.collection("leaderboard").document(userId)
            val safeName = displayName.trim().ifBlank { "Traveler" }.take(50)
            val safeAvatar = avatarKey.trim().ifBlank { "kuro" }.take(40)
            val safeXp = totalXp.coerceIn(0, 10_000_000)
            val safeSessions = completedSessionsCount.coerceIn(0, 100_000)
            val safeRank = RankSystem.rankForXp(safeXp).name.take(30)

            val existing = if (isOnlineProvider()) {
                withTimeoutOrNull(3_500L) { ref.get().await() }
                    ?: runCatching { ref.get(Source.CACHE).await() }.getOrNull()
            } else {
                runCatching { ref.get(Source.CACHE).await() }.getOrNull()
            }

            if (existing != null && existing.exists()) {
                ref.update(
                    mapOf(
                        "displayName" to safeName,
                        "avatarKey" to safeAvatar,
                        "rankName" to safeRank,
                        "totalXp" to safeXp,
                        "completedSessionsCount" to safeSessions,
                        "publicEntry" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).awaitWriteOfflineSafe()
            } else {
                ref.set(
                    mapOf(
                        "userId" to userId,
                        "displayName" to safeName,
                        "avatarKey" to safeAvatar,
                        "rankName" to safeRank,
                        "totalXp" to safeXp,
                        "completedSessionsCount" to safeSessions,
                        "kudosCount" to 0,
                        "publicEntry" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).awaitWriteOfflineSafe()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun sendLeaderboardKudos(targetUserId: String): Result<Unit> {
        if (localStore != null) {
            return Result.failure(IllegalStateException("Community leaderboard requires cloud sync."))
        }
        val path = "leaderboard/$targetUserId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            if (uid == targetUserId) {
                return Result.failure(IllegalArgumentException("You can send kudos to fellow players."))
            }
            firestore.collection("leaderboard").document(targetUserId).update(
                mapOf(
                    "kudosCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    fun observeCommunityMessages(channel: String, userId: String): Flow<List<CommunityMessage>> {
        val safeChannel = if (channel in listOf("general", "workouts", "habits", "partners")) channel else "general"
        localStore?.let { return it.observeCommunityMessages(safeChannel) }
        return flow {
            val firestore = requireDb()
            val path = "community_messages"
            emitAll(
                firestore.collection("community_messages")
                    .whereEqualTo("channel", safeChannel)
                    .limit(80)
                    .snapshots()
                    .map { snap ->
                        snap.toObjects(CommunityMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            .sortedBy { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
                    }
                    .catch { error -> logFlowError(error, OperationType.LIST, path, userId); throw error }
            )
        }
    }

    suspend fun sendCommunityMessage(
        userId: String,
        displayName: String,
        avatarKey: String,
        rankName: String,
        channel: String,
        text: String
    ): Result<Unit> {
        if (localStore != null) {
            return Result.failure(IllegalStateException("Community chat requires cloud sync."))
        }
        val path = "community_messages"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user community post." }
            val safeChannel = if (channel in listOf("general", "workouts", "habits", "partners")) channel else "general"
            val cleanText = text.trim().take(500)
            if (cleanText.isBlank()) {
                return Result.failure(IllegalArgumentException("Message cannot be empty."))
            }
            firestore.collection("community_messages").document().set(
                mapOf(
                    "userId" to userId,
                    "displayName" to displayName.trim().ifBlank { "Traveler" }.take(50),
                    "avatarKey" to avatarKey.trim().ifBlank { "kuro" }.take(40),
                    "rankName" to rankName.trim().ifBlank { "Seed" }.take(30),
                    "channel" to safeChannel,
                    "text" to cleanText,
                    "cheersCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun cheerCommunityMessage(messageId: String): Result<Unit> {
        if (localStore != null) {
            return Result.failure(IllegalStateException("Community chat requires cloud sync."))
        }
        val path = "community_messages/$messageId"
        return try {
            val firestore = requireDb()
            requireUserId()
            firestore.collection("community_messages").document(messageId).update(
                mapOf(
                    "cheersCount" to FieldValue.increment(1L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCommunityMessage(messageId: String): Result<Unit> {
        if (localStore != null) return Result.success(Unit)
        val path = "community_messages/$messageId"
        return try {
            val firestore = requireDb()
            requireUserId()
            firestore.collection("community_messages").document(messageId).delete().awaitWriteOfflineSafe()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // =========================================================================
    // DATA EXPORT & ACCOUNT DATA DELETION
    // =========================================================================

    fun buildExportJson(
        profile: UserProfile,
        sessions: List<CompletedSession>,
        routines: List<CustomRoutine>,
        tasks: List<DailyTask>
    ): String {
        val root = JSONObject().apply {
            put("app", "Fit Ness")
            put("displayName", profile.displayName)
            put("language", profile.language)
            put("totalXp", profile.totalXp)
            put("rank", RankSystem.rankForXp(profile.totalXp).name)
            put("completedSessions", JSONArray(sessions.map {
                JSONObject().apply {
                    put("title", it.title)
                    put("category", it.category)
                    put("durationMin", it.durationMin)
                    put("xpAwarded", it.xpAwarded)
                }
            }))
            put("routinesCount", routines.size)
            put("tasksCount", tasks.size)
        }
        return root.toString(2)
    }

    suspend fun deleteUserAccountData(userId: String): Result<Unit> {
        localStore?.let { return it.resetLocalData(userId) }
        val path = "users/$userId"
        return try {
            val firestore = requireDb()
            val uid = requireUserId()
            check(uid == userId)
            val subCollections = listOf("sessions", "routines", "planner", "tasks", "characters", "progress", "body_metrics")
            for (sub in subCollections) {
                val docs = userDoc(userId).collection(sub).get().await().documents
                docs.forEach { it.reference.delete().await() }
            }
            runCatching { firestore.collection("leaderboard").document(userId).delete().await() }
            userDoc(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth?.currentUser?.uid == uid) {
            handleFirestoreError(ex, op, path)
        }
    }
}
