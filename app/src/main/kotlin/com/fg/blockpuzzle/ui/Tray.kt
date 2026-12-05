package com.fg.blockpuzzle.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.fg.blockpuzzle.core.Layout
import com.fg.blockpuzzle.core.Piece

/** The whole third of the tray is the touch target. */
fun traySlotAt(position: Offset, layout: Layout, width: Float): Int? {
    if (position.y < layout.trayTop || position.y > layout.trayTop + layout.trayHeight) return null
    return (position.x / (width / 3)).toInt().coerceIn(0, 2)
}

fun DrawScope.drawTray(tray: List<Piece?>, layout: Layout, draggedSlot: Int?) {
    val slotWidth = size.width / 3
    val cell = minOf(layout.cell * 0.6f, slotWidth / 5.5f, layout.trayHeight / 5.5f)
    tray.forEachIndexed { slot, piece ->
        if (piece == null || slot == draggedSlot) return@forEachIndexed
        val topLeft = Offset(
            slotWidth * slot + (slotWidth - piece.width * cell) / 2,
            layout.trayTop + (layout.trayHeight - piece.height * cell) / 2,
        )
        drawPiece(piece, topLeft, cell)
    }
}
