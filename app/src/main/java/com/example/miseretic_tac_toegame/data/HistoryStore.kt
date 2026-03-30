package com.example.miseretic_tac_toegame.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object HistoryStore {
    private const val PREFS = "game_history_prefs"
    private const val KEY = "history"
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")


    suspend fun addGame(context: Context, winner: String, mode: String) {
        withContext(Dispatchers.IO) {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val existingJson = prefs.getString(KEY, "[]")
            val arr = JSONArray(existingJson)

            val now = Instant.now().atZone(ZoneId.systemDefault()).format(formatter)

            arr.put(
                JSONObject().apply {
                    put("dateTime", now)
                    put("winner", winner)
                    put("difficulty", mode) // kept as "difficulty" to match HistoryScreen
                }
            )

            prefs.edit().putString(KEY, arr.toString()).apply()
        }
    }
    fun clear(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY).apply()
    }
}
