package `in`.wizhy.calmtask.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import `in`.wizhy.calmtask.data.repository.SettingsRepository
import `in`.wizhy.calmtask.domain.model.ThemeMode
import `in`.wizhy.calmtask.domain.model.UserPreferences
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Root ViewModel managing CalmTask persisted preferences and appearance mode
 * (Light / Dark / System) across the entire application lifecycle.
 */
class ThemeViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    val userPreferences: StateFlow<UserPreferences> = settingsRepository.preferencesFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UserPreferences()
        )

    val themeMode: StateFlow<ThemeMode> = userPreferences
        .map { it.themeMode }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ThemeMode.LIGHT
        )

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.setThemeMode(mode)
        }
    }

    fun setHasSeenOnboarding(seen: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHasSeenOnboarding(seen)
        }
    }

    fun setDisplayName(name: String) {
        viewModelScope.launch {
            settingsRepository.setDisplayName(name)
        }
    }

    fun setAvatarKey(avatarKey: String) {
        viewModelScope.launch {
            settingsRepository.setAvatarKey(avatarKey)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setHapticsEnabled(enabled)
        }
    }

    companion object {
        fun factory(settingsRepository: SettingsRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    require(modelClass.isAssignableFrom(ThemeViewModel::class.java)) {
                        "Unknown ViewModel class: ${modelClass.name}"
                    }
                    return ThemeViewModel(settingsRepository) as T
                }
            }
    }
}
