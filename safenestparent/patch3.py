import os

# Fix BiometricSecurity.kt
biometric_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\biometric\BiometricSecurity.kt"
with open(biometric_path, 'r', encoding='utf-8') as f:
    lines = f.readlines()

new_lines = []
imported_fragment_activity = False
for line in lines:
    if 'import androidx.fragment.app.FragmentActivity' in line:
        if not imported_fragment_activity:
            new_lines.append(line)
            imported_fragment_activity = True
    else:
        new_lines.append(line)

with open(biometric_path, 'w', encoding='utf-8') as f:
    f.writelines(new_lines)

# Fix LiveStreamSecurity.kt
livestream_path = r"C:\Users\HP\safenest-androidv2\SafeNestParent\app\src\main\java\com\safenest\parent\security\livestream\LiveStreamSecurity.kt"
with open(livestream_path, 'r', encoding='utf-8') as f:
    content = f.read()

# Replace wrong imports with the correct one
content = content.replace('import io.agora.rtc2.EncryptionConfig\nimport io.agora.rtc2.RtcEngine\nimport io.agora.rtc2.EncryptionConfig', 'import io.agora.rtc2.RtcEngine\nimport io.agora.rtc2.internal.EncryptionConfig')
content = content.replace('import io.agora.rtc2.EncryptionConfig', 'import io.agora.rtc2.internal.EncryptionConfig')

# Ensure we don't have double imports
lines = content.split('\n')
new_lines = []
imported_encryption_config = False
for line in lines:
    if 'import io.agora.rtc2.internal.EncryptionConfig' in line:
        if not imported_encryption_config:
            new_lines.append(line)
            imported_encryption_config = True
    else:
        new_lines.append(line)

with open(livestream_path, 'w', encoding='utf-8') as f:
    f.write('\n'.join(new_lines))

print("Fixed imports.")
