package `in`.wizhy.calmtask.ui.screens.lists

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import `in`.wizhy.calmtask.R
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.util.CalmDateUtils
import `in`.wizhy.calmtask.domain.util.ProjectLogoStorage
import `in`.wizhy.calmtask.ui.components.CalmBottomSheet
import `in`.wizhy.calmtask.ui.components.CalmCategoryBadge
import `in`.wizhy.calmtask.ui.components.CalmFormFieldCard
import `in`.wizhy.calmtask.ui.components.CalmMultilineField
import `in`.wizhy.calmtask.ui.components.CalmPrimaryButton
import `in`.wizhy.calmtask.ui.components.CalmSecondaryButton
import `in`.wizhy.calmtask.ui.components.CalmTextButton
import `in`.wizhy.calmtask.ui.components.CalmTextField
import `in`.wizhy.calmtask.ui.theme.CalmBorder
import `in`.wizhy.calmtask.ui.theme.CalmDimensions
import `in`.wizhy.calmtask.ui.theme.CalmIconSize
import `in`.wizhy.calmtask.ui.theme.CalmListStyle
import `in`.wizhy.calmtask.ui.theme.CalmRadius
import `in`.wizhy.calmtask.ui.theme.CalmSpacing
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme
import kotlinx.coroutines.launch

/**
 * Validated payload emitted when creating or updating a [TaskList] / Project Group.
 */
data class ListEditorResult(
    val name: String,
    val iconKey: String,
    val accentKey: String,
    val description: String = "",
    val startDate: String? = null,
    val endDate: String? = null,
    val logoPath: String? = null
)

/**
 * Redesigned Create / Edit Project Group modal sheet matching Figma Screen 4:
 * - Floating white card-per-field layout (Name, Description, Start/End Date, Logo)
 * - "Change Logo" button opening the visual picker (16 two-tone pastel icons / 8 pastel swatches
 *   + permissionless Gallery photo picker)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListEditorSheet(
    editingList: TaskList?,
    onSave: (ListEditorResult) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics
    val isEditMode = editingList != null

    var name by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.name ?: "") }
    var description by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.description ?: "") }
    var startDate by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.startDate) }
    var endDate by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.endDate) }
    var iconKey by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.iconKey ?: "work") }
    var accentKey by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.accentKey ?: "lavender") }
    var logoPath by rememberSaveable(editingList?.id) { mutableStateOf(editingList?.logoPath) }
    var nameError by rememberSaveable(editingList?.id) { mutableStateOf<String?>(null) }

    var showLogoSheet by rememberSaveable { mutableStateOf(false) }
    var datePickerTarget by rememberSaveable { mutableStateOf<String?>(null) } // "start" | "end"

    val todayIso = remember { CalmDateUtils.todayIso() }
    val nameErrorText = stringResource(R.string.list_editor_name_error)

    val attemptSave: () -> Unit = {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) {
            haptics.reject()
            nameError = nameErrorText
        } else {
            haptics.confirm()
            onSave(
                ListEditorResult(
                    name = trimmed,
                    iconKey = iconKey,
                    accentKey = accentKey,
                    description = description.trim(),
                    startDate = startDate,
                    endDate = endDate,
                    logoPath = logoPath
                )
            )
        }
    }

    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(
            if (isEditMode) R.string.list_editor_edit_title else R.string.list_editor_create_title
        ),
        modifier = modifier.testTag("list_editor_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
        ) {
            // 1. Project / Group Name Card
            CalmFormFieldCard {
                CalmTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (nameError != null && it.isNotBlank()) nameError = null
                    },
                    label = stringResource(R.string.list_editor_name_label),
                    placeholder = stringResource(R.string.list_editor_name_placeholder),
                    errorMessage = nameError,
                    fieldTestTag = "list_editor_name_field",
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(onDone = { attemptSave() }),
                    modifier = Modifier.testTag("list_editor_name_input")
                )
            }

            // 2. Description Card
            CalmFormFieldCard {
                CalmMultilineField(
                    value = description,
                    onValueChange = { description = it },
                    label = stringResource(R.string.editor_field_desc_label),
                    placeholder = stringResource(R.string.list_editor_desc_placeholder),
                    fieldTestTag = "list_editor_description_field",
                    minLines = 2,
                    maxLines = 4
                )
            }

            // 3. Start Date Card
            DateSelectorCard(
                label = stringResource(R.string.list_editor_start_date),
                dateIso = startDate,
                todayIso = todayIso,
                onClick = {
                    haptics.tick()
                    datePickerTarget = "start"
                }
            )

            // 4. End Date Card
            DateSelectorCard(
                label = stringResource(R.string.list_editor_end_date),
                dateIso = endDate,
                todayIso = todayIso,
                onClick = {
                    haptics.tick()
                    datePickerTarget = "end"
                }
            )

            // 5. Logo Card ("Grocery Shop  [Change Logo]")
            CalmFormFieldCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CalmCategoryBadge(
                        iconKey = iconKey,
                        accentKey = accentKey,
                        logoPath = logoPath,
                        size = 44.dp,
                        iconSize = 22.dp,
                        cornerRadius = CalmRadius.sm
                    )
                    Spacer(modifier = Modifier.width(CalmSpacing.sm))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.list_editor_logo_caption),
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textMuted
                        )
                        Text(
                            text = name.ifBlank { stringResource(R.string.list_editor_logo_default_label) },
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(CalmRadius.sm))
                            .clickable(role = Role.Button) {
                                haptics.press()
                                showLogoSheet = true
                            }
                            .testTag("list_editor_change_logo_button"),
                        shape = RoundedCornerShape(CalmRadius.sm),
                        color = colors.primaryContainer
                    ) {
                        Text(
                            text = stringResource(R.string.list_editor_change_logo),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = colors.primaryInk,
                            modifier = Modifier.padding(horizontal = CalmSpacing.sm, vertical = CalmSpacing.xs)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(CalmSpacing.xs))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
            ) {
                CalmSecondaryButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("list_editor_cancel_button")
                )
                CalmPrimaryButton(
                    text = stringResource(
                        if (isEditMode) R.string.action_save_list else R.string.action_create_list
                    ),
                    onClick = attemptSave,
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("list_editor_save_button")
                )
            }
        }
    }

    if (showLogoSheet) {
        GroupLogoPickerSheet(
            initialIconKey = iconKey,
            initialAccentKey = accentKey,
            initialLogoPath = logoPath,
            onSave = { nextIcon, nextAccent, nextLogoPath ->
                iconKey = nextIcon
                accentKey = nextAccent
                logoPath = nextLogoPath
                showLogoSheet = false
            },
            onDismiss = { showLogoSheet = false }
        )
    }

    datePickerTarget?.let { target ->
        val currentIso = if (target == "start") startDate else endDate
        val initialMillis = remember(currentIso, todayIso) {
            CalmDateUtils.isoDateToUtcMidnightMillis(currentIso ?: todayIso)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        val datePickerColors = DatePickerDefaults.colors(
            containerColor = colors.surfaceElevated,
            titleContentColor = colors.textSecondary,
            headlineContentColor = colors.textPrimary,
            weekdayContentColor = colors.textSecondary,
            subheadContentColor = colors.textSecondary,
            navigationContentColor = colors.textPrimary,
            yearContentColor = colors.textPrimary,
            currentYearContentColor = colors.primary,
            selectedYearContentColor = colors.onPrimary,
            selectedYearContainerColor = colors.primary,
            dayContentColor = colors.textPrimary,
            selectedDayContentColor = colors.onPrimary,
            selectedDayContainerColor = colors.primary,
            todayContentColor = colors.primary,
            todayDateBorderColor = colors.primary,
            dividerColor = colors.divider
        )
        DatePickerDialog(
            onDismissRequest = { datePickerTarget = null },
            shape = RoundedCornerShape(CalmRadius.xl),
            colors = datePickerColors,
            confirmButton = {
                CalmPrimaryButton(
                    text = stringResource(R.string.action_confirm),
                    onClick = {
                        haptics.confirm()
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = CalmDateUtils.utcMidnightMillisToIsoDate(millis)
                            if (target == "start") startDate = picked else endDate = picked
                        }
                        datePickerTarget = null
                    }
                )
            },
            dismissButton = {
                CalmTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = { datePickerTarget = null },
                    contentColor = colors.textSecondary
                )
            }
        ) {
            DatePicker(state = datePickerState, colors = datePickerColors)
        }
    }
}

@Composable
private fun DateSelectorCard(
    label: String,
    dateIso: String?,
    todayIso: String,
    onClick: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    CalmFormFieldCard(onClick = onClick) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = CalmDimensions.minTouchTarget),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(CalmRadius.sm))
                    .background(colors.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = null,
                    tint = colors.primary,
                    modifier = Modifier.size(CalmIconSize.sm)
                )
            }
            Spacer(modifier = Modifier.width(CalmSpacing.sm))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textMuted
                )
                Text(
                    text = dateIso?.let { CalmDateUtils.formatRelativeDate(it, todayIso) }
                        ?: stringResource(R.string.editor_date_none),
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                    color = if (dateIso == null) colors.textMuted else colors.textPrimary
                )
            }
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = null,
                tint = colors.textSecondary
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GroupLogoPickerSheet(
    initialIconKey: String,
    initialAccentKey: String,
    initialLogoPath: String?,
    onSave: (iconKey: String, accentKey: String, logoPath: String?) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CalmTaskTheme.colors
    val haptics = CalmTaskTheme.haptics
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedIconKey by remember { mutableStateOf(initialIconKey) }
    var selectedAccentKey by remember { mutableStateOf(initialAccentKey) }
    var selectedLogoPath by remember { mutableStateOf(initialLogoPath) }
    var isPhotoTab by remember { mutableStateOf(initialLogoPath != null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val savedPath = ProjectLogoStorage.saveFromUri(context, uri)
                if (savedPath != null) {
                    val previousPath = selectedLogoPath
                    if (previousPath != null && previousPath != initialLogoPath && previousPath != savedPath) {
                        ProjectLogoStorage.deleteLogo(previousPath)
                    }
                    haptics.confirm()
                    selectedLogoPath = savedPath
                    isPhotoTab = true
                }
            }
        }
    }

    CalmBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(R.string.logo_picker_title),
        modifier = Modifier.testTag("group_logo_picker_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(CalmSpacing.md)
        ) {
            // Segmented Tabs: Icons / Custom Photo
            Surface(
                shape = RoundedCornerShape(CalmRadius.pill),
                color = colors.surfaceSubtle,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(4.dp)) {
                    listOf(
                        false to R.string.logo_picker_tab_icons,
                        true to R.string.logo_picker_tab_photo
                    ).forEach { (tabIsPhoto, labelRes) ->
                        val active = isPhotoTab == tabIsPhoto
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 40.dp)
                                .clip(RoundedCornerShape(CalmRadius.pill))
                                .clickable(role = Role.Tab) {
                                    haptics.segmentTick()
                                    isPhotoTab = tabIsPhoto
                                },
                            shape = RoundedCornerShape(CalmRadius.pill),
                            color = if (active) colors.primary else Color.Transparent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = stringResource(labelRes),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) colors.onPrimary else colors.textSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (!isPhotoTab) {
                // 16 Two-Tone Pastel Icons
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                ) {
                    CalmListStyle.iconOptions.forEach { option ->
                        val isSelected = selectedIconKey == option.key && selectedLogoPath == null
                        val accent = CalmListStyle.resolveAccent(option.defaultAccentKey)
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(CalmRadius.md))
                                .background(accent.containerColor())
                                .border(
                                    width = if (isSelected) 2.dp else CalmBorder.thin,
                                    color = if (isSelected) colors.primary else Color.Transparent,
                                    shape = RoundedCornerShape(CalmRadius.md)
                                )
                                .semantics { contentDescription = option.label }
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        haptics.tick()
                                        selectedIconKey = option.key
                                        selectedLogoPath = null
                                    }
                                )
                                .testTag("list_icon_${option.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = option.icon,
                                contentDescription = null,
                                tint = accent.iconTint(),
                                modifier = Modifier.size(CalmIconSize.md)
                            )
                        }
                    }
                }

                // 8 Pastel Accent Swatches
                FlowRow(
                    modifier = Modifier.selectableGroup(),
                    horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm),
                    verticalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
                ) {
                    CalmListStyle.accentOptions.forEach { option ->
                        val isSelected = selectedAccentKey == option.key
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(option.containerColor())
                                .border(
                                    width = if (isSelected) 2.dp else CalmBorder.thin,
                                    color = if (isSelected) colors.primary else option.iconTint().copy(alpha = 0.35f),
                                    shape = CircleShape
                                )
                                .semantics { contentDescription = option.label }
                                .selectable(
                                    selected = isSelected,
                                    role = Role.RadioButton,
                                    onClick = {
                                        haptics.tick()
                                        selectedAccentKey = option.key
                                    }
                                )
                                .testTag("list_accent_${option.key}"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = null,
                                    tint = option.iconTint(),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = CalmBorder.thin, color = colors.divider)

            // Clean Gallery Upload Card (NO technical WebP text shown to users!)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(CalmRadius.md))
                    .clickable(role = Role.Button) {
                        haptics.press()
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .testTag("logo_upload_gallery_button"),
                shape = RoundedCornerShape(CalmRadius.md),
                color = colors.primaryContainer.copy(alpha = if (colors.isDark) 0.5f else 0.55f),
                border = BorderStroke(CalmBorder.thin, colors.primary.copy(alpha = 0.45f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(CalmSpacing.md),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (selectedLogoPath != null) {
                        CalmCategoryBadge(
                            iconKey = selectedIconKey,
                            accentKey = selectedAccentKey,
                            logoPath = selectedLogoPath,
                            size = 36.dp,
                            cornerRadius = CalmRadius.xs
                        )
                        Spacer(modifier = Modifier.width(CalmSpacing.sm))
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PhotoLibrary,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(CalmIconSize.sm)
                        )
                        Spacer(modifier = Modifier.width(CalmSpacing.xs))
                    }
                    Text(
                        text = stringResource(R.string.logo_picker_upload_gallery),
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = colors.primaryInk
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(CalmSpacing.sm)
            ) {
                CalmSecondaryButton(
                    text = stringResource(R.string.logo_picker_reset_icon),
                    onClick = {
                        haptics.softToggle()
                        selectedLogoPath = null
                        isPhotoTab = false
                    },
                    modifier = Modifier.weight(1f)
                )
                CalmPrimaryButton(
                    text = stringResource(R.string.logo_picker_save),
                    onClick = {
                        haptics.confirm()
                        onSave(selectedIconKey, selectedAccentKey, selectedLogoPath)
                    },
                    modifier = Modifier.weight(1.2f)
                )
            }
        }
    }
}
