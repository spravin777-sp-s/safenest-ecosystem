with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'r') as f:
    content = f.read()

if 'import androidx.compose.ui.draw.drawWithCache' not in content:
    content = content.replace('import androidx.compose.foundation.isSystemInDarkTheme', 
                              'import androidx.compose.foundation.isSystemInDarkTheme\nimport androidx.compose.ui.draw.drawWithCache')

content = content.replace('.androidx.compose.ui.draw.drawWithCache', '.drawWithCache')

with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'w') as f:
    f.write(content)
