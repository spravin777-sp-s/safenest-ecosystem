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
