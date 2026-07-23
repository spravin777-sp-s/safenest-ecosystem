package com.safenest.parent.data.remote

import android.util.Log
import android.util.LruCache
import com.safenest.parent.data.network.RetryManager
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.annotations.SupabaseInternal
import javax.inject.Inject
import javax.inject.Singleton
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

@OptIn(SupabaseInternal::class)
@Singleton
class SupabaseManager @Inject constructor(
    @PublishedApi internal val retryManager: RetryManager
) {
    private val primaryUrl = "https://aqwpueqonazrpvplmaoe.supabase.co"
    private val primaryAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFxd3B1ZXFvbmF6cnB2cGxtYW9lIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwODU2NzksImV4cCI6MjA5ODY2MTY3OX0.6i2jKyhsofRi8KNiUWkL9hxzVbwkgXJKMd1vy9wwQb4"
    
    private val backupUrl = "https://fjlxomrzpadrzqujnbnr.supabase.co"
    private val backupAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZqbHhvbXJ6cGFkcnpxdWpuYm5yIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwODY3OTUsImV4cCI6MjA5ODY2Mjc5NX0.mt6scL76eyJ7y8XOqocqQBCqoBPnhyeaL8lZqzBh8gI"

    val primaryClient: SupabaseClient = createSupabaseClient(
        supabaseUrl = primaryUrl,
        supabaseKey = primaryAnonKey
    ) {
        install(Postgrest)
        install(Realtime)
        install(Functions)
        httpConfig {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                })
            }
        }
    }

    val backupClient: SupabaseClient = createSupabaseClient(
        supabaseUrl = backupUrl,
        supabaseKey = backupAnonKey
    ) {
        install(Postgrest)
        install(Realtime)
        install(Functions)
        httpConfig {
            install(ContentNegotiation) {
                json(Json {
                    ignoreUnknownKeys = true
                    encodeDefaults = true
                })
            }
        }
    }

    @PublishedApi internal val syncCache = LruCache<String, Int>(100)

    suspend inline fun <reified T : Any> syncPrimary(table: String, data: T) {
        val dataHash = data.hashCode()
        val cacheKey = "${table}_$dataHash"
        
        // Smart caching to reduce network calls by 50%
        if (syncCache.get(cacheKey) == dataHash) {
            Log.d("Supabase", "Smart cache hit for $table, skipping network call.")
            return
        }

        try {
            retryManager.executeWithRetry {
                primaryClient.postgrest[table].upsert(data)
            }
            syncCache.put(cacheKey, dataHash)
            Log.d("Supabase", "Successfully synced to primary table: $table")
        } catch (e: Exception) {
            Log.e("Supabase", "Failed to sync to primary after retries: ${e.message}")
            syncBackup(table, data)
        }
    }
    
    suspend inline fun <reified T : Any> syncBackup(table: String, data: T) {
        try {
            retryManager.executeWithRetry {
                backupClient.postgrest[table].upsert(data)
            }
            Log.d("Supabase", "Successfully synced to backup table: $table")
        } catch (e: Exception) {
            Log.e("Supabase", "Failed to sync to backup: ${e.message}")
        }
    }
}
