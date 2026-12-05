package com.fg.blockpuzzle.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import com.fg.blockpuzzle.core.Layout
import com.fg.blockpuzzle.core.MoveResult
import kotlin.math.hypot

private const val DURATION_MS = 400
/** Share of the animation spent by the wave travelling to the farthest cell. */
private const val WAVE = 0.4f
private const val FLASH = 0.3f

/** One clear: cells flash, then shrink and scatter in a wave from the placed piece. */
class Burst(private val result: MoveResult) {
    private val progress = Animatable(0f)
    private val centerRow = result.placed.map { it.row }.average().toFloat()
    private val centerCol = result.placed.map { it.col }.average().toFloat()
    private val distances = result.cleared.map { hypot(it.cell.row - centerRow, it.cell.col - centerCol) }
    private val farthest = distances.maxOrNull()?.coerceAtLeast(1f) ?: 1f

    suspend fun run() {
        progress.animateTo(1f, tween(DURATION_MS, easing = LinearEasing))
    }

    fun DrawScope.draw(layout: Layout) {
        result.cleared.forEachIndexed { i, cleared ->
            val delay = distances[i] / farthest * WAVE
            val t = ((progress.value - delay) / (1f - WAVE)).coerceIn(0f, 1f)
            if (t >= 1f) return@forEachIndexed
            val base = layout.cellOffset(cleared.cell.row, cleared.cell.col)
            val color = blockColor(cleared.color)
            if (t < FLASH) {
                drawBlock(base, layout.cell, lerp(color, Color.White, t / FLASH))
            } else {
                val out = (t - FLASH) / (1f - FLASH)
                val size = layout.cell * (1f - out)
                val drift = Offset(cleared.cell.col - centerCol, cleared.cell.row - centerRow) *
                    (out * layout.cell * 0.3f)
                val inset = (layout.cell - size) / 2
                drawBlock(base + Offset(inset, inset) + drift, size, lerp(Color.White, color, out), 1f - out)
            }
        }
    }
}
