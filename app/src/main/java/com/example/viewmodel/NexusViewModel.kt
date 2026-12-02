package com.example.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiCommandPlan
import com.example.data.AiLifeUpgradePlan
import com.example.data.AiRoutineDraft
import com.example.data.AiWorkoutRecommendation
import com.example.data.AnimeWorkoutTemplate
import com.example.data.AppConfig
import com.example.data.AuthSessionStore
import com.example.data.BodyMetricEntry
import com.example.data.BodyMetricsEngine
import com.example.data.OfflineLifePlanCache
import com.example.data.PendingSignUpDraft
import com.example.data.CharacterCatalog
import com.example.data.CharacterProgress
import com.example.data.ChatTurn
import com.example.data.CommunityMessage
import com.example.data.CompletedSession
import com.example.data.CustomRoutine
import com.example.data.DailyQuestParser
import com.example.data.DailyTask
import com.example.data.LeaderboardEntry
import com.example.data.NexusAiService
import com.example.data.NexusRepository
import com.example.data.ProgressRecord
import com.example.data.ProtocolExerciseItem
import com.example.data.RankSystem
import com.example.data.RoutineStep
import com.example.data.SupportRequest
import com.example.data.TrainingCatalog
import com.example.data.TrainingSessionTemplate
import com.example.data.UserProfile
import com.example.data.UserStats
import com.example.data.UserStatsEngine
import com.example.data.WeeklyPlanItem
import com.example.data.WorkoutAnalyticsEngine
import com.example.data.WorkoutIntensity
import com.example.ui.components.WorkoutCelebrationEvent
import com.example.ui.theme.templateVisualThemeFor
import com.google.firebase.firestore.FirebaseFirestoreException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val VM_TAG = "NexusViewModel"

sealed interface AiUiState<out T> {
    data object Idle : AiUiState<Nothing>
    data object Loading : AiUiState<Nothing>
    data class Success<T>(val data: T) : AiUiState<T>
    data class Error(val message: String) : AiUiState<Nothing>
}

data class LevelUpEvent(
    val previousLevel: Int,
    val newLevel: Int,
    val xpEarned: Int,
    val totalXp: Int,
    val newRankName: String? = null,
    val achievementTitle: String = ""
)

class NexusViewModel(
    private val repository: NexusRepository,
    private val aiService: NexusAiService,
    val currentUserId: String,
    defaultDisplayName: String,
    private val appContext: Context? = null
) : ViewModel() {

    private fun syncNote(): String =
        if (!repository.isCurrentlyOnline) " (saved offline — will auto-sync)" else ""

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _levelUpRank = MutableStateFlow<String?>(null)
    val levelUpRank: StateFlow<String?> = _levelUpRank.asStateFlow()

    private val _levelUpEvent = MutableStateFlow<LevelUpEvent?>(null)
    val levelUpEvent: StateFlow<LevelUpEvent?> = _levelUpEvent.asStateFlow()

    private val _workoutCelebration = MutableStateFlow<WorkoutCelebrationEvent?>(null)
    val workoutCelebration: StateFlow<WorkoutCelebrationEvent?> = _workoutCelebration.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _showLaunchQuestionnaire = MutableStateFlow(false)
    val showLaunchQuestionnaire: StateFlow<Boolean> = _showLaunchQuestionnaire.asStateFlow()

    fun openLaunchQuestionnaire() {
        _showLaunchQuestionnaire.value = true
    }

    fun dismissLaunchQuestionnaire() {
        _showLaunchQuestionnaire.value = false
    }

    /**
     * Converts any internal exception into a clean, human-readable message without exposing
     * internal error codes, SDK names, or raw stack/exception text to the UI.
     */
    private fun safeUserError(fallback: String, error: Throwable?): String {
        if (error != null) {
            Log.w(VM_TAG, "$fallback (internal: ${error.javaClass.simpleName}: ${error.message})", error)
        }
        val raw = error?.message?.trim().orEmpty()
        val looksInternal = raw.isBlank() ||
            raw.contains("Exception", ignoreCase = true) ||
            raw.contains("PERMISSION_DENIED", ignoreCase = true) ||
            raw.contains("UNAVAILABLE", ignoreCase = true) ||
            raw.contains("INVALID_ARGUMENT", ignoreCase = true) ||
            raw.contains("FAILED_PRECONDITION", ignoreCase = true) ||
            raw.contains("Firestore", ignoreCase = true) ||
            raw.contains("Firebase", ignoreCase = true) ||
            raw.contains("App Check", ignoreCase = true) ||
            raw.contains("http", ignoreCase = true) ||
            raw.contains("403") ||
            raw.contains("404") ||
            raw.contains("500") ||
            raw.contains("com.google", ignoreCase = true) ||
            raw.contains("org.json", ignoreCase = true) ||
            raw.contains("java.", ignoreCase = true)
        return if (looksInternal) fallback else raw
    }

    // Safe two-tier Flow wrapper preventing fatal CancellationException or Firestore errors in Compose
    private fun <T> Flow<T>.safeStateIn(initialValue: T, label: String): StateFlow<T> =
        this.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(VM_TAG, "Stream error ($label): ${root.message}", root)
            _statusBanner.value = "Unable to refresh your data right now. Saved offline data remains available."
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = initialValue
        )

    private val hydratedInitialProfile: UserProfile = run {
        val saved = appContext?.let { AuthSessionStore.loadSession(it) }
            ?.takeIf { it.uid == currentUserId }
        UserProfile(
            userId = currentUserId,
            displayName = saved?.displayName?.takeIf { it.isNotBlank() }
                ?: defaultDisplayName.ifBlank { "Traveler" },
            avatarKey = saved?.avatarKey?.ifBlank { "kuro" } ?: "kuro",
            activeTemplateId = saved?.activeTemplateId?.ifBlank { "jinwoo_protocol" } ?: "jinwoo_protocol",
            totalXp = saved?.totalXp ?: 0,
            onboardingDone = saved?.onboardingCompleted ?: false
        )
    }

    val profile: StateFlow<UserProfile> = repository.observeProfile(currentUserId)
        .map { it ?: hydratedInitialProfile }
        .safeStateIn(
            hydratedInitialProfile,
            "profile"
        )

    private val _profileLoaded = MutableStateFlow(false)
    val profileLoaded: StateFlow<Boolean> = _profileLoaded.asStateFlow()

    val sessions: StateFlow<List<CompletedSession>> =
        repository.observeSessions(currentUserId).safeStateIn(emptyList(), "sessions")

    val userStats: StateFlow<UserStats> = combine(profile, sessions) { currentProfile, sessionList ->
        UserStatsEngine.fromProfileAndSessions(currentProfile, sessionList)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = UserStats()
    )

    val routines: StateFlow<List<CustomRoutine>> =
        repository.observeRoutines(currentUserId).safeStateIn(emptyList(), "routines")

    val weeklyPlan: StateFlow<List<WeeklyPlanItem>> =
        repository.observeWeeklyPlan(currentUserId).safeStateIn(emptyList(), "weeklyPlan")

    val dailyTasks: StateFlow<List<DailyTask>> =
        repository.observeDailyTasks(currentUserId).safeStateIn(emptyList(), "dailyTasks")

    val characters: StateFlow<List<CharacterProgress>> =
        repository.observeCharacters(currentUserId).safeStateIn(emptyList(), "characters")

    val progressRecords: StateFlow<List<ProgressRecord>> =
        repository.observeProgress(currentUserId).safeStateIn(emptyList(), "progress")

    val bodyMetrics: StateFlow<List<BodyMetricEntry>> =
        repository.observeBodyMetrics(currentUserId).safeStateIn(emptyList(), "bodyMetrics")

    val userSupportRequests: StateFlow<List<SupportRequest>> =
        repository.observeUserSupportRequests(currentUserId).safeStateIn(emptyList(), "supportRequests")

    val globalConfig: StateFlow<AppConfig> =
        repository.observeGlobalConfig(currentUserId).safeStateIn(AppConfig(), "globalConfig")

    val leaderboard: StateFlow<List<LeaderboardEntry>> =
        repository.observeLeaderboard(currentUserId).safeStateIn(emptyList(), "leaderboard")

    private val _communityChannel = MutableStateFlow("general")
    val communityChannel: StateFlow<String> = _communityChannel.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val communityMessages: StateFlow<List<CommunityMessage>> = _communityChannel
        .flatMapLatest { channel -> repository.observeCommunityMessages(channel, currentUserId) }
        .safeStateIn(emptyList(), "communityMessages")

    private val _adminSupportRequests = MutableStateFlow<List<SupportRequest>>(emptyList())
    val adminSupportRequests: StateFlow<List<SupportRequest>> = _adminSupportRequests.asStateFlow()

    // AI MODULE STATES
    private val _chatHistory = MutableStateFlow<List<ChatTurn>>(emptyList())
    val chatHistory: StateFlow<List<ChatTurn>> = _chatHistory.asStateFlow()

    private val _chatStreamingText = MutableStateFlow<String?>(null)
    val chatStreamingText: StateFlow<String?> = _chatStreamingText.asStateFlow()

    private val _chatLoading = MutableStateFlow(false)
    val chatLoading: StateFlow<Boolean> = _chatLoading.asStateFlow()

    private val _chatError = MutableStateFlow<String?>(null)
    val chatError: StateFlow<String?> = _chatError.asStateFlow()

    private val _lastFailedPrompt = MutableStateFlow<String?>(null)
    val lastFailedPrompt: StateFlow<String?> = _lastFailedPrompt.asStateFlow()

    private val _smartRecState = MutableStateFlow<AiUiState<AiWorkoutRecommendation>>(AiUiState.Idle)
    val smartRecState: StateFlow<AiUiState<AiWorkoutRecommendation>> = _smartRecState.asStateFlow()

    private val _routineDraftState = MutableStateFlow<AiUiState<AiRoutineDraft>>(AiUiState.Idle)
    val routineDraftState: StateFlow<AiUiState<AiRoutineDraft>> = _routineDraftState.asStateFlow()

    private val _aiTasksLoading = MutableStateFlow(false)
    val aiTasksLoading: StateFlow<Boolean> = _aiTasksLoading.asStateFlow()

    private val _aiQuestsError = MutableStateFlow<String?>(null)
    val aiQuestsError: StateFlow<String?> = _aiQuestsError.asStateFlow()

    private val _rerollingQuestId = MutableStateFlow<String?>(null)
    val rerollingQuestId: StateFlow<String?> = _rerollingQuestId.asStateFlow()

    private val _insightsState = MutableStateFlow<AiUiState<String>>(AiUiState.Idle)
    val insightsState: StateFlow<AiUiState<String>> = _insightsState.asStateFlow()

    private val _lifeUpgradeState = MutableStateFlow<AiUiState<AiLifeUpgradePlan>>(AiUiState.Idle)
    val lifeUpgradeState: StateFlow<AiUiState<AiLifeUpgradePlan>> = _lifeUpgradeState.asStateFlow()

    private val _savedLifePlan = MutableStateFlow<AiLifeUpgradePlan?>(null)
    val savedLifePlan: StateFlow<AiLifeUpgradePlan?> = _savedLifePlan.asStateFlow()

    private val _oneCommandState = MutableStateFlow<AiUiState<AiCommandPlan>>(AiUiState.Idle)
    val oneCommandState: StateFlow<AiUiState<AiCommandPlan>> = _oneCommandState.asStateFlow()

    private val _oneCommandApplying = MutableStateFlow(false)
    val oneCommandApplying: StateFlow<Boolean> = _oneCommandApplying.asStateFlow()

    private val _oneCommandAppliedSummary = MutableStateFlow<String?>(null)
    val oneCommandAppliedSummary: StateFlow<String?> = _oneCommandAppliedSummary.asStateFlow()

    private val _lastOneCommand = MutableStateFlow("")
    val lastOneCommand: StateFlow<String> = _lastOneCommand.asStateFlow()

    init {
        if (appContext != null) {
            viewModelScope.launch {
                try {
                    OfflineLifePlanCache.observeSavedPlan(appContext).collect { cached ->
                        _savedLifePlan.value = cached
                    }
                } catch (e: Throwable) {
                    if (e is CancellationException) throw e
                    Log.w(VM_TAG, "Offline life plan cache stream error: ${e.message}")
                }
            }
        }
        viewModelScope.launch {
            try {
                repository.ensureProfileInitialized(currentUserId, defaultDisplayName)
                _profileLoaded.value = true
                syncMyLeaderboardNow()
                val adminVerified = repository.checkIsAdmin(currentUserId)
                _isAdmin.value = adminVerified
                if (adminVerified) {
                    repository.observeAllSupportRequests(currentUserId)
                        .catch { error ->
                            if (error is CancellationException) throw error
                            Log.w(VM_TAG, "Admin support stream error: ${error.message}")
                        }
                        .collect { _adminSupportRequests.value = it }
                }
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                Log.w(VM_TAG, "Initial profile bootstrap error: ${e.message}")
                _profileLoaded.value = true
            }
        }
        // Keep public non-PII leaderboard entry and local session snapshot automatically synced
        viewModelScope.launch {
            try {
                profile
                    .distinctUntilChanged()
                    .collect { current ->
                        if (_profileLoaded.value) {
                            appContext?.let { ctx ->
                                AuthSessionStore.updateProfileSnapshot(
                                    context = ctx,
                                    uid = currentUserId,
                                    displayName = current.displayName,
                                    avatarKey = current.avatarKey,
                                    activeTemplateId = current.activeTemplateId,
                                    totalXp = current.totalXp,
                                    onboardingCompleted = current.onboardingDone
                                )
                            }
                            runCatching {
                                repository.syncLeaderboardEntry(
                                    userId = currentUserId,
                                    displayName = current.displayName,
                                    avatarKey = current.avatarKey,
                                    totalXp = current.totalXp,
                                    completedSessionsCount = current.completedSessionsCount
                                )
                            }
                        }
                    }
            } catch (e: Throwable) {
                if (e is CancellationException) throw e
                Log.w(VM_TAG, "Leaderboard sync collector error: ${e.message}")
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun dismissLevelUp() {
        _levelUpRank.value = null
        _levelUpEvent.value = null
    }

    private fun checkAndEmitLevelUp(
        prevTotalXp: Int,
        newTotalXp: Int,
        xpEarned: Int,
        sourceTitle: String
    ): String? {
        if (newTotalXp <= prevTotalXp || xpEarned <= 0) return null
        val prevLevel = UserStatsEngine.calculateLevelInfo(prevTotalXp).level
        val newLevel = UserStatsEngine.calculateLevelInfo(newTotalXp).level
        val prevRank = RankSystem.rankForXp(prevTotalXp).name
        val newRank = RankSystem.rankForXp(newTotalXp).name
        val ascendedRank = if (newRank != prevRank) newRank else null
        if (newLevel > prevLevel || ascendedRank != null) {
            if (ascendedRank != null) {
                _levelUpRank.value = ascendedRank
            }
            val achievement = when {
                ascendedRank != null -> "$ascendedRank Tier Unlocked"
                newLevel % 5 == 0 -> "Level $newLevel Milestone Mastered"
                else -> "Completed $sourceTitle"
            }
            _levelUpEvent.value = LevelUpEvent(
                previousLevel = prevLevel,
                newLevel = newLevel.coerceAtLeast(prevLevel),
                xpEarned = xpEarned,
                totalXp = newTotalXp,
                newRankName = ascendedRank,
                achievementTitle = achievement
            )
        }
        return ascendedRank
    }

    fun dismissWorkoutCelebration() {
        _workoutCelebration.value = null
    }

    fun replayTodayCelebration() {
        val currentSessions = sessions.value
        val streak = WorkoutAnalyticsEngine.computeDailyStreak(
            sessions = currentSessions,
            checkInDateKeys = profile.value.checkInDates
        )
        val latest = currentSessions.firstOrNull()
        _workoutCelebration.value = WorkoutCelebrationEvent(
            sessionTitle = latest?.title?.ifBlank { "Daily Check-In & Streak Flame" } ?: "Daily Check-In & Streak Flame",
            category = latest?.category ?: "recovery",
            durationMin = latest?.durationMin ?: 5,
            xpAwarded = latest?.xpAwarded ?: 15,
            currentStreakDays = streak.currentStreakDays,
            longestStreakDays = streak.longestStreakDays,
            nextMilestoneDays = streak.nextMilestoneDays,
            last7Days = streak.last7Days,
            newRankName = null
        )
    }

    fun todayDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    // =========================================================================
    // PROFILE, ONBOARDING & CHECK-IN
    // =========================================================================

    fun completeOnboarding(
        displayName: String,
        language: String,
        experienceLevel: String,
        preferredModes: List<String>,
        preferredDurationMin: Int,
        avoidMovements: String,
        starterCharacterKey: String,
        fitnessGoal: String = "",
        trainingEnvironment: String = "home",
        preferredWorkoutDays: List<String> = listOf("MON", "TUE", "WED", "FRI", "SAT"),
        defaultRestSeconds: Int = 45,
        activeTemplateId: String = "jinwoo_protocol",
        avatarKey: String = "martial_artist"
    ) {
        viewModelScope.launch {
            val validGoalKeys = BodyMetricsEngine.fitnessGoals.map { it.key } + ""
            val safeGoal = if (fitnessGoal in validGoalKeys) fitnessGoal else ""
            val safeEnv = if (trainingEnvironment in listOf("home", "gym")) trainingEnvironment else "home"
            val allowedDays = setOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
            val safeDays = preferredWorkoutDays.filter { it in allowedDays }.distinct().take(7)
                .ifEmpty { listOf("MON", "WED", "FRI") }
            val safeRest = defaultRestSeconds.coerceIn(15, 180)
            val safeTemplate = activeTemplateId.trim().ifBlank { "jinwoo_protocol" }.take(64)
            val safeAvatar = avatarKey.trim().ifBlank { "martial_artist" }.take(40)
            val updates = mutableMapOf<String, Any?>(
                "displayName" to displayName.trim().ifBlank { "Athlete" }.take(50),
                "language" to language,
                "experienceLevel" to experienceLevel,
                "preferredModes" to preferredModes.ifEmpty { listOf("yoga", "fitness") }.take(4),
                "preferredDurationMin" to preferredDurationMin.coerceIn(5, 90),
                "avoidMovements" to avoidMovements.trim().take(200),
                "selectedCharacterId" to starterCharacterKey,
                "avatarKey" to safeAvatar,
                "trainingEnvironment" to safeEnv,
                "preferredWorkoutDays" to safeDays,
                "weeklySessionsGoal" to safeDays.size.coerceIn(1, 7),
                "defaultRestSeconds" to safeRest,
                "activeTemplateId" to safeTemplate,
                "onboardingDone" to true
            )
            if (safeGoal.isNotBlank()) {
                updates["fitnessGoal"] = safeGoal
            }
            val res = repository.updateProfileFields(currentUserId, updates)
            repository.selectCharacter(currentUserId, starterCharacterKey)
            appContext?.let { ctx ->
                AuthSessionStore.markOnboardingCompleted(
                    context = ctx,
                    uid = currentUserId,
                    displayName = displayName.trim().ifBlank { "Athlete" }.take(50),
                    avatarKey = safeAvatar,
                    activeTemplateId = safeTemplate,
                    totalXp = profile.value.totalXp
                )
            }
            PendingSignUpDraft.consume()
            _showLaunchQuestionnaire.value = false
            if (res.isFailure) {
                _statusBanner.value = safeUserError("Could not save setup preferences. Please try again.", res.exceptionOrNull())
            } else {
                val envLabel = if (safeEnv == "gym") "Gym" else "Home"
                _statusBanner.value = "Fit Ness customized for ${displayName.trim().ifBlank { "Traveler" }} ($envLabel • ${preferredDurationMin}m)${syncNote()}"
            }
        }
    }

    fun activateAnimeProtocol(template: AnimeWorkoutTemplate) {
        viewModelScope.launch {
            val res = repository.updateProfileFields(
                currentUserId,
                mapOf("activeTemplateId" to template.id.take(64))
            )
            if (res.isSuccess) {
                val visual = templateVisualThemeFor(template.id)
                _statusBanner.value = "Activated ${template.name} • ${visual.auraName} UI & Level-Up theme applied!${syncNote()}"
            } else {
                _statusBanner.value = safeUserError("Could not activate protocol right now.", res.exceptionOrNull())
            }
        }
    }

    fun completeProtocolExercise(templateName: String, exercise: ProtocolExerciseItem) {
        val env = profile.value.trainingEnvironment
        completeSession(
            title = "${exercise.displayName(env)} ($templateName)".take(100),
            category = "fitness",
            durationMin = 5,
            xpAwarded = exercise.xpReward.coerceIn(10, 100),
            notes = "${exercise.sets} sets × ${exercise.reps} • Rest ${exercise.restSeconds}s (${env.uppercase()})"
        )
    }

    fun logWorkoutWithIntensity(
        title: String,
        category: String,
        durationMin: Int,
        intensity: WorkoutIntensity,
        notes: String = ""
    ) {
        val evaluated = UserStatsEngine.evaluateWorkout(
            title = title,
            category = category,
            durationMin = durationMin,
            intensity = intensity
        )
        val normalizedCategory = when (category.lowercase()) {
            "yoga", "fitness", "endurance", "recovery" -> category.lowercase()
            "cardio" -> "endurance"
            "agility" -> "yoga"
            else -> "fitness"
        }
        completeSession(
            title = evaluated.title.take(100),
            category = normalizedCategory,
            durationMin = evaluated.durationMin,
            xpAwarded = evaluated.xpAwarded.coerceIn(10, 200),
            notes = UserStatsEngine.formatIntensityNote(intensity, notes)
        )
    }

    fun updateDailyCheckIn(checkInValue: String) {
        viewModelScope.launch {
            val safeValue = if (checkInValue in listOf("", "steady", "low_energy", "gentle", "rest")) checkInValue else "steady"
            if (safeValue.isBlank()) {
                val res = repository.updateProfileFields(currentUserId, mapOf("dailyCheckIn" to ""))
                if (res.isFailure) _statusBanner.value = "Could not update check-in."
                return@launch
            }
            val p = profile.value
            val todayKey = todayDateKey()
            val alreadyCheckedInToday = (p.lastCheckInDateKey == todayKey) || (todayKey in p.checkInDates)
            val mergedDates = (p.checkInDates + todayKey)
                .filter { it.isNotBlank() }
                .distinct()
                .sorted()
                .takeLast(120)
            val bonusXp = if (alreadyCheckedInToday) 0 else 15
            val newTotalXp = p.totalXp + bonusXp
            val prevRank = RankSystem.rankForXp(p.totalXp).name

            val updates = mutableMapOf<String, Any?>(
                "dailyCheckIn" to safeValue,
                "lastCheckInDateKey" to todayKey,
                "checkInDates" to mergedDates
            )
            if (bonusXp > 0) {
                updates["totalXp"] = newTotalXp
            }

            val res = repository.updateProfileFields(currentUserId, updates)
            if (res.isSuccess) {
                val streak = WorkoutAnalyticsEngine.computeDailyStreak(
                    sessions = sessions.value,
                    checkInDateKeys = mergedDates
                )
                if (bonusXp > 0) {
                    checkAndEmitLevelUp(
                        prevTotalXp = p.totalXp,
                        newTotalXp = newTotalXp,
                        xpEarned = bonusXp,
                        sourceTitle = "Daily Flame Check-In"
                    )
                    _statusBanner.value = "Daily Check-In Flame Lit! +$bonusXp XP • ${streak.currentStreakDays}-day streak!${syncNote()}"
                } else {
                    _statusBanner.value = "Today's check-in updated (${streak.currentStreakDays}-day flame active).${syncNote()}"
                }
            } else {
                _statusBanner.value = "Could not save daily check-in."
            }
        }
    }

    fun suggestedSessionForCheckIn(checkIn: String): TrainingSessionTemplate {
        val id = when (checkIn) {
            "rest" -> "breath_focus"
            "low_energy" -> "reset_restore"
            "gentle" -> "mobility_flow"
            "steady" -> "bodyweight_basics"
            else -> "mobility_flow"
        }
        return TrainingCatalog.byId(id) ?: TrainingCatalog.sessions.first()
    }

    fun updateSettings(updates: Map<String, Any?>) {
        viewModelScope.launch {
            val res = repository.updateProfileFields(currentUserId, updates)
            if (res.isFailure) {
                _statusBanner.value = safeUserError("Could not update settings right now.", res.exceptionOrNull())
            }
        }
    }

    // =========================================================================
    // BODY METRICS (WEIGHT, BMI) & FITNESS GOALS
    // =========================================================================

    fun logBodyMetric(weightKg: Double, heightCm: Double, note: String = "") {
        if (weightKg !in 25.0..350.0) {
            _statusBanner.value = "Please enter a valid weight between 25 and 350 kg."
            return
        }
        if (heightCm !in 80.0..250.0) {
            _statusBanner.value = "Please enter a valid height between 80 and 250 cm."
            return
        }
        viewModelScope.launch {
            val res = repository.addBodyMetric(
                userId = currentUserId,
                weightKg = weightKg,
                heightCm = heightCm,
                dateKey = todayDateKey(),
                note = note
            )
            res.onSuccess { bmi ->
                _statusBanner.value = "Recorded ${"%.1f".format(weightKg)} kg • BMI ${"%.1f".format(bmi)}!${syncNote()}"
            }.onFailure { err ->
                _statusBanner.value = safeUserError("Could not save body metric entry.", err)
            }
        }
    }

    fun deleteBodyMetric(entryId: String) {
        viewModelScope.launch {
            val res = repository.deleteBodyMetric(currentUserId, entryId)
            if (res.isSuccess) {
                _statusBanner.value = "Weight & BMI entry removed.${syncNote()}"
            } else {
                _statusBanner.value = safeUserError("Could not delete entry right now.", res.exceptionOrNull())
            }
        }
    }

    fun saveFitnessGoals(
        fitnessGoal: String,
        goalSummary: String,
        weeklySessionsGoal: Int,
        heightCm: Double?,
        targetWeightKg: Double?
    ) {
        val validGoalKeys = BodyMetricsEngine.fitnessGoals.map { it.key } + ""
        val safeGoal = if (fitnessGoal in validGoalKeys) fitnessGoal else ""
        val safeWeekly = weeklySessionsGoal.coerceIn(1, 14)
        val safeHeight = heightCm?.takeIf { it in 80.0..250.0 } ?: 0.0
        val safeTargetWeight = targetWeightKg?.takeIf { it in 25.0..350.0 } ?: 0.0
        viewModelScope.launch {
            val updates = mapOf(
                "fitnessGoal" to safeGoal,
                "goalSummary" to goalSummary.trim().take(160),
                "weeklySessionsGoal" to safeWeekly,
                "heightCm" to safeHeight,
                "targetWeightKg" to safeTargetWeight
            )
            val res = repository.updateProfileFields(currentUserId, updates)
            _statusBanner.value = if (res.isSuccess) {
                "Fitness goals saved!${syncNote()}"
            } else {
                safeUserError("Could not save fitness goals right now.", res.exceptionOrNull())
            }
        }
    }

    // =========================================================================
    // SESSION COMPLETION & HISTORY
    // =========================================================================

    fun completeSession(
        title: String,
        category: String,
        durationMin: Int,
        xpAwarded: Int,
        notes: String = ""
    ) {
        viewModelScope.launch {
            val p = profile.value
            val prevRank = RankSystem.rankForXp(p.totalXp).name
            val res = repository.logCompletedSession(
                userId = currentUserId,
                title = title,
                category = category,
                durationMin = durationMin,
                xpAwarded = xpAwarded,
                notes = notes,
                currentTotalXp = p.totalXp,
                currentCompletedCount = p.completedSessionsCount
            )
            res.onSuccess { newTotalXp ->
                val ascendedRank = checkAndEmitLevelUp(
                    prevTotalXp = p.totalXp,
                    newTotalXp = newTotalXp,
                    xpEarned = xpAwarded,
                    sourceTitle = title
                )
                val streak = WorkoutAnalyticsEngine.computeDailyStreak(
                    sessions = sessions.value,
                    includeTodaySession = true,
                    checkInDateKeys = p.checkInDates
                )
                _workoutCelebration.value = WorkoutCelebrationEvent(
                    sessionTitle = title,
                    category = category,
                    durationMin = durationMin,
                    xpAwarded = xpAwarded,
                    currentStreakDays = streak.currentStreakDays,
                    longestStreakDays = streak.longestStreakDays,
                    nextMilestoneDays = streak.nextMilestoneDays,
                    last7Days = streak.last7Days,
                    newRankName = ascendedRank
                )
                _statusBanner.value = "Session saved! +$xpAwarded XP • ${streak.currentStreakDays}-day streak!${syncNote()}"
            }.onFailure {
                _statusBanner.value = safeUserError("Could not save session right now.", it)
            }
        }
    }

    fun updateSessionNotes(sessionId: String, notes: String) {
        viewModelScope.launch {
            val res = repository.updateSessionNotes(currentUserId, sessionId, notes)
            _statusBanner.value = if (res.isSuccess) "Session notes updated." else "Could not update notes."
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            val res = repository.deleteSession(currentUserId, sessionId)
            _statusBanner.value = if (res.isSuccess) "Session record deleted." else "Could not delete session."
        }
    }

    // =========================================================================
    // CUSTOM ROUTINES
    // =========================================================================

    fun saveRoutine(
        title: String,
        description: String,
        steps: List<RoutineStep>,
        preferredDays: List<String>,
        aiGenerated: Boolean
    ) {
        viewModelScope.launch {
            val res = repository.saveRoutine(currentUserId, title, description, steps, preferredDays, aiGenerated)
            _statusBanner.value = if (res.isSuccess) "Routine saved to your cloud library." else "Failed to save routine."
            if (res.isSuccess) _routineDraftState.value = AiUiState.Idle
        }
    }

    fun updateRoutine(
        routineId: String,
        title: String,
        description: String,
        steps: List<RoutineStep>,
        preferredDays: List<String>
    ) {
        viewModelScope.launch {
            val res = repository.updateRoutine(currentUserId, routineId, title, description, steps, preferredDays)
            _statusBanner.value = if (res.isSuccess) "Routine updated." else "Failed to update routine."
        }
    }

    fun duplicateRoutine(routine: CustomRoutine) {
        saveRoutine(
            title = "${routine.title} (Copy)".take(100),
            description = routine.description,
            steps = routine.sessionItems,
            preferredDays = routine.preferredDays,
            aiGenerated = routine.aiGenerated
        )
    }

    fun deleteRoutine(routineId: String) {
        viewModelScope.launch {
            val res = repository.deleteRoutine(currentUserId, routineId)
            _statusBanner.value = if (res.isSuccess) "Routine deleted." else "Could not delete routine."
        }
    }

    // =========================================================================
    // WEEKLY PLANNER
    // =========================================================================

    fun addWeeklyPlanItem(dayOfWeek: String, title: String, category: String, durationMin: Int, restDay: Boolean) {
        viewModelScope.launch {
            val res = repository.addWeeklyPlanItem(currentUserId, dayOfWeek, title, category, durationMin, restDay)
            _statusBanner.value = if (res.isSuccess) "Added to $dayOfWeek." else "Could not add to planner."
        }
    }

    fun updateWeeklyPlanItem(planId: String, dayOfWeek: String, completed: Boolean) {
        viewModelScope.launch {
            val res = repository.updateWeeklyPlanItem(currentUserId, planId, dayOfWeek, completed)
            if (res.isFailure) _statusBanner.value = "Could not update planned item."
        }
    }

    fun deleteWeeklyPlanItem(planId: String) {
        viewModelScope.launch {
            val res = repository.deleteWeeklyPlanItem(currentUserId, planId)
            if (res.isSuccess) _statusBanner.value = "Removed from weekly planner."
        }
    }

    // =========================================================================
    // DAILY TASKS
    // =========================================================================

    fun addDailyTask(title: String, description: String, category: String, estimatedMin: Int, xpReward: Int = 25) {
        viewModelScope.launch {
            val res = repository.addDailyTask(currentUserId, title, description, category, estimatedMin, xpReward, todayDateKey())
            if (res.isFailure) _statusBanner.value = "Could not add task."
        }
    }

    fun adoptAnimeTemplateRoutine(template: com.example.data.AnimeWorkoutTemplate, tierLabel: String) {
        viewModelScope.launch {
            val steps = template.weeklySchedule.map { day ->
                RoutineStep(
                    title = "${day.dayOfWeek}: ${day.title}".take(100),
                    category = day.category,
                    durationMin = day.durationMin,
                    restDay = day.restDay
                )
            }
            val activeDays = template.weeklySchedule.filter { !it.restDay }.map { it.dayOfWeek }
            val res = repository.saveRoutine(
                userId = currentUserId,
                title = "${template.name} ($tierLabel)".take(100),
                description = "${template.inspiration} — ${template.tagline}".take(400),
                steps = steps,
                preferredDays = activeDays,
                aiGenerated = false
            )
            _statusBanner.value = if (res.isSuccess) {
                "${template.name} saved to your Routines!"
            } else {
                "Could not save template routine."
            }
        }
    }

    fun applyAnimeTemplateToWeeklyPlan(template: com.example.data.AnimeWorkoutTemplate) {
        viewModelScope.launch {
            var addedCount = 0
            template.weeklySchedule.forEach { day ->
                val res = repository.addWeeklyPlanItem(
                    userId = currentUserId,
                    dayOfWeek = day.dayOfWeek,
                    title = day.title.take(100),
                    category = day.category,
                    durationMin = day.durationMin,
                    restDay = day.restDay
                )
                if (res.isSuccess) addedCount++
            }
            _statusBanner.value = if (addedCount > 0) {
                "Applied ${template.name} ($addedCount days) to your Weekly Planner!"
            } else {
                "Could not apply template to Weekly Planner."
            }
        }
    }

    fun addDietHabitsToDailyTasks(plan: com.example.data.DietPlanTemplate) {
        viewModelScope.launch {
            var added = 0
            plan.dailyHabits.forEach { (habitTitle, habitDesc) ->
                val res = repository.addDailyTask(
                    userId = currentUserId,
                    title = habitTitle.take(120),
                    description = "${plan.name}: $habitDesc".take(300),
                    category = "wellness",
                    estimatedMin = 5,
                    xpReward = 20,
                    dateKey = todayDateKey()
                )
                if (res.isSuccess) added++
            }
            _statusBanner.value = if (added > 0) {
                "Added $added wholesome habits from ${plan.name} to Daily Tasks!${syncNote()}"
            } else {
                "Could not add diet habits right now."
            }
        }
    }

    fun adoptTemplateLifeHabits(template: AnimeWorkoutTemplate) {
        viewModelScope.launch {
            var added = 0
            template.lifeDossier.lifeHabits.forEach { (habitTitle, habitDesc) ->
                val res = repository.addDailyTask(
                    userId = currentUserId,
                    title = habitTitle.take(120),
                    description = "${template.inspiration} Life Habit: $habitDesc".take(300),
                    category = "wellness",
                    estimatedMin = 10,
                    xpReward = 25,
                    dateKey = todayDateKey()
                )
                if (res.isSuccess) added++
            }
            _statusBanner.value = if (added > 0) {
                "Added $added daily life habits from ${template.name} to your Tasks!${syncNote()}"
            } else {
                "Could not add life habits right now."
            }
        }
    }

    fun adoptLifeUpgradeHabits(plan: AiLifeUpgradePlan) {
        viewModelScope.launch {
            var added = 0
            plan.actionableHabits.forEach { habit ->
                val res = repository.addDailyTask(
                    userId = currentUserId,
                    title = habit.title.take(120),
                    description = "${plan.pillar}: ${habit.description}".take(300),
                    category = habit.category,
                    estimatedMin = habit.estimatedMin,
                    xpReward = habit.xpReward,
                    dateKey = todayDateKey()
                )
                if (res.isSuccess) added++
            }
            _statusBanner.value = if (added > 0) {
                "Added $added AI Life Upgrade habits to your Daily Tasks!${syncNote()}"
            } else {
                "Could not save AI life habits right now."
            }
        }
    }

    fun completeTask(task: DailyTask) {
        viewModelScope.launch {
            val p = profile.value
            val prevRank = RankSystem.rankForXp(p.totalXp).name
            val res = repository.updateTaskStatus(currentUserId, task, "completed", p.totalXp)
            res.onSuccess { newXp ->
                val ascendedRank = checkAndEmitLevelUp(
                    prevTotalXp = p.totalXp,
                    newTotalXp = newXp,
                    xpEarned = task.xpReward,
                    sourceTitle = task.title
                )
                val meta = DailyQuestParser.parseQuestMeta(task)
                if (meta.isAiQuest) {
                    val streak = WorkoutAnalyticsEngine.computeDailyStreak(
                        sessions = sessions.value,
                        checkInDateKeys = p.checkInDates
                    )
                    _workoutCelebration.value = WorkoutCelebrationEvent(
                        sessionTitle = "Daily Quest: ${task.title}",
                        category = task.category,
                        durationMin = task.estimatedMin,
                        xpAwarded = task.xpReward,
                        currentStreakDays = streak.currentStreakDays,
                        longestStreakDays = streak.longestStreakDays,
                        nextMilestoneDays = streak.nextMilestoneDays,
                        last7Days = streak.last7Days,
                        newRankName = ascendedRank
                    )
                    _statusBanner.value = "Daily Quest cleared! +${task.xpReward} XP!${syncNote()}"
                } else {
                    _statusBanner.value = "Optional task completed! +${task.xpReward} XP.${syncNote()}"
                }
            }.onFailure {
                _statusBanner.value = safeUserError("Could not complete task right now.", it)
            }
        }
    }

    fun skipTask(task: DailyTask) {
        viewModelScope.launch {
            val res = repository.updateTaskStatus(currentUserId, task, "skipped", profile.value.totalXp)
            if (res.isSuccess) _statusBanner.value = "Task skipped — zero penalty."
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteDailyTask(currentUserId, taskId)
        }
    }

    // =========================================================================
    // ANIME RPG CHARACTERS
    // =========================================================================

    fun selectCharacter(characterKey: String) {
        viewModelScope.launch {
            val res = repository.selectCharacter(currentUserId, characterKey)
            _statusBanner.value = if (res.isSuccess) {
                "${CharacterCatalog.byKey(characterKey).name} is now your active companion."
            } else {
                "Could not select companion."
            }
        }
    }

    fun evolveCharacter(characterKey: String, nextStage: Int) {
        viewModelScope.launch {
            val res = repository.evolveCharacter(currentUserId, characterKey, nextStage)
            _statusBanner.value = if (res.isSuccess) {
                "${CharacterCatalog.byKey(characterKey).name} evolved to Stage $nextStage!"
            } else {
                "Could not evolve character."
            }
        }
    }

    // =========================================================================
    // AI MODULES A–G (REAL GEMINI VIA FIREBASE AI LOGIC)
    // =========================================================================

    fun sendCoachMessage(mode: String, message: String, isRetry: Boolean = false) {
        val trimmed = message.trim()
        if (trimmed.isBlank() || _chatLoading.value) return
        viewModelScope.launch {
            val current = _chatHistory.value
            val reusingLastUserTurn = isRetry &&
                current.lastOrNull()?.let { it.isUser && it.text == trimmed } == true
            val prior = if (reusingLastUserTurn) current.dropLast(1) else current
            if (!reusingLastUserTurn) {
                _chatHistory.value = current + ChatTurn(isUser = true, text = trimmed, mode = mode)
            }
            _chatLoading.value = true
            _chatError.value = null
            _chatStreamingText.value = ""
            try {
                var finalReply = ""
                aiService.streamCoachReply(mode, trimmed, prior, profile.value).collect { partial ->
                    finalReply = partial
                    _chatStreamingText.value = partial
                }
                _chatHistory.value = _chatHistory.value + ChatTurn(isUser = false, text = finalReply, mode = mode)
                _chatStreamingText.value = null
                _lastFailedPrompt.value = null
            } catch (e: TimeoutCancellationException) {
                Log.e(VM_TAG, "AI Coach timed out", e)
                _chatStreamingText.value = null
                _lastFailedPrompt.value = trimmed
                _chatError.value = "AI Coach took too long to respond. Please check your connection and tap Retry."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                Log.e(VM_TAG, "AI Coach error", e)
                _chatStreamingText.value = null
                _lastFailedPrompt.value = trimmed
                _chatError.value = safeUserError("Couldn't reach AI Coach right now. Please tap Retry.", e)
            } finally {
                _chatLoading.value = false
            }
        }
    }

    fun retryLastCoachMessage(mode: String) {
        val prompt = _lastFailedPrompt.value
            ?: _chatHistory.value.lastOrNull { it.isUser }?.text
            ?: return
        sendCoachMessage(mode = mode, message = prompt, isRetry = true)
    }

    fun clearChatHistory() {
        _chatHistory.value = emptyList()
        _chatError.value = null
        _chatStreamingText.value = null
        _lastFailedPrompt.value = null
    }

    fun requestSmartWorkout(requestedMode: String, availableMin: Int) {
        viewModelScope.launch {
            _smartRecState.value = AiUiState.Loading
            try {
                val res = aiService.generateSmartRecommendation(
                    profile = profile.value,
                    requestedMode = requestedMode,
                    availableMinutes = availableMin,
                    recentSessionTitles = sessions.value.map { it.title }
                )
                _smartRecState.value = res.fold(
                    onSuccess = { AiUiState.Success(it) },
                    onFailure = { AiUiState.Error(safeUserError("Couldn't generate a recommendation right now. Please retry.", it)) }
                )
            } catch (e: TimeoutCancellationException) {
                _smartRecState.value = AiUiState.Error("Request timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                _smartRecState.value = AiUiState.Error(safeUserError("Couldn't generate a recommendation right now. Please retry.", e))
            }
        }
    }

    fun requestAiRoutineDraft(naturalPrompt: String) {
        if (naturalPrompt.isBlank()) return
        viewModelScope.launch {
            _routineDraftState.value = AiUiState.Loading
            try {
                val res = aiService.generateRoutineDraft(naturalPrompt, profile.value)
                _routineDraftState.value = res.fold(
                    onSuccess = { AiUiState.Success(it) },
                    onFailure = { AiUiState.Error(safeUserError("Couldn't draft your routine right now. Please retry.", it)) }
                )
            } catch (e: TimeoutCancellationException) {
                _routineDraftState.value = AiUiState.Error("Request timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                _routineDraftState.value = AiUiState.Error(safeUserError("Couldn't draft your routine right now. Please retry.", e))
            }
        }
    }

    fun clearRoutineDraft() {
        _routineDraftState.value = AiUiState.Idle
    }

    fun clearAiQuestsError() {
        _aiQuestsError.value = null
    }

    fun generateAiDailyTasks() {
        generateAiDailyQuests("Mixed")
    }

    fun generateAiDailyQuests(focusTheme: String = "Mixed") {
        if (_aiTasksLoading.value) return
        viewModelScope.launch {
            _aiQuestsError.value = null
            _aiTasksLoading.value = true
            try {
                val currentStreak = WorkoutAnalyticsEngine.computeDailyStreak(sessions.value).currentStreakDays
                val existingTitles = dailyTasks.value.map { it.title }
                val res = aiService.generateDailyQuests(
                    profile = profile.value,
                    focusTheme = focusTheme,
                    questCount = 3,
                    existingTitles = existingTitles,
                    currentStreakDays = currentStreak
                )
                res.onSuccess { drafts ->
                    var saved = 0
                    drafts.forEach { d ->
                        val encodedDesc = DailyQuestParser.formatQuestDescription(
                            tier = d.difficultyTier,
                            objectiveLine = d.objectiveLine,
                            tip = d.tip
                        )
                        val r = repository.addDailyTask(
                            userId = currentUserId,
                            title = d.title,
                            description = encodedDesc,
                            category = d.category,
                            estimatedMin = d.estimatedMin,
                            xpReward = d.xpReward,
                            dateKey = todayDateKey()
                        )
                        if (r.isSuccess) saved++
                    }
                    _statusBanner.value = "Generated $saved unique AI Daily Quests ($focusTheme)!${syncNote()}"
                }.onFailure { err ->
                    val msg = safeUserError("Couldn't generate Daily Quests right now. Please retry.", err)
                    _aiQuestsError.value = msg
                    _statusBanner.value = msg
                }
            } catch (e: TimeoutCancellationException) {
                val msg = "Daily Quest generation timed out. Please check your connection and retry."
                _aiQuestsError.value = msg
                _statusBanner.value = msg
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val msg = safeUserError("Couldn't generate Daily Quests right now. Please retry.", e)
                _aiQuestsError.value = msg
                _statusBanner.value = msg
            } finally {
                _aiTasksLoading.value = false
            }
        }
    }

    fun rerollDailyQuest(task: DailyTask, focusTheme: String = "Mixed") {
        if (_aiTasksLoading.value || _rerollingQuestId.value != null) return
        viewModelScope.launch {
            _aiQuestsError.value = null
            _rerollingQuestId.value = task.id
            try {
                val currentStreak = WorkoutAnalyticsEngine.computeDailyStreak(sessions.value).currentStreakDays
                val existingTitles = (dailyTasks.value.map { it.title } + task.title).distinct()
                val res = aiService.generateDailyQuests(
                    profile = profile.value,
                    focusTheme = focusTheme,
                    questCount = 1,
                    existingTitles = existingTitles,
                    currentStreakDays = currentStreak
                )
                res.onSuccess { drafts ->
                    val replacement = drafts.firstOrNull()
                    if (replacement != null) {
                        val encodedDesc = DailyQuestParser.formatQuestDescription(
                            tier = replacement.difficultyTier,
                            objectiveLine = replacement.objectiveLine,
                            tip = replacement.tip
                        )
                        val addRes = repository.addDailyTask(
                            userId = currentUserId,
                            title = replacement.title,
                            description = encodedDesc,
                            category = replacement.category,
                            estimatedMin = replacement.estimatedMin,
                            xpReward = replacement.xpReward,
                            dateKey = todayDateKey()
                        )
                        if (addRes.isSuccess) {
                            repository.deleteDailyTask(currentUserId, task.id)
                            _statusBanner.value = "Rerolled quest: ${replacement.title}!${syncNote()}"
                        } else {
                            _aiQuestsError.value = "Could not save replacement quest."
                        }
                    } else {
                        _aiQuestsError.value = "Couldn't generate a replacement quest. Please retry."
                    }
                }.onFailure { err ->
                    val msg = safeUserError("Couldn't reroll this quest right now. Please retry.", err)
                    _aiQuestsError.value = msg
                    _statusBanner.value = msg
                }
            } catch (e: TimeoutCancellationException) {
                val msg = "Quest reroll timed out. Please check your connection and retry."
                _aiQuestsError.value = msg
                _statusBanner.value = msg
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                val msg = safeUserError("Couldn't reroll this quest right now. Please retry.", e)
                _aiQuestsError.value = msg
                _statusBanner.value = msg
            } finally {
                _rerollingQuestId.value = null
            }
        }
    }

    fun requestProgressInsights() {
        viewModelScope.launch {
            _insightsState.value = AiUiState.Loading
            try {
                val res = aiService.generateProgressInsights(profile.value, sessions.value, routines.value)
                _insightsState.value = res.fold(
                    onSuccess = { AiUiState.Success(it) },
                    onFailure = { AiUiState.Error(safeUserError("Couldn't generate progress insights right now. Please retry.", it)) }
                )
            } catch (e: TimeoutCancellationException) {
                _insightsState.value = AiUiState.Error("Request timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                _insightsState.value = AiUiState.Error(safeUserError("Couldn't generate progress insights right now. Please retry.", e))
            }
        }
    }

    fun requestLifeUpgradePlan(pillar: String, userGoal: String, dailyMinutes: Int) {
        viewModelScope.launch {
            _lifeUpgradeState.value = AiUiState.Loading
            try {
                val res = aiService.generateLifeUpgradePlan(
                    pillar = pillar,
                    userGoal = userGoal,
                    dailyMinutes = dailyMinutes,
                    profile = profile.value
                )
                res.onSuccess { plan ->
                    _lifeUpgradeState.value = AiUiState.Success(plan)
                    _savedLifePlan.value = plan
                    if (appContext != null) {
                        OfflineLifePlanCache.savePlan(appContext, plan)
                    }
                }.onFailure { err ->
                    _lifeUpgradeState.value = AiUiState.Error(
                        safeUserError("Couldn't generate your Life Blueprint right now. Please retry.", err)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _lifeUpgradeState.value = AiUiState.Error("Request timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                _lifeUpgradeState.value = AiUiState.Error(
                    safeUserError("Couldn't generate your Life Blueprint right now. Please retry.", e)
                )
            }
        }
    }

    // =========================================================================
    // MODULE J — ONE-COMMAND AI (SOLVE, IMPROVE & APPLY)
    // =========================================================================

    fun runOneCommandAi(command: String, autoApply: Boolean = false) {
        val clean = command.trim()
        if (clean.isBlank() || _oneCommandState.value is AiUiState.Loading) return
        _lastOneCommand.value = clean
        _oneCommandAppliedSummary.value = null
        viewModelScope.launch {
            _oneCommandState.value = AiUiState.Loading
            try {
                val res = aiService.executeOneCommandAi(
                    command = clean,
                    profile = profile.value,
                    sessions = sessions.value,
                    routines = routines.value,
                    tasks = dailyTasks.value
                )
                res.onSuccess { plan ->
                    _oneCommandState.value = AiUiState.Success(plan)
                    if (autoApply && plan.actionCount > 0) {
                        applyOneCommandPlanInternal(plan)
                    }
                }.onFailure { err ->
                    _oneCommandState.value = AiUiState.Error(
                        safeUserError("Couldn't process that command right now. Please retry.", err)
                    )
                }
            } catch (e: TimeoutCancellationException) {
                _oneCommandState.value = AiUiState.Error("One-Command AI timed out. Please check your connection and retry.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Throwable) {
                _oneCommandState.value = AiUiState.Error(
                    safeUserError("Couldn't process that command right now. Please retry.", e)
                )
            }
        }
    }

    fun applyOneCommandPlan(plan: AiCommandPlan) {
        if (_oneCommandApplying.value) return
        viewModelScope.launch {
            applyOneCommandPlanInternal(plan)
        }
    }

    private suspend fun applyOneCommandPlanInternal(plan: AiCommandPlan) {
        _oneCommandApplying.value = true
        try {
            val appliedParts = mutableListOf<String>()

            // 1. Profile & preference updates (validated against firestore.rules)
            val profileUpdates = mutableMapOf<String, Any?>()
            plan.updateFitnessGoal?.let { profileUpdates["fitnessGoal"] = it }
            plan.updateGoalSummary?.let { profileUpdates["goalSummary"] = it.take(160) }
            plan.updateWeeklySessionsGoal?.let { profileUpdates["weeklySessionsGoal"] = it.coerceIn(1, 14) }
            plan.updatePreferredDurationMin?.let { profileUpdates["preferredDurationMin"] = it.coerceIn(5, 90) }
            plan.updateTrainingEnvironment?.let { profileUpdates["trainingEnvironment"] = it }
            plan.updateDefaultRestSeconds?.let { profileUpdates["defaultRestSeconds"] = it.coerceIn(15, 180) }
            plan.updateActiveTemplateId?.let { profileUpdates["activeTemplateId"] = it.take(64) }
            plan.updateLanguage?.let { profileUpdates["language"] = it }
            plan.updateDarkMode?.let { profileUpdates["darkMode"] = it }
            if (profileUpdates.isNotEmpty()) {
                val res = repository.updateProfileFields(currentUserId, profileUpdates)
                if (res.isSuccess) {
                    val details = buildList {
                        plan.updateTrainingEnvironment?.let { add("${it.uppercase()} mode") }
                        plan.updateDefaultRestSeconds?.let { add("Rest ${it}s") }
                        plan.updatePreferredDurationMin?.let { add("${it}m workout") }
                        plan.updateActiveTemplateId?.let { add("Protocol switched") }
                        plan.updateFitnessGoal?.let { add("Goal updated") }
                        plan.updateLanguage?.let { add("Lang ${it.uppercase()}") }
                        plan.updateDarkMode?.let { add(if (it) "Dark theme" else "Light theme") }
                    }
                    appliedParts.add(
                        if (details.isNotEmpty()) details.joinToString(", ")
                        else "Updated ${profileUpdates.size} setting${if (profileUpdates.size == 1) "" else "s"}"
                    )
                }
            }

            // 2. Daily Check-In update (with flame streak & +15 XP if first check-in today)
            plan.setDailyCheckIn?.let { checkIn ->
                val p = profile.value
                val todayKey = todayDateKey()
                val alreadyCheckedIn = (p.lastCheckInDateKey == todayKey) || (todayKey in p.checkInDates)
                val mergedDates = (p.checkInDates + todayKey).filter { it.isNotBlank() }.distinct().sorted().takeLast(120)
                val bonusXp = if (alreadyCheckedIn) 0 else 15
                val checkInUpdates = mutableMapOf<String, Any?>(
                    "dailyCheckIn" to checkIn,
                    "lastCheckInDateKey" to todayKey,
                    "checkInDates" to mergedDates
                )
                if (bonusXp > 0) checkInUpdates["totalXp"] = p.totalXp + bonusXp
                val res = repository.updateProfileFields(currentUserId, checkInUpdates)
                if (res.isSuccess) {
                    appliedParts.add("Check-in → ${checkIn.replace('_', ' ')}")
                }
            }

            // 3. Create Custom Routine
            plan.createRoutine?.let { routine ->
                val res = repository.saveRoutine(
                    userId = currentUserId,
                    title = routine.title,
                    description = routine.description,
                    steps = routine.steps,
                    preferredDays = routine.preferredDays,
                    aiGenerated = true
                )
                if (res.isSuccess) {
                    appliedParts.add("Saved routine \"${routine.title}\"")
                }
            }

            // 4. Add Weekly Planner items
            if (plan.addWeeklyPlanItems.isNotEmpty()) {
                var addedPlan = 0
                plan.addWeeklyPlanItems.forEach { item ->
                    val res = repository.addWeeklyPlanItem(
                        userId = currentUserId,
                        dayOfWeek = item.dayOfWeek,
                        title = item.title,
                        category = item.category,
                        durationMin = item.durationMin,
                        restDay = item.restDay
                    )
                    if (res.isSuccess) addedPlan++
                }
                if (addedPlan > 0) {
                    appliedParts.add("Scheduled $addedPlan planner day${if (addedPlan == 1) "" else "s"}")
                }
            }

            // 5. Add Daily Tasks
            if (plan.addDailyTasks.isNotEmpty()) {
                var addedTasks = 0
                val todayKey = todayDateKey()
                plan.addDailyTasks.forEach { task ->
                    val res = repository.addDailyTask(
                        userId = currentUserId,
                        title = task.title,
                        description = task.description,
                        category = task.category,
                        estimatedMin = task.estimatedMin,
                        xpReward = task.xpReward,
                        dateKey = todayKey
                    )
                    if (res.isSuccess) addedTasks++
                }
                if (addedTasks > 0) {
                    appliedParts.add("Added $addedTasks daily task${if (addedTasks == 1) "" else "s"}")
                }
            }

            val summaryText = if (appliedParts.isNotEmpty()) {
                "Applied: ${appliedParts.joinToString(" • ")}${syncNote()}"
            } else {
                "Advice ready — no extra settings changes were needed."
            }
            _oneCommandAppliedSummary.value = summaryText
            _statusBanner.value = summaryText
        } catch (e: CancellationException) {
            throw e
        } catch (e: Throwable) {
            val msg = safeUserError("Could not apply all AI changes right now.", e)
            _statusBanner.value = msg
        } finally {
            _oneCommandApplying.value = false
        }
    }

    fun clearOneCommandState() {
        _oneCommandState.value = AiUiState.Idle
        _oneCommandAppliedSummary.value = null
    }

    // =========================================================================
    // SUPPORT, EXPORT, ADMIN & ACCOUNT DELETION
    // =========================================================================

    fun submitSupportRequest(subject: String, message: String, category: String) {
        viewModelScope.launch {
            val res = repository.submitSupportRequest(currentUserId, subject, message, category)
            _statusBanner.value = if (res.isSuccess) "Submitted to Fit Ness support." else "Submission failed."
        }
    }

    fun resolveSupportRequest(requestId: String) {
        viewModelScope.launch {
            val res = repository.resolveSupportRequest(requestId)
            _statusBanner.value = if (res.isSuccess) "Ticket marked resolved." else "Admin permission required."
        }
    }

    fun updateGlobalConfig(aiEnabled: Boolean, viewer3d: Boolean, bannerNote: String) {
        viewModelScope.launch {
            val res = repository.updateGlobalConfig(aiEnabled, viewer3d, bannerNote)
            _statusBanner.value = if (res.isSuccess) "App configuration updated." else "Admin update denied."
        }
    }

    fun buildExportJson(): String =
        repository.buildExportJson(profile.value, sessions.value, routines.value, dailyTasks.value)

    // =========================================================================
    // COMMUNITY PLAYER CHAT & LEADERBOARD ACTIONS
    // =========================================================================

    fun setCommunityChannel(channel: String) {
        if (channel in listOf("general", "workouts", "habits", "partners")) {
            _communityChannel.value = channel
        }
    }

    fun sendCommunityMessage(text: String) {
        val clean = text.trim()
        if (clean.isBlank()) return
        viewModelScope.launch {
            val p = profile.value
            val rank = RankSystem.rankForXp(p.totalXp).name
            val res = repository.sendCommunityMessage(
                userId = currentUserId,
                displayName = p.displayName,
                avatarKey = p.avatarKey,
                rankName = rank,
                channel = _communityChannel.value,
                text = clean
            )
            if (res.isFailure) {
                _statusBanner.value = safeUserError("Could not send message right now.", res.exceptionOrNull())
            }
        }
    }

    fun cheerCommunityMessage(messageId: String) {
        viewModelScope.launch {
            val res = repository.cheerCommunityMessage(messageId)
            if (res.isFailure) {
                _statusBanner.value = "Could not cheer message right now."
            }
        }
    }

    fun deleteCommunityMessage(messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteCommunityMessage(messageId)
            if (res.isSuccess) {
                _statusBanner.value = "Message deleted.${syncNote()}"
            }
        }
    }

    fun sendPlayerKudos(targetUserId: String, targetName: String) {
        if (targetUserId == currentUserId) {
            _statusBanner.value = "Send kudos to encourage fellow players!"
            return
        }
        viewModelScope.launch {
            val res = repository.sendLeaderboardKudos(targetUserId)
            _statusBanner.value = if (res.isSuccess) {
                "Sent kudos to $targetName!${syncNote()}"
            } else {
                safeUserError("Could not send kudos right now.", res.exceptionOrNull())
            }
        }
    }

    fun syncMyLeaderboardNow() {
        viewModelScope.launch {
            val p = profile.value
            val res = repository.syncLeaderboardEntry(
                userId = currentUserId,
                displayName = p.displayName,
                avatarKey = p.avatarKey,
                totalXp = p.totalXp,
                completedSessionsCount = p.completedSessionsCount
            )
            if (res.isSuccess) {
                _statusBanner.value = "Leaderboard rank synced!${syncNote()}"
            }
        }
    }

    fun deleteAccountData(onComplete: () -> Unit) {
        viewModelScope.launch {
            val res = repository.deleteUserAccountData(currentUserId)
            if (res.isSuccess) {
                onComplete()
            } else {
                _statusBanner.value = safeUserError("Could not delete account data right now.", res.exceptionOrNull())
            }
        }
    }
}
