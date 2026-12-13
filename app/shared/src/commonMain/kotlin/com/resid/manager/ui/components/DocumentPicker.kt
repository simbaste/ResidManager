package com.resid.manager.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Representation of a picked document (e.g. PDF or Image file).
 */
data class PickedDocument(
    val bytes: ByteArray,
    val name: String,
    val mimeType: String
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other == null || this::class != other::class) return false
        other as PickedDocument
        return name == other.name && mimeType == other.mimeType && bytes.contentEquals(other.bytes)
    }

    override fun hashCode(): Int {
        var result = bytes.contentHashCode()
        result = 31 * result + name.hashCode()
        result = 31 * result + mimeType.hashCode()
        return result
    }
}

/**
 * Interface representing a platform-specific document picker launcher.
 */
interface DocumentPickerLauncher {
    fun launch()
}

/**
 * Creates and remembers a document picker launcher supporting PDF and images.
 */
@Composable
expect fun rememberDocumentPickerLauncher(
    onDocumentPicked: (PickedDocument) -> Unit
): DocumentPickerLauncher

/**
 * Adds platform drag-and-drop document receiving support where supported (e.g. Web).
 */
@Composable
expect fun Modifier.documentDropTarget(
    onDocumentDropped: (PickedDocument) -> Unit,
    onDragStateChanged: (Boolean) -> Unit = {}
): Modifier
