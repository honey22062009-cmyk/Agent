package com.honey22062009.voiceagent.network

import com.honey22062009.voiceagent.data.AiConnectionSettings
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ChatTurn(val role: String, val content: String)

class CompatibleChatClient {
    fun reply(settings: AiConnectionSettings, conversation: List<ChatTurn>): String {
        require(settings.apiKey.isNotBlank()) { "Add an API key in Settings to enable online AI." }
        require(settings.model.isNotBlank()) { "Enter a model name in Settings." }

        val base = settings.endpoint.trim().trimEnd('/')
        val baseUrl = URL(base)
        require(baseUrl.protocol.equals("https", ignoreCase = true)) {
            "For security, the online AI endpoint must use HTTPS."
        }
        val target = if (base.endsWith("/chat/completions")) base else "$base/chat/completions"

        val messages = JSONArray()
        messages.put(
            JSONObject()
                .put("role", "system")
                .put(
                    "content",
                    "You are VoiceAgent, a helpful personal assistant. Be accurate, clear, and concise. " +
                        "Never claim to have performed device actions. Ask the user to confirm sensitive actions in the app."
                )
        )
        conversation.takeLast(12).forEach { turn ->
            if (turn.role == "user" || turn.role == "assistant") {
                messages.put(
                    JSONObject()
                        .put("role", turn.role)
                        .put("content", turn.content)
                )
            }
        }

        val requestBody = JSONObject()
            .put("model", settings.model)
            .put("messages", messages)
            .put("temperature", 0.7)
            .put("stream", false)
            .toString()

        val connection = (URL(target).openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = 20_000
            readTimeout = 60_000
            doOutput = true
            setRequestProperty("Authorization", "Bearer ${settings.apiKey}")
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }

        try {
            connection.outputStream.use { output ->
                output.write(requestBody.toByteArray(Charsets.UTF_8))
            }
            val status = connection.responseCode
            val responseText = (if (status in 200..299) connection.inputStream else connection.errorStream)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
                .orEmpty()

            if (status !in 200..299) {
                val message = try {
                    JSONObject(responseText).optJSONObject("error")?.optString("message")
                } catch (_: Exception) {
                    null
                }
                throw IllegalStateException(
                    message?.takeIf { it.isNotBlank() }
                        ?: "Online AI request failed (HTTP $status). Check the endpoint, model, and key."
                )
            }

            val root = JSONObject(responseText)
            val content = root.optJSONArray("choices")
                ?.optJSONObject(0)
                ?.optJSONObject("message")
                ?.optString("content")
                ?.trim()
            return content?.takeIf { it.isNotBlank() }
                ?: throw IllegalStateException("The online AI returned an empty response.")
        } finally {
            connection.disconnect()
        }
    }
}
