package com.fg.blockpuzzle.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.fg.blockpuzzle.R
import com.fg.blockpuzzle.Settings
import com.fg.blockpuzzle.core.GameState

@Composable
fun SettingsDialog(
    settings: Settings,
    onChange: (Settings) -> Unit,
    onNewGame: () -> Unit,
    onDismiss: () -> Unit,
) {
    var confirming by remember { mutableStateOf(false) }
    if (confirming) {
        AlertDialog(
            onDismissRequest = { confirming = false },
            title = { Text(stringResource(R.string.confirm_new_game)) },
            text = { Text(stringResource(R.string.confirm_new_game_text)) },
            confirmButton = {
                TextButton(onClick = { onNewGame(); onDismiss() }) { Text(stringResource(R.string.start)) }
            },
            dismissButton = {
                TextButton(onClick = { confirming = false }) { Text(stringResource(R.string.cancel)) }
            },
        )
    } else {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(stringResource(R.string.settings)) },
            text = {
                Column {
                    Toggle(R.string.sound, settings.sound) { onChange(settings.copy(sound = it)) }
                    Toggle(R.string.vibration, settings.vibration) { onChange(settings.copy(vibration = it)) }
                }
            },
            confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) } },
            dismissButton = {
                TextButton(onClick = { confirming = true }) { Text(stringResource(R.string.new_game)) }
            },
        )
    }
}

@Composable
private fun Toggle(label: Int, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(stringResource(label))
        Switch(checked, onChange)
    }
}

@Composable
fun GameOverDialog(state: GameState, onAgain: () -> Unit) {
    AlertDialog(
        onDismissRequest = {},
        title = { Text(stringResource(R.string.game_over)) },
        text = {
            Column {
                if (state.score == state.best && state.score > 0) {
                    Text(stringResource(R.string.new_record), color = TextAccent)
                }
                Text(stringResource(R.string.score, state.score))
                Text(stringResource(R.string.record, state.best))
            }
        },
        confirmButton = { TextButton(onClick = onAgain) { Text(stringResource(R.string.again)) } },
    )
}
