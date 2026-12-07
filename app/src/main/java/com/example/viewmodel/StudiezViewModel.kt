package com.example.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ExamStatus
import com.example.data.FocusSession
import com.example.data.NoteFileType
import com.example.data.StudiezRepository
import com.example.data.StudiezTransitionStyle
import com.example.data.StudyExam
import com.example.data.StudyNote
import com.example.data.StudyNoteStorage
import com.example.data.StudyTask
import com.example.data.TaskPriority
import com.example.data.TimetableDay
import com.example.data.TimetableEntry
import com.example.data.TimetablePeriod
import com.example.data.UserProfile
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class TaskFilter(val label: String) {
    ALL("All"),
    TODAY("Today"),
    UPCOMING("Upcoming"),
    DONE("Done"),
}

enum class NoteFilter(val label: String) {
    ALL("All"),
    PDF("PDFs"),
    IMAGE("Images"),
    DOC("Docs"),
}

data class FocusTimerState(
    val targetMinutes: Int = 45,
    val remainingSeconds: Int = 45 * 60,
    val isRunning: Boolean = false,
    val isBreakPhase: Boolean = false,
) {
    val totalPhaseSeconds: Int
        get() = if (isBreakPhase) 5 * 60 else targetMinutes * 60

    val progress: Float
        get() = if (totalPhaseSeconds <= 0) 0f else {
            (remainingSeconds.toFloat() / totalPhaseSeconds.toFloat()).coerceIn(0f, 1f)
        }

    val showsHours: Boolean
        get() = remainingSeconds >= 3600

    val formattedTime: String
        get() {
            val safeSeconds = remainingSeconds.coerceAtLeast(0)
            val hours = safeSeconds / 3600
            val mins = (safeSeconds % 3600) / 60
            val secs = safeSeconds % 60
            return if (hours > 0) {
                String.format(Locale.US, "%02d:%02d:%02d", hours, mins, secs)
            } else {
                String.format(Locale.US, "%02d:%02d", mins, secs)
            }
        }

    val formattedDurationLabel: String
        get() = formatMinutesCompact(targetMinutes)

    companion object {
        const val MIN_FOCUS_MINUTES = 1
        const val MAX_FOCUS_MINUTES = 24 * 60 // 24 hours (1440 minutes)

        fun formatMinutesCompact(minutes: Int): String {
            val safe = minutes.coerceIn(MIN_FOCUS_MINUTES, MAX_FOCUS_MINUTES)
            val hrs = safe / 60
            val mins = safe % 60
            return when {
                hrs == 0 -> "$mins min"
                mins == 0 -> "$hrs hr"
                else -> "${hrs}h ${mins}m"
            }
        }
    }
}

data class StudiezDashboardData(
    val profile: UserProfile = UserProfile(),
    val tasks: List<StudyTask> = emptyList(),
    val exams: List<StudyExam> = emptyList(),
    val days: List<TimetableDay> = emptyList(),
    val periods: List<TimetablePeriod> = emptyList(),
    val entries: List<TimetableEntry> = emptyList(),
    val focusSessions: List<FocusSession> = emptyList(),
    val notes: List<StudyNote> = emptyList(),
)

class StudiezViewModel(
    private val repository: StudiezRepository,
    val currentUserId: String,
    initialDisplayName: String,
    initialEmail: String,
) : ViewModel() {

    private val _taskFilter = MutableStateFlow(TaskFilter.ALL)
    val taskFilter: StateFlow<TaskFilter> = _taskFilter.asStateFlow()

    private val _focusState = MutableStateFlow(FocusTimerState())
    val focusState: StateFlow<FocusTimerState> = _focusState.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _selectedCalendarYearMonth = MutableStateFlow(currentYearMonth())
    val selectedCalendarYearMonth: StateFlow<Pair<Int, Int>> = _selectedCalendarYearMonth.asStateFlow()

    private val _selectedDateIso = MutableStateFlow(StudiezRepository.todayIsoDate())
    val selectedDateIso: StateFlow<String> = _selectedDateIso.asStateFlow()

    private val _timerAlertTick = MutableStateFlow(0)
    val timerAlertTick: StateFlow<Int> = _timerAlertTick.asStateFlow()

    private val _liveGlassOpacityPreview = MutableStateFlow<Float?>(null)
    val liveGlassOpacityPreview: StateFlow<Float?> = _liveGlassOpacityPreview.asStateFlow()

    private val _isUploadingNote = MutableStateFlow(false)
    val isUploadingNote: StateFlow<Boolean> = _isUploadingNote.asStateFlow()

    private var timerJob: Job? = null

    private val profileFlow = repository.observeProfile(currentUserId)

    @OptIn(ExperimentalCoroutinesApi::class)
    private val notesFlow = profileFlow
        .map { it?.planTier.equals("Premium", ignoreCase = true) }
        .distinctUntilChanged()
        .flatMapLatest { isPremium ->
            if (isPremium) repository.observeNotes(currentUserId) else flowOf(emptyList())
        }

    private val combinedDataFlow = combine(
        profileFlow,
        repository.observeTasks(currentUserId),
        repository.observeExams(currentUserId),
        repository.observeTimetableDays(currentUserId),
        repository.observeTimetablePeriods(currentUserId),
    ) { profile, tasks, exams, days, periods ->
        PartialBundle(
            profile = profile ?: UserProfile(
                userId = currentUserId,
                displayName = initialDisplayName.ifBlank { "Student" },
                email = initialEmail,
            ),
            tasks = tasks,
            exams = exams,
            days = days,
            periods = periods,
        )
    }.combine(
        combine(
            repository.observeTimetableEntries(currentUserId),
            repository.observeFocusSessions(currentUserId),
            notesFlow,
        ) { entries, sessions, notes -> Triple(entries, sessions, notes) },
    ) { partial, (entries, sessions, notes) ->
        StudiezDashboardData(
            profile = partial.profile,
            tasks = partial.tasks.sortedWith(
                compareBy<StudyTask> { it.completed }
                    .thenBy { it.dueDateIso.ifBlank { "9999-99-99" } },
            ),
            exams = partial.exams.sortedBy { it.examDateIso.ifBlank { "9999-99-99" } },
            days = partial.days,
            periods = partial.periods,
            entries = entries,
            focusSessions = sessions,
            notes = notes,
        )
    }

    val uiState: StateFlow<UiState<StudiezDashboardData>> = combinedDataFlow
        .map<StudiezDashboardData, UiState<StudiezDashboardData>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing STUDIEZ data", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Failed to sync your study workspace."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    init {
        viewModelScope.launch {
            repository.ensureUserProfileAndStarterData(
                userId = currentUserId,
                displayName = initialDisplayName,
                email = initialEmail,
            ).onFailure { err ->
                _statusMessage.value = err.localizedMessage ?: "Could not initialize study workspace."
            }
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun setTaskFilter(filter: TaskFilter) {
        _taskFilter.value = filter
    }

    fun selectCalendarDate(isoDate: String) {
        _selectedDateIso.value = isoDate
    }

    fun shiftCalendarMonth(deltaMonths: Int) {
        val (year, monthZeroBased) = _selectedCalendarYearMonth.value
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, 1)
            add(Calendar.MONTH, deltaMonths)
        }
        _selectedCalendarYearMonth.value = cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
    }

    // --- Task actions ---
    fun addTask(
        title: String,
        subject: String,
        dueDateLabel: String,
        dueDateIso: String,
        priority: TaskPriority,
    ) {
        viewModelScope.launch {
            repository.addTask(currentUserId, title, subject, dueDateLabel, dueDateIso, priority)
                .onSuccess { _statusMessage.value = "Task saved" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not save task" }
        }
    }

    fun toggleTaskCompleted(task: StudyTask) {
        viewModelScope.launch {
            repository.toggleTaskCompleted(currentUserId, task.id, !task.completed)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update task" }
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            repository.deleteTask(currentUserId, taskId)
                .onSuccess { _statusMessage.value = "Task deleted" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not delete task" }
        }
    }

    // --- Exam actions ---
    fun addExam(
        courseCode: String,
        subject: String,
        examDateLabel: String,
        examDateIso: String,
        timeAndRoom: String,
        status: ExamStatus,
    ) {
        viewModelScope.launch {
            repository.addExam(currentUserId, courseCode, subject, examDateLabel, examDateIso, timeAndRoom, status)
                .onSuccess { _statusMessage.value = "Exam scheduled" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not save exam" }
        }
    }

    fun cycleExamStatus(exam: StudyExam) {
        viewModelScope.launch {
            val next = exam.statusEnum.next()
            repository.updateExamStatus(currentUserId, exam.id, next)
                .onSuccess { _statusMessage.value = "${exam.subject}: ${next.displayLabel}" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update status" }
        }
    }

    fun deleteExam(examId: String) {
        viewModelScope.launch {
            repository.deleteExam(currentUserId, examId)
                .onSuccess { _statusMessage.value = "Exam removed" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not delete exam" }
        }
    }

    // --- Timetable actions ---
    fun addDay(currentCount: Int, customName: String? = null) {
        val defaultNames = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
        val nextName = customName?.takeIf { it.isNotBlank() }
            ?: defaultNames.getOrElse(currentCount) { "Day ${currentCount + 1}" }
        viewModelScope.launch {
            repository.addTimetableDay(currentUserId, nextName, currentCount.toLong())
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not add day" }
        }
    }

    fun renameDay(dayId: String, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch {
            repository.renameTimetableDay(currentUserId, dayId, newName)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not rename day" }
        }
    }

    fun deleteDay(dayId: String) {
        viewModelScope.launch {
            repository.deleteTimetableDay(currentUserId, dayId)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not remove day" }
        }
    }

    fun addPeriod(currentCount: Int, customTime: String? = null) {
        val nextIdx = currentCount + 1
        val hour = (8 + currentCount * 2).coerceAtMost(21)
        val time = customTime?.takeIf { it.isNotBlank() } ?: String.format(Locale.US, "%02d:00", hour)
        viewModelScope.launch {
            repository.addTimetablePeriod(
                userId = currentUserId,
                label = "Period $nextIdx · $time",
                shortCode = "P$nextIdx",
                timeLabel = time,
                sortOrder = currentCount.toLong(),
            ).onFailure { _statusMessage.value = it.localizedMessage ?: "Could not add period" }
        }
    }

    fun renamePeriod(periodId: String, newLabel: String, index: Int) {
        if (newLabel.isBlank()) return
        viewModelScope.launch {
            repository.renameTimetablePeriod(currentUserId, periodId, newLabel, index)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not rename period" }
        }
    }

    fun deletePeriod(periodId: String) {
        viewModelScope.launch {
            repository.deleteTimetablePeriod(currentUserId, periodId)
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not remove period" }
        }
    }

    fun saveTimetableCell(
        dayId: String,
        periodId: String,
        subject: String,
        room: String,
        highlighted: Boolean,
        existingEntryId: String?,
    ) {
        viewModelScope.launch {
            repository.upsertTimetableEntry(
                userId = currentUserId,
                dayId = dayId,
                periodId = periodId,
                subject = subject,
                room = room,
                highlighted = highlighted,
                existingEntryId = existingEntryId,
            ).onSuccess {
                _statusMessage.value = if (subject.isBlank()) "Slot cleared" else "Class updated"
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not update timetable cell"
            }
        }
    }

    // --- Focus Timer actions ---
    fun adjustFocusMinutes(delta: Int) {
        if (_focusState.value.isRunning) return
        _focusState.update { state ->
            val updated = (state.targetMinutes + delta).coerceIn(
                FocusTimerState.MIN_FOCUS_MINUTES,
                FocusTimerState.MAX_FOCUS_MINUTES,
            )
            state.copy(
                targetMinutes = updated,
                remainingSeconds = updated * 60,
                isBreakPhase = false,
            )
        }
    }

    fun setFocusMinutes(minutes: Int) {
        if (_focusState.value.isRunning) return
        val updated = minutes.coerceIn(
            FocusTimerState.MIN_FOCUS_MINUTES,
            FocusTimerState.MAX_FOCUS_MINUTES,
        )
        _focusState.update { state ->
            state.copy(
                targetMinutes = updated,
                remainingSeconds = updated * 60,
                isBreakPhase = false,
            )
        }
    }

    fun startFocusTimer() {
        if (_focusState.value.isRunning) return
        _focusState.update { it.copy(isRunning = true) }
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_focusState.value.isRunning && _focusState.value.remainingSeconds > 0) {
                delay(1000L)
                _focusState.update { st ->
                    if (st.remainingSeconds > 0) st.copy(remainingSeconds = st.remainingSeconds - 1) else st
                }
            }
            val finishedState = _focusState.value
            if (finishedState.isRunning && finishedState.remainingSeconds == 0) {
                if (!finishedState.isBreakPhase) {
                    // Log completed focus session to Firestore, then start automatic 5-min break
                    repository.logFocusSession(
                        userId = currentUserId,
                        label = "Deep Focus Session",
                        durationMinutes = finishedState.targetMinutes,
                    )
                    _statusMessage.value = "Logged ${finishedState.targetMinutes}m focus! 5 min break started."
                    _timerAlertTick.update { it + 1 }
                    _focusState.value = finishedState.copy(
                        isBreakPhase = true,
                        remainingSeconds = 5 * 60,
                        isRunning = true,
                    )
                    // Run 5 min break countdown
                    while (_focusState.value.isRunning && _focusState.value.remainingSeconds > 0) {
                        delay(1000L)
                        _focusState.update { st ->
                            if (st.remainingSeconds > 0) st.copy(remainingSeconds = st.remainingSeconds - 1) else st
                        }
                    }
                    if (_focusState.value.isRunning && _focusState.value.remainingSeconds == 0) {
                        _focusState.update {
                            it.copy(
                                isRunning = false,
                                isBreakPhase = false,
                                remainingSeconds = it.targetMinutes * 60,
                            )
                        }
                        _statusMessage.value = "Break complete — ready for next session."
                        _timerAlertTick.update { it + 1 }
                    }
                } else {
                    _focusState.update {
                        it.copy(
                            isRunning = false,
                            isBreakPhase = false,
                            remainingSeconds = it.targetMinutes * 60,
                        )
                    }
                    _statusMessage.value = "Break complete — ready for next session."
                    _timerAlertTick.update { it + 1 }
                }
            }
        }
    }

    fun pauseFocusTimer() {
        timerJob?.cancel()
        _focusState.update { it.copy(isRunning = false) }
    }

    fun resetFocusTimer() {
        timerJob?.cancel()
        _focusState.update {
            it.copy(
                isRunning = false,
                isBreakPhase = false,
                remainingSeconds = it.targetMinutes * 60,
            )
        }
    }

    fun logCurrentSessionEarly() {
        val st = _focusState.value
        val elapsedMinutes = ((st.targetMinutes * 60 - st.remainingSeconds) / 60).coerceAtLeast(1)
        pauseFocusTimer()
        viewModelScope.launch {
            repository.logFocusSession(
                userId = currentUserId,
                label = "Deep Study Session",
                durationMinutes = elapsedMinutes,
            ).onSuccess {
                _statusMessage.value = "Saved ${elapsedMinutes}m study session"
                resetFocusTimer()
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not log session"
            }
        }
    }

    // --- Profile / Settings actions ---
    fun updateDisplayName(name: String) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, displayName = name)
                .onSuccess { _statusMessage.value = "Display name updated" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not save name" }
        }
    }

    fun updateThemePreset(themeName: String, allowPremium: Boolean = false) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                userId = currentUserId,
                themeName = themeName,
                allowPremiumTheme = allowPremium,
            )
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update theme" }
        }
    }

    fun previewGlassOpacity(opacity: Float) {
        _liveGlassOpacityPreview.value = opacity.coerceIn(0f, 1f)
    }

    fun updateGlassOpacity(opacity: Float) {
        val clamped = opacity.coerceIn(0f, 1f)
        _liveGlassOpacityPreview.value = clamped
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, glassOpacity = clamped.toDouble())
                .onSuccess { _liveGlassOpacityPreview.value = null }
                .onFailure {
                    _liveGlassOpacityPreview.value = null
                    _statusMessage.value = it.localizedMessage ?: "Could not update glass opacity"
                }
        }
    }

    fun updateTransitionStyle(style: StudiezTransitionStyle) {
        viewModelScope.launch {
            repository.updateProfilePreferences(currentUserId, transitionStyle = style.label)
                .onSuccess { _statusMessage.value = "Transition: ${style.label}" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update transition" }
        }
    }

    fun updateNotifications(enabled: Boolean, markPromptShown: Boolean = false) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                userId = currentUserId,
                notificationsEnabled = enabled,
                notificationPromptShown = if (markPromptShown) true else null,
            ).onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update notifications" }
        }
    }

    fun updateTimerSignals(soundEnabled: Boolean? = null, vibrationEnabled: Boolean? = null) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                userId = currentUserId,
                timerSoundEnabled = soundEnabled,
                timerVibrationEnabled = vibrationEnabled,
            ).onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update timer signals" }
        }
    }

    fun updateReminderSettings(
        taskRemindersEnabled: Boolean? = null,
        taskReminderLead: String? = null,
        examRemindersEnabled: Boolean? = null,
        examReminderLead: String? = null,
        rescheduledExamAlertsEnabled: Boolean? = null,
    ) {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                userId = currentUserId,
                taskRemindersEnabled = taskRemindersEnabled,
                taskReminderLead = taskReminderLead,
                examRemindersEnabled = examRemindersEnabled,
                examReminderLead = examReminderLead,
                rescheduledExamAlertsEnabled = rescheduledExamAlertsEnabled,
            ).onFailure { _statusMessage.value = it.localizedMessage ?: "Could not update reminders" }
        }
    }

    fun joinPremiumWaitlist() {
        viewModelScope.launch {
            repository.updateProfilePreferences(
                userId = currentUserId,
                premiumWaitlistJoined = true,
            ).onSuccess {
                _statusMessage.value = "You're on the STUDIEZ Premium waitlist!"
            }.onFailure {
                _statusMessage.value = it.localizedMessage ?: "Could not join waitlist"
            }
        }
    }

    fun buildExportPayload(data: StudiezDashboardData): String {
        val root = org.json.JSONObject()
        root.put("app", "STUDIEZ")
        root.put("exportedAt", StudiezRepository.todayIsoDate())
        root.put("displayName", data.profile.displayName)
        root.put("email", data.profile.email)
        root.put("planTier", data.profile.planTier)

        val tasksArr = org.json.JSONArray()
        data.tasks.forEach { t ->
            tasksArr.put(
                org.json.JSONObject()
                    .put("title", t.title)
                    .put("subject", t.subject)
                    .put("dueDateLabel", t.dueDateLabel)
                    .put("dueDateIso", t.dueDateIso)
                    .put("priority", t.priority)
                    .put("completed", t.completed),
            )
        }
        root.put("tasks", tasksArr)

        val examsArr = org.json.JSONArray()
        data.exams.forEach { e ->
            examsArr.put(
                org.json.JSONObject()
                    .put("courseCode", e.courseCode)
                    .put("subject", e.subject)
                    .put("examDateLabel", e.examDateLabel)
                    .put("examDateIso", e.examDateIso)
                    .put("timeAndRoom", e.timeAndRoom)
                    .put("status", e.status),
            )
        }
        root.put("exams", examsArr)

        val entriesArr = org.json.JSONArray()
        data.entries.forEach { entry ->
            entriesArr.put(
                org.json.JSONObject()
                    .put("dayId", entry.dayId)
                    .put("periodId", entry.periodId)
                    .put("subject", entry.subject)
                    .put("room", entry.room),
            )
        }
        root.put("timetableEntries", entriesArr)

        val sessionsArr = org.json.JSONArray()
        data.focusSessions.forEach { s ->
            sessionsArr.put(
                org.json.JSONObject()
                    .put("label", s.label)
                    .put("durationMinutes", s.durationMinutes)
                    .put("dateIso", s.dateIso),
            )
        }
        root.put("focusSessions", sessionsArr)
        return root.toString(2)
    }

    fun uploadNote(
        context: Context,
        uri: Uri,
        preferredType: NoteFileType? = null,
    ) {
        if (_isUploadingNote.value) return
        viewModelScope.launch {
            _isUploadingNote.value = true
            try {
                val imported = StudyNoteStorage.importNoteFromUri(context, uri, preferredType)
                imported.fold(
                    onSuccess = { payload ->
                        repository.addNote(currentUserId, payload)
                            .onSuccess {
                                _statusMessage.value = "Uploaded ${payload.title}"
                            }
                            .onFailure { err ->
                                StudyNoteStorage.deleteLocalFile(context, payload.localFileName)
                                _statusMessage.value = err.localizedMessage ?: "Could not save note"
                            }
                    },
                    onFailure = { err ->
                        _statusMessage.value = err.localizedMessage ?: "Could not import selected file"
                    },
                )
            } finally {
                _isUploadingNote.value = false
            }
        }
    }

    fun deleteNote(
        context: Context,
        note: StudyNote,
    ) {
        viewModelScope.launch {
            repository.deleteNote(currentUserId, note.id)
                .onSuccess {
                    StudyNoteStorage.deleteLocalFile(context, note.localFileName)
                    _statusMessage.value = "Removed ${note.title}"
                }
                .onFailure { err ->
                    _statusMessage.value = err.localizedMessage ?: "Could not remove note"
                }
        }
    }

    fun showInfoMessage(message: String) {
        _statusMessage.value = message
    }

    fun resetAllData() {
        viewModelScope.launch {
            repository.resetAllUserData(currentUserId)
                .onSuccess { _statusMessage.value = "Study data cleared" }
                .onFailure { _statusMessage.value = it.localizedMessage ?: "Could not reset data" }
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    private data class PartialBundle(
        val profile: UserProfile,
        val tasks: List<StudyTask>,
        val exams: List<StudyExam>,
        val days: List<TimetableDay>,
        val periods: List<TimetablePeriod>,
    )

    companion object {
        private const val TAG = "StudiezVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        private fun currentYearMonth(): Pair<Int, Int> {
            val cal = Calendar.getInstance()
            return cal.get(Calendar.YEAR) to cal.get(Calendar.MONTH)
        }

        fun computeDaysUntil(isoDate: String): Int {
            return try {
                val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val target = fmt.parse(isoDate) ?: return 0
                val todayStart = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                val diffMillis = target.time - todayStart
                (diffMillis / (1000L * 60L * 60L * 24L)).toInt().coerceAtLeast(0)
            } catch (_: Exception) {
                0
            }
        }

        fun formatTodayHeader(): String {
            val fmt = SimpleDateFormat("EEEE, MMM d", Locale.US)
            return fmt.format(Date())
        }
    }
}
