package com.dayplan.app.ui.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/**
 * Accessibility utilities for DayPlan.
 */
object AccessibilityUtils {

    /**
     * Returns the current system font scale factor.
     * Useful for adapting layouts when users have large font sizes enabled.
     */
    @Composable
    fun fontScale(): Float {
        return LocalConfiguration.current.fontScale
    }

    /**
     * Returns true if the user has enabled large font sizes (scale > 1.3).
     */
    @Composable
    fun isLargeFontEnabled(): Boolean {
        return fontScale() > 1.3f
    }

    /**
     * Clamps font size to a maximum when large font is enabled,
     * preventing layout overflow.
     */
    @Composable
    fun adaptiveFontSize(baseSize: TextUnit, maxSize: TextUnit = 28.sp): TextUnit {
        val scale = fontScale()
        return if (scale > 1.3f) {
            val scaledSize = baseSize.value * scale.coerceAtMost(1.5f)
            val max = maxSize.value
            (if (scaledSize > max) max else scaledSize).sp
        } else {
            baseSize
        }
    }
}
