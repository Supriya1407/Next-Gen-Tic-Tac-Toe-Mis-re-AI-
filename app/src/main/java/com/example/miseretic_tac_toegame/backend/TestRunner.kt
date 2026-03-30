package com.example.miseretic_tac_toegame

fun main() {
    val ai = AIEngine()
    val controller = GameController(ai)

    println("=== Starting Misere Tic-Tac-Toe backend test ===")

    controller.resetGame()
    prettyPrintBoard(controller.getGameState().board)


    val difficulty = AIEngine.Difficulty.MEDIUM

    while (!controller.getGameState().isGameOver) {

        val state = controller.getGameState()
        val humanSymbol = "X"
        if (state.turn % 2 == 0) {

            val move = state.board.indices.flatMap { i ->
                state.board[i].indices.map { j -> Pair(i, j) }
            }.firstOrNull { (r, c) -> state.board[r][c] == " " }

            if (move != null) {
                controller.makeMove(move.first, move.second)
                println("After X moves (${move.first},${move.second}):")
                prettyPrintBoard(controller.getGameState().board)
            }
        }

        if (controller.getGameState().isGameOver) break


        val aiMove = controller.requestAIMove(difficulty)
        println("AI plays at: $aiMove")
        prettyPrintBoard(controller.getGameState().board)
    }

    val final = controller.getGameState()
    println("Final Turn: ${final.turn}")
    println("Winner: ${final.winner}")
    println("Draw: ${final.isDraw}")
    println("Game Over: ${final.isGameOver}")
}

fun prettyPrintBoard(board: Array<Array<String>>) {
    for (i in 0..2) {
        println(board[i].joinToString(" | ") { if (it == " ") "_" else it })
    }
    println()
}
