package com.safenest.parent.navigation

sealed class Screen(val route: String) {
    // Auth flow
    object Login : Screen("login")
    object Signup : Screen("signup")
    object Setup : Screen("setup")
    object Pairing : Screen("pairing")

    // Overview
    object Dashboard : Screen("dashboard")
    object Activities : Screen("activities")

    // Basic info
    object Calls : Screen("calls")
    object Sms : Screen("sms")
    object Contacts : Screen("contacts")
    object Media : Screen("media")
    object InstalledApps : Screen("installed_apps")

    // Social apps
    object WhatsApp : Screen("whatsapp")
    object Instagram : Screen("instagram")
    object Telegram : Screen("telegram")
    object Snapchat : Screen("snapchat")
    object TikTok : Screen("tiktok")
    object Discord : Screen("discord")
    object MoreApps : Screen("more_apps")

    // Browser
    object BrowserHistory : Screen("browser_history")
    object SearchHistory : Screen("search_history")

    // Location
    object Location : Screen("location")
    object LocationHistory : Screen("location_history")
    object Geofences : Screen("geofences")

    // Screen time
    object AppUsage : Screen("app_usage")
    object AppLimits : Screen("app_limits")
    object Schedules : Screen("schedules")

    // Remote control
    object Controls : Screen("controls")
    object LiveActivity : Screen("live_activity/{commandId}") {
        fun createRoute(commandId: String) = "live_activity/$commandId"
    }

    // Alerts
    object Alerts : Screen("alerts")
    object Keywords : Screen("keywords")

    // Reports
    object Reports : Screen("reports")
    object ActivityLog : Screen("activity_log")

    // Device
    object DeviceInfo : Screen("device_info")

    // Family
    object Chat : Screen("chat")
    object SOS : Screen("sos")
    object Settings : Screen("settings")
    object VaultPin : Screen("vault_pin")
    object ScheduledMonitoring : Screen("scheduled_monitoring")

    // Deep detail views
    object ContactDetail : Screen("contact_detail/{contactId}") {
        fun createRoute(contactId: String) = "contact_detail/$contactId"
    }
    object CallDetail : Screen("call_detail/{callId}") {
        fun createRoute(callId: String) = "call_detail/$callId"
    }
}

fun getScreenTitle(route: String): String = when (route) {
    Screen.Login.route -> "Login"
    Screen.Signup.route -> "Sign Up"
    Screen.Setup.route -> "Setup"
    Screen.Pairing.route -> "Pair Device"
    Screen.Dashboard.route -> "Dashboard"
    Screen.Activities.route -> "Phone Activities"
    Screen.Calls.route -> "Calls"
    Screen.Sms.route -> "SMS Messages"
    Screen.Contacts.route -> "Contacts"
    Screen.Media.route -> "Photos & Videos"
    Screen.InstalledApps.route -> "Installed Apps"
    Screen.WhatsApp.route -> "WhatsApp"
    Screen.Instagram.route -> "Instagram"
    Screen.Telegram.route -> "Telegram"
    Screen.Snapchat.route -> "Snapchat"
    Screen.TikTok.route -> "TikTok"
    Screen.Discord.route -> "Discord"
    Screen.MoreApps.route -> "More Apps"
    Screen.BrowserHistory.route -> "Browser History"
    Screen.SearchHistory.route -> "Search History"
    Screen.Location.route -> "Real-time Location"
    Screen.LocationHistory.route -> "Location History"
    Screen.Geofences.route -> "Geofences"
    Screen.AppUsage.route -> "App Usage"
    Screen.AppLimits.route -> "App Limits"
    Screen.Schedules.route -> "Schedules"
    Screen.Controls.route -> "Remote Control"
    Screen.LiveActivity.route -> "Live Activity Stream"
    Screen.Alerts.route -> "Alerts"
    Screen.Keywords.route -> "Keywords"
    Screen.Reports.route -> "Reports"
    Screen.ActivityLog.route -> "Activity Log"
    Screen.DeviceInfo.route -> "Device Info"
    Screen.Chat.route -> "Family Chat"
    Screen.SOS.route -> "SOS Center"
    Screen.Settings.route -> "Settings"
    Screen.VaultPin.route -> "Vault PIN"
    else -> "SafeNest"
}
