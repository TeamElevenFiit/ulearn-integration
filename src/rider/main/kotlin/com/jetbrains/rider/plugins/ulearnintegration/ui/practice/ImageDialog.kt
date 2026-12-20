package com.jetbrains.rider.plugins.ulearnintegration.ui.practice

import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.ui.components.JBScrollPane
import com.intellij.util.ui.JBUI
import java.awt.Dimension
import java.awt.Graphics
import java.awt.Graphics2D
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import javax.swing.Action
import javax.swing.JComponent

class ImageDialog(project: Project, private val image: BufferedImage) : DialogWrapper(project) {

    init {
        title = "Изображение"
        isResizable = false
        init()
    }

    override fun createCenterPanel(): JComponent {
        val maxWidth = JBUI.scale(1200)
        val maxHeight = JBUI.scale(800)

        val (targetWidth, targetHeight) = fitWithinBounds(image.width, image.height, maxWidth, maxHeight)

        val canvas = object : JComponent() {
            init {
                preferredSize = Dimension(targetWidth, targetHeight)
                minimumSize = preferredSize
                maximumSize = preferredSize
            }

            override fun paintComponent(g: Graphics) {
                super.paintComponent(g)
                val g2 = g.create() as Graphics2D
                try {
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
                    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
                    g2.drawImage(image, 0, 0, width, height, null)
                } finally {
                    g2.dispose()
                }
            }
        }

        val needsScroll = image.width > maxWidth || image.height > maxHeight
        return if (needsScroll) {
            JBScrollPane(canvas).apply {
                preferredSize = Dimension(
                    minOf(targetWidth + JBUI.scale(20), maxWidth),
                    minOf(targetHeight + JBUI.scale(20), maxHeight),
                )
            }
        } else {
            canvas
        }
    }

    override fun createActions(): Array<Action> = arrayOf()

    private fun fitWithinBounds(srcW: Int, srcH: Int, maxW: Int, maxH: Int): Pair<Int, Int> {
        if (srcW <= 0 || srcH <= 0) return JBUI.scale(300) to JBUI.scale(200)
        val scale = minOf(1.0, maxW.toDouble() / srcW, maxH.toDouble() / srcH)
        return maxOf(1, (srcW * scale).toInt()) to maxOf(1, (srcH * scale).toInt())
    }
}