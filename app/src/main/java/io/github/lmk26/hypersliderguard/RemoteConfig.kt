package io.github.lmk26.hypersliderguard

import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

// 读取 GitHub 仓库中的远程配置（config.json）
object RemoteConfig {
    private const val CONFIG_URL =
        "https://raw.githubusercontent.com/lmk26/HyperVolumeDeck/HEAD/config.json"
    private val mainHandler = Handler(Looper.getMainLooper())

    fun fetchFeedbackUrl(callback: (url: String?, error: String?) -> Unit) {
        val thread = Thread({
            var feedbackUrl: String? = null
            var error: String? = null
            try {
                val connection = URL(CONFIG_URL).openConnection() as HttpURLConnection
                connection.connectTimeout = 10_000
                connection.readTimeout = 15_000
                connection.requestMethod = "GET"
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "HyperSliderGuard")
                try {
                    val code = connection.responseCode
                    if (code !in 200..299) {
                        throw IllegalStateException("HTTP $code")
                    }
                    val body = StringBuilder()
                    BufferedReader(
                        InputStreamReader(connection.inputStream, StandardCharsets.UTF_8)
                    ).use { reader ->
                        while (true) {
                            val line = reader.readLine() ?: break
                            body.append(line)
                        }
                    }
                    val json = JSONObject(body.toString())
                    val value = json.optString("feedbackUrl", "").trim()
                    if (!isHttpUrl(value)) {
                        throw IllegalStateException("Invalid feedbackUrl")
                    }
                    feedbackUrl = value
                } finally {
                    connection.disconnect()
                }
            } catch (throwable: Throwable) {
                error = throwable.message ?: throwable.javaClass.simpleName
            }
            val result = feedbackUrl
            val failure = error
            mainHandler.post { callback(result, failure) }
        }, "HyperSliderGuard-config")
        thread.isDaemon = true
        thread.start()
    }

    private fun isHttpUrl(value: String): Boolean {
        return value.startsWith("https://") || value.startsWith("http://")
    }
}