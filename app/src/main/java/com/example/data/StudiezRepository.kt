package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class StudiezRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id),
        ),
    )

    private fun requireMatchingUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        return uid
    }

    private fun isAuthorizedPremiumAccount(): Boolean {
        val signedInEmail = auth.currentUser?.email?.trim().orEmpty()
        return signedInEmail.equals(AUTHORIZED_PREMIUM_EMAIL, ignoreCase = true)
    }

    private fun userDoc(userId: String) = db.collection("users").document(userId)

    private fun <T> observeSubcollection(
        userId: String,
        subcollection: String,
        clazz: Class<T>,
    ): Flow<List<T>> = flow {
        val uid = requireMatchingUserId(userId)
        val path = "users/$uid/$subcollection"
        emitAll(
            userDoc(uid).collection(subcollection)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(clazz, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireMatchingUserId(userId)
        val path = "users/$uid"
        emitAll(
            userDoc(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                        )
                    } else {
                        null
                    }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observeTasks(userId: String): Flow<List<StudyTask>> =
        observeSubcollection(userId, "tasks", StudyTask::class.java)

    fun observeExams(userId: String): Flow<List<StudyExam>> =
        observeSubcollection(userId, "exams", StudyExam::class.java)

    fun observeTimetableDays(userId: String): Flow<List<TimetableDay>> =
        observeSubcollection(userId, "timetableDays", TimetableDay::class.java)
            .map { list -> list.sortedBy { it.sortOrder } }

    fun observeTimetablePeriods(userId: String): Flow<List<TimetablePeriod>> =
        observeSubcollection(userId, "timetablePeriods", TimetablePeriod::class.java)
            .map { list -> list.sortedBy { it.sortOrder } }

    fun observeTimetableEntries(userId: String): Flow<List<TimetableEntry>> =
        observeSubcollection(userId, "timetableEntries", TimetableEntry::class.java)

    fun observeFocusSessions(userId: String): Flow<List<FocusSession>> =
        observeSubcollection(userId, "focusSessions", FocusSession::class.java)

    fun observeNotes(userId: String): Flow<List<StudyNote>> =
        observeSubcollection(userId, "notes", StudyNote::class.java)
            .map { list -> list.sortedByDescending { it.createdAt?.seconds ?: 0L } }

    suspend fun ensureUserProfileAndStarterData(
        userId: String,
        displayName: String,
        email: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUserId(userId)
            val isAuthorizedPremium = isAuthorizedPremiumAccount()
            val snapshot = userDoc(uid).get().await()
            if (snapshot.exists()) {
                val existingTier = snapshot.getString("planTier").orEmpty()
                if (isAuthorizedPremium && !existingTier.equals("Premium", ignoreCase = true)) {
                    userDoc(uid)
                        .update(
                            mapOf(
                                "planTier" to "Premium",
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                        .await()
                }
                return Result.success(Unit)
            }

            val safeName = displayName.trim().ifBlank { "Student" }.take(60)
            val safeEmail = email.trim().take(120)
            val batch = db.batch()
            val nowTs = FieldValue.serverTimestamp()

            batch.set(
                userDoc(uid),
                mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "themeName" to StudiezThemePreset.ORANGE_BLACK.label,
                    "glassOpacity" to 0.75,
                    "transitionStyle" to StudiezTransitionStyle.FLUID_SLIDE_FADE.label,
                    "notificationsEnabled" to true,
                    "notificationPromptShown" to false,
                    "timerSoundEnabled" to true,
                    "timerVibrationEnabled" to true,
                    "taskRemindersEnabled" to true,
                    "taskReminderLead" to "1 day before",
                    "examRemindersEnabled" to true,
                    "examReminderLead" to "3 days before",
                    "rescheduledExamAlertsEnabled" to true,
                    "premiumWaitlistJoined" to false,
                    "planTier" to if (isAuthorizedPremium) "Premium" else "Free",
                    "weeklyTaskGoal" to 18L,
                    "createdAt" to nowTs,
                    "updatedAt" to nowTs,
                ),
            )

            // Clean-slate account: zero pre-filled tasks, exams, classes, or focus logs.
            // Only provide an empty Mon-Fri / P1-P4 weekly timetable grid ready to tap and fill.
            val days = listOf(
                Triple("day_mon", "Monday", "Mon"),
                Triple("day_tue", "Tuesday", "Tue"),
                Triple("day_wed", "Wednesday", "Wed"),
                Triple("day_thu", "Thursday", "Thu"),
                Triple("day_fri", "Friday", "Fri"),
            )
            days.forEachIndexed { idx, (id, name, shortLabel) ->
                batch.set(
                    userDoc(uid).collection("timetableDays").document(id),
                    mapOf(
                        "userId" to uid,
                        "name" to name,
                        "shortLabel" to shortLabel,
                        "sortOrder" to idx.toLong(),
                        "createdAt" to nowTs,
                        "updatedAt" to nowTs,
                    ),
                )
            }

            val periods = listOf(
                listOf("period_1", "Period 1 · 08:30", "P1", "08:30"),
                listOf("period_2", "Period 2 · 10:00", "P2", "10:00"),
                listOf("period_3", "Period 3 · 11:45", "P3", "11:45"),
                listOf("period_4", "Period 4 · 14:00", "P4", "14:00"),
            )
            periods.forEachIndexed { idx, p ->
                batch.set(
                    userDoc(uid).collection("timetablePeriods").document(p[0]),
                    mapOf(
                        "userId" to uid,
                        "label" to p[1],
                        "shortCode" to p[2],
                        "timeLabel" to p[3],
                        "sortOrder" to idx.toLong(),
                        "createdAt" to nowTs,
                        "updatedAt" to nowTs,
                    ),
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        userId: String,
        displayName: String? = null,
        themeName: String? = null,
        glassOpacity: Double? = null,
        transitionStyle: String? = null,
        notificationsEnabled: Boolean? = null,
        notificationPromptShown: Boolean? = null,
        timerSoundEnabled: Boolean? = null,
        timerVibrationEnabled: Boolean? = null,
        taskRemindersEnabled: Boolean? = null,
        taskReminderLead: String? = null,
        examRemindersEnabled: Boolean? = null,
        examReminderLead: String? = null,
        rescheduledExamAlertsEnabled: Boolean? = null,
        premiumWaitlistJoined: Boolean? = null,
        allowPremiumTheme: Boolean = false,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUserId(userId)
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            displayName?.let {
                val trimmed = it.trim().take(60)
                require(trimmed.isNotEmpty()) { "Display name cannot be empty." }
                updates["displayName"] = trimmed
            }
            themeName?.let {
                val preset = StudiezThemePreset.fromLabel(it)
                if (!preset.isPremium || allowPremiumTheme) {
                    updates["themeName"] = preset.label
                }
            }
            glassOpacity?.let {
                updates["glassOpacity"] = it.coerceIn(0.0, 1.0)
            }
            transitionStyle?.let {
                updates["transitionStyle"] = StudiezTransitionStyle.fromLabel(it).label
            }
            notificationsEnabled?.let { updates["notificationsEnabled"] = it }
            notificationPromptShown?.let { updates["notificationPromptShown"] = it }
            timerSoundEnabled?.let { updates["timerSoundEnabled"] = it }
            timerVibrationEnabled?.let { updates["timerVibrationEnabled"] = it }
            taskRemindersEnabled?.let { updates["taskRemindersEnabled"] = it }
            taskReminderLead?.let { updates["taskReminderLead"] = it.trim().take(30) }
            examRemindersEnabled?.let { updates["examRemindersEnabled"] = it }
            examReminderLead?.let { updates["examReminderLead"] = it.trim().take(30) }
            rescheduledExamAlertsEnabled?.let { updates["rescheduledExamAlertsEnabled"] = it }
            premiumWaitlistJoined?.let { updates["premiumWaitlistJoined"] = it }

            userDoc(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addTask(
        userId: String,
        title: String,
        subject: String,
        dueDateLabel: String,
        dueDateIso: String,
        priority: TaskPriority,
    ): Result<Unit> {
        var path = "users/$userId/tasks"
        return try {
            val uid = requireMatchingUserId(userId)
            val cleanTitle = title.trim().take(120)
            require(cleanTitle.isNotEmpty()) { "Please enter a task title." }
            val docRef = userDoc(uid).collection("tasks").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to cleanTitle,
                    "subject" to subject.trim().take(60),
                    "dueDateLabel" to dueDateLabel.trim().ifBlank { "Today" }.take(40),
                    "dueDateIso" to dueDateIso.trim().ifBlank { todayIsoDate() }.take(16),
                    "priority" to priority.name,
                    "completed" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun toggleTaskCompleted(
        userId: String,
        taskId: String,
        completed: Boolean,
    ): Result<Unit> {
        val path = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireMatchingUserId(userId)
            require(taskId.isNotBlank()) { "Task ID cannot be blank." }
            userDoc(uid).collection("tasks").document(taskId).update(
                mapOf(
                    "completed" to completed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTask(userId: String, taskId: String): Result<Unit> {
        val path = "users/$userId/tasks/$taskId"
        return try {
            val uid = requireMatchingUserId(userId)
            require(taskId.isNotBlank()) { "Task ID cannot be blank." }
            userDoc(uid).collection("tasks").document(taskId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addExam(
        userId: String,
        courseCode: String,
        subject: String,
        examDateLabel: String,
        examDateIso: String,
        timeAndRoom: String,
        status: ExamStatus,
    ): Result<Unit> {
        var path = "users/$userId/exams"
        return try {
            val uid = requireMatchingUserId(userId)
            val cleanSubject = subject.trim().take(120)
            require(cleanSubject.isNotEmpty()) { "Please enter an exam subject." }
            val cleanDateLabel = examDateLabel.trim().ifBlank { shortDateLabel(7) }.take(40)
            val docRef = userDoc(uid).collection("exams").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "courseCode" to courseCode.trim().take(30),
                    "subject" to cleanSubject,
                    "examDateLabel" to cleanDateLabel,
                    "examDateIso" to examDateIso.trim().ifBlank { offsetIsoDate(7) }.take(16),
                    "timeAndRoom" to timeAndRoom.trim().take(60),
                    "status" to status.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateExamStatus(
        userId: String,
        examId: String,
        status: ExamStatus,
    ): Result<Unit> {
        val path = "users/$userId/exams/$examId"
        return try {
            val uid = requireMatchingUserId(userId)
            require(examId.isNotBlank()) { "Exam ID cannot be blank." }
            userDoc(uid).collection("exams").document(examId).update(
                mapOf(
                    "status" to status.name,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteExam(userId: String, examId: String): Result<Unit> {
        val path = "users/$userId/exams/$examId"
        return try {
            val uid = requireMatchingUserId(userId)
            require(examId.isNotBlank()) { "Exam ID cannot be blank." }
            userDoc(uid).collection("exams").document(examId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addTimetableDay(
        userId: String,
        name: String,
        sortOrder: Long,
    ): Result<Unit> {
        var path = "users/$userId/timetableDays"
        return try {
            val uid = requireMatchingUserId(userId)
            val cleanName = name.trim().ifBlank { "Day ${sortOrder + 1}" }.take(40)
            val shortLabel = cleanName.take(3).ifBlank { "Day" }
            val docRef = userDoc(uid).collection("timetableDays").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "shortLabel" to shortLabel,
                    "sortOrder" to sortOrder.coerceIn(0L, 50L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun renameTimetableDay(
        userId: String,
        dayId: String,
        newName: String,
    ): Result<Unit> {
        val path = "users/$userId/timetableDays/$dayId"
        return try {
            val uid = requireMatchingUserId(userId)
            val cleanName = newName.trim().take(40)
            require(cleanName.isNotEmpty()) { "Day name cannot be empty." }
            userDoc(uid).collection("timetableDays").document(dayId).update(
                mapOf(
                    "name" to cleanName,
                    "shortLabel" to cleanName.take(3),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTimetableDay(userId: String, dayId: String): Result<Unit> {
        val path = "users/$userId/timetableDays/$dayId"
        return try {
            val uid = requireMatchingUserId(userId)
            userDoc(uid).collection("timetableDays").document(dayId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun addTimetablePeriod(
        userId: String,
        label: String,
        shortCode: String,
        timeLabel: String,
        sortOrder: Long,
    ): Result<Unit> {
        var path = "users/$userId/timetablePeriods"
        return try {
            val uid = requireMatchingUserId(userId)
            val cleanLabel = label.trim().ifBlank { "Period ${sortOrder + 1}" }.take(40)
            val cleanCode = shortCode.trim().ifBlank { "P${sortOrder + 1}" }.take(10)
            val docRef = userDoc(uid).collection("timetablePeriods").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "label" to cleanLabel,
                    "shortCode" to cleanCode,
                    "timeLabel" to timeLabel.trim().take(20),
                    "sortOrder" to sortOrder.coerceIn(0L, 50L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun renameTimetablePeriod(
        userId: String,
        periodId: String,
        newLabel: String,
        fallbackIndex: Int,
    ): Result<Unit> {
        val path = "users/$userId/timetablePeriods/$periodId"
        return try {
            val uid = requireMatchingUserId(userId)
            val cleanLabel = newLabel.trim().take(40)
            require(cleanLabel.isNotEmpty()) { "Period label cannot be empty." }
            val parts = cleanLabel.split("·", "-", "|").map { it.trim() }.filter { it.isNotEmpty() }
            val shortCode = if (parts.isNotEmpty()) {
                val first = parts[0]
                if (first.startsWith("Period ", ignoreCase = true)) {
                    "P" + first.removePrefix("Period ").removePrefix("period ").trim().take(4)
                } else {
                    first.take(6)
                }
            } else {
                "P${fallbackIndex + 1}"
            }
            val timeLabel = parts.getOrNull(1)?.take(20) ?: ""
            userDoc(uid).collection("timetablePeriods").document(periodId).update(
                mapOf(
                    "label" to cleanLabel,
                    "shortCode" to shortCode.ifBlank { "P${fallbackIndex + 1}" }.take(10),
                    "timeLabel" to timeLabel,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteTimetablePeriod(userId: String, periodId: String): Result<Unit> {
        val path = "users/$userId/timetablePeriods/$periodId"
        return try {
            val uid = requireMatchingUserId(userId)
            userDoc(uid).collection("timetablePeriods").document(periodId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun upsertTimetableEntry(
        userId: String,
        dayId: String,
        periodId: String,
        subject: String,
        room: String,
        highlighted: Boolean,
        existingEntryId: String?,
    ): Result<Unit> {
        val safeDocId = existingEntryId?.takeIf { it.isNotBlank() } ?: "${dayId}_${periodId}"
        val path = "users/$userId/timetableEntries/$safeDocId"
        return try {
            val uid = requireMatchingUserId(userId)
            val docRef = userDoc(uid).collection("timetableEntries").document(safeDocId)
            val cleanSubject = subject.trim().take(60)
            val cleanRoom = room.trim().take(40)
            if (cleanSubject.isEmpty()) {
                docRef.delete().await()
            } else if (existingEntryId != null) {
                docRef.update(
                    mapOf(
                        "subject" to cleanSubject,
                        "room" to cleanRoom,
                        "highlighted" to highlighted,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dayId" to dayId,
                        "periodId" to periodId,
                        "subject" to cleanSubject,
                        "room" to cleanRoom,
                        "highlighted" to highlighted,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun logFocusSession(
        userId: String,
        label: String,
        durationMinutes: Int,
        dateIso: String = todayIsoDate(),
    ): Result<Unit> {
        var path = "users/$userId/focusSessions"
        return try {
            val uid = requireMatchingUserId(userId)
            val safeDuration = durationMinutes.coerceIn(1, 240).toLong()
            val safeLabel = label.trim().ifBlank { "Deep Study Session" }.take(80)
            val docRef = userDoc(uid).collection("focusSessions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "label" to safeLabel,
                    "durationMinutes" to safeDuration,
                    "dateIso" to dateIso.take(16),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun addNote(
        userId: String,
        payload: ImportedNotePayload,
    ): Result<Unit> {
        var path = "users/$userId/notes"
        return try {
            val uid = requireMatchingUserId(userId)
            val safeTitle = payload.title.trim().ifBlank { "Untitled Note" }.take(140)
            val safeMime = payload.mimeType.trim().ifBlank { "application/octet-stream" }.take(100)
            val safeLocalFile = payload.localFileName.trim().take(140)
            require(safeLocalFile.isNotEmpty()) { "Note file reference missing." }
            val docRef = userDoc(uid).collection("notes").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "fileType" to payload.fileType.name,
                    "mimeType" to safeMime,
                    "sizeBytes" to payload.sizeBytes.coerceIn(0L, 52_428_800L),
                    "localFileName" to safeLocalFile,
                    "pageCount" to payload.pageCount.coerceIn(0, 2000).toLong(),
                    "textExcerpt" to payload.textExcerpt.take(800),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteNote(
        userId: String,
        noteId: String,
    ): Result<Unit> {
        val path = "users/$userId/notes/$noteId"
        return try {
            val uid = requireMatchingUserId(userId)
            userDoc(uid).collection("notes").document(noteId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun resetAllUserData(userId: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireMatchingUserId(userId)
            val collections = listOf(
                "tasks",
                "exams",
                "timetableEntries",
                "focusSessions",
            )
            val batch = db.batch()
            for (col in collections) {
                val snap = userDoc(uid).collection(col).get().await()
                for (doc in snap.documents) {
                    batch.delete(doc.reference)
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private data class EntrySeed(
        val dayId: String,
        val periodId: String,
        val subject: String,
        val room: String,
        val highlighted: Boolean,
    )

    companion object {
        const val AUTHORIZED_PREMIUM_EMAIL = "hsaravanan.mks2409@gmail.com"

        fun todayIsoDate(): String {
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(Date())
        }

        fun offsetIsoDate(daysOffset: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, daysOffset)
            val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            return fmt.format(cal.time)
        }

        fun shortDateLabel(daysOffset: Int): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, daysOffset)
            val fmt = SimpleDateFormat("MMM d", Locale.US)
            return fmt.format(cal.time)
        }
    }
}
