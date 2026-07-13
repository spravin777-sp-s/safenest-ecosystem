import re

with open(r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt', 'r', encoding='utf-8') as f:
    content = f.read()

target_to_replace = """        Spacer(modifier = Modifier.height(8.dp))
        Button(
          onClick = { viewModel.scheduledAmbient(intervalSec = 3600, totalRecordings = 24, recordingDuration = ambientDuration) },
          colors = ButtonDefaults.buttonColors(containerColor = Color.DarkGray),
          enabled = commandStatus !is CommandStatus.Sending,
          modifier = Modifier.fillMaxWidth()
        ) {
          Icon(Icons.Default.Schedule, contentDescription = null, tint = Color.White)
          Spacer(modifier = Modifier.width(8.dp))
          Text("Schedule Recording", color = Color.White)
        }"""

new_feature = """      }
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
        }"""

content = content.replace(target_to_replace, new_feature)

with open(r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt', 'w', encoding='utf-8') as f:
    f.write(content)
print("Done")
