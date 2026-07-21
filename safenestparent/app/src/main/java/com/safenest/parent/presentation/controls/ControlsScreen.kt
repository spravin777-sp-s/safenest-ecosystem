@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.animation.ExperimentalAnimationApi::class)

package com.safenest.parent.presentation.controls

import android.media.MediaPlayer
import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.safenest.parent.data.models.MediaCapture
import com.safenest.parent.data.models.Command
import com.safenest.parent.ui.components.*
import com.safenest.parent.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalAnimationApi::class)
@Composable
fun ControlsScreen(
  viewModel: ControlsViewModel = hiltViewModel(),
  onNavigateToLive: (String) -> Unit = {}
) {
  val commandStatuses by viewModel.commandStatuses.collectAsState()
  val capturedUrl by viewModel.capturedMediaUrl.collectAsState()
  val liveStatus by viewModel.liveStatus.collectAsState(initial = com.safenest.parent.data.models.ChildStatus())

  // Subscreen data
  val screenshots by viewModel.screenshots.collectAsState()
  val cameraPhotos by viewModel.cameraPhotos.collectAsState()
  val ambientRecords by viewModel.ambientRecords.collectAsState()
  val typeHistories by viewModel.typeHistories.collectAsState()
  val isDataLoading by viewModel.isDataLoading.collectAsState()

  // Navigation state
  var activeSubScreen by remember { mutableStateOf<String?>(null) }

  // Dialog & Input state
  var activeMediaUrl by remember { mutableStateOf<String?>(null) }
  var sendAlertText by remember { mutableStateOf("") }
  var sendAlertStyle by remember { mutableStateOf("notification") }
  var lockWarningText by remember { mutableStateOf("") }
  var ambientDuration by remember { mutableStateOf(30) }
  var soundDuration by remember { mutableStateOf(10) }
  var soundType by remember { mutableStateOf("alarm") }

  // MediaPlayer for ambient playback
  var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
  var playingAudioUrl by remember { mutableStateOf<String?>(null) }

  fun playAudio(url: String) {
    try {
      if (playingAudioUrl == url) {
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
        playingAudioUrl = null
      } else {
        mediaPlayer?.release()
        mediaPlayer = MediaPlayer().apply {
          setDataSource(url)
          prepareAsync()
          setOnPreparedListener { start() }
          setOnCompletionListener {
            playingAudioUrl = null
            mediaPlayer = null
          }
        }
        playingAudioUrl = url
      }
    } catch (e: Exception) {
      e.printStackTrace()
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      mediaPlayer?.stop()
      mediaPlayer?.release()
      mediaPlayer = null
    }
  }

  LaunchedEffect(activeSubScreen) {
    activeSubScreen?.let { type ->
      val commandType = when (type) {
        "screenshot" -> "screenshot"
        "camera" -> "cameraSnapshot"
        "ambient" -> "ambientRecord"
        "lock" -> "lockDevice"
        "alert" -> "sendAlert"
        "sound" -> "playSound"
        "location" -> "requestLocation"
        "rules" -> "updateRules"
        "sync" -> "forceSync"
        else -> type
      }
      viewModel.loadSubscreenData(commandType)
    }
  }

  
    Scaffold(
      topBar = {
        LargeTopAppBar(
          title = {
            Text(
              text = when (activeSubScreen) {
                null -> "Remote Control"
                "screenshot" -> "Screenshot Vault"
                "camera" -> "Camera Eye"
                "ambient" -> "Ambient Voice"
                "lock" -> "Security Lock"
                "alert" -> "Screen Broadcaster"
                "sound" -> "Device Locator"
                "location" -> "GPS Tracer"
                "rules" -> "Restrictions Guard"
                "sync" -> "Operations Sync"
                "live" -> "Live Activity"
                else -> "Controls"
              },
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onBackground
            )
          },
          navigationIcon = {
            if (activeSubScreen != null) {
              IconButton(
                onClick = { activeSubScreen = null },
                modifier = Modifier
                  .padding(8.dp)
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.3f))
              ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimaryText)
              }
            }
          },
          colors = TopAppBarDefaults.largeTopAppBarColors(
            containerColor = Color.Transparent
          )
        )
      },
      containerColor = Color.Transparent
    ) { padding ->
      AnimatedContent(
        targetState = activeSubScreen,
        transitionSpec = {
          if (targetState != null) {
            slideInHorizontally { width -> width } + fadeIn() with
                slideOutHorizontally { width -> -width } + fadeOut()
          } else {
            slideInHorizontally { width -> -width } + fadeIn() with
                slideOutHorizontally { width -> width } + fadeOut()
          }
        },
        modifier = Modifier.padding(padding)
      ) { screen ->
        when (screen) {
          null -> {
            // Main control center options
            LazyColumn(
              contentPadding = PaddingValues(16.dp),
              verticalArrangement = Arrangement.spacedBy(16.dp),
              modifier = Modifier.fillMaxSize()
            ) {
              item {
                Text(
                  text = "Capture Features",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground,
                  modifier = Modifier.padding(bottom = 4.dp)
                )
              }
              item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Screenshot,
                    title = "Screenshot",
                    description = "Take remote snaps",
                    color = BluePrimary,
                    onClick = { activeSubScreen = "screenshot" }
                  )
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Videocam,
                    title = "Live Activity Stream",
                    description = "Real-time access",
                    color = RedDanger,
                    onClick = { activeSubScreen = "live" }
                  )
                }
              }
              item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.CameraAlt,
                    title = "Camera Photo",
                    description = "Capture surroundings",
                    color = PurpleAI,
                    onClick = { activeSubScreen = "camera" }
                  )
                }
              }
              item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Mic,
                    title = "Ambient Voice",
                    description = "Listen to ambient audio",
                    color = TealInfo,
                    onClick = { activeSubScreen = "ambient" }
                  )
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Sync,
                    title = "Operations Sync",
                    description = "System tools & video",
                    color = GreenSuccess,
                    onClick = { activeSubScreen = "sync" }
                  )
                }
              }

              item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Security & Control",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground,
                  modifier = Modifier.padding(bottom = 4.dp)
                )
              }
              item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Lock,
                    title = "Security Lock",
                    description = "Immediate lock phone",
                    color = RedDanger,
                    onClick = { activeSubScreen = "lock" }
                  )
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.NotificationsActive,
                    title = "Screen Alerts",
                    description = "Broadcast alert messages",
                    color = OrangeWarning,
                    onClick = { activeSubScreen = "alert" }
                  )
                }
              }
              item {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.VolumeUp,
                    title = "Device Locator",
                    description = "Ring louder sounds",
                    color = GreenSuccess,
                    onClick = { activeSubScreen = "sound" }
                  )
                  GlassMenuCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.LocationOn,
                    title = "GPS Tracer",
                    description = "Live location tracking",
                    color = BluePrimary,
                    onClick = { activeSubScreen = "location" }
                  )
                }
              }

              item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = "Policy Management",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onBackground,
                  modifier = Modifier.padding(bottom = 4.dp)
                )
              }
              item {
                GlassMenuCard(
                  icon = Icons.Default.Block,
                  title = "Policy restrictions & Rules Profile",
                  description = "Toggle instant internet block, app block rules, and update rules profile",
                  color = RedDanger,
                  onClick = { activeSubScreen = "rules" }
                )
              }
            }
          }

          "screenshot" -> {
            ScreenshotSubscreen(
              viewModel = viewModel,
              screenshots = screenshots,
              isLoading = isDataLoading,
              commandStatus = commandStatuses["screenshot"] ?: CommandStatus.Idle,
              onBack = { activeSubScreen = null },
              onViewImage = { activeMediaUrl = it }
            )
          }

          "camera" -> {
            CameraSubscreen(
              viewModel = viewModel,
              cameraPhotos = cameraPhotos,
              isLoading = isDataLoading,
              commandStatus = commandStatuses["cameraSnapshot"] ?: CommandStatus.Idle,
              onBack = { activeSubScreen = null },
              onViewImage = { activeMediaUrl = it }
            )
          }

          "ambient" -> {
            AmbientSubscreen(
              viewModel = viewModel,
              ambientRecords = ambientRecords,
              isLoading = isDataLoading,
              commandStatus = commandStatuses["ambientRecord"] ?: CommandStatus.Idle,
              ambientDuration = ambientDuration,
              onDurationChange = { ambientDuration = it },
              playingAudioUrl = playingAudioUrl,
              onPlayAudio = { playAudio(it) },
              onBack = { activeSubScreen = null }
            )
          }

          "lock" -> {
            LockSubscreen(
              viewModel = viewModel,
              typeHistory = typeHistories["lockDevice"] ?: emptyList(),
              isLoading = isDataLoading,
              commandStatus = commandStatuses["lockDevice"] ?: CommandStatus.Idle,
              lockWarningText = lockWarningText,
              onWarningTextChange = { lockWarningText = it },
              onBack = { activeSubScreen = null }
            )
          }

          "alert" -> {
            AlertSubscreen(
              viewModel = viewModel,
              typeHistory = typeHistories["sendAlert"] ?: emptyList(),
              isLoading = isDataLoading,
              commandStatus = commandStatuses["sendAlert"] ?: CommandStatus.Idle,
              sendAlertText = sendAlertText,
              onAlertTextChange = { sendAlertText = it },
              sendAlertStyle = sendAlertStyle,
              onAlertStyleChange = { sendAlertStyle = it },
              onBack = { activeSubScreen = null }
            )
          }

          "sound" -> {
            SoundSubscreen(
              viewModel = viewModel,
              typeHistory = typeHistories["playSound"] ?: emptyList(),
              isLoading = isDataLoading,
              commandStatus = commandStatuses["playSound"] ?: CommandStatus.Idle,
              soundDuration = soundDuration,
              onSoundDurationChange = { soundDuration = it },
              soundType = soundType,
              onSoundTypeChange = { soundType = it },
              onBack = { activeSubScreen = null }
            )
          }

          "location" -> {
            LocationSubscreen(
              viewModel = viewModel,
              typeHistory = typeHistories["requestLocation"] ?: emptyList(),
              isLoading = isDataLoading,
              commandStatus = commandStatuses["requestLocation"] ?: CommandStatus.Idle,
              liveStatus = liveStatus,
              onBack = { activeSubScreen = null }
            )
          }

          "rules" -> {
            RulesSubscreen(
              viewModel = viewModel,
              typeHistory = typeHistories["updateRules"] ?: emptyList(),
              isLoading = isDataLoading,
              commandStatusInternet = commandStatuses["blockInternet"] ?: CommandStatus.Idle,
              commandStatusApps = commandStatuses["setAppBlock"] ?: CommandStatus.Idle,
              commandStatusRules = commandStatuses["updateRules"] ?: CommandStatus.Idle,
              onBack = { activeSubScreen = null }
            )
          }

          "sync" -> {
            SyncSubscreen(
              viewModel = viewModel,
              typeHistory = typeHistories["forceSync"] ?: emptyList(),
              videoHistory = typeHistories["screenRecord"] ?: emptyList(),
              isLoading = isDataLoading,
              commandStatusSync = commandStatuses["forceSync"] ?: CommandStatus.Idle,
              commandStatusVideo = commandStatuses["screenRecord"] ?: CommandStatus.Idle,
              onBack = { activeSubScreen = null }
            )
          }

          "live" -> {
            LiveActivitySubscreen(
              viewModel = viewModel,
              onNavigateToLive = onNavigateToLive,
              onBack = { activeSubScreen = null }
            )
          }
        }
      }
    }

  // Full screen view dialog for screenshots / photos
  if (activeMediaUrl != null) {
    Dialog(onDismissRequest = { activeMediaUrl = null }) {
      GlassCard(
        modifier = Modifier
          .fillMaxWidth()
          .wrapContentHeight()
          .padding(8.dp),
        padding = 12.dp
      ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          AsyncImage(
            model = activeMediaUrl,
            contentDescription = "Full Capture Preview",
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(0.7f)
              .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Fit
          )
          Spacer(modifier = Modifier.height(16.dp))
          Button(
            onClick = { activeMediaUrl = null },
            colors = ButtonDefaults.buttonColors(containerColor = Primary)
          ) {
            Text("Close Preview", color = Color.White)
          }
        }
      }
    }
  }
}

@Composable
fun GlassMenuCard(
  icon: ImageVector,
  title: String,
  description: String,
  modifier: Modifier = Modifier,
  color: Color = BluePrimary,
  onClick: () -> Unit
) {
  GlassCard(
    modifier = modifier,
    onClick = onClick,
    padding = 16.dp
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier.fillMaxWidth()
    ) {
      Box(
        modifier = Modifier
          .size(56.dp)
          .clip(RoundedCornerShape(20.dp))
          .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
      ) {
        Icon(
          icon,
          contentDescription = title,
          tint = color,
          modifier = Modifier.size(28.dp)
        )
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground
      )
      Text(
        description,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        fontSize = 11.sp
      )
    }
  }

}

@Composable
fun SubscreenStatusBanner(status: CommandStatus, onDismiss: () -> Unit) {
  val (color, message) = when (status) {
    is CommandStatus.Sending -> Pair(Primary, "Sending command message to child device...")
    is CommandStatus.Sent -> Pair(AccentBlue, "Wake-up signal transmitted. Waiting for child response...")
    is CommandStatus.Done -> Pair(GreenSuccess, "Command completed successfully!")
    is CommandStatus.Failed -> Pair(RedDanger, "Execution failed: ${status.error}")
    else -> Pair(Color.Transparent, "")
  }

  if (status != CommandStatus.Idle) {
    Surface(
      color = color.copy(alpha = 0.12f),
      shape = RoundedCornerShape(12.dp),
      border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          if (status is CommandStatus.Sending || status is CommandStatus.Sent) {
            IosLoadingSpinner(modifier = Modifier.size(16.dp), color = color)
          } else {
            Icon(
              imageVector = if (status is CommandStatus.Done) Icons.Default.CheckCircle else Icons.Default.Error,
              contentDescription = null,
              tint = color,
              modifier = Modifier.size(18.dp)
            )
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(message, color = MaterialTheme.colorScheme.onBackground, style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }

}

@Composable
fun ScreenshotSubscreen(
  viewModel: ControlsViewModel,
  screenshots: List<MediaCapture>,
  isLoading: Boolean,
  commandStatus: CommandStatus,
  onBack: () -> Unit,
  onViewImage: (String) -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Request Screenshot Capture", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Triggers a live screen capture on the child's device and uploads it securely to this vault.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
          onClick = { viewModel.takeScreenshot() },
          colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatus is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Requesting screenshot...", color = Color.White)
          } else {
            Icon(Icons.Default.Screenshot, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Capture Screen Now", color = Color.White)
          }
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }

    item {
      Text("Captured Screenshot History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && screenshots.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = Primary)
        }
      }
    } else if (screenshots.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Screenshots Found", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Trigger your first screen capture above.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      val rows = screenshots.chunked(2)
      items(rows) { rowItems ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
          for (item in rowItems) {
            Box(modifier = Modifier.weight(1f)) {
              ScreenshotCard(media = item, onClick = onViewImage)
            }
          }
          if (rowItems.size < 2) {
            Box(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }

}

@Composable
fun ScreenshotCard(media: MediaCapture, onClick: (String) -> Unit) {
  val dateText = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(media.timestamp))
  GlassCard(
    padding = 8.dp,
    onClick = { onClick(media.storageUrl) }
  ) {
    Column {
      AsyncImage(
        model = media.thumbnailUrl.ifEmpty { media.storageUrl },
        contentDescription = "Screenshot",
        contentScale = ContentScale.Crop,
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(0.85f)
          .clip(RoundedCornerShape(16.dp))
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(dateText, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
      Text(
        text = if (media.fileSize > 0) "${media.fileSize / 1024} KB" else "Auto Triggered",
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 10.sp
      )
    }
  }

}

@Composable
fun CameraSubscreen(
  viewModel: ControlsViewModel,
  cameraPhotos: List<MediaCapture>,
  isLoading: Boolean,
  commandStatus: CommandStatus,
  onBack: () -> Unit,
  onViewImage: (String) -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Request Camera Snapshot", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Initiate a background snapshot from the front or back camera of your child's mobile.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = { viewModel.captureCamera(useFront = true) },
            colors = ButtonDefaults.buttonColors(containerColor = PurpleAI),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Front Cam", color = Color.White)
          }
          Button(
            onClick = { viewModel.captureCamera(useFront = false) },
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back Cam", color = Color.White)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = { viewModel.scheduledCamera(intervalSec = 3600, totalCaptures = 24, useFront = true) },
            colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Schedule", color = Color.White)
          }
          Button(
            onClick = { viewModel.scheduledVideo(durationSec = 30, captureFront = true, captureBack = true) },
            colors = ButtonDefaults.buttonColors(containerColor = TealInfo),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Dual Video", color = Color.White)
          }
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }

    item {
      Text("Captured Camera Snapshots", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && cameraPhotos.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = Primary)
        }
      }
    } else if (cameraPhotos.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Camera, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Snapshots Found", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Trigger a remote front or back snapshot above.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      val rows = cameraPhotos.chunked(2)
      items(rows) { rowItems ->
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
          for (item in rowItems) {
            Box(modifier = Modifier.weight(1f)) {
              ScreenshotCard(media = item, onClick = onViewImage)
            }
          }
          if (rowItems.size < 2) {
            Box(modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }

}

@Composable
fun AmbientSubscreen(
  viewModel: ControlsViewModel,
  ambientRecords: List<MediaCapture>,
  isLoading: Boolean,
  commandStatus: CommandStatus,
  ambientDuration: Int,
  onDurationChange: (Int) -> Unit,
  playingAudioUrl: String?,
  onPlayAudio: (String) -> Unit,
  onBack: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Request Ambient Sound Recording", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Record the live microphone feed from the child device for auditing safety.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text("Recording Duration: $ambientDuration seconds", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Slider(
          value = ambientDuration.toFloat(),
          onValueChange = { onDurationChange(it.toInt()) },
          valueRange = 10f..120f,
          steps = 7,
          colors = SliderDefaults.colors(thumbColor = TealInfo, activeTrackColor = TealInfo)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
          onClick = { viewModel.recordAmbient(ambientDuration) },
          colors = ButtonDefaults.buttonColors(containerColor = TealInfo),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatus is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Requesting recording...", color = Color.White)
          } else {
            Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Start Recording Now", color = Color.White)
          }
        }

      }
    }

    item {
      var scheduleAmbientInterval by remember { mutableStateOf(60) }
      var scheduleAmbientCount by remember { mutableStateOf(5) }
      var scheduleAmbientDuration by remember { mutableStateOf(10) }

      GlassCard(padding = 16.dp) {
        Text("Schedule Ambient Recordings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Record audio automatically on a recurring schedule.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text("Interval:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
           listOf(30 to "30s", 60 to "1m", 300 to "5m", 3600 to "1h").forEach { (sec, label) ->
               FilterChip(selected = scheduleAmbientInterval == sec, onClick = { scheduleAmbientInterval = sec }, label = { Text(label) })
           }
        }

        Text("Total Recordings:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
           listOf(5, 10, 24).forEach { count ->
               FilterChip(selected = scheduleAmbientCount == count, onClick = { scheduleAmbientCount = count }, label = { Text("$count") })
           }
        }

        Text("Duration per recording:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp)) {
           listOf(10 to "10s", 30 to "30s", 60 to "1m").forEach { (sec, label) ->
               FilterChip(selected = scheduleAmbientDuration == sec, onClick = { scheduleAmbientDuration = sec }, label = { Text(label) })
           }
        }

        Button(
          onClick = { viewModel.scheduledAmbient(scheduleAmbientInterval, scheduleAmbientCount, scheduleAmbientDuration) },
          colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Schedule Recordings", color = Color.White)
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }

    item {
      Text("Recorded Ambient Audio Clips", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && ambientRecords.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = TealInfo)
        }
      }
    } else if (ambientRecords.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.MicOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Ambient Logs Found", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Request audio recordings to capture their environment sound.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(ambientRecords) { audio ->
        AudioRecordCard(
          media = audio,
          isPlaying = playingAudioUrl == audio.storageUrl,
          onPlayClick = { onPlayAudio(audio.storageUrl) }
        )
      }
    }
  }

}

@Composable
fun AudioRecordCard(media: MediaCapture, isPlaying: Boolean, onPlayClick: () -> Unit) {
  val dateText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(media.timestamp))
  GlassCard(
    padding = 12.dp,
    onClick = onPlayClick
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
        Box(
          modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(TealInfo.copy(alpha = 0.15f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = null,
            tint = TealInfo,
            modifier = Modifier.size(24.dp)
          )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
          Text("Audio Recording Log", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
          Text(dateText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        Text("${media.durationSeconds}s duration", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text(
          text = if (media.fileSize > 0) "${media.fileSize / 1024} KB" else "Remote Sync",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          fontSize = 10.sp
        )
      }
    }
  }

}

@Composable
fun LockSubscreen(
  viewModel: ControlsViewModel,
  typeHistory: List<Command>,
  isLoading: Boolean,
  commandStatus: CommandStatus,
  lockWarningText: String,
  onWarningTextChange: (String) -> Unit,
  onBack: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Immediate Lock Screen Policy", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Instantly locks the device's launcher, preventing app access. Displays a custom parent alert message.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
          value = lockWarningText,
          onValueChange = onWarningTextChange,
          label = { Text("Display Lock Message") },
          placeholder = { Text("Enter study warning message...") },
          modifier = Modifier.fillMaxWidth(),
          colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = RedDanger,
            focusedLabelColor = RedDanger,
            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
            containerColor = Color.White.copy(alpha = 0.2f)
          )
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
          onClick = {
            viewModel.sendCommand("lockDevice", mapOf("message" to lockWarningText))
          },
          colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatus is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Locking child device...", color = Color.White)
          } else {
            Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Lock Screen Now", color = Color.White)
          }
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }

    item {
      Text("Lock Actions History Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && typeHistory.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = RedDanger)
        }
      }
    } else if (typeHistory.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Locks Registered", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Your lock commands will show historical tracks here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(typeHistory) { cmd ->
        CommandHistoryItemCard(cmd = cmd, accentColor = RedDanger)
      }
    }
  }

}

@Composable
fun CommandHistoryItemCard(cmd: Command, accentColor: Color) {
  val dateText = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(Date(cmd.createdAt))
  val statusColor = when (cmd.status) {
    "done" -> GreenSuccess
    "failed" -> RedDanger
    else -> OrangeWarning
  }
  val statusLabel = when (cmd.status) {
    "done" -> "Completed"
    "failed" -> "Failed"
    else -> "Pending"
  }
  
  GlassCard(
    padding = 12.dp
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Box(
            modifier = Modifier
              .size(8.dp)
              .clip(CircleShape)
              .background(accentColor)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Command: ${cmd.type.uppercase()}",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
          )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(dateText, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        
        // Show parameters if exists
        val msg = cmd.params["message"] as? String
        if (!msg.isNullOrBlank()) {
          Spacer(modifier = Modifier.height(4.dp))
          Text(
            text = "Message: \"$msg\"",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = accentColor
          )
        }
      }
      
      Box(
        modifier = Modifier
          .clip(RoundedCornerShape(8.dp))
          .background(statusColor.copy(alpha = 0.15f))
          .padding(horizontal = 8.dp, vertical = 4.dp)
      ) {
        Text(
          statusLabel,
          style = MaterialTheme.typography.labelSmall,
          color = statusColor,
          fontWeight = FontWeight.Bold
        )
      }
    }
  }

}

@Composable
fun AlertSubscreen(
  viewModel: ControlsViewModel,
  typeHistory: List<Command>,
  isLoading: Boolean,
  commandStatus: CommandStatus,
  sendAlertText: String,
  onAlertTextChange: (String) -> Unit,
  sendAlertStyle: String,
  onAlertStyleChange: (String) -> Unit,
  onBack: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Broadcast Screen Notification Alert", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Sends a high-priority alert immediately visible on the child device's screen layout.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
          value = sendAlertText,
          onValueChange = onAlertTextChange,
          label = { Text("Display Alert Message") },
          placeholder = { Text("Enter prompt notification alert message...") },
          modifier = Modifier.fillMaxWidth(),
          colors = TextFieldDefaults.outlinedTextFieldColors(
            focusedBorderColor = OrangeWarning,
            focusedLabelColor = OrangeWarning,
            unfocusedBorderColor = Color.White.copy(alpha = 0.4f),
            containerColor = Color.White.copy(alpha = 0.2f)
          )
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text("Alert Style Mode", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
          listOf("notification" to "Notification", "banner" to "Banner", "dialog" to "Dialog Window").forEach { (styleKey, label) ->
            val isSelected = styleKey == sendAlertStyle
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) OrangeWarning else Color.White.copy(alpha = 0.2f))
                .border(1.dp, if (isSelected) OrangeWarning else Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .clickable { onAlertStyleChange(styleKey) }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) Color.White else PrimaryText,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            }
          }
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
          onClick = {
            viewModel.sendCommand("sendAlert", mapOf("message" to sendAlertText, "style" to sendAlertStyle))
          },
          colors = ButtonDefaults.buttonColors(containerColor = OrangeWarning),
          enabled = commandStatus !is CommandStatus.Sending && sendAlertText.isNotBlank(),
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatus is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sending alert message...", color = Color.White)
          } else {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Broadcast Alert Now", color = Color.White)
          }
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }

    item {
      Text("Alerts History Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && typeHistory.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = OrangeWarning)
        }
      }
    } else if (typeHistory.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.NotificationsOff, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Alerts Broadcasted", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Sent alerts statistics will stack up here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(typeHistory) { cmd ->
        CommandHistoryItemCard(cmd = cmd, accentColor = OrangeWarning)
      }
    }
  }

}

@Composable
fun SoundSubscreen(
  viewModel: ControlsViewModel,
  typeHistory: List<Command>,
  isLoading: Boolean,
  commandStatus: CommandStatus,
  soundDuration: Int,
  onSoundDurationChange: (Int) -> Unit,
  soundType: String,
  onSoundTypeChange: (String) -> Unit,
  onBack: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Play Locator Ringer Sound", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Forces the child device to play a loud locator alarm sound (even if set to silent or vibrate mode).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text("Sound Duration: $soundDuration seconds", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Slider(
          value = soundDuration.toFloat(),
          onValueChange = { onSoundDurationChange(it.toInt()) },
          valueRange = 5f..60f,
          steps = 10,
          colors = SliderDefaults.colors(thumbColor = GreenSuccess, activeTrackColor = GreenSuccess)
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Text("Sound Pitch Style", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
        ) {
          listOf("alarm" to "Alarm Ringer", "siren" to "Siren", "chime" to "High Chime").forEach { (typeKey, label) ->
            val isSelected = typeKey == soundType
            Box(
              modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .background(if (isSelected) GreenSuccess else Color.White.copy(alpha = 0.2f))
                .border(1.dp, if (isSelected) GreenSuccess else Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                .clickable { onSoundTypeChange(typeKey) }
                .padding(vertical = 8.dp),
              contentAlignment = Alignment.Center
            ) {
              Text(
                label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) Color.White else PrimaryText,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
              )
            }
          }
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
          onClick = {
            viewModel.sendCommand("playSound", mapOf("durationSeconds" to soundDuration, "soundType" to soundType))
          },
          colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatus is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Transmitting sound trigger...", color = Color.White)
          } else {
            Icon(Icons.Default.VolumeUp, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Trigger Locator Alarm Now", color = Color.White)
          }
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }

    item {
      Text("Ring Action Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && typeHistory.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = GreenSuccess)
        }
      }
    } else if (typeHistory.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.VolumeMute, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Sounds Played Yet", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Locator trigger records will appear inside this list.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(typeHistory) { cmd ->
        CommandHistoryItemCard(cmd = cmd, accentColor = GreenSuccess)
      }
    }
  }

}

@Composable
fun LocationSubscreen(
  viewModel: ControlsViewModel,
  typeHistory: List<Command>,
  isLoading: Boolean,
  commandStatus: CommandStatus,
  liveStatus: com.safenest.parent.data.models.ChildStatus,
  onBack: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Request GPS Location Update", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Queries the device's high-accuracy location sensor to display their current position on the map below.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Button(
          onClick = { viewModel.requestLocation() },
          colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatus is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Querying GPS coordinates...", color = Color.White)
          } else {
            Icon(Icons.Default.LocationOn, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Track Live Position Now", color = Color.White)
          }
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }

    item {
      Text("Live Location Tracker Map", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    item {
      val liveLat = liveStatus.latitude
      val liveLng = liveStatus.longitude
      val hasCoords = liveLat != 0.0 && liveLng != 0.0
      
      GlassCard(modifier = Modifier.fillMaxWidth().height(260.dp), padding = 8.dp) {
        if (hasCoords) {
          OsmMapView(
            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
            childLocation = LatLng(liveLat, liveLng)
          )
        } else {
          Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
              CircularProgressIndicator(color = BluePrimary)
              Spacer(modifier = Modifier.height(12.dp))
              Text("Resolving satellite lock for location...", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall)
            }
          }
        }
      }
    }

    item {
      Text("GPS Requests History Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && typeHistory.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = BluePrimary)
        }
      }
    } else if (typeHistory.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No GPS History Registered", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Transmitted tracking logs will be summarized here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(typeHistory) { cmd ->
        CommandHistoryItemCard(cmd = cmd, accentColor = BluePrimary)
      }
    }
  }

}

@Composable
fun RulesSubscreen(
  viewModel: ControlsViewModel,
  typeHistory: List<Command>,
  isLoading: Boolean,
  commandStatusInternet: CommandStatus,
  commandStatusApps: CommandStatus,
  commandStatusRules: CommandStatus,
  onBack: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Device Security Restriction Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Manage hardware configurations, force policies, or sync global security profiles.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Block Internet Row
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Block All Internet Traffic", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("Cuts off cellular and wifi connections.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Button(
            onClick = { viewModel.blockInternet(true) },
            colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
            enabled = commandStatusInternet !is CommandStatus.Sending
          ) {
            if (commandStatusInternet is CommandStatus.Sending) {
              IosLoadingSpinner(color = Color.White)
            } else {
              Text("Block Traffic")
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        
        // Block Apps Row
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Block All Application Runs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("Prevents opening any non-system apps.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Button(
            onClick = { viewModel.blockAllApps(true) },
            colors = ButtonDefaults.buttonColors(containerColor = OrangeWarning),
            enabled = commandStatusApps !is CommandStatus.Sending
          ) {
            if (commandStatusApps is CommandStatus.Sending) {
              IosLoadingSpinner(color = Color.White)
            } else {
              Text("Block Apps")
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color.White.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(12.dp))

        // Update Rules Profile
        Button(
          onClick = { viewModel.updateChildRules() },
          colors = ButtonDefaults.buttonColors(containerColor = TealInfo),
          enabled = commandStatusRules !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatusRules is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sending rules refresh request...", color = Color.White)
          } else {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Force Synchronize Rules Profile", color = Color.White)
          }
        }
      }
    }

    item {
      Text("Restriction Updates History Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && typeHistory.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = TealInfo)
        }
      }
    } else if (typeHistory.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Profile Synchronizations", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Rule synchronization history will populate here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(typeHistory) { cmd ->
        CommandHistoryItemCard(cmd = cmd, accentColor = TealInfo)
      }
    }
  }

}

@Composable
fun SyncSubscreen(
  viewModel: ControlsViewModel,
  typeHistory: List<Command>,
  videoHistory: List<Command>,
  isLoading: Boolean,
  commandStatusSync: CommandStatus,
  commandStatusVideo: CommandStatus,
  onBack: () -> Unit
) {
  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Device Force Synchronization", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Forces the child application daemon to upload all pending monitoring logs (calls, SMS, app sessions) to Firestore right now.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
          onClick = { viewModel.forceSync() },
          colors = ButtonDefaults.buttonColors(containerColor = GreenSuccess),
          enabled = commandStatusSync !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatusSync is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Requesting DB upload sync...", color = Color.White)
          } else {
            Icon(Icons.Default.Sync, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Force Database Upload Now", color = Color.White)
          }
        }
      }
    }

    item {
      GlassCard(padding = 16.dp) {
        Text("Background Video Screen Recording", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Requests a silent, background screen video capture for 30 seconds to capture their direct context.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
          onClick = { viewModel.sendCommand("screenRecord", mapOf("durationSeconds" to 30)) },
          colors = ButtonDefaults.buttonColors(containerColor = PurpleAI),
          enabled = commandStatusVideo !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatusVideo is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Initiating video capture...", color = Color.White)
          } else {
            Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Record 30s Screen Video", color = Color.White)
          }
        }
      }
    }

    item {
      Text("System Sync Action Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && typeHistory.isEmpty() && videoHistory.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = GreenSuccess)
        }
      }
    } else {
      val mergedHistory = (typeHistory + videoHistory).sortedByDescending { it.createdAt }
      if (mergedHistory.isEmpty()) {
        item {
          GlassCard(padding = 24.dp) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
              Icon(Icons.Default.History, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
              Spacer(modifier = Modifier.height(12.dp))
              Text("No sync history or manual commands recorded yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
          }
        }
      } else {
        items(mergedHistory.take(20)) { log ->
            GlassCard(padding = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = GreenSuccess, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(text = (log.params["action"] as? String)?.uppercase() ?: "ACTION", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text(log.status, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
      }
    }
  }
}

@Composable
fun SecuritySubscreen(
    viewModel: ControlsViewModel,
    commandStatusInternet: CommandStatus,
    commandStatusApps: CommandStatus,
    commandStatusRules: CommandStatus,
    isLoading: Boolean,
    typeHistory: List<Command>,
    onBack: () -> Unit
) {
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
      modifier = Modifier.fillMaxSize()
    ) {
      item {
      GlassCard(padding = 16.dp) {
        Text("Device Security Restriction Rules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Manage hardware configurations, force policies, or sync global security profiles.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Block Internet Row
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Block All Internet Traffic", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("Cuts off cellular and wifi connections.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Button(
            onClick = { viewModel.blockInternet(true) },
            colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
            enabled = commandStatusInternet !is CommandStatus.Sending
          ) {
            if (commandStatusInternet is CommandStatus.Sending) {
              IosLoadingSpinner(color = Color.White)
            } else {
              Text("Block Traffic")
            }
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        
        // Block Apps Row
        Row(
          modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text("Block All Application Runs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text("Prevents opening any non-system apps.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
          Button(
            onClick = { viewModel.blockAllApps(true) },
            colors = ButtonDefaults.buttonColors(containerColor = OrangeWarning),
            enabled = commandStatusApps !is CommandStatus.Sending
          ) {
            if (commandStatusApps is CommandStatus.Sending) {
              IosLoadingSpinner(color = Color.White)
            } else {
              Text("Block Apps")
            }
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider(color = Color.White.copy(alpha = 0.2f))
        Spacer(modifier = Modifier.height(12.dp))

        // Update Rules Profile
        Button(
          onClick = { viewModel.updateChildRules() },
          colors = ButtonDefaults.buttonColors(containerColor = TealInfo),
          enabled = commandStatusRules !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          if (commandStatusRules is CommandStatus.Sending) {
            IosLoadingSpinner(color = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sending rules refresh request...", color = Color.White)
          } else {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Force Synchronize Rules Profile", color = Color.White)
          }
        }
      }
    }

    item {
      Text("Restriction Updates History Logs", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
    }

    if (isLoading && typeHistory.isEmpty()) {
      item {
        Box(modifier = Modifier.fillMaxWidth().height(100.dp), contentAlignment = Alignment.Center) {
          CircularProgressIndicator(color = TealInfo)
        }
      }
    } else if (typeHistory.isEmpty()) {
      item {
        GlassCard(padding = 24.dp) {
          Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Security, contentDescription = null, modifier = Modifier.size(48.dp), tint = TextMuted)
            Spacer(modifier = Modifier.height(12.dp))
            Text("No Profile Synchronizations", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onBackground)
            Text("Rule synchronization history will populate here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
          }
        }
      }
    } else {
      items(typeHistory) { cmd ->
        CommandHistoryItemCard(cmd = cmd, accentColor = TealInfo)
      }
    }
  }

}

@Composable
fun LiveActivitySubscreen(
  viewModel: ControlsViewModel,
  onNavigateToLive: (String) -> Unit,
  onBack: () -> Unit
) {
  val commandStatus by viewModel.commandStatus.collectAsState()
  val commandStatuses by viewModel.commandStatuses.collectAsState()
  val liveCommandStatus = commandStatuses["liveActivity"]

  LaunchedEffect(liveCommandStatus) {
    if (liveCommandStatus is CommandStatus.Sent) {
      onNavigateToLive(liveCommandStatus.commandId)
      viewModel.resetStatus()
    }
  }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize()
  ) {
    item {
      GlassCard(padding = 16.dp) {
        Text("Live Activity Stream", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Real-time streams of the child's screen, camera, and microphone via WebRTC. (Requires Child App to be active or foregrounded)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 8.dp))
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = { viewModel.startLiveStream("camera", 60, true) },
            colors = ButtonDefaults.buttonColors(containerColor = PurpleAI),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Front Cam", color = Color.White, fontSize = 12.sp)
          }
          Button(
            onClick = { viewModel.startLiveStream("camera", 60, false) },
            colors = ButtonDefaults.buttonColors(containerColor = Primary),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back Cam", color = Color.White, fontSize = 12.sp)
          }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
          Button(
            onClick = { viewModel.startLiveStream("screen", 60, true) },
            colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.ScreenShare, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Live Screen", color = Color.White, fontSize = 12.sp)
          }
          Button(
            onClick = { viewModel.startLiveStream("ambient", 60, true) },
            colors = ButtonDefaults.buttonColors(containerColor = TealInfo),
            enabled = commandStatus !is CommandStatus.Sending,
            modifier = Modifier.weight(1f)
          ) {
            Icon(Icons.Default.Mic, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Live Audio", color = Color.White, fontSize = 12.sp)
          }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Button(
          onClick = { viewModel.stopLiveStream() },
          colors = ButtonDefaults.buttonColors(containerColor = RedDanger),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.Stop, contentDescription = null, tint = Color.White)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Stop Active Stream", color = Color.White)
        }

        if (commandStatus != CommandStatus.Idle) {
          Spacer(modifier = Modifier.height(12.dp))
          SubscreenStatusBanner(status = commandStatus, onDismiss = {})
        }
      }
    }
  }
}


@Composable
fun ScheduleSubscreen(viewModel: ControlsViewModel, history: List<com.safenest.parent.data.models.Command>, isLoading: Boolean) {
    var scheduleType by remember { mutableStateOf("camera") } // camera, video, ambient, screenshot
    var startTime by remember { mutableStateOf("12:00 AM") }
    var endTime by remember { mutableStateOf("11:59 PM") }
    var interval by remember { mutableStateOf("10 min") }
    var duration by remember { mutableStateOf("30 sec") }

    LazyColumn(
        contentPadding = PaddingValues(bottom = 80.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text("Scheduled Commands", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Set recurring actions within a specific time zone.", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha=0.8f))
        }

        item {
            GlassCard(padding = 16.dp) {
                Column {
                    Text("Select Action", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = scheduleType == "camera", onClick = { scheduleType = "camera" }, label = { Text("Photo") })
                        FilterChip(selected = scheduleType == "video", onClick = { scheduleType = "video" }, label = { Text("Dual Video") })
                        FilterChip(selected = scheduleType == "ambient", onClick = { scheduleType = "ambient" }, label = { Text("Audio") })
                        FilterChip(selected = scheduleType == "screenshot", onClick = { scheduleType = "screenshot" }, label = { Text("Screen") })
                    }
                }
            }
        }

        item {
            GlassCard(padding = 16.dp) {
                Column {
                    Text("Time Window", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = startTime,
                            onValueChange = { startTime = it },
                            label = { Text("From") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent, unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                        )
                        OutlinedTextField(
                            value = endTime,
                            onValueChange = { endTime = it },
                            label = { Text("To") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent, unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                        )
                    }
                }
            }
        }

        item {
            GlassCard(padding = 16.dp) {
                Column {
                    Text("Interval (e.g., 5 min, 1 hr)", fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = interval,
                        onValueChange = { interval = it },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent, unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                    )
                    if (scheduleType == "video" || scheduleType == "ambient") {
                        Spacer(Modifier.height(16.dp))
                        Text("Duration (e.g., 10 sec, 2 min)", fontWeight = FontWeight.Bold, color = Color.White)
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = duration,
                            onValueChange = { duration = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            colors = TextFieldDefaults.colors(unfocusedContainerColor = Color.Transparent, focusedContainerColor = Color.Transparent, unfocusedTextColor = Color.White, focusedTextColor = Color.White)
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = {
                    val intSec = when {
                        interval.contains("hr") || interval.contains("hour") -> (interval.filter { it.isDigit() }.toIntOrNull() ?: 1) * 3600
                        interval.contains("min") -> (interval.filter { it.isDigit() }.toIntOrNull() ?: 5) * 60
                        else -> interval.filter { it.isDigit() }.toIntOrNull() ?: 300
                    }
                    val durSec = when {
                        duration.contains("min") -> (duration.filter { it.isDigit() }.toIntOrNull() ?: 1) * 60
                        else -> duration.filter { it.isDigit() }.toIntOrNull() ?: 30
                    }
                    
                    val payload = mapOf(
                        "scheduleType" to scheduleType,
                        "startTime" to startTime,
                        "endTime" to endTime,
                        "intervalSeconds" to intSec,
                        "durationSeconds" to durSec
                    )
                    viewModel.sendCommand("schedule_task", payload)
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                } else {
                    Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("Start Schedule", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
        
        item {
            Text("Active Schedules", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color.White)
        }
        val scheduledItems = history.filter { it.type == "schedule_task" }.take(5)
        if (scheduledItems.isEmpty()) {
            item {
                Text("No active schedules", color = Color.White.copy(alpha=0.6f))
            }
        } else {
            items(scheduledItems) { cmd ->
                CommandHistoryItemCard(cmd, androidx.compose.ui.graphics.Color(0xFF8A2BE2))
            }
        }
    }
}
