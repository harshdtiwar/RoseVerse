package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.QuizQuestionItem
import com.example.data.RiaAiRepository
import com.example.data.RiaAttachment
import com.example.data.RiaClassroomContext
import com.example.data.RiaMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface RiaUiState {
    data object Idle : RiaUiState
    data object Thinking : RiaUiState
    data object Streaming : RiaUiState
    data class Error(val message: String) : RiaUiState
}

class RiaViewModel(
    private val aiRepository: RiaAiRepository = RiaAiRepository()
) : ViewModel() {

    private var latestContext: RiaClassroomContext = RiaClassroomContext()
    private var hasPersonalizedGreeting = false

    private val _messages = MutableStateFlow(
        listOf(
            RiaMessage(
                id = "welcome_ria",
                fromUser = false,
                text = buildWelcomeMessage(latestContext)
            )
        )
    )
    val messages: StateFlow<List<RiaMessage>> = _messages.asStateFlow()

    private val _uiState = MutableStateFlow<RiaUiState>(RiaUiState.Idle)
    val uiState: StateFlow<RiaUiState> = _uiState.asStateFlow()

    private var lastFailedPrompt: String? = null
    private var lastFailedAttachment: RiaAttachment? = null
    private var lastFailedExplainMode: Boolean = true

    fun syncClassroomContext(context: RiaClassroomContext) {
        latestContext = context
        if (!hasPersonalizedGreeting && _messages.value.size == 1 && _messages.value.first().id == "welcome_ria") {
            hasPersonalizedGreeting = context.userName.isNotBlank()
            _messages.value = listOf(
                _messages.value.first().copy(text = buildWelcomeMessage(context))
            )
        }
    }

    private fun buildWelcomeMessage(ctx: RiaClassroomContext): String {
        val name = ctx.firstName
        val roleLine = if (ctx.isTeacher) {
            "Upload any **photo, video, PDF, or file** — I'll explain everything step-by-step, check live Class 7 – Rose data, draft notices, or build quizzes!"
        } else {
            "Ask me anything or upload a **homework photo, video, PDF, or file** — instead of bare answers, I explain every step carefully with fun examples!"
        }
        val liveSummary = buildList {
            if (ctx.events.isNotEmpty()) add("**${ctx.events.size}** event${if (ctx.events.size == 1) "" else "s"}")
            if (ctx.studyMaterials.isNotEmpty()) add("**${ctx.studyMaterials.size}** note${if (ctx.studyMaterials.size == 1) "" else "s"}")
            if (ctx.announcements.isNotEmpty()) add("**${ctx.announcements.size}** update${if (ctx.announcements.size == 1) "" else "s"}")
            if (ctx.isTeacher && ctx.pendingSubmissionCount > 0) add("**${ctx.pendingSubmissionCount}** pending review${if (ctx.pendingSubmissionCount == 1) "" else "s"}")
        }
        val statsLine = if (liveSummary.isNotEmpty()) {
            "\n\nLive right now: ${liveSummary.joinToString(", ")}."
        } else ""
        return "Hi **$name**! I'm **RIA**, your RoseVerse tutor. $roleLine$statsLine"
    }

    fun sendMessage(
        rawText: String,
        attachment: RiaAttachment? = null,
        explainCarefully: Boolean = true
    ) {
        val text = rawText.trim()
        if ((text.isEmpty() && attachment == null) ||
            _uiState.value == RiaUiState.Thinking ||
            _uiState.value == RiaUiState.Streaming
        ) return

        val displayPrompt = text.ifBlank {
            "Please examine this ${attachment?.kindLabel?.lowercase().orEmpty()} and explain it carefully step by step!"
        }

        val historySnapshot = _messages.value
        val userMsg = RiaMessage(
            id = UUID.randomUUID().toString(),
            fromUser = true,
            text = displayPrompt,
            attachmentSummary = attachment?.let { "${it.displayName} • ${it.sizeLabel}" },
            attachmentKind = attachment?.kindLabel
        )
        val streamingMsgId = UUID.randomUUID().toString()
        _messages.value = historySnapshot + userMsg
        _uiState.value = RiaUiState.Thinking
        lastFailedPrompt = null
        lastFailedAttachment = null

        val contextSnapshot = latestContext

        viewModelScope.launch {
            var addedBubble = false
            val result = aiRepository.streamReply(
                history = historySnapshot,
                userPrompt = displayPrompt,
                classroomContext = contextSnapshot,
                attachment = attachment,
                explainCarefully = explainCarefully,
                onPartial = { partial ->
                    if (!addedBubble) {
                        addedBubble = true
                        _uiState.value = RiaUiState.Streaming
                        _messages.value = _messages.value + RiaMessage(
                            id = streamingMsgId,
                            fromUser = false,
                            text = partial
                        )
                    } else {
                        _messages.value = _messages.value.map { msg ->
                            if (msg.id == streamingMsgId) msg.copy(text = partial) else msg
                        }
                    }
                }
            )
            result.onSuccess {
                _uiState.value = RiaUiState.Idle
            }.onFailure {
                lastFailedPrompt = displayPrompt
                lastFailedAttachment = attachment
                lastFailedExplainMode = explainCarefully
                _uiState.value = RiaUiState.Error("Something went wrong")
            }
        }
    }

    suspend fun generateQuizQuestion(subject: String): Result<QuizQuestionItem> =
        aiRepository.generateLiveQuizQuestion(subject)

    fun retryLast() {
        val prompt = lastFailedPrompt ?: return
        val att = lastFailedAttachment
        val mode = lastFailedExplainMode
        val current = _messages.value
        val trimmed = if (current.lastOrNull()?.let { it.fromUser && it.text == prompt } == true) {
            current.dropLast(1)
        } else current
        _messages.value = trimmed
        sendMessage(prompt, att, mode)
    }

    fun clearConversation() {
        lastFailedPrompt = null
        lastFailedAttachment = null
        _uiState.value = RiaUiState.Idle
        _messages.value = listOf(
            RiaMessage(
                id = "welcome_ria_reset_${UUID.randomUUID()}",
                fromUser = false,
                text = "Fresh page ready, **${latestContext.firstName}**! Ask a question or upload any **photo, video, PDF, or file** — I'll explain it carefully step by step!"
            )
        )
    }
}
