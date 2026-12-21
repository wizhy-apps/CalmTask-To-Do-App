package `in`.wizhy.calmtask

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import `in`.wizhy.calmtask.ui.ThemeViewModel
import `in`.wizhy.calmtask.ui.navigation.CalmTaskApp
import `in`.wizhy.calmtask.ui.theme.CalmTaskTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as CalmTaskApplication).container

        setContent {
            val themeViewModel: ThemeViewModel = viewModel(
                factory = ThemeViewModel.factory(appContainer.settingsRepository)
            )
            val userPreferences by themeViewModel.userPreferences.collectAsStateWithLifecycle()

            CalmTaskTheme(
                themeMode = userPreferences.themeMode,
                hapticsEnabled = userPreferences.hapticsEnabled
            ) {
                CalmTaskApp(
                    themeMode = userPreferences.themeMode,
                    onSelectThemeMode = themeViewModel::setThemeMode,
                    taskRepository = appContainer.taskRepository,
                    taskListRepository = appContainer.taskListRepository,
                    settingsRepository = appContainer.settingsRepository
                )
            }
        }
    }
}
