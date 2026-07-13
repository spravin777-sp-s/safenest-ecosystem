import re

filepath = r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\presentation\controls\ControlsScreen.kt'
with open(filepath, 'r', encoding='utf-8') as f:
    lines = f.readlines()

# 1. Fix SecuritySubscreen signature
for i, line in enumerate(lines):
    if 'fun SecuritySubscreen(' in line:
        # Check next few lines for 'commandStatusSecurity'
        for j in range(1, 5):
            if 'commandStatusSecurity' in lines[i+j]:
                # replace it with the correct signature
                lines[i+j] = "    commandStatusInternet: CommandStatus,\n    commandStatusApps: CommandStatus,\n    commandStatusRules: CommandStatus,\n"
                break
        break

# 2. Find and remove the duplicate SyncSubscreen
sync_indices = []
for i, line in enumerate(lines):
    if line.startswith('@Composable') and 'fun SyncSubscreen(' in lines[i+1]:
        sync_indices.append(i)

if len(sync_indices) > 1:
    duplicate_start = sync_indices[1]
    # Find next composable after duplicate_start
    duplicate_end = len(lines)
    for i in range(duplicate_start + 1, len(lines)):
        if line.startswith('@Composable') and 'fun LiveActivitySubscreen' in lines[i+1]:
            duplicate_end = i
            break
        # Also just check string
        if '@Composable' in lines[i] and 'fun LiveActivitySubscreen' in lines[i+1]:
            duplicate_end = i
            break
            
    print(f"Removing lines {duplicate_start} to {duplicate_end}")
    lines = lines[:duplicate_start] + lines[duplicate_end:]

with open(filepath, 'w', encoding='utf-8') as f:
    f.writelines(lines)
print("Done")
