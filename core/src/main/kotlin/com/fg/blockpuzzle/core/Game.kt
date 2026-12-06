package com.fg.blockpuzzle.core

import kotlin.random.Random

data class GameState(
    val board: Board,
    val tray: List<Piece?>,
    val score: Int,
    val best: Int,
    val combo: Int,
)

data class ClearedCell(val cell: Cell, val color: Int)

data class MoveResult(
    val state: GameState,
    val placed: List<Cell>,
    val cleared: List<ClearedCell>,
    val lines: Lines,
    val points: Int,
)

object Game {
    private const val TRAY_SIZE = 3

    fun newGame(best: Int, random: Random): GameState =
        GameState(Board(), deal(Board(), random), score = 0, best = best, combo = 0)

    /** The saved game, or a new one if the save is missing or damaged. `best` survives either way. */
    fun restore(save: String?, best: Int, random: Random): GameState {
        val state = save?.let(SaveCodec::decode) ?: return newGame(best, random)
        return state.copy(best = maxOf(state.best, best))
    }

    /** Three random pieces, at least one of which fits the board. */
    fun deal(board: Board, random: Random): List<Piece> {
        val pieces = MutableList(TRAY_SIZE) { randomPiece(ShapeKind.entries, random) }
        if (pieces.none(board::fitsAnywhere)) {
            val fitting = ShapeKind.entries
                .flatMap { kind -> kind.orientations.indices.map { Piece(kind, it) } }
                .filter(board::fitsAnywhere)
            if (fitting.isNotEmpty()) {
                val kind = fitting.map { it.kind }.distinct().random(random)
                pieces[random.nextInt(TRAY_SIZE)] = fitting.filter { it.kind == kind }.random(random)
            }
        }
        return pieces
    }

    /** Returns null when the move is not allowed. */
    fun move(state: GameState, slot: Int, origin: Cell, random: Random): MoveResult? {
        val piece = state.tray.getOrNull(slot) ?: return null
        if (!state.board.canPlace(piece, origin)) return null

        val filled = state.board.place(piece, origin)
        val lines = filled.fullLines()
        val board = filled.clear(lines)
        val cleared = filled.cells.indices
            .filter { filled.cells[it] != 0 && board.cells[it] == 0 }
            .map { ClearedCell(Cell(it / Board.SIZE, it % Board.SIZE), filled.cells[it]) }
        val combo = if (lines.count > 0) state.combo + 1 else 0
        val points = piece.cells.size + linePoints(lines.count, combo)
        val score = state.score + points

        var tray = state.tray.mapIndexed { i, p -> if (i == slot) null else p }
        if (tray.all { it == null }) tray = deal(board, random)

        return MoveResult(
            state = GameState(board, tray, score, maxOf(state.best, score), combo),
            placed = piece.cells.map { Cell(origin.row + it.row, origin.col + it.col) },
            cleared = cleared,
            lines = lines,
            points = points,
        )
    }

    /** Turns the piece in `slot` a quarter turn; null when the slot is empty. */
    fun rotate(state: GameState, slot: Int): GameState? {
        val piece = state.tray.getOrNull(slot) ?: return null
        val turned = piece.copy(orientation = (piece.orientation + 1) % piece.kind.orientations.size)
        return state.copy(tray = state.tray.mapIndexed { i, p -> if (i == slot) turned else p })
    }

    fun isOver(state: GameState): Boolean = state.tray.filterNotNull().none(state.board::fitsAnywhere)

    fun linePoints(lines: Int, combo: Int): Int = 10 * lines * (lines + 1) / 2 * combo

    private fun randomPiece(kinds: List<ShapeKind>, random: Random): Piece {
        val kind = kinds.random(random)
        return Piece(kind, random.nextInt(kind.orientations.size))
    }
}
