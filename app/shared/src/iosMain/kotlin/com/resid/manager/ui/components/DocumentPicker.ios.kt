package com.resid.manager.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import platform.Foundation.NSData
import platform.Foundation.NSURL
import platform.Foundation.dataWithContentsOfURL
import platform.UIKit.UIApplication
import platform.UIKit.UIDocumentPickerDelegateProtocol
import platform.UIKit.UIDocumentPickerViewController
import platform.darwin.NSObject
import platform.posix.memcpy

@OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
@Composable
actual fun rememberDocumentPickerLauncher(
    onDocumentPicked: (PickedDocument) -> Unit
): DocumentPickerLauncher {
    return remember {
        object : DocumentPickerLauncher {
            private var currentDelegate: NSObject? = null

            override fun launch() {
                val documentTypes = listOf("com.adobe.pdf", "public.image")
                val picker = UIDocumentPickerViewController(documentTypes = documentTypes, inMode = platform.UIKit.UIDocumentPickerMode.UIDocumentPickerModeImport)

                val delegate = object : NSObject(), UIDocumentPickerDelegateProtocol {
                    override fun documentPicker(
                        controller: UIDocumentPickerViewController,
                        didPickDocumentsAtURLs: List<*>
                    ) {
                        currentDelegate = null
                        val url = didPickDocumentsAtURLs.firstOrNull() as? NSURL ?: return
                        val fileName = url.lastPathComponent ?: "document"
                        val data = NSData.dataWithContentsOfURL(url) ?: return
                        val bytes = ByteArray(data.length.toInt())
                        if (bytes.isNotEmpty()) {
                            bytes.usePinned { pinned ->
                                memcpy(pinned.addressOf(0), data.bytes, data.length)
                            }
                            val mimeType = if (fileName.endsWith(".pdf", ignoreCase = true)) "application/pdf" else "image/jpeg"
                            onDocumentPicked(PickedDocument(bytes = bytes, name = fileName, mimeType = mimeType))
                        }
                    }

                    override fun documentPickerWasCancelled(controller: UIDocumentPickerViewController) {
                        currentDelegate = null
                    }
                }

                currentDelegate = delegate
                picker.delegate = delegate

                val rootController = UIApplication.sharedApplication.keyWindow?.rootViewController
                var topController = rootController
                while (topController?.presentedViewController != null) {
                    topController = topController.presentedViewController
                }
                topController?.presentViewController(picker, animated = true, completion = null)
            }
        }
    }
}

@Composable
actual fun Modifier.documentDropTarget(
    onDocumentDropped: (PickedDocument) -> Unit,
    onDragStateChanged: (Boolean) -> Unit
): Modifier = this
