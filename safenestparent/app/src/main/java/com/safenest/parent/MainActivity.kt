package com.safenest.parent

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.core.content.ContextCompat
import com.safenest.parent.navigation.SafeNestNavGraph
import com.safenest.parent.presentation.sos.GlobalSosViewModel
import com.safenest.parent.ui.components.SosAlertOverlay
import com.safenest.parent.ui.theme.SafeNestTheme
import androidx.hilt.navigation.compose.hiltViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : FragmentActivity() {
  private var navigateTo = mutableStateOf<String?>(null)

  private val requestNotificationPermissionLauncher = registerForActivityResult(
    ActivityResultContracts.RequestPermission()
  ) { isGranted: Boolean ->
    // Action can be logged or handled if needed
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    CrashLogger.init()
    enableEdgeToEdge()

    // Immersive mode: completely hide status and navigation bars
    val controller = androidx.core.view.WindowCompat.getInsetsController(window, window.decorView)
    controller.hide(androidx.core.view.WindowInsetsCompat.Type.systemBars())
    controller.systemBarsBehavior = androidx.core.view.WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
    
    // Allow drawing into the notch/cutout area to prevent black bars
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        window.attributes.layoutInDisplayCutoutMode = android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
    }

    // Request notification permission on Android 13+ (API 33+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      if (ContextCompat.checkSelfPermission(
          this,
          Manifest.permission.POST_NOTIFICATIONS
        ) != PackageManager.PERMISSION_GRANTED
      ) {
        requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
      }
    }

    navigateTo.value = intent.getStringExtra("navigate_to")
    setContent {
      SafeNestTheme {
        androidx.compose.foundation.layout.Box(modifier = androidx.compose.ui.Modifier.fillMaxSize()) {
          SafeNestNavGraph(startScreen = navigateTo.value)

          val sosViewModel: GlobalSosViewModel = hiltViewModel()
          val activeSosEvents by sosViewModel.activeSosEvents.collectAsState()

          val firstActiveSos = activeSosEvents.firstOrNull { it.resolvedAt == null }
          if (firstActiveSos != null) {
            SosAlertOverlay(
              sosEvent = firstActiveSos,
              onResolve = { sosViewModel.resolveSos(it) },
              onCallChild = { },
              onOpenMap = {
                val uri = android.net.Uri.parse("geo:${firstActiveSos.latitude},${firstActiveSos.longitude}")
                val mapIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, uri)
                startActivity(mapIntent)
              }
            )
          }
        }
      }
    }
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    navigateTo.value = intent.getStringExtra("navigate_to")
  }
}