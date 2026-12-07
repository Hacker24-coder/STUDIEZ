package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TaskPriority(val displayLabel: String, val shortLabel: String) {
    LOW("Low", "Low"),
    MED("Medium", "Med"),
    HIGH("High", "High");

    companion object {
        fun fromRaw(raw: String): TaskPriority =
            entries.firstOrNull { it.name == raw } ?: MED
    }
}

enum class ExamStatus(val displayLabel: String) {
    SCHEDULED("Scheduled"),
    IN_PROGRESS("In progress"),
    READY("Ready");

    fun next(): ExamStatus = when (this) {
        SCHEDULED -> IN_PROGRESS
        IN_PROGRESS -> READY
        READY -> SCHEDULED
    }

    companion object {
        fun fromRaw(raw: String): ExamStatus =
            entries.firstOrNull { it.name == raw } ?: SCHEDULED
    }
}

enum class StudiezThemePreset(
    val label: String,
    val subtitle: String,
    val themesPageSubtitle: String,
    val isPremium: Boolean,
) {
    CHARCOAL("Charcoal", "Dark mode", "Dark mode", false),
    OFF_WHITE("Off-white", "Light mode", "Light mode · Free", false),
    ORANGE_BLACK("Orange & Black", "Premium · dark", "OLED pure black contrast", true),
    ORANGE_WHITE("Orange & White", "Premium · light", "Warm daylight paper mode", true);

    companion object {
        fun fromLabel(raw: String): StudiezThemePreset = when {
            raw.equals("Off-white", ignoreCase = true) -> OFF_WHITE
            raw.equals("Orange & Black", ignoreCase = true) -> ORANGE_BLACK
            raw.equals("Orange & White", ignoreCase = true) -> ORANGE_WHITE
            else -> CHARCOAL
        }
    }
}

val TASK_REMINDER_OPTIONS = listOf(
    "Same day",
    "1 day before",
    "2 days before",
    "1 week before",
)

val EXAM_REMINDER_OPTIONS = listOf(
    "1 day before",
    "3 days before",
    "1 week before",
    "2 weeks before",
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Student",
    val email: String = "",
    val themeName: String = StudiezThemePreset.CHARCOAL.label,
    val glassOpacity: Double = 0.75,
    val notificationsEnabled: Boolean = true,
    val notificationPromptShown: Boolean = false,
    val timerSoundEnabled: Boolean = true,
    val timerVibrationEnabled: Boolean = true,
    val taskRemindersEnabled: Boolean = true,
    val taskReminderLead: String = "1 day before",
    val examRemindersEnabled: Boolean = true,
    val examReminderLead: String = "3 days before",
    val rescheduledExamAlertsEnabled: Boolean = true,
    val premiumWaitlistJoined: Boolean = false,
    val planTier: String = "Free",
    val weeklyTaskGoal: Long = 18L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class StudyTask(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val subject: String = "",
    val dueDateLabel: String = "",
    val dueDateIso: String = "",
    val priority: String = TaskPriority.MED.name,
    val completed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val priorityEnum: TaskPriority get() = TaskPriority.fromRaw(priority)
}

@Keep
@IgnoreExtraProperties
data class StudyExam(
    @DocumentId val id: String = "",
    val userId: String = "",
    val courseCode: String = "",
    val subject: String = "",
    val examDateLabel: String = "",
    val examDateIso: String = "",
    val timeAndRoom: String = "",
    val status: String = ExamStatus.SCHEDULED.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val statusEnum: ExamStatus get() = ExamStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class TimetableDay(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val shortLabel: String = "",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TimetablePeriod(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val shortCode: String = "",
    val timeLabel: String = "",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class TimetableEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dayId: String = "",
    val periodId: String = "",
    val subject: String = "",
    val room: String = "",
    val highlighted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FocusSession(
    @DocumentId val id: String = "",
    val userId: String = "",
    val label: String = "",
    val durationMinutes: Long = 25L,
    val dateIso: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)
