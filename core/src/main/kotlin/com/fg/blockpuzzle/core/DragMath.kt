package com.fg.blockpuzzle.core

import kotlin.math.floor
import kotlin.math.ceil

data class Point(val x: Float, val y: Float)

data class Layout(
    val cell: Float,
    val boardLeft: Float,
    val boardTop: Float,
    val trayTop: Float,
    val trayHeight: Float,
)

object DragMath {
    /** Gap between the finger and the bottom of the lifted piece, in cells. */
    const val LIFT_CELLS = 2f
    /** Largest sideways shift towards the centre, in cells. */
    const val SIDE_CELLS = 1f
    /** How far the magnet reaches, in cells. */
    const val SNAP_RADIUS = 1f
    const val HEADER_CELLS = 2.5f
    const val TRAY_CELLS = 4f
    private const val WIDTH_CELLS = Board.SIZE + 0.4f

    fun layout(width: Float, height: Float): Layout {
        val rows = HEADER_CELLS + Board.SIZE + TRAY_CELLS
        val cell = minOf(width / WIDTH_CELLS, height / rows)
        val boardTop = (height - rows * cell) / 2 + HEADER_CELLS * cell
        return Layout(
            cell = cell,
            boardLeft = (width - Board.SIZE * cell) / 2,
            boardTop = boardTop,
            trayTop = boardTop + Board.SIZE * cell,
            trayHeight = TRAY_CELLS * cell,
        )
    }

    /** Zero at both edges and in the middle, full towards the centre at the quarters. */
    fun sideShift(fingerX: Float, width: Float, cell: Float): Float {
        val u = (fingerX / width).coerceIn(0f, 1f)
        val wave = when {
            u < 0.25f -> u / 0.25f
            u < 0.75f -> (0.5f - u) / 0.25f
            else -> (u - 1f) / 0.25f
        }
        return wave * SIDE_CELLS * cell
    }

    fun liftedTopLeft(finger: Point, width: Float, cell: Float, piece: Piece): Point = Point(
        x = finger.x + sideShift(finger.x, width, cell) - piece.width * cell / 2,
        y = finger.y - (LIFT_CELLS + piece.height) * cell,
    )

    /** The free position closest to the fractional `(col, row)`, if one is within [SNAP_RADIUS]. */
    fun snap(board: Board, piece: Piece, col: Float, row: Float): Cell? {
        var best: Cell? = null
        var bestDistance = SNAP_RADIUS * SNAP_RADIUS
        for (r in floor(row - SNAP_RADIUS).toInt()..ceil(row + SNAP_RADIUS).toInt()) {
            for (c in floor(col - SNAP_RADIUS).toInt()..ceil(col + SNAP_RADIUS).toInt()) {
                val distance = (c - col) * (c - col) + (r - row) * (r - row)
                if (distance <= bestDistance && board.canPlace(piece, Cell(r, c))) {
                    best = Cell(r, c)
                    bestDistance = distance
                }
            }
        }
        return best
    }
}
