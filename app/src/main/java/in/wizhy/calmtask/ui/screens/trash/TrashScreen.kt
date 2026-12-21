package `in`.wizhy.calmtask.ui.screens.trash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.RestoreFromTrash
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.ui.components.CalmCard
import `in`.wizhy.calmtask.ui.components.CalmCategoryBadge
import `in`.wizhy.calmtask.ui.components.CalmConfirmDialog
import `in`.wizhy.calmtask.ui.components.CalmEmptyState
import `in`.wizhy.calmtask.ui.components.CalmErrorState
import `in`.wizhy.calmtask.ui.components.CalmLoadingState
import `in`.wizhy.calmtask.ui.components.CalmTextButton
import `in`.wizhy.calmtask.ui.components.CalmTopBar
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * 21-day Trash bin screen reachable from Settings.
 * Deleted tasks are stored here and auto-purged after 21 days.
 */
@Composable
fun TrashScreen(
    viewModel: TrashViewModel,
    onNavigateBack: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics

    var taskPendingPermanentDelete by remember { mutableStateOf<Task?>(null) }
    var showEmptyConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                TrashUiEffect.Restored -> {
                    haptics.confirm()
                    onShowMessage(context.getString(R.string.trash_restored_feedback))
                }
                TrashUiEffect.DeletedForever -> {
                    haptics.reject()
                    onShowMessage(context.getString(R.string.trash_deleted_forever_feedback))
                }
                TrashUiEffect.Emptied -> {
                    haptics.reject()
                    onShowMessage(context.getString(R.string.trash_emptied_feedback))
                }
                TrashUiEffect.ActionError ->
                    onShowMessage(context.getString(R.string.feedback_task_error))
            }
        }
    }

    val readyState = uiState as? TrashUiState.Ready

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_trash")
    ) {
        CalmTopBar(
            title = stringResource(R.string.trash_title),
            subtitle = stringResource(R.string.trash_retention_banner),
            onNavigateBack = onNavigateBack,
            containerColor = Color.Transparent,
            actions = {
                if (readyState != null && !readyState.isEmpty) {
                    IconButton(
                        onClick = {
                            haptics.press()
                            showEmptyConfirm = true
                        },
                        modifier = Modifier
                            .size(CalmDimensions.minTouchTarget)
                            .testTag("trash_empty_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = stringResource(R.string.trash_action_empty),
                            tint = colors.danger,
                            modifier = Modifier.size(CalmIconSize.md)
                        )
                    }
                }
            }
        )

        when (val state = uiState) {
            TrashUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CalmLoadingState()
                }
            }
            is TrashUiState.Error -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(CalmSpacing.lg),
                    contentAlignment = Alignment.Center
                ) {
                    CalmErrorState(
                        title = stringResource(R.string.trash_title),
                        message = state.message
                    )
                }
            }
            is TrashUiState.Ready -> {
                if (state.isEmpty) {
                    CalmEmptyState(
                        icon = Icons.Rounded.RestoreFromTrash,
                        illustrationRes = R.drawable.img_empty_completed,
                        title = stringResource(R.string.trash_empty_title),
                        description = stringResource(R.string.trash_empty_desc),
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("trash_empty_state")
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .navigationBarsPadding()
                            .testTag("trash_task_list"),
                        contentPadding = PaddingValues(
                            start = CalmSpacing.lg,
                            end = CalmSpacing.lg,
                            top = CalmSpacing.xs,
                            bottom = CalmSpacing.xxl
                        ),
                        verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                    ) {
                        item(key = "trash_info_pill") {
                            Surface(
                                shape = RoundedCornerShape(CalmRadius.md),
                                color = colors.primaryContainer.copy(alpha = if (colors.isDark) 0.55f else 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = colors.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = stringResource(R.string.trash_info_note),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.primaryInk
                                    )
                                }
                            }
                        }

                        items(items = state.items, key = { it.task.id }) { item ->
                            TrashTaskCard(
                                item = item,
                                onRestore = { viewModel.restore(item.task) },
                                onDeleteForever = {
                                    haptics.press()
                                    taskPendingPermanentDelete = item.task
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    taskPendingPermanentDelete?.let { task ->
        CalmConfirmDialog(
            title = stringResource(R.string.trash_delete_forever_title),
            message = stringResource(R.string.trash_delete_forever_message, task.title),
            confirmLabel = stringResource(R.string.trash_action_delete_forever),
            isDestructive = true,
            onConfirm = {
                viewModel.deleteForever(task)
                taskPendingPermanentDelete = null
            },
            onDismiss = { taskPendingPermanentDelete = null }
        )
    }

    if (showEmptyConfirm) {
        CalmConfirmDialog(
            title = stringResource(R.string.trash_empty_confirm_title),
            message = stringResource(R.string.trash_empty_confirm_message),
            confirmLabel = stringResource(R.string.trash_action_empty),
            isDestructive = true,
            onConfirm = {
                viewModel.emptyTrash()
                showEmptyConfirm = false
            },
            onDismiss = { showEmptyConfirm = false }
        )
    }
}

@Composable
private fun TrashTaskCard(
    item: TrashedTaskItem,
    onRestore: () -> Unit,
    onDeleteForever: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val daysText = if (item.daysRemaining == 1) {
        stringResource(R.string.trash_days_remaining_single)
    } else {
        stringResource(R.string.trash_days_remaining, item.daysRemaining)
    }

    CalmCard(
        modifier = Modifier.testTag("trash_row_${item.task.id}"),
        cornerRadius = CalmRadius.lg
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalmCategoryBadge(
                iconKey = item.taskList?.iconKey ?: "folder",
                accentKey = item.taskList?.accentKey ?: "lavender",
                logoPath = item.taskList?.logoPath,
                size = 38.dp,
                iconSize = 20.dp,
                cornerRadius = CalmRadius.xs
            )
            Spacer(modifier = Modifier.width(CalmSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.task.title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = colors.textPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = daysText,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (item.daysRemaining <= 3) colors.danger else colors.textSecondary
                )
            }
        }
        Spacer(modifier = Modifier.height(CalmSpacing.xs))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CalmTextButton(
                text = stringResource(R.string.trash_action_delete_forever),
                onClick = onDeleteForever,
                contentColor = colors.danger
            )
            Spacer(modifier = Modifier.width(CalmSpacing.xs))
            CalmTextButton(
                text = stringResource(R.string.trash_action_restore),
                onClick = onRestore,
                contentColor = colors.primary
            )
        }
    }
}
