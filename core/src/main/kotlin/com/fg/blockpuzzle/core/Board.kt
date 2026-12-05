package com.fg.blockpuzzle.core

data class Lines(val rows: List<Int>, val cols: List<Int>) {
    val count: Int get() = rows.size + cols.size
}

/** Row-major cells; 0 is empty, otherwise `kind.ordinal + 1`. */
data class Board(val cells: List<Int> = List(SIZE * SIZE) { 0 }) {
    fun colorAt(row: Int, col: Int): Int = cells[row * SIZE + col]

    fun canPlace(piece: Piece, origin: Cell): Boolean = piece.cells.all {
        val row = origin.row + it.row
        val col = origin.col + it.col
        row in 0 until SIZE && col in 0 until SIZE && colorAt(row, col) == 0
    }

    fun place(piece: Piece, origin: Cell): Board {
        require(canPlace(piece, origin)) { "Cannot place $piece at $origin" }
        val next = cells.toMutableList()
        for (cell in piece.cells) {
            next[(origin.row + cell.row) * SIZE + origin.col + cell.col] = piece.kind.ordinal + 1
        }
        return Board(next)
    }

    fun fullLines(): Lines = Lines(
        rows = (0 until SIZE).filter { row -> (0 until SIZE).all { colorAt(row, it) != 0 } },
        cols = (0 until SIZE).filter { col -> (0 until SIZE).all { colorAt(it, col) != 0 } },
    )

    fun clear(lines: Lines): Board = Board(
        cells.mapIndexed { i, color -> if (i / SIZE in lines.rows || i % SIZE in lines.cols) 0 else color },
    )

    fun fitsAnywhere(piece: Piece): Boolean =
        (0 until SIZE).any { row -> (0 until SIZE).any { col -> canPlace(piece, Cell(row, col)) } }

    companion object {
        const val SIZE = 10
    }
}
