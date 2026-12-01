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
 * mandatory recovery days, and paired balanced diet blueprints.
 */
data class TemplateDaySchedule(
    val dayOfWeek: String, // MON..SUN
    val title: String,
    val category: String, // yoga, fitness, endurance, recovery, rest
    val durationMin: Int,
    val restDay: Boolean = false
)

data class AnimeWorkoutTemplate(
    val id: String,
    val lotCode: String,
    val name: String,
    val inspiration: String,
    val focusTag: String, // Strength, Agility, Breath & Yoga, Consistency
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
    val isHeroineSpotlight: Boolean = false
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

object AnimeTemplateCatalog {
    val templates: List<AnimeWorkoutTemplate> = listOf(
        AnimeWorkoutTemplate(
            id = "jinwoo_protocol",
            lotCode = "LOT NX-01",
            name = "Shadow Monarch Protocol",
            inspiration = "Inspired by Sung Jin-Woo",
            focusTag = "Strength",
            tagline = "Scaled daily bodyweight quest with built-in rest & steady progression.",
            summary = "Transforms the iconic hunter daily quest (push-ups, core work, squats, and running/walking) into a safe, progressive weekly rhythm that honors recovery days.",
            difficultyLabel = "Scalable • Beginner to Hero",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_jinwoo_1795886709419,
            accentColor = NexusViolet,
            beginnerScaling = listOf(
                "Incline or Wall Push-Ups: 2 sets x 8–10 reps",
                "Dead-Bug Core Taps: 2 sets x 10 slow reps",
                "Chair-Tap Bodyweight Squats: 2 sets x 12 reps",
                "Brisk Walk or Easy Jog: 10–15 min conversational pace"
            ),
            steadyScaling = listOf(
                "Controlled Push-Ups: 3 sets x 12–15 reps",
                "Hollow-Body or Sit-Up Control: 3 sets x 15 reps",
                "Full Bodyweight Squats: 3 sets x 20 reps",
                "Steady Cadence Jog / Walk: 20 min easy rhythm"
            ),
            heroScaling = listOf(
                "Tempo Push-Ups + Pike Push-Ups: 4 sets x 15–20 reps",
                "V-Ups & Plank Holds: 4 sets x 45 sec",
                "Split Squats & Jump-Free Tempo Squats: 4 sets x 20 reps",
                "Endurance Run or Brisk Intervals: 25–30 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Monarch Daily Quest A (Upper & Core)", "fitness", 20),
                TemplateDaySchedule("TUE", "Shadow Cadence Walk / Jog", "endurance", 20),
                TemplateDaySchedule("WED", "Monarch Daily Quest B (Legs & Core)", "fitness", 20),
                TemplateDaySchedule("THU", "Active Mobility & Spine Reset", "yoga", 15),
                TemplateDaySchedule("FRI", "Full Monarch Circuit (Scaled)", "fitness", 25),
                TemplateDaySchedule("SAT", "Light Stamina & Breath Reset", "endurance", 15),
                TemplateDaySchedule("SUN", "Mandatory Monarch Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "monarch_fuel"
        ),
        AnimeWorkoutTemplate(
            id = "toji_restriction",
            lotCode = "LOT NX-02",
            name = "Heavenly Restriction",
            inspiration = "Inspired by Toji Fushiguro",
            focusTag = "Agility",
            tagline = "Zero-equipment athletic bodyweight strength, agility footwork & hip power.",
            summary = "Built for crisp functional athleticism: dynamic warm-ups, explosive-control bodyweight drills, strong posture, grip stability, and agile footwork without heavy weights.",
            difficultyLabel = "Athletic • Bodyweight Only",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_toji_1795886709197,
            accentColor = NexusHotRed,
            beginnerScaling = listOf(
                "Incline Push-Ups & Towel Rows: 2 sets x 10 reps",
                "Reverse Lunges (Wall support optional): 2 sets x 8/leg",
                "Quick-Feet Step-Touch Footwork: 3 rounds x 30 sec",
                "Shoulder & Hip Mobility Flow: 6 min cool-down"
            ),
            steadyScaling = listOf(
                "Diamond / Wide Push-Up Combo: 3 sets x 12 reps",
                "Alternating Lunges & Glute Bridges: 3 sets x 12/leg",
                "Lateral Shuffle & Shadow Footwork: 4 rounds x 40 sec",
                "Forearm Plank & Side Plank: 3 sets x 35 sec"
            ),
            heroScaling = listOf(
                "Archer Push-Ups & Slow Negatives: 4 sets x 12 reps",
                "Bulgarian Split Squats: 4 sets x 12/leg",
                "Fast Agility Footwork & Mountain Climbers: 5 rounds x 45 sec",
                "Full Thoracic & Hip Mobility Unwind: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Zero-Curse Upper & Core Control", "fitness", 22),
                TemplateDaySchedule("TUE", "Agile Footwork & Stamina Drills", "endurance", 20),
                TemplateDaySchedule("WED", "Hip Mobility & Balance Flow", "yoga", 15),
                TemplateDaySchedule("THU", "Lower Body Power & Lunges", "fitness", 22),
                TemplateDaySchedule("FRI", "Full-Body Athletic Conditioning", "fitness", 25),
                TemplateDaySchedule("SAT", "Reset & Restore Deep Stretch", "recovery", 15),
                TemplateDaySchedule("SUN", "Full Recovery Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean"
        ),
        AnimeWorkoutTemplate(
            id = "breath_mastery",
            lotCode = "LOT NX-03",
            name = "Total Concentration Breath",
            inspiration = "Inspired by Tanjiro Kamado",
            focusTag = "Breath & Yoga",
            tagline = "Diaphragmatic breathing, sunrise yoga posture, and steady calm stamina.",
            summary = "Centers every movement on rhythmic nasal breathing, lung ease, standing balance, and resilient low-impact endurance for students and mindful movers.",
            difficultyLabel = "All Levels • Mindful Stamina",
            xpMark = "+55 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 18,
            posterRes = R.drawable.img_tpl_breath_1795886710529,
            accentColor = NexusSage,
            beginnerScaling = listOf(
                "Box Breathing (4-4-4-4 rhythm): 4 min seated",
                "Sunrise Half-Sun Salutations: 5 slow rounds",
                "Kickstand Tree Balance: 30 sec each side",
                "Easy Rhythm Walk: 10 min nasal breathing"
            ),
            steadyScaling = listOf(
                "Extended Exhale Breathwork (4-in / 6-out): 5 min",
                "Warrior I & II Flow Sequence: 10 min steady breath",
                "Core Control Bird-Dog & Bridges: 2 sets x 12",
                "Conversational Endurance Walk/Jog: 18 min"
            ),
            heroScaling = listOf(
                "Diaphragmatic Breath Cadence + Posture Check: 6 min",
                "Full Vinyasa Mobility & Balance Flow: 18 min",
                "Continuous Low-Impact Stamina Session: 25 min",
                "Evening Nervous System Unwind: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Sunrise Yoga & Breath Rhythm", "yoga", 18),
                TemplateDaySchedule("TUE", "Steady Nasal-Breath Walk", "endurance", 20),
                TemplateDaySchedule("WED", "Balance & Core Alignment", "yoga", 15),
                TemplateDaySchedule("THU", "Breath & Focus Nervous Reset", "recovery", 12),
                TemplateDaySchedule("FRI", "Total Concentration Flow + Core", "fitness", 20),
                TemplateDaySchedule("SAT", "Restorative Stretch & Calm", "recovery", 15),
                TemplateDaySchedule("SUN", "Quiet Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "light_balanced"
        ),
        AnimeWorkoutTemplate(
            id = "grappler_flow",
            lotCode = "LOT NX-04",
            name = "Kinetic Grappler Flow",
            inspiration = "Inspired by Baki Hanma",
            focusTag = "Agility",
            tagline = "Fluid joint mobility, stance control, shadow drills & calm trunk power.",
            summary = "Prioritizes supple joints, deep hip mobility, core bracing, and imaginative shadow-movement drills that make bodyweight practice engaging and safe.",
            difficultyLabel = "Steady • Mobility + Core",
            xpMark = "+60 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_grappler_dojo_1795967712944,
            accentColor = NexusGold,
            beginnerScaling = listOf(
                "Full-Joint Circle Warm-Up (Neck to Ankles): 5 min",
                "Slow Shadow Stance Footwork: 2 rounds x 1 min",
                "Glute Bridge & Dead-Bug Control: 2 sets x 10 reps",
                "Gentle Seated Hamstring & Hip Stretch: 5 min"
            ),
            steadyScaling = listOf(
                "Grappler Hip-Escape & Bear Walk (Slow): 3 sets x 30 sec",
                "Push-Up to Downward Dog Flow: 3 sets x 10 reps",
                "Shadow Balance & Pivot Drills: 3 rounds x 90 sec",
                "Deep Squat Hold (Heels supported): 3 x 30 sec"
            ),
            heroScaling = listOf(
                "Dynamic Shadow Conditioning Rounds: 4 rounds x 2 min",
                "Hindu / Dive-Bomber Push-Ups (Controlled): 4 sets x 10 reps",
                "Core Control Hollow Holds & Cossack Squats: 4 sets",
                "Full Spine & Wrist Decompression: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Joint Circles & Core Bracing", "fitness", 20),
                TemplateDaySchedule("TUE", "Shadow Stance & Cadence", "endurance", 18),
                TemplateDaySchedule("WED", "Deep Hip & Spine Mobility Flow", "yoga", 16),
                TemplateDaySchedule("THU", "Grappler Bodyweight Basics", "fitness", 22),
                TemplateDaySchedule("FRI", "Balance & Coordination Flow", "yoga", 15),
                TemplateDaySchedule("SAT", "Warm Bath / Reset & Restore", "recovery", 15),
                TemplateDaySchedule("SUN", "Rest & Recharge", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean"
        ),
        AnimeWorkoutTemplate(
            id = "limitless_balance",
            lotCode = "LOT NX-05",
            name = "Limitless Balance & Posture",
            inspiration = "Inspired by Satoru Gojo",
            focusTag = "Breath & Yoga",
            tagline = "Effortless poise, calm focus, desk-posture repair & precision balance.",
            summary = "Designed for sharp mental clarity and calm physical alignment: standing balance geometry, thoracic posture resets, and low-stress core work.",
            difficultyLabel = "Beginner Friendly • Calm Precision",
            xpMark = "+50 XP / DAY",
            weeklyDays = 4,
            avgDurationMin = 15,
            posterRes = R.drawable.img_tpl_limitless_poise_1795967715086,
            accentColor = NexusSky,
            beginnerScaling = listOf(
                "Mountain Grounding & Posture Alignment: 3 min",
                "Supported Single-Leg Balance: 30 sec per side",
                "Desk & Thoracic Openers: 4 min",
                "Calm Box Breathing: 3 min"
            ),
            steadyScaling = listOf(
                "Tree Pose & Warrior III Reach (Chair optional): 6 min",
                "Slow Bird-Dog & Side Plank Control: 3 sets x 8/side",
                "Mobility Flow Spine Waves: 6 min",
                "Mindful Focus Exhale Reset: 4 min"
            ),
            heroScaling = listOf(
                "Extended Eyes-Soft Balance Sequence: 8 min",
                "Slow Tempo Pistol-Prep Chair Squats: 3 sets x 8/leg",
                "Full Posture & Shoulder Control Flow: 10 min",
                "Silent Breath Reflection: 5 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Limitless Balance Practice", "yoga", 15),
                TemplateDaySchedule("TUE", "Study & Desk Posture Break", "recovery", 10),
                TemplateDaySchedule("WED", "Core Control & Spine Poise", "fitness", 16),
                TemplateDaySchedule("THU", "Calm Rest Day", "rest", 0, restDay = true),
                TemplateDaySchedule("FRI", "Mobility Flow + Focus Breath", "yoga", 18),
                TemplateDaySchedule("SAT", "Easy Outdoor Walk", "endurance", 15),
                TemplateDaySchedule("SUN", "Rest & Restore Evening", "rest", 0, restDay = true)
            ),
            pairedDietId = "mindful_veg"
        ),
        AnimeWorkoutTemplate(
            id = "hero_steady",
            lotCode = "LOT NX-06",
            name = "Hero 100 Consistency",
            inspiration = "Inspired by Saitama",
            focusTag = "Consistency",
            tagline = "No ego, no fancy gear — honest scaled daily habit building at 10% to 100%.",
            summary = "Honors the spirit of showing up simply every day, safely starting at 10–20 reps with rest days built in so beginners build lifelong momentum without burnout.",
            difficultyLabel = "Beginner Starter • Zero Equipment",
            xpMark = "+50 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 15,
            posterRes = R.drawable.img_tpl_hero_consistency_1795967714115,
            accentColor = NexusHotRed,
            beginnerScaling = listOf(
                "Tier 10% Starter: 10 Wall Push-Ups",
                "Tier 10% Starter: 10 Glute Bridges / Core Taps",
                "Tier 10% Starter: 10 Chair-Tap Squats",
                "Tier 10% Starter: 10-Minute Easy Walk"
            ),
            steadyScaling = listOf(
                "Tier 30% Steady: 30 Push-Ups (split across 3 sets)",
                "Tier 30% Steady: 30 Controlled Core Reps",
                "Tier 30% Steady: 30 Bodyweight Squats",
                "Tier 30% Steady: 20-Minute Walk or Easy Jog"
            ),
            heroScaling = listOf(
                "Tier 50%+ Progressive: 50 Push-Ups (5 relaxed sets of 10)",
                "Tier 50%+ Progressive: 50 Core Reps (3–4 sets)",
                "Tier 50%+ Progressive: 50 Tempo Squats",
                "Tier 50%+ Progressive: 30-Minute Steady Endurance"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Hero 10%–30% Bodyweight Set", "fitness", 15),
                TemplateDaySchedule("TUE", "Steady Walk & Cadence", "endurance", 15),
                TemplateDaySchedule("WED", "Hero Bodyweight + Mobility", "fitness", 18),
                TemplateDaySchedule("THU", "Active Recovery Stretch", "recovery", 12),
                TemplateDaySchedule("FRI", "Hero Consistency Full Set", "fitness", 18),
                TemplateDaySchedule("SAT", "Light Walk & Breath", "endurance", 15),
                TemplateDaySchedule("SUN", "Mandatory Hero Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "home_everyday"
        ),
        AnimeWorkoutTemplate(
            id = "mikasa_resolve",
            lotCode = "LOT NX-07",
            name = "Crimson Scarf Resolve",
            inspiration = "Inspired by Mikasa Ackerman",
            focusTag = "Life & Agility",
            tagline = "Full life routine + agile core control, dawn discipline, and calm protective stamina.",
            summary = "Blends Mikasa's quiet dawn life philosophy with beginner-safe bodyweight agility, steady endurance, and uncluttered single-task focus.",
            difficultyLabel = "Heroine Life + Agility",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 20,
            posterRes = R.drawable.img_tpl_mikasa_1795889024747,
            accentColor = NexusHotRed,
            beginnerScaling = listOf(
                "Silent Dawn Posture & Shoulder Circles: 4 min",
                "Incline Push-Ups & Dead-Bug Core Control: 2 sets x 10",
                "Reverse Lunges + Quick-Step Footwork: 2 sets x 10/leg",
                "Steady Conversational Walk / Easy Jog: 12 min"
            ),
            steadyScaling = listOf(
                "Controlled Push-Ups & Forearm Plank: 3 sets x 12 / 35 sec",
                "Alternating Lunges & Glute Bridges: 3 sets x 12/leg",
                "Agility Lateral Step Drills: 3 rounds x 40 sec",
                "Rhythmic Nasal-Breath Jog or Brisk Walk: 18 min"
            ),
            heroScaling = listOf(
                "Tempo Push-Ups + Hollow-Body Core Holds: 4 sets",
                "Bulgarian Split Squats & Single-Leg Balance: 4 sets x 12/leg",
                "Crisp Shadow Footwork Intervals: 4 rounds x 45 sec",
                "Endurance Run + Quiet Evening Stretch: 25 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Dawn Core & Agile Posture", "fitness", 20),
                TemplateDaySchedule("TUE", "Crimson Cadence Walk / Run", "endurance", 20),
                TemplateDaySchedule("WED", "Quiet Spine & Hip Mobility", "yoga", 15),
                TemplateDaySchedule("THU", "Lower-Body Balance & Footwork", "fitness", 22),
                TemplateDaySchedule("FRI", "Full Resolve Conditioning", "fitness", 22),
                TemplateDaySchedule("SAT", "Calm Outdoor Reset & Tidy Ritual", "recovery", 15),
                TemplateDaySchedule("SUN", "Protected Rest & Peace Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "heroine_grace_fuel",
            isHeroineSpotlight = true
        ),
        AnimeWorkoutTemplate(
            id = "yor_grace",
            lotCode = "LOT NX-08",
            name = "Thorn Princess Grace",
            inspiration = "Inspired by Yor Forger",
            focusTag = "Life & Balance",
            tagline = "Dual-life warmth & home balance paired with graceful hip mobility and leg poise.",
            summary = "Designed around Yor's warm everyday family rhythm and silent athletic poise—combining flexible single-leg balance, gentle strength, and joyful daily life habits.",
            difficultyLabel = "Heroine Life + Grace",
            xpMark = "+65 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 18,
            posterRes = R.drawable.img_tpl_yor_1795889027024,
            accentColor = NexusGold,
            beginnerScaling = listOf(
                "Courtyard Hip & Ankle Mobility Circles: 5 min",
                "Supported Single-Leg Balance & High-Knee Holds: 2 x 30 sec",
                "Bodyweight Squats & Glute Bridges: 2 sets x 12",
                "Lantern Evening Shoulder & Hamstring Unwind: 5 min"
            ),
            steadyScaling = listOf(
                "Warrior Balance & Slow Controlled Kick-Prep Lifts: 3 sets x 8/leg",
                "Reverse Lunges + Core Bird-Dog Control: 3 sets x 10/side",
                "Graceful Posture Flow Yoga: 8 min",
                "Evening Calm Breath & Spine Stretch: 6 min"
            ),
            heroScaling = listOf(
                "Extended Single-Leg Balance & Tempo Split Squats: 4 sets x 12/leg",
                "Dynamic Hip-Opener Vinyasa + Side Planks: 12 min",
                "Controlled Push-Ups & Agile Pivot Footwork: 4 rounds",
                "Deep Lantern Recovery Stretch: 10 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Courtyard Balance & Hip Poise", "yoga", 18),
                TemplateDaySchedule("TUE", "Graceful Leg & Core Strength", "fitness", 20),
                TemplateDaySchedule("WED", "Midday Desk Posture & Family Walk", "endurance", 18),
                TemplateDaySchedule("THU", "Lantern Flexibility & Recovery", "recovery", 15),
                TemplateDaySchedule("FRI", "Thorn Princess Full Poise Flow", "fitness", 20),
                TemplateDaySchedule("SAT", "Light Mobility & Joyful Cooking Day", "yoga", 15),
                TemplateDaySchedule("SUN", "Warm Rest & Recharge", "rest", 0, restDay = true)
            ),
            pairedDietId = "heroine_grace_fuel",
            isHeroineSpotlight = true
        ),
        AnimeWorkoutTemplate(
            id = "maki_awakening",
            lotCode = "LOT NX-09",
            name = "Zero-Limit Awakening",
            inspiration = "Inspired by Maki Zenin",
            focusTag = "Strength",
            tagline = "Self-forged daily life discipline, dojo bodyweight fundamentals & unshakeable confidence.",
            summary = "For anyone building strength and self-respect from scratch—pairs Maki's hard-thing-first life ethic with clean functional bodyweight strength and stance control.",
            difficultyLabel = "Heroine Life + Strength",
            xpMark = "+70 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_tpl_maki_1795889028373,
            accentColor = NexusSage,
            beginnerScaling = listOf(
                "Dojo Joint Warm-Up & Wrist/Grip Mobility: 4 min",
                "Incline Push-Ups & Towel Pull Rows: 2 sets x 10",
                "Wide Stance Horse-Squat Hold + Bodyweight Squats: 2 sets",
                "Core Plank Hold (Knees or Full): 2 x 25 sec"
            ),
            steadyScaling = listOf(
                "Clean Push-Ups + Towel Isometric Rows: 3 sets x 12",
                "Stance Split Squats & Glute Bridges: 3 sets x 12/leg",
                "Broomstick / Staff Mobility Twists & Shoulder Openers: 5 min",
                "Hollow-Body & Side Plank Stability: 3 sets x 35 sec"
            ),
            heroScaling = listOf(
                "Tempo Push-Ups + Pike Shoulder Push-Ups: 4 sets x 12–15",
                "Deep Stance Lunges & Cossack Squats: 4 sets x 10/side",
                "Athletic Core & Shadow Footwork Rounds: 4 x 45 sec",
                "Full Dojo Cool-Down Stretch: 8 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Dojo Upper-Body & Grip Fundamentals", "fitness", 22),
                TemplateDaySchedule("TUE", "Stamina Walk / Intervals & Posture", "endurance", 20),
                TemplateDaySchedule("WED", "Staff-Inspired Mobility & Core", "yoga", 16),
                TemplateDaySchedule("THU", "Dojo Lower-Body Stance Power", "fitness", 22),
                TemplateDaySchedule("FRI", "Zero-Limit Full Conditioning", "fitness", 25),
                TemplateDaySchedule("SAT", "Active Recovery & Win Journaling", "recovery", 15),
                TemplateDaySchedule("SUN", "Full Recovery Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "athletic_clean",
            isHeroineSpotlight = true
        ),
        AnimeWorkoutTemplate(
            id = "violet_serenity",
            lotCode = "LOT NX-10",
            name = "Evergarden Mindful Life",
            inspiration = "Inspired by Violet Evergarden",
            focusTag = "Life & Balance",
            tagline = "Healing daily life routine: morning journaling, upright posture yoga & digital sunset.",
            summary = "A gentle, deeply restorative blueprint inspired by Violet's journey toward peace and emotional clarity—combining breathwork, lakeside walks, posture care, and mindful reflection.",
            difficultyLabel = "Heroine Life + Mindful Calm",
            xpMark = "+55 XP / DAY",
            weeklyDays = 5,
            avgDurationMin = 15,
            posterRes = R.drawable.img_tpl_violet_1795889029103,
            accentColor = NexusSky,
            beginnerScaling = listOf(
                "Sunlight 4-6 Calming Breathwork: 4 min",
                "Gentle Seated Neck, Wrist & Desk Posture Release: 5 min",
                "Unhurried Outdoor Mindful Walk: 10 min",
                "3-Line Evening Gratitude Journal Reflection: 3 min"
            ),
            steadyScaling = listOf(
                "Morning Sunrise Posture Yoga Flow: 10 min",
                "Calm Tree & Mountain Balance Alignment: 4 min",
                "Screen-Free Conversational Nature Walk: 18 min",
                "Evening Nervous-System Stretch & Tea Ritual: 8 min"
            ),
            heroScaling = listOf(
                "Full Mindful Vinyasa & Spine Lengthening: 18 min",
                "Core Posture Control (Bird-Dog & Bridges): 3 sets x 10",
                "30-Minute Restorative Rhythm Walk",
                "Digital Sunset Reading & Reflective Journaling: 15 min"
            ),
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", "Morning Sunlight & Posture Yoga", "yoga", 15),
                TemplateDaySchedule("TUE", "Lakeside Mindful Walk & Breath", "endurance", 18),
                TemplateDaySchedule("WED", "Desk & Wrist Healing Stretch", "recovery", 12),
                TemplateDaySchedule("THU", "Calm Balance & Core Poise", "yoga", 15),
                TemplateDaySchedule("FRI", "Heart-Calm Breath & Gentle Flow", "recovery", 15),
                TemplateDaySchedule("SAT", "Screen-Free Walk & Letter Journal", "endurance", 20),
                TemplateDaySchedule("SUN", "Deep Sanctuary Rest Day", "rest", 0, restDay = true)
            ),
            pairedDietId = "serenity_mind_fuel",
            isHeroineSpotlight = true
        )
    ) + AnimePosterTemplatesCatalog.templates.filterNot {
        // Deduplicate character protocols already represented above so 100% of templates are unique anime protocols
        it.id in setOf(
            "anime_jinwoo_system",
            "anime_toji_restriction",
            "anime_baki_beast",
            "anime_gojo_limitless",
            "anime_saitama_hero",
            "anime_tanjirou_water"
        )
    }

    fun byId(id: String): AnimeWorkoutTemplate {
        val canonical = when (id.lowercase()) {
            "anime_jinwoo_system" -> "jinwoo_protocol"
            "toji_protocol", "anime_toji_restriction" -> "toji_restriction"
            "baki_protocol", "anime_baki_beast" -> "grappler_flow"
            "gojo_protocol", "anime_gojo_limitless" -> "limitless_balance"
            "saitama_protocol", "anime_saitama_hero" -> "hero_steady"
            "tanjiro_protocol", "anime_tanjirou_water" -> "breath_mastery"
            "goku_protocol" -> "anime_gohan_chamber"
            "mikasa_protocol" -> "mikasa_resolve"
            "zoro_protocol" -> "anime_zoro_three_sword"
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
            pairedArchetype = "Sung Jin-Woo • Shadow Monarch Protocol",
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
            name = "Heavenly Restriction Athletic Fuel",
            dietTag = "High-Protein",
            pairedArchetype = "Toji Fushiguro & Baki Grappler",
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
            pairedArchetype = "Satoru Gojo • Limitless Balance",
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
            pairedArchetype = "Tanjiro • Total Concentration Breath",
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
            pairedArchetype = "Saitama • Hero 100 Consistency",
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
            name = "Crimson & Grace Vitality Fuel",
            dietTag = "High-Protein",
            pairedArchetype = "Mikasa Ackerman & Yor Forger",
            hydrationGoal = "8–9 glasses of clean water + warm morning lemon water",
            summary = "Iron-rich, vibrant whole foods designed for sustained stamina, graceful posture energy, and strong focus across busy study, work, and home days.",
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
                    title = "Graceful Afternoon Boost",
                    vegOption = "Sprouts & cucumber bowl + roasted pumpkin seeds + herbal tea",
                    eggOrNonVegOption = "Thick curd/yogurt with banana & almonds OR 1 boiled egg + fruit",
                    benefitNote = "Keeps energy balanced for evening movement and hobbies."
                ),
                MealSlot(
                    timeLabel = "19:45 • DINNER",
                    title = "Warm Family Table Supper",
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
            name = "Evergarden Mindful Calm Fuel",
            dietTag = "Recovery",
            pairedArchetype = "Violet Evergarden • Mindful Life",
            hydrationGoal = "8 glasses of water + warm chamomile, tulsi, or ginger tea",
            summary = "Gentle, brain-nourishing whole foods rich in omega fats, magnesium, and warm comforting grains to support mental clarity, emotional steadiness, and restful sleep.",
            preWorkoutFuel = "Warm water + 4 soaked almonds and a few raisins",
            postWorkoutFuel = "Seasonal fruit bowl + warm poha, oats, or curd",
            meals = listOf(
                MealSlot(
                    timeLabel = "08:00 • BREAKFAST",
                    title = "Peaceful Lakeside Morning",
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
                    title = "Journal & Tea Pause",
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
