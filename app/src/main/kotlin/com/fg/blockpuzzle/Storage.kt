package com.fg.blockpuzzle

import android.content.Context
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.fg.blockpuzzle.core.Game
import com.fg.blockpuzzle.core.GameState
import com.fg.blockpuzzle.core.SaveCodec
import java.io.IOException
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class Settings(val sound: Boolean = true, val vibration: Boolean = true)

private val Context.dataStore by preferencesDataStore(
    name = "block_puzzle",
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
)

class Storage(context: Context) {
    private val store = context.applicationContext.dataStore
    private val data: Flow<Preferences> =
        store.data.catch { if (it is IOException) emit(emptyPreferences()) else throw it }

    suspend fun load(random: Random): GameState {
        val prefs = data.first()
        return Game.restore(prefs[SAVE], prefs[BEST] ?: 0, random)
    }

    suspend fun save(state: GameState) {
        store.edit {
            it[SAVE] = SaveCodec.encode(state)
            it[BEST] = state.best
        }
    }

    val settings: Flow<Settings> = data.map { Settings(it[SOUND] ?: true, it[VIBRATION] ?: true) }

    suspend fun setSettings(s: Settings) {
        store.edit {
            it[SOUND] = s.sound
            it[VIBRATION] = s.vibration
        }
    }

    private companion object {
        val SAVE = stringPreferencesKey("save")
        val BEST = intPreferencesKey("best")
        val SOUND = booleanPreferencesKey("sound")
        val VIBRATION = booleanPreferencesKey("vibration")
    }
}
