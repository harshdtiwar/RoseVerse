package com.example.ui.theme

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioManager
import android.media.AudioTrack
import android.util.Log
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

@Immutable
data class MotionSettings(
    val reducedMotion: Boolean = false,
    val soundEnabled: Boolean = true,
    val uiSoundsEnabled: Boolean = true,
    val notificationSoundsEnabled: Boolean = true,
    val celebrationSoundsEnabled: Boolean = true,
    val uiVolume: Float = 0.8f,
    val notificationVolume: Float = 0.85f,
    val celebrationVolume: Float = 0.9f
)

val LocalMotionSettings = compositionLocalOf { MotionSettings() }

private enum class SfxCategory { UI, NOTIFICATION, CELEBRATION }

/**
 * Studio-grade, ultra-lightweight RoseVerse Cute Audio Engine:
 * - Zero MP3 bloat, zero extra permissions.
 * - Pre-caches synthesized PCM waveforms in memory (zero CPU spike on repeated taps).
 * - Cooldown-gated & voice-capped (max 3 overlapping tracks) so sound is never noisy.
 * - Respects Master toggle, category toggles, per-category volume sliders, and device silent/vibrate mode.
 * - Never autoplays on app launch; all failures are safely isolated so audio never blocks UI.
 */
object RoseVerseSfx {
    private const val SAMPLE_RATE = 22050
    private const val MAX_VOICES = 6

    private val sfxScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val pcmCache = ConcurrentHashMap<String, ShortArray>()
    private val lastPlayedMs = ConcurrentHashMap<String, Long>()
    private val activeVoices = AtomicInteger(0)

    @Volatile private var audioManager: AudioManager? = null
    @Volatile private var settings: MotionSettings = MotionSettings()

    fun init(context: Context) {
        if (audioManager == null) {
            audioManager = context.applicationContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        }
    }

    fun updateSettings(newSettings: MotionSettings) {
        settings = newSettings
    }

    private fun isRingerSilent(): Boolean {
        val am = audioManager ?: return false
        return try {
            am.ringerMode != AudioManager.RINGER_MODE_NORMAL
        } catch (_: Exception) {
            false
        }
    }

    private fun volumeFor(category: SfxCategory, enabledFlag: Boolean): Float {
        val s = settings
        if (!enabledFlag || !s.soundEnabled || isRingerSilent()) return 0f
        return when (category) {
            SfxCategory.UI -> if (s.uiSoundsEnabled) s.uiVolume.coerceIn(0f, 1f) else 0f
            SfxCategory.NOTIFICATION -> if (s.notificationSoundsEnabled) s.notificationVolume.coerceIn(0f, 1f) else 0f
            SfxCategory.CELEBRATION -> if (s.celebrationSoundsEnabled) s.celebrationVolume.coerceIn(0f, 1f) else 0f
        }
    }

    private fun shouldThrottle(id: String, cooldownMs: Long): Boolean {
        val now = System.currentTimeMillis()
        val prev = lastPlayedMs[id] ?: 0L
        if (now - prev < cooldownMs) return true
        lastPlayedMs[id] = now
        return false
    }

    private fun synthesizeNotes(notes: List<Triple<Double, Int, Double>>): ShortArray {
        val totalSamples = notes.sumOf { (it.second / 1000.0 * SAMPLE_RATE).toInt() }.coerceAtLeast(1)
        val buffer = ShortArray(totalSamples)
        var cursor = 0
        for ((freqHz, durationMs, harmonics) in notes) {
            val count = (durationMs / 1000.0 * SAMPLE_RATE).toInt()
            val attack = (count * 0.08).toInt().coerceIn(36, 160)
            for (i in 0 until count) {
                val t = i.toDouble() / SAMPLE_RATE
                val env = if (i < attack) i.toDouble() / attack else exp(-6.0 * (t / (durationMs / 1000.0)))
                val wave = sin(2.0 * PI * freqHz * t) * (1.0 - harmonics) +
                    sin(4.0 * PI * freqHz * t) * (harmonics * 0.55) +
                    sin(6.0 * PI * freqHz * t) * (harmonics * 0.22)
                if (cursor + i < buffer.size) {
                    buffer[cursor + i] = (wave * env * 0.30 * Short.MAX_VALUE)
                        .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
            }
            cursor += count
        }
        return buffer
    }

    private fun synthesizeSweep(startHz: Double, endHz: Double, durationMs: Int): ShortArray {
        val count = (durationMs / 1000.0 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val frac = i.toDouble() / count
            val freq = startHz + (endHz - startHz) * frac
            phase += 2.0 * PI * freq / SAMPLE_RATE
            val env = sin(frac * PI)
            buffer[i] = (sin(phase) * env * 0.22 * Short.MAX_VALUE)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun synthesizeChord(freqs: List<Double>, durationMs: Int): ShortArray {
        val count = (durationMs / 1000.0 * SAMPLE_RATE).toInt().coerceAtLeast(1)
        val buffer = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / SAMPLE_RATE
            val env = if (i < 180) i / 180.0 else exp(-3.5 * (t / (durationMs / 1000.0)))
            var sum = 0.0
            for (f in freqs) {
                sum += sin(2.0 * PI * f * t) * 0.8 + sin(4.0 * PI * f * t) * 0.16
            }
            val norm = (sum / freqs.size.coerceAtLeast(1)) * env * 0.26 * Short.MAX_VALUE
            buffer[i] = norm.toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buffer
    }

    private fun playCached(
        id: String,
        category: SfxCategory,
        enabledFlag: Boolean,
        cooldownMs: Long,
        gain: Float = 1f,
        builder: () -> ShortArray
    ) {
        val catVol = volumeFor(category, enabledFlag)
        if (catVol <= 0.01f) return
        if (shouldThrottle(id, cooldownMs)) return
        if (activeVoices.get() >= MAX_VOICES) return

        sfxScope.launch {
            activeVoices.incrementAndGet()
            var track: AudioTrack? = null
            try {
                val basePcm = pcmCache.getOrPut(id, builder)
                val finalVol = (catVol * gain).coerceIn(0f, 1f)
                track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(basePcm.size * 2)
                    .build()
                track.write(basePcm, 0, basePcm.size)
                track.setVolume(finalVol)
                track.play()
                val sleepMs = (basePcm.size * 1000L / SAMPLE_RATE) + 45L
                delay(sleepMs)
            } catch (e: Exception) {
                Log.d("RoseVerseSfx", "Audio skipped [$id]: ${e.message}")
            } finally {
                try {
                    track?.stop()
                    track?.release()
                } catch (_: Exception) {}
                activeVoices.decrementAndGet()
            }
        }
    }

    // ---- 1. UI INTERACTION SFX ----
    /** Soft bubbly pop for buttons */
    fun tap(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("ui_tap", SfxCategory.UI, soundEnabled, 55L, 0.85f) {
            synthesizeNotes(listOf(Triple(620.0, 42, 0.22)))
        }
    }

    fun pop(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("ui_pop", SfxCategory.UI, soundEnabled, 60L, 0.9f) {
            synthesizeNotes(listOf(Triple(523.25, 34, 0.16), Triple(783.99, 48, 0.22)))
        }
    }

    /** Gentle airy swoosh on navigation */
    fun navigate(soundEnabled: Boolean = true) {
        playCached("ui_nav", SfxCategory.UI, soundEnabled, 95L, 0.65f) {
            synthesizeSweep(360.0, 880.0, 95)
        }
    }

    fun cardOpen(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("ui_card_open", SfxCategory.UI, soundEnabled, 70L, 0.8f) {
            synthesizeSweep(440.0, 740.0, 62)
        }
    }

    fun popupClose(soundEnabled: Boolean = true) {
        playCached("ui_popup_close", SfxCategory.UI, soundEnabled, 80L, 0.65f) {
            synthesizeSweep(660.0, 340.0, 78)
        }
    }

    fun tabSwitch(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("ui_tab", SfxCategory.UI, soundEnabled, 65L, 0.72f) {
            synthesizeNotes(listOf(Triple(587.33, 40, 0.14)))
        }
    }

    fun toggle(haptic: HapticFeedback, on: Boolean, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        val id = if (on) "ui_toggle_on" else "ui_toggle_off"
        playCached(id, SfxCategory.UI, soundEnabled, 60L, 0.75f) {
            if (on) synthesizeNotes(listOf(Triple(698.46, 30, 0.18), Triple(932.33, 38, 0.22)))
            else synthesizeNotes(listOf(Triple(740.0, 30, 0.16), Triple(520.0, 38, 0.12)))
        }
    }

    fun checkbox(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("ui_check", SfxCategory.UI, soundEnabled, 55L, 0.75f) {
            synthesizeNotes(listOf(Triple(840.0, 32, 0.18)))
        }
    }

    fun dropdownOpen(soundEnabled: Boolean = true) {
        playCached("ui_dd_open", SfxCategory.UI, soundEnabled, 80L, 0.7f) {
            synthesizeSweep(410.0, 620.0, 56)
        }
    }

    fun dropdownSelect(soundEnabled: Boolean = true) {
        playCached("ui_dd_sel", SfxCategory.UI, soundEnabled, 70L, 0.75f) {
            synthesizeNotes(listOf(Triple(987.77, 38, 0.30), Triple(1318.51, 56, 0.32)))
        }
    }

    fun pullRefresh(soundEnabled: Boolean = true) {
        playCached("ui_refresh", SfxCategory.UI, soundEnabled, 180L, 0.72f) {
            synthesizeSweep(320.0, 960.0, 110)
        }
    }

    fun loadDone(soundEnabled: Boolean = true) {
        playCached("ui_loaded", SfxCategory.UI, soundEnabled, 220L, 0.65f) {
            synthesizeNotes(listOf(Triple(783.99, 48, 0.30), Triple(1046.50, 72, 0.32)))
        }
    }

    fun heart(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("ui_heart", SfxCategory.UI, soundEnabled, 110L, 0.95f) {
            synthesizeNotes(listOf(Triple(880.0, 58, 0.28), Triple(1174.66, 95, 0.34)))
        }
    }

    fun softError(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("ui_error", SfxCategory.UI, soundEnabled, 160L, 0.85f) {
            synthesizeNotes(listOf(Triple(280.0, 82, 0.12), Triple(215.0, 108, 0.10)))
        }
    }

    // ---- 2. CELEBRATION SFX ----
    fun sparkle(soundEnabled: Boolean = true) {
        playCached("cel_sparkle", SfxCategory.CELEBRATION, soundEnabled, 260L, 0.78f) {
            synthesizeNotes(
                listOf(
                    Triple(1046.50, 50, 0.35),
                    Triple(1318.51, 50, 0.35),
                    Triple(1567.98, 54, 0.38),
                    Triple(2093.00, 120, 0.40)
                )
            )
        }
    }

    fun celebrate(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("cel_fanfare", SfxCategory.CELEBRATION, soundEnabled, 450L, 1f) {
            synthesizeNotes(
                listOf(
                    Triple(523.25, 76, 0.28),
                    Triple(659.25, 76, 0.28),
                    Triple(783.99, 86, 0.30),
                    Triple(1046.50, 165, 0.35)
                )
            )
        }
        sfxScope.launch {
            delay(250L)
            playCached("cel_chord", SfxCategory.CELEBRATION, soundEnabled, 450L, 0.85f) {
                synthesizeChord(listOf(523.25, 659.25, 783.99, 1046.50), 420)
            }
        }
    }

    fun starOfTheWeek(haptic: HapticFeedback, soundEnabled: Boolean = true) = celebrate(haptic, soundEnabled)
    fun achievement(soundEnabled: Boolean = true) {
        playCached("cel_achievement", SfxCategory.CELEBRATION, soundEnabled, 350L, 0.9f) {
            synthesizeNotes(listOf(Triple(659.25, 70, 0.30), Triple(880.0, 75, 0.32), Triple(1318.51, 145, 0.35)))
        }
    }
    fun quizComplete(soundEnabled: Boolean = true) = achievement(soundEnabled)
    fun badgeEarned(soundEnabled: Boolean = true) = sparkle(soundEnabled)
    fun timeCapsule(soundEnabled: Boolean = true) {
        playCached("cel_capsule", SfxCategory.CELEBRATION, soundEnabled, 400L, 0.85f) {
            synthesizeChord(listOf(440.0, 554.37, 659.25, 880.0), 480)
        }
    }
    fun milestone(soundEnabled: Boolean = true) = sparkle(soundEnabled)

    // ---- 2B. HEAVY GAME, ARCADE, ROCKSTAR & BIRTHDAY SFX ----
    fun gameFlip(soundEnabled: Boolean = true) {
        playCached("gm_flip", SfxCategory.UI, soundEnabled, 35L, 0.85f) {
            synthesizeSweep(380.0, 920.0, 68)
        }
    }

    fun gameMatch(soundEnabled: Boolean = true) {
        playCached("gm_match", SfxCategory.CELEBRATION, soundEnabled, 80L, 0.95f) {
            synthesizeNotes(listOf(Triple(659.25, 55, 0.28), Triple(987.77, 65, 0.30), Triple(1318.51, 110, 0.35)))
        }
    }

    fun quizCorrect(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("gm_correct", SfxCategory.CELEBRATION, soundEnabled, 90L, 1f) {
            synthesizeNotes(listOf(Triple(523.25, 62, 0.28), Triple(659.25, 62, 0.30), Triple(783.99, 68, 0.32), Triple(1046.50, 140, 0.38)))
        }
    }

    fun quizWrong(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("gm_wrong", SfxCategory.UI, soundEnabled, 90L, 0.92f) {
            synthesizeNotes(listOf(Triple(311.13, 95, 0.14), Triple(246.94, 150, 0.12)))
        }
    }

    fun gameWin(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("gm_win_1", SfxCategory.CELEBRATION, soundEnabled, 300L, 1f) {
            synthesizeNotes(
                listOf(
                    Triple(523.25, 70, 0.30), Triple(659.25, 70, 0.30), Triple(783.99, 75, 0.32),
                    Triple(1046.50, 95, 0.36), Triple(1318.51, 120, 0.38), Triple(1567.98, 220, 0.40)
                )
            )
        }
        sfxScope.launch {
            delay(180L)
            playCached("gm_win_chord", SfxCategory.CELEBRATION, soundEnabled, 300L, 0.9f) {
                synthesizeChord(listOf(523.25, 659.25, 783.99, 1046.50, 1318.51), 520)
            }
        }
    }

    fun rockstarFanfare(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("cel_rockstar", SfxCategory.CELEBRATION, soundEnabled, 350L, 1f) {
            synthesizeNotes(
                listOf(
                    Triple(587.33, 65, 0.32), Triple(739.99, 65, 0.34), Triple(880.00, 75, 0.36),
                    Triple(1174.66, 110, 0.40), Triple(1479.98, 210, 0.42)
                )
            )
        }
        sfxScope.launch {
            delay(220L)
            playCached("cel_rockstar_chord", SfxCategory.CELEBRATION, soundEnabled, 350L, 0.88f) {
                synthesizeChord(listOf(587.33, 739.99, 880.00, 1174.66), 540)
            }
        }
    }

    /** Full cute synthesized Happy Birthday music-box melody! */
    fun birthdaySongBox(soundEnabled: Boolean = true) {
        playCached("cel_bday_song", SfxCategory.CELEBRATION, soundEnabled, 2500L, 0.95f) {
            synthesizeNotes(
                listOf(
                    Triple(261.63, 180, 0.30), Triple(261.63, 120, 0.30), Triple(293.66, 280, 0.32),
                    Triple(261.63, 280, 0.32), Triple(349.23, 280, 0.34), Triple(329.63, 460, 0.36),
                    Triple(261.63, 180, 0.30), Triple(261.63, 120, 0.30), Triple(293.66, 280, 0.32),
                    Triple(261.63, 280, 0.32), Triple(392.00, 280, 0.36), Triple(349.23, 460, 0.38)
                )
            )
        }
    }

    fun confettiCannon(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("fx_cannon", SfxCategory.CELEBRATION, soundEnabled, 180L, 0.95f) {
            synthesizeSweep(180.0, 1650.0, 140)
        }
        sparkle(soundEnabled)
    }

    fun fileAttach(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("ui_attach", SfxCategory.UI, soundEnabled, 60L, 0.88f) {
            synthesizeNotes(listOf(Triple(523.25, 42, 0.24), Triple(698.46, 48, 0.28), Triple(1046.50, 72, 0.32)))
        }
    }

    fun aiExplain(soundEnabled: Boolean = true) {
        playCached("ai_explain", SfxCategory.CELEBRATION, soundEnabled, 250L, 0.82f) {
            synthesizeNotes(listOf(Triple(783.99, 50, 0.34), Triple(987.77, 50, 0.36), Triple(1174.66, 60, 0.38), Triple(1567.98, 120, 0.40)))
        }
    }

    fun xpLevelUp(soundEnabled: Boolean = true) {
        playCached("gm_xp_up", SfxCategory.CELEBRATION, soundEnabled, 300L, 0.95f) {
            synthesizeNotes(listOf(Triple(440.0, 60, 0.28), Triple(554.37, 60, 0.30), Triple(659.25, 70, 0.32), Triple(880.0, 150, 0.36)))
        }
    }

    fun bubblePopHeavy(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("ui_bubble_heavy", SfxCategory.UI, soundEnabled, 40L, 0.95f) {
            synthesizeSweep(280.0, 960.0, 62)
        }
    }

    fun notifBell(soundEnabled: Boolean = true) {
        playCached("notif_bell_heavy", SfxCategory.NOTIFICATION, soundEnabled, 200L, 0.95f) {
            synthesizeNotes(listOf(Triple(1174.66, 95, 0.38), Triple(1479.98, 110, 0.40), Triple(1760.0, 180, 0.42)))
        }
    }

    // ---- 3. TEACHER SFX ----
    fun teacherPublish(soundEnabled: Boolean = true) = notifyAnnouncement(soundEnabled)
    fun tagStudent(haptic: HapticFeedback, soundEnabled: Boolean = true) = pop(haptic, soundEnabled)
    fun hashtagSelect(haptic: HapticFeedback, soundEnabled: Boolean = true) = checkbox(haptic, soundEnabled)
    fun reportPublish(soundEnabled: Boolean = true) = achievement(soundEnabled)
    fun memoryUploaded(soundEnabled: Boolean = true) = sparkle(soundEnabled)
    fun eventCreated(soundEnabled: Boolean = true) = notifyEvent(soundEnabled)

    // ---- 4. NOTIFICATION SOUNDS ----
    fun notify(soundEnabled: Boolean = true) = notifyAnnouncement(soundEnabled)

    fun notifyAnnouncement(soundEnabled: Boolean = true) {
        playCached("notif_announce", SfxCategory.NOTIFICATION, soundEnabled, 220L, 0.9f) {
            synthesizeNotes(listOf(Triple(987.77, 80, 0.34), Triple(1318.51, 130, 0.34)))
        }
    }

    fun notifyEvent(soundEnabled: Boolean = true) {
        playCached("notif_event", SfxCategory.NOTIFICATION, soundEnabled, 220L, 0.9f) {
            synthesizeNotes(listOf(Triple(880.0, 72, 0.30), Triple(1108.73, 120, 0.32)))
        }
    }

    fun notifySpotlight(soundEnabled: Boolean = true) {
        playCached("notif_spot", SfxCategory.NOTIFICATION, soundEnabled, 250L, 0.92f) {
            synthesizeNotes(listOf(Triple(1046.50, 62, 0.35), Triple(1318.51, 68, 0.35), Triple(1567.98, 120, 0.38)))
        }
    }

    fun notifyStudy(soundEnabled: Boolean = true) {
        playCached("notif_study", SfxCategory.NOTIFICATION, soundEnabled, 220L, 0.85f) {
            synthesizeNotes(listOf(Triple(659.25, 65, 0.25), Triple(987.77, 110, 0.28)))
        }
    }

    // ---- 5. GARDEN DOOR, MASCOT & SECRET CODE SFX ----
    fun doorOpen(soundEnabled: Boolean = true) {
        playCached("fx_door_open", SfxCategory.CELEBRATION, soundEnabled, 400L, 0.85f) {
            synthesizeSweep(190.0, 520.0, 260)
        }
        sfxScope.launch {
            delay(180L)
            playCached("fx_door_chime", SfxCategory.CELEBRATION, soundEnabled, 400L, 0.72f) {
                synthesizeNotes(listOf(Triple(523.25, 90, 0.30), Triple(659.25, 95, 0.32), Triple(783.99, 130, 0.34), Triple(1046.50, 200, 0.38)))
            }
        }
    }

    fun magicPortal(soundEnabled: Boolean = true) {
        playCached("fx_portal", SfxCategory.CELEBRATION, soundEnabled, 320L, 0.82f) {
            synthesizeChord(listOf(523.25, 659.25, 987.77, 1318.51), 460)
        }
    }

    fun mascotGiggle(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("fx_mascot_giggle", SfxCategory.UI, soundEnabled, 180L, 0.86f) {
            synthesizeNotes(listOf(Triple(740.0, 46, 0.28), Triple(987.77, 46, 0.30), Triple(1174.66, 78, 0.32)))
        }
    }

    fun pageFlip(soundEnabled: Boolean = true) {
        playCached("fx_page_flip", SfxCategory.UI, soundEnabled, 80L, 0.70f) {
            synthesizeSweep(520.0, 1080.0, 74)
        }
    }

    fun whisperSecret(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        playCached("fx_whisper", SfxCategory.UI, soundEnabled, 120L, 0.62f) {
            synthesizeSweep(920.0, 460.0, 115)
        }
    }

    fun secretBloom(haptic: HapticFeedback, soundEnabled: Boolean = true) {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        playCached("fx_secret_bloom", SfxCategory.CELEBRATION, soundEnabled, 260L, 0.92f) {
            synthesizeNotes(listOf(Triple(659.25, 60, 0.32), Triple(830.61, 60, 0.34), Triple(987.77, 65, 0.36), Triple(1318.51, 160, 0.40)))
        }
    }

    /** Crisp cosmic warp shimmer when diving into major RoseVerse studios */
    fun portalWarp(soundEnabled: Boolean = true) {
        playCached("fx_portal_warp_sweep", SfxCategory.UI, soundEnabled, 160L, 0.72f) {
            synthesizeSweep(280.0, 1240.0, 145)
        }
        sfxScope.launch {
            delay(55L)
            playCached("fx_portal_warp_chord", SfxCategory.CELEBRATION, soundEnabled, 160L, 0.62f) {
                synthesizeNotes(listOf(Triple(783.99, 48, 0.30), Triple(1174.66, 85, 0.34)))
            }
        }
    }

    fun crystalChime(soundEnabled: Boolean = true) {
        playCached("fx_crystal_chime", SfxCategory.UI, soundEnabled, 110L, 0.75f) {
            synthesizeNotes(listOf(Triple(1046.50, 40, 0.32), Triple(1396.91, 52, 0.34), Triple(1760.00, 96, 0.38)))
        }
    }

    fun cardSlide(soundEnabled: Boolean = true) {
        playCached("fx_card_slide", SfxCategory.UI, soundEnabled, 90L, 0.58f) {
            synthesizeSweep(420.0, 760.0, 65)
        }
    }

    // ---- 6. SETTINGS PREVIEW ----
    fun previewUi(haptic: HapticFeedback) = pop(haptic, true)
    fun previewNotification() = notifySpotlight(true)
    fun previewCelebration(haptic: HapticFeedback) = celebrate(haptic, true)
}

private data class AmbientParticle(
    val xFraction: Float,
    val yFraction: Float,
    val speed: Float,
    val size: Float,
    val drift: Float,
    val kind: Int,
    val alpha: Float,
    val colorIndex: Int,
    val phaseOffset: Float
)

/**
 * 60 FPS GPU-optimized ambient RoseVerse backdrop:
 * - Caps particles cleanly (max 12) so budget Android devices stay buttery smooth.
 * - Pre-allocates and reuses Path() objects (zero GC pressure per frame).
 * - Replaces heavy per-particle radialGradient brushes with lightweight soft circles.
 */
@Composable
fun FloatingUniverseBackdrop(
    modifier: Modifier = Modifier,
    density: Int = 12
) {
    val motion = LocalMotionSettings.current
    if (motion.reducedMotion) return
    val cappedCount = density.coerceAtMost(12)
    val extra = RoseVerseTokens.extra
    val palette = remember(extra.isDark) {
        if (extra.isDark) {
            listOf(Color(0xFFFFD86B), Color(0xFFFF82B2), Color(0xFFB59AFF), Color(0xFF75BCFA), Color(0xFF63D9AB))
        } else {
            listOf(Color(0xFFFFC233), Color(0xFFF68BB4), Color(0xFFBCA2FA), Color(0xFF83D9B5), Color(0xFF8CCBFF))
        }
    }
    val particles = remember(cappedCount) {
        val rng = Random(707)
        List(cappedCount) {
            AmbientParticle(
                xFraction = rng.nextFloat(),
                yFraction = rng.nextFloat(),
                speed = 0.04f + rng.nextFloat() * 0.08f,
                size = 5f + rng.nextFloat() * 9f,
                drift = 0.015f + rng.nextFloat() * 0.025f,
                kind = rng.nextInt(3),
                alpha = 0.20f + rng.nextFloat() * 0.30f,
                colorIndex = rng.nextInt(5),
                phaseOffset = rng.nextFloat() * 6.28f
            )
        }
    }
    val reusablePath = remember { Path() }

    val transition = rememberInfiniteTransition(label = "universe_vfx")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 16000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_drift"
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        particles.forEachIndexed { idx, p ->
            val yFrac = (p.yFraction + progress * (1f + p.speed * 2f)) % 1f
            val xWave = sin((progress * 2 * PI + p.phaseOffset)).toFloat() * p.drift
            val cx = ((p.xFraction + xWave + 1f) % 1f) * size.width
            val cy = yFrac * size.height
            val twinkle = 0.6f + 0.4f * sin((progress * 4 * PI + p.phaseOffset)).toFloat()
            val color = palette[p.colorIndex].copy(alpha = (p.alpha * twinkle).coerceIn(0.08f, 0.55f))

            when (p.kind) {
                0 -> {
                    val r = p.size * (0.85f + 0.2f * twinkle)
                    reusablePath.reset()
                    for (i in 0 until 4) {
                        val angle = i * PI / 2.0
                        val ox = cx + (cos(angle) * r).toFloat()
                        val oy = cy + (sin(angle) * r).toFloat()
                        val mid = angle + PI / 4.0
                        val ix = cx + (cos(mid) * (r * 0.30f)).toFloat()
                        val iy = cy + (sin(mid) * (r * 0.30f)).toFloat()
                        if (i == 0) reusablePath.moveTo(ox, oy) else reusablePath.lineTo(ox, oy)
                        reusablePath.lineTo(ix, iy)
                    }
                    reusablePath.close()
                    drawPath(reusablePath, color = color)
                }
                1 -> {
                    val rot = (progress * 240f + idx * 47f) % 360f
                    rotate(degrees = rot, pivot = Offset(cx, cy)) {
                        reusablePath.reset()
                        reusablePath.moveTo(cx, cy - p.size)
                        reusablePath.quadraticTo(cx + p.size * 0.9f, cy - p.size * 0.1f, cx, cy + p.size)
                        reusablePath.quadraticTo(cx - p.size * 0.9f, cy - p.size * 0.1f, cx, cy - p.size)
                        reusablePath.close()
                        drawPath(reusablePath, color = color)
                    }
                }
                else -> {
                    drawCircle(color = color.copy(alpha = color.alpha * 0.45f), radius = p.size * 1.15f, center = Offset(cx, cy))
                }
            }
        }
    }
}

/**
 * Lightweight slowly rotating golden sunbeam rays (reuses Path, low overdraw).
 */
@Composable
fun SunburstRaysOverlay(
    modifier: Modifier = Modifier,
    rayColor: Color = Color(0xFFFFD54F),
    rayCount: Int = 10
) {
    val motion = LocalMotionSettings.current
    val reusablePath = remember { Path() }
    val angle = if (motion.reducedMotion) 0f else {
        val transition = rememberInfiniteTransition(label = "sunburst_rays")
        val a by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 36000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ray_spin"
        )
        a
    }

    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val radius = maxOf(size.width, size.height) * 0.62f
        val wedgeRad = (2.0 * PI / rayCount) * 0.34
        val fill = rayColor.copy(alpha = 0.24f)
        rotate(degrees = angle, pivot = Offset(cx, cy)) {
            for (i in 0 until rayCount) {
                val base = (i * 2.0 * PI / rayCount)
                reusablePath.reset()
                reusablePath.moveTo(cx, cy)
                reusablePath.lineTo(cx + (cos(base - wedgeRad / 2) * radius).toFloat(), cy + (sin(base - wedgeRad / 2) * radius).toFloat())
                reusablePath.lineTo(cx + (cos(base + wedgeRad / 2) * radius).toFloat(), cy + (sin(base + wedgeRad / 2) * radius).toFloat())
                reusablePath.close()
                drawPath(path = reusablePath, color = fill)
            }
        }
    }
}

@Composable
fun ShootingStarOverlay(modifier: Modifier = Modifier) {
    val motion = LocalMotionSettings.current
    if (motion.reducedMotion) return
    val transition = rememberInfiniteTransition(label = "shooting_star")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shoot_t"
    )
    if (progress > 0.28f) return
    val t = progress / 0.28f
    Canvas(modifier = modifier.fillMaxSize()) {
        val sx = size.width * (0.15f + 0.85f * t)
        val sy = size.height * (0.06f + 0.50f * t)
        val tailX = sx - 96f
        val tailY = sy - 50f
        val alpha = sin(t * PI).toFloat() * 0.78f
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(Color.Transparent, Color(0xFFFFE58F).copy(alpha = alpha), Color.White.copy(alpha = alpha)),
                start = Offset(tailX, tailY),
                end = Offset(sx, sy)
            ),
            start = Offset(tailX, tailY),
            end = Offset(sx, sy),
            strokeWidth = 3f,
            cap = StrokeCap.Round
        )
        drawCircle(Color.White.copy(alpha = alpha), radius = 4f, center = Offset(sx, sy))
    }
}

/**
 * Vector-drawn Golden Laurel Wreath with reused Path objects for 60 FPS Spotlight screens.
 */
@Composable
fun GoldenLaurelWreath(
    modifier: Modifier = Modifier,
    glowColor: Color = Color(0xFFFFD54F),
    leafColor: Color = Color(0xFFFFB300),
    leafHighlight: Color = Color(0xFFFFF1A8)
) {
    val pulse = rememberBreathingScale(0.99f, 1.015f, 2400)
    val leafPath = remember { Path() }
    val crownStar = remember { Path() }

    Canvas(modifier = modifier.graphicsLayer { scaleX = pulse; scaleY = pulse }) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val ringR = minOf(size.width, size.height) * 0.41f

        drawCircle(
            color = glowColor.copy(alpha = 0.22f),
            radius = ringR * 1.24f,
            center = Offset(cx, cy)
        )

        val leafPairs = 8
        for (side in listOf(-1f, 1f)) {
            for (i in 0 until leafPairs) {
                val frac = i.toFloat() / (leafPairs - 1).coerceAtLeast(1)
                val angleDeg = 128f - frac * 112f
                val rad = Math.toRadians((if (side > 0) 90f - angleDeg else 90f + angleDeg).toDouble())
                val lx = cx + (cos(rad) * ringR * 1.08f).toFloat()
                val ly = cy + (sin(rad) * ringR * 1.08f).toFloat()
                val leafLen = ringR * (0.28f - frac * 0.06f)
                val leafW = leafLen * 0.42f
                val outerAngle = if (side > 0) -35f - frac * 25f else 35f + frac * 25f
                rotate(degrees = outerAngle, pivot = Offset(lx, ly)) {
                    leafPath.reset()
                    leafPath.moveTo(lx, ly - leafLen * 0.5f)
                    leafPath.quadraticTo(lx + leafW, ly, lx, ly + leafLen * 0.5f)
                    leafPath.quadraticTo(lx - leafW, ly, lx, ly - leafLen * 0.5f)
                    leafPath.close()
                    drawPath(leafPath, color = if (i % 2 == 0) leafHighlight else leafColor)
                    drawPath(leafPath, color = Color(0xFFD9950B), style = Stroke(width = 1.6f))
                }
            }
        }

        val starY = cy - ringR * 1.08f
        val starR = ringR * 0.21f
        crownStar.reset()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) starR else starR * 0.46f
            val a = Math.toRadians(-90.0 + i * 36.0)
            val px = cx + (cos(a) * r).toFloat()
            val py = starY + (sin(a) * r).toFloat()
            if (i == 0) crownStar.moveTo(px, py) else crownStar.lineTo(px, py)
        }
        crownStar.close()
        drawCircle(glowColor.copy(alpha = 0.45f), radius = starR * 1.25f, center = Offset(cx, starY))
        drawPath(crownStar, color = Color(0xFFFFD54F))
        drawPath(crownStar, color = Color(0xFFD9950B), style = Stroke(width = 2.2f))
    }
}

private data class ConfettiPiece(
    val angleRad: Float,
    val speed: Float,
    val colorIndex: Int,
    val size: Float,
    val spin: Float,
    val shape: Int
)

/**
 * Crisp 54-piece GPU-friendly celebration confetti burst (~650ms snappy feel!).
 */
@Composable
fun ConfettiBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {}
) {
    val motion = LocalMotionSettings.current
    if (triggerKey <= 0 || motion.reducedMotion) {
        LaunchedEffect(triggerKey) { if (triggerKey > 0) onFinished() }
        return
    }
    val colors = remember {
        listOf(GoldStar, RosePrimary, LavenderPrimary, MintAccent, SkyAccent, PeachAccent, Color(0xFFFFF3B0))
    }
    val pieces = remember(triggerKey) {
        val rng = Random(triggerKey * 97)
        List(54) {
            ConfettiPiece(
                angleRad = (rng.nextFloat() * 2f * PI).toFloat(),
                speed = 240f + rng.nextFloat() * 680f,
                colorIndex = rng.nextInt(colors.size),
                size = 8f + rng.nextFloat() * 12f,
                spin = -420f + rng.nextFloat() * 840f,
                shape = rng.nextInt(3)
            )
        }
    }
    val starPath = remember { Path() }
    val anim = remember(triggerKey) { Animatable(0f) }

    LaunchedEffect(triggerKey) {
        anim.snapTo(0f)
        anim.animateTo(1f, animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing))
        withContext(Dispatchers.Main) { onFinished() }
    }

    val t = anim.value
    if (t >= 1f) return
    val originAlpha = (1f - t * t).coerceIn(0f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val ox = size.width / 2f
        val oy = size.height * 0.36f
        if (t < 0.55f) {
            val ringT = t / 0.55f
            drawCircle(
                color = GoldStar.copy(alpha = (1f - ringT) * 0.45f),
                radius = ringT * size.width * 0.78f,
                center = Offset(ox, oy),
                style = Stroke(width = 12f * (1f - ringT) + 2f)
            )
        }
        pieces.forEach { p ->
            val dx = cos(p.angleRad) * p.speed * t
            val dy = sin(p.angleRad) * p.speed * t + 480f * t * t
            val cx = ox + dx
            val cy = oy + dy
            val c = colors[p.colorIndex].copy(alpha = originAlpha)
            rotate(degrees = p.spin * t, pivot = Offset(cx, cy)) {
                when (p.shape) {
                    0 -> drawCircle(color = c, radius = p.size * (1f - t * 0.3f), center = Offset(cx, cy))
                    1 -> {
                        val r = p.size * 1.1f
                        starPath.reset()
                        for (i in 0 until 8) {
                            val rad = if (i % 2 == 0) r else r * 0.42f
                            val a = i * PI / 4.0
                            val px = cx + (cos(a) * rad).toFloat()
                            val py = cy + (sin(a) * rad).toFloat()
                            if (i == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                        }
                        starPath.close()
                        drawPath(starPath, color = c)
                    }
                    else -> drawRoundRect(
                        color = c,
                        topLeft = Offset(cx - p.size * 0.75f, cy - p.size * 0.32f),
                        size = Size(p.size * 1.5f, p.size * 0.64f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                }
            }
        }
    }
}

/**
 * Ultra-lightweight glossy sheen pass (gentle cadence, disabled under reducedMotion).
 */
fun Modifier.shimmerSweep(
    enabled: Boolean = true,
    durationMs: Int = 3400,
    color: Color = Color.White.copy(alpha = 0.22f)
): Modifier = composed {
    val motion = LocalMotionSettings.current
    if (!enabled || motion.reducedMotion) return@composed this
    val transition = rememberInfiniteTransition(label = "gloss_sweep")
    val xFrac by transition.animateFloat(
        initialValue = -0.55f,
        targetValue = 1.55f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMs, delayMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "sweep_x"
    )
    this.drawWithContent {
        drawContent()
        if (xFrac > -0.45f && xFrac < 1.45f) {
            val w = size.width
            val h = size.height
            val band = w * 0.30f
            val startX = xFrac * w
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Transparent, color, Color.Transparent),
                    start = Offset(startX, 0f),
                    end = Offset(startX + band, h * 0.55f)
                )
            )
        }
    }
}

/**
 * Snappy GPU-only entrance reveal (180–240ms ease-out scale + alpha + slide, zero layout thrash!).
 */
@Composable
fun SpringEntrance(
    delayMillis: Int = 0,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val motion = LocalMotionSettings.current
    val scale = remember { Animatable(if (motion.reducedMotion) 1f else 0.94f) }
    val alpha = remember { Animatable(if (motion.reducedMotion) 1f else 0f) }
    val offsetY = remember { Animatable(if (motion.reducedMotion) 0f else 16f) }

    LaunchedEffect(Unit) {
        if (!motion.reducedMotion) {
            if (delayMillis > 0) delay(delayMillis.coerceAtMost(240).toLong())
            launch { alpha.animateTo(1f, tween(180, easing = FastOutSlowInEasing)) }
            launch { scale.animateTo(1f, spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMedium)) }
            launch { offsetY.animateTo(0f, tween(210, easing = FastOutSlowInEasing)) }
        }
    }
    Box(
        modifier = modifier.graphicsLayer {
            this.alpha = alpha.value
            this.scaleX = scale.value
            this.scaleY = scale.value
            this.translationY = offsetY.value
        }
    ) {
        content()
    }
}

@Composable
fun rememberMascotBob(amplitudeDp: Float = 4.5f, durationMs: Int = 2400): Float {
    val motion = LocalMotionSettings.current
    if (motion.reducedMotion) return 0f
    val transition = rememberInfiniteTransition(label = "mascot_bob")
    val bob by transition.animateFloat(
        initialValue = -amplitudeDp,
        targetValue = amplitudeDp,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bob_y"
    )
    return bob
}

@Composable
fun rememberBreathingScale(minScale: Float = 0.98f, maxScale: Float = 1.02f, durationMs: Int = 2200): Float {
    val motion = LocalMotionSettings.current
    if (motion.reducedMotion) return 1f
    val transition = rememberInfiniteTransition(label = "breathe")
    val scale by transition.animateFloat(
        initialValue = minScale,
        targetValue = maxScale,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "breathe_scale"
    )
    return scale
}

@Composable
fun rememberGentleTilt(maxDegrees: Float = 4.5f, durationMs: Int = 2000): Float {
    val motion = LocalMotionSettings.current
    if (motion.reducedMotion) return 0f
    val transition = rememberInfiniteTransition(label = "tilt")
    val deg by transition.animateFloat(
        initialValue = -maxDegrees,
        targetValue = maxDegrees,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMs, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt_deg"
    )
    return deg
}

/**
 * Cosmic opening cutscene VFX layer for the Splash screen:
 * Expanding dual shockwave portal rings, triple diagonal shooting comets, and orbiting luminous star sparks.
 */
@Composable
fun CosmicIntroVfxLayer(modifier: Modifier = Modifier) {
    val motion = LocalMotionSettings.current
    if (motion.reducedMotion) return

    val progress = remember { Animatable(0f) }
    val starPath = remember { Path() }
    val sparks = remember {
        val rng = Random(2026)
        List(18) { idx ->
            Triple(
                (idx * (2.0 * PI / 18.0)).toFloat(),
                0.28f + rng.nextFloat() * 0.42f,
                5f + rng.nextFloat() * 8f
            )
        }
    }

    LaunchedEffect(Unit) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing))
    }

    val t = progress.value
    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.44f
        val maxR = maxOf(size.width, size.height) * 0.72f

        // Expanding double portal shockwaves
        val r1 = (t * 1.15f).coerceIn(0f, 1f)
        drawCircle(
            color = Color(0xFFFFE27A).copy(alpha = (1f - r1) * 0.55f),
            radius = r1 * maxR * 0.85f,
            center = Offset(cx, cy),
            style = Stroke(width = (16f * (1f - r1)) + 2f)
        )
        val r2 = ((t - 0.14f) / 0.86f).coerceIn(0f, 1f)
        if (r2 > 0f) {
            drawCircle(
                color = Color(0xFFFF79B8).copy(alpha = (1f - r2) * 0.52f),
                radius = r2 * maxR * 0.75f,
                center = Offset(cx, cy),
                style = Stroke(width = (12f * (1f - r2)) + 2f)
            )
        }
        val r3 = ((t - 0.28f) / 0.72f).coerceIn(0f, 1f)
        if (r3 > 0f) {
            drawCircle(
                color = Color(0xFFC4ADFF).copy(alpha = (1f - r3) * 0.46f),
                radius = r3 * maxR * 0.65f,
                center = Offset(cx, cy),
                style = Stroke(width = (9f * (1f - r3)) + 1.5f)
            )
        }

        // Triple shooting comets sweeping across the sky
        val cometDefs = listOf(
            Triple(0.05f, 0.18f, Color(0xFFFFE27A)),
            Triple(0.22f, 0.34f, Color(0xFFFF95C8)),
            Triple(0.38f, 0.52f, Color(0xFF9CD4FF))
        )
        cometDefs.forEachIndexed { i, (startFrac, yFrac, col) ->
            val ct = ((t - startFrac) / 0.42f).coerceIn(0f, 1f)
            if (ct > 0f && ct < 1f) {
                val headX = size.width * (-0.1f + 1.25f * ct)
                val headY = size.height * (yFrac - 0.12f + 0.26f * ct)
                val tailX = headX - 150f - i * 18f
                val tailY = headY - 72f
                val alpha = sin(ct * PI).toFloat() * 0.9f
                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, col.copy(alpha = alpha), Color.White.copy(alpha = alpha)),
                        start = Offset(tailX, tailY),
                        end = Offset(headX, headY)
                    ),
                    start = Offset(tailX, tailY),
                    end = Offset(headX, headY),
                    strokeWidth = 4.5f,
                    cap = StrokeCap.Round
                )
                drawCircle(Color.White.copy(alpha = alpha), radius = 6f, center = Offset(headX, headY))
            }
        }

        // Radial burst of 4-point star sparks
        val burstAlpha = sin(t.coerceIn(0f, 1f) * PI).toFloat() * 0.92f
        sparks.forEach { (angle, distFrac, baseSize) ->
            val rad = distFrac * minOf(size.width, size.height) * (0.25f + t * 0.85f)
            val sx = cx + cos(angle) * rad
            val sy = cy + sin(angle) * rad
            val s = baseSize * (0.7f + 0.55f * sin(t * PI).toFloat())
            starPath.reset()
            for (k in 0 until 4) {
                val a = k * PI / 2.0 + t * 1.4
                val ox = sx + (cos(a) * s).toFloat()
                val oy = sy + (sin(a) * s).toFloat()
                val mid = a + PI / 4.0
                val ix = sx + (cos(mid) * (s * 0.28f)).toFloat()
                val iy = sy + (sin(mid) * (s * 0.28f)).toFloat()
                if (k == 0) starPath.moveTo(ox, oy) else starPath.lineTo(ox, oy)
                starPath.lineTo(ix, iy)
            }
            starPath.close()
            drawPath(starPath, color = if (distFrac > 0.5f) Color(0xFFFFE27A).copy(alpha = burstAlpha) else Color.White.copy(alpha = burstAlpha))
        }
    }
}

/**
 * Full-screen cinematic VFX cutscene overlay triggered on major milestones,
 * reveals, spotlight awards, and publishing actions.
 * Auto-finishes smoothly without blocking the user.
 */
@Composable
fun VfxCutsceneOverlay(
    triggerKey: Int,
    title: String = "RoseVerse Magic!",
    subtitle: String = "Class 7 – Rose Milestone",
    modifier: Modifier = Modifier,
    onFinished: () -> Unit = {}
) {
    val motion = LocalMotionSettings.current
    if (triggerKey <= 0 || motion.reducedMotion) {
        LaunchedEffect(triggerKey) { if (triggerKey > 0) onFinished() }
        return
    }

    val progress = remember(triggerKey) { Animatable(0f) }
    val bannerScale = remember(triggerKey) { Animatable(0.55f) }
    val rayPath = remember { Path() }
    val starPath = remember { Path() }

    val particles = remember(triggerKey) {
        val rng = Random(triggerKey * 131 + 7)
        List(22) {
            Triple(
                (rng.nextFloat() * 2f * PI).toFloat(),
                180f + rng.nextFloat() * 520f,
                7f + rng.nextFloat() * 11f
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        bannerScale.snapTo(0.55f)
        launch {
            bannerScale.animateTo(1f, spring(dampingRatio = 0.54f, stiffness = Spring.StiffnessMediumLow))
        }
        progress.animateTo(1f, animationSpec = tween(durationMillis = 1550, easing = FastOutSlowInEasing))
        withContext(Dispatchers.Main) { onFinished() }
    }

    val t = progress.value
    if (t >= 1f) return

    val fadeEnvelope = when {
        t < 0.16f -> t / 0.16f
        t > 0.72f -> ((1f - t) / 0.28f).coerceIn(0f, 1f)
        else -> 1f
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f
            val cy = size.height * 0.42f
            val maxR = maxOf(size.width, size.height) * 0.75f

            // Subtle cosmic vignette flash
            drawRect(color = Color(0xFF0E091B).copy(alpha = 0.46f * fadeEnvelope))

            // Rotating luminous starburst rays
            val rayCount = 12
            val wedge = (2.0 * PI / rayCount) * 0.28
            rotate(degrees = t * 65f, pivot = Offset(cx, cy)) {
                for (i in 0 until rayCount) {
                    val base = i * 2.0 * PI / rayCount
                    rayPath.reset()
                    rayPath.moveTo(cx, cy)
                    rayPath.lineTo(
                        cx + (cos(base - wedge / 2) * maxR).toFloat(),
                        cy + (sin(base - wedge / 2) * maxR).toFloat()
                    )
                    rayPath.lineTo(
                        cx + (cos(base + wedge / 2) * maxR).toFloat(),
                        cy + (sin(base + wedge / 2) * maxR).toFloat()
                    )
                    rayPath.close()
                    val rayCol = if (i % 2 == 0) Color(0xFFFFE27A) else Color(0xFFFF79B8)
                    drawPath(rayPath, color = rayCol.copy(alpha = 0.18f * fadeEnvelope))
                }
            }

            // Dual expanding shockwave rings
            val ring1 = (t / 0.68f).coerceIn(0f, 1f)
            drawCircle(
                color = Color(0xFFFFE27A).copy(alpha = (1f - ring1) * 0.72f),
                radius = ring1 * maxR * 0.72f,
                center = Offset(cx, cy),
                style = Stroke(width = 18f * (1f - ring1) + 2f)
            )
            val ring2 = ((t - 0.12f) / 0.72f).coerceIn(0f, 1f)
            if (ring2 > 0f) {
                drawCircle(
                    color = Color(0xFFC4ADFF).copy(alpha = (1f - ring2) * 0.65f),
                    radius = ring2 * maxR * 0.60f,
                    center = Offset(cx, cy),
                    style = Stroke(width = 12f * (1f - ring2) + 1.5f)
                )
            }

            // Two crossing shooting comet streaks
            listOf(
                Pair(0.0f, Color(0xFFFFE27A)),
                Pair(0.18f, Color(0xFF84C9FF))
            ).forEachIndexed { idx, (delayFrac, col) ->
                val ct = ((t - delayFrac) / 0.45f).coerceIn(0f, 1f)
                if (ct > 0f && ct < 1f) {
                    val sx = if (idx == 0) size.width * ct else size.width * (1f - ct)
                    val sy = size.height * (0.24f + idx * 0.34f + ct * 0.10f)
                    val tx = if (idx == 0) sx - 160f else sx + 160f
                    val ty = sy - 64f
                    val ca = sin(ct * PI).toFloat() * 0.9f
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, col.copy(alpha = ca), Color.White.copy(alpha = ca)),
                            start = Offset(tx, ty),
                            end = Offset(sx, sy)
                        ),
                        start = Offset(tx, ty),
                        end = Offset(sx, sy),
                        strokeWidth = 5f,
                        cap = StrokeCap.Round
                    )
                    drawCircle(Color.White.copy(alpha = ca), radius = 6.5f, center = Offset(sx, sy))
                }
            }

            // Exploding 4-point sparkle stars
            particles.forEachIndexed { idx, (angle, speed, sz) ->
                val px = cx + cos(angle) * speed * t
                val py = cy + sin(angle) * speed * t
                val col = when (idx % 4) {
                    0 -> Color(0xFFFFE27A)
                    1 -> Color(0xFFFF92C2)
                    2 -> Color(0xFFC4ADFF)
                    else -> Color(0xFF6EEAB9)
                }.copy(alpha = fadeEnvelope * 0.95f)
                starPath.reset()
                for (k in 0 until 4) {
                    val a = k * PI / 2.0 + t * 2.5
                    val ox = px + (cos(a) * sz).toFloat()
                    val oy = py + (sin(a) * sz).toFloat()
                    val mid = a + PI / 4.0
                    val ix = px + (cos(mid) * (sz * 0.28f)).toFloat()
                    val iy = py + (sin(mid) * (sz * 0.28f)).toFloat()
                    if (k == 0) starPath.moveTo(ox, oy) else starPath.lineTo(ox, oy)
                    starPath.lineTo(ix, iy)
                }
                starPath.close()
                drawPath(starPath, color = col)
            }
        }

        // Centerpiece glowing milestone banner
        androidx.compose.material3.Surface(
            shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
            color = Color(0xFF261A44).copy(alpha = 0.94f),
            border = androidx.compose.foundation.BorderStroke(2.5.dp, Color(0xFFFFE27A)),
            shadowElevation = 14.dp,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.Center)
                .graphicsLayer {
                    scaleX = bannerScale.value
                    scaleY = bannerScale.value
                    alpha = fadeEnvelope
                    translationY = -40f * (1f - fadeEnvelope)
                }
        ) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(horizontal = 28.dp, vertical = 18.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {
                androidx.compose.material3.Text(
                    text = title,
                    fontFamily = FredokaFontFamily,
                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    fontSize = 24.sp,
                    color = Color(0xFFFFE27A),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                Text(
                    text = subtitle,
                    fontFamily = BalooFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

private data class VideoStar(
    val xFrac: Float,
    val yFrac: Float,
    val radius: Float,
    val phase: Float,
    val driftSpeed: Float,
    val kind: Int // 0=dot, 1=4pt sparkle, 2=glow orb
)

private data class CometTrack(
    val startOffset: Float,
    val durationFrac: Float,
    val startYFrac: Float,
    val slopeY: Float,
    val reverse: Boolean,
    val color: Color,
    val tailLen: Float
)

/**
 * Live looping "Video-Style" Cosmic Animated Background for RoseVerse Dark Mode:
 * - Smoothly breathing twilight aurora nebula gradient glow (plum, rose, indigo, aqua).
 * - Deep parallax drifting starfield with twinkle cycles.
 * - Multiple staggered diagonal shooting stars / comets crossing continuously across the sky.
 * - Reuses Path() objects for zero-jank 60 FPS GPU rendering; respects reducedMotion.
 */
enum class BackdropStyle { COSMIC, BIRTHDAY, ROCKSTAR, ARCADE }

@Composable
fun CosmicVideoBackdrop(
    modifier: Modifier = Modifier,
    drawBase: Boolean = true,
    style: BackdropStyle = BackdropStyle.COSMIC
) {
    val motion = LocalMotionSettings.current
    val stars = remember {
        val rng = Random(4242)
        List(34) { idx ->
            VideoStar(
                xFrac = rng.nextFloat(),
                yFrac = rng.nextFloat(),
                radius = if (idx % 5 == 0) 4.2f + rng.nextFloat() * 3.8f else 1.6f + rng.nextFloat() * 2.2f,
                phase = rng.nextFloat() * (2f * PI).toFloat(),
                driftSpeed = 0.015f + rng.nextFloat() * 0.045f,
                kind = when {
                    idx % 7 == 0 -> 1
                    idx % 11 == 0 -> 2
                    else -> 0
                }
            )
        }
    }
    val comets = remember {
        listOf(
            CometTrack(0.02f, 0.24f, 0.12f, 0.30f, false, Color(0xFFFFE27A), 170f),
            CometTrack(0.36f, 0.22f, 0.28f, 0.26f, true, Color(0xFFFF88C4), 150f),
            CometTrack(0.68f, 0.26f, 0.08f, 0.36f, false, Color(0xFF8CD0FF), 190f)
        )
    }
    val sparklePath = remember { Path() }

    val progress = if (motion.reducedMotion) 0.25f else {
        val transition = rememberInfiniteTransition(label = "cosmic_video_bg")
        val p by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "video_loop_t"
        )
        p
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val wave = sin(progress * 2f * PI).toFloat()
        val wave2 = cos(progress * 2f * PI).toFloat()

        // Base warm rose-plum twilight sky gradient (lighter & richer than murky black, minimal aqua!)
        if (drawBase) {
            val bgColors = when (style) {
                BackdropStyle.COSMIC -> listOf(Color(0xFF281838), Color(0xFF39214D), Color(0xFF47254D), Color(0xFF241634))
                BackdropStyle.BIRTHDAY -> listOf(Color(0xFF3D1442), Color(0xFF561D52), Color(0xFF34184E), Color(0xFF231135))
                BackdropStyle.ROCKSTAR -> listOf(Color(0xFF3B2412), Color(0xFF47242A), Color(0xFF321D42), Color(0xFF221430))
                BackdropStyle.ARCADE -> listOf(Color(0xFF1F1C44), Color(0xFF312257), Color(0xFF421C4E), Color(0xFF1E173B))
            }
            drawRect(brush = Brush.verticalGradient(colors = bgColors))
        }

        val (orb1Color, orb2Color, orb3Color) = when (style) {
            BackdropStyle.COSMIC -> Triple(Color(0xFFFF88B8), Color(0xFFC096FF), Color(0xFFFFD8A2))
            BackdropStyle.BIRTHDAY -> Triple(Color(0xFFFF7CB8), Color(0xFFFFDA7C), Color(0xFFB394FF))
            BackdropStyle.ROCKSTAR -> Triple(Color(0xFFFFD25A), Color(0xFFFF8EB6), Color(0xFFBC9BFF))
            BackdropStyle.ARCADE -> Triple(Color(0xFFFF88C2), Color(0xFF9C9EFF), Color(0xFFFFD87A))
        }

        // Breathing aurora nebula glows tailored to each screen's video backdrop
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb1Color.copy(alpha = (0.22f + 0.06f * wave).coerceIn(0f, 1f)), Color.Transparent),
                center = Offset(w * (0.22f + 0.10f * wave), h * (0.20f + 0.05f * wave2)),
                radius = maxOf(w, h) * 0.58f
            ),
            center = Offset(w * (0.22f + 0.10f * wave), h * (0.20f + 0.05f * wave2)),
            radius = maxOf(w, h) * 0.58f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb2Color.copy(alpha = (0.24f - 0.05f * wave).coerceIn(0f, 1f)), Color.Transparent),
                center = Offset(w * (0.82f - 0.08f * wave2), h * (0.48f + 0.06f * wave)),
                radius = maxOf(w, h) * 0.60f
            ),
            center = Offset(w * (0.82f - 0.08f * wave2), h * (0.48f + 0.06f * wave)),
            radius = maxOf(w, h) * 0.60f
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(orb3Color.copy(alpha = (0.16f + 0.05f * wave2).coerceIn(0f, 1f)), Color.Transparent),
                center = Offset(w * (0.45f + 0.12f * wave2), h * (0.82f - 0.04f * wave)),
                radius = maxOf(w, h) * 0.50f
            ),
            center = Offset(w * (0.45f + 0.12f * wave2), h * (0.82f - 0.04f * wave)),
            radius = maxOf(w, h) * 0.50f
        )

        // Layered twinkling starfield drifting gently upward like a cosmic video loop
        stars.forEach { st ->
            val sx = ((st.xFrac + sin(progress * 2f * PI + st.phase).toFloat() * 0.015f) + 1f) % 1f * w
            val sy = ((st.yFrac - progress * st.driftSpeed * 3.5f) % 1f + 1f) % 1f * h
            val twinkle = (0.55f + 0.45f * sin(progress * 6f * PI + st.phase).toFloat()).coerceIn(0f, 1f)
            when (st.kind) {
                1 -> {
                    val r = st.radius * (0.78f + 0.34f * twinkle)
                    sparklePath.reset()
                    for (k in 0 until 4) {
                        val a = k * PI / 2.0
                        val ox = sx + (cos(a) * r).toFloat()
                        val oy = sy + (sin(a) * r).toFloat()
                        val mid = a + PI / 4.0
                        val ix = sx + (cos(mid) * (r * 0.28f)).toFloat()
                        val iy = sy + (sin(mid) * (r * 0.28f)).toFloat()
                        if (k == 0) sparklePath.moveTo(ox, oy) else sparklePath.lineTo(ox, oy)
                        sparklePath.lineTo(ix, iy)
                    }
                    sparklePath.close()
                    drawPath(sparklePath, color = Color(0xFFFFF3CC).copy(alpha = twinkle * 0.85f))
                }
                2 -> {
                    drawCircle(
                        color = Color(0xFFD5C4FF).copy(alpha = twinkle * 0.28f),
                        radius = st.radius * 1.9f,
                        center = Offset(sx, sy)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle * 0.85f),
                        radius = st.radius * 0.55f,
                        center = Offset(sx, sy)
                    )
                }
                else -> {
                    drawCircle(
                        color = Color.White.copy(alpha = twinkle * 0.70f),
                        radius = st.radius,
                        center = Offset(sx, sy)
                    )
                }
            }
        }

        // Gentle floating soft pink rose petals across every screen backdrop
        if (!motion.reducedMotion) {
            for (i in 0 until 8) {
                val py = (((i * 0.14f) + progress * (0.45f + (i % 3) * 0.15f)) % 1f) * h
                val px = (((i * 0.13f + 0.06f) + sin(progress * 2f * PI + i).toFloat() * 0.04f) % 1f) * w
                rotate(degrees = (progress * 180f + i * 45f) % 360f, pivot = Offset(px, py)) {
                    drawOval(
                        color = if (i % 2 == 0) Color(0xFFFFA5C7).copy(alpha = 0.22f) else Color(0xFFFFE2B0).copy(alpha = 0.18f),
                        topLeft = Offset(px - 9f, py - 5f),
                        size = Size(18f, 10f)
                    )
                }
            }
        }

        // Multiple continuous shooting stars / comets sweeping across the sky
        if (!motion.reducedMotion) {
            comets.forEach { c ->
                val raw = ((progress - c.startOffset) % 1f + 1f) % 1f
                if (raw < c.durationFrac) {
                    val ct = raw / c.durationFrac
                    val headX = if (c.reverse) w * (1.12f - 1.24f * ct) else w * (-0.12f + 1.24f * ct)
                    val headY = h * (c.startYFrac + c.slopeY * ct)
                    val tailX = if (c.reverse) headX + c.tailLen else headX - c.tailLen
                    val tailY = headY - (c.tailLen * 0.42f)
                    val alpha = (sin(ct * PI).toFloat() * 0.92f).coerceIn(0f, 1f)
                    drawLine(
                        brush = Brush.linearGradient(
                            colors = listOf(Color.Transparent, c.color.copy(alpha = alpha * 0.75f), Color.White.copy(alpha = alpha)),
                            start = Offset(tailX, tailY),
                            end = Offset(headX, headY)
                        ),
                        start = Offset(tailX, tailY),
                        end = Offset(headX, headY),
                        strokeWidth = 3.8f,
                        cap = StrokeCap.Round
                    )
                    // Soft comet halo + bright core
                    drawCircle(c.color.copy(alpha = alpha * 0.45f), radius = 11f, center = Offset(headX, headY))
                    drawCircle(Color.White.copy(alpha = alpha), radius = 4.2f, center = Offset(headX, headY))
                }
            }
        }
    }
}

/**
 * Snappy 520ms Portal Warp transition VFX overlay when entering major RoseVerse destinations.
 * Non-blocking and zero GC thrash (reused Path).
 */
@Composable
fun PortalTransitionOverlay(
    triggerKey: Int,
    accentColor: Color = Color(0xFFFF82B2),
    modifier: Modifier = Modifier
) {
    val motion = LocalMotionSettings.current
    if (triggerKey <= 0 || motion.reducedMotion) return

    val progress = remember(triggerKey) { Animatable(0f) }
    val starPath = remember { Path() }
    val sparks = remember(triggerKey) {
        val rng = Random(triggerKey * 53 + 11)
        List(14) { i ->
            Triple(
                (i * (2.0 * PI / 14.0) + rng.nextFloat() * 0.25).toFloat(),
                0.24f + rng.nextFloat() * 0.56f,
                5f + rng.nextFloat() * 7f
            )
        }
    }

    LaunchedEffect(triggerKey) {
        progress.snapTo(0f)
        progress.animateTo(1f, animationSpec = tween(durationMillis = 540, easing = FastOutSlowInEasing))
    }

    val t = progress.value
    if (t >= 1f) return

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height * 0.46f
        val maxR = maxOf(size.width, size.height) * 0.72f
        val envelope = sin(t * PI).toFloat().coerceIn(0f, 1f)

        // Subtle luminous lens flash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accentColor.copy(alpha = 0.26f * envelope), Color.Transparent),
                center = Offset(cx, cy),
                radius = maxR * (0.35f + t * 0.65f)
            ),
            center = Offset(cx, cy),
            radius = maxR * (0.35f + t * 0.65f)
        )

        // Dual expanding portal rings
        drawCircle(
            color = accentColor.copy(alpha = (1f - t) * 0.62f),
            radius = t * maxR * 0.85f,
            center = Offset(cx, cy),
            style = Stroke(width = 14f * (1f - t) + 2f)
        )
        val innerT = ((t - 0.14f) / 0.86f).coerceIn(0f, 1f)
        if (innerT > 0f) {
            drawCircle(
                color = Color(0xFFFFE58F).copy(alpha = (1f - innerT) * 0.55f),
                radius = innerT * maxR * 0.68f,
                center = Offset(cx, cy),
                style = Stroke(width = 8f * (1f - innerT) + 1.5f)
            )
        }

        // Orbiting prism sparks
        sparks.forEachIndexed { idx, (angle, distFrac, sz) ->
            val rad = distFrac * minOf(size.width, size.height) * (0.20f + t * 0.82f)
            val aRot = angle + t * 1.15f
            val sx = cx + cos(aRot) * rad
            val sy = cy + sin(aRot) * rad
            val s = sz * (0.7f + 0.4f * envelope)
            starPath.reset()
            for (k in 0 until 4) {
                val a = k * PI / 2.0 + t * 2.2
                val ox = sx + (cos(a) * s).toFloat()
                val oy = sy + (sin(a) * s).toFloat()
                val mid = a + PI / 4.0
                val ix = sx + (cos(mid) * (s * 0.28f)).toFloat()
                val iy = sy + (sin(mid) * (s * 0.28f)).toFloat()
                if (k == 0) starPath.moveTo(ox, oy) else starPath.lineTo(ox, oy)
                starPath.lineTo(ix, iy)
            }
            starPath.close()
            drawPath(
                starPath,
                color = (if (idx % 2 == 0) Color(0xFFFFE58F) else accentColor).copy(alpha = envelope * 0.9f)
            )
        }
    }
}

/**
 * Compact celebratory micro-burst for likes, cheers, and achievements right inside cards.
 */
@Composable
fun SparkleBurstOverlay(
    triggerKey: Int,
    accentColor: Color = Color(0xFFFF82B2),
    modifier: Modifier = Modifier
) {
    val motion = LocalMotionSettings.current
    if (triggerKey <= 0 || motion.reducedMotion) return
    val anim = remember(triggerKey) { Animatable(0f) }
    val starPath = remember { Path() }
    val specks = remember(triggerKey) {
        val rng = Random(triggerKey * 41)
        List(12) { i ->
            Triple(
                (i * (2.0 * PI / 12.0)).toFloat(),
                0.3f + rng.nextFloat() * 0.65f,
                4.5f + rng.nextFloat() * 5.5f
            )
        }
    }

    LaunchedEffect(triggerKey) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(durationMillis = 560, easing = FastOutSlowInEasing))
    }

    val t = anim.value
    if (t >= 1f) return
    val alpha = (1f - t * t).coerceIn(0f, 1f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val spread = minOf(size.width, size.height) * 0.45f
        specks.forEachIndexed { idx, (angle, speedMul, r) ->
            val px = cx + cos(angle) * spread * speedMul * t
            val py = cy + sin(angle) * spread * speedMul * t
            val col = (if (idx % 2 == 0) accentColor else Color(0xFFFFE58F)).copy(alpha = alpha)
            starPath.reset()
            for (k in 0 until 4) {
                val a = k * PI / 2.0 + t * 2f
                val ox = px + (cos(a) * r).toFloat()
                val oy = py + (sin(a) * r).toFloat()
                val mid = a + PI / 4.0
                val ix = px + (cos(mid) * (r * 0.3f)).toFloat()
                val iy = py + (sin(mid) * (r * 0.3f)).toFloat()
                if (k == 0) starPath.moveTo(ox, oy) else starPath.lineTo(ox, oy)
                starPath.lineTo(ix, iy)
            }
            starPath.close()
            drawPath(starPath, color = col)
        }
    }
}

