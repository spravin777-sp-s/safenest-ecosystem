import re

with open(r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt', 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Strip everything after `fun LiveActivitySubscreen(` at the end of the file.
# The proper declaration is around line 1890.
parts = content.split('fun LiveActivitySubscreen(')
# There should be exactly two parts if we remove the duplicates
# wait, let's just find the last `@Composable\nfun LiveActivitySubscreen` and keep it, but remove the garbage inside it.

match_live = list(re.finditer(r'@Composable\s*fun LiveActivitySubscreen\(', content))
if match_live:
    last_live_idx = match_live[-1].start()
    clean_content = content[:last_live_idx] + """@Composable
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
"""
    content = clean_content

# 2. Add features to CameraSubscreen (around line 690)
# Find the exact original camera button block and append our stuff right after it, inside the LazyColumn.
camera_insertion_point = """            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = Color.White)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back Cam", color = Color.White)
          }
        }
      }
    }"""

camera_new_features = """

    item {
      var selectedVideoDuration by remember { mutableStateOf(30) }
      GlassCard(padding = 16.dp) {
        Text("Dual Camera Video Recording", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Records video from both front and back cameras sequentially.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(12.dp))
        Text("Duration per camera:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp)) {
           listOf(10 to "10s", 30 to "30s", 60 to "1m", 300 to "5m", 600 to "10m").forEach { (sec, label) ->
               FilterChip(
                   selected = selectedVideoDuration == sec,
                   onClick = { selectedVideoDuration = sec },
                   label = { Text(label) }
               )
           }
        }

        Button(
          onClick = { viewModel.scheduledVideo(selectedVideoDuration, captureFront = true, captureBack = true) },
          colors = ButtonDefaults.buttonColors(containerColor = BluePrimary),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.Videocam, contentDescription = null, tint = Color.White)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Start Dual Recording", color = Color.White)
        }
      }
    }

    item {
      var scheduleInterval by remember { mutableStateOf(60) }
      var scheduleCaptures by remember { mutableStateOf(5) }
      var scheduleFront by remember { mutableStateOf(true) }

      GlassCard(padding = 16.dp) {
        Text("Schedule Camera Snapshots", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Text("Take multiple photos automatically over time.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(vertical = 4.dp))
        
        Spacer(modifier = Modifier.height(12.dp))
        
        Text("Interval:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
           listOf(30 to "30s", 60 to "1m", 300 to "5m").forEach { (sec, label) ->
               FilterChip(selected = scheduleInterval == sec, onClick = { scheduleInterval = sec }, label = { Text(label) })
           }
        }

        Text("Total Captures:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp)) {
           listOf(5, 10, 20).forEach { count ->
               FilterChip(selected = scheduleCaptures == count, onClick = { scheduleCaptures = count }, label = { Text("$count") })
           }
        }

        Text("Camera:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onBackground)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 4.dp, bottom = 12.dp)) {
           FilterChip(selected = scheduleFront, onClick = { scheduleFront = true }, label = { Text("Front") })
           FilterChip(selected = !scheduleFront, onClick = { scheduleFront = false }, label = { Text("Back") })
        }

        Button(
          onClick = { viewModel.scheduledCamera(scheduleInterval, scheduleCaptures, scheduleFront) },
          colors = ButtonDefaults.buttonColors(containerColor = PurpleAI),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White)
          Spacer(modifier = Modifier.width(6.dp))
          Text("Schedule Captures", color = Color.White)
        }
      }
    }"""

if camera_new_features not in content:
    content = content.replace(camera_insertion_point, camera_insertion_point + camera_new_features, 1)

with open(r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt', 'w', encoding='utf-8') as f:
    f.write(content)
print("Done")
