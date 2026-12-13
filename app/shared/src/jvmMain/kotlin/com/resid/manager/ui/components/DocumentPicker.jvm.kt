package com.resid.manager.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter

@Composable
actual fun rememberDocumentPickerLauncher(
    onDocumentPicked: (PickedDocument) -> Unit
): DocumentPickerLauncher {
    return remember {
        object : DocumentPickerLauncher {
            override fun launch() {
                val chooser = JFileChooser()
                val filter = FileNameExtensionFilter(
                    "Documents et Images (*.pdf, *.jpg, *.png, *.webp)",
                    "pdf", "jpg", "jpeg", "png", "webp"
                )
                chooser.fileFilter = filter
                chooser.isAcceptAllFileFilterUsed = false
                val result = chooser.showOpenDialog(null)
                if (result == JFileChooser.APPROVE_OPTION) {
                    val file = chooser.selectedFile
                    if (file != null && file.exists()) {
                        val name = file.name
                        val ext = file.extension.lowercase()
                        val mimeType = when (ext) {
                            "pdf" -> "application/pdf"
                            "png" -> "image/png"
                            "webp" -> "image/webp"
                            "jpg", "jpeg" -> "image/jpeg"
                            else -> "application/octet-stream"
                        }
                        onDocumentPicked(
                            PickedDocument(
                                bytes = file.readBytes(),
                                name = name,
                                mimeType = mimeType
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
actual fun Modifier.documentDropTarget(
    onDocumentDropped: (PickedDocument) -> Unit,
    onDragStateChanged: (Boolean) -> Unit
): Modifier = this
