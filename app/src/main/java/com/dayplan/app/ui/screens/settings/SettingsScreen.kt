package com.dayplan.app.ui.screens.settings

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.dayplan.app.R
import com.dayplan.app.service.DataExporter
import com.dayplan.app.ui.theme.DayPlanSpacing
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import androidx.datastore.core.DataStore

// Preference keys
object SettingsKeys {
    val DARK_MODE = stringPreferencesKey("dark_mode")
    val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
    val WORK_DURATION = intPreferencesKey("pomodoro_work_duration")
    val SHORT_BREAK = intPreferencesKey("pomodoro_short_break")
    val LONG_BREAK = intPreferencesKey("pomodoro_long_break")
    val LONG_BREAK_INTERVAL = intPreferencesKey("pomodoro_long_break_interval")
    val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
}

enum class DarkModeOption {
    SYSTEM,
    LIGHT,
    DARK
}

data class SettingsUiState(
    val darkMode: DarkModeOption = DarkModeOption.SYSTEM,
    val dynamicColor: Boolean = true,
    val workDuration: Int = 25,
    val shortBreak: Int = 5,
    val longBreak: Int = 15,
    val longBreakInterval: Int = 4,
    val notificationsEnabled: Boolean = true
)

sealed class ExportResult {
    data object Success : ExportResult()
    data class Error(val message: String) : ExportResult()
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val dataExporter: DataExporter
) : ViewModel() {

    private val _exportResult = mutableStateOf<ExportResult?>(null)
    val exportResult: ExportResult? get() = _exportResult.value

    fun exportTasks(onResult: (Result<String>) -> Unit) {
        viewModelScope.launch {
            try {
                val json = dataExporter.exportToJson()
                onResult(Result.success(json))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    fun clearExportResult() {
        _exportResult.value = null
    }

    fun importTasks(uri: Uri, context: Context, onResult: (Result<Int>) -> Unit) {
        viewModelScope.launch {
            try {
                val json = context.contentResolver.openInputStream(uri)?.bufferedReader()?.readText()
                    ?: throw IOException("Cannot read file")
                val count = dataExporter.importFromJson(json)
                onResult(Result.success(count))
            } catch (e: Exception) {
                onResult(Result.failure(e))
            }
        }
    }

    val uiState: StateFlow<SettingsUiState> = dataStore.data.map { prefs ->
        SettingsUiState(
            darkMode = try {
                DarkModeOption.valueOf(
                    prefs[SettingsKeys.DARK_MODE] ?: DarkModeOption.SYSTEM.name
                )
            } catch (_: Exception) {
                DarkModeOption.SYSTEM
            },
            dynamicColor = prefs[SettingsKeys.DYNAMIC_COLOR] ?: true,
            workDuration = prefs[SettingsKeys.WORK_DURATION] ?: 25,
            shortBreak = prefs[SettingsKeys.SHORT_BREAK] ?: 5,
            longBreak = prefs[SettingsKeys.LONG_BREAK] ?: 15,
            longBreakInterval = prefs[SettingsKeys.LONG_BREAK_INTERVAL] ?: 4,
            notificationsEnabled = prefs[SettingsKeys.NOTIFICATIONS_ENABLED] ?: true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = SettingsUiState()
    )

    fun setDarkMode(option: DarkModeOption) {
        viewModelScope.launch {
            dataStore.edit { it[SettingsKeys.DARK_MODE] = option.name }
        }
    }

    fun setDynamicColor(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[SettingsKeys.DYNAMIC_COLOR] = enabled }
        }
    }

    fun setWorkDuration(minutes: Int) {
        viewModelScope.launch {
            dataStore.edit { it[SettingsKeys.WORK_DURATION] = minutes.coerceIn(1, 120) }
        }
    }

    fun setShortBreak(minutes: Int) {
        viewModelScope.launch {
            dataStore.edit { it[SettingsKeys.SHORT_BREAK] = minutes.coerceIn(1, 30) }
        }
    }

    fun setLongBreak(minutes: Int) {
        viewModelScope.launch {
            dataStore.edit { it[SettingsKeys.LONG_BREAK] = minutes.coerceIn(1, 60) }
        }
    }

    fun setLongBreakInterval(interval: Int) {
        viewModelScope.launch {
            dataStore.edit { it[SettingsKeys.LONG_BREAK_INTERVAL] = interval.coerceIn(2, 10) }
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[SettingsKeys.NOTIFICATIONS_ENABLED] = enabled }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    var showDarkModeDialog by remember { mutableStateOf(false) }
    var showWorkDurationDialog by remember { mutableStateOf(false) }
    var showShortBreakDialog by remember { mutableStateOf(false) }
    var showLongBreakDialog by remember { mutableStateOf(false) }
    var showLongBreakIntervalDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportTasks { result ->
                result.fold(
                    onSuccess = { json ->
                        try {
                            context.contentResolver.openOutputStream(uri)?.use { outputStream ->
                                outputStream.write(json.toByteArray(Charsets.UTF_8))
                            }
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(context.getString(R.string.export_success))
                            }
                        } catch (e: Exception) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(context.getString(R.string.export_failed, e.message))
                            }
                        }
                    },
                    onFailure = { error ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(context.getString(R.string.export_failed, error.message))
                        }
                    }
                )
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importTasks(uri, context) { result ->
                result.fold(
                    onSuccess = { count ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.import_success, count)
                            )
                        }
                    },
                    onFailure = { error ->
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar(
                                context.getString(R.string.import_error, error.message ?: context.getString(R.string.unknown_error))
                            )
                        }
                    }
                )
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = DayPlanSpacing.screenHorizontal),
            verticalArrangement = Arrangement.spacedBy(DayPlanSpacing.itemSpacing)
        ) {
            item { Spacer(modifier = Modifier.height(DayPlanSpacing.sm)) }

            // Appearance section
            item {
                SectionHeader(stringResource(R.string.appearance_header))
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column {
                        SettingsRow(
                            icon = Icons.Filled.DarkMode,
                            title = stringResource(R.string.dark_mode_label),
                            subtitle = when (uiState.darkMode) {
                                DarkModeOption.SYSTEM -> stringResource(R.string.dark_mode_system)
                                DarkModeOption.LIGHT -> stringResource(R.string.dark_mode_light)
                                DarkModeOption.DARK -> stringResource(R.string.dark_mode_dark)
                            },
                            onClick = { showDarkModeDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = DayPlanSpacing.cardPadding))
                        SettingsToggleRow(
                            icon = Icons.Filled.Palette,
                            title = stringResource(R.string.dynamic_color_label),
                            subtitle = if (uiState.dynamicColor) stringResource(R.string.dynamic_color_enabled) else stringResource(R.string.dynamic_color_disabled),
                            checked = uiState.dynamicColor,
                            onCheckedChange = { viewModel.setDynamicColor(it) }
                        )
                    }
                }
            }

            // Pomodoro defaults section
            item {
                SectionHeader(stringResource(R.string.pomodoro_defaults_header))
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column {
                        SettingsRow(
                            icon = Icons.Filled.Timer,
                            title = stringResource(R.string.work_duration_label),
                            subtitle = stringResource(R.string.minutes_format, uiState.workDuration),
                            onClick = { showWorkDurationDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = DayPlanSpacing.cardPadding))
                        SettingsRow(
                            icon = Icons.Filled.Timer,
                            title = stringResource(R.string.short_break_label),
                            subtitle = stringResource(R.string.minutes_format, uiState.shortBreak),
                            onClick = { showShortBreakDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = DayPlanSpacing.cardPadding))
                        SettingsRow(
                            icon = Icons.Filled.Timer,
                            title = stringResource(R.string.long_break_label),
                            subtitle = stringResource(R.string.minutes_format, uiState.longBreak),
                            onClick = { showLongBreakDialog = true }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = DayPlanSpacing.cardPadding))
                        SettingsRow(
                            icon = Icons.Filled.Timer,
                            title = stringResource(R.string.long_break_interval_label),
                            subtitle = stringResource(R.string.every_x_pomodoros, uiState.longBreakInterval),
                            onClick = { showLongBreakIntervalDialog = true }
                        )
                    }
                }
            }

            // Notifications section
            item {
                SectionHeader(stringResource(R.string.notifications_header))
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column {
                        SettingsToggleRow(
                            icon = Icons.Filled.Notifications,
                            title = stringResource(R.string.task_reminders_label),
                            subtitle = if (uiState.notificationsEnabled) stringResource(R.string.notifications_enabled) else stringResource(R.string.notifications_disabled),
                            checked = uiState.notificationsEnabled,
                            onCheckedChange = { viewModel.setNotificationsEnabled(it) }
                        )
                    }
                }
            }

            // Data section
            item {
                SectionHeader(stringResource(R.string.data_header))
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column {
                        SettingsRow(
                            icon = Icons.Filled.Download,
                            title = stringResource(R.string.export_tasks),
                            subtitle = stringResource(R.string.export_tasks_subtitle),
                            onClick = {
                                val date = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)
                                exportLauncher.launch("dayplan_tasks_$date.json")
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = DayPlanSpacing.cardPadding))
                        SettingsRow(
                            icon = Icons.Filled.Upload,
                            title = stringResource(R.string.import_tasks),
                            subtitle = stringResource(R.string.import_tasks_subtitle),
                            onClick = {
                                importLauncher.launch(arrayOf("application/json"))
                            }
                        )
                    }
                }
            }

            // About section
            item {
                SectionHeader(stringResource(R.string.about_header))
            }
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                ) {
                    Column(modifier = Modifier.padding(DayPlanSpacing.cardPadding)) {
                        val context = LocalContext.current
                        val versionName = remember {
                            try {
                                context.packageManager
                                    .getPackageInfo(context.packageName, 0).versionName ?: "1.4.0"
                            } catch (e: Exception) { "1.4.0" }
                        }

                        // App name + version
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.version_format, versionName),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Author
                        Text(
                            text = stringResource(R.string.about_author_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = stringResource(R.string.about_author_name),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Tech stack
                        Text(
                            text = stringResource(R.string.about_tech_stack_label),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val techStack = listOf(
                            "Kotlin",
                            "Jetpack Compose + Material 3",
                            "Room 2.6.1 (SQLite)",
                            "Hilt (DI)",
                            "Navigation Compose",
                            "Glance (App Widget)",
                            "DataStore Preferences",
                            "Coroutines + Flow",
                            "Reorderable 2.4.3"
                        )
                        techStack.forEach { tech ->
                            Row(
                                modifier = Modifier.padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .background(
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                            CircleShape
                                        )
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = tech,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        // Feedback button
                        val feedbackSubject = "DayPlan ${stringResource(R.string.feedback_subject_suffix)}"
                        val feedbackChooserTitle = stringResource(R.string.feedback_choose_app)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val intent = Intent(Intent.ACTION_SENDTO).apply {
                                        data = Uri.parse("mailto:xuwenze0625@163.com")
                                        putExtra(Intent.EXTRA_SUBJECT, feedbackSubject)
                                    }
                                    context.startActivity(Intent.createChooser(intent, feedbackChooserTitle))
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Email,
                                contentDescription = stringResource(R.string.feedback_button),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.feedback_button),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Privacy policy entry
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToPrivacyPolicy() }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PrivacyTip,
                                contentDescription = stringResource(R.string.privacy_policy_title),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.privacy_policy_title),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(DayPlanSpacing.xl)) }
        }
    }

    // Dark mode dialog
    if (showDarkModeDialog) {
        SingleChoiceDialog(
            title = stringResource(R.string.dialog_dark_mode_title),
            options = DarkModeOption.entries.map {
                when (it) {
                    DarkModeOption.SYSTEM -> stringResource(R.string.dark_mode_system)
                    DarkModeOption.LIGHT -> stringResource(R.string.dark_mode_light)
                    DarkModeOption.DARK -> stringResource(R.string.dark_mode_dark)
                }
            },
            selectedIndex = DarkModeOption.entries.indexOf(uiState.darkMode),
            onSelect = { index ->
                viewModel.setDarkMode(DarkModeOption.entries[index])
                showDarkModeDialog = false
            },
            onDismiss = { showDarkModeDialog = false }
        )
    }

    // Duration picker dialogs
    if (showWorkDurationDialog) {
        NumberPickerDialog(
            title = stringResource(R.string.dialog_work_duration),
            currentValue = uiState.workDuration,
            range = 1..120,
            onConfirm = { viewModel.setWorkDuration(it) },
            onDismiss = { showWorkDurationDialog = false }
        )
    }
    if (showShortBreakDialog) {
        NumberPickerDialog(
            title = stringResource(R.string.dialog_short_break),
            currentValue = uiState.shortBreak,
            range = 1..30,
            onConfirm = { viewModel.setShortBreak(it) },
            onDismiss = { showShortBreakDialog = false }
        )
    }
    if (showLongBreakDialog) {
        NumberPickerDialog(
            title = stringResource(R.string.dialog_long_break),
            currentValue = uiState.longBreak,
            range = 1..60,
            onConfirm = { viewModel.setLongBreak(it) },
            onDismiss = { showLongBreakDialog = false }
        )
    }
    if (showLongBreakIntervalDialog) {
        NumberPickerDialog(
            title = stringResource(R.string.dialog_long_break_interval),
            currentValue = uiState.longBreakInterval,
            range = 2..10,
            onConfirm = { viewModel.setLongBreakInterval(it) },
            onDismiss = { showLongBreakIntervalDialog = false }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(DayPlanSpacing.cardPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconTint.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(DayPlanSpacing.cardPadding))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    iconTint: Color = MaterialTheme.colorScheme.primary
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(DayPlanSpacing.cardPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(iconTint.copy(alpha = 0.12f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(DayPlanSpacing.cardPadding))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SingleChoiceDialog(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                options.forEachIndexed { index, option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(index) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = index == selectedIndex,
                            onClick = { onSelect(index) }
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = option,
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}

@Composable
private fun NumberPickerDialog(
    title: String,
    currentValue: Int,
    range: IntRange,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedValue by remember { mutableIntStateOf(currentValue) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "$selectedValue",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))

                // Quick select row with common values
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    // Decrement button
                    TextButton(
                        onClick = {
                            if (selectedValue > range.first) selectedValue--
                        }
                    ) {
                        Text(
                            text = "-1",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // Decrement by 5
                    TextButton(
                        onClick = {
                            selectedValue = (selectedValue - 5).coerceAtLeast(range.first)
                        }
                    ) {
                        Text(
                            text = "-5",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // Increment by 5
                    TextButton(
                        onClick = {
                            selectedValue = (selectedValue + 5).coerceAtMost(range.last)
                        }
                    ) {
                        Text(
                            text = "+5",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    // Increment button
                    TextButton(
                        onClick = {
                            if (selectedValue < range.last) selectedValue++
                        }
                    ) {
                        Text(
                            text = "+1",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.range_format, range.first, range.last),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedValue) }) {
                Text(stringResource(R.string.action_ok))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_cancel))
            }
        }
    )
}
