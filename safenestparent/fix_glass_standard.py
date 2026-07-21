import re

with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'r') as f:
    content = f.read()

# Remove Modifier.liquidGlass entirely
liquid_glass_pattern = r'fun Modifier\.liquidGlass\(.*?\)\s*:\s*Modifier\s*=\s*composed\s*\{.*?(?=@Composable\s*fun GlassCard)'
content = re.sub(liquid_glass_pattern, '', content, flags=re.DOTALL)

# Replace GlassCard with a standard Card implementation
glass_card_replacement = """@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  padding: Dp = 20.dp,
  config: LiquidGlassConfig = LiquidGlassConfig.card,
  content: @Composable ColumnScope.() -> Unit
) {
  val isDark = androidx.compose.foundation.isSystemInDarkTheme()
  
  // Base glass colors
  val baseColors = if (isDark) {
      listOf(Color(0x4DFFFFFF), Color(0x1AFFFFFF), Color(0x05FFFFFF))
  } else {
      listOf(Color(0xFFFFFFFF), Color(0xB3FFFFFF), Color(0x66FFFFFF))
  }
  
  val baseGradient = Brush.linearGradient(
      colors = baseColors,
      start = Offset(0f, 0f),
      end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
  )

  // Specular stroke
  val specularGradient = Brush.linearGradient(
      colors = listOf(
          Color.White.copy(alpha = 0.9f),
          Color.White.copy(alpha = 0.35f),
          Color.Transparent,
          Color.Transparent,
          Color.White.copy(alpha = 0.4f)
      ),
      start = Offset(0f, 0f),
      end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
  )

  val shape = RoundedCornerShape(config.cornerRadius)

  val cardModifier = modifier
      .clip(shape)
      .background(baseGradient)
      .background(config.tint.copy(alpha = config.tintOpacity))
      .border(1.dp, specularGradient, shape)
      .let {
          if (onClick != null) {
              it.clickable(onClick = onClick)
          } else it
      }

  Box(modifier = cardModifier) {
      Column(
          modifier = Modifier
              .fillMaxWidth()
              .padding(padding),
          content = content
      )
  }
}"""

content = re.sub(r'@Composable\s*fun GlassCard\(.*?\)\s*\{.*?\}\n\}', glass_card_replacement, content, flags=re.DOTALL)

with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'w') as f:
    f.write(content)

print("Standard GlassCard implemented!")
