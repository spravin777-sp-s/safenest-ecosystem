package com.safenest.parent.security.livestream

import com.google.firebase.functions.FirebaseFunctions
import kotlinx.coroutines.tasks.await

class AgoraTokenRepository(private val functions: FirebaseFunctions) {
    suspend fun fetchToken(channelId: String, uid: Int): Result<String> {
        return try {
            val data = hashMapOf(
                "channelId" to channelId,
                "uid" to uid,
                "role" to "publisher", // Or subscriber based on context
                "expireTime" to 3600
            )

            val result = functions
                .getHttpsCallable("generateAgoraToken")
                .call(data)
                .await()

            val token = (result.data as? Map<*, *>)?.get("token") as? String

            if (token != null) {
                Result.success(token)
            } else {
                Result.failure(Exception("Token not found in response"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
