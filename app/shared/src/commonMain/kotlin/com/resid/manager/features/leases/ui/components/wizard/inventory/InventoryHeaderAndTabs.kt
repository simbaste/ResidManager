package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Outbox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryTab
import com.resid.manager.ui.components.LocalSnackbarHostState
import com.resid.manager.ui.theme.ResidTheme
import kotlinx.coroutines.launch

@Composable
fun InventoryHeader(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "Étape 6 : État des lieux",
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = ColorSuccess
        )
        Text(
            text = "Évaluez l'état du logement pièce par pièce, ajoutez des observations et joignez des photos ou documents justificatifs.",
            style = MaterialTheme.typography.bodySmall,
            color = ColorTextSecondary
        )
    }
}

@PreviewLightDark
@Composable
fun InventoryHeaderPreview() {
    ResidTheme {
        InventoryHeader()
    }
}

@Composable
fun InventorySegmentedToggle(
    isClosure: Boolean,
    isEntryActive: Boolean,
    isExitActive: Boolean,
    entrySignedDate: String?,
    hasEntryInventory: Boolean,
    onTabSelected: (InventoryTab) -> Unit,
    modifier: Modifier = Modifier
) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalArrangement = Arrangement.spacedBy(5.dp),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        InventoryTabCard(
            modifier = Modifier.width(IntrinsicSize.Max),
            title = "État des lieux d'entrée",
            isSelected = isEntryActive,
            icon = if (isClosure) Icons.Default.Lock else Icons.Default.Inbox,
            badgeText = if (isClosure) "Verrouillé (Signé le ${entrySignedDate ?: "01/01/2027"})" else null,
            enabled = isClosure,
            onClick = { onTabSelected(InventoryTab.ENTRY) }
        )
        InventoryTabCard(
            modifier =  Modifier.width(IntrinsicSize.Max),
            title = "État des lieux de sortie",
            isSelected = isExitActive,
            icon = if (!isClosure) Icons.Default.Lock else Icons.Default.Outbox,
            badgeText = if (!isClosure) "Disponible à la clôture" else null,
            enabled = isClosure && hasEntryInventory,
            onClick = { onTabSelected(InventoryTab.EXIT) }
        )
    }
}

@PreviewLightDark
@Composable
fun InventorySegmentedTogglePreview() {
    ResidTheme {
        InventorySegmentedToggle(
            isClosure = true,
            isEntryActive = true,
            isExitActive = false,
            entrySignedDate = null,
            hasEntryInventory = true,
            onTabSelected = {}
        )
    }
}

@Composable
fun InventoryTabCard(
    title: String,
    isSelected: Boolean,
    icon: ImageVector,
    badgeText: String?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = LocalSnackbarHostState.current
    val scope = rememberCoroutineScope()

    Card(
        modifier = modifier
            .clickable(onClick = {
                if (enabled) {
                    onClick()
                } else if (badgeText != null) {
                    scope.launch {
                        snackbarHostState.currentSnackbarData?.dismiss()
                        snackbarHostState.showSnackbar(badgeText, duration = SnackbarDuration.Short)
                    }
                }
            }),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            }
        ),
        border = BorderStroke(
            1.dp,
            if (isSelected) {
                MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            } else {
                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
            }
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium
                    ),
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .padding(start = 10.dp)
                        .size(18.dp)
                )
            }
        }
    }
}
