package com.dayplan.app.ui.screens.pomodoro

import android.app.Application
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.repository.TaskRepository
import com.dayplan.app.service.PomodoroService
import com.dayplan.app.ui.screens.settings.SettingsKeys
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PomodoroSettings(
    val workDuration: Long = 25 * 60 * 1000L,
    val shortBreak: Long = 5 * 60 * 1000L,
    val longBreak: Long = 15 * 60 * 1000L,
    val longBreakInterval: Int = 4
)

data class PomodoroUiState(
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false,
    val isBreak: Boolean = false,
    val completedCount: Int = 0,
    val taskTitle: String? = null,
    val settings: PomodoroSettings = PomodoroSettings(),
    val currentSessionDuration: Long = 25 * 60 * 1000L,
    val sessionCompleteEvent: Int = 0
)

@HiltViewModel
class PomodoroViewModel @Inject constructor(
    application: Application,
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository,
    private val dataStore: DataStore<Preferences>
) : AndroidViewModel(application) {

    private var taskId: Long? = savedStateHandle.get<Long>("taskId")?.takeIf { it != -1L }

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private var isBound = false
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            isBound = true
            syncStateFromService()
            collectServiceState()
            collectServiceEvents()
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    init {
        taskId?.let { loadTask(it) }
        loadSettingsFromDataStore()
        bindToServiceIfRunning()
    }

    // ==================== DataStore settings ====================

    private fun loadSettingsFromDataStore() {
        viewModelScope.launch {
            dataStore.data.first().let { prefs ->
                val settings = PomodoroSettings(
                    workDuration = prefs[SettingsKeys.WORK_DURATION]?.times(60_000L) ?: PomodoroSettings().workDuration,
                    shortBreak = prefs[SettingsKeys.SHORT_BREAK]?.times(60_000L) ?: PomodoroSettings().shortBreak,
                    longBreak = prefs[SettingsKeys.LONG_BREAK]?.times(60_000L) ?: PomodoroSettings().longBreak,
                    longBreakInterval = prefs[SettingsKeys.LONG_BREAK_INTERVAL] ?: PomodoroSettings().longBreakInterval
                )
                _uiState.update {
                    it.copy(
                        settings = settings,
                        remainingSeconds = (settings.workDuration / 1000).toInt(),
                        currentSessionDuration = settings.workDuration
                    )
                }
            }
        }
    }

    // ==================== Task loading ====================

    private fun loadTask(id: Long) {
        viewModelScope.launch {
            val task = taskRepository.getTaskById(id).first()
            _uiState.update { it.copy(taskTitle = task?.title) }
        }
    }

    fun selectTask(taskId: Long) {
        this.taskId = taskId
        loadTask(taskId)
    }

    // ==================== Service binding ====================

    private fun bindToServiceIfRunning() {
        val currentState = PomodoroService.timerState.value
        if (currentState.isRunning || currentState.remainingMs > 0) {
            val intent = Intent(getApplication(), PomodoroService::class.java)
            getApplication<Application>().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    private fun ensureBound() {
        if (!isBound) {
            val intent = Intent(getApplication(), PomodoroService::class.java)
            getApplication<Application>().bindService(intent, serviceConnection, Context.BIND_AUTO_CREATE)
        }
    }

    private fun syncStateFromService() {
        val ts = PomodoroService.timerState.value
        if (ts.isRunning || ts.remainingMs > 0) {
            _uiState.update { ui ->
                ui.copy(
                    remainingSeconds = (ts.remainingMs / 1000).toInt(),
                    isRunning = ts.isRunning,
                    isBreak = ts.isBreak,
                    completedCount = ts.completedCount,
                    currentSessionDuration = if (ts.isBreak) {
                        if (ts.completedCount > 0 && ts.completedCount % ts.longBreakInterval == 0) {
                            ts.longBreakDuration
                        } else {
                            ts.shortBreakDuration
                        }
                    } else {
                        ts.workDuration
                    }
                )
            }
        }
    }

    private fun collectServiceState() {
        viewModelScope.launch {
            PomodoroService.timerState.collect { ts ->
                val settings = _uiState.value.settings
                _uiState.update { ui ->
                    ui.copy(
                        remainingSeconds = (ts.remainingMs / 1000).toInt(),
                        isRunning = ts.isRunning,
                        isBreak = ts.isBreak,
                        completedCount = ts.completedCount,
                        currentSessionDuration = if (ts.isBreak) {
                            val isLong = ts.completedCount > 0 && ts.completedCount % settings.longBreakInterval == 0
                            if (isLong) settings.longBreak else settings.shortBreak
                        } else {
                            settings.workDuration
                        }
                    )
                }
            }
        }
    }

    private fun collectServiceEvents() {
        viewModelScope.launch {
            PomodoroService.sessionCompleteEvents.collect { _ ->
                _uiState.update { state -> state.copy(sessionCompleteEvent = state.sessionCompleteEvent + 1) }
            }
        }
    }

    // ==================== Timer commands (delegate to service) ====================

    fun start() {
        if (_uiState.value.isRunning) return
        ensureBound()
        val settings = _uiState.value.settings
        PomodoroService.start(
            getApplication(),
            PomodoroService.PomodoroServiceSettings(
                workDuration = settings.workDuration,
                shortBreak = settings.shortBreak,
                longBreak = settings.longBreak,
                longBreakInterval = settings.longBreakInterval,
                taskId = taskId
            )
        )
    }

    fun pause() {
        PomodoroService.pause(getApplication())
    }

    fun resume() {
        if (_uiState.value.isRunning) return
        PomodoroService.resume(getApplication())
    }

    fun skip() {
        PomodoroService.skip(getApplication())
    }

    fun reset() {
        PomodoroService.reset(getApplication())
        _uiState.update {
            it.copy(sessionCompleteEvent = 0)
        }
    }

    fun onSessionCompleteAcknowledged() {
        _uiState.update { it.copy(sessionCompleteEvent = 0) }
    }

    // ==================== Settings persistence ====================

    fun updateSettings(settings: PomodoroSettings) {
        val currentState = _uiState.value
        val newRemaining = if (!currentState.isRunning && !currentState.isBreak) {
            settings.workDuration
        } else {
            (_uiState.value.remainingSeconds * 1000).toLong()
        }
        _uiState.update { state ->
            state.copy(
                settings = settings,
                remainingSeconds = (newRemaining / 1000).toInt(),
                currentSessionDuration = if (state.isBreak) {
                    state.currentSessionDuration
                } else {
                    settings.workDuration
                }
            )
        }
        // Persist to DataStore
        viewModelScope.launch {
            dataStore.edit { prefs ->
                prefs[SettingsKeys.WORK_DURATION] = (settings.workDuration / 60_000).toInt()
                prefs[SettingsKeys.SHORT_BREAK] = (settings.shortBreak / 60_000).toInt()
                prefs[SettingsKeys.LONG_BREAK] = (settings.longBreak / 60_000).toInt()
                prefs[SettingsKeys.LONG_BREAK_INTERVAL] = settings.longBreakInterval
            }
        }
    }

    // ==================== Cleanup ====================

    override fun onCleared() {
        super.onCleared()
        if (isBound) {
            try {
                getApplication<Application>().unbindService(serviceConnection)
            } catch (_: Exception) {
                // Service may already be disconnected
            }
            isBound = false
        }
    }
}
