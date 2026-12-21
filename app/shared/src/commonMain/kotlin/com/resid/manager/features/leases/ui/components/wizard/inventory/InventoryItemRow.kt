package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryCondition
import com.resid.manager.features.leases.mvi.UiInventoryItem

@Composable
fun ItemInspectionRow(
    item: UiInventoryItem,
    isClosure: Boolean,
    isExitMode: Boolean,
    isCompact: Boolean,
    onSetCondition: (InventoryCondition) -> Unit,
    onSetObservation: (String) -> Unit,
    onToggleObservation: () -> Unit,
    onPickAttachment: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    onDeleteItem: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val activeCondition = if (isExitMode) item.exitCondition else item.entryCondition
    val isDegraded = isExitMode && item.isDegraded
    val isReadOnly = isClosure && !isExitMode
    val activeAttachments = if (isExitMode) item.exitAttachments else item.entryAttachments
    val activeObservation = if (isExitMode) item.exitObservations else item.entryObservations

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(if (item.isObservationExpanded || isDegraded) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f) else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (isCompact) {
            // Mobile Item Header (Row 1): Name + Entry indicator + action icons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = getItemIcon(item.name),
                        contentDescription = null,
                        tint = if (isDegraded) ColorError else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (isExitMode && item.entryCondition != null) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Entrée : ${item.entryCondition.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleObservation, modifier = Modifier.size(26.dp)) {
                        Icon(
                            imageVector = if (activeObservation.isNotBlank()) Icons.AutoMirrored.Filled.Chat else Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Observation",
                            tint = if (activeObservation.isNotBlank()) ColorSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(15.dp)
                        )
                    }

                    if (!isReadOnly) {
                        IconButton(onClick = onPickAttachment, modifier = Modifier.size(26.dp)) {
                            Icon(
                                imageVector = if (activeAttachments.isNotEmpty()) Icons.Default.PhotoCamera else Icons.Outlined.AddAPhoto,
                                contentDescription = "Ajouter photo",
                                tint = if (activeAttachments.isNotEmpty()) ColorSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    if (onDeleteItem != null) {
                        IconButton(onClick = onDeleteItem, modifier = Modifier.size(26.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Supprimer élément", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }

            // Mobile Condition Chips (Row 2): 4 equal columns
            InventoryConditionSelector(
                activeCondition = activeCondition,
                isReadOnly = isReadOnly,
                isCompact = true,
                onSetCondition = onSetCondition
            )
        } else {
            // Desktop Inline Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = getItemIcon(item.name),
                        contentDescription = null,
                        tint = if (isDegraded) ColorError else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )

                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    if (isExitMode && item.entryCondition != null) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Entrée : ${item.entryCondition.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InventoryConditionSelector(
                        activeCondition = activeCondition,
                        isReadOnly = isReadOnly,
                        isCompact = false,
                        onSetCondition = onSetCondition
                    )

                    IconButton(onClick = onToggleObservation, modifier = Modifier.size(28.dp)) {
                        Icon(
                            imageVector = if (activeObservation.isNotBlank()) Icons.AutoMirrored.Filled.Chat else Icons.Outlined.ChatBubbleOutline,
                            contentDescription = "Observation",
                            tint = if (activeObservation.isNotBlank()) ColorSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    if (!isReadOnly) {
                        IconButton(onClick = onPickAttachment, modifier = Modifier.size(28.dp)) {
                            Icon(
                                imageVector = if (activeAttachments.isNotEmpty()) Icons.Default.PhotoCamera else Icons.Outlined.AddAPhoto,
                                contentDescription = "Ajouter photo",
                                tint = if (activeAttachments.isNotEmpty()) ColorSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (onDeleteItem != null) {
                        IconButton(onClick = onDeleteItem, modifier = Modifier.size(28.dp)) {
                            Icon(Icons.Default.Close, contentDescription = "Supprimer élément", tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(14.dp))
                        }
                    }
                }
            }
        }

        // Expanded observation container & attachment thumbnails
        AnimatedVisibility(visible = item.isObservationExpanded || isDegraded || activeAttachments.isNotEmpty()) {
            InventoryObservationsAndAttachments(
                item = item,
                isDegraded = isDegraded,
                isReadOnly = isReadOnly,
                isCompact = isCompact,
                activeObservation = activeObservation,
                activeAttachments = activeAttachments,
                onSetObservation = onSetObservation,
                onPickAttachment = onPickAttachment,
                onRemoveAttachment = onRemoveAttachment
            )
        }
    }
}
