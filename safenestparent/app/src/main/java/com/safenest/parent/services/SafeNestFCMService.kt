package com.safenest.parent.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import com.safenest.parent.MainActivity
import com.safenest.parent.R
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@AndroidEntryPoint
class SafeNestFCMService : FirebaseMessagingService() {

  @javax.inject.Inject lateinit var firebaseManager: com.safenest.parent.data.remote.FirebaseManager

  private val serviceJob = kotlinx.coroutines.SupervisorJob()
  private val serviceScope = kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO + serviceJob)
  private val notificationIdCounter = java.util.concurrent.atomic.AtomicInteger(10000)

  override fun onDestroy() {
    super.onDestroy()
    serviceJob.cancel()
  }

  override fun onNewToken(token: String) {
    super.onNewToken(token)
    val uid = firebaseManager.auth.currentUser?.uid ?: return
    serviceScope.launch {
      try {
        firebaseManager.firestore.collection(com.safenest.parent.constants.FirebaseConstants.Collections.PARENTS)
          .document(uid).update("fcmToken", token)
          .await()
      } catch (e: Exception) {
        com.google.firebase.crashlytics.FirebaseCrashlytics.getInstance().recordException(e)
      }
    }
  }

  override fun onCreate() {
    super.onCreate()
    createChannel("safenest_warning", "SafeNest Notifications", NotificationManager.IMPORTANCE_DEFAULT)
  }

  override fun onMessageReceived(message: RemoteMessage) {
    super.onMessageReceived(message)

    val data = message.data
    val type = data["type"] ?: return

    when (type) {
      "sos" -> showSosNotification(data)
      "alert" -> showAlertNotification(data)
      "keyword_hit" -> showKeywordNotification(data)
      "geofence_enter" -> showGeofenceNotification(data, "entered")
      "geofence_exit" -> showGeofenceNotification(data, "left")
      "app_installed" -> showAppNotification(data)
      "device_event" -> showDeviceEventNotification(data)
      "chat_message" -> showChatNotification(data)
      else -> showGenericNotification(data)
    }
  }

  private fun showSosNotification(data: Map<String, String>) {
    val title = "🚨 SOS ALERT"
    val message = data["message"] ?: "Your child has triggered an emergency alert!"

    val intent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra("navigate_to", "sos")
    }
    val pendingIntent = PendingIntent.getActivity(
      this, notificationIdCounter.incrementAndGet(), intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(this, "sos_alert")
      .setSmallIcon(android.R.drawable.ic_dialog_alert)
      .setContentTitle(title)
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setPriority(NotificationCompat.PRIORITY_MAX)
      .setCategory(NotificationCompat.CATEGORY_ALARM)
      .setAutoCancel(false)
      .setOngoing(true)
      .setContentIntent(pendingIntent)
      .build()

    val manager = getSystemService(NotificationManager::class.java)
    createChannel("sos_alert", "SOS Emergency", NotificationManager.IMPORTANCE_HIGH)
    manager.notify(9999, notification)
  }

  private fun showChatNotification(data: Map<String, String>) {
    val text = data["text"] ?: "New message from child"
    showNotification("chat_messages", "Chat Messages", "Message from Child", text, NotificationManager.IMPORTANCE_HIGH, "messages")
  }

  private fun showAlertNotification(data: Map<String, String>) {
    val title = data["title"] ?: "Alert"
    val message = data["message"] ?: ""
    showNotification("alerts", "Alerts", title, message, NotificationManager.IMPORTANCE_HIGH, "alerts")
  }

  private fun showKeywordNotification(data: Map<String, String>) {
    val keyword = data["keyword"] ?: ""
    val source = data["source"] ?: ""
    showNotification(
      "keywords", "Keyword Alerts",
      "⚠️ Keyword detected: $keyword",
      "Found in $source",
      NotificationManager.IMPORTANCE_HIGH
    )
  }

  private fun showGeofenceNotification(data: Map<String, String>, action: String) {
    val zoneName = data["zoneName"] ?: "Unknown zone"
    showNotification(
      "geofence", "Geofence",
      "📍 Geofence Alert",
      "Your child has $action $zoneName",
      NotificationManager.IMPORTANCE_DEFAULT
    )
  }

  private fun showAppNotification(data: Map<String, String>) {
    val appName = data["appName"] ?: "Unknown app"
    showNotification(
      "app_alerts", "App Alerts",
      "📱 New app installed",
      "$appName was installed on your child's device",
      NotificationManager.IMPORTANCE_DEFAULT
    )
  }

  private fun showDeviceEventNotification(data: Map<String, String>) {
    val eventType = data["eventType"] ?: "Unknown"
    showNotification(
      "device_events", "Device Events",
      "⚙️ Device Event",
      eventType.replace("_", " ").replaceFirstChar { it.uppercase() },
      NotificationManager.IMPORTANCE_LOW
    )
  }

  private fun showGenericNotification(data: Map<String, String>) {
    val title = data["title"] ?: "SafeNest"
    val message = data["message"] ?: ""
    showNotification("generic", "Notifications", title, message, NotificationManager.IMPORTANCE_DEFAULT)
  }

  private fun showNotification(
    channelId: String,
    channelName: String,
    title: String,
    message: String,
    importance: Int,
    navigateTo: String? = null
  ) {
    val intent = Intent(this, MainActivity::class.java).apply {
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      if (navigateTo != null) {
        putExtra("navigate_to", navigateTo)
      }
    }
    val pendingIntent = PendingIntent.getActivity(
      this, notificationIdCounter.incrementAndGet(), intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    val notification = NotificationCompat.Builder(this, channelId)
      .setSmallIcon(android.R.drawable.ic_dialog_info)
      .setContentTitle(title)
      .setContentText(message)
      .setStyle(NotificationCompat.BigTextStyle().bigText(message))
      .setPriority(importance)
      .setAutoCancel(true)
      .setContentIntent(pendingIntent)
      .build()

    val manager = getSystemService(NotificationManager::class.java)
    createChannel(channelId, channelName, importance)
    manager.notify(notificationIdCounter.incrementAndGet(), notification)
  }

  private fun createChannel(channelId: String, channelName: String, importance: Int) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val channel = NotificationChannel(
        channelId, channelName, importance
      ).apply {
        description = "SafeNest notifications"
      }
      val manager = getSystemService(NotificationManager::class.java)
      manager.createNotificationChannel(channel)
    }
  }
}
