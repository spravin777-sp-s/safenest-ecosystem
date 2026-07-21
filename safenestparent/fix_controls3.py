import re

filepath = r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# Fix LiveActivitySubscreen call
target_live_call = """          "live" -> {
            LiveActivitySubscreen(
              viewModel = viewModel,
              onBack = { activeSubScreen = null }
            )
          }"""

new_live_call = """          "live" -> {
            LiveActivitySubscreen(
              viewModel = viewModel,
              onNavigateToLive = { cmdId -> navController.navigate("liveActivity/$cmdId") },
              onBack = { activeSubScreen = null }
            )
          }"""

content = content.replace(target_live_call, new_live_call)

# Fix SecuritySubscreen call
target_security_call = """          "security" -> {
            SecuritySubscreen(
              viewModel = viewModel,
              commandStatusSecurity = commandStatuses["security"] ?: CommandStatus.Idle,
              onBack = { activeSubScreen = null }
            )
          }"""

new_security_call = """          "security" -> {
            SecuritySubscreen(
              viewModel = viewModel,
              commandStatusInternet = commandStatuses["blockInternet"] ?: CommandStatus.Idle,
              commandStatusApps = commandStatuses["blockApps"] ?: CommandStatus.Idle,
              commandStatusRules = commandStatuses["syncRules"] ?: CommandStatus.Idle,
              onBack = { activeSubScreen = null }
            )
          }"""

content = content.replace(target_security_call, new_security_call)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done")
