package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.viewmodel.StudiezDashboardData
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

private const val TAG = "StudiezAiVM"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val attachedImageLabel: String? = null,
    val isStreaming: Boolean = false,
)

data class AiAssistantUiState(
    val messages: List<AiChatMessage> = emptyList(),
    val isGenerating: Boolean = false,
    val errorMessage: String? = null,
)

class StudiezAiViewModel : ViewModel() {

    private val systemPrompt: Content = content {
        text(
            "You are the STUDIEZ AI Study Assistant inside the STUDIEZ student planner app. " +
                "Help students organize study plans, break down assignments, prepare for exams, " +
                "understand concepts, and quiz themselves concisely and clearly. " +
                "Keep answers well-structured, practical, and easy to scan on mobile.",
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
            systemInstruction = systemPrompt,
        )

    private val primaryModel by lazy {
        // gemini-4-hydrogen requires ThinkingLevel.LOW (MINIMAL throws HTTP 400).
        createModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val chatHistory = mutableListOf<Content>()

    private val _uiState = MutableStateFlow(AiAssistantUiState())
    val uiState: StateFlow<AiAssistantUiState> = _uiState.asStateFlow()

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun sendMessage(
        userText: String,
        dashboardData: StudiezDashboardData,
        attachedBitmap: Bitmap? = null,
        attachedLabel: String? = null,
    ) {
        val trimmed = userText.trim()
        if (trimmed.isEmpty() && attachedBitmap == null) return
        if (_uiState.value.isGenerating) return

        val displayPrompt = trimmed.ifEmpty { "Analyze this study image and summarize the key points." }
        val userMsg = AiChatMessage(
            isUser = true,
            text = displayPrompt,
            attachedImageLabel = attachedLabel,
        )
        val assistantMsgId = UUID.randomUUID().toString()
        val pendingAssistantMsg = AiChatMessage(
            id = assistantMsgId,
            isUser = false,
            text = "",
            isStreaming = true,
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg + pendingAssistantMsg,
                isGenerating = true,
                errorMessage = null,
            )
        }

        val workspaceContext = buildStudyContextSummary(dashboardData)
        val augmentedText = if (chatHistory.isEmpty() && workspaceContext.isNotBlank()) {
            "Current student workspace context:\n$workspaceContext\n\nStudent request: $displayPrompt"
        } else {
            displayPrompt
        }

        viewModelScope.launch {
            try {
                val replyText = runWithFallback { model ->
                    val accumulated = StringBuilder()
                    // Reset streaming placeholder text when failover retries
                    updateAssistantMessage(assistantMsgId, "", streaming = true)

                    if (attachedBitmap != null) {
                        val multimodalContent = content("user") {
                            image(attachedBitmap)
                            text(augmentedText)
                        }
                        model.generateContentStream(multimodalContent).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                accumulated.append(delta)
                                updateAssistantMessage(assistantMsgId, accumulated.toString(), streaming = true)
                            }
                        }
                    } else {
                        val chat = model.startChat(history = chatHistory.toList())
                        chat.sendMessageStream(augmentedText).collect { chunk ->
                            val delta = chunk.text
                            if (!delta.isNullOrEmpty()) {
                                accumulated.append(delta)
                                updateAssistantMessage(assistantMsgId, accumulated.toString(), streaming = true)
                            }
                        }
                    }
                    accumulated.toString()
                }

                if (replyText.isNotBlank()) {
                    chatHistory.add(content("user") { text(augmentedText) })
                    chatHistory.add(content("model") { text(replyText) })
                    updateAssistantMessage(assistantMsgId, replyText, streaming = false)
                    _uiState.update { it.copy(isGenerating = false, errorMessage = null) }
                    if (BuildConfig.DEBUG) {
                        Log.d(TAG, "Gemini study reply received (${replyText.length} chars)")
                    }
                } else {
                    removeMessage(assistantMsgId)
                    _uiState.update {
                        it.copy(
                            isGenerating = false,
                            errorMessage = "Gemini returned an empty response. Please try again.",
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini streaming timed out after fallback attempt", e)
                removeMessage(assistantMsgId)
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = "Request timed out. Please check your connection and try again.",
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Firebase AI generation failed", e)
                removeMessage(assistantMsgId)
                _uiState.update {
                    it.copy(
                        isGenerating = false,
                        errorMessage = e.localizedMessage ?: "AI request failed. Please try again.",
                    )
                }
            }
        }
    }

    fun clearConversation() {
        chatHistory.clear()
        _uiState.value = AiAssistantUiState()
    }

    fun dismissError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    private fun updateAssistantMessage(id: String, text: String, streaming: Boolean) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == id) msg.copy(text = text, isStreaming = streaming) else msg
                },
            )
        }
    }

    private fun removeMessage(id: String) {
        _uiState.update { state ->
            state.copy(messages = state.messages.filterNot { it.id == id })
        }
    }

    private fun buildStudyContextSummary(data: StudiezDashboardData): String {
        val sb = StringBuilder()
        val openTasks = data.tasks.filter { !it.completed }.take(6)
        if (openTasks.isNotEmpty()) {
            sb.appendLine("Pending tasks:")
            openTasks.forEach { t ->
                sb.appendLine("- ${t.title} (${t.subject}, due ${t.dueDateLabel}, priority ${t.priority})")
            }
        }
        if (data.exams.isNotEmpty()) {
            sb.appendLine("Upcoming exams:")
            data.exams.take(5).forEach { e ->
                sb.appendLine("- ${e.subject} (${e.courseCode}) on ${e.examDateLabel} (${e.timeAndRoom}, status ${e.statusEnum.displayLabel})")
            }
        }
        return sb.toString().trim()
    }
}
