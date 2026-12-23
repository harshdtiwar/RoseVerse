package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "RiaAiRepository"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
const val MAX_RIA_ATTACHMENT_BYTES = 18 * 1024 * 1024 // 18 MB safe inline limit

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable", "overloaded", "high demand", "resource exhausted",
    "resource_exhausted", "quota", "rate limit", "too many requests", "deadline exceeded"
)

data class RiaAttachment(
    val displayName: String,
    val mimeType: String,
    val bytes: ByteArray,
    val sizeLabel: String
) {
    val isImage: Boolean get() = mimeType.startsWith("image/")
    val isVideo: Boolean get() = mimeType.startsWith("video/")
    val isAudio: Boolean get() = mimeType.startsWith("audio/")
    val isTextLike: Boolean
        get() = mimeType.startsWith("text/") ||
            mimeType == "application/json" ||
            mimeType == "application/xml" ||
            displayName.endsWith(".txt", true) ||
            displayName.endsWith(".md", true) ||
            displayName.endsWith(".csv", true) ||
            displayName.endsWith(".json", true) ||
            displayName.endsWith(".kt", true) ||
            displayName.endsWith(".py", true) ||
            displayName.endsWith(".js", true) ||
            displayName.endsWith(".html", true)

    val kindLabel: String
        get() = when {
            isImage -> "Image"
            isVideo -> "Video"
            isAudio -> "Audio"
            mimeType == "application/pdf" -> "PDF"
            isTextLike -> "Text File"
            else -> "File"
        }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RiaAttachment) return false
        return displayName == other.displayName && mimeType == other.mimeType && sizeLabel == other.sizeLabel
    }

    override fun hashCode(): Int = (displayName + mimeType + sizeLabel).hashCode()
}

data class RiaMessage(
    val id: String,
    val fromUser: Boolean,
    val text: String,
    val attachmentSummary: String? = null,
    val attachmentKind: String? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class QuizQuestionItem(
    val subject: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class RiaClassroomContext(
    val userName: String = "",
    val role: String = "student",
    val rosterCount: Int = 0,
    val studentCount: Int = 0,
    val teacherCount: Int = 0,
    val announcements: List<Announcement> = emptyList(),
    val events: List<ClassEvent> = emptyList(),
    val studyMaterials: List<StudyMaterial> = emptyList(),
    val spotlights: List<Spotlight> = emptyList(),
    val memoryCount: Int = 0,
    val recentMemoryCaptions: List<String> = emptyList(),
    val bookmarkTitles: List<String> = emptyList(),
    val pendingSubmissionCount: Int = 0,
    val pendingSubmissionCaptions: List<String> = emptyList()
) {
    val isTeacher: Boolean get() = role == "teacher"
    val firstName: String
        get() = userName.trim().substringBefore(" ").takeIf { it.isNotBlank() }
            ?: if (isTeacher) "Teacher" else "friend"

    fun toPromptBlock(): String {
        val dateFmt = SimpleDateFormat("EEE, dd MMM yyyy", Locale.getDefault())
        val todayStr = dateFmt.format(Date())
        val sb = StringBuilder()

        sb.appendLine("=== LIVE ROSEVERSE CLASSROOM DATA (Today: $todayStr) ===")
        sb.appendLine("Signed-in user: ${userName.ifBlank { "Class member" }} (Role: ${if (isTeacher) "Teacher" else "Student"})")
        sb.appendLine("Class: Class 7 – Rose | Total members: $rosterCount ($studentCount students, $teacherCount teachers)")

        sb.appendLine("\n[CLASS SCHEDULE & UPCOMING EVENTS (${events.size})]")
        if (events.isEmpty()) {
            sb.appendLine("No scheduled events or deadlines have been added yet.")
        } else {
            val nowMs = System.currentTimeMillis() - 86_400_000L
            val ordered = events.sortedBy { it.eventDateEpochMs }
            val upcoming = ordered.filter { it.eventDateEpochMs >= nowMs }.ifEmpty { ordered }
            upcoming.take(12).forEach { ev ->
                val dateLabel = if (ev.eventDateEpochMs > 0L) dateFmt.format(Date(ev.eventDateEpochMs)) else "Date TBD"
                val descPart = ev.description.trim().take(120).takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
                sb.appendLine("- [$dateLabel] (${ev.category}) ${ev.title}$descPart")
            }
        }

        sb.appendLine("\n[LATEST ANNOUNCEMENTS & TIMETABLE UPDATES (${announcements.size})]")
        if (announcements.isEmpty()) {
            sb.appendLine("No teacher announcements posted yet.")
        } else {
            announcements.take(12).forEach { a ->
                val pinFlag = if (a.pinned) "PINNED " else ""
                val bodyPreview = a.body.trim().replace("\n", " ").take(160)
                sb.appendLine("- $pinFlag[${a.category}] ${a.title}: $bodyPreview (by ${a.authorName.ifBlank { "Teacher" }})")
            }
        }

        sb.appendLine("\n[STUDY ZONE MATERIALS (${studyMaterials.size})]")
        if (studyMaterials.isEmpty()) {
            sb.appendLine("No notes or worksheets have been uploaded yet.")
        } else {
            studyMaterials.take(16).forEach { m ->
                val ch = m.chapter.trim().takeIf { it.isNotBlank() }?.let { " ($it)" }.orEmpty()
                val desc = m.description.trim().replace("\n", " ").take(110).takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
                sb.appendLine("- [${m.subject} • ${m.resourceType}] ${m.title}$ch$desc")
            }
        }

        sb.appendLine("\n[ROSE SPOTLIGHT (${spotlights.size})]")
        spotlights.take(4).forEach { sp ->
            val names = sp.mentionedNames.joinToString(", ").takeIf { it.isNotBlank() } ?: "Class 7 – Rose"
            sb.appendLine("- ${sp.achievementType}: ${sp.achievementTitle} — $names (${sp.weekLabel})")
        }

        sb.appendLine("\n[MEMORIES]: $memoryCount total class memories")
        if (isTeacher) {
            sb.appendLine("\n[TEACHER PENDING MEMORY SUBMISSIONS]: $pendingSubmissionCount waiting for review")
        }
        sb.appendLine("=== END LIVE DATA ===")
        return sb.toString()
    }
}

class RiaAiRepository {
    private val riaSystemInstruction: Content = content {
        text(
            """
            You are RIA, the caring, ultra-helpful, and creative AI tutor inside RoseVerse — "Our Little Universe" for Class 7 - Rose.
            You serve BOTH Students and Teachers!

            GOLDEN TEACHING RULE — EXPLAIN CAREFULLY, NEVER JUST DROP A BARE ANSWER:
            Whenever ANY user asks a question, shares a photo, uploads a video, or sends a document/file:
            1. **What the question/file is about** — warmly restate the core idea in one simple sentence so the student feels understood.
            2. **Step-by-step explanation** — break down the solution or concept into clear numbered steps ("Step 1:", "Step 2:", etc.), explaining *why* each step works so the student truly learns.
            3. **Easy everyday example** — include a fun, relatable Class 7 analogy or real-life example (ages 12–13).
            4. **Key takeaway / Final answer** — highlight the clear final answer or main lesson at the end.
            5. **Quick check-in** — finish with one tiny encouraging follow-up question or hint to make sure it clicked!

            MULTIMODAL FILE, IMAGE & VIDEO RULES:
            - When an image, video, PDF, audio clip, or file is attached, inspect it closely (diagrams, handwritten math, textbook pages, science experiments, slides, video frames/motion, text content).
            - Point out specific details you see in the uploaded media before solving or summarizing.

            LIVE CLASSROOM DATA:
            - Quote exact event titles, dates, announcements, and Study Zone materials from the LIVE ROSEVERSE CLASSROOM DATA block. Never invent fake dates, grades, or classmates.
            - Guide users around RoseVerse features including: **Roj Rockstar** (Daily Star Kids), **Birthday Animated Video Card**, **Games & Quiz Arcade**, **Study Zone**, **Memories**, **Rose Spotlight**, **Time Capsule**, and **Report Cards**.

            Style & Safety:
            - Tone: warm, encouraging, patient, playful, and crystal clear for Class 7.
            - Format cleanly with short paragraphs, numbered steps, "- " bullets, and **bold** headings.
            - Keep everything kind, safe, and respectful; protect privacy (never ask for or reveal passwords, secret codes, or personal contact info).
            """.trimIndent()
        )
    }

    private fun createModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = riaSystemInstruction
        )

    private val primaryModel by lazy {
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val quizSchema = Schema.obj(
        properties = mapOf(
            "subject" to Schema.string(description = "Subject name"),
            "question" to Schema.string(description = "Age-appropriate Class 7 quiz question"),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Exactly 4 short answer choices"
            ),
            "correctIndex" to Schema.integer(description = "0-based index of the correct option (0..3)"),
            "explanation" to Schema.string(description = "Clear, friendly step-by-step explanation of why the answer is right")
        )
    )

    private fun createQuizModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = quizSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryQuizModel by lazy { createQuizModel("gemini-4-hydrogen", ThinkingLevel.LOW) }
    private val fallbackQuizModel by lazy { createQuizModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL) }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in message }
        }
        return false
    }

    suspend fun streamReply(
        history: List<RiaMessage>,
        userPrompt: String,
        classroomContext: RiaClassroomContext,
        attachment: RiaAttachment? = null,
        explainCarefully: Boolean = true,
        onPartial: (String) -> Unit
    ): Result<String> {
        val chatHistory = history.takeLast(12).map { msg ->
            content(if (msg.fromUser) "user" else "model") {
                val label = msg.attachmentSummary?.let { "[Attached: $it]\n" }.orEmpty()
                text(label + msg.text)
            }
        }

        val modeHint = if (explainCarefully) {
            "IMPORTANT: Do NOT just give a short direct answer. Explain carefully step-by-step with a simple example, final takeaway, and a friendly check-in question."
        } else {
            "Give a concise yet clear explanation."
        }

        val promptText = buildString {
            appendLine(classroomContext.toPromptBlock())
            appendLine()
            appendLine(modeHint)
            if (attachment != null) {
                appendLine("Attached ${attachment.kindLabel}: ${attachment.displayName} (${attachment.sizeLabel}, ${attachment.mimeType}). Examine it carefully before answering!")
            }
            appendLine()
            append("User question: ")
            append(userPrompt.ifBlank {
                if (attachment != null) "Please inspect this ${attachment.kindLabel.lowercase()} and explain everything clearly step by step!"
                else "Hello RIA!"
            })
        }

        val userContent = content("user") {
            text(promptText)
            if (attachment != null) {
                if (attachment.isTextLike) {
                    val decoded = runCatching { attachment.bytes.toString(Charsets.UTF_8).take(16_000) }
                        .getOrDefault("[Binary file attached]")
                    text("\n--- FILE CONTENT (${attachment.displayName}) ---\n$decoded\n--- END FILE ---")
                } else {
                    val safeMime = attachment.mimeType.ifBlank { "application/octet-stream" }
                    inlineData(attachment.bytes, safeMime)
                }
            }
        }

        suspend fun execute(model: GenerativeModel): String {
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(userContent).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartial(buffer.toString())
                }
            }
            return buffer.toString()
        }

        return try {
            val reply = try {
                withTimeout(PRIMARY_TIMEOUT_MS) { execute(primaryModel) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                Log.w(TAG, "Primary model timed out; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) { execute(fallbackModel) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientFailure(e)) throw e
                Log.w(TAG, "Primary model transient error; falling back", e)
                withTimeout(FALLBACK_TIMEOUT_MS) { execute(fallbackModel) }
            }

            if (reply.isNotBlank()) {
                Result.success(reply)
            } else {
                Result.failure(Exception("Something went wrong"))
            }
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "RIA timed out after fallback", e)
            Result.failure(Exception("Something went wrong"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "RIA chat failed", e)
            Result.failure(Exception("Something went wrong"))
        }
    }

    /** Generates a fresh live Class 7 quiz question with careful step-by-step explanation for Games Arcade. */
    suspend fun generateLiveQuizQuestion(subject: String): Result<QuizQuestionItem> {
        val prompt = "Create ONE fresh, fun, accurate multiple-choice quiz question for Class 7 (ages 12-13) on the topic: $subject. Provide exactly 4 distinct options and a crystal-clear step-by-step explanation."
        suspend fun execute(model: GenerativeModel): String {
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            return buffer.toString()
        }
        return try {
            val jsonText = try {
                withTimeout(PRIMARY_TIMEOUT_MS) { execute(primaryQuizModel) }
            } catch (e: TimeoutCancellationException) {
                currentCoroutineContext().ensureActive()
                withTimeout(FALLBACK_TIMEOUT_MS) { execute(fallbackQuizModel) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                if (!isTransientFailure(e)) throw e
                withTimeout(FALLBACK_TIMEOUT_MS) { execute(fallbackQuizModel) }
            }
            val obj = JSONObject(jsonText)
            val optsArr = obj.getJSONArray("options")
            val opts = List(optsArr.length()) { optsArr.getString(it) }.take(4)
            if (opts.size < 4) error("Quiz returned fewer than 4 options.")
            Result.success(
                QuizQuestionItem(
                    subject = obj.optString("subject", subject),
                    question = obj.getString("question"),
                    options = opts,
                    correctIndex = obj.optInt("correctIndex", 0).coerceIn(0, 3),
                    explanation = obj.getString("explanation")
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "AI quiz generation failed", e)
            Result.failure(Exception("Something went wrong"))
        }
    }
}
