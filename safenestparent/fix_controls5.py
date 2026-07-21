import re

filepath = r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    content = f.read()

# 1. Update SecuritySubscreen signature
target_sig = """fun SecuritySubscreen(
    viewModel: ControlsViewModel,
    commandStatusInternet: CommandStatus,
    commandStatusApps: CommandStatus,
    commandStatusRules: CommandStatus,
    onBack: () -> Unit
) {"""

new_sig = """fun SecuritySubscreen(
    viewModel: ControlsViewModel,
    commandStatusInternet: CommandStatus,
    commandStatusApps: CommandStatus,
    commandStatusRules: CommandStatus,
    isLoading: Boolean,
    typeHistory: List<Command>,
    onBack: () -> Unit
) {"""
content = content.replace(target_sig, new_sig)

# 2. Update SecuritySubscreen call site
target_call = """          "security" -> {
            SecuritySubscreen(
              viewModel = viewModel,
              commandStatusInternet = commandStatuses["blockInternet"] ?: CommandStatus.Idle,
              commandStatusApps = commandStatuses["blockApps"] ?: CommandStatus.Idle,
              commandStatusRules = commandStatuses["syncRules"] ?: CommandStatus.Idle,
              onBack = { activeSubScreen = null }
            )
          }"""

new_call = """          "security" -> {
            SecuritySubscreen(
              viewModel = viewModel,
              commandStatusInternet = commandStatuses["blockInternet"] ?: CommandStatus.Idle,
              commandStatusApps = commandStatuses["blockApps"] ?: CommandStatus.Idle,
              commandStatusRules = commandStatuses["syncRules"] ?: CommandStatus.Idle,
              isLoading = isDataLoading,
              typeHistory = typeHistories["security"] ?: emptyList(),
              onBack = { activeSubScreen = null }
            )
          }"""
content = content.replace(target_call, new_call)

with open(filepath, 'w', encoding='utf-8') as f:
    f.write(content)
print("Done")
