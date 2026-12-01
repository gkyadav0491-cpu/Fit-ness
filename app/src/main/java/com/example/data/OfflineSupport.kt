package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import androidx.compose.runtime.compositionLocalOf
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.firebase.firestore.PersistentCacheSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private const val OFFLINE_TAG = "OfflineSupport"

private val Context.offlineCacheDataStore by preferencesDataStore(name = "nexus_offline_cache")

/**
 * CompositionLocal broadcasting live device connectivity across all Mobile & Desktop screens.
 */
val LocalIsOnline = compositionLocalOf { true }

/**
 * Real-time Android ConnectivityManager observer so the app smoothly supports offline-first
 * usage, displays clear offline sync status, and prevents network hangs when disconnected.
 */
object OfflineNetworkMonitor {

    fun isOnlineNow(context: Context): Boolean {
        return try {
            val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return true
            val active = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(active) ?: return true
            // Note: Do NOT require NET_CAPABILITY_VALIDATED — Android emulators, VPNs, and
            // proxied networks often report VALIDATED=false even while HTTPS/Firebase works.
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            Log.w(OFFLINE_TAG, "Connectivity check fallback to true: ${e.message}")
            true
        }
    }

    fun observeIsOnline(context: Context): Flow<Boolean> = callbackFlow {
        val appContext = context.applicationContext
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        if (cm == null) {
            trySend(true)
            close()
            return@callbackFlow
        }

        trySend(isOnlineNow(appContext))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                val online = networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                trySend(online)
            }

            override fun onLost(network: Network) {
                trySend(isOnlineNow(appContext))
            }

            override fun onUnavailable() {
                trySend(false)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        try {
            cm.registerNetworkCallback(request, callback)
        } catch (e: Throwable) {
            if (e is CancellationException) throw e
            Log.w(OFFLINE_TAG, "Could not register NetworkCallback: ${e.message}")
            trySend(isOnlineNow(appContext))
        }

        awaitClose {
            try {
                cm.unregisterNetworkCallback(callback)
            } catch (_: Throwable) {
            }
        }
    }.distinctUntilChanged()
}

/**
 * Enables unlimited durable on-disk Firestore offline persistence so all user profiles,
 * completed sessions, custom routines, weekly plans, tasks, and RPG character progress
 * remain fully readable and writable offline, and auto-sync upon reconnection.
 */
fun configureFirestoreOfflinePersistence(db: FirebaseFirestore) {
    try {
        val settings = FirebaseFirestoreSettings.Builder()
            .setLocalCacheSettings(
                PersistentCacheSettings.newBuilder()
                    .setSizeBytes(FirebaseFirestoreSettings.CACHE_SIZE_UNLIMITED)
                    .build()
            )
            .build()
        db.firestoreSettings = settings
        Log.d(OFFLINE_TAG, "Firestore unlimited persistent offline cache enabled.")
    } catch (e: IllegalStateException) {
        // Already configured on this Firestore instance — safe to ignore.
        Log.d(OFFLINE_TAG, "Firestore settings already active: ${e.message}")
    } catch (e: Throwable) {
        if (e is CancellationException) throw e
        Log.w(OFFLINE_TAG, "Unable to adjust Firestore cache settings: ${e.message}")
    }
}

/**
 * Local DataStore cache for the user's latest Gemini-generated Life Upgrade Blueprint,
 * keeping AI life coaching plans readable and actionable even in airplane mode.
 */
object OfflineLifePlanCache {
    private val KEY_LAST_LIFE_PLAN = stringPreferencesKey("last_ai_life_upgrade_plan_json")

    fun observeSavedPlan(context: Context): Flow<AiLifeUpgradePlan?> {
        return context.applicationContext.offlineCacheDataStore.data
            .map { prefs ->
                val raw = prefs[KEY_LAST_LIFE_PLAN] ?: return@map null
                decodePlan(raw)
            }
            .catch { emit(null) }
    }

    suspend fun savePlan(context: Context, plan: AiLifeUpgradePlan) {
        try {
            val encoded = encodePlan(plan)
            context.applicationContext.offlineCacheDataStore.edit { prefs ->
                prefs[KEY_LAST_LIFE_PLAN] = encoded
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(OFFLINE_TAG, "Failed to cache AI life plan offline: ${e.message}")
        }
    }

    private fun encodePlan(plan: AiLifeUpgradePlan): String {
        val habitsArr = JSONArray()
        plan.actionableHabits.forEach { h ->
            habitsArr.put(
                JSONObject().apply {
                    put("title", h.title)
                    put("description", h.description)
                    put("category", h.category)
                    put("estimatedMin", h.estimatedMin)
                    put("xpReward", h.xpReward)
                }
            )
        }
        return JSONObject().apply {
            put("pillar", plan.pillar)
            put("headline", plan.headline)
            put("mentorMantra", plan.mentorMantra)
            put("morningAnchor", plan.morningAnchor)
            put("deepFocusRule", plan.deepFocusRule)
            put("movementReset", plan.movementReset)
            put("eveningWindDown", plan.eveningWindDown)
            put("reflectionPrompt", plan.reflectionPrompt)
            put("actionableHabits", habitsArr)
        }.toString()
    }

    private fun decodePlan(raw: String): AiLifeUpgradePlan? {
        return try {
            val json = JSONObject(raw)
            val habitsArr = json.optJSONArray("actionableHabits") ?: JSONArray()
            val habits = (0 until habitsArr.length()).map { i ->
                val obj = habitsArr.getJSONObject(i)
                AiDailyTaskDraft(
                    title = obj.optString("title", "Daily Life Habit"),
                    description = obj.optString("description", ""),
                    category = obj.optString("category", "wellness"),
                    estimatedMin = obj.optInt("estimatedMin", 10),
                    xpReward = obj.optInt("xpReward", 25)
                )
            }
            AiLifeUpgradePlan(
                pillar = json.optString("pillar", "Life Mastery"),
                headline = json.optString("headline", "Personal Life Blueprint"),
                mentorMantra = json.optString("mentorMantra", ""),
                morningAnchor = json.optString("morningAnchor", ""),
                deepFocusRule = json.optString("deepFocusRule", ""),
                movementReset = json.optString("movementReset", ""),
                eveningWindDown = json.optString("eveningWindDown", ""),
                reflectionPrompt = json.optString("reflectionPrompt", ""),
                actionableHabits = habits
            )
        } catch (e: Exception) {
            Log.w(OFFLINE_TAG, "Failed to decode cached AI life plan: ${e.message}")
            null
        }
    }
}

/**
 * Local DataStore cache for the user's latest Gemini-generated Daily Workout Plan,
 * ensuring personalized routines remain accessible offline during workouts.
 */
object OfflineDailyWorkoutCache {
    private val KEY_LAST_DAILY_WORKOUT = stringPreferencesKey("last_ai_daily_workout_plan_json")

    fun observeSavedPlan(context: Context): Flow<AiDailyWorkoutPlan?> {
        return context.applicationContext.offlineCacheDataStore.data
            .map { prefs ->
                val raw = prefs[KEY_LAST_DAILY_WORKOUT] ?: return@map null
                decodePlan(raw)
            }
            .catch { emit(null) }
    }

    suspend fun savePlan(context: Context, plan: AiDailyWorkoutPlan) {
        try {
            val encoded = encodePlan(plan)
            context.applicationContext.offlineCacheDataStore.edit { prefs ->
                prefs[KEY_LAST_DAILY_WORKOUT] = encoded
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(OFFLINE_TAG, "Failed to cache AI daily workout plan offline: ${e.message}")
        }
    }

    private fun encodePlan(plan: AiDailyWorkoutPlan): String {
        val blocksArr = JSONArray()
        plan.blocks.forEach { b ->
            blocksArr.put(
                JSONObject().apply {
                    put("phase", b.phase)
                    put("title", b.title)
                    put("category", b.category)
                    put("durationMin", b.durationMin)
                    put("prescription", b.prescription)
                    put("formCue", b.formCue)
                    put("easierOption", b.easierOption)
                }
            )
        }
        return JSONObject().apply {
            put("dateKey", plan.dateKey)
            put("title", plan.title)
            put("subtitle", plan.subtitle)
            put("primaryCategory", plan.primaryCategory)
            put("intensityLevel", plan.intensityLevel)
            put("totalMinutes", plan.totalMinutes)
            put("xpReward", plan.xpReward)
            put("adaptationReason", plan.adaptationReason)
            put("recoveryNote", plan.recoveryNote)
            put("blocks", blocksArr)
        }.toString()
    }

    private fun decodePlan(raw: String): AiDailyWorkoutPlan? {
        return try {
            val json = JSONObject(raw)
            val arr = json.optJSONArray("blocks") ?: JSONArray()
            val blocks = (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                AiWorkoutBlock(
                    phase = obj.optString("phase", "MAIN"),
                    title = obj.optString("title", "Workout Block"),
                    category = obj.optString("category", "fitness"),
                    durationMin = obj.optInt("durationMin", 5),
                    prescription = obj.optString("prescription", ""),
                    formCue = obj.optString("formCue", ""),
                    easierOption = obj.optString("easierOption", "")
                )
            }
            if (blocks.isEmpty()) return null
            AiDailyWorkoutPlan(
                dateKey = json.optString("dateKey", ""),
                title = json.optString("title", "Daily Workout Plan"),
                subtitle = json.optString("subtitle", ""),
                primaryCategory = json.optString("primaryCategory", "fitness"),
                intensityLevel = json.optString("intensityLevel", "MODERATE"),
                totalMinutes = json.optInt("totalMinutes", 20),
                xpReward = json.optInt("xpReward", 60),
                adaptationReason = json.optString("adaptationReason", ""),
                recoveryNote = json.optString("recoveryNote", ""),
                blocks = blocks
            )
        } catch (e: Exception) {
            Log.w(OFFLINE_TAG, "Failed to decode cached AI daily workout plan: ${e.message}")
            null
        }
    }
}

