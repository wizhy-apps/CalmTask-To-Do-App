package `in`.wizhy.calmtask.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calmtask.data.repository.SettingsRepository
import `in`.wizhy.calmtask.data.repository.TaskListRepository
import `in`.wizhy.calmtask.domain.model.StartOfWeek
import `in`.wizhy.calmtask.domain.model.TaskList
import `in`.wizhy.calmtask.domain.model.ThemeMode
import `in`.wizhy.calmtask.domain.model.UserPreferences
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * UI state for the CalmTask Settings screen.
 */
data class SettingsUiState(
    val preferences: UserPreferences = UserPreferences(),
    val availableLists: List<TaskList> = emptyList(),
    val resolvedDefaultList: TaskList? = null
)

/**
 * One-shot feedback events emitted when settings are updated.
 */
sealed interface SettingsUiEffect {
    data class ThemeUpdated(val mode: ThemeMode) : SettingsUiEffect
    data class DefaultListUpdated(val listName: String?) : SettingsUiEffect
    data class StartOfWeekUpdated(val startOfWeek: StartOfWeek) : SettingsUiEffect
    data class ConfirmBeforeDeleteUpdated(val enabled: Boolean) : SettingsUiEffect
    data object ProfileUpdated : SettingsUiEffect
    data class HapticsUpdated(val enabled: Boolean) : SettingsUiEffect
}

/**
 * ViewModel backing the Phase 7 Settings screen, coordinating DataStore preferences
 * with the local task lists repository for default list selection.
 */
class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val taskListRepository: TaskListRepository
) : ViewModel() {

    private val _effects = MutableSharedFlow<SettingsUiEffect>(extraBufferCapacity = 8)
    val effects: SharedFlow<SettingsUiEffect> = _effects.asSharedFlow()

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.preferencesFlow,
        taskListRepository.observeAllLists()
    ) { preferences, lists ->
        val resolvedDefault = preferences.defaultListId?.let { targetId ->
            lists.firstOrNull { it.id == targetId }
        }
        SettingsUiState(
            preferences = preferences,
            availableLists = lists,
            resolvedDefaultList = resolvedDefault
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState()
    )

    init {
        viewModelScope.launch {
            runCatching { taskListRepository.ensureDefaultListsSeeded() }
        }
    }

    fun selectThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
            _effects.tryEmit(SettingsUiEffect.ThemeUpdated(mode))
        }
    }

    fun selectDefaultList(list: TaskList?) {
        viewModelScope.launch {
            settingsRepository.setDefaultListId(list?.id)
            _effects.tryEmit(SettingsUiEffect.DefaultListUpdated(list?.name))
        }
    }

    fun selectStartOfWeek(startOfWeek: StartOfWeek) {
        if (uiState.value.preferences.startOfWeek == startOfWeek) return
        viewModelScope.launch {
            settingsRepository.setStartOfWeek(startOfWeek)
            _effects.tryEmit(SettingsUiEffect.StartOfWeekUpdated(startOfWeek))
        }
    }

    fun setConfirmBeforeDelete(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setConfirmBeforeDelete(enabled)
            _effects.tryEmit(SettingsUiEffect.ConfirmBeforeDeleteUpdated(enabled))
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            settingsRepository.setDisplayName(name)
            _effects.tryEmit(SettingsUiEffect.ProfileUpdated)
        }
    }

    fun setAvatarKey(avatarKey: String) {
        viewModelScope.launch {
            settingsRepository.setAvatarKey(avatarKey)
            _effects.tryEmit(SettingsUiEffect.ProfileUpdated)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
            _effects.tryEmit(SettingsUiEffect.HapticsUpdated(enabled))
        }
    }

    companion object {
        fun factory(
            settingsRepository: SettingsRepository,
            taskListRepository: TaskListRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                    "Unknown ViewModel class: ${modelClass.name}"
                }
                return SettingsViewModel(
                    settingsRepository = settingsRepository,
                    taskListRepository = taskListRepository
                ) as T
            }
        }
    }
}
