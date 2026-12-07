package com.example.widgets

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import com.example.MainActivity
import com.example.data.StudiezRepository
import com.example.data.TaskPriority
import com.example.viewmodel.StudiezDashboardData
import com.example.viewmodel.StudiezViewModel
import org.json.JSONArray
import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

const val EXTRA_WIDGET_ROUTE = "studiez_widget_route"
const val EXTRA_WIDGET_QUICK_ADD_TASK = "studiez_widget_quick_add_task"

private const val PREFS_NAME = "studiez_widget_cache"
private const val KEY_SNAPSHOT_JSON = "snapshot_json"

data class WidgetTaskItem(
    val title: String,
    val meta: String,
    val isHighPriority: Boolean,
)

data class WidgetExamSummary(
    val courseCode: String,
    val subject: String,
    val countdownLabel: String,
    val details: String,
)

data class WidgetClassItem(
    val time: String,
    val subject: String,
    val room: String,
)

data class StudiezWidgetSnapshot(
    val pendingTaskCount: Int = 0,
    val topTasks: List<WidgetTaskItem> = emptyList(),
    val nextExam: WidgetExamSummary? = null,
    val todayDayLabel: String = currentWeekdayShort(),
    val todayClasses: List<WidgetClassItem> = emptyList(),
    val todayFocusMinutes: Long = 0L,
    val todayFocusSessionCount: Int = 0,
)

object StudiezWidgetStore {

    fun syncFromDashboard(context: Context, data: StudiezDashboardData) {
        val appContext = context.applicationContext
        val todayIso = StudiezRepository.todayIsoDate()

        val openTasks = data.tasks.filter { !it.completed }
        val topTasks = openTasks.take(3).map { task ->
            val meta = task.dueDateLabel.ifBlank { task.subject }
            WidgetTaskItem(
                title = task.title,
                meta = meta,
                isHighPriority = task.priorityEnum == TaskPriority.HIGH,
            )
        }

        val nextExam = data.exams.firstOrNull()?.let { exam ->
            val daysLeft = StudiezViewModel.computeDaysUntil(exam.examDateIso)
            val countdown = when (daysLeft) {
                0 -> "Today"
                1 -> "1d"
                else -> "${daysLeft}d"
            }
            val details = listOf(exam.examDateLabel, exam.timeAndRoom)
                .filter { it.isNotBlank() }
                .joinToString(" · ")
            WidgetExamSummary(
                courseCode = exam.courseCode.ifBlank { "NEXT EXAM" }.uppercase(Locale.US),
                subject = exam.subject,
                countdownLabel = countdown,
                details = details.ifBlank { "Scheduled exam" },
            )
        }

        val todayDayIndex = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            else -> 0
        }
        val activeDay = data.days.getOrNull(todayDayIndex) ?: data.days.firstOrNull()
        val periodMap = data.periods.associateBy { it.id }
        val todayClasses = if (activeDay != null) {
            data.entries
                .filter { it.dayId == activeDay.id && it.subject.isNotBlank() }
                .sortedBy { periodMap[it.periodId]?.sortOrder ?: Long.MAX_VALUE }
                .take(3)
                .map { entry ->
                    val period = periodMap[entry.periodId]
                    WidgetClassItem(
                        time = period?.timeLabel?.ifBlank { period.shortCode } ?: "Class",
                        subject = entry.subject,
                        room = entry.room.ifBlank { "TBA" },
                    )
                }
        } else {
            emptyList()
        }

        val todaySessions = data.focusSessions.filter { it.dateIso == todayIso }
        val snapshot = StudiezWidgetSnapshot(
            pendingTaskCount = openTasks.size,
            topTasks = topTasks,
            nextExam = nextExam,
            todayDayLabel = (activeDay?.shortLabel?.ifBlank { activeDay.name.take(3) }
                ?: currentWeekdayShort()).uppercase(Locale.US),
            todayClasses = todayClasses,
            todayFocusMinutes = todaySessions.sumOf { it.durationMinutes },
            todayFocusSessionCount = todaySessions.size,
        )

        saveSnapshot(appContext, snapshot)
        refreshAllWidgets(appContext)
    }

    fun clearAll(context: Context) {
        val appContext = context.applicationContext
        appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(KEY_SNAPSHOT_JSON)
            .apply()
        refreshAllWidgets(appContext)
    }

    fun loadSnapshot(context: Context): StudiezWidgetSnapshot {
        val raw = context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SNAPSHOT_JSON, null)
            ?: return StudiezWidgetSnapshot()

        return runCatching {
            val root = JSONObject(raw)
            val tasksArr = root.optJSONArray("topTasks") ?: JSONArray()
            val tasks = (0 until tasksArr.length()).map { i ->
                val obj = tasksArr.getJSONObject(i)
                WidgetTaskItem(
                    title = obj.optString("title"),
                    meta = obj.optString("meta"),
                    isHighPriority = obj.optBoolean("isHighPriority", false),
                )
            }

            val examObj = root.optJSONObject("nextExam")
            val nextExam = examObj?.let {
                WidgetExamSummary(
                    courseCode = it.optString("courseCode", "NEXT EXAM"),
                    subject = it.optString("subject"),
                    countdownLabel = it.optString("countdownLabel", "—"),
                    details = it.optString("details"),
                )
            }

            val classesArr = root.optJSONArray("todayClasses") ?: JSONArray()
            val classes = (0 until classesArr.length()).map { i ->
                val obj = classesArr.getJSONObject(i)
                WidgetClassItem(
                    time = obj.optString("time"),
                    subject = obj.optString("subject"),
                    room = obj.optString("room"),
                )
            }

            StudiezWidgetSnapshot(
                pendingTaskCount = root.optInt("pendingTaskCount", 0),
                topTasks = tasks,
                nextExam = nextExam,
                todayDayLabel = root.optString("todayDayLabel", currentWeekdayShort()),
                todayClasses = classes,
                todayFocusMinutes = root.optLong("todayFocusMinutes", 0L),
                todayFocusSessionCount = root.optInt("todayFocusSessionCount", 0),
            )
        }.getOrElse { StudiezWidgetSnapshot() }
    }

    fun refreshAllWidgets(context: Context) {
        val appContext = context.applicationContext
        val manager = AppWidgetManager.getInstance(appContext)

        updateProvider(appContext, manager, StudiezTasksWidgetProvider::class.java) { id ->
            StudiezTasksWidgetProvider.updateWidget(appContext, manager, id)
        }
        updateProvider(appContext, manager, StudiezExamWidgetProvider::class.java) { id ->
            StudiezExamWidgetProvider.updateWidget(appContext, manager, id)
        }
        updateProvider(appContext, manager, StudiezTimetableWidgetProvider::class.java) { id ->
            StudiezTimetableWidgetProvider.updateWidget(appContext, manager, id)
        }
        updateProvider(appContext, manager, StudiezFocusWidgetProvider::class.java) { id ->
            StudiezFocusWidgetProvider.updateWidget(appContext, manager, id)
        }
    }

    fun launchPendingIntent(
        context: Context,
        route: String,
        quickAddTask: Boolean = false,
        requestCode: Int,
    ): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_WIDGET_ROUTE, route)
            putExtra(EXTRA_WIDGET_QUICK_ADD_TASK, quickAddTask)
        }
        return PendingIntent.getActivity(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun saveSnapshot(context: Context, snapshot: StudiezWidgetSnapshot) {
        val root = JSONObject().apply {
            put("pendingTaskCount", snapshot.pendingTaskCount)
            put("todayDayLabel", snapshot.todayDayLabel)
            put("todayFocusMinutes", snapshot.todayFocusMinutes)
            put("todayFocusSessionCount", snapshot.todayFocusSessionCount)

            val tasksArr = JSONArray()
            snapshot.topTasks.forEach { t ->
                tasksArr.put(
                    JSONObject().apply {
                        put("title", t.title)
                        put("meta", t.meta)
                        put("isHighPriority", t.isHighPriority)
                    },
                )
            }
            put("topTasks", tasksArr)

            snapshot.nextExam?.let { e ->
                put(
                    "nextExam",
                    JSONObject().apply {
                        put("courseCode", e.courseCode)
                        put("subject", e.subject)
                        put("countdownLabel", e.countdownLabel)
                        put("details", e.details)
                    },
                )
            }

            val classesArr = JSONArray()
            snapshot.todayClasses.forEach { c ->
                classesArr.put(
                    JSONObject().apply {
                        put("time", c.time)
                        put("subject", c.subject)
                        put("room", c.room)
                    },
                )
            }
            put("todayClasses", classesArr)
        }

        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_SNAPSHOT_JSON, root.toString())
            .apply()
    }

    private fun <T> updateProvider(
        context: Context,
        manager: AppWidgetManager,
        providerClass: Class<T>,
        updater: (Int) -> Unit,
    ) {
        val ids = manager.getAppWidgetIds(ComponentName(context, providerClass))
        ids.forEach(updater)
    }
}

private fun currentWeekdayShort(): String = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
    Calendar.MONDAY -> "MON"
    Calendar.TUESDAY -> "TUE"
    Calendar.WEDNESDAY -> "WED"
    Calendar.THURSDAY -> "THU"
    Calendar.FRIDAY -> "FRI"
    Calendar.SATURDAY -> "SAT"
    else -> "SUN"
}
