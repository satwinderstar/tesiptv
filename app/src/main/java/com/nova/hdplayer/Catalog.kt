package com.nova.hdplayer

import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Loads Xtream Codes or M3U content. Stream URLs stay on the native side. */
class Catalog(private val acc: JSONObject) {
    val urls = HashMap<String, String>()
    private val server = acc.getString("server")
    private val user = Uri.encode(acc.optString("user"))
    private val pass = Uri.encode(acc.optString("pass"))

    private fun <T> open(url: String, read: (java.io.BufferedReader) -> T): T {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000; c.readTimeout = 60000
        c.setRequestProperty("User-Agent", "NovaHDPlayer/1.0")
        try {
            check(c.responseCode in 200..299) { "Server error ${c.responseCode}" }
            return c.inputStream.bufferedReader().use(read)
        } finally { c.disconnect() }
    }
    private fun api(action: String) =
        open("$server/player_api.php?username=$user&password=$pass&action=$action") { it.readText() }

    fun load(): JSONObject = if (acc.getString("type") == "m3u") m3u() else xtream()

    private fun xtream(): JSONObject {
        val auth = JSONObject(api("")).optJSONObject("user_info")
        check(auth != null && auth.optString("auth") != "0") { "Username ਜਾਂ password ਗਲਤ ਹੈ" }
        return JSONObject()
            .put("live", section("get_live_categories", "get_live_streams", "live"))
            .put("movies", section("get_vod_categories", "get_vod_streams", "movie"))
            .put("series", section("get_series_categories", "get_series", "series"))
    }

    private fun section(catAction: String, listAction: String, kind: String): JSONObject {
        val cats = JSONArray(); val items = JSONArray()
        val c = JSONArray(api(catAction))
        for (i in 0 until c.length()) c.getJSONObject(i).let {
            cats.put(JSONObject().put("id", it.optString("category_id")).put("name", it.optString("category_name")))
        }
        val l = JSONArray(api(listAction))
        for (i in 0 until l.length()) {
            val o = l.getJSONObject(i)
            val sid = o.optString(if (kind == "series") "series_id" else "stream_id")
            val id = "$kind:$sid"
            if (kind == "live") urls[id] = "$server/live/$user/$pass/$sid.m3u8"
            if (kind == "movie") urls[id] = "$server/movie/$user/$pass/$sid.${o.optString("container_extension", "mp4")}"
            items.put(JSONObject().put("id", id).put("name", o.optString("name")).put("cat", o.optString("category_id"))
                .put("series", kind == "series"))
        }
        return JSONObject().put("categories", cats).put("items", items)
    }

    fun episodes(seriesId: String): JSONArray {
        val out = JSONArray()
        val seasons = JSONObject(api("get_series_info&series_id=${Uri.encode(seriesId)}")).optJSONObject("episodes") ?: return out
        for (s in seasons.keys().asSequence().sortedBy { it.toIntOrNull() ?: 0 }) {
            val eps = seasons.getJSONArray(s)
            for (i in 0 until eps.length()) {
                val e = eps.getJSONObject(i)
                val id = "episode:" + e.getString("id")
                urls[id] = "$server/series/$user/$pass/${e.getString("id")}.${e.optString("container_extension", "mp4")}"
                out.put(JSONObject().put("id", id).put("name", "S$s · " + e.optString("title")))
            }
        }
        return out
    }

    private fun m3u(): JSONObject = open(server) { reader ->
        val names = listOf("live", "movies", "series")
        val items = names.associateWith { JSONArray() }
        val cats = names.associateWith { LinkedHashSet<String>() }
        var name = ""; var group = "Other"; var n = 0
        reader.forEachLine { raw ->
            val line = raw.trim()
            if (line.startsWith("#EXTINF")) {
                name = line.substringAfterLast("\",", line.substringAfter(",")).trim()
                group = Regex("group-title=\"([^\"]*)\"").find(line)?.groupValues?.get(1)?.ifBlank { null } ?: "Other"
            } else if (line.startsWith("http") && name.isNotEmpty()) {
                val tab = when { "/movie/" in line -> "movies"; "/series/" in line -> "series"; else -> "live" }
                val id = "m3u:" + line.hashCode() + ":" + name.hashCode()
                urls[id] = line; n++
                items.getValue(tab).put(JSONObject().put("id", id).put("name", name).put("cat", group))
                cats.getValue(tab).add(group); name = ""
            }
        }
        check(n > 0) { "ਪਲੇਲਿਸਟ ਵਿੱਚ ਕੋਈ ਚੈਨਲ ਨਹੀਂ ਮਿਲਿਆ" }
        JSONObject().also { root ->
            names.forEach { t ->
                root.put(t, JSONObject().put("items", items[t])
                    .put("categories", JSONArray(cats.getValue(t).map { JSONObject().put("id", it).put("name", it) })))
            }
        }
    }
}
