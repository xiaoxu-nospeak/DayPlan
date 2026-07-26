package com.dayplan.app.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

val DayPlanShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object DayPlanCornerRadius {
    val Card = 20.dp
    val CardLarge = 24.dp
    val Button = 12.dp
    val Chip = 8.dp
    val Dialog = 28.dp
    val Input = 12.dp
    val PriorityIndicator = 4.dp
}
