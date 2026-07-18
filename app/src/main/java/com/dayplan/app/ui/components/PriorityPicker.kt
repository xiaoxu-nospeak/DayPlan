package com.dayplan.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.dayplan.app.R
import com.dayplan.app.data.entity.Priority
import com.dayplan.app.ui.theme.PriorityHigh
import com.dayplan.app.ui.theme.PriorityLow
import com.dayplan.app.ui.theme.PriorityMedium
import com.dayplan.app.ui.theme.PriorityUrgent

data class PriorityOption(
    val priority: Priority,
    @StringRes val labelRes: Int,
    val color: Color,
    val icon: ImageVector
)

private val priorityOptions = listOf(
    PriorityOption(Priority.LOW, R.string.priority_low, PriorityLow, Icons.Default.ArrowDownward),
    PriorityOption(Priority.MEDIUM, R.string.priority_medium, PriorityMedium, Icons.Default.ArrowUpward),
    PriorityOption(Priority.HIGH, R.string.priority_high, PriorityHigh, Icons.Default.DoubleArrow),
    PriorityOption(Priority.URGENT, R.string.priority_urgent, PriorityUrgent, Icons.Default.PriorityHigh)
)

@Composable
fun PriorityPicker(
    selectedPriority: Priority,
    onPrioritySelected: (Priority) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        priorityOptions.forEach { option ->
            val isSelected = selectedPriority == option.priority

            val label = stringResource(option.labelRes)

            FilterChip(
                selected = isSelected,
                onClick = { onPrioritySelected(option.priority) },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = option.icon,
                        contentDescription = label,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = option.color.copy(alpha = 0.2f),
                    selectedLabelColor = option.color,
                    selectedLeadingIconColor = option.color
                ),
                border = FilterChipDefaults.filterChipBorder(enabled = true, selected = isSelected)
            )
        }
    }
}
