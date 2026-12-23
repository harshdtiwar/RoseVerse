package com.example.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.BuildConfig
import com.example.ui.theme.RoseVerseSfx
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest
import java.util.Locale

data class ElevenLabsVoice(
    val id: String,
    val name: String,
    val vibe: String
)

enum class RoseMusicMood(val label: String, val prompt: String) {
    COSMIC_LULLABY("Cosmic Dream", "soft cute magical music box ambient cosmic lullaby loop gentle sparkles"),
    CLASSROOM_HAPPY("Happy Class", "cheerful cute acoustic ukulele xylophone kids classroom happy background loop"),
    BIRTHDAY_PARTY("Birthday Song", "cheerful magical birthday party music box chimes happy celebration melody")
}

/**
 * Real ElevenLabs REST API integration for AI Voices & Background Music/Sound Generation.
 * - Reads BuildConfig.ELEVENLABS_API_KEY (injected via Secrets Gradle Plugin from AI Studio Secrets panel).
 * - Never hardcodes credentials.
 * - Caches MP3 files in cacheDir/elevenlabs_audio/ to eliminate redundant requests.
 * - Gracefully falls back to Android TextToSpeech & RoseVerseSfx synthesized melodies when no key is set yet.
 */
object ElevenLabsService {
    private const val TAG = "ElevenLabsService"
    private const val BASE_URL = "https://api.elevenlabs.io/v1"

    val AVAILABLE_VOICES = listOf(
        ElevenLabsVoice("EXAVITQu4vr4xnSDxMaL", "Bella", "Sweet & Cheerful"),
        ElevenLabsVoice("21m00Tcm4TlvDq8ikWAM", "Rachel", "Warm Teacher"),
        ElevenLabsVoice("pNInz6obpgDQGcFmaJgB", "Adam", "Clear Storyteller"),
        ElevenLabsVoice("MF3mGyEYCl7XYWbV9V6O", "Elli", "Playful Mascot")
    )

    @Volatile private var selectedVoiceId: String = AVAILABLE_VOICES.first().id
    @Volatile private var ttsPlayer: MediaPlayer? = null
    @Volatile private var musicPlayer: MediaPlayer? = null
    @Volatile private var systemTts: TextToSpeech? = null
    @Volatile private var ttsReady: Boolean = false

    val isKeyConfigured: Boolean
        get() = BuildConfig.ELEVENLABS_API_KEY.isNotBlank() &&
            !BuildConfig.ELEVENLABS_API_KEY.contains("DEFAULT_VALUE", ignoreCase = true)

    fun setVoice(voiceId: String) {
        selectedVoiceId = voiceId
    }

    fun getVoiceId(): String = selectedVoiceId

    fun initTtsFallback(context: Context) {
        if (systemTts != null) return
        systemTts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                systemTts?.language = Locale.US
                systemTts?.setPitch(1.08f)
                systemTts?.setSpeechRate(0.95f)
                ttsReady = true
            }
        }
    }

    private fun cacheFile(context: Context, key: String): File {
        val dir = File(context.cacheDir, "elevenlabs_audio").apply { mkdirs() }
        val hash = MessageDigest.getInstance("SHA-256")
            .digest(key.toByteArray())
            .take(12)
            .joinToString("") { "%02x".format(it) }
        return File(dir, "$hash.mp3")
    }

    fun stopVoice() {
        runCatching {
            ttsPlayer?.stop()
            ttsPlayer?.release()
        }
        ttsPlayer = null
        runCatching { systemTts?.stop() }
    }

    fun stopMusic() {
        runCatching {
            musicPlayer?.stop()
            musicPlayer?.release()
        }
        musicPlayer = null
    }

    /**
     * Speaks text using ElevenLabs neural voice (cached MP3).
     * Returns true if ElevenLabs API was used, false if graceful on-device fallback voice was used.
     */
    suspend fun speak(
        context: Context,
        rawText: String,
        voiceId: String = selectedVoiceId,
        onStatus: (String) -> Unit = {}
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        val cleanText = rawText
            .replace(Regex("[*_`#•]+"), " ")
            .replace(Regex("\\bR\\.?\\s*I\\.?\\s*A\\.?\\b", RegexOption.IGNORE_CASE), "Riya")
            .replace(Regex("\\s+"), " ")
            .trim()
            .take(700)
        if (cleanText.isBlank()) return@withContext Result.success(false)

        stopVoice()

        if (!isKeyConfigured) {
            withContext(Dispatchers.Main) {
                playSystemTtsFallback(context, cleanText)
            }
            onStatus("Playing voice")
            return@withContext Result.success(false)
        }

        runCatching {
            val file = cacheFile(context, "tts_${voiceId}_$cleanText")
            if (!file.exists() || file.length() < 100L) {
                val url = URL("$BASE_URL/text-to-speech/$voiceId")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 12_000
                    readTimeout = 20_000
                    doOutput = true
                    setRequestProperty("xi-api-key", BuildConfig.ELEVENLABS_API_KEY)
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "audio/mpeg")
                }
                val payload = JSONObject().apply {
                    put("text", cleanText)
                    put("model_id", "eleven_multilingual_v2")
                    put("voice_settings", JSONObject().apply {
                        put("stability", 0.55)
                        put("similarity_boost", 0.78)
                        put("style", 0.35)
                    })
                }.toString()
                OutputStreamWriter(conn.outputStream).use { it.write(payload) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    val err = conn.errorStream?.bufferedReader()?.readText().orEmpty()
                    throw IllegalStateException("ElevenLabs HTTP $code: ${err.take(120)}")
                }
                conn.inputStream.use { input ->
                    file.outputStream().use { out -> input.copyTo(out) }
                }
                conn.disconnect()
            }
            withContext(Dispatchers.Main) {
                playMp3(file, loop = false, isMusic = false)
            }
            onStatus("Playing AI voice")
            true
        }.recoverCatching { ex ->
            Log.w(TAG, "Voice fallback triggered: ${ex.message}")
            withContext(Dispatchers.Main) {
                playSystemTtsFallback(context, cleanText)
            }
            onStatus("Something went wrong")
            false
        }
    }

    /**
     * Generates and loops cute mood music via ElevenLabs Sound Generation API.
     * Falls back cleanly to RoseVerseSfx synthesized melody when API key is not configured yet.
     */
    suspend fun playMoodMusic(
        context: Context,
        mood: RoseMusicMood,
        onStatus: (String) -> Unit = {}
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        stopMusic()

        if (!isKeyConfigured) {
            if (mood == RoseMusicMood.BIRTHDAY_PARTY) {
                RoseVerseSfx.birthdaySongBox(true)
            } else {
                RoseVerseSfx.sparkle(true)
            }
            onStatus("Playing melody")
            return@withContext Result.success(false)
        }

        runCatching {
            val file = cacheFile(context, "music_${mood.name}")
            if (!file.exists() || file.length() < 100L) {
                val url = URL("$BASE_URL/sound-generation")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 15_000
                    readTimeout = 25_000
                    doOutput = true
                    setRequestProperty("xi-api-key", BuildConfig.ELEVENLABS_API_KEY)
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Accept", "audio/mpeg")
                }
                val payload = JSONObject().apply {
                    put("text", mood.prompt)
                    put("duration_seconds", 8.0)
                    put("prompt_influence", 0.45)
                }.toString()
                OutputStreamWriter(conn.outputStream).use { it.write(payload) }
                val code = conn.responseCode
                if (code !in 200..299) {
                    val err = conn.errorStream?.bufferedReader()?.readText().orEmpty()
                    throw IllegalStateException("ElevenLabs Music HTTP $code: ${err.take(120)}")
                }
                conn.inputStream.use { input ->
                    file.outputStream().use { out -> input.copyTo(out) }
                }
                conn.disconnect()
            }
            withContext(Dispatchers.Main) {
                playMp3(file, loop = true, isMusic = true)
            }
            onStatus("Playing ${mood.label} music")
            true
        }.recoverCatching { ex ->
            Log.w(TAG, "Music fallback triggered: ${ex.message}")
            if (mood == RoseMusicMood.BIRTHDAY_PARTY) RoseVerseSfx.birthdaySongBox(true)
            else RoseVerseSfx.sparkle(true)
            onStatus("Something went wrong")
            false
        }
    }

    private fun playSystemTtsFallback(context: Context, text: String) {
        initTtsFallback(context)
        if (ttsReady) {
            systemTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ria_tts_${System.currentTimeMillis()}")
        } else {
            systemTts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    systemTts?.language = Locale.US
                    systemTts?.setPitch(1.08f)
                    systemTts?.setSpeechRate(0.95f)
                    ttsReady = true
                    systemTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "ria_tts_init")
                }
            }
        }
    }

    private fun playMp3(file: File, loop: Boolean, isMusic: Boolean) {
        val player = MediaPlayer().apply {
            setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(if (isMusic) AudioAttributes.CONTENT_TYPE_MUSIC else AudioAttributes.CONTENT_TYPE_SPEECH)
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .build()
            )
            setDataSource(file.absolutePath)
            isLooping = loop
            setVolume(if (isMusic) 0.45f else 0.95f, if (isMusic) 0.45f else 0.95f)
            setOnCompletionListener { mp ->
                if (!loop) {
                    runCatching { mp.release() }
                    if (!isMusic && ttsPlayer === mp) ttsPlayer = null
                }
            }
            prepare()
            start()
        }
        if (isMusic) {
            musicPlayer = player
        } else {
            ttsPlayer = player
        }
    }
}
