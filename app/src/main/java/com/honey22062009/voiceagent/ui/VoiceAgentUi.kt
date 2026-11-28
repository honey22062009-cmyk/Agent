package com.honey22062009.voiceagent.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val VoiceAgentColors = darkColorScheme(
    primary = Color(0xFFB8C8FF),
    onPrimary = Color(0xFF14264B),
    secondary = Color(0xFFB4D8D0),
    onSecondary = Color(0xFF153731),
    background = Color(0xFF0B1018),
    onBackground = Color(0xFFE7ECF6),
    surface = Color(0xFF151D29),
    onSurface = Color(0xFFE7ECF6),
    surfaceVariant = Color(0xFF222D3C),
    onSurfaceVariant = Color(0xFFB9C4D4),
    outline = Color(0xFF465367)
)

@Composable
fun VoiceAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VoiceAgentColors,
        content = content
    )
}

@Composable
fun VoiceAgentApp() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 760.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PERSONAL ANDROID ASSISTANT",
                        color = MaterialTheme.colorScheme.secondary,
                        style = MaterialTheme.typography.labelMedium,
                        letterSpacing = 1.8.sp
                    )
                    Text(
                        text = "VoiceAgent",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 40.sp,
                        lineHeight = 46.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "A private, device-first assistant.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        StatusPill(text = "PHASE 1  ·  FOUNDATION")
                        Text(
                            text = "The base is in place.",
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "The app shell, local data layer, and secure-storage foundation are ready for verification. Voice control is not active yet.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                Text(
                    text = "SYSTEM STATUS",
                    color = MaterialTheme.colorScheme.secondary,
                    style = MaterialTheme.typography.labelMedium,
                    letterSpacing = 1.6.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusCard(
                        modifier = Modifier.weight(1f),
                        title = "VOICE ENGINE",
                        value = "Not connected"
                    )
                    StatusCard(
                        modifier = Modifier.weight(1f),
                        title = "MICROPHONE",
                        value = "Permission off"
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatusCard(
                        modifier = Modifier.weight(1f),
                        title = "ACTION SAFETY",
                        value = "Tap to confirm"
                    )
                    StatusCard(
                        modifier = Modifier.weight(1f),
                        title = "DEVICE ADMIN",
                        value = "Not enabled"
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Listening is off. Nothing is recording or running as a background voice service.",
                    color = Color(0xFF9EABBD),
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
private fun StatusPill(text: String) {
    Surface(
        color = Color(0xFF203B38),
        contentColor = Color(0xFFB4E0D2),
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            style = MaterialTheme.typography.labelSmall,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun StatusCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmall,
                letterSpacing = 0.8.sp
            )
            Text(
                text = value,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
