package com.dayplan.app.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

object DayPlanAnimations {

    @Composable
    fun FadeIn(
        modifier: Modifier = Modifier,
        durationMs: Int = 400,
        delayMs: Int = 0,
        content: @Composable () -> Unit
    ) {
        var targetAlpha by remember { mutableFloatStateOf(0f) }
        LaunchedEffect(Unit) {
            targetAlpha = 1f
        }
        val alpha by animateFloatAsState(
            targetValue = targetAlpha,
            animationSpec = tween(durationMs, delayMs, FastOutSlowInEasing),
            label = "fadeInAlpha"
        )
        Box(modifier = modifier.graphicsLayer { this.alpha = alpha }) {
            content()
        }
    }

    @Composable
    fun breathingScale(
        durationMs: Int = 2000,
        minScale: Float = 0.97f,
        maxScale: Float = 1.03f
    ): Float {
        val transition = rememberInfiniteTransition(label = "breathing")
        val scale by transition.animateFloat(
            initialValue = minScale,
            targetValue = maxScale,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMs / 2, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathingScale"
        )
        return scale
    }

    @Composable
    fun pulseAlpha(
        durationMs: Int = 1500,
        minAlpha: Float = 0.4f,
        maxAlpha: Float = 1f
    ): Float {
        val transition = rememberInfiniteTransition(label = "pulse")
        val alpha by transition.animateFloat(
            initialValue = minAlpha,
            targetValue = maxAlpha,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMs / 2, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulseAlpha"
        )
        return alpha
    }
}
