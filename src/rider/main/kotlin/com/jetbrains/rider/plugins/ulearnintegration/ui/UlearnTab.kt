package com.jetbrains.rider.plugins.ulearnintegration.ui

import com.intellij.ui.components.JBScrollPane
import com.intellij.util.ui.JBUI
import java.awt.BorderLayout
import java.awt.Dimension
import javax.swing.JComponent
import javax.swing.JPanel

interface UlearnTab {
    val title: String
    fun createComponent(): JComponent

    fun createScrollableComponent(minWidthPx: Int = DEFAULT_MIN_WIDTH_PX): JComponent =
        wrapWithMinWidthHorizontalScroll(createComponent(), minWidthPx)

    companion object {
        const val DEFAULT_MIN_WIDTH_PX = 480
    }
}

private fun wrapWithMinWidthHorizontalScroll(content: JComponent, minWidthPx: Int): JComponent {
    val minWidth = JBUI.scale(minWidthPx)

    val holder = object : JPanel(BorderLayout()) {
        init {
            isOpaque = false
            add(content, BorderLayout.CENTER)
        }

        override fun getMinimumSize(): Dimension {
            val base = super.getMinimumSize()
            return Dimension(minWidth, base.height)
        }

        override fun getPreferredSize(): Dimension {
            val base = super.getPreferredSize()
            return Dimension(minWidth, base.height)
        }
    }

    return JBScrollPane(
        holder,
        JBScrollPane.VERTICAL_SCROLLBAR_NEVER,
        JBScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED,
    ).apply {
        border = JBUI.Borders.empty()
        viewport.addChangeListener {
            val viewWidth = viewport.width
            if (viewWidth >= minWidth && holder.width != viewWidth) {
                holder.setSize(viewWidth, holder.height)
                content.revalidate()
            }
        }
    }
}