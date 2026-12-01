package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.ui.theme.NexusGold
import com.example.ui.theme.NexusHotRed
import com.example.ui.theme.NexusSage
import com.example.ui.theme.NexusSky
import com.example.ui.theme.NexusViolet
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

// =========================================================================
// FIRESTORE PERSISTENT MODELS (1:1 PARITY WITH firestore.rules)
// =========================================================================

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val avatarKey: String = "martial_artist",
    val language: String = "en",
    val experienceLevel: String = "beginner",
    val preferredModes: List<String> = listOf("yoga", "fitness"),
    val preferredDurationMin: Int = 15,
    val selectedCharacterId: String = "kuro",
    val totalXp: Int = 0,
    val completedSessionsCount: Int = 0,
    val dailyCheckIn: String = "",
    val lastCheckInDateKey: String = "",
    val checkInDates: List<String> = emptyList(),
    val onboardingDone: Boolean = false,
    val darkMode: Boolean = false,
    val reducedMotion: Boolean = false,
    val remindersEnabled: Boolean = false,
    val avoidMovements: String = "",
    val heightCm: Double = 0.0,
    val targetWeightKg: Double = 0.0,
    val fitnessGoal: String = "",
    val goalSummary: String = "",
    val weeklySessionsGoal: Int = 3,
    val trainingEnvironment: String = "home",
    val activeTemplateId: String = "jinwoo_protocol",
    val preferredWorkoutDays: List<String> = listOf("MON", "TUE", "WED", "FRI", "SAT"),
    val defaultRestSeconds: Int = 45,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CompletedSession(
    @DocumentId val id: String = "",
    val title: String = "",
    val category: String = "yoga",
    val durationMin: Int = 15,
    val xpAwarded: Int = 40,
    val notes: String = "",
    @ServerTimestamp val completedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class RoutineStep(
    val title: String = "",
    val category: String = "yoga",
    val durationMin: Int = 15,
    val restDay: Boolean = false
)

@Keep
@IgnoreExtraProperties
data class CustomRoutine(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val sessionItems: List<RoutineStep> = emptyList(),
    val preferredDays: List<String> = emptyList(),
    val aiGenerated: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WeeklyPlanItem(
    @DocumentId val id: String = "",
    val dayOfWeek: String = "MON",
    val title: String = "",
    val category: String = "yoga",
    val durationMin: Int = 15,
    val restDay: Boolean = false,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyTask(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "wellness",
    val estimatedMin: Int = 10,
    val status: String = "pending",
    val xpReward: Int = 25,
    val dateKey: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CharacterProgress(
    @DocumentId val id: String = "",
    val characterKey: String = "kuro",
    val unlocked: Boolean = false,
    val evolutionStage: Int = 1,
    val selected: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProgressRecord(
    @DocumentId val id: String = "",
    val activityType: String = "session_complete",
    val label: String = "",
    val xpDelta: Int = 0,
    val rankSnapshot: String = "Seed",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BodyMetricEntry(
    @DocumentId val id: String = "",
    val weightKg: Double = 0.0,
    val heightCm: Double = 0.0,
    val bmi: Double = 0.0,
    val dateKey: String = "",
    val note: String = "",
    @ServerTimestamp val recordedAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SupportRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val subject: String = "",
    val message: String = "",
    val category: String = "support",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppConfig(
    @DocumentId val id: String = "global",
    val aiCoachEnabled: Boolean = true,
    val characterViewer3dEnabled: Boolean = true,
    val featuredBannerNote: String = "Season 1: Steady Foundations — Rest and consistency build mastery.",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Traveler",
    val avatarKey: String = "kuro",
    val rankName: String = "Seed",
    val totalXp: Int = 0,
    val completedSessionsCount: Int = 0,
    val kudosCount: Int = 0,
    val publicEntry: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CommunityMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Traveler",
    val avatarKey: String = "kuro",
    val rankName: String = "Seed",
    val channel: String = "general",
    val text: String = "",
    val cheersCount: Int = 0,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// =========================================================================
// DOMAIN CATALOGS — TRAINING LIBRARY, RANKS, CHARACTERS, ACHIEVEMENTS
// =========================================================================

enum class TrainingCategory(val key: String, val labelEn: String, val labelHi: String) {
    YOGA("yoga", "Yoga", "योग"),
    FITNESS("fitness", "Fitness", "फिटनेस"),
    ENDURANCE("endurance", "Endurance", "सहनशक्ति"),
    RECOVERY("recovery", "Recovery", "रिकवरी");

    companion object {
        fun fromKey(key: String): TrainingCategory =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: YOGA
    }
}

data class TrainingSessionTemplate(
    val id: String,
    val title: String,
    val titleHi: String,
    val description: String,
    val descriptionHi: String,
    val category: TrainingCategory,
    val durationMin: Int,
    val difficulty: String,
    val equipment: String,
    val xpReward: Int,
    val purpose: String,
    val steps: List<String>,
    val easierAlternatives: List<String>,
    val restGuidance: String
)

object TrainingCatalog {
    val sessions: List<TrainingSessionTemplate> = listOf(
        TrainingSessionTemplate(
            id = "mobility_flow",
            title = "Mobility Flow",
            titleHi = "मोबिलिटी फ्लो",
            description = "Fluid joint circles, gentle thoracic twists, and hip openers to wake up stiff muscles.",
            descriptionHi = "कठोर मांसपेशियों को आराम देने के लिए सौम्य जोड़ और हिप मोबिलिटी अभ्यास।",
            category = TrainingCategory.YOGA,
            durationMin = 12,
            difficulty = "Beginner",
            equipment = "None (Mat optional)",
            xpReward = 45,
            purpose = "Improve comfortable everyday joint range of motion without strain.",
            steps = listOf(
                "Neck & Shoulder Rolls (2 min): Slow circles with relaxed jaw and steady nasal breathing.",
                "Cat-Cow Spine Wave (3 min): Move gently between arching and rounding on hands and knees.",
                "Thread the Needle (3 min): Gentle upper-back rotation, 4 slow breaths each side.",
                "Low Lunge Hip Drift (2 min): Soft forward sway with padded back knee.",
                "Seated Forward Ease (2 min): Bent knees, relaxed neck, slow exhale."
            ),
            easierAlternatives = listOf(
                "Perform Cat-Cow seated on a sturdy chair if kneeling feels uncomfortable.",
                "Keep range of motion small — comfort comes before depth."
            ),
            restGuidance = "Pause for 3 slow breaths between transitions. Stop immediately if you feel sharp joint discomfort."
        ),
        TrainingSessionTemplate(
            id = "bodyweight_basics",
            title = "Bodyweight Basics",
            titleHi = "बॉडीवेट बेसिक्स",
            description = "Foundational movement patterns — squats, wall push-ups, hinges, and controlled marches.",
            descriptionHi = "स्क्वाट, वॉल पुश-अप और संतुलित मूवमेंट के आसान शुरुआती अभ्यास।",
            category = TrainingCategory.FITNESS,
            durationMin = 15,
            difficulty = "Beginner",
            equipment = "None (Wall or chair optional)",
            xpReward = 55,
            purpose = "Build everyday movement coordination and gentle full-body stability.",
            steps = listOf(
                "Warm-Up March & Arm Swings (3 min): Easy rhythmic stepping in place.",
                "Chair-Tap Squats (3 min): 2 relaxed sets of 8–10 reps, sitting lightly toward a chair.",
                "Wall or Incline Push-Ups (3 min): 2 sets of 6–10 smooth reps with steady core.",
                "Hip Hinge Good-Mornings (3 min): Soft knees, neutral back, slow controlled tempo.",
                "Standing Cool-Down Stretch (3 min): Gentle calf and chest opener."
            ),
            easierAlternatives = listOf(
                "Use a higher wall angle for push-ups and shallower knee bend on squats.",
                "Cut sets in half anytime — one quality set is plenty."
            ),
            restGuidance = "Take 45–60 seconds of easy rest between every exercise. Sip water and keep breathing smoothly."
        ),
        TrainingSessionTemplate(
            id = "core_control",
            title = "Core Control",
            titleHi = "कोर कंट्रोल",
            description = "Steady trunk stability with dead-bugs, bird-dogs, and gentle glute bridges.",
            descriptionHi = "डेड-बग, बर्ड-डॉग और ग्लूट ब्रिज के साथ स्थिर कोर नियंत्रण अभ्यास।",
            category = TrainingCategory.FITNESS,
            durationMin = 12,
            difficulty = "Beginner–Steady",
            equipment = "Mat or soft rug",
            xpReward = 50,
            purpose = "Develop calm posture support and mid-body coordination.",
            steps = listOf(
                "Supine Diaphragmatic Breathing (2 min): Feel ribs gently expand and soften.",
                "Glute Bridge Lifts (3 min): 2 sets of 8 slow lifts with a brief pause at top.",
                "Modified Dead-Bug Heel Taps (3 min): Lower one heel at a time keeping lower back cozy.",
                "Tabletop Bird-Dog Reach (2 min): Extend one leg or arm gently at a time.",
                "Child's Pose Rest (2 min): Soften shoulders and breathe deeply."
            ),
            easierAlternatives = listOf(
                "Keep feet on the floor during dead-bugs and lift just one knee slightly.",
                "Do Bird-Dog with only arm reaches or only leg slides."
            ),
            restGuidance = "Rest flat on your back for 30 seconds whenever your lower back feels tired."
        ),
        TrainingSessionTemplate(
            id = "reset_restore",
            title = "Reset & Restore",
            titleHi = "रीसेट और रीस्टोर",
            description = "Calming restorative stretches, legs-up-the-wall, and gentle evening nervous system reset.",
            descriptionHi = "थकान कम करने और मन शांत करने के लिए सौम्य रीस्टोरेटिव स्ट्रेच और विश्राम।",
            category = TrainingCategory.RECOVERY,
            durationMin = 15,
            difficulty = "All Levels",
            equipment = "Pillow or folded blanket",
            xpReward = 45,
            purpose = "Honor recovery as an essential part of sustainable wellness.",
            steps = listOf(
                "Supported Reclined Rest (3 min): Pillow under knees, palms open.",
                "Supine Knee-to-Chest Hug (3 min): Gentle side-to-side rocking.",
                "Reclined Gentle Twist (4 min): Knees supported by cushion, 2 min per side.",
                "Legs Elevated on Chair or Wall (3 min): Relax calves and lower back.",
                "Quiet Reflection Breath (2 min): 4-second inhale, 6-second exhale."
            ),
            easierAlternatives = listOf(
                "Skip the twist and stay in supported reclined rest if tired.",
                "Use extra cushions under head and knees for total comfort."
            ),
            restGuidance = "This entire session IS rest. Move slowly and treat comfort as the main goal."
        ),
        TrainingSessionTemplate(
            id = "balance_practice",
            title = "Balance Practice",
            titleHi = "बैलेंस प्रैक्टिस",
            description = "Mindful standing stability, tree-pose variations, and slow weight shifts.",
            descriptionHi = "संतुलन और एकाग्रता बढ़ाने के लिए सरल वृक्षासन और स्थिरता अभ्यास।",
            category = TrainingCategory.YOGA,
            durationMin = 10,
            difficulty = "Beginner",
            equipment = "Wall or chair nearby for light support",
            xpReward = 40,
            purpose = "Build ankle stability, calm concentration, and body awareness.",
            steps = listOf(
                "Mountain Grounding (2 min): Feel weight evenly across both feet.",
                "Heel-to-Toe Tandem Stand (2 min): Hold near a wall for 20–30 seconds per side.",
                "Kickstand Tree Pose (3 min): Rest heel on opposite ankle with toes touching the floor.",
                "Slow Weight-Shift Steps (2 min): Deliberate tai-chi style forward steps.",
                "Ankle Circles & Shake-Out (1 min): Release tension gently."
            ),
            easierAlternatives = listOf(
                "Keep one hand resting lightly on a chair back or wall throughout.",
                "Keep both toes touching the mat in Kickstand Tree."
            ),
            restGuidance = "Wobbling is normal and part of learning! Reset calmly whenever you step down."
        ),
        TrainingSessionTemplate(
            id = "breath_focus",
            title = "Breath & Focus",
            titleHi = "श्वास और एकाग्रता",
            description = "Box breathing, calm exhale lengthening, and mindful attention reset.",
            descriptionHi = "बॉक्स ब्रीदिंग और शांत श्वास के माध्यम से मानसिक स्पष्टता और विश्राम।",
            category = TrainingCategory.RECOVERY,
            durationMin = 8,
            difficulty = "All Levels",
            equipment = "Comfortable seat",
            xpReward = 35,
            purpose = "Settle a busy mind and reconnect with gentle, natural breathing.",
            steps = listOf(
                "Comfortable Seat & Posture Check (1 min): Drop shoulders away from ears.",
                "Natural Breath Observation (2 min): Notice breath without forcing it.",
                "Gentle 4-4-4-4 Box Rhythm (3 min): Inhale 4, hold softly 4, exhale 4, pause 4.",
                "Extended Exhale (2 min): Inhale 4 counts, exhale 6 counts softly."
            ),
            easierAlternatives = listOf(
                "Skip breath holds if they feel tense — use simple 3-count inhale and 4-count exhale."
            ),
            restGuidance = "Return to natural breathing immediately if you ever feel lightheaded."
        ),
        TrainingSessionTemplate(
            id = "gentle_walk_cadence",
            title = "Indoor Walk & Cadence",
            titleHi = "आसान वॉक और लय",
            description = "Low-impact walking intervals and easy marching that can be done outdoors or at home.",
            descriptionHi = "घर या बाहर करने योग्य कम प्रभाव वाली आरामदायक वॉकिंग और कदम अभ्यास।",
            category = TrainingCategory.ENDURANCE,
            durationMin = 15,
            difficulty = "Beginner",
            equipment = "Comfortable shoes",
            xpReward = 50,
            purpose = "Support comfortable daily movement at a conversational pace.",
            steps = listOf(
                "Easy Stroll Warm-Up (3 min): Relaxed pace where talking feels effortless.",
                "Steady Rhythm Walk (6 min): Natural arm swing and upright posture.",
                "Gentle Side-Steps & Turns (3 min): Light coordination variety.",
                "Slow Cool-Down Walk (3 min): Gradually settle breathing."
            ),
            easierAlternatives = listOf(
                "Break into two 7-minute walks at different times of the day."
            ),
            restGuidance = "Keep a comfortable conversational pace — never push through dizziness or pain."
        ),
        TrainingSessionTemplate(
            id = "sunrise_yoga_basics",
            title = "Morning Yoga Basics",
            titleHi = "सुबह का सरल योग",
            description = "Gentle standing stretches, half-sun salutations, and calm breathing to start the day.",
            descriptionHi = "दिन की सौम्य शुरुआत के लिए खड़े होकर करने वाले सरल योग स्ट्रेच।",
            category = TrainingCategory.YOGA,
            durationMin = 14,
            difficulty = "Beginner",
            equipment = "Mat optional",
            xpReward = 50,
            purpose = "Ease morning stiffness with unhurried, beginner-friendly stretches.",
            steps = listOf(
                "Standing Side Crescent Stretch (3 min): Reach gently overhead, soft knees.",
                "Half Sun-Salutation Flow (4 min): Raise arms, gentle fold with bent knees, rise slowly.",
                "Warrior I Ease (4 min): Short comfortable stance, steady breath.",
                "Standing Chest Opener & Breath (3 min): Roll shoulders open."
            ),
            easierAlternatives = listOf(
                "Keep hands on thighs during forward fold instead of reaching the floor."
            ),
            restGuidance = "Move at the speed of your breath; pause in Mountain Pose whenever you wish."
        ),
        TrainingSessionTemplate(
            id = "low_impact_flow",
            title = "Low-Impact Rhythm",
            titleHi = "लो-इम्पैक्ट मूवमेंट",
            description = "Joint-friendly step touches, knee lifts, and smooth arm patterns with zero jumping.",
            descriptionHi = "बिना कूदे जोड़ों के लिए सुरक्षित स्टेप-टच और हल्का कार्डियो प्रवाह।",
            category = TrainingCategory.ENDURANCE,
            durationMin = 12,
            difficulty = "Beginner–Steady",
            equipment = "None",
            xpReward = 45,
            purpose = "Build gradual stamina gently without high-impact landings.",
            steps = listOf(
                "Step-Touch Warm-Up (3 min): Smooth side-to-side steps.",
                "Alternating Knee Lifts & Reach (3 min): Easy controlled tempo.",
                "Box Step Pattern (3 min): Forward-forward, back-back with light arms.",
                "Slow Walk & Breath Reset (3 min): Bring heart rate down softly."
            ),
            easierAlternatives = listOf(
                "Keep arms at waist level and slow the stepping rhythm."
            ),
            restGuidance = "Take a 30-second standing breath break anytime you want."
        ),
        TrainingSessionTemplate(
            id = "desk_posture_break",
            title = "Study & Desk Stretch",
            titleHi = "डेस्क और स्टडी ब्रेक",
            description = "Quick upper-back, wrist, and neck relief designed for students and desk sessions.",
            descriptionHi = "पढ़ाई या काम के बीच गर्दन, कंधे और कलाई के आराम के लिए त्वरित स्ट्रेच।",
            category = TrainingCategory.RECOVERY,
            durationMin = 6,
            difficulty = "All Levels",
            equipment = "Chair",
            xpReward = 30,
            purpose = "Refresh posture and ease screen-time tension gently.",
            steps = listOf(
                "Wrist Circles & Finger Spreads (1 min): Release typing tension.",
                "Seated Chin Tucks & Ear-to-Shoulder Tilt (2 min): Very gentle side stretch.",
                "Seated Cactus Arm Opener (2 min): Gently open chest on inhale.",
                "Eye-Rest 20-20-20 Pause (1 min): Look softly at a distant point."
            ),
            easierAlternatives = listOf(
                "Do just the wrist circles and shoulder rolls if short on time."
            ),
            restGuidance = "Keep stretches gentle (3 out of 10 intensity) — never force neck stretches."
        )
    )

    fun byId(id: String): TrainingSessionTemplate? = sessions.firstOrNull { it.id == id }
}

// =========================================================================
// FICTIONAL RPG RANKS (XP NEVER MEASURES REAL-WORLD WORTH OR FITNESS ABILITY)
// =========================================================================

data class RankTier(
    val name: String,
    val nameHi: String,
    val minXp: Int,
    val badgeTitle: String
)

object RankSystem {
    val tiers: List<RankTier> = listOf(
        RankTier("Seed", "बीज (Seed)", 0, "First Step Awakened"),
        RankTier("Explorer", "अन्वेषक (Explorer)", 150, "Pathfinder"),
        RankTier("Apprentice", "शिष्य (Apprentice)", 350, "Steady Student"),
        RankTier("Adept", "निपुण (Adept)", 650, "Flow Weaver"),
        RankTier("Elite", "एलीट (Elite)", 1050, "Vanguard Spirit"),
        RankTier("Master", "मास्टर (Master)", 1550, "Horizon Keeper"),
        RankTier("Legend", "लेजेंड (Legend)", 2200, "Mythic Rhythm"),
        RankTier("Monarch", "मोनार्क (Monarch)", 3000, "Fit Ness Sovereign")
    )

    fun rankForXp(xp: Int): RankTier =
        tiers.lastOrNull { xp >= it.minXp } ?: tiers.first()

    fun nextRankForXp(xp: Int): RankTier? =
        tiers.firstOrNull { it.minXp > xp }

    fun progressToNext(xp: Int): Float {
        val current = rankForXp(xp)
        val next = nextRankForXp(xp) ?: return 1f
        val span = (next.minXp - current.minXp).coerceAtLeast(1)
        return ((xp - current.minXp).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
}

// =========================================================================
// ORIGINAL ANIME-INSPIRED CHARACTER SYSTEM (NON-COPYRIGHTED ARCHETYPES)
// =========================================================================

data class EvolutionStageSpec(
    val stage: Int,
    val name: String,
    val title: String,
    val cosmeticUnlock: String,
    val requiredXp: Int
)

data class AnimeCharacterSpec(
    val key: String,
    val name: String,
    val archetype: String,
    val personality: String,
    val backstory: String,
    val accentColor: Color,
    @DrawableRes val portraitRes: Int,
    val unlockXp: Int,
    val unlockHint: String,
    val evolutionStages: List<EvolutionStageSpec>
)

object CharacterCatalog {
    private fun stagesFor(baseTitle: String, unlockXp: Int): List<EvolutionStageSpec> = listOf(
        EvolutionStageSpec(1, "Awakening", "$baseTitle — Initiate", "Ember Ring Aura & Base Tunic", unlockXp),
        EvolutionStageSpec(2, "Training", "$baseTitle — Disciple", "Dual Orbit Sigils & Woven Sash", unlockXp + 180),
        EvolutionStageSpec(3, "Advanced", "$baseTitle — Tactician", "Luminous Rune Halo & Mantle", unlockXp + 420),
        EvolutionStageSpec(4, "Elite", "$baseTitle — Sovereign", "Prism Wave Trails & Crown Crest", unlockXp + 760),
        EvolutionStageSpec(5, "Legendary", "$baseTitle — Mythic", "Celestial Fit Ness Eclipse & Starlight Robes", unlockXp + 1200)
    )

    val characters: List<AnimeCharacterSpec> = listOf(
        AnimeCharacterSpec(
            key = "kuro",
            name = "Kurogane",
            archetype = "Shadow Monarch Archetype",
            personality = "Calm, steady, quietly encouraging, values patience over rush.",
            backstory = "Keeper of the Obsidian Dojo who mastered quiet consistency after learning that rest sharpens every disciplined step.",
            accentColor = NexusHotRed,
            portraitRes = R.drawable.img_char_kuro_1795884630612,
            unlockXp = 0,
            unlockHint = "Starter Companion — Unlocked from Day 1",
            evolutionStages = stagesFor("Shadow Vanguard", 0)
        ),
        AnimeCharacterSpec(
            key = "hana",
            name = "Hana Kaze",
            archetype = "Spirit & Breath Guardian",
            personality = "Warm, mindful, gentle mentor focused on breath and recovery.",
            backstory = "Wandering monk of the Autumn Courtyard who weaves slow breath, soft stretches, and restful pauses into daily calm.",
            accentColor = NexusSage,
            portraitRes = R.drawable.img_char_hana_1795884635007,
            unlockXp = 0,
            unlockHint = "Starter Companion — Unlocked from Day 1",
            evolutionStages = stagesFor("Wind Sanctuary", 0)
        ),
        AnimeCharacterSpec(
            key = "sora",
            name = "Soraia",
            archetype = "Infinity Master Archetype",
            personality = "Serene, philosophical, balances geometry of movement and stillness.",
            backstory = "Architect of the Floating Rings who teaches that balance grows through gentle repetition rather than force.",
            accentColor = NexusSky,
            portraitRes = R.drawable.img_char_sora_1795884634756,
            unlockXp = 150,
            unlockHint = "Unlocks at 150 XP (Explorer Rank)",
            evolutionStages = stagesFor("Infinity Sage", 150)
        ),
        AnimeCharacterSpec(
            key = "raijin",
            name = "Raijin Vex",
            archetype = "Elemental Warrior Archetype",
            personality = "Upbeat, enthusiastic, celebrates small wins and friendly pacing.",
            backstory = "Storm-courtyard athlete who channels kinetic sparks into playful bodyweight routines and always respects recovery days.",
            accentColor = NexusGold,
            portraitRes = R.drawable.img_char_raijin_1795884635376,
            unlockXp = 300,
            unlockHint = "Unlocks at 300 XP (Apprentice Path)",
            evolutionStages = stagesFor("Storm Striker", 300)
        ),
        AnimeCharacterSpec(
            key = "renji",
            name = "Renji Kage",
            archetype = "Shinobi Tactician Archetype",
            personality = "Clever, agile, loves planning smart short sessions.",
            backstory = "Quiet strategist of the Mist Library who crafts balanced weekly schedules mixing mobility, focus, and rest.",
            accentColor = NexusViolet,
            portraitRes = R.drawable.img_char_kuro_1795884630612,
            unlockXp = 550,
            unlockHint = "Unlocks at 550 XP (Adept Path)",
            evolutionStages = stagesFor("Mist Strategist", 550)
        ),
        AnimeCharacterSpec(
            key = "aria",
            name = "Aria Sol",
            archetype = "Disciplined Captain Archetype",
            personality = "Composed, supportive leader who champions sustainable habits.",
            backstory = "Captain of the Crimson Horizon Guild, guiding beginners and veterans alike toward joyful, pressure-free longevity.",
            accentColor = NexusHotRed,
            portraitRes = R.drawable.img_char_sora_1795884634756,
            unlockXp = 900,
            unlockHint = "Unlocks at 900 XP (Elite Path)",
            evolutionStages = stagesFor("Horizon Captain", 900)
        )
    )

    fun byKey(key: String): AnimeCharacterSpec =
        characters.firstOrNull { it.key == key } ?: characters.first()
}

// =========================================================================
// MUSCULAR ANIME PLAYER AVATARS (PROFILE, ONBOARDING & HEADER)
// =========================================================================

data class PlayerAvatarSpec(
    val key: String,
    val title: String,
    val classTitle: String,
    val auraLabel: String,
    val auraPrimary: Color,
    val auraSecondary: Color,
    @DrawableRes val portraitRes: Int
)

object PlayerAvatarCatalog {
    val avatars: List<PlayerAvatarSpec> = listOf(
        PlayerAvatarSpec(
            key = "martial_artist",
            title = "Shredded Martial Artist",
            classTitle = "Crimson Dojo Fighter",
            auraLabel = "Crimson Pulse",
            auraPrimary = NexusHotRed,
            auraSecondary = NexusGold,
            portraitRes = R.drawable.img_avatar_martial_artist
        ),
        PlayerAvatarSpec(
            key = "lightning_sovereign",
            title = "Lightning Sovereign",
            classTitle = "Storm Crown Monarch",
            auraLabel = "Violet Lightning",
            auraPrimary = NexusViolet,
            auraSecondary = NexusSky,
            portraitRes = R.drawable.ic_fit_ness_brand_logo
        ),
        PlayerAvatarSpec(
            key = "flame_hashira",
            title = "Flame Hashira Physique",
            classTitle = "Blazing Pillar Vanguard",
            auraLabel = "Solar Flame",
            auraPrimary = Color(0xFFF97316),
            auraSecondary = NexusHotRed,
            portraitRes = R.drawable.img_avatar_flame_hashira
        ),
        PlayerAvatarSpec(
            key = "titan_brawler",
            title = "Titan Brawler",
            classTitle = "Iron Grappler Champion",
            auraLabel = "Amber Shockwave",
            auraPrimary = NexusGold,
            auraSecondary = Color(0xFFF97316),
            portraitRes = R.drawable.img_avatar_titan_brawler
        ),
        PlayerAvatarSpec(
            key = "shadow_assassin",
            title = "Shadow Assassin",
            classTitle = "Silent Eclipse Hunter",
            auraLabel = "Shadow Indigo",
            auraPrimary = Color(0xFF4F46E5),
            auraSecondary = NexusViolet,
            portraitRes = R.drawable.img_avatar_shadow_assassin
        ),
        PlayerAvatarSpec(
            key = "cosmic_saiyan",
            title = "Cosmic Saiyan",
            classTitle = "Limit Breaker Ascendant",
            auraLabel = "Radiant Gold",
            auraPrimary = NexusGold,
            auraSecondary = NexusSky,
            portraitRes = R.drawable.img_avatar_cosmic_saiyan
        )
    )

    fun byKey(key: String): PlayerAvatarSpec {
        val normalized = when (key.lowercase()) {
            "kuro" -> "shadow_assassin"
            "hana" -> "flame_hashira"
            "sora" -> "lightning_sovereign"
            "raijin" -> "cosmic_saiyan"
            "renji" -> "martial_artist"
            "aria" -> "titan_brawler"
            else -> key.lowercase()
        }
        return avatars.firstOrNull { it.key == normalized } ?: avatars.first()
    }
}

// =========================================================================
// COSMETIC ACHIEVEMENTS
// =========================================================================

data class AchievementItem(
    val id: String,
    val title: String,
    val description: String,
    val unlocked: Boolean
)

fun computeAchievements(
    profile: UserProfile,
    sessions: List<CompletedSession>,
    routines: List<CustomRoutine>,
    tasks: List<DailyTask>,
    characters: List<CharacterProgress>
): List<AchievementItem> {
    val categoriesExplored = sessions.map { it.category }.toSet()
    val completedTasks = tasks.count { it.status == "completed" }
    val evolvedAny = characters.any { it.evolutionStage >= 2 }
    return listOf(
        AchievementItem(
            id = "first_spark",
            title = "First Spark",
            description = "Complete your very first session in Fit Ness.",
            unlocked = sessions.isNotEmpty()
        ),
        AchievementItem(
            id = "rest_honored",
            title = "Rest Honored",
            description = "Complete a Recovery session or choose a rest day check-in.",
            unlocked = sessions.any { it.category == "recovery" } || profile.dailyCheckIn == "rest"
        ),
        AchievementItem(
            id = "balanced_explorer",
            title = "Balanced Explorer",
            description = "Explore at least 3 different training categories.",
            unlocked = categoriesExplored.size >= 3
        ),
        AchievementItem(
            id = "routine_architect",
            title = "Routine Architect",
            description = "Save your first custom or AI-assisted routine.",
            unlocked = routines.isNotEmpty()
        ),
        AchievementItem(
            id = "steady_tasks",
            title = "Mindful Momentum",
            description = "Complete 3 optional daily tasks at your own pace.",
            unlocked = completedTasks >= 3
        ),
        AchievementItem(
            id = "companion_awakened",
            title = "Evolution Resonance",
            description = "Evolve any anime companion to Stage 2 or higher.",
            unlocked = evolvedAny
        ),
        AchievementItem(
            id = "explorer_rank",
            title = "Explorer Rank",
            description = "Reach 150 fictional RPG XP.",
            unlocked = profile.totalXp >= 150
        ),
        AchievementItem(
            id = "five_sessions",
            title = "Five Pillars",
            description = "Log 5 completed movement or recovery sessions.",
            unlocked = sessions.size >= 5
        )
    )
}
