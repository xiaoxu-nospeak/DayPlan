package com.dayplan.app.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.dayplan.app.MainActivity
import com.dayplan.app.R
import com.dayplan.app.data.entity.PomodoroSession
import com.dayplan.app.data.repository.PomodoroRepository
import com.dayplan.app.data.repository.TaskRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Foreground service that manages the pomodoro timer.
 *
 * Timer state lives in the companion object so it survives ViewModel/Activity destruction.
 * The service shows a persistent notification with the remaining time and action buttons.
 * External callers use static companion methods to send commands (start, pause, etc.).
 */
@AndroidEntryPoint
class PomodoroService : Service() {

    @Inject
    lateinit var taskRepository: TaskRepository

    @Inject
    lateinit var pomodoroRepository: PomodoroRepository

    // ==================== Timer State (survives process-level ViewModel loss) ====================

    data class TimerState(
        val remainingMs: Long = 0L,
        val isRunning: Boolean = false,
        val isBreak: Boolean = false,
        val completedCount: Int = 0,
        val sessionStartTimestamp: Long = 0L,
        val workDuration: Long = 25 * 60_000L,
        val shortBreakDuration: Long = 5 * 60_000L,
        val longBreakDuration: Long = 15 * 60_000L,
        val longBreakInterval: Int = 4,
        val taskId: Long? = null
    )

    companion object {
        private const val NOTIFICATION_ID = 10001
        private const val TIMER_CHANNEL_ID = "pomodoro_timer_channel"
        private const val ACTION_START = "com.dayplan.app.POMODORO_START"
        private const val ACTION_PAUSE = "com.dayplan.app.POMODORO_PAUSE"
        private const val ACTION_RESUME = "com.dayplan.app.POMODORO_RESUME"
        private const val ACTION_SKIP = "com.dayplan.app.POMODORO_SKIP"
        private const val ACTION_RESET = "com.dayplan.app.POMODORO_RESET"

        private val _timerState = MutableStateFlow(TimerState())
        val timerState: StateFlow<TimerState> = _timerState.asStateFlow()

        /** One-shot events emitted when a session completes (for UI vibration/sound). */
        private val _sessionCompleteEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        val sessionCompleteEvents: SharedFlow<Unit> = _sessionCompleteEvents.asSharedFlow()

        private var serviceScope: CoroutineScope? = null
        private var timerJob: Job? = null

        // ==================== Public command API ====================

        fun start(context: Context, settings: PomodoroServiceSettings? = null) {
            val intent = Intent(context, PomodoroService::class.java).apply {
                action = ACTION_START
                settings?.let {
                    putExtra("workDuration", it.workDuration)
                    putExtra("shortBreak", it.shortBreak)
                    putExtra("longBreak", it.longBreak)
                    putExtra("longBreakInterval", it.longBreakInterval)
                    putExtra("taskId", it.taskId)
                }
            }
            context.startForegroundService(intent)
        }

        fun pause(context: Context) {
            context.startForegroundService(
                Intent(context, PomodoroService::class.java).apply { action = ACTION_PAUSE }
            )
        }

        fun resume(context: Context) {
            context.startForegroundService(
                Intent(context, PomodoroService::class.java).apply { action = ACTION_RESUME }
            )
        }

        fun skip(context: Context) {
            context.startForegroundService(
                Intent(context, PomodoroService::class.java).apply { action = ACTION_SKIP }
            )
        }

        fun reset(context: Context) {
            context.startForegroundService(
                Intent(context, PomodoroService::class.java).apply { action = ACTION_RESET }
            )
        }
    }

    /** Settings bundle passed from ViewModel when starting the service. */
    data class PomodoroServiceSettings(
        val workDuration: Long,
        val shortBreak: Long,
        val longBreak: Long,
        val longBreakInterval: Int,
        val taskId: Long?
    )

    // ==================== Service lifecycle ====================

    override fun onCreate() {
        super.onCreate()
        createTimerChannel()
        serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> {
                val work = intent.getLongExtra("workDuration", 25 * 60_000L)
                val shortBr = intent.getLongExtra("shortBreak", 5 * 60_000L)
                val longBr = intent.getLongExtra("longBreak", 15 * 60_000L)
                val interval = intent.getIntExtra("longBreakInterval", 4)
                val tId = intent.getLongExtra("taskId", -1L).takeIf { it != -1L }

                _timerState.update {
                    it.copy(
                        workDuration = work,
                        shortBreakDuration = shortBr,
                        longBreakDuration = longBr,
                        longBreakInterval = interval,
                        remainingMs = if (it.remainingMs <= 0L) work else it.remainingMs,
                        taskId = tId
                    )
                }
                startForeground(NOTIFICATION_ID, buildNotification())
                doStart()
            }
            ACTION_PAUSE, ACTION_RESUME, ACTION_SKIP, ACTION_RESET -> {
                // Commands may arrive via startForegroundService while the service
                // is not yet in the foreground; always promote to avoid
                // ForegroundServiceDidNotStartInTimeException on API 34+.
                startForeground(NOTIFICATION_ID, buildNotification())
                when (intent.action) {
                    ACTION_PAUSE -> doPause()
                    ACTION_RESUME -> doResume()
                    ACTION_SKIP -> doSkip()
                    ACTION_RESET -> doReset()
                }
            }
            else -> {
                // Null intent after process death (START_STICKY redelivery):
                // timer state lived in the process and is lost, so clean up.
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        timerJob?.cancel()
        serviceScope?.cancel()
        serviceScope = null
    }

    // ==================== Notification channel ====================

    private fun createTimerChannel() {
        val channel = NotificationChannel(
            TIMER_CHANNEL_ID,
            getString(R.string.channel_pomodoro_timer_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.channel_pomodoro_timer_desc)
            setShowBadge(false)
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    // ==================== Notification builder ====================

    private fun buildNotification(): android.app.Notification {
        val state = _timerState.value
        val remaining = formatTime((state.remainingMs / 1000).toInt())

        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("openPomodoro", true)
        }
        val contentIntent = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val currentDuration = if (state.isBreak) {
            val isLong = state.completedCount > 0 && state.completedCount % state.longBreakInterval == 0
            if (isLong) state.longBreakDuration else state.shortBreakDuration
        } else {
            state.workDuration
        }
        val totalSeconds = (currentDuration / 1000).toInt().coerceAtLeast(1)
        val elapsedSeconds = ((currentDuration - state.remainingMs) / 1000).toInt().coerceAtLeast(0)

        val sessionLabel = if (state.isBreak) {
            getString(R.string.break_time)
        } else {
            getString(R.string.focus_time)
        }

        val builder = NotificationCompat.Builder(this, TIMER_CHANNEL_ID)
            .setSmallIcon(if (state.isRunning) android.R.drawable.ic_media_play else android.R.drawable.ic_media_pause)
            .setContentTitle(getString(R.string.timer_notification_title_enhanced, sessionLabel, remaining))
            .setContentText(if (state.isBreak) {
                getString(R.string.timer_notification_break_subtitle)
            } else {
                getString(R.string.timer_notification_focus_subtitle)
            })
            .setSubText(sessionLabel)
            .setOngoing(state.isRunning)
            .setOnlyAlertOnce(true)
            .setContentIntent(contentIntent)
            .setCategory(NotificationCompat.CATEGORY_PROGRESS)
            .setProgress(totalSeconds, elapsedSeconds, false)
            .setSilent(true)

        // Action: Pause or Resume
        if (state.isRunning) {
            builder.addAction(
                android.R.drawable.ic_media_pause,
                getString(R.string.timer_action_pause),
                actionPendingIntent(ACTION_PAUSE, 1)
            )
        } else {
            builder.addAction(
                android.R.drawable.ic_media_play,
                getString(R.string.timer_action_resume),
                actionPendingIntent(ACTION_RESUME, 1)
            )
        }

        // Action: Skip
        builder.addAction(
            android.R.drawable.ic_media_next,
            getString(R.string.timer_action_skip),
            actionPendingIntent(ACTION_SKIP, 2)
        )

        // Action: Reset
        builder.addAction(
            android.R.drawable.ic_menu_close_clear_cancel,
            getString(R.string.timer_action_reset),
            actionPendingIntent(ACTION_RESET, 3)
        )

        return builder.build()
    }

    private fun actionPendingIntent(action: String, requestCode: Int): PendingIntent {
        val intent = Intent(this, PomodoroService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun updateNotification() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.notify(NOTIFICATION_ID, buildNotification())
    }

    // ==================== Timer commands ====================

    private fun doStart() {
        val state = _timerState.value
        if (state.isRunning) return
        if (state.sessionStartTimestamp == 0L) {
            _timerState.update { it.copy(sessionStartTimestamp = System.currentTimeMillis()) }
        }
        _timerState.update { it.copy(isRunning = true) }
        launchTimer()
        updateNotification()
    }

    private fun doPause() {
        timerJob?.cancel()
        _timerState.update { it.copy(isRunning = false) }
        updateNotification()
    }

    private fun doResume() {
        val state = _timerState.value
        if (state.isRunning) return
        _timerState.update { it.copy(isRunning = true) }
        launchTimer()
        updateNotification()
    }

    private fun doSkip() {
        timerJob?.cancel()
        val state = _timerState.value
        if (state.isBreak) {
            switchToWork()
        } else {
            switchToBreak()
        }
    }

    private fun doReset() {
        timerJob?.cancel()
        _timerState.update {
            it.copy(
                remainingMs = it.workDuration,
                isRunning = false,
                isBreak = false,
                completedCount = 0,
                sessionStartTimestamp = 0L
            )
        }
        updateNotification()
        stopForeground(STOP_FOREGROUND_DETACH)
        stopSelf()
    }

    // ==================== Timer loop ====================

    private fun launchTimer() {
        timerJob?.cancel()
        timerJob = serviceScope?.launch {
            val state = _timerState.value
            val endTime = System.currentTimeMillis() + state.remainingMs

            while (_timerState.value.remainingMs > 0 && _timerState.value.isRunning) {
                delay(1000L)
                val remaining = (endTime - System.currentTimeMillis()).coerceAtLeast(0)
                _timerState.update { it.copy(remainingMs = remaining) }
                updateNotification()
            }

            if (_timerState.value.remainingMs <= 0) {
                onTimerFinished()
            }
        }
    }

    // ==================== Session completion ====================

    private suspend fun onTimerFinished() {
        val state = _timerState.value

        if (!state.isBreak) {
            // Work session completed
            val newCount = state.completedCount + 1
            _timerState.update { it.copy(completedCount = newCount) }

            // Record pomodoro session
            state.taskId?.let { tId ->
                taskRepository.incrementPomodoroCount(tId)
                pomodoroRepository.insertSession(
                    PomodoroSession(
                        taskId = tId,
                        startTime = state.sessionStartTimestamp,
                        duration = state.workDuration,
                        wasCompleted = true
                    )
                )
            }

            _sessionCompleteEvents.tryEmit(Unit)
            switchToBreak()
        } else {
            // Break completed
            _sessionCompleteEvents.tryEmit(Unit)
            switchToWork()
        }
    }

    private fun switchToBreak() {
        val state = _timerState.value
        val isLongBreak = state.completedCount > 0 &&
                state.completedCount % state.longBreakInterval == 0
        val breakDuration = if (isLongBreak) state.longBreakDuration else state.shortBreakDuration

        _timerState.update {
            it.copy(
                remainingMs = breakDuration,
                isBreak = true,
                isRunning = false
            )
        }
        // Auto-start break
        doStart()
    }

    private fun switchToWork() {
        _timerState.update {
            it.copy(
                remainingMs = it.workDuration,
                isBreak = false,
                isRunning = false,
                sessionStartTimestamp = 0L
            )
        }
        updateNotification()
    }

    // ==================== Helpers ====================

    private fun formatTime(totalSeconds: Int): String {
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60
        return "%02d:%02d".format(minutes, seconds)
    }
}
