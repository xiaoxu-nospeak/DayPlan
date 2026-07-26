package com.dayplan.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.navigation.compose.rememberNavController
import com.dayplan.app.ui.navigation.Route
import com.dayplan.app.ui.navigation.SetupNavigation
import com.dayplan.app.ui.theme.DayPlanTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.flow.map

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var dataStore: DataStore<Preferences>

    private val pendingNavigationIntent = mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Capture the launching intent for notification click navigation
        pendingNavigationIntent.value = intent

        setContent {
            val darkMode by rememberDarkModePreference(dataStore)
            val dynamicColor by rememberDynamicColorPreference(dataStore)

            DayPlanTheme(darkTheme = darkMode, dynamicColor = dynamicColor) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()

                    // Handle navigation from notification clicks
                    val pendingIntent by remember { pendingNavigationIntent }
                    LaunchedEffect(pendingIntent) {
                        val navIntent = pendingIntent ?: return@LaunchedEffect
                        val taskId = navIntent.getLongExtra("taskId", -1L)
                        val addTask = navIntent.getBooleanExtra("addTask", false)
                        val openPomodoro = navIntent.getBooleanExtra("openPomodoro", false)
                        val pomodoroTaskId = navIntent.getLongExtra("pomodoroTaskId", -1L)
                        val openHabits = navIntent.getBooleanExtra("openHabits", false)

                        when {
                            addTask -> {
                                navController.navigate(Route.TaskDetail.createRoute())
                            }
                            taskId > 0 -> {
                                navController.navigate(Route.TaskDetail.createRoute(taskId))
                            }
                            openPomodoro -> {
                                val routeTaskId = if (pomodoroTaskId > 0) pomodoroTaskId else null
                                navController.navigate(Route.Pomodoro.createRoute(routeTaskId))
                            }
                            openHabits -> {
                                navController.navigate(Route.Habits.route)
                            }
                        }
                        // Clear so the same intent doesn't trigger navigation again
                        pendingNavigationIntent.value = null
                    }

                    SetupNavigation(navController = navController)
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingNavigationIntent.value = intent
    }
}

@Composable
private fun rememberDarkModePreference(dataStore: DataStore<Preferences>): State<Boolean> {
    val darkModeKey = stringPreferencesKey("dark_mode")
    val systemDarkMode = isSystemInDarkTheme()

    val flow = remember(dataStore) {
        dataStore.data.map { prefs ->
            when (prefs[darkModeKey] ?: "SYSTEM") {
                "DARK" -> true
                "LIGHT" -> false
                else -> systemDarkMode
            }
        }
    }

    return flow.collectAsState(initial = systemDarkMode)
}

@Composable
private fun rememberDynamicColorPreference(dataStore: DataStore<Preferences>): State<Boolean> {
    val dynamicColorKey = booleanPreferencesKey("dynamic_color")

    val flow = remember(dataStore) {
        dataStore.data.map { prefs ->
            prefs[dynamicColorKey] ?: true
        }
    }

    return flow.collectAsState(initial = true)
}
