package com.fg.blockpuzzle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DragMathTest {
    private val width = 1040f
    private val cell = 100f

    @Test fun `shift is zero at edges and middle`() {
        val shifts = listOf(0f, 260f, 520f, 780f, 1040f).map { DragMath.sideShift(it, width, cell) }
        listOf(0f, 100f, 0f, -100f, 0f).zip(shifts).forEach { (want, got) -> assertEquals(want, got, 0.01f) }
    }

    @Test fun `piece is above finger`() {
        val piece = Piece(ShapeKind.O3, 0)
        val topLeft = DragMath.liftedTopLeft(Point(520f, 1500f), width, cell, piece)
        assertEquals(1300f, topLeft.y + 3 * cell, 0.01f)
        assertEquals(520f, topLeft.x + 1.5f * cell, 0.01f)
    }

    @Test fun `horizontal position is monotonic`() {
        val piece = Piece(ShapeKind.SINGLE, 0)
        val lefts = (0..1040).map { DragMath.liftedTopLeft(Point(it.toFloat(), 900f), width, cell, piece).x }
        assertTrue(lefts.zipWithNext().all { (a, b) -> b >= a })
    }

    @Test fun `every column and the bottom row are reachable`() {
        val screens = listOf(1080f to 1920f, 720f to 1280f, 1080f to 1600f, 1600f to 2000f)
        for ((w, h) in screens) {
            val layout = DragMath.layout(w, h)
            for (kind in ShapeKind.entries) for (o in kind.orientations.indices) {
                val piece = Piece(kind, o)
                val maxCol = Board.SIZE - piece.width
                val maxRow = Board.SIZE - piece.height
                fun snapAt(x: Float, y: Float): Cell? {
                    val topLeft = DragMath.liftedTopLeft(Point(x, y), w, layout.cell, piece)
                    return DragMath.snap(
                        Board(), piece,
                        (topLeft.x - layout.boardLeft) / layout.cell,
                        (topLeft.y - layout.boardTop) / layout.cell,
                    )
                }
                // Finger heights that aim at the first and last row.
                val lift = (piece.height + DragMath.LIFT_CELLS) * layout.cell
                val topY = layout.boardTop + lift
                val bottomY = layout.boardTop + maxRow * layout.cell + lift
                assertTrue("$piece $w x $h: bottom finger off screen", bottomY <= h)
                val columns = (0..w.toInt() step 4).mapNotNull { snapAt(it.toFloat(), topY)?.col }.toSet()
                assertTrue("$piece $w x $h: columns $columns", 0 in columns && maxCol in columns)
                assertEquals("$piece $w x $h", maxRow, snapAt(w / 2, bottomY)?.row)
            }
        }
    }

    @Test fun `layout fits`() {
        for ((w, h) in listOf(1080f to 2400f, 720f to 1280f, 1600f to 2000f, 800f to 800f)) {
            val l = DragMath.layout(w, h)
            assertTrue(l.trayTop + l.trayHeight <= h + 0.01f)
            assertTrue(l.boardLeft >= 0f && l.boardLeft + 10 * l.cell <= w + 0.01f)
        }
    }

    @Test fun `snap picks nearest free`() {
        val dot = Piece(ShapeKind.SINGLE, 0)
        assertEquals(Cell(4, 2), DragMath.snap(Board(), dot, 2.4f, 3.6f))
        assertNull(DragMath.snap(Board(), dot, -1.5f, 3f))
        assertNull(DragMath.snap(Board(), dot, 4f, 11f))
        assertEquals(Cell(4, 3), DragMath.snap(boardOf(Cell(4, 2)), dot, 2.4f, 4f))
    }
}
