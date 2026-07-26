package com.dayplan.app.ui.screens.pomodoro

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dayplan.app.R
import com.dayplan.app.ui.components.DayPlanAnimations
import com.dayplan.app.ui.theme.DayPlanSpacing

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PomodoroScreen(
    taskId: Long? = null,
    onNavigateBack: () -> Unit,
    viewModel: PomodoroViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    LaunchedEffect(uiState.sessionCompleteEvent) {
        if (uiState.sessionCompleteEvent > 0) {
            triggerVibration(context)
            viewModel.onSessionCompleteAcknowledged()
        }
    }

    val workColor = MaterialTheme.colorScheme.primary
    val breakColor = MaterialTheme.colorScheme.tertiary
    val activeColor by animateColorAsState(
        targetValue = if (uiState.isBreak) breakColor else workColor,
        label = "modeColor"
    )
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val scale = if (uiState.isRunning) DayPlanAnimations.breathingScale() else 1f

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pomodoro_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(300.dp)
                    .graphicsLayer { scaleX = scale; scaleY = scale }
            ) {
                val totalSeconds = (uiState.currentSessionDuration / 1000).toFloat()
                val progress by animateFloatAsState(
                    targetValue = if (totalSeconds > 0f) {
                        1f - (uiState.remainingSeconds.toFloat() / totalSeconds)
                    } else 0f,
                    label = "timerProgress"
                )

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 14.dp.toPx()
                    val diameter = size.minDimension - strokeWidth
                    val arcSize = Size(diameter, diameter)
                    val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)

                    drawArc(
                        color = trackColor,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                    drawArc(
                        color = activeColor,
                        startAngle = -90f,
                        sweepAngle = 360f * progress,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val remainingTime = formatTime(uiState.remainingSeconds)
                    Text(
                        text = remainingTime,
                        fontSize = 56.sp,
                        fontWeight = FontWeight.Light,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.semantics {
                            contentDescription = "Timer: $remainingTime"
                        }
                    )
                    if (uiState.taskTitle != null) {
                        Text(
                            text = uiState.taskTitle.orEmpty(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }

            Text(
                text = if (uiState.isBreak) stringResource(R.string.break_time) else stringResource(R.string.focus_time),
                style = MaterialTheme.typography.labelLarge,
                color = activeColor,
                modifier = Modifier.padding(top = DayPlanSpacing.sm)
            )

            Spacer(modifier = Modifier.height(DayPlanSpacing.xl))

            FilledIconButton(
                onClick = {
                    when {
                        !uiState.isRunning && uiState.remainingSeconds ==
                            (uiState.currentSessionDuration / 1000).toInt() -> viewModel.start()
                        uiState.isRunning -> viewModel.pause()
                        else -> viewModel.resume()
                    }
                },
                modifier = Modifier.size(72.dp),
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = activeColor
                )
            ) {
                Icon(
                    imageVector = when {
                        uiState.isRunning -> Icons.Filled.Pause
                        else -> Icons.Filled.PlayArrow
                    },
                    contentDescription = when {
                        uiState.isRunning -> stringResource(R.string.pause_timer)
                        else -> stringResource(R.string.start_timer)
                    },
                    modifier = Modifier.size(36.dp)
                )
            }

            Spacer(modifier = Modifier.height(DayPlanSpacing.lg))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedIconButton(
                    onClick = { viewModel.skip() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = stringResource(R.string.skip_session)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedIconButton(
                    onClick = { viewModel.reset() },
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = stringResource(R.string.reset_timer)
                    )
                }
            }

            Spacer(modifier = Modifier.height(DayPlanSpacing.xl))

            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val interval = uiState.settings.longBreakInterval
                repeat(interval) { index ->
                    val filled = index < (uiState.completedCount % interval)
                    Canvas(modifier = Modifier.size(14.dp)) {
                        drawCircle(
                            color = if (filled) activeColor else trackColor,
                            radius = size.minDimension / 2f
                        )
                        if (!filled) {
                            drawCircle(
                                color = activeColor.copy(alpha = 0.3f),
                                radius = size.minDimension / 2f,
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                    if (index < interval - 1) {
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                }
            }

            val count = uiState.completedCount
            val pomodoroLabel = if (count == 1) {
                stringResource(R.string.pomodoro_completed_one)
            } else {
                stringResource(R.string.pomodoro_completed_many, count)
            }
            Text(
                text = pomodoroLabel,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

private fun formatTime(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}

private fun triggerVibration(context: Context) {
    val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vibratorManager =
            context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        vibratorManager.defaultVibrator
    } else {
        @Suppress("DEPRECATION")
        context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    }
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        vibrator.vibrate(
            VibrationEffect.createOneShot(300L, VibrationEffect.DEFAULT_AMPLITUDE)
        )
    } else {
        @Suppress("DEPRECATION")
        vibrator.vibrate(300L)
    }
}
