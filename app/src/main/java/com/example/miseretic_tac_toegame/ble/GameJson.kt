package com.example.miseretic_tac_toegame.ble

import org.json.JSONArray
import org.json.JSONObject

object GameJson {
    fun gameUpdate(
        board: Array<Array<String>>,
        turn: Int,
        winner: String? = null,
        draw: Boolean = false,
        reset: Boolean = false
    ): JSONObject {
        val jBoard = JSONArray().apply {
            for (r in 0..2) {
                put(JSONArray().apply {
                    for (c in 0..2) put(board[r][c])
                })
            }
        }
        return JSONObject().apply {
            put("type", "gameUpdate")
            put("gameState", JSONObject().apply {
                put("board", jBoard)
                put("turn", turn)
                put("winner", winner ?: JSONObject.NULL)
                put("draw", draw)
                put("reset", reset)
            })
        }
    }

    fun whoGoesFirst(me: Boolean): JSONObject =
        JSONObject().apply {
            put("type", "whoFirst")
            put("meFirst", me)
        }
    
    fun parseBoard(obj: JSONObject): Array<Array<String>> {
        val arr = obj.getJSONObject("gameState").getJSONArray("board")
        return Array(3) { r -> Array(3) { c -> arr.getJSONArray(r).getString(c) } }
    }
}
