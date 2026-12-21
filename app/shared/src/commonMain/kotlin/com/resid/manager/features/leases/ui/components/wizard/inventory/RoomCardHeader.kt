package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryRoomType
import com.resid.manager.features.leases.mvi.UiInventoryRoom
import com.resid.manager.ui.theme.ResidTheme

@Composable
fun RoomCardHeader(
    room: UiInventoryRoom,
    evaluatedCount: Int,
    isComplete: Boolean,
    isClosure: Boolean,
    isExitMode: Boolean,
    isCompact: Boolean,
    onToggleExpand: () -> Unit,
    onMarkAllGood: () -> Unit,
    onDeleteRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isCompact) {
        RoomCardMobileHeader(
            room = room,
            evaluatedCount = evaluatedCount,
            isComplete = isComplete,
            isClosure = isClosure,
            isExitMode = isExitMode,
            onToggleExpand = onToggleExpand,
            onMarkAllGood = onMarkAllGood,
            onDeleteRoom = onDeleteRoom,
            modifier = modifier
        )
    } else {
        RoomCardDesktopHeader(
            room = room,
            evaluatedCount = evaluatedCount,
            isComplete = isComplete,
            isClosure = isClosure,
            isExitMode = isExitMode,
            onToggleExpand = onToggleExpand,
            onMarkAllGood = onMarkAllGood,
            onDeleteRoom = onDeleteRoom,
            modifier = modifier
        )
    }
}

@Composable
fun RoomCardMobileHeader(
    room: UiInventoryRoom,
    evaluatedCount: Int,
    isComplete: Boolean,
    isClosure: Boolean,
    isExitMode: Boolean,
    onToggleExpand: () -> Unit,
    onMarkAllGood: () -> Unit,
    onDeleteRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onToggleExpand)
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Tier 1: Room icon, title & action buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getRoomIcon(room.roomType),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                if (!room.isExpanded) {
                    Column {
                        Text(
                            text = room.name,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        val photos = if (isExitMode) room.photosCountExit else room.photosCountEntry
                        Text(
                            text = "$evaluatedCount/${room.items.size} éléments • $photos photos",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    Text(
                        text = room.name,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (!room.isExpanded && isComplete) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(ColorSuccess)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }

                if (!isClosure && room.isExpanded) {
                    IconButton(onClick = onDeleteRoom, modifier = Modifier.size(26.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Supprimer pièce",
                            tint = ColorTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                IconButton(onClick = onToggleExpand, modifier = Modifier.size(26.dp)) {
                    Icon(
                        imageVector = if (room.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (room.isExpanded) "Réduire" else "Déplier",
                        tint = ColorTextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Tier 2 (Expanded): Progress pill & Mark All Good CTA
        if (room.isExpanded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "$evaluatedCount/${room.items.size} évalués",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                if (!isClosure || isExitMode) {
                    TextButton(
                        onClick = onMarkAllGood,
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Tout \"Bon état\"", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
fun RoomCardMobileHeaderPreview() {
    ResidTheme {
        RoomCardMobileHeader(
            room = UiInventoryRoom(
                id = "1",
                name = "Chambre",
                roomType = InventoryRoomType.BEDROOM,
                isExpanded = true,
            ),
            evaluatedCount = 2,
            isComplete = true,
            isClosure = false,
            isExitMode = false,
            onToggleExpand = {},
            onMarkAllGood = {},
            onDeleteRoom = {}
        )
    }
}

@Composable
fun RoomCardDesktopHeader(
    room: UiInventoryRoom,
    evaluatedCount: Int,
    isComplete: Boolean,
    isClosure: Boolean,
    isExitMode: Boolean,
    onToggleExpand: () -> Unit,
    onMarkAllGood: () -> Unit,
    onDeleteRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onToggleExpand)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getRoomIcon(room.roomType),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = room.name,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "$evaluatedCount/${room.items.size} évalués",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isComplete) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (room.isExpanded && (!isClosure || isExitMode)) {
                TextButton(
                    onClick = onMarkAllGood,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = ColorSuccess, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tout \"Bon état\"", style = MaterialTheme.typography.labelSmall, color = ColorSuccess)
                }
            }

            if (!isClosure && room.isExpanded) {
                IconButton(onClick = onDeleteRoom, modifier = Modifier.size(28.dp)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Supprimer pièce",
                        tint = ColorTextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            IconButton(onClick = onToggleExpand, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = if (room.isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = if (room.isExpanded) "Réduire" else "Déplier",
                    tint = ColorTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
