import re

with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'r') as f:
    content = f.read()

# Replace GlassCard definition
old_glass_card = """@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  padding: Dp = 20.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.95f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "scale"
  )

  Card(
    modifier = modifier
      .fillMaxWidth()
      .scale(scale)
      .graphicsLayer {
        shadowElevation = if (isPressed) 8.dp.toPx() else 32.dp.toPx()
        shape = GlassCardShape
        ambientShadowColor = BluePrimary.copy(alpha = 0.2f)
        spotShadowColor = PurpleAI.copy(alpha = 0.4f)
        // 3D tilt effect on press
        rotationX = if (isPressed) 3f else 0f
        rotationY = if (isPressed) -3f else 0f
      }
      .then(
        if (onClick != null) {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
          )
        } else Modifier
      ),
    shape = GlassCardShape,
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(GlassCardShape)
    ) {
      // 1. Base Glass Surface (Background and Border)
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            brush = Brush.linearGradient(
              colors = if (isSystemInDarkTheme()) {
                listOf(Color(0x4DFFFFFF), Color(0x1AFFFFFF), Color(0x05FFFFFF))
              } else {
                listOf(Color(0xFFFFFFFF), Color(0xB3FFFFFF), Color(0x66FFFFFF))
              },
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            )
          )
          .border(
            width = 1.5.dp,
            brush = Brush.linearGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.9f),
                Color.White.copy(alpha = 0.1f),
                Color.White.copy(alpha = 0.5f)
              ),
              start = Offset(0f, 0f),
              end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
            ),
            shape = GlassCardShape
          )
      )

      // 2. Internal Reflection (Radial Glow from top-left)
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            brush = Brush.radialGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.45f),
                Color.Transparent
              ),
              center = Offset(150f, 150f),
              radius = 500f
            )
          )
      )

      // 3. Specular Glass Reflection (Diagonal sweep characteristic of iOS 26/27 liquid glass)
      Box(
        modifier = Modifier
          .matchParentSize()
          .background(
            brush = Brush.linearGradient(
              colors = listOf(
                Color.White.copy(alpha = 0.3f),
                Color.Transparent,
                Color.Transparent,
                Color.White.copy(alpha = 0.1f)
              ),
              start = Offset(0f, 0f),
              end = Offset(1200f, 1200f)
            )
          )
      )

      // 4. Content on TOP of reflections
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(padding),
        content = content
      )
    }
  }
}"""

new_glass_card = """@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  padding: Dp = 20.dp,
  content: @Composable ColumnScope.() -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (isPressed) 0.95f else 1f,
    animationSpec = spring(
      dampingRatio = Spring.DampingRatioMediumBouncy,
      stiffness = Spring.StiffnessLow
    ),
    label = "scale"
  )

  val isDark = isSystemInDarkTheme()

  Card(
    modifier = modifier
      .fillMaxWidth()
      .scale(scale)
      .graphicsLayer {
        shadowElevation = if (isPressed) 8.dp.toPx() else 32.dp.toPx()
        shape = GlassCardShape
        ambientShadowColor = BluePrimary.copy(alpha = 0.2f)
        spotShadowColor = PurpleAI.copy(alpha = 0.4f)
        // 3D tilt effect on press
        rotationX = if (isPressed) 3f else 0f
        rotationY = if (isPressed) -3f else 0f
      }
      .then(
        if (onClick != null) {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
          )
        } else Modifier
      )
      .androidx.compose.ui.draw.drawWithCache {
        val baseColors = if (isDark) {
            listOf(Color(0x4DFFFFFF), Color(0x1AFFFFFF), Color(0x05FFFFFF))
        } else {
            listOf(Color(0xFFFFFFFF), Color(0xB3FFFFFF), Color(0x66FFFFFF))
        }
        val baseGradient = Brush.linearGradient(
            colors = baseColors,
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
        
        val radialGlow = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = 0.45f), Color.Transparent),
            center = Offset(size.width * 0.15f, size.height * 0.15f),
            radius = size.width.coerceAtLeast(size.height) * 0.8f
        )
        
        val specularReflection = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.3f),
                Color.Transparent,
                Color.Transparent,
                Color.White.copy(alpha = 0.1f)
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width * 1.5f, size.height * 1.5f)
        )
        
        val borderGradient = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.9f),
                Color.White.copy(alpha = 0.1f),
                Color.White.copy(alpha = 0.5f)
            ),
            start = Offset(0f, 0f),
            end = Offset(size.width, size.height)
        )
        
        val cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx(), 24.dp.toPx())

        onDrawBehind {
            // Draw background and internal reflection
            drawRect(baseGradient)
            drawRect(radialGlow)
            
            // Specular Reflection
            drawRect(specularReflection)
            
            // Border
            drawRoundRect(
                brush = borderGradient,
                size = size,
                cornerRadius = cornerRadius,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5.dp.toPx())
            )
        }
      },
    shape = GlassCardShape,
    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(padding),
      content = content
    )
  }
}"""

# Replace GlassCard definition
content = content.replace(old_glass_card, new_glass_card)

# Remove StackedGlassCard completely
stacked_glass_card_regex = r'@Composable\s*fun StackedGlassCard.*?\n}\s*\n'
content = re.sub(stacked_glass_card_regex, '', content, flags=re.DOTALL)

with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'w') as f:
    f.write(content)
