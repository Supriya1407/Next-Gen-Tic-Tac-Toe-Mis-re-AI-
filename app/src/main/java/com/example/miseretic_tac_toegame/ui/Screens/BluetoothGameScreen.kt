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
import androidx.navigation.NavHostController
import com.example.miseretic_tac_toegame.ble.BluetoothController
import com.example.miseretic_tac_toegame.ble.GameJson
import com.example.miseretic_tac_toegame.data.HistoryStore
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun BluetoothGameScreen(onBackClick: () -> Unit) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var savedThisMatch by remember { mutableStateOf(false) }

    var board by remember { mutableStateOf(List(9) { " " }) }
    var turn by remember { mutableStateOf(0) }
    var winner by remember { mutableStateOf<String?>(null) }
    var draw by remember { mutableStateOf(false) }

    var showWhoFirst by remember { mutableStateOf(true) }
    var iAmX by remember { mutableStateOf<Boolean?>(null) }

    val isMyTurn by derivedStateOf {
        iAmX != null && (
                (turn % 2 == 0 && iAmX == true) ||
                        (turn % 2 == 1 && iAmX == false)
                )
    }

    // Listen for incoming messages from the other device
    LaunchedEffect(Unit) {
        BluetoothController.inboundJson.collect { msg: JSONObject ->
            when (msg.optString("type")) {
                "whoFirst" -> {
                    val remoteIsFirst = msg.optBoolean("meFirst")
                    iAmX = !remoteIsFirst
                    showWhoFirst = false
                }

                "gameUpdate" -> {
                    val gs = msg.getJSONObject("gameState")
                    board = GameJson.parseBoard(msg).flatten()
                    turn = gs.getInt("turn")
                    winner = gs.optString("winner").takeIf { it != "null" && it.isNotEmpty() }
                    draw = gs.getBoolean("draw")

                    if (gs.optBoolean("reset", false)) {
                        iAmX = null
                        showWhoFirst = true
                        savedThisMatch = false
                    }

                    // Save result if remote player’s action ends the game
                    if (!savedThisMatch && (winner != null || draw)) {
                        savedThisMatch = true
                        coroutineScope.launch {
                            val result = winner ?: if (draw) "Draw" else "Unknown"
                            HistoryStore.addGame(context, result, "Bluetooth")
                        }
                    }
                }
            }
        }
    }

    fun sendFullState(resetFlag: Boolean = false) {
        val arr = Array(3) { r -> Array(3) { c -> board[r * 3 + c] } }
        BluetoothController.send(GameJson.gameUpdate(arr, turn, winner, draw, reset = resetFlag))
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Misère Tic-tac-toe - Multiplayer") },
                navigationIcon = {
                    IconButton(onClick = {
                        BluetoothController.stopAll()
                        onBackClick()
                    }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") }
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
            if (showWhoFirst) {
                ElevatedCard {
                    Column(
                        Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Who goes first?", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = {
                                iAmX = true
                                showWhoFirst = false
                                BluetoothController.send(GameJson.whoGoesFirst(me = true))
                            }) { Text("ME (X)") }

                            Button(onClick = {
                                iAmX = false
                                showWhoFirst = false
                                BluetoothController.send(GameJson.whoGoesFirst(me = false))
                            }) { Text("OPPONENT (X)") }
                        }
                    }
                }
            }

            Text(
                when {
                    winner != null -> "Winner: $winner"
                    draw -> "Draw!"
                    iAmX == null -> "Decide who goes first…"
                    isMyTurn -> "Your turn (${if (iAmX == true) "X" else "O"})"
                    else -> "Opponent's turn"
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
                                        enabled = winner == null &&
                                                !draw &&
                                                (iAmX != null) &&
                                                isMyTurn &&
                                                board[index] == " "
                                    ) {
                                        val mySymbol = if (iAmX == true) "X" else "O"
                                        val newBoard = board.toMutableList()
                                        newBoard[index] = mySymbol
                                        board = newBoard

                                        if (madeLine(board)) {
                                            winner = if (mySymbol == "X") "O" else "X"
                                            if (!savedThisMatch) {
                                                savedThisMatch = true
                                                coroutineScope.launch {
                                                    HistoryStore.addGame(
                                                        context,
                                                        winner ?: "Unknown",
                                                        "Bluetooth"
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
                                                        "Bluetooth"
                                                    )
                                                }
                                            }
                                        } else {
                                            turn += 1
                                        }

                                        sendFullState(resetFlag = false)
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
                    iAmX = null
                    showWhoFirst = true
                    savedThisMatch = false
                    sendFullState(resetFlag = true)
                }) { Text("Reset") }
            }
        }
    }
}

private fun madeLine(board: List<String>): Boolean {
    val lines = arrayOf(
        intArrayOf(0, 1, 2), intArrayOf(3, 4, 5), intArrayOf(6, 7, 8),
        intArrayOf(0, 3, 6), intArrayOf(1, 4, 7), intArrayOf(2, 5, 8),
        intArrayOf(0, 4, 8), intArrayOf(2, 4, 6)
    )
    for (triplet in lines) {
        val a = triplet[0]; val b = triplet[1]; val c = triplet[2]
        val s = board[a]
        if (s != " " && s == board[b] && s == board[c]) return true
    }
    return false
}