package com.resid.manager.features.leases.ui.components.wizard.inventory

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bathtub
import androidx.compose.material.icons.filled.Bed
import androidx.compose.material.icons.filled.Deck
import androidx.compose.material.icons.filled.DoorFront
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Texture
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Wc
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material.icons.filled.Window
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.resid.manager.features.leases.mvi.InventoryRoomType

val ColorNeutral = Color(0xFF031427)
val ColorSurfaceDim = Color(0xFF0F172A)
val ColorSurface = Color(0xFF1E293B)
val ColorBorder = Color(0xFF334155)
val ColorBorderSubtle = Color(0xFF1E293B)
val ColorPrimaryEmerald = Color(0xFF059669)
val ColorSuccess = Color(0xFF10B981)
val ColorAccent = Color(0xFF003825)
val ColorAmberBadge = Color(0xFFFBBF24)
val ColorAmberBg = Color(0x24F59E0B)
val ColorError = Color(0xFFEF4444)
val ColorTextSecondary = Color(0xFF94A3B8)
val ColorOnSurface = Color(0xFFF8FAFC)

fun getRoomIcon(type: InventoryRoomType): ImageVector = when (type) {
    InventoryRoomType.LIVING_ROOM -> Icons.Default.Weekend
    InventoryRoomType.KITCHEN -> Icons.Default.Kitchen
    InventoryRoomType.BEDROOM -> Icons.Default.Bed
    InventoryRoomType.BATHROOM -> Icons.Default.Bathtub
    InventoryRoomType.WC -> Icons.Default.Wc
    InventoryRoomType.BALCONY -> Icons.Default.Deck
    InventoryRoomType.CORRIDOR -> Icons.Default.DoorFront
    InventoryRoomType.GARAGE -> Icons.Default.Garage
    InventoryRoomType.CUSTOM -> Icons.Default.MeetingRoom
}

fun getItemIcon(itemName: String): ImageVector = when {
    itemName.contains("Sol", ignoreCase = true) || itemName.contains("Plinthe", ignoreCase = true) -> Icons.Default.Texture
    itemName.contains("Mur", ignoreCase = true) || itemName.contains("Peinture", ignoreCase = true) -> Icons.Default.FormatPaint
    itemName.contains("Plafond", ignoreCase = true) || itemName.contains("Éclairage", ignoreCase = true) -> Icons.Default.Lightbulb
    itemName.contains("Porte", ignoreCase = true) || itemName.contains("Fenêtre", ignoreCase = true) -> Icons.Default.Window
    itemName.contains("Évier", ignoreCase = true) || itemName.contains("Lavabo", ignoreCase = true) -> Icons.Default.WaterDrop
    else -> Icons.Default.Inventory2
}
