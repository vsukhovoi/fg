package com.fg.blockpuzzle.core

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RestoreTest {
    private val saved = GameState(
        board = nearlyFull(),
        tray = listOf(null, Piece(ShapeKind.O3, 0), null),
        score = 70,
        best = 70,
        combo = 0,
    )

    @Test fun `missing or damaged save starts a new game and keeps best`() {
        for (text in listOf(null, "garbage")) {
            val state = Game.restore(text, best = 900, random = Random(1))
            assertEquals(Board(), state.board)
            assertEquals(0, state.score)
            assertEquals(900, state.best)
        }
    }

    @Test fun `finished game comes back finished`() {
        val state = Game.restore(SaveCodec.encode(saved), best = 70, random = Random(1))
        assertEquals(saved, state)
        assertTrue(Game.isOver(state))
    }

    @Test fun `higher stored best wins`() {
        assertEquals(500, Game.restore(SaveCodec.encode(saved), best = 500, random = Random(1)).best)
    }
}
