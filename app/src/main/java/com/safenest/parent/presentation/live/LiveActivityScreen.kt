package com.safenest.parent.presentation.live

import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.safenest.parent.ui.components.LiquidGlassWrapper
import com.safenest.parent.ui.theme.RedDanger
import com.safenest.parent.ui.theme.Primary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveActivityScreen(
    commandId: String,
    onBack: () -> Unit,
    viewModel: LiveViewModel = hiltViewModel()
) {
    val frameState by viewModel.streamFrame.collectAsState()

    LaunchedEffect(commandId) {
        viewModel.startObserving(commandId)
    }

    LiquidGlassWrapper {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Live Activity Stream", fontWeight = FontWeight.Bold, color = Color.White) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            },
            containerColor = Color.Transparent
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                if (frameState.status == "stopped") {
                    Text("Live Stream Ended", color = Color.White, style = MaterialTheme.typography.titleLarge)
                } else if (frameState.frame.isNotEmpty()) {
                    val bitmap = remember(frameState.frame) {
                        try {
                            val decodedString: ByteArray = Base64.decode(frameState.frame, Base64.DEFAULT)
                            BitmapFactory.decodeByteArray(decodedString, 0, decodedString.size)
                        } catch (e: Exception) {
                            null
                        }
                    }

                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Live Frame",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                        
                        Box(modifier = Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.TopEnd) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(12.dp).background(RedDanger, shape = androidx.compose.foundation.shape.CircleShape))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("LIVE", color = RedDanger, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        CircularProgressIndicator(color = Primary)
                    }
                } else if (frameState.audioUrl.isNotEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(painter = androidx.compose.ui.res.painterResource(android.R.drawable.ic_media_play), contentDescription = "Audio", tint = Color.White, modifier = Modifier.size(64.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Live Audio Chunk Received: ${frameState.chunkNumber}", color = Color.White)
                        Text("Audio URL available in Activity Log.", color = Color.White.copy(alpha=0.7f))
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = Color.White)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Connecting to device...", color = Color.White)
                    }
                }
            }
        }
    }
}
