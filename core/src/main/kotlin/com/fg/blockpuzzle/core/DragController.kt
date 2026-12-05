package com.fg.blockpuzzle.core

/** Tracks the single drag in progress; other fingers are ignored. */
class DragController {
    var activeSlot: Int? = null
        private set
    private var pointer: Long? = null

    fun start(slot: Int, pointerId: Long): Boolean {
        if (pointer != null) return false
        activeSlot = slot
        pointer = pointerId
        return true
    }

    fun owns(pointerId: Long): Boolean = pointer == pointerId

    /** Returns the dragged slot, or null if this finger is not the dragging one. */
    fun finish(pointerId: Long): Int? {
        if (!owns(pointerId)) return null
        return activeSlot.also { cancel() }
    }

    fun cancel() {
        activeSlot = null
        pointer = null
    }
}
