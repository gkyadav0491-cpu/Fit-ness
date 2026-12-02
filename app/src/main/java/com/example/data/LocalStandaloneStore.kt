package com.example.data

import android.content.Context
import com.google.firebase.Timestamp
import java.util.UUID
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * Local in-memory + lightweight SharedPreferences fallback store used ONLY when the APK
 * is built without Firebase configuration (e.g., standalone GitHub Actions debug builds
 * lacking google-services.json). When Firebase is configured, [NexusRepository] uses
 * Cloud Firestore directly and never touches this store.
 */
internal class LocalStandaloneStore(
    appContext: Context? = null
) {
    private val prefs = appContext?.applicationContext?.getSharedPreferences(
        "nexus_standalone_local_store",
        Context.MODE_PRIVATE
    )

    private val profileFlow = MutableStateFlow<UserProfile?>(null)
    private val sessionsFlow = MutableStateFlow<List<CompletedSession>>(emptyList())
    private val routinesFlow = MutableStateFlow<List<CustomRoutine>>(emptyList())
    private val weeklyPlanFlow = MutableStateFlow<List<WeeklyPlanItem>>(emptyList())
    private val dailyTasksFlow = MutableStateFlow<List<DailyTask>>(emptyList())
    private val charactersFlow = MutableStateFlow(buildStarterCharacters())
    private val progressFlow = MutableStateFlow<List<ProgressRecord>>(emptyList())
    private val bodyMetricsFlow = MutableStateFlow<List<BodyMetricEntry>>(emptyList())
    private val supportRequestsFlow = MutableStateFlow<List<SupportRequest>>(emptyList())
    private val globalConfigFlow = MutableStateFlow(AppConfig())
    private val leaderboardFlow = MutableStateFlow<List<LeaderboardEntry>>(emptyList())
    private val communityMessagesFlow = MutableStateFlow<List<CommunityMessage>>(emptyList())

    private fun buildStarterCharacters(): List<CharacterProgress> {
        val now = Timestamp.now()
        return CharacterCatalog.characters.map { spec ->
            CharacterProgress(
                id = spec.key,
                characterKey = spec.key,
                unlocked = spec.unlockXp == 0,
                evolutionStage = 1,
                selected = spec.key == "kuro",
                createdAt = now,
                updatedAt = now
            )
        }
    }

    private fun nextId(): String = UUID.randomUUID().toString()

    private fun saveBasicProfile(profile: UserProfile) {
        prefs?.edit()
            ?.putString("displayName", profile.displayName)
            ?.putString("avatarKey", profile.avatarKey)
            ?.putString("language", profile.language)
            ?.putString("experienceLevel", profile.experienceLevel)
            ?.putInt("preferredDurationMin", profile.preferredDurationMin)
            ?.putString("selectedCharacterId", profile.selectedCharacterId)
            ?.putInt("totalXp", profile.totalXp)
            ?.putInt("completedSessionsCount", profile.completedSessionsCount)
            ?.putBoolean("onboardingDone", profile.onboardingDone)
            ?.putString("dailyCheckIn", profile.dailyCheckIn)
            ?.putString("lastCheckInDateKey", profile.lastCheckInDateKey)
            ?.putString("checkInDates", profile.checkInDates.joinToString(","))
            ?.putBoolean("darkMode", profile.darkMode)
            ?.putBoolean("reducedMotion", profile.reducedMotion)
            ?.putBoolean("remindersEnabled", profile.remindersEnabled)
            ?.putString("avoidMovements", profile.avoidMovements)
            ?.putFloat("heightCm", profile.heightCm.toFloat())
            ?.putFloat("targetWeightKg", profile.targetWeightKg.toFloat())
            ?.putString("fitnessGoal", profile.fitnessGoal)
            ?.putString("goalSummary", profile.goalSummary)
            ?.putInt("weeklySessionsGoal", profile.weeklySessionsGoal)
            ?.putString("trainingEnvironment", profile.trainingEnvironment)
            ?.putString("activeTemplateId", profile.activeTemplateId)
            ?.putString("preferredWorkoutDays", profile.preferredWorkoutDays.joinToString(","))
            ?.putInt("defaultRestSeconds", profile.defaultRestSeconds)
            ?.commit()
    }

    fun observeProfile(): Flow<UserProfile?> = profileFlow
    fun observeSessions(): Flow<List<CompletedSession>> = sessionsFlow
    fun observeRoutines(): Flow<List<CustomRoutine>> = routinesFlow
    fun observeWeeklyPlan(): Flow<List<WeeklyPlanItem>> = weeklyPlanFlow
    fun observeDailyTasks(): Flow<List<DailyTask>> = dailyTasksFlow
    fun observeCharacters(): Flow<List<CharacterProgress>> = charactersFlow
    fun observeProgress(): Flow<List<ProgressRecord>> = progressFlow
    fun observeBodyMetrics(): Flow<List<BodyMetricEntry>> = bodyMetricsFlow
    fun observeSupportRequests(): Flow<List<SupportRequest>> = supportRequestsFlow
    fun observeGlobalConfig(): Flow<AppConfig> = globalConfigFlow
    fun observeLeaderboard(): Flow<List<LeaderboardEntry>> = leaderboardFlow
    fun observeCommunityMessages(channel: String): Flow<List<CommunityMessage>> =
        communityMessagesFlow.map { list -> list.filter { it.channel == channel } }

    fun ensureProfileInitialized(userId: String, defaultName: String): Result<Unit> {
        if (profileFlow.value == null) {
            val now = Timestamp.now()
            val savedName = prefs?.getString("displayName", null)
                ?.takeIf { it.isNotBlank() }
                ?: defaultName.trim().ifBlank { "Athlete" }.take(50)
            val savedXp = prefs?.getInt("totalXp", 0) ?: 0
            val savedChar = prefs?.getString("selectedCharacterId", "kuro") ?: "kuro"
            val savedCheckInDates = prefs?.getString("checkInDates", "")
                ?.split(",")
                ?.map { it.trim() }
                ?.filter { it.isNotBlank() }
                ?: emptyList()
            val initial = UserProfile(
                id = userId,
                userId = userId,
                displayName = savedName,
                avatarKey = prefs?.getString("avatarKey", savedChar) ?: savedChar,
                language = prefs?.getString("language", "en") ?: "en",
                experienceLevel = prefs?.getString("experienceLevel", "beginner") ?: "beginner",
                preferredModes = listOf("yoga", "fitness"),
                preferredDurationMin = prefs?.getInt("preferredDurationMin", 15) ?: 15,
                selectedCharacterId = savedChar,
                totalXp = savedXp,
                completedSessionsCount = prefs?.getInt("completedSessionsCount", 0) ?: 0,
                dailyCheckIn = prefs?.getString("dailyCheckIn", "") ?: "",
                lastCheckInDateKey = prefs?.getString("lastCheckInDateKey", "") ?: "",
                checkInDates = savedCheckInDates,
                onboardingDone = prefs?.getBoolean("onboardingDone", false) ?: true,
                darkMode = prefs?.getBoolean("darkMode", false) ?: false,
                reducedMotion = prefs?.getBoolean("reducedMotion", false) ?: false,
                remindersEnabled = prefs?.getBoolean("remindersEnabled", false) ?: false,
                avoidMovements = prefs?.getString("avoidMovements", "") ?: "",
                heightCm = (prefs?.getFloat("heightCm", 0f) ?: 0f).toDouble(),
                targetWeightKg = (prefs?.getFloat("targetWeightKg", 0f) ?: 0f).toDouble(),
                fitnessGoal = prefs?.getString("fitnessGoal", "") ?: "",
                goalSummary = prefs?.getString("goalSummary", "") ?: "",
                weeklySessionsGoal = prefs?.getInt("weeklySessionsGoal", 3) ?: 3,
                trainingEnvironment = prefs?.getString("trainingEnvironment", "home") ?: "home",
                activeTemplateId = prefs?.getString("activeTemplateId", "jinwoo_protocol") ?: "jinwoo_protocol",
                preferredWorkoutDays = prefs?.getString("preferredWorkoutDays", "MON,TUE,WED,FRI,SAT")
                    ?.split(",")?.filter { it.isNotBlank() }?.ifEmpty { listOf("MON", "TUE", "WED", "FRI", "SAT") }
                    ?: listOf("MON", "TUE", "WED", "FRI", "SAT"),
                defaultRestSeconds = prefs?.getInt("defaultRestSeconds", 45) ?: 45,
                createdAt = now,
                updatedAt = now
            )
            profileFlow.value = initial
            unlockEligibleCharacters(savedXp)
        }
        return Result.success(Unit)
    }

    @Suppress("UNCHECKED_CAST")
    fun updateProfileFields(userId: String, updates: Map<String, Any?>): Result<Unit> {
        val current = profileFlow.value ?: UserProfile(id = userId, userId = userId, onboardingDone = true)
        var updated = current.copy(updatedAt = Timestamp.now())
        updates.forEach { (key, value) ->
            when (key) {
                "displayName" -> (value as? String)?.let { updated = updated.copy(displayName = it) }
                "avatarKey" -> (value as? String)?.let { updated = updated.copy(avatarKey = it) }
                "language" -> (value as? String)?.let { updated = updated.copy(language = it) }
                "experienceLevel" -> (value as? String)?.let { updated = updated.copy(experienceLevel = it) }
                "preferredModes" -> (value as? List<*>)?.filterIsInstance<String>()?.let {
                    updated = updated.copy(preferredModes = it)
                }
                "preferredDurationMin" -> (value as? Number)?.let {
                    updated = updated.copy(preferredDurationMin = it.toInt())
                }
                "selectedCharacterId" -> (value as? String)?.let {
                    updated = updated.copy(selectedCharacterId = it)
                }
                "dailyCheckIn" -> (value as? String)?.let { updated = updated.copy(dailyCheckIn = it) }
                "lastCheckInDateKey" -> (value as? String)?.let {
                    updated = updated.copy(lastCheckInDateKey = it)
                }
                "checkInDates" -> (value as? List<*>)?.filterIsInstance<String>()?.let {
                    updated = updated.copy(checkInDates = it)
                }
                "onboardingDone" -> (value as? Boolean)?.let { updated = updated.copy(onboardingDone = it) }
                "darkMode" -> (value as? Boolean)?.let { updated = updated.copy(darkMode = it) }
                "reducedMotion" -> (value as? Boolean)?.let { updated = updated.copy(reducedMotion = it) }
                "remindersEnabled" -> (value as? Boolean)?.let { updated = updated.copy(remindersEnabled = it) }
                "avoidMovements" -> (value as? String)?.let { updated = updated.copy(avoidMovements = it) }
                "heightCm" -> (value as? Number)?.let { updated = updated.copy(heightCm = it.toDouble()) }
                "targetWeightKg" -> (value as? Number)?.let {
                    updated = updated.copy(targetWeightKg = it.toDouble())
                }
                "fitnessGoal" -> (value as? String)?.let { updated = updated.copy(fitnessGoal = it) }
                "goalSummary" -> (value as? String)?.let { updated = updated.copy(goalSummary = it) }
                "weeklySessionsGoal" -> (value as? Number)?.let {
                    updated = updated.copy(weeklySessionsGoal = it.toInt())
                }
                "trainingEnvironment" -> (value as? String)?.let {
                    if (it in listOf("home", "gym")) updated = updated.copy(trainingEnvironment = it)
                }
                "activeTemplateId" -> (value as? String)?.let {
                    updated = updated.copy(activeTemplateId = it.take(64))
                }
                "preferredWorkoutDays" -> (value as? List<*>)?.filterIsInstance<String>()?.let {
                    updated = updated.copy(preferredWorkoutDays = it.take(7))
                }
                "defaultRestSeconds" -> (value as? Number)?.let {
                    updated = updated.copy(defaultRestSeconds = it.toInt().coerceIn(15, 180))
                }
            }
        }
        profileFlow.value = updated
        saveBasicProfile(updated)
        return Result.success(Unit)
    }

    fun logCompletedSession(
        title: String,
        category: String,
        durationMin: Int,
        xpAwarded: Int,
        notes: String,
        currentTotalXp: Int,
        currentCompletedCount: Int
    ): Result<Int> {
        val now = Timestamp.now()
        val safeTitle = title.trim().ifBlank { "Movement Session" }.take(100)
        val safeCat = if (category in listOf("yoga", "fitness", "endurance", "recovery")) category else "yoga"
        val safeDur = durationMin.coerceIn(1, 180)
        val safeXp = xpAwarded.coerceIn(0, 1000)
        val safeNotes = notes.trim().take(300)
        val newTotalXp = (currentTotalXp + safeXp).coerceAtMost(10_000_000)
        val newRank = RankSystem.rankForXp(newTotalXp).name

        val session = CompletedSession(
            id = nextId(),
            title = safeTitle,
            category = safeCat,
            durationMin = safeDur,
            xpAwarded = safeXp,
            notes = safeNotes,
            completedAt = now,
            updatedAt = now
        )
        sessionsFlow.value = listOf(session) + sessionsFlow.value
        progressFlow.value = listOf(
            ProgressRecord(
                id = nextId(),
                activityType = "session_complete",
                label = "Completed $safeTitle".take(120),
                xpDelta = safeXp,
                rankSnapshot = newRank,
                createdAt = now
            )
        ) + progressFlow.value
        profileFlow.value?.let { current ->
            val updated = current.copy(
                totalXp = newTotalXp,
                completedSessionsCount = (currentCompletedCount + 1).coerceAtMost(100_000),
                updatedAt = now
            )
            profileFlow.value = updated
            saveBasicProfile(updated)
        }
        unlockEligibleCharacters(newTotalXp)
        return Result.success(newTotalXp)
    }

    fun updateSessionNotes(sessionId: String, notes: String): Result<Unit> {
        val clean = notes.trim().take(300)
        sessionsFlow.value = sessionsFlow.value.map {
            if (it.id == sessionId) it.copy(notes = clean, updatedAt = Timestamp.now()) else it
        }
        return Result.success(Unit)
    }

    fun deleteSession(sessionId: String): Result<Unit> {
        sessionsFlow.value = sessionsFlow.value.filterNot { it.id == sessionId }
        return Result.success(Unit)
    }

    fun saveRoutine(
        title: String,
        description: String,
        steps: List<RoutineStep>,
        preferredDays: List<String>,
        aiGenerated: Boolean
    ): Result<Unit> {
        val now = Timestamp.now()
        val item = CustomRoutine(
            id = nextId(),
            title = title.trim().ifBlank { "My Custom Routine" }.take(100),
            description = description.trim().take(400),
            sessionItems = steps.take(20),
            preferredDays = preferredDays.take(7),
            aiGenerated = aiGenerated,
            createdAt = now,
            updatedAt = now
        )
        routinesFlow.value = listOf(item) + routinesFlow.value
        return Result.success(Unit)
    }

    fun updateRoutine(
        routineId: String,
        title: String,
        description: String,
        steps: List<RoutineStep>,
        preferredDays: List<String>
    ): Result<Unit> {
        routinesFlow.value = routinesFlow.value.map {
            if (it.id == routineId) {
                it.copy(
                    title = title.trim().ifBlank { "My Routine" }.take(100),
                    description = description.trim().take(400),
                    sessionItems = steps.take(20),
                    preferredDays = preferredDays.take(7),
                    updatedAt = Timestamp.now()
                )
            } else it
        }
        return Result.success(Unit)
    }

    fun deleteRoutine(routineId: String): Result<Unit> {
        routinesFlow.value = routinesFlow.value.filterNot { it.id == routineId }
        return Result.success(Unit)
    }

    fun addWeeklyPlanItem(
        dayOfWeek: String,
        title: String,
        category: String,
        durationMin: Int,
        restDay: Boolean
    ): Result<Unit> {
        val now = Timestamp.now()
        val safeDay = if (dayOfWeek in listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")) dayOfWeek else "MON"
        val safeCat = if (category in listOf("yoga", "fitness", "endurance", "recovery", "rest")) category else "yoga"
        val item = WeeklyPlanItem(
            id = nextId(),
            dayOfWeek = safeDay,
            title = title.trim().ifBlank { if (restDay) "Rest & Recharge Day" else "Planned Session" }.take(100),
            category = safeCat,
            durationMin = durationMin.coerceIn(0, 180),
            restDay = restDay,
            completed = false,
            createdAt = now,
            updatedAt = now
        )
        weeklyPlanFlow.value = weeklyPlanFlow.value + item
        return Result.success(Unit)
    }

    fun updateWeeklyPlanItem(planId: String, dayOfWeek: String, completed: Boolean): Result<Unit> {
        weeklyPlanFlow.value = weeklyPlanFlow.value.map {
            if (it.id == planId) it.copy(dayOfWeek = dayOfWeek, completed = completed, updatedAt = Timestamp.now()) else it
        }
        return Result.success(Unit)
    }

    fun deleteWeeklyPlanItem(planId: String): Result<Unit> {
        weeklyPlanFlow.value = weeklyPlanFlow.value.filterNot { it.id == planId }
        return Result.success(Unit)
    }

    fun addDailyTask(
        title: String,
        description: String,
        category: String,
        estimatedMin: Int,
        xpReward: Int,
        dateKey: String
    ): Result<Unit> {
        val now = Timestamp.now()
        val safeCat = if (category in listOf("yoga", "fitness", "endurance", "recovery", "wellness")) category else "wellness"
        val item = DailyTask(
            id = nextId(),
            title = title.trim().ifBlank { "Gentle Movement Break" }.take(120),
            description = description.trim().take(300),
            category = safeCat,
            estimatedMin = estimatedMin.coerceIn(1, 120),
            status = "pending",
            xpReward = xpReward.coerceIn(0, 500),
            dateKey = dateKey.take(20),
            createdAt = now,
            updatedAt = now
        )
        dailyTasksFlow.value = listOf(item) + dailyTasksFlow.value
        return Result.success(Unit)
    }

    fun updateTaskStatus(task: DailyTask, newStatus: String, currentTotalXp: Int): Result<Int> {
        val now = Timestamp.now()
        dailyTasksFlow.value = dailyTasksFlow.value.map {
            if (it.id == task.id) it.copy(status = newStatus, updatedAt = now) else it
        }
        if (newStatus == "completed" && task.status != "completed") {
            val newTotalXp = (currentTotalXp + task.xpReward).coerceAtMost(10_000_000)
            val newRank = RankSystem.rankForXp(newTotalXp).name
            progressFlow.value = listOf(
                ProgressRecord(
                    id = nextId(),
                    activityType = "task_complete",
                    label = "Task: ${task.title}".take(120),
                    xpDelta = task.xpReward,
                    rankSnapshot = newRank,
                    createdAt = now
                )
            ) + progressFlow.value
            profileFlow.value?.let { current ->
                val updated = current.copy(totalXp = newTotalXp, updatedAt = now)
                profileFlow.value = updated
                saveBasicProfile(updated)
            }
            unlockEligibleCharacters(newTotalXp)
            return Result.success(newTotalXp)
        }
        return Result.success(currentTotalXp)
    }

    fun deleteDailyTask(taskId: String): Result<Unit> {
        dailyTasksFlow.value = dailyTasksFlow.value.filterNot { it.id == taskId }
        return Result.success(Unit)
    }

    private fun unlockEligibleCharacters(totalXp: Int) {
        val now = Timestamp.now()
        charactersFlow.value = charactersFlow.value.map { state ->
            val spec = CharacterCatalog.byKey(state.characterKey)
            if (!state.unlocked && totalXp >= spec.unlockXp) {
                state.copy(unlocked = true, updatedAt = now)
            } else state
        }
    }

    fun selectCharacter(characterKey: String): Result<Unit> {
        val now = Timestamp.now()
        charactersFlow.value = charactersFlow.value.map {
            it.copy(selected = it.characterKey == characterKey, updatedAt = now)
        }
        profileFlow.value?.let { current ->
            val updated = current.copy(
                selectedCharacterId = characterKey,
                avatarKey = characterKey,
                updatedAt = now
            )
            profileFlow.value = updated
            saveBasicProfile(updated)
        }
        return Result.success(Unit)
    }

    fun evolveCharacter(characterKey: String, nextStage: Int): Result<Unit> {
        val clamped = nextStage.coerceIn(1, 5)
        charactersFlow.value = charactersFlow.value.map {
            if (it.characterKey == characterKey) {
                it.copy(unlocked = true, evolutionStage = clamped, updatedAt = Timestamp.now())
            } else it
        }
        return Result.success(Unit)
    }

    fun addBodyMetric(
        weightKg: Double,
        heightCm: Double,
        dateKey: String,
        note: String
    ): Result<Double> {
        val now = Timestamp.now()
        val safeWeight = (weightKg.coerceIn(25.0, 350.0) * 10.0).roundToInt() / 10.0
        val safeHeight = (heightCm.coerceIn(80.0, 250.0) * 10.0).roundToInt() / 10.0
        val computedBmi = BodyMetricsEngine.computeBmi(safeWeight, safeHeight)
        val entry = BodyMetricEntry(
            id = nextId(),
            weightKg = safeWeight,
            heightCm = safeHeight,
            bmi = computedBmi,
            dateKey = dateKey.trim().ifBlank { "today" }.take(20),
            note = note.trim().take(140),
            recordedAt = now,
            updatedAt = now
        )
        bodyMetricsFlow.value = listOf(entry) + bodyMetricsFlow.value
        profileFlow.value?.let { current ->
            val updated = current.copy(heightCm = safeHeight, updatedAt = now)
            profileFlow.value = updated
            saveBasicProfile(updated)
        }
        return Result.success(computedBmi)
    }

    fun deleteBodyMetric(entryId: String): Result<Unit> {
        bodyMetricsFlow.value = bodyMetricsFlow.value.filterNot { it.id == entryId }
        return Result.success(Unit)
    }

    fun submitSupportRequest(userId: String, subject: String, message: String, category: String): Result<Unit> {
        val now = Timestamp.now()
        val req = SupportRequest(
            id = nextId(),
            userId = userId,
            subject = subject.trim().ifBlank { "App Inquiry" }.take(120),
            message = message.trim().ifBlank { "Support message" }.take(1000),
            category = if (category in listOf("support", "report", "feedback")) category else "support",
            status = "open",
            createdAt = now,
            updatedAt = now
        )
        supportRequestsFlow.value = listOf(req) + supportRequestsFlow.value
        return Result.success(Unit)
    }

    fun resetLocalData(userId: String): Result<Unit> {
        prefs?.edit()?.clear()?.commit()
        sessionsFlow.value = emptyList()
        routinesFlow.value = emptyList()
        weeklyPlanFlow.value = emptyList()
        dailyTasksFlow.value = emptyList()
        charactersFlow.value = buildStarterCharacters()
        progressFlow.value = emptyList()
        bodyMetricsFlow.value = emptyList()
        supportRequestsFlow.value = emptyList()
        profileFlow.value = UserProfile(id = userId, userId = userId, displayName = "Athlete", onboardingDone = true)
        return Result.success(Unit)
    }
}
