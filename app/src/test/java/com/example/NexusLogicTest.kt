package com.example

import com.example.data.CharacterCatalog
import com.example.data.CharacterProgress
import com.example.data.CompletedSession
import com.example.data.CustomRoutine
import com.example.data.DailyTask
import com.example.data.RankSystem
import com.example.data.TrainingCatalog
import com.example.data.TrainingCategory
import com.example.data.UserProfile
import com.example.data.computeAchievements
import com.example.i18n.stringsFor
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NexusLogicTest {

    @Test
    fun `rank system progresses cleanly from Seed to Monarch`() {
        assertEquals("Seed", RankSystem.rankForXp(0).name)
        assertEquals("Explorer", RankSystem.rankForXp(150).name)
        assertEquals("Apprentice", RankSystem.rankForXp(350).name)
        assertEquals("Adept", RankSystem.rankForXp(650).name)
        assertEquals("Elite", RankSystem.rankForXp(1050).name)
        assertEquals("Master", RankSystem.rankForXp(1550).name)
        assertEquals("Legend", RankSystem.rankForXp(2200).name)
        assertEquals("Monarch", RankSystem.rankForXp(3000).name)
        assertEquals(1f, RankSystem.progressToNext(3500), 0.001f)
    }

    @Test
    fun `training catalog contains all four categories and core sessions`() {
        val titles = TrainingCatalog.sessions.map { it.title }
        assertTrue("Mobility Flow" in titles)
        assertTrue("Bodyweight Basics" in titles)
        assertTrue("Core Control" in titles)
        assertTrue("Reset & Restore" in titles)
        assertTrue("Balance Practice" in titles)
        assertTrue("Breath & Focus" in titles)

        TrainingCategory.entries.forEach { cat ->
            assertTrue(
                "Missing category ${cat.key}",
                TrainingCatalog.sessions.any { it.category == cat }
            )
        }
    }

    @Test
    fun `anime characters have 5 evolution stages and valid starters`() {
        assertTrue(CharacterCatalog.characters.size >= 6)
        val starters = CharacterCatalog.characters.filter { it.unlockXp == 0 }
        assertTrue(starters.isNotEmpty())
        CharacterCatalog.characters.forEach { ch ->
            assertEquals(5, ch.evolutionStages.size)
            assertEquals("Awakening", ch.evolutionStages.first().name)
            assertEquals("Legendary", ch.evolutionStages.last().name)
        }
    }

    @Test
    fun `hindi and english translations switch cleanly`() {
        val en = stringsFor("en")
        val hi = stringsFor("hi")
        assertNotEquals(en.navDashboard, hi.navDashboard)
        assertNotEquals(en.aiCoachTitle, hi.aiCoachTitle)
        assertNotEquals(en.dailyTasks, hi.dailyTasks)
    }

    @Test
    fun `achievements unlock properly including honoring rest day`() {
        val profile = UserProfile(totalXp = 160, dailyCheckIn = "rest")
        val sessions = listOf(CompletedSession(title = "Mobility Flow", category = "yoga", durationMin = 12, xpAwarded = 45))
        val routines = listOf(CustomRoutine(title = "Starter"))
        val tasks = listOf(
            DailyTask(title = "T1", status = "completed"),
            DailyTask(title = "T2", status = "completed"),
            DailyTask(title = "T3", status = "completed")
        )
        val chars = listOf(CharacterProgress(characterKey = "kuro", unlocked = true, evolutionStage = 2, selected = true))

        val badges = computeAchievements(profile, sessions, routines, tasks, chars)
        assertTrue(badges.first { it.id == "first_spark" }.unlocked)
        assertTrue(badges.first { it.id == "rest_honored" }.unlocked)
        assertTrue(badges.first { it.id == "routine_architect" }.unlocked)
        assertTrue(badges.first { it.id == "steady_tasks" }.unlocked)
        assertTrue(badges.first { it.id == "companion_awakened" }.unlocked)
        assertTrue(badges.first { it.id == "explorer_rank" }.unlocked)
        assertFalse(badges.first { it.id == "five_sessions" }.unlocked)
    }

    @Test
    fun `template catalog includes 20 unique anime franchise worlds with zero duplicates, life dossiers, 11 exercises, 3d previews, and paired diets`() {
        val templates = com.example.data.AnimeTemplateCatalog.templates
        assertEquals(20, templates.size)
        assertEquals(20, templates.map { it.id }.toSet().size)
        assertEquals(20, templates.map { it.franchiseName }.toSet().size)
        assertTrue("Every one of the 20 worlds must have a real FIT NESS poster drawable", templates.all { it.posterRes != 0 })
        assertEquals("Every one of the 20 worlds must have its own distinct poster drawable", 20, templates.map { it.posterRes }.toSet().size)
        assertEquals(6, com.example.data.PlayerAvatarCatalog.avatars.size)

        val jinwoo = com.example.data.AnimeTemplateCatalog.byId("jinwoo_protocol")
        val gojo = com.example.data.AnimeTemplateCatalog.byId("limitless_balance")
        val saitama = com.example.data.AnimeTemplateCatalog.byId("hero_steady")
        val goku = com.example.data.AnimeTemplateCatalog.byId("anime_goku_ki")
        val naruto = com.example.data.AnimeTemplateCatalog.byId("anime_naruto_chakra")
        val aot = com.example.data.AnimeTemplateCatalog.byId("anime_levi_scout")
        val luffy = com.example.data.AnimeTemplateCatalog.byId("anime_luffy_pirate")
        val dandadan = com.example.data.AnimeTemplateCatalog.byId("anime_dandadan_okarun")

        assertEquals("Solo Leveling", jinwoo.franchiseName)
        assertEquals("Sung Jin-Woo", jinwoo.heroCharacterName)
        assertTrue(jinwoo.relatedCharacters.isNotEmpty())
        assertEquals("Jujutsu Kaisen", gojo.franchiseName)
        assertEquals("Satoru Gojo", gojo.heroCharacterName)
        assertEquals("One Punch Man", saitama.franchiseName)
        assertEquals("Dragon Ball", goku.franchiseName)
        assertEquals("Naruto", naruto.franchiseName)
        assertEquals("Attack on Titan", aot.franchiseName)
        assertEquals("Eren Yeager", aot.heroCharacterName)
        assertEquals("One Piece", luffy.franchiseName)
        assertEquals("Dandadan", dandadan.franchiseName)
        assertEquals("Okarun", dandadan.heroCharacterName)

        // Legacy template IDs gracefully resolve to their franchise world without losing user data
        assertEquals("jinwoo_protocol", com.example.data.AnimeTemplateCatalog.byId("anime_ashborn_monarch").id)
        assertEquals("limitless_balance", com.example.data.AnimeTemplateCatalog.byId("toji_restriction").id)
        assertEquals("anime_dandadan_okarun", com.example.data.AnimeTemplateCatalog.byId("anime_mob_psychic").id)

        val valid3dIds = com.example.data.Exercise3DCatalog.exercises.map { it.id }.toSet()
        templates.forEach { tpl ->
            assertEquals("Template ${tpl.id} must have 7 days", 7, tpl.weeklySchedule.size)
            assertTrue("Template ${tpl.id} must include at least one rest day", tpl.weeklySchedule.any { it.restDay })
            val pairedDiet = com.example.data.DietCatalog.byId(tpl.pairedDietId)
            assertEquals(tpl.pairedDietId, pairedDiet.id)
            assertTrue(pairedDiet.meals.size >= 4)
            val dossier = tpl.lifeDossier
            assertTrue("Dossier chapters missing for ${tpl.id}", dossier.chapters.size >= 3)
            assertTrue("Dossier timeline missing for ${tpl.id}", dossier.dailyTimeline.size >= 4)
            assertTrue("Dossier life lessons missing for ${tpl.id}", dossier.lifeLessons.size >= 3)
            assertTrue("Dossier life habits missing for ${tpl.id}", dossier.lifeHabits.size >= 3)
            val protocolDossier = com.example.data.AnimeProtocolEnrichment.dossierFor(tpl)
            assertTrue("Template ${tpl.id} must have at least 10 exercises", protocolDossier.exercises.size >= 10)
            protocolDossier.exercises.forEach { ex ->
                assertTrue(
                    "Exercise ${ex.id} in ${tpl.id} must map to a valid 3D model",
                    ex.mapped3dExerciseId != null && ex.mapped3dExerciseId in valid3dIds
                )
            }
            // Each of the 20 franchises has its own distinctive visual theme
            val visual = com.example.ui.theme.templateVisualThemeFor(tpl.id)
            assertEquals(tpl.franchiseName, visual.franchiseName)
        }
    }

    @Test
    fun `exercise 3d catalog provides 20 articulated models including 15 exercises and 5 yoga poses with finite joint math`() {
        val exercises = com.example.data.Exercise3DCatalog.exercises
        assertEquals(20, exercises.size)
        assertEquals(20, exercises.map { it.id }.toSet().size)
        assertTrue(com.example.data.Exercise3DCatalog.yogaPoses.size >= 5)
        assertTrue(com.example.data.Exercise3DCatalog.fitnessExercises.size >= 13)
        val ids = exercises.map { it.id }.toSet()
        assertTrue("pike_pushups" in ids)
        assertTrue("dips" in ids)
        assertTrue("burpees" in ids)
        assertTrue("pullups_rows" in ids)
        assertTrue("core_vups" in ids)
        assertTrue("warrior_two_yoga" in ids)
        assertTrue("downward_dog_yoga" in ids)
        assertTrue("cobra_stretch_yoga" in ids)
        assertTrue("tree_balance_yoga" in ids)
        assertTrue("chair_breath_yoga" in ids)
        val phases = listOf(0f, 0.25f, 0.5f, 0.75f, 1f)
        exercises.forEach { ex ->
            assertTrue("Exercise ${ex.id} must have form cues", ex.formCues.size >= 3)
            phases.forEach { p ->
                val pose = ex.poseAt(p)
                val joints = listOf(
                    pose.head, pose.neck, pose.shoulderL, pose.shoulderR,
                    pose.elbowL, pose.elbowR, pose.wristL, pose.wristR,
                    pose.chest, pose.pelvis, pose.hipL, pose.hipR,
                    pose.kneeL, pose.kneeR, pose.ankleL, pose.ankleR
                )
                joints.forEach { j ->
                    assertTrue(
                        "Non-finite coordinate in ${ex.id} at phase $p",
                        j.x.isFinite() && j.y.isFinite() && j.z.isFinite()
                    )
                }
            }
        }
    }

    @Test
    fun `desktop layout modes, navigation routes, and signature palette match specification`() {
        assertEquals(com.example.data.DisplayLayoutMode.AUTO, com.example.data.DisplayLayoutMode.fromKey("auto"))
        assertEquals(com.example.data.DisplayLayoutMode.DESKTOP, com.example.data.DisplayLayoutMode.fromKey("desktop"))
        assertEquals(com.example.data.DisplayLayoutMode.MOBILE, com.example.data.DisplayLayoutMode.fromKey("mobile"))
        assertEquals("templates_diet/1?dietId=monarch_fuel", com.example.navigation.AppDestination.TemplatesAndDiet.createRoute(1, "monarch_fuel"))
        assertEquals("template_detail/toji_restriction", com.example.navigation.AppDestination.TemplateDetail.createRoute("toji_restriction"))
        assertEquals("community/0", com.example.navigation.AppDestination.Community.createRoute(0))
        assertEquals("community/1", com.example.navigation.AppDestination.Community.createRoute(1))
        assertEquals("exercise_3d/squats", com.example.navigation.AppDestination.Exercise3D.createRoute("squats"))
        assertEquals(0xFFF8FAFC.toInt(), com.example.ui.theme.NexusPalette.Cream.value.shr(32).toInt())
        assertEquals(0xFF0F172A.toInt(), com.example.ui.theme.NexusPalette.Ink.value.shr(32).toInt())
        assertEquals(0xFFEF493C.toInt(), com.example.ui.theme.NexusPalette.HotRed.value.shr(32).toInt())
        assertEquals(0xFFDC2626.toInt(), com.example.ui.theme.NexusPalette.DeepRed.value.shr(32).toInt())
        assertEquals(0xFFFFFFFF.toInt(), com.example.ui.theme.NexusPalette.OffWhite.value.shr(32).toInt())
        assertEquals(0xFF1E293B.toInt(), com.example.ui.theme.NexusPalette.DarkLoam.value.shr(32).toInt())
        val jinwoo = com.example.data.AnimeTemplateCatalog.byId("jinwoo_protocol")
        val dossier = com.example.data.AnimeProtocolEnrichment.dossierFor(jinwoo)
        assertTrue("Expected at least 10 protocol exercises", dossier.exercises.size >= 10)
        assertTrue("Expected Home vs Gym variation", dossier.exercises.any { it.homeName != it.gymName })
    }

    @Test
    fun `gpu capability detector and 3d viewer fallback resolution work reliably`() {
        val highEnd = com.example.ui.components.GpuCapabilityDetector.classify(
            glEsVersion = 0x30002,
            isLowRamDevice = false
        )
        assertEquals(com.example.ui.components.GpuTier.HIGH_3D_READY, highEnd.tier)
        assertTrue(highEnd.supportsHighEnd3D)
        assertEquals(3, highEnd.glEsMajor)

        val oldGpu = com.example.ui.components.GpuCapabilityDetector.classify(
            glEsVersion = 0x20000,
            isLowRamDevice = false
        )
        assertEquals(com.example.ui.components.GpuTier.LOW_END_2D_FALLBACK, oldGpu.tier)
        assertFalse(oldGpu.supportsHighEnd3D)

        val lowRam = com.example.ui.components.GpuCapabilityDetector.classify(
            glEsVersion = 0x30001,
            isLowRamDevice = true
        )
        assertEquals(com.example.ui.components.GpuTier.LOW_END_2D_FALLBACK, lowRam.tier)
        assertFalse(lowRam.supportsHighEnd3D)

        assertTrue(
            com.example.ui.components.resolveUse3D(
                mode = com.example.ui.components.ViewerRenderMode.AUTO,
                gpuProfile = highEnd,
                reducedMotion = false,
                allow3dViewer = true
            )
        )
        assertFalse(
            com.example.ui.components.resolveUse3D(
                mode = com.example.ui.components.ViewerRenderMode.AUTO,
                gpuProfile = oldGpu,
                reducedMotion = false,
                allow3dViewer = true
            )
        )
        assertFalse(
            com.example.ui.components.resolveUse3D(
                mode = com.example.ui.components.ViewerRenderMode.AUTO,
                gpuProfile = highEnd,
                reducedMotion = true,
                allow3dViewer = true
            )
        )
        assertFalse(
            com.example.ui.components.resolveUse3D(
                mode = com.example.ui.components.ViewerRenderMode.FORCE_2D_LITE,
                gpuProfile = highEnd,
                reducedMotion = false,
                allow3dViewer = true
            )
        )
        assertTrue(
            com.example.ui.components.resolveUse3D(
                mode = com.example.ui.components.ViewerRenderMode.FORCE_3D,
                gpuProfile = oldGpu,
                reducedMotion = true,
                allow3dViewer = true
            )
        )
        assertFalse(
            com.example.ui.components.resolveUse3D(
                mode = com.example.ui.components.ViewerRenderMode.FORCE_3D,
                gpuProfile = highEnd,
                reducedMotion = false,
                allow3dViewer = false
            )
        )
    }

    @Test
    fun `workout analytics engine computes weekly volume and progressive strength gains`() {
        val now = 1_764_345_600_000L // deterministic fixed epoch ms
        val weekMs = 7L * 86_400_000L

        val empty = com.example.data.WorkoutAnalyticsEngine.compute(
            sessions = emptyList(),
            weeksCount = 6,
            nowMillis = now
        )
        assertFalse(empty.hasData)
        assertEquals(6, empty.weeklyVolume.size)
        assertEquals(6, empty.strengthProgression.size)
        assertEquals(0, empty.currentWeekMinutes)
        assertEquals(0f, empty.currentStrengthIndex, 0.001f)

        val sessions = listOf(
            CompletedSession(
                id = "s_old",
                title = "Foundations",
                category = "fitness",
                durationMin = 20,
                xpAwarded = 40,
                completedAt = com.google.firebase.Timestamp(java.util.Date(now - 8 * weekMs))
            ),
            CompletedSession(
                id = "s_w2",
                title = "Core Strength",
                category = "fitness",
                durationMin = 30,
                xpAwarded = 60,
                completedAt = com.google.firebase.Timestamp(java.util.Date(now - 2 * weekMs))
            ),
            CompletedSession(
                id = "s_now_1",
                title = "Mobility Flow",
                category = "yoga",
                durationMin = 15,
                xpAwarded = 35,
                completedAt = com.google.firebase.Timestamp(java.util.Date(now))
            ),
            CompletedSession(
                id = "s_now_pending",
                title = "Upper Push",
                category = "fitness",
                durationMin = 25,
                xpAwarded = 55,
                completedAt = null // optimistic local session
            )
        )

        val summary = com.example.data.WorkoutAnalyticsEngine.compute(
            sessions = sessions,
            weeksCount = 6,
            nowMillis = now
        )
        assertTrue(summary.hasData)
        assertEquals(6, summary.weeklyVolume.size)
        assertEquals(40, summary.currentWeekMinutes)
        assertEquals(90, summary.totalMinutesAllTime)
        assertEquals(40, summary.peakWeekMinutes)
        assertEquals(2, summary.activeWeeksCount)
        assertTrue(summary.currentStrengthIndex > 0f)
        assertTrue(summary.windowStrengthGain > 0f)
        assertTrue(summary.strengthGainPercent > 0)
        // Strength progression must be monotonically non-decreasing across weeks
        for (i in 1 until summary.strengthProgression.size) {
            assertTrue(
                summary.strengthProgression[i].strengthIndex >= summary.strengthProgression[i - 1].strengthIndex
            )
        }
    }

    @Test
    fun `daily streak engine calculates consecutive streaks, milestones, and 7-day cadence`() {
        val now = 1_764_345_600_000L
        val dayMs = 86_400_000L

        // Empty sessions -> 0 streak, milestone 3
        val emptyStreak = com.example.data.WorkoutAnalyticsEngine.computeDailyStreak(
            sessions = emptyList(),
            nowMillis = now
        )
        assertEquals(0, emptyStreak.currentStreakDays)
        assertEquals(0, emptyStreak.longestStreakDays)
        assertFalse(emptyStreak.trainedToday)
        assertEquals(3, emptyStreak.nextMilestoneDays)
        assertEquals(7, emptyStreak.last7Days.size)

        // 3 consecutive days ending yesterday -> streak preserved at 3, becomes 4 when completing today
        val priorSessions = listOf(
            CompletedSession(
                id = "d1",
                completedAt = com.google.firebase.Timestamp(java.util.Date(now - 1 * dayMs))
            ),
            CompletedSession(
                id = "d2",
                completedAt = com.google.firebase.Timestamp(java.util.Date(now - 2 * dayMs))
            ),
            CompletedSession(
                id = "d3",
                completedAt = com.google.firebase.Timestamp(java.util.Date(now - 3 * dayMs))
            )
        )
        val beforeToday = com.example.data.WorkoutAnalyticsEngine.computeDailyStreak(
            sessions = priorSessions,
            nowMillis = now,
            includeTodaySession = false
        )
        assertEquals(3, beforeToday.currentStreakDays)
        assertEquals(3, beforeToday.longestStreakDays)
        assertFalse(beforeToday.trainedToday)
        assertEquals(7, beforeToday.nextMilestoneDays)

        val afterCompletingToday = com.example.data.WorkoutAnalyticsEngine.computeDailyStreak(
            sessions = priorSessions,
            nowMillis = now,
            includeTodaySession = true
        )
        assertEquals(4, afterCompletingToday.currentStreakDays)
        assertEquals(4, afterCompletingToday.longestStreakDays)
        assertTrue(afterCompletingToday.trainedToday)
        assertTrue(afterCompletingToday.last7Days.last().active)
        assertTrue(afterCompletingToday.last7Days.last().isToday)
        assertEquals(7, afterCompletingToday.nextMilestoneDays)
    }

    @Test
    fun `daily quest parser encodes, decodes tiers, maps 3d exercises, and summarizes board xp`() {
        val encoded = com.example.data.DailyQuestParser.formatQuestDescription(
            tier = "gold",
            objectiveLine = "Do 20 controlled bodyweight squats",
            tip = "Keep chest tall and heels grounded"
        )
        assertTrue(encoded.startsWith("[QUEST|GOLD]"))
        assertTrue(encoded.length <= 300)

        val longEncoded = com.example.data.DailyQuestParser.formatQuestDescription(
            tier = "silver",
            objectiveLine = "A".repeat(250),
            tip = "B".repeat(250)
        )
        assertEquals(300, longEncoded.length)

        val squatQuest = DailyTask(
            id = "q1",
            title = "Iron Squat Mini-Challenge",
            description = encoded,
            category = "fitness",
            estimatedMin = 4,
            xpReward = 50,
            status = "pending",
            dateKey = "2026-11-28"
        )
        val meta = com.example.data.DailyQuestParser.parseQuestMeta(squatQuest)
        assertTrue(meta.isAiQuest)
        assertEquals("GOLD", meta.tier)
        assertEquals("Do 20 controlled bodyweight squats", meta.objectiveLine)
        assertEquals("Keep chest tall and heels grounded", meta.tip)
        assertEquals("squats", meta.mapped3dExerciseId)

        assertEquals("plank", com.example.data.DailyQuestParser.infer3dExerciseId("Hold a 30s forearm plank"))
        assertEquals("pushups", com.example.data.DailyQuestParser.infer3dExerciseId("10 incline push-ups"))
        assertEquals("lunges", com.example.data.DailyQuestParser.infer3dExerciseId("12 alternating reverse lunges"))

        val completedQuest = DailyTask(
            id = "q2",
            title = "Breath Reset",
            description = com.example.data.DailyQuestParser.formatQuestDescription("BRONZE", "Take 10 slow breaths", "Relax shoulders"),
            category = "recovery",
            estimatedMin = 2,
            xpReward = 35,
            status = "completed",
            dateKey = "2026-11-28"
        )
        val skippedQuest = DailyTask(
            id = "q3",
            title = "Yesterday Task",
            description = "Old note",
            category = "wellness",
            estimatedMin = 5,
            xpReward = 25,
            status = "skipped",
            dateKey = "2026-11-27"
        )

        val todayOnly = com.example.data.DailyQuestParser.filterTodayQuests(
            tasks = listOf(squatQuest, completedQuest, skippedQuest),
            todayDateKey = "2026-11-28"
        )
        assertEquals(2, todayOnly.size)

        val summary = com.example.data.DailyQuestParser.summarizeBoard(todayOnly)
        assertEquals(2, summary.totalCount)
        assertEquals(1, summary.completedCount)
        assertEquals(1, summary.pendingCount)
        assertEquals(35, summary.earnedXpToday)
        assertEquals(85, summary.potentialXpToday)
        assertFalse(summary.allCleared)

        val allClearedSummary = com.example.data.DailyQuestParser.summarizeBoard(
            listOf(squatQuest.copy(status = "completed"), completedQuest)
        )
        assertTrue(allClearedSummary.allCleared)
        assertEquals(85, allClearedSummary.earnedXpToday)
    }

    @Test
    fun `body metrics engine calculates bmi, wellness bands, weight deltas, and weekly goal progress`() {
        assertEquals(22.9, com.example.data.BodyMetricsEngine.computeBmi(70.0, 175.0), 0.05)
        assertEquals(0.0, com.example.data.BodyMetricsEngine.computeBmi(10.0, 175.0), 0.001)
        assertEquals(0.0, com.example.data.BodyMetricsEngine.computeBmi(70.0, 50.0), 0.001)

        assertEquals("Below 18.5", com.example.data.BodyMetricsEngine.classifyBmi(17.8).label)
        assertEquals("Balanced Range", com.example.data.BodyMetricsEngine.classifyBmi(22.4).label)
        assertEquals("Elevated Range", com.example.data.BodyMetricsEngine.classifyBmi(27.1).label)
        assertEquals("Higher Range", com.example.data.BodyMetricsEngine.classifyBmi(31.5).label)

        val entries = listOf(
            com.example.data.BodyMetricEntry(
                id = "b2",
                weightKg = 71.2,
                heightCm = 175.0,
                bmi = 23.2,
                dateKey = "2026-11-28",
                recordedAt = com.google.firebase.Timestamp(java.util.Date(1_764_345_600_000L))
            ),
            com.example.data.BodyMetricEntry(
                id = "b1",
                weightKg = 73.0,
                heightCm = 175.0,
                bmi = 23.8,
                dateKey = "2026-11-14",
                recordedAt = com.google.firebase.Timestamp(java.util.Date(1_763_136_000_000L))
            )
        )

        val summary = com.example.data.BodyMetricsEngine.buildSummary(
            entries = entries,
            targetWeightKg = 70.0,
            currentWeekSessions = 3,
            weeklySessionsGoal = 4
        )
        assertEquals(2, summary.points.size)
        // Must be sorted chronologically (b1 first, b2 second)
        assertEquals("Nov 14", summary.points[0].shortLabel)
        assertEquals("Nov 28", summary.points[1].shortLabel)
        assertEquals(71.2, summary.latestWeightKg ?: 0.0, 0.05)
        assertEquals(23.2, summary.latestBmi ?: 0.0, 0.05)
        assertEquals(-1.8, summary.weightDeltaKg ?: 0.0, 0.05)
        assertEquals(1.2, summary.distanceToTargetKg ?: 0.0, 0.05)
        assertEquals(0.75f, summary.weeklyGoalProgress, 0.001f)
        assertEquals("Build Strength", com.example.data.BodyMetricsEngine.goalLabelFor("build_strength"))
    }

    @Test
    fun `anime journey engine evolves hero stage from cumulative workout activity and xp`() {
        val starter = com.example.data.AnimeJourneyEngine.evaluate(
            profile = UserProfile(userId = "u1", totalXp = 0, selectedCharacterId = "kuro"),
            sessions = emptyList()
        )
        assertEquals(1, starter.currentStage)
        assertEquals("Awakening", starter.currentTier.name)
        assertEquals(1, starter.rpgLevel)
        assertEquals(150, starter.xpToNextStage)
        assertEquals(30, starter.minutesToNextStage)

        // Cumulative workout minutes (95 min) should unlock Stage 3 even before 420 XP
        val now = 1_764_345_600_000L
        val midSessions = listOf(
            CompletedSession(id = "s1", title = "Strength A", category = "fitness", durationMin = 35, xpAwarded = 55),
            CompletedSession(id = "s2", title = "Strength B", category = "fitness", durationMin = 35, xpAwarded = 55),
            CompletedSession(id = "s3", title = "Mobility Flow", category = "yoga", durationMin = 25, xpAwarded = 45)
        )
        val midJourney = com.example.data.AnimeJourneyEngine.evaluate(
            profile = UserProfile(userId = "u1", totalXp = 210, selectedCharacterId = "hana"),
            sessions = midSessions,
            nowMillis = now
        )
        assertEquals(3, midJourney.currentStage)
        assertEquals("Advanced", midJourney.currentTier.name)
        assertEquals(95, midJourney.totalWorkoutMinutes)
        assertEquals("Crimson Vanguard Aura", midJourney.dominantAuraName)
        assertEquals(2, midJourney.rpgLevel)
        assertEquals(90, midJourney.xpInCurrentLevel)
        val strPillar = midJourney.statPillars.first { it.code == "STR" }
        assertEquals(70, strPillar.minutes)
        assertEquals(2, strPillar.sessions)

        // High XP unlocks Legendary Stage 5 with max progress
        val legend = com.example.data.AnimeJourneyEngine.evaluate(
            profile = UserProfile(userId = "u1", totalXp = 1350, selectedCharacterId = "raijin"),
            sessions = midSessions,
            nowMillis = now
        )
        assertEquals(5, legend.currentStage)
        assertEquals("Legendary", legend.currentTier.name)
        assertEquals(null, legend.nextTier)
        assertEquals(1f, legend.stageProgress, 0.001f)
    }

    @Test
    fun `daily check-in dates merge cleanly with workout sessions and escalate flame tiers`() {
        val dayMs = 86_400_000L
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US)
        val todayMs = 1_764_432_000_000L // 2026-11-29
        val todayKey = fmt.format(java.util.Date(todayMs))
        val dayMinus1Key = fmt.format(java.util.Date(todayMs - dayMs))
        val dayMinus2Key = fmt.format(java.util.Date(todayMs - 2 * dayMs))

        // Workout 2 days ago + check-in yesterday + BOTH workout & check-in today = 3-day streak (no double count!)
        val sessions = listOf(
            CompletedSession(
                id = "w1",
                title = "Core Basics",
                category = "fitness",
                durationMin = 15,
                xpAwarded = 50,
                completedAt = com.google.firebase.Timestamp(java.util.Date(todayMs - 2 * dayMs))
            ),
            CompletedSession(
                id = "w2",
                title = "Morning Mobility",
                category = "yoga",
                durationMin = 12,
                xpAwarded = 45,
                completedAt = com.google.firebase.Timestamp(java.util.Date(todayMs))
            )
        )

        val merged = com.example.data.WorkoutAnalyticsEngine.computeDailyStreak(
            sessions = sessions,
            nowMillis = todayMs,
            checkInDateKeys = listOf(dayMinus2Key, dayMinus1Key, todayKey),
            lastCheckInDateKey = todayKey
        )

        assertEquals(3, merged.currentStreakDays)
        assertEquals(3, merged.longestStreakDays)
        assertTrue(merged.trainedToday)
        assertTrue(merged.checkedInToday)
        assertTrue(merged.workoutLoggedToday)
        assertEquals(com.example.data.StreakFlameTier.BLAZING, merged.flameTier)
        assertEquals(7, merged.nextMilestoneDays)

        assertEquals(com.example.data.StreakFlameTier.EMBER, com.example.data.WorkoutAnalyticsEngine.flameTierForStreak(0, false))
        assertEquals(com.example.data.StreakFlameTier.IGNITED, com.example.data.WorkoutAnalyticsEngine.flameTierForStreak(1, true))
        assertEquals(com.example.data.StreakFlameTier.INFERNO, com.example.data.WorkoutAnalyticsEngine.flameTierForStreak(8, true))
        assertEquals(com.example.data.StreakFlameTier.CELESTIAL, com.example.data.WorkoutAnalyticsEngine.flameTierForStreak(15, true))
    }

    @Test
    fun `daily timetable engine builds chronological timeline, flags in-progress slot, auto-focuses, and classifies battery tiers`() {
        // Battery color tier boundaries: >50% green, 20-50% yellow, <20% red
        assertEquals(com.example.data.BatteryLevelTier.HEALTHY, com.example.data.classifyBatteryTier(100))
        assertEquals(com.example.data.BatteryLevelTier.HEALTHY, com.example.data.classifyBatteryTier(51))
        assertEquals(com.example.data.BatteryLevelTier.CAUTION, com.example.data.classifyBatteryTier(50))
        assertEquals(com.example.data.BatteryLevelTier.CAUTION, com.example.data.classifyBatteryTier(20))
        assertEquals(com.example.data.BatteryLevelTier.LOW, com.example.data.classifyBatteryTier(19))
        assertEquals(com.example.data.BatteryLevelTier.LOW, com.example.data.classifyBatteryTier(0))

        // Time tag encoding, parsing & 12h formatting
        val encoded = com.example.data.DailyTimetableEngine.encodeTimeTag(
            startMinute = 14 * 60 + 15,
            endMinute = 15 * 60,
            note = "Strength Circuit"
        )
        assertEquals("[TIME|14:15-15:00] Strength Circuit", encoded)
        val (range, note) = com.example.data.DailyTimetableEngine.parseTimeTag(encoded)
        assertEquals(14 * 60 + 15, range?.first)
        assertEquals(15 * 60, range?.second)
        assertEquals("Strength Circuit", note)
        assertEquals("02:15 PM", com.example.data.DailyTimetableEngine.formatMinuteOfDay(14 * 60 + 15))
        assertEquals("12:00 AM", com.example.data.DailyTimetableEngine.formatMinuteOfDay(0))

        // Build chronological timeline at 14:30 (inside the 14:15-15:00 Strength Circuit block)
        val todayKey = "2026-11-29"
        val profile = UserProfile(
            userId = "u1",
            dailyCheckIn = "steady",
            lastCheckInDateKey = todayKey,
            checkInDates = listOf(todayKey)
        )
        val weekly = listOf(
            com.example.data.WeeklyPlanItem(
                id = "wp1",
                dayOfWeek = "SUN",
                title = "Morning Core Flow",
                category = "yoga",
                durationMin = 25,
                completed = false
            )
        )
        val tasks = listOf(
            DailyTask(
                id = "t1",
                title = "Afternoon Strength Circuit",
                description = encoded,
                category = "fitness",
                estimatedMin = 45,
                xpReward = 40,
                status = "pending",
                dateKey = todayKey
            )
        )
        val entries = com.example.data.DailyTimetableEngine.buildTodayTimeline(
            weeklyPlan = weekly,
            dailyTasks = tasks,
            profile = profile,
            todayDayOfWeek = "SUN",
            todayDateKey = todayKey,
            currentMinuteOfDay = 14 * 60 + 30
        )

        // Sorted strictly chronologically
        for (i in 1 until entries.size) {
            assertTrue(entries[i].startMinuteOfDay >= entries[i - 1].startMinuteOfDay)
        }

        // Check-in anchor is marked COMPLETED
        val checkIn = entries.first { it.sourceType == com.example.data.TimetableSourceType.DAILY_CHECK_IN }
        assertTrue(checkIn.completed)
        assertEquals(com.example.data.TimetableSlotStatus.COMPLETED, checkIn.status)

        // Active 14:15-15:00 slot is highlighted as IN_PROGRESS and targeted by auto-focus
        val activeIdx = com.example.data.DailyTimetableEngine.findAutoFocusIndex(entries, 14 * 60 + 30)
        assertEquals("Afternoon Strength Circuit", entries[activeIdx].title)
        assertEquals(com.example.data.TimetableSlotStatus.IN_PROGRESS, entries[activeIdx].status)
    }

    @Test
    fun `standalone repository operates without Firebase initialization`() = runTest {
        val repo = com.example.data.NexusRepository(db = null, auth = null)
        assertFalse(repo.isCloudBacked)

        assertTrue(repo.ensureProfileInitialized("local_user", "Athlete").isSuccess)
        val profile = repo.observeProfile("local_user").first()
        assertTrue(profile != null && profile.onboardingDone)
        assertEquals("Athlete", profile?.displayName)

        assertTrue(repo.updateProfileFields("local_user", mapOf("displayName" to "Jinwoo", "darkMode" to false)).isSuccess)
        val updated = repo.observeProfile("local_user").first()
        assertEquals("Jinwoo", updated?.displayName)
        assertEquals(false, updated?.darkMode)

        val xpAfterSession = repo.logCompletedSession(
            userId = "local_user",
            title = "Shadow Sprint",
            category = "fitness",
            durationMin = 20,
            xpAwarded = 60,
            notes = "Solid pace",
            currentTotalXp = 0,
            currentCompletedCount = 0
        )
        assertEquals(60, xpAfterSession.getOrNull())
        assertEquals(1, repo.observeSessions("local_user").first().size)
        assertEquals(1, repo.observeProgress("local_user").first().size)

        assertTrue(repo.addDailyTask("local_user", "Hydrate", "Drink water", "wellness", 5, 25, "2026-11-30").isSuccess)
        val tasks = repo.observeDailyTasks("local_user").first()
        assertEquals(1, tasks.size)
        assertEquals(85, repo.updateTaskStatus("local_user", tasks.first(), "completed", 60).getOrNull())
    }

    @Test
    fun `chat history sanitizer produces strictly alternating user and model pairs`() {
        val messyHistory = listOf(
            com.example.data.ChatTurn(isUser = false, text = "Orphan model message"),
            com.example.data.ChatTurn(isUser = true, text = "Failed prompt 1"),
            com.example.data.ChatTurn(isUser = true, text = "Retried prompt 1"),
            com.example.data.ChatTurn(isUser = false, text = "Helpful reply 1"),
            com.example.data.ChatTurn(isUser = false, text = "Duplicate model turn"),
            com.example.data.ChatTurn(isUser = true, text = "   "),
            com.example.data.ChatTurn(isUser = true, text = "Prompt 2"),
            com.example.data.ChatTurn(isUser = false, text = "Reply 2"),
            com.example.data.ChatTurn(isUser = true, text = "Dangling failed prompt 3")
        )

        val cleaned = com.example.data.sanitizeChatHistory(messyHistory, maxPairs = 4)
        assertEquals(4, cleaned.size)
        assertTrue(cleaned[0].isUser)
        assertEquals("Retried prompt 1", cleaned[0].text)
        assertFalse(cleaned[1].isUser)
        assertEquals("Helpful reply 1", cleaned[1].text)
        assertTrue(cleaned[2].isUser)
        assertEquals("Prompt 2", cleaned[2].text)
        assertFalse(cleaned[3].isUser)
        assertEquals("Reply 2", cleaned[3].text)

        // Ensure maxPairs keeps only complete latest pairs starting with user
        val capped = com.example.data.sanitizeChatHistory(messyHistory, maxPairs = 1)
        assertEquals(2, capped.size)
        assertTrue(capped[0].isUser)
        assertEquals("Prompt 2", capped[0].text)
        assertFalse(capped[1].isUser)
        assertEquals("Reply 2", capped[1].text)
    }

    @Test
    fun `smart startup routing and daily reminder scheduler behave deterministically`() {
        assertEquals(
            com.example.data.StartupDestination.DASHBOARD,
            com.example.data.resolveStartupDestination(
                hasAuthenticatedSession = true,
                onboardingCompleted = true
            )
        )
        assertEquals(
            com.example.data.StartupDestination.ONBOARDING,
            com.example.data.resolveStartupDestination(
                hasAuthenticatedSession = true,
                onboardingCompleted = false
            )
        )
        assertEquals(
            com.example.data.StartupDestination.LANDING_AUTH,
            com.example.data.resolveStartupDestination(
                hasAuthenticatedSession = false,
                onboardingCompleted = true
            )
        )

        val cfgMorning = com.example.notifications.DailyReminderConfig(enabled = true, hourOfDay = 7, minute = 30)
        val cfgEvening = com.example.notifications.DailyReminderConfig(enabled = true, hourOfDay = 19, minute = 5)
        assertEquals("07:30 AM", cfgMorning.formattedTime())
        assertEquals("07:05 PM", cfgEvening.formattedTime())
        assertTrue(cfgMorning.activeCategoriesSummary().contains("Workouts"))

        val now = 1_764_345_600_000L
        val nextTrigger = com.example.notifications.DailyWorkoutReminderManager.computeNextTriggerMillis(
            hourOfDay = 7,
            minute = 30,
            nowMillis = now
        )
        assertTrue("Next reminder trigger must always be in the future", nextTrigger > now)
    }

    @Test
    fun `rpg sound synthesizer and tactile haptic patterns are valid and escalate by milestone`() {
        val events = com.example.feedback.RpgFeedbackEvent.entries
        assertEquals(6, events.size)

        events.forEach { event ->
            val pcm = com.example.feedback.RpgSoundSynthesizer.synthesize(event)
            assertTrue("Sound samples for $event must be non-empty", pcm.size > 500)
            val maxAbs = pcm.maxOf { kotlin.math.abs(it.toInt()) }
            assertTrue("Sound for $event must be audible (non-silent)", maxAbs > 1000)
            assertTrue("Sound for $event must avoid harsh clipping", maxAbs <= Short.MAX_VALUE)

            val (timings, amplitudes) = com.example.feedback.RpgFeedbackManager.hapticPatternFor(event)
            assertEquals("Timings and amplitudes length must match for $event", timings.size, amplitudes.size)
            assertTrue("Haptic pattern for $event must have non-empty steps", timings.isNotEmpty())
            assertTrue("All timings must be non-negative for $event", timings.all { it >= 0L })
            assertTrue("All amplitudes must be in 0..255 for $event", amplitudes.all { it in 0..255 })
        }

        val tapDur = com.example.feedback.RpgFeedbackManager.hapticPatternFor(
            com.example.feedback.RpgFeedbackEvent.SUBTLE_TAP
        ).first.sum()
        val workoutDur = com.example.feedback.RpgFeedbackManager.hapticPatternFor(
            com.example.feedback.RpgFeedbackEvent.WORKOUT_COMPLETE
        ).first.sum()
        val levelUpDur = com.example.feedback.RpgFeedbackManager.hapticPatternFor(
            com.example.feedback.RpgFeedbackEvent.LEVEL_UP
        ).first.sum()

        assertTrue("Workout haptic ($workoutDur ms) should be richer than subtle tap ($tapDur ms)", workoutDur > tapDur)
        assertTrue("Level-up haptic ($levelUpDur ms) should be richer than workout ($workoutDur ms)", levelUpDur > workoutDur)

        val tapAudioLen = com.example.feedback.RpgSoundSynthesizer.synthesize(
            com.example.feedback.RpgFeedbackEvent.SUBTLE_TAP
        ).size
        val levelUpAudioLen = com.example.feedback.RpgSoundSynthesizer.synthesize(
            com.example.feedback.RpgFeedbackEvent.LEVEL_UP
        ).size
        assertTrue("Level-up fanfare should be longer than subtle tap click", levelUpAudioLen > tapAudioLen * 10)
    }
}
