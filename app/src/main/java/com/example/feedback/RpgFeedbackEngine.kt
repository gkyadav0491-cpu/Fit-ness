package com.example.feedback

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Distinct RPG sensory interaction events pairing refined subtle haptic feedback
 * with studio-synthesized musical sound effects.
 */
enum class RpgFeedbackEvent {
    /** Ultra-light crisp UI click & micro-tick for buttons, tabs, and chips. */
    SUBTLE_TAP,
    /** Warm rising flame shimmer & soft double pulse for daily energy check-ins. */
    DAILY_CHECK_IN,
    /** Sparkling crystalline RPG triad & ascending tap for claiming daily quests. */
    QUEST_COMPLETE,
    /** Triumphant warm chord fanfare & 3-beat victory haptic for finishing workouts. */
    WORKOUT_COMPLETE,
    /** Ethereal anime aura power-up resonance & smooth swell for activating a World. */
    WORLD_ACTIVATE,
    /** Epic bottom-to-top rising arrow sweep + ascending arpeggio & crescendo haptic. */
    LEVEL_UP
}

/**
 * Pure Kotlin harmonic PCM synthesizer (44.1 kHz, 16-bit mono) generating crisp,
 * musical, zero-latency anime-RPG sound effects without external audio files.
 */
object RpgSoundSynthesizer {
    const val SAMPLE_RATE = 44_100
    private val pcmCache = ConcurrentHashMap<RpgFeedbackEvent, ShortArray>()

    fun samplesFor(event: RpgFeedbackEvent): ShortArray =
        pcmCache.getOrPut(event) { synthesize(event) }

    fun synthesize(event: RpgFeedbackEvent): ShortArray = when (event) {
        RpgFeedbackEvent.SUBTLE_TAP -> buildSubtleTap()
        RpgFeedbackEvent.DAILY_CHECK_IN -> buildDailyCheckIn()
        RpgFeedbackEvent.QUEST_COMPLETE -> buildQuestComplete()
        RpgFeedbackEvent.WORKOUT_COMPLETE -> buildWorkoutComplete()
        RpgFeedbackEvent.WORLD_ACTIVATE -> buildWorldActivate()
        RpgFeedbackEvent.LEVEL_UP -> buildLevelUp()
    }

    private fun buildSubtleTap(): ShortArray {
        val dur = 0.036
        val buf = DoubleArray((SAMPLE_RATE * dur).toInt())
        // Soft glass-wood percussive click gliding cleanly downward
        addGlideTone(buf, startSec = 0.0, durSec = 0.032, startHz = 960.0, endHz = 540.0, amp = 0.20)
        addTone(buf, startSec = 0.0, durSec = 0.022, freqHz = 1480.0, amp = 0.07, attackSec = 0.002, harmonic2 = 0.0, harmonic3 = 0.0)
        return normalizeToPcm16(buf, masterGain = 0.34)
    }

    private fun buildDailyCheckIn(): ShortArray {
        val dur = 0.42
        val buf = DoubleArray((SAMPLE_RATE * dur).toInt())
        // Flame whoosh + warm ascending fifth (C5 -> G5 -> C6 shimmer)
        addGlideTone(buf, startSec = 0.0, durSec = 0.14, startHz = 260.0, endHz = 620.0, amp = 0.16)
        addTone(buf, startSec = 0.02, durSec = 0.24, freqHz = 523.25, amp = 0.34, attackSec = 0.01, harmonic2 = 0.28, harmonic3 = 0.10)
        addTone(buf, startSec = 0.11, durSec = 0.30, freqHz = 783.99, amp = 0.36, attackSec = 0.01, harmonic2 = 0.30, harmonic3 = 0.14)
        addTone(buf, startSec = 0.19, durSec = 0.22, freqHz = 1046.50, amp = 0.22, attackSec = 0.01, harmonic2 = 0.18, harmonic3 = 0.08)
        return normalizeToPcm16(buf, masterGain = 0.56)
    }

    private fun buildQuestComplete(): ShortArray {
        val dur = 0.56
        val buf = DoubleArray((SAMPLE_RATE * dur).toInt())
        // Bright anime RPG crystal triad (E5 -> G#5 -> B5 -> E6)
        addTone(buf, startSec = 0.00, durSec = 0.16, freqHz = 659.25, amp = 0.34, attackSec = 0.006, harmonic2 = 0.30, harmonic3 = 0.16)
        addTone(buf, startSec = 0.07, durSec = 0.18, freqHz = 830.61, amp = 0.34, attackSec = 0.006, harmonic2 = 0.28, harmonic3 = 0.16)
        addTone(buf, startSec = 0.14, durSec = 0.22, freqHz = 987.77, amp = 0.36, attackSec = 0.006, harmonic2 = 0.26, harmonic3 = 0.18)
        addTone(buf, startSec = 0.21, durSec = 0.34, freqHz = 1318.51, amp = 0.40, attackSec = 0.008, harmonic2 = 0.25, harmonic3 = 0.14)
        return normalizeToPcm16(buf, masterGain = 0.62)
    }

    private fun buildWorkoutComplete(): ShortArray {
        val dur = 0.88
        val buf = DoubleArray((SAMPLE_RATE * dur).toInt())
        // Warm sub-bass pulse + heroic major victory fanfare (C5 -> E5 -> G5 -> C6 chord)
        addTone(buf, startSec = 0.00, durSec = 0.24, freqHz = 130.81, amp = 0.28, attackSec = 0.01, harmonic2 = 0.12, harmonic3 = 0.0)
        addTone(buf, startSec = 0.00, durSec = 0.20, freqHz = 523.25, amp = 0.32, attackSec = 0.008, harmonic2 = 0.32, harmonic3 = 0.14)
        addTone(buf, startSec = 0.10, durSec = 0.22, freqHz = 659.25, amp = 0.34, attackSec = 0.008, harmonic2 = 0.32, harmonic3 = 0.14)
        addTone(buf, startSec = 0.20, durSec = 0.24, freqHz = 783.99, amp = 0.36, attackSec = 0.008, harmonic2 = 0.30, harmonic3 = 0.16)
        // Radiant final victory chord (C5 + G5 + C6 + E6)
        addTone(buf, startSec = 0.30, durSec = 0.56, freqHz = 523.25, amp = 0.26, attackSec = 0.012, harmonic2 = 0.20, harmonic3 = 0.08)
        addTone(buf, startSec = 0.30, durSec = 0.56, freqHz = 783.99, amp = 0.24, attackSec = 0.012, harmonic2 = 0.18, harmonic3 = 0.08)
        addTone(buf, startSec = 0.30, durSec = 0.56, freqHz = 1046.50, amp = 0.34, attackSec = 0.012, harmonic2 = 0.24, harmonic3 = 0.12)
        addTone(buf, startSec = 0.34, durSec = 0.52, freqHz = 1318.51, amp = 0.22, attackSec = 0.015, harmonic2 = 0.16, harmonic3 = 0.06)
        return normalizeToPcm16(buf, masterGain = 0.68)
    }

    private fun buildWorldActivate(): ShortArray {
        val dur = 0.68
        val buf = DoubleArray((SAMPLE_RATE * dur).toInt())
        // Anime aura power-up glide + shimmering suspended chord (D5 + A5 + E6)
        addGlideTone(buf, startSec = 0.00, durSec = 0.26, startHz = 146.83, endHz = 587.33, amp = 0.30)
        addTone(buf, startSec = 0.14, durSec = 0.50, freqHz = 293.66, amp = 0.24, attackSec = 0.02, harmonic2 = 0.25, harmonic3 = 0.12)
        addTone(buf, startSec = 0.18, durSec = 0.48, freqHz = 587.33, amp = 0.30, attackSec = 0.02, harmonic2 = 0.28, harmonic3 = 0.16)
        addTone(buf, startSec = 0.22, durSec = 0.44, freqHz = 880.00, amp = 0.28, attackSec = 0.02, harmonic2 = 0.24, harmonic3 = 0.14)
        addTone(buf, startSec = 0.26, durSec = 0.40, freqHz = 1318.51, amp = 0.20, attackSec = 0.02, harmonic2 = 0.18, harmonic3 = 0.10)
        return normalizeToPcm16(buf, masterGain = 0.64)
    }

    private fun buildLevelUp(): ShortArray {
        val dur = 1.18
        val buf = DoubleArray((SAMPLE_RATE * dur).toInt())
        // 1) Upward arrow wind-launch sweep (bottom-to-top motion cue)
        addGlideTone(buf, startSec = 0.00, durSec = 0.34, startHz = 220.0, endHz = 1174.66, amp = 0.24)
        addTone(buf, startSec = 0.00, durSec = 0.36, freqHz = 130.81, amp = 0.26, attackSec = 0.015, harmonic2 = 0.15, harmonic3 = 0.0)

        // 2) Fast ascending anime-RPG arpeggio (C5 -> D5 -> E5 -> G5 -> C6)
        val notes = listOf(
            0.06 to 523.25,
            0.14 to 587.33,
            0.22 to 659.25,
            0.30 to 783.99,
            0.38 to 1046.50
        )
        notes.forEach { (start, hz) ->
            addTone(buf, startSec = start, durSec = 0.22, freqHz = hz, amp = 0.32, attackSec = 0.006, harmonic2 = 0.32, harmonic3 = 0.18)
        }

        // 3) Apex radiant rank-up shimmer chord (C5 + G5 + C6 + E6 + G6)
        addTone(buf, startSec = 0.46, durSec = 0.70, freqHz = 523.25, amp = 0.22, attackSec = 0.012, harmonic2 = 0.18, harmonic3 = 0.08)
        addTone(buf, startSec = 0.46, durSec = 0.70, freqHz = 783.99, amp = 0.24, attackSec = 0.012, harmonic2 = 0.20, harmonic3 = 0.10)
        addTone(buf, startSec = 0.46, durSec = 0.70, freqHz = 1046.50, amp = 0.32, attackSec = 0.012, harmonic2 = 0.24, harmonic3 = 0.14)
        addTone(buf, startSec = 0.50, durSec = 0.66, freqHz = 1318.51, amp = 0.26, attackSec = 0.015, harmonic2 = 0.20, harmonic3 = 0.10)
        addTone(buf, startSec = 0.54, durSec = 0.62, freqHz = 1567.98, amp = 0.22, attackSec = 0.015, harmonic2 = 0.16, harmonic3 = 0.08)

        return normalizeToPcm16(buf, masterGain = 0.72)
    }

    private fun addTone(
        buffer: DoubleArray,
        startSec: Double,
        durSec: Double,
        freqHz: Double,
        amp: Double,
        attackSec: Double = 0.008,
        harmonic2: Double = 0.25,
        harmonic3: Double = 0.10
    ) {
        val startIdx = (startSec * SAMPLE_RATE).toInt().coerceAtLeast(0)
        val count = (durSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val endIdx = (startIdx + count).coerceAtMost(buffer.size)
        val twoPi = 2.0 * PI
        for (i in startIdx until endIdx) {
            val t = (i - startIdx).toDouble() / SAMPLE_RATE
            val progress = t / durSec
            val attack = if (attackSec > 0.0) (t / attackSec).coerceIn(0.0, 1.0) else 1.0
            val decay = exp(-4.2 * progress)
            val tailFade = if (progress > 0.85) ((1.0 - progress) / 0.15).coerceIn(0.0, 1.0) else 1.0
            val env = attack * decay * tailFade
            val fundamental = sin(twoPi * freqHz * t)
            val h2 = if (harmonic2 > 0.0) harmonic2 * sin(twoPi * freqHz * 2.0 * t) else 0.0
            val h3 = if (harmonic3 > 0.0) harmonic3 * sin(twoPi * freqHz * 3.0 * t) else 0.0
            buffer[i] += amp * env * (fundamental + h2 + h3)
        }
    }

    private fun addGlideTone(
        buffer: DoubleArray,
        startSec: Double,
        durSec: Double,
        startHz: Double,
        endHz: Double,
        amp: Double
    ) {
        val startIdx = (startSec * SAMPLE_RATE).toInt().coerceAtLeast(0)
        val count = (durSec * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val endIdx = (startIdx + count).coerceAtMost(buffer.size)
        val twoPi = 2.0 * PI
        var phase = 0.0
        for (i in startIdx until endIdx) {
            val t = (i - startIdx).toDouble() / SAMPLE_RATE
            val p = (t / durSec).coerceIn(0.0, 1.0)
            val hz = startHz + (endHz - startHz) * (p * p)
            phase += twoPi * hz / SAMPLE_RATE
            val attack = (p / 0.15).coerceIn(0.0, 1.0)
            val release = ((1.0 - p) / 0.35).coerceIn(0.0, 1.0)
            val env = attack * release
            buffer[i] += amp * env * (sin(phase) + 0.25 * sin(phase * 2.0))
        }
    }

    private fun normalizeToPcm16(buffer: DoubleArray, masterGain: Double): ShortArray {
        var peak = 0.001
        for (sample in buffer) {
            val abs = kotlin.math.abs(sample)
            if (abs > peak) peak = abs
        }
        val scale = (masterGain / peak).coerceAtMost(1.0)
        val out = ShortArray(buffer.size)
        for (i in buffer.indices) {
            val shaped = tanh(buffer[i] * scale * 1.15)
            out[i] = (shaped * Short.MAX_VALUE * 0.92).roundToInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                .toShort()
        }
        return out
    }
}

/**
 * Unified tactile haptic + synthesized RPG sound feedback controller for FIT NESS.
 * Persists independent Haptics and Sound Effects user toggles in SharedPreferences
 * and gracefully respects system ringer/vibrate hardware capabilities.
 */
object RpgFeedbackManager {
    private const val PREFS_NAME = "fit_ness_sensory_prefs"
    private const val KEY_HAPTICS_ENABLED = "haptics_enabled"
    private const val KEY_SOUND_EFFECTS_ENABLED = "sound_effects_enabled"

    private val audioExecutor = Executors.newSingleThreadExecutor { runnable ->
        Thread(runnable, "fit-ness-rpg-sfx").apply { isDaemon = true }
    }

    fun isHapticsEnabled(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_HAPTICS_ENABLED, true)

    fun setHapticsEnabled(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_HAPTICS_ENABLED, enabled)
            .apply()
    }

    fun isSoundEffectsEnabled(context: Context): Boolean =
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SOUND_EFFECTS_ENABLED, true)

    fun setSoundEffectsEnabled(context: Context, enabled: Boolean) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SOUND_EFFECTS_ENABLED, enabled)
            .apply()
    }

    /**
     * Triggers the paired subtle haptic pattern and premium RPG sound effect for [event],
     * respecting both independent user preferences and system silent mode.
     */
    fun trigger(context: Context, event: RpgFeedbackEvent) {
        val appCtx = context.applicationContext
        if (isHapticsEnabled(appCtx)) {
            playHapticInternal(appCtx, event)
        }
        if (isSoundEffectsEnabled(appCtx)) {
            playSoundInternal(appCtx, event, bypassSilentCheck = false)
        }
    }

    /** Plays only the subtle haptic pattern (respects the Haptics toggle). */
    fun triggerHapticOnly(context: Context, event: RpgFeedbackEvent) {
        val appCtx = context.applicationContext
        if (isHapticsEnabled(appCtx)) {
            playHapticInternal(appCtx, event)
        }
    }

    /** Auditions both haptic and sound for Settings preview buttons. */
    fun preview(context: Context, event: RpgFeedbackEvent) {
        val appCtx = context.applicationContext
        if (isHapticsEnabled(appCtx)) {
            playHapticInternal(appCtx, event)
        }
        if (isSoundEffectsEnabled(appCtx)) {
            playSoundInternal(appCtx, event, bypassSilentCheck = true)
        }
    }

    private fun resolveVibrator(context: Context): Vibrator? {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun playHapticInternal(context: Context, event: RpgFeedbackEvent) {
        val vibrator = resolveVibrator(context) ?: return
        if (!vibrator.hasVibrator()) return
        try {
            if (event == RpgFeedbackEvent.SUBTLE_TAP && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                vibrator.vibrate(VibrationEffect.createPredefined(VibrationEffect.EFFECT_TICK))
                return
            }

            val (timings, amplitudes) = hapticPatternFor(event)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = if (vibrator.hasAmplitudeControl()) {
                    VibrationEffect.createWaveform(timings, amplitudes, -1)
                } else {
                    VibrationEffect.createWaveform(timings, -1)
                }
                vibrator.vibrate(effect)
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(timings, -1)
            }
        } catch (_: Exception) {
            // Gracefully ignore on devices without vibration hardware or restricted profiles
        }
    }

    /**
     * Pure deterministic haptic waveform timings (ms) and subtle amplitudes (0..255).
     */
    fun hapticPatternFor(event: RpgFeedbackEvent): Pair<LongArray, IntArray> = when (event) {
        RpgFeedbackEvent.SUBTLE_TAP ->
            longArrayOf(0L, 10L) to intArrayOf(0, 52)
        RpgFeedbackEvent.DAILY_CHECK_IN ->
            longArrayOf(0L, 14L, 42L, 22L) to intArrayOf(0, 82, 0, 128)
        RpgFeedbackEvent.QUEST_COMPLETE ->
            longArrayOf(0L, 16L, 44L, 28L) to intArrayOf(0, 96, 0, 155)
        RpgFeedbackEvent.WORKOUT_COMPLETE ->
            longArrayOf(0L, 20L, 52L, 26L, 58L, 46L) to intArrayOf(0, 105, 0, 155, 0, 210)
        RpgFeedbackEvent.WORLD_ACTIVATE ->
            longArrayOf(0L, 26L, 48L, 38L) to intArrayOf(0, 120, 0, 185)
        RpgFeedbackEvent.LEVEL_UP ->
            longArrayOf(0L, 16L, 42L, 22L, 44L, 30L, 52L, 64L) to intArrayOf(0, 84, 0, 132, 0, 184, 0, 238)
    }

    private fun playSoundInternal(
        context: Context,
        event: RpgFeedbackEvent,
        bypassSilentCheck: Boolean
    ) {
        if (!bypassSilentCheck) {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            if (audioManager != null && audioManager.ringerMode != AudioManager.RINGER_MODE_NORMAL) {
                return
            }
        }

        audioExecutor.execute {
            var track: AudioTrack? = null
            try {
                val samples = RpgSoundSynthesizer.samplesFor(event)
                val byteSize = samples.size * 2
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(RpgSoundSynthesizer.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(samples, 0, samples.size)
                track.play()
                val sleepMs = ((samples.size * 1000L) / RpgSoundSynthesizer.SAMPLE_RATE) + 45L
                Thread.sleep(sleepMs)
            } catch (_: Exception) {
                // Gracefully skip if audio output is unavailable in headless/test environments
            } finally {
                try {
                    track?.stop()
                } catch (_: Exception) {
                }
                try {
                    track?.release()
                } catch (_: Exception) {
                }
            }
        }
    }
}
