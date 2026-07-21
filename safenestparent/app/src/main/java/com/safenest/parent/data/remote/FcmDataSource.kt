package com.safenest.parent.data.remote

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.Gson
import com.safenest.parent.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FcmDataSource @Inject constructor(
  private val firebase: FirebaseManager,
  private val okHttpClient: OkHttpClient
) {
  // Send FCM using Firebase Admin REST API
  // Uses server key from Firebase Console > Project Settings > Cloud Messaging
  suspend fun sendCommandToChild(
    childFcmToken: String,
    commandId: String,
    commandType: String,
    params: Map<String, Any> = emptyMap()
  ) {
    withContext(Dispatchers.IO) {
      try {
        val serverKey = BuildConfig.FCM_SERVER_KEY
        val payload = JSONObject().apply {
          put("to", childFcmToken)
          put("priority", "high")
          put("data", JSONObject().apply {
            put("commandType", commandType)
            put("commandId", commandId)
            put("params", Gson().toJson(params))
          })
        }

        val request = Request.Builder()
          .url("https://fcm.googleapis.com/fcm/send")
          .header("Authorization", "key=$serverKey")
          .header("Content-Type", "application/json")
          .post(payload.toString().toRequestBody("application/json".toMediaType()))
          .build()

        val response = okHttpClient.newCall(request).execute()
        if (!response.isSuccessful) {
          android.util.Log.w("FcmDataSource", "FCM send failed: ${response.code} ${response.body?.string()}. Falling back to Firestore listener.")
        }
      } catch (e: Exception) {
        android.util.Log.e("FcmDataSource", "FCM Exception, falling back to Firestore", e)
      }
    }
  }

  suspend fun sendChatNotificationToChild(
    childFcmToken: String,
    messageText: String
  ) {
    withContext(Dispatchers.IO) {
      try {
        val serverKey = BuildConfig.FCM_SERVER_KEY
        val payload = JSONObject().apply {
          put("to", childFcmToken)
          put("priority", "high")
          put("data", JSONObject().apply {
            put("alertType", "chat_message")
            put("text", messageText)
          })
        }

        val request = Request.Builder()
          .url("https://fcm.googleapis.com/fcm/send")
          .header("Authorization", "key=$serverKey")
          .header("Content-Type", "application/json")
          .post(payload.toString().toRequestBody("application/json".toMediaType()))
          .build()

        okHttpClient.newCall(request).execute()
      } catch (e: Exception) {
        android.util.Log.e("FcmDataSource", "FCM Exception for chat notification", e)
      }
    }
  }
}