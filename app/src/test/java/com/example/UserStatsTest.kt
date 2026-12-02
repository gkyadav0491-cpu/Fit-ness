package com.example

import com.example.data.CompletedSession
import com.example.data.UserProfile
import com.example.data.UserStats
import com.example.data.UserStatsEngine
import com.example.data.WorkoutIntensity
import com.example.viewmodel.UserStatsUiState
import com.example.viewmodel.UserStatsViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserStatsTest {

    @Test
    fun `level progression curve scales smoothly and handles multi-level jumps`() {
        val lv1 = UserStatsEngine.calculateLevelInfo(0)
        assertEquals(1, lv1.level)
        assertEquals(0, lv1.xpIntoCurrentLevel)
        assertEquals(150, lv1.xpForNextLevel)
        assertEquals(0f, lv1.progress, 0.001f)

        // Exactly 150 XP advances to Level 2 (needs 225 XP for Level 3)
        val lv2 = UserStatsEngine.calculateLevelInfo(150)
        assertEquals(2, lv2.level)
        assertEquals(0, lv2.xpIntoCurrentLevel)
        assertEquals(225, lv2.xpForNextLevel)

        // 150 + 225 + 100 = 475 XP -> Level 3 with 100/300 progress
        val lv3 = UserStatsEngine.calculateLevelInfo(475)
        assertEquals(3, lv3.level)
        assertEquals(100, lv3.xpIntoCurrentLevel)
        assertEquals(300, lv3.xpForNextLevel)
        assertEquals(100f / 300f, lv3.progress, 0.001f)
    }

    @Test
    fun `higher workout intensity awards strictly greater xp and attribute gains`() {
        val light = UserStatsEngine.evaluateWorkout("Push-Up Drill", "fitness", 20, WorkoutIntensity.LIGHT)
        val moderate = UserStatsEngine.evaluateWorkout("Push-Up Drill", "fitness", 20, WorkoutIntensity.MODERATE)
        val intense = UserStatsEngine.evaluateWorkout("Push-Up Drill", "fitness", 20, WorkoutIntensity.INTENSE)
        val extreme = UserStatsEngine.evaluateWorkout("Push-Up Drill", "fitness", 20, WorkoutIntensity.EXTREME)

        assertTrue(light.xpAwarded < moderate.xpAwarded)
        assertTrue(moderate.xpAwarded < intense.xpAwarded)
        assertTrue(intense.xpAwarded < extreme.xpAwarded)

        val lightTotal = light.strengthGain + light.staminaGain + light.agilityGain
        val moderateTotal = moderate.strengthGain + moderate.staminaGain + moderate.agilityGain
        val intenseTotal = intense.strengthGain + intense.staminaGain + intense.agilityGain
        val extremeTotal = extreme.strengthGain + extreme.staminaGain + extreme.agilityGain
        assertTrue(lightTotal < moderateTotal)
        assertTrue(moderateTotal < intenseTotal)
        assertTrue(intenseTotal < extremeTotal)
    }

    @Test
    fun `workout categories weight Strength, Stamina, and Agility appropriately`() {
        val strSession = UserStatsEngine.evaluateWorkout("Calisthenics Push Power", "fitness", 30, WorkoutIntensity.INTENSE)
        assertTrue(strSession.strengthGain > strSession.staminaGain)
        assertTrue(strSession.strengthGain > strSession.agilityGain)

        val staSession = UserStatsEngine.evaluateWorkout("Sprint Endurance Circuit", "endurance", 30, WorkoutIntensity.INTENSE)
        assertTrue(staSession.staminaGain > staSession.strengthGain)
        assertTrue(staSession.staminaGain > staSession.agilityGain)

        val agiSession = UserStatsEngine.evaluateWorkout("Martial Balance Flow", "yoga", 30, WorkoutIntensity.INTENSE)
        assertTrue(agiSession.agilityGain > agiSession.strengthGain)
        assertTrue(agiSession.agilityGain > agiSession.staminaGain)
    }

    @Test
    fun `UserStatsViewModel updates stats, detects level up, and syncs from persisted sessions`() {
        val vm = UserStatsViewModel()
        assertEquals(1, vm.stats.value.level)
        assertEquals(UserStats.BASE_ATTRIBUTE, vm.stats.value.strength)
        assertEquals(UserStats.BASE_ATTRIBUTE, vm.stats.value.stamina)
        assertEquals(UserStats.BASE_ATTRIBUTE, vm.stats.value.agility)

        // Log an intense strength workout -> stats rise
        val r1 = vm.recordCompletedWorkout("Shadow Strength", "fitness", 35, WorkoutIntensity.INTENSE)
        assertTrue(vm.stats.value.totalXp == r1.xpAwarded)
        assertEquals(UserStats.BASE_ATTRIBUTE + r1.strengthGain, vm.stats.value.strength)
        assertEquals("Strength", vm.stats.value.dominantAttribute)

        // Log an extreme workout to push past 150 XP -> Level 2+ triggered
        vm.recordCompletedWorkout("Monarch Limit Break", "endurance", 45, WorkoutIntensity.EXTREME)
        assertTrue(vm.stats.value.level >= 2)
        val ready = vm.uiState.value as UserStatsUiState.Ready
        assertNotNull(ready.leveledUpTo)
        assertEquals(2, ready.recentWorkouts.size)

        vm.dismissLevelUpNotice()
        assertNull((vm.uiState.value as UserStatsUiState.Ready).leveledUpTo)

        // Sync from persisted Firestore/local sessions
        val persistedSessions = listOf(
            CompletedSession(
                id = "s1",
                title = "Extreme Push Power",
                category = "fitness",
                durationMin = 40,
                xpAwarded = 140,
                notes = UserStatsEngine.formatIntensityNote(WorkoutIntensity.EXTREME)
            ),
            CompletedSession(
                id = "s2",
                title = "Agility Yoga Flow",
                category = "yoga",
                durationMin = 25,
                xpAwarded = 60,
                notes = UserStatsEngine.formatIntensityNote(WorkoutIntensity.MODERATE)
            )
        )
        vm.syncFromSessions(
            profile = UserProfile(userId = "u1", totalXp = 220),
            sessions = persistedSessions
        )
        assertEquals(220, vm.stats.value.totalXp)
        assertEquals(2, vm.stats.value.level)
        assertEquals(2, vm.stats.value.totalWorkouts)
        assertEquals(65, vm.stats.value.totalMinutes)
        assertTrue(vm.stats.value.strength > UserStats.BASE_ATTRIBUTE)
        assertTrue(vm.stats.value.stamina > UserStats.BASE_ATTRIBUTE)
        assertTrue(vm.stats.value.agility > UserStats.BASE_ATTRIBUTE)

        vm.resetStats()
        assertEquals(0, vm.stats.value.totalXp)
        assertEquals(1, vm.stats.value.level)
    }
}
