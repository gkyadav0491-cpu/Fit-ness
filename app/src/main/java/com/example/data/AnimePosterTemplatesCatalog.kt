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
 * 19 dedicated Anime Workout Poster Templates (LOT NX-51 through LOT NX-69),
 * each paired with its bespoke anime poster cover, beginner-safe 3-tier scaling,
 * 7-day weekly split (with rest day), paired wholesome diet, and life dossier.
 *
 * Appended to AnimeTemplateCatalog.templates alongside all 50 existing templates (69 total).
 */
object AnimePosterTemplatesCatalog {

    private data class AnimePosterSeed(
        val id: String,
        val number: Int,
        val name: String,
        val inspiration: String,
        val focusTag: String,
        val tagline: String,
        val summary: String,
        val difficultyLabel: String,
        val xpPerDay: Int,
        val weeklyDays: Int,
        val avgDurationMin: Int,
        @DrawableRes val posterRes: Int,
        val accentColor: Color,
        val pairedDietId: String,
        val beginnerMoves: List<String>,
        val steadyMoves: List<String>,
        val heroMoves: List<String>,
        val mon: String,
        val tue: String,
        val wed: String,
        val thu: String,
        val fri: String,
        val sat: String,
        val quote: String,
        val originSummary: String,
        val morningHabit: String,
        val coreHabit: String,
        val eveningHabit: String
    )

    private val seeds: List<AnimePosterSeed> = listOf(
        AnimePosterSeed(
            id = "anime_50day_hero_quest",
            number = 51,
            name = "The 50-Day Hero Quest",
            inspiration = "Saitama & Sung Jin-Woo • Level Up Limits",
            focusTag = "Calisthenics",
            tagline = "Progressive 50-day bodyweight quest built around push-ups, core, squats, and steady cardio.",
            summary = "A motivating 50-day quest uniting Saitama's honest daily basics and Sung Jin-Woo's structured leveling system—scaled safely into Beginner, Steady, and Hero tiers with scheduled recovery.",
            difficultyLabel = "50-Day Progressive Quest",
            xpPerDay = 70,
            weeklyDays = 5,
            avgDurationMin = 25,
            posterRes = R.drawable.img_anime_50day_hero_quest,
            accentColor = NexusSky,
            pairedDietId = "monarch_fuel",
            beginnerMoves = listOf(
                "20 Push-Ups (wall, incline, or knee sets of 5–10)",
                "20 Controlled Core Crunches or Dead-Bugs",
                "25 Bodyweight Squats (smooth full-foot depth)",
                "1.5 km Brisk Walk or Easy Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 clean sets of 10 with rest)",
                "50 Sit-Ups or Hollow-Body Tuck Reps",
                "50 Tempo Squats (2 sets of 25)",
                "3–5 km Easy Conversational Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (broken into clean sets across session)",
                "100 Core Reps (sit-ups + plank holds)",
                "100 Bodyweight Squats (4 x 25)",
                "5–10 km Aerobic Run (with warm-up & cool-down)"
            ),
            mon = "Day Quest: Push-Ups & Core Foundation",
            tue = "Lower-Body Squats & Aerobic Stride",
            wed = "Active Recovery Walk & Joint Mobility",
            thu = "Full Hero Quest Circuit (Scaled)",
            fri = "Core Stability & Tempo Cardio",
            sat = "Quest Milestone Challenge & Stretch",
            quote = "Level up one honest day at a time—consistency beats bursts of perfection.",
            originSummary = "Combining the zero-excuse simplicity of Saitama with the daily quest board discipline of Sung Jin-Woo, this 50-day blueprint turns ordinary habits into visible growth.",
            morningHabit = "Drink a full glass of water and review your 4 daily quest checkboxes.",
            coreHabit = "Complete your scaled bodyweight & movement block before screen scrolling.",
            eveningHabit = "Mark today's quest complete and stretch shoulders and hips for 5 minutes."
        ),
        AnimePosterSeed(
            id = "anime_ichigo_reaper",
            number = 52,
            name = "Ichigo's Soul Reaper Workout",
            inspiration = "Ichigo Kurosaki • Reaper Routine",
            focusTag = "Agility & Martial",
            tagline = "Explosive conditioning, shadow-blade footwork, and relentless spirit stamina.",
            summary = "Inspired by Ichigo's Soul Reaper resolve—blending crisp upper-body push power, rotational core strength, agile leg drive, and steady endurance runs with dedicated recovery.",
            difficultyLabel = "Soul Reaper Conditioning",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 24,
            posterRes = R.drawable.img_anime_ichigo_reaper,
            accentColor = NexusHotRed,
            pairedDietId = "athletic_clean",
            beginnerMoves = listOf(
                "20 Incline or Knee Push-Ups (4 x 5)",
                "20 Sit-Ups or Standing Cross-Body Core Twists",
                "25 Bodyweight Squats with Tall Posture",
                "12 min Brisk Walk or Shadow Footwork Intervals"
            ),
            steadyMoves = listOf(
                "50 Crisp Push-Ups (5 x 10)",
                "50 Sit-Ups + 45 sec Forearm Plank",
                "50 Athletic Squats & Lunges",
                "3–5 km Steady Pace Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (scaled clean sets, stop before form breaks)",
                "100 Core Reps (sit-ups + rotational planks)",
                "100 Squats (4 x 25 controlled tempo)",
                "5–10 km Endurance Run + 5 min Cool-Down"
            ),
            mon = "Reaper Upper Push & Core Guard",
            tue = "Flash-Step Footwork & Squat Drive",
            wed = "Spiritual Breath & Mobility Flow",
            thu = "Full Reaper Circuit (Scaled)",
            fri = "Endurance Run & Core Control",
            sat = "Bankai Tempo Conditioning & Stretch",
            quote = "Protect what matters by showing up with steady courage every day.",
            originSummary = "Ichigo trains to protect his friends and family—grounding explosive energy in fierce responsibility, quick footwork, and calm inner control.",
            morningHabit = "Take 5 deep grounding breaths and mobilize wrists, shoulders, and ankles.",
            coreHabit = "Train with crisp form and focused eyes—quality reps over rushing.",
            eveningHabit = "Unwind with light hamstring stretching and a calm, early bedtime."
        ),
        AnimePosterSeed(
            id = "anime_guts_swordsman",
            number = 53,
            name = "Guts' Black Swordsman Workout",
            inspiration = "Guts • Survivor Routine",
            focusTag = "Strength",
            tagline = "Heavy-grit bodyweight strength, posterior-chain resilience, and iron core toughness.",
            summary = "Built around Guts' unbreakable survivor grit—emphasizing slow, controlled push-ups, powerful squat stamina, armored core stability, and long-haul endurance with restorative rest.",
            difficultyLabel = "Iron Grit Strength",
            xpPerDay = 70,
            weeklyDays = 5,
            avgDurationMin = 26,
            posterRes = R.drawable.img_anime_guts_swordsman,
            accentColor = NexusHotRed,
            pairedDietId = "monarch_fuel",
            beginnerMoves = listOf(
                "20 Slow-Tempo Push-Ups (incline or knee, 3-sec lower)",
                "20 Dead-Bugs or Bent-Knee Sit-Ups",
                "25 Pause Squats (1-sec pause at bottom)",
                "15 min Brisk Uphill Walk or Steady Jog"
            ),
            steadyMoves = listOf(
                "50 Tempo Push-Ups (5 x 10)",
                "50 Sit-Ups + 60 sec Hard-Style Plank",
                "50 Split Squats & Bodyweight Squats",
                "4–5 km Rugged Endurance Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (wide, standard & diamond mix across sets)",
                "100 Core Reps (sit-ups + hollow holds)",
                "100 Deep Squats (4 x 25)",
                "6–10 km Endurance Trek or Run"
            ),
            mon = "Iron Upper-Body & Grip Strength",
            tue = "Heavy Leg Stance & Core Armor",
            wed = "Deep Joint Decompression & Walk",
            thu = "Survivor Full-Body Circuit",
            fri = "Steady Endurance March / Run",
            sat = "Resilience Challenge & Recovery Stretch",
            quote = "Keep moving forward one step at a time—strength is forged through patient persistence.",
            originSummary = "Guts' journey embodies enduring through hardship without losing sight of forward momentum, turning tough days into calm physical and mental resilience.",
            morningHabit = "Stand tall, roll shoulders back, and set one clear non-negotiable task.",
            coreHabit = "Complete every set with deliberate tempo rather than rushing.",
            eveningHabit = "Release back and shoulder tension with 8 minutes of calm floor stretching."
        ),
        AnimePosterSeed(
            id = "anime_yusuke_spirit",
            number = 54,
            name = "Yusuke's Spirit Detective Workout",
            inspiration = "Yusuke Urameshi • Detective Training",
            focusTag = "Agility & Martial",
            tagline = "Street-smart agility, explosive push-squat power, and relentless spirit stamina.",
            summary = "Inspired by Yusuke Urameshi's Genkai dojo training—mixing fast bodyweight circuits, crisp martial balance, core snap, and steady running so your reflexes stay sharp.",
            difficultyLabel = "Spirit Detective Circuit",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_anime_yusuke_spirit,
            accentColor = NexusSage,
            pairedDietId = "athletic_clean",
            beginnerMoves = listOf(
                "20 Push-Ups (4 x 5 clean form)",
                "20 Core Sit-Ups or Knee Tucks",
                "25 Athletic Squats + 2 min Shadow Boxing",
                "1.5 km Easy Jog or Fast Walk"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10)",
                "50 Sit-Ups + 3 min Shadow Boxing Rounds",
                "50 Quick-Tempo Squats",
                "4 km Steady Spirit Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean partitioned sets)",
                "100 Sit-Ups & Spirit Core Holds",
                "100 Squats (4 x 25)",
                "5–10 km Aerobic Run + Agility Cool-Down"
            ),
            mon = "Spirit Push & Shadow Boxing Basics",
            tue = "Lower-Body Power & Footwork",
            wed = "Dojo Balance & Breath Recovery",
            thu = "Detective Full-Body Conditioning",
            fri = "Endurance Run & Core Snap",
            sat = "Spirit Gun Focus Circuit & Stretch",
            quote = "Channel restless energy into focused training and watch your spirit sharpen.",
            originSummary = "Under Master Genkai's guidance, Yusuke turns raw street energy into true martial discipline—learning that focus and breath amplify every ounce of power.",
            morningHabit = "Start the day with 3 minutes of brisk shadow footwork and hydration.",
            coreHabit = "Pair every high-energy session with calm nasal breathing between rounds.",
            eveningHabit = "Reflect on one honest win from today and rest well for tomorrow."
        ),
        AnimePosterSeed(
            id = "anime_rock_lee_taijutsu",
            number = 55,
            name = "Rock Lee's Youth & Taijutsu Workout",
            inspiration = "Rock Lee • Daily Taijutsu",
            focusTag = "Agility & Martial",
            tagline = "Pure hard-work calisthenics, high-rep leg conditioning, and boundless youthful spirit.",
            summary = "A tribute to Rock Lee's legendary work ethic—proving that patient, joyful daily fundamentals in push-ups, sit-ups, squats, and running build unstoppable stamina.",
            difficultyLabel = "Taijutsu Hard-Work Classic",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 25,
            posterRes = R.drawable.img_anime_rock_lee_taijutsu,
            accentColor = NexusSage,
            pairedDietId = "home_everyday",
            beginnerMoves = listOf(
                "20 Push-Ups (incline or standard, clean lockout)",
                "20 Sit-Ups or Marching Core Crushes",
                "30 Bodyweight Squats + 20 Calf Raises",
                "15 min Joyful Jog / Walk Intervals"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10)",
                "50 Sit-Ups + 45 sec Horse-Stance Hold",
                "60 Squats + 30 High-Knee Marches",
                "4–5 km Steady Leaf-Village Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean sets of 10–20)",
                "100 Sit-Ups & Taijutsu Core Drills",
                "100 Squats (4 x 25)",
                "5–10 km Aerobic Endurance Run"
            ),
            mon = "Youth Upper-Body & Stance Fundamentals",
            tue = "Taijutsu Legs, Calves & Kicking Balance",
            wed = "Hip Opening Stretch & Light Walk",
            thu = "Full Daily Taijutsu Circuit",
            fri = "Aerobic Village Run & Core",
            sat = "Springtime of Youth Challenge & Mobility",
            quote = "Hard work and a cheerful heart will carry you farther than talent alone.",
            originSummary = "Rock Lee's story celebrates showing up with pride, optimism, and relentless respect for the fundamentals—celebrating every single rep as a victory.",
            morningHabit = "Greet the morning with a positive pledge and 2 minutes of dynamic leg swings.",
            coreHabit = "Keep a steady rep log so you can celebrate weekly improvement.",
            eveningHabit = "Stretch calves, hips, and hamstrings thoroughly so legs stay springy."
        ),
        AnimePosterSeed(
            id = "anime_baki_beast",
            number = 56,
            name = "Baki's Natural Beast Workout",
            inspiration = "Baki Hanma • Natural Beast",
            focusTag = "Strength",
            tagline = "Zero-equipment grappler strength: push-ups, pull-ups, squats, core, and combat mobility.",
            summary = "Modeled on Baki's natural bodyweight mastery—combining upper-body push/pull mechanics, hip-explosive squats, deep core control, and limber martial mobility.",
            difficultyLabel = "Natural Grappler Strength",
            xpPerDay = 70,
            weeklyDays = 5,
            avgDurationMin = 25,
            posterRes = R.drawable.img_anime_baki_beast,
            accentColor = NexusHotRed,
            pairedDietId = "athletic_clean",
            beginnerMoves = listOf(
                "20 Push-Ups + 15 Towel Doorframe / Table Rows",
                "20 Sit-Ups or Hollow-Body Knee Tucks",
                "25 Bodyweight Squats + 10 Alternating Lunges",
                "10 min Shadow Grappling Footwork & Mobility"
            ),
            steadyMoves = listOf(
                "50 Push-Ups + 25 Pull-Ups / Inverted Rows",
                "50 Core Reps (sit-ups + leg raises)",
                "60 Squats & Deep Cossack Lunges",
                "3–5 km Athletic Run or Jump-Rope Conditioning"
            ),
            heroMoves = listOf(
                "100 Push-Ups + 40 Pull-Ups / Rows (partitioned)",
                "100 Core Reps (sit-ups, planks & V-tucks)",
                "100 Squats (4 x 25)",
                "5–8 km Tempo Run + 10 min Shadow Sparring"
            ),
            mon = "Grappler Push, Pull & Shoulder Stability",
            tue = "Lower-Body Drive & Hip Flexibility",
            wed = "Spine Mobility & Active Recovery Walk",
            thu = "Natural Beast Full-Body Circuit",
            fri = "Combat Footwork & Core Conditioning",
            sat = "Arena Endurance Run & Deep Stretch",
            quote = "Master your own bodyweight with calm precision and quiet self-control.",
            originSummary = "Baki's philosophy centers on mind-muscle awareness—visualizing every clean movement, staying relaxed under effort, and respecting rest and nutrition.",
            morningHabit = "Spend 4 minutes mobilizing wrists, neck, shoulders, and hips calmly.",
            coreHabit = "Practice slow, deliberate reps with zero ego and full body awareness.",
            eveningHabit = "Eat a wholesome protein-rich dinner and prioritize 8 hours of sleep."
        ),
        AnimePosterSeed(
            id = "anime_tanjirou_water",
            number = 57,
            name = "Tanjirou's Water Breathing Workout",
            inspiration = "Tanjiro Kamado • Slayer Routine",
            focusTag = "Breath & Yoga",
            tagline = "Breath-synchronized calisthenics, fluid stamina, and calm mountain endurance.",
            summary = "Inspired by Tanjiro's Water Breathing discipline—pairing every bodyweight rep and steady run with rhythmic nasal breathing, balanced posture, and compassionate recovery.",
            difficultyLabel = "Breath & Endurance Flow",
            xpPerDay = 60,
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_anime_tanjirou_water,
            accentColor = NexusSky,
            pairedDietId = "light_balanced",
            beginnerMoves = listOf(
                "5 min Total-Concentration Diaphragmatic Breathing",
                "20 Breath-Paced Push-Ups (exhale on press)",
                "25 Smooth Squats + 20 Core Sit-Ups",
                "15 min Steady Nasal-Breath Walk or Easy Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10 steady breath rhythm)",
                "50 Sit-Ups + 60 sec Calm Plank",
                "50 Fluid Squats & Lunges",
                "4–5 km Rhythmic Aerobic Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean, breath-paced sets)",
                "100 Core Reps (sit-ups + hollow rocks)",
                "100 Squats (4 x 25)",
                "5–10 km Steady Mountain-Pace Run"
            ),
            mon = "Water Form Push, Core & Breath Control",
            tue = "Fluid Lower-Body Flow & Cardio",
            wed = "Total Concentration Breath & Yoga",
            thu = "Slayer Conditioning Circuit (Scaled)",
            fri = "Rhythmic Endurance Run & Posture",
            sat = "Mountain Stamina Session & Cool-Down",
            quote = "Steady your breath first—when breathing is calm, endurance flows like water.",
            originSummary = "Tanjiro's strength grows from kindness, humility, and tireless breath mastery—never skipping fundamentals and always taking care of his body and allies.",
            morningHabit = "Practice 4 minutes of slow 4-in / 6-out breathing by an open window.",
            coreHabit = "Keep shoulders relaxed and breath rhythmic during every workout set.",
            eveningHabit = "Drink warm water or tea and note one thing you feel grateful for."
        ),
        AnimePosterSeed(
            id = "anime_gon_nen",
            number = 58,
            name = "Gon's Nen Power Workout",
            inspiration = "Gon Freecss • Daily Hunter",
            focusTag = "Running & Cardio",
            tagline = "Playful outdoor athleticism, explosive squat-sprint stamina, and hunter focus.",
            summary = "Channels Gon Freecss' fearless outdoor energy—combining natural bodyweight strength, athletic jumping/squat mechanics, core balance, and joyful trail or road running.",
            difficultyLabel = "Hunter Endurance & Power",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 24,
            posterRes = R.drawable.img_anime_gon_nen,
            accentColor = NexusSage,
            pairedDietId = "home_everyday",
            beginnerMoves = listOf(
                "20 Push-Ups (clean sets of 5–10)",
                "20 Sit-Ups + 30 sec Balance Hold per leg",
                "25 Athletic Squats (crisp upward drive)",
                "1.5–2 km Outdoor Walk/Jog Adventure"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10)",
                "50 Sit-Ups & Dynamic Mountain Climbers",
                "50 Squats + 20 Step-Ups",
                "4–5 km Hunter Trail or Road Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (partitioned crisp sets)",
                "100 Core Reps (sit-ups + plank variations)",
                "100 Squats (4 x 25)",
                "6–10 km Outdoor Endurance Run"
            ),
            mon = "Hunter Foundations: Push & Core",
            tue = "Explosive Legs & Outdoor Run",
            wed = "Nen Focus Breathing & Mobility",
            thu = "Full Hunter Exam Circuit",
            fri = "Aerobic Trail / Road Run",
            sat = "Go Beyond Weekend Challenge & Stretch",
            quote = "Stay curious, train with joy, and keep discovering how far you can go.",
            originSummary = "Raised in the forests of Whale Island, Gon blends sharp senses, cheerful curiosity, and focused Nen discipline—making every training day an adventure.",
            morningHabit = "Step outside for 5 minutes of morning sunlight and fresh air.",
            coreHabit = "Focus completely on one skill or workout drill with playful energy.",
            eveningHabit = "Refuel with a hearty balanced dinner and wind down without screens."
        ),
        AnimePosterSeed(
            id = "anime_kaneki_ghoul",
            number = 59,
            name = "Kaneki's Ghoul Endurance Workout",
            inspiration = "Ken Kaneki • Revenant Routine",
            focusTag = "Calisthenics",
            tagline = "Lean calisthenics stamina, razor-sharp focus, and resilient full-body conditioning.",
            summary = "Inspired by Kaneki's transformation from quiet reader to composed fighter—combining disciplined bodyweight volume, core stability, and steady endurance with mindful recovery.",
            difficultyLabel = "Endurance & Composure",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 24,
            posterRes = R.drawable.img_anime_kaneki_ghoul,
            accentColor = NexusViolet,
            pairedDietId = "monarch_fuel",
            beginnerMoves = listOf(
                "20 Controlled Push-Ups (incline or standard)",
                "20 Sit-Ups + 30 sec Side Plank each side",
                "25 Bodyweight Squats (smooth cadence)",
                "15 min Brisk Evening Walk or Easy Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10)",
                "50 Sit-Ups + 60 sec Forearm Plank",
                "50 Squats + 20 Reverse Lunges",
                "4–5 km Focused Aerobic Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean sets across workout)",
                "100 Core Reps (sit-ups + hollow tucks)",
                "100 Squats (4 x 25)",
                "5–10 km Steady Endurance Run"
            ),
            mon = "Composed Upper Push & Core",
            tue = "Agile Lower Body & Stride",
            wed = "Quiet Reading, Breath & Stretch",
            thu = "Revenant Full-Body Circuit",
            fri = "Steady Endurance Run & Mobility",
            sat = "Focus Endurance Test & Recovery",
            quote = "Quiet reflection and steady daily training transform uncertainty into calm strength.",
            originSummary = "Kaneki balances intellectual curiosity with athletic transformation—pairing peaceful reading moments with crisp, disciplined physical training.",
            morningHabit = "Drink water calmly and read 5 pages before checking notifications.",
            coreHabit = "Keep breathing smooth and posture composed throughout every set.",
            eveningHabit = "Spend 10 quiet minutes stretching and journaling to reset your mind."
        ),
        AnimePosterSeed(
            id = "anime_kuwabara_sword",
            number = 60,
            name = "Kuwabara's Spirit Sword Workout",
            inspiration = "Kazuma Kuwabara • Spirit Grit",
            focusTag = "Strength",
            tagline = "Loyal heart, sturdy shoulders, gritty push-squat volume, and honest cardio.",
            summary = "Celebrates Kuwabara's unmatched loyalty and toughness—built around sturdy upper-body push strength, durable leg conditioning, core stability, and dependable aerobic stamina.",
            difficultyLabel = "Grit & Durability Builder",
            xpPerDay = 60,
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_anime_kuwabara_sword,
            accentColor = NexusGold,
            pairedDietId = "home_everyday",
            beginnerMoves = listOf(
                "20 Sturdy Push-Ups (incline or knee)",
                "20 Sit-Ups + 20 Bird-Dog Core Reps",
                "25 Bodyweight Squats (solid stance)",
                "12–15 min Brisk Walk or Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10)",
                "50 Sit-Ups + 45 sec Plank",
                "50 Squats + 20 Glute Bridges",
                "3–5 km Steady Grit Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean sets with full rest)",
                "100 Sit-Ups & Spirit Core Holds",
                "100 Squats (4 x 25)",
                "5–10 km Aerobic Run"
            ),
            mon = "Spirit Shoulder & Push Foundations",
            tue = "Sturdy Leg Stance & Core",
            wed = "Active Walk & Shoulder Mobility",
            thu = "Spirit Training Full Circuit",
            fri = "Steady Grit Run & Posture",
            sat = "Weekend Resolve Circuit & Stretch",
            quote = "Show grit, keep your promises, and never give up on yourself or your friends.",
            originSummary = "Kuwabara proves you don't need shortcuts—honest grit, humor, loyalty, and steady daily training build rock-solid dependability.",
            morningHabit = "Hydrate and knock out one helpful habit for yourself or family early.",
            coreHabit = "Finish every workout cleanly—never skip your 3-minute warm-up.",
            eveningHabit = "Eat a wholesome home-cooked dinner and get a full night's rest."
        ),
        AnimePosterSeed(
            id = "anime_toji_restriction",
            number = 61,
            name = "Toji's Heavenly Restriction",
            inspiration = "Toji Fushiguro • Zero-Gear Athlete",
            focusTag = "Agility & Martial",
            tagline = "Explosive agility, upper strength, legs & mobility, and functional combat conditioning.",
            summary = "Directly structured around the four pillars on Toji's poster—Explosive Agility, Upper Strength, Legs & Mobility, and Functional Combat—scaled safely from beginner to peak athleticism.",
            difficultyLabel = "4-Pillar Athletic Protocol",
            xpPerDay = 70,
            weeklyDays = 5,
            avgDurationMin = 26,
            posterRes = R.drawable.img_anime_toji_restriction,
            accentColor = NexusSky,
            pairedDietId = "athletic_clean",
            beginnerMoves = listOf(
                "Explosive Agility: 3 x 20 sec Quick Step-Ins & Light Skips",
                "Upper Strength: 3 x 8 Incline/Knee Push-Ups + 3 x 8 Table Rows",
                "Legs & Mobility: 3 x 12 Bodyweight Squats + 8 Hip Openers/side",
                "Functional Combat: 2 x 2 min Shadow Footwork & Core Guard"
            ),
            steadyMoves = listOf(
                "Explosive Agility: 4 x 25 sec Sprint Strides / Jump Rope",
                "Upper Strength: 4 x 12 Push-Ups + 4 x 8 Pull-Ups / Rows",
                "Legs & Mobility: 4 x 15 Squats, Reverse Lunges & Cossack Stretch",
                "Functional Combat: 3 x 3 min Shadow Boxing & Hollow Plank"
            ),
            heroMoves = listOf(
                "Explosive Agility: 6 x 20m Crisp Accelerations & Footwork Drills",
                "Upper Strength: 5 x 15 Push-Ups + 5 x 10 Pull-Ups + Core Tucks",
                "Legs & Mobility: 4 x 20 Tempo Squats, Split Squats & Deep Hip Flow",
                "Functional Combat: 4 x 3 min Shadow Combat Conditioning + Mobility"
            ),
            mon = "Pillar 1: Explosive Agility & Footwork",
            tue = "Pillar 2: Upper Strength Push & Pull",
            wed = "Deep Hip Mobility & Recovery Walk",
            thu = "Pillar 3: Legs, Power & Joint Mobility",
            fri = "Pillar 4: Functional Combat Conditioning",
            sat = "4-Pillar Athletic Synthesis & Stretch",
            quote = "Pure physical mastery comes from sharp footwork, strong basics, and supple joints.",
            originSummary = "Toji's Heavenly Restriction relies 100% on honed natural athleticism—speed, relative strength, deep mobility, and calm spatial awareness.",
            morningHabit = "Open ankles, hips, and thoracic spine for 5 crisp minutes.",
            coreHabit = "Move light on your feet—prioritize clean technique and explosive control.",
            eveningHabit = "Hydrate with electrolytes and decompress spine and hips before sleep."
        ),
        AnimePosterSeed(
            id = "anime_kurapika_chain",
            number = 62,
            name = "Kurapika's Scarlet Chain Workout",
            inspiration = "Kurapika • Focus & Precision",
            focusTag = "Calisthenics",
            tagline = "Tactical precision calisthenics, calm breath discipline, and focused endurance.",
            summary = "Inspired by Kurapika's razor-sharp strategy and composure—pairing precise bodyweight form, balanced core control, and steady cardio with mindful rest so focus never burns out.",
            difficultyLabel = "Precision & Focus Routine",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 23,
            posterRes = R.drawable.img_anime_kurapika_chain,
            accentColor = NexusHotRed,
            pairedDietId = "heroine_grace_fuel",
            beginnerMoves = listOf(
                "20 Precision Push-Ups (paused 1-sec at bottom)",
                "20 Controlled Sit-Ups + 30 sec Balance Hold",
                "25 Tempo Squats (3-sec down, smooth up)",
                "15 min Focused Brisk Walk or Easy Run"
            ),
            steadyMoves = listOf(
                "50 Precision Push-Ups (5 x 10)",
                "50 Sit-Ups + 60 sec Hollow Core Hold",
                "50 Controlled Squats & Split Lunges",
                "4–5 km Measured-Pace Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean, disciplined sets)",
                "100 Core Reps (sit-ups + rotational planks)",
                "100 Squats (4 x 25)",
                "5–10 km Focused Endurance Run"
            ),
            mon = "Precision Upper Body & Posture",
            tue = "Tactical Leg Balance & Squats",
            wed = "Calm Breathwork & Mindful Mobility",
            thu = "Scarlet Focus Full-Body Circuit",
            fri = "Measured-Pace Aerobic Run",
            sat = "Precision Conditioning & Stretch",
            quote = "Calm discipline and clear strategy turn intense goals into steady progress.",
            originSummary = "Kurapika demonstrates the strength of sharp intellect paired with athletic preparation—knowing when to push with focus and when to pause and restore clarity.",
            morningHabit = "Write down your top 3 priorities for the day before opening any feed.",
            coreHabit = "Execute every exercise rep with quiet, deliberate control.",
            eveningHabit = "Close the evening with calm breathing and screen-free reading."
        ),
        AnimePosterSeed(
            id = "anime_gohan_chamber",
            number = 63,
            name = "Gohan's Hyperbolic Chamber Workout",
            inspiration = "Gohan • Chamber Routine",
            focusTag = "Home & Student",
            tagline = "Balanced scholar-warrior training: push-ups, core, squats, and focused endurance.",
            summary = "Inspired by Gohan's iconic blend of academic dedication and hidden warrior potential—structured for students and busy schedules with clean progressive tiers and rest.",
            difficultyLabel = "Scholar-Warrior Protocol",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 24,
            posterRes = R.drawable.img_anime_gohan_chamber,
            accentColor = NexusGold,
            pairedDietId = "home_everyday",
            beginnerMoves = listOf(
                "20 Push-Ups (4 x 5 clean form)",
                "20 Sit-Ups + 20 Superman Back Extensions",
                "25 Bodyweight Squats (crisp posture)",
                "15 min Study-Break Brisk Walk or Easy Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10)",
                "50 Sit-Ups + 45 sec Plank",
                "50 Squats & Alternating Lunges",
                "4–5 km Steady Chamber Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean partitioned sets)",
                "100 Core Reps (sit-ups + V-tucks)",
                "100 Squats (4 x 25)",
                "5–10 km Endurance Run"
            ),
            mon = "Chamber Push & Desk-Posture Reset",
            tue = "Warrior Leg Drive & Core Stability",
            wed = "Study Recovery Walk & Spine Stretch",
            thu = "Full Chamber Conditioning Circuit",
            fri = "Aerobic Run & Focus Breathwork",
            sat = "Go Beyond Weekend Session & Rest",
            quote = "Train your mind and your body together—hidden potential awakens through steady work.",
            originSummary = "Gohan proves you can pursue big academic dreams while cultivating remarkable physical fitness—staying kind, focused, and disciplined every day.",
            morningHabit = "Hydrate and complete a 5-minute posture wake-up before classes or work.",
            coreHabit = "Pair a 25-minute deep focus block with a 20-minute movement session.",
            eveningHabit = "Pack tomorrow's books/gear and protect 8 hours of sleep."
        ),
        AnimePosterSeed(
            id = "anime_zoro_three_sword",
            number = 64,
            name = "Zoro's Three-Sword Style Workout",
            inspiration = "Roronoa Zoro • Beyond The Limits",
            focusTag = "Strength",
            tagline = "Unstoppable upper-body grit, iron core, powerful legs, and unwavering daily focus.",
            summary = "Channeled from Roronoa Zoro's legendary devotion to training—combining heavy-feel bodyweight push strength, core armor, deep leg stability, and stamina with wise recovery naps.",
            difficultyLabel = "Three-Sword Strength",
            xpPerDay = 70,
            weeklyDays = 5,
            avgDurationMin = 26,
            posterRes = R.drawable.img_anime_zoro_three_sword,
            accentColor = NexusSage,
            pairedDietId = "monarch_fuel",
            beginnerMoves = listOf(
                "20 Slow Push-Ups + 20 sec Shoulder-Tap Plank",
                "20 Sit-Ups or Reverse Crunches",
                "25 Wide-Stance Squats (solid sword stance)",
                "15 min Steady Walk or Light Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (wide, regular & close-grip mix)",
                "50 Sit-Ups + 60 sec Core Plank",
                "60 Deep Squats & Split Squats",
                "4–5 km Steady Endurance Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (partitioned clean sets)",
                "100 Core Reps (sit-ups, hollow holds & planks)",
                "100 Squats (4 x 25)",
                "5–10 km Endurance Run + Grip/Forearm Stretch"
            ),
            mon = "Three-Sword Push, Grip & Core",
            tue = "Iron Stance Legs & Balance",
            wed = "Zoro Recovery Nap, Walk & Mobility",
            thu = "Full Santoryu Strength Circuit",
            fri = "Endurance Run & Shoulder Care",
            sat = "Limit-Breaker Weekend Circuit",
            quote = "Discipline needs zero applause—train honestly today and rest like a warrior tonight.",
            originSummary = "Zoro's routine is famous for two things: relentless training discipline and deep, unapologetic recovery sleep—reminding us that growth requires both effort and rest.",
            morningHabit = "Start with 3 minutes of wrist, forearm, and shoulder mobility.",
            coreHabit = "Keep every rep strict from start to finish—never cut range of motion.",
            eveningHabit = "Honor true recovery with hearty food, stretching, and deep sleep."
        ),
        AnimePosterSeed(
            id = "anime_gojo_limitless",
            number = 65,
            name = "Gojo's Limitless Workout",
            inspiration = "Satoru Gojo • Infinite Focus",
            focusTag = "Breath & Yoga",
            tagline = "Effortless poise, calm core power, agile bodyweight flow, and infinite mental clarity.",
            summary = "Inspired by Satoru Gojo's effortless composure and Infinite Focus—combining sharp calisthenics, single-leg balance, calm breath control, and light aerobic stamina.",
            difficultyLabel = "Infinite Focus & Balance",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 22,
            posterRes = R.drawable.img_anime_gojo_limitless,
            accentColor = NexusSky,
            pairedDietId = "mindful_veg",
            beginnerMoves = listOf(
                "20 Crisp Push-Ups + 30 sec Single-Leg Balance/side",
                "20 Controlled Core Sit-Ups or Dead-Bugs",
                "25 Smooth Bodyweight Squats",
                "15 min Calm Brisk Walk or Light Run"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10 effortless tempo)",
                "50 Sit-Ups + 45 sec Hollow-Body Hold",
                "50 Squats + 20 Controlled Lunges",
                "4–5 km Smooth Aerobic Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean, calm sets)",
                "100 Core Reps (sit-ups + balance planks)",
                "100 Squats (4 x 25)",
                "5–10 km Focused Flow Run"
            ),
            mon = "Limitless Upper Control & Posture",
            tue = "Single-Leg Balance & Squat Flow",
            wed = "Six-Eyes Breathwork & Yoga Reset",
            thu = "Infinite Focus Full-Body Circuit",
            fri = "Smooth Aerobic Run & Core",
            sat = "Poise & Mobility Synthesis",
            quote = "Stay relaxed, smile through the challenge, and move with effortless focus.",
            originSummary = "Gojo's calm presence shows that peak focus feels relaxed rather than frantic—combining crisp posture, playful confidence, and balanced recovery.",
            morningHabit = "Take 2 minutes of calm box breathing to clear mental noise.",
            coreHabit = "Move with smooth, relaxed control—zero unnecessary tension in shoulders.",
            eveningHabit = "Stretch hips and spine calmly and keep your evening light-hearted."
        ),
        AnimePosterSeed(
            id = "anime_jinwoo_system",
            number = 66,
            name = "Sung Jinwoo's The System Workout",
            inspiration = "Sung Jin-Woo • Daily Quest",
            focusTag = "Calisthenics",
            tagline = "The iconic Daily Quest: push-ups, sit-ups, squats, and running—scaled safely to level up.",
            summary = "Inspired by Sung Jin-Woo's System Daily Quest—turning push-ups, core work, squats, and steady running into a rewarding daily XP streak with safe progression tiers and rest.",
            difficultyLabel = "System Daily Quest",
            xpPerDay = 70,
            weeklyDays = 5,
            avgDurationMin = 25,
            posterRes = R.drawable.img_anime_jinwoo_system,
            accentColor = NexusSky,
            pairedDietId = "monarch_fuel",
            beginnerMoves = listOf(
                "Daily Quest Tier 1: 20 Push-Ups (incline or knee)",
                "Daily Quest Tier 1: 20 Controlled Sit-Ups / Core Reps",
                "Daily Quest Tier 1: 25 Bodyweight Squats",
                "Daily Quest Tier 1: 1.5–2 km Brisk Walk or Easy Jog"
            ),
            steadyMoves = listOf(
                "Daily Quest Tier 2: 50 Push-Ups (5 x 10)",
                "Daily Quest Tier 2: 50 Sit-Ups + 45 sec Plank",
                "Daily Quest Tier 2: 50 Bodyweight Squats",
                "Daily Quest Tier 2: 3–5 km Steady Run"
            ),
            heroMoves = listOf(
                "Daily Quest Tier 3: 100 Push-Ups (clean sets)",
                "Daily Quest Tier 3: 100 Core Reps (sit-ups + planks)",
                "Daily Quest Tier 3: 100 Bodyweight Squats",
                "Daily Quest Tier 3: 5–10 km Aerobic Run"
            ),
            mon = "System Quest: Push & Core Stat Up",
            tue = "System Quest: Agility Run & Squats",
            wed = "Recovery Buff: Mobility & Hydration",
            thu = "System Quest: Full 4-Exercise Circuit",
            fri = "Endurance Dungeon Run & Core",
            sat = "Level-Up Boss Circuit & Cool-Down",
            quote = "Every completed daily quest compounds—rise steadily and earn your next level.",
            originSummary = "Sung Jin-Woo rose from E-Rank through unwavering daily preparation—proving that small, repeatable daily quests transform anyone over time.",
            morningHabit = "Open your quest checklist right after waking and drink water.",
            coreHabit = "Check off each scaled exercise with clean form—no skipped warm-ups.",
            eveningHabit = "Log your XP and protect sleep so your recovery buff stays active."
        ),
        AnimePosterSeed(
            id = "anime_saitama_hero",
            number = 67,
            name = "Saitama's Hero Workout",
            inspiration = "Saitama • Consistency No Excuses",
            focusTag = "Calisthenics",
            tagline = "The classic Hero blueprint—push-ups, sit-ups, squats, and running built for everyday consistency.",
            summary = "Celebrates Saitama's honest, zero-gimmick Hero Workout—scaled cleanly across Beginner (20%), Steady (50%), and Hero (100%) tiers with built-in rest so anyone can stay consistent.",
            difficultyLabel = "Classic Hero Consistency",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 24,
            posterRes = R.drawable.img_anime_saitama_hero,
            accentColor = NexusGold,
            pairedDietId = "home_everyday",
            beginnerMoves = listOf(
                "20 Push-Ups (wall, incline, or knee sets)",
                "20 Sit-Ups or Gentle Core Crunches",
                "20 Bodyweight Squats (smooth full depth)",
                "1.5–2 km Easy Walk or Light Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 relaxed sets of 10)",
                "50 Sit-Ups (4–5 comfortable sets)",
                "50 Tempo Squats (2 x 25)",
                "3–5 km Easy Conversational Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean sets across session)",
                "100 Core Reps (sit-ups + plank stability)",
                "100 Bodyweight Squats (4 x 25)",
                "5–10 km Steady Endurance Run"
            ),
            mon = "Hero Basics: Upper Push & Core",
            tue = "Hero Basics: Squats & Easy Run",
            wed = "Honest Recovery Walk & Stretch",
            thu = "Classic 4-Move Hero Circuit",
            fri = "Steady Aerobic Run & Mobility",
            sat = "Weekend Consistency Session",
            quote = "Keep it simple, eat three honest meals, and show up consistently.",
            originSummary = "Saitama's charm lies in radical simplicity: no expensive equipment, no ego, just modest everyday basics repeated with steady determination.",
            morningHabit = "Eat a simple nourishing breakfast (even a banana!) and hydrate.",
            coreHabit = "Keep the routine simple—consistency matters more than complexity.",
            eveningHabit = "Enjoy a calm home-cooked meal and skip stress before bedtime."
        ),
        AnimePosterSeed(
            id = "anime_deku_ofa",
            number = 68,
            name = "Deku's One For All Workout",
            inspiration = "Izuku Midoriya • UA Training Routine",
            focusTag = "Running & Cardio",
            tagline = "Beach-to-UA conditioning: full-body bodyweight strength, notebook tracking, and Plus Ultra stamina.",
            summary = "Inspired by Deku's Takoba Beach preparation and UA High conditioning—building a sturdy, resilient vessel through progressive calisthenics, running stamina, and thoughtful self-tracking.",
            difficultyLabel = "UA Hero Conditioning",
            xpPerDay = 65,
            weeklyDays = 5,
            avgDurationMin = 25,
            posterRes = R.drawable.img_anime_deku_ofa,
            accentColor = NexusSage,
            pairedDietId = "athletic_clean",
            beginnerMoves = listOf(
                "20 Push-Ups (incline or knee, strong core)",
                "20 Sit-Ups + 20 Glute Bridges",
                "25 Bodyweight Squats + 10 Alternating Lunges",
                "15 min Brisk Beach-Pace Walk or Easy Jog"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10)",
                "50 Sit-Ups + 45 sec Forearm Plank",
                "50 Athletic Squats & Jump-Step Squats",
                "4–5 km UA Endurance Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean sets, protect wrists & shoulders)",
                "100 Core Reps (sit-ups + hollow holds)",
                "100 Squats (4 x 25)",
                "5–10 km Aerobic Run + Full Cool-Down"
            ),
            mon = "Vessel Prep: Upper Push & Core",
            tue = "Shoot-Style Legs & Footwork",
            wed = "Hero Notebook Review & Recovery Stretch",
            thu = "UA Full-Body Conditioning Circuit",
            fri = "Endurance Run & Breath Control",
            sat = "Plus Ultra Milestone Circuit & Rest",
            quote = "Strengthen your foundation patiently—every small note and rep prepares you for Plus Ultra.",
            originSummary = "Deku's growth starts with a training notebook and a balanced plan—respecting recovery, learning from mistakes, and strengthening his body step by step.",
            morningHabit = "Jot down one training or study intention in your daily notes.",
            coreHabit = "Build your vessel safely—stop if a joint aches and prioritize form.",
            eveningHabit = "Review today's progress kindly and get restful sleep."
        ),
        AnimePosterSeed(
            id = "anime_ashborn_monarch",
            number = 69,
            name = "Ashborn's King of the Dead Workout",
            inspiration = "Ashborn • Monarch's Daily Task",
            focusTag = "Strength",
            tagline = "Sovereign calisthenics mastery, commanding core control, and relentless endurance.",
            summary = "Inspired by Ashborn's Monarch Daily Task—an elite yet safely scaled bodyweight progression uniting upper-body command, iron core strength, leg power, and steady endurance.",
            difficultyLabel = "Monarch Sovereign Protocol",
            xpPerDay = 75,
            weeklyDays = 5,
            avgDurationMin = 26,
            posterRes = R.drawable.img_anime_ashborn_monarch,
            accentColor = NexusViolet,
            pairedDietId = "monarch_fuel",
            beginnerMoves = listOf(
                "20 Controlled Push-Ups (4 x 5)",
                "20 Sit-Ups + 30 sec Sovereign Plank",
                "25 Bodyweight Squats (commanding posture)",
                "15 min Steady Evening Walk or Easy Run"
            ),
            steadyMoves = listOf(
                "50 Push-Ups (5 x 10 strict form)",
                "50 Sit-Ups + 60 sec Plank",
                "50 Deep Squats + 20 Reverse Lunges",
                "4–5 km Steady Monarch Run"
            ),
            heroMoves = listOf(
                "100 Push-Ups (clean partitioned sets)",
                "100 Core Reps (sit-ups + hollow rocks)",
                "100 Squats (4 x 25)",
                "6–10 km Endurance Run + Mobility Reset"
            ),
            mon = "Monarch Upper Command & Core",
            tue = "Sovereign Leg Power & Stance",
            wed = "Shadow Sanctuary Mobility & Walk",
            thu = "Monarch Daily Task Full Circuit",
            fri = "Endurance Run & Core Armor",
            sat = "Shadow Rise Conditioning & Recovery",
            quote = "True sovereignty begins with quiet mastery over your daily habits.",
            originSummary = "Ashborn represents calm, ancient leadership—never hurried, always composed, balancing decisive daily training with composed stillness and recovery.",
            morningHabit = "Begin the morning unhurried with hydration and upright posture.",
            coreHabit = "Complete your scheduled daily task with calm focus and zero rushing.",
            eveningHabit = "Reflect quietly for 3 minutes and release tension with deep stretching."
        )
    )

    val templates: List<AnimeWorkoutTemplate> = seeds.map { s ->
        val lot = "LOT NX-${s.number}"
        val restTitle = "Full Rest & Recovery Sanctuary"
        AnimeWorkoutTemplate(
            id = s.id,
            lotCode = lot,
            name = s.name,
            inspiration = s.inspiration,
            focusTag = s.focusTag,
            tagline = s.tagline,
            summary = s.summary,
            difficultyLabel = s.difficultyLabel,
            xpMark = "+${s.xpPerDay} XP / DAY",
            weeklyDays = s.weeklyDays,
            avgDurationMin = s.avgDurationMin,
            posterRes = s.posterRes,
            accentColor = s.accentColor,
            beginnerScaling = s.beginnerMoves,
            steadyScaling = s.steadyMoves,
            heroScaling = s.heroMoves,
            weeklySchedule = listOf(
                TemplateDaySchedule("MON", s.mon, categoryForFocus(s.focusTag), s.avgDurationMin),
                TemplateDaySchedule("TUE", s.tue, "endurance", (s.avgDurationMin - 2).coerceAtLeast(15)),
                TemplateDaySchedule("WED", s.wed, "recovery", 15),
                TemplateDaySchedule("THU", s.thu, categoryForFocus(s.focusTag), s.avgDurationMin),
                TemplateDaySchedule("FRI", s.fri, "endurance", s.avgDurationMin),
                TemplateDaySchedule("SAT", s.sat, "yoga", (s.avgDurationMin - 4).coerceAtLeast(14)),
                TemplateDaySchedule("SUN", restTitle, "rest", 0, restDay = true)
            ),
            pairedDietId = s.pairedDietId,
            isHeroineSpotlight = false
        )
    }

    val ids: Set<String> = seeds.map { it.id }.toSet()

    private val dossiersById: Map<String, TemplateLifeDossier> = seeds.associate { s ->
        s.id to TemplateLifeDossier(
            archetypeTitle = s.inspiration,
            dossierLabel = "ANIME ARCHETYPE & DAILY RHYTHM",
            signatureQuote = s.quote,
            originSummary = s.originSummary,
            chapters = listOf(
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 01 // FOUNDATION",
                    title = "Starting Where You Are",
                    narrative = "Every iconic anime training arc starts with honest fundamentals—respecting clean form, warm-ups, and sustainable Beginner scaling before chasing huge numbers."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 02 // DISCIPLINE",
                    title = "Building the Daily Streak",
                    narrative = "By showing up five days a week with ${s.name}, movement shifts from forced willpower into an automatic daily rhythm backed by balanced nutrition."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 03 // MASTERY",
                    title = "Effort Paired With Rest",
                    narrative = "Progress happens when purposeful sessions meet real rest days, hydration, and sleep—protecting your energy for school, work, and life."
                )
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("07:00 AM", "Morning Awakening & Hydration", s.morningHabit),
                DailyLifeBeat("12:30 PM", "Balanced Midday Fuel", "Eat a wholesome, unhurried meal to power afternoon energy."),
                DailyLifeBeat("17:30 PM", s.name, s.coreHabit),
                DailyLifeBeat("21:00 PM", "Evening Recovery Wind-Down", s.eveningHabit)
            ),
            lifeLessons = listOf(
                "Scale reps intelligently to your energy—clean form always beats reckless exhaustion.",
                "Protect at least one full rest day every week so muscles and focus grow stronger.",
                "Track small daily wins; 50 honest days beat one extreme day every single time."
            ),
            lifeHabits = listOf(
                "${s.name.substringBefore("'").substringBefore(" ")} Morning Reset" to s.morningHabit,
                "Focused Training Block" to s.coreHabit,
                "Evening Recovery Ritual" to s.eveningHabit
            )
        )
    }

    fun dossierOrNull(templateId: String): TemplateLifeDossier? = dossiersById[templateId]

    private fun categoryForFocus(focusTag: String): String = when (focusTag) {
        "Breath & Yoga", "Yoga & Mobility" -> "yoga"
        "Running & Cardio" -> "endurance"
        else -> "fitness"
    }
}
