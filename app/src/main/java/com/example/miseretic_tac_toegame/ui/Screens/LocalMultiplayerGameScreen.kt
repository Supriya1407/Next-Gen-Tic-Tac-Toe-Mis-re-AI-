@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.miseretic_tac_toegame.ui.Screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.miseretic_tac_toegame.data.HistoryStore
import kotlinx.coroutines.launch
//defines multiple player options for playing on the same device
@Composable
fun LocalMultiplayerGameScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var savedThisMatch by remember { mutableStateOf(false) }

    var board by remember { mutableStateOf(List(9) { " " }) }
    var turn by remember { mutableStateOf(0) }                 // 0 = X, 1 = O, 2 = X, ...
    var winner by remember { mutableStateOf<String?>(null) }
    var draw by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Misère Tic-tac-toe - Local") },
                navigationIcon = {
                    IconButton(onClick = { onBackClick() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = when {
                    winner != null -> "Winner: $winner"
                    draw -> "Draw!"
                    else -> "Turn: " + if (turn % 2 == 0) "X" else "O"
                },
                fontSize = 18.sp
            )

            Column(
                Modifier
                    .width(IntrinsicSize.Min)
                    .background(Color(0xFFFAFAFA), RoundedCornerShape(12.dp))
                    .padding(12.dp)
            ) {
                for (r in 0 until 3) {
                    Row {
                        for (c in 0 until 3) {
                            val index = r * 3 + c
                            Box(
                                modifier = Modifier
                                    .size(88.dp)
                                    .border(1.dp, Color.Gray)
                                    .clickable(
                                        enabled = winner == null && !draw && board[index] == " "
                                    ) {
                                        val mark = if (turn % 2 == 0) "X" else "O"
                                        val newBoard = board.toMutableList()
                                        newBoard[index] = mark
                                        board = newBoard

                                        // Misère rule: the player who makes 3-in-a-row LOSES.
                                        if (madeLine(board)) {
                                            winner = if (mark == "X") "O" else "X"
                                            if (!savedThisMatch) {
                                                savedThisMatch = true
                                                coroutineScope.launch {
                                                    HistoryStore.addGame(
                                                        context,
                                                        winner ?: "Unknown",
                                                        "Local"
                                                    )
                                                }
                                            }
                                        } else if (!board.contains(" ")) {
                                            draw = true
                                            if (!savedThisMatch) {
                                                savedThisMatch = true
                                                coroutineScope.launch {
                                                    HistoryStore.addGame(
                                                        context,
                                                        "Draw",
                                                        "Local"
                                                    )
                                                }
                                            }
                                        } else {
                                            turn += 1
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = board[index],
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (board[index] == "X") Color.Red else Color.Blue,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = {
                    board = List(9) { " " }
                    turn = 0
                    winner = null
                    draw = false
                    savedThisMatch = false
                }) { Text("Reset") }
            }
        }
    }
}

private fun madeLine(board: List<String>): Boolean {
    val lines = arrayOf(
        intArrayOf(0,1,2), intArrayOf(3,4,5), intArrayOf(6,7,8),
        intArrayOf(0,3,6), intArrayOf(1,4,7), intArrayOf(2,5,8),
        intArrayOf(0,4,8), intArrayOf(2,4,6)
    )
    return lines.any { (a,b,c) ->
        val s = board[a]; s != " " && s == board[b] && s == board[c]
    }
}