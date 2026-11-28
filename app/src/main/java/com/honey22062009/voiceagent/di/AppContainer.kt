package com.honey22062009.voiceagent.di

import android.content.Context
import androidx.room.Room
import com.honey22062009.voiceagent.data.VoiceAgentDatabase

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: VoiceAgentDatabase by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        Room.databaseBuilder(
            appContext,
            VoiceAgentDatabase::class.java,
            DATABASE_NAME
        ).build()
    }

    val actionAuditDao
        get() = database.actionAuditDao()

    private companion object {
        const val DATABASE_NAME = "voice_agent.db"
    }
}
