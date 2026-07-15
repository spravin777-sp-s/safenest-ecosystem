package com.safenest.parent.ui.components

/*
 * LiquidGlassCard.kt
 *
 * One self-contained Jetpack Compose component: a card that behaves like
 * Apple's Liquid Glass rather than flat 2021-style "glassmorphism". It's
 * built from real, hardware-accelerated Android graphics primitives —
 * there is no `backdrop-filter` equivalent in Compose, so this recreates
 * it manually:
 *
 *   1. INTERNAL REFLECTION  -> a genuine blurred backdrop (RenderEffect),
 *      an AGSL shader for chromatic dispersion + liquid refraction along
 *      the edges (Android 13+), and a soft sub-surface glow behind the card.
 *   2. EXTERNAL REFLECTION  -> a specular top/left gradient border stroke,
 *      plus an ambient highlight that drifts on its own and snaps toward
 *      the touch point on press.
 *   3. SHADOW               -> a real offset + blurred + tinted shape
 *      drawn behind the card (not Compose's default elevation shadow,
 *      which can't hit an exact CSS-style "0 20px 40px rgba(0,0,0,.25)").
 *   4. ANIMATION             -> continuous ambient drift, a spring-based
 *      press scale, and the shader's own time-driven ripple.
 *
 * IMPORTANT — what "backdrop" means here: pass the SAME Brush you're
 * painting behind the card (the screen's gradient/photo) as `backdrop`.
 * The card paints and blurs its own copy of that brush, clipped to its
 * shape, which reads as "seeing through the glass" for any static or
 * slow-moving background. This does NOT capture live, scrolling content
 * behind the card (e.g. a list scrolling underneath) — that requires
 * capturing a real snapshot of sibling content via a shared
 * `GraphicsLayer`, which is what libraries like Haze (chrisbanes/haze) or
 * Cloudy's `Modifier.liquidGlass()` (skydoves/Cloudy) do. If you need that,
 * reach for one of those rather than reinventing their capture pipeline.
 *
 * Requires minSdk 26+ to compile; the effect tiers gracefully:
 *   - API 33+ (Tiramisu): full effect — blur + AGSL dispersion/refraction.
 *   - API 31–32 (S/S_V2): blur only, no shader.
 *   - < API 31: flat tinted surface, no blur (still gets border, shadow,
 *     shimmer, and press animation).
 */

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeRenderEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// AGSL optics shader — the Android analog of a Metal `.layerEffect` /
// `.distortionEffect` pair. Bends the sampled backdrop near the border
// (liquid refraction) and splits it into offset R/G/B taps (chromatic
// dispersion), both strongest at the edge and near-zero in the center.
// Runs only on the blurred backdrop layer — never on card content — so
// text and icons stay perfectly sharp.
// ============================================================================
private const val LIQUID_OPTICS_SHADER = """
    uniform shader content;
    uniform float2 size;
    uniform float time;
    uniform float refraction;
    uniform float dispersion;

    half4 main(float2 coord) {
        float2 uv = coord / size;
        float2 center = size * 0.5;
        float2 fromCenter = (coord - center) / max(size.x, size.y);
        float edgeDist = length(fromCenter) * 2.0;
        float edgeFalloff = smoothstep(0.55, 1.0, edgeDist);

        float ripple = sin(uv.y * 10.0 + time * 1.3) * cos(uv.x * 7.0 - time * 0.9);
        float edgeX = smoothstep(0.0, 0.12, uv.x) * smoothstep(1.0, 0.88, uv.x);
        float edgeY = smoothstep(0.0, 0.12, uv.y) * smoothstep(1.0, 0.88, uv.y);
        float edgeWeight = 1.0 - (edgeX * edgeY);
        float2 rippleOffset = float2(ripple, ripple * 0.6) * refraction * edgeWeight;

        float2 dir = length(fromCenter) > 0.0001 ? normalize(fromCenter) : float2(0.0);
        float2 dispersionOffset = dir * dispersion * edgeFalloff;

        half4 r = content.eval(coord + rippleOffset + dispersionOffset);
        half4 g = content.eval(coord + rippleOffset);
        half4 b = content.eval(coord + rippleOffset - dispersionOffset);
        return half4(r.r, g.g, b.b, g.a);
    }
"""

object LiquidGlassDefaults {
    val CornerRadius = 28.dp
    val ShadowOffsetY = 20.dp
    val ShadowBlur = 40.dp
    val ShadowColor = Color.Black.copy(alpha = 0.25f)
    val BackdropBlur = 26.dp
    val TintColor = Color.White
    const val TintAlpha = 0.10f
}

@Composable
fun LiquidGlassCard(
    backdrop: Brush,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = LiquidGlassDefaults.CornerRadius,
    tint: Color = LiquidGlassDefaults.TintColor,
    tintAlpha: Float = LiquidGlassDefaults.TintAlpha,
    interactive: Boolean = true,
    /** Gates the AGSL dispersion/refraction pass. Leave on for a handful of
     * hero cards; turn off for many repeated instances (e.g. list items) —
     * blur alone still reads as convincing glass at a fraction of the cost. */
    enableAdvancedOptics: Boolean = true,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }
    val supportsRenderEffect = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val supportsAgsl = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
    val opticsShader = remember(enableAdvancedOptics) {
        if (supportsAgsl && enableAdvancedOptics) RuntimeShader(LIQUID_OPTICS_SHADER) else null
    }

    // ---- Interaction: press state feeds the scale + shimmer animation,
    // decoupled from whether the card actually has an onClick action. ----
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (interactive && isPressed) 0.97f else 1f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 380f),
        label = "liquidGlassPressScale",
    )

    // ---- Continuous ambient animation: drives the drifting shimmer and
    // the shader's ripple. Kept as raw State (no `by`) so reads inside
    // graphicsLayer/drawWithContent invalidate only the draw phase, not
    // the whole composition, on every frame of an *infinite* animation. ----
    val infiniteTransition = rememberInfiniteTransition(label = "liquidGlassAmbient")
    val driftPhase = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing)),
        label = "driftPhase",
    )
    val shaderTime = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 100_000f,
        animationSpec = infiniteRepeatable(tween(1_000_000, easing = LinearEasing)),
        label = "shaderTime",
    )

    Box(modifier.graphicsLayer { scaleX = pressScale; scaleY = pressScale }) {

        // ---- 1. Sub-surface glow (internal reflection / scattering) ----
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer {
                    // Scale up rather than negative-pad (Compose's padding()
                    // rejects negative values) so the glow visually extends
                    // past the card's own bounds.
                    scaleX = 1.2f
                    scaleY = 1.2f
                    if (supportsRenderEffect) {
                        val px = 48.dp.toPx()
                        renderEffect = RenderEffect
                            .createBlurEffect(px, px, Shader.TileMode.CLAMP)
                            .asComposeRenderEffect()
                    }
                }
                .background(tint.copy(alpha = 0.16f), shape),
        ) {}

        // ---- 2. Drop shadow: exact offset + blur + color, not a
        // Z-elevation approximation. ----
        Box(
            Modifier
                .matchParentSize()
                .offset(y = LiquidGlassDefaults.ShadowOffsetY)
                .graphicsLayer {
                    if (supportsRenderEffect) {
                        val px = LiquidGlassDefaults.ShadowBlur.toPx()
                        renderEffect = RenderEffect
                            .createBlurEffect(px, px, Shader.TileMode.CLAMP)
                            .asComposeRenderEffect()
                    }
                }
                .background(LiquidGlassDefaults.ShadowColor, shape),
        ) {}

        // ---- 3. Blurred + optically-dispersed backdrop, clipped to the
        // card's shape. This sits *behind* the sharp content below it.
        // Below API 31 `renderEffect` stays null, so this simply paints an
        // unblurred copy of `backdrop` — still color-accurate against
        // whatever's actually behind the card, just without the softening. ----
        Box(
            Modifier
                .matchParentSize()
                .clip(shape)
                .graphicsLayer {
                    if (supportsRenderEffect) {
                        val blurPx = LiquidGlassDefaults.BackdropBlur.toPx()
                        val blur = RenderEffect.createBlurEffect(blurPx, blurPx, Shader.TileMode.CLAMP)
                        renderEffect = if (supportsAgsl && enableAdvancedOptics && opticsShader != null) {
                            opticsShader.setFloatUniform("size", size.width, size.height)
                            opticsShader.setFloatUniform("time", shaderTime.value)
                            opticsShader.setFloatUniform("refraction", 2.2f)
                            opticsShader.setFloatUniform("dispersion", 3.2f)
                            val optics = RenderEffect.createRuntimeShaderEffect(opticsShader, "content")
                            RenderEffect.createChainEffect(optics, blur).asComposeRenderEffect()
                        } else {
                            blur.asComposeRenderEffect()
                        }
                    }
                }
                .background(backdrop),
        ) {}

        // ---- 4. Sharp content layer: tint wash, specular border, ambient
        // shimmer, and the caller's actual content — never blurred. ----
        Column(
            modifier = Modifier
                .clip(shape)
                .background(tint.copy(alpha = tintAlpha))
                .border(1.1.dp, specularBorderBrush(), shape)
                .ambientShimmer(phase = driftPhase, isPressed = isPressed)
                .pointerInput(interactive) {
                    if (!interactive) return@pointerInput
                    detectTapGestures(
                        onPress = { offset ->
                            val press = PressInteraction.Press(offset)
                            interactionSource.emit(press)
                            val released = tryAwaitRelease()
                            interactionSource.emit(
                                if (released) PressInteraction.Release(press) else PressInteraction.Cancel(press),
                            )
                        },
                        onTap = { onClick?.invoke() },
                    )
                }
                .padding(0.dp),
            content = content,
        )
    }
}

/** The top/left inner white gradient stroke — external reflection. */
private fun specularBorderBrush(): Brush = Brush.linearGradient(
    0.00f to Color.White.copy(alpha = 0.90f),
    0.15f to Color.White.copy(alpha = 0.35f),
    0.45f to Color.White.copy(alpha = 0f),
    0.80f to Color.White.copy(alpha = 0f),
    1.00f to Color.White.copy(alpha = 0.40f),
)

/**
 * Ambient highlight: drifts on its own over time (external reflection
 * "reacting to the environment"), and snaps to a brighter, tighter
 * highlight on press. Relies on an ancestor `.clip(shape)` for its
 * rounded-rect boundary, so it draws unclipped here.
 */
private fun Modifier.ambientShimmer(
    phase: State<Float>,
    isPressed: Boolean,
    pressAnchor: Offset = Offset(0.3f, 0.2f),
): Modifier = drawWithContent {
    drawContent()

    val t = phase.value
    val driftX = 0.5f + 0.28f * cos(t.toDouble()).toFloat()
    val driftY = 0.18f + 0.10f * sin((t * 1.4).toDouble()).toFloat()
    val centerFrac = if (isPressed) pressAnchor else Offset(driftX, driftY)
    val center = Offset(centerFrac.x * size.width, centerFrac.y * size.height)
    val radius = (if (isPressed) 0.55f else 0.9f) * size.minDimension
    val alpha = if (isPressed) 0.38f else 0.22f

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color.White.copy(alpha = alpha), Color.White.copy(alpha = 0f)),
            center = center,
            radius = radius,
        ),
        radius = radius,
        center = center,
        blendMode = BlendMode.Plus,
    )
}
