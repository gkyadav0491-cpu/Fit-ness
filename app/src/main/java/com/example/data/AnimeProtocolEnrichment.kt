package com.example.data

import androidx.compose.runtime.Immutable

/**
 * Rich character power stat profile for Anime Protocol Dossiers.
 */
@Immutable
data class ProtocolPowerStats(
    val strength: Int,   // 0..100
    val speed: Int,      // 0..100
    val endurance: Int,  // 0..100
    val willpower: Int   // 0..100
)

/**
 * Individual exercise inside an Anime Protocol's 10+ exercise blueprint,
 * featuring both Home (bodyweight / minimal gear) and Gym (full equipment) adaptations,
 * sets, reps, rest timer seconds, and XP award per exercise.
 */
@Immutable
data class ProtocolExerciseItem(
    val id: String,
    val typeLabel: String,
    val homeName: String,
    val gymName: String,
    val sets: Int,
    val reps: String,
    val restSeconds: Int,
    val xpReward: Int,
    val targetMuscle: String,
    val formCue: String,
    val mapped3dExerciseId: String? = null
) {
    fun displayName(trainingEnvironment: String): String =
        if (trainingEnvironment.equals("gym", ignoreCase = true)) gymName else homeName
}

/**
 * Complete Character Training Dossier enriching every Anime Protocol template
 * with Anime Origin, Character Story, Power Level & Scaling, and a guaranteed
 * 10+ exercise Home/Gym blueprint.
 */
@Immutable
data class AnimeProtocolDossier(
    val templateId: String,
    val animeOrigin: String,
    val characterName: String,
    val characterStory: String,
    val powerLevelLabel: String,
    val powerRankScaleNote: String,
    val trainingBlueprintSummary: String,
    val stats: ProtocolPowerStats,
    val exercises: List<ProtocolExerciseItem>
)

object AnimeProtocolEnrichment {

    /**
     * Recommends the best-matching Anime Protocol template based on Launch Questionnaire answers.
     */
    fun recommendTemplateForGoal(fitnessGoal: String, trainingEnvironment: String): String {
        return when (fitnessGoal.lowercase()) {
            "build_strength" -> if (trainingEnvironment == "gym") "toji_protocol" else "baki_protocol"
            "improve_endurance" -> "goku_protocol"
            "flexibility_mobility" -> "gojo_protocol"
            "lean_tone" -> "mikasa_protocol"
            else -> "jinwoo_protocol"
        }
    }

    /**
     * Generates a complete, character-faithful training dossier with Anime Origin,
     * Character Story, Power Level & 4-Stat breakdown, and 10+ distinct exercises
     * (Push-ups, Pike-ups / Pike Push-ups, Squats, Lunges, Planks, Burpees,
     * Mountain Climbers, Pull-ups/Rows, Dips, Core/Explosive) tailored to the template.
     */
    fun dossierFor(
        template: AnimeWorkoutTemplate,
        experienceLevel: String = "beginner",
        defaultRestSeconds: Int = 45
    ): AnimeProtocolDossier {
        val id = template.id.lowercase()
        val expSetBonus = when (experienceLevel.lowercase()) {
            "experienced" -> 1
            else -> 0
        }
        val repScaleLabel = when (experienceLevel.lowercase()) {
            "experienced" -> "Advanced"
            "steady" -> "Steady"
            else -> "Starter"
        }
        val baseRest = defaultRestSeconds.coerceIn(15, 180)

        val meta = knownCharacterMetadata(id, template)
        val exercises = buildTenPlusExercises(
            template = template,
            setBonus = expSetBonus,
            repScaleLabel = repScaleLabel,
            baseRest = baseRest
        )

        return AnimeProtocolDossier(
            templateId = template.id,
            animeOrigin = meta.animeOrigin,
            characterName = meta.characterName,
            characterStory = meta.characterStory,
            powerLevelLabel = meta.powerLevelLabel,
            powerRankScaleNote = meta.powerRankScaleNote,
            trainingBlueprintSummary = meta.trainingBlueprintSummary,
            stats = meta.stats,
            exercises = exercises
        )
    }

    private data class CharacterMeta(
        val animeOrigin: String,
        val characterName: String,
        val characterStory: String,
        val powerLevelLabel: String,
        val powerRankScaleNote: String,
        val trainingBlueprintSummary: String,
        val stats: ProtocolPowerStats
    )

    private fun knownCharacterMetadata(id: String, tpl: AnimeWorkoutTemplate): CharacterMeta {
        return when {
            id.contains("jinwoo") -> CharacterMeta(
                animeOrigin = "Solo Leveling",
                characterName = "Sung Jin-Woo",
                characterStory = "Once known as the weakest E-Rank hunter, Jin-Woo unlocked the System by refusing to skip daily fundamentals. Every single push-up, squat, core drill, and recovery run compounded into Shadow Monarch dominance.",
                powerLevelLabel = "S-RANK • SHADOW MONARCH TIER (9,850 PWR)",
                powerRankScaleNote = "Your Fit Ness XP scales from E-Rank Seed (0 XP) through S-Rank Elite (1,050 XP) to Shadow Monarch Sovereign (3,000+ XP).",
                trainingBlueprintSummary = "Full-body daily conditioning built around high-volume Push-ups, shoulder-forging Pike-ups, relentless Squats, core Planks, and explosive Burpees.",
                stats = ProtocolPowerStats(strength = 96, speed = 98, endurance = 95, willpower = 100)
            )
            id.contains("toji") -> CharacterMeta(
                animeOrigin = "Jujutsu Kaisen",
                characterName = "Toji Fushiguro",
                characterStory = "Born with zero cursed energy under a Heavenly Restriction, Toji forged superhuman speed, explosive grappling strength, and razor-sharp reflexes purely through raw physical mastery.",
                powerLevelLabel = "SPECIAL GRADE • HEAVENLY RESTRICTION (9,400 PWR)",
                powerRankScaleNote = "Climb from Initiate to Crimson Vanguard (1,550+ XP) by completing heavy compound pulls, dips, pike-ups, and explosive lower-body power blocks.",
                trainingBlueprintSummary = "Zero-excuse athletic power: explosive Push-ups, Overhead Pike-ups, Pull-ups/Rows, Dips, deep Lunges, and brutal core stability.",
                stats = ProtocolPowerStats(strength = 99, speed = 99, endurance = 94, willpower = 92)
            )
            id.contains("baki") -> CharacterMeta(
                animeOrigin = "Baki the Grappler",
                characterName = "Baki Hanma",
                characterStory = "Trained since youth to surpass the strongest creature on earth, Baki blends shadow-boxing agility, isometric core control, and relentless bodyweight calisthenics to build dense functional strength.",
                powerLevelLabel = "UNDERGROUND ARENA CHAMPION (9,300 PWR)",
                powerRankScaleNote = "Advance from Underground Rookie to Arena Champion (2,200+ XP) through daily tension drills, dips, pike-ups, and explosive conditioning.",
                trainingBlueprintSummary = "Dense combat calisthenics targeting chest, delts, grip, hip drive, and iron-core endurance across 10 balanced stations.",
                stats = ProtocolPowerStats(strength = 97, speed = 95, endurance = 96, willpower = 99)
            )
            id.contains("goku") -> CharacterMeta(
                animeOrigin = "Dragon Ball Z / Super",
                characterName = "Son Goku",
                characterStory = "A Saiyan warrior who treats every training session as pure joy—pushing past limits in gravity chambers, mastering breath control, and honoring recovery meals and sleep to break into Ultra Instinct.",
                powerLevelLabel = "ULTRA INSTINCT • COSMIC TIER (10,000 PWR)",
                powerRankScaleNote = "Ascend from Turtle School Student (0 XP) through Super Warrior (650 XP) to Ultra Instinct Legend (3,000+ XP).",
                trainingBlueprintSummary = "Gravity-inspired full-body stamina: rhythmic Push-ups, inverted Pike-ups, explosive Squats, rapid Mountain Climbers, and relentless Burpees.",
                stats = ProtocolPowerStats(strength = 100, speed = 99, endurance = 100, willpower = 100)
            )
            id.contains("saitama") -> CharacterMeta(
                animeOrigin = "One Punch Man",
                characterName = "Saitama",
                characterStory = "An ordinary salaryman who broke his limiter through unbreakable daily consistency—proving that showing up for simple fundamentals every single day outperforms complicated shortcuts.",
                powerLevelLabel = "LIMITER BROKEN • S-CLASS BEYOND (10,000 PWR)",
                powerRankScaleNote = "Build your daily streak from C-Class Hero (0 XP) to Limiter-Broken Sovereign (3,000+ XP) with clean reps and zero ego.",
                trainingBlueprintSummary = "Classic daily staple mastery: crisp Push-ups, shoulder-building Pike-ups, full-depth Squats, Lunges, Planks, and aerobic stamina finishers.",
                stats = ProtocolPowerStats(strength = 100, speed = 100, endurance = 100, willpower = 98)
            )
            id.contains("gojo") -> CharacterMeta(
                animeOrigin = "Jujutsu Kaisen",
                characterName = "Satoru Gojo",
                characterStory = "Wielding the Six Eyes and Limitless technique, Gojo exemplifies effortless precision, calm posture, spatial balance, and explosive athletic control without wasted motion.",
                powerLevelLabel = "SPECIAL GRADE • LIMITLESS TIER (9,950 PWR)",
                powerRankScaleNote = "Progress from Jujutsu Student to Limitless Sage (2,200+ XP) by pairing sharp posture control, Pike-ups, Lunges, Planks, and calm mobility.",
                trainingBlueprintSummary = "Precision calisthenics & core balance blending controlled Push-ups, Pike-ups, single-leg Lunges, hollow Planks, and crisp explosive bursts.",
                stats = ProtocolPowerStats(strength = 94, speed = 99, endurance = 95, willpower = 97)
            )
            id.contains("zoro") -> CharacterMeta(
                animeOrigin = "One Piece",
                characterName = "Roronoa Zoro",
                characterStory = "Driven by a promise to become the world's greatest swordsman, Zoro trains grip, upper-body power, shoulder stability, and rotational core strength day after day aboard the Thousand Sunny.",
                powerLevelLabel = "KING OF HELL • EMPEROR COMMANDER (9,600 PWR)",
                powerRankScaleNote = "Forge your path from East Blue Bounty Hunter to Master Swordsman (2,200+ XP) with upper-body and rotational stamina.",
                trainingBlueprintSummary = "Upper-body & core armor: heavy Push-ups, Pike-ups, Pull-ups/Rows, Dips, rotational Lunges, and iron Planks.",
                stats = ProtocolPowerStats(strength = 98, speed = 92, endurance = 99, willpower = 100)
            )
            id.contains("mikasa") -> CharacterMeta(
                animeOrigin = "Attack on Titan",
                characterName = "Mikasa Ackerman",
                characterStory = "Awakening Ackerman combat instincts, Mikasa dominates three-dimensional ODM maneuver gear through phenomenal core bracing, upper-back pulling strength, and lightning leg power.",
                powerLevelLabel = "SCOUT REGIMENT ACE • ACKERMAN TIER (9,500 PWR)",
                powerRankScaleNote = "Climb from Cadet Corps (0 XP) to Regiment Ace (1,550+ XP) with core-first aerial conditioning and crisp reps.",
                trainingBlueprintSummary = "ODM-ready athleticism: Pull-ups/Rows, Plank holds, explosive Mountain Climbers, Pike-ups, Squats, and agile Lunges.",
                stats = ProtocolPowerStats(strength = 93, speed = 98, endurance = 96, willpower = 99)
            )
            id.contains("tanjiro") -> CharacterMeta(
                animeOrigin = "Demon Slayer (Kimetsu no Yaiba)",
                characterName = "Tanjiro Kamado",
                characterStory = "Through Total Concentration Breathing and relentless mountain training under Urokodaki, Tanjiro turned steady breath control and kindness into unshakeable stamina and precision.",
                powerLevelLabel = "HASHIRA-CALIBER • SUN BREATHING (9,250 PWR)",
                powerRankScaleNote = "Build Total Concentration from Mizunoto (0 XP) to Hashira Master (2,200+ XP) via rhythmic breathing and endurance circuits.",
                trainingBlueprintSummary = "Breath-synchronized conditioning combining Push-ups, Pike-ups, Squats, Mountain Climbers, Burpees, and core balance.",
                stats = ProtocolPowerStats(strength = 90, speed = 94, endurance = 98, willpower = 100)
            )
            else -> {
                val origin = tpl.inspiration.substringBefore("•").trim().ifBlank { "Fit Ness Studio Series" }
                val focusStrength = if (tpl.focusTag.contains("Strength", true) || tpl.focusTag.contains("Calisthenics", true)) 92 else 82
                val focusSpeed = if (tpl.focusTag.contains("Agility", true) || tpl.focusTag.contains("Running", true)) 94 else 84
                val focusEndurance = if (tpl.focusTag.contains("Cardio", true) || tpl.focusTag.contains("Endurance", true)) 95 else 88
                CharacterMeta(
                    animeOrigin = origin,
                    characterName = tpl.name,
                    characterStory = "${tpl.lifeDossier.originSummary} ${tpl.summary}",
                    powerLevelLabel = "${tpl.focusTag.uppercase()} TIER (${8400 + (tpl.weeklyDays * 220)} PWR)",
                    powerRankScaleNote = "Complete exercises in this protocol to earn +25 to +45 XP per drill and climb from Seed (0 XP) to Fit Ness Monarch (3,000+ XP).",
                    trainingBlueprintSummary = "Complete 10-movement full-body blueprint featuring Push-ups, Pike-ups, Squats, Lunges, Planks, Burpees, Mountain Climbers, Pull-ups/Rows, Dips, and Core/Explosive power.",
                    stats = ProtocolPowerStats(
                        strength = focusStrength,
                        speed = focusSpeed,
                        endurance = focusEndurance,
                        willpower = 94
                    )
                )
            }
        }
    }

    private fun buildTenPlusExercises(
        template: AnimeWorkoutTemplate,
        setBonus: Int,
        repScaleLabel: String,
        baseRest: Int
    ): List<ProtocolExerciseItem> {
        val sets3 = 3 + setBonus
        val sets4 = 4 + setBonus
        val repsPush = when (repScaleLabel) {
            "Advanced" -> "16–20 reps"
            "Steady" -> "12–15 reps"
            else -> "8–12 reps"
        }
        val repsPike = when (repScaleLabel) {
            "Advanced" -> "12–15 reps"
            "Steady" -> "10–12 reps"
            else -> "6–10 reps"
        }
        val repsSquat = when (repScaleLabel) {
            "Advanced" -> "20–25 reps"
            "Steady" -> "15–18 reps"
            else -> "12–15 reps"
        }
        val plankTime = when (repScaleLabel) {
            "Advanced" -> "60–75 sec"
            "Steady" -> "45–60 sec"
            else -> "30–45 sec"
        }
        val cardioTime = when (repScaleLabel) {
            "Advanced" -> "45 sec"
            "Steady" -> "35 sec"
            else -> "25–30 sec"
        }

        val signatureDrill = template.beginnerScaling.firstOrNull()?.take(72)
            ?: "Tempo Shadow Conditioning Finisher"

        val stylePrefix = template.name.split(" ").firstOrNull()?.takeIf { it.length >= 3 } ?: "Anime"

        return listOf(
            ProtocolExerciseItem(
                id = "${template.id}_ex_01_pushups",
                typeLabel = "PUSH-UPS",
                homeName = "$stylePrefix Controlled Chest Push-Ups",
                gymName = "$stylePrefix Barbell Bench Press / Weighted Push-Ups",
                sets = sets4,
                reps = repsPush,
                restSeconds = baseRest,
                xpReward = 30,
                targetMuscle = "Chest • Triceps • Front Delts",
                formCue = "Brace core straight from head to heels; lower chest cleanly with elbows at 45°.",
                mapped3dExerciseId = "pushups"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_02_pikeups",
                typeLabel = "PIKE-UPS",
                homeName = "$stylePrefix Pike-Ups (Pike Push-Ups)",
                gymName = "$stylePrefix Overhead Dumbbell Press + Pike-Ups",
                sets = sets3,
                reps = repsPike,
                restSeconds = baseRest,
                xpReward = 35,
                targetMuscle = "Shoulders • Upper Chest • Triceps",
                formCue = "Hinge hips high into an inverted V, lower crown of head smoothly between hands, press straight up.",
                mapped3dExerciseId = "pike_pushups"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_03_squats",
                typeLabel = "SQUATS",
                homeName = "$stylePrefix Deep Tempo Bodyweight Squats",
                gymName = "$stylePrefix Barbell Back Squat / Heavy Goblet Squat",
                sets = sets4,
                reps = repsSquat,
                restSeconds = (baseRest + 10).coerceAtMost(180),
                xpReward = 35,
                targetMuscle = "Quads • Glutes • Lower Core",
                formCue = "Keep chest tall, track knees over toes, drive evenly through midfoot on the way up.",
                mapped3dExerciseId = "squats"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_04_lunges",
                typeLabel = "LUNGES",
                homeName = "$stylePrefix Alternating Reverse & Forward Lunges",
                gymName = "$stylePrefix Dumbbell Walking Lunges / Split Squats",
                sets = sets3,
                reps = "10–12 / leg",
                restSeconds = baseRest,
                xpReward = 30,
                targetMuscle = "Glutes • Hamstrings • Balance",
                formCue = "Step with control, gently kiss back knee toward floor, keep torso upright and steady.",
                mapped3dExerciseId = "lunges"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_05_planks",
                typeLabel = "PLANKS",
                homeName = "$stylePrefix Hollow-Body Forearm Plank Hold",
                gymName = "$stylePrefix Weighted Plank / Cable Ab Hold",
                sets = sets3,
                reps = plankTime,
                restSeconds = (baseRest - 10).coerceAtLeast(15),
                xpReward = 25,
                targetMuscle = "Deep Core • Lower Back Stability",
                formCue = "Squeeze glutes, pull ribs gently down, keep steady nasal breathing without sagging hips.",
                mapped3dExerciseId = "plank"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_06_burpees",
                typeLabel = "BURPEES",
                homeName = "$stylePrefix Athletic Full-Extension Burpees",
                gymName = "$stylePrefix Kettlebell / Box-Step Power Burpees",
                sets = sets3,
                reps = if (repScaleLabel == "Starter") "8–10 reps" else "12–15 reps",
                restSeconds = (baseRest + 15).coerceAtMost(180),
                xpReward = 40,
                targetMuscle = "Full-Body Conditioning • Stamina",
                formCue = "Step or hop cleanly to plank, stand explosively with controlled soft landings.",
                mapped3dExerciseId = "burpees"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_07_climbers",
                typeLabel = "MOUNTAIN CLIMBERS",
                homeName = "$stylePrefix Cross-Body Mountain Climbers",
                gymName = "$stylePrefix TRX / Sled Sprint Mountain Climbers",
                sets = sets3,
                reps = cardioTime,
                restSeconds = (baseRest - 10).coerceAtLeast(15),
                xpReward = 30,
                targetMuscle = "Core • Hip Flexors • Cardio",
                formCue = "Stack shoulders directly over wrists and drive knees crisply while keeping hips level.",
                mapped3dExerciseId = "mountain_climbers"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_08_pullups",
                typeLabel = "PULL-UPS / ROWS",
                homeName = "$stylePrefix Pull-Ups or Inverted Table / Towel Rows",
                gymName = "$stylePrefix Pull-Ups & Seated Cable Back Rows",
                sets = sets4,
                reps = if (repScaleLabel == "Starter") "6–10 reps" else "10–14 reps",
                restSeconds = (baseRest + 10).coerceAtMost(180),
                xpReward = 40,
                targetMuscle = "Lats • Upper Back • Biceps",
                formCue = "Initiate every rep by pulling shoulder blades down and back before bending elbows.",
                mapped3dExerciseId = "pullups_rows"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_09_dips",
                typeLabel = "DIPS",
                homeName = "$stylePrefix Sturdy Bench / Chair Triceps Dips",
                gymName = "$stylePrefix Parallel Bar Chest & Triceps Dips",
                sets = sets3,
                reps = repsPike,
                restSeconds = baseRest,
                xpReward = 30,
                targetMuscle = "Triceps • Lower Chest • Shoulders",
                formCue = "Keep shoulders depressed away from ears and lower smoothly to a comfortable 90° elbow bend.",
                mapped3dExerciseId = "dips"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_10_core_explosive",
                typeLabel = "CORE & EXPLOSIVE",
                homeName = "$stylePrefix V-Ups + Squat-to-Reach Explosive Pulse",
                gymName = "$stylePrefix Hanging Knee Raises + Medicine Ball Slams",
                sets = sets3,
                reps = "12–15 reps",
                restSeconds = baseRest,
                xpReward = 35,
                targetMuscle = "Abs • Hip Power • Athletic Snap",
                formCue = "Exhale sharply on effort, control the descent without swinging your lower back.",
                mapped3dExerciseId = "core_vups"
            ),
            ProtocolExerciseItem(
                id = "${template.id}_ex_11_signature",
                typeLabel = "SIGNATURE FINISHER",
                homeName = signatureDrill,
                gymName = "$signatureDrill (Gym Progressive Load)",
                sets = 2 + setBonus,
                reps = "2–3 min flow",
                restSeconds = baseRest,
                xpReward = 45,
                targetMuscle = "${template.focusTag} Mastery",
                formCue = "Channel ${template.name}'s rhythm: crisp form first, calm breath, zero pain.",
                mapped3dExerciseId = Exercise3DCatalog.recommendedForTemplate(template).id
            )
        )
    }
}
