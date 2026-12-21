package `in`.wizhy.calmtask.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.ThemeMode
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmElevation
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * CalmTask styled toast/snackbar host supporting action buttons (e.g., Undo).
 */
@Composable
fun CalmSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    SnackbarHost(
        hostState = hostState,
        modifier = modifier
            .padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.xs)
            .testTag("calm_snackbar_host")
    ) { snackbarData ->
        Snackbar(
            modifier = if (colors.isDark) {
                Modifier.border(
                    width = CalmBorder.thin,
                    color = colors.border,
                    shape = RoundedCornerShape(CalmRadius.md)
                )
            } else {
                Modifier
            },
            shape = RoundedCornerShape(CalmRadius.md),
            containerColor = if (colors.isDark) colors.surfaceElevated else colors.textPrimary,
            contentColor = if (colors.isDark) colors.textPrimary else colors.surface,
            action = snackbarData.visuals.actionLabel?.let { actionLabel ->
                {
                    TextButton(
                        onClick = { snackbarData.performAction() },
                        modifier = Modifier.testTag("snackbar_action_button")
                    ) {
                        Text(
                            text = actionLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (colors.isDark) colors.success else colors.accent
                        )
                    }
                }
            }
        ) {
            Text(
                text = snackbarData.visuals.message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/**
 * Gentle loading state foundation.
 */
@Composable
fun CalmLoadingState(
    message: String? = null,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(CalmSpacing.xl)
            .testTag("calm_loading_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            strokeWidth = 3.dp,
            color = colors.primary,
            trackColor = colors.surfaceSubtle
        )
        if (!message.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(CalmSpacing.md))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

/**
 * Intentional empty state foundation explaining what is empty and what the user can do next.
 */
@Composable
fun CalmEmptyState(
    icon: ImageVector,
    title: String,
    description: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    @DrawableRes illustrationRes: Int? = null
) {
    val colors = CalmTaskTheme.colors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = CalmSpacing.xl, vertical = CalmSpacing.xl)
            .testTag("calm_empty_state"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (illustrationRes != null) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(CircleShape)
                    .background(
                        if (colors.isDark) {
                            colors.primaryContainer.copy(alpha = 0.35f)
                        } else {
                            Color.Transparent
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(illustrationRes),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(152.dp)
                )
            }
        } else {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(colors.accent.copy(alpha = if (colors.isDark) 0.7f else 0.35f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = colors.onAccent,
                    modifier = Modifier.size(CalmIconSize.lg)
                )
            }
        }

        Spacer(modifier = Modifier.height(CalmSpacing.lg))

        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = colors.textPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(CalmSpacing.xs))

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        if (!actionLabel.isNullOrBlank() && onActionClick != null) {
            Spacer(modifier = Modifier.height(CalmSpacing.lg))
            CalmPrimaryButton(
                text = actionLabel,
                onClick = onActionClick,
                modifier = Modifier.testTag("empty_state_action_button")
            )
        }
    }
}

/**
 * Human-readable, actionable error state foundation (never exposes technical stack traces).
 */
@Composable
fun CalmErrorState(
    title: String,
    message: String,
    onRetry: (() -> Unit)? = null,
    retryLabel: String = stringResource(R.string.action_retry),
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    CalmCard(
        modifier = modifier.testTag("calm_error_state"),
        containerColor = colors.dangerContainer.copy(alpha = if (colors.isDark) 0.7f else 0.75f),
        borderColor = colors.danger.copy(alpha = 0.4f)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = colors.danger,
                modifier = Modifier.size(CalmIconSize.lg)
            )
            Spacer(modifier = Modifier.height(CalmSpacing.sm))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(CalmSpacing.xxs))
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            if (onRetry != null) {
                Spacer(modifier = Modifier.height(CalmSpacing.md))
                CalmSecondaryButton(
                    text = retryLabel,
                    onClick = onRetry,
                    modifier = Modifier.testTag("error_state_retry_button")
                )
            }
        }
    }
}

/**
 * Inline calm success banner for completion milestones or confirmations.
 */
@Composable
fun CalmSuccessBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calm_success_banner"),
        shape = RoundedCornerShape(CalmRadius.sm),
        color = colors.success.copy(alpha = if (colors.isDark) 0.25f else 0.65f),
        border = BorderStroke(CalmBorder.thin, colors.success)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (colors.isDark) colors.success else colors.successForeground,
                modifier = Modifier.size(CalmIconSize.sm)
            )
            Spacer(modifier = Modifier.width(CalmSpacing.sm))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textPrimary
            )
        }
    }
}

/**
 * Modern visual Light / Dark / System theme preview card selector.
 * Displays 3 tactile mini-device previews with animated royal-violet ring & checkmark badge.
 */
@Composable
fun CalmThemeModeSelector(
    selectedMode: ThemeMode,
    onSelectMode: (ThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics

    val options = listOf(
        Triple(ThemeMode.LIGHT, R.string.theme_light, Icons.Rounded.LightMode),
        Triple(ThemeMode.DARK, R.string.theme_dark, Icons.Rounded.DarkMode),
        Triple(ThemeMode.SYSTEM, R.string.theme_system, Icons.Rounded.BrightnessAuto)
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .selectableGroup()
            .testTag("theme_mode_selector"),
        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
    ) {
        options.forEach { (mode, labelRes, icon) ->
            val isSelected = selectedMode == mode
            val label = stringResource(labelRes)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(CalmRadius.lg))
                    .selectable(
                        selected = isSelected,
                        role = Role.RadioButton,
                        onClick = {
                            haptics.segmentTick()
                            onSelectMode(mode)
                        }
                    )
                    .testTag("theme_option_${mode.storageKey.lowercase()}"),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(86.dp),
                    shape = RoundedCornerShape(CalmRadius.md),
                    color = when (mode) {
                        ThemeMode.LIGHT -> Color(0xFFF6F3FF)
                        ThemeMode.DARK -> Color(0xFF1A162B)
                        ThemeMode.SYSTEM -> Color(0xFFEDE8FF)
                    },
                    border = BorderStroke(
                        width = if (isSelected) 2.5.dp else CalmBorder.thin,
                        color = if (isSelected) colors.primary else colors.border
                    ),
                    shadowElevation = if (isSelected && !colors.isDark) 6.dp else 0.dp
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // Mini stylized UI preview bars inside each theme card
                        when (mode) {
                            ThemeMode.LIGHT -> MiniThemePreview(
                                bgBar = Color(0xFFFFFFFF),
                                accent = Color(0xFF5F33E1),
                                line = Color(0xFFDAD3F0)
                            )
                            ThemeMode.DARK -> MiniThemePreview(
                                bgBar = Color(0xFF282242),
                                accent = Color(0xFFA58BFF),
                                line = Color(0xFF433B66)
                            )
                            ThemeMode.SYSTEM -> Row(modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(86.dp)
                                        .background(Color(0xFFF6F3FF))
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(86.dp)
                                        .background(Color(0xFF1A162B))
                                )
                            }
                        }

                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(6.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(colors.primary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = colors.onPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        } else {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (mode == ThemeMode.DARK) Color(0xFFD3C4FF) else Color(0xFF5F33E1),
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .size(22.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (isSelected) colors.primary else colors.textSecondary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MiniThemePreview(
    bgBar: Color,
    accent: Color,
    line: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(0.65f)
                .height(10.dp)
                .clip(RoundedCornerShape(CalmRadius.pill))
                .background(accent)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(20.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(bgBar)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.82f)
                .height(8.dp)
                .clip(RoundedCornerShape(CalmRadius.pill))
                .background(line)
        )
        Box(
            modifier = Modifier
                .fillMaxWidth(0.55f)
                .height(8.dp)
                .clip(RoundedCornerShape(CalmRadius.pill))
                .background(line)
        )
    }
}
