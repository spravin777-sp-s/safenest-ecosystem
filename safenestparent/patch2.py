import os
import re

# 1. Update MainActivity.kt to extend FragmentActivity
main_activity_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\MainActivity.kt"
with open(main_activity_path, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('androidx.activity.ComponentActivity', 'androidx.fragment.app.FragmentActivity')
content = content.replace('class MainActivity : ComponentActivity', 'class MainActivity : FragmentActivity')

with open(main_activity_path, 'w', encoding='utf-8') as f:
    f.write(content)

# 2. Update BiometricSecurity.kt
biometric_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\biometric\BiometricSecurity.kt"
with open(biometric_path, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('androidx.activity.ComponentActivity', 'androidx.fragment.app.FragmentActivity')
content = content.replace('fun setupAutoLock(activity: ComponentActivity', 'fun setupAutoLock(activity: FragmentActivity')

with open(biometric_path, 'w', encoding='utf-8') as f:
    f.write(content)

# 3. Update SecurityManager.kt
security_manager_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\SecurityManager.kt"
with open(security_manager_path, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('androidx.activity.ComponentActivity', 'androidx.fragment.app.FragmentActivity')

with open(security_manager_path, 'w', encoding='utf-8') as f:
    f.write(content)

# 4. Update LiveStreamSecurity.kt to import EncryptionConfig
livestream_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\livestream\LiveStreamSecurity.kt"
with open(livestream_path, 'r', encoding='utf-8') as f:
    content = f.read()

if 'import io.agora.rtc2.internal.EncryptionConfig' not in content:
    content = content.replace('import io.agora.rtc2.RtcEngine', 'import io.agora.rtc2.RtcEngine\nimport io.agora.rtc2.internal.EncryptionConfig')

# Wait, the correct import in Agora SDK 4.x is usually `io.agora.rtc2.internal.EncryptionConfig`
with open(livestream_path, 'w', encoding='utf-8') as f:
    f.write(content)

print("Patch applied.")
