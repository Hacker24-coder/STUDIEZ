package com.example.widgets

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.view.View
import android.widget.RemoteViews
import com.example.R

class StudiezTasksWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val snapshot = StudiezWidgetStore.loadSnapshot(context)
            val views = RemoteViews(context.packageName, R.layout.widget_tasks)

            val subtitle = when (snapshot.pendingTaskCount) {
                0 -> "All clear"
                1 -> "1 pending task"
                else -> "${snapshot.pendingTaskCount} pending tasks"
            }
            views.setTextViewText(R.id.widget_tasks_subtitle, subtitle)

            views.setOnClickPendingIntent(
                R.id.widget_tasks_root,
                StudiezWidgetStore.launchPendingIntent(
                    context = context,
                    route = "tasks",
                    quickAddTask = false,
                    requestCode = 2001,
                ),
            )
            views.setOnClickPendingIntent(
                R.id.widget_tasks_add_btn,
                StudiezWidgetStore.launchPendingIntent(
                    context = context,
                    route = "tasks",
                    quickAddTask = true,
                    requestCode = 2002,
                ),
            )

            if (snapshot.topTasks.isEmpty()) {
                views.setViewVisibility(R.id.widget_tasks_empty, View.VISIBLE)
                views.setViewVisibility(R.id.widget_tasks_list, View.GONE)
            } else {
                views.setViewVisibility(R.id.widget_tasks_empty, View.GONE)
                views.setViewVisibility(R.id.widget_tasks_list, View.VISIBLE)

                val rows = listOf(
                    Triple(R.id.widget_task_row_1, R.id.widget_task_title_1, R.id.widget_task_meta_1) to R.id.widget_task_dot_1,
                    Triple(R.id.widget_task_row_2, R.id.widget_task_title_2, R.id.widget_task_meta_2) to R.id.widget_task_dot_2,
                    Triple(R.id.widget_task_row_3, R.id.widget_task_title_3, R.id.widget_task_meta_3) to R.id.widget_task_dot_3,
                )

                rows.forEachIndexed { idx, (ids, dotId) ->
                    val task = snapshot.topTasks.getOrNull(idx)
                    if (task != null) {
                        views.setViewVisibility(ids.first, View.VISIBLE)
                        views.setTextViewText(ids.second, task.title)
                        views.setTextViewText(ids.third, task.meta)
                        views.setImageViewResource(
                            dotId,
                            if (task.isHighPriority) R.drawable.widget_dot_orange else R.drawable.widget_dot_muted,
                        )
                    } else {
                        views.setViewVisibility(ids.first, View.GONE)
                    }
                }
            }

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}

class StudiezExamWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val snapshot = StudiezWidgetStore.loadSnapshot(context)
            val views = RemoteViews(context.packageName, R.layout.widget_next_exam)

            val exam = snapshot.nextExam
            if (exam != null) {
                views.setTextViewText(R.id.widget_exam_kicker, exam.courseCode)
                views.setTextViewText(R.id.widget_exam_countdown, exam.countdownLabel)
                views.setTextViewText(R.id.widget_exam_subject, exam.subject)
                views.setTextViewText(R.id.widget_exam_details, exam.details)
            } else {
                views.setTextViewText(R.id.widget_exam_kicker, "NEXT EXAM")
                views.setTextViewText(R.id.widget_exam_countdown, "—")
                views.setTextViewText(R.id.widget_exam_subject, "No exams scheduled")
                views.setTextViewText(R.id.widget_exam_details, "Tap to add your upcoming exam countdown")
            }

            views.setOnClickPendingIntent(
                R.id.widget_exam_root,
                StudiezWidgetStore.launchPendingIntent(
                    context = context,
                    route = "exams",
                    requestCode = 2003,
                ),
            )

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}

class StudiezTimetableWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val snapshot = StudiezWidgetStore.loadSnapshot(context)
            val views = RemoteViews(context.packageName, R.layout.widget_timetable)

            views.setTextViewText(R.id.widget_timetable_day, snapshot.todayDayLabel)

            if (snapshot.todayClasses.isEmpty()) {
                views.setViewVisibility(R.id.widget_timetable_empty, View.VISIBLE)
                views.setViewVisibility(R.id.widget_timetable_list, View.GONE)
            } else {
                views.setViewVisibility(R.id.widget_timetable_empty, View.GONE)
                views.setViewVisibility(R.id.widget_timetable_list, View.VISIBLE)

                val rows = listOf(
                    Triple(R.id.widget_class_row_1, R.id.widget_class_time_1, R.id.widget_class_subject_1) to R.id.widget_class_room_1,
                    Triple(R.id.widget_class_row_2, R.id.widget_class_time_2, R.id.widget_class_subject_2) to R.id.widget_class_room_2,
                    Triple(R.id.widget_class_row_3, R.id.widget_class_time_3, R.id.widget_class_subject_3) to R.id.widget_class_room_3,
                )

                rows.forEachIndexed { idx, (ids, roomId) ->
                    val item = snapshot.todayClasses.getOrNull(idx)
                    if (item != null) {
                        views.setViewVisibility(ids.first, View.VISIBLE)
                        views.setTextViewText(ids.second, item.time)
                        views.setTextViewText(ids.third, item.subject)
                        views.setTextViewText(roomId, item.room)
                    } else {
                        views.setViewVisibility(ids.first, View.GONE)
                    }
                }
            }

            views.setOnClickPendingIntent(
                R.id.widget_timetable_root,
                StudiezWidgetStore.launchPendingIntent(
                    context = context,
                    route = "timetable",
                    requestCode = 2004,
                ),
            )

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}

class StudiezFocusWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { id -> updateWidget(context, appWidgetManager, id) }
    }

    companion object {
        fun updateWidget(context: Context, manager: AppWidgetManager, appWidgetId: Int) {
            val snapshot = StudiezWidgetStore.loadSnapshot(context)
            val views = RemoteViews(context.packageName, R.layout.widget_focus)

            views.setTextViewText(R.id.widget_focus_minutes, "${snapshot.todayFocusMinutes}m")
            val sessionLabel = when (snapshot.todayFocusSessionCount) {
                0 -> "No sessions today"
                1 -> "1 session logged"
                else -> "${snapshot.todayFocusSessionCount} sessions logged"
            }
            views.setTextViewText(R.id.widget_focus_sessions, sessionLabel)

            val launchFocus = StudiezWidgetStore.launchPendingIntent(
                context = context,
                route = "focus",
                requestCode = 2005,
            )
            views.setOnClickPendingIntent(R.id.widget_focus_root, launchFocus)
            views.setOnClickPendingIntent(R.id.widget_focus_start_btn, launchFocus)

            manager.updateAppWidget(appWidgetId, views)
        }
    }
}
