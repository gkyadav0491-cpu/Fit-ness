package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.GenerateContentResponse

private const val AI_TAG = "NexusAiService"
private const val PRIMARY_MODEL_NAME = "gemini-3.8-flash"
private const val FALLBACK_MODEL_NAME = "gemini-3.5-flash-lite"
private const val TIMEOUT_MS = 60_000L

data class AiWorkoutRecommendation(
    val title: String,
    val category: String,
    val purpose: String,
    val durationMin: Int,
    val difficulty: String,
    val equipment: String,
    val steps: List<String>,
    val easierAlternatives: List<String>,
    val restGuidance: String
)

data class AiRoutineDraft(
    val title: String,
    val description: String,
    val preferredDays: List<String>,
    val steps: List<RoutineStep>
)

data class AiDailyTaskDraft(
    val title: String,
    val description: String,
    val category: String,
    val estimatedMin: Int,
    val xpReward: Int
)

data class AiDailyQuestDraft(
    val title: String,
    val objectiveLine: String,
    val tip: String,
    val category: String,
    val difficultyTier: String,
    val estimatedMin: Int,
    val xpReward: Int
)

data class ChatTurn(
    val isUser: Boolean,
    val text: String,
    val mode: String = "life"
)

/**
 * Sanitizes conversation history into strictly alternating (user, model) completed pairs
 * so Gemini `startChat(history = ...)` never fails with HTTP 400 role-alternation errors
 * after a failed/retried turn or history truncation.
 */
internal fun sanitizeChatHistory(history: List<ChatTurn>, maxPairs: Int = 4): List<ChatTurn> {
    val pairs = mutableListOf<Pair<ChatTurn, ChatTurn>>()
    var pendingUser: ChatTurn? = null
    for (turn in history) {
        val cleanText = turn.text.trim()
        if (cleanText.isEmpty()) continue
        val cleaned = turn.copy(text = cleanText)
        if (cleaned.isUser) {
            // Keep the latest user prompt waiting for a model reply
            pendingUser = cleaned
        } else if (pendingUser != null) {
            pairs.add(pendingUser to cleaned)
            pendingUser = null
        }
    }
    return pairs.takeLast(maxPairs.coerceAtLeast(1)).flatMap { listOf(it.first, it.second) }
}

data class AiLifeUpgradePlan(
    val pillar: String,
    val headline: String,
    val mentorMantra: String,
    val morningAnchor: String,
    val deepFocusRule: String,
    val movementReset: String,
    val eveningWindDown: String,
    val reflectionPrompt: String,
    val actionableHabits: List<AiDailyTaskDraft>
)

data class AiWorkoutBlock(
    val phase: String, // "WARMUP", "MAIN", "COOLDOWN"
    val title: String,
    val category: String,
    val durationMin: Int,
    val prescription: String,
    val formCue: String,
    val easierOption: String
)

data class AiDailyWorkoutPlan(
    val dateKey: String,
    val title: String,
    val subtitle: String,
    val primaryCategory: String,
    val intensityLevel: String, // "RESTORATIVE", "LIGHT", "MODERATE", "PROGRESSIVE"
    val totalMinutes: Int,
    val xpReward: Int,
    val adaptationReason: String,
    val recoveryNote: String,
    val blocks: List<AiWorkoutBlock>
)

data class AiPlannedDayItem(
    val dayOfWeek: String,
    val title: String,
    val category: String,
    val durationMin: Int,
    val restDay: Boolean
)

data class AiCommandPlan(
    val originalCommand: String,
    val summary: String,
    val solutionSteps: List<String>,
    val improvementTips: List<String>,
    val setDailyCheckIn: String? = null,
    val updateFitnessGoal: String? = null,
    val updateGoalSummary: String? = null,
    val updateWeeklySessionsGoal: Int? = null,
    val updatePreferredDurationMin: Int? = null,
    val updateTrainingEnvironment: String? = null,
    val updateDefaultRestSeconds: Int? = null,
    val updateActiveTemplateId: String? = null,
    val updateLanguage: String? = null,
    val updateDarkMode: Boolean? = null,
    val createRoutine: AiRoutineDraft? = null,
    val addWeeklyPlanItems: List<AiPlannedDayItem> = emptyList(),
    val addDailyTasks: List<AiDailyTaskDraft> = emptyList()
) {
    val actionCount: Int
        get() = listOfNotNull(
            setDailyCheckIn,
            updateFitnessGoal,
            updateGoalSummary,
            updateWeeklySessionsGoal,
            updatePreferredDurationMin,
            updateTrainingEnvironment,
            updateDefaultRestSeconds,
            updateActiveTemplateId,
            updateLanguage,
            updateDarkMode,
            createRoutine
        ).size + addWeeklyPlanItems.size + addDailyTasks.size

    fun actionPreviewLines(): List<String> = buildList {
        setDailyCheckIn?.let { add("Set Today's Energy Check-In → ${it.replace('_', ' ').uppercase()}") }
        updateTrainingEnvironment?.let { add("Switch Training Mode → ${if (it == "gym") "Gym (Full Equipment)" else "Home (Bodyweight)"}") }
        updateDefaultRestSeconds?.let { add("Adjust Rest Timer → ${it}s between sets") }
        updateActiveTemplateId?.let { add("Activate Anime Protocol → ${AnimeTemplateCatalog.byId(it).name}") }
        updateFitnessGoal?.let { add("Update Fitness Goal → ${it.replace('_', ' ').replaceFirstChar { c -> c.uppercase() }}") }
        updateGoalSummary?.let { add("Save Goal Statement → \"$it\"") }
        updateWeeklySessionsGoal?.let { add("Set Weekly Target → $it sessions / week") }
        updatePreferredDurationMin?.let { add("Set Session Duration → $it min") }
        updateLanguage?.let { add("Switch App Language → ${if (it == "hi") "Hindi (हिन्दी)" else "English"}") }
        updateDarkMode?.let { add("Switch Appearance → ${if (it) "Dark Mode" else "Light Mode"}") }
        createRoutine?.let { add("Save Custom Routine → \"${it.title}\" (${it.steps.size} steps)") }
        if (addWeeklyPlanItems.isNotEmpty()) {
            add("Schedule ${addWeeklyPlanItems.size} Weekly Planner session${if (addWeeklyPlanItems.size == 1) "" else "s"} (${addWeeklyPlanItems.joinToString { it.dayOfWeek }})")
        }
        if (addDailyTasks.isNotEmpty()) {
            add("Add ${addDailyTasks.size} Daily Improvement Task${if (addDailyTasks.size == 1) "" else "s"} (+${addDailyTasks.sumOf { it.xpReward }} XP)")
        }
    }
}

private val ALLOWED_DAYS = setOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
private val ALLOWED_PLANNER_CATS = setOf("yoga", "fitness", "endurance", "recovery", "rest")
private val ALLOWED_ROUTINE_CATS = setOf("yoga", "fitness", "endurance", "recovery")
private val ALLOWED_TASK_CATS = setOf("yoga", "fitness", "endurance", "recovery", "wellness")
private val ALLOWED_CHECKINS = setOf("steady", "low_energy", "gentle", "rest")
private val ALLOWED_FITNESS_GOALS = setOf(
    "build_strength",
    "improve_endurance",
    "flexibility_mobility",
    "steady_weight",
    "lean_tone",
    "daily_consistency"
)

/**
 * Pure, unit-testable parser and Firestore-rules sanitizer for One-Command AI responses.
 * Ensures every generated action strictly conforms to `firestore.rules` bounds and allowlists.
 */
internal fun parseAndSanitizeOneCommandJson(command: String, raw: String): AiCommandPlan {
    val cleaned = raw.trim()
        .removePrefix("```json")
        .removePrefix("```")
        .removeSuffix("```")
        .trim()
    val start = cleaned.indexOf('{')
    val end = cleaned.lastIndexOf('}')
    val payload = if (start >= 0 && end > start) cleaned.substring(start, end + 1) else cleaned
    val json = JSONObject(payload)

    val summary = json.optString("summary", "").trim().take(320)
        .ifBlank { "Here is a tailored improvement plan for your request." }

    val stepsArr = json.optJSONArray("solutionSteps")
    val solutionSteps = buildList {
        if (stepsArr != null) {
            for (i in 0 until stepsArr.length().coerceAtMost(6)) {
                val s = stepsArr.optString(i, "").trim().take(200)
                if (s.isNotBlank()) add(s)
            }
        }
    }

    val tipsArr = json.optJSONArray("improvementTips")
    val improvementTips = buildList {
        if (tipsArr != null) {
            for (i in 0 until tipsArr.length().coerceAtMost(5)) {
                val t = tipsArr.optString(i, "").trim().take(200)
                if (t.isNotBlank()) add(t)
            }
        }
    }

    val rawCheckIn = json.optString("setDailyCheckIn", "").trim().lowercase()
    val setDailyCheckIn = rawCheckIn.takeIf { it in ALLOWED_CHECKINS }

    val rawGoal = json.optString("updateFitnessGoal", "").trim().lowercase()
    val updateFitnessGoal = rawGoal.takeIf { it in ALLOWED_FITNESS_GOALS }

    val rawGoalSummary = json.optString("updateGoalSummary", "").trim().take(160)
    val updateGoalSummary = rawGoalSummary.takeIf { it.isNotBlank() }

    val rawWeekly = json.optInt("updateWeeklySessionsGoal", 0)
    val updateWeeklySessionsGoal = rawWeekly.takeIf { it in 1..14 }

    val rawDuration = json.optInt("updatePreferredDurationMin", 0)
    val updatePreferredDurationMin = rawDuration.takeIf { it in 5..90 }

    val rawEnv = json.optString("updateTrainingEnvironment", "").trim().lowercase()
    val updateTrainingEnvironment = rawEnv.takeIf { it == "home" || it == "gym" }

    val rawRest = json.optInt("updateDefaultRestSeconds", 0)
    val updateDefaultRestSeconds = rawRest.takeIf { it in 15..180 }

    val rawTemplate = json.optString("updateActiveTemplateId", "").trim().lowercase()
    val updateActiveTemplateId = rawTemplate
        .takeIf { it.isNotBlank() && it != "none" && AnimeTemplateCatalog.templates.any { t -> t.id.equals(it, ignoreCase = true) } }

    val rawLang = json.optString("updateLanguage", "").trim().lowercase()
    val updateLanguage = rawLang.takeIf { it == "en" || it == "hi" }

    val rawTheme = json.optString("updateTheme", "").trim().lowercase()
    val updateDarkMode = when (rawTheme) {
        "dark" -> true
        "light" -> false
        else -> null
    }

    val routineObj = json.optJSONObject("createRoutine")
    val createRoutine = if (routineObj != null && routineObj.optBoolean("enabled", false)) {
        val rTitle = routineObj.optString("title", "").trim().take(100)
        val rDesc = routineObj.optString("description", "").trim().take(400)
        val rDaysArr = routineObj.optJSONArray("preferredDays")
        val rDays = buildList {
            if (rDaysArr != null) {
                for (i in 0 until rDaysArr.length().coerceAtMost(7)) {
                    val d = rDaysArr.optString(i, "").trim().uppercase()
                    if (d in ALLOWED_DAYS && d !in this) add(d)
                }
            }
        }.ifEmpty { listOf("MON", "WED", "FRI") }

        val rStepsArr = routineObj.optJSONArray("steps")
        val rSteps = buildList {
            if (rStepsArr != null) {
                for (i in 0 until rStepsArr.length().coerceAtMost(12)) {
                    val so = rStepsArr.optJSONObject(i) ?: continue
                    val st = so.optString("title", "").trim().take(100)
                    if (st.isBlank()) continue
                    val cat = so.optString("category", "fitness").trim().lowercase()
                        .let { if (it in ALLOWED_ROUTINE_CATS) it else "fitness" }
                    val rest = so.optBoolean("restDay", false)
                    val dur = if (rest) 0 else so.optInt("durationMin", 15).coerceIn(1, 90)
                    add(RoutineStep(title = st, category = cat, durationMin = dur, restDay = rest))
                }
            }
        }
        if (rTitle.isNotBlank() && rSteps.isNotEmpty()) {
            AiRoutineDraft(
                title = rTitle,
                description = rDesc,
                preferredDays = rDays,
                steps = rSteps
            )
        } else null
    } else null

    val plannerArr = json.optJSONArray("addWeeklyPlanItems")
    val addWeeklyPlanItems = buildList {
        if (plannerArr != null) {
            for (i in 0 until plannerArr.length().coerceAtMost(7)) {
                val po = plannerArr.optJSONObject(i) ?: continue
                val day = po.optString("dayOfWeek", "").trim().uppercase()
                val title = po.optString("title", "").trim().take(100)
                if (day !in ALLOWED_DAYS || title.isBlank()) continue
                val rest = po.optBoolean("restDay", false)
                val rawCat = po.optString("category", if (rest) "rest" else "fitness").trim().lowercase()
                val cat = if (rawCat in ALLOWED_PLANNER_CATS) rawCat else if (rest) "rest" else "fitness"
                val dur = if (rest) 0 else po.optInt("durationMin", 20).coerceIn(5, 180)
                add(AiPlannedDayItem(dayOfWeek = day, title = title, category = cat, durationMin = dur, restDay = rest))
            }
        }
    }

    val tasksArr = json.optJSONArray("addDailyTasks")
    val addDailyTasks = buildList {
        if (tasksArr != null) {
            for (i in 0 until tasksArr.length().coerceAtMost(5)) {
                val to = tasksArr.optJSONObject(i) ?: continue
                val title = to.optString("title", "").trim().take(120)
                if (title.isBlank()) continue
                val desc = to.optString("description", "").trim().take(300)
                val rawCat = to.optString("category", "wellness").trim().lowercase()
                val cat = if (rawCat in ALLOWED_TASK_CATS) rawCat else "wellness"
                val est = to.optInt("estimatedMin", 10).coerceIn(1, 120)
                val xp = to.optInt("xpReward", 25).coerceIn(10, 80)
                add(AiDailyTaskDraft(title = title, description = desc, category = cat, estimatedMin = est, xpReward = xp))
            }
        }
    }

    return AiCommandPlan(
        originalCommand = command.trim(),
        summary = summary,
        solutionSteps = solutionSteps,
        improvementTips = improvementTips,
        setDailyCheckIn = setDailyCheckIn,
        updateFitnessGoal = updateFitnessGoal,
        updateGoalSummary = updateGoalSummary,
        updateWeeklySessionsGoal = updateWeeklySessionsGoal,
        updatePreferredDurationMin = updatePreferredDurationMin,
        updateTrainingEnvironment = updateTrainingEnvironment,
        updateDefaultRestSeconds = updateDefaultRestSeconds,
        updateActiveTemplateId = updateActiveTemplateId,
        updateLanguage = updateLanguage,
        updateDarkMode = updateDarkMode,
        createRoutine = createRoutine,
        addWeeklyPlanItems = addWeeklyPlanItems,
        addDailyTasks = addDailyTasks
    )
}

class NexusAiService {

    private val safetySystemPreamble = """
        You are the fit ness AI Coach & Personal Growth Mentor inside the fit ness wellness & anime RPG app.
        Your mission is to genuinely help the user improve their real daily life — including workouts, form guidance, yoga, recovery, morning & night routines, study/work deep focus, overcoming procrastination, time management, energy, posture, sleep hygiene, confidence, and calm emotional resilience.
        MANDATORY SAFETY & TONE RULES:
        - Appropriate for teenagers and general audiences; practical, actionable, encouraging, calm, clear, and concrete (avoid generic fluff — give real step-by-step plans they can start today).
        - Treat rest and recovery as healthy and normal, never as failure. Never push exercising through pain.
        - NO calorie restriction, NO weight-loss pressure, NO body shaming, NO appearance comparison, NO extreme challenges, NO supplements/PEDs.
        - NEVER diagnose medical or psychiatric conditions or give medical treatment claims. If a user asks about injury, persistent pain, illness, severe mental health distress, or medical concerns, clearly recommend consulting a qualified healthcare professional or trusted adult.
        - Clearly distinguish general movement, habit, & wellness education from professional medical advice.
    """.trimIndent()

    // Lazy model builders so Firebase.ai is never evaluated eagerly at construction time
    private fun buildTextModel(modelName: String): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(safetySystemPreamble) }
        )

    private fun buildSchemaModel(modelName: String, schema: Schema): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content { text(safetySystemPreamble) },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = schema
            }
        )

    private val coachModel by lazy { buildTextModel(PRIMARY_MODEL_NAME) }
    private val coachFallbackModel by lazy { buildTextModel(FALLBACK_MODEL_NAME) }

    /**
     * Executes a structured or text Gemini call on the primary model (`gemini-3.8-flash`),
     * falling back once to `gemini-3.5-flash-lite` if the primary model times out or fails due to
     * model availability, rate limit, or transient server error. Never returns mock data.
     */
    private suspend fun generateWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        prompt: String
    ): GenerateContentResponse {
        return try {
            withTimeout(TIMEOUT_MS) {
                primary.generateContent(prompt)
            }
        } catch (primaryTimeout: TimeoutCancellationException) {
            Log.w(AI_TAG, "Primary model ($PRIMARY_MODEL_NAME) timed out, retrying with $FALLBACK_MODEL_NAME")
            withTimeout(TIMEOUT_MS) {
                fallback.generateContent(prompt)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (primaryErr: Exception) {
            Log.w(AI_TAG, "Primary model ($PRIMARY_MODEL_NAME) failed, retrying with $FALLBACK_MODEL_NAME: ${primaryErr.message}")
            try {
                withTimeout(TIMEOUT_MS) {
                    fallback.generateContent(prompt)
                }
            } catch (fallbackTimeout: TimeoutCancellationException) {
                Log.e(AI_TAG, "Fallback model ($FALLBACK_MODEL_NAME) also timed out", fallbackTimeout)
                throw fallbackTimeout
            } catch (e: CancellationException) {
                throw e
            } catch (fallbackErr: Exception) {
                Log.e(AI_TAG, "Fallback model ($FALLBACK_MODEL_NAME) also failed", fallbackErr)
                throw fallbackErr
            }
        }
    }

    private fun parseJsonPayload(raw: String): JSONObject {
        val cleaned = raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
        val start = cleaned.indexOf('{')
        val end = cleaned.lastIndexOf('}')
        val payload = if (start >= 0 && end > start) cleaned.substring(start, end + 1) else cleaned
        return JSONObject(payload)
    }

    private fun formatAiError(action: String, e: Throwable): Exception {
        val causeChain = generateSequence<Throwable>(e) { it.cause }
            .take(6)
            .map { "${it.javaClass.simpleName}: ${it.message.orEmpty()}" }
            .joinToString(" | ")
        Log.e(AI_TAG, "$action internal error: $causeChain", e)
        val friendly = when {
            causeChain.contains("FirebaseApp", ignoreCase = true) ||
                causeChain.contains("not initialized", ignoreCase = true) ->
                "AI Coach requires cloud services to be enabled in this build. All workouts, templates, diet plans, and tracking remain available."
            causeChain.contains("AppCheck", ignoreCase = true) ||
                causeChain.contains("App Check", ignoreCase = true) ||
                causeChain.contains("attestation", ignoreCase = true) ||
                causeChain.contains("recaptcha", ignoreCase = true) ||
                causeChain.contains("403") ||
                causeChain.contains("PERMISSION_DENIED", ignoreCase = true) ->
                "App verification could not complete for AI Coach. Make sure Google Play Services is active, pause any VPN or ad-blocker blocking Google services, and tap Retry."
            causeChain.contains("Unable to resolve host", ignoreCase = true) ||
                causeChain.contains("Failed to connect", ignoreCase = true) ||
                causeChain.contains("UnknownHost", ignoreCase = true) ||
                causeChain.contains("ConnectException", ignoreCase = true) ||
                causeChain.contains("Socket", ignoreCase = true) ||
                causeChain.contains("Network", ignoreCase = true) ->
                "Couldn't reach AI Coach right now. Please check your internet connection or VPN and tap Retry."
            e is TimeoutCancellationException ||
                causeChain.contains("timed out", ignoreCase = true) ||
                causeChain.contains("timeout", ignoreCase = true) ->
                "AI Coach took too long to respond. Please check your connection and tap Retry."
            causeChain.contains("quota", ignoreCase = true) ||
                causeChain.contains("RESOURCE_EXHAUSTED", ignoreCase = true) ||
                causeChain.contains("429") ->
                "AI Coach is busy right now. Please wait a few seconds and tap Retry."
            causeChain.contains("ResponseStopped", ignoreCase = true) ||
                causeChain.contains("SAFETY", ignoreCase = true) ->
                "I couldn't respond to that exact wording. Please rephrase your fitness or wellness question and try again."
            causeChain.contains("INVALID_ARGUMENT", ignoreCase = true) ||
                causeChain.contains("400") ->
                "Couldn't process that conversation turn. Tap Clear and ask again."
            else ->
                "Couldn't reach AI Coach right now. Please check your connection and tap Retry."
        }
        return Exception(friendly)
    }

    private val workoutSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Short friendly session title"),
            "category" to Schema.enumeration(listOf("yoga", "fitness", "endurance", "recovery"), "Training category"),
            "purpose" to Schema.string("Clear beginner-friendly purpose of this session"),
            "durationMin" to Schema.integer("Estimated duration in minutes between 5 and 45"),
            "difficulty" to Schema.string("Difficulty label e.g. Beginner, All Levels, Gentle"),
            "equipment" to Schema.string("Required equipment or None"),
            "steps" to Schema.array(Schema.string(), "3 to 5 clear step-by-step instructions"),
            "easierAlternatives" to Schema.array(Schema.string(), "2 easier gentler alternatives"),
            "restGuidance" to Schema.string("Calm rest and stop-if-pain guidance")
        )
    )

    private val workoutModel by lazy { buildSchemaModel(PRIMARY_MODEL_NAME, workoutSchema) }
    private val workoutFallbackModel by lazy { buildSchemaModel(FALLBACK_MODEL_NAME, workoutSchema) }

    private val routineSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Routine name"),
            "description" to Schema.string("Short supportive summary of this weekly plan"),
            "preferredDays" to Schema.array(
                Schema.enumeration(listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")),
                "Suggested days of week"
            ),
            "steps" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Activity or rest day title"),
                        "category" to Schema.enumeration(listOf("yoga", "fitness", "endurance", "recovery")),
                        "durationMin" to Schema.integer("Duration in minutes, 0 for full rest day"),
                        "restDay" to Schema.boolean("True if this step is a recovery or rest day")
                    )
                ),
                "3 to 7 ordered weekly activities including rest/recovery days"
            )
        )
    )

    private val routineModel by lazy { buildSchemaModel(PRIMARY_MODEL_NAME, routineSchema) }
    private val routineFallbackModel by lazy { buildSchemaModel(FALLBACK_MODEL_NAME, routineSchema) }

    private val tasksSchema = Schema.obj(
        properties = mapOf(
            "tasks" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Short optional task title"),
                        "description" to Schema.string("Kind 1-sentence description"),
                        "category" to Schema.enumeration(listOf("yoga", "fitness", "endurance", "recovery", "wellness")),
                        "estimatedMin" to Schema.integer("Estimated minutes between 3 and 25"),
                        "xpReward" to Schema.integer("Fictional XP reward between 15 and 45")
                    )
                ),
                "Exactly 3 optional zero-guilt daily tasks"
            )
        )
    )

    private val tasksModel by lazy { buildSchemaModel(PRIMARY_MODEL_NAME, tasksSchema) }
    private val tasksFallbackModel by lazy { buildSchemaModel(FALLBACK_MODEL_NAME, tasksSchema) }

    private val dailyQuestsSchema = Schema.obj(
        properties = mapOf(
            "quests" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Action-oriented mini-challenge title, e.g. 'Do 20 Bodyweight Squats' or 'Hold a 45-Second Plank'"),
                        "objectiveLine" to Schema.string("Short clear target summary, e.g. '20 controlled reps at steady tempo'"),
                        "tip" to Schema.string("One concise, beginner-safe form cue or easier variation"),
                        "category" to Schema.enumeration(listOf("fitness", "yoga", "endurance", "recovery", "wellness")),
                        "difficultyTier" to Schema.enumeration(listOf("BRONZE", "SILVER", "GOLD")),
                        "estimatedMin" to Schema.integer("Estimated minutes between 2 and 20"),
                        "xpReward" to Schema.integer("Fictional RPG XP reward: BRONZE 30-45, SILVER 50-65, GOLD 70-95")
                    )
                ),
                "Unique AI-generated mini-challenges with escalating BRONZE, SILVER, and GOLD rewards"
            )
        )
    )

    private val dailyQuestsModel by lazy { buildSchemaModel(PRIMARY_MODEL_NAME, dailyQuestsSchema) }
    private val dailyQuestsFallbackModel by lazy { buildSchemaModel(FALLBACK_MODEL_NAME, dailyQuestsSchema) }

    private val lifeUpgradeSchema = Schema.obj(
        properties = mapOf(
            "headline" to Schema.string("Bold, inspiring personal mission headline (max 60 chars)"),
            "mentorMantra" to Schema.string("One memorable, calm, grounded quote tailored to the user's goal"),
            "morningAnchor" to Schema.string("Concrete 5 to 15 minute morning habit to start the day strong"),
            "deepFocusRule" to Schema.string("Practical step-by-step focus or anti-procrastination strategy"),
            "movementReset" to Schema.string("Short beginner-safe posture, breath, or movement break for daily energy"),
            "eveningWindDown" to Schema.string("Calm pre-sleep wind-down and digital sunset ritual"),
            "reflectionPrompt" to Schema.string("One thoughtful evening journal question to track real-life growth"),
            "actionableHabits" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Short actionable daily life habit title"),
                        "description" to Schema.string("Clear 1-sentence instruction for completing this habit"),
                        "category" to Schema.enumeration(listOf("wellness", "yoga", "fitness", "endurance", "recovery")),
                        "estimatedMin" to Schema.integer("Estimated minutes between 3 and 30"),
                        "xpReward" to Schema.integer("Fictional RPG XP reward between 15 and 45")
                    )
                ),
                "Exactly 3 concrete daily life-improvement habits the user can add to their Daily Tasks"
            )
        )
    )

    private val lifeUpgradeModel by lazy { buildSchemaModel(PRIMARY_MODEL_NAME, lifeUpgradeSchema) }
    private val lifeUpgradeFallbackModel by lazy { buildSchemaModel(FALLBACK_MODEL_NAME, lifeUpgradeSchema) }

    private val dailyWorkoutPlanSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string("Motivating personalized daily workout routine title (max 70 chars)"),
            "subtitle" to Schema.string("Short crisp tagline describing today's focus (max 110 chars)"),
            "primaryCategory" to Schema.enumeration(listOf("fitness", "yoga", "endurance", "recovery"), "Primary session category"),
            "intensityLevel" to Schema.enumeration(listOf("RESTORATIVE", "LIGHT", "MODERATE", "PROGRESSIVE"), "Calibrated intensity level"),
            "totalMinutes" to Schema.integer("Total workout duration in minutes between 8 and 60"),
            "xpReward" to Schema.integer("Fictional RPG XP reward between 35 and 120"),
            "adaptationReason" to Schema.string("1 to 2 clear sentences explaining how this plan adapts to the user's fitness goal and recent 7-day activity level"),
            "recoveryNote" to Schema.string("Calm rest, hydration, and stop-if-pain guidance"),
            "blocks" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "phase" to Schema.enumeration(listOf("WARMUP", "MAIN", "COOLDOWN"), "Workout phase"),
                        "title" to Schema.string("Exercise or mobility block name, e.g. 'Bodyweight Squats', 'Forearm Plank Hold', 'Cat-Cow Mobility'"),
                        "category" to Schema.enumeration(listOf("fitness", "yoga", "endurance", "recovery"), "Block category"),
                        "durationMin" to Schema.integer("Block duration in minutes between 2 and 20"),
                        "prescription" to Schema.string("Concrete beginner-safe sets/reps/tempo, e.g. '3 sets x 12 controlled reps • 45s rest'"),
                        "formCue" to Schema.string("One concise posture or breathing form cue"),
                        "easierOption" to Schema.string("One gentler or low-impact modification")
                    )
                ),
                "4 to 6 ordered blocks starting with WARMUP, followed by 2-4 MAIN blocks, ending with COOLDOWN"
            )
        )
    )

    private val dailyWorkoutPlanModel by lazy { buildSchemaModel(PRIMARY_MODEL_NAME, dailyWorkoutPlanSchema) }
    private val dailyWorkoutPlanFallbackModel by lazy { buildSchemaModel(FALLBACK_MODEL_NAME, dailyWorkoutPlanSchema) }

    private val oneCommandSchema = Schema.obj(
        properties = mapOf(
            "summary" to Schema.string("Clear 1-2 sentence direct answer and diagnosis of the user's command or problem"),
            "solutionSteps" to Schema.array(Schema.string(), "2 to 4 concrete, actionable steps that solve the user's request right now"),
            "improvementTips" to Schema.array(Schema.string(), "2 to 3 practical improvement tips tailored to the user's fitness, consistency, recovery, or daily habits"),
            "setDailyCheckIn" to Schema.enumeration(listOf("none", "steady", "low_energy", "gentle", "rest"), "Use 'none' unless updating today's energy check-in"),
            "updateFitnessGoal" to Schema.enumeration(
                listOf("none", "build_strength", "improve_endurance", "flexibility_mobility", "steady_weight", "lean_tone", "daily_consistency"),
                "Use 'none' unless the command asks to change their fitness goal"
            ),
            "updateGoalSummary" to Schema.string("Optional short personal goal summary (max 140 chars), or empty string if unchanged"),
            "updateWeeklySessionsGoal" to Schema.integer("Weekly session goal 1..14, or 0 if unchanged"),
            "updatePreferredDurationMin" to Schema.integer("Preferred workout length 5..90 min, or 0 if unchanged"),
            "updateTrainingEnvironment" to Schema.enumeration(listOf("none", "home", "gym"), "Use 'home' or 'gym' when user asks to switch between Home and Gym mode, otherwise 'none'"),
            "updateDefaultRestSeconds" to Schema.integer("Default rest timer between sets in seconds (15..180), or 0 if unchanged"),
            "updateActiveTemplateId" to Schema.string("Anime template id (e.g. 'jinwoo_protocol', 'toji_protocol', 'baki_protocol', 'goku_protocol', 'saitama_protocol', 'gojo_protocol', 'mikasa_protocol', 'zoro_protocol') if user asks to switch protocol, else empty string"),
            "updateLanguage" to Schema.enumeration(listOf("none", "en", "hi"), "Use 'none' unless the user asks to switch to English or Hindi"),
            "updateTheme" to Schema.enumeration(listOf("none", "dark", "light"), "Use 'none' unless the user asks to switch dark/light mode"),
            "createRoutine" to Schema.obj(
                properties = mapOf(
                    "enabled" to Schema.boolean("True only when creating a new custom routine directly fulfills the user's command"),
                    "title" to Schema.string("Routine title (max 80 chars)"),
                    "description" to Schema.string("Short supportive description"),
                    "preferredDays" to Schema.array(Schema.enumeration(listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN"))),
                    "steps" to Schema.array(
                        Schema.obj(
                            properties = mapOf(
                                "title" to Schema.string("Step title"),
                                "category" to Schema.enumeration(listOf("yoga", "fitness", "endurance", "recovery")),
                                "durationMin" to Schema.integer("Minutes (0 for rest day)"),
                                "restDay" to Schema.boolean("True for rest/recovery day")
                            )
                        )
                    )
                )
            ),
            "addWeeklyPlanItems" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "dayOfWeek" to Schema.enumeration(listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")),
                        "title" to Schema.string("Planned session title"),
                        "category" to Schema.enumeration(listOf("yoga", "fitness", "endurance", "recovery", "rest")),
                        "durationMin" to Schema.integer("Minutes (0 for rest day)"),
                        "restDay" to Schema.boolean("True for rest day")
                    )
                ),
                "0 to 5 weekly planner sessions to schedule if the user asks for a schedule/plan"
            ),
            "addDailyTasks" to Schema.array(
                Schema.obj(
                    properties = mapOf(
                        "title" to Schema.string("Short actionable task title"),
                        "description" to Schema.string("Clear 1-sentence instruction"),
                        "category" to Schema.enumeration(listOf("yoga", "fitness", "endurance", "recovery", "wellness")),
                        "estimatedMin" to Schema.integer("Minutes between 2 and 45"),
                        "xpReward" to Schema.integer("XP between 15 and 60")
                    )
                ),
                "1 to 3 actionable daily tasks to help solve & apply the user's command today"
            )
        )
    )

    private val oneCommandModel by lazy { buildSchemaModel(PRIMARY_MODEL_NAME, oneCommandSchema) }
    private val oneCommandFallbackModel by lazy { buildSchemaModel(FALLBACK_MODEL_NAME, oneCommandSchema) }

    // MODULE A (Coach), LIFE (Life Improvement Mentor), C (Yoga Assistant), G (App Help) — Streaming chat
    fun streamCoachReply(
        mode: String,
        userPrompt: String,
        history: List<ChatTurn>,
        profile: UserProfile
    ): Flow<String> = flow {
        val langInstruction = if (profile.language == "hi") {
            "Respond in natural, friendly Hindi (Devanagari script) unless the user asks for English."
        } else {
            "Respond in clear, friendly English unless the user writes in Hindi."
        }
        val contextLine = buildString {
            append("Mode: $mode. ")
            append("User alias: ${profile.displayName}, experience: ${profile.experienceLevel}, ")
            append("preferred modes: ${profile.preferredModes.joinToString()}, ")
            append("preferred duration: ${profile.preferredDurationMin} min, ")
            append("today check-in: ${profile.dailyCheckIn.ifBlank { "not set" }}, ")
            if (profile.avoidMovements.isNotBlank()) {
                append("movements to avoid: ${profile.avoidMovements}. ")
            }
            when (mode) {
                "life" -> append("Act as a real-life personal growth mentor. Give concrete, compassionate, step-by-step advice to improve daily discipline, study/work focus, overcoming procrastination, sleep rhythm, calm confidence, and healthy habits. Keep it crisp and actionable today. ")
                "yoga" -> append("Focus on gentle beginner yoga, mobility, balance, breath awareness, and include a reminder to stop on discomfort. ")
                "help" -> append("Explain Fit Ness app features clearly: Offline Mode & Local Sync, One-Command AI Coach & Life Blueprint, Unique Anime Training Protocols (including Solo Leveling, Toji, Baki, Goku, Saitama, Gojo, Zoro, Mikasa, Yoga, Calisthenics & Recovery), Interactive 3D Exercise Models, Balanced Home-Cooked Diet Plans, Custom Routine Builder, Weekly Planner, AI Daily Quests, Muscular Anime Avatars, 3D Companions, Body Metrics, Progress History, and Settings. ")
            }
            append(langInstruction)
        }

        val chatHistory = sanitizeChatHistory(history, maxPairs = 4).map { turn ->
            content(if (turn.isUser) "user" else "model") { text(turn.text) }
        }
        val combinedPrompt = "[$contextLine]\nUser question: $userPrompt"

        val sb = StringBuilder()
        var lastError: Throwable? = null

        // Attempt 1: Streaming on primary model (gemini-3.8-flash)
        try {
            val chat = coachModel.startChat(history = chatHistory)
            withTimeout(TIMEOUT_MS) {
                chat.sendMessageStream(combinedPrompt).collect { chunk ->
                    val piece = chunk.text.orEmpty()
                    if (piece.isNotEmpty()) {
                        sb.append(piece)
                        emit(sb.toString())
                    }
                }
            }
        } catch (e: TimeoutCancellationException) {
            lastError = e
            Log.w(AI_TAG, "Streaming primary model timed out, trying fallback model.")
        } catch (e: CancellationException) {
            throw e
        } catch (primaryErr: Throwable) {
            if (sb.isNotBlank()) throw formatAiError("AI Coach", primaryErr)
            lastError = primaryErr
            Log.w(AI_TAG, "Streaming chat primary model failed, retrying with $FALLBACK_MODEL_NAME: ${primaryErr.message}")
        }

        // Attempt 2: Streaming on fallback model (gemini-3.5-flash-lite) if no tokens arrived yet
        if (sb.isBlank()) {
            try {
                val fallbackChat = coachFallbackModel.startChat(history = chatHistory)
                withTimeout(TIMEOUT_MS) {
                    fallbackChat.sendMessageStream(combinedPrompt).collect { chunk ->
                        val piece = chunk.text.orEmpty()
                        if (piece.isNotEmpty()) {
                            sb.append(piece)
                            emit(sb.toString())
                        }
                    }
                }
            } catch (e: TimeoutCancellationException) {
                lastError = e
                Log.w(AI_TAG, "Streaming fallback model timed out, trying non-streaming fallback.")
            } catch (e: CancellationException) {
                throw e
            } catch (fallbackErr: Throwable) {
                if (sb.isNotBlank()) throw formatAiError("AI Coach", fallbackErr)
                lastError = fallbackErr
                Log.w(AI_TAG, "Streaming fallback failed, trying non-streaming fallback: ${fallbackErr.message}")
            }
        }

        // Attempt 3: Non-streaming unary sendMessage on fallback model (rescues networks/VPNs that drop SSE streams)
        if (sb.isBlank()) {
            try {
                val unaryChat = coachFallbackModel.startChat(history = chatHistory)
                val response = withTimeout(TIMEOUT_MS) {
                    unaryChat.sendMessage(combinedPrompt)
                }
                val text = response.text?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    sb.append(text)
                    emit(sb.toString())
                }
            } catch (e: TimeoutCancellationException) {
                throw formatAiError("AI Coach", e)
            } catch (e: CancellationException) {
                throw e
            } catch (unaryErr: Throwable) {
                throw formatAiError("AI Coach", unaryErr)
            }
        }

        if (sb.isBlank()) {
            if (lastError != null) {
                throw formatAiError("AI Coach", lastError)
            }
            throw Exception("AI Coach returned an empty response. Please tap Retry.")
        }
    }

    // MODULE B — Smart Workout Recommender (Structured JSON)
    suspend fun generateSmartRecommendation(
        profile: UserProfile,
        requestedMode: String,
        availableMinutes: Int,
        recentSessionTitles: List<String>
    ): Result<AiWorkoutRecommendation> {
        return try {
            val langNote = if (profile.language == "hi") "Write title, purpose, steps, alternatives, and restGuidance in Hindi." else "Write in clear beginner-friendly English."
            val prompt = """
                Create ONE adaptable, beginner-safe movement or recovery session recommendation.
                User energy check-in today: ${profile.dailyCheckIn.ifBlank { "steady" }} (if 'rest' or 'low_energy', recommend gentle recovery or breathing — never push intensity!).
                Requested focus mode: $requestedMode.
                Experience level: ${profile.experienceLevel}.
                Available time: $availableMinutes minutes.
                Recent sessions: ${recentSessionTitles.take(5).joinToString().ifBlank { "none yet" }}.
                Movements to avoid: ${profile.avoidMovements.ifBlank { "none specified" }}.
                $langNote
            """.trimIndent()

            val response = generateWithFallback(workoutModel, workoutFallbackModel, prompt)
            val raw = response.text ?: throw IllegalStateException("Empty AI response.")
            val json = parseJsonPayload(raw)
            val stepsArr = json.getJSONArray("steps")
            val altArr = json.getJSONArray("easierAlternatives")
            val rec = AiWorkoutRecommendation(
                title = json.getString("title").take(100),
                category = json.optString("category", "yoga"),
                purpose = json.getString("purpose"),
                durationMin = json.optInt("durationMin", availableMinutes).coerceIn(5, 60),
                difficulty = json.optString("difficulty", "Beginner"),
                equipment = json.optString("equipment", "None"),
                steps = (0 until stepsArr.length()).map { stepsArr.getString(it) },
                easierAlternatives = (0 until altArr.length()).map { altArr.getString(it) },
                restGuidance = json.getString("restGuidance")
            )
            Result.success(rec)
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Recommendation timed out", e)
            Result.failure(Exception("AI recommendation timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Smart recommendation failed", e)
            Result.failure(formatAiError("Smart recommendation", e))
        }
    }

    // MODULE D — Routine Builder AI (Structured JSON draft for user review before saving)
    suspend fun generateRoutineDraft(
        naturalPrompt: String,
        profile: UserProfile
    ): Result<AiRoutineDraft> {
        return try {
            val langNote = if (profile.language == "hi") "Write title and description in Hindi." else "Write in English."
            val prompt = """
                Draft a balanced, beginner-safe custom routine based on this request:
                "$naturalPrompt"
                Experience: ${profile.experienceLevel}, preferred duration: ${profile.preferredDurationMin} min, avoid: ${profile.avoidMovements.ifBlank { "none" }}.
                Always include at least one rest or recovery step. Keep between 3 and 6 steps.
                $langNote
            """.trimIndent()

            val response = generateWithFallback(routineModel, routineFallbackModel, prompt)
            val raw = response.text ?: throw IllegalStateException("Empty AI response.")
            val json = parseJsonPayload(raw)
            val daysJson = json.getJSONArray("preferredDays")
            val stepsJson = json.getJSONArray("steps")
            val days = (0 until daysJson.length()).map { daysJson.getString(it) }
            val steps = (0 until stepsJson.length()).map { idx ->
                val obj = stepsJson.getJSONObject(idx)
                RoutineStep(
                    title = obj.getString("title").take(100),
                    category = obj.optString("category", "yoga"),
                    durationMin = obj.optInt("durationMin", 15).coerceIn(0, 90),
                    restDay = obj.optBoolean("restDay", false)
                )
            }
            Result.success(
                AiRoutineDraft(
                    title = json.getString("title").take(100),
                    description = json.optString("description", "").take(400),
                    preferredDays = days,
                    steps = steps
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Routine draft timed out", e)
            Result.failure(Exception("Routine draft timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Routine draft failed", e)
            Result.failure(formatAiError("Routine draft", e))
        }
    }

    // MODULE E — Daily Task Generator AI (Structured JSON)
    suspend fun generateDailyTasks(profile: UserProfile): Result<List<AiDailyTaskDraft>> {
        return try {
            val langNote = if (profile.language == "hi") "Write titles and descriptions in Hindi." else "Write in English."
            val prompt = """
                Generate 3 optional, gentle, zero-guilt daily wellness or movement tasks.
                User energy today: ${profile.dailyCheckIn.ifBlank { "steady" }}.
                Preferred modes: ${profile.preferredModes.joinToString()}.
                No extreme targets, no calorie talk, no streak pressure. Include a mindful recovery or reflection task.
                $langNote
            """.trimIndent()
            val response = generateWithFallback(tasksModel, tasksFallbackModel, prompt)
            val raw = response.text ?: throw IllegalStateException("Empty AI response.")
            val json = parseJsonPayload(raw)
            val arr = json.getJSONArray("tasks")
            val list = (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                AiDailyTaskDraft(
                    title = obj.getString("title").take(120),
                    description = obj.optString("description", "").take(300),
                    category = obj.optString("category", "wellness"),
                    estimatedMin = obj.optInt("estimatedMin", 8).coerceIn(1, 45),
                    xpReward = obj.optInt("xpReward", 25).coerceIn(10, 50)
                )
            }
            Result.success(list)
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Daily tasks AI timed out", e)
            Result.failure(Exception("Task generation timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Daily tasks AI failed", e)
            Result.failure(formatAiError("Daily tasks AI", e))
        }
    }

    // MODULE E2 — Unique AI Daily Quests Generator (Structured JSON via Gemini 3.8 Flash)
    suspend fun generateDailyQuests(
        profile: UserProfile,
        focusTheme: String = "Mixed",
        questCount: Int = 3,
        existingTitles: List<String> = emptyList(),
        currentStreakDays: Int = 0
    ): Result<List<AiDailyQuestDraft>> {
        return try {
            val langNote = if (profile.language == "hi") {
                "Write title, objectiveLine, and tip in natural, motivating Hindi (Devanagari script)."
            } else {
                "Write title, objectiveLine, and tip in crisp, motivating English."
            }
            val safeCount = questCount.coerceIn(1, 3)
            val avoidTitlesNote = if (existingTitles.isNotEmpty()) {
                "DO NOT repeat or closely paraphrase any of these existing quests: ${existingTitles.take(12).joinToString("; ")}."
            } else {
                "Make each quest distinct and creative."
            }
            val energyGuidance = when (profile.dailyCheckIn) {
                "rest", "low_energy" -> "User checked in as '${profile.dailyCheckIn}' today: keep ALL mini-challenges gentle (breathing, posture reset, light mobility, hydration, mindful walk) with zero high-intensity pressure."
                else -> "Include concrete, measurable, equipment-free mini-challenges (for example: 'Do 20 Bodyweight Squats', 'Hold a 45-Second Plank', 'Complete 15 Incline Push-Ups', 'Do 10 Slow Alternating Lunges', or '3-Minute Mobility Flow') calibrated safely to ${profile.experienceLevel} level."
            }

            val prompt = """
                Generate exactly $safeCount UNIQUE, fun, RPG-style Daily Quest mini-challenges for ${profile.displayName}.
                Focus theme: $focusTheme.
                User experience level: ${profile.experienceLevel}.
                Preferred training modes: ${profile.preferredModes.joinToString()}.
                Current daily streak: $currentStreakDays days.
                Movements to avoid: ${profile.avoidMovements.ifBlank { "none specified" }}.
                $energyGuidance
                $avoidTitlesNote
                Assign distinct tiers across the quests (${if (safeCount == 3) "one BRONZE 35-45 XP, one SILVER 50-65 XP, one GOLD 70-90 XP" else "SILVER 50-65 XP"}).
                No calorie talk, no weight-loss language, no dangerous/extreme stunts.
                $langNote
            """.trimIndent()

            val response = generateWithFallback(dailyQuestsModel, dailyQuestsFallbackModel, prompt)
            val raw = response.text ?: throw IllegalStateException("Gemini returned an empty Daily Quests response.")
            val json = parseJsonPayload(raw)
            val arr = json.getJSONArray("quests")
            val drafts = (0 until arr.length()).map { idx ->
                val obj = arr.getJSONObject(idx)
                val tier = obj.optString("difficultyTier", "SILVER").uppercase()
                val rawXp = obj.optInt("xpReward", 50)
                AiDailyQuestDraft(
                    title = obj.getString("title").trim().take(120),
                    objectiveLine = obj.optString("objectiveLine", "").trim().take(120),
                    tip = obj.optString("tip", "").trim().take(150),
                    category = obj.optString("category", "fitness"),
                    difficultyTier = if (tier in listOf("BRONZE", "SILVER", "GOLD")) tier else "SILVER",
                    estimatedMin = obj.optInt("estimatedMin", 5).coerceIn(1, 30),
                    xpReward = rawXp.coerceIn(20, 120)
                )
            }
            if (drafts.isEmpty()) {
                Result.failure(Exception("Gemini returned zero quests. Please try again."))
            } else {
                Result.success(drafts.take(safeCount))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Daily quests AI timed out", e)
            Result.failure(Exception("Daily Quest generation timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Daily quests AI failed", e)
            Result.failure(formatAiError("Daily Quests AI", e))
        }
    }

    // MODULE F — Progress Insights AI
    suspend fun generateProgressInsights(
        profile: UserProfile,
        sessions: List<CompletedSession>,
        routines: List<CustomRoutine>
    ): Result<String> {
        return try {
            val langNote = if (profile.language == "hi") "Write the summary in warm, encouraging Hindi." else "Write the summary in warm, encouraging English."
            val byCategory = sessions.groupingBy { it.category }.eachCount()
            val prompt = """
                Summarize this user's NEXUS wellness activity history in 4 concise bullet points:
                - Total completed sessions: ${sessions.size}
                - Category breakdown: $byCategory
                - Saved routines: ${routines.size}
                - Current fictional RPG rank: ${RankSystem.rankForXp(profile.totalXp).name} (${profile.totalXp} XP)
                - Recent titles: ${sessions.take(5).joinToString { it.title }.ifBlank { "None yet" }}
                Strictly avoid medical assessment, body judgments, calorie talk, or appearance comparisons. Celebrate consistency and rest equally.
                $langNote
            """.trimIndent()
            val response = generateWithFallback(coachModel, coachFallbackModel, prompt)
            val text = response.text
            if (!text.isNullOrBlank()) Result.success(text)
            else Result.failure(Exception("Empty insights response."))
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Progress insights timed out", e)
            Result.failure(Exception("Insights timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Progress insights failed", e)
            Result.failure(formatAiError("Progress insights", e))
        }
    }

    // MODULE H — Real AI Life Upgrade Blueprint (Structured JSON via Gemini 3.8 Flash)
    suspend fun generateLifeUpgradePlan(
        pillar: String,
        userGoal: String,
        dailyMinutes: Int,
        profile: UserProfile
    ): Result<AiLifeUpgradePlan> {
        return try {
            val langNote = if (profile.language == "hi") {
                "Write all fields cleanly in warm, natural Hindi (Devanagari script)."
            } else {
                "Write all fields cleanly in clear, grounded, practical English."
            }
            val safeGoal = userGoal.trim().ifBlank { "Build steady daily discipline, deeper focus, and calm energy" }.take(350)
            val prompt = """
                Build a personalized, realistic 24-hour Life Upgrade Blueprint for ${profile.displayName}.
                Focus Pillar: $pillar
                Personal Goal / Current Struggle: "$safeGoal"
                Daily time available for intentional self-improvement: $dailyMinutes minutes.
                Today's energy check-in: ${profile.dailyCheckIn.ifBlank { "steady" }}.
                Current RPG rank: ${RankSystem.rankForXp(profile.totalXp).name}.
                Make every recommendation concrete, beginner-friendly, zero-guilt, non-medical, and immediately usable today.
                $langNote
            """.trimIndent()

            val response = generateWithFallback(lifeUpgradeModel, lifeUpgradeFallbackModel, prompt)
            val raw = response.text ?: throw IllegalStateException("Gemini returned an empty life blueprint.")
            val json = parseJsonPayload(raw)
            val habitsArr = json.getJSONArray("actionableHabits")
            val habits = (0 until habitsArr.length()).map { idx ->
                val obj = habitsArr.getJSONObject(idx)
                AiDailyTaskDraft(
                    title = obj.getString("title").take(120),
                    description = obj.optString("description", "").take(300),
                    category = obj.optString("category", "wellness"),
                    estimatedMin = obj.optInt("estimatedMin", 10).coerceIn(2, 45),
                    xpReward = obj.optInt("xpReward", 25).coerceIn(10, 50)
                )
            }
            Result.success(
                AiLifeUpgradePlan(
                    pillar = pillar,
                    headline = json.getString("headline").take(100),
                    mentorMantra = json.getString("mentorMantra").take(220),
                    morningAnchor = json.getString("morningAnchor").take(350),
                    deepFocusRule = json.getString("deepFocusRule").take(350),
                    movementReset = json.getString("movementReset").take(350),
                    eveningWindDown = json.getString("eveningWindDown").take(350),
                    reflectionPrompt = json.getString("reflectionPrompt").take(260),
                    actionableHabits = habits
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Life Upgrade AI timed out", e)
            Result.failure(Exception("Life Upgrade AI timed out after 60s. Check your connection and retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Life Upgrade AI failed", e)
            Result.failure(formatAiError("Life Upgrade AI", e))
        }
    }

    // MODULE I — AI Daily Workout Planner (Structured JSON via Gemini 3.8 Flash)
    suspend fun generateDailyWorkoutPlan(
        profile: UserProfile,
        activitySnapshot: ActivityLoadSnapshot,
        dateKey: String,
        timeBudgetMin: Int,
        equipment: String,
        focusNote: String
    ): Result<AiDailyWorkoutPlan> {
        return try {
            val langNote = if (profile.language == "hi") {
                "Write title, subtitle, adaptationReason, recoveryNote, and block descriptions in natural, encouraging Hindi (Devanagari script)."
            } else {
                "Write all fields in crisp, encouraging, beginner-safe English."
            }
            val safeBudget = timeBudgetMin.coerceIn(8, 60)
            val safeEquipment = equipment.trim().ifBlank { "Bodyweight Only" }.take(60)
            val safeFocus = focusNote.trim().take(200)

            val prompt = """
                Design ONE personalized Daily Workout Routine for today ($dateKey) tailored strictly to the user's fitness goals and recent activity levels.

                USER PROFILE & RECENT ACTIVITY ANALYSIS:
                ${activitySnapshot.promptContextBlock}

                TODAY'S SESSION CONSTRAINTS:
                - Time Budget: ~$safeBudget minutes total (sum of block durations should closely match ~$safeBudget min).
                - Equipment Available: $safeEquipment.
                - Optional User Request for Today: ${safeFocus.ifBlank { "None — pick the smartest balanced routine for their goal and recent activity load." }}

                PLANNING RULES:
                1. Include 1 WARMUP block, 2 to 4 MAIN blocks, and 1 COOLDOWN block (4 to 6 blocks total).
                2. Calibrate sets/reps/tempo safely to ${activitySnapshot.recommendedIntensity} intensity and ${profile.experienceLevel} level.
                3. If recommended intensity is RESTORATIVE or LIGHT, emphasize gentle mobility, breathing, posture, and low-impact recovery.
                4. Explicitly reference their goal and recent 7-day activity load in adaptationReason so they understand why today's plan was chosen.
                5. Strictly avoid any listed movements/limitations, never mention calorie restriction or body shaming.
                $langNote
            """.trimIndent()

            val response = generateWithFallback(dailyWorkoutPlanModel, dailyWorkoutPlanFallbackModel, prompt)
            val raw = response.text ?: throw IllegalStateException("Gemini returned an empty Daily Workout Plan.")
            val json = parseJsonPayload(raw)
            val blocksArr = json.getJSONArray("blocks")
            val blocks = (0 until blocksArr.length()).map { idx ->
                val obj = blocksArr.getJSONObject(idx)
                val rawPhase = obj.optString("phase", "MAIN").uppercase()
                val rawCat = obj.optString("category", "fitness").lowercase()
                AiWorkoutBlock(
                    phase = if (rawPhase in listOf("WARMUP", "MAIN", "COOLDOWN")) rawPhase else "MAIN",
                    title = obj.getString("title").trim().take(100),
                    category = if (rawCat in listOf("fitness", "yoga", "endurance", "recovery")) rawCat else "fitness",
                    durationMin = obj.optInt("durationMin", 5).coerceIn(1, 30),
                    prescription = obj.optString("prescription", "Move smoothly at your own pace").trim().take(140),
                    formCue = obj.optString("formCue", "Keep steady breath and controlled posture").trim().take(160),
                    easierOption = obj.optString("easierOption", "Reduce range of motion or slow the tempo").trim().take(160)
                )
            }
            if (blocks.isEmpty()) {
                return Result.failure(Exception("Gemini returned no workout blocks. Please try again."))
            }

            val rawPrimaryCat = json.optString("primaryCategory", "fitness").lowercase()
            val rawIntensity = json.optString("intensityLevel", activitySnapshot.recommendedIntensity).uppercase()
            val computedTotal = json.optInt("totalMinutes", blocks.sumOf { it.durationMin }).coerceIn(5, 90)

            Result.success(
                AiDailyWorkoutPlan(
                    dateKey = dateKey,
                    title = json.getString("title").trim().take(100),
                    subtitle = json.optString("subtitle", "").trim().take(140),
                    primaryCategory = if (rawPrimaryCat in listOf("fitness", "yoga", "endurance", "recovery")) rawPrimaryCat else "fitness",
                    intensityLevel = if (rawIntensity in listOf("RESTORATIVE", "LIGHT", "MODERATE", "PROGRESSIVE")) rawIntensity else activitySnapshot.recommendedIntensity,
                    totalMinutes = computedTotal,
                    xpReward = json.optInt("xpReward", (computedTotal * 2 + 25).coerceIn(35, 120)).coerceIn(25, 150),
                    adaptationReason = json.optString("adaptationReason", "").trim().take(320),
                    recoveryNote = json.optString("recoveryNote", "Pause anytime if anything feels sharp or uncomfortable.").trim().take(240),
                    blocks = blocks
                )
            )
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "Daily workout planner AI timed out", e)
            Result.failure(Exception("Daily Workout Planner timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "Daily workout planner AI failed", e)
            Result.failure(formatAiError("Daily Workout Planner AI", e))
        }
    }

    // MODULE J — One-Command AI (Diagnose, Solve, Improve & Generate Executable App Actions)
    suspend fun executeOneCommandAi(
        command: String,
        profile: UserProfile,
        sessions: List<CompletedSession>,
        routines: List<CustomRoutine>,
        tasks: List<DailyTask>
    ): Result<AiCommandPlan> {
        val cleanCmd = command.trim().take(500)
        if (cleanCmd.isBlank()) {
            return Result.failure(Exception("Please enter a command or question first."))
        }
        return try {
            val langNote = if (profile.language == "hi") {
                "Write summary, solutionSteps, improvementTips, routine/planner/task titles and descriptions in natural Hindi (Devanagari script) unless the user specifically asked to switch to English."
            } else {
                "Write summary, solutionSteps, improvementTips, routine/planner/task titles and descriptions in clear, energetic English unless the user writes in Hindi or asks to switch to Hindi."
            }
            val recentTitles = sessions.take(5).joinToString { "${it.title} (${it.durationMin}m)" }.ifBlank { "none yet" }
            val pendingTasksCount = tasks.count { it.status == "pending" }
            val prompt = """
                You are the Fit Ness One-Command AI Engine. The user typed a single command or problem to solve AND apply directly inside their app:
                USER COMMAND: "$cleanCmd"

                CURRENT USER STATE:
                - Alias: ${profile.displayName} | Total XP: ${profile.totalXp} | Rank: ${RankSystem.rankForXp(profile.totalXp).name}
                - Training Mode: ${profile.trainingEnvironment.uppercase()} | Default Rest Timer: ${profile.defaultRestSeconds}s
                - Active Anime Protocol: ${profile.activeTemplateId} (${AnimeTemplateCatalog.byId(profile.activeTemplateId).name})
                - Language: ${profile.language} | Dark Mode: ${profile.darkMode}
                - Experience: ${profile.experienceLevel} | Preferred duration: ${profile.preferredDurationMin} min
                - Current fitness goal: ${profile.fitnessGoal.ifBlank { "not set" }} (${profile.goalSummary.ifBlank { "no summary" }})
                - Weekly session target: ${profile.weeklySessionsGoal} | Preferred days: ${profile.preferredWorkoutDays.joinToString()}
                - Today's check-in: ${profile.dailyCheckIn.ifBlank { "not set" }}
                - Movements to avoid: ${profile.avoidMovements.ifBlank { "none" }}
                - Total completed sessions: ${sessions.size} | Recent: $recentTitles
                - Saved routines: ${routines.size} | Pending daily tasks: $pendingTasksCount

                EXECUTION RULES:
                1. Directly answer/solve the user's command in `summary` + 2-4 crisp `solutionSteps` + 2-3 practical `improvementTips`.
                2. Populate ONLY the executable app actions that genuinely apply the user's request (set unused enum fields to "none", unused integers to 0, unused strings to "", createRoutine.enabled to false, and unused arrays to []).
                3. If user asks to switch to Home or Gym mode (e.g. "Switch my plan to Gym mode"), set `updateTrainingEnvironment` to "gym" or "home".
                4. If user asks to adjust rest timer (e.g. "Adjust rest timer to 45s" or "60 seconds rest"), set `updateDefaultRestSeconds` (15..180).
                5. If user asks to fit workout into X minutes (e.g. "Fit my workout into 20 minutes"), set `updatePreferredDurationMin` to X AND optionally create a matching routine/tasks.
                6. If user asks to add a specific exercise (e.g. "Add 20 pike-ups to my routine"), add it directly in `addDailyTasks` AND/OR `createRoutine` with clear sets/reps.
                7. If user asks to switch Anime Protocol (Jinwoo, Toji, Baki, Goku, Saitama, Gojo, Mikasa, Zoro), set `updateActiveTemplateId`.
                8. Keep everything teen-safe, zero-guilt, non-medical, and beginner-adaptable.
                $langNote
            """.trimIndent()

            val response = generateWithFallback(oneCommandModel, oneCommandFallbackModel, prompt)
            val raw = response.text ?: throw IllegalStateException("Empty One-Command AI response.")
            val plan = parseAndSanitizeOneCommandJson(cleanCmd, raw)
            Result.success(plan)
        } catch (e: TimeoutCancellationException) {
            Log.e(AI_TAG, "One-Command AI timed out", e)
            Result.failure(Exception("One-Command AI timed out after 60s. Please retry."))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(AI_TAG, "One-Command AI failed", e)
            Result.failure(formatAiError("One-Command AI", e))
        }
    }
}

