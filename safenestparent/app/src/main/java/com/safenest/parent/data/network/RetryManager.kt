package com.safenest.parent.data.network

import android.util.Log
import kotlinx.coroutines.delay
import java.io.IOException
import java.net.SocketTimeoutException
import kotlin.math.min
import kotlin.math.pow
import kotlin.random.Random
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RetryManager @Inject constructor() {

    suspend fun <T> executeWithRetry(
        maxAttempts: Int = 3,
        initialDelayMs: Long = 1000L,
        maxDelayMs: Long = 10000L,
        factor: Double = 2.0,
        jitterFactor: Double = 0.1,
        shouldRetry: (Throwable) -> Boolean = ::isTransientException,
        block: suspend () -> T
    ): T {
        var currentAttempt = 0

        while (true) {
            try {
                currentAttempt++
                return block()
            } catch (e: Throwable) {
                if (currentAttempt >= maxAttempts || !shouldRetry(e)) {
                    Log.e("RetryManager", "Max attempts ($maxAttempts) reached or non-retriable error: ${e.message}")
                    throw e
                }

                val calculatedDelay = min(initialDelayMs * factor.pow(currentAttempt - 1), maxDelayMs.toDouble())
                val jitter = calculatedDelay * jitterFactor * Random.nextDouble(-1.0, 1.0)
                val finalDelayMs = (calculatedDelay + jitter).toLong().coerceAtLeast(100L)

                Log.w("RetryManager", "Attempt $currentAttempt failed (${e.message}). Retrying in ${finalDelayMs}ms...")
                delay(finalDelayMs)
            }
        }
    }

    private fun isTransientException(throwable: Throwable): Boolean {
        return when (throwable) {
            is IOException,
            is SocketTimeoutException -> true
            else -> {
                val msg = throwable.message?.lowercase() ?: ""
                msg.contains("timeout") || msg.contains("connection refused") || msg.contains("503") || msg.contains("502")
            }
        }
    }
}
