package com.safenest.child.broadcaster

import android.content.Context
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import javax.inject.Singleton
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.LiveKitMetadataEntity

@Singleton
class LiveKitBroadcaster @Inject constructor(
    private val context: Context,
    private val db: SafeNestDatabase
) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var room: Room? = null
    
    suspend fun startBroadcasting(roomId: String, url: String, token: String) {
        if (room != null) stopBroadcasting()
        
        db.liveKitMetadataDao().insert(
            LiveKitMetadataEntity(
                roomId = roomId,
                token = token,
                url = url,
                timestamp = System.currentTimeMillis()
            )
        )
        
        room = LiveKit.create(context, RoomOptions())
        
        var attempt = 0
        var connected = false
        while (!connected && attempt < 5) {
            try {
                room?.connect(url, token)
                connected = true
            } catch (e: Exception) {
                attempt++
                if (attempt >= 5) {
                    android.util.Log.e("LiveKitBroadcaster", "Failed to connect after 5 attempts", e)
                    throw e
                }
                kotlinx.coroutines.delay((1000L * Math.pow(2.0, attempt.toDouble())).toLong())
            }
        }
        
        val localParticipant = room?.localParticipant
        localParticipant?.setMicrophoneEnabled(true)
        localParticipant?.setCameraEnabled(true)
    }

    fun stopBroadcasting() {
        room?.disconnect()
        room = null
    }
}
