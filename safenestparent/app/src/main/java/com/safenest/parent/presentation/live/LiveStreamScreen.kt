package com.safenest.parent.presentation.live

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import io.livekit.android.LiveKit
import io.livekit.android.room.Room
import io.livekit.android.room.track.VideoTrack
import io.livekit.android.renderer.SurfaceViewRenderer
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import io.livekit.android.room.track.Track

@Composable
fun LiveStreamScreen(
    url: String,
    token: String,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var room by remember { mutableStateOf<Room?>(null) }
    var videoTrack by remember { mutableStateOf<VideoTrack?>(null) }
    var isConnecting by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(url, token) {
        try {
            isConnecting = true
            val newRoom = LiveKit.create(context)
            newRoom.connect(url, token)
            room = newRoom
            
            // Naive setup: get first available remote video track
            newRoom.events.events.collect { event ->
                if (event is io.livekit.android.events.RoomEvent.TrackSubscribed) {
                    if (event.track is VideoTrack) {
                        videoTrack = event.track as VideoTrack
                    }
                }
            }
        } catch (e: Exception) {
            errorMessage = e.message ?: "Failed to connect"
        } finally {
            isConnecting = false
        }
    }

    DisposableEffect(room) {
        onDispose {
            room?.disconnect()
        }
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        when {
            isConnecting -> {
                CircularProgressIndicator()
            }
            errorMessage != null -> {
                Text(text = "Error: $errorMessage")
            }
            videoTrack != null -> {
                AndroidView(
                    factory = { ctx ->
                        SurfaceViewRenderer(ctx).apply {
                            init(LiveKit.createEglBaseContext(), null)
                            videoTrack?.addRenderer(this)
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                    update = { view ->
                        // No-op or updates
                    }
                )
            }
            else -> {
                Text(text = "Waiting for video stream...")
            }
        }
    }
}
