package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun InventoryFooterActions(
    isClosure: Boolean,
    isCompact: Boolean,
    degradationCount: Int,
    roomsCount: Int,
    totalItemsCount: Int,
    evaluatedItemsCount: Int,
    onSkip: () -> Unit,
    onSubmitInventory: () -> Unit,
    onSaveDraft: () -> Unit,
    onFinalizeClosure: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isCompact) {
        // Mobile Stacked Footer
        Column(
            modifier = modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (isClosure) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (degradationCount > 0) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = ColorError, modifier = Modifier.size(16.dp))
                        Text(
                            text = "$degradationCount dégradation(s) constatée(s) par rapport à l'entrée",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = ColorOnSurface
                        )
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ColorSuccess, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Aucune dégradation constatée",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = ColorSuccess
                        )
                    }
                }

                Button(
                    onClick = onFinalizeClosure,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryEmerald, contentColor = ColorOnSurface)
                ) {
                    Text("Valider la sortie & Clôturer le bail", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                }

                OutlinedButton(
                    onClick = onSaveDraft,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ColorBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorTextSecondary)
                ) {
                    Text("Enregistrer brouillon", style = MaterialTheme.typography.bodySmall)
                }
            } else {
                Text(
                    text = "$roomsCount pièces • $evaluatedItemsCount éléments évalués",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorTextSecondary
                )

                Button(
                    onClick = onSubmitInventory,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryEmerald, contentColor = ColorOnSurface)
                ) {
                    Text("Valider & Continuer", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                }

                OutlinedButton(
                    onClick = onSkip,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, ColorBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorTextSecondary)
                ) {
                    Text("Passer cette étape", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    } else {
        // Desktop Inline Footer
        Row(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isClosure) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (degradationCount > 0) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = ColorError, modifier = Modifier.size(16.dp))
                        Text(
                            text = "$degradationCount dégradation(s) constatée(s) par rapport à l'entrée",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = ColorOnSurface
                        )
                    } else {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = ColorSuccess, modifier = Modifier.size(16.dp))
                        Text(
                            text = "Aucune dégradation constatée",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                            color = ColorSuccess
                        )
                    }
                }
            } else {
                Text(
                    text = "$roomsCount pièce(s) • $totalItemsCount élément(s)",
                    style = MaterialTheme.typography.labelSmall,
                    color = ColorTextSecondary
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                if (!isClosure) {
                    OutlinedButton(
                        onClick = onSkip,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ColorBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorTextSecondary)
                    ) {
                        Text("Passer l'état des lieux", style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = onSubmitInventory,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryEmerald, contentColor = ColorOnSurface)
                    ) {
                        Text("Valider & Continuer", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    }
                } else {
                    OutlinedButton(
                        onClick = onSaveDraft,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ColorBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorTextSecondary)
                    ) {
                        Text("Enregistrer brouillon", style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        onClick = onFinalizeClosure,
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryEmerald, contentColor = ColorOnSurface)
                    ) {
                        Icon(Icons.Default.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Valider la sortie & Clôturer le bail", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    }
                }
            }
        }
    }
}
