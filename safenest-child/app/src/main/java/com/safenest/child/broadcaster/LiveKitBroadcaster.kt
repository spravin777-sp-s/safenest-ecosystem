package com.safenest.child.broadcaster

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LiveKitBroadcaster @Inject constructor(
    private val liveKitManager: LiveKitManager
) {
    suspend fun startBroadcasting(roomId: String, url: String, token: String) {
        liveKitManager.startBroadcasting(roomId, url, token)
    }

    fun stopBroadcasting() {
        liveKitManager.stopBroadcasting()
    }
}
