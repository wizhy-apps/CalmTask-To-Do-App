package `in`.wizhy.calmtask.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.Task
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * 100% local Daily Digest bottom sheet opened from the top-right Bell icon on Home.
 * Summarizes overdue tasks, timed tasks due today, and today's progress ring —
 * zero push notifications or runtime permissions required.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyDigestSheet(
    completedToday: Int,
    totalToday: Int,
    progress: Float,
    overdueTasks: List<Task>,
    timedTodayTasks: List<Task>,
    listsById: Map<String, TaskList>,
    todayIso: String,
    onOpenTask: (String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics

    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.digest_sheet_title),
        modifier = modifier.testTag("daily_digest_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.md)
        ) {
            // Compact Progress Snapshot
            Surface(
                shape = RoundedCornerShape(CalmRadius.lg),
                color = colors.primaryContainer.copy(alpha = if (colors.isDark) 0.75f else 0.7f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(CalmSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.digest_today_snapshot),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (totalToday == 0) {
                                stringResource(R.string.today_progress_empty_summary)
                            } else {
                                stringResource(R.string.today_progress_summary, completedToday, totalToday)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(CalmSpacing.sm))
                    CalmProgressRing(
                        progress = progress,
                        size = 54.dp,
                        strokeWidth = 5.dp,
                        progressColor = colors.primary,
                        trackColor = colors.surface.copy(alpha = 0.7f),
                        labelColor = colors.primaryInk
                    )
                }
            }

            if (overdueTasks.isEmpty() && timedTodayTasks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = CalmSpacing.md),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Image(
                        painter = painterResource(R.drawable.img_empty_completed),
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(120.dp)
                    )
                    Spacer(modifier = Modifier.height(CalmSpacing.sm))
                    Text(
                        text = stringResource(R.string.digest_all_clear_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.digest_all_clear_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                if (overdueTasks.isNotEmpty()) {
                    DigestSectionHeader(
                        icon = Icons.Rounded.WarningAmber,
                        title = stringResource(R.string.digest_section_overdue, overdueTasks.size),
                        tint = colors.danger
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)) {
                        overdueTasks.forEach { task ->
                            DigestTaskRow(
                                task = task,
                                taskList = task.listId?.let { listsById[it] },
                                metaLabel = task.dueDate?.let {
                                    CalmDateUtils.formatRelativeDate(it, todayIso)
                                } ?: "",
                                isOverdue = true,
                                onClick = {
                                    haptics.tick()
                                    onDismiss()
                                    onOpenTask(task.id)
                                }
                            )
                        }
                    }
                }

                if (timedTodayTasks.isNotEmpty()) {
                    DigestSectionHeader(
                        icon = Icons.Rounded.Schedule,
                        title = stringResource(R.string.digest_section_due_today, timedTodayTasks.size),
                        tint = colors.primary
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)) {
                        timedTodayTasks.forEach { task ->
                            DigestTaskRow(
                                task = task,
                                taskList = task.listId?.let { listsById[it] },
                                metaLabel = CalmDateUtils.formatTimeDisplay(task.dueTime).orEmpty(),
                                isOverdue = false,
                                onClick = {
                                    haptics.tick()
                                    onDismiss()
                                    onOpenTask(task.id)
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xs))
            CalmPrimaryButton(
                text = stringResource(R.string.action_close),
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun DigestSectionHeader(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    tint: androidx.compose.ui.graphics.Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = tint
        )
    }
}

@Composable
private fun DigestTaskRow(
    task: Task,
    taskList: TaskList?,
    metaLabel: String,
    isOverdue: Boolean,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(CalmRadius.md))
            .background(if (isOverdue) colors.dangerContainer.copy(alpha = 0.6f) else colors.surfaceSubtle.copy(alpha = 0.55f))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.sm),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CalmCategoryBadge(
            iconKey = taskList?.iconKey ?: "folder",
            accentKey = taskList?.accentKey ?: "lavender",
            logoPath = taskList?.logoPath,
            size = 34.dp,
            iconSize = 18.dp,
            cornerRadius = CalmRadius.xs
        )
        Spacer(modifier = Modifier.width(CalmSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (metaLabel.isNotBlank()) {
                Text(
                    text = metaLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isOverdue) colors.danger else colors.textSecondary
                )
            }
        }
        CalmStatusPill(status = task.status)
    }
}
