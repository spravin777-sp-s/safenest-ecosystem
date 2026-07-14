package com.safenest.parent.services

import android.content.Context
import com.safenest.parent.data.remote.SupabaseManager
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveKitManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseManager: SupabaseManager
) {
    val liveKitUrl = "wss://safenest-y8gf7mhd.livekit.cloud"
    val liveKitApiKey = "APIAk6RXutt3er4"
    val liveKitApiSecret = "AjaRlhGRJncfj4K6Qfa9yChE4JyevfWrefXuCZM2abyE"

    suspend fun getLiveKitToken(channelId: String, identity: String): String {
        return "token_stub"
    }

    suspend fun connect(
        channelId: String,
        identity: String,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit
    ) {
        onConnected()
    }

    fun disconnect() {}
}
