package `in`.wizhy.calmtask.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.ui.theme.CalmMotion
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme
import kotlin.math.roundToInt

/**
 * Animated circular progress ring with rounded stroke caps AND a synchronized animated
 * percentage counter (counts smoothly from 0% / previous value up to the new target).
 */
@Composable
fun CalmProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    strokeWidth: Dp = 5.dp,
    progressColor: Color = CalmTaskTheme.colors.primary,
    trackColor: Color = CalmTaskTheme.colors.surfaceSubtle,
    labelColor: Color = CalmTaskTheme.colors.textPrimary,
    labelStyle: TextStyle = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
    showLabel: Boolean = true
) {
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val clampedTarget = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clampedTarget,
        animationSpec = if (reducedMotion) {
            snap()
        } else {
            tween(durationMillis = CalmMotion.ProgressRingMs + 150, easing = FastOutSlowInEasing)
        },
        label = "progress_ring"
    )
    // Gentle highlight scale pulse while transitioning toward target
    val isMoving = kotlin.math.abs(animatedProgress - clampedTarget) > 0.01f
    val labelScale by animateFloatAsState(
        targetValue = if (isMoving && !reducedMotion) 1.12f else 1f,
        animationSpec = if (reducedMotion) snap() else tween(durationMillis = 180),
        label = "progress_label_scale"
    )
    val displayedPercent = (animatedProgress * 100f).roundToInt().coerceIn(0, 100)

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Full track circle
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active progress arc starting at 12 o'clock
            if (animatedProgress > 0.005f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = animatedProgress * 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }

        if (showLabel) {
            Text(
                text = "$displayedPercent%",
                style = labelStyle,
                color = labelColor,
                maxLines = 1,
                modifier = Modifier.scale(labelScale)
            )
        }
    }
}
