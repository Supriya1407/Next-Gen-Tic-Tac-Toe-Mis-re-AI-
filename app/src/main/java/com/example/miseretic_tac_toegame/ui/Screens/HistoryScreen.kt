package com.example.miseretic_tac_toegame.ui.Screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.miseretic_tac_toegame.data.HistoryStore
import org.json.JSONArray
import java.text.SimpleDateFormat
import java.util.*
//Stores game history in application
data class GameRecord(
    val dateTime: String,
    val winner: String,
    val difficulty: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(navController: NavHostController) {
    val context = LocalContext.current
    var records by remember { mutableStateOf(loadRecords(context)) }
//Game history screen
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Game History",
            style = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Date / Time", modifier = Modifier.weight(0.5f), fontWeight = FontWeight.SemiBold)
            Text("Winner", modifier = Modifier.weight(0.2f), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Text("Mode", modifier = Modifier.weight(0.3f), fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
        }

        Divider(Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            if (records.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                        Text("No games played yet.", color = Color.Gray)
                    }
                }
            } else {
                items(records) { item -> GameRow(item) }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Button(onClick = { navController.popBackStack() }) { Text("Back") }
            OutlinedButton(onClick = {
                HistoryStore.clear(context)
                records = emptyList()
            }) { Text("Clear History") }
        }
    }
}

@Composable
private fun GameRow(item: GameRecord) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(0.5f)) {
                Text(text = item.dateTime, style = MaterialTheme.typography.bodyMedium)
            }
            Box(modifier = Modifier.weight(0.2f), contentAlignment = Alignment.Center) {
                Text(text = item.winner, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
            }
            Box(modifier = Modifier.weight(0.3f), contentAlignment = Alignment.CenterEnd) {
                DifficultyChip(text = item.difficulty)
            }
        }
    }
}

@Composable
private fun DifficultyChip(text: String) {
    val colors = when (text.lowercase()) {
        "hard" -> BadgeColors(bg = Color(0xFFE57373), text = Color.Black)
        "medium" -> BadgeColors(bg = Color(0xFFFFF176), text = Color.Black)
        "easy" -> BadgeColors(bg = Color(0xFF81C784), text = Color.Black)
        "local" -> BadgeColors(bg = Color(0xFF64B5F6), text = Color.Black)
        else -> BadgeColors(
            bg = MaterialTheme.colorScheme.surfaceVariant,
            text = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    Surface(
        color = colors.bg,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.wrapContentWidth().height(30.dp)
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
            Text(text = text, color = colors.text, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

private data class BadgeColors(val bg: Color, val text: Color)

/** Reads from the same SharedPreferences used by HistoryStore. */
private fun loadRecords(context: Context): List<GameRecord> {
    val prefs = context.getSharedPreferences("game_history_prefs", Context.MODE_PRIVATE)
    val json = prefs.getString("history", "[]") ?: "[]"
    return try {
        val arr = JSONArray(json)

        val list = mutableListOf<GameRecord>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            list.add(
                GameRecord(
                    dateTime = o.optString("dateTime"),
                    winner = o.optString("winner"),
                    difficulty = o.optString("difficulty")
                )
            )
        }
        list.reversed()
    } catch (_: Exception) {
        emptyList()
    }
}
