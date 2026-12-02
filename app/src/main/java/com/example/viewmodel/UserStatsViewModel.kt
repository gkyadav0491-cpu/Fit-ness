package com.example.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.CompletedSession
import com.example.data.CompletedWorkoutRecord
import com.example.data.UserProfile
import com.example.data.UserStats
import com.example.data.UserStatsEngine
import com.example.data.WorkoutIntensity
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Sealed UI state for [UserStatsViewModel].
 */
sealed interface UserStatsUiState {
    data object Loading : UserStatsUiState

    data class Ready(
        val stats: UserStats,
        val recentWorkouts: List<CompletedWorkoutRecord> = emptyList(),
        val leveledUpTo: Int? = null
    ) : UserStatsUiState
}

/**
 * Dedicated ViewModel tracking player XP, RPG level, and fitness attributes
 * (Strength, Stamina, Agility) driven by completed workout intensity.
 */
class UserStatsViewModel(
    initialStats: UserStats = UserStats()
) : ViewModel() {

    private val _stats = MutableStateFlow(initialStats)
    val stats: StateFlow<UserStats> = _stats.asStateFlow()

    private val _uiState = MutableStateFlow<UserStatsUiState>(
        UserStatsUiState.Ready(stats = initialStats)
    )
    val uiState: StateFlow<UserStatsUiState> = _uiState.asStateFlow()

    /**
     * Records a completed workout with the given [intensity], updating XP, level,
     * Strength, Stamina, and Agility immediately.
     */
    fun recordCompletedWorkout(
        title: String,
        category: String,
        durationMin: Int,
        intensity: WorkoutIntensity,
        baseXpOverride: Int? = null
    ): CompletedWorkoutRecord {
        val record = UserStatsEngine.evaluateWorkout(
            title = title,
            category = category,
            durationMin = durationMin,
            intensity = intensity,
            baseXpOverride = baseXpOverride,
            recordId = UUID.randomUUID().toString()
        )

        val previousLevel = _stats.value.level
        val updatedStats = UserStatsEngine.applyWorkout(_stats.value, record)
        val levelUpTarget = if (updatedStats.level > previousLevel) updatedStats.level else null

        _stats.value = updatedStats
        _uiState.update { current ->
            val priorHistory = (current as? UserStatsUiState.Ready)?.recentWorkouts.orEmpty()
            UserStatsUiState.Ready(
                stats = updatedStats,
                recentWorkouts = (listOf(record) + priorHistory).take(20),
                leveledUpTo = levelUpTarget ?: (current as? UserStatsUiState.Ready)?.leveledUpTo
            )
        }
        return record
    }

    /**
     * Synchronizes [UserStats] from persisted [UserProfile] and [CompletedSession] history.
     * Detects genuine level-ups whenever synced level rises above the previous tracked level.
     */
    fun syncFromSessions(
        profile: UserProfile,
        sessions: List<CompletedSession>
    ) {
        val synced = UserStatsEngine.fromProfileAndSessions(profile, sessions)
        val previousLevel = _stats.value.level
        val hadWorkoutsBefore = _stats.value.totalWorkouts > 0 || _stats.value.totalXp > 0
        val levelUpTarget = if (hadWorkoutsBefore && synced.level > previousLevel) synced.level else null

        val mappedRecent = sessions.take(20).map { session ->
            val intensity = WorkoutIntensity.fromSession(session)
            UserStatsEngine.evaluateWorkout(
                title = session.title,
                category = session.category,
                durationMin = session.durationMin.coerceAtLeast(1),
                intensity = intensity,
                baseXpOverride = session.xpAwarded.takeIf { it > 0 },
                recordId = session.id
            )
        }

        _stats.value = synced
        _uiState.update { current ->
            val existingLevelUp = (current as? UserStatsUiState.Ready)?.leveledUpTo
            UserStatsUiState.Ready(
                stats = synced,
                recentWorkouts = mappedRecent,
                leveledUpTo = levelUpTarget ?: existingLevelUp
            )
        }
    }

    fun dismissLevelUpNotice() {
        _uiState.update { current ->
            if (current is UserStatsUiState.Ready) {
                current.copy(leveledUpTo = null)
            } else {
                current
            }
        }
    }

    fun resetStats() {
        val fresh = UserStats()
        _stats.value = fresh
        _uiState.value = UserStatsUiState.Ready(stats = fresh, recentWorkouts = emptyList())
    }
}
