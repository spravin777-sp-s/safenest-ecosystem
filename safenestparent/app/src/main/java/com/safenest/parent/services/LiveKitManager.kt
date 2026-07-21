package com.safenest.parent.services

import android.content.Context
import com.safenest.parent.data.remote.SupabaseManager
import dagger.hilt.android.qualifiers.ApplicationContext
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveKitManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseManager: SupabaseManager
) {
    private val _room = MutableStateFlow<Room?>(null)
    val room: StateFlow<Room?> = _room

    val liveKitUrl = "wss://safenest-y8gf7mhd.livekit.cloud"
    val liveKitApiKey = "APIAk6RXutt3er4"
    val liveKitApiSecret = "AjaRlhGRJncfj4K6Qfa9yChE4JyevfWrefXuCZM2abyE"

    suspend fun getLiveKitToken(channelId: String, identity: String): String {
        return LiveKitTokenGenerator.generateToken(liveKitApiKey, liveKitApiSecret, channelId, identity, isPublisher = false)
    }

    suspend fun connect(
        channelId: String,
        identity: String,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit
    ) {
        val token = getLiveKitToken(channelId, identity)
        val roomOptions = RoomOptions()
        val newRoom = LiveKit.create(context, roomOptions)
        
        withContext(Dispatchers.IO) {
            newRoom.connect(
                url = liveKitUrl,
                token = token
            )
        }
        _room.value = newRoom
        onConnected()
    }

    fun disconnect() {
        _room.value?.disconnect()
        _room.value = null
    }
}
