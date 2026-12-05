package com.zeedatik.nexthelp

import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/** Número máximo de respuestas que se conservan en el dispositivo. */
internal const val MAX_HISTORY = 20

internal data class ChatLine(val question: String, val answer: String, val source: String)

/** Agrega la respuesta más reciente al inicio y conserva solo las últimas [max]. */
internal fun addToHistory(history: List<ChatLine>, line: ChatLine, max: Int = MAX_HISTORY): List<ChatLine> =
    (listOf(line) + history).take(max)

private const val HISTORY_KEY = "history_json"

/** Lee el historial guardado; ante datos dañados devuelve una lista vacía. */
internal fun loadHistory(prefs: SharedPreferences): List<ChatLine> = try {
    val array = JSONArray(prefs.getString(HISTORY_KEY, "[]"))
    (0 until array.length()).mapNotNull { index ->
        val item = array.optJSONObject(index) ?: return@mapNotNull null
        ChatLine(item.optString("q"), item.optString("a"), item.optString("s"))
    }.take(MAX_HISTORY)
} catch (failure: Exception) {
    emptyList()
}

/** Guarda el historial solo en las preferencias privadas de la app; nunca incluye URL ni token. */
internal fun saveHistory(prefs: SharedPreferences, history: List<ChatLine>) {
    val array = JSONArray()
    history.take(MAX_HISTORY).forEach { line ->
        array.put(JSONObject().put("q", line.question).put("a", line.answer).put("s", line.source))
    }
    prefs.edit().putString(HISTORY_KEY, array.toString()).apply()
}

internal fun clearHistory(prefs: SharedPreferences) {
    prefs.edit().remove(HISTORY_KEY).apply()
}
