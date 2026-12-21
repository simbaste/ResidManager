package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryCondition

@Composable
fun ConditionChip(
    condition: InventoryCondition,
    isSelected: Boolean,
    isReadOnly: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val chipBg = when {
        !isSelected -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        condition == InventoryCondition.NEW || condition == InventoryCondition.GOOD -> ColorSuccess.copy(alpha = 0.16f)
        condition == InventoryCondition.WORN -> MaterialTheme.colorScheme.surfaceVariant
        else -> ColorError.copy(alpha = 0.16f)
    }
    val chipBorder = when {
        !isSelected -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        condition == InventoryCondition.NEW || condition == InventoryCondition.GOOD -> ColorSuccess.copy(alpha = 0.6f)
        condition == InventoryCondition.WORN -> MaterialTheme.colorScheme.outlineVariant
        else -> ColorAmberBadge.copy(alpha = 0.6f)
    }
    val chipText = when {
        !isSelected -> MaterialTheme.colorScheme.onSurfaceVariant
        condition == InventoryCondition.NEW || condition == InventoryCondition.GOOD -> ColorSuccess
        condition == InventoryCondition.WORN -> MaterialTheme.colorScheme.onSurface
        else -> if (MaterialTheme.colorScheme.background.value == 0xFFFFFFFF.toULong()) Color(0xFFB45309) else ColorAmberBadge
    }

    Surface(
        shape = RoundedCornerShape(8.dp),
        color = chipBg,
        border = BorderStroke(1.dp, chipBorder),
        modifier = modifier.clickable(enabled = !isReadOnly, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isSelected) {
                Icon(
                    imageVector = if (condition == InventoryCondition.DEGRADED) Icons.Default.Warning else Icons.Default.Check,
                    contentDescription = null,
                    tint = chipText,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(3.dp))
            }
            Text(
                text = condition.label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = chipText,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}

@Composable
fun InventoryConditionSelector(
    activeCondition: InventoryCondition?,
    isReadOnly: Boolean,
    isCompact: Boolean,
    onSetCondition: (InventoryCondition) -> Unit,
    modifier: Modifier = Modifier
) {
    if (isCompact) {
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            InventoryCondition.entries.forEach { cond ->
                ConditionChip(
                    condition = cond,
                    isSelected = activeCondition == cond,
                    isReadOnly = isReadOnly,
                    modifier = Modifier.weight(1f),
                    onClick = { onSetCondition(cond) }
                )
            }
        }
    } else {
        Row(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InventoryCondition.entries.forEach { cond ->
                ConditionChip(
                    condition = cond,
                    isSelected = activeCondition == cond,
                    isReadOnly = isReadOnly,
                    onClick = { onSetCondition(cond) }
                )
            }
        }
    }
}
