package com.example.data

/**
 * Rich biographical & daily-life dossiers paired with each anime template,
 * turning workout templates into complete lifestyle, mindset, and daily routine blueprints.
 */
data class LifeStoryChapter(
    val phaseLabel: String,
    val title: String,
    val narrative: String
)

data class DailyLifeBeat(
    val timeLabel: String,
    val activity: String,
    val mindsetNote: String
)

data class TemplateLifeDossier(
    val archetypeTitle: String,
    val dossierLabel: String, // e.g. "HER LIFE & DAILY RHYTHM" or "LIFE STORY & DAILY RHYTHM"
    val signatureQuote: String,
    val originSummary: String,
    val chapters: List<LifeStoryChapter>,
    val dailyTimeline: List<DailyLifeBeat>,
    val lifeLessons: List<String>,
    val lifeHabits: List<Pair<String, String>>
)

object TemplateLifeDossierCatalog {
    val byTemplateId: Map<String, TemplateLifeDossier> = mapOf(
        "mikasa_resolve" to TemplateLifeDossier(
            archetypeTitle = "Quiet Protector • Unshakeable Discipline",
            dossierLabel = "HER LIFE & DAILY RHYTHM",
            signatureQuote = "This world can be demanding, yet it is also deeply worth showing up for—protect your peace with steady strength.",
            originSummary = "Raised in a quiet mountain cabin before life tested her overnight, Mikasa transformed grief into calm, focused self-reliance. She speaks little, observes deeply, keeps her space uncluttered, and trains every sunrise so she can stay steady for the people she loves.",
            chapters = listOf(
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 01 // ROOTS",
                    title = "Quiet Mountain Simplicity",
                    narrative = "Her early life taught her the value of warmth, homemade meals, and small daily rituals—knitting a scarf, fetching water, and noticing quiet beauty even on hard mornings."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 02 // AWAKENING",
                    title = "Choosing Composure Over Panic",
                    narrative = "When sudden pressure arrived, she discovered that panicking wastes energy while calm breathing sharpens vision. She committed to mastering her body, balance, and focus one drill at a time."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 03 // HER LIFE TODAY",
                    title = "Fierce Loyalty & Gentle Stillness",
                    narrative = "Away from training, her life centers on loyalty, honest work, tidy surroundings, and protecting quiet moments—proving that true strength feels calm, never loud."
                )
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("05:45 AM", "Silent Dawn Wake & Cold Water Rinse", "Start the day before distractions wake up."),
                DailyLifeBeat("06:15 AM", "Core, Posture & Agile Footwork Practice", "Move with crisp intention and steady nasal breathing."),
                DailyLifeBeat("08:30 AM", "Warm Simple Breakfast & Deep Focus Block", "Single-task on studies or craft with phone away."),
                DailyLifeBeat("16:30 PM", "Endurance Run or Brisk Outdoor Walk", "Clear mental fog and reset emotional balance."),
                DailyLifeBeat("21:00 PM", "Tidy Room, Gratitude Check & Early Sleep", "Protect tomorrow's energy tonight.")
            ),
            lifeLessons = listOf(
                "Action speaks louder than anxious overthinking—take the first clean step.",
                "Stay loyal to your values and loved ones without losing your own independence.",
                "Keep your daily environment clean and simple so your mind stays uncluttered."
            ),
            lifeHabits = listOf(
                "Mikasa Dawn Reset" to "Wake up calmly, drink water, and spend 5 quiet minutes stretching before checking screens.",
                "Single-Focus Sprint" to "Complete one 25-minute distraction-free study or work block with full presence.",
                "Evening Space Tidy" to "Spend 5 minutes resetting your desk and room before bed for a peaceful morning."
            )
        ),
        "yor_grace" to TemplateLifeDossier(
            archetypeTitle = "Dual-Life Balance • Kindness & Poise",
            dossierLabel = "HER LIFE & DAILY RHYTHM",
            signatureQuote = "Grace is not perfection—it is caring warmly for home and loved ones while quietly mastering your own strength.",
            originSummary = "From a young age, Yor stepped up to support her younger brother while working a steady daytime clerk job and building a warm family home. Her life proves you can be deeply kind, humble, and still laugh at your mistakes in the kitchen—while possessing extraordinary athletic balance.",
            chapters = listOf(
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 01 // DEVOTION",
                    title = "Growing Up Early for Family",
                    narrative = "Caring for her brother shaped her generous heart. Every effort she made was rooted in wanting the people around her to feel safe, fed, and proud."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 02 // DUAL RHYTHM",
                    title = "Balancing Ordinary Life & Craft",
                    narrative = "By day she keeps a polite, dependable desk routine; in the evening she practices high-precision balance, flexibility, and leg power—bridging two worlds with humility."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 03 // HER LIFE TODAY",
                    title = "Learning Warmth Without Self-Judgment",
                    narrative = "Even when she burns a recipe or feels awkward socially, she keeps learning with genuine kindness—teaching us to stay playful and patient as we grow."
                )
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("06:30 AM", "Courtyard Mobility & Single-Leg Balance", "Open hips, lengthen posture, and greet the morning lightly."),
                DailyLifeBeat("08:00 AM", "Family Breakfast & Cheerful Send-Off", "Share one kind word with someone you care about."),
                DailyLifeBeat("12:30 PM", "Posture Break & Mindful Lunch", "Step away from the desk and relax shoulders."),
                DailyLifeBeat("18:00 PM", "Home Cooking Experiment & Shared Dinner", "Practice a real-life skill patiently without perfectionism."),
                DailyLifeBeat("21:30 PM", "Lantern Unwind Stretch & Herbal Tea", "Release tension from legs and sleep peacefully.")
            ),
            lifeLessons = listOf(
                "You do not need to be perfect at everything—effort and genuine kindness matter most.",
                "Balance work duties with warm family or friend connection every single day.",
                "Practice graceful posture and mobility so energy flows effortlessly."
            ),
            lifeHabits = listOf(
                "Yor Graceful Balance Hold" to "Practice 2 minutes of calm standing posture and single-leg balance each morning.",
                "Kind Connection Check-In" to "Send a warm message or help a family member or friend today.",
                "Learn One Practical Life Skill" to "Spend 15 minutes practicing cooking, organizing, or a helpful daily skill."
            )
        ),
        "maki_awakening" to TemplateLifeDossier(
            archetypeTitle = "Self-Forged Mastery • Turning Doubt Into Fuel",
            dossierLabel = "HER LIFE & DAILY RHYTHM",
            signatureQuote = "When no one hands you an easy advantage, discipline turns effort itself into your superpower.",
            originSummary = "Born without the traditional talent her family expected, Maki refused to accept anyone else's ceiling. Through relentless functional training, sharp tactical study, and fierce self-respect, she built strength entirely on her own terms—becoming an inspiration for anyone starting from scratch.",
            chapters = listOf(
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 01 // THE UNDERDOG",
                    title = "Refusing Someone Else's Limits",
                    narrative = "Told she lacked natural gifts, Maki didn't wait for permission. She focused on what she could control 100%: her work ethic, her movement craft, and her attitude."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 02 // DOJO CRAFT",
                    title = "Mastering Fundamentals Every Day",
                    narrative = "Instead of chasing shortcuts, she drilled basic footwork, grip strength, and core stability until every simple movement became sharp and reliable."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 03 // HER LIFE TODAY",
                    title = "Mentoring Others With Honesty",
                    narrative = "She mentors younger students directly and honestly—reminding them that confidence is built by keeping small daily promises to yourself."
                )
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("06:00 AM", "Dojo Warm-Up & Grip/Core Readiness", "Awaken joints and claim the morning with purpose."),
                DailyLifeBeat("09:00 AM", "Skill Study & Difficult-Task First", "Tackle the hardest study or work goal before noon."),
                DailyLifeBeat("13:30 PM", "High-Energy Wholesome Lunch + Water", "Fuel performance without skipping meals."),
                DailyLifeBeat("17:00 PM", "Functional Bodyweight Strength Practice", "Focus on clean form over ego."),
                DailyLifeBeat("21:15 PM", "Log One Daily Win & Prepare Tomorrow's Gear", "Track proof of your own consistency.")
            ),
            lifeLessons = listOf(
                "Focus fiercely on what is inside your control—effort, posture, preparation, and sleep.",
                "Do the hardest meaningful task first so the rest of your day feels light.",
                "Real confidence grows from keeping tiny daily promises to yourself."
            ),
            lifeHabits = listOf(
                "Maki Hard-Thing-First" to "Finish your most important 20-minute study or personal task before entertainment.",
                "Dojo Fundamental Reps" to "Complete a clean, controlled 10-minute bodyweight strength & stance drill.",
                "Self-Respect Win Log" to "Write down 2 honest wins you earned through effort today."
            )
        ),
        "violet_serenity" to TemplateLifeDossier(
            archetypeTitle = "Emotional Clarity • Mindful Journaling & Healing",
            dossierLabel = "HER LIFE & DAILY RHYTHM",
            signatureQuote = "Every honest word written with care heals a corner of the heart—slow down long enough to truly listen.",
            originSummary = "After years of living solely by rigid orders, Violet began a gentle new chapter as a letter-writer—learning empathy, emotional vocabulary, unhurried lakeside walks, and the quiet art of listening. Her daily life is a sanctuary for anyone rebuilding calm, focus, and inner peace.",
            chapters = listOf(
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 01 // TRANSITION",
                    title = "Stepping Out of Constant Stress",
                    narrative = "Leaving behind a harsh past, Violet had to relearn how ordinary peaceful life works—from brewing tea to understanding what warmth and gratitude feel like."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 02 // THE CRAFT OF WORDS",
                    title = "Listening & Journaling With Presence",
                    narrative = "By putting people's unspoken feelings onto paper, she discovered that writing clearly calms the mind and deepens human connection."
                ),
                LifeStoryChapter(
                    phaseLabel = "CHAPTER 03 // HER LIFE TODAY",
                    title = "A Life of Upright Poise & Calm Purpose",
                    narrative = "Her days flow smoothly between mindful posture, lakeside walks, neat handwriting, sincere kindness, and quiet evening reflection."
                )
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("06:45 AM", "Open Curtains, Sunlight & 4-6 Breathing", "Welcome daylight and let your nervous system settle."),
                DailyLifeBeat("07:30 AM", "Morning Journal Page (3 Honest Lines)", "Name how you feel and one intention for today."),
                DailyLifeBeat("12:00 PM", "Unhurried Mindful Walk Outdoors", "Notice 3 peaceful details around you without headphones."),
                DailyLifeBeat("17:30 PM", "Gentle Posture Yoga & Shoulder Unwind", "Release desk tension and breathe deeply."),
                DailyLifeBeat("21:00 PM", "Screen-Free Reading & Gratitude Letter", "Close the day gently for deep restorative rest.")
            ),
            lifeLessons = listOf(
                "Naming your emotions on paper turns vague stress into clear understanding.",
                "Slow, mindful presence often achieves more than rushed multitasking.",
                "Gentleness toward yourself is not weakness—it is sustainable healing."
            ),
            lifeHabits = listOf(
                "Evergarden 3-Line Journal" to "Write 3 honest sentences about your thoughts or gratitude today.",
                "Screen-Free Sunlight Walk" to "Take a calm 10-minute walk noticing the sky, trees, and your breath.",
                "Digital Sunset Ritual" to "Put screens aside 30 minutes before sleep and read or stretch gently."
            )
        ),
        "jinwoo_protocol" to TemplateLifeDossier(
            archetypeTitle = "Quiet Progression • Leveling Up 1% Daily",
            dossierLabel = "LIFE STORY & DAILY RHYTHM",
            signatureQuote = "Yesterday's struggle is today's warm-up—quiet consistency builds what talent alone never can.",
            originSummary = "Starting as the overlooked underdog carrying family responsibilities, Sung Jin-Woo rebuilt his life by treating every single day as a structured quest—showing up even when no one was watching, protecting his family, and leveling up step by step.",
            chapters = listOf(
                LifeStoryChapter("CHAPTER 01 // STARTING AT ZERO", "Showing Up When It Feels Hard", "Even with modest beginnings, he refused to quit on his family or himself."),
                LifeStoryChapter("CHAPTER 02 // THE DAILY SYSTEM", "Turning Discipline Into a Game", "Breaking giant goals into clear, repeatable daily reps eliminated overwhelm."),
                LifeStoryChapter("CHAPTER 03 // QUIET MASTERY", "Calm Power & Responsibility", "Real growth made him calmer, sharper, and deeply protective of those who matter.")
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("06:00 AM", "Daily Quest Check-In & Hydration", "Review today's 3 non-negotiable quests."),
                DailyLifeBeat("06:30 AM", "Scaled Monarch Bodyweight Circuit", "Clean reps with zero ego and full control."),
                DailyLifeBeat("14:00 PM", "Deep Skill-Building Block", "Upgrade one real-life skill for 45 minutes."),
                DailyLifeBeat("18:00 PM", "Cadence Run or Walk", "Build stamina and clear stress."),
                DailyLifeBeat("22:00 PM", "Full Recovery Sleep (8 Hours)", "Real leveling happens during deep sleep.")
            ),
            lifeLessons = listOf(
                "Track small daily reps—tiny 1% gains compound astonishingly over months.",
                "Protect your sleep and rest days as fiercely as your training days.",
                "Let your quiet results do the talking."
            ),
            lifeHabits = listOf(
                "Daily Quest Top 3" to "Write down your 3 most important quests for today before noon.",
                "1% Skill Upgrade" to "Spend 20 focused minutes learning a useful life or study skill.",
                "Zero-Excuse Hydration & Sleep" to "Drink 8 glasses of water and aim for a consistent bedtime."
            )
        ),
        "toji_restriction" to TemplateLifeDossier(
            archetypeTitle = "Pure Kinetic Craft • Zero Excuses",
            dossierLabel = "LIFE STORY & DAILY RHYTHM",
            signatureQuote = "No fancy tools needed—master your own bodyweight, awareness, and composure.",
            originSummary = "Stripped of conventional perks, Toji honed raw physical sharpness, heightened situational awareness, and minimalist practicality—showing that resourcefulness and body mastery need zero expensive gear.",
            chapters = listOf(
                LifeStoryChapter("CHAPTER 01 // MINIMALISM", "Relying on Pure Fundamentals", "Without shortcuts, every ounce of capability came from direct physical awareness."),
                LifeStoryChapter("CHAPTER 02 // SHARPENED SENSES", "Observation & Reaction", "He trained posture, balance, and quiet readiness over flashy routines."),
                LifeStoryChapter("CHAPTER 03 // APPLIED CRAFT", "Simple Daily Conditioning", "Short, sharp bodyweight practice + mobility keeps the body agile for real life.")
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("06:30 AM", "Joint Mobility & Barefoot Balance", "Wake up ankles, hips, and spatial awareness."),
                DailyLifeBeat("10:00 AM", "Zero-Distraction Practical Work", "Solve one real problem cleanly and efficiently."),
                DailyLifeBeat("17:00 PM", "Bodyweight Agility & Core Control", "20 minutes of crisp, equipment-free drills."),
                DailyLifeBeat("21:00 PM", "Deep Stretch & Decompression", "Keep joints supple and recovery effortless.")
            ),
            lifeLessons = listOf(
                "Stop waiting for perfect equipment or conditions—start right where you stand.",
                "Sharpen awareness: observe calmly before reacting.",
                "Keep your daily routine lean and practical."
            ),
            lifeHabits = listOf(
                "Zero-Gear Movement Burst" to "Do 10 minutes of crisp bodyweight mobility and core work anywhere.",
                "Calm Observation Pause" to "Pause for 3 deep breaths before reacting to a stressful moment.",
                "Minimalist Focus Hour" to "Clear your desk and work on one priority with zero notifications."
            )
        ),
        "breath_mastery" to TemplateLifeDossier(
            archetypeTitle = "Steadfast Kindness • Breath & Endurance",
            dossierLabel = "LIFE STORY & DAILY RHYTHM",
            signatureQuote = "Steady your breath, stay kind under pressure, and keep walking forward one calm step at a time.",
            originSummary = "Raised helping his family every sunrise, Tanjiro embodies warm empathy paired with unbreakable endurance—using rhythmic breathing to stay grounded even in the hardest moments.",
            chapters = listOf(
                LifeStoryChapter("CHAPTER 01 // FAMILY HEART", "Honest Morning Work", "Simple chores and caring for siblings built his stamina and warmth."),
                LifeStoryChapter("CHAPTER 02 // BREATH DISCIPLINE", "Master the Breath, Master the Mind", "Slow diaphragmatic breathing unlocked calm focus and tireless energy."),
                LifeStoryChapter("CHAPTER 03 // COMPASSIONATE GRIT", "Strong Yet Gentle", "He proves empathy and grit belong together every single day.")
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("06:00 AM", "Sunrise Nasal Breathing (5 Min)", "Center mind and lungs before the day starts."),
                DailyLifeBeat("06:15 AM", "Gentle Yoga & Stamina Walk", "Move smoothly in rhythm with your breath."),
                DailyLifeBeat("13:00 PM", "Grateful Meal & Posture Check", "Eat calmly and appreciate simple food."),
                DailyLifeBeat("21:00 PM", "Evening Reflection & Rest", "Let go of today's worries with slow exhales.")
            ),
            lifeLessons = listOf(
                "Your breath is an instant remote control for calm focus.",
                "Kindness toward yourself and others builds lasting resilience.",
                "Steady daily pacing outlasts frantic sprints."
            ),
            lifeHabits = listOf(
                "Total Concentration Breath" to "Practice 4 minutes of slow 4-in / 6-out nasal breathing today.",
                "Kindness Action" to "Do one small thoughtful favor for someone at home or school/work.",
                "Rhythmic Walk" to "Take a 15-minute steady walk syncing steps with calm breathing."
            )
        ),
        "grappler_flow" to TemplateLifeDossier(
            archetypeTitle = "Playful Curiosity • Mind-Body Fluency",
            dossierLabel = "LIFE STORY & DAILY RHYTHM",
            signatureQuote = "Curiosity turns practice into art—listen closely to how your joints and balance move.",
            originSummary = "Baki approaches physical mastery with vivid imagination, curiosity, and respect for recovery—treating every stretch, meal, and shadow drill as a chance to understand his body better.",
            chapters = listOf(
                LifeStoryChapter("CHAPTER 01 // CURIOSITY", "Learning From Nature & Movement", "Observing fluidity in animals and martial arts inspired creative practice."),
                LifeStoryChapter("CHAPTER 02 // IMAGINATION", "Mental Rehearsal", "Visualizing crisp form makes real movement safer and more coordinated."),
                LifeStoryChapter("CHAPTER 03 // BALANCE", "Train Smart, Eat Well, Rest Deep", "Respecting nourishment and recovery fuels long-term joy in movement.")
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("07:00 AM", "Full-Joint Circles & Hydration", "Lubricate every joint smoothly from neck to ankles."),
                DailyLifeBeat("12:30 PM", "Wholesome Balanced Meal", "Enjoy nutrient-rich fuel with relaxed focus."),
                DailyLifeBeat("17:30 PM", "Shadow Stance & Core Flow", "Make movement playful and expressive."),
                DailyLifeBeat("21:30 PM", "Warm Shower & Spine Unwind", "Reset the nervous system for deep sleep.")
            ),
            lifeLessons = listOf(
                "Playfulness keeps habits alive long after strict willpower fades.",
                "Visualize success calmly before stepping into exams, talks, or training.",
                "Supple joints and good recovery keep energy young."
            ),
            lifeHabits = listOf(
                "5-Minute Joint Mobility Flow" to "Roll neck, shoulders, hips, and ankles gently to unlock stiffness.",
                "2-Minute Mental Rehearsal" to "Visualize completing today's biggest task calmly and cleanly.",
                "Unrushed Nourishing Meal" to "Eat one meal slowly without scrolling on your phone."
            )
        ),
        "limitless_balance" to TemplateLifeDossier(
            archetypeTitle = "Calm Precision • Effortless Mental Clarity",
            dossierLabel = "LIFE STORY & DAILY RHYTHM",
            signatureQuote = "True composure looks effortless because you protect your attention and energy from noise.",
            originSummary = "Known for relaxed poise and razor-sharp clarity, Gojo's lifestyle blueprint focuses on protecting mental bandwidth, repairing study/desk posture, and cultivating calm confidence.",
            chapters = listOf(
                LifeStoryChapter("CHAPTER 01 // CLARITY", "Filtering Out Noise", "Deciding what deserves your attention preserves huge mental energy."),
                LifeStoryChapter("CHAPTER 02 // POISE", "Alignment & Balance", "Tall posture and calm breathing immediately sharpen mood and presence."),
                LifeStoryChapter("CHAPTER 03 // MENTORSHIP", "Lifting Others Up", "Sharing knowledge generously multiplies your own growth.")
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("07:15 AM", "Posture Alignment & Calm Focus Breath", "Start tall, relaxed, and clear-headed."),
                DailyLifeBeat("10:00 AM", "Deep Work Without Multitasking", "One tab, one mission, crisp results."),
                DailyLifeBeat("15:30 PM", "Desk Spine Reset & Balance Hold", "Erase screen slouch in 8 minutes."),
                DailyLifeBeat("21:30 PM", "Silent Unwind & Light Reading", "Protect deep sleep for sharp next-day clarity.")
            ),
            lifeLessons = listOf(
                "Guard your attention—fewer distractions mean calmer, faster results.",
                "Good posture subtly upgrades your energy and confidence all day.",
                "Stay light-hearted even while doing serious work."
            ),
            lifeHabits = listOf(
                "Desk Posture Reset" to "Do 5 minutes of chest openers and spine alignment between study/work blocks.",
                "Notification Shield" to "Silence non-essential alerts for 1 focused hour today.",
                "Calm Balance Practice" to "Hold Tree Pose or single-leg balance for 45 seconds per side."
            )
        ),
        "hero_steady" to TemplateLifeDossier(
            archetypeTitle = "Zero-Ego Consistency • Simple Joy",
            dossierLabel = "LIFE STORY & DAILY RHYTHM",
            signatureQuote = "Nothing fancy, no drama—just eat well, move honestly, and show up again tomorrow.",
            originSummary = "Saitama's life is delightfully down-to-earth: grocery budgets, home-cooked meals, modest apartment, zero ego, and the quiet power of showing up simply every single day without overcomplicating life.",
            chapters = listOf(
                LifeStoryChapter("CHAPTER 01 // ORDINARY DECISION", "Choosing Action Over Excuses", "He didn't wait for a grand blueprint—he started with basic everyday habits."),
                LifeStoryChapter("CHAPTER 02 // SIMPLE LIVING", "Budget Meals & Clean Routine", "Eating simple home meals and cutting unnecessary stress keeps life light."),
                LifeStoryChapter("CHAPTER 03 // HUMBLE STRENGTH", "Peaceful Confidence", "True stability needs zero bragging—just quiet daily integrity.")
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("07:00 AM", "Simple Breakfast & Morning Walk", "Start the day grounded with zero rush."),
                DailyLifeBeat("11:00 AM", "Honest Study / Work Essentials", "Focus on the basics that actually move the needle."),
                DailyLifeBeat("17:00 PM", "Scaled 10%–30% Bodyweight Set", "Keep it simple, honest, and sustainable."),
                DailyLifeBeat("20:00 PM", "Home-Cooked Dinner & Relaxed Evening", "Enjoy life simply without comparison.")
            ),
            lifeLessons = listOf(
                "Simplicity beats complex plans you quit after three days.",
                "Never compare your chapter 1 to someone else's chapter 20.",
                "Celebrate ordinary days—that is where a great life is built."
            ),
            lifeHabits = listOf(
                "Hero Simple Start" to "Do a modest 10-minute movement or walk with zero perfectionism.",
                "Zero-Comparison Hour" to "Avoid social media comparison for the evening and enjoy real life.",
                "Simple Home Fuel" to "Enjoy 3 honest, balanced meals and 8 glasses of water today."
            )
        ),
        "anime_dandadan_okarun" to TemplateLifeDossier(
            archetypeTitle = "Turbo-Possessed Velocity • Relentless Heart",
            dossierLabel = "LIFE STORY & DAILY RHYTHM",
            signatureQuote = "Even if you start shy and out of breath, going all-out one honest sprint at a time transforms everything.",
            originSummary = "Ken 'Okarun' Takakura began as a quiet student who couldn't run a lap without gasping—yet by committing to full-body push-ups, squats, and all-out sprint intervals alongside Momo Ayase and Turbo Granny, he forged blistering speed, core resilience, and fearless loyalty.",
            chapters = listOf(
                LifeStoryChapter("CHAPTER 01 // FIRST SPRINT", "Training the Vessel From Scratch", "Raw spirit power means nothing without conditioning your muscles, lungs, and joints to handle the speed."),
                LifeStoryChapter("CHAPTER 02 // ALL-OUT TEMPO", "Mastering Explosive Cadence", "Short, sharp all-out intervals paired with steady breath control unlock lightning agility without burnout."),
                LifeStoryChapter("CHAPTER 03 // TEAM SPIRIT", "Showing Up for Your Allies", "Consistency becomes effortless when you train with energy, humor, and people who push you forward.")
            ),
            dailyTimeline = listOf(
                DailyLifeBeat("06:30 AM", "Dynamic Ankle & Hip Speed Warm-Up", "Prep calves, knees, and hips for elastic stride power."),
                DailyLifeBeat("12:30 PM", "Posture Reset & Focused Study Sprint", "Channel curiosity into 30 minutes of deep focus."),
                DailyLifeBeat("17:15 PM", "Turbo Sprint Intervals & Calisthenics", "Crisp high-knees, squats, push-ups, and core bracing."),
                DailyLifeBeat("21:30 PM", "Spirit Shrine Cool-Down & Deep Sleep", "Recover tendons and nervous system for tomorrow's burst.")
            ),
            lifeLessons = listOf(
                "You don't need to start athletic—consistent conditioning builds real speed.",
                "Pair short high-intensity bursts with calm recovery breaths.",
                "Stay curious, humble, and loyal to the friends cheering you on."
            ),
            lifeHabits = listOf(
                "Okarun All-Out Conditioning" to "Complete 3 crisp rounds of high-knees, squats, and push-ups with clean form.",
                "Curiosity Deep-Dive" to "Spend 20 distraction-free minutes learning something fascinating today.",
                "Tendon & Ankle Care" to "Finish every speed session with 5 minutes of calf and hip stretching."
            )
        )
    )

    fun forTemplate(templateId: String): TemplateLifeDossier {
        val canonical = if (templateId == "anime_mob_psychic") "anime_dandadan_okarun" else templateId
        return byTemplateId[canonical]
            ?: AnimePosterTemplatesCatalog.dossierOrNull(canonical)
            ?: byTemplateId.getValue("mikasa_resolve")
    }
}
