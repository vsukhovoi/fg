package com.fg.blockpuzzle.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DragControllerTest {
    @Test fun `second finger is ignored`() {
        val drag = DragController()
        assertTrue(drag.start(0, 1L))
        assertFalse(drag.start(1, 2L))
        assertNull(drag.finish(2L))
        assertEquals(0, drag.finish(1L))
        assertNull(drag.activeSlot)
    }

    @Test fun `cancel releases`() {
        val drag = DragController()
        drag.start(2, 1L)
        drag.cancel()
        assertNull(drag.activeSlot)
        assertTrue(drag.start(1, 5L))
    }
}
