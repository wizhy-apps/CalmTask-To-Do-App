package `in`.wizhy.calmtask.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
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
    val mintColor = colors.auroraMint
    val yellowColor = colors.auroraYellow
    val skyColor = colors.auroraSky
    val lavenderColor = colors.auroraLavender

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val baseRadius = maxOf(w, h) * 0.65f

                    val mintCenter = Offset(w * 0.12f, h * 0.08f)
                    val mintRadius = baseRadius * 0.85f
                    val mintBrush = Brush.radialGradient(
                        colors = listOf(mintColor.copy(alpha = washAlpha), Color.Transparent),
                        center = mintCenter,
                        radius = mintRadius
                    )

                    val yellowCenter = Offset(w * 0.92f, h * 0.14f)
                    val yellowRadius = baseRadius * 0.78f
                    val yellowBrush = Brush.radialGradient(
                        colors = listOf(yellowColor.copy(alpha = washAlpha), Color.Transparent),
                        center = yellowCenter,
                        radius = yellowRadius
                    )

                    val skyCenter = Offset(w * 0.06f, h * 0.58f)
                    val skyRadius = baseRadius * 0.72f
                    val skyBrush = Brush.radialGradient(
                        colors = listOf(skyColor.copy(alpha = secondaryAlpha), Color.Transparent),
                        center = skyCenter,
                        radius = skyRadius
                    )

                    val lavenderCenter = Offset(w * 0.88f, h * 0.82f)
                    val lavenderRadius = baseRadius * 0.90f
                    val lavenderBrush = Brush.radialGradient(
                        colors = listOf(lavenderColor.copy(alpha = washAlpha), Color.Transparent),
                        center = lavenderCenter,
                        radius = lavenderRadius
                    )

                    onDrawBehind {
                        drawCircle(brush = mintBrush, radius = mintRadius, center = mintCenter)
                        drawCircle(brush = yellowBrush, radius = yellowRadius, center = yellowCenter)
                        drawCircle(brush = skyBrush, radius = skyRadius, center = skyCenter)
                        drawCircle(brush = lavenderBrush, radius = lavenderRadius, center = lavenderCenter)
                    }
                }
        )

        content()
    }
}
