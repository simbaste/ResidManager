package com.resid.manager.features.leases.ui.components.wizard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.resid.manager.features.leases.mvi.InventoryTab
import com.resid.manager.features.leases.mvi.LeaseWizardIntent
import com.resid.manager.features.leases.mvi.LeaseWizardUiState
import com.resid.manager.features.leases.ui.components.wizard.inventory.ColorAmberBadge
import com.resid.manager.features.leases.ui.components.wizard.inventory.ColorBorder
import com.resid.manager.features.leases.ui.components.wizard.inventory.ColorBorderSubtle
import com.resid.manager.features.leases.ui.components.wizard.inventory.ColorOnSurface
import com.resid.manager.features.leases.ui.components.wizard.inventory.ColorSurfaceDim
import com.resid.manager.features.leases.ui.components.wizard.inventory.ColorTextSecondary
import com.resid.manager.features.leases.ui.components.wizard.inventory.InventoryExitPrefillBanner
import com.resid.manager.features.leases.ui.components.wizard.inventory.InventoryFooterActions
import com.resid.manager.features.leases.ui.components.wizard.inventory.InventoryHeader
import com.resid.manager.features.leases.ui.components.wizard.inventory.InventoryRoomBar
import com.resid.manager.features.leases.ui.components.wizard.inventory.InventorySegmentedToggle
import com.resid.manager.features.leases.ui.components.wizard.inventory.RoomCard
import com.resid.manager.ui.theme.ResidTheme

@Composable
fun WizardInventoryStep(
    modifier: Modifier = Modifier,
    uiState: LeaseWizardUiState,
    onIntent: (LeaseWizardIntent) -> Unit,
    isCompact: Boolean = false,
    onPickAttachment: ((roomId: String, itemId: String) -> Unit)? = null,
    onOpenCustomRoomDialog: () -> Unit = {}
) {
    val isClosure = uiState.isClosureMode
    val currentTab = uiState.selectedInventoryTab
    val isEntryActive = currentTab == InventoryTab.ENTRY
    val isExitActive = currentTab == InventoryTab.EXIT

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Header: Step title & subtitle
        InventoryHeader()

        // 2. Entry / Exit Segmented Toggle (Stacked on Mobile, Side-by-Side on Desktop)
        InventorySegmentedToggle(
            isClosure = isClosure,
            isEntryActive = isEntryActive,
            isExitActive = isExitActive,
            entrySignedDate = uiState.entrySignedDate,
            hasEntryInventory = uiState.hasEntryInventory,
            onTabSelected = { onIntent(LeaseWizardIntent.SwitchInventoryTab(it)) }
        )

        // 3. Info Banner if in Closure Mode and NO Entry Inventory was created
        if (isClosure && !uiState.hasEntryInventory) {
            Card(
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = ColorSurfaceDim),
                border = BorderStroke(1.dp, ColorBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = ColorAmberBadge)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Aucun état des lieux d'entrée n'a été enregistré pour ce bail.",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                            color = ColorOnSurface
                        )
                        Text(
                            text = "L'état des lieux de sortie est facultatif car aucun référentiel d'entrée n'existe. Vous pouvez directement clôturer le contrat de bail.",
                            style = MaterialTheme.typography.labelSmall,
                            color = ColorTextSecondary
                        )
                    }
                }
            }
        }

        // 4. Exit Mode Quick Pre-fill Helper Banner
        if (isClosure && isExitActive && uiState.hasEntryInventory) {
            InventoryExitPrefillBanner(
                isCompact = isCompact,
                onPrefillClick = { onIntent(LeaseWizardIntent.PrefillExitFromEntry) }
            )
        }

        // 5. Room Management Bar (Entry Mode only or when adding rooms is allowed)
        if (!isClosure && isEntryActive) {
            InventoryRoomBar(
                rooms = uiState.rooms,
                onAddRoom = { name, type -> onIntent(LeaseWizardIntent.AddRoom(name, type)) },
                onOpenCustomRoomDialog = onOpenCustomRoomDialog
            )
        }

        // 6. Room List (Nested Collapsible Sub-cards)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            uiState.rooms.forEach { room ->
                RoomCard(
                    room = room,
                    isClosure = isClosure,
                    isExitMode = isExitActive,
                    isCompact = isCompact,
                    onToggleExpand = { onIntent(LeaseWizardIntent.ToggleRoomExpanded(room.id)) },
                    onMarkAllGood = { onIntent(LeaseWizardIntent.MarkRoomAllGood(room.id)) },
                    onDeleteRoom = { onIntent(LeaseWizardIntent.RemoveRoom(room.id)) },
                    onAddItem = { itemName -> onIntent(LeaseWizardIntent.AddItemToRoom(room.id, itemName)) },
                    onRemoveItem = { itemId -> onIntent(LeaseWizardIntent.RemoveItemFromRoom(room.id, itemId)) },
                    onSetCondition = { itemId, cond -> onIntent(LeaseWizardIntent.SetItemCondition(room.id, itemId, cond)) },
                    onSetObservation = { itemId, obs -> onIntent(LeaseWizardIntent.SetItemObservation(room.id, itemId, obs)) },
                    onToggleObservation = { itemId -> onIntent(LeaseWizardIntent.ToggleItemObservation(room.id, itemId)) },
                    onPickAttachment = { itemId -> onPickAttachment?.invoke(room.id, itemId) },
                    onRemoveAttachment = { itemId, attId -> onIntent(LeaseWizardIntent.RemoveInventoryAttachment(room.id, itemId, attId)) }
                )
            }
        }

        // 7. Footer Divider & Action Buttons
        HorizontalDivider(color = ColorBorderSubtle)

        InventoryFooterActions(
            isClosure = isClosure,
            isCompact = isCompact,
            degradationCount = uiState.degradationCount,
            roomsCount = uiState.rooms.size,
            totalItemsCount = uiState.totalItemsCount,
            evaluatedItemsCount = uiState.evaluatedItemsCount,
            onSkip = { onIntent(LeaseWizardIntent.SkipInventoryStep) },
            onSubmitInventory = { onIntent(LeaseWizardIntent.SubmitInventoryStep) },
            onSaveDraft = { onIntent(LeaseWizardIntent.SaveInventoryDraft) },
            onFinalizeClosure = { onIntent(LeaseWizardIntent.FinalizeLeaseClosure) }
        )
    }
}

@PreviewLightDark
@Composable
fun WizardInventoryStepPreview() {
    ResidTheme {
        WizardInventoryStep(
            uiState = LeaseWizardUiState(),
            onIntent = {}
        )
    }
}
