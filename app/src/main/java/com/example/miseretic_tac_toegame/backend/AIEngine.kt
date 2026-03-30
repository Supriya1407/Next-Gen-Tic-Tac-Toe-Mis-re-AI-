package com.example.miseretic_tac_toegame

import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

class AIEngine {

    enum class Difficulty { EASY, MEDIUM, HARD }


    interface ThinkingListener {
        fun onThinkingStarted()
        fun onThinkingFinished()
    }

    var thinkingListener: ThinkingListener? = null


    fun getBestMove(
        board: Array<Array<String>>,
        difficulty: Difficulty
    ): Pair<Int, Int>? {
        val moves = getAvailableMoves(board)
        if (moves.isEmpty()) return null

        return when (difficulty) {
            Difficulty.EASY -> randomPick(moves)
            Difficulty.MEDIUM -> {
                if (Random.nextBoolean()) randomPick(moves)
                else optimalPick(board)
            }
            Difficulty.HARD -> optimalPick(board)
        }
    }

    // Easy mode: randomly pick a move
    private fun randomPick(moves: List<Pair<Int, Int>>): Pair<Int, Int> {
        return moves.random()
    }

    // Medium/Hard: optimal pick
    private fun optimalPick(board: Array<Array<String>>): Pair<Int, Int>? {

        thinkingListener?.onThinkingStarted()

        val moves = getAvailableMoves(board)
        var bestVal = Int.MIN_VALUE
        var bestMove: Pair<Int, Int>? = null

        for ((r, c) in moves) {
            board[r][c] = "O"
            val moveVal = minimaxAB(board, 0, Int.MIN_VALUE, Int.MAX_VALUE, false)
            board[r][c] = " "
            if (moveVal > bestVal) {
                bestVal = moveVal
                bestMove = Pair(r, c)
            }
        }


        thinkingListener?.onThinkingFinished()

        return bestMove
    }
    // Generative AI Used: ChatGPT (OpenAI, October 27, 2025)
    // Purpose: Needed help writing a function to generate optimal move using minimax algorithm
    // Prompt: "Assist in creating a minimax algorithm for the optimal move for a Misere Tic Tac Toe game"

    private fun minimaxAB(
        board: Array<Array<String>>,
        depth: Int,
        alphaIn: Int,
        betaIn: Int,
        isAITurn: Boolean
    ): Int {
        var alpha = alphaIn
        var beta = betaIn

        val score = evaluate(board)
        if (score != 0) return score
        if (isBoardFull(board)) return 0

        if (isAITurn) {
            var value = Int.MIN_VALUE
            for ((r, c) in getAvailableMoves(board)) {
                board[r][c] = "O"
                value = max(value, minimaxAB(board, depth + 1, alpha, beta, false))
                board[r][c] = " "
                alpha = max(alpha, value)
                if (alpha >= beta) break
            }
            return value
        } else {
            var value = Int.MAX_VALUE
            for ((r, c) in getAvailableMoves(board)) {
                board[r][c] = "X"
                value = min(value, minimaxAB(board, depth + 1, alpha, beta, true))
                board[r][c] = " "
                beta = min(beta, value)
                if (beta <= alpha) break
            }
            return value
        }
    }

    private fun evaluate(board: Array<Array<String>>): Int {
        val loser = checkThreeInARow(board)
        return when (loser) {
            "X" -> +10
            "O" -> -10
            else -> 0
        }
    }

    private fun getAvailableMoves(board: Array<Array<String>>): List<Pair<Int, Int>> {
        val moves = mutableListOf<Pair<Int, Int>>()
        for (i in 0..2)
            for (j in 0..2)
                if (board[i][j] == " ") moves.add(Pair(i, j))
        return moves
    }

    private fun isBoardFull(board: Array<Array<String>>): Boolean {
        for (i in 0..2)
            for (j in 0..2)
                if (board[i][j] == " ") return false
        return true
    }

    private fun checkThreeInARow(board: Array<Array<String>>): String? {
        // Rows
        for (i in 0..2) {
            val a = board[i][0]
            if (a != " " && a == board[i][1] && a == board[i][2]) return a
        }
        // Columns
        for (j in 0..2) {
            val a = board[0][j]
            if (a != " " && a == board[1][j] && a == board[2][j]) return a
        }
        // Diagonals
        val center = board[1][1]
        if (center != " " && board[0][0] == center && board[2][2] == center) return center
        if (center != " " && board[0][2] == center && board[2][0] == center) return center

        return null
    }
}
