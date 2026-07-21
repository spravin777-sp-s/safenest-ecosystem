package com.safenest.child.pairing

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging
import com.safenest.child.core.supabase.SupabaseManager
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PairingManager @Inject constructor(
    private val supabaseManager: SupabaseManager,
    private val firestore: FirebaseFirestore
) {
    data class PairResult(val childId: String, val parentId: String)

    suspend fun pairDevice(code: String, childName: String): Result<PairResult> {
        return try {
            // 1. Validate code in Firestore
            val docRef = firestore.collection("pairingCodes").document(code)
            val doc = docRef.get().await()

            if (!doc.exists()) {
                return Result.failure(Exception("Invalid pairing code. Please check and try again."))
            }

            val consumed = doc.getBoolean("consumed") ?: false
            if (consumed) {
                return Result.failure(Exception("This pairing code has already been used."))
            }

            val expiresAt = doc.getString("expiresAt")
            if (expiresAt != null) {
                val sdf = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", java.util.Locale.US).apply {
                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                }
                val expiry = sdf.parse(expiresAt)
                if (expiry != null && expiry.before(java.util.Date())) {
                    return Result.failure(Exception("Pairing code has expired. Please generate a new one from the Parent app."))
                }
            }

            val parentId = doc.getString("parentId")
                ?: return Result.failure(Exception("Pairing code is missing parent info. Please regenerate."))

            // 2. Get FCM token for push notifications
            val fcmToken = try {
                FirebaseMessaging.getInstance().token.await()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to get FCM token: ${e.message}")
                ""
            }

            // 3. Generate a unique childId
            val childId = "child_${System.currentTimeMillis()}_${(1000..9999).random()}"

            // 4. Mark the code as consumed in Firestore (parent's listener will pick this up)
            docRef.update(mapOf(
                "consumed" to true,
                "childId" to childId,
                "childName" to childName,
                "fcmToken" to fcmToken,
                "pairedAt" to java.util.Date().time
            )).await()

            // 5. Write the child device record to Supabase so parent can query it
            try {
                supabaseManager.primaryClient.from("children").upsert(mapOf(
                    "id" to childId,
                    "parent_id" to parentId,
                    "name" to childName,
                    "fcm_token" to fcmToken,
                    "paired_at" to System.currentTimeMillis(),
                    "is_online" to true
                ))
                Log.d(TAG, "Child device registered in Supabase: $childId")
            } catch (e: Exception) {
                // Non-fatal: Firestore pairing already succeeded, Supabase sync can retry
                Log.w(TAG, "Supabase registration failed (will retry): ${e.message}")
            }

            Log.d(TAG, "Pairing successful! childId=$childId, parentId=$parentId")
            Result.success(PairResult(childId, parentId))

        } catch (e: Exception) {
            Log.e(TAG, "Pairing process failed: ${e.message}", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "PairingManager"
    }
}
