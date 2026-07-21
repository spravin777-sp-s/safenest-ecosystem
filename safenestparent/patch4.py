import os

path = r'C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\navigation\SafeNestDestinations.kt'
with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

# Fix the broken addition
content = content.replace('    object ScheduledMonitoring : Screen("scheduled_monitoring")\n}', '}')

# Add it correctly to the end of Screen
content = content.replace('    object Settings : Screen("settings")\n}', '    object Settings : Screen("settings")\n    object ScheduledMonitoring : Screen("scheduled_monitoring")\n}')

with open(path, 'w', encoding='utf-8') as f:
    f.write(content)
