package `in`.wizhy.calmtask.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmElevation
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * Floating white rounded card-per-field wrapper modeled directly after the Figma "Add Project"
 * screen. Uses soft violet-tinted ambient shadow in Light Mode and crisp hairline border in Dark Mode.
 */
@Composable
fun CalmFormFieldCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    borderColor: Color? = null,
    elevation: Dp = CalmElevation.card,
    content: @Composable ColumnScope.() -> Unit
) {
    val colors = CalmTaskTheme.colors
    val shape = RoundedCornerShape(CalmRadius.lg)
    val resolvedBorder = when {
        borderColor != null -> BorderStroke(CalmBorder.focused, borderColor)
        colors.isDark -> BorderStroke(CalmBorder.thin, colors.border)
        else -> BorderStroke(CalmBorder.thin, colors.divider.copy(alpha = 0.65f))
    }

    val shadowModifier = if (!colors.isDark && elevation > 0.dp) {
        Modifier.shadow(
            elevation = elevation,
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
            .then(
                if (onClick != null) {
                    Modifier.clickable(role = Role.Button, onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = shape,
        color = colors.surface,
        border = resolvedBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
            content = content
        )
    }
}
