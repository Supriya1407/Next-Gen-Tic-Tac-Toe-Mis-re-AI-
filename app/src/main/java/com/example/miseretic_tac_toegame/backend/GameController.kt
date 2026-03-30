package com.example.miseretic_tac_toegame

class GameController(private val aiEngine: AIEngine) {

    private val state = GameState()

    fun getGameState(): GameState = state

    private fun currentPlayerSymbol(): String =
        if (state.turn % 2 == 0) "X" else "O"

    @Synchronized
    fun makeMove(row: Int, col: Int): Boolean {
        if (state.isGameOver) return false
        if (row !in 0..2 || col !in 0..2) return false
        if (state.board[row][col] != " ") return false

        val symbol = currentPlayerSymbol()
        state.board[row][col] = symbol
        state.turn += 1


        state.updateGameOverStatus()

        return true
    }


    @Synchronized
    fun requestAIMove(difficulty: AIEngine.Difficulty): Pair<Int, Int>? {
        if (state.isGameOver) return null
        if (currentPlayerSymbol() != "O") return null

        val boardCopy = state.copyBoard()
        val move = aiEngine.getBestMove(boardCopy, difficulty)
        if (move != null) {
            val (r, c) = move
            val applied = makeMove(r, c)
            return if (applied) Pair(r, c) else null
        }
        return null
    }

    fun resetGame() {
        for (i in 0..2) for (j in 0..2) state.board[i][j] = " "
        state.turn = 0
        state.winner = null
        state.isDraw = false
        state.isGameOver = false
    }
}
