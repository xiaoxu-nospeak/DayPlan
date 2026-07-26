package com.dayplan.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dayplan.app.data.entity.TaskList
import com.dayplan.app.ui.theme.taskTypeIcon

/**
 * A horizontal row of list-type icon buttons for quick task categorization.
 * Replaces the dropdown list selector in the first layer of progressive disclosure.
 */
@Composable
fun TypeIconRow(
    selectedListId: Long?,
    lists: List<TaskList>,
    onSelect: (Long?) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier
    ) {
        lists.take(5).forEach { list ->
            val isSelected = list.id == selectedListId
            IconButton(
                onClick = { onSelect(if (isSelected) null else list.id) },
                modifier = Modifier
                    .size(44.dp)
                    .then(
                        if (isSelected) {
                            Modifier.background(
                                Color(list.color).copy(alpha = 0.15f),
                                CircleShape
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                Icon(
                    imageVector = taskTypeIcon(list.icon),
                    contentDescription = list.name,
                    tint = if (isSelected) Color(list.color)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
