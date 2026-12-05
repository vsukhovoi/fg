package com.fg.blockpuzzle

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.VibrationEffect
import android.os.Vibrator
import com.fg.blockpuzzle.core.MoveResult

/** Sound and vibration for a finished move. */
class Feedback(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()
    private val place = pool.load(context, R.raw.place, 1)
    private val clear = pool.load(context, R.raw.clear, 1)
    private val combo = pool.load(context, R.raw.combo, 1)

    @Suppress("DEPRECATION") // VibratorManager needs API 31, the app supports 26.
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    fun play(result: MoveResult, settings: Settings) {
        val streak = result.state.combo
        val cleared = result.lines.count > 0
        if (settings.sound) {
            val sound = if (!cleared) place else if (streak >= 2) combo else clear
            val rate = if (sound == combo) minOf(1f + 0.1f * (streak - 2), 2f) else 1f
            pool.play(sound, 1f, 1f, 1, 0, rate)
        }
        if (settings.vibration) {
            vibrator.vibrate(
                when {
                    !cleared -> oneShot(15)
                    streak < 2 -> oneShot(40)
                    else -> VibrationEffect.createWaveform(longArrayOf(0, 30, 40, 60), -1)
                },
            )
        }
    }

    fun release() = pool.release()

    private fun oneShot(millis: Long) = VibrationEffect.createOneShot(millis, VibrationEffect.DEFAULT_AMPLITUDE)
}
