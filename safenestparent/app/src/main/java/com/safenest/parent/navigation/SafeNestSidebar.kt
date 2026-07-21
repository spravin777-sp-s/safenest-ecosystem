package com.safenest.parent.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DevicesOther
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ReportProblem
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SettingsRemote
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.safenest.parent.ui.theme.Background
import com.safenest.parent.ui.theme.BorderColor
import com.safenest.parent.ui.theme.DangerRed
import com.safenest.parent.ui.theme.OfflineGrey
import com.safenest.parent.ui.theme.OnlineGreen
import com.safenest.parent.ui.theme.Primary
import com.safenest.parent.ui.theme.SidebarActive
import com.safenest.parent.ui.theme.SidebarBg
import com.safenest.parent.ui.theme.SidebarText
import com.safenest.parent.ui.theme.TextPrimary
import com.safenest.parent.ui.theme.TextSecondary

@Composable
fun SafeNestSidebar(
    currentRoute: String,
    onNavigate: (String) -> Unit,
    childName: String,
    isOnline: Boolean,
    unreadAlerts: Int,
    onClose: () -> Unit
) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val containerColor = if (isDark) Color(0xF2111318) else Color(0xF2FFFFFF)

    ModalDrawerSheet(
        modifier = Modifier.width(280.dp).fillMaxHeight(),
        drawerContainerColor = containerColor,
        drawerContentColor = MaterialTheme.colorScheme.onSurface
    ) {
        // ── Child status header ──
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar circle
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (childName.isNotEmpty()) childName.first().uppercase() else "👤",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = childName.ifEmpty { "Child" },
                        color = if (isDark) Color.White else TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    // Online/Offline pill
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (isOnline) OnlineGreen.copy(alpha = 0.15f) else OfflineGrey.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(if (isOnline) OnlineGreen else OfflineGrey)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isOnline) "Online" else "Offline",
                            color = if (isOnline) OnlineGreen else OfflineGrey,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = BorderColor, thickness = 0.5.dp)

        // ── Sidebar sections ──
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            // OVERVIEW
            item { SidebarSectionHeader("OVERVIEW") }
            item {
                SidebarItem(
                    label = "Dashboard",
                    icon = Icons.Default.Dashboard,
                    route = Screen.Dashboard.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Phone Activities",
                    icon = Icons.Default.PhoneAndroid,
                    route = Screen.Activities.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // BASIC INFO
            item { SidebarSectionHeader("BASIC INFO") }
            item {
                SidebarItem(
                    label = "Calls",
                    icon = Icons.Default.Call,
                    route = Screen.Calls.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "SMS Messages",
                    icon = Icons.Default.Sms,
                    route = Screen.Sms.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Contacts",
                    icon = Icons.Default.People,
                    route = Screen.Contacts.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Photos & Videos",
                    icon = Icons.Default.PhotoLibrary,
                    route = Screen.Media.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Installed Apps",
                    icon = Icons.Default.Apps,
                    route = Screen.InstalledApps.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // SOCIAL APPS
            item { SidebarSectionHeader("SOCIAL APPS") }
            item {
                SidebarItem(
                    label = "WhatsApp",
                    icon = Icons.Default.Chat,
                    route = Screen.WhatsApp.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Instagram",
                    icon = Icons.Default.AccountCircle,
                    route = Screen.Instagram.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Telegram",
                    icon = Icons.Default.Explore,
                    route = Screen.Telegram.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Snapchat",
                    icon = Icons.Default.Extension,
                    route = Screen.Snapchat.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "TikTok",
                    icon = Icons.Default.MoreHoriz,
                    route = Screen.TikTok.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Discord",
                    icon = Icons.Default.Language,
                    route = Screen.Discord.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "More Apps",
                    icon = Icons.Default.MoreHoriz,
                    route = Screen.MoreApps.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // BROWSER
            item { SidebarSectionHeader("BROWSER") }
            item {
                SidebarItem(
                    label = "Browser History",
                    icon = Icons.Default.History,
                    route = Screen.BrowserHistory.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Search History",
                    icon = Icons.Default.Search,
                    route = Screen.SearchHistory.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // LOCATION
            item { SidebarSectionHeader("LOCATION") }
            item {
                SidebarItem(
                    label = "Real-time Location",
                    icon = Icons.Default.GpsFixed,
                    route = Screen.Location.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Location History",
                    icon = Icons.Default.LocationOn,
                    route = Screen.LocationHistory.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Geofences",
                    icon = Icons.Default.Security,
                    route = Screen.Geofences.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // SCREEN TIME
            item { SidebarSectionHeader("SCREEN TIME") }
            item {
                SidebarItem(
                    label = "App Usage",
                    icon = Icons.Default.BarChart,
                    route = Screen.AppUsage.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "App Limits",
                    icon = Icons.Default.Timer,
                    route = Screen.AppLimits.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Schedules",
                    icon = Icons.Default.Schedule,
                    route = Screen.Schedules.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // REMOTE CONTROL
            item { SidebarSectionHeader("REMOTE CONTROL") }
            item {
                SidebarItem(
                    label = "Controls",
                    icon = Icons.Default.SettingsRemote,
                    route = Screen.Controls.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // ALERTS
            item { SidebarSectionHeader("ALERTS") }
            item {
                SidebarItemBadged(
                    label = "Alerts",
                    icon = Icons.Default.Notifications,
                    route = Screen.Alerts.route,
                    currentRoute = currentRoute,
                    badgeCount = unreadAlerts,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Keywords",
                    icon = Icons.Default.VpnKey,
                    route = Screen.Keywords.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // REPORTS
            item { SidebarSectionHeader("REPORTS") }
            item {
                SidebarItem(
                    label = "Reports",
                    icon = Icons.Default.Description,
                    route = Screen.Reports.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Activity Log",
                    icon = Icons.Default.Timeline,
                    route = Screen.ActivityLog.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // DEVICE
            item { SidebarSectionHeader("DEVICE") }
            item {
                SidebarItem(
                    label = "Device Info",
                    icon = Icons.Default.DevicesOther,
                    route = Screen.DeviceInfo.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // FAMILY
            item { SidebarSectionHeader("FAMILY") }
            item {
                SidebarItem(
                    label = "Family Chat",
                    icon = Icons.Default.Chat,
                    route = Screen.Chat.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "SOS Center",
                    icon = Icons.Default.Warning,
                    route = Screen.SOS.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Vault PIN",
                    icon = Icons.Default.Lock,
                    route = Screen.VaultPin.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }
            item {
                SidebarItem(
                    label = "Settings",
                    icon = Icons.Default.Settings,
                    route = Screen.Settings.route,
                    currentRoute = currentRoute,
                    onNavigate = onNavigate
                )
            }

            // Bottom spacer
            item { Spacer(modifier = Modifier.height(24.dp)) }
        }
    }
}

@Composable
fun SidebarSectionHeader(title: String) {
    Text(
        text = title,
        color = MaterialTheme.colorScheme.outline,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.sp,
        modifier = Modifier.padding(start = 16.dp, top = 20.dp, bottom = 6.dp)
    )
}

@Composable
fun SidebarItem(
    label: String,
    icon: ImageVector,
    route: String,
    currentRoute: String,
    onNavigate: (String) -> Unit
) {
    val isSelected = currentRoute == route || currentRoute.startsWith("$route?")
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    
    val activeTextColor = if (isDark) Color.White else TextPrimary
    val inactiveTextColor = if (isDark) Color(0xFF9CA3AF) else TextSecondary
    val activeBgColor = if (isDark) Color(0x336366F1) else SidebarActive

    NavigationDrawerItem(
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp),
                tint = if (isSelected) activeTextColor else inactiveTextColor
            )
        },
        label = {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                color = if (isSelected) activeTextColor else inactiveTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        selected = isSelected,
        onClick = { onNavigate(route) },
        modifier = Modifier
            .padding(vertical = 1.dp)
            .height(40.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = activeBgColor,
            unselectedContainerColor = Color.Transparent,
            selectedIconColor = activeTextColor,
            unselectedIconColor = inactiveTextColor,
            selectedTextColor = activeTextColor,
            unselectedTextColor = inactiveTextColor
        ),
        shape = RoundedCornerShape(8.dp)
    )
}

@Composable
fun SidebarItemBadged(
    label: String,
    icon: ImageVector,
    route: String,
    currentRoute: String,
    badgeCount: Int,
    onNavigate: (String) -> Unit
) {
    val isSelected = currentRoute == route || currentRoute.startsWith("$route?")
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    
    val activeTextColor = if (isDark) Color.White else TextPrimary
    val inactiveTextColor = if (isDark) Color(0xFF9CA3AF) else TextSecondary
    val activeBgColor = if (isDark) Color(0x336366F1) else SidebarActive

    NavigationDrawerItem(
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(20.dp),
                tint = if (isSelected) activeTextColor else inactiveTextColor
            )
        },
        label = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (isSelected) activeTextColor else inactiveTextColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (badgeCount > 0) {
                    Badge(
                        containerColor = DangerRed,
                        contentColor = Color.White
                    ) {
                        Text(
                            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        selected = isSelected,
        onClick = { onNavigate(route) },
        modifier = Modifier
            .padding(vertical = 1.dp)
            .height(40.dp),
        colors = NavigationDrawerItemDefaults.colors(
            selectedContainerColor = activeBgColor,
            unselectedContainerColor = Color.Transparent,
            selectedIconColor = activeTextColor,
            unselectedIconColor = inactiveTextColor,
            selectedTextColor = activeTextColor,
            unselectedTextColor = inactiveTextColor
        ),
        shape = RoundedCornerShape(8.dp)
    )
}
