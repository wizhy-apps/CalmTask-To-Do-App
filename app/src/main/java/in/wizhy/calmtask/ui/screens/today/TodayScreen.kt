package `in`.wizhy.calmtask.ui.screens.today

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.model.TaskStatus
import `in`.wizhy.calmtask.domain.util.GreetingPeriod
import `in`.wizhy.calmtask.ui.components.CalmAvatar
import `in`.wizhy.calmtask.ui.components.CalmCategoryBadge
import `in`.wizhy.calmtask.ui.components.CalmConfirmDialog
import `in`.wizhy.calmtask.ui.components.CalmEmptyState
import `in`.wizhy.calmtask.ui.components.CalmErrorState
import `in`.wizhy.calmtask.ui.components.CalmLoadingState
import `in`.wizhy.calmtask.ui.components.CalmProgressRing
import `in`.wizhy.calmtask.ui.components.CalmTopBar
import `in`.wizhy.calmtask.ui.components.DailyDigestSheet
import `in`.wizhy.calmtask.ui.screens.taskeditor.TaskEditorSheet
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmElevation
import `in`.wizhy.calmtask.ui.theme.CalmListStyle
import `in`.wizhy.calmtask.ui.theme.CalmMotion
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * Redesigned Home Dashboard (Figma Screen 2):
 * - Avatar + Greeting + local Daily Digest Bell (with dot badge)
 * - Royal-violet Hero Progress Ring banner card with "View Task" CTA
 * - "In Progress" horizontal pastel carousel
 * - "Task Groups" vertical cards with colored circular progress rings + "See all"
 */
@Composable
fun TodayScreen(
    viewModel: TodayViewModel,
    onOpenTaskDetail: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoMessage: (message: String, actionLabel: String, onUndo: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    displayName: String = "",
    avatarKey: String = "avatar_1",
    defaultListId: String? = null,
    confirmBeforeDelete: Boolean = true,
    onViewTodayTasks: () -> Unit = {},
    onOpenGroups: () -> Unit = {},
    onOpenListDetail: (String) -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = CalmTaskTheme.haptics

    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var taskPendingDelete by remember { mutableStateOf<Task?>(null) }
    var showDigestSheet by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TodayUiEffect.TaskCreated ->
                    onShowMessage(context.getString(R.string.feedback_task_created))
                is TodayUiEffect.TaskCreatedOtherDate ->
                    onShowMessage(
                        context.getString(R.string.feedback_task_created_other_date, effect.relativeDateLabel)
                    )
                TodayUiEffect.TaskCreatedNoDate ->
                    onShowMessage(context.getString(R.string.feedback_task_created_no_date))
                TodayUiEffect.TaskUpdated ->
                    onShowMessage(context.getString(R.string.feedback_task_updated))
                TodayUiEffect.TaskCompleted ->
                    onShowMessage(context.getString(R.string.feedback_task_completed))
                TodayUiEffect.AllTodayCompleted -> {
                    haptics.celebrateAllDone()
                    onShowMessage(context.getString(R.string.today_progress_all_done))
                }
                TodayUiEffect.TaskReopened ->
                    onShowMessage(context.getString(R.string.feedback_task_reopened))
                is TodayUiEffect.TaskDeleted -> {
                    onShowUndoMessage(
                        context.getString(R.string.feedback_task_deleted),
                        context.getString(R.string.action_undo),
                        viewModel::undoDelete
                    )
                }
                TodayUiEffect.TaskRestored ->
                    onShowMessage(context.getString(R.string.feedback_task_restored))
                TodayUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_today")
    ) {
        when (val state = uiState) {
            TodayUiState.Loading -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(
                        title = stringResource(R.string.nav_home),
                        containerColor = Color.Transparent
                    )
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmLoadingState(message = stringResource(R.string.shell_loading_label))
                    }
                }
            }

            is TodayUiState.Error -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(
                        title = stringResource(R.string.nav_home),
                        containerColor = Color.Transparent
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = CalmSpacing.lg),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmErrorState(
                            title = stringResource(R.string.today_error_title),
                            message = stringResource(R.string.today_error_desc),
                            onRetry = viewModel::retry
                        )
                    }
                }
            }

            is TodayUiState.Ready -> {
                val greetingCaption = if (displayName.isNotBlank()) {
                    stringResource(R.string.home_hello_caption)
                } else {
                    when (state.greetingPeriod) {
                        GreetingPeriod.MORNING -> stringResource(R.string.greeting_morning)
                        GreetingPeriod.AFTERNOON -> stringResource(R.string.greeting_afternoon)
                        GreetingPeriod.EVENING -> stringResource(R.string.greeting_evening)
                    }
                }
                val headerName = displayName.ifBlank { stringResource(R.string.app_name) }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("today_task_list"),
                    contentPadding = PaddingValues(
                        top = 0.dp,
                        bottom = 112.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.lg)
                ) {
                    // 1. Profile Header Row (Avatar + Greeting + Bell Digest button)
                    item(key = "home_header") {
                        HomeProfileHeader(
                            avatarKey = avatarKey,
                            caption = greetingCaption,
                            displayName = headerName,
                            hasBadge = state.hasDigestBadge,
                            onAvatarClick = {
                                haptics.tick()
                                onOpenProfile()
                            },
                            onBellClick = {
                                haptics.press()
                                showDigestSheet = true
                            }
                        )
                    }

                    // 2. Hero Royal-Violet Circular Progress Banner Card
                    item(key = "today_progress_card") {
                        HomeHeroProgressCard(
                            completedCount = state.completedCount,
                            totalCount = state.totalCount,
                            progress = state.progress,
                            onViewTaskClick = {
                                haptics.press()
                                onViewTodayTasks()
                            },
                            onQuickAddTask = {
                                haptics.press()
                                editingTask = null
                                showEditor = true
                            },
                            onOpenGroups = {
                                haptics.tick()
                                onOpenGroups()
                            },
                            onOpenDigest = {
                                haptics.tick()
                                showDigestSheet = true
                            },
                            modifier = Modifier.padding(horizontal = CalmSpacing.lg)
                        )
                    }

                    if (state.isEmpty) {
                        item(key = "today_empty_state") {
                            CalmEmptyState(
                                icon = Icons.Rounded.WbSunny,
                                illustrationRes = R.drawable.img_empty_today,
                                title = stringResource(R.string.today_empty_title),
                                description = stringResource(R.string.today_empty_desc),
                                actionLabel = stringResource(R.string.today_empty_cta),
                                onActionClick = {
                                    haptics.press()
                                    editingTask = null
                                    showEditor = true
                                }
                            )
                        }
                    } else {
                        // 3. In Progress / Up Next Horizontal Pastel Carousel
                        if (state.inProgressTasks.isNotEmpty()) {
                            item(key = "in_progress_section") {
                                Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)) {
                                    HomeSectionHeader(
                                        title = stringResource(
                                            if (state.hasExplicitInProgress) {
                                                R.string.home_section_in_progress
                                            } else {
                                                R.string.home_section_up_next
                                            }
                                        ),
                                        count = state.inProgressTasks.size,
                                        modifier = Modifier.padding(horizontal = CalmSpacing.lg)
                                    )
                                    LazyRow(
                                        contentPadding = PaddingValues(horizontal = CalmSpacing.lg),
                                        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm),
                                        modifier = Modifier.testTag("home_in_progress_carousel")
                                    ) {
                                        items(
                                            items = state.inProgressTasks,
                                            key = { "ip_${it.id}" }
                                        ) { task ->
                                            val list = task.listId?.let { state.listsById[it] }
                                            InProgressCarouselCard(
                                                task = task,
                                                taskList = list,
                                                onClick = {
                                                    haptics.tick()
                                                    onOpenTaskDetail(task.id)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 4. Task Groups Vertical List with Circular Progress Rings
                        if (state.groupSummaries.isNotEmpty()) {
                            item(key = "task_groups_header") {
                                HomeSectionHeader(
                                    title = stringResource(R.string.home_section_task_groups),
                                    count = state.groupSummaries.size,
                                    actionLabel = stringResource(R.string.home_see_all),
                                    onActionClick = {
                                        haptics.tick()
                                        onOpenGroups()
                                    },
                                    modifier = Modifier.padding(horizontal = CalmSpacing.lg)
                                )
                            }

                            items(
                                items = state.groupSummaries,
                                key = { "grp_${it.list.id}" }
                            ) { summary ->
                                HomeTaskGroupCard(
                                    summary = summary,
                                    onClick = {
                                        haptics.tick()
                                        onOpenListDetail(summary.list.id)
                                    },
                                    modifier = Modifier.padding(horizontal = CalmSpacing.lg)
                                )
                            }
                        }
                    }
                }

                if (showDigestSheet) {
                    DailyDigestSheet(
                        completedToday = state.completedCount,
                        totalToday = state.totalCount,
                        progress = state.progress,
                        overdueTasks = state.overdueTasks,
                        timedTodayTasks = state.timedTodayTasks,
                        listsById = state.listsById,
                        todayIso = state.todayIso,
                        onOpenTask = onOpenTaskDetail,
                        onDismiss = { showDigestSheet = false }
                    )
                }

                if (showEditor) {
                    val resolvedDefaultListId = defaultListId?.takeIf { id ->
                        state.lists.any { it.id == id }
                    }
                    TaskEditorSheet(
                        editingTask = editingTask,
                        availableLists = state.lists,
                        defaultDueDateIso = state.todayIso,
                        todayIso = state.todayIso,
                        defaultListId = resolvedDefaultListId,
                        onSave = { result ->
                            viewModel.saveTask(result, editingTask)
                            showEditor = false
                            editingTask = null
                        },
                        onDismiss = {
                            showEditor = false
                            editingTask = null
                        }
                    )
                }
            }
        }
    }

    taskPendingDelete?.let { task ->
        CalmConfirmDialog(
            title = stringResource(R.string.delete_task_title),
            message = stringResource(R.string.delete_task_message, task.title),
            confirmLabel = stringResource(R.string.action_delete),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteTask(task)
                taskPendingDelete = null
            },
            onDismiss = { taskPendingDelete = null }
        )
    }
}

@Composable
private fun HomeProfileHeader(
    avatarKey: String,
    caption: String,
    displayName: String,
    hasBadge: Boolean,
    onAvatarClick: () -> Unit,
    onBellClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(
                start = CalmSpacing.lg,
                end = CalmSpacing.md,
                top = CalmSpacing.md,
                bottom = CalmSpacing.xxs
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(CalmRadius.md))
                .clickable(role = Role.Button, onClick = onAvatarClick)
                .padding(vertical = CalmSpacing.xxs)
                .testTag("home_profile_header"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalmAvatar(
                avatarKey = avatarKey,
                size = 46.dp,
                displayName = displayName,
                contentDescription = stringResource(R.string.cd_profile_avatar)
            )
            Spacer(modifier = Modifier.width(CalmSpacing.sm))
            Column {
                Text(
                    text = caption,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1
                )
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("top_bar_title")
                )
            }
        }

        Box(contentAlignment = Alignment.Center) {
            IconButton(
                onClick = onBellClick,
                modifier = Modifier
                    .size(CalmDimensions.minTouchTarget)
                    .testTag("home_digest_bell_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Notifications,
                    contentDescription = stringResource(R.string.cd_daily_digest),
                    tint = colors.textPrimary,
                    modifier = Modifier.size(26.dp)
                )
            }
            if (hasBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 10.dp, end = 10.dp)
                        .size(9.dp)
                        .clip(CircleShape)
                        .background(colors.primary)
                )
            }
        }
    }
}

@Composable
private fun HomeHeroProgressCard(
    completedCount: Int,
    totalCount: Int,
    progress: Float,
    onViewTaskClick: () -> Unit,
    onQuickAddTask: () -> Unit,
    onOpenGroups: () -> Unit,
    onOpenDigest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val percent = (progress * 100).toInt()
    val phraseIndex = remember { kotlin.random.Random.nextInt(3) }
    val readyPhrases = listOf(R.string.home_hero_ready_1, R.string.home_hero_ready_2, R.string.home_hero_ready_3)
    val startPhrases = listOf(R.string.home_hero_start_1, R.string.home_hero_start_2, R.string.home_hero_start_3)
    val almostPhrases = listOf(R.string.home_hero_almost_1, R.string.home_hero_almost_2, R.string.home_hero_almost_3)
    val donePhrases = listOf(R.string.home_hero_all_done_1, R.string.home_hero_all_done_2, R.string.home_hero_all_done_3)
    val headlineText = when {
        totalCount == 0 -> stringResource(readyPhrases[phraseIndex])
        percent >= 100 -> stringResource(donePhrases[phraseIndex])
        percent >= 50 -> stringResource(almostPhrases[phraseIndex])
        else -> stringResource(startPhrases[phraseIndex])
    }

    val shape = RoundedCornerShape(CalmRadius.xl)
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (colors.isDark) 6.dp else 14.dp,
                shape = shape,
                ambientColor = colors.heroCardContainer.copy(alpha = 0.35f),
                spotColor = colors.heroCardContainer.copy(alpha = 0.45f)
            )
            .testTag("today_progress_card"),
        shape = shape,
        color = colors.heroCardContainer
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Subtle small-size WebP abstract aurora background artwork
            Image(
                painter = painterResource(R.drawable.img_hero_card_bg),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize()
            )
            // Soft dark scrim ensuring crisp white text & progress ring contrast
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color(0xFF1F0E4F).copy(alpha = if (colors.isDark) 0.34f else 0.16f))
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(CalmSpacing.lg)
            ) {
            // Subtle top-right overflow pill matching Figma hero
            Box(modifier = Modifier.align(Alignment.TopEnd)) {
                Box(
                    modifier = Modifier
                        .size(width = 30.dp, height = 22.dp)
                        .clip(RoundedCornerShape(CalmRadius.xs))
                        .background(Color.White.copy(alpha = 0.22f))
                        .clickable(role = Role.Button) { menuExpanded = true }
                        .testTag("home_hero_menu_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreHoriz,
                        contentDescription = stringResource(R.string.cd_task_more_actions),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = colors.surfaceElevated
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.action_new_task_short), color = colors.textPrimary) },
                        onClick = { menuExpanded = false; onQuickAddTask() }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.home_section_task_groups), color = colors.textPrimary) },
                        onClick = { menuExpanded = false; onOpenGroups() }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.digest_sheet_title), color = colors.textPrimary) },
                        onClick = { menuExpanded = false; onOpenDigest() }
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = CalmSpacing.xxs),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = headlineText,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        color = colors.heroCardOnContainer,
                        maxLines = 2
                    )
                    Spacer(modifier = Modifier.height(CalmSpacing.md))
                    Button(
                        onClick = onViewTaskClick,
                        shape = RoundedCornerShape(CalmRadius.sm),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = colors.heroCardContainer
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        contentPadding = PaddingValues(horizontal = CalmSpacing.md, vertical = CalmSpacing.xs),
                        modifier = Modifier.testTag("home_hero_view_task_button")
                    ) {
                        Text(
                            text = stringResource(R.string.home_hero_view_task),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(CalmSpacing.md))

                CalmProgressRing(
                    progress = progress,
                    size = 90.dp,
                    strokeWidth = 8.dp,
                    progressColor = Color.White,
                    trackColor = Color.White.copy(alpha = 0.28f),
                    labelColor = Color.White,
                    labelStyle = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier
                        .padding(top = CalmSpacing.sm, end = CalmSpacing.xs)
                        .testTag("today_progress_percent")
                )
            }
            }
        }
    }
}

@Composable
private fun HomeSectionHeader(
    title: String,
    count: Int,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    val colors = CalmTaskTheme.colors
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = colors.textPrimary,
                modifier = Modifier.semantics { heading() }
            )
            Surface(
                shape = CircleShape,
                color = colors.primaryContainer
            ) {
                Text(
                    text = "$count",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.primaryInk,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }

        if (actionLabel != null && onActionClick != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = colors.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(CalmRadius.xs))
                    .clickable(role = Role.Button, onClick = onActionClick)
                    .padding(horizontal = CalmSpacing.xs, vertical = CalmSpacing.xxs)
                    .testTag("home_see_all_groups_button")
            )
        }
    }
}

@Composable
private fun InProgressCarouselCard(
    task: Task,
    taskList: TaskList?,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val accentKey = taskList?.accentKey ?: "lavender"
    val cardBg = CalmListStyle.resolveCarouselCardColor(accentKey)
    val barColor = CalmListStyle.resolveProgressColor(accentKey)

    val targetFill = when (task.status) {
        TaskStatus.DONE -> 1f
        TaskStatus.IN_PROGRESS -> 0.62f
        TaskStatus.TODO -> 0.22f
    }
    val animatedFill by animateFloatAsState(
        targetValue = targetFill,
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.GentleMs),
        label = "carousel_bar_fill"
    )

    val shape = RoundedCornerShape(CalmRadius.lg)
    Surface(
        modifier = Modifier
            .width(220.dp)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_carousel_task_${task.id}"),
        shape = shape,
        color = cardBg,
        border = if (colors.isDark) BorderStroke(CalmBorder.thin, colors.border) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(CalmSpacing.md),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = taskList?.name ?: stringResource(R.string.list_unassigned_name),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(CalmSpacing.xs))
                CalmCategoryBadge(
                    iconKey = taskList?.iconKey ?: "folder",
                    accentKey = accentKey,
                    logoPath = taskList?.logoPath,
                    size = 28.dp,
                    iconSize = 15.dp,
                    cornerRadius = CalmRadius.xs
                )
            }

            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = colors.textPrimary,
                maxLines = 2,
                minLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(CalmRadius.pill))
                    .background(
                        if (colors.isDark) Color.White.copy(alpha = 0.14f) else Color.White.copy(alpha = 0.85f)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedFill)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(CalmRadius.pill))
                        .background(barColor)
                )
            }
        }
    }
}

@Composable
private fun HomeTaskGroupCard(
    summary: HomeGroupSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val ringColor = CalmListStyle.resolveIconTint(summary.list.accentKey)
    val trackColor = CalmListStyle.resolveAccentContainer(summary.list.accentKey)
    val shape = RoundedCornerShape(CalmRadius.lg)

    val shadowModifier = if (!colors.isDark) {
        Modifier.shadow(
            elevation = CalmElevation.card,
            shape = shape,
            ambientColor = colors.primary.copy(alpha = 0.08f),
            spotColor = colors.primary.copy(alpha = 0.12f)
        )
    } else {
        Modifier
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(shadowModifier)
            .clip(shape)
            .clickable(role = Role.Button, onClick = onClick)
            .testTag("home_group_card_${summary.list.id}"),
        shape = shape,
        color = colors.surface,
        border = if (colors.isDark) BorderStroke(CalmBorder.thin, colors.border) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalmCategoryBadge(
                iconKey = summary.list.iconKey,
                accentKey = summary.list.accentKey,
                logoPath = summary.list.logoPath,
                size = 44.dp,
                iconSize = 22.dp,
                cornerRadius = CalmRadius.sm
            )

            Spacer(modifier = Modifier.width(CalmSpacing.md))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = summary.list.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (summary.totalTasks == 1) {
                        stringResource(R.string.home_group_task_count_single)
                    } else {
                        stringResource(R.string.home_group_task_count, summary.totalTasks)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary
                )
            }

            Spacer(modifier = Modifier.width(CalmSpacing.sm))

            CalmProgressRing(
                progress = summary.progress,
                size = 48.dp,
                strokeWidth = 4.5.dp,
                progressColor = ringColor,
                trackColor = trackColor,
                labelColor = colors.textPrimary
            )
        }
    }
}
