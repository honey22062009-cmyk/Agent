package com.honey22062009.voiceagent.data

import android.content.Context
import android.util.Base64
import com.honey22062009.voiceagent.security.AndroidKeyStoreCipher

data class AiConnectionSettings(
    val endpoint: String = "https://api.openai.com/v1",
    val model: String = "gpt-4o-mini",
    val apiKey: String = ""
)

class AiSettingsStore(context: Context) {
    private val preferences = context.applicationContext.getSharedPreferences(
        "voice_agent_connection",
        Context.MODE_PRIVATE
    )
    private val cipher = AndroidKeyStoreCipher("voice_agent_api_key_v1")

    fun load(): AiConnectionSettings {
        val endpoint = preferences.getString(KEY_ENDPOINT, null)
            ?: AiConnectionSettings().endpoint
        val model = preferences.getString(KEY_MODEL, null)
            ?: AiConnectionSettings().model
        val apiKey = decryptSavedKey()
        return AiConnectionSettings(endpoint, model, apiKey)
    }

    fun save(settings: AiConnectionSettings) {
        val editor = preferences.edit()
            .putString(KEY_ENDPOINT, settings.endpoint.trim())
            .putString(KEY_MODEL, settings.model.trim())
        if (settings.apiKey.isBlank()) {
            editor.remove(KEY_KEY_IV).remove(KEY_KEY_DATA)
        } else {
            val encrypted = cipher.encrypt(settings.apiKey.trim().toByteArray(Charsets.UTF_8))
            editor.putString(KEY_KEY_IV, Base64.encodeToString(encrypted.iv, Base64.NO_WRAP))
            editor.putString(KEY_KEY_DATA, Base64.encodeToString(encrypted.ciphertext, Base64.NO_WRAP))
        }
        editor.apply()
    }

    private fun decryptSavedKey(): String {
        return try {
            val ivText = preferences.getString(KEY_KEY_IV, null) ?: return ""
            val dataText = preferences.getString(KEY_KEY_DATA, null) ?: return ""
            val payload = AndroidKeyStoreCipher.EncryptedPayload(
                iv = Base64.decode(ivText, Base64.NO_WRAP),
                ciphertext = Base64.decode(dataText, Base64.NO_WRAP)
            )
            cipher.decrypt(payload).toString(Charsets.UTF_8)
        } catch (_: Exception) {
            ""
        }
    }

    private companion object {
        const val KEY_ENDPOINT = "endpoint"
        const val KEY_MODEL = "model"
        const val KEY_KEY_IV = "api_key_iv"
        const val KEY_KEY_DATA = "api_key_data"
    }
}
