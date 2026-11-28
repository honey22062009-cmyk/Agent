package com.honey22062009.voiceagent.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Ink = Color(0xFF080D18)
private val Panel = Color(0xFF111B2B)
private val PanelRaised = Color(0xFF17243A)
private val Muted = Color(0xFF9AAAC2)
private val Violet = Color(0xFF9B8CFF)
private val Cyan = Color(0xFF63E4D1)

private val VoiceAgentColors = darkColorScheme(
    primary = Violet,
    onPrimary = Color(0xFF100D25),
    secondary = Cyan,
    background = Ink,
    onBackground = Color(0xFFF4F5FF),
    surface = Panel,
    onSurface = Color(0xFFF4F5FF),
    surfaceVariant = PanelRaised,
    onSurfaceVariant = Muted,
    outline = Color(0xFF34435C)
)

@Composable
fun VoiceAgentTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = VoiceAgentColors, content = content)
}

@Composable
fun VoiceAgentApp() {
    Surface(modifier = Modifier.fillMaxSize(), color = Ink) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF101A2C), Ink, Color(0xFF090E19))
                    )
                ),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(22.dp)
            ) {
                Header()

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1.2f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            "YOUR PERSONAL AI",
                            color = Cyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 2.2.sp
                        )
                        Text(
                            "A smarter way\nto run your day.",
                            color = Color(0xFFF4F5FF),
                            fontSize = 34.sp,
                            lineHeight = 39.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Private by design. Built around your device.",
                            color = Muted,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Surface(
                            color = Color(0xFF25213F),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    Modifier.size(7.dp).background(Color(0xFFFFC66D), CircleShape)
                                )
                                Text(
                                    "VOICE ENGINE IN DEVELOPMENT",
                                    color = Color(0xFFE5DFFF),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }
                    }
                    VoiceCore(
                        modifier = Modifier
                            .weight(0.8f)
                            .height(205.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading("AT A GLANCE", "Your assistant's current state")
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(
                            Modifier.weight(1f),
                            symbol = "◉",
                            title = "VOICE",
                            value = "Offline",
                            detail = "Not connected",
                            accent = Violet
                        )
                        MetricCard(
                            Modifier.weight(1f),
                            symbol = "⌁",
                            title = "PRIVACY",
                            value = "On device",
                            detail = "No active recording",
                            accent = Cyan
                        )
                        MetricCard(
                            Modifier.weight(1f),
                            symbol = "✓",
                            title = "ACTIONS",
                            value = "Protected",
                            detail = "Tap confirmation",
                            accent = Color(0xFFFFC66D)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SectionHeading("FOUNDATION", "Core components")
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Panel)
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            ComponentRow("01", "Secure storage", "Android Keystore foundation", "READY", Cyan)
                            DividerLine()
                            ComponentRow("02", "Local database", "Room storage layer", "READY", Cyan)
                            DividerLine()
                            ComponentRow("03", "Speech recognition", "Planned for a later phase", "PENDING", Color(0xFFFFC66D))
                            DividerLine()
                            ComponentRow("04", "Assistant actions", "Protected by on-screen approval", "PENDING", Color(0xFFFFC66D))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "VOICEAGENT  •  FOUNDATION BUILD",
                        color = Color(0xFF65758E),
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Listening is off",
                        color = Muted,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        Brush.linearGradient(listOf(Violet, Color(0xFF5CCFCB))),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text("V", color = Color(0xFF101326), fontSize = 23.sp, fontWeight = FontWeight.Black)
            }
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text("VoiceAgent", color = Color(0xFFF4F5FF), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text("PERSONAL ASSISTANT", color = Muted, fontSize = 9.sp, letterSpacing = 1.5.sp)
            }
        }
        Surface(
            color = Color(0xFF142B2D),
            shape = RoundedCornerShape(50)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box(Modifier.size(7.dp).background(Cyan, CircleShape))
                Text("SYSTEM IDLE", color = Cyan, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.7.sp)
            }
        }
    }
}

@Composable
private fun VoiceCore(modifier: Modifier = Modifier) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val radius = size.minDimension * 0.37f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x665F54C8), Color(0x2252D9D0), Color.Transparent),
                    center = center,
                    radius = radius * 1.8f
                ),
                radius = radius * 1.8f,
                center = center
            )
            drawCircle(Color(0x339B8CFF), radius * 1.18f, center)
            drawCircle(Color(0x559B8CFF), radius, center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx()))
            drawCircle(Color(0x4463E4D1), radius * 0.78f, center, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx()))
        }
        Box(
            modifier = Modifier
                .size(116.dp)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFFB2A7FF), Color(0xFF7770D9), Color(0xFF45C9C0))
                    ),
                    CircleShape
                )
                .padding(2.dp)
                .background(Color(0xFF17172D), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("V", color = Color(0xFFEDEBFF), fontSize = 46.sp, fontWeight = FontWeight.Light)
        }
        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text("VOICE CORE", color = Color(0xFFE2DEFF), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
            Text("Standby", color = Muted, fontSize = 11.sp)
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, color = Color(0xFFF0F1FF), fontSize = 13.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier,
    symbol: String,
    title: String,
    value: String,
    detail: String,
    accent: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(19.dp),
        colors = CardDefaults.cardColors(containerColor = Panel)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Text(symbol, color = accent, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                Text(title, color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp, maxLines = 1)
            }
            Text(value, color = Color(0xFFF3F3FF), fontSize = 17.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(detail, color = Muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun ComponentRow(
    number: String,
    title: String,
    detail: String,
    status: String,
    statusColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(number, color = Color(0xFF65758E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Color(0xFFF1F2FF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text(detail, color = Muted, fontSize = 10.sp)
        }
        Surface(color = statusColor.copy(alpha = 0.12f), shape = RoundedCornerShape(50)) {
            Text(
                status,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                color = statusColor,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
        }
    }
}

@Composable
private fun DividerLine() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFF253249))
    )
}
