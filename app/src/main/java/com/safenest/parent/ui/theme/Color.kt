package com.safenest.parent.ui.theme

import androidx.compose.ui.graphics.Color

// Backgrounds (Light Glass Theme)
val BackgroundStart = Color(0xFFF3F4F6)  // Light Gray/White
val BackgroundEnd = Color(0xFFE5E7EB)    // Slightly darker gray
val Background = BackgroundStart
val Surface = Color(0x26000000)          // Glass (15% black)
val Surface2 = Color(0x33000000)         // Denser glass (20% black)
val Surface3 = Color(0x40000000)         // Solid accent (25% black)
val BorderColor = Color(0x1A000000)      // Soft black border for glass

// Primary (Vibrant iOS Indigo/Blue)
val Primary = Color(0xFF4F46E5)          // Indigo primary
val PrimaryVariant = Color(0xFF6366F1)   // Lighter indigo
val PrimaryContainer = Color(0x404F46E5) // Indigo container

// Accents
val AccentBlue = Color(0xFF3B82F6)       // Blue
val AccentTeal = Color(0xFF14B8A6)       // Teal

// Status
val SuccessGreen = Color(0xFF10B981)     // Green
val WarningAmber = Color(0xFFF59E0B)     // Amber
val DangerRed = Color(0xFFEF4444)        // Red
val CriticalRed = Color(0xFFDC2626)      // Crimson critical
val PurpleAI = Color(0xFF8B5CF6)         // Purple AI

// Text (Dark)
val TextPrimary = Color(0xFF111827)      // Almost black
val TextSecondary = Color(0xFF4B5563)    // Gray 600
val TextMuted = Color(0xFF9CA3AF)        // Gray 400

// Sidebar
val SidebarBg = Color(0xCCFFFFFF)        // 80% opaque white glass
val SidebarActive = Color(0x404F46E5)    // Active highlight
val SidebarText = Color(0xFF111827)      // Dark text

// Online/Offline
val OnlineGreen = Color(0xFF10B981)
val OfflineGrey = Color(0xFF9CA3AF)

// Legacy compatibility aliases
val DarkBackground = Background
val DarkSurface = Surface
val DarkSurface2 = Surface2
val DarkSurface3 = Surface3
val BluePrimary = Primary
val BluePrimaryDark = PrimaryVariant
val BluePrimaryLight = AccentBlue
val PurpleSecondary = PurpleAI
val AccentCyan = AccentTeal
val GreenSuccess = SuccessGreen
val OrangeWarning = WarningAmber
val RedDanger = DangerRed
val PrimaryText = TextPrimary
val SecondaryText = TextSecondary
val Separator = BorderColor

val GlassBg = Color(0x1AFFFFFF)
val GlassBorder = Color(0x33FFFFFF)
val GlassHighlight = Color(0x4DFFFFFF)

val TealInfo = AccentTeal
val IndigoAnalytics = AccentBlue
val PinkMedia = Color(0xFFEC4899)
val AmberDevice = WarningAmber

val CategoryLocation = SuccessGreen
val CategoryMessages = AccentTeal
val CategoryCalls = AccentBlue
val CategoryApps = Primary
val CategoryWeb = AccentTeal
val CategoryDevice = WarningAmber
val CategoryAlerts = DangerRed
val CategorySos = CriticalRed
