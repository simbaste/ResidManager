package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Notes
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryAttachment
import com.resid.manager.features.leases.mvi.UiInventoryItem

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun InventoryObservationsAndAttachments(
    item: UiInventoryItem,
    isDegraded: Boolean,
    isReadOnly: Boolean,
    isCompact: Boolean,
    activeObservation: String,
    activeAttachments: List<InventoryAttachment>,
    onSetObservation: (String) -> Unit,
    onPickAttachment: () -> Unit,
    onRemoveAttachment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = if (isCompact) 0.dp else 24.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(ColorNeutral)
            .border(1.dp, ColorBorderSubtle, RoundedCornerShape(8.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Degradation Warning Pill
        if (isDegraded) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = ColorAmberBg,
                    border = BorderStroke(1.dp, ColorAmberBadge.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = ColorAmberBadge, modifier = Modifier.size(13.dp))
                        Text(
                            "Dégradation constatée",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = ColorAmberBadge
                        )
                    }
                }

                if (!isCompact) {
                    Text(
                        text = "Écart : ${item.entryCondition?.label} → ${item.exitCondition?.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = ColorTextSecondary
                    )
                }
            }
        }

        // Observation text field
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!isCompact) {
                Icon(Icons.AutoMirrored.Filled.Notes, contentDescription = null, tint = ColorTextSecondary, modifier = Modifier.size(16.dp))
            }
            OutlinedTextField(
                value = activeObservation,
                onValueChange = onSetObservation,
                readOnly = isReadOnly,
                placeholder = { Text("Observation...", style = MaterialTheme.typography.labelSmall) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorPrimaryEmerald,
                    unfocusedBorderColor = ColorBorder,
                    focusedContainerColor = ColorSurfaceDim,
                    unfocusedContainerColor = ColorSurfaceDim
                )
            )
        }

        // Attachments List
        if (activeAttachments.isNotEmpty() || !isReadOnly) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                activeAttachments.forEach { att ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ColorSurface.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, ColorBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (att.isPdf) Icons.Default.PictureAsPdf else Icons.Default.Image,
                                contentDescription = null,
                                tint = if (att.isPdf) ColorError else ColorSuccess,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = att.name,
                                style = MaterialTheme.typography.labelSmall,
                                color = ColorOnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (!isReadOnly) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "Retirer",
                                    tint = ColorTextSecondary,
                                    modifier = Modifier
                                        .size(13.dp)
                                        .clickable { onRemoveAttachment(att.id) }
                                )
                            }
                        }
                    }
                }

                if (!isReadOnly) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.dp, ColorBorder),
                        modifier = Modifier.clickable { onPickAttachment() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, tint = ColorTextSecondary, modifier = Modifier.size(14.dp))
                            Text("Ajouter photo/PDF", style = MaterialTheme.typography.labelSmall, color = ColorTextSecondary)
                        }
                    }
                }
            }
        }
    }
}
