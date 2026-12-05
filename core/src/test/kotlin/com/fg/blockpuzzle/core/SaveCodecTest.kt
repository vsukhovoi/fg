package com.fg.blockpuzzle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SaveCodecTest {
    private val state = GameState(
        board = boardOf(Cell(0, 0), Cell(9, 9)),
        tray = listOf(Piece(ShapeKind.L, 3), null, Piece(ShapeKind.SINGLE, 0)),
        score = 340,
        best = 1250,
        combo = 3,
    )

    @Test fun `round trip`() {
        assertEquals(state, SaveCodec.decode(SaveCodec.encode(state)))
    }

    @Test fun `bad input returns null`() {
        val good = SaveCodec.encode(state)
        val bad = listOf(
            "",
            "garbage",
            good.dropLast(10),
            "2" + good.drop(1),
            good.replace("L:3", "NOPE:0"),
            good.replace("L:3", "L:9"),
            good.substringBeforeLast(','),
            good.replace("340", "-1"),
        )
        for (text in bad) assertNull(text, SaveCodec.decode(text))
    }

    @Test fun `finished game stays finished`() {
        val over = state.copy(board = nearlyFull(), tray = listOf(null, Piece(ShapeKind.O3, 0), null))
        assertTrue(Game.isOver(SaveCodec.decode(SaveCodec.encode(over))!!))
    }
}
