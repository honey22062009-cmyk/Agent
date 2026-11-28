package com.honey22062009.voiceagent.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.honey22062009.voiceagent.assistant.DeviceActionResult
import com.honey22062009.voiceagent.assistant.DeviceActionRouter
import com.honey22062009.voiceagent.assistant.UninstallRequest
import com.honey22062009.voiceagent.assistant.OfflineAssistant
import com.honey22062009.voiceagent.data.AiConnectionSettings
import com.honey22062009.voiceagent.data.AiSettingsStore
import com.honey22062009.voiceagent.network.ChatTurn
import com.honey22062009.voiceagent.network.CompatibleChatClient
import com.honey22062009.voiceagent.voice.VoiceInputController
import java.util.Locale
import java.util.concurrent.Executors

private val PitchBlack = Color(0xFF050505)
private val SurfaceBlack = Color(0xFF101010)
private val RaisedBlack = Color(0xFF171717)
private val BorderGrey = Color(0xFF292929)
private val White = Color(0xFFF5F5F5)
private val Muted = Color(0xFF969696)
private val Accent = Color(0xFFD8F36A)
private val ErrorRed = Color(0xFFFF8C8C)

private enum class AssistantMode { HYBRID, OFFLINE }

private data class ChatMessage(
    val id: Long = System.nanoTime(),
    val role: String,
    val content: String
)

@Composable
fun VoiceAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            onPrimary = PitchBlack,
            background = PitchBlack,
            onBackground = White,
            surface = SurfaceBlack,
            onSurface = White,
            secondary = Muted
        ),
        content = content
    )
}

@Composable
fun VoiceAgentApp() {
    val context = LocalContext.current
    val settingsStore = remember { AiSettingsStore(context) }
    var aiSettings by remember { mutableStateOf(settingsStore.load()) }
    val chatMessages = remember { mutableStateListOf<ChatMessage>() }
    var input by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf(AssistantMode.HYBRID) }
    var isThinking by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var showAccessCenter by remember { mutableStateOf(false) }
    var microphoneGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var shouldStartListeningAfterPermission by remember { mutableStateOf(false) }
    var pendingUninstall by remember { mutableStateOf<UninstallRequest?>(null) }
    val deviceActionRouter = remember(context) { DeviceActionRouter(context) }
    var voiceStatus by remember { mutableStateOf("Voice input is off") }
    var speakReplies by remember { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    val worker = remember { Executors.newSingleThreadExecutor() }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val voiceController = remember(context) { VoiceInputController(context) }
    val listState = rememberLazyListState()

    val textToSpeech = remember(context) {
        TextToSpeech(context) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
        }
    }

    DisposableEffect(voiceController) {
        onDispose {
            voiceController.destroy()
            worker.shutdownNow()
            textToSpeech.stop()
            textToSpeech.shutdown()
        }
    }

    val microphonePermission = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        microphoneGranted = granted
        if (granted && shouldStartListeningAfterPermission) {
            voiceController.start(
                onResult = { recognized -> mainHandler.post { input = ""; sendMessageFromVoice(recognized, chatMessages, worker, mainHandler, aiSettings, mode, speakReplies, textToSpeech, ttsReady, isThinking, deviceActionRouter, { request -> pendingUninstall = request }) { thinking -> isThinking = thinking } } },
                onStatus = { status -> mainHandler.post { voiceStatus = status } }
            )
        } else if (granted) {
            voiceStatus = "Microphone permission granted. Tap the mic when you want to speak."
        } else {
            voiceStatus = "Microphone permission was not granted"
        }
        shouldStartListeningAfterPermission = false
    }

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    fun submitMessage(raw: String) {
        val message = raw.trim()
        if (message.isEmpty() || isThinking) return
        input = ""
        isThinking = true
        voiceStatus = "Voice input is off"
        chatMessages.add(ChatMessage(role = "user", content = message))

        when (val action = deviceActionRouter.handle(message)) {
            DeviceActionResult.NotHandled -> Unit
            is DeviceActionResult.Completed -> {
                chatMessages.add(ChatMessage(role = "assistant", content = action.message))
                isThinking = false
                if (speakReplies && ttsReady) {
                    textToSpeech.setLanguage(Locale.getDefault())
                    textToSpeech.speak(action.message, TextToSpeech.QUEUE_FLUSH, null, "voiceagent-${System.nanoTime()}")
                }
                return
            }
            is DeviceActionResult.RequiresConfirmation -> {
                pendingUninstall = action.uninstall
                chatMessages.add(ChatMessage(role = "assistant", content = "I found ${action.uninstall.appLabel}. Review the uninstall request in the confirmation window."))
                isThinking = false
                return
            }
        }

        val transcript = chatMessages.map {
            ChatTurn(role = it.role, content = it.content)
        }.takeLast(12)
        val selectedMode = mode
        val connection = aiSettings
        val shouldSpeak = speakReplies
        worker.execute {
            val answer = when (selectedMode) {
                AssistantMode.OFFLINE -> OfflineAssistant.reply(message)
                AssistantMode.HYBRID -> {
                    if (connection.apiKey.isBlank()) {
                        "Hybrid is not connected yet. Open Settings and add your HTTPS AI endpoint, model, and API key. Basic device commands such as open app, open Wi-Fi settings, set volume, install search, and approved uninstall work locally."
                    } else {
                        try {
                            CompatibleChatClient().reply(connection, transcript)
                        } catch (error: Exception) {
                            val local = OfflineAssistant.reply(message)
                            "Online AI is unavailable, so I used the offline assistant.\n\n$local\n\nConnection: ${error.message ?: "request failed"}"
                        }
                    }
                }
            }
            mainHandler.post {
                chatMessages.add(ChatMessage(role = "assistant", content = answer))
                isThinking = false
                if (shouldSpeak && ttsReady) {
                    textToSpeech.setLanguage(Locale.getDefault())
                    textToSpeech.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "voiceagent-${System.nanoTime()}")
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PitchBlack)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 900.dp)
                .padding(horizontal = 22.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            TopBar(
                onlineConfigured = aiSettings.apiKey.isNotBlank(),
                onSettings = { showSettings = true },
                onAccess = { showAccessCenter = true }
            )

            ModeBar(
                mode = mode,
                onlineConfigured = aiSettings.apiKey.isNotBlank(),
                onModeChange = { mode = it },
                speakReplies = speakReplies,
                onSpeakToggle = { speakReplies = it }
            )

            if (chatMessages.isEmpty()) {
                WelcomePanel(
                    modifier = Modifier.weight(1f),
                    mode = mode,
                    onSuggestion = { submitMessage(it) }
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(22.dp))
                        .background(PitchBlack),
                    state = listState,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(chatMessages, key = { it.id }) { message ->
                        MessageBubble(message)
                    }
                    if (isThinking) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(Modifier.size(7.dp).background(Accent, CircleShape))
                                Text("Thinking", color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }

            if (voiceStatus != "Voice input is off") {
                Text(
                    voiceStatus,
                    modifier = Modifier.fillMaxWidth(),
                    color = Muted,
                    fontSize = 12.sp
                )
            }

            Composer(
                value = input,
                onValueChange = { input = it },
                onSend = { submitMessage(input) },
                onMic = {
                    val granted = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (granted) {
                        voiceController.start(
                            onResult = { recognized -> mainHandler.post { submitMessage(recognized) } },
                            onStatus = { status -> mainHandler.post { voiceStatus = status } }
                        )
                    } else {
                        shouldStartListeningAfterPermission = true
                        microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                enabled = !isThinking
            )

            Text(
                "ON-DEVICE FIRST  •  MICROPHONE ONLY WHEN TAPPED  •  CHAT IS NOT SAVED",
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF626262),
                fontSize = 9.sp,
                letterSpacing = 0.7.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }

    if (showSettings) {
        AiSettingsDialog(
            current = aiSettings,
            onDismiss = { showSettings = false },
            onSave = { updated ->
                settingsStore.save(updated)
                aiSettings = updated
                showSettings = false
            }
        )
    }

    if (showAccessCenter) {
        AccessCenterDialog(
            microphoneGranted = microphoneGranted,
            onGrantMicrophone = {
                shouldStartListeningAfterPermission = false
                microphonePermission.launch(Manifest.permission.RECORD_AUDIO)
            },
            onDismiss = { showAccessCenter = false }
        )
    }

    pendingUninstall?.let { request ->
        AlertDialog(
            onDismissRequest = { pendingUninstall = null },
            containerColor = SurfaceBlack,
            title = {
                Text("Uninstall ${request.appLabel}?", color = White, fontSize = 18.sp)
            },
            text = {
                Text(
                    "VoiceAgent will open Android's system uninstall screen. Nothing is removed until you confirm again there.",
                    color = Muted,
                    fontSize = 13.sp,
                    lineHeight = 19.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val result = deviceActionRouter.confirmUninstall(request)
                        chatMessages.add(ChatMessage(role = "assistant", content = result))
                        pendingUninstall = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = PitchBlack)
                ) {
                    Text("Continue to Android")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUninstall = null }) {
                    Text("Cancel", color = Muted)
                }
            }
        )
    }
}

@Composable
private fun AccessCenterDialog(
    microphoneGranted: Boolean,
    onGrantMicrophone: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceBlack,
        titleContentColor = White,
        textContentColor = Muted,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Device access", color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text("You control when each capability is granted.", color = Muted, fontSize = 12.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(13.dp)
            ) {
                AccessRow(
                    "Microphone",
                    if (microphoneGranted) "Granted. Voice input starts only after you tap the mic." else "Not granted. Voice input asks Android only when you choose to enable it.",
                    if (microphoneGranted) "GRANTED" else "NOT GRANTED"
                )
                if (!microphoneGranted) {
                    Button(
                        onClick = onGrantMicrophone,
                        colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = PitchBlack)
                    ) {
                        Text("Grant microphone permission")
                    }
                }
                AccessRow(
                    "Open installed apps",
                    "Uses Android's launcher-app visibility declaration. No broad access to every installed package is requested.",
                    "NO RUNTIME PERMISSION"
                )
                AccessRow(
                    "Brightness",
                    "Android asks for the special Modify system settings access only when you issue a brightness command.",
                    "ASKED WHEN NEEDED"
                )
                AccessRow(
                    "Install and uninstall",
                    "Install opens Google Play for your approval. Uninstall requires your in-app confirmation and a second Android system confirmation.",
                    "CONFIRMATION REQUIRED"
                )
                AccessRow(
                    "Wi-Fi and Bluetooth",
                    "VoiceAgent opens Android's settings panels. Android keeps the final connection toggle under your control.",
                    "SYSTEM CONTROLLED"
                )
                Text(
                    "Background listening and unrestricted control are not enabled. No hidden microphone service is running.",
                    color = Muted,
                    fontSize = 11.sp,
                    lineHeight = 16.sp
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done", color = Accent)
            }
        }
    )
}

@Composable
private fun AccessRow(title: String, description: String, status: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(status, color = Accent, fontSize = 8.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.4.sp)
        }
        Text(description, color = Muted, fontSize = 11.sp, lineHeight = 16.sp)
    }
}

private fun sendMessageFromVoice(
    recognized: String,
    messages: MutableList<ChatMessage>,
    worker: java.util.concurrent.ExecutorService,
    mainHandler: Handler,
    settings: AiConnectionSettings,
    mode: AssistantMode,
    shouldSpeak: Boolean,
    textToSpeech: TextToSpeech,
    ttsReady: Boolean,
    isThinking: Boolean,
    deviceActionRouter: DeviceActionRouter,
    onUninstallRequest: (UninstallRequest) -> Unit,
    setThinking: (Boolean) -> Unit
) {
    if (recognized.isBlank() || isThinking) return
    setThinking(true)
    messages.add(ChatMessage(role = "user", content = recognized))

    when (val action = deviceActionRouter.handle(recognized)) {
        DeviceActionResult.NotHandled -> Unit
        is DeviceActionResult.Completed -> {
            messages.add(ChatMessage(role = "assistant", content = action.message))
            setThinking(false)
            if (shouldSpeak && ttsReady) {
                textToSpeech.setLanguage(Locale.getDefault())
                textToSpeech.speak(action.message, TextToSpeech.QUEUE_FLUSH, null, "voiceagent-${System.nanoTime()}")
            }
            return
        }
        is DeviceActionResult.RequiresConfirmation -> {
            onUninstallRequest(action.uninstall)
            messages.add(ChatMessage(role = "assistant", content = "I found ${action.uninstall.appLabel}. Review the uninstall request in the confirmation window."))
            setThinking(false)
            return
        }
    }

    val transcript = messages.map { ChatTurn(it.role, it.content) }.takeLast(12)
    worker.execute {
        val answer = when (mode) {
            AssistantMode.OFFLINE -> OfflineAssistant.reply(recognized)
            AssistantMode.HYBRID -> {
                if (settings.apiKey.isBlank()) {
                    "Hybrid is not connected yet. Open Settings and add your HTTPS AI endpoint, model, and API key. Basic device commands still work locally."
                } else try {
                    CompatibleChatClient().reply(settings, transcript)
                } catch (error: Exception) {
                    "Online AI is unavailable, so I used the offline assistant.\n\n${OfflineAssistant.reply(recognized)}\n\nConnection: ${error.message ?: "request failed"}"
                }
            }
        }
        mainHandler.post {
            messages.add(ChatMessage(role = "assistant", content = answer))
            setThinking(false)
            if (shouldSpeak && ttsReady) {
                textToSpeech.language = Locale.getDefault()
                textToSpeech.speak(answer, TextToSpeech.QUEUE_FLUSH, null, "voiceagent-${System.nanoTime()}")
            }
        }
    }
}

@Composable
private fun TopBar(
    onlineConfigured: Boolean,
    onSettings: () -> Unit,
    onAccess: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(White),
                contentAlignment = Alignment.Center
            ) {
                Text("V", color = PitchBlack, fontSize = 23.sp, fontWeight = FontWeight.Black)
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("VoiceAgent", color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text("PERSONAL AI", color = Muted, fontSize = 9.sp, letterSpacing = 2.sp)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    if (onlineConfigured) "ONLINE CONFIGURED" else "OFFLINE READY",
                    color = if (onlineConfigured) Accent else Muted,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.8.sp
                )
                Text("Android assistant", color = Muted, fontSize = 10.sp)
            }
            Surface(
                modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onAccess),
                color = RaisedBlack,
                shape = RoundedCornerShape(50),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey)
            ) {
                Text(
                    "ACCESS",
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 9.dp),
                    color = White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.7.sp
                )
            }
            Surface(
                modifier = Modifier.clip(CircleShape).clickable(onClick = onSettings),
                color = SurfaceBlack,
                shape = CircleShape,
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey)
            ) {
                Box(Modifier.size(42.dp), contentAlignment = Alignment.Center) {
                    Text("⚙", color = White, fontSize = 19.sp)
                }
            }
        }
    }
}

@Composable
private fun ModeBar(
    mode: AssistantMode,
    onlineConfigured: Boolean,
    onModeChange: (AssistantMode) -> Unit,
    speakReplies: Boolean,
    onSpeakToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(color = SurfaceBlack, shape = RoundedCornerShape(50), border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey)) {
            Row(
                modifier = Modifier.padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                ModePill("HYBRID", mode == AssistantMode.HYBRID) { onModeChange(AssistantMode.HYBRID) }
                ModePill("OFFLINE", mode == AssistantMode.OFFLINE) { onModeChange(AssistantMode.OFFLINE) }
            }
        }
        Row(
            modifier = Modifier.clip(RoundedCornerShape(50)).clickable { onSpeakToggle(!speakReplies) }.padding(horizontal = 4.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text(if (speakReplies) "◖))" else "◖", color = if (speakReplies) Accent else Muted, fontSize = 13.sp)
            Text(if (speakReplies) "VOICE ON" else "VOICE OFF", color = Muted, fontSize = 9.sp, letterSpacing = 0.7.sp)
        }
    }
}

@Composable
private fun ModePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(50)).clickable(onClick = onClick),
        color = if (selected) White else Color.Transparent,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            color = if (selected) PitchBlack else Muted,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.8.sp
        )
    }
}

@Composable
private fun WelcomePanel(modifier: Modifier = Modifier, mode: AssistantMode, onSuggestion: (String) -> Unit) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 18.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(RaisedBlack),
            contentAlignment = Alignment.Center
        ) {
            Text("V", color = White, fontSize = 34.sp, fontWeight = FontWeight.Light)
        }
        Spacer(Modifier.height(26.dp))
        Text(
            "Your day,\nyour assistant.",
            color = White,
            fontSize = 38.sp,
            lineHeight = 43.sp,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(12.dp))
        Text(
            if (mode == AssistantMode.HYBRID) {
                "Ask naturally. Local basics work offline, and connected online AI can handle broader questions."
            } else {
                "Offline mode is active. Your basic requests stay on this device."
            },
            color = Muted,
            fontSize = 14.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(28.dp))
        Text("TRY SOMETHING", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(11.dp))
        SuggestionCard("Tell me the time", "Get the current local time") { onSuggestion("What time is it?") }
        Spacer(Modifier.height(8.dp))
        SuggestionCard("Quick calculation", "Try a simple arithmetic question") { onSuggestion("248 * 16") }
        Spacer(Modifier.height(8.dp))
        SuggestionCard("What can you do?", "See the assistant's offline capabilities") { onSuggestion("What can you do?") }
        Spacer(Modifier.height(16.dp))
        Text(
            if (mode == AssistantMode.HYBRID) "Online AI setup is optional. Open Settings to connect a compatible endpoint."
            else "No online requests are made while Offline mode is selected.",
            color = Color(0xFF777777),
            fontSize = 11.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun SuggestionCard(title: String, detail: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).clickable(onClick = onClick),
        color = SurfaceBlack,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, color = White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                Text(detail, color = Muted, fontSize = 10.sp)
            }
            Text("↗", color = Muted, fontSize = 17.sp)
        }
    }
}

@Composable
private fun MessageBubble(message: ChatMessage) {
    val isUser = message.role == "user"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxWidth(if (isUser) 0.88f else 0.94f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                if (isUser) "YOU" else "VOICEAGENT",
                modifier = Modifier.align(if (isUser) Alignment.End else Alignment.Start),
                color = Muted,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Surface(
                color = if (isUser) RaisedBlack else SurfaceBlack,
                shape = RoundedCornerShape(
                    topStart = 18.dp,
                    topEnd = 18.dp,
                    bottomEnd = if (isUser) 5.dp else 18.dp,
                    bottomStart = if (isUser) 18.dp else 5.dp
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey)
            ) {
                Text(
                    message.content,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
                    color = White,
                    fontSize = 14.sp,
                    lineHeight = 21.sp
                )
            }
        }
    }
}

@Composable
private fun Composer(
    value: String,
    onValueChange: (String) -> Unit,
    onSend: () -> Unit,
    onMic: () -> Unit,
    enabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .imePadding()
            .clip(RoundedCornerShape(22.dp))
            .background(SurfaceBlack)
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(start = 10.dp, top = 4.dp, bottom = 4.dp)
        ) {
            if (value.isEmpty()) {
                Text("Message VoiceAgent…", color = Color(0xFF777777), fontSize = 14.sp)
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = enabled,
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = White,
                    fontSize = 14.sp
                ),
                maxLines = 4,
                cursorBrush = androidx.compose.ui.graphics.SolidColor(Accent)
            )
        }
        Surface(
            modifier = Modifier.size(42.dp).clip(CircleShape).clickable(onClick = onMic),
            color = RaisedBlack,
            shape = CircleShape,
            border = androidx.compose.foundation.BorderStroke(1.dp, BorderGrey)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("◉", color = White, fontSize = 19.sp)
            }
        }
        Surface(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .clickable(enabled = enabled && value.isNotBlank(), onClick = onSend),
            color = if (enabled && value.isNotBlank()) White else RaisedBlack,
            shape = CircleShape
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("↑", color = if (enabled && value.isNotBlank()) PitchBlack else Muted, fontSize = 23.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun AiSettingsDialog(
    current: AiConnectionSettings,
    onDismiss: () -> Unit,
    onSave: (AiConnectionSettings) -> Unit
) {
    var endpoint by remember(current) { mutableStateOf(current.endpoint) }
    var model by remember(current) { mutableStateOf(current.model) }
    var apiKey by remember(current) { mutableStateOf(current.apiKey) }
    var showKey by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceBlack,
        titleContentColor = White,
        textContentColor = Muted,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Online AI connection", color = White, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
                Text("Optional OpenAI-compatible Chat Completions endpoint. Offline features work without this.", color = Muted, fontSize = 12.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SettingsField(
                    value = endpoint,
                    onValueChange = { endpoint = it; error = null },
                    label = "HTTPS API base URL",
                    placeholder = "https://api.example.com/v1"
                )
                SettingsField(
                    value = model,
                    onValueChange = { model = it },
                    label = "Model",
                    placeholder = "Model name"
                )
                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("API key") },
                    placeholder = { Text("Paste your key") },
                    singleLine = true,
                    visualTransformation = if (showKey) androidx.compose.ui.text.input.VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        TextButton(onClick = { showKey = !showKey }) {
                            Text(if (showKey) "HIDE" else "SHOW", color = Muted, fontSize = 9.sp)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = White,
                        unfocusedTextColor = White,
                        focusedBorderColor = Accent,
                        unfocusedBorderColor = BorderGrey,
                        focusedLabelColor = Accent,
                        unfocusedLabelColor = Muted,
                        cursorColor = Accent
                    )
                )
                Text(
                    "The key is encrypted with Android Keystore on this device. Requests go directly to the endpoint you enter. Usage may be billed by that provider.",
                    color = Muted,
                    fontSize = 10.sp,
                    lineHeight = 15.sp
                )
                if (error != null) {
                    Text(error!!, color = ErrorRed, fontSize = 11.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanEndpoint = endpoint.trim().trimEnd('/')
                    if (!cleanEndpoint.startsWith("https://", ignoreCase = true)) {
                        error = "Enter a secure HTTPS endpoint."
                    } else if (model.isBlank()) {
                        error = "Enter a model name."
                    } else {
                        onSave(AiConnectionSettings(cleanEndpoint, model.trim(), apiKey.trim()))
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = White, contentColor = PitchBlack)
            ) {
                Text("Save connection", fontWeight = FontWeight.SemiBold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Muted)
            }
        }
    )
}

@Composable
private fun SettingsField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(label) },
        placeholder = { Text(placeholder) },
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = White,
            unfocusedTextColor = White,
            focusedBorderColor = Accent,
            unfocusedBorderColor = BorderGrey,
            focusedLabelColor = Accent,
            unfocusedLabelColor = Muted,
            cursorColor = Accent
        )
    )
}
