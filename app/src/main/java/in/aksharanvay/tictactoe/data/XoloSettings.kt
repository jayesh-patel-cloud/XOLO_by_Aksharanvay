package `in`.aksharanvay.tictactoe.data

import `in`.aksharanvay.tictactoe.game.Difficulty

data class XoloSettings(
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val difficulty: Difficulty = Difficulty.HARD
)
