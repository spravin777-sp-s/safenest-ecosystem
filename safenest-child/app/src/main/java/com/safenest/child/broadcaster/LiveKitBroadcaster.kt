package com.safenest.child.broadcaster

import android.content.Context
import io.livekit.android.LiveKit
import io.livekit.android.RoomOptions
import io.livekit.android.room.Room
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers

class LiveKitBroadcaster(private val context: Context) {
    private val scope = CoroutineScope(Dispatchers.Main)
    private var room: Room? = null
    
    suspend fun startBroadcasting(url: String, token: String) {
        if (room != null) stopBroadcasting()
        
        room = LiveKit.create(context, RoomOptions())
        room?.connect(url, token)
        
        val localParticipant = room?.localParticipant
        localParticipant?.setMicrophoneEnabled(true)
        localParticipant?.setCameraEnabled(true)
    }

    fun stopBroadcasting() {
        room?.disconnect()
        room = null
    }
}
