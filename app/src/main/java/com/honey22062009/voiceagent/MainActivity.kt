package com.honey22062009.voiceagent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.honey22062009.voiceagent.ui.VoiceAgentApp
import com.honey22062009.voiceagent.ui.VoiceAgentTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            VoiceAgentTheme {
                VoiceAgentApp()
            }
        }
    }
}
