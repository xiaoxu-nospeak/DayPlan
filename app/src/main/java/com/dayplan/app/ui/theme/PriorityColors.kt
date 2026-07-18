package com.dayplan.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

object PriorityColors {
    // Light theme
    val urgentLight = Color(0xFFF44336)
    val highLight = Color(0xFFFF9800)
    val mediumLight = Color(0xFF2196F3)
    val lowLight = Color(0xFF4CAF50)

    val urgentContainerLight = Color(0xFFFFCDD2)
    val highContainerLight = Color(0xFFFFE0B2)
    val mediumContainerLight = Color(0xFFBBDEFB)
    val lowContainerLight = Color(0xFFC8E6C9)

    // Dark theme
    val urgentDark = Color(0xFFEF9A9A)
    val highDark = Color(0xFFFFCC80)
    val mediumDark = Color(0xFF90CAF9)
    val lowDark = Color(0xFFA5D6A7)

    val urgentContainerDark = Color(0xFF4A1C1C)
    val highContainerDark = Color(0xFF4A2E00)
    val mediumContainerDark = Color(0xFF0D2744)
    val lowContainerDark = Color(0xFF1B3A1B)
}

data class PriorityColorSet(
    val color: Color,
    val container: Color
)

@Composable
@ReadOnlyComposable
fun priorityColors(
    isDark: Boolean = MaterialTheme.colorScheme.background.red +
            MaterialTheme.colorScheme.background.green +
            MaterialTheme.colorScheme.background.blue < 1.5f
): Map<String, PriorityColorSet> {
    return if (isDark) {
        mapOf(
            "urgent" to PriorityColorSet(PriorityColors.urgentDark, PriorityColors.urgentContainerDark),
            "high" to PriorityColorSet(PriorityColors.highDark, PriorityColors.highContainerDark),
            "medium" to PriorityColorSet(PriorityColors.mediumDark, PriorityColors.mediumContainerDark),
            "low" to PriorityColorSet(PriorityColors.lowDark, PriorityColors.lowContainerDark),
        )
    } else {
        mapOf(
            "urgent" to PriorityColorSet(PriorityColors.urgentLight, PriorityColors.urgentContainerLight),
            "high" to PriorityColorSet(PriorityColors.highLight, PriorityColors.highContainerLight),
            "medium" to PriorityColorSet(PriorityColors.mediumLight, PriorityColors.mediumContainerLight),
            "low" to PriorityColorSet(PriorityColors.lowLight, PriorityColors.lowContainerLight),
        )
    }
}

@Composable
@ReadOnlyComposable
fun priorityColor(priorityName: String): Color {
    val colors = priorityColors()
    return colors[priorityName]?.color ?: MaterialTheme.colorScheme.onSurfaceVariant
}

@Composable
@ReadOnlyComposable
fun priorityContainerColor(priorityName: String): Color {
    val colors = priorityColors()
    return colors[priorityName]?.container ?: MaterialTheme.colorScheme.surfaceVariant
}
