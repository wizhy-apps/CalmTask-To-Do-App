package `in`.wizhy.calmtask.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.TaskStatus
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmMotion
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * Pastel status pill matching the Figma UI kit ("To-do", "In Progress", "Done").
 * When [onClick] is supplied, wraps the pill in an accessible 48.dp touch target and emits
 * tactile haptics matching the next state transition.
 */
@Composable
fun CalmStatusPill(
    status: TaskStatus,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val colors = CalmTaskTheme.colors
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val haptics = CalmTaskTheme.haptics

    val targetBg = when (status) {
        TaskStatus.TODO -> colors.statusTodoBg
        TaskStatus.IN_PROGRESS -> colors.statusInProgressBg
        TaskStatus.DONE -> colors.statusDoneBg
    }
    val targetInk = when (status) {
        TaskStatus.TODO -> colors.statusTodoInk
        TaskStatus.IN_PROGRESS -> colors.statusInProgressInk
        TaskStatus.DONE -> colors.statusDoneInk
    }
    val labelRes = when (status) {
        TaskStatus.TODO -> R.string.status_todo
        TaskStatus.IN_PROGRESS -> R.string.status_in_progress
        TaskStatus.DONE -> R.string.status_done
    }

    val bgColor by animateColorAsState(
        targetValue = targetBg,
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "status_pill_bg"
    )
    val inkColor by animateColorAsState(
        targetValue = targetInk,
        animationSpec = if (reducedMotion) snap() else tween(CalmMotion.FastMs),
        label = "status_pill_ink"
    )

    val pillContent = @Composable {
        Surface(
            shape = RoundedCornerShape(CalmRadius.pill),
            color = bgColor
        ) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = inkColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.xxs)
            )
        }
    }

    if (onClick != null) {
        val interactionSource = remember { MutableInteractionSource() }
        Box(
            modifier = modifier
                .defaultMinSize(minWidth = CalmDimensions.minTouchTarget, minHeight = 36.dp)
                .clip(RoundedCornerShape(CalmRadius.pill))
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(bounded = true),
                    role = Role.Button,
                    onClick = {
                        when (status.nextStatus()) {
                            TaskStatus.IN_PROGRESS -> haptics.press()
                            TaskStatus.DONE -> haptics.confirm()
                            TaskStatus.TODO -> haptics.softToggle()
                        }
                        onClick()
                    }
                ),
            contentAlignment = Alignment.CenterEnd
        ) {
            pillContent()
        }
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            pillContent()
        }
    }
}
