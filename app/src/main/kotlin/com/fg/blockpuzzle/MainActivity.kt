package com.fg.blockpuzzle

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fg.blockpuzzle.core.Game
import com.fg.blockpuzzle.ui.GameOverDialog
import com.fg.blockpuzzle.ui.SettingsDialog
import com.fg.blockpuzzle.ui.GameScreen

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()
    private lateinit var feedback: Feedback

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        feedback = Feedback(this)
        val bars = SystemBarStyle.dark(Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                var showSettings by rememberSaveable { mutableStateOf(false) }
                val state by vm.state.collectAsStateWithLifecycle()
                val ready by vm.ready.collectAsStateWithLifecycle()
                val settings by vm.settings.collectAsStateWithLifecycle()

                LaunchedEffect(vm) {
                    vm.lastMove.collect { feedback.play(it, vm.settings.value) }
                }

                GameScreen(vm, onSettings = { showSettings = true })
                if (ready && Game.isOver(state)) {
                    GameOverDialog(state, onAgain = vm::restart)
                } else if (showSettings) {
                    SettingsDialog(settings, vm::setSettings, vm::restart, onDismiss = { showSettings = false })
                }
            }
        }
    }

    override fun onDestroy() {
        feedback.release()
        super.onDestroy()
    }
}
