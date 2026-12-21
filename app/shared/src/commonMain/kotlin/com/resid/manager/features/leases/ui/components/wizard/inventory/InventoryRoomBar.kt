package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryRoomType
import com.resid.manager.features.leases.mvi.UiInventoryRoom
import com.resid.manager.ui.theme.ResidTheme

@Composable
fun InventoryRoomBar(
    rooms: List<UiInventoryRoom>,
    onAddRoom: (name: String, roomType: InventoryRoomType) -> Unit,
    onOpenCustomRoomDialog: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Pièces inspectées (${rooms.size})",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = ColorTextSecondary
            )
            Text(
                text = "Ajouter une pièce",
                style = MaterialTheme.typography.labelSmall,
                color = ColorTextSecondary
            )
        }

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val activeRoomTypes = rooms.map { it.roomType }.toSet()

            listOf(
                InventoryRoomType.LIVING_ROOM,
                InventoryRoomType.KITCHEN,
                InventoryRoomType.BEDROOM,
                InventoryRoomType.BATHROOM,
                InventoryRoomType.WC,
                InventoryRoomType.BALCONY
            ).forEach { rType ->
                val isPresent = rType in activeRoomTypes
                val count = rooms.count { it.roomType == rType }
                val roomLabel = if (count > 0 && rType == InventoryRoomType.BEDROOM) "${rType.label} ${count + 1}" else rType.label

                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (isPresent) {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (isPresent) {
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)
                        } else {
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        }
                    ),
                    modifier = Modifier.clickable {
                        onAddRoom(roomLabel, rType)
                    }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isPresent) Icons.Default.Check else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(13.dp),
                            tint = if (isPresent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = rType.label,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = if (isPresent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Custom Room Chip
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color.Transparent,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
                modifier = Modifier.clickable { onOpenCustomRoomDialog() }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        "Pièce personnalisée",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun InventoryRoomBarPreview() {
    ResidTheme {
        InventoryRoomBar(
            rooms = listOf(
                UiInventoryRoom(
                    id = "1",
                    name = "Chambre",
                    roomType = InventoryRoomType.BEDROOM,
                    isExpanded = true
                ),
                UiInventoryRoom(
                    id = "2",
                    name = "Salle de bain",
                    roomType = InventoryRoomType.BATHROOM,
                    isExpanded = false
                ),
                UiInventoryRoom(
                    id = "3",
                    name = "Cuisine",
                    roomType = InventoryRoomType.KITCHEN,
                    isExpanded = false
                )
            ),
            onAddRoom = { _, _ -> },
            onOpenCustomRoomDialog = {}
        )
    }
}
