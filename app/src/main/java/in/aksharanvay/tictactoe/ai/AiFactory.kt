package `in`.aksharanvay.tictactoe.ai

import `in`.aksharanvay.tictactoe.game.Difficulty
import kotlin.random.Random

object AiFactory {
    fun create(difficulty: Difficulty, random: Random = Random.Default): XoloAi = when (difficulty) {
        Difficulty.EASY -> EasyAi(random)
        Difficulty.MEDIUM -> MediumAi(random)
        Difficulty.HARD -> HardAi()
    }
}
