package com.example.miseretic_tac_toegame.ui.Screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.miseretic_tac_toegame.AIEngine
import com.example.miseretic_tac_toegame.data.HistoryStore
import kotlinx.coroutines.launch

// Board representation: 3x3 char array; ' ' empty, 'X' human, 'O' ai
private typealias Board = Array<CharArray>

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiGameScreen(navController: NavHostController, difficulty: String) {
    val aiEngine = remember { AIEngine() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var currentDifficulty by remember { mutableStateOf(difficulty) }
    var board by remember { mutableStateOf(newEmptyBoard()) }
    var isHumanTurn by remember { mutableStateOf(true) } // human plays first (X)
    var statusMessage by remember { mutableStateOf("Your turn (X)") }
    var gameOver by remember { mutableStateOf(false) }
    var winnerMessage by remember { mutableStateOf<String?>(null) }
    var isWaitingForAi by remember { mutableStateOf(false) }

    fun hasThreeInRow(b: Board): Boolean {
        for (r in 0..2) if (b[r][0] != ' ' && b[r][0] == b[r][1] && b[r][1] == b[r][2]) return true
        for (c in 0..2) if (b[0][c] != ' ' && b[0][c] == b[1][c] && b[1][c] == b[2][c]) return true
        if (b[0][0] != ' ' && b[0][0] == b[1][1] && b[1][1] == b[2][2]) return true
        if (b[0][2] != ' ' && b[0][2] == b[1][1] && b[1][1] == b[2][0]) return true
        return false
    }

    fun isBoardFull(b: Board) = b.all { row -> row.all { it != ' ' } }

    fun onHumanMove(r: Int, c: Int) {
        if (gameOver || !isHumanTurn || board[r][c] != ' ') return

        // Place X
        val newBoard = copyBoard(board)
        newBoard[r][c] = 'X'
        board = newBoard
        isHumanTurn = false

        // Human formed 3 -> loses (Misère rule)
        if (hasThreeInRow(board)) {
            gameOver = true
            winnerMessage = "You formed three — you lose."
            statusMessage = "Game over"
            // Persist: AI wins
            coroutineScope.launch {
                HistoryStore.addGame(context, winner = "AI", mode = currentDifficulty)
            }
            return
        }

        // Draw after human move
        if (isBoardFull(board)) {
            gameOver = true
            winnerMessage = "Board full — draw"
            statusMessage = "Game over"
            // Persist: Draw
            coroutineScope.launch {
                HistoryStore.addGame(context, winner = "Draw", mode = currentDifficulty)
            }
            return
        }

        // Ask backend AI
        coroutineScope.launch {
            isWaitingForAi = true
            statusMessage = "Thinking..."

            val aiBoard = boardToStringArray(board)
            val difficultyEnum = when (currentDifficulty.lowercase()) {
                "easy" -> AIEngine.Difficulty.EASY
                "medium" -> AIEngine.Difficulty.MEDIUM
                "hard" -> AIEngine.Difficulty.HARD
                else -> AIEngine.Difficulty.MEDIUM
            }
            val aiMove = aiEngine.getBestMove(aiBoard, difficultyEnum)

            if (aiMove != null) {
                val (ar, ac) = aiMove
                val b2 = copyBoard(board)
                b2[ar][ac] = 'O'
                board = b2
            }
            isWaitingForAi = false
            isHumanTurn = true

            // AI formed 3 -> AI loses -> Human wins
            if (hasThreeInRow(board)) {
                gameOver = true
                winnerMessage = "AI formed three — you win!"
                statusMessage = "Game over"
                // Persist: Human wins
                HistoryStore.addGame(context, winner = "Human", mode = currentDifficulty)
                return@launch
            }

            // Draw after AI move
            if (isBoardFull(board)) {
                gameOver = true
                winnerMessage = "Board full — draw"
                statusMessage = "Game over"
                // Persist: Draw
                HistoryStore.addGame(context, winner = "Draw", mode = currentDifficulty)
                return@launch
            }

            statusMessage = "Your turn (X)"
        }
    }

    fun resetGame() {
        board = newEmptyBoard()
        isHumanTurn = true
        gameOver = false
        statusMessage = "Your turn (X)"
        winnerMessage = null
        isWaitingForAi = false
    }

    // ===== UI =====
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Difficulty:", style = MaterialTheme.typography.bodyLarge, color = Color.Black)
            Spacer(modifier = Modifier.width(12.dp))
            val modes = listOf("Easy", "Medium", "Hard")
            Row {
                modes.forEach { mode ->
                    val selected = currentDifficulty.equals(mode, ignoreCase = true)
                    FilterChip(
                        selected = selected,
                        onClick = { currentDifficulty = mode },
                        label = { Text(mode) },
                        modifier = Modifier.padding(end = 8.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = if (selected) Color(0xFF4B6CB7) else Color(0xFFF0E0C8),
                            labelColor = if (selected) Color.White else Color.DarkGray
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "X = You (white)  |  O = AI (black)",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (isWaitingForAi) {
                CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text("Current: $statusMessage", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .aspectRatio(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(brush = Brush.linearGradient(colors = listOf(Color(0xFFC9A66B), Color(0xFF8B5A2B))))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                for (r in 0..2) {
                    Row {
                        for (c in 0..2) {
                            BoardCell(
                                symbol = board[r][c],
                                onClick = { onHumanMove(r, c) },
                                enabled = (!gameOver && !isWaitingForAi && board[r][c] == ' ')
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { navController.popBackStack() }) { Text("Back") }
                OutlinedButton(onClick = { resetGame() }) { Text("Reset") }
                Spacer(modifier = Modifier.weight(1f))
                if (gameOver) Text(winnerMessage ?: "", fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Note: Pressing Back will exit this match and reset the game state.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

/** single board cell */
@Composable
private fun BoardCell(symbol: Char, onClick: () -> Unit, enabled: Boolean) {
    val display = when (symbol) { 'X' -> "X"; 'O' -> "O"; else -> "" }
    val emptyCellColor = Color(0xFFE5C59E)
    val highlightXColor = Color(0xFFC9A66B)
    val highlightOColor = Color(0xFF8B5A2B)
    val borderColor = Color(0xFF5C4033)

    val bg = when (symbol) {
        'X' -> highlightXColor.copy(alpha = 0.92f)
        'O' -> highlightOColor.copy(alpha = 0.92f)
        else -> emptyCellColor
    }
    val textColor = when (symbol) {
        'X' -> Color(0xFFFAFAFA)
        'O' -> Color(0xFF101010)
        else -> Color.Transparent
    }

    Card(
        modifier = Modifier.size(100.dp).padding(6.dp).clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, borderColor),
        colors = CardDefaults.cardColors(containerColor = bg),
        elevation = CardDefaults.cardElevation(defaultElevation = if (symbol == ' ') 2.dp else 8.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
            if (symbol != ' ') {
                Text(
                    text = display,
                    color = textColor,
                    style = TextStyle(
                        fontSize = 46.sp,
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(
                            color = if (symbol == 'X') Color.Black.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f),
                            blurRadius = 6f
                        )
                    )
                )
            }
        }
    }
}

private fun newEmptyBoard(): Board = Array(3) { CharArray(3) { ' ' } }
private fun copyBoard(b: Board): Board = Array(3) { r -> CharArray(3) { c -> b[r][c] } }
private fun boardToStringArray(board: Board): Array<Array<String>> =
    Array(3) { r -> Array(3) { c -> board[r][c].toString().ifBlank { " " } } }
