package `in`.wizhy.calmtask.data.local.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import `in`.wizhy.calmtask.domain.model.StartOfWeek
import `in`.wizhy.calmtask.domain.model.ThemeMode
import `in`.wizhy.calmtask.domain.model.UserPreferences
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private val Context.calmTaskDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "calmtask_preferences"
)

/**
 * Local DataStore wrapper persisting CalmTask user preferences across app restarts.
 */
class UserPreferencesStore(private val dataStore: DataStore<Preferences>) {

    constructor(context: Context) : this(context.applicationContext.calmTaskDataStore)

    val preferencesFlow: Flow<UserPreferences> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            UserPreferences(
                themeMode = ThemeMode.fromStorageKey(preferences[KEY_THEME_MODE]),
                defaultListId = preferences[KEY_DEFAULT_LIST_ID]?.takeIf { it.isNotBlank() },
                startOfWeek = StartOfWeek.fromStorageKey(preferences[KEY_START_OF_WEEK]),
                confirmBeforeDelete = preferences[KEY_CONFIRM_BEFORE_DELETE] ?: true,
                hasSeenOnboarding = preferences[KEY_HAS_SEEN_ONBOARDING] ?: false,
                displayName = preferences[KEY_DISPLAY_NAME].orEmpty(),
                avatarKey = preferences[KEY_AVATAR_KEY]?.takeIf { it.isNotBlank() } ?: "avatar_1",
                hapticsEnabled = preferences[KEY_HAPTICS_ENABLED] ?: true
            )
        }
        .distinctUntilChanged()

    val themeModeFlow: Flow<ThemeMode> = preferencesFlow
        .map { it.themeMode }
        .distinctUntilChanged()

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[KEY_THEME_MODE] = mode.storageKey
        }
    }

    suspend fun setDefaultListId(listId: String?) {
        dataStore.edit { preferences ->
            if (listId.isNullOrBlank()) {
                preferences.remove(KEY_DEFAULT_LIST_ID)
            } else {
                preferences[KEY_DEFAULT_LIST_ID] = listId
            }
        }
    }

    suspend fun setStartOfWeek(startOfWeek: StartOfWeek) {
        dataStore.edit { preferences ->
            preferences[KEY_START_OF_WEEK] = startOfWeek.storageKey
        }
    }

    suspend fun setConfirmBeforeDelete(confirm: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_CONFIRM_BEFORE_DELETE] = confirm
        }
    }

    suspend fun setHasSeenOnboarding(seen: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_HAS_SEEN_ONBOARDING] = seen
        }
    }

    suspend fun setDisplayName(name: String) {
        dataStore.edit { preferences ->
            preferences[KEY_DISPLAY_NAME] = name.trim()
        }
    }

    suspend fun setAvatarKey(avatarKey: String) {
        dataStore.edit { preferences ->
            preferences[KEY_AVATAR_KEY] = avatarKey.ifBlank { "avatar_1" }
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[KEY_HAPTICS_ENABLED] = enabled
        }
    }

    companion object {
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_DEFAULT_LIST_ID = stringPreferencesKey("default_list_id")
        val KEY_START_OF_WEEK = stringPreferencesKey("start_of_week")
        val KEY_CONFIRM_BEFORE_DELETE = booleanPreferencesKey("confirm_before_delete")
        val KEY_HAS_SEEN_ONBOARDING = booleanPreferencesKey("has_seen_onboarding")
        val KEY_DISPLAY_NAME = stringPreferencesKey("display_name")
        val KEY_AVATAR_KEY = stringPreferencesKey("avatar_key")
        val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }
}
