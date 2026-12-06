package com.fg.blockpuzzle

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fg.blockpuzzle.core.Board
import com.fg.blockpuzzle.core.Cell
import com.fg.blockpuzzle.core.Game
import com.fg.blockpuzzle.core.GameState
import com.fg.blockpuzzle.core.MoveResult
import kotlin.random.Random
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val random = Random.Default
    private val storage = Storage(application)

    /** Empty until the save is loaded; no move is possible with an empty tray. */
    private val _state = MutableStateFlow(GameState(Board(), listOf(null, null, null), 0, 0, 0))
    val state = _state.asStateFlow()
    private val _ready = MutableStateFlow(false)
    val ready = _ready.asStateFlow()
    private val _lastMove = MutableSharedFlow<MoveResult>(extraBufferCapacity = 8)
    val lastMove = _lastMove.asSharedFlow()
    val settings = storage.settings.stateIn(viewModelScope, SharingStarted.Eagerly, Settings())

    init {
        viewModelScope.launch {
            _state.value = storage.load(random)
            _ready.value = true
            storage.save(_state.value)
        }
    }

    fun place(slot: Int, origin: Cell) {
        if (!_ready.value) return
        val result = Game.move(_state.value, slot, origin, random) ?: return
        update(result.state)
        _lastMove.tryEmit(result)
    }

    fun rotate(slot: Int) {
        if (!_ready.value) return
        update(Game.rotate(_state.value, slot) ?: return)
    }

    fun restart() {
        if (!_ready.value) return
        update(Game.newGame(_state.value.best, random))
    }

    fun setSettings(settings: Settings) {
        viewModelScope.launch { storage.setSettings(settings) }
    }

    private fun update(state: GameState) {
        _state.value = state
        viewModelScope.launch { storage.save(state) }
    }
}
