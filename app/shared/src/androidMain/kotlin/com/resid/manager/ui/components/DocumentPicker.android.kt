package com.resid.manager.ui.components

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext

private fun queryFileName(context: Context, uri: Uri): String {
    var name = "document"
    if (uri.scheme == "content") {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index != -1) {
                    name = cursor.getString(index) ?: name
                }
            }
        }
    }
    return name
}

@Composable
actual fun rememberDocumentPickerLauncher(
    onDocumentPicked: (PickedDocument) -> Unit
): DocumentPickerLauncher {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let {
            val bytes = context.contentResolver.openInputStream(it)?.use { stream ->
                stream.readBytes()
            }
            if (bytes != null) {
                val fileName = queryFileName(context, it)
                val mimeType = context.contentResolver.getType(it) ?: if (fileName.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "application/octet-stream"
                onDocumentPicked(PickedDocument(bytes = bytes, name = fileName, mimeType = mimeType))
            }
        }
    }

    return remember(launcher) {
        object : DocumentPickerLauncher {
            override fun launch() {
                launcher.launch(arrayOf("application/pdf", "image/*"))
            }
        }
    }
}

@Composable
actual fun Modifier.documentDropTarget(
    onDocumentDropped: (PickedDocument) -> Unit,
    onDragStateChanged: (Boolean) -> Unit
): Modifier = this
