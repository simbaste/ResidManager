package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryCondition
import com.resid.manager.features.leases.mvi.InventoryRoomType
import com.resid.manager.features.leases.mvi.UiInventoryItem
import com.resid.manager.features.leases.mvi.UiInventoryRoom
import com.resid.manager.ui.theme.ResidTheme

@Composable
fun RoomCard(
    room: UiInventoryRoom,
    isClosure: Boolean,
    isExitMode: Boolean,
    isCompact: Boolean,
    onToggleExpand: () -> Unit,
    onMarkAllGood: () -> Unit,
    onDeleteRoom: () -> Unit,
    onAddItem: (String) -> Unit,
    onRemoveItem: (String) -> Unit,
    onSetCondition: (String, InventoryCondition) -> Unit,
    onSetObservation: (String, String) -> Unit,
    onToggleObservation: (String) -> Unit,
    onPickAttachment: (String) -> Unit,
    onRemoveAttachment: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val evaluatedCount = if (isExitMode) room.evaluatedCountExit else room.evaluatedCountEntry
    val isComplete = room.items.isNotEmpty() && evaluatedCount == room.items.size

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Room Header (Adaptive Mobile 2-Tier / Desktop 1-Row)
            RoomCardHeader(
                room = room,
                evaluatedCount = evaluatedCount,
                isComplete = isComplete,
                isClosure = isClosure,
                isExitMode = isExitMode,
                isCompact = isCompact,
                onToggleExpand = onToggleExpand,
                onMarkAllGood = onMarkAllGood,
                onDeleteRoom = onDeleteRoom
            )

            // 2. Inspection Items List (Expanded)
            AnimatedVisibility(visible = room.isExpanded) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    room.items.forEachIndexed { idx, item ->
                        ItemInspectionRow(
                            item = item,
                            isClosure = isClosure,
                            isExitMode = isExitMode,
                            isCompact = isCompact,
                            onSetCondition = { cond -> onSetCondition(item.id, cond) },
                            onSetObservation = { obs -> onSetObservation(item.id, obs) },
                            onToggleObservation = { onToggleObservation(item.id) },
                            onPickAttachment = { onPickAttachment(item.id) },
                            onRemoveAttachment = { attId -> onRemoveAttachment(item.id, attId) },
                            onDeleteItem = if (!isClosure) { { onRemoveItem(item.id) } } else null
                        )
                        if (idx < room.items.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        }
                    }

                    // 3. Add Item Row (Entry mode only)
                    if (!isClosure) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        RoomCardAddItemRow(onAddItem = onAddItem)
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun RoomCardPreview() {
    ResidTheme {
        RoomCard(
            room = UiInventoryRoom(
                id = "1",
                name = "Chambre",
                roomType = InventoryRoomType.BEDROOM,
                isExpanded = true,
                items = listOf(
                    UiInventoryItem(
                        id = "1",
                        name = "Radiateur",
                    ),
                    UiInventoryItem(
                        id = "2",
                        name = "Télévision",
                    )
                )
            ),
            isClosure = false,
            isExitMode = false,
            isCompact = false,
            onToggleExpand = {},
            onMarkAllGood = {},
            onDeleteRoom = {},
            onAddItem = {},
            onRemoveItem = {},
            onSetCondition = { _, _ -> },
            onSetObservation = { _, _ -> },
            onToggleObservation = {},
            onPickAttachment = {},
            onRemoveAttachment = { _, _ -> },
        )
    }
}
