package `in`.wizhy.calmtask.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * Custom concave semi-circle cutout shape matching the Figma curved floating bottom bar.
 * The centered 60.dp '+' FAB sits elevated on top of this bar nestled inside the curved cradle.
 */
private class CurvedNotchBarShape(
    private val notchRadiusPx: Float,
    private val cornerRadiusPx: Float
) : Shape {
    override fun createOutline(
        size: Size,
        layoutDirection: LayoutDirection,
        density: Density
    ): Outline {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val shoulder = notchRadiusPx * 0.42f
        val notchStart = cx - notchRadiusPx - shoulder
        val notchEnd = cx + notchRadiusPx + shoulder
        val depth = notchRadiusPx * 0.88f
        val c = cornerRadiusPx.coerceAtMost(h * 0.45f)

        val path = Path().apply {
            moveTo(0f, c)
            quadraticTo(0f, 0f, c, 0f)
            lineTo(notchStart, 0f)
            // Smooth entry into semi-circle cradle
            cubicTo(
                notchStart + shoulder * 0.7f, 0f,
                cx - notchRadiusPx * 0.92f, depth * 0.95f,
                cx, depth
            )
            // Smooth exit back up to top bar edge
            cubicTo(
                cx + notchRadiusPx * 0.92f, depth * 0.95f,
                notchEnd - shoulder * 0.7f, 0f,
                notchEnd, 0f
            )
            lineTo(w - c, 0f)
            quadraticTo(w, 0f, w, c)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        return Outline.Generic(path)
    }
}

/**
 * Signature CalmTask curved lavender floating bottom navigation bar with:
 * - 4 primary slots: Home · Tasks · [center +] · Completed · Profile
 * - Elevated 60.dp royal-violet '+' circle sitting high on top of a smooth semi-circle cutout
 * - Long-press speed-dial offering quick "New Task" or "New Group" creation
 * - Crisp tactile haptics on tab switches, tap, and long-press
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalmFloatingBottomBar(
    currentRoute: String?,
    onSelectDestination: (CalmTopDestination) -> Unit,
    onAddTaskClick: () -> Unit,
    onAddGroupClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics
    val reducedMotion = CalmTaskTheme.isReducedMotion
    val density = LocalDensity.current

    var speedDialExpanded by remember { mutableStateOf(false) }

    val notchShape = remember(density) {
        with(density) {
            CurvedNotchBarShape(
                notchRadiusPx = CalmDimensions.centerFabCutoutRadius.toPx(),
                cornerRadiusPx = 24.dp.toPx()
            )
        }
    }

    val fabRotation by animateFloatAsState(
        targetValue = if (speedDialExpanded) 45f else 0f,
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMediumLow),
        label = "fab_rotation"
    )
    val fabScale by animateFloatAsState(
        targetValue = if (speedDialExpanded) 1.05f else 1f,
        animationSpec = if (reducedMotion) snap() else spring(stiffness = Spring.StiffnessMedium),
        label = "fab_scale"
    )

    val leftDestinations = listOf(CalmTopDestination.TODAY, CalmTopDestination.UPCOMING)
    val rightDestinations = listOf(CalmTopDestination.COMPLETED, CalmTopDestination.SETTINGS)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .testTag("calm_bottom_nav_bar"),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Optional mini speed-dial floating cleanly above the '+' button on long-press
        AnimatedVisibility(
            visible = speedDialExpanded,
            enter = if (reducedMotion) fadeIn(snap()) else fadeIn() + scaleIn(initialScale = 0.85f),
            exit = if (reducedMotion) fadeOut(snap()) else fadeOut() + scaleOut(targetScale = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(bottom = CalmDimensions.navBarHeight + 48.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                SpeedDialPill(
                    icon = Icons.Rounded.AddTask,
                    label = stringResource(R.string.action_new_task_short),
                    onClick = {
                        haptics.press()
                        speedDialExpanded = false
                        onAddTaskClick()
                    },
                    modifier = Modifier.testTag("speed_dial_new_task")
                )
                SpeedDialPill(
                    icon = Icons.Rounded.CreateNewFolder,
                    label = stringResource(R.string.action_new_group_short),
                    onClick = {
                        haptics.press()
                        speedDialExpanded = false
                        onAddGroupClick()
                    },
                    modifier = Modifier.testTag("speed_dial_new_group")
                )
            }
        }

        // Curved notched lavender navigation bar
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = if (colors.isDark) 0.dp else 10.dp,
                    shape = notchShape,
                    ambientColor = colors.primary.copy(alpha = 0.14f),
                    spotColor = colors.primary.copy(alpha = 0.18f)
                ),
            shape = notchShape,
            color = colors.navBarContainer
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .height(CalmDimensions.navBarHeight)
                    .padding(horizontal = CalmSpacing.sm),
                verticalAlignment = Alignment.CenterVertically
            ) {
                leftDestinations.forEach { destination ->
                    NotchedBarNavItem(
                        destination = destination,
                        selected = currentRoute == destination.route,
                        onClick = {
                            if (speedDialExpanded) speedDialExpanded = false
                            haptics.tick()
                            onSelectDestination(destination)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Spacer matching the elevated center '+' semi-circle cradle
                Spacer(modifier = Modifier.width(CalmDimensions.centerFabSize + 18.dp))

                rightDestinations.forEach { destination ->
                    NotchedBarNavItem(
                        destination = destination,
                        selected = currentRoute == destination.route,
                        onClick = {
                            if (speedDialExpanded) speedDialExpanded = false
                            haptics.tick()
                            onSelectDestination(destination)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Elevated circular royal-violet '+' button sitting high inside the semi-circle cutout
        val addCd = stringResource(R.string.cd_add_task)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .offset(y = -(CalmDimensions.navBarHeight - 28.dp))
                .size(CalmDimensions.centerFabSize)
                .scale(fabScale)
                .shadow(
                    elevation = 12.dp,
                    shape = CircleShape,
                    ambientColor = colors.primary.copy(alpha = 0.45f),
                    spotColor = colors.primary.copy(alpha = 0.55f)
                )
                .clip(CircleShape)
                .background(colors.primary)
                .border(
                    width = if (colors.isDark) 1.5.dp else 0.dp,
                    color = if (colors.isDark) colors.primaryInk.copy(alpha = 0.35f) else colors.primary,
                    shape = CircleShape
                )
                .semantics {
                    contentDescription = addCd
                }
                .combinedClickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true, color = colors.onPrimary),
                    role = Role.Button,
                    onClick = {
                        haptics.press()
                        if (speedDialExpanded) {
                            speedDialExpanded = false
                        } else {
                            onAddTaskClick()
                        }
                    },
                    onLongClick = {
                        haptics.heavyTick()
                        speedDialExpanded = !speedDialExpanded
                    }
                )
                .testTag("nav_center_add_fab"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = null,
                tint = colors.onPrimary,
                modifier = Modifier
                    .size(28.dp)
                    .rotate(fabRotation)
            )
        }
    }
}

@Composable
private fun NotchedBarNavItem(
    destination: CalmTopDestination,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val label = stringResource(destination.labelRes)
    val pillBg by animateColorAsState(
        targetValue = if (selected) colors.primary else androidx.compose.ui.graphics.Color.Transparent,
        label = "nav_pill_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (selected) {
            colors.onPrimary
        } else {
            colors.textMuted.copy(alpha = if (colors.isDark) 0.78f else 0.72f)
        },
        label = "nav_icon_color"
    )
    val labelColor by animateColorAsState(
        targetValue = if (selected) colors.primary else colors.textMuted,
        label = "nav_label_color"
    )

    Column(
        modifier = modifier
            .defaultMinSize(minWidth = CalmDimensions.minTouchTarget, minHeight = CalmDimensions.minTouchTarget)
            .clip(RoundedCornerShape(CalmRadius.md))
            .semantics(mergeDescendants = true) {
                this.selected = selected
                contentDescription = label
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = true, color = colors.primary),
                role = Role.Tab,
                onClick = onClick
            )
            .padding(vertical = CalmSpacing.xxs)
            .testTag(destination.testTagName),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(CalmRadius.pill))
                .background(pillBg)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = if (selected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Medium
            ),
            color = labelColor,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SpeedDialPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Surface(
        modifier = modifier
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(CalmRadius.pill),
                ambientColor = colors.primary.copy(alpha = 0.2f),
                spotColor = colors.primary.copy(alpha = 0.25f)
            )
            .clip(RoundedCornerShape(CalmRadius.pill))
            .clickable(role = Role.Button, onClick = onClick),
        shape = RoundedCornerShape(CalmRadius.pill),
        color = colors.surfaceElevated,
        border = if (colors.isDark) androidx.compose.foundation.BorderStroke(CalmBorder.thin, colors.border) else null
    ) {
        Row(
            modifier = Modifier.padding(horizontal = CalmSpacing.md, vertical = CalmSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(CalmIconSize.sm)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textPrimary,
                maxLines = 1
            )
        }
    }
}
