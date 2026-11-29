package `in`.aksharanvay.tictactoe.ai

import `in`.aksharanvay.tictactoe.game.GameState

/**
 * A computer opponent. Implementations are pure and receive the current state.
 * Returning null means there is no legal move (the round is over).
 */
interface XoloAi {
    fun chooseMove(state: GameState): Int?
}
