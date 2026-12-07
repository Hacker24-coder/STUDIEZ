package com.example

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.media.AudioManager
import android.media.ToneGenerator
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.AiAssistantUiState
import com.example.ai.StudiezAiViewModel
import com.example.ai.configureAppCheck
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOutWithCleanup
import com.example.data.StudiezRepository
import com.example.data.StudiezThemePreset
import com.example.data.TimetableDay
import com.example.data.TimetableEntry
import com.example.data.TimetablePeriod
import com.example.ui.components.AddExamBottomSheet
import com.example.ui.components.AddTaskBottomSheet
import com.example.ui.components.BottomNavTab
import com.example.ui.components.EditTimetableCellSheet
import com.example.ui.components.NotificationPromptDialog
import com.example.ui.components.StudiezBottomNavBar
import com.example.ui.components.StudiezGeometricLogo
import com.example.ui.components.StudiezGlassCard
import com.example.ui.components.StudiezSecondaryButton
import com.example.ui.components.StudiezSideDrawerContent
import com.example.ui.components.StudiezTopBar
import com.example.ui.screens.AccountSecurityScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CalendarScreen
import com.example.ui.screens.EditTimetableScreen
import com.example.ui.screens.ExamsScreen
import com.example.ui.screens.FocusTimerScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.PricingScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.ThemesScreen
import com.example.ui.screens.TimetableScreen
import com.example.ui.theme.LocalStudiezColors
import com.example.ui.theme.StudiezTheme
import com.example.viewmodel.StudiezDashboardData
import com.example.viewmodel.StudiezViewModel
import com.example.viewmodel.UiState
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val ROUTE_HOME = "home"
private const val ROUTE_TASKS = "tasks"
private const val ROUTE_TIMETABLE = "timetable"
private const val ROUTE_EDIT_TIMETABLE = "edit_timetable"
private const val ROUTE_EXAMS = "exams"
private const val ROUTE_CALENDAR = "calendar"
private const val ROUTE_FOCUS = "focus"
private const val ROUTE_NOTES = "notes"
private const val ROUTE_PRICING = "pricing"
private const val ROUTE_THEMES = "themes"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_ACCOUNT_SECURITY = "account_security"
private const val ROUTE_AI_ASSISTANT = "ai_assistant"

private data class CellEditTarget(
    val day: TimetableDay,
    val period: TimetablePeriod,
    val entry: TimetableEntry?,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Must run synchronously before any Firebase service or Compose UI initializes.
        configureAppCheck(this, intent)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            StudiezRootApp()
        }
    }
}

@Composable
private fun StudiezRootApp() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showSplash by rememberSaveable { mutableStateOf(true) }
    val currentUser by remember { Firebase.auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {},
            onUnauthenticated = {},
            scope = scope,
        )
    }

    when {
        showSplash -> {
            StudiezTheme {
                SplashScreen(onFinished = { showSplash = false })
            }
        }

        currentUser == null -> {
            StudiezTheme {
                AuthScreen(onAuthSuccess = {})
            }
        }

        else -> {
            val signedInUser = currentUser!!
            key(signedInUser.uid) {
                StudiezAuthenticatedApp(
                    user = signedInUser,
                    onSignOut = {
                        signOutWithCleanup(
                            credentialManager = credentialManager,
                            scope = scope,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun StudiezAuthenticatedApp(
    user: FirebaseUser,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val viewModel: StudiezViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY]!!
                StudiezViewModel(
                    repository = StudiezRepository(app),
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName.orEmpty(),
                    initialEmail = user.email.orEmpty(),
                )
            }
        },
    )
    val aiViewModel: StudiezAiViewModel = viewModel(key = "${user.uid}_ai")

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val aiUiState by aiViewModel.uiState.collectAsStateWithLifecycle()
    val taskFilter by viewModel.taskFilter.collectAsStateWithLifecycle()
    val focusState by viewModel.focusState.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val calendarYearMonth by viewModel.selectedCalendarYearMonth.collectAsStateWithLifecycle()
    val selectedDateIso by viewModel.selectedDateIso.collectAsStateWithLifecycle()
    val timerAlertTick by viewModel.timerAlertTick.collectAsStateWithLifecycle()

    val successData = (uiState as? UiState.Success<StudiezDashboardData>)?.data
    val themeName = successData?.profile?.themeName ?: StudiezThemePreset.CHARCOAL.label
    val glassOpacity = successData?.profile?.glassOpacity?.toFloat() ?: 0.75f
    val isLightTheme = themeName.equals(StudiezThemePreset.OFF_WHITE.label, ignoreCase = true)

    LaunchedEffect(isLightTheme) {
        val activity = context as? ComponentActivity ?: return@LaunchedEffect
        val barStyle = if (isLightTheme) {
            SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        } else {
            SystemBarStyle.dark(AndroidColor.TRANSPARENT)
        }
        activity.enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
    }

    StudiezTheme(
        themeName = themeName,
        glassOpacity = glassOpacity,
    ) {
        when (val state = uiState) {
            is UiState.Loading -> {
                StudiezLoadingSurface()
            }

            is UiState.Error -> {
                StudiezErrorSurface(
                    message = state.message,
                    onSignOut = onSignOut,
                )
            }

            is UiState.Success -> {
                StudiezWorkspaceShell(
                    data = state.data,
                    viewModel = viewModel,
                    aiViewModel = aiViewModel,
                    aiUiState = aiUiState,
                    taskFilter = taskFilter,
                    focusState = focusState,
                    statusMessage = statusMessage,
                    calendarYearMonth = calendarYearMonth,
                    selectedDateIso = selectedDateIso,
                    timerAlertTick = timerAlertTick,
                    onSignOut = onSignOut,
                )
            }
        }
    }
}

@Composable
private fun StudiezWorkspaceShell(
    data: StudiezDashboardData,
    viewModel: StudiezViewModel,
    aiViewModel: StudiezAiViewModel,
    aiUiState: AiAssistantUiState,
    taskFilter: com.example.viewmodel.TaskFilter,
    focusState: com.example.viewmodel.FocusTimerState,
    statusMessage: String?,
    calendarYearMonth: Pair<Int, Int>,
    selectedDateIso: String,
    timerAlertTick: Int,
    onSignOut: () -> Unit,
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val extended = LocalStudiezColors.current

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_HOME

    var showAddTaskSheet by remember { mutableStateOf(false) }
    var showAddExamSheet by remember { mutableStateOf(false) }
    var cellEditTarget by remember { mutableStateOf<CellEditTarget?>(null) }
    var showManualNotifPrompt by remember { mutableStateOf(false) }
    var dismissedAutoNotifPrompt by rememberSaveable { mutableStateOf(false) }

    val shouldShowAutoNotifPrompt =
        data.profile.id.isNotEmpty() && !data.profile.notificationPromptShown && !dismissedAutoNotifPrompt

    val promptPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        dismissedAutoNotifPrompt = true
        showManualNotifPrompt = false
        viewModel.updateNotifications(enabled = granted, markPromptShown = true)
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(timerAlertTick) {
        if (timerAlertTick > 0) {
            if (data.profile.timerSoundEnabled) {
                playTimerChime()
            }
            if (data.profile.timerVibrationEnabled) {
                triggerTimerVibration(context)
            }
        }
    }

    fun navigateTopLevel(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun openSecondaryRoute(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    val topLevelRoutes = setOf(
        ROUTE_HOME,
        ROUTE_TASKS,
        ROUTE_TIMETABLE,
        ROUTE_EXAMS,
        ROUTE_FOCUS,
        ROUTE_CALENDAR,
    )
    val drawerRoutes = topLevelRoutes + ROUTE_NOTES
    val showBottomChrome = currentRoute in topLevelRoutes

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = currentRoute in drawerRoutes,
        drawerContent = {
            StudiezSideDrawerContent(
                currentRoute = currentRoute,
                profile = data.profile,
                onNavigate = { route ->
                    scope.launch { drawerState.close() }
                    when (route) {
                        ROUTE_SETTINGS, ROUTE_PRICING, ROUTE_THEMES, ROUTE_AI_ASSISTANT -> openSecondaryRoute(route)
                        ROUTE_NOTES -> navigateTopLevel(ROUTE_NOTES)
                        else -> navigateTopLevel(route)
                    }
                },
                onClose = { scope.launch { drawerState.close() } },
            )
        },
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surface),
        ) {
            val isWideScreen = maxWidth >= 720.dp
            val bottomClearance = if (isWideScreen) 24.dp else 92.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (isWideScreen && showBottomChrome) {
                    StudiezAdaptiveNavigationRail(
                        currentRoute = currentRoute,
                        onNavigate = { route ->
                            if (route == ROUTE_SETTINGS) {
                                openSecondaryRoute(ROUTE_SETTINGS)
                            } else {
                                navigateTopLevel(route)
                            }
                        },
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        composable(ROUTE_HOME) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                StudiezTopBar(
                                    title = stringResource(R.string.app_name),
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onAiClick = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                                )
                                HomeDashboardScreen(
                                    data = data,
                                    onQuickAddTask = { showAddTaskSheet = true },
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    onOpenTasks = { navigateTopLevel(ROUTE_TASKS) },
                                    onOpenExams = { navigateTopLevel(ROUTE_EXAMS) },
                                    onOpenFocus = { navigateTopLevel(ROUTE_FOCUS) },
                                    onOpenTimetable = { navigateTopLevel(ROUTE_TIMETABLE) },
                                )
                            }
                        }

                        composable(ROUTE_TASKS) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                StudiezTopBar(
                                    title = stringResource(R.string.nav_tasks),
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onAiClick = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                                )
                                TasksScreen(
                                    tasks = data.tasks,
                                    activeFilter = taskFilter,
                                    onSelectFilter = viewModel::setTaskFilter,
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    onDeleteTask = viewModel::deleteTask,
                                    onOpenAddTask = { showAddTaskSheet = true },
                                )
                            }
                        }

                        composable(ROUTE_TIMETABLE) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                StudiezTopBar(
                                    title = stringResource(R.string.nav_timetable),
                                    onMenuClick = { scope.launch { drawerState.open() } },
                                    onAiClick = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                                )
                                TimetableScreen(
                                    days = data.days,
                                    periods = data.periods,
                                    entries = data.entries,
                                    onEditTableClick = { openSecondaryRoute(ROUTE_EDIT_TIMETABLE) },
                                    onCellClick = { day, period, entry ->
                                        cellEditTarget = CellEditTarget(day, period, entry)
                                    },
                                )
                            }
                        }

                        composable(ROUTE_EDIT_TIMETABLE) {
                            EditTimetableScreen(
                                days = data.days,
                                periods = data.periods,
                                onBack = { navController.popBackStack() },
                                onAddDay = { viewModel.addDay(data.days.size) },
                                onRenameDay = viewModel::renameDay,
                                onDeleteDay = viewModel::deleteDay,
                                onAddPeriod = { viewModel.addPeriod(data.periods.size) },
                                onRenamePeriod = viewModel::renamePeriod,
                                onDeletePeriod = viewModel::deletePeriod,
                            )
                        }

                        composable(ROUTE_EXAMS) {
                            ExamsScreen(
                                exams = data.exams,
                                bottomContentPadding = bottomClearance,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenPremiumSheet = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                                onAddExamClick = { showAddExamSheet = true },
                                onCycleStatus = viewModel::cycleExamStatus,
                                onDeleteExam = viewModel::deleteExam,
                            )
                        }

                        composable(ROUTE_CALENDAR) {
                            CalendarScreen(
                                yearMonth = calendarYearMonth,
                                selectedDateIso = selectedDateIso,
                                tasks = data.tasks,
                                exams = data.exams,
                                days = data.days,
                                periods = data.periods,
                                entries = data.entries,
                                focusSessions = data.focusSessions,
                                bottomContentPadding = bottomClearance,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenPremiumSheet = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                                onShiftMonth = viewModel::shiftCalendarMonth,
                                onSelectDate = viewModel::selectCalendarDate,
                                onToggleTask = viewModel::toggleTaskCompleted,
                                onAddTaskClick = { showAddTaskSheet = true },
                            )
                        }

                        composable(ROUTE_FOCUS) {
                            FocusTimerScreen(
                                focusState = focusState,
                                focusSessions = data.focusSessions,
                                bottomContentPadding = bottomClearance,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onOpenPremiumSheet = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                                onAdjustMinutes = viewModel::adjustFocusMinutes,
                                onStart = viewModel::startFocusTimer,
                                onPause = viewModel::pauseFocusTimer,
                                onReset = viewModel::resetFocusTimer,
                                onLogEarly = viewModel::logCurrentSessionEarly,
                            )
                        }

                        composable(ROUTE_NOTES) {
                            NotesScreen(
                                waitlistJoined = data.profile.premiumWaitlistJoined,
                                onOpenDrawer = { scope.launch { drawerState.open() } },
                                onJoinWaitlist = viewModel::joinPremiumWaitlist,
                                onOpenAiAssistant = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                            )
                        }

                        composable(ROUTE_PRICING) {
                            PricingScreen(
                                waitlistJoined = data.profile.premiumWaitlistJoined,
                                onBack = { navController.popBackStack() },
                                onJoinWaitlist = viewModel::joinPremiumWaitlist,
                                onOpenThemes = { openSecondaryRoute(ROUTE_THEMES) },
                                onOpenAiAssistant = { openSecondaryRoute(ROUTE_AI_ASSISTANT) },
                            )
                        }

                        composable(ROUTE_THEMES) {
                            ThemesScreen(
                                activeThemeName = data.profile.themeName,
                                waitlistJoined = data.profile.premiumWaitlistJoined,
                                onBack = { navController.popBackStack() },
                                onSelectTheme = { preset ->
                                    if (!preset.isPremium) {
                                        viewModel.updateThemePreset(preset.label)
                                    } else {
                                        viewModel.joinPremiumWaitlist()
                                    }
                                },
                                onJoinWaitlist = viewModel::joinPremiumWaitlist,
                            )
                        }

                        composable(ROUTE_AI_ASSISTANT) {
                            AiAssistantScreen(
                                uiState = aiUiState,
                                openTaskCount = data.tasks.count { !it.completed },
                                upcomingExamCount = data.exams.size,
                                onBack = { navController.popBackStack() },
                                onSendMessage = { text, bitmap, label ->
                                    aiViewModel.sendMessage(
                                        userText = text,
                                        dashboardData = data,
                                        attachedBitmap = bitmap,
                                        attachedLabel = label,
                                    )
                                },
                                onClearChat = aiViewModel::clearConversation,
                                onDismissError = aiViewModel::dismissError,
                            )
                        }

                        composable(ROUTE_SETTINGS) {
                            SettingsScreen(
                                profile = data.profile,
                                onBack = { navController.popBackStack() },
                                onUpdateDisplayName = viewModel::updateDisplayName,
                                onUpdateThemePreset = viewModel::updateThemePreset,
                                onUpdateGlassOpacity = viewModel::updateGlassOpacity,
                                onOpenThemes = { openSecondaryRoute(ROUTE_THEMES) },
                                onUpdateTimerSignals = viewModel::updateTimerSignals,
                                onUpdateNotifications = { enabled ->
                                    viewModel.updateNotifications(enabled = enabled, markPromptShown = true)
                                },
                                onShowNotificationPrompt = { showManualNotifPrompt = true },
                                onUpdateReminderSettings = viewModel::updateReminderSettings,
                                onOpenAccountSecurity = { openSecondaryRoute(ROUTE_ACCOUNT_SECURITY) },
                                onExportData = {
                                    val payload = viewModel.buildExportPayload(data)
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, "STUDIEZ Study Data Export")
                                        putExtra(Intent.EXTRA_TEXT, payload)
                                    }
                                    context.startActivity(
                                        Intent.createChooser(shareIntent, "Export STUDIEZ data"),
                                    )
                                },
                                onResetData = viewModel::resetAllData,
                                onLogout = onSignOut,
                            )
                        }

                        composable(ROUTE_ACCOUNT_SECURITY) {
                            AccountSecurityScreen(
                                profile = data.profile,
                                onBack = { navController.popBackStack() },
                                onLogout = onSignOut,
                            )
                        }
                    }

                    // Floating Bottom Nav Bar on compact/medium viewports
                    if (!isWideScreen && showBottomChrome) {
                        StudiezBottomNavBar(
                            currentRoute = currentRoute,
                            onSelectTab = { tab -> navigateTopLevel(tab.route) },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }

                    // Status Snackbar floating cleanly above the nav bar
                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(
                                start = 20.dp,
                                end = 20.dp,
                                bottom = if (!isWideScreen && showBottomChrome) 88.dp else 20.dp,
                            ),
                    ) { snackbarData ->
                        Snackbar(
                            snackbarData = snackbarData,
                            containerColor = extended.surfaceElevated,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            shape = RoundedCornerShape(16.dp),
                        )
                    }
                }
            }
        }
    }

    if (showAddTaskSheet) {
        AddTaskBottomSheet(
            onDismiss = { showAddTaskSheet = false },
            onSave = { title, subject, dueLabel, dueIso, priority ->
                viewModel.addTask(title, subject, dueLabel, dueIso, priority)
                showAddTaskSheet = false
            },
        )
    }

    if (showAddExamSheet) {
        AddExamBottomSheet(
            onDismiss = { showAddExamSheet = false },
            onSave = { courseCode, subject, dateLabel, dateIso, timeAndRoom, status ->
                viewModel.addExam(courseCode, subject, dateLabel, dateIso, timeAndRoom, status)
                showAddExamSheet = false
            },
        )
    }

    val editTarget = cellEditTarget
    if (editTarget != null) {
        EditTimetableCellSheet(
            dayName = editTarget.day.name,
            periodLabel = editTarget.period.label,
            initialSubject = editTarget.entry?.subject.orEmpty(),
            initialRoom = editTarget.entry?.room.orEmpty(),
            initialHighlighted = editTarget.entry?.highlighted == true,
            onDismiss = { cellEditTarget = null },
            onSave = { subject, room, highlighted ->
                viewModel.saveTimetableCell(
                    dayId = editTarget.day.id,
                    periodId = editTarget.period.id,
                    subject = subject,
                    room = room,
                    highlighted = highlighted,
                    existingEntryId = editTarget.entry?.id,
                )
                cellEditTarget = null
            },
        )
    }

    if (shouldShowAutoNotifPrompt || showManualNotifPrompt) {
        NotificationPromptDialog(
            onEnable = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.POST_NOTIFICATIONS,
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        dismissedAutoNotifPrompt = true
                        showManualNotifPrompt = false
                        viewModel.updateNotifications(enabled = true, markPromptShown = true)
                    } else {
                        promptPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                } else {
                    dismissedAutoNotifPrompt = true
                    showManualNotifPrompt = false
                    viewModel.updateNotifications(enabled = true, markPromptShown = true)
                }
            },
            onDismiss = {
                dismissedAutoNotifPrompt = true
                showManualNotifPrompt = false
                viewModel.updateNotifications(enabled = false, markPromptShown = true)
            },
        )
    }
}

private suspend fun playTimerChime() {
    runCatching {
        val tone = ToneGenerator(AudioManager.STREAM_NOTIFICATION, 75)
        try {
            tone.startTone(ToneGenerator.TONE_PROP_BEEP2, 320)
            delay(360L)
        } finally {
            tone.release()
        }
    }
}

private fun triggerTimerVibration(context: Context) {
    runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            vm?.defaultVibrator?.vibrate(
                VibrationEffect.createOneShot(220L, VibrationEffect.DEFAULT_AMPLITUDE),
            )
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(
                    VibrationEffect.createOneShot(220L, VibrationEffect.DEFAULT_AMPLITUDE),
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(220L)
            }
        }
    }
}

@Composable
private fun StudiezAdaptiveNavigationRail(
    currentRoute: String,
    onNavigate: (String) -> Unit,
) {
    val extended = LocalStudiezColors.current
    val primary = MaterialTheme.colorScheme.primary

    NavigationRail(
        containerColor = extended.surfaceCard.copy(alpha = 0.90f),
        contentColor = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxHeight()
            .statusBarsPadding()
            .navigationBarsPadding(),
        header = {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(extended.surfaceBlack)
                    .border(1.dp, extended.glassBorder, RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center,
            ) {
                StudiezGeometricLogo(
                    modifier = Modifier.size(28.dp),
                    animated = false,
                )
            }
        },
    ) {
        BottomNavTab.entries.forEach { tab ->
            val selected = currentRoute == tab.route
            NavigationRailItem(
                selected = selected,
                onClick = { onNavigate(tab.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) tab.filledIcon else tab.outlinedIcon,
                        contentDescription = stringResource(tab.labelRes),
                    )
                },
                label = {
                    Text(
                        text = stringResource(tab.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = primary,
                    selectedTextColor = primary,
                    indicatorColor = primary.copy(alpha = 0.16f),
                    unselectedIconColor = extended.onSurfaceMuted,
                    unselectedTextColor = extended.onSurfaceMuted,
                ),
                modifier = Modifier.testTag("rail_item_${tab.route}"),
            )
        }

        val calSelected = currentRoute == ROUTE_CALENDAR
        NavigationRailItem(
            selected = calSelected,
            onClick = { onNavigate(ROUTE_CALENDAR) },
            icon = {
                Icon(
                    imageVector = if (calSelected) Icons.Rounded.CalendarMonth else Icons.Outlined.CalendarMonth,
                    contentDescription = stringResource(R.string.nav_calendar),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_calendar),
                    style = MaterialTheme.typography.labelSmall,
                )
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = primary,
                selectedTextColor = primary,
                indicatorColor = primary.copy(alpha = 0.16f),
                unselectedIconColor = extended.onSurfaceMuted,
                unselectedTextColor = extended.onSurfaceMuted,
            ),
            modifier = Modifier.testTag("rail_item_calendar"),
        )

        Spacer(Modifier.weight(1f))

        val settingsSelected = currentRoute == ROUTE_SETTINGS
        NavigationRailItem(
            selected = settingsSelected,
            onClick = { onNavigate(ROUTE_SETTINGS) },
            icon = {
                Icon(
                    imageVector = if (settingsSelected) Icons.Rounded.Settings else Icons.Outlined.Settings,
                    contentDescription = stringResource(R.string.nav_settings),
                )
            },
            label = {
                Text(
                    text = stringResource(R.string.nav_settings),
                    style = MaterialTheme.typography.labelSmall,
                )
            },
            colors = NavigationRailItemDefaults.colors(
                selectedIconColor = primary,
                selectedTextColor = primary,
                indicatorColor = primary.copy(alpha = 0.16f),
                unselectedIconColor = extended.onSurfaceMuted,
                unselectedTextColor = extended.onSurfaceMuted,
            ),
            modifier = Modifier.testTag("rail_item_settings"),
        )
    }
}

@Composable
private fun StudiezLoadingSurface() {
    val extended = LocalStudiezColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(extended.surfaceBlack)
                    .border(1.dp, extended.glassBorder, RoundedCornerShape(22.dp)),
                contentAlignment = Alignment.Center,
            ) {
                StudiezGeometricLogo(
                    modifier = Modifier.size(48.dp),
                    animated = false,
                )
            }
            CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = "Syncing your study workspace...",
                style = MaterialTheme.typography.bodyMedium,
                color = extended.onSurfaceMuted,
            )
        }
    }
}

@Composable
private fun StudiezErrorSurface(
    message: String,
    onSignOut: () -> Unit,
) {
    val extended = LocalStudiezColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        StudiezGlassCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(24.dp),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.CloudOff,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp),
                )
                Text(
                    text = "Unable to sync STUDIEZ",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extended.onSurfaceMuted,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(4.dp))
                StudiezSecondaryButton(
                    text = stringResource(R.string.log_out),
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                    testTagName = "error_sign_out_button",
                )
            }
        }
    }
}
