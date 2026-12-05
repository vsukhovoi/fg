package com.fg.blockpuzzle.core

import org.junit.Assert.assertEquals
import org.junit.Test

class ShapesTest {
    @Test fun `18 kinds and 42 orientations`() {
        assertEquals(18, ShapeKind.entries.size)
        assertEquals(
            listOf(1, 2, 2, 2, 2, 1, 1, 2, 4, 4, 4, 4, 4, 2, 2, 1, 2, 2),
            ShapeKind.entries.map { it.orientations.size },
        )
        assertEquals(42, ShapeKind.entries.sumOf { it.orientations.size })
    }
}
