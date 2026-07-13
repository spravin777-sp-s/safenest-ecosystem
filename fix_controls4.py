import re

filepath = r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Add onNavigateToLive to ControlsScreen signature
target_controls_sig = """@Composable
fun ControlsScreen(
  viewModel: ControlsViewModel = hiltViewModel()
) {"""
new_controls_sig = """@Composable
fun ControlsScreen(
  viewModel: ControlsViewModel = hiltViewModel(),
  onNavigateToLive: (String) -> Unit = {}
) {"""
content = content.replace(target_controls_sig, new_controls_sig)

# 2. Fix LiveActivitySubscreen call
target_live_call = """          "live" -> {
            LiveActivitySubscreen(
              viewModel = viewModel,
              onNavigateToLive = { cmdId -> navController.navigate("liveActivity/$cmdId") },
              onBack = { activeSubScreen = null }
            )
          }"""
new_live_call = """          "live" -> {
            LiveActivitySubscreen(
              viewModel = viewModel,
              onNavigateToLive = onNavigateToLive,
              onBack = { activeSubScreen = null }
            )
          }"""
content = content.replace(target_live_call, new_live_call)

# 3. Fix Unresolved reference 'action' at 1727
target_log_action = "Text(log.action.uppercase()"
new_log_action = "Text((log.params[\"action\"] as? String)?.uppercase() ?: \"ACTION\")"
content = content.replace(target_log_action, new_log_action)

# 4. Remove duplicate SyncSubscreen starting around 1834. Let's find exactly the last SyncSubscreen
sync_matches = list(re.finditer(r'@Composable\s*fun SyncSubscreen\(', content))
if len(sync_matches) > 1:
    last_sync_idx = sync_matches[-1].start()
    live_match = list(re.finditer(r'@Composable\s*fun LiveActivitySubscreen\(', content))
    if live_match:
        last_live_idx = live_match[-1].start()
        if last_sync_idx < last_live_idx:
            # delete everything from last_sync_idx to last_live_idx
            content = content[:last_sync_idx] + content[last_live_idx:]

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done")
