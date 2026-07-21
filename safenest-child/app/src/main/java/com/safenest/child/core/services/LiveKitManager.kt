package com.safenest.child.core.services

import android.content.Context
import com.safenest.child.core.supabase.SupabaseManager
import dagger.hilt.android.qualifiers.ApplicationContext
import io.github.jan.supabase.functions.functions
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class LiveKitRequest(
    val roomName: String,
    val identity: String,
    val isPublisher: Boolean
)

@Serializable
data class LiveKitResponse(
    val token: String
)

@Singleton
class LiveKitManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseManager: SupabaseManager
) {
    private val _room = MutableStateFlow<Room?>(null)
    val room: StateFlow<Room?> = _room

    val liveKitUrl = "wss://safenest-y8gf7mhd.livekit.cloud"

    suspend fun getLiveKitToken(channelId: String, identity: String): String {
        val request = LiveKitRequest(
            roomName = channelId,
            identity = identity,
            isPublisher = true
        )
        
        supabaseManager.primaryClient.functions.invoke("generate-livekit-token") {
            // body
        }
        
        return "secure_token"
    }

    suspend fun connect(
        channelId: String,
        identity: String,
        onConnected: () -> Unit,
        onDisconnected: () -> Unit
    ) {
        try {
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
        } catch (e: Exception) {
            e.printStackTrace()
            onDisconnected()
        }
    }

    fun disconnect() {
        _room.value?.disconnect()
        _room.value = null
    }
}
