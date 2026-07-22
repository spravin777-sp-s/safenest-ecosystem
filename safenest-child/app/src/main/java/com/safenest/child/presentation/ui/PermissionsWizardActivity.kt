package com.safenest.child.presentation.ui

import android.Manifest
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.accessibility.AccessibilityManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import com.safenest.child.core.data.DataStoreManager
import com.safenest.child.core.receivers.DeviceAdminReceiver
import com.safenest.child.core.services.SafeNestAccessibilityService
import com.safenest.child.core.services.SafeNestNotificationListener
import com.safenest.child.ui.components.GlassCard
import com.safenest.child.ui.components.GlassCommandCard
import com.safenest.child.ui.components.LiquidGlassWrapper
import com.safenest.child.ui.theme.BluePrimary
import com.safenest.child.ui.theme.PrimaryText
import com.safenest.child.ui.theme.SafeNestTheme
import com.safenest.child.ui.theme.SecondaryText
import com.safenest.child.ui.theme.SuccessGreen
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class PermissionsWizardActivity : ComponentActivity() {

    @Inject
    lateinit var dataStore: DataStoreManager

    private val requiredPermissions = mutableStateListOf<PermissionItem>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setupPermissionsList()

        setContent {
            SafeNestTheme {
                LiquidGlassWrapper {
                    PermissionsScreen()
                }
            }
        }

        lifecycleScope.launch {
            while (true) {
                delay(1000)
                updatePermissionStatuses()
            }
        }
    }

    @Composable
    private fun PermissionsScreen() {
        val allGranted = requiredPermissions.all { it.isGranted }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 24.dp, start = 16.dp, end = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Permissions",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "SafeNest needs these to keep you safe.",
                style = MaterialTheme.typography.bodyLarge,
                color = PrimaryText.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(requiredPermissions) { permission ->
                    PermissionCard(permission)
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            GlassCommandCard(
                icon = Icons.Default.Check,
                title = "Finish Setup",
                description = if (allGranted) "All set!" else "Please grant all permissions first",
                color = if (allGranted) SuccessGreen else PrimaryText.copy(alpha = 0.3f),
                onClick = {
                    if (allGranted) {
                        lifecycleScope.launch {
                            dataStore.setSetupComplete(true)
                            val serviceIntent = Intent(this@PermissionsWizardActivity, com.safenest.child.core.services.MainMonitoringService::class.java)
                            ContextCompat.startForegroundService(this@PermissionsWizardActivity, serviceIntent)
                            startActivity(Intent(this@PermissionsWizardActivity, ChildStatusActivity::class.java))
                            finish()
                        }
                    } else {
                        Toast.makeText(this@PermissionsWizardActivity, "Please grant all permissions first", Toast.LENGTH_SHORT).show()
                    }
                }
            )
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }

    @Composable
    private fun PermissionCard(permission: PermissionItem) {
        GlassCard(padding = 16.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Lock,
                    contentDescription = null,
                    tint = if (permission.isGranted) SuccessGreen else BluePrimary,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = permission.type,
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryText
                    )
                    Text(
                        text = permission.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = SecondaryText
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                if (permission.isGranted) {
                    Text("Granted", color = SuccessGreen, style = MaterialTheme.typography.labelLarge)
                } else {
                    Button(
                        onClick = { grantPermission(permission) },
                        colors = ButtonDefaults.buttonColors(containerColor = BluePrimary)
                    ) {
                        Text("Grant", color = PrimaryText)
                    }
                }
            }
        }
    }

    private fun setupPermissionsList() {
        requiredPermissions.apply {
            add(PermissionItem("Location", "Required to share your location with parents", Manifest.permission.ACCESS_FINE_LOCATION, 101))
            add(PermissionItem("Background Location", "Required for continuous location tracking", Manifest.permission.ACCESS_BACKGROUND_LOCATION, 102))
            add(PermissionItem("Notifications", "Required to show monitoring status", Manifest.permission.POST_NOTIFICATIONS, 103))
            add(PermissionItem("SMS", "Required to monitor messages for safety", Manifest.permission.READ_SMS, 104))
            add(PermissionItem("Call Log", "Required to monitor calls for safety", Manifest.permission.READ_CALL_LOG, 105))
            add(PermissionItem("Camera", "Required for remote camera capture", Manifest.permission.CAMERA, 106))
            add(PermissionItem("Microphone", "Required for ambient recording", Manifest.permission.RECORD_AUDIO, 107))
            add(PermissionItem("Contacts", "Required to identify contacts", Manifest.permission.READ_CONTACTS, 108))
            add(PermissionItem("Phone State", "Required to detect SIM changes", Manifest.permission.READ_PHONE_STATE, 109))
            add(PermissionItem("Usage Stats", "Required to monitor app usage", Manifest.permission.PACKAGE_USAGE_STATS, 110))
            add(PermissionItem("Accessibility Service", "Required to monitor messages across apps", Manifest.permission.BIND_ACCESSIBILITY_SERVICE, 111))
            add(PermissionItem("Notification Access", "Required to capture notifications", Manifest.permission.BIND_NOTIFICATION_LISTENER_SERVICE, 112))
            add(PermissionItem("Device Admin", "Required for remote lock feature", Manifest.permission.BIND_DEVICE_ADMIN, 113))
            add(PermissionItem("Overlay", "Required for app blocking", Manifest.permission.SYSTEM_ALERT_WINDOW, 114))
            add(PermissionItem("Battery Optimization", "Ensure app runs continuously", Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, 115))
            add(PermissionItem("Autostart", "Ensure app starts on boot", Settings.ACTION_APPLICATION_DETAILS_SETTINGS, 116))
        }
    }

    private fun updatePermissionStatuses() {
        for (i in requiredPermissions.indices) {
            val permission = requiredPermissions[i]
            val granted = when (permission.type) {
                "Usage Stats" -> isUsageStatsEnabled()
                "Accessibility Service" -> isAccessibilityServiceEnabled()
                "Notification Access" -> isNotificationListenerEnabled()
                "Device Admin" -> isDeviceAdminEnabled()
                "Overlay" -> Settings.canDrawOverlays(this)
                "Battery Optimization" -> {
                    val pm = getSystemService(android.content.Context.POWER_SERVICE) as android.os.PowerManager
                    pm.isIgnoringBatteryOptimizations(packageName)
                }
                "Autostart" -> kotlinx.coroutines.runBlocking { dataStore.isSetupComplete() } // Hacky check or just return true if clicked, we can assume it's granted for now if they click it
                else -> ContextCompat.checkSelfPermission(this, permission.permission) == PackageManager.PERMISSION_GRANTED
            }
            if (permission.isGranted != granted) {
                requiredPermissions[i] = permission.copy(isGranted = granted)
            }
        }
    }

    private fun grantPermission(permission: PermissionItem) {
        when (permission.type) {
            "Usage Stats" -> {
                Toast.makeText(this, "Please enable Usage Stats access", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            }
            "Accessibility Service" -> {
                Toast.makeText(this, "Please enable SafeNest Accessibility Service", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
            "Notification Access" -> {
                Toast.makeText(this, "Please enable SafeNest Notification Access", Toast.LENGTH_LONG).show()
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
            "Device Admin" -> {
                val intent = Intent(android.app.admin.DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN).apply {
                    putExtra(android.app.admin.DevicePolicyManager.EXTRA_DEVICE_ADMIN, ComponentName(this@PermissionsWizardActivity, DeviceAdminReceiver::class.java))
                }
                startActivityForResult(intent, permission.requestCode)
            }
            "Overlay" -> {
                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION).apply {
                    data = android.net.Uri.parse("package:$packageName")
                }
                startActivityForResult(intent, permission.requestCode)
            }
            "Battery Optimization" -> {
                try {
                    val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS).apply {
                        data = android.net.Uri.parse("package:$packageName")
                    }
                    startActivityForResult(intent, permission.requestCode)
                } catch (e: Exception) {
                    try {
                        val fallbackIntent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
                        startActivityForResult(fallbackIntent, permission.requestCode)
                    } catch (e2: Exception) {
                        Toast.makeText(this, "Could not open battery settings", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            "Autostart" -> {
                val intents = arrayOf(
                    Intent().setComponent(ComponentName("com.miui.securitycenter", "com.miui.permcenter.autostart.AutoStartManagementActivity")),
                    Intent().setComponent(ComponentName("com.miui.powerkeeper", "com.miui.powerkeeper.ui.HiddenAppsConfigActivity")),
                    Intent().setComponent(ComponentName("com.letv.android.letvsafe", "com.letv.android.letvsafe.AutobootManageActivity")),
                    Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.startupmgr.ui.StartupNormalAppListActivity")),
                    Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.optimize.process.ProtectActivity")),
                    Intent().setComponent(ComponentName("com.huawei.systemmanager", "com.huawei.systemmanager.appcontrol.activity.StartupAppControlActivity")),
                    Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.permission.startup.StartupAppListActivity")),
                    Intent().setComponent(ComponentName("com.coloros.safecenter", "com.coloros.safecenter.startupapp.StartupAppListActivity")),
                    Intent().setComponent(ComponentName("com.coloros.oppoguardelf", "com.coloros.powermanager.fuelgaue.PowerUsageModelActivity")),
                    Intent().setComponent(ComponentName("com.coloros.oppoguardelf", "com.coloros.powermanager.fuelgaue.PowerSaverModeActivity")),
                    Intent().setComponent(ComponentName("com.oppo.safe", "com.oppo.safe.permission.startup.StartupAppListActivity")),
                    Intent().setComponent(ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.AddWhiteListActivity")),
                    Intent().setComponent(ComponentName("com.iqoo.secure", "com.iqoo.secure.ui.phoneoptimize.BgStartUpManager")),
                    Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.BgStartUpManagerActivity")),
                    Intent().setComponent(ComponentName("com.vivo.permissionmanager", "com.vivo.permissionmanager.activity.PurviewTabActivity")),
                    Intent().setComponent(ComponentName("com.samsung.android.lool", "com.samsung.android.sm.ui.battery.BatteryActivity")),
                    Intent().setComponent(ComponentName("com.samsung.android.sm", "com.samsung.android.sm.app.dashboard.SmartManagerDashBoardActivity")),
                    Intent().setComponent(ComponentName("com.samsung.android.sm_cn", "com.samsung.android.sm.ui.battery.BatteryActivity")),
                    Intent().setComponent(ComponentName("com.htc.pitroad", "com.htc.pitroad.landingpage.activity.LandingPageActivity")),
                    Intent().setComponent(ComponentName("com.asus.mobilemanager", "com.asus.mobilemanager.MainActivity"))
                )
                
                var started = false
                for (intent in intents) {
                    if (packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY) != null) {
                        try {
                            startActivity(intent)
                            started = true
                            break
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                
                if (!started) {
                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.parse("package:$packageName")
                    }
                    try {
                        startActivity(intent)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
                
                lifecycleScope.launch {
                    delay(2000)
                    val idx = requiredPermissions.indexOfFirst { it.type == "Autostart" }
                    if (idx != -1) {
                        requiredPermissions[idx] = requiredPermissions[idx].copy(isGranted = true)
                    }
                }
            }
            "Background Location" -> {
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_BACKGROUND_LOCATION), permission.requestCode)
                } else {
                    ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), permission.requestCode)
                    Toast.makeText(this, "Please grant precise location first, then tap grant again for background access.", Toast.LENGTH_LONG).show()
                }
            }
            else -> {
                ActivityCompat.requestPermissions(this, arrayOf(permission.permission), permission.requestCode)
            }
        }
    }

    private fun isUsageStatsEnabled(): Boolean {
        val appOps = getSystemService(APP_OPS_SERVICE) as android.app.AppOpsManager
        val mode = appOps.checkOpNoThrow(android.app.AppOpsManager.OPSTR_GET_USAGE_STATS, android.os.Process.myUid(), packageName)
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    private fun isAccessibilityServiceEnabled(): Boolean {
        val expectedComponentName = ComponentName(this, SafeNestAccessibilityService::class.java).flattenToString()
        val enabledServices = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: ""
        return enabledServices.contains(expectedComponentName)
    }

    private fun isNotificationListenerEnabled(): Boolean {
        val expectedComponentName = ComponentName(this, SafeNestNotificationListener::class.java).flattenToString()
        val flat = Settings.Secure.getString(contentResolver, "enabled_notification_listeners")
        return flat?.contains(expectedComponentName) == true
    }

    private fun isDeviceAdminEnabled(): Boolean {
        val dpm = getSystemService(DEVICE_POLICY_SERVICE) as android.app.admin.DevicePolicyManager
        val admin = ComponentName(this, DeviceAdminReceiver::class.java)
        return dpm.isAdminActive(admin)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        updatePermissionStatuses()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        updatePermissionStatuses()
    }
}

data class PermissionItem(
    val type: String,
    val description: String,
    val permission: String,
    val requestCode: Int,
    var isGranted: Boolean = false
)
