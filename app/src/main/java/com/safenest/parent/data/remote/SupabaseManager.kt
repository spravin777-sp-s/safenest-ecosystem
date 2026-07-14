package com.safenest.parent.data.remote

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseManager @Inject constructor() {
    val primaryUrl = "https://aqwpueqonazrpvplmaoe.supabase.co"
    val backupUrl = "https://fjlxomrzpadrzqujnbnr.supabase.co"
    
    suspend fun syncPrimary(table: String, data: Any) {
        Log.d("Supabase", "Syncing to primary $table")
    }
    
    suspend fun syncBackup(table: String, data: Any) {
        Log.d("Supabase", "Syncing to backup $table")
    }
}
