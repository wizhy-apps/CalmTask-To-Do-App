package `in`.wizhy.calmtask.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * Soft pastel aurora mesh background matching the CalmTask redesign aesthetic.
 * Renders subtle blurred radial gradients of mint, butter-yellow, sky blue, and lavender
 * over the crisp white (Light) or deep obsidian-violet (Dark) base canvas.
 * Zero bitmap allocations, hardware-accelerated, adapts smoothly to phone & tablet sizes.
 */
@Composable
fun CalmAuroraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val colors = CalmTaskTheme.colors
    val washAlpha = if (colors.isDark) 0.55f else 0.72f
    val secondaryAlpha = if (colors.isDark) 0.40f else 0.58f

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val baseRadius = maxOf(w, h) * 0.65f

            // Top-left soft mint wash
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraMint.copy(alpha = washAlpha), Color.Transparent),
                    center = Offset(w * 0.12f, h * 0.08f),
                    radius = baseRadius * 0.85f
                ),
                radius = baseRadius * 0.85f,
                center = Offset(w * 0.12f, h * 0.08f)
            )

            // Top-right warm butter-yellow wash
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraYellow.copy(alpha = washAlpha), Color.Transparent),
                    center = Offset(w * 0.92f, h * 0.14f),
                    radius = baseRadius * 0.78f
                ),
                radius = baseRadius * 0.78f,
                center = Offset(w * 0.92f, h * 0.14f)
            )

            // Mid-left soft sky wash
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraSky.copy(alpha = secondaryAlpha), Color.Transparent),
                    center = Offset(w * 0.06f, h * 0.58f),
                    radius = baseRadius * 0.72f
                ),
                radius = baseRadius * 0.72f,
                center = Offset(w * 0.06f, h * 0.58f)
            )

            // Bottom-right soft lavender wash
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(colors.auroraLavender.copy(alpha = washAlpha), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.82f),
                    radius = baseRadius * 0.90f
                ),
                radius = baseRadius * 0.90f,
                center = Offset(w * 0.88f, h * 0.82f)
            )
        }

        content()
    }
}
