package `in`.wizhy.calmtask.ui.screens.upcoming

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EventAvailable
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.domain.util.DateStripItem
import `in`.wizhy.calmtask.ui.components.CalmConfirmDialog
import `in`.wizhy.calmtask.ui.components.CalmEmptyState
import `in`.wizhy.calmtask.ui.components.CalmErrorState
import `in`.wizhy.calmtask.ui.components.CalmFilterChip
import `in`.wizhy.calmtask.ui.components.CalmLoadingState
import `in`.wizhy.calmtask.ui.components.CalmPrimaryButton
import `in`.wizhy.calmtask.ui.components.CalmSwipeableTaskCard
import `in`.wizhy.calmtask.ui.components.CalmTextButton
import `in`.wizhy.calmtask.ui.components.CalmTopBar
import `in`.wizhy.calmtask.ui.screens.taskeditor.TaskEditorSheet
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmElevation
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * Redesigned Today's Tasks / Schedule Screen (Figma Screen 3):
 * - Tall vertical rolling date strip (Month / big bold Day / Weekday) with #5F33E1 active card
 * - Horizontal status filter pills: All · To do · In Progress · Done
 * - Swipeable floating white task cards with pastel category badge & tappable 3-state status pill
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpcomingScreen(
    viewModel: UpcomingViewModel,
    onOpenTaskDetail: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoMessage: (message: String, actionLabel: String, onUndo: () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    defaultListId: String? = null,
    confirmBeforeDelete: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val haptics = CalmTaskTheme.haptics

    var showEditor by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var taskPendingDelete by remember { mutableStateOf<Task?>(null) }
    var showCalendarPicker by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                UpcomingUiEffect.TaskCreated ->
                    onShowMessage(context.getString(R.string.feedback_task_created))
                UpcomingUiEffect.TaskUpdated ->
                    onShowMessage(context.getString(R.string.feedback_task_updated))
                UpcomingUiEffect.TaskCompleted ->
                    onShowMessage(context.getString(R.string.feedback_task_completed))
                UpcomingUiEffect.TaskReopened ->
                    onShowMessage(context.getString(R.string.feedback_task_reopened))
                is UpcomingUiEffect.TaskDeleted -> {
                    onShowUndoMessage(
                        context.getString(R.string.feedback_task_deleted),
                        context.getString(R.string.action_undo),
                        viewModel::undoDelete
                    )
                }
                UpcomingUiEffect.TaskRestored ->
                    onShowMessage(context.getString(R.string.feedback_task_restored))
                UpcomingUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_upcoming")
    ) {
        when (val state = uiState) {
            UpcomingUiState.Loading -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(
                        title = stringResource(R.string.nav_tasks),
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

            is UpcomingUiState.Error -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(
                        title = stringResource(R.string.nav_tasks),
                        containerColor = Color.Transparent
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = CalmSpacing.lg),
                        contentAlignment = Alignment.Center
                    ) {
                        CalmErrorState(
                            title = stringResource(R.string.upcoming_error_title),
                            message = stringResource(R.string.upcoming_error_desc),
                            onRetry = viewModel::retry
                        )
                    }
                }
            }

            is UpcomingUiState.Ready -> {
                val colors = CalmTaskTheme.colors
                val headerTitle = if (state.selectedDateIso == state.todayIso) {
                    stringResource(R.string.today_progress_title)
                } else {
                    stringResource(R.string.nav_tasks)
                }
                val subtitleText = if (state.totalActiveUpcomingCount == 0) {
                    stringResource(R.string.upcoming_subtitle_empty)
                } else {
                    stringResource(R.string.upcoming_subtitle_count, state.totalActiveUpcomingCount)
                }

                Column(modifier = Modifier.fillMaxSize()) {
                    CalmTopBar(
                        title = headerTitle,
                        subtitle = subtitleText,
                        containerColor = Color.Transparent,
                        actions = {
                            IconButton(
                                onClick = {
                                    haptics.press()
                                    showCalendarPicker = true
                                },
                                modifier = Modifier
                                    .size(CalmDimensions.minTouchTarget)
                                    .testTag("upcoming_calendar_picker_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CalendarMonth,
                                    contentDescription = stringResource(R.string.cd_pick_calendar_date),
                                    tint = colors.primary,
                                    modifier = Modifier.size(CalmIconSize.md)
                                )
                            }
                        }
                    )

                    // Tall vertical Figma-style rolling date strip
                    UpcomingDateStrip(
                        dateStrip = state.dateStrip,
                        selectedDateIso = state.selectedDateIso,
                        taskCountsByDate = state.taskCountsByDate,
                        onSelectDate = { iso ->
                            haptics.segmentTick()
                            viewModel.selectDate(iso)
                        }
                    )

                    Spacer(modifier = Modifier.height(CalmSpacing.xs))

                    // Horizontal Status Filter Pills (All · To do · In Progress · Done)
                    TasksStatusFilterBar(
                        selected = state.selectedStatusFilter,
                        onSelect = { filter ->
                            haptics.segmentTick()
                            viewModel.selectStatusFilter(filter)
                        }
                    )

                    if (state.isSelectedDateOutsideStrip && state.selectedDateIso != null) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = CalmSpacing.lg, vertical = CalmSpacing.xxs)
                        ) {
                            val formatted = CalmDateUtils.formatRelativeDate(
                                state.selectedDateIso,
                                state.todayIso
                            )
                            CalmFilterChip(
                                label = stringResource(R.string.upcoming_filter_custom_date, formatted),
                                selected = true,
                                leadingIcon = Icons.Rounded.Close,
                                onClick = {
                                    haptics.tick()
                                    viewModel.selectDate(null)
                                },
                                modifier = Modifier.testTag("upcoming_clear_custom_date_chip")
                            )
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("upcoming_task_list"),
                        contentPadding = PaddingValues(
                            start = CalmSpacing.lg,
                            end = CalmSpacing.lg,
                            top = CalmSpacing.sm,
                            bottom = 112.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                    ) {
                        if (state.isEmpty) {
                            item(key = "upcoming_empty_state") {
                                val selectedIso = state.selectedDateIso
                                val emptyTitle = if (selectedIso != null) {
                                    stringResource(
                                        R.string.upcoming_empty_date_title,
                                        CalmDateUtils.formatRelativeDate(selectedIso, state.todayIso)
                                    )
                                } else {
                                    stringResource(R.string.upcoming_empty_all_title)
                                }
                                val emptyDesc = if (selectedIso != null) {
                                    stringResource(R.string.upcoming_empty_date_desc)
                                } else {
                                    stringResource(R.string.upcoming_empty_all_desc)
                                }

                                Spacer(modifier = Modifier.height(CalmSpacing.xs))
                                CalmEmptyState(
                                    icon = Icons.Rounded.EventAvailable,
                                    illustrationRes = R.drawable.img_empty_tasks,
                                    title = emptyTitle,
                                    description = emptyDesc,
                                    actionLabel = stringResource(R.string.upcoming_empty_cta),
                                    onActionClick = {
                                        haptics.press()
                                        editingTask = null
                                        showEditor = true
                                    }
                                )
                            }
                        } else {
                            state.groups.forEach { group ->
                                item(key = "header_${group.id}") {
                                    val headerText = if (group.isNoDate) {
                                        stringResource(R.string.upcoming_section_no_date)
                                    } else {
                                        group.headerLabel.orEmpty()
                                    }
                                    UpcomingGroupHeader(
                                        title = headerText,
                                        count = group.totalCount,
                                        groupId = group.id
                                    )
                                }

                                items(
                                    items = group.tasks,
                                    key = { it.id }
                                ) { task ->
                                    CalmSwipeableTaskCard(
                                        task = task,
                                        todayIso = state.todayIso,
                                        taskList = task.listId?.let { state.listsById[it] },
                                        showDateInDueLabel = false,
                                        onCycleStatus = { viewModel.cycleTaskStatus(task) },
                                        onToggleComplete = { checked ->
                                            viewModel.toggleTaskCompletion(task, checked)
                                        },
                                        onRequestDelete = {
                                            if (confirmBeforeDelete) {
                                                taskPendingDelete = task
                                            } else {
                                                viewModel.deleteTask(task)
                                            }
                                        },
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

                if (showEditor) {
                    val resolvedDefaultListId = defaultListId?.takeIf { id ->
                        state.lists.any { it.id == id }
                    }
                    TaskEditorSheet(
                        editingTask = editingTask,
                        availableLists = state.lists,
                        defaultDueDateIso = state.selectedDateIso ?: state.tomorrowIso,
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

                if (showCalendarPicker) {
                    val initialMillis = remember(state.selectedDateIso, state.tomorrowIso) {
                        CalmDateUtils.isoDateToUtcMidnightMillis(
                            state.selectedDateIso ?: state.tomorrowIso
                        )
                    }
                    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
                    val datePickerColors = DatePickerDefaults.colors(
                        containerColor = colors.surfaceElevated,
                        titleContentColor = colors.textSecondary,
                        headlineContentColor = colors.textPrimary,
                        weekdayContentColor = colors.textSecondary,
                        subheadContentColor = colors.textSecondary,
                        navigationContentColor = colors.textPrimary,
                        yearContentColor = colors.textPrimary,
                        currentYearContentColor = colors.primary,
                        selectedYearContentColor = colors.onPrimary,
                        selectedYearContainerColor = colors.primary,
                        dayContentColor = colors.textPrimary,
                        selectedDayContentColor = colors.onPrimary,
                        selectedDayContainerColor = colors.primary,
                        todayContentColor = colors.primary,
                        todayDateBorderColor = colors.primary,
                        dividerColor = colors.divider
                    )
                    DatePickerDialog(
                        onDismissRequest = { showCalendarPicker = false },
                        shape = RoundedCornerShape(CalmRadius.xl),
                        colors = datePickerColors,
                        confirmButton = {
                            CalmPrimaryButton(
                                text = stringResource(R.string.action_confirm),
                                onClick = {
                                    haptics.confirm()
                                    datePickerState.selectedDateMillis?.let { millis ->
                                        viewModel.selectDate(CalmDateUtils.utcMidnightMillisToIsoDate(millis))
                                    }
                                    showCalendarPicker = false
                                },
                                modifier = Modifier.testTag("upcoming_calendar_confirm")
                            )
                        },
                        dismissButton = {
                            CalmTextButton(
                                text = stringResource(R.string.action_cancel),
                                onClick = { showCalendarPicker = false },
                                contentColor = colors.textSecondary
                            )
                        }
                    ) {
                        DatePicker(
                            state = datePickerState,
                            colors = datePickerColors
                        )
                    }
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
                haptics.reject()
                viewModel.deleteTask(task)
                taskPendingDelete = null
            },
            onDismiss = { taskPendingDelete = null }
        )
    }
}

@Composable
private fun TasksStatusFilterBar(
    selected: TasksPillFilter,
    onSelect: (TasksPillFilter) -> Unit
) {
    val colors = CalmTaskTheme.colors
    val options = listOf(
        TasksPillFilter.ALL to R.string.filter_status_all,
        TasksPillFilter.TODO to R.string.status_todo,
        TasksPillFilter.IN_PROGRESS to R.string.status_in_progress,
        TasksPillFilter.DONE to R.string.status_done
    )

    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .testTag("upcoming_status_pill_row"),
        contentPadding = PaddingValues(horizontal = CalmSpacing.lg, vertical = CalmSpacing.xxs),
        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
    ) {
        items(options, key = { it.first.name }) { (filter, labelRes) ->
            val isSelected = selected == filter
            Surface(
                modifier = Modifier
                    .defaultMinSize(minHeight = 38.dp)
                    .clip(RoundedCornerShape(CalmRadius.sm))
                    .selectable(
                        selected = isSelected,
                        role = Role.Tab,
                        onClick = { onSelect(filter) }
                    )
                    .testTag("tasks_status_pill_${filter.name.lowercase()}"),
                shape = RoundedCornerShape(CalmRadius.sm),
                color = if (isSelected) colors.primary else colors.primaryContainer.copy(alpha = if (colors.isDark) 0.65f else 0.9f),
                contentColor = if (isSelected) colors.onPrimary else colors.primaryInk
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.xs),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingDateStrip(
    dateStrip: List<DateStripItem>,
    selectedDateIso: String?,
    taskCountsByDate: Map<String, Int>,
    onSelectDate: (String?) -> Unit
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
            .testTag("upcoming_date_strip"),
        contentPadding = PaddingValues(horizontal = CalmSpacing.lg, vertical = CalmSpacing.xs),
        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
    ) {
        item(key = "strip_all") {
            DateStripAllPill(
                selected = selectedDateIso == null,
                onClick = { onSelectDate(null) }
            )
        }

        items(
            items = dateStrip,
            key = { it.isoDate }
        ) { day ->
            val hasTasks = (taskCountsByDate[day.isoDate] ?: 0) > 0
            DateStripDayPill(
                item = day,
                selected = selectedDateIso == day.isoDate,
                hasActiveTasks = hasTasks,
                onClick = { onSelectDate(day.isoDate) }
            )
        }
    }
}

@Composable
private fun DateStripAllPill(
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val allDescription = stringResource(R.string.cd_date_strip_all)
    val shape = RoundedCornerShape(CalmRadius.md)
    Surface(
        modifier = Modifier
            .size(width = CalmDimensions.datePillWidth, height = CalmDimensions.datePillHeight)
            .then(
                if (selected && !colors.isDark) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = shape,
                        ambientColor = colors.primary.copy(alpha = 0.3f),
                        spotColor = colors.primary.copy(alpha = 0.4f)
                    )
                } else if (!colors.isDark) {
                    Modifier.shadow(
                        elevation = CalmElevation.subtle,
                        shape = shape,
                        ambientColor = colors.primary.copy(alpha = 0.08f),
                        spotColor = colors.primary.copy(alpha = 0.1f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .semantics(mergeDescendants = true) {
                contentDescription = allDescription
            }
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .testTag("date_strip_all"),
        shape = shape,
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.textPrimary,
        border = if (selected) null else BorderStroke(CalmBorder.thin, colors.border.copy(alpha = if (colors.isDark) 1f else 0.6f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(R.string.upcoming_filter_all),
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold)
            )
        }
    }
}

@Composable
private fun DateStripDayPill(
    item: DateStripItem,
    selected: Boolean,
    hasActiveTasks: Boolean,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val tagSuffix = when {
        item.isToday -> "today"
        item.isTomorrow -> "tomorrow"
        else -> item.isoDate
    }
    val dayDescription = if (hasActiveTasks) {
        stringResource(R.string.cd_date_strip_day_with_tasks, item.dayOfWeekShort, item.dayOfMonth)
    } else {
        stringResource(R.string.cd_date_strip_day, item.dayOfWeekShort, item.dayOfMonth)
    }
    val shape = RoundedCornerShape(CalmRadius.md)

    Surface(
        modifier = Modifier
            .size(width = CalmDimensions.datePillWidth, height = CalmDimensions.datePillHeight)
            .then(
                if (selected && !colors.isDark) {
                    Modifier.shadow(
                        elevation = 8.dp,
                        shape = shape,
                        ambientColor = colors.primary.copy(alpha = 0.3f),
                        spotColor = colors.primary.copy(alpha = 0.4f)
                    )
                } else if (!colors.isDark) {
                    Modifier.shadow(
                        elevation = CalmElevation.subtle,
                        shape = shape,
                        ambientColor = colors.primary.copy(alpha = 0.08f),
                        spotColor = colors.primary.copy(alpha = 0.1f)
                    )
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .semantics(mergeDescendants = true) {
                contentDescription = dayDescription
            }
            .selectable(
                selected = selected,
                role = Role.Tab,
                onClick = onClick
            )
            .testTag("date_strip_$tagSuffix"),
        shape = shape,
        color = if (selected) colors.primary else colors.surface,
        contentColor = if (selected) colors.onPrimary else colors.textPrimary,
        border = if (selected) {
            null
        } else {
            BorderStroke(
                CalmBorder.thin,
                if (item.isToday) colors.primary.copy(alpha = 0.65f) else colors.border.copy(alpha = if (colors.isDark) 1f else 0.6f)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = item.monthShort.ifBlank { item.dayOfWeekShort },
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) colors.onPrimary.copy(alpha = 0.85f) else colors.textSecondary,
                maxLines = 1
            )
            Text(
                text = item.dayOfMonth,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = if (selected) colors.onPrimary else colors.textPrimary,
                maxLines = 1
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = item.dayOfWeekShort,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (selected) colors.onPrimary.copy(alpha = 0.85f) else colors.textSecondary,
                    maxLines = 1
                )
                if (hasActiveTasks) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (selected) colors.onPrimary else colors.primary)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingGroupHeader(
    title: String,
    count: Int,
    groupId: String
) {
    val colors = CalmTaskTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = CalmSpacing.sm, bottom = CalmSpacing.xxs)
            .testTag("upcoming_group_header_$groupId"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = colors.textPrimary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        Surface(
            shape = RoundedCornerShape(CalmRadius.pill),
            color = colors.primaryContainer
        ) {
            Text(
                text = stringResource(R.string.upcoming_group_count, count),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = colors.primaryInk,
                modifier = Modifier
                    .padding(horizontal = CalmSpacing.xs, vertical = CalmSpacing.xxs)
                    .testTag("upcoming_group_count_$groupId")
            )
        }
    }
}
