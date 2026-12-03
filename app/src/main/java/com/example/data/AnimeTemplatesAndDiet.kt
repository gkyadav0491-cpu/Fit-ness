package com.example.data

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusViolet

/**
 * Curated anime-inspired workout & conditioning templates with beginner/teen-safe scaling,
 * mandatory recovery days, franchise-specific worlds, related franchise allies, and paired diets.
 */
data class TemplateDaySchedule(
    val dayOfWeek: String, // MON..SUN
    val title: String,
    val category: String, // yoga, fitness, endurance, recovery, rest
    val durationMin: Int,
    val restDay: Boolean = false
)

/**
 * Secondary / supporting character from the same Anime franchise displayed inside the
 * franchise's Detail Screen so there are NEVER duplicate top-level franchise cards.
 */
data class RelatedAnimeCharacter(
    val name: String,
    val role: String,
    val trainingSpecialty: String,
    val signatureMove: String
)

data class AnimeWorkoutTemplate(
    val id: String,
    val lotCode: String,
    val name: String,
    val inspiration: String,
    val focusTag: String, // Strength, Agility, Breath & Yoga, Consistency, Endurance, Calisthenics
    val tagline: String,
    val summary: String,
    val difficultyLabel: String,
    val xpMark: String,
    val weeklyDays: Int,
    val avgDurationMin: Int,
    @DrawableRes val posterRes: Int,
    val accentColor: Color,
    val beginnerScaling: List<String>,
    val steadyScaling: List<String>,
    val heroScaling: List<String>,
    val weeklySchedule: List<TemplateDaySchedule>,
    val pairedDietId: String,
    val isHeroineSpotlight: Boolean = false,
    val franchiseName: String = "",
    val heroCharacterName: String = "",
    val relatedCharacters: List<RelatedAnimeCharacter> = emptyList()
) {
    val lifeDossier: TemplateLifeDossier
        get() = TemplateLifeDossierCatalog.forTemplate(id)
}

data class MealSlot(
    val timeLabel: String,
    val title: String,
    val vegOption: String,
    val eggOrNonVegOption: String,
    val benefitNote: String
)

data class DietPlanTemplate(
    val id: String,
    val lotCode: String,
    val name: String,
    val dietTag: String, // Balanced, High-Protein, Vegetarian, Recovery
    val pairedArchetype: String,
    val hydrationGoal: String,
    val summary: String,
    val preWorkoutFuel: String,
    val postWorkoutFuel: String,
    val meals: List<MealSlot>,
    val dailyHabits: List<Pair<String, String>>
)

/**
 * Exactly 20 premium Anime Franchise Worlds — 1 signature hero template per franchise,
 * zero duplicate franchises, and complete backward-compatible ID alias resolution.
 */
object AnimeTemplateCatalog {
    val templates: List<AnimeWorkoutTemplate> = listOf(
        // 1. Solo Leveling — Sung Jin-Woo (Priority Complete Shadow Monarch World)
        AnimeWorkoutTemplate(
            id = "jinwoo_protocol",
            lotCode = "WORLD 01",
            name = "Shadow Monarch Protocol",
            inspiration = "Solo Leveling • Sung Jin-Woo",
            focusTag = "Strength",
            tagline = "Scaled Shadow Monarch daily quest with glowing dungeon progression and built-in rest.",
            summary = "Step inside the Shadow Monarch Dungeon: transform Sung Jin-Woo's iconic daily quest (push-ups, core control, squats, and cadence running) into a safe, rank-climbing weekly training system.",
            difficultyLabel = "S-Rank System • Beginner to Monarch",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_01_solo_leveling,
            accentColor = Color(0xFF7C3AED),
            beginnerScaling = listOf(
                "Incline or Wall Push-Ups: 2 sets x 10 reps",
                "Dead-Bug & Hollow Core Taps: 2 sets x 12 slow reps",
                "Chair-Tap Bodyweight Squats: 2 sets x 15 reps",
                "Dungeon Cadence Walk or Easy Jog: 12 min steady pace"
            ),
            steadyScaling = listOf(
                "Controlled Chest Push-Ups: 3 sets x 15 reps",
                "Hollow-Body & V-Up Control: 3 sets x 16 reps",
                "Full Tempo Bodyweight Squats: 3 sets x 20 reps",
                "Shadow Stride Jog / Brisk Walk: 20 min easy rhythm"
            ),
            heroScaling = listOf(
                "Tempo Push-Ups + Pike Push-Ups: 4 sets x 18 reps",
                "V-Ups & Forearm Plank Holds: 4 sets x 45 sec",
                "Split Squats & Deep Tempo Squats: 4 sets x 20 reps",
                "Endurance Run or Progressive Intervals: 25–30 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "System Daily Quest A (Upper & Core)", "fitness", 22),
                TemplateDaySchedule("TUE", "Shadow Cadence Run / Walk", "endurance", 20),
                TemplateDaySchedule("WED", "System Daily Quest B (Legs & Agility)", "fitness", 22),
                TemplateDaySchedule("THU", "Monarch Spine & Hip Reset Yoga", "yoga", 15),
                TemplateDaySchedule("FRI", "Boss Gate Full-Body Circuit", "fitness", 25),
                TemplateDaySchedule("SAT", "Stamina Breath & Mobility", "recovery", 15),
                TemplateDaySchedule("SUN", "Mandatory Monarch Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "monarch_fuel",
            franchiseName = "Solo Leveling",
            heroCharacterName = "Sung Jin-Woo",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Beru", "Shadow Marshal", "Explosive Agility & Speed Bursts", "Shadow Dash Mountain Climbers"),
                RelatedAnimeCharacter("Igris", "Blood-Red Commander", "Posture & Sword-Core Stability", "Crimson Guard Plank Hold"),
                RelatedAnimeCharacter("Bellion", "Grand Marshal", "Iron Compound Conditioning & Core Power", "Grand Marshal Tempo Circuit")
            )
        ),

        // 2. Jujutsu Kaisen — Satoru Gojo
        AnimeWorkoutTemplate(
            id = "limitless_balance",
            lotCode = "WORLD 02",
            name = "Limitless Balance & Domain",
            inspiration = "Jujutsu Kaisen • Satoru Gojo",
            focusTag = "Breath & Yoga",
            tagline = "Effortless poise, spatial balance, thoracic precision & calm athletic control.",
            summary = "Train inside the Infinite Void Domain: sharpen standing balance, effortless core alignment, overhead stability, and calm focus inspired by Special Grade sorcerer Satoru Gojo.",
            difficultyLabel = "Special Grade • Precision & Flow",
            xpMark = "+60 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 18,
            posterRes = R.drawable.img_tpl_02_jujutsu_kaisen,
            accentColor = Color(0xFF0284C7),
            beginnerScaling = listOf(
                "Mountain Grounding & Posture Alignment: 4 min",
                "Supported Single-Leg Balance: 30 sec per side",
                "Incline Push-Ups & Bird-Dog Core: 2 sets x 10",
                "Calm Six-Eyes Box Breathing: 4 min"
            ),
            steadyScaling = listOf(
                "Tree Pose & Warrior III Balance Reach: 6 min",
                "Controlled Push-Ups & Pike Push-Ups: 3 sets x 12",
                "Alternating Reverse Lunges & Glute Bridges: 3 sets x 12/leg",
                "Mindful Domain Exhale Reset: 5 min"
            ),
            heroScaling = listOf(
                "Extended Eyes-Soft Balance Sequence: 8 min",
                "Archer Push-Ups & Slow Tempo Squats: 4 sets x 12",
                "Hollow-Body & Side Plank Stability: 4 sets x 40 sec",
                "Full Posture & Shoulder Control Flow: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Limitless Balance & Core Poise", "yoga", 18),
                TemplateDaySchedule("TUE", "Precision Upper & Pike Control", "fitness", 20),
                TemplateDaySchedule("WED", "Infinite Void Mobility & Desk Reset", "recovery", 14),
                TemplateDaySchedule("THU", "Lower-Body Balance & Lunges", "fitness", 20),
                TemplateDaySchedule("FRI", "Special Grade Full Flow + Breath", "yoga", 18),
                TemplateDaySchedule("SAT", "Steady Outdoor Focus Walk", "endurance", 18),
                TemplateDaySchedule("SUN", "Rest & Restore Sanctuary", "rest", 0, restDay = true)
            ),
            pairedDietId = "mindful_veg",
            franchiseName = "Jujutsu Kaisen",
            heroCharacterName = "Satoru Gojo",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Yuji Itadori", "Sukuna's Vessel", "Sprint Speed & Kinetic Core Power", "Black Flash Squat Pulses"),
                RelatedAnimeCharacter("Megumi Fushiguro", "Ten Shadows", "Tactical Balance, Agility & Stance Mobility", "Shadow Stance Split Squats"),
                RelatedAnimeCharacter("Yuta Okkotsu", "Special Grade", "Relentless Endurance & Sword-Core Poise", "Boundless Tempo Conditioning")
            )
        ),

        // 3. One Punch Man — Saitama
        AnimeWorkoutTemplate(
            id = "hero_steady",
            lotCode = "WORLD 03",
            name = "Hero 100 Consistency",
            inspiration = "One Punch Man • Saitama",
            focusTag = "Consistency",
            tagline = "Zero ego, zero fancy gear — honest scaled daily habit building from 10% to 100%.",
            summary = "Break your limiter safely in City-Z: start at sustainable 10%–30% volume of Saitama's legendary bodyweight routine with planned rest days so consistency becomes unstoppable.",
            difficultyLabel = "Starter to Class-S • Zero Equipment",
            xpMark = "+55 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 18,
            posterRes = R.drawable.img_tpl_03_one_punch_man,
            accentColor = Color(0xFFDC2626),
            beginnerScaling = listOf(
                "Tier 10% Starter: 10 Wall or Incline Push-Ups",
                "Tier 10% Starter: 10 Glute Bridges / Core Taps",
                "Tier 10% Starter: 10 Chair-Tap Bodyweight Squats",
                "Tier 10% Starter: 10-Minute Steady Walk"
            ),
            steadyScaling = listOf(
                "Tier 30% Steady: 30 Push-Ups (3 clean sets of 10)",
                "Tier 30% Steady: 30 Controlled Core Reps",
                "Tier 30% Steady: 30 Bodyweight Squats",
                "Tier 30% Steady: 20-Minute Walk or Easy Jog"
            ),
            heroScaling = listOf(
                "Tier 50%+ Hero: 50 Push-Ups (5 crisp sets of 10)",
                "Tier 50%+ Hero: 50 Core Reps + 60s Plank",
                "Tier 50%+ Hero: 50 Deep Tempo Squats",
                "Tier 50%+ Hero: 30-Minute Steady Stamina Run"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Hero 10%–50% Bodyweight Classic", "fitness", 18),
                TemplateDaySchedule("TUE", "City-Z Cadence Walk / Jog", "endurance", 20),
                TemplateDaySchedule("WED", "Hero Bodyweight + Joint Mobility", "fitness", 18),
                TemplateDaySchedule("THU", "Active Recovery Stretch", "recovery", 12),
                TemplateDaySchedule("FRI", "Hero Limiter Full Set", "fitness", 20),
                TemplateDaySchedule("SAT", "Light Outdoor Walk & Breath", "endurance", 15),
                TemplateDaySchedule("SUN", "Mandatory Hero Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "home_everyday",
            franchiseName = "One Punch Man",
            heroCharacterName = "Saitama",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Genos", "Demon Cyborg", "High-Tempo Interval & Shoulder Power", "Incinerate Pike Push-Ups"),
                RelatedAnimeCharacter("Tatsumaki", "Tornado of Terror", "Elevated Core Tension & Calm Posture", "Telekinetic Hollow Holds"),
                RelatedAnimeCharacter("Bang", "Silver Fang", "Fluid Martial Mobility & Balance Mastery", "Water Stream Stance Flow")
            )
        ),

        // 4. Dragon Ball — Goku
        AnimeWorkoutTemplate(
            id = "anime_goku_ki",
            lotCode = "WORLD 04",
            name = "Super Ki Gravity Training",
            inspiration = "Dragon Ball • Goku",
            focusTag = "Endurance",
            tagline = "Gravity-chamber stamina, joyful full-body calisthenics & Ultra Instinct breath control.",
            summary = "Train in the Hyperbolic Ki Chamber with Goku's signature blend of joyful high-stamina calisthenics, strong posture, full-body endurance, and nourishing recovery meals.",
            difficultyLabel = "Super Warrior • High Energy",
            xpMark = "+75 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 24,
            posterRes = R.drawable.img_tpl_04_dragon_ball,
            accentColor = Color(0xFFEA580C),
            beginnerScaling = listOf(
                "Turtle School Warm-Up & Squat-to-Reach: 2 sets x 12",
                "Incline Push-Ups & Knee Mountain Climbers: 2 sets x 10",
                "Alternating Reverse Lunges: 2 sets x 10/leg",
                "Ki Breath Control Walk: 12 min steady pace"
            ),
            steadyScaling = listOf(
                "Gravity Push-Ups + Shoulder Pike-Ups: 3 sets x 12",
                "Deep Tempo Squats & Split Lunges: 3 sets x 16",
                "Mountain Climbers & Step Burpees: 3 rounds x 35 sec",
                "Hyperbolic Stamina Jog / Intervals: 20 min"
            ),
            heroScaling = listOf(
                "Clap-Free Explosive Tempo Push-Ups & Pike-Ups: 4 sets x 15",
                "Full-Extension Athletic Burpees: 4 sets x 14",
                "Deep Squat & Lunge Superset: 4 sets x 20",
                "Ultra Instinct Breath + Mobility Unwind: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Gravity Chamber Upper & Core", "fitness", 24),
                TemplateDaySchedule("TUE", "Ki Stamina Run / Intervals", "endurance", 22),
                TemplateDaySchedule("WED", "Ultra Instinct Balance & Yoga", "yoga", 16),
                TemplateDaySchedule("THU", "Saiyan Leg Power & Lunges", "fitness", 24),
                TemplateDaySchedule("FRI", "Hyperbolic Full-Body Circuit", "fitness", 26),
                TemplateDaySchedule("SAT", "Active Recovery & Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Feast & Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "monarch_fuel",
            franchiseName = "Dragon Ball",
            heroCharacterName = "Goku",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Vegeta", "Saiyan Prince", "Relentless Gravity-Chamber Push & Core Volume", "Royal Gravity Plank Circuit"),
                RelatedAnimeCharacter("Gohan", "Potential Unleashed", "Balanced Study Rhythm & Explosive Conditioning", "Time Chamber Focus Flow"),
                RelatedAnimeCharacter("Piccolo", "Namekian Mentor", "Weighted Posture, Stillness & Breath Mastery", "Meditation Balance Hold")
            )
        ),

        // 5. Naruto — Naruto Uzumaki
        AnimeWorkoutTemplate(
            id = "anime_naruto_chakra",
            lotCode = "WORLD 05",
            name = "Shinobi Chakra Stamina",
            inspiration = "Naruto • Naruto Uzumaki",
            focusTag = "Cardio & Speed",
            tagline = "Hidden Leaf agility footwork, shadow-clone stamina intervals & never-give-up willpower.",
            summary = "Step onto the Hidden Leaf Shinobi Dojo: combine crisp agility footwork, fast cardio stamina, bodyweight strength, and focused chakra breathing inspired by Naruto Uzumaki.",
            difficultyLabel = "Shinobi • Cardio + Agility",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_05_naruto,
            accentColor = Color(0xFFF97316),
            beginnerScaling = listOf(
                "Shinobi Footwork Step-Touch Drills: 3 rounds x 30 sec",
                "Incline Push-Ups & Bodyweight Squats: 2 sets x 12",
                "High-Knee March & Core Bird-Dog: 2 sets x 30 sec",
                "Chakra Breath Recovery Walk: 10 min"
            ),
            steadyScaling = listOf(
                "Fast High-Knees & Mountain Climbers: 4 rounds x 35 sec",
                "Push-Ups + Alternating Lunges: 3 sets x 14",
                "Forearm Plank & Hollow Holds: 3 sets x 40 sec",
                "Hidden Leaf Tempo Run / Walk: 20 min"
            ),
            heroScaling = listOf(
                "Shadow-Clone Conditioning Circuit (Burpees + Climbers): 4 rounds",
                "Tempo Squats & Split Lunges: 4 sets x 18",
                "Pike Push-Ups & Dips Superset: 4 sets x 12",
                "Sprint-Walk Stamina Finisher: 25 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Hidden Leaf Agility & Core", "fitness", 20),
                TemplateDaySchedule("TUE", "Shinobi Tempo Run & Footwork", "endurance", 22),
                TemplateDaySchedule("WED", "Sage Mode Balance & Yoga", "yoga", 15),
                TemplateDaySchedule("THU", "Lower-Body Speed & Lunges", "fitness", 20),
                TemplateDaySchedule("FRI", "Shadow-Clone Stamina Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Dojo Mobility & Hip Unwind", "recovery", 15),
                TemplateDaySchedule("SUN", "Ramen & Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean",
            franchiseName = "Naruto",
            heroCharacterName = "Naruto Uzumaki",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Sasuke Uchiha", "Shadow Hokage", "Precision Speed, Sharp Footwork & Core Control", "Chidori Lateral Sprints"),
                RelatedAnimeCharacter("Kakashi Hatake", "Copy Ninja", "Versatile Mobility, Calm Timing & Conditioning", "Thousand-Form Agility Flow"),
                RelatedAnimeCharacter("Kurama", "Nine-Tails", "Boundless Aerobic Stamina & Recovery Surge", "Tailed-Beast Endurance Run")
            )
        ),

        // 6. Demon Slayer — Tanjiro Kamado
        AnimeWorkoutTemplate(
            id = "breath_mastery",
            lotCode = "WORLD 06",
            name = "Total Concentration Breath",
            inspiration = "Demon Slayer • Tanjiro Kamado",
            focusTag = "Breath & Yoga",
            tagline = "Diaphragmatic breathing, mountain yoga posture & calm resilient stamina.",
            summary = "Train atop Wisteria Mist Peak: pair rhythmic Total Concentration nasal breathing with sunrise yoga mobility, balanced leg strength, and steady heart-rate endurance.",
            difficultyLabel = "All Levels • Mindful Stamina",
            xpMark = "+60 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 18,
            posterRes = R.drawable.img_tpl_06_demon_slayer,
            accentColor = Color(0xFF0D9488),
            beginnerScaling = listOf(
                "Total Concentration Box Breathing (4-4-4-4): 4 min",
                "Sunrise Half-Sun Salutations: 5 slow rounds",
                "Tree Balance & Chair-Tap Squats: 2 sets x 10",
                "Nasal-Breath Mountain Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Extended Exhale Breathwork (4-in / 6-out): 5 min",
                "Warrior I & II Flow + Downward Dog: 10 min",
                "Core Bird-Dog, Bridges & Push-Ups: 3 sets x 12",
                "Conversational Endurance Walk/Jog: 18 min"
            ),
            heroScaling = listOf(
                "Diaphragmatic Breath Cadence + Posture Check: 6 min",
                "Full Vinyasa Mobility & Balance Flow: 18 min",
                "Continuous Low-Impact Stamina Circuit: 24 min",
                "Evening Wisteria Nervous-System Unwind: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Sunrise Yoga & Water Breath", "yoga", 18),
                TemplateDaySchedule("TUE", "Steady Nasal-Breath Mountain Walk", "endurance", 20),
                TemplateDaySchedule("WED", "Balance & Core Alignment", "yoga", 16),
                TemplateDaySchedule("THU", "Breath & Focus Recovery Reset", "recovery", 12),
                TemplateDaySchedule("FRI", "Total Concentration Conditioning", "fitness", 20),
                TemplateDaySchedule("SAT", "Restorative Wisteria Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Quiet Sanctuary Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "light_balanced",
            franchiseName = "Demon Slayer",
            heroCharacterName = "Tanjiro Kamado",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Nezuko Kamado", "Resilient Protector", "Restorative Sleep Rhythm & Explosive Kick Power", "Dynamic Glute Bridge Flow"),
                RelatedAnimeCharacter("Zenitsu Agatsuma", "Thunder Breathing", "Single-Form Repetition & Explosive First Step", "First-Form Sprint Bursts"),
                RelatedAnimeCharacter("Inosuke Hashibira", "Beast Breathing", "Deep Joint Flexibility & Rugged Core Strength", "Animal Crawl Mobility Flow")
            )
        ),

        // 7. Attack on Titan — Eren Yeager
        AnimeWorkoutTemplate(
            id = "anime_levi_scout",
            lotCode = "WORLD 07",
            name = "Survey Corps Core & Agility",
            inspiration = "Attack on Titan • Eren Yeager",
            focusTag = "Agility",
            tagline = "Founding Titan resolve, ODM-grade core bracing, clean pulling & dawn discipline.",
            summary = "Ascend the Survey Corps Wall Skyline: forge steel-core stabilization, clean pulling posture, agile lower-body control, and relentless drive inspired by Eren Yeager and the Survey Corps.",
            difficultyLabel = "Founding Titan • Core + Pulling",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_07_attack_on_titan,
            accentColor = Color(0xFFB91C1C),
            beginnerScaling = listOf(
                "ODM Core Bracing & Dead-Bug Control: 2 sets x 12",
                "Inverted Table / Towel Rows & Incline Push-Ups: 2 sets x 10",
                "Reverse Lunges & Quick-Step Footwork: 2 sets x 10/leg",
                "Scout Cadence Brisk Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Pull-Ups or Towel Rows + Forearm Plank: 3 sets x 10 / 40s",
                "Alternating Lunges & Cross-Body Climbers: 3 sets x 12",
                "Controlled Push-Ups & Bench Dips: 3 sets x 12",
                "Scout Regiment Endurance Jog: 20 min"
            ),
            heroScaling = listOf(
                "Pull-Ups + Hollow-Body Core Holds: 4 sets",
                "Split Squats & Rapid Agility Footwork: 4 rounds x 45s",
                "Tempo Push-Ups + Pike Push-Ups: 4 sets x 14",
                "Endurance Run + Spine Decompression: 25 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "ODM Core & Back Pulling Control", "fitness", 22),
                TemplateDaySchedule("TUE", "Wall Skyline Cadence Run", "endurance", 20),
                TemplateDaySchedule("WED", "Scout Hip & Shoulder Mobility", "yoga", 15),
                TemplateDaySchedule("THU", "Lower-Body Balance & Footwork", "fitness", 22),
                TemplateDaySchedule("FRI", "Survey Corps Full Conditioning", "fitness", 24),
                TemplateDaySchedule("SAT", "Calm Reset & Posture Unwind", "recovery", 15),
                TemplateDaySchedule("SUN", "Protected Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "heroine_grace_fuel",
            franchiseName = "Attack on Titan",
            heroCharacterName = "Eren Yeager",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Mikasa Ackerman", "Elite Soldier", "Dawn Discipline, Agile Footwork & Protective Stamina", "Crimson Scarf Split Squats"),
                RelatedAnimeCharacter("Levi Ackerman", "Humanity's Strongest", "Surgical Core Control, Pulling & Zero-Clutter Grit", "ODM Spinning Pull Circuit"),
                RelatedAnimeCharacter("Armin Arlert", "Colossal Titan", "Strategic Pacing, Endurance & Recovery Planning", "Tactical Endurance March")
            )
        ),

        // 8. Bleach — Ichigo Kurosaki
        AnimeWorkoutTemplate(
            id = "anime_ichigo_reaper",
            lotCode = "WORLD 08",
            name = "Soul Reaper Spirit Conditioning",
            inspiration = "Bleach • Ichigo Kurosaki",
            focusTag = "Strength",
            tagline = "Explosive Bankai power, rotational sword-core strength & sharp spirit stamina.",
            summary = "Train inside the Soul Society Shrine: develop explosive upper-body drive, rotational core armor, and calm warrior focus inspired by Substitute Soul Reaper Ichigo Kurosaki.",
            difficultyLabel = "Soul Captain • Power + Speed",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_08_bleach,
            accentColor = Color(0xFFE11D48),
            beginnerScaling = listOf(
                "Sword-Stance Squat & Posture Openers: 2 sets x 12",
                "Incline Push-Ups & Towel Back Rows: 2 sets x 10",
                "Rotational Core Taps & Glute Bridges: 2 sets x 12",
                "Soul Cadence Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Crisp Push-Ups + Overhead Pike-Ups: 3 sets x 12",
                "Lunges & Rotational Core Planks: 3 sets x 12/side",
                "Step Burpees & Mountain Climbers: 3 rounds x 35s",
                "Shrine Endurance Run / Intervals: 20 min"
            ),
            heroScaling = listOf(
                "Getsuga Tempo Push-Ups & Pull-Ups: 4 sets x 12–15",
                "Explosive Squat-to-Reach + Lunges: 4 sets x 16",
                "V-Ups & Side Plank Holds: 4 sets x 45s",
                "Bankai High-Pace Conditioning: 25 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Shikai Upper-Body & Core Armor", "fitness", 22),
                TemplateDaySchedule("TUE", "Flash-Step Agility & Intervals", "endurance", 20),
                TemplateDaySchedule("WED", "Inner-World Breath & Yoga", "yoga", 15),
                TemplateDaySchedule("THU", "Bankai Leg Power & Lunges", "fitness", 22),
                TemplateDaySchedule("FRI", "Full Soul Reaper Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Shrine Recovery & Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Soul Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "monarch_fuel",
            franchiseName = "Bleach",
            heroCharacterName = "Ichigo Kurosaki",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Rukia Kuchiki", "Frost Tactician", "Crisp Form Control, Balance & Calm Breath", "Glacier Posture Flow"),
                RelatedAnimeCharacter("Byakuya Kuchiki", "Division 6 Captain", "Elegant Precision, Poise & Flash-Step Agility", "Senbonzakura Stance Control"),
                RelatedAnimeCharacter("Kenpachi Zaraki", "Division 11 Captain", "Raw Compound Strength & Iron Endurance", "Heavy Tempo Squat Sets")
            )
        ),

        // 9. One Piece — Monkey D. Luffy
        AnimeWorkoutTemplate(
            id = "anime_luffy_pirate",
            lotCode = "WORLD 09",
            name = "Grand Line Gear Conditioning",
            inspiration = "One Piece • Monkey D. Luffy",
            focusTag = "Calisthenics",
            tagline = "Sunlit deck calisthenics, elastic joint mobility, joyful stamina & boundless crew energy.",
            summary = "Set sail on the Grand Line Sun Deck: build elastic full-body mobility, upbeat bodyweight strength, and tireless adventure stamina inspired by Captain Monkey D. Luffy.",
            difficultyLabel = "Grand Line • Mobility + Calisthenics",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_09_one_piece,
            accentColor = Color(0xFF0284C7),
            beginnerScaling = listOf(
                "Elastic Full-Joint Mobility Circles: 5 min",
                "Bodyweight Squats & Incline Push-Ups: 2 sets x 12",
                "Star-Step Cardio & Glute Bridges: 2 rounds x 30s",
                "Sun-Deck Brisk Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Gear-2 Tempo Push-Ups & Squats: 3 sets x 15",
                "Dynamic Lunges & Chair Dips: 3 sets x 12",
                "Mountain Climbers & Core Planks: 3 rounds x 35s",
                "Voyage Stamina Run / Intervals: 20 min"
            ),
            heroScaling = listOf(
                "Gear-5 Elastic Vinyasa + Calisthenics Flow: 15 min",
                "Push-Ups, Pike-Ups & Pull-Ups Circuit: 4 sets",
                "Full Burpees & Core V-Ups: 4 sets x 14",
                "Grand Line Endurance Run: 25 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Sun-Deck Upper & Core Calisthenics", "fitness", 20),
                TemplateDaySchedule("TUE", "Gear-2 Cardio & Agility", "endurance", 20),
                TemplateDaySchedule("WED", "Elastic Joint & Spine Yoga", "yoga", 16),
                TemplateDaySchedule("THU", "Voyage Leg Strength & Balance", "fitness", 20),
                TemplateDaySchedule("FRI", "Grand Line Crew Full Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Ocean Breeze Stretch & Walk", "recovery", 15),
                TemplateDaySchedule("SUN", "Crew Banquet & Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean",
            franchiseName = "One Piece",
            heroCharacterName = "Monkey D. Luffy",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Roronoa Zoro", "Three-Sword Master", "Heavy Upper-Body Strength, Grip & Iron Core", "Three-Sword Push & Row Split"),
                RelatedAnimeCharacter("Sanji", "Black Leg Chef", "Explosive Leg Power, Balance & Balanced Fuel", "Diable Split-Squat Tempo"),
                RelatedAnimeCharacter("Shanks", "Red-Haired Emperor", "Calm Conqueror's Poise, Balance & Core Presence", "Haki Core Stability Hold")
            )
        ),

        // 10. Black Clover — Asta
        AnimeWorkoutTemplate(
            id = "anime_asta_antimagic",
            lotCode = "WORLD 10",
            name = "Anti-Magic Calisthenics Grit",
            inspiration = "Black Clover • Asta",
            focusTag = "Strength",
            tagline = "Zero shortcuts, pure bodyweight grit — relentless push-ups, pull-ups, squats & core.",
            summary = "Train at the Five-Leaf Grimoire Tower: channel Asta's legendary 'surpass your limits' bodyweight work ethic with structured progression and healthy recovery.",
            difficultyLabel = "Magic Knight • Pure Grit",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_10_black_clover,
            accentColor = Color(0xFF991B1B),
            beginnerScaling = listOf(
                "Incline Push-Ups & Towel Pull Rows: 2 sets x 10",
                "Bodyweight Squats & Glute Bridges: 2 sets x 14",
                "Forearm Plank Hold: 2 sets x 25 sec",
                "Steady Grit Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Clean Push-Ups & Bench Dips: 3 sets x 14",
                "Pull-Ups / Inverted Rows & Pike-Ups: 3 sets x 10",
                "Squats, Lunges & Hollow Plank: 3 sets x 16",
                "Black Bulls Conditioning Walk/Jog: 20 min"
            ),
            heroScaling = listOf(
                "High-Volume Push-Ups + Pike Push-Ups: 4 sets x 16",
                "Pull-Ups & Parallel/Chair Dips: 4 sets x 12",
                "Tempo Squats & Burpee Finisher: 4 sets",
                "Full Mobility & Shoulder Decompression: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Black Bulls Push & Core Grit", "fitness", 22),
                TemplateDaySchedule("TUE", "Magic Knight Stamina Run", "endurance", 20),
                TemplateDaySchedule("WED", "Dojo Mobility & Grip Recovery", "yoga", 15),
                TemplateDaySchedule("THU", "Anti-Magic Pull & Leg Power", "fitness", 22),
                TemplateDaySchedule("FRI", "Surpass-Your-Limits Full Circuit", "fitness", 25),
                TemplateDaySchedule("SAT", "Light Recovery Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Clover Kingdom Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "monarch_fuel",
            franchiseName = "Black Clover",
            heroCharacterName = "Asta",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Yami Sukehiro", "Black Bulls Captain", "Heavy Compound Strength & Calm Stance", "Dark Cloaked Pull-Up Set"),
                RelatedAnimeCharacter("Yuno Grinberryall", "Wind Spirit Prodigy", "Effortless Speed, Breath & Balance", "Spirit Dive Agility Flow"),
                RelatedAnimeCharacter("Noelle Silva", "Valkyrie Guard", "Graceful Core Control & Steady Progression", "Sea Dragon Posture Flow")
            )
        ),

        // 11. Fairy Tail — Natsu Dragneel
        AnimeWorkoutTemplate(
            id = "anime_natsu_dragon",
            lotCode = "WORLD 11",
            name = "Fire Dragon Slayer Conditioning",
            inspiration = "Fairy Tail • Natsu Dragneel",
            focusTag = "Cardio & Speed",
            tagline = "High-energy guild circuits, fiery stamina intervals & upbeat camaraderie workouts.",
            summary = "Ignite your session at Magnolia Flame Guild: combine fiery full-body circuits, explosive cardio bursts, and invigorating mobility flows inspired by Natsu Dragneel.",
            difficultyLabel = "Dragon Slayer • Fiery Cardio",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_11_fairy_tail,
            accentColor = Color(0xFFEA580C),
            beginnerScaling = listOf(
                "Warm-Up Star Steps & Arm Circles: 3 min",
                "Incline Push-Ups & Bodyweight Squats: 2 sets x 12",
                "Step-Back Burpees & Plank Taps: 2 rounds x 30s",
                "Guild Hall Brisk Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Fire Dragon Push-Ups & Pike-Ups: 3 sets x 12",
                "Mountain Climbers & High-Knees: 4 rounds x 35s",
                "Alternating Lunges & Core V-Ups: 3 sets x 14",
                "Magnolia Tempo Jog / Intervals: 20 min"
            ),
            heroScaling = listOf(
                "Roar Conditioning Circuit (Burpees + Squats + Push-Ups): 4 rounds",
                "Explosive Lunges & Cross Climbers: 4 sets x 45s",
                "Dips & Inverted Rows Superset: 4 sets x 12",
                "Cool-Down Breath & Hip Flow: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Dragon Flame Upper & Cardio", "fitness", 20),
                TemplateDaySchedule("TUE", "Magnolia Sprint-Walk Stamina", "endurance", 20),
                TemplateDaySchedule("WED", "Guild Recovery Yoga & Breath", "yoga", 15),
                TemplateDaySchedule("THU", "Fire-Drive Legs & Core", "fitness", 22),
                TemplateDaySchedule("FRI", "S-Class Guild Quest Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Active Stretch & Mobility", "recovery", 15),
                TemplateDaySchedule("SUN", "Guild Feast & Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean",
            franchiseName = "Fairy Tail",
            heroCharacterName = "Natsu Dragneel",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Erza Scarlet", "Titania", "Armored Posture, Discipline & Balanced Strength", "Requip Full-Body Circuit"),
                RelatedAnimeCharacter("Gray Fullbuster", "Ice-Make Mage", "Cool Composure, Isometric Core & Breath Control", "Ice-Make Plank Matrix"),
                RelatedAnimeCharacter("Lucy Heartfilia", "Celestial Spirit Mage", "Daily Journaling, Consistency & Balanced Rhythm", "Star-Dress Mobility Flow")
            )
        ),

        // 12. Hunter x Hunter — Gon Freecss
        AnimeWorkoutTemplate(
            id = "anime_gon_nen",
            lotCode = "WORLD 12",
            name = "Hunter Exam Nen Conditioning",
            inspiration = "Hunter x Hunter • Gon Freecss",
            focusTag = "Endurance",
            tagline = "Outdoor adventure stamina, raw natural athleticism & focused Nen breath training.",
            summary = "Train in the Whale Island Nen Forest: build natural outdoor endurance, explosive leg spring, and focused Ren/Ten breath awareness inspired by Hunter Gon Freecss.",
            difficultyLabel = "Star Hunter • Endurance + Focus",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_12_hunter_x_hunter,
            accentColor = Color(0xFF059669),
            beginnerScaling = listOf(
                "Ten Focus Breath & Forest Mobility: 4 min",
                "Bodyweight Squats & Reverse Lunges: 2 sets x 12",
                "Incline Push-Ups & Bird-Dog Core: 2 sets x 10",
                "Hunter Exam Endurance Walk: 15 min"
            ),
            steadyScaling = listOf(
                "Jajanken Push-Ups, Squats & Core Triad: 3 sets x 14",
                "High-Knees & Agility Footwork: 3 rounds x 40s",
                "Plank Hold & Glute Bridges: 3 sets x 40s",
                "Forest Endurance Jog / Walk: 22 min"
            ),
            heroScaling = listOf(
                "Hunter Exam Marathon Intervals: 28 min",
                "Explosive Squat-to-Reach + Lunges: 4 sets x 18",
                "Pull-Ups, Dips & Pike Push-Ups: 4 sets x 12",
                "Ren Breath Calm Recovery Flow: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Jajanken Full-Body Triad", "fitness", 22),
                TemplateDaySchedule("TUE", "Hunter Exam Endurance Run", "endurance", 24),
                TemplateDaySchedule("WED", "Ten & Zetsu Breath Yoga", "yoga", 16),
                TemplateDaySchedule("THU", "Whale Island Leg Agility", "fitness", 20),
                TemplateDaySchedule("FRI", "Star Hunter Stamina Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Nature Walk & Joint Unwind", "recovery", 15),
                TemplateDaySchedule("SUN", "Island Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "light_balanced",
            franchiseName = "Hunter x Hunter",
            heroCharacterName = "Gon Freecss",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Killua Zoldyck", "Godspeed", "Lightning Footwork, Reflexes & Agile Core", "Godspeed Lateral Drills"),
                RelatedAnimeCharacter("Kurapika", "Chain User", "Calm Precision, Grip Strength & Focus", "Judgment Balance Sequence"),
                RelatedAnimeCharacter("Hisoka Morow", "The Magician", "Elastic Mobility, Balance & Creative Agility", "Bungee Core Flow")
            )
        ),

        // 13. My Hero Academia — Izuku Midoriya
        AnimeWorkoutTemplate(
            id = "anime_deku_ofa",
            lotCode = "WORLD 13",
            name = "One For All Full Cowling",
            inspiration = "My Hero Academia • Izuku Midoriya",
            focusTag = "Calisthenics",
            tagline = "Progressive 5% to 100% vessel conditioning, Shoot Style leg power & Plus Ultra heart.",
            summary = "Train on the U.A. Hero Training Ground: build a resilient athletic vessel step by step with Deku's Shoot Style leg conditioning, core bracing, and progressive overload.",
            difficultyLabel = "Plus Ultra • Progressive Scaling",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_13_my_hero_academia,
            accentColor = Color(0xFF10B981),
            beginnerScaling = listOf(
                "5% Vessel Warm-Up & Hip Mobility: 4 min",
                "Chair-Tap Squats & Reverse Lunges: 2 sets x 12",
                "Incline Push-Ups & Forearm Plank: 2 sets x 10 / 25s",
                "Takoba Beach Brisk Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Shoot Style Squats & Split Lunges: 3 sets x 15",
                "Full Cowling Push-Ups & Pike-Ups: 3 sets x 12",
                "Mountain Climbers & Hollow Plank: 3 rounds x 35s",
                "U.A. Track Stamina Intervals: 20 min"
            ),
            heroScaling = listOf(
                "20% Shoot Style Lower-Body Power Circuit: 4 sets x 18",
                "Tempo Push-Ups, Pull-Ups & Dips: 4 sets x 12",
                "Athletic Burpees & V-Ups Finisher: 4 sets x 14",
                "Hero Recovery Stretch & Notebook Check: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Shoot Style Legs & Agility", "fitness", 22),
                TemplateDaySchedule("TUE", "Takoba Beach Stamina Run", "endurance", 20),
                TemplateDaySchedule("WED", "Vessel Mobility & Posture Yoga", "yoga", 16),
                TemplateDaySchedule("THU", "Full Cowling Upper & Core", "fitness", 22),
                TemplateDaySchedule("FRI", "Plus Ultra Hero Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Recovery Stretch & Progress Notes", "recovery", 15),
                TemplateDaySchedule("SUN", "U.A. Dorm Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "monarch_fuel",
            franchiseName = "My Hero Academia",
            heroCharacterName = "Izuku Midoriya",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Katsuki Bakugo", "Explosive Striker", "High-Intensity Bursts & Shoulder Power", "Howitzer Pike-Up Circuit"),
                RelatedAnimeCharacter("Shoto Todoroki", "Half-Cold Half-Hot", "Balanced Tempo, Breathing & Recovery Control", "Equilibrium Core Flow"),
                RelatedAnimeCharacter("All Might", "Symbol of Peace", "Foundational Vessel Strength & Positive Mentorship", "Beach Cleanup Fundamentals")
            )
        ),

        // 14. Death Note — Light Yagami
        AnimeWorkoutTemplate(
            id = "anime_light_tactician",
            lotCode = "WORLD 14",
            name = "Tactician Focus & Posture",
            inspiration = "Death Note • Light Yagami",
            focusTag = "Breath & Yoga",
            tagline = "Razor-sharp study posture, tactical desk resets, calm breath & minimalist fitness.",
            summary = "Enter the Midnight Tactician Study: engineered for high-focus students and thinkers who want upright posture, clear blood flow, brisk precision workouts, and zero wasted minutes.",
            difficultyLabel = "Tactician • Desk + Clarity",
            xpMark = "+55 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 15,
            posterRes = R.drawable.img_tpl_14_death_note,
            accentColor = Color(0xFF475569),
            beginnerScaling = listOf(
                "Thoracic Desk Posture & Neck Release: 4 min",
                "Precision Push-Ups & Bodyweight Squats: 2 sets x 10",
                "Single-Leg Balance & Plank Alignment: 2 sets x 30s",
                "Clear-Mind Brisk Walk: 10 min"
            ),
            steadyScaling = listOf(
                "Minimalist 15-Min Full-Body Precision Circuit: 3 rounds",
                "Tennis-Inspired Footwork & Lunges: 3 sets x 12",
                "Spine Lengthening & Core Control: 6 min",
                "Box Breathing Mental Clarity Reset: 4 min"
            ),
            heroScaling = listOf(
                "High-Efficiency EMOM (Push-Ups, Squats, Planks): 16 min",
                "Single-Leg Balance & Thoracic Flow: 8 min",
                "Crisp Tennis-Pace Stamina Intervals: 20 min",
                "Evening Digital-Sunset Decompression: 8 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Precision Minimalist Full Body", "fitness", 15),
                TemplateDaySchedule("TUE", "Study Desk Posture & Yoga Reset", "yoga", 14),
                TemplateDaySchedule("WED", "Tennis Agility & Brisk Walk", "endurance", 18),
                TemplateDaySchedule("THU", "Calm Breath & Focus Recovery", "recovery", 12),
                TemplateDaySchedule("FRI", "Tactician Core & Strength", "fitness", 18),
                TemplateDaySchedule("SAT", "Screen-Free Clarity Walk", "endurance", 15),
                TemplateDaySchedule("SUN", "Strategic Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "serenity_mind_fuel",
            franchiseName = "Death Note",
            heroCharacterName = "Light Yagami",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("L Lawliet", "Greatest Detective", "Deep Hip Mobility, Squat Flexibility & Sharp Focus", "Detective Deep-Squat Mobility"),
                RelatedAnimeCharacter("Ryuk", "Shinigami", "Loose Joint Unwind & Evening Reset Strolls", "Midnight Posture Release"),
                RelatedAnimeCharacter("Misa Amane", "Second Kira", "High-Tempo Rhythm Cardio & Energetic Posture", "Spotlight Cardio Cadence")
            )
        ),

        // 15. Tokyo Ghoul — Ken Kaneki
        AnimeWorkoutTemplate(
            id = "anime_kaneki_ghoul",
            lotCode = "WORLD 15",
            name = "20th Ward Resilience Protocol",
            inspiration = "Tokyo Ghoul • Ken Kaneki",
            focusTag = "Agility",
            tagline = "Noir urban agility, resilient core endurance, calm breath control & quiet strength.",
            summary = "Move through the 20th Ward Neon Rain: transform quiet resolve into supple agility, resilient core strength, and steady cardiovascular control inspired by Ken Kaneki.",
            difficultyLabel = "Awakened • Resilience + Agility",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_15_tokyo_ghoul,
            accentColor = Color(0xFFBE123C),
            beginnerScaling = listOf(
                "Quiet Posture & Shoulder Mobility Flow: 4 min",
                "Incline Push-Ups & Reverse Lunges: 2 sets x 10",
                "Dead-Bug Core & Glute Bridges: 2 sets x 12",
                "Evening Calm Rhythm Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Controlled Tempo Push-Ups & Pike-Ups: 3 sets x 12",
                "Shadow Footwork & Cross Climbers: 3 rounds x 35s",
                "Alternating Lunges & Side Planks: 3 sets x 12",
                "Urban Cadence Endurance Run: 20 min"
            ),
            heroScaling = listOf(
                "Awakened Full-Body Calisthenics Circuit: 4 rounds",
                "Deep Split Squats & Agile Pivot Footwork: 4 sets",
                "Pull-Ups/Rows & Hollow Core Holds: 4 sets",
                "Anteiku Evening Calm Stretch: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "20th Ward Agility & Core", "fitness", 20),
                TemplateDaySchedule("TUE", "Neon Rain Cadence Run", "endurance", 20),
                TemplateDaySchedule("WED", "Anteiku Breath & Spine Yoga", "yoga", 15),
                TemplateDaySchedule("THU", "Resilience Upper & Pull Control", "fitness", 22),
                TemplateDaySchedule("FRI", "Awakened Full Conditioning", "fitness", 24),
                TemplateDaySchedule("SAT", "Quiet Recovery & Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Sanctuary Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "heroine_grace_fuel",
            franchiseName = "Tokyo Ghoul",
            heroCharacterName = "Ken Kaneki",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Touka Kirishima", "20th Ward Sprinter", "Explosive Sprint Agility & Leg Conditioning", "Wing-Step Sprint Drills"),
                RelatedAnimeCharacter("Juzou Suzuya", "Acrobatic Striker", "Dynamic Flexibility, Balance & Rapid Footwork", "Stitched Agility Flow"),
                RelatedAnimeCharacter("Rize Kamishiro", "Binge Eater", "Calm Poise, Core Control & High-Focus Tempo", "Crimson Core Stability")
            )
        ),

        // 16. Dandadan — Okarun
        AnimeWorkoutTemplate(
            id = "anime_dandadan_okarun",
            lotCode = "WORLD 16",
            name = "Turbo-Possessed Velocity",
            inspiration = "Dandadan • Okarun",
            focusTag = "Cardio & Speed",
            tagline = "All-out sprint conditioning, elastic ankle speed, explosive core & unstoppable heart.",
            summary = "Enter the Turbo Spirit Torii Shrine: go all-out like Okarun with progressive bodyweight push-ups, elastic squat-sprints, agility footwork, and smart tendon recovery.",
            difficultyLabel = "Turbo-Possessed • Speed + Grit",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_16_dandadan,
            accentColor = Color(0xFFD946EF),
            beginnerScaling = listOf(
                "Ankle & Hip Speed Prep + Star Steps: 3 min",
                "Incline Push-Ups & Bodyweight Squats: 2 sets x 12",
                "High-Knee March & Forearm Plank: 2 rounds x 30s",
                "Turbo Cadence Walk / Easy Jog: 12 min"
            ),
            steadyScaling = listOf(
                "All-Out High-Knees & Mountain Climbers: 4 rounds x 35s",
                "Crisp Push-Ups & Deep Tempo Squats: 3 sets x 15",
                "Alternating Reverse Lunges & Hollow Core: 3 sets x 14",
                "Torii Gate Interval Run: 18 min"
            ),
            heroScaling = listOf(
                "100 km/h Sprint-Walk Interval Bursts: 22 min",
                "Full-Throttle Push-Ups, Squats & Burpees: 4 rounds",
                "Explosive Split Lunges & Core V-Ups: 4 sets x 16",
                "Shrine Mobility & Calf Decompression: 8 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "All-Out Push, Squat & Core Conditioning", "fitness", 20),
                TemplateDaySchedule("TUE", "Turbo Spirit Sprint Intervals", "endurance", 20),
                TemplateDaySchedule("WED", "Psychic Balance & Tendon Yoga", "yoga", 15),
                TemplateDaySchedule("THU", "Elastic Lower-Body & Agility", "fitness", 20),
                TemplateDaySchedule("FRI", "Full-Throttle Yokai Circuit", "fitness", 22),
                TemplateDaySchedule("SAT", "Shrine Recovery Walk & Stretch", "recovery", 14),
                TemplateDaySchedule("SUN", "Rest & Recharge Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean",
            franchiseName = "Dandadan",
            heroCharacterName = "Okarun",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Momo Ayase", "Psychic Medium", "Sharp Reflexes, Core Poise & Protective Balance", "Psychic Guard Stance Flow"),
                RelatedAnimeCharacter("Turbo Granny", "Yokai Spirit", "Blistering Cadence Speed & Leg Turnover", "100 km/h High-Knee Sprints"),
                RelatedAnimeCharacter("Seiko Ayase", "Spirit Medium", "Grounded Athletic Power & Unshakeable Posture", "Shrine Bat-Swing Core Rotation")
            )
        ),

        // 17. Chainsaw Man — Denji
        AnimeWorkoutTemplate(
            id = "anime_denji_chainsaw",
            lotCode = "WORLD 17",
            name = "Ripcord High-Rev Circuit",
            inspiration = "Chainsaw Man • Denji",
            focusTag = "Cardio & Speed",
            tagline = "Fast-revving metabolic circuits, gritty functional strength & simple hearty recovery.",
            summary = "Fire up the Industrial Spark Yard: short, high-revving bodyweight circuits built around raw functional grit, explosive movement, and no-nonsense simplicity inspired by Denji.",
            difficultyLabel = "High-Rev • Functional Grit",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_17_chainsaw_man,
            accentColor = Color(0xFFD97706),
            beginnerScaling = listOf(
                "Ripcord Warm-Up (Star Steps & Arm Swings): 3 min",
                "Incline Push-Ups & Bodyweight Squats: 2 sets x 12",
                "Step-Back Burpees & Plank Hold: 2 rounds x 25s",
                "Brisk Street Walk: 12 min"
            ),
            steadyScaling = listOf(
                "High-Rev Push-Ups, Squats & Climbers: 3 rounds x 35s",
                "Athletic Burpees & Alternating Lunges: 3 sets x 12",
                "Bench Dips & Core V-Ups: 3 sets x 12",
                "Interval Run / Fast Walk: 18 min"
            ),
            heroScaling = listOf(
                "Full-Throttle Ripcord Circuit (5 Stations): 4 rounds",
                "Explosive Burpees & Mountain Climbers: 4 rounds x 45s",
                "Pull-Ups/Rows & Pike Push-Ups: 4 sets x 12",
                "Industrial Cool-Down Mobility: 8 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Ripcord Upper & Core Circuit", "fitness", 20),
                TemplateDaySchedule("TUE", "High-Rev Stamina Intervals", "endurance", 18),
                TemplateDaySchedule("WED", "Joint Reset & Hip Mobility", "yoga", 14),
                TemplateDaySchedule("THU", "Spark-Yard Leg Power", "fitness", 20),
                TemplateDaySchedule("FRI", "Full-Throttle Devil Hunter Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Light Walk & Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Toast & Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "home_everyday",
            franchiseName = "Chainsaw Man",
            heroCharacterName = "Denji",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Makima", "Control Director", "Calm Authority, Upright Posture & Precision Pacing", "Zero-Wasted-Motion Core Control"),
                RelatedAnimeCharacter("Power", "Fiend Brawler", "Playful High-Energy Sprints & Explosive Jumps", "Wild Sprint Bursts"),
                RelatedAnimeCharacter("Aki Hayakawa", "Division 4 Tactician", "Clean Morning Routine, Posture & Structured Cardio", "Morning Precision Run")
            )
        ),

        // 18. Boruto — Boruto Uzumaki
        AnimeWorkoutTemplate(
            id = "anime_boruto_karma",
            lotCode = "WORLD 18",
            name = "Next-Gen Karma Agility",
            inspiration = "Boruto • Boruto Uzumaki",
            focusTag = "Agility",
            tagline = "Modern shinobi footwork, crisp balance combos, dynamic mobility & fast reflexes.",
            summary = "Step into the Shinobi Tech Arena: blend modern athletic agility drills, explosive balance transitions, and smart recovery habits inspired by Boruto Uzumaki.",
            difficultyLabel = "Next-Gen • Speed + Balance",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 18,
            posterRes = R.drawable.img_tpl_18_boruto,
            accentColor = Color(0xFF0EA5E9),
            beginnerScaling = listOf(
                "Quick-Step Agility Footwork & Balance: 3 rounds x 30s",
                "Incline Push-Ups & Bodyweight Squats: 2 sets x 12",
                "Single-Leg Tree Hold & Glute Bridges: 2 sets",
                "Steady Cadence Walk / Jog: 12 min"
            ),
            steadyScaling = listOf(
                "Karma Lateral Shuffles & High-Knees: 4 rounds x 35s",
                "Push-Ups, Pike-Ups & Lunges Combo: 3 sets x 12",
                "Cross-Body Climbers & Plank: 3 sets x 35s",
                "Shinobi Speed Intervals: 18 min"
            ),
            heroScaling = listOf(
                "Next-Gen Agility & Plyo-Control Flow: 4 rounds",
                "Tempo Push-Ups, Dips & Pull Rows: 4 sets x 14",
                "Split Squats & Explosive V-Ups: 4 sets x 15",
                "Cool-Down Spine & Ankle Mobility: 8 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Karma Footwork & Agility", "fitness", 18),
                TemplateDaySchedule("TUE", "Tech-Arena Cardio Intervals", "endurance", 18),
                TemplateDaySchedule("WED", "Shinobi Balance & Flow Yoga", "yoga", 15),
                TemplateDaySchedule("THU", "Upper & Core Precision", "fitness", 20),
                TemplateDaySchedule("FRI", "Next-Gen Full Athletic Circuit", "fitness", 22),
                TemplateDaySchedule("SAT", "Active Recovery Mobility", "recovery", 14),
                TemplateDaySchedule("SUN", "Village Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean",
            franchiseName = "Boruto",
            heroCharacterName = "Boruto Uzumaki",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Kawaki", "Karma Rival", "Raw Explosive Push-Pull Grit & Core Armor", "Karma Burst Push-Up Circuit"),
                RelatedAnimeCharacter("Sarada Uchiha", "Sharingan Ace", "Visual Focus, Precision Squats & Core Control", "Precision Focus Lunges"),
                RelatedAnimeCharacter("Mitsuki", "Sage Mobility", "Supple Spine Flexibility & Calm Breathwork", "Serpent Spine Mobility Flow")
            )
        ),

        // 19. Dr. Stone — Senku Ishigami
        AnimeWorkoutTemplate(
            id = "anime_senku_science",
            lotCode = "WORLD 19",
            name = "Kingdom of Science Formula",
            inspiration = "Dr. Stone • Senku Ishigami",
            focusTag = "Consistency",
            tagline = "10-billion-percent science-backed progression, optimal rest ratios & biomechanics.",
            summary = "Enter the Kingdom of Science Lab: train with clean exercise science — structured progressive overload, ideal rest-timer ratios, spinal biomechanics, and measurable recovery.",
            difficultyLabel = "Science-Backed • Smart Progression",
            xpMark = "+60 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 18,
            posterRes = R.drawable.img_tpl_19_dr_stone,
            accentColor = Color(0xFF16A34A),
            beginnerScaling = listOf(
                "Biomechanics Joint Warm-Up (Ankles to Neck): 4 min",
                "Controlled 3-1-1 Tempo Push-Ups & Squats: 2 sets x 10",
                "Glute Bridge & Dead-Bug Spinal Bracing: 2 sets x 12",
                "Zone-2 Aerobic Foundation Walk: 15 min"
            ),
            steadyScaling = listOf(
                "Hypertrophy Tempo Push-Ups & Pike-Ups: 3 sets x 12",
                "Full-Range Squats & Reverse Lunges: 3 sets x 14",
                "Isometric Forearm Plank (45s) & Rows: 3 sets",
                "Zone-2 Aerobic Run / Brisk Walk: 20 min"
            ),
            heroScaling = listOf(
                "Evidence-Based Compound Circuit (Push, Pull, Squat, Hinge): 4 sets",
                "Controlled Time-Under-Tension Core: 4 sets x 45s",
                "Polarized Aerobic Conditioning: 25 min",
                "Parasympathetic Breath Cool-Down: 8 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Compound Biomechanics Push & Core", "fitness", 18),
                TemplateDaySchedule("TUE", "Zone-2 Aerobic Mitochondria Base", "endurance", 20),
                TemplateDaySchedule("WED", "Joint Range & Posture Mobility", "yoga", 15),
                TemplateDaySchedule("THU", "Compound Lower-Body & Pull", "fitness", 20),
                TemplateDaySchedule("FRI", "10-Billion-Percent Full Circuit", "fitness", 22),
                TemplateDaySchedule("SAT", "Active Recovery & Biomarker Log", "recovery", 14),
                TemplateDaySchedule("SUN", "Supercompensation Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "mindful_veg",
            franchiseName = "Dr. Stone",
            heroCharacterName = "Senku Ishigami",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Chrome", "Science Explorer", "Curious Daily Consistency & Trail Stamina", "Discovery Cadence Walk"),
                RelatedAnimeCharacter("Kohaku", "Lioness Scout", "Explosive Agility, Sprint Speed & Mobility", "Kingdom Scout Agility Flow"),
                RelatedAnimeCharacter("Tsukasa Shishio", "Apex Strength", "Heavy Calisthenics & Functional Upper Power", "Apex Compound Push-Pull")
            )
        ),

        // 20. The Seven Deadly Sins — Meliodas
        AnimeWorkoutTemplate(
            id = "anime_meliodas_wrath",
            lotCode = "WORLD 20",
            name = "Full Counter Power & Poise",
            inspiration = "The Seven Deadly Sins • Meliodas",
            focusTag = "Strength",
            tagline = "Compact explosive power, calm counter-balance stance & steady tavern-to-peak stamina.",
            summary = "Train along Britannia Highland Ridge: combine explosive compact bodyweight strength, balanced counter-stance agility, and buoyant recovery inspired by Captain Meliodas.",
            difficultyLabel = "Dragon's Sin of Wrath • Power + Balance",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_20_seven_deadly_sins,
            accentColor = Color(0xFFCA8A04),
            beginnerScaling = listOf(
                "Counter-Stance Squats & Hip Openers: 2 sets x 12",
                "Incline Push-Ups & Bench Dips: 2 sets x 10",
                "Core Plank & Glute Bridges: 2 sets x 30s",
                "Highland Brisk Walk: 12 min"
            ),
            steadyScaling = listOf(
                "Full Counter Push-Ups & Pike-Ups: 3 sets x 14",
                "Alternating Lunges & Pull Rows: 3 sets x 12",
                "Mountain Climbers & V-Ups: 3 sets x 35s",
                "Britannia Ridge Stamina Jog: 20 min"
            ),
            heroScaling = listOf(
                "Dragon Sin Full-Body Power Circuit: 4 rounds",
                "Tempo Push-Ups, Dips & Pull-Ups: 4 sets x 14",
                "Split Squats & Explosive Burpees: 4 sets x 14",
                "Highland Mobility & Breath Reset: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Full Counter Upper & Core", "fitness", 20),
                TemplateDaySchedule("TUE", "Highland Ridge Stamina Run", "endurance", 20),
                TemplateDaySchedule("WED", "Counter-Stance Balance Yoga", "yoga", 15),
                TemplateDaySchedule("THU", "Lower-Body Drive & Agility", "fitness", 20),
                TemplateDaySchedule("FRI", "Captain Full-Power Circuit", "fitness", 24),
                TemplateDaySchedule("SAT", "Boar Hat Recovery Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Tavern Feast & Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "monarch_fuel",
            franchiseName = "The Seven Deadly Sins",
            heroCharacterName = "Meliodas",
            relatedCharacters = listOf(
                RelatedAnimeCharacter("Ban", "Fox's Sin of Greed", "Unbreakable Stamina & Quick Recovery Flow", "High-Volume Endurance Circuit"),
                RelatedAnimeCharacter("Escanor", "Lion's Sin of Pride", "Peak Noon Compound Strength & Upright Posture", "Sunshine Pike-Up Strength"),
                RelatedAnimeCharacter("King", "Grizzly's Sin of Sloth", "Effortless Floating Posture & Breath Mobility", "Spirit Spear Balance Flow")
            )
        )
    )

    fun byId(id: String): AnimeWorkoutTemplate {
        val canonical = when (id.lowercase()) {
            // Solo Leveling aliases
            "jinwoo_protocol", "anime_jinwoo_system", "anime_ashborn_monarch", "anime_50day_hero_quest" -> "jinwoo_protocol"
            // Jujutsu Kaisen aliases (Gojo + related Toji / Maki)
            "limitless_balance", "gojo_protocol", "anime_gojo_limitless",
            "toji_restriction", "toji_protocol", "anime_toji_restriction", "maki_awakening" -> "limitless_balance"
            // One Punch Man aliases
            "hero_steady", "saitama_protocol", "anime_saitama_hero" -> "hero_steady"
            // Dragon Ball aliases
            "anime_goku_ki", "goku_protocol", "anime_gohan_chamber" -> "anime_goku_ki"
            // Naruto aliases
            "anime_naruto_chakra", "anime_rock_lee_taijutsu" -> "anime_naruto_chakra"
            // Demon Slayer aliases
            "breath_mastery", "tanjiro_protocol", "anime_tanjirou_water", "violet_serenity" -> "breath_mastery"
            // Attack on Titan aliases (Eren + related Levi / Mikasa)
            "anime_levi_scout", "anime_eren_titan", "mikasa_resolve", "mikasa_protocol", "yor_grace" -> "anime_levi_scout"
            // Bleach aliases
            "anime_ichigo_reaper" -> "anime_ichigo_reaper"
            // One Piece aliases (Luffy + related Zoro)
            "anime_luffy_pirate", "zoro_protocol", "anime_zoro_three_sword" -> "anime_luffy_pirate"
            // Black Clover aliases
            "anime_asta_antimagic", "grappler_flow", "baki_protocol", "anime_baki_beast", "anime_guts_swordsman" -> "anime_asta_antimagic"
            // Fairy Tail aliases
            "anime_natsu_dragon", "anime_yusuke_spirit" -> "anime_natsu_dragon"
            // Hunter x Hunter aliases (Gon + related Kurapika)
            "anime_gon_nen", "anime_kurapika_chain" -> "anime_gon_nen"
            // My Hero Academia aliases
            "anime_deku_ofa" -> "anime_deku_ofa"
            // Death Note aliases
            "anime_light_tactician" -> "anime_light_tactician"
            // Tokyo Ghoul aliases
            "anime_kaneki_ghoul" -> "anime_kaneki_ghoul"
            // Dandadan aliases (plus legacy Mob Psycho alias for saved profiles)
            "anime_dandadan_okarun", "dandadan_protocol", "anime_mob_psychic" -> "anime_dandadan_okarun"
            // Chainsaw Man aliases
            "anime_denji_chainsaw", "anime_kuwabara_sword" -> "anime_denji_chainsaw"
            // Boruto aliases
            "anime_boruto_karma" -> "anime_boruto_karma"
            // Dr. Stone aliases
            "anime_senku_science" -> "anime_senku_science"
            // Seven Deadly Sins aliases
            "anime_meliodas_wrath" -> "anime_meliodas_wrath"
            else -> id
        }
        return templates.firstOrNull { it.id == canonical } ?: templates.first()
    }
}

object DietCatalog {
    val plans: List<DietPlanTemplate> = listOf(
        DietPlanTemplate(
            id = "monarch_fuel",
            lotCode = "DIET NX-D1",
            name = "Shadow Monarch Balanced Fuel",
            dietTag = "High-Protein",
            pairedArchetype = "Sung Jin-Woo • Solo Leveling",
            hydrationGoal = "8–10 glasses of water daily (extra sips after training)",
            summary = "Wholesome, steady-energy meals built for active strength & endurance days — plenty of protein, slow carbs, colorful vegetables, and zero restrictive dieting.",
            preWorkoutFuel = "1 ripe banana + 5 soaked almonds (30–45 min before training)",
            postWorkoutFuel = "Curd bowl / roasted chana / boiled eggs or paneer sandwich + water",
            meals = listOf(
                MealSlot(
                    timeLabel = "07:30 • BREAKFAST",
                    title = "Steady Morning Energy",
                    vegOption = "2 Moong Dal Chillas with mint chutney + bowl of seasonal fruit",
                    eggOrNonVegOption = "2 Whole-Grain Egg Toasts + spinach + seasonal fruit",
                    benefitNote = "Combines slow-release carbs and protein to keep focus sharp."
                ),
                MealSlot(
                    timeLabel = "13:00 • LUNCH",
                    title = "Complete Recovery Plate",
                    vegOption = "1 cup Dal + Paneer/Tofu Bhurji + 2 Rotis or Rice + cucumber salad",
                    eggOrNonVegOption = "Grilled Chicken or Fish Bowl + Rice/Roti + mixed veggies + curd",
                    benefitNote = "Replenishes glycogen and supports comfortable muscle recovery."
                ),
                MealSlot(
                    timeLabel = "17:00 • PRE-SESSION SNACK",
                    title = "Light Kinetic Fuel",
                    vegOption = "Roasted Makhana or Sprouts Chaat + lemon water",
                    eggOrNonVegOption = "Fruit smoothie with milk/yogurt or 1 boiled egg + apple",
                    benefitNote = "Easy to digest before bodyweight or running sessions."
                ),
                MealSlot(
                    timeLabel = "20:00 • DINNER",
                    title = "Warm Overnight Repair",
                    vegOption = "Vegetable Khichdi or Soya/Chana Curry + 2 Rotis + warm bowl of curd",
                    eggOrNonVegOption = "Egg Curry or Light Chicken Soup + 2 Multigrain Rotis + sautéed greens",
                    benefitNote = "Warm, satisfying dinner that supports deep, restful sleep."
                )
            ),
            dailyHabits = listOf(
                "Morning Hydration Reset" to "Drink 1 full glass of water right after waking up.",
                "Balanced Color Plate" to "Include at least one fruit or vegetable with lunch and dinner.",
                "Protein & Whole Grain Fuel" to "Pair every main meal with a natural protein source (dal, paneer, curd, eggs, or beans)."
            )
        ),
        DietPlanTemplate(
            id = "athletic_clean",
            lotCode = "DIET NX-D2",
            name = "Grand Line & Shinobi Athletic Fuel",
            dietTag = "High-Protein",
            pairedArchetype = "Luffy, Naruto & Natsu",
            hydrationGoal = "9 glasses of water + natural electrolytes (lemon/pinch of salt or coconut water)",
            summary = "Clean, energetic whole foods designed for agility, bodyweight strength, and quick recovery — nourishing without ever skipping meals.",
            preWorkoutFuel = "Peanut butter on toast OR a handful of dates + water",
            postWorkoutFuel = "Milk/soy banana shake OR paneer/egg wrap within 60 minutes",
            meals = listOf(
                MealSlot(
                    timeLabel = "08:00 • BREAKFAST",
                    title = "Agile Starter Bowl",
                    vegOption = "Oats porridge cooked in milk/soy milk topped with banana, chia & walnuts",
                    eggOrNonVegOption = "3-egg veggie omelette + 2 whole-wheat toasts + orange slices",
                    benefitNote = "Rich in potassium, healthy fats, and steady energy."
                ),
                MealSlot(
                    timeLabel = "13:30 • LUNCH",
                    title = "Power Grain & Protein",
                    vegOption = "Rajma or Chole Chawal + cucumber-carrot raita + leafy greens",
                    eggOrNonVegOption = "Herb Chicken/Tofu Stir-Fry + Brown Rice + fresh salad",
                    benefitNote = "Complete amino acids and iron for stamina."
                ),
                MealSlot(
                    timeLabel = "17:00 • SNACK",
                    title = "Electrolyte & Crunch",
                    vegOption = "Coconut water + roasted peanuts & seasonal fruit",
                    eggOrNonVegOption = "Greek yogurt / thick dahi + berries or mango + pumpkin seeds",
                    benefitNote = "Keeps hydration and joints feeling fresh for afternoon agility."
                ),
                MealSlot(
                    timeLabel = "20:00 • DINNER",
                    title = "Calm Strength Supper",
                    vegOption = "Tofu or Paneer Tikka bowl + 2 Jowar/Wheat Rotis + dal soup",
                    eggOrNonVegOption = "Baked/pan-seared fish or chicken + roasted sweet potato + veggies",
                    benefitNote = "Balanced evening fuel with zero heaviness before bedtime."
                )
            ),
            dailyHabits = listOf(
                "Electrolyte Hydration Check" to "Sip water steadily across morning, afternoon, and post-session.",
                "Pre-Training Energy Bite" to "Eat a light fruit or nut snack before agility or strength training.",
                "Unrushed Dinner" to "Eat dinner calmly without screens to support digestion and recovery."
            )
        ),
        DietPlanTemplate(
            id = "mindful_veg",
            lotCode = "DIET NX-D3",
            name = "Dojo Vegetarian & Yoga Fuel",
            dietTag = "Vegetarian",
            pairedArchetype = "Satoru Gojo & Senku Ishigami",
            hydrationGoal = "8 glasses of water + warm herbal tea or lemon water",
            summary = "Plant-forward, sattvic-inspired wholesome meals that keep the body light for yoga, balance practice, and calm study concentration.",
            preWorkoutFuel = "Warm water + 1 small fruit (keep stomach light 45 min before yoga)",
            postWorkoutFuel = "Warm vegetable poha/upma or curd with roasted flaxseeds",
            meals = listOf(
                MealSlot(
                    timeLabel = "07:30 • BREAKFAST",
                    title = "Light Mindful Morning",
                    vegOption = "Vegetable Poha or Suji Upma with peanuts, curry leaves & lemon",
                    eggOrNonVegOption = "Vegetable Upma + 1 boiled egg on the side if preferred",
                    benefitNote = "Light on digestion and energizing for morning mobility."
                ),
                MealSlot(
                    timeLabel = "13:00 • LUNCH",
                    title = "Wholesome Harmony Thali",
                    vegOption = "Yellow Moong Dal + Seasonal Sabzi + 2 Phulkas + Rice + Buttermilk (Chaas)",
                    eggOrNonVegOption = "Same balanced thali with optional egg bhurji or grilled paneer",
                    benefitNote = "Traditional balanced macro harmony with natural probiotics."
                ),
                MealSlot(
                    timeLabel = "16:30 • SNACK",
                    title = "Dojo Focus Pause",
                    vegOption = "Roasted Makhana + mixed nuts + chamomile or ginger herbal tea",
                    eggOrNonVegOption = "Cheese/paneer cubes + apple slices + herbal tea",
                    benefitNote = "Sustains calm afternoon focus without sugar crashes."
                ),
                MealSlot(
                    timeLabel = "19:45 • DINNER",
                    title = "Gentle Evening Bowl",
                    vegOption = "Moong Dal Khichdi with ghee + roasted vegetables + warm turmeric milk",
                    eggOrNonVegOption = "Clear vegetable & egg drop soup + 2 whole-wheat rotis",
                    benefitNote = "Promotes restorative sleep and flexible morning joints."
                )
            ),
            dailyHabits = listOf(
                "Light Pre-Yoga Window" to "Leave 45 minutes after a heavy meal before deep twists or yoga flow.",
                "Probiotic Gut Support" to "Include a serving of fresh curd or buttermilk (chaas) with lunch.",
                "Warm Evening Wind-Down" to "Finish the evening with warm water, soup, or haldi milk."
            )
        ),
        DietPlanTemplate(
            id = "light_balanced",
            lotCode = "DIET NX-D4",
            name = "Breath & Recovery Hydration Plan",
            dietTag = "Recovery",
            pairedArchetype = "Tanjiro Kamado & Gon Freecss",
            hydrationGoal = "8–10 glasses of water + warm soups & hydrating fruits",
            summary = "Gentle, mineral-rich, easy-to-digest meals ideal for rest days, low-energy check-ins, yoga recovery, and nervous system calm.",
            preWorkoutFuel = "Warm water + soaked raisins or half a banana",
            postWorkoutFuel = "Seasonal juicy fruit (orange, watermelon, papaya) + handful of nuts",
            meals = listOf(
                MealSlot(
                    timeLabel = "08:00 • BREAKFAST",
                    title = "Hydrating Sunrise Plate",
                    vegOption = "Idli with warm sambar + coconut chutney + fresh fruit",
                    eggOrNonVegOption = "Soft-scrambled eggs + whole-wheat toast + warm herbal tea",
                    benefitNote = "Fermented grains and gentle warmth wake up digestion softly."
                ),
                MealSlot(
                    timeLabel = "13:00 • LUNCH",
                    title = "Soothing Midday Meal",
                    vegOption = "Curd Rice or Dal-Chawal + steamed veggies + lemon",
                    eggOrNonVegOption = "Light chicken/lentil stew + steamed rice + cucumber salad",
                    benefitNote = "Restores electrolytes and keeps afternoon energy calm."
                ),
                MealSlot(
                    timeLabel = "16:30 • SNACK",
                    title = "Mineral Refresh",
                    vegOption = "Fresh fruit bowl + soaked almonds & walnuts + lemon-honey water",
                    eggOrNonVegOption = "Yogurt parfait with banana and oats",
                    benefitNote = "Natural vitamin C and magnesium to relax tired muscles."
                ),
                MealSlot(
                    timeLabel = "19:30 • DINNER",
                    title = "Restorative Soup & Grain",
                    vegOption = "Tomato-lentil soup + multigrain paneer toast or soft rotis",
                    eggOrNonVegOption = "Warm vegetable broth + boiled eggs + soft chapatis",
                    benefitNote = "Hydrating, comforting, and easy to sleep on."
                )
            ),
            dailyHabits = listOf(
                "Hydrating Fruit Break" to "Enjoy one hydrating seasonal fruit during the afternoon.",
                "Rest-Day Nourishment" to "Eat full, balanced meals on rest days too — recovery needs energy!",
                "Steady Water Sips" to "Keep a water bottle beside your study desk or mat."
            )
        ),
        DietPlanTemplate(
            id = "home_everyday",
            lotCode = "DIET NX-D5",
            name = "Student & Home-Cooked Everyday Fuel",
            dietTag = "Balanced",
            pairedArchetype = "Saitama, Denji & Mob",
            hydrationGoal = "8 glasses of plain clean water daily",
            summary = "Zero fancy powders or expensive ingredients — relies 100% on simple, affordable home-cooked meals that any student or family kitchen already makes.",
            preWorkoutFuel = "1 banana or 1 small bowl of curd/fruit",
            postWorkoutFuel = "Home-cooked regular meal + glass of water or milk",
            meals = listOf(
                MealSlot(
                    timeLabel = "07:45 • BREAKFAST",
                    title = "Simple Kitchen Classic",
                    vegOption = "2 Stuffed Aloo/Paneer/Methi Parathas (light oil) + fresh dahi",
                    eggOrNonVegOption = "2 Boiled Eggs + 1 Paratha or 2 Toasts + glass of milk",
                    benefitNote = "Affordable, filling, and keeps school/work focus steady."
                ),
                MealSlot(
                    timeLabel = "13:00 • LUNCH",
                    title = "Everyday Tiffin Balance",
                    vegOption = "Home Dal + Seasonal Sabzi + 2–3 Rotis + Onion/Cucumber Salad",
                    eggOrNonVegOption = "Egg/Chicken curry or Dal + Rice/Rotis + fresh salad",
                    benefitNote = "Balanced home staples with zero special prep required."
                ),
                MealSlot(
                    timeLabel = "17:00 • SNACK",
                    title = "Budget Energy Bite",
                    vegOption = "Roasted Chana & Jaggery (Gur) OR Peanut Chikki + seasonal fruit",
                    eggOrNonVegOption = "2 Egg whites/whole egg chaat OR milk + banana",
                    benefitNote = "Classic iron-and-protein snack for active teens and adults."
                ),
                MealSlot(
                    timeLabel = "20:00 • DINNER",
                    title = "Family Table Dinner",
                    vegOption = "Regular home sabzi + dal/paneer + 2 rotis + warm milk at night",
                    eggOrNonVegOption = "Regular home dinner with protein + crisp veggies",
                    benefitNote = "Consistency beats perfection — enjoy real meals with family."
                )
            ),
            dailyHabits = listOf(
                "Home Meal Consistency" to "Eat all 3 regular home meals without skipping breakfast.",
                "Chana & Fruit Snack" to "Choose a wholesome fruit or roasted chana snack over ultra-processed snacks.",
                "8-Glass Water Streak" to "Drink 8 glasses of plain water throughout the day."
            )
        ),
        DietPlanTemplate(
            id = "heroine_grace_fuel",
            lotCode = "DIET NX-D6",
            name = "Scout & Resilience Vitality Fuel",
            dietTag = "High-Protein",
            pairedArchetype = "Levi Ackerman & Ken Kaneki",
            hydrationGoal = "8–9 glasses of clean water + warm morning lemon water",
            summary = "Iron-rich, vibrant whole foods designed for sustained stamina, sharp posture energy, and strong focus across busy study, work, and training days.",
            preWorkoutFuel = "Dates & walnuts OR half a banana with warm water (30 min prior)",
            postWorkoutFuel = "Paneer/tofu wrap, dahi bowl, or boiled eggs + seasonal fruit",
            meals = listOf(
                MealSlot(
                    timeLabel = "07:30 • BREAKFAST",
                    title = "Dawn Clarity Bowl",
                    vegOption = "Besan or Moong Dal Chilla with spinach + fresh pomegranate or apple",
                    eggOrNonVegOption = "Spinach veggie omelette + 2 multigrain toasts + seasonal fruit",
                    benefitNote = "Supports iron, B-vitamins, and calm morning focus."
                ),
                MealSlot(
                    timeLabel = "13:00 • LUNCH",
                    title = "Vibrant Home Plate",
                    vegOption = "Palak Paneer or Rajma + 2 Phulkas + Rice + beetroot-carrot salad + curd",
                    eggOrNonVegOption = "Herb Chicken or Fish + Steamed Rice/Rotis + sautéed greens + salad",
                    benefitNote = "Nourishes stamina and prevents afternoon energy dips."
                ),
                MealSlot(
                    timeLabel = "16:45 • SNACK",
                    title = "Agile Afternoon Boost",
                    vegOption = "Sprouts & cucumber bowl + roasted pumpkin seeds + herbal tea",
                    eggOrNonVegOption = "Thick curd/yogurt with banana & almonds OR 1 boiled egg + fruit",
                    benefitNote = "Keeps energy balanced for evening movement and hobbies."
                ),
                MealSlot(
                    timeLabel = "19:45 • DINNER",
                    title = "Warm Recovery Supper",
                    vegOption = "Tofu/Paneer vegetable stir-fry + warm dal + 2 rotis",
                    eggOrNonVegOption = "Light home stew or egg curry + 2 rotis + steamed veggies",
                    benefitNote = "Wholesome, comforting, and supports deep overnight recovery."
                )
            ),
            dailyHabits = listOf(
                "Iron & Greens Check" to "Include a leafy green or colorful vegetable in lunch or dinner.",
                "Calm Screen-Free Breakfast" to "Start the day seated calmly with water and real breakfast.",
                "Evening Herbal Unwind" to "Finish the night with warm water or caffeine-free herbal tea."
            )
        ),
        DietPlanTemplate(
            id = "serenity_mind_fuel",
            lotCode = "DIET NX-D7",
            name = "Tactician Mindful Clarity Fuel",
            dietTag = "Recovery",
            pairedArchetype = "Light Yagami • Death Note",
            hydrationGoal = "8 glasses of water + warm chamomile, tulsi, or ginger tea",
            summary = "Gentle, brain-nourishing whole foods rich in omega fats, magnesium, and warm comforting grains to support mental clarity, emotional steadiness, and restful sleep.",
            preWorkoutFuel = "Warm water + 4 soaked almonds and a few raisins",
            postWorkoutFuel = "Seasonal fruit bowl + warm poha, oats, or curd",
            meals = listOf(
                MealSlot(
                    timeLabel = "08:00 • BREAKFAST",
                    title = "Peaceful Clarity Morning",
                    vegOption = "Warm oats or dalia cooked with milk/plant milk, walnuts, flaxseed & apple",
                    eggOrNonVegOption = "Soft-boiled eggs + whole-grain toast + warm fruit compote",
                    benefitNote = "Omega-3s and gentle fiber support calm brain chemistry."
                ),
                MealSlot(
                    timeLabel = "13:00 • LUNCH",
                    title = "Balanced Comfort Bowl",
                    vegOption = "Moong Dal + Ghee + Steamed Rice or 2 Rotis + cooked seasonal sabzi + chaas",
                    eggOrNonVegOption = "Gentle lentil or chicken soup + rice + steamed vegetables",
                    benefitNote = "Easy digestion keeps afternoon studying and writing crisp."
                ),
                MealSlot(
                    timeLabel = "16:30 • SNACK",
                    title = "Focus & Tea Pause",
                    vegOption = "Roasted makhana + handful of walnuts/almonds + warm tulsi-ginger tea",
                    eggOrNonVegOption = "Yogurt with honey & berries + warm herbal tea",
                    benefitNote = "A peaceful ritual that prevents late-day stress snacking."
                ),
                MealSlot(
                    timeLabel = "19:30 • DINNER",
                    title = "Sleep-Friendly Evening Meal",
                    vegOption = "Vegetable Khichdi or Pumpkin-Lentil Soup + soft rotis + warm turmeric milk",
                    eggOrNonVegOption = "Warm veggie & egg soup + 2 soft multigrain rotis",
                    benefitNote = "Magnesium and warmth gently cue the body for deep sleep."
                )
            ),
            dailyHabits = listOf(
                "Brain-Healthy Nuts" to "Enjoy a small handful of walnuts, almonds, or seeds for mental focus.",
                "Tea & Gratitude Pause" to "Pair an afternoon warm drink with 2 minutes of quiet breathing.",
                "Early Light Dinner" to "Eat dinner calmly at least 2 hours before sleep when possible."
            )
        )
    )

    fun byId(id: String): DietPlanTemplate =
        plans.firstOrNull { it.id == id } ?: plans.first()
}
