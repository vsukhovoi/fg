package com.fg.blockpuzzle

import androidx.lifecycle.ViewModel
import com.fg.blockpuzzle.core.Cell
import com.fg.blockpuzzle.core.Game
import com.fg.blockpuzzle.core.GameState
import com.fg.blockpuzzle.core.MoveResult
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

class GameViewModel : ViewModel() {
    private val random = Random.Default
    private val _state = MutableStateFlow(Game.newGame(best = 0, random = random))
    val state = _state.asStateFlow()
    private val _lastMove = MutableSharedFlow<MoveResult>(extraBufferCapacity = 8)
    val lastMove = _lastMove.asSharedFlow()

    fun place(slot: Int, origin: Cell) {
        val result = Game.move(_state.value, slot, origin, random) ?: return
        _state.value = result.state
        _lastMove.tryEmit(result)
    }

    fun restart() {
        _state.value = Game.newGame(_state.value.best, random)
    }
}
