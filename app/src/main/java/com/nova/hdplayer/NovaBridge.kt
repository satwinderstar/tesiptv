package com.nova.hdplayer

import android.content.Intent
import android.webkit.JavascriptInterface
import android.webkit.WebView
import org.json.JSONArray
import org.json.JSONObject
import kotlin.concurrent.thread

class NovaBridge(private val activity: MainActivity, private val web: WebView) {
    private val accounts = AccountManager(activity)
    @Volatile private var catalog: Catalog? = null
    @Volatile private var data = "{}"
    @Volatile private var request = 0

    /** Never returns passwords or M3U links to the page. */
    @JavascriptInterface fun getAccounts(): String = JSONArray(accounts.all().map {
        JSONObject().put("id", it.getString("id")).put("name", it.getString("name"))
            .put("type", it.getString("type")).put("user", it.optString("user"))
            .put("host", android.net.Uri.parse(it.getString("server")).host ?: "")
    }).toString()

    @JavascriptInterface fun saveAccount(json: String): String = try {
        JSONObject().put("id", accounts.save(JSONObject(json))).toString()
    } catch (e: Exception) { JSONObject().put("error", e.message).toString() }

    @JavascriptInterface fun deleteAccount(id: String) = accounts.delete(id)

    @JavascriptInterface fun load(id: String) {
        val mine = ++request
        catalog = null; data = "{}"
        thread {
            var error = ""
            try {
                val c = Catalog(accounts.get(id) ?: error("ਖਾਤਾ ਨਹੀਂ ਮਿਲਿਆ"))
                val result = c.load().toString()
                if (mine == request) { catalog = c; data = result }
            } catch (e: Exception) { error = safe(e) }
            if (mine == request) js("onLoaded(${JSONObject.quote(error)})")
        }
    }
    @JavascriptInterface fun getCatalog() = data

    @JavascriptInterface fun loadEpisodes(seriesId: String) {
        val c = catalog ?: return
        thread {
            val list = try { c.episodes(seriesId.removePrefix("series:")).toString() } catch (e: Exception) { "[]" }
            if (c === catalog) js("onEpisodes($list)")
        }
    }

    @JavascriptInterface fun openPlayer(id: String, title: String) {
        val url = catalog?.urls?.get(id) ?: return
        activity.startActivity(Intent(activity, PlayerActivity::class.java).putExtra("url", url).putExtra("title", title))
    }

    // Exception text can contain the URL with credentials, so it is not shown.
    private fun safe(e: Exception) = if (e is IllegalStateException) e.message ?: "Error" else "ਲੋਡ ਨਹੀਂ ਹੋਇਆ। URL ਅਤੇ internet ਜਾਂਚੋ"
    private fun js(code: String) = web.post { web.evaluateJavascript(code, null) }
}
