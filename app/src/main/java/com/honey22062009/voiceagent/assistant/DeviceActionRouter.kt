package com.honey22062009.voiceagent.assistant

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.net.Uri
import android.provider.Settings
import java.util.Locale
import kotlin.math.roundToInt

data class UninstallRequest(
    val packageName: String,
    val appLabel: String
)

sealed interface DeviceActionResult {
    data object NotHandled : DeviceActionResult
    data class Completed(val message: String) : DeviceActionResult
    data class RequiresConfirmation(val uninstall: UninstallRequest) : DeviceActionResult
}

/**
 * Local, deterministic Android action layer.
 *
 * Actions are intentionally limited to public Android intents and reversible
 * settings. App removal is proposed to the user first and then delegated to
 * Android's own uninstall confirmation screen.
 */
class DeviceActionRouter(private val context: Context) {

    fun handle(rawCommand: String): DeviceActionResult {
        val command = rawCommand.trim()
        if (command.isBlank()) return DeviceActionResult.NotHandled
        val normalized = command.lowercase(Locale.ROOT)

        uninstallPattern.matchEntire(normalized)?.let { match ->
            val requestedName = command.substring(match.groups[1]!!.range).trim()
            return proposeUninstall(requestedName)
        }

        installPattern.matchEntire(normalized)?.let { match ->
            val requestedName = command.substring(match.groups[1]!!.range).trim()
            return openPlayStoreSearch(requestedName)
        }

        volumePattern.matchEntire(normalized)?.let { match ->
            val percent = match.groupValues[1].toIntOrNull()
                ?: return DeviceActionResult.Completed("Tell me a volume percentage from 0 to 100.")
            return setMediaVolume(percent)
        }

        brightnessPattern.matchEntire(normalized)?.let { match ->
            val percent = match.groupValues[1].toIntOrNull()
                ?: return DeviceActionResult.Completed("Tell me a brightness percentage from 1 to 100.")
            return setScreenBrightness(percent)
        }

        val openTarget = openPattern.matchEntire(normalized)?.groupValues?.get(1)?.trim()
        if (openTarget != null) return openTarget(openTarget)

        return DeviceActionResult.NotHandled
    }

    fun confirmUninstall(request: UninstallRequest): String {
        return try {
            val intent = Intent(
                Intent.ACTION_DELETE,
                Uri.parse("package:${request.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            "Android's uninstall confirmation is open for ${request.appLabel}. The app is not removed unless you approve it on that system screen."
        } catch (error: Exception) {
            "I couldn't open Android's uninstall screen: ${error.message ?: "unknown error"}."
        }
    }

    private fun openTarget(target: String): DeviceActionResult {
        val name = target
            .removePrefix("the ")
            .removePrefix("my ")
            .trim()

        val settingsIntent = settingsIntentFor(name)
        if (settingsIntent != null) {
            return launchSystemIntent(settingsIntent, settingsDescription(name))
        }

        val apps = findLaunchableApps(name)
        if (apps.isEmpty()) {
            return DeviceActionResult.Completed(
                "I couldn't find an installed app called " + name + ". Check its name or install it from the app store first."
            )
        }
        if (apps.size > 1) {
            val choices = apps.take(5).joinToString(", ") { it.label }
            return DeviceActionResult.Completed("I found more than one match: $choices. Tell me the exact app name.")
        }

        val app = apps.first()
        return try {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                ?: return DeviceActionResult.Completed("I found ${app.label}, but Android didn't provide a launch screen for it.")
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            DeviceActionResult.Completed("Opening ${app.label}.")
        } catch (error: Exception) {
            DeviceActionResult.Completed("Android couldn't open ${app.label}: ${error.message ?: "unknown error"}.")
        }
    }

    private fun settingsIntentFor(target: String): Intent? {
        return when (target) {
            "settings", "device settings", "system settings" -> Intent(Settings.ACTION_SETTINGS)
            "wifi", "wi-fi", "internet", "network", "internet settings" ->
                Intent(Settings.Panel.ACTION_WIFI)
            "bluetooth", "bluetooth settings" -> Intent(Settings.ACTION_BLUETOOTH_SETTINGS)
            "display", "screen settings", "display settings" -> Intent(Settings.ACTION_DISPLAY_SETTINGS)
            "sound", "audio settings", "volume settings" -> Intent(Settings.Panel.ACTION_VOLUME)
            "battery", "battery settings" -> Intent(Settings.ACTION_BATTERY_SAVER_SETTINGS)
            "notifications", "notification settings" -> Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            "voiceagent settings", "app permissions", "permissions" ->
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}"))
            else -> null
        }
    }

    private fun settingsDescription(target: String): String = when (target) {
        "wifi", "wi-fi", "internet", "network", "internet settings" ->
            "Opening the Wi-Fi and internet panel. Android requires you to choose the network change there."
        "bluetooth", "bluetooth settings" ->
            "Opening Bluetooth settings. Android keeps Bluetooth changes under your control."
        "display", "screen settings", "display settings" -> "Opening display settings."
        "sound", "audio settings", "volume settings" -> "Opening the system volume panel."
        "battery", "battery settings" -> "Opening battery settings."
        else -> "Opening device settings."
    }

    private fun launchSystemIntent(intent: Intent, message: String): DeviceActionResult {
        return try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            DeviceActionResult.Completed(message)
        } catch (error: Exception) {
            DeviceActionResult.Completed("Android couldn't open that screen: ${error.message ?: "unknown error"}.")
        }
    }

    private data class LaunchableApp(val packageName: String, val label: String)

    private fun findLaunchableApps(requestedName: String): List<LaunchableApp> {
        val launcherIntent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        val visibleApps = context.packageManager.queryIntentActivities(launcherIntent, 0)
            .mapNotNull { resolved ->
                val info = resolved.activityInfo ?: return@mapNotNull null
                if (info.packageName == context.packageName) return@mapNotNull null
                val label = resolved.loadLabel(context.packageManager)?.toString()
                    ?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
                LaunchableApp(info.packageName, label)
            }
            .distinctBy { it.packageName }

        val needle = normalizeName(requestedName)
        if (needle.isBlank()) return emptyList()

        val exact = visibleApps.filter { normalizeName(it.label) == needle }
        if (exact.isNotEmpty()) return exact

        val startsWith = visibleApps.filter { normalizeName(it.label).startsWith(needle) }
        if (startsWith.isNotEmpty()) return startsWith

        return visibleApps.filter {
            normalizeName(it.label).contains(needle) || needle.contains(normalizeName(it.label))
        }
    }

    private fun proposeUninstall(requestedName: String): DeviceActionResult {
        val matches = findLaunchableApps(requestedName)
        if (matches.isEmpty()) {
            return DeviceActionResult.Completed("I couldn't find an installed app called " + requestedName + " to remove.")
        }
        if (matches.size > 1) {
            return DeviceActionResult.Completed(
                "I found multiple matches: ${matches.take(5).joinToString(", ") { it.label }}. Tell me the exact app name."
            )
        }
        return DeviceActionResult.RequiresConfirmation(
            UninstallRequest(matches.first().packageName, matches.first().label)
        )
    }

    private fun openPlayStoreSearch(appName: String): DeviceActionResult {
        if (appName.isBlank()) return DeviceActionResult.Completed("Tell me the name of the app to search for.")
        return try {
            val marketIntent = Intent(
                Intent.ACTION_VIEW,
                Uri.parse("market://search").buildUpon().appendQueryParameter("q", appName)
                    .appendQueryParameter("c", "apps").build()
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            try {
                context.startActivity(marketIntent)
            } catch (_: Exception) {
                val webIntent = Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/search").buildUpon()
                        .appendQueryParameter("q", appName)
                        .appendQueryParameter("c", "apps")
                        .build()
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(webIntent)
            }
            DeviceActionResult.Completed(
                "I opened the Play Store search for " + appName + ". Review the app and confirm installation in Google Play."
            )
        } catch (error: Exception) {
            DeviceActionResult.Completed("I couldn't open the app store: ${error.message ?: "unknown error"}.")
        }
    }

    private fun setMediaVolume(percent: Int): DeviceActionResult {
        if (percent !in 0..100) {
            return DeviceActionResult.Completed("Choose a media volume from 0 to 100 percent.")
        }
        return try {
            val audio = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maximum = audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            val value = (maximum * percent / 100f).roundToInt().coerceIn(0, maximum)
            audio.setStreamVolume(AudioManager.STREAM_MUSIC, value, AudioManager.FLAG_SHOW_UI)
            DeviceActionResult.Completed("Media volume set to $percent percent.")
        } catch (error: Exception) {
            DeviceActionResult.Completed("I couldn't change media volume: ${error.message ?: "unknown error"}.")
        }
    }

    private fun setScreenBrightness(percent: Int): DeviceActionResult {
        if (percent !in 1..100) {
            return DeviceActionResult.Completed("Choose a screen brightness from 1 to 100 percent.")
        }
        return try {
            if (!Settings.System.canWrite(context)) {
                val permissionIntent = Intent(
                    Settings.ACTION_MANAGE_WRITE_SETTINGS,
                    Uri.parse("package:${context.packageName}")
                ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(permissionIntent)
                return DeviceActionResult.Completed(
                    "Android opened the special Modify system settings permission for VoiceAgent. Allow it there, return to VoiceAgent, then repeat the brightness command."
                )
            }
            val value = (255f * percent / 100f).roundToInt().coerceIn(1, 255)
            val updated = Settings.System.putInt(
                context.contentResolver,
                Settings.System.SCREEN_BRIGHTNESS,
                value
            )
            if (updated) DeviceActionResult.Completed("Screen brightness set to $percent percent.")
            else DeviceActionResult.Completed("Android didn't accept the brightness change.")
        } catch (error: Exception) {
            DeviceActionResult.Completed("I couldn't change brightness: ${error.message ?: "unknown error"}.")
        }
    }

    private fun normalizeName(value: String): String =
        value.lowercase(Locale.ROOT).filter { it.isLetterOrDigit() }

    private companion object {
        val openPattern = Regex("^(?:please\\s+)?(?:open|launch|start|switch to)\\s+(.+?)[.!?]*$")
        val installPattern = Regex("^(?:please\\s+)?install\\s+(.+?)[.!?]*$")
        val uninstallPattern = Regex("^(?:please\\s+)?(?:uninstall|remove|delete)\\s+(?:the\\s+)?(.+?)[.!?]*$")
        val volumePattern = Regex("^(?:please\\s+)?(?:set|change)\\s+(?:the\\s+)?volume(?:\\s+to)?\\s+(\\d{1,3})%?$")
        val brightnessPattern = Regex("^(?:please\\s+)?(?:set|change)\\s+(?:the\\s+)?(?:screen\\s+)?brightness(?:\\s+to)?\\s+(\\d{1,3})%?$")
    }
}
