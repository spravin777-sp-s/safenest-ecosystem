package com.safenest.parent.data.remote

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import javax.inject.Inject

class NominatimGeocoder @Inject constructor(
  private val okHttpClient: OkHttpClient
) {
  suspend fun reverseGeocode(lat: Double, lng: Double): String {
    return withContext(Dispatchers.IO) {
      try {
        val url = "https://nominatim.openstreetmap.org/reverse" +
          "?format=json&lat=$lat&lon=$lng&zoom=18&addressdetails=1"
        val request = Request.Builder()
          .url(url)
          .header("User-Agent", "SafeNest/1.0")  // Required by Nominatim
          .build()
        val response = okHttpClient.newCall(request).execute()
        val json = response.body?.string() ?: return@withContext ""
        val obj = Gson().fromJson(json, JsonObject::class.java)
        obj.get("display_name")?.asString ?: ""
      } catch (e: Exception) {
        FirebaseCrashlytics.getInstance().recordException(e)
        ""
      }
    }
  }
}