package `in`.wizhy.calmtask.ui.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.ui.screens.lists.ListEditorSheet
import `in`.wizhy.calmtask.ui.screens.taskeditor.TaskEditorSheet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.data.repository.InMemorySettingsRepository
import `in`.wizhy.calmtask.data.repository.SettingsRepository
import `in`.wizhy.calmtask.data.repository.TaskListRepository
import `in`.wizhy.calmtask.data.repository.TaskRepository
import `in`.wizhy.calmtask.domain.model.ThemeMode
import `in`.wizhy.calmtask.domain.model.UserPreferences
import `in`.wizhy.calmtask.ui.components.CalmAuroraBackground
import `in`.wizhy.calmtask.ui.components.CalmFloatingBottomBar
import `in`.wizhy.calmtask.ui.components.CalmNavigationRail
import `in`.wizhy.calmtask.ui.components.CalmSnackbarHost
import `in`.wizhy.calmtask.ui.components.CalmTopDestination
import `in`.wizhy.calmtask.ui.screens.completed.CompletedScreen
import `in`.wizhy.calmtask.ui.screens.completed.CompletedViewModel
import `in`.wizhy.calmtask.ui.screens.lists.ListDetailScreen
import `in`.wizhy.calmtask.ui.screens.lists.ListDetailViewModel
import `in`.wizhy.calmtask.ui.screens.lists.ListsScreen
import `in`.wizhy.calmtask.ui.screens.lists.ListsViewModel
import `in`.wizhy.calmtask.ui.screens.onboarding.OnboardingScreen
import `in`.wizhy.calmtask.ui.screens.settings.SettingsScreen
import `in`.wizhy.calmtask.ui.screens.trash.TrashScreen
import `in`.wizhy.calmtask.ui.screens.trash.TrashViewModel
import `in`.wizhy.calmtask.ui.screens.settings.SettingsViewModel
import `in`.wizhy.calmtask.ui.screens.taskdetail.TaskDetailScreen
import `in`.wizhy.calmtask.ui.screens.taskdetail.TaskDetailViewModel
import `in`.wizhy.calmtask.ui.screens.today.TodayScreen
import `in`.wizhy.calmtask.ui.screens.today.TodayViewModel
import `in`.wizhy.calmtask.ui.screens.upcoming.UpcomingScreen
import `in`.wizhy.calmtask.ui.screens.upcoming.UpcomingViewModel
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmMotion
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme
import kotlinx.coroutines.launch

/**
 * Root CalmTask application shell.
 * Adapts smoothly between mobile Bottom Navigation (< 600.dp) and tablet/foldable
 * Navigation Rail (>= 600.dp) with centered reading width constraints and gentle,
 * reduced-motion-aware navigation transitions.
 */
@Composable
fun CalmTaskApp(
    themeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    taskRepository: TaskRepository,
    taskListRepository: TaskListRepository,
    modifier: Modifier = Modifier,
    settingsRepository: SettingsRepository = remember {
        InMemorySettingsRepository(UserPreferences(themeMode = themeMode))
    },
    navController: NavHostController = rememberNavController(),
    clockMillisProvider: () -> Long = { System.currentTimeMillis() }
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val userPreferencesOrNull by settingsRepository.preferencesFlow
        .collectAsStateWithLifecycle(initialValue = null)

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute == null || currentRoute in CalmTaskRoutes.topLevelRoutes
    var showQuickAddTask by remember { mutableStateOf(false) }
    var showQuickAddGroup by remember { mutableStateOf(false) }
    val allLists by taskListRepository.observeAllLists()
        .collectAsStateWithLifecycle(initialValue = emptyList<TaskList>())
    val trashCount by taskRepository.observeTrashCount()
        .collectAsStateWithLifecycle(initialValue = 0)

    androidx.compose.runtime.LaunchedEffect(taskRepository) {
        runCatching { taskRepository.purgeExpiredTrash() }
    }

    val navigateToTopDestination: (CalmTopDestination) -> Unit = { destination ->
        val activeSnackbar = snackbarHostState.currentSnackbarData
        if (activeSnackbar != null && activeSnackbar.visuals.actionLabel == null) {
            activeSnackbar.dismiss()
        }
        navController.navigate(destination.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openTaskDetail: (String) -> Unit = { taskId ->
        navController.navigate(CalmTaskRoutes.taskDetailRoute(taskId)) {
            launchSingleTop = true
        }
    }

    val showMessage: (String) -> Unit = { message ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    val showUndoMessage: (String, String, () -> Unit) -> Unit = { message, actionLabel, onUndo ->
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = message,
                actionLabel = actionLabel,
                duration = SnackbarDuration.Long
            )
            if (result == SnackbarResult.ActionPerformed) {
                onUndo()
            }
        }
    }

    val detailEnterTransition: EnterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        slideInHorizontally(
            initialOffsetX = { it / 5 },
            animationSpec = tween(CalmMotion.StandardMs)
        ) + fadeIn(animationSpec = tween(CalmMotion.StandardMs))
    }

    val detailExitTransition: ExitTransition = if (reducedMotion) {
        ExitTransition.None
    } else {
        fadeOut(animationSpec = tween(CalmMotion.FastMs))
    }

    val detailPopEnterTransition: EnterTransition = if (reducedMotion) {
        EnterTransition.None
    } else {
        fadeIn(animationSpec = tween(CalmMotion.FastMs))
    }

    val detailPopExitTransition: ExitTransition = if (reducedMotion) {
        ExitTransition.None
    } else {
        slideOutHorizontally(
            targetOffsetX = { it / 5 },
            animationSpec = tween(CalmMotion.StandardMs)
        ) + fadeOut(animationSpec = tween(CalmMotion.StandardMs))
    }

    CalmAuroraBackground(modifier = modifier) {
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize()
        ) {
            val useNavigationRail = maxWidth >= CalmDimensions.compactBreakpoint

            Row(modifier = Modifier.fillMaxSize()) {
                if (useNavigationRail && showTopLevelNav) {
                    CalmNavigationRail(
                        currentRoute = currentRoute,
                        onSelectDestination = navigateToTopDestination
                    )
                    VerticalDivider(
                        modifier = Modifier.fillMaxHeight(),
                        thickness = CalmBorder.thin,
                        color = colors.divider
                    )
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = androidx.compose.ui.graphics.Color.Transparent,
                    contentColor = colors.textPrimary,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    snackbarHost = { CalmSnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!useNavigationRail && showTopLevelNav) {
                            CalmFloatingBottomBar(
                                currentRoute = currentRoute,
                                onSelectDestination = navigateToTopDestination,
                                onAddTaskClick = { showQuickAddTask = true },
                                onAddGroupClick = { showQuickAddGroup = true }
                            )
                        }
                    }
                ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = if (useNavigationRail) {
                        Modifier
                            .fillMaxHeight()
                            .widthIn(max = CalmDimensions.maxReadingWidth)
                    } else {
                        Modifier.fillMaxSize()
                    }

                    val loadedPreferences = userPreferencesOrNull ?: return@Box
                    val userPreferences = loadedPreferences

                    val startDestination = remember {
                        if (loadedPreferences.hasSeenOnboarding) CalmTaskRoutes.TODAY else CalmTaskRoutes.ONBOARDING
                    }

                    NavHost(
                        navController = navController,
                        startDestination = startDestination,
                        modifier = contentModifier,
                        enterTransition = {
                            if (reducedMotion) EnterTransition.None else fadeIn(tween(CalmMotion.FastMs))
                        },
                        exitTransition = {
                            if (reducedMotion) ExitTransition.None else fadeOut(tween(CalmMotion.FastMs))
                        }
                    ) {
                        composable(CalmTaskRoutes.ONBOARDING) {
                            OnboardingScreen(
                                onGetStarted = {
                                    coroutineScope.launch {
                                        settingsRepository.setHasSeenOnboarding(true)
                                    }
                                    navController.navigate(CalmTaskRoutes.TODAY) {
                                        popUpTo(CalmTaskRoutes.ONBOARDING) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable(CalmTaskRoutes.TODAY) {
                            val todayViewModel: TodayViewModel = viewModel(
                                factory = TodayViewModel.factory(
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            TodayScreen(
                                viewModel = todayViewModel,
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                displayName = userPreferences.displayName,
                                avatarKey = userPreferences.avatarKey,
                                defaultListId = userPreferences.defaultListId,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete,
                                onViewTodayTasks = {
                                    navigateToTopDestination(CalmTopDestination.UPCOMING)
                                },
                                onOpenGroups = {
                                    navController.navigate(CalmTaskRoutes.LISTS) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenListDetail = { listId ->
                                    navController.navigate(CalmTaskRoutes.listDetailRoute(listId)) {
                                        launchSingleTop = true
                                    }
                                },
                                onOpenProfile = {
                                    navigateToTopDestination(CalmTopDestination.SETTINGS)
                                }
                            )
                        }
                        composable(CalmTaskRoutes.UPCOMING) {
                            val upcomingViewModel: UpcomingViewModel = viewModel(
                                factory = UpcomingViewModel.factory(
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            UpcomingScreen(
                                viewModel = upcomingViewModel,
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                defaultListId = userPreferences.defaultListId,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(CalmTaskRoutes.LISTS) {
                            val listsViewModel: ListsViewModel = viewModel(
                                factory = ListsViewModel.factory(
                                    taskListRepository = taskListRepository,
                                    taskRepository = taskRepository
                                )
                            )
                            ListsScreen(
                                viewModel = listsViewModel,
                                onOpenList = { listId ->
                                    navController.navigate(CalmTaskRoutes.listDetailRoute(listId))
                                },
                                onShowMessage = showMessage,
                                onNavigateBack = { navController.popBackStack() }
                            )
                        }
                        composable(
                            route = CalmTaskRoutes.LIST_DETAIL,
                            arguments = listOf(
                                navArgument(CalmTaskRoutes.ARG_LIST_ID) {
                                    type = NavType.StringType
                                }
                            ),
                            enterTransition = { detailEnterTransition },
                            exitTransition = { detailExitTransition },
                            popEnterTransition = { detailPopEnterTransition },
                            popExitTransition = { detailPopExitTransition }
                        ) { entry ->
                            val listId = entry.arguments?.getString(CalmTaskRoutes.ARG_LIST_ID)
                                ?: CalmTaskRoutes.UNASSIGNED_LIST_ID
                            val detailViewModel: ListDetailViewModel = viewModel(
                                key = "list_detail_$listId",
                                factory = ListDetailViewModel.factory(
                                    listId = listId,
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            ListDetailScreen(
                                viewModel = detailViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(
                            route = CalmTaskRoutes.TASK_DETAIL,
                            arguments = listOf(
                                navArgument(CalmTaskRoutes.ARG_TASK_ID) {
                                    type = NavType.StringType
                                }
                            ),
                            enterTransition = { detailEnterTransition },
                            exitTransition = { detailExitTransition },
                            popEnterTransition = { detailPopEnterTransition },
                            popExitTransition = { detailPopExitTransition }
                        ) { entry ->
                            val taskId = entry.arguments?.getString(CalmTaskRoutes.ARG_TASK_ID).orEmpty()
                            val taskDetailViewModel: TaskDetailViewModel = viewModel(
                                key = "task_detail_$taskId",
                                factory = TaskDetailViewModel.factory(
                                    taskId = taskId,
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            TaskDetailScreen(
                                viewModel = taskDetailViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onShowMessage = showMessage,
                                onTaskDeleted = { deletedTask ->
                                    showUndoMessage(
                                        context.getString(R.string.feedback_task_deleted),
                                        context.getString(R.string.action_undo)
                                    ) {
                                        coroutineScope.launch {
                                            runCatching {
                                                taskRepository.restoreFromTrash(deletedTask.id)
                                                showMessage(context.getString(R.string.feedback_task_restored))
                                            }
                                        }
                                    }
                                },
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(CalmTaskRoutes.COMPLETED) {
                            val completedViewModel: CompletedViewModel = viewModel(
                                factory = CompletedViewModel.factory(
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            CompletedScreen(
                                viewModel = completedViewModel,
                                onOpenTaskDetail = openTaskDetail,
                                onShowMessage = showMessage,
                                onShowUndoMessage = showUndoMessage,
                                confirmBeforeDelete = userPreferences.confirmBeforeDelete
                            )
                        }
                        composable(CalmTaskRoutes.SETTINGS) {
                            val settingsViewModel: SettingsViewModel = viewModel(
                                factory = SettingsViewModel.factory(
                                    settingsRepository = settingsRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            SettingsScreen(
                                viewModel = settingsViewModel,
                                activeThemeMode = themeMode,
                                onSelectThemeMode = onSelectThemeMode,
                                onShowMessage = showMessage,
                                trashCount = trashCount,
                                onOpenTrash = {
                                    navController.navigate(CalmTaskRoutes.TRASH) {
                                        launchSingleTop = true
                                    }
                                },
                                onReplayOnboarding = {
                                    navController.navigate(CalmTaskRoutes.ONBOARDING) {
                                        launchSingleTop = true
                                    }
                                }
                            )
                        }
                        composable(
                            route = CalmTaskRoutes.TRASH,
                            enterTransition = { detailEnterTransition },
                            exitTransition = { detailExitTransition },
                            popEnterTransition = { detailPopEnterTransition },
                            popExitTransition = { detailPopExitTransition }
                        ) {
                            val trashViewModel: TrashViewModel = viewModel(
                                factory = TrashViewModel.factory(
                                    taskRepository = taskRepository,
                                    taskListRepository = taskListRepository
                                )
                            )
                            TrashScreen(
                                viewModel = trashViewModel,
                                onNavigateBack = { navController.popBackStack() },
                                onShowMessage = showMessage
                            )
                        }
                        }
                    }
                }
            }
        }
    }

    if (showQuickAddTask) {
        val todayIso = remember { CalmDateUtils.todayIso() }
        val resolvedDefaultListId = userPreferencesOrNull?.defaultListId?.takeIf { id ->
            allLists.any { it.id == id }
        }
        TaskEditorSheet(
            editingTask = null,
            availableLists = allLists,
            defaultDueDateIso = todayIso,
            todayIso = todayIso,
            defaultListId = resolvedDefaultListId,
            onSave = { result ->
                coroutineScope.launch {
                    runCatching {
                        val now = clockMillisProvider()
                        taskRepository.upsertTask(
                            Task(
                                title = result.title,
                                description = result.description,
                                dueDate = result.dueDate,
                                dueTime = result.dueTime,
                                priority = result.priority,
                                listId = result.listId,
                                createdAt = now,
                                updatedAt = now
                            )
                        )
                        showMessage(context.getString(R.string.feedback_task_created))
                    }.onFailure {
                        showMessage(context.getString(R.string.feedback_task_error))
                    }
                }
                showQuickAddTask = false
            },
            onDismiss = { showQuickAddTask = false }
        )
    }

    if (showQuickAddGroup) {
        ListEditorSheet(
            editingList = null,
            onSave = { result ->
                coroutineScope.launch {
                    runCatching {
                        taskListRepository.createListWithDetails(
                            name = result.name,
                            iconKey = result.iconKey,
                            accentKey = result.accentKey,
                            description = result.description,
                            startDate = result.startDate,
                            endDate = result.endDate,
                            logoPath = result.logoPath
                        )
                        showMessage(context.getString(R.string.feedback_list_created))
                    }.onFailure {
                        showMessage(context.getString(R.string.feedback_task_error))
                    }
                }
                showQuickAddGroup = false
            },
            onDismiss = { showQuickAddGroup = false }
        )
    }
}
