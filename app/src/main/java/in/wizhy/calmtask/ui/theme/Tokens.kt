package `in`.wizhy.calmtask.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

/**
 * 8.dp-aligned spacing scale for consistent hierarchy and breathing room.
 */
object CalmSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
}

/**
 * Differentiated corner-radius scale matching the modern rounded card UI system.
 */
object CalmRadius {
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 18.dp
    val xl = 24.dp
    val sheetTop = 28.dp
    val pill = 999.dp
}

/**
 * Subtle hairline border thicknesses.
 */
object CalmBorder {
    val thin = 1.dp
    val focused = 1.5.dp
}

/**
 * Elevation values favoring soft tinted ambient shadows on Light cards
 * and crisp hairline borders on Dark surfaces.
 */
object CalmElevation {
    val none = 0.dp
    val subtle = 2.dp
    val card = 4.dp
    val floating = 8.dp
    val hero = 12.dp
    val overlay = 10.dp
}

/**
 * Consistent iconography sizing tokens.
 */
object CalmIconSize {
    val xs = 16.dp
    val sm = 20.dp
    val md = 24.dp
    val lg = 32.dp
    val hero = 56.dp
}

/**
 * Accessibility touch target & adaptive layout thresholds.
 */
object CalmDimensions {
    val minTouchTarget = 48.dp
    val buttonHeight = 52.dp
    val primaryCtaHeight = 54.dp
    val compactBreakpoint = 600.dp
    val maxReadingWidth = 720.dp
    val checkboxVisualSize = 24.dp
    val navBarHeight = 68.dp
    val centerFabSize = 60.dp
    val centerFabCutoutRadius = 38.dp
    val datePillWidth = 60.dp
    val datePillHeight = 84.dp
}

/**
 * Subtle, smooth motion durations (in ms). Collapsed to 0 when reduced motion is enabled.
 */
object CalmMotion {
    const val FastMs = 150
    const val StandardMs = 220
    const val GentleMs = 280
    const val ProgressRingMs = 600
}

val CalmShapes = Shapes(
    extraSmall = RoundedCornerShape(CalmRadius.xs),
    small = RoundedCornerShape(CalmRadius.sm),
    medium = RoundedCornerShape(CalmRadius.md),
    large = RoundedCornerShape(CalmRadius.lg),
    extraLarge = RoundedCornerShape(CalmRadius.xl)
)

/**
 * True when Android system animations are disabled (reduced motion accessibility setting).
 */
val LocalCalmReducedMotion = staticCompositionLocalOf { false }
