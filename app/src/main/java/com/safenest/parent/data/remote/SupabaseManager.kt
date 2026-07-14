package com.safenest.parent.data.remote

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseManager @Inject constructor() {
    val primaryUrl = "https://aqwpueqonazrpvplmaoe.supabase.co"
    val primaryAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFxd3B1ZXFvbmF6cnB2cGxtYW9lIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwODU2NzksImV4cCI6MjA5ODY2MTY3OX0.6i2jKyhsofRi8KNiUWkL9hxzVbwkgXJKMd1vy9wwQb4"
    val primaryServiceRole = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImFxd3B1ZXFvbmF6cnB2cGxtYW9lIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc4MzA4NTY3OSwiZXhwIjoyMDk4NjYxNjc5fQ.MXibwGKLnXWrdvcJ-uFJlaWgkdfO0XvetnckG7aQIg0"
    
    val backupUrl = "https://fjlxomrzpadrzqujnbnr.supabase.co"
    val backupAnonKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZqbHhvbXJ6cGFkcnpxdWpuYm5yIiwicm9sZSI6ImFub24iLCJpYXQiOjE3ODMwODY3OTUsImV4cCI6MjA5ODY2Mjc5NX0.mt6scL76eyJ7y8XOqocqQBCqoBPnhyeaL8lZqzBh8gI"
    val backupServiceRole = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZqbHhvbXJ6cGFkcnpxdWpuYm5yIiwicm9sZSI6InNlcnZpY2Vfcm9sZSIsImlhdCI6MTc4MzA4Njc5NSwiZXhwIjoyMDk4NjYyNzk1fQ.Ki15B2Xf4B8wFEeU2Aa2G_LS0Ev2KlU5krzAL5LEauM"
    
    suspend fun syncPrimary(table: String, data: Any) {
        Log.d("Supabase", "Syncing to primary $table")
    }
    
    suspend fun syncBackup(table: String, data: Any) {
        Log.d("Supabase", "Syncing to backup $table")
    }
}
