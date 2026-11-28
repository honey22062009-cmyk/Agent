package com.honey22062009.voiceagent.assistant

import java.text.DateFormat
import java.util.Date
import java.util.Locale

object OfflineAssistant {
    fun reply(input: String): String {
        val message = input.trim()
        val normalized = message.lowercase(Locale.getDefault())

        if (message.isBlank()) return "Type or say something and I'll help."
        if (Regex("^(hi|hello|hey|good morning|good afternoon|good evening)[.! ]*$").matches(normalized)) {
            return "Hello. I'm ready. Basic help works locally, even without an internet connection."
        }
        if (normalized.contains("your name") || normalized == "who are you") {
            return "I'm VoiceAgent, your hybrid personal assistant. Offline basics run on this device; online AI can be connected in Settings."
        }
        if (normalized.contains("what time") || normalized == "time" || normalized.contains("current time")) {
            val time = DateFormat.getTimeInstance(DateFormat.SHORT, Locale.getDefault()).format(Date())
            return "The current time is $time."
        }
        if (normalized.contains("today's date") || normalized == "date" || normalized.contains("what date") || normalized.contains("which day")) {
            val date = DateFormat.getDateInstance(DateFormat.FULL, Locale.getDefault()).format(Date())
            return "Today is $date."
        }
        if (
            normalized.contains("what can you do") ||
            normalized == "help" ||
            normalized.contains("your features")
        ) {
            return "I can open installed apps by name, open Wi-Fi/Bluetooth/display/volume settings, set media volume, adjust screen brightness after you grant Android's special permission, search Google Play for apps, and prepare an uninstall request that needs your confirmation twice. Offline I can also answer greetings, time/date, and basic arithmetic. Open Settings to connect Hybrid AI for broader conversations."
        }

        val arithmetic = Regex("^(-?\\d+(?:\\.\\d+)?)\\s*([+*/-])\\s*(-?\\d+(?:\\.\\d+)?)$")
            .matchEntire(message)
        if (arithmetic != null) {
            val first = arithmetic.groupValues[1].toDoubleOrNull()
            val operator = arithmetic.groupValues[2]
            val second = arithmetic.groupValues[3].toDoubleOrNull()
            if (first != null && second != null) {
                val result = when (operator) {
                    "+" -> first + second
                    "-" -> first - second
                    "*" -> first * second
                    "/" -> if (second == 0.0) null else first / second
                    else -> null
                }
                return when {
                    operator == "/" && second == 0.0 -> "Division by zero is undefined."
                    result != null -> "The answer is ${formatNumber(result)}."
                    else -> "I couldn't calculate that."
                }
            }
        }

        return "I'm in offline mode, so my knowledge is limited. I can still handle the time, date, simple arithmetic, and basic commands. Switch to Hybrid and configure an online AI connection for open-ended questions."
    }

    private fun formatNumber(number: Double): String {
        return if (number % 1.0 == 0.0) number.toLong().toString() else number.toString()
    }
}
