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
            "build_strength" -> if (trainingEnvironment == "gym") "anime_asta_antimagic" else "jinwoo_protocol"
            "improve_endurance" -> "anime_goku_ki"
            "flexibility_mobility" -> "limitless_balance"
            "lean_tone" -> "anime_levi_scout"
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
                characterStory = "Once known as the weakest E-Rank hunter, Sung Jin-Woo unlocked the System by refusing to skip daily fundamentals. Every push-up, squat, core drill, and recovery run compounded into Shadow Monarch dominance.",
                powerLevelLabel = "S-RANK • SHADOW MONARCH TIER (9,850 PWR)",
                powerRankScaleNote = "Your FIT NESS XP scales from E-Rank Seed (0 XP) through S-Rank Elite (1,050 XP) to Shadow Monarch Sovereign (3,000+ XP).",
                trainingBlueprintSummary = "Dungeon-themed daily conditioning built around high-volume Push-ups, shoulder-forging Pike-ups, relentless Squats, core Planks, and explosive Burpees.",
                stats = ProtocolPowerStats(strength = 96, speed = 98, endurance = 95, willpower = 100)
            )
            id.contains("limitless") || id.contains("gojo") -> CharacterMeta(
                animeOrigin = "Jujutsu Kaisen",
                characterName = "Satoru Gojo",
                characterStory = "Wielding the Six Eyes and Limitless technique, Satoru Gojo exemplifies effortless precision, calm posture, spatial balance, and explosive athletic control without wasted motion.",
                powerLevelLabel = "SPECIAL GRADE • LIMITLESS TIER (9,950 PWR)",
                powerRankScaleNote = "Progress from Jujutsu Student to Special Grade Sage (2,200+ XP) by pairing sharp posture control, Pike-ups, Lunges, Planks, and calm mobility.",
                trainingBlueprintSummary = "Precision calisthenics & core balance blending controlled Push-ups, Pike-ups, single-leg Lunges, hollow Planks, and calm flow.",
                stats = ProtocolPowerStats(strength = 94, speed = 99, endurance = 95, willpower = 97)
            )
            id.contains("hero_steady") || id.contains("saitama") -> CharacterMeta(
                animeOrigin = "One Punch Man",
                characterName = "Saitama",
                characterStory = "An ordinary salaryman who broke his limiter through unbreakable daily consistency—proving that showing up for simple fundamentals every single day outperforms complicated shortcuts.",
                powerLevelLabel = "LIMITER BROKEN • CLASS-S BEYOND (10,000 PWR)",
                powerRankScaleNote = "Build your daily streak from Class-C Hero (0 XP) to Limiter-Broken Sovereign (3,000+ XP) with clean reps and zero ego.",
                trainingBlueprintSummary = "Classic daily staple mastery: crisp Push-ups, shoulder-building Pike-ups, full-depth Squats, Lunges, Planks, and aerobic stamina finishers.",
                stats = ProtocolPowerStats(strength = 100, speed = 100, endurance = 100, willpower = 98)
            )
            id.contains("goku") -> CharacterMeta(
                animeOrigin = "Dragon Ball",
                characterName = "Goku",
                characterStory = "A Saiyan warrior who treats every training session as pure joy—pushing past limits in gravity chambers, mastering breath control, and honoring recovery meals and sleep to break into Ultra Instinct.",
                powerLevelLabel = "ULTRA INSTINCT • SUPER WARRIOR (10,000 PWR)",
                powerRankScaleNote = "Ascend from Turtle School Student (0 XP) through Super Warrior (650 XP) to Ultra Instinct Legend (3,000+ XP).",
                trainingBlueprintSummary = "Gravity-inspired full-body stamina: rhythmic Push-ups, inverted Pike-ups, explosive Squats, rapid Mountain Climbers, and relentless Burpees.",
                stats = ProtocolPowerStats(strength = 100, speed = 99, endurance = 100, willpower = 100)
            )
            id.contains("naruto") -> CharacterMeta(
                animeOrigin = "Naruto",
                characterName = "Naruto Uzumaki",
                characterStory = "From an overlooked academy student to Seventh Hokage, Naruto proved that relentless stamina, upbeat resilience, and never going back on your word turn daily effort into legendary strength.",
                powerLevelLabel = "HOKAGE • SAGE CHAKRA TIER (9,700 PWR)",
                powerRankScaleNote = "Advance from Academy Genin (0 XP) through Jonin Specialist to Hidden Leaf Hokage (3,000+ XP).",
                trainingBlueprintSummary = "High-energy shinobi conditioning: agility footwork, fast climbers, tempo squats, crisp push-ups, and Sage Mode balance.",
                stats = ProtocolPowerStats(strength = 92, speed = 97, endurance = 100, willpower = 100)
            )
            id.contains("breath") || id.contains("tanjiro") -> CharacterMeta(
                animeOrigin = "Demon Slayer",
                characterName = "Tanjiro Kamado",
                characterStory = "Through Total Concentration Breathing and relentless mountain training, Tanjiro turned steady nasal breath control and kindness into unshakeable stamina and precision.",
                powerLevelLabel = "HASHIRA-CALIBER • SUN BREATHING (9,350 PWR)",
                powerRankScaleNote = "Build Total Concentration from Mizunoto (0 XP) to Hashira Master (2,200+ XP) via rhythmic breathing and endurance circuits.",
                trainingBlueprintSummary = "Breath-synchronized conditioning combining Push-ups, Pike-ups, Squats, Mountain Climbers, Burpees, and sunrise yoga balance.",
                stats = ProtocolPowerStats(strength = 90, speed = 94, endurance = 98, willpower = 100)
            )
            id.contains("levi") -> CharacterMeta(
                animeOrigin = "Attack on Titan",
                characterName = "Levi Ackerman",
                characterStory = "Humanity's sharpest Survey Corps Captain masters omni-directional mobility through iron core bracing, explosive upper-back pulling, immaculate discipline, and calm focus under pressure.",
                powerLevelLabel = "SCOUT CAPTAIN • ACKERMAN TIER (9,650 PWR)",
                powerRankScaleNote = "Climb from Cadet Corps (0 XP) to Survey Corps Captain (2,200+ XP) with core-first pulling and crisp agility reps.",
                trainingBlueprintSummary = "ODM-ready athleticism: Pull-ups/Rows, Plank holds, explosive Mountain Climbers, Pike-ups, Squats, and agile Lunges.",
                stats = ProtocolPowerStats(strength = 94, speed = 99, endurance = 96, willpower = 100)
            )
            id.contains("ichigo") -> CharacterMeta(
                animeOrigin = "Bleach",
                characterName = "Ichigo Kurosaki",
                characterStory = "Refusing to back down when protecting friends, Ichigo forged explosive Bankai speed and rotational sword-core strength through focused spirit trials inside the Soul Society.",
                powerLevelLabel = "BANKAI CAPTAIN • SOUL REAPER (9,600 PWR)",
                powerRankScaleNote = "Ascend from Substitute Soul Reaper (0 XP) to Bankai Captain (2,200+ XP) through explosive push, pull, and core work.",
                trainingBlueprintSummary = "Explosive warrior calisthenics: tempo Push-ups, overhead Pike-ups, Pull-ups/Rows, rotational Lunges, and iron core holds.",
                stats = ProtocolPowerStats(strength = 97, speed = 98, endurance = 95, willpower = 99)
            )
            id.contains("luffy") -> CharacterMeta(
                animeOrigin = "One Piece",
                characterName = "Monkey D. Luffy",
                characterStory = "Sailing across the Grand Line with boundless joy and unbreakable resolve, Luffy pairs elastic full-body mobility with relentless stamina and Gear-shifting calisthenics.",
                powerLevelLabel = "EMPEROR • GEAR LIBERATION (9,800 PWR)",
                powerRankScaleNote = "Voyage from East Blue Rookie (0 XP) to Grand Line Captain (3,000+ XP) by keeping your daily training adventure alive.",
                trainingBlueprintSummary = "Sun-deck calisthenics & elastic mobility: dynamic Squats, Push-ups, Dips, Burpees, and supple spine-and-hip flows.",
                stats = ProtocolPowerStats(strength = 97, speed = 96, endurance = 100, willpower = 100)
            )
            id.contains("asta") -> CharacterMeta(
                animeOrigin = "Black Clover",
                characterName = "Asta",
                characterStory = "Born without magic in a world ruled by it, Asta trained his body every single morning with pure calisthenics grit—proving hard work surpasses every limitation.",
                powerLevelLabel = "ANTI-MAGIC • BLACK BULLS ACE (9,450 PWR)",
                powerRankScaleNote = "Surpass your limits from Magic Knight Initiate (0 XP) to Wizard King Contender (3,000+ XP) with daily bodyweight grit.",
                trainingBlueprintSummary = "Pure bodyweight grit: high-volume Push-ups, Pull-ups/Rows, Dips, Pike-ups, deep Squats, and steel-core conditioning.",
                stats = ProtocolPowerStats(strength = 99, speed = 95, endurance = 98, willpower = 100)
            )
            id.contains("natsu") -> CharacterMeta(
                animeOrigin = "Fairy Tail",
                characterName = "Natsu Dragneel",
                characterStory = "Fired up for every challenge with the Magnolia Guild behind him, Natsu thrives on high-tempo conditioning, explosive full-body circuits, and unstoppable momentum.",
                powerLevelLabel = "FIRE DRAGON SLAYER • S-CLASS (9,400 PWR)",
                powerRankScaleNote = "Rank up on the Guild Board from Newcomer (0 XP) to S-Class Dragon Slayer (2,200+ XP) via fiery stamina circuits.",
                trainingBlueprintSummary = "High-energy Dragon Slayer circuits combining Push-ups, Mountain Climbers, Burpees, Lunges, and upbeat cardio finishers.",
                stats = ProtocolPowerStats(strength = 95, speed = 95, endurance = 97, willpower = 99)
            )
            id.contains("gon") -> CharacterMeta(
                animeOrigin = "Hunter x Hunter",
                characterName = "Gon Freecss",
                characterStory = "Raised in the wild forests of Whale Island, Gon brings pure curiosity, natural stamina, and focused Nen breath mastery to every mile and every rep.",
                powerLevelLabel = "STAR HUNTER • ENHANCER NEN (9,300 PWR)",
                powerRankScaleNote = "Clear the Hunter Exam from Applicant (0 XP) to Star Hunter (2,200+ XP) through endurance and natural athleticism.",
                trainingBlueprintSummary = "Natural outdoor athleticism: Squat-and-Lunge leg power, Push-ups, Pull-ups/Rows, endurance intervals, and Ten focus breathing.",
                stats = ProtocolPowerStats(strength = 93, speed = 95, endurance = 98, willpower = 100)
            )
            id.contains("deku") -> CharacterMeta(
                animeOrigin = "My Hero Academia",
                characterName = "Izuku Midoriya",
                characterStory = "From clearing Takoba Beach to mastering Shoot Style and Full Cowling, Izuku Midoriya embodies smart, structured progressive overload—building a stronger vessel 1% at a time.",
                powerLevelLabel = "PLUS ULTRA • FULL COWLING (9,550 PWR)",
                powerRankScaleNote = "Scale your vessel from 5% U.A. Cadet (0 XP) to 100% Plus Ultra Hero (3,000+ XP) with clean, notebook-tracked reps.",
                trainingBlueprintSummary = "Shoot Style lower-body power paired with Push-ups, Pike-ups, Core Planks, Pull-ups/Rows, and track stamina.",
                stats = ProtocolPowerStats(strength = 95, speed = 97, endurance = 95, willpower = 100)
            )
            id.contains("light") -> CharacterMeta(
                animeOrigin = "Death Note",
                characterName = "Light Yagami",
                characterStory = "Balancing top-ranked academics with crisp athletic discipline, this minimalist protocol prioritizes upright study posture, clean blood flow, and zero-waste precision sets.",
                powerLevelLabel = "MASTER TACTICIAN • PRECISION TIER (9,100 PWR)",
                powerRankScaleNote = "Sharpen daily precision from Focused Student (0 XP) to Master Tactician (2,200+ XP) with crisp 15-minute circuits.",
                trainingBlueprintSummary = "High-efficiency precision calisthenics: crisp Push-ups, Squats, Planks, agile Lunges, and restorative desk posture flows.",
                stats = ProtocolPowerStats(strength = 86, speed = 90, endurance = 90, willpower = 99)
            )
            id.contains("kaneki") -> CharacterMeta(
                animeOrigin = "Tokyo Ghoul",
                characterName = "Ken Kaneki",
                characterStory = "Forged through calm quiet resilience in the 20th Ward, Ken Kaneki's training focuses on supple urban agility, iron core endurance, and centered breath control.",
                powerLevelLabel = "AWAKENED STRIKER • 20TH WARD (9,450 PWR)",
                powerRankScaleNote = "Build quiet resilience from Bookshop Beginner (0 XP) to Awakened Striker (2,200+ XP) through agile core circuits.",
                trainingBlueprintSummary = "Resilient urban agility: tempo Push-ups, Cross Climbers, deep Lunges, Pull Rows, and calm Anteiku stretch recovery.",
                stats = ProtocolPowerStats(strength = 92, speed = 96, endurance = 96, willpower = 98)
            )
            id.contains("denji") -> CharacterMeta(
                animeOrigin = "Chainsaw Man",
                characterName = "Denji",
                characterStory = "No fancy gear, no overthinking—just pull the starter cord and attack short, high-revving functional conditioning circuits with raw enthusiasm and hearty everyday meals.",
                powerLevelLabel = "HIGH-REV HUNTER • RIPCORD TIER (9,350 PWR)",
                powerRankScaleNote = "Rev up from Street Rookie (0 XP) to High-Rev Ace (2,200+ XP) through gritty metabolic conditioning.",
                trainingBlueprintSummary = "Fast-revving metabolic stations: Burpees, Mountain Climbers, Push-ups, Squats, Dips, and explosive core work.",
                stats = ProtocolPowerStats(strength = 94, speed = 95, endurance = 97, willpower = 96)
            )
            id.contains("boruto") -> CharacterMeta(
                animeOrigin = "Boruto",
                characterName = "Boruto Uzumaki",
                characterStory = "Carrying forward shinobi adaptability with next-gen agility, Boruto combines crisp footwork ladders, dynamic balance transitions, and smart modern conditioning.",
                powerLevelLabel = "NEXT-GEN SHINOBI • KARMA SEAL (9,400 PWR)",
                powerRankScaleNote = "Advance from Academy Prodigy (0 XP) to Next-Gen Shinobi Master (2,200+ XP) with speed and balance mastery.",
                trainingBlueprintSummary = "Modern shinobi agility: quick footwork, Lunges, Push-ups, Pike-ups, Core Planks, and supple balance yoga.",
                stats = ProtocolPowerStats(strength = 90, speed = 98, endurance = 94, willpower = 96)
            )
            id.contains("senku") -> CharacterMeta(
                animeOrigin = "Dr. Stone",
                characterName = "Senku Ishigami",
                characterStory = "Ten billion percent evidence-based! Senku applies biomechanics, tempo control, Zone-2 aerobic science, and scheduled supercompensation so every rep delivers measurable progress.",
                powerLevelLabel = "CHIEF SCIENTIST • 10-BILLION-% FORMULA (9,200 PWR)",
                powerRankScaleNote = "Advance from Stone World Explorer (0 XP) to Chief Scientist (2,200+ XP) using structured tempo and smart recovery.",
                trainingBlueprintSummary = "Evidence-based compound stations: controlled tempo Push-ups, Pike-ups, Squats, Pull Rows, Planks, and aerobic stamina.",
                stats = ProtocolPowerStats(strength = 88, speed = 89, endurance = 94, willpower = 100)
            )
            id.contains("meliodas") -> CharacterMeta(
                animeOrigin = "The Seven Deadly Sins",
                characterName = "Meliodas",
                characterStory = "Compact, calm, and explosively strong, Captain Meliodas builds balanced counter-stance stability, dense upper-body strength, and boundless highland stamina.",
                powerLevelLabel = "DRAGON CAPTAIN • FULL COUNTER (9,650 PWR)",
                powerRankScaleNote = "Climb from Boar Hat Regular (0 XP) to Dragon Sin Captain (2,200+ XP) with explosive power and calm stance.",
                trainingBlueprintSummary = "Explosive compact power: Push-ups, Pike-ups, Dips, Pull-ups/Rows, Split Lunges, and Full Counter core balance.",
                stats = ProtocolPowerStats(strength = 98, speed = 97, endurance = 96, willpower = 98)
            )
            id.contains("mob") -> CharacterMeta(
                animeOrigin = "Mob Psycho 100",
                characterName = "Shigeo Kageyama",
                characterStory = "Choosing to grow his own strength step by step alongside the supportive Body Improvement Club, Mob proves that showing up honestly—even when starting small—builds 100% confidence.",
                powerLevelLabel = "BODY IMPROVEMENT CLUB • 100% HEART (9,500 PWR)",
                powerRankScaleNote = "Grow from 1% Club Beginner (0 XP) to 100% Body Improvement Legend (2,200+ XP) with zero pressure and steady effort.",
                trainingBlueprintSummary = "Supportive progressive club fundamentals: scaled Push-ups, Squats, Lunges, Planks, gentle cardio, and calming breathwork.",
                stats = ProtocolPowerStats(strength = 88, speed = 90, endurance = 95, willpower = 100)
            )
            else -> {
                val origin = tpl.franchiseName.ifBlank { tpl.inspiration.substringBefore("•").trim().ifBlank { "FIT NESS Series" } }
                CharacterMeta(
                    animeOrigin = origin,
                    characterName = tpl.heroCharacterName.ifBlank { tpl.name },
                    characterStory = "${tpl.lifeDossier.originSummary} ${tpl.summary}",
                    powerLevelLabel = "${tpl.focusTag.uppercase()} TIER (${8600 + (tpl.weeklyDays * 200)} PWR)",
                    powerRankScaleNote = "Complete exercises in this protocol to earn +25 to +45 XP per drill and climb from Seed (0 XP) to Sovereign (3,000+ XP).",
                    trainingBlueprintSummary = "Complete 11-movement full-body blueprint featuring Push-ups, Pike-ups, Squats, Lunges, Planks, Burpees, Mountain Climbers, Pull-ups/Rows, Dips, and Core/Explosive power.",
                    stats = ProtocolPowerStats(strength = 92, speed = 92, endurance = 93, willpower = 96)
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
