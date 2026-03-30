package com.example.miseretic_tac_toegame

import com.example.miseretic_tac_toegame.backend.AIEngine
import com.example.miseretic_tac_toegame.backend.GameController
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GameLogicTest {

    private lateinit var ai: AIEngine
    private lateinit var controller: GameController

    @Before
    fun setup() {
        ai = AIEngine()
        controller = GameController(ai)
    }

    @Test
    fun `test first move valid`() {
        val result = controller.makeMove(0, 0)
        assertTrue(result)
        val state = controller.getGameState()
        assertEquals("X", state.board[0][0])
    }

    @Test
    fun `test invalid move`() {
        controller.makeMove(0, 0)
        val result = controller.makeMove(0, 0)
        assertFalse(result)
    }

    @Test
    fun `test misere losing condition`() {
        // X makes a line intentionally to lose
        controller.makeMove(0, 0)
        controller.makeMove(1, 0)
        controller.makeMove(0, 1)
        controller.makeMove(1, 1)
        controller.makeMove(0, 2) // X makes line → loses

        val state = controller.getGameState()
        assertTrue(state.isGameOver)
        assertEquals("O", state.winner) // O wins since X lost
    }

    @Test
    fun `test ai returns a move`() {
        controller.makeMove(0, 0) // X
        val move = controller.requestAIMove()
        assertNotNull(move)
    }

    @Test
    fun `test game reset clears board`() {
        controller.makeMove(0, 0)
        controller.resetGame()
        val state = controller.getGameState()
        for (row in state.board) for (cell in row) assertEquals(" ", cell)
        assertEquals(0, state.turn)
    }
}