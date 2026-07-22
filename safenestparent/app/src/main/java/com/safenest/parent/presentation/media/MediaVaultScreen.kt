package com.safenest.parent.presentation.media

import android.media.MediaPlayer
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.safenest.parent.data.models.MediaCapture
import com.safenest.parent.ui.components.EmptyState
import com.safenest.parent.ui.components.GlassCard
import com.safenest.parent.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaVaultScreen(
  viewModel: MediaViewModel = hiltViewModel()
) {
  val mediaCaptures by viewModel.mediaCaptures.collectAsState()
  val isLoading by viewModel.isLoading.collectAsState()
  var selectedTab by remember { mutableStateOf(0) }
  val tabs = listOf("All", "Photos", "Videos", "Audio")
  var activeMediaItem by remember { mutableStateOf<MediaCapture?>(null) }
  val liveKitToken by viewModel.liveKitToken.collectAsState()
  val liveKitUrl by viewModel.liveKitUrl.collectAsState()

  val filtered = when (selectedTab) {
    1 -> mediaCaptures.filter { it.type == "screenshot" || it.type == "photo" || it.type == "camera" }
    2 -> mediaCaptures.filter { it.type == "video" || it.type == "recording" }
    3 -> mediaCaptures.filter { it.type == "audio" || it.type == "ambient" }
    else -> mediaCaptures
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Transparent header
    Row(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          "Media Vault",
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onBackground
        )
        Text(
          "${filtered.size} items",
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    // Tab row
    TabRow(
      selectedTabIndex = selectedTab,
      containerColor = Color.Transparent,
      contentColor = BluePrimary
    ) {
      tabs.forEachIndexed { index, tab ->
        Tab(
          selected = selectedTab == index,
          onClick = { selectedTab = index },
          text = { Text(tab, fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal) }
        )
      }
    }

    // Content
    AnimatedContent(
      targetState = selectedTab,
      transitionSpec = {
        if (targetState > initialState) {
          (slideInHorizontally { width -> width } + fadeIn()).togetherWith(slideOutHorizontally { width -> -width } + fadeOut())
        } else {
          (slideInHorizontally { width -> -width } + fadeIn()).togetherWith(slideOutHorizontally { width -> width } + fadeOut())
        }
      },
      label = "media_tab_animation",
      modifier = Modifier.fillMaxSize()
    ) { targetTab ->
      val animatedFiltered = when (targetTab) {
        1 -> mediaCaptures.filter { it.type == "screenshot" || it.type == "photo" || it.type == "camera" }
        2 -> mediaCaptures.filter { it.type == "video" || it.type == "recording" }
        3 -> mediaCaptures.filter { it.type == "audio" || it.type == "ambient" }
        else -> mediaCaptures
      }
      Box(modifier = Modifier.fillMaxSize()) {
        when {
          isLoading -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              CircularProgressIndicator(color = BluePrimary)
            }
          }
          animatedFiltered.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
              EmptyState(
                icon = Icons.Default.Image,
                title = "No media",
                subtitle = "Screenshots, photos, videos, and audio captures will appear here"
              )
            }
          }
          else -> {
            LazyVerticalGrid(
              columns = GridCells.Fixed(2),
              contentPadding = PaddingValues(12.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
              modifier = Modifier.fillMaxSize()
            ) {
              items(animatedFiltered, key = { it.id }) { media ->
                MediaCard(media = media, onClick = { activeMediaItem = media })
              }
            }
          }
        }
      }
    }
  }

  if (activeMediaItem != null) {
    MediaDetailDialog(
      media = activeMediaItem!!,
      onDismiss = { activeMediaItem = null },
      onRequestFootage = { viewModel.requestFootage(activeMediaItem!!) },
      liveKitToken = liveKitToken,
      liveKitUrl = liveKitUrl,
      onCloseFootage = { viewModel.closeFootage() }
    )
  }
}

@Composable
fun MediaCard(media: MediaCapture, onClick: () -> Unit) {
  GlassCard(
    modifier = Modifier
      .fillMaxWidth()
      .aspectRatio(1f),
    onClick = onClick,
    padding = 0.dp
  ) {
    Box(modifier = Modifier.fillMaxSize()) {
      when (media.type) {
        "audio", "ambient" -> {
          Box(
            modifier = Modifier.fillMaxSize().background(PurpleAI.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
          ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              Icon(
                Icons.Default.Mic,
                contentDescription = "Audio",
                modifier = Modifier.size(40.dp),
                tint = PurpleAI
              )
              Spacer(Modifier.height(4.dp))
              Text("Audio", style = MaterialTheme.typography.labelSmall, color = PurpleAI)
              if (media.durationSeconds > 0) {
                Text("${media.durationSeconds}s", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              }
            }
          }
        }
        else -> {
          AsyncImage(
            model = media.thumbnailUrl.ifEmpty { media.storageUrl },
            contentDescription = media.type,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
          )
        }
      }

      // Video play overlay
      if (media.type == "video" || media.type == "recording") {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.45f))
            .align(Alignment.Center),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            Icons.Default.PlayArrow,
            contentDescription = "Video",
            modifier = Modifier.size(28.dp),
            tint = Color.White
          )
        }
      }

      // Type badge
      Surface(
        modifier = Modifier.align(Alignment.TopEnd).padding(6.dp),
        shape = RoundedCornerShape(6.dp),
        color = Color.Black.copy(alpha = 0.45f)
      ) {
        Text(
          media.type.replaceFirstChar { it.uppercase() },
          modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
          style = MaterialTheme.typography.labelSmall,
          color = Color.White,
          fontSize = 9.sp
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaDetailDialog(
  media: MediaCapture, 
  onDismiss: () -> Unit,
  onRequestFootage: () -> Unit,
  liveKitToken: String?,
  liveKitUrl: String?,
  onCloseFootage: () -> Unit
) {
  val context = LocalContext.current
  AlertDialog(
    onDismissRequest = {
        onCloseFootage()
        onDismiss()
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
    modifier = Modifier.fillMaxWidth().padding(16.dp),
    content = {
      GlassCard(
        modifier = Modifier.fillMaxWidth().wrapContentHeight(),
        padding = 16.dp
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(8.dp),
          horizontalAlignment = Alignment.CenterHorizontally
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = media.type.replaceFirstChar { it.uppercase() } + " Detail",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
            IconButton(onClick = onDismiss) {
              Icon(Icons.Default.Close, contentDescription = "Close")
            }
          }
          Spacer(modifier = Modifier.height(16.dp))

          when (media.type) {
            "screenshot", "photo", "camera" -> {
              AsyncImage(
                model = media.storageUrl,
                contentDescription = null,
                modifier = Modifier
                  .fillMaxWidth()
                  .heightIn(max = 400.dp)
                  .clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Fit
              )
            }
            "video", "recording" -> {
              val exoPlayer = remember {
                ExoPlayer.Builder(context).build().apply {
                  val mediaItem = MediaItem.fromUri(media.storageUrl)
                  setMediaItem(mediaItem)
                  prepare()
                }
              }
              DisposableEffect(Unit) {
                onDispose {
                  exoPlayer.release()
                }
              }
              AndroidView(
                factory = { ctx ->
                  PlayerView(ctx).apply {
                    player = exoPlayer
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .aspectRatio(16f / 9f)
                  .clip(RoundedCornerShape(8.dp))
              )
            }
            "audio", "ambient" -> {
              val mediaPlayer = remember { MediaPlayer() }
              var isPrepared by remember { mutableStateOf(false) }
              var isPlaying by remember { mutableStateOf(false) }

              LaunchedEffect(media.storageUrl) {
                try {
                  mediaPlayer.setDataSource(media.storageUrl)
                  mediaPlayer.setOnPreparedListener {
                    isPrepared = true
                  }
                  mediaPlayer.prepareAsync()
                } catch (e: Exception) {
                  Log.e("MediaVaultScreen", "Error preparing audio source", e)
                }
              }

              DisposableEffect(Unit) {
                onDispose {
                  mediaPlayer.release()
                }
              }

              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.VolumeUp,
                  contentDescription = "Audio Player",
                  modifier = Modifier.size(64.dp),
                  tint = BluePrimary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.Center,
                  modifier = Modifier.fillMaxWidth()
                ) {
                  IconButton(
                    onClick = {
                      if (isPlaying) {
                        mediaPlayer.pause()
                        isPlaying = false
                      } else {
                        if (isPrepared) {
                          mediaPlayer.start()
                          isPlaying = true
                        }
                      }
                    },
                    enabled = isPrepared,
                    modifier = Modifier.size(56.dp)
                  ) {
                    Icon(
                      imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                      contentDescription = if (isPlaying) "Pause" else "Play",
                      tint = if (isPrepared) BluePrimary else Color.Gray,
                      modifier = Modifier.size(40.dp)
                    )
                  }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = if (isPrepared) "Ready to play" else "Loading...",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
            }
          }
          Spacer(modifier = Modifier.height(16.dp))
          Text(
            text = "Triggered by: ${media.triggeredBy.ifEmpty { "System" }}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Text(
            text = "Size: ${media.fileSize / 1024} KB",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
          Spacer(modifier = Modifier.height(16.dp))
          
          if (liveKitToken != null && liveKitUrl != null) {
              Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
                  com.safenest.parent.presentation.live.LiveStreamScreen(
                      url = liveKitUrl,
                      token = liveKitToken,
                      modifier = Modifier.fillMaxSize()
                  )
                  IconButton(
                      onClick = onCloseFootage,
                      modifier = Modifier.align(Alignment.TopEnd)
                  ) {
                      Icon(Icons.Default.Close, contentDescription = "Close stream", tint = Color.White)
                  }
              }
          } else {
              Button(
                  onClick = onRequestFootage,
                  modifier = Modifier.fillMaxWidth(),
                  colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
              ) {
                  Icon(Icons.Default.VideoCall, contentDescription = null)
                  Spacer(Modifier.width(8.dp))
                  Text("Request Footage")
              }
          }
        }
      }
    }
  )
}