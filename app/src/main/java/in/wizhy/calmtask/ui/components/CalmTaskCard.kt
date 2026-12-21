package `in`.wizhy.calmtask.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.Priority
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.model.TaskStatus
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmElevation
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmMotion
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * Figma-inspired floating white task card featuring:
 * - Top row: muted group/project label + priority indicator (icon+text, accessible) + pastel category badge
 * - Middle: bold title (strikethrough when DONE) + optional 1-line description snippet
 * - Bottom row: lavender clock icon + due time/date on left, tappable 3-state [CalmStatusPill] on right
 */
@Composable
fun CalmTaskCard(
    task: Task,
    todayIso: String,
    taskList: TaskList?,
    onCycleStatus: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDateInDueLabel: Boolean = true
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val isDone = task.status.isDone
    val isOverdue = !isDone && CalmDateUtils.isOverdue(task.dueDate, todayIso)

    val dueLabel = if (showDateInDueLabel) {
        CalmDateUtils.formatDueLabel(
            dueDate = task.dueDate,
            dueTime = task.dueTime,
            todayIso = todayIso,
            includeTodayDateWord = isOverdue || task.dueDate != todayIso
        )
    } else {
        CalmDateUtils.formatTimeDisplay(task.dueTime)
    }

    val shape = RoundedCornerShape(CalmRadius.lg)
    val titleColor by animateColorAsState(
        targetValue = if (isDone) colors.textMuted else colors.textPrimary,
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "task_card_title"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isDone) colors.surface.copy(alpha = if (colors.isDark) 0.72f else 0.85f) else colors.surface,
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "task_card_bg"
    )

    val shadowModifier = if (!colors.isDark && !isDone) {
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
            .testTag("task_row_${task.id}"),
        shape = shape,
        color = containerColor,
        border = BorderStroke(
            width = CalmBorder.thin,
            color = if (isOverdue) colors.danger.copy(alpha = 0.35f) else colors.border.copy(alpha = if (colors.isDark) 1f else 0.55f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm)
        ) {
            // Top metadata row: Group label + Priority + pastel Category Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
                ) {
                    Text(
                        text = taskList?.name ?: stringResource(R.string.list_unassigned_name),
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    PriorityTinyIndicator(priority = task.priority)
                }

                Spacer(modifier = Modifier.width(CalmSpacing.xs))

                CalmCategoryBadge(
                    iconKey = taskList?.iconKey ?: "folder",
                    accentKey = taskList?.accentKey ?: "lavender",
                    logoPath = taskList?.logoPath,
                    size = 28.dp,
                    iconSize = 15.dp,
                    cornerRadius = CalmRadius.xs
                )
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xxs))

            // Bold Task Title
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None
                ),
                color = titleColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            if (task.description.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = task.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isDone) colors.textMuted else colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xs))

            // Bottom row: Clock + Due label on left, tappable Status Pill on right
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .alpha(if (isDone) 0.72f else 1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (!dueLabel.isNullOrBlank()) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = if (isOverdue) colors.danger else colors.primary.copy(alpha = 0.7f),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = dueLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (isOverdue) colors.danger else colors.primaryInk.copy(alpha = if (colors.isDark) 0.9f else 0.75f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                CalmStatusPill(
                    status = task.status,
                    onClick = onCycleStatus,
                    modifier = Modifier.testTag("task_status_pill_${task.id}")
                )
            }
        }
    }
}

/**
 * Wraps [CalmTaskCard] with horizontal swipe-to-complete/reopen (right) and swipe-to-delete (left),
 * triggering a magnetic haptic snap when crossing the threshold.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalmSwipeableTaskCard(
    task: Task,
    todayIso: String,
    taskList: TaskList?,
    onCycleStatus: () -> Unit,
    onToggleComplete: (Boolean) -> Unit,
    onRequestDelete: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showDateInDueLabel: Boolean = true
) {
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            when (value) {
                SwipeToDismissBoxValue.StartToEnd -> {
                    haptics.confirm()
                    onToggleComplete(!task.status.isDone)
                    false // Snap cleanly back while Room updates status reactively
                }
                SwipeToDismissBoxValue.EndToStart -> {
                    haptics.reject()
                    onRequestDelete()
                    false // Dialog/Undo handles removal cleanly
                }
                SwipeToDismissBoxValue.Settled -> false
            }
        }
    )

    // Subtle haptic threshold tick when swipe enters action zone
    LaunchedEffect(dismissState.targetValue) {
        if (dismissState.targetValue != SwipeToDismissBoxValue.Settled) {
            haptics.swipeThreshold()
        }
    }

    SwipeToDismissBox(
        state = dismissState,
        modifier = modifier,
        backgroundContent = {
            val isCompleteSwipe = dismissState.targetValue == SwipeToDismissBoxValue.StartToEnd
            val isDeleteSwipe = dismissState.targetValue == SwipeToDismissBoxValue.EndToStart
            val bgColor = when {
                isCompleteSwipe -> colors.success
                isDeleteSwipe -> colors.dangerContainer
                else -> colors.surfaceSubtle.copy(alpha = 0.35f)
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(CalmRadius.lg))
                    .background(bgColor)
                    .padding(horizontal = CalmSpacing.lg),
                contentAlignment = if (isDeleteSwipe) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                if (isCompleteSwipe) {
                    Icon(
                        imageVector = if (task.status.isDone) Icons.Rounded.Restore else Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = colors.successForeground,
                        modifier = Modifier.size(CalmIconSize.md)
                    )
                } else if (isDeleteSwipe) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = null,
                        tint = colors.danger,
                        modifier = Modifier.size(CalmIconSize.md)
                    )
                }
            }
        },
        content = {
            CalmTaskCard(
                task = task,
                todayIso = todayIso,
                taskList = taskList,
                onCycleStatus = onCycleStatus,
                onClick = onClick,
                showDateInDueLabel = showDateInDueLabel
            )
        }
    )
}

@Composable
private fun PriorityTinyIndicator(priority: Priority) {
    val colors = CalmTaskTheme.colors
    val (icon, tint, labelRes) = when (priority) {
        Priority.HIGH -> Triple(Icons.Rounded.Flag, colors.danger, R.string.priority_high)
        Priority.MEDIUM -> Triple(Icons.Rounded.Remove, colors.statusInProgressInk, R.string.priority_medium)
        Priority.LOW -> Triple(Icons.Rounded.ArrowDownward, colors.textMuted, R.string.priority_low)
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(12.dp)
        )
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = tint,
            maxLines = 1
        )
    }
}
