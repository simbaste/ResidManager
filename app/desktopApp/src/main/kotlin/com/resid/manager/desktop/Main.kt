package com.resid.manager.desktop

import androidx.compose.runtime.remember
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import com.resid.manager.App
import com.resid.manager.di.initKoin

fun main() {
    initKoin()

    application {
        val windowState = remember { WindowState(size = DpSize(1280.dp, 800.dp)) }

        Window(
            onCloseRequest = ::exitApplication,
            title = "ResidManager - Desktop",
            state = windowState
        ) {
            App()
        }
    }
}
