package com.honey22062009.voiceagent

import android.app.Application
import com.honey22062009.voiceagent.di.AppContainer

class VoiceAgentApplication : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
