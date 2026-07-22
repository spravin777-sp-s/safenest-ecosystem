# UI/UX Architecture Investigation & Complete Specification Report
**Target Repositories**: `safenestparent` & `safenest-child`
**Explorer Agent**: Explorer UIUX
**Date**: July 22, 2026

---

## Executive Summary

This report provides a thorough, read-only architectural investigation and comprehensive code specification across both **SafeNest Parent** (`safenestparent`) and **SafeNest Child** (`safenest-child`) Android applications. We specify 3 major UI/UX improvements:

1. **Material 3 / Material You Dynamic Palette, Typography & Dark Mode**: Android 12+ dynamic color schemes, dark/light mode color tokens matching signature design systems, and standardized typography scales.
2. **Shimmer Skeleton Loading & Error State Retry Views**: Reusable `ShimmerSkeleton` gradient placeholders and `ErrorRetryScreen` composables with actionable error feedback and retry actions across list views.
3. **Accessibility & Dashboard Cards with Micro-Animations**: Minimum 48dp touch targets, complete icon content descriptions, spring-animated glass dashboard cards, standardized M3 `PullToRefreshBox`, and animated M3 Splash screen flow.

---

## 1. Material 3 / Material You Dynamic Palette, Typography System & Dark Mode

### 1.1 Existing Implementation & Gap Analysis

#### Parent App
- **Files**: `safenestparent/app/src/main/java/com/safenest/parent/ui/theme/Theme.kt`, `Color.kt`, `Typography.kt`.
- **Gaps**: `SafeNestTheme` uses static `lightColorScheme` and `darkColorScheme`. It lacks Android 12+ (API 31+) Material You dynamic palette adaptation (`dynamicLightColorScheme` / `dynamicDarkColorScheme`). The dark color palette does not utilize modern M3 container tokens (`surfaceContainer`, `surfaceContainerHigh`, `surfaceContainerLowest`).

#### Child App
- **Files**: `safenest-child/app/src/main/java/com/safenest/child/ui/theme/Theme.kt`, `Color.kt`, `Typography.kt`.
- **Gaps**: Theme structure is duplicated from Parent without child-tailored primary colors or dynamic palette integration.

---

### 1.2 Unified Theme Specification (`SafeNestTheme`)

Below is the complete specification for the updated `SafeNestTheme` supporting Material You dynamic colors while falling back to signature dark/light color schemes.

```kotlin
package com.safenest.core.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// --- Parent Signature Color Palette (GitHub Dark / KidsGuard Pro Inspired) ---
val ParentDarkBackground = Color(0xFF0D1117)
val ParentDarkSurface = Color(0xFF161B22)
val ParentDarkSurface2 = Color(0xFF21262D)
val ParentDarkSurface3 = Color(0xFF30363D)
val ParentDarkBorder = Color(0xFF30363D)
val ParentDarkPrimary = Color(0xFF238636)       // GitHub Green
val ParentDarkPrimaryVariant = Color(0xFF2EA043)
val ParentDarkAccentTeal = Color(0xFF00B4AC)
val ParentDarkAccentBlue = Color(0xFF1F6FEB)
val ParentDarkPurpleAI = Color(0xFFBC8CFF)
val ParentDarkTextPrimary = Color(0xFFE6EDF3)
val ParentDarkTextSecondary = Color(0xFF8B949E)

val ParentLightBackground = Color(0xFFF8FAFC)
val ParentLightSurface = Color(0xFFFFFFFF)
val ParentLightPrimary = Color(0xFF6366F1)      // Indigo Primary
val ParentLightPrimaryContainer = Color(0xFFE0E7FF)
val ParentLightAccentTeal = Color(0xFF14B8A6)

// --- Child Signature Color Palette (Electric Guard) ---
val ChildDarkBackground = Color(0xFF111318)
val ChildDarkSurface = Color(0xFF1E222A)
val ChildDarkPrimary = Color(0xFF3B82F6)        // Electric Blue
val ChildDarkSecondary = Color(0xFF00E676)      // Mint Green
val ChildDarkAccent = Color(0xFFFFAB40)         // Amber

val ChildLightBackground = Color(0xFFF0F4F8)
val ChildLightSurface = Color(0xFFFFFFFF)
val ChildLightPrimary = Color(0xFF2563EB)
val ChildLightSecondary = Color(0xFF10B981)

// --- Parent ColorSchemes ---
val ParentDarkColorScheme = darkColorScheme(
    primary = ParentDarkPrimary,
    onPrimary = Color.White,
    primaryContainer = ParentDarkPrimaryVariant,
    onPrimaryContainer = Color.White,
    secondary = ParentDarkAccentTeal,
    onSecondary = Color.Black,
    tertiary = ParentDarkPurpleAI,
    onTertiary = Color.Black,
    background = ParentDarkBackground,
    onBackground = ParentDarkTextPrimary,
    surface = ParentDarkSurface,
    onSurface = ParentDarkTextPrimary,
    surfaceVariant = ParentDarkSurface2,
    onSurfaceVariant = ParentDarkTextSecondary,
    outline = ParentDarkBorder,
    outlineVariant = ParentDarkSurface3,
    error = Color(0xFFF85149),
    onError = Color.White
)

val ParentLightColorScheme = lightColorScheme(
    primary = ParentLightPrimary,
    onPrimary = Color.White,
    primaryContainer = ParentLightPrimaryContainer,
    onPrimaryContainer = ParentLightPrimary,
    secondary = ParentLightAccentTeal,
    onSecondary = Color.White,
    background = ParentLightBackground,
    onBackground = Color(0xFF0F172A),
    surface = ParentLightSurface,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF64748B),
    outline = Color(0xFFE2E8F0),
    error = Color(0xFFEF4444),
    onError = Color.White
)

// --- Theme Composable with Dynamic Color Support ---
@Composable
fun SafeNestTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    isChildApp: Boolean = false,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> if (isChildApp) ParentDarkColorScheme.copy(primary = ChildDarkPrimary) else ParentDarkColorScheme
        else -> if (isChildApp) ParentLightColorScheme.copy(primary = ChildLightPrimary) else ParentLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = Color.Transparent.toArgb()
            window.navigationBarColor = Color.Transparent.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = SafeNestTypography,
        shapes = SafeNestShapes,
        content = content
    )
}
```

---

### 1.3 Typography Scale Specification

Unified typography mapping `Roboto` system default with `RobotoMono` (`FontFamily.Monospace`) for numerical counts, timestamps, battery levels, and telemetry:

```kotlin
val SafeNestTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.15.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.25.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Monospace, // Monospace for timestamps & technical logs
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.5.sp
    )
)
```

---

## 2. Shimmer Skeleton Loading & Error State Retry Views

### 2.1 Existing Implementation & Gap Analysis

- **Parent**: `safenestparent/app/src/main/java/com/safenest/parent/ui/components/SharedComponents.kt:32` has `LoadingSkeleton()` displaying static `IosLoadingSpinner`. `ErrorRetry` displays plain text without an icon or secondary action.
- **Child**: Uses basic `CircularProgressIndicator` inside `MainActivity.kt:58`. `VaultDashboardScreen.kt:57` has no skeleton placeholder during vault unlock or data loading.

---

### 2.2 Shimmer Modifier & Reusable Composables

```kotlin
package com.safenest.core.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// --- Shimmer Modifier ---
fun Modifier.shimmerEffect(
    cornerRadius: Dp = 12.dp
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1200f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1300, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_anim"
    )

    val isDark = isSystemInDarkTheme()
    val shimmerColors = if (isDark) {
        listOf(
            Color(0xFF161B22),
            Color(0xFF30363D),
            Color(0xFF161B22)
        )
    } else {
        listOf(
            Color(0xFFE2E8F0),
            Color(0xFFF8FAFC),
            Color(0xFFE2E8F0)
        )
    }

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset(translateAnim - 300f, translateAnim - 300f),
        end = Offset(translateAnim, translateAnim)
    )

    this
        .clip(RoundedCornerShape(cornerRadius))
        .background(brush)
}

// --- Shimmer List Item Skeleton ---
@Composable
fun ShimmerSkeletonListItem(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp, horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shimmerEffect(cornerRadius = 14.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.6f)
                    .height(18.dp)
                    .shimmerEffect(cornerRadius = 6.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(14.dp)
                    .shimmerEffect(cornerRadius = 4.dp)
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(12.dp)
                .shimmerEffect(cornerRadius = 4.dp)
        )
    }
}

// --- Shimmer List Screen Placeholder ---
@Composable
fun ShimmerSkeletonListScreen(
    itemCount: Int = 6,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(top = 16.dp)
    ) {
        repeat(itemCount) {
            ShimmerSkeletonListItem()
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
```

---

### 2.3 Reusable `ErrorRetryScreen` Specification

```kotlin
@Composable
fun ErrorRetryScreen(
    errorMessage: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Something Went Wrong",
    onSecondaryAction: (() -> Unit)? = null,
    secondaryActionTitle: String = "Go Back"
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = "Error Icon",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = errorMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.9f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onRetry,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .defaultMinSize(minHeight = 48.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Refresh,
                contentDescription = "Retry Action",
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Try Again",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (onSecondaryAction != null) {
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(
                onClick = onSecondaryAction,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text(
                    text = secondaryActionTitle,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
```

---

## 3. Accessibility & Dashboard Cards with Micro-Animations

### 3.1 Touch Targets & Accessibility Content Descriptions

- All buttons, icon buttons, and card clickables strictly enforce **minimum 48dp touch targets** (`Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)`).
- Every `Icon` composable receives localized, descriptive `contentDescription` strings (e.g. `contentDescription = "Navigate to location history"` instead of `null`).

---

### 3.2 Spring-Animated Dashboard Cards

Below is the specification for interactive dashboard cards with scale-down spring feedback, haptics, specular borders, and rounded corners:

```kotlin
@Composable
fun AnimatedGlassDashboardCard(
    title: String,
    value: String,
    label: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var isPressed by remember { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioLowBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_scale"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(24.dp),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        tryAwaitRelease()
                        isPressed = false
                    },
                    onTap = { onClick() }
                )
            }
            .defaultMinSize(minHeight = 120.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = "$title icon",
                        tint = accentColor,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = value,
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
```

---

### 3.3 Pull-To-Refresh Integration Specification

Material 3 `PullToRefreshBox` implementation for list screens in both apps:

```kotlin
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RefreshableListScreen(
    isRefreshing: Boolean,
    onRefresh: () -> Unit,
    content: @Composable () -> Unit
) {
    val state = rememberPullToRefreshState()

    PullToRefreshBox(
        isRefreshing = isRefreshing,
        onRefresh = onRefresh,
        state = state,
        modifier = Modifier.fillMaxSize()
    ) {
        content()
    }
}
```

---

### 3.4 Modern M3 Animated Splash Screen Specification

Integration of Android 12 `SplashScreen` API with Compose `AnimatedSplashScreen`:

```kotlin
@Composable
fun SafeNestSplashScreen(
    onSplashFinished: () -> Unit
) {
    val scale = remember { Animatable(0.7f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        launch {
            scale.animateTo(
                targetValue = 1.0f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            alpha.animateTo(
                targetValue = 1.0f,
                animationSpec = tween(durationMillis = 600)
            )
        }
        delay(1800L)
        onSplashFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.graphicsLayer {
                scaleX = scale.value
                scaleY = scale.value
                this.alpha = alpha.value
            }
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "SafeNest Shield Logo",
                    tint = Color.White,
                    modifier = Modifier.size(56.dp)
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "SafeNest",
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Family Safety & Protection",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

---

## 4. Anti-Regression & Verification Guidelines

1. **NO LOCAL GRADLE BUILDS**: Static analysis, syntax verification, and contract inspection must be executed strictly without invoking local `./gradlew` builds.
2. **Preserve Database & FCM Contracts**: Theme or UI layout refactoring must not disrupt underlying ViewModel data flows (Firebase/Supabase state collections).
3. **Ergonomics**: Maintain minimum 48dp hit targets for all touchable components and safe area cutouts (`WindowInsets`).
