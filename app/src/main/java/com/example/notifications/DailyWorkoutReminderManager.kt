package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AuthSessionStore
import com.example.ui.theme.templateVisualThemeFor
import java.util.Calendar
import java.util.Locale

data class DailyReminderConfig(
    val enabled: Boolean = false,
    val hourOfDay: Int = 7,
    val minute: Int = 30,
    val workoutReminder: Boolean = true,
    val yogaReminder: Boolean = true,
    val challengeReminder: Boolean = true,
    val streakReminder: Boolean = true,
    val onboardingPromptCompleted: Boolean = false
) {
    fun formattedTime(): String {
        val amPm = if (hourOfDay >= 12) "PM" else "AM"
        val h12 = when {
            hourOfDay == 0 -> 12
            hourOfDay > 12 -> hourOfDay - 12
            else -> hourOfDay
        }
        return String.format(Locale.US, "%02d:%02d %s", h12, minute, amPm)
    }

    fun activeCategoriesSummary(): String {
        val list = buildList {
            if (workoutReminder) add("Workouts")
            if (yogaReminder) add("Yoga")
            if (challengeReminder) add("Daily Challenges")
            if (streakReminder) add("Streak")
        }
        return if (list.isEmpty()) "All reminder types paused" else list.joinToString(" • ")
    }
}

object DailyWorkoutReminderManager {
    const val CHANNEL_ID = "fit_ness_daily_reminders"
    private const val CHANNEL_NAME = "Daily Workout Reminders"
    private const val CHANNEL_DESC = "Optional, encouraging daily workout, yoga, challenge, and streak reminders from FIT NESS."
    private const val PREFS_NAME = "fit_ness_reminder_prefs"
    private const val KEY_ENABLED = "reminder_enabled"
    private const val KEY_HOUR = "reminder_hour"
    private const val KEY_MINUTE = "reminder_minute"
    private const val KEY_WORKOUT = "reminder_cat_workout"
    private const val KEY_YOGA = "reminder_cat_yoga"
    private const val KEY_CHALLENGE = "reminder_cat_challenge"
    private const val KEY_STREAK = "reminder_cat_streak"
    private const val KEY_ONBOARDING_DONE = "reminder_onboarding_done"
    private const val REQUEST_CODE_ALARM = 4201
    private const val NOTIFICATION_ID = 4202

    val presetTimes: List<Pair<Int, Int>> = listOf(
        6 to 30,
        7 to 30,
        9 to 0,
        17 to 30,
        19 to 30,
        21 to 0
    )

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadConfig(context: Context): DailyReminderConfig {
        val p = prefs(context)
        return DailyReminderConfig(
            enabled = p.getBoolean(KEY_ENABLED, false),
            hourOfDay = p.getInt(KEY_HOUR, 7).coerceIn(0, 23),
            minute = p.getInt(KEY_MINUTE, 30).coerceIn(0, 59),
            workoutReminder = p.getBoolean(KEY_WORKOUT, true),
            yogaReminder = p.getBoolean(KEY_YOGA, true),
            challengeReminder = p.getBoolean(KEY_CHALLENGE, true),
            streakReminder = p.getBoolean(KEY_STREAK, true),
            onboardingPromptCompleted = p.getBoolean(KEY_ONBOARDING_DONE, false)
        )
    }

    fun isOnboardingPromptCompleted(context: Context): Boolean =
        prefs(context).getBoolean(KEY_ONBOARDING_DONE, false)

    fun markOnboardingPromptCompleted(context: Context) {
        prefs(context).edit()
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .apply()
    }

    fun updateCategoryPreferences(
        context: Context,
        workoutReminder: Boolean? = null,
        yogaReminder: Boolean? = null,
        challengeReminder: Boolean? = null,
        streakReminder: Boolean? = null
    ): DailyReminderConfig {
        val editor = prefs(context).edit()
        workoutReminder?.let { editor.putBoolean(KEY_WORKOUT, it) }
        yogaReminder?.let { editor.putBoolean(KEY_YOGA, it) }
        challengeReminder?.let { editor.putBoolean(KEY_CHALLENGE, it) }
        streakReminder?.let { editor.putBoolean(KEY_STREAK, it) }
        editor.apply()
        return loadConfig(context)
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    CHANNEL_NAME,
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = CHANNEL_DESC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun computeNextTriggerMillis(
        hourOfDay: Int,
        minute: Int,
        nowMillis: Long = System.currentTimeMillis()
    ): Long {
        val safeHour = hourOfDay.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, safeHour)
            set(Calendar.MINUTE, safeMin)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (cal.timeInMillis <= nowMillis) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    fun scheduleDailyReminder(context: Context, hourOfDay: Int, minute: Int): DailyReminderConfig {
        val safeHour = hourOfDay.coerceIn(0, 23)
        val safeMin = minute.coerceIn(0, 59)
        prefs(context).edit()
            .putBoolean(KEY_ENABLED, true)
            .putInt(KEY_HOUR, safeHour)
            .putInt(KEY_MINUTE, safeMin)
            .putBoolean(KEY_ONBOARDING_DONE, true)
            .apply()

        ensureChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        if (alarmManager != null) {
            val triggerAt = computeNextTriggerMillis(safeHour, safeMin)
            val pendingIntent = buildAlarmPendingIntent(context)
            alarmManager.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                triggerAt,
                AlarmManager.INTERVAL_DAY,
                pendingIntent
            )
        }
        return loadConfig(context)
    }

    fun cancelDailyReminder(context: Context): DailyReminderConfig {
        prefs(context).edit()
            .putBoolean(KEY_ENABLED, false)
            .apply()
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.cancel(buildAlarmPendingIntent(context))
        return loadConfig(context)
    }

    fun canPostNotifications(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun showWorkoutReminderNotification(context: Context, isTest: Boolean = false): Boolean {
        if (!canPostNotifications(context)) return false
        ensureChannel(context)

        val config = loadConfig(context)
        val saved = AuthSessionStore.loadSession(context)
        val theme = templateVisualThemeFor(saved?.activeTemplateId ?: "jinwoo_protocol")
        val athleteName = saved?.displayName?.takeIf { it.isNotBlank() } ?: "Athlete"

        val focusLabel = buildList {
            if (config.workoutReminder) add("workout")
            if (config.yogaReminder) add("yoga flow")
            if (config.challengeReminder) add("daily challenge")
            if (config.streakReminder) add("streak flame")
        }.joinToString(", ").ifBlank { "training session" }

        val title = if (isTest) {
            "FIT NESS Reminders Active • ${theme.heroName}"
        } else {
            "Time for Your ${theme.missionLabel}, $athleteName!"
        }
        val body = if (isTest) {
            "Daily reminder scheduled for ${config.formattedTime()} (${config.activeCategoriesSummary()})."
        } else {
            "Step into ${theme.worldTitle} for your $focusLabel and earn XP at your own pace."
        }

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            REQUEST_CODE_ALARM + 1,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        return runCatching {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }

    private fun buildAlarmPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context.applicationContext, DailyWorkoutReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            context.applicationContext,
            REQUEST_CODE_ALARM,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}

class DailyWorkoutReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val config = DailyWorkoutReminderManager.loadConfig(context)
        if (config.enabled) {
            DailyWorkoutReminderManager.showWorkoutReminderNotification(context, isTest = false)
        }
    }
}
