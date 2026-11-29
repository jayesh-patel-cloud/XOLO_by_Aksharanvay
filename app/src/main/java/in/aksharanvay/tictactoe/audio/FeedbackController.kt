package `in`.aksharanvay.tictactoe.audio

import android.content.Context
import `in`.aksharanvay.tictactoe.data.XoloSettings
import `in`.aksharanvay.tictactoe.game.Mark
import `in`.aksharanvay.tictactoe.ui.state.GameEvent

class FeedbackController(context: Context) {

    private val sounds = SoundManager(context)
    private val haptics = Haptics(context)

    fun tap(settings: XoloSettings) {
        if (settings.soundEnabled) sounds.play(Sfx.TAP)
        if (settings.vibrationEnabled) haptics.tap()
    }

    fun gameEvent(event: GameEvent, settings: XoloSettings) {
        when (event) {
            is GameEvent.Placed -> {
                if (settings.soundEnabled) {
                    sounds.play(if (event.mark == Mark.X) Sfx.PLACE_X else Sfx.PLACE_O)
                }
                if (settings.vibrationEnabled) haptics.tap()
            }
            is GameEvent.Won -> {
                if (settings.soundEnabled) sounds.play(Sfx.WIN)
                if (settings.vibrationEnabled) haptics.success()
            }
            GameEvent.Drawn -> {
                if (settings.soundEnabled) sounds.play(Sfx.DRAW)
                if (settings.vibrationEnabled) haptics.soft()
            }
            GameEvent.Started -> {
                if (settings.soundEnabled) sounds.play(Sfx.START, 0.65f)
            }
        }
    }

    fun release() {
        sounds.release()
    }
}
