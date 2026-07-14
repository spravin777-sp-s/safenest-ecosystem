import re

def process_file(filepath):
    with open(filepath, 'r') as f:
        content = f.read()

    # Replace com.safenest.parent.ui.components.StackedGlassCard with com.safenest.parent.ui.components.GlassCard
    content = content.replace('com.safenest.parent.ui.components.StackedGlassCard', 'com.safenest.parent.ui.components.GlassCard')
    
    with open(filepath, 'w') as f:
        f.write(content)

process_file('app/src/main/java/com/safenest/parent/presentation/auth/LoginScreen.kt')
process_file('app/src/main/java/com/safenest/parent/presentation/auth/SignupScreen.kt')
