import os

# 1. Update build.gradle.kts
build_gradle_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\build.gradle.kts"
with open(build_gradle_path, 'r', encoding='utf-8') as f:
    content = f.read()

if 'id("kotlin-parcelize")' not in content:
    content = content.replace('alias(libs.plugins.kotlin.serialization)', 'alias(libs.plugins.kotlin.serialization)\n  id("kotlin-parcelize")')

if 'io.agora.rtc' not in content:
    content = content.replace('// Security', '// Agora\n  implementation("io.agora.rtc:full-sdk:4.2.6")\n\n  // Security')

with open(build_gradle_path, 'w', encoding='utf-8') as f:
    f.write(content)

# 2. Update BiometricSecurity.kt
biometric_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\biometric\BiometricSecurity.kt"
with open(biometric_path, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('androidx.appcompat.app.AppCompatActivity', 'androidx.activity.ComponentActivity')
content = content.replace('fun setupAutoLock(activity: AppCompatActivity', 'fun setupAutoLock(activity: ComponentActivity')

with open(biometric_path, 'w', encoding='utf-8') as f:
    f.write(content)

# 3. Update SecurityManager.kt
security_manager_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\SecurityManager.kt"
with open(security_manager_path, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('androidx.appcompat.app.AppCompatActivity', 'androidx.activity.ComponentActivity')

with open(security_manager_path, 'w', encoding='utf-8') as f:
    f.write(content)

# 4. Update DataStore.kt
data_store_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\biometric\DataStore.kt"
with open(data_store_path, 'r', encoding='utf-8') as f:
    content = f.read()

content = content.replace('private lateinit val prefs: SharedPreferences', 'private lateinit var prefs: SharedPreferences')

with open(data_store_path, 'w', encoding='utf-8') as f:
    f.write(content)

print("Patches applied.")
