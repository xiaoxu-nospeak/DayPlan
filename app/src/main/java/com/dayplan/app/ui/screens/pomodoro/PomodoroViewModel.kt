package com.dayplan.app.ui.screens.pomodoro

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dayplan.app.data.entity.PomodoroSession
import com.dayplan.app.data.entity.Task
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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
    savedStateHandle: SavedStateHandle,
    private val taskRepository: TaskRepository
) : ViewModel() {

    private var taskId: Long? = savedStateHandle.get<Long>("taskId")?.takeIf { it != -1L }

    private val _uiState = MutableStateFlow(PomodoroUiState())
    val uiState: StateFlow<PomodoroUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var remainingTimeMs: Long = PomodoroSettings().workDuration
    private var sessionStartTimestamp: Long = 0L

    init {
        taskId?.let { loadTask(it) }
    }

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

    fun start() {
        if (_uiState.value.isRunning) return
        if (sessionStartTimestamp == 0L) {
            sessionStartTimestamp = System.currentTimeMillis()
        }
        _uiState.update { it.copy(isRunning = true) }
        startTimer()
    }

    fun pause() {
        timerJob?.cancel()
        _uiState.update { it.copy(isRunning = false) }
    }

    fun resume() {
        if (_uiState.value.isRunning) return
        _uiState.update { it.copy(isRunning = true) }
        startTimer()
    }

    fun skip() {
        timerJob?.cancel()
        val state = _uiState.value
        if (state.isBreak) {
            switchToWork()
        } else {
            switchToBreak()
        }
    }

    fun reset() {
        timerJob?.cancel()
        val settings = _uiState.value.settings
        remainingTimeMs = settings.workDuration
        sessionStartTimestamp = 0L
        _uiState.update {
            it.copy(
                remainingSeconds = (settings.workDuration / 1000).toInt(),
                isRunning = false,
                isBreak = false,
                completedCount = 0,
                currentSessionDuration = settings.workDuration
            )
        }
    }

    fun onSessionCompleteAcknowledged() {
        _uiState.update { it.copy(sessionCompleteEvent = 0) }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val endTime = System.currentTimeMillis() + remainingTimeMs
            while (remainingTimeMs > 0 && _uiState.value.isRunning) {
                delay(250L)
                val remaining = (endTime - System.currentTimeMillis()).coerceAtLeast(0)
                remainingTimeMs = remaining
                _uiState.update {
                    it.copy(remainingSeconds = (remaining / 1000).toInt().coerceAtLeast(0))
                }
            }
            if (remainingTimeMs <= 0) {
                onTimerFinished()
            }
        }
    }

    private suspend fun onTimerFinished() {
        val state = _uiState.value
        if (!state.isBreak) {
            // Work session completed
            val newCompletedCount = state.completedCount + 1
            _uiState.update { it.copy(completedCount = newCompletedCount) }

            // Increment pomodoro count on task if linked
            taskId?.let {
                taskRepository.incrementPomodoroCount(it)
            }

            // Record session in database
            val session = PomodoroSession(
                taskId = taskId ?: 0L,
                startTime = sessionStartTimestamp,
                duration = state.settings.workDuration,
                wasCompleted = true
            )
            taskRepository.insertSession(session)

            switchToBreak()
        } else {
            // Break completed
            _uiState.update { it.copy(sessionCompleteEvent = it.sessionCompleteEvent + 1, isRunning = false) }
            switchToWork()
        }
    }

    private fun switchToBreak() {
        val state = _uiState.value
        val settings = state.settings
        val isLongBreak = state.completedCount > 0 &&
                state.completedCount % settings.longBreakInterval == 0
        val breakDuration = if (isLongBreak) settings.longBreak else settings.shortBreak

        remainingTimeMs = breakDuration
        _uiState.update {
            it.copy(
                remainingSeconds = (breakDuration / 1000).toInt(),
                isBreak = true,
                isRunning = false,
                currentSessionDuration = breakDuration
            )
        }
        // Auto-start break
        start()
    }

    private fun switchToWork() {
        val settings = _uiState.value.settings
        remainingTimeMs = settings.workDuration
        sessionStartTimestamp = 0L
        _uiState.update {
            it.copy(
                remainingSeconds = (settings.workDuration / 1000).toInt(),
                isBreak = false,
                isRunning = false,
                currentSessionDuration = settings.workDuration
            )
        }
    }

    fun updateSettings(settings: PomodoroSettings) {
        val currentState = _uiState.value
        val newRemaining = if (!currentState.isRunning && !currentState.isBreak) {
            settings.workDuration
        } else {
            remainingTimeMs
        }
        remainingTimeMs = newRemaining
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
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
