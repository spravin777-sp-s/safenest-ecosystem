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
import io.github.jan.supabase.functions.functions
import io.ktor.client.request.setBody
import io.ktor.client.call.body
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.Serializable
import javax.inject.Inject
import javax.inject.Singleton

@Serializable
data class LiveKitTokenRequest(val roomName: String, val participantName: String)

@Singleton
class LiveKitManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val supabaseManager: SupabaseManager
) {
    private val _room = MutableStateFlow<Room?>(null)
    val room: StateFlow<Room?> = _room

    val liveKitUrl = "wss://safenest-y8gf7mhd.livekit.cloud"

    suspend fun getLiveKitToken(channelId: String, identity: String): String {
        val response = supabaseManager.primaryClient.functions.invoke("generate-livekit-token") {
            setBody(LiveKitTokenRequest(roomName = channelId, participantName = identity))
        }
        val token = response.body<JsonObject>()["token"]?.jsonPrimitive?.content
            ?: throw IllegalStateException("Failed to retrieve LiveKit token from Edge Function")
        return token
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
