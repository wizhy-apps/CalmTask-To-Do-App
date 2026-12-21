package `in`.wizhy.calmtask.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CalendarViewWeek
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import `in`.wizhy.calmtask.BuildConfig
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.StartOfWeek
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.model.ThemeMode
import `in`.wizhy.calmtask.ui.components.CalmAvatar
import `in`.wizhy.calmtask.ui.components.CalmAvatars
import `in`.wizhy.calmtask.ui.components.CalmBottomSheet
import `in`.wizhy.calmtask.ui.components.CalmCard
import `in`.wizhy.calmtask.ui.components.CalmPrimaryButton
import `in`.wizhy.calmtask.ui.components.CalmTextButton
import `in`.wizhy.calmtask.ui.components.CalmTextField
import `in`.wizhy.calmtask.ui.components.CalmThemeModeSelector
import `in`.wizhy.calmtask.ui.components.CalmTopBar
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmElevation
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmListStyle
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

/**
 * CalmTask Settings screen organized into three scannable sections:
 * Appearance (Light / Dark / System), General (Default list, Start of week, Confirm before delete),
 * and About (App name, version, About CalmTask, and Privacy information).
 */
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    activeThemeMode: ThemeMode,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier,
    trashCount: Int = 0,
    onOpenTrash: () -> Unit = {},
    onReplayOnboarding: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics

    var showDefaultListSheet by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAvatarSheet by remember { mutableStateOf(false) }
    var showNameDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                is SettingsUiEffect.ThemeUpdated -> {
                    val labelRes = when (effect.mode) {
                        ThemeMode.LIGHT -> R.string.theme_light
                        ThemeMode.DARK -> R.string.theme_dark
                        ThemeMode.SYSTEM -> R.string.theme_system
                    }
                    onShowMessage(
                        context.getString(R.string.theme_saved_feedback, context.getString(labelRes))
                    )
                }
                is SettingsUiEffect.DefaultListUpdated -> {
                    val msg = if (effect.listName != null) {
                        context.getString(R.string.feedback_default_list_updated, effect.listName)
                    } else {
                        context.getString(R.string.feedback_default_list_cleared)
                    }
                    onShowMessage(msg)
                }
                is SettingsUiEffect.StartOfWeekUpdated -> {
                    val dayRes = when (effect.startOfWeek) {
                        StartOfWeek.MONDAY -> R.string.settings_week_monday
                        StartOfWeek.SUNDAY -> R.string.settings_week_sunday
                    }
                    onShowMessage(
                        context.getString(
                            R.string.feedback_start_of_week_updated,
                            context.getString(dayRes)
                        )
                    )
                }
                is SettingsUiEffect.ConfirmBeforeDeleteUpdated -> {
                    val msgRes = if (effect.enabled) {
                        R.string.feedback_confirm_delete_on
                    } else {
                        R.string.feedback_confirm_delete_off
                    }
                    onShowMessage(context.getString(msgRes))
                }
                SettingsUiEffect.ProfileUpdated ->
                    onShowMessage(context.getString(R.string.profile_updated_feedback))
                is SettingsUiEffect.HapticsUpdated -> {
                    val msgRes = if (effect.enabled) {
                        R.string.feedback_haptics_on
                    } else {
                        R.string.feedback_haptics_off
                    }
                    onShowMessage(context.getString(msgRes))
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("screen_settings")
    ) {
        CalmTopBar(
            title = stringResource(R.string.nav_settings),
            subtitle = stringResource(R.string.settings_subtitle),
            containerColor = Color.Transparent
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("settings_list"),
            contentPadding = PaddingValues(
                start = CalmSpacing.lg,
                end = CalmSpacing.lg,
                top = CalmSpacing.xs,
                bottom = 112.dp
            ),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.md)
        ) {
            // 0. Profile Card (Avatar + Editable Local Display Name)
            item(key = "section_profile") {
                CalmCard(
                    modifier = Modifier.testTag("settings_section_profile")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CalmAvatar(
                            avatarKey = uiState.preferences.avatarKey,
                            size = 64.dp,
                            displayName = uiState.preferences.displayName,
                            modifier = Modifier
                                .clip(androidx.compose.foundation.shape.CircleShape)
                                .clickable(role = Role.Button) {
                                    haptics.tick()
                                    showAvatarSheet = true
                                }
                                .testTag("profile_avatar_button")
                        )
                        Spacer(modifier = Modifier.width(CalmSpacing.md))
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable(role = Role.Button) {
                                    haptics.tick()
                                    showNameDialog = true
                                }
                                .testTag("profile_name_button")
                        ) {
                            Text(
                                text = uiState.preferences.displayName.ifBlank { stringResource(R.string.app_name) },
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.profile_change_avatar),
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.primary
                            )
                        }
                    }
                }
            }

            // 1. Appearance Section
            item(key = "section_appearance") {
                CalmCard(
                    modifier = Modifier.testTag("settings_section_appearance")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                    ) {
                        SettingsIconBadge(
                            icon = Icons.Rounded.Palette,
                            containerColor = colors.accent.copy(alpha = if (colors.isDark) 0.9f else 0.45f),
                            tint = colors.onAccent
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.theme_section_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.semantics { heading() }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.theme_section_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(CalmSpacing.md))

                    CalmThemeModeSelector(
                        selectedMode = activeThemeMode,
                        onSelectMode = { mode ->
                            onSelectThemeMode(mode)
                            viewModel.selectThemeMode(mode)
                        }
                    )

                    Spacer(modifier = Modifier.height(CalmSpacing.sm))

                    val themeDescription = when (activeThemeMode) {
                        ThemeMode.LIGHT -> stringResource(R.string.settings_theme_desc_light)
                        ThemeMode.DARK -> stringResource(R.string.settings_theme_desc_dark)
                        ThemeMode.SYSTEM -> stringResource(R.string.settings_theme_desc_system)
                    }
                    Text(
                        text = themeDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textMuted,
                        modifier = Modifier.testTag("settings_theme_description")
                    )
                }
            }

            // 2. General Section
            item(key = "section_general") {
                CalmCard(
                    modifier = Modifier.testTag("settings_section_general")
                ) {
                    Text(
                        text = stringResource(R.string.settings_section_general),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.semantics { heading() }
                    )

                    Spacer(modifier = Modifier.height(CalmSpacing.sm))

                    // Default List
                    val defaultList = uiState.resolvedDefaultList
                    val defaultListIcon = defaultList?.let { CalmListStyle.resolveIcon(it.iconKey) }
                        ?: Icons.Rounded.Inbox
                    val defaultListContainer = defaultList?.let {
                        CalmListStyle.resolveAccentContainer(it.accentKey)
                    } ?: colors.surfaceSubtle
                    val defaultListLabel = defaultList?.name
                        ?: stringResource(R.string.settings_default_list_none)

                    SettingsNavigationRow(
                        icon = defaultListIcon,
                        iconContainer = defaultListContainer,
                        iconTint = if (defaultList != null) colors.textPrimary else colors.textSecondary,
                        title = stringResource(R.string.settings_default_list_title),
                        subtitle = stringResource(R.string.settings_default_list_subtitle),
                        trailingValue = defaultListLabel,
                        trailingValueTestTag = "settings_default_list_value",
                        onClick = { showDefaultListSheet = true },
                        modifier = Modifier.testTag("settings_default_list_row")
                    )

                    SettingsDivider()

                    // Start of Week
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = CalmSpacing.xs)
                            .testTag("settings_start_of_week_row"),
                        verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SettingsIconBadge(
                                icon = Icons.Rounded.CalendarViewWeek,
                                containerColor = colors.surfaceSubtle,
                                tint = colors.textSecondary
                            )
                            Spacer(modifier = Modifier.width(CalmSpacing.sm))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.settings_start_of_week_title),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = colors.textPrimary
                                )
                                Text(
                                    text = stringResource(R.string.settings_start_of_week_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                        }

                        StartOfWeekSelector(
                            selected = uiState.preferences.startOfWeek,
                            onSelect = viewModel::selectStartOfWeek
                        )
                    }

                    SettingsDivider()

                    // Confirm before deleting (single merged Role.Switch row for TalkBack)
                    val confirmDelete = uiState.preferences.confirmBeforeDelete
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = CalmDimensions.minTouchTarget)
                            .clip(RoundedCornerShape(CalmRadius.sm))
                            .toggleable(
                                value = confirmDelete,
                                role = Role.Switch,
                                onValueChange = viewModel::setConfirmBeforeDelete
                            )
                            .padding(vertical = CalmSpacing.xs)
                            .testTag("settings_confirm_delete_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(
                            icon = Icons.Rounded.DeleteOutline,
                            containerColor = colors.surfaceSubtle,
                            tint = colors.textSecondary
                        )
                        Spacer(modifier = Modifier.width(CalmSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_confirm_delete_title),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.settings_confirm_delete_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(CalmSpacing.sm))
                        Switch(
                            checked = confirmDelete,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimary,
                                checkedTrackColor = colors.primary,
                                checkedBorderColor = colors.primary,
                                uncheckedThumbColor = colors.textSecondary,
                                uncheckedTrackColor = colors.surfaceSubtle,
                                uncheckedBorderColor = colors.border
                            ),
                            modifier = Modifier.testTag("settings_confirm_delete_switch")
                        )
                    }

                    SettingsDivider()

                    // Trash (21-day auto-delete retention)
                    SettingsNavigationRow(
                        icon = Icons.Rounded.DeleteSweep,
                        iconContainer = colors.dangerContainer,
                        iconTint = colors.danger,
                        title = stringResource(R.string.trash_title),
                        subtitle = stringResource(R.string.trash_subtitle),
                        trailingValue = if (trashCount > 0) "$trashCount" else null,
                        trailingValueTestTag = "settings_trash_count",
                        onClick = {
                            haptics.press()
                            onOpenTrash()
                        },
                        modifier = Modifier.testTag("settings_trash_row")
                    )

                    SettingsDivider()

                    // Haptic Feedback toggle
                    val hapticsOn = uiState.preferences.hapticsEnabled
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = CalmDimensions.minTouchTarget)
                            .clip(RoundedCornerShape(CalmRadius.sm))
                            .toggleable(
                                value = hapticsOn,
                                role = Role.Switch,
                                onValueChange = { enabled ->
                                    if (enabled) haptics.confirm()
                                    viewModel.setHapticsEnabled(enabled)
                                }
                            )
                            .padding(vertical = CalmSpacing.xs)
                            .testTag("settings_haptics_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        SettingsIconBadge(
                            icon = Icons.Rounded.Vibration,
                            containerColor = colors.primaryContainer,
                            tint = colors.primary
                        )
                        Spacer(modifier = Modifier.width(CalmSpacing.sm))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_haptics_title),
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = stringResource(R.string.settings_haptics_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(CalmSpacing.sm))
                        Switch(
                            checked = hapticsOn,
                            onCheckedChange = null,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = colors.onPrimary,
                                checkedTrackColor = colors.primary,
                                checkedBorderColor = colors.primary,
                                uncheckedThumbColor = colors.textSecondary,
                                uncheckedTrackColor = colors.surfaceSubtle,
                                uncheckedBorderColor = colors.border
                            ),
                            modifier = Modifier.testTag("settings_haptics_switch")
                        )
                    }
                }
            }

            // 3. About Section
            item(key = "section_about") {
                CalmCard(
                    modifier = Modifier.testTag("settings_section_about")
                ) {
                    Text(
                        text = stringResource(R.string.settings_section_about),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textSecondary,
                        modifier = Modifier.semantics { heading() }
                    )

                    Spacer(modifier = Modifier.height(CalmSpacing.sm))

                    // App identity & Version
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = CalmSpacing.xs)
                            .testTag("settings_about_identity"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_brand_logo),
                            contentDescription = null,
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(CalmRadius.sm))
                        )
                        Spacer(modifier = Modifier.width(CalmSpacing.md))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                modifier = Modifier.testTag("settings_about_app_name")
                            )
                            Text(
                                text = stringResource(
                                    R.string.settings_version_format,
                                    BuildConfig.VERSION_NAME
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                modifier = Modifier.testTag("settings_about_version")
                            )
                        }
                    }

                    SettingsDivider()

                    SettingsNavigationRow(
                        icon = Icons.Rounded.Info,
                        iconContainer = colors.surfaceSubtle,
                        iconTint = colors.textSecondary,
                        title = stringResource(R.string.settings_about_title),
                        subtitle = stringResource(R.string.settings_about_subtitle),
                        onClick = { showAboutDialog = true },
                        modifier = Modifier.testTag("settings_about_row")
                    )

                    SettingsDivider()

                    SettingsNavigationRow(
                        icon = Icons.Rounded.AutoAwesome,
                        iconContainer = colors.primaryContainer,
                        iconTint = colors.primary,
                        title = stringResource(R.string.settings_replay_tour_title),
                        subtitle = stringResource(R.string.settings_replay_tour_subtitle),
                        onClick = {
                            haptics.press()
                            onReplayOnboarding()
                        },
                        modifier = Modifier.testTag("settings_replay_tour_row")
                    )

                    SettingsDivider()

                    SettingsNavigationRow(
                        icon = Icons.Rounded.PrivacyTip,
                        iconContainer = colors.surfaceSubtle,
                        iconTint = colors.textSecondary,
                        title = stringResource(R.string.settings_privacy_title),
                        subtitle = stringResource(R.string.settings_privacy_subtitle),
                        onClick = { showPrivacyDialog = true },
                        modifier = Modifier.testTag("settings_privacy_row")
                    )
                }
            }
        }
    }

    if (showDefaultListSheet) {
        DefaultListPickerSheet(
            selectedListId = uiState.resolvedDefaultList?.id,
            availableLists = uiState.availableLists,
            onSelectList = { chosenList ->
                viewModel.selectDefaultList(chosenList)
                showDefaultListSheet = false
            },
            onDismiss = { showDefaultListSheet = false }
        )
    }

    if (showAboutDialog) {
        SettingsInfoDialog(
            title = stringResource(R.string.settings_about_title),
            body = stringResource(R.string.settings_about_dialog_body),
            onDismiss = { showAboutDialog = false },
            testTag = "settings_about_dialog"
        )
    }

    if (showPrivacyDialog) {
        SettingsInfoDialog(
            title = stringResource(R.string.settings_privacy_dialog_title),
            body = stringResource(R.string.settings_privacy_dialog_body),
            onDismiss = { showPrivacyDialog = false },
            testTag = "settings_privacy_dialog"
        )
    }

    if (showAvatarSheet) {
        AvatarPickerSheet(
            selectedAvatarKey = uiState.preferences.avatarKey,
            displayName = uiState.preferences.displayName,
            onSelectAvatar = { key ->
                haptics.tick()
                viewModel.setAvatarKey(key)
                showAvatarSheet = false
            },
            onDismiss = { showAvatarSheet = false }
        )
    }

    if (showNameDialog) {
        DisplayNameDialog(
            currentName = uiState.preferences.displayName,
            onSave = { nextName ->
                haptics.confirm()
                viewModel.setDisplayName(nextName)
                showNameDialog = false
            },
            onDismiss = { showNameDialog = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun AvatarPickerSheet(
    selectedAvatarKey: String,
    displayName: String,
    onSelectAvatar: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.profile_avatar_sheet_title),
        modifier = Modifier.testTag("avatar_picker_sheet")
    ) {
        androidx.compose.foundation.layout.FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = CalmSpacing.sm),
            maxItemsInEachRow = 3,
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.md)
        ) {
            CalmAvatars.options.forEach { option ->
                val isSelected = selectedAvatarKey == option.key
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clip(RoundedCornerShape(CalmRadius.md))
                        .clickable(role = Role.RadioButton) { onSelectAvatar(option.key) }
                        .padding(CalmSpacing.xxs)
                        .testTag("avatar_option_${option.key}")
                ) {
                    Box(
                        modifier = Modifier
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .border(
                                width = if (isSelected) 3.dp else 1.5.dp,
                                color = if (isSelected) colors.primary else colors.border,
                                shape = androidx.compose.foundation.shape.CircleShape
                            )
                            .padding(3.dp)
                    ) {
                        CalmAvatar(
                            avatarKey = option.key,
                            size = 64.dp,
                            showRing = false,
                            displayName = displayName,
                            contentDescription = option.label
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isSelected) colors.primary else colors.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DisplayNameDialog(
    currentName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(CalmRadius.xl),
        containerColor = colors.surfaceElevated,
        tonalElevation = CalmElevation.none,
        title = {
            Text(
                text = stringResource(R.string.profile_edit_name_title),
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            CalmTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.profile_name_label),
                placeholder = stringResource(R.string.profile_name_placeholder),
                fieldTestTag = "profile_name_input"
            )
        },
        confirmButton = {
            CalmPrimaryButton(
                text = stringResource(R.string.action_save),
                onClick = { onSave(name) }
            )
        },
        dismissButton = {
            CalmTextButton(
                text = stringResource(R.string.action_cancel),
                onClick = onDismiss,
                contentColor = colors.textSecondary
            )
        }
    )
}

@Composable
private fun StartOfWeekSelector(
    selected: StartOfWeek,
    onSelect: (StartOfWeek) -> Unit
) {
    val colors = CalmTaskTheme.colors
    val options = listOf(
        StartOfWeek.MONDAY to R.string.settings_week_monday,
        StartOfWeek.SUNDAY to R.string.settings_week_sunday
    )

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CalmRadius.md),
        color = colors.surfaceSubtle,
        border = BorderStroke(CalmBorder.thin, colors.border)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup()
                .padding(CalmSpacing.xxs),
            horizontalArrangement = Arrangement.spacedBy(CalmSpacing.xxs)
        ) {
            options.forEach { (option, labelRes) ->
                val isSelected = selected == option
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = CalmDimensions.minTouchTarget)
                        .clip(RoundedCornerShape(CalmRadius.sm))
                        .selectable(
                            selected = isSelected,
                            role = Role.RadioButton,
                            onClick = { onSelect(option) }
                        )
                        .testTag("start_of_week_${option.name.lowercase()}"),
                    shape = RoundedCornerShape(CalmRadius.sm),
                    color = if (isSelected) colors.surfaceElevated else Color.Transparent,
                    border = if (isSelected) BorderStroke(CalmBorder.thin, colors.primary) else null,
                    shadowElevation = if (isSelected && !colors.isDark) CalmElevation.subtle else CalmElevation.none
                ) {
                    Box(
                        modifier = Modifier.padding(
                            horizontal = CalmSpacing.sm,
                            vertical = CalmSpacing.xs
                        ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(labelRes),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) colors.primary else colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsNavigationRow(
    icon: ImageVector,
    iconContainer: Color,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    trailingValue: String? = null,
    trailingValueTestTag: String? = null
) {
    val colors = CalmTaskTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalmDimensions.minTouchTarget)
            .clip(RoundedCornerShape(CalmRadius.sm))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(vertical = CalmSpacing.xs),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SettingsIconBadge(
            icon = icon,
            containerColor = iconContainer,
            tint = iconTint
        )
        Spacer(modifier = Modifier.width(CalmSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingValue != null) {
            Spacer(modifier = Modifier.width(CalmSpacing.xs))
            Surface(
                shape = RoundedCornerShape(CalmRadius.pill),
                color = colors.surfaceSubtle,
                modifier = Modifier.widthIn(max = 132.dp)
            ) {
                Text(
                    text = trailingValue,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.xxs)
                        .then(
                            if (trailingValueTestTag != null) {
                                Modifier.testTag(trailingValueTestTag)
                            } else {
                                Modifier
                            }
                        )
                )
            }
        }
        Spacer(modifier = Modifier.width(CalmSpacing.xxs))
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = stringResource(R.string.cd_open_setting_detail, title),
            tint = colors.textMuted,
            modifier = Modifier.size(CalmIconSize.sm)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DefaultListPickerSheet(
    selectedListId: String?,
    availableLists: List<TaskList>,
    onSelectList: (TaskList?) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.settings_default_list_sheet_title),
        modifier = Modifier.testTag("settings_default_list_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .selectableGroup(),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.xs)
        ) {
            DefaultListOptionRow(
                label = stringResource(R.string.settings_default_list_option_none),
                icon = Icons.Rounded.Inbox,
                accentContainer = colors.surfaceSubtle,
                selected = selectedListId == null,
                onClick = { onSelectList(null) },
                modifier = Modifier.testTag("default_list_option_none")
            )

            availableLists.forEach { list ->
                DefaultListOptionRow(
                    label = list.name,
                    icon = CalmListStyle.resolveIcon(list.iconKey),
                    accentContainer = CalmListStyle.resolveAccentContainer(list.accentKey),
                    selected = selectedListId == list.id,
                    onClick = { onSelectList(list) },
                    modifier = Modifier.testTag("default_list_option_${list.id}")
                )
            }
        }
    }
}

@Composable
private fun DefaultListOptionRow(
    label: String,
    icon: ImageVector,
    accentContainer: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = CalmDimensions.minTouchTarget)
            .clip(RoundedCornerShape(CalmRadius.md))
            .selectable(
                selected = selected,
                role = Role.RadioButton,
                onClick = onClick
            ),
        shape = RoundedCornerShape(CalmRadius.md),
        color = if (selected) colors.surfaceSubtle else Color.Transparent
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.xs),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SettingsIconBadge(
                icon = icon,
                containerColor = accentContainer,
                tint = colors.textPrimary
            )
            Spacer(modifier = Modifier.width(CalmSpacing.md))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(CalmIconSize.sm)
                )
            }
        }
    }
}

@Composable
private fun SettingsInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
    testTag: String
) {
    val colors = CalmTaskTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag(testTag),
        shape = RoundedCornerShape(CalmRadius.xl),
        containerColor = colors.surfaceElevated,
        tonalElevation = CalmElevation.none,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        },
        text = {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary
            )
        },
        confirmButton = {
            CalmPrimaryButton(
                text = stringResource(R.string.action_close),
                onClick = onDismiss,
                modifier = Modifier.testTag("${testTag}_close_button")
            )
        }
    )
}

@Composable
private fun SettingsIconBadge(
    icon: ImageVector,
    containerColor: Color,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(CalmRadius.sm))
            .background(containerColor),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(CalmIconSize.sm)
        )
    }
}

@Composable
private fun SettingsDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = CalmSpacing.xs),
        thickness = CalmBorder.thin,
        color = CalmTaskTheme.colors.divider
    )
}
