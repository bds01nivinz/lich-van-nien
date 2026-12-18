package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Checklist
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.TaskEntity
import com.example.lockscreen.LockScreenService
import com.example.ui.components.TaskEditorDialog
import com.example.ui.components.ThemedBackdrop
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MonthCalendarScreen
import com.example.ui.screens.TasksScreen
import com.example.ui.screens.ThemeCustomizerScreen
import com.example.ui.theme.LichVanNienTheme
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate

private enum class AppDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
) {
    HOME("home", R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home),
    CALENDAR("calendar", R.string.nav_calendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    TASKS("tasks", R.string.nav_tasks, Icons.Filled.Checklist, Icons.Outlined.Checklist),
    THEMES("themes", R.string.nav_themes, Icons.Filled.Palette, Icons.Outlined.Palette)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LichVanNienRoot()
        }
    }
}

@Composable
fun LichVanNienRoot(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val activeTheme by viewModel.activeDisplayTheme.collectAsStateWithLifecycle()
    val savedTheme by viewModel.savedThemeConfig.collectAsStateWithLifecycle()
    val draftTheme by viewModel.draftThemeConfig.collectAsStateWithLifecycle()
    val lockscreenEnabled by viewModel.lockscreenEnabled.collectAsStateWithLifecycle()
    val currentDateTime by viewModel.currentDateTime.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val displayedMonth by viewModel.displayedMonth.collectAsStateWithLifecycle()
    val selectedDayInfo by viewModel.selectedDayInfo.collectAsStateWithLifecycle()
    val weekTasks by viewModel.weekTasks.collectAsStateWithLifecycle()
    val pendingTasks by viewModel.pendingTasks.collectAsStateWithLifecycle()
    val completedTasks by viewModel.completedTasks.collectAsStateWithLifecycle()
    val allTasks by viewModel.allTasks.collectAsStateWithLifecycle()

    LaunchedEffect(lockscreenEnabled) {
        val flagActive = com.example.data.preferences.ThemePreferencesRepository.isLockscreenFlagActive(context)
        if (flagActive) {
            if (!lockscreenEnabled) {
                viewModel.setLockscreenEnabled(true)
            }
            runCatching { LockScreenService.start(context) }
        } else if (lockscreenEnabled) {
            viewModel.setLockscreenEnabled(false)
        }
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    var editingTask by remember { mutableStateOf<TaskEntity?>(null) }
    var isTaskDialogVisible by remember { mutableStateOf(false) }
    var editorDefaultDate by remember { mutableStateOf(selectedDate) }

    val navigateTo: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openNewTaskDialog: (LocalDate) -> Unit = { date ->
        editingTask = null
        editorDefaultDate = date
        isTaskDialogVisible = true
    }

    val openEditTaskDialog: (TaskEntity) -> Unit = { task ->
        editingTask = task
        editorDefaultDate = LocalDate.ofEpochDay(task.dateEpochDay)
        isTaskDialogVisible = true
    }

    LichVanNienTheme(themeConfig = activeTheme) {
        ThemedBackdrop(overrideConfig = activeTheme) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 600.dp

                Row(modifier = Modifier.fillMaxSize()) {
                    if (useNavigationRail) {
                        NavigationRail(
                            containerColor = Color(activeTheme.cardColorArgb).copy(alpha = 0.88f),
                            modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing)
                        ) {
                            AppDestination.entries.forEach { dest ->
                                val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTo(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                            contentDescription = stringResource(dest.labelRes)
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    modifier = Modifier.testTag("nav_rail_${dest.route}")
                                )
                            }
                        }
                    }

                    Scaffold(
                        modifier = Modifier.weight(1f),
                        containerColor = Color.Transparent,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        bottomBar = {
                            if (!useNavigationRail) {
                                NavigationBar(
                                    containerColor = Color(activeTheme.cardColorArgb).copy(alpha = 0.92f),
                                    contentColor = MaterialTheme.colorScheme.onSurface
                                ) {
                                    AppDestination.entries.forEach { dest ->
                                        val selected = currentDestination?.hierarchy?.any { it.route == dest.route } == true
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { navigateTo(dest.route) },
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                    contentDescription = stringResource(dest.labelRes)
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = stringResource(dest.labelRes),
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            },
                                            modifier = Modifier.testTag("nav_bar_${dest.route}")
                                        )
                                    }
                                }
                            }
                        }
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = AppDestination.HOME.route,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable(AppDestination.HOME.route) {
                                HomeScreen(
                                    currentDateTime = currentDateTime,
                                    selectedDate = selectedDate,
                                    dayInfo = selectedDayInfo,
                                    weekTasks = weekTasks,
                                    onSelectDate = viewModel::selectDate,
                                    onJumpToToday = viewModel::jumpToToday,
                                    onAddTaskForDate = openNewTaskDialog,
                                    onEditTask = openEditTaskDialog,
                                    onDeleteTask = { task ->
                                        viewModel.deleteTask(task.id)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Đã xóa \"${task.title}\"")
                                        }
                                    },
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    onOpenThemeCustomizer = { navigateTo(AppDestination.THEMES.route) },
                                    lockscreenEnabled = lockscreenEnabled,
                                    onToggleLockscreen = viewModel::setLockscreenEnabled,
                                    showPinnedCard = activeTheme.showPinnedCard,
                                    onTogglePinnedCard = viewModel::setShowPinnedCard,
                                    contentPadding = innerPadding
                                )
                            }

                            composable(AppDestination.CALENDAR.route) {
                                MonthCalendarScreen(
                                    displayedMonth = displayedMonth,
                                    selectedDate = selectedDate,
                                    today = currentDateTime.toLocalDate(),
                                    selectedDayInfo = selectedDayInfo,
                                    allTasks = allTasks,
                                    onChangeMonth = viewModel::changeMonth,
                                    onSelectDate = viewModel::selectDate,
                                    onJumpToToday = viewModel::jumpToToday,
                                    onAddTaskForDate = openNewTaskDialog,
                                    onEditTask = openEditTaskDialog,
                                    onDeleteTask = { task ->
                                        viewModel.deleteTask(task.id)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Đã xóa \"${task.title}\"")
                                        }
                                    },
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    contentPadding = innerPadding
                                )
                            }

                            composable(AppDestination.TASKS.route) {
                                TasksScreen(
                                    pendingTasks = pendingTasks,
                                    weekTasks = weekTasks,
                                    completedTasks = completedTasks,
                                    selectedDate = selectedDate,
                                    onAddTask = openNewTaskDialog,
                                    onEditTask = openEditTaskDialog,
                                    onDeleteTask = { task ->
                                        viewModel.deleteTask(task.id)
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Đã xóa \"${task.title}\"")
                                        }
                                    },
                                    onToggleTask = viewModel::toggleTaskCompleted,
                                    contentPadding = innerPadding
                                )
                            }

                            composable(AppDestination.THEMES.route) {
                                ThemeCustomizerScreen(
                                    currentDateTime = currentDateTime,
                                    dayInfo = selectedDayInfo,
                                    savedTheme = savedTheme,
                                    draftTheme = draftTheme,
                                    lockscreenEnabled = lockscreenEnabled,
                                    onToggleLockscreen = viewModel::setLockscreenEnabled,
                                    onTogglePinnedCard = viewModel::setShowPinnedCard,
                                    onBeginEditing = viewModel::beginThemeEditing,
                                    onSelectPreset = viewModel::selectDraftPreset,
                                    onUpdateDraft = viewModel::updateDraftTheme,
                                    onImportGalleryImage = viewModel::importGalleryWallpaper,
                                    onImportQrImage = viewModel::importQrImage,
                                    onImportCustomFont = viewModel::importCustomFont,
                                    onApplyTheme = {
                                        viewModel.applyDraftTheme()
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar("Đã áp dụng và lưu giao diện")
                                        }
                                    },
                                    onDiscardTheme = viewModel::discardDraftTheme,
                                    contentPadding = innerPadding
                                )
                            }
                        }
                    }
                }
            }
        }

        if (isTaskDialogVisible) {
            TaskEditorDialog(
                initialTask = editingTask,
                defaultDate = editorDefaultDate,
                onDismiss = { isTaskDialogVisible = false },
                onSave = { task ->
                    viewModel.saveTask(task)
                    isTaskDialogVisible = false
                    coroutineScope.launch {
                        snackbarHostState.showSnackbar(
                            if (editingTask == null) "Đã thêm lịch nhắc việc" else "Đã cập nhật công việc"
                        )
                    }
                }
            )
        }
    }
}
