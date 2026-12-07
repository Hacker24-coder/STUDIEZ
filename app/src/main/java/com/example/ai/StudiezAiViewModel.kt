package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.StudiezRepository
import com.example.data.StudyNoteStorage
import com.example.viewmodel.FocusTimerState
import com.example.viewmodel.StudiezDashboardData
import com.example.viewmodel.StudiezViewModel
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
                "You have full live read-only access to the student's current workspace snapshot included with each message: " +
                "Dashboard summary, Tasks, Timetable, Calendar, Focus Timer (live state and logged sessions), Exams, Uploaded Notes (titles, file types, sizes, and text excerpts), and non-sensitive App Settings/Preferences (theme, liquid glass opacity, transition style, timer alerts, notifications and reminder leads). " +
                "Use this live workspace data directly to answer any question accurately about their schedule, deadlines, exam prep, focus progress, uploaded notes, or app settings. " +
                "SECURITY RULE: You strictly do NOT have access to private account details (email address, full name, user ID, password, or Google sign-in credentials). " +
                "If the user asks for their account details or credentials, explain clearly that account details are excluded from AI access for security reasons and can be reviewed in Settings -> Account Security. " +
                "Keep answers well-structured, concise, practical, and easy to scan on mobile.",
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
        focusState: FocusTimerState = FocusTimerState(),
        selectedDateIso: String = StudiezRepository.todayIsoDate(),
        attachedBitmap: Bitmap? = null,
        attachedLabel: String? = null,
    ) {
        if (!dashboardData.profile.planTier.equals("Premium", ignoreCase = true)) {
            _uiState.update {
                it.copy(
                    isGenerating = false,
                    errorMessage = "AI is available exclusively on the Paid Premium plan.",
                )
            }
            return
        }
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

        // Always inject fresh live workspace snapshot (strictly excluding account PII)
        // on every turn while keeping stored chatHistory compact with clean user prompts.
        val workspaceContext = buildFullWorkspaceContext(
            data = dashboardData,
            focusState = focusState,
            selectedDateIso = selectedDateIso,
        )
        val turnPrompt = buildString {
            appendLine("[LIVE STUDIEZ APP CONTEXT — ACCOUNT DETAILS EXCLUDED]")
            appendLine(workspaceContext)
            appendLine("[END LIVE CONTEXT]")
            appendLine()
            append("Student question: ")
            append(displayPrompt)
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
                            text(turnPrompt)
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
                        chat.sendMessageStream(turnPrompt).collect { chunk ->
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
                    // Store clean turn text in history so stale snapshots do not accumulate
                    chatHistory.add(content("user") { text(displayPrompt) })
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

    /**
     * Builds a comprehensive, real-time snapshot across all 8 STUDIEZ modules:
     * Dashboard, Tasks, Timetable, Calendar, Focus Timer, Exams, Notes, and non-PII Settings.
     * Deliberately excludes all account/security PII (email, displayName, userId, UID, auth data).
     */
    private fun buildFullWorkspaceContext(
        data: StudiezDashboardData,
        focusState: FocusTimerState,
        selectedDateIso: String,
    ): String {
        val sb = StringBuilder()
        val todayIso = StudiezRepository.todayIsoDate()
        val todayHeader = StudiezViewModel.formatTodayHeader()

        // 1. DASHBOARD SUMMARY
        val totalTasks = data.tasks.size
        val completedTasks = data.tasks.count { it.completed }
        val openTasksCount = totalTasks - completedTasks
        val completionPct = if (totalTasks == 0) 0 else (completedTasks * 100) / totalTasks
        val todayFocusMinutes = data.focusSessions
            .filter { it.dateIso == todayIso }
            .sumOf { it.durationMinutes }
        val totalFocusMinutes = data.focusSessions.sumOf { it.durationMinutes }
        val nextExam = data.exams.minByOrNull { StudiezViewModel.computeDaysUntil(it.examDateIso) }

        sb.appendLine("1. DASHBOARD")
        sb.appendLine("- Today: $todayHeader ($todayIso)")
        sb.appendLine("- Weekly task completion: $completedTasks/$totalTasks ($completionPct%), open tasks: $openTasksCount")
        sb.appendLine("- Focus logged today: $todayFocusMinutes min (all logged sessions: $totalFocusMinutes min across ${data.focusSessions.size} sessions)")
        if (nextExam != null) {
            val daysLeft = StudiezViewModel.computeDaysUntil(nextExam.examDateIso)
            sb.appendLine("- Next exam: ${nextExam.subject} (${nextExam.courseCode}) in $daysLeft days on ${nextExam.examDateLabel}")
        } else {
            sb.appendLine("- Next exam: None scheduled")
        }

        // 2. TASKS
        sb.appendLine("2. TASKS (${data.tasks.size} total)")
        val openTasks = data.tasks.filter { !it.completed }.take(15)
        val doneTasks = data.tasks.filter { it.completed }.take(8)
        if (openTasks.isEmpty() && doneTasks.isEmpty()) {
            sb.appendLine("- No tasks added yet.")
        } else {
            openTasks.forEach { t ->
                sb.appendLine("- [OPEN] ${t.title} | Subject: ${t.subject.ifBlank { "General" }} | Due: ${t.dueDateLabel} (${t.dueDateIso}) | Priority: ${t.priority}")
            }
            doneTasks.forEach { t ->
                sb.appendLine("- [DONE] ${t.title} | Subject: ${t.subject.ifBlank { "General" }} | Due: ${t.dueDateLabel}")
            }
        }

        // 3. TIMETABLE
        sb.appendLine("3. TIMETABLE (${data.days.size} days, ${data.periods.size} periods, ${data.entries.size} classes)")
        val orderedDays = data.days.sortedBy { it.sortOrder }
        val orderedPeriods = data.periods.sortedBy { it.sortOrder }
        val entryMap = data.entries.associateBy { it.dayId to it.periodId }
        if (orderedDays.isEmpty() || orderedPeriods.isEmpty()) {
            sb.appendLine("- Timetable grid is empty.")
        } else {
            orderedDays.forEach { day ->
                val daySlots = orderedPeriods.mapNotNull { period ->
                    val entry = entryMap[day.id to period.id]
                    if (entry != null && entry.subject.isNotBlank()) {
                        val roomPart = if (entry.room.isNotBlank()) " @ ${entry.room}" else ""
                        val hlPart = if (entry.highlighted) " [Highlighted]" else ""
                        "${period.label}: ${entry.subject}$roomPart$hlPart"
                    } else {
                        null
                    }
                }
                if (daySlots.isNotEmpty()) {
                    sb.appendLine("- ${day.name}: ${daySlots.joinToString("; ")}")
                } else {
                    sb.appendLine("- ${day.name}: No classes scheduled")
                }
            }
        }

        // 4. CALENDAR
        sb.appendLine("4. CALENDAR")
        sb.appendLine("- Currently selected date: $selectedDateIso")
        val selectedTasks = data.tasks.filter { it.dueDateIso == selectedDateIso }
        val selectedExams = data.exams.filter { it.examDateIso == selectedDateIso }
        val selectedSessions = data.focusSessions.filter { it.dateIso == selectedDateIso }
        sb.appendLine(
            "- On $selectedDateIso: ${selectedTasks.size} task(s), ${selectedExams.size} exam(s), ${selectedSessions.size} focus session(s).",
        )
        selectedTasks.take(6).forEach { t ->
            sb.appendLine("  * Task: ${t.title} (${if (t.completed) "Done" else "Open"})")
        }
        selectedExams.take(4).forEach { e ->
            sb.appendLine("  * Exam: ${e.subject} (${e.courseCode}) ${e.timeAndRoom}")
        }

        // 5. FOCUS TIMER
        sb.appendLine("5. FOCUS TIMER")
        val phaseLabel = if (focusState.isBreakPhase) "Short Break (5 min)" else "Deep Focus"
        val runState = if (focusState.isRunning) "Running" else "Paused/Ready"
        sb.appendLine(
            "- Live Timer: $runState | Phase: $phaseLabel | Target: ${focusState.formattedDurationLabel} | Remaining: ${focusState.formattedTime}",
        )
        if (data.focusSessions.isNotEmpty()) {
            sb.appendLine("- Recent Focus Sessions:")
            data.focusSessions.take(8).forEach { s ->
                sb.appendLine("  * ${s.label}: ${s.durationMinutes} min on ${s.dateIso}")
            }
        }

        // 6. EXAMS
        sb.appendLine("6. EXAMS (${data.exams.size} total)")
        if (data.exams.isEmpty()) {
            sb.appendLine("- No exams added yet.")
        } else {
            data.exams.take(12).forEach { e ->
                val daysLeft = StudiezViewModel.computeDaysUntil(e.examDateIso)
                sb.appendLine(
                    "- ${e.subject} (${e.courseCode}) | Date: ${e.examDateLabel} (${e.examDateIso}, $daysLeft days left) | ${e.timeAndRoom} | Status: ${e.statusEnum.displayLabel}",
                )
            }
        }

        // 7. NOTES
        sb.appendLine("7. NOTES (${data.notes.size} uploaded)")
        if (data.notes.isEmpty()) {
            sb.appendLine("- No notes uploaded yet.")
        } else {
            data.notes.take(15).forEach { n ->
                val pagesPart = if (n.pageCount > 0) ", ${n.pageCount} pages" else ""
                val sizePart = StudyNoteStorage.formatFileSize(n.sizeBytes)
                sb.appendLine("- ${n.title} [${n.fileTypeEnum.displayLabel}, $sizePart$pagesPart]")
                if (n.textExcerpt.isNotBlank()) {
                    sb.appendLine("  Excerpt: ${n.textExcerpt.take(300)}")
                }
            }
        }

        // 8. SETTINGS (Non-sensitive app preferences only — NO email, NO displayName, NO userId)
        val p = data.profile
        sb.appendLine("8. SETTINGS (App preferences only — account details excluded)")
        sb.appendLine("- Theme: ${p.themeName} | Liquid glass opacity: ${(p.glassOpacity * 100).toInt()}% | Transition: ${p.transitionStyle}")
        sb.appendLine("- Focus timer alerts: Sound=${if (p.timerSoundEnabled) "On" else "Off"}, Vibration=${if (p.timerVibrationEnabled) "On" else "Off"}")
        sb.appendLine(
            "- Notifications: ${if (p.notificationsEnabled) "On" else "Off"} | Task reminders: ${if (p.taskRemindersEnabled) p.taskReminderLead else "Off"} | Exam reminders: ${if (p.examRemindersEnabled) p.examReminderLead else "Off"} | Rescheduled exam alerts: ${if (p.rescheduledExamAlertsEnabled) "On" else "Off"}",
        )

        return sb.toString().trim()
    }
}
