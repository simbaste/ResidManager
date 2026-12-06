package com.resid.manager.visual

import androidx.compose.ui.graphics.toAwtImage
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.InternalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.captureToImage
import java.io.File
import javax.imageio.ImageIO

object VisualScreenshotHelper {
    private val outputDir = File("build/visual-screenshots").apply {
        mkdirs()
    }

    @OptIn(ExperimentalTestApi::class, InternalTestApi::class)
    fun saveScreenshot(interaction: SemanticsNodeInteraction, filename: String): File {
        val imageBitmap = interaction.captureToImage()
        val awtImage = imageBitmap.toAwtImage()
        val file = File(outputDir, if (filename.endsWith(".png")) filename else "$filename.png")
        ImageIO.write(awtImage, "PNG", file)
        println("📸 Screenshot enregistré avec succès : ${file.absolutePath}")
        return file
    }
}
