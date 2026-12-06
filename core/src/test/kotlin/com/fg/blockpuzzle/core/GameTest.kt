package com.fg.blockpuzzle.core

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameTest {
    private val dot = Piece(ShapeKind.SINGLE, 0)
    private val o2 = Piece(ShapeKind.O2, 0)
    private val o3 = Piece(ShapeKind.O3, 0)

    private fun state(
        board: Board = Board(),
        tray: List<Piece?> = listOf(dot, dot, dot),
        best: Int = 0,
        combo: Int = 0,
    ) = GameState(board, tray, score = 0, best = best, combo = combo)

    @Test fun `line points`() {
        assertEquals(listOf(10, 30, 60, 100, 150), (1..5).map { Game.linePoints(it, 1) })
        assertEquals(90, Game.linePoints(2, 3))
        assertEquals(0, Game.linePoints(0, 0))
    }

    @Test fun `placing scores one point per cell and resets combo`() {
        val result = Game.move(state(tray = listOf(o2, dot, dot), combo = 2), 0, Cell(0, 0), Random(1))!!
        assertEquals(4, result.points)
        assertEquals(4, result.state.score)
        assertEquals(0, result.state.combo)
        assertNull(result.state.tray[0])
        assertEquals(4, result.placed.size)
    }

    @Test fun `consecutive clears multiply`() {
        val first = Game.move(state(board = rowsMissingFirst(0, 1)), 0, Cell(0, 0), Random(1))!!
        assertEquals(11, first.points)
        assertEquals(10, first.cleared.size)
        assertEquals(Lines(listOf(0), emptyList()), first.lines)
        val second = Game.move(first.state, 1, Cell(1, 0), Random(1))!!
        assertEquals(21, second.points)
        assertEquals(2, second.state.combo)
        assertEquals(32, second.state.score)
    }

    @Test fun `combo survives a new deal`() {
        val start = state(board = rowsMissingFirst(0), tray = listOf(null, null, dot))
        val result = Game.move(start, 2, Cell(0, 0), Random(1))!!
        assertEquals(1, result.state.combo)
        assertEquals(3, result.state.tray.filterNotNull().size)
    }

    @Test fun `best follows score`() {
        assertEquals(4, Game.move(state(tray = listOf(o2, dot, dot)), 0, Cell(0, 0), Random(1))!!.state.best)
        assertEquals(99, Game.move(state(best = 99), 0, Cell(0, 0), Random(1))!!.state.best)
    }

    @Test fun `invalid move returns null`() {
        assertNull(Game.move(state(board = boardOf(Cell(0, 0))), 0, Cell(0, 0), Random(1)))
        assertNull(Game.move(state(tray = listOf(null, dot, dot)), 0, Cell(0, 0), Random(1)))
        assertNull(Game.move(state(), 3, Cell(0, 0), Random(1)))
    }

    @Test fun `new game is empty and keeps best`() {
        val fresh = Game.newGame(best = 50, random = Random(1))
        assertEquals(Board(), fresh.board)
        assertEquals(3, fresh.tray.filterNotNull().size)
        assertEquals(listOf(0, 50, 0), listOf(fresh.score, fresh.best, fresh.combo))
    }

    @Test fun `deal always has a fitting piece`() {
        val board = nearlyFull()
        for (seed in 0..999) {
            val pieces = Game.deal(board, Random(seed))
            assertEquals(3, pieces.size)
            assertTrue("seed $seed", pieces.any(board::fitsAnywhere))
        }
    }

    @Test fun `over only when no remaining piece fits`() {
        assertTrue(Game.isOver(state(board = nearlyFull(), tray = listOf(null, o3, null))))
        assertFalse(Game.isOver(state(board = nearlyFull(), tray = listOf(null, o3, dot))))
    }

    @Test fun `rotate cycles orientations and keeps other slots`() {
        val l = Piece(ShapeKind.L, 0)
        val s = state(tray = listOf(dot, l, null))
        assertEquals(Piece(ShapeKind.L, 1), Game.rotate(s, 1)!!.tray[1])
        assertEquals(dot, Game.rotate(s, 1)!!.tray[0])
        var t = s
        repeat(4) { t = Game.rotate(t, 1)!! }
        assertEquals(l, t.tray[1])
        assertEquals(dot, Game.rotate(s, 0)!!.tray[0])
        assertNull(Game.rotate(s, 2))
    }
}
