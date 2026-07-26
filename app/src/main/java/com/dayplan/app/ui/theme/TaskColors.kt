package com.dayplan.app.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Work
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dayplan.app.data.entity.Priority

/**
 * Task type color system — consistent across the entire app.
 * Used for color bars, icons, calendar dots, and any task-type visual encoding.
 */
object TaskTypeColors {
    val work = Color(0xFF2D7AB3)
    val life = Color(0xFF3F7451)
    val study = Color(0xFFA38241)
    val health = Color(0xFF7B68A6)
    val urgent = Color(0xFFC84359)
    val meeting = Color(0xFF507DAA)
    val default = Color(0xFF4285F4)
}

/**
 * Maps task priority to color bar width.
 * URGENT gets the same width as HIGH but can be enhanced with pulse animation at call site.
 */
@Composable
@ReadOnlyComposable
fun priorityBarWidth(priority: Priority): Dp = when (priority) {
    Priority.LOW -> 3.dp
    Priority.MEDIUM -> 5.dp
    Priority.HIGH -> 7.dp
    Priority.URGENT -> 7.dp
}

/**
 * Resolves the visual color for a task based on its parent list's color value.
 * Falls back to Material Blue if no list color is set.
 */
@Composable
@ReadOnlyComposable
fun taskTypeColor(listColor: Long?): Color {
    return if (listColor != null && listColor != 0L) {
        Color(listColor)
    } else {
        TaskTypeColors.default
    }
}

/**
 * Maps a TaskList.icon string to a Material Icon.
 * Icon names correspond to the icon picker values in the list creation UI.
 */
@Composable
@ReadOnlyComposable
fun taskTypeIcon(iconName: String?): ImageVector = when (iconName) {
    "work" -> Icons.Outlined.Work
    "home", "life" -> Icons.Outlined.Home
    "school", "study" -> Icons.Outlined.School
    "fitness", "health" -> Icons.Outlined.FitnessCenter
    "groups", "meeting" -> Icons.Outlined.Groups
    else -> Icons.Outlined.Work
}
