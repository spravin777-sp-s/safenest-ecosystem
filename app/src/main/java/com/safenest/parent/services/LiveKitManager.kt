package com.safenest.parent.services

import android.content.Context
import com.safenest.parent.data.remote.SupabaseManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveKitManager @Inject constructor(
    private val context: Context,
    private val supabaseManager: SupabaseManager
) {
    // Stub implementation until we add io.livekit:livekit-android dependency
    suspend fun getLiveKitToken(channelId: String, identity: String): String {
        return "token_stub"
    }

    suspend fun connect(
        channelId: String,
        identity: String,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit
    ) {
        // Connect logic
        onConnected()
    }

    fun disconnect() {
        // Disconnect logic
    }
}
