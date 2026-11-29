package `in`.aksharanvay.tictactoe.ui.state

import `in`.aksharanvay.tictactoe.data.XoloScores
import `in`.aksharanvay.tictactoe.data.XoloSettings
import `in`.aksharanvay.tictactoe.game.Difficulty
import `in`.aksharanvay.tictactoe.game.GameMode
import `in`.aksharanvay.tictactoe.game.GameState
import `in`.aksharanvay.tictactoe.game.Mark

data class XoloUiState(
    val settings: XoloSettings,
    val scores: XoloScores,
    val game: GameUiState? = null,
    val contact: ContactUiState = ContactUiState()
)

data class GameUiState(
    val mode: GameMode,
    val state: GameState,
    val playerMark: Mark,
    val difficulty: Difficulty,
    val isComputerThinking: Boolean,
    val round: Int,
    val scoreRecorded: Boolean
) {
    val computerMark: Mark get() = playerMark.other()
    val isHumanTurn: Boolean
        get() = mode == GameMode.FRIEND || state.currentTurn == playerMark
}

sealed interface GameEvent {
    data class Placed(val mark: Mark) : GameEvent
    data class Won(val winner: Mark) : GameEvent
    data object Drawn : GameEvent
    data object Started : GameEvent
}
