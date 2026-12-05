package com.fg.blockpuzzle.ui

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.fg.blockpuzzle.core.Board
import com.fg.blockpuzzle.core.Cell
import com.fg.blockpuzzle.core.Layout
import com.fg.blockpuzzle.core.Lines
import com.fg.blockpuzzle.core.Piece

fun DrawScope.drawBlock(topLeft: Offset, cell: Float, color: Color, alpha: Float = 1f) {
    val gap = cell * 0.05f
    drawRoundRect(
        color = color,
        topLeft = topLeft + Offset(gap, gap),
        size = Size(cell - 2 * gap, cell - 2 * gap),
        cornerRadius = CornerRadius(cell * 0.18f),
        alpha = alpha,
    )
}

fun DrawScope.drawPiece(piece: Piece, topLeft: Offset, cell: Float, alpha: Float = 1f) {
    for (c in piece.cells) {
        drawBlock(topLeft + Offset(c.col * cell, c.row * cell), cell, blockColor(piece.kind.ordinal + 1), alpha)
    }
}

fun Layout.cellOffset(row: Int, col: Int) = Offset(boardLeft + col * cell, boardTop + row * cell)

/** The board with an optional shadow of the dragged piece and the lines it would clear. */
fun DrawScope.drawBoard(board: Board, layout: Layout, ghost: Pair<Piece, Cell>?, highlight: Lines?) {
    for (row in 0 until Board.SIZE) for (col in 0 until Board.SIZE) {
        val color = board.colorAt(row, col)
        drawBlock(layout.cellOffset(row, col), layout.cell, if (color == 0) EmptyCell else blockColor(color))
    }
    if (ghost != null) {
        val (piece, origin) = ghost
        drawPiece(piece, layout.cellOffset(origin.row, origin.col), layout.cell, alpha = 0.45f)
    }
    if (highlight != null) {
        for (row in 0 until Board.SIZE) for (col in 0 until Board.SIZE) {
            if (row in highlight.rows || col in highlight.cols) {
                drawBlock(layout.cellOffset(row, col), layout.cell, Color.White, alpha = 0.4f)
            }
        }
    }
}
