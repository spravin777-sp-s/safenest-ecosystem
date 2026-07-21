package com.safenest.child.pairing

import com.safenest.child.constants.FirebaseConstants
import android.util.Log

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.delay
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PairingManager @Inject constructor() {
    data class PairResult(val childId: String, val parentId: String)

    suspend fun pairDevice(code: String, childName: String): Result<PairResult> {
        return try {

            // firestore.enableNetwork().await()
            delay(500)

            // Get FCM token early so it can be included in the profile
            val fcmToken = try {
                FirebaseMessaging.getInstance().token.await()
            } catch (e: Exception) {
                Log.w(TAG, "Failed to get FCM token during pairing", e)
                ""
            }

            // STUBBED: Firebase dependencies were removed.
            val childId = "stubbed_child_id"
            val parentId = "stubbed_parent_id"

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
