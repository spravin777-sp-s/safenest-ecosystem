import re

with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'r') as f:
    content = f.read()

# 1. Insert imports right after the package declaration
imports_to_add = """
import androidx.compose.animation.core.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.ui.composed
"""

content = re.sub(
    r'(package com\.safenest\.parent\.ui\.components\s*)',
    r'\1\n' + imports_to_add + '\n',
    content
)

# 2. Replace GlassCard with LiquidGlassConfig, liquidGlass modifier, and GlassCard
replacement = """data class LiquidGlassConfig(
    val cornerRadius: Dp = 28.dp,
    val tint: Color = Color.White,
    val tintOpacity: Float = 0.08f,
    val isInteractive: Boolean = true
) {
    companion object {
        val card = LiquidGlassConfig()
        val pill = LiquidGlassConfig(cornerRadius = 999.dp, tintOpacity = 0.10f)
    }
}

fun Modifier.liquidGlass(
    config: LiquidGlassConfig = LiquidGlassConfig.card,
    isPressed: Boolean = false,
    pressLocation: Offset? = null
): Modifier = composed {
    val infiniteTransition = rememberInfiniteTransition(label = "ambient_shimmer")
    val time by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(
            animation = tween(100000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "time"
    )

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1.0f,
        animationSpec = spring(
            response = 0.32f,
            dampingRatio = 0.72f
        ),
        label = "scale"
    )

    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val shape = RoundedCornerShape(config.cornerRadius)

    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
            shadowElevation = 20.dp.toPx()
            ambientShadowColor = Color.Black.copy(alpha = 0.25f)
            spotShadowColor = Color.Black.copy(alpha = 0.25f)
            this.shape = shape
            clip = true
        }
        .drawWithCache {
            val t = time
            val driftCenter = Offset(
                x = size.width * (0.5f + 0.28f * cos(t * 0.35f)),
                y = size.height * (0.18f + 0.10f * sin(t * 0.5f))
            )
            val shimmerCenter = if (isPressed && pressLocation != null) pressLocation else driftCenter
            val shimmerRadius = if (isPressed) size.maxDimension * 0.4f else size.maxDimension * 0.7f

            val shimmerColor = Color.White.copy(alpha = if (isPressed) 0.38f else 0.22f)

            val shimmerGradient = Brush.radialGradient(
                colors = listOf(shimmerColor, Color.Transparent),
                center = shimmerCenter,
                radius = shimmerRadius.coerceAtLeast(1f)
            )

            val specularGradient = Brush.linearGradient(
                stops = arrayOf(
                    0.0f to Color.White.copy(alpha = 0.9f),
                    0.15f to Color.White.copy(alpha = 0.35f),
                    0.45f to Color.Transparent,
                    0.8f to Color.Transparent,
                    1.0f to Color.White.copy(alpha = 0.4f)
                ),
                start = Offset(0f, 0f),
                end = Offset(size.width, size.height)
            )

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
            
            val cornerRadiusPx = config.cornerRadius.toPx()
            val cr = androidx.compose.ui.geometry.CornerRadius(cornerRadiusPx, cornerRadiusPx)

            onDrawWithContent {
                // Background material tint (subsurface scatter simulation)
                drawRect(baseGradient)
                drawRect(config.tint.copy(alpha = config.tintOpacity))
                
                drawContent()
                
                // Shimmer on top
                drawRect(shimmerGradient)
                
                // Specular Stroke
                drawRoundRect(
                    brush = specularGradient,
                    size = size,
                    cornerRadius = cr,
                    style = Stroke(width = 1.1.dp.toPx())
                )
            }
        }
}

@Composable
fun GlassCard(
  modifier: Modifier = Modifier,
  onClick: (() -> Unit)? = null,
  padding: Dp = 20.dp,
  config: LiquidGlassConfig = LiquidGlassConfig.card,
  content: @Composable ColumnScope.() -> Unit
) {
  val interactionSource = remember { MutableInteractionSource() }
  val isPressed by interactionSource.collectIsPressedAsState()

  Box(
    modifier = modifier
      .liquidGlass(config = config, isPressed = isPressed)
      .then(
        if (onClick != null) {
          Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
          )
        } else Modifier
      )
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(padding),
      content = content
    )
  }
}"""

content = re.sub(r'@Composable\s*fun GlassCard\(.*?\n  }\n}', replacement, content, flags=re.DOTALL)

# Ensure no duplicate imports
lines = content.split('\n')
unique_lines = []
seen_imports = set()
for line in lines:
    if line.startswith('import '):
        if line in seen_imports:
            continue
        seen_imports.add(line)
    unique_lines.append(line)

with open('app/src/main/java/com/safenest/parent/ui/components/GlassComponents.kt', 'w') as f:
    f.write('\n'.join(unique_lines))

print("Patched successfully!")
