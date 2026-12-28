package com.nova.hdplayer

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Whole account list (including M3U links) is stored encrypted. */
class AccountManager(context: Context) {
    private val store = SecureStorage(context)

    fun all(): List<JSONObject> {
        val a = JSONArray(store.read() ?: "[]")
        return (0 until a.length()).map { a.getJSONObject(it) }
    }
    fun get(id: String) = all().find { it.getString("id") == id }

    /** Blank server/password while editing keeps the old value. */
    @Synchronized fun save(input: JSONObject): String {
        val id = input.optString("id").ifEmpty { "acc" + System.currentTimeMillis() }
        val old = get(id)
        for (k in listOf("server", "pass")) if (input.optString(k).isBlank()) input.put(k, old?.optString(k) ?: "")
        val url = input.getString("server").trim().trimEnd('/')
        require(url.startsWith("http://") || url.startsWith("https://")) { "URL http:// ਜਾਂ https:// ਨਾਲ ਸ਼ੁਰੂ ਹੋਵੇ" }
        if (input.getString("type") == "xtream")
            require(input.optString("user").isNotBlank() && input.optString("pass").isNotBlank()) { "Username ਅਤੇ password ਭਰੋ" }
        input.put("id", id).put("server", url)
        store.write(JSONArray(all().filter { it.getString("id") != id } + input).toString())
        return id
    }
    @Synchronized fun delete(id: String) = store.write(JSONArray(all().filter { it.getString("id") != id }).toString())
}
