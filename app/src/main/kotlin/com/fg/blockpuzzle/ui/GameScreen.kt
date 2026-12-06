package com.fg.blockpuzzle.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.input.pointer.changedToDownIgnoreConsumed
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fg.blockpuzzle.GameViewModel
import com.fg.blockpuzzle.R
import com.fg.blockpuzzle.core.Cell
import com.fg.blockpuzzle.core.DragController
import com.fg.blockpuzzle.core.DragMath
import com.fg.blockpuzzle.core.GameState
import com.fg.blockpuzzle.core.Layout
import com.fg.blockpuzzle.core.Piece
import com.fg.blockpuzzle.core.Point
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private data class Drag(val slot: Int, val finger: Offset, val start: Offset = finger)

/** Where the dragged piece is drawn and, if the magnet caught, where it would land. */
private data class Aim(val piece: Piece, val topLeft: Offset, val target: Cell?)

private fun aim(state: GameState, drag: Drag, layout: Layout, width: Float): Aim? {
    val piece = state.tray.getOrNull(drag.slot) ?: return null
    val topLeft = DragMath.liftedTopLeft(Point(drag.finger.x, drag.finger.y), width, layout.cell, piece)
    val target = DragMath.snap(
        state.board,
        piece,
        (topLeft.x - layout.boardLeft) / layout.cell,
        (topLeft.y - layout.boardTop) / layout.cell,
    )
    return Aim(piece, Offset(topLeft.x, topLeft.y), target)
}

@Composable
fun GameScreen(vm: GameViewModel, onSettings: () -> Unit) {
    val state by vm.state.collectAsStateWithLifecycle()

    BoxWithConstraints(Modifier.fillMaxSize().background(Background).safeDrawingPadding()) {
        val width = constraints.maxWidth.toFloat()
        val height = constraints.maxHeight.toFloat()
        val layout = remember(width, height) { DragMath.layout(width, height) }
        val currentLayout by rememberUpdatedState(layout)
        val currentWidth by rememberUpdatedState(width)
        val controller = remember { DragController() }
        var drag by remember { mutableStateOf<Drag?>(null) }

        fun cancelDrag() {
            controller.cancel()
            drag = null
        }
        LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { cancelDrag() }

        val bursts = remember { mutableStateListOf<Burst>() }
        LaunchedEffect(vm) {
            vm.lastMove.collect { result ->
                if (result.cleared.isEmpty()) return@collect
                // Animates alongside the game: the next move is not blocked.
                launch {
                    val burst = Burst(result)
                    bursts.add(burst)
                    burst.run()
                    bursts.remove(burst)
                }
            }
        }

        Box(
            Modifier
                .fillMaxSize()
                // Dragging a piece from a side slot must not count as the system Back gesture.
                .systemGestureExclusion {
                    val tray = currentLayout
                    Rect(0f, tray.trayTop, currentWidth, tray.trayTop + tray.trayHeight)
                }
                .pointerInput(Unit) {
                awaitPointerEventScope {
                    while (true) {
                        for (change in awaitPointerEvent().changes) {
                            val id = change.id.value
                            if (change.changedToDownIgnoreConsumed()) {
                                val slot = traySlotAt(change.position, currentLayout, currentWidth) ?: continue
                                if (change.isConsumed || vm.state.value.tray[slot] == null) continue
                                if (controller.start(slot, id)) {
                                    drag = Drag(slot, change.position)
                                    change.consume()
                                }
                            } else if (controller.owns(id)) {
                                if (change.changedToUpIgnoreConsumed()) {
                                    // A consumed "up" is a gesture the system cancelled.
                                    val cancelled = change.isConsumed
                                    val slot = controller.finish(id) ?: continue
                                    val start = drag?.start ?: change.position
                                    drag = null
                                    if (cancelled) continue
                                    if ((change.position - start).getDistance() <= viewConfiguration.touchSlop) {
                                        // A tap on a piece turns it instead of placing it.
                                        vm.rotate(slot)
                                    } else {
                                        aim(vm.state.value, Drag(slot, change.position), currentLayout, currentWidth)
                                            ?.target?.let { vm.place(slot, it) }
                                    }
                                } else if (!change.pressed) {
                                    cancelDrag()
                                } else {
                                    drag = drag?.copy(finger = change.position)
                                    change.consume()
                                }
                            }
                        }
                    }
                }
            },
        ) {
            Header(state, layout, onSettings)

            val description = stringResource(R.string.board_description)
            Canvas(Modifier.fillMaxSize().semantics { contentDescription = description }) {
                val aim = drag?.let { aim(state, it, layout, width) }
                val ghost = aim?.target?.let { aim.piece to it }
                val highlight = ghost?.let { (piece, origin) -> state.board.place(piece, origin).fullLines() }
                drawBoard(state.board, layout, ghost, highlight)
                bursts.forEach { with(it) { draw(layout) } }
                drawTray(state.tray, layout, drag?.slot)
                if (aim != null) drawPiece(aim.piece, aim.topLeft, layout.cell)
            }
        }
    }
}

@Composable
private fun Header(state: GameState, layout: Layout, onSettings: () -> Unit) {
    val density = LocalDensity.current
    val headerHeight = DragMath.HEADER_CELLS * layout.cell
    Column(
        Modifier
            .offset { IntOffset(0, (layout.boardTop - headerHeight).roundToInt()) }
            .fillMaxWidth()
            .height(with(density) { headerHeight.toDp() })
            .padding(horizontal = with(density) { layout.boardLeft.toDp() } + 4.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(state.score.toString(), color = TextPrimary, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.weight(1f))
            Text(stringResource(R.string.best, state.best), color = TextAccent, fontSize = 18.sp)
            val settings = stringResource(R.string.settings)
            TextButton(onSettings, Modifier.semantics { contentDescription = settings }) {
                Text("⚙", color = TextPrimary, fontSize = 24.sp)
            }
        }
        if (state.combo >= 2) {
            Text(
                stringResource(R.string.combo, state.combo),
                Modifier.align(Alignment.CenterHorizontally),
                color = TextAccent,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}
