package com.fg.blockpuzzle.core

/** `1;score;best;combo;piece|piece|piece;c0,c1,...,c99`, a used tray slot is `-`. */
object SaveCodec {
    private const val VERSION = "1"

    fun encode(s: GameState): String = listOf(
        VERSION,
        s.score,
        s.best,
        s.combo,
        s.tray.joinToString("|") { if (it == null) "-" else "${it.kind.name}:${it.orientation}" },
        s.board.cells.joinToString(","),
    ).joinToString(";")

    /** Returns null for anything that is not a complete, valid save. */
    fun decode(text: String): GameState? {
        val parts = text.split(";")
        if (parts.size != 6 || parts[0] != VERSION) return null
        val (score, best, combo) = parts.subList(1, 4).map { count(it) ?: return null }
        val tray = parts[4].split("|")
            .also { if (it.size != 3) return null }
            .map { if (it == "-") null else piece(it) ?: return null }
        if (tray.all { it == null }) return null
        val cells = parts[5].split(",")
            .also { if (it.size != Board.SIZE * Board.SIZE) return null }
            .map { count(it)?.takeIf { c -> c <= ShapeKind.entries.size } ?: return null }
        return GameState(Board(cells), tray, score, best, combo)
    }

    private fun count(text: String): Int? = text.toIntOrNull()?.takeIf { it >= 0 }

    private fun piece(text: String): Piece? {
        val kind = ShapeKind.entries.find { it.name == text.substringBefore(':') } ?: return null
        val orientation = count(text.substringAfter(':', "")) ?: return null
        return if (orientation < kind.orientations.size) Piece(kind, orientation) else null
    }
}
