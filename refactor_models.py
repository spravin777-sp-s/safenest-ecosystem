import re

file_path = "/storage/emulated/0/apk/safenestparent/app/src/main/java/com/safenest/parent/data/models/Models.kt"

with open(file_path, "r") as f:
    content = f.read()

# Replace imports
content = re.sub(r'import com\.google\.firebase\.Timestamp\n', '', content)
content = re.sub(r'import com\.google\.firebase\.firestore\.DocumentSnapshot\n', '', content)
content = re.sub(r'import java\.io\.Serializable\n', 'import kotlinx.serialization.Serializable\n', content)

# Remove `: Serializable` and `: java.io.Serializable`
content = re.sub(r'\s*:\s*Serializable\s*\{', ' {', content)
content = re.sub(r'\s*:\s*Serializable\n', '\n', content)
content = re.sub(r'\s*:\s*java\.io\.Serializable\s*\{', ' {', content)
content = re.sub(r'\s*:\s*java\.io\.Serializable\n', '\n', content)

# Add @Serializable to all data classes
# Find `data class` that is not preceded by `@Serializable`
content = re.sub(r'(?<!@Serializable\n)(data class \w+)', r'@Serializable\n\1', content)

# Remove DocumentSnapshot extensions
lines = content.split('\n')
new_lines = []
skip = False
for line in lines:
    if line.startswith('fun DocumentSnapshot.getTimestampAsLong'):
        skip = True
    if line.startswith('fun DocumentSnapshot.getTimestampAsLongOrNull'):
        skip = True
    if line.startswith('// Helper extensions for DocumentSnapshot'):
        skip = True
    if line.startswith('fun DocumentSnapshot.toMessage'):
        skip = True
    if line.startswith('fun DocumentSnapshot.toAppSession'):
        skip = True
        
    if line.startswith('// Extra helper'):
        skip = False
        
    if not skip:
        new_lines.append(line)

content = '\n'.join(new_lines)

with open(file_path, "w") as f:
    f.write(content)
