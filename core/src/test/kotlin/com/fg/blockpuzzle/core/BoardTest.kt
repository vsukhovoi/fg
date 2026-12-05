package com.fg.blockpuzzle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BoardTest {
    @Test fun `cannot place outside or over a block`() {
        val o2 = Piece(ShapeKind.O2, 0)
        assertFalse(Board().canPlace(o2, Cell(9, 0)))
        assertFalse(Board().canPlace(o2, Cell(0, -1)))
        assertFalse(Board().place(o2, Cell(0, 0)).canPlace(o2, Cell(1, 1)))
    }

    @Test fun `row and column clear together without gravity`() {
        var b = Board()
        val dot = Piece(ShapeKind.SINGLE, 0)
        for (i in 0..9) {
            b = b.place(dot, Cell(5, i))
            if (i != 5) b = b.place(dot, Cell(i, 5))
        }
        b = b.place(dot, Cell(0, 0))
        val lines = b.fullLines()
        assertEquals(Lines(listOf(5), listOf(5)), lines)
        val after = b.clear(lines)
        assertEquals(1, after.cells.count { it != 0 })
        assertTrue(after.colorAt(0, 0) != 0)
    }
}
