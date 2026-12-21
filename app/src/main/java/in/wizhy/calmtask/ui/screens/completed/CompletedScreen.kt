package `in`.wizhy.calmtask.ui.screens.completed

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.SearchOff
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.Priority
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskSortOption
import `in`.wizhy.calmtask.domain.model.TaskStatusFilter
import `in`.wizhy.calmtask.ui.components.CalmConfirmDialog
import `in`.wizhy.calmtask.ui.components.CalmEmptyState
import `in`.wizhy.calmtask.ui.components.CalmErrorState
import `in`.wizhy.calmtask.ui.components.CalmFilterChip
import `in`.wizhy.calmtask.ui.components.CalmLoadingState
import `in`.wizhy.calmtask.ui.components.CalmSearchField
import `in`.wizhy.calmtask.ui.components.CalmSwipeableTaskCard
import `in`.wizhy.calmtask.ui.components.CalmTextButton
import `in`.wizhy.calmtask.ui.components.CalmTopBar
import `in`.wizhy.calmtask.ui.navigation.CalmTaskRoutes
import `in`.wizhy.calmtask.ui.screens.taskeditor.TaskEditorSheet
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * CalmTask Completed screen with unified Search (title, description, list name),
 * Filters (Completed / All / Active, Priority, List), and Sorting (Due date, Created date, Priority).
 */
@Composable
fun CompletedScreen(
    viewModel: CompletedViewModel,
    onOpenTaskDetail: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onShowUndoMessage: (String, String, () -> Unit) -> Unit,
    modifier: Modifier = Modifier,
    confirmBeforeDelete: Boolean = true
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showFilterSheet by remember { mutableStateOf(false) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<Task?>(null) }
    var deletingTask by remember { mutableStateOf<Task?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                CompletedUiEffect.TaskRestoredToActive ->
                    onShowMessage(context.getString(R.string.feedback_task_reopened))
                CompletedUiEffect.TaskCompleted ->
                    onShowMessage(context.getString(R.string.feedback_task_completed))
                CompletedUiEffect.TaskUpdated ->
                    onShowMessage(context.getString(R.string.feedback_task_updated))
                is CompletedUiEffect.TaskDeleted -> {
                    onShowUndoMessage(
                        context.getString(R.string.feedback_task_deleted),
                        context.getString(R.string.action_undo),
                        viewModel::undoDelete
                    )
                }
                CompletedUiEffect.TaskDeleteUndone ->
                    onShowMessage(context.getString(R.string.feedback_task_restored))
                CompletedUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_completed")
    ) {
        val readyState = uiState as? CompletedUiState.Ready
        val subtitle = readyState?.let { state ->
            when {
                state.filterState.hasActiveQueryOrFilters -> {
                    if (state.filteredTasks.size == 1) {
                        stringResource(R.string.completed_subtitle_result_single)
                    } else {
                        stringResource(R.string.completed_subtitle_results, state.filteredTasks.size)
                    }
                }
                state.totalCompletedCount == 0 -> stringResource(R.string.completed_subtitle_empty)
                else -> stringResource(R.string.completed_subtitle_count, state.totalCompletedCount)
            }
        }

        CalmTopBar(
            title = stringResource(R.string.nav_completed),
            subtitle = subtitle,
            containerColor = androidx.compose.ui.graphics.Color.Transparent
        )

        when (val state = uiState) {
            CompletedUiState.Loading -> {
                CalmLoadingState(
                    message = stringResource(R.string.shell_loading_label),
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("completed_loading_state")
                )
            }

            is CompletedUiState.Error -> {
                CalmErrorState(
                    title = stringResource(R.string.completed_error_title),
                    message = stringResource(R.string.completed_error_desc),
                    onRetry = viewModel::retry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CalmSpacing.lg)
                        .testTag("completed_error_state")
                )
            }

            is CompletedUiState.Ready -> {
                val filterState = state.filterState

                // Search bar (title, description, list name)
                CalmSearchField(
                    query = filterState.query,
                    onQueryChange = viewModel::onQueryChange,
                    placeholder = stringResource(R.string.completed_search_placeholder),
                    modifier = Modifier
                        .padding(horizontal = CalmSpacing.lg)
                        .testTag("completed_search_field")
                )

                Spacer(modifier = Modifier.height(CalmSpacing.sm))

                // Single clean horizontal control bar: Status chips + Filter sheet + Sort menu
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("completed_controls_row"),
                    contentPadding = PaddingValues(horizontal = CalmSpacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item(key = "status_completed") {
                        CalmFilterChip(
                            label = stringResource(R.string.filter_status_completed),
                            selected = filterState.status == TaskStatusFilter.COMPLETED,
                            onClick = { viewModel.onSelectStatus(TaskStatusFilter.COMPLETED) },
                            modifier = Modifier.testTag("filter_status_completed")
                        )
                    }
                    item(key = "status_all") {
                        CalmFilterChip(
                            label = stringResource(R.string.filter_status_all),
                            selected = filterState.status == TaskStatusFilter.ALL,
                            onClick = { viewModel.onSelectStatus(TaskStatusFilter.ALL) },
                            modifier = Modifier.testTag("filter_status_all")
                        )
                    }
                    item(key = "status_active") {
                        CalmFilterChip(
                            label = stringResource(R.string.filter_status_active),
                            selected = filterState.status == TaskStatusFilter.ACTIVE,
                            onClick = { viewModel.onSelectStatus(TaskStatusFilter.ACTIVE) },
                            modifier = Modifier.testTag("filter_status_active")
                        )
                    }
                    item(key = "status_in_progress") {
                        CalmFilterChip(
                            label = stringResource(R.string.status_in_progress),
                            selected = filterState.status == TaskStatusFilter.IN_PROGRESS,
                            onClick = { viewModel.onSelectStatus(TaskStatusFilter.IN_PROGRESS) },
                            modifier = Modifier.testTag("filter_status_in_progress")
                        )
                    }
                    item(key = "filter_sheet_trigger") {
                        val filterCount = filterState.secondaryFilterCount
                        CalmFilterChip(
                            label = if (filterCount > 0) {
                                stringResource(R.string.filter_chip_label_count, filterCount)
                            } else {
                                stringResource(R.string.filter_chip_label)
                            },
                            selected = filterCount > 0,
                            leadingIcon = Icons.Rounded.Tune,
                            onClick = { showFilterSheet = true },
                            modifier = Modifier.testTag("completed_filter_button")
                        )
                    }
                    item(key = "sort_dropdown_trigger") {
                        val sortLabel = when (filterState.sortBy) {
                            TaskSortOption.DUE_DATE -> stringResource(R.string.sort_chip_due_date)
                            TaskSortOption.CREATED_DATE -> stringResource(R.string.sort_chip_created_date)
                            TaskSortOption.PRIORITY -> stringResource(R.string.sort_chip_priority)
                        }
                        Box {
                            CalmFilterChip(
                                label = sortLabel,
                                selected = filterState.sortBy != TaskSortOption.CREATED_DATE,
                                leadingIcon = Icons.AutoMirrored.Rounded.Sort,
                                onClick = { sortMenuExpanded = true },
                                modifier = Modifier.testTag("completed_sort_button")
                            )
                            SortDropdownMenu(
                                expanded = sortMenuExpanded,
                                selectedSort = filterState.sortBy,
                                onSelectSort = { option ->
                                    sortMenuExpanded = false
                                    viewModel.onSelectSort(option)
                                },
                                onDismiss = { sortMenuExpanded = false }
                            )
                        }
                    }
                }

                // Subtle removable pills only when Priority or List filters are active
                val isReducedMotion = CalmTaskTheme.isReducedMotion
                AnimatedVisibility(
                    visible = filterState.secondaryFilterCount > 0,
                    enter = if (isReducedMotion) EnterTransition.None else fadeIn() + expandVertically(),
                    exit = if (isReducedMotion) ExitTransition.None else fadeOut() + shrinkVertically()
                ) {
                    ActiveSecondaryFiltersRow(
                        selectedPriority = filterState.priority,
                        selectedListId = filterState.listId,
                        listNamesById = state.listNamesById,
                        onClearPriority = { viewModel.onSelectPriority(null) },
                        onClearList = { viewModel.onSelectList(null) },
                        onResetAll = viewModel::resetFilters
                    )
                }

                Spacer(modifier = Modifier.height(CalmSpacing.xs))

                when {
                    state.isShowingDefaultEmptyCompleted -> {
                        CalmEmptyState(
                            icon = Icons.Rounded.TaskAlt,
                            illustrationRes = R.drawable.img_empty_completed,
                            title = stringResource(R.string.completed_empty_title),
                            description = stringResource(R.string.completed_empty_desc),
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("completed_empty_state")
                        )
                    }

                    state.isNoSearchOrFilterResults -> {
                        CalmEmptyState(
                            icon = Icons.Rounded.SearchOff,
                            illustrationRes = R.drawable.img_empty_search,
                            title = stringResource(R.string.completed_no_results_title),
                            description = stringResource(R.string.completed_no_results_desc),
                            actionLabel = stringResource(R.string.action_clear_filters),
                            onActionClick = viewModel::resetFilters,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("completed_no_results_state")
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("completed_task_list"),
                            contentPadding = PaddingValues(
                                start = CalmSpacing.lg,
                                end = CalmSpacing.lg,
                                top = CalmSpacing.xs,
                                bottom = 112.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                        ) {
                            items(
                                items = state.filteredTasks,
                                key = { it.id }
                            ) { task ->
                                CalmSwipeableTaskCard(
                                    task = task,
                                    todayIso = state.todayIso,
                                    taskList = task.listId?.let { state.listsById[it] },
                                    onCycleStatus = { viewModel.cycleTaskStatus(task) },
                                    onToggleComplete = { checked ->
                                        viewModel.toggleTaskCompletion(task, checked)
                                    },
                                    onRequestDelete = {
                                        if (confirmBeforeDelete) {
                                            deletingTask = task
                                        } else {
                                            viewModel.deleteTask(task)
                                        }
                                    },
                                    onClick = { onOpenTaskDetail(task.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val readyState = uiState as? CompletedUiState.Ready
    if (showFilterSheet && readyState != null) {
        TaskFilterSortSheet(
            filterState = readyState.filterState,
            availableLists = readyState.lists,
            hasUnassignedTasks = readyState.hasUnassignedTasks,
            onSelectStatus = viewModel::onSelectStatus,
            onSelectPriority = viewModel::onSelectPriority,
            onSelectList = viewModel::onSelectList,
            onSelectSort = viewModel::onSelectSort,
            onReset = viewModel::resetFilters,
            onDismiss = { showFilterSheet = false }
        )
    }

    editingTask?.let { task ->
        if (readyState != null) {
            TaskEditorSheet(
                editingTask = task,
                availableLists = readyState.lists,
                defaultDueDateIso = task.dueDate,
                todayIso = readyState.todayIso,
                onSave = { result ->
                    viewModel.saveTask(result = result, existingTask = task)
                    editingTask = null
                },
                onDismiss = { editingTask = null }
            )
        }
    }

    deletingTask?.let { task ->
        CalmConfirmDialog(
            title = stringResource(R.string.delete_task_title),
            message = stringResource(R.string.delete_task_message, task.title),
            confirmLabel = stringResource(R.string.action_delete),
            dismissLabel = stringResource(R.string.action_cancel),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteTask(task)
                deletingTask = null
            },
            onDismiss = { deletingTask = null }
        )
    }
}

@Composable
private fun SortDropdownMenu(
    expanded: Boolean,
    selectedSort: TaskSortOption,
    onSelectSort: (TaskSortOption) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val options = listOf(
        TaskSortOption.CREATED_DATE to R.string.sort_option_created_date,
        TaskSortOption.DUE_DATE to R.string.sort_option_due_date,
        TaskSortOption.PRIORITY to R.string.sort_option_priority
    )

    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        containerColor = colors.surfaceElevated
    ) {
        options.forEach { (option, labelRes) ->
            val isSelected = selectedSort == option
            DropdownMenuItem(
                text = {
                    Text(
                        text = stringResource(labelRes),
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isSelected) colors.primary else colors.textPrimary
                    )
                },
                trailingIcon = if (isSelected) {
                    {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(CalmIconSize.sm)
                        )
                    }
                } else {
                    null
                },
                onClick = { onSelectSort(option) },
                modifier = Modifier.testTag("sort_option_${option.name.lowercase()}")
            )
        }
    }
}

@Composable
private fun ActiveSecondaryFiltersRow(
    selectedPriority: Priority?,
    selectedListId: String?,
    listNamesById: Map<String, String>,
    onClearPriority: () -> Unit,
    onClearList: () -> Unit,
    onResetAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = CalmSpacing.lg, vertical = CalmSpacing.xxs)
            .testTag("completed_active_filters_row"),
        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selectedPriority != null) {
            val priorityLabel = when (selectedPriority) {
                Priority.LOW -> stringResource(R.string.priority_low)
                Priority.MEDIUM -> stringResource(R.string.priority_medium)
                Priority.HIGH -> stringResource(R.string.priority_high)
            }
            CalmFilterChip(
                label = priorityLabel,
                selected = true,
                leadingIcon = Icons.Rounded.Close,
                onClick = onClearPriority,
                modifier = Modifier.testTag("active_filter_priority_chip")
            )
        }

        if (selectedListId != null) {
            val listLabel = if (selectedListId == CalmTaskRoutes.UNASSIGNED_LIST_ID) {
                stringResource(R.string.list_unassigned_name)
            } else {
                listNamesById[selectedListId] ?: stringResource(R.string.list_unassigned_name)
            }
            CalmFilterChip(
                label = listLabel,
                selected = true,
                leadingIcon = Icons.Rounded.Close,
                onClick = onClearList,
                modifier = Modifier.testTag("active_filter_list_chip")
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        CalmTextButton(
            text = stringResource(R.string.action_reset_filters),
            onClick = onResetAll,
            modifier = Modifier.testTag("completed_reset_filters_button")
        )
    }
}
