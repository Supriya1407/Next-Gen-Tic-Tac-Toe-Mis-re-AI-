package com.example.miseretic_tac_toegame

data class GameState(

    val board: Array<Array<String>> = Array(3) { Array(3) { " " } },

    var turn: Int = 0,

    var winner: String? = null,

    var isDraw: Boolean = false,

    var isGameOver: Boolean = false
) {
    fun copyBoard(): Array<Array<String>> {
        val newBoard = Array(3) { Array(3) { " " } }
        for (i in 0..2) {
            for (j in 0..2) {
                newBoard[i][j] = board[i][j]
            }
        }
        return newBoard
    }

    fun checkThreeInARow(): String? {

        for (i in 0..2) {
            val a = board[i][0]
            if (a != " " && a == board[i][1] && a == board[i][2]) return a
        }

        for (j in 0..2) {
            val a = board[0][j]
            if (a != " " && a == board[1][j] && a == board[2][j]) return a
        }

        val center = board[1][1]
        if (center != " " && board[0][0] == center && board[2][2] == center) return center
        if (center != " " && board[0][2] == center && board[2][0] == center) return center

        return null
    }

    fun updateGameOverStatus() {

        if (isGameOver) return
        val loser = checkThreeInARow()
        if (loser != null) {

            winner = if (loser == "X") "O" else "X"
            isDraw = false
            isGameOver = true
            return
        }

        val full = board.all { row -> row.all { it != " " } }
        if (full) {
            isDraw = true
            isGameOver = true

        }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GameState) return false

        if (turn != other.turn) return false
        if (isDraw != other.isDraw) return false
        if (isGameOver != other.isGameOver) return false
        if (winner != other.winner) return false
        if (!board.contentDeepEquals(other.board)) return false

        return true
    }

    override fun hashCode(): Int {
        var result = turn
        result = 31 * result + isDraw.hashCode()
        result = 31 * result + isGameOver.hashCode()
        result = 31 * result + (winner?.hashCode() ?: 0)
        result = 31 * result + board.contentDeepHashCode()
        return result
    }

    override fun toString(): String {
        val boardStr = board.joinToString(separator = "\n") { row ->
            row.joinToString(" | ")
        }
        return "GameState(turn=$turn, isDraw=$isDraw, isGameOver=$isGameOver, winner=$winner)\n$boardStr"
    }
}
