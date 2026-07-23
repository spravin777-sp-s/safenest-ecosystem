package com.safenest.child.core.crash

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import android.util.Log
import com.safenest.child.core.data.local.SafeNestDatabase
import com.safenest.child.core.data.local.entity.DeviceEventEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.channels.FileChannel
import javax.inject.Inject
import javax.inject.Singleton

data class MemoryTelemetry(
    val freeMemoryBytes: Long,
    val totalMemoryBytes: Long,
    val maxMemoryBytes: Long
)

data class PreCrashTelemetry(
    val timestampMs: Long,
    val threadName: String,
    val threadId: Long,
    val exceptionClass: String,
    val exceptionMessage: String,
    val stackTrace: String,
    val memory: MemoryTelemetry,
    val batteryPct: Int,
    val isCharging: Boolean,
    val isPowerSaveMode: Boolean
)

@Singleton
class CrashVaultManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val vaultFile = File(context.filesDir, VAULT_FILE_NAME)
    private val dbBackupFile = File(context.filesDir, DB_BACKUP_NAME)

    fun recordCrash(thread: Thread, throwable: Throwable, childId: String = "unknown") {
        try {
            Log.e(TAG, "Recording emergency crash payload to atomic disk vault...", throwable)
            val telemetry = capturePreCrashTelemetry(thread, throwable)
            val jsonPayload = buildCrashJson(childId, telemetry)
            
            writeAtomicVaultEntry(jsonPayload)
            performRoomDbBackupSnapshot()
        } catch (e: Exception) {
            Log.e(TAG, "Fatal failure inside CrashVaultManager recordCrash", e)
        }
    }

    private fun capturePreCrashTelemetry(thread: Thread, throwable: Throwable): PreCrashTelemetry {
        val runtime = Runtime.getRuntime()
        val mem = MemoryTelemetry(
            freeMemoryBytes = runtime.freeMemory(),
            totalMemoryBytes = runtime.totalMemory(),
            maxMemoryBytes = runtime.maxMemory()
        )

        var batteryPct = -1
        var isCharging = false
        try {
            val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = context.registerReceiver(null, filter)
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            if (scale > 0) batteryPct = (level * 100 / scale.toFloat()).toInt()
            val status = batteryStatus?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        } catch (e: Exception) {
            Log.w(TAG, "Failed reading battery status during crash capture", e)
        }

        val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        val isPowerSave = powerManager?.isPowerSaveMode ?: false

        return PreCrashTelemetry(
            timestampMs = System.currentTimeMillis(),
            threadName = thread.name,
            threadId = thread.id,
            exceptionClass = throwable.javaClass.name,
            exceptionMessage = throwable.message ?: "",
            stackTrace = Log.getStackTraceString(throwable),
            memory = mem,
            batteryPct = batteryPct,
            isCharging = isCharging,
            isPowerSaveMode = isPowerSave
        )
    }

    private fun buildCrashJson(childId: String, telemetry: PreCrashTelemetry): JSONObject {
        return JSONObject().apply {
            put("childId", childId)
            put("timestamp", telemetry.timestampMs)
            put("threadName", telemetry.threadName)
            put("threadId", telemetry.threadId)
            put("exceptionClass", telemetry.exceptionClass)
            put("exceptionMessage", telemetry.exceptionMessage)
            put("stackTrace", telemetry.stackTrace)
            put("batteryPct", telemetry.batteryPct)
            put("isCharging", telemetry.isCharging)
            put("isPowerSaveMode", telemetry.isPowerSaveMode)
            put("freeMemoryBytes", telemetry.memory.freeMemoryBytes)
            put("totalMemoryBytes", telemetry.memory.totalMemoryBytes)
            put("maxMemoryBytes", telemetry.memory.maxMemoryBytes)
        }
    }

    @Synchronized
    private fun writeAtomicVaultEntry(crashObject: JSONObject) {
        val existingArray = if (vaultFile.exists()) {
            try {
                val content = vaultFile.readText()
                if (content.isNotBlank()) JSONArray(content) else JSONArray()
            } catch (e: Exception) {
                JSONArray()
            }
        } else {
            JSONArray()
        }

        existingArray.put(crashObject)

        val tmpFile = File(context.filesDir, "$VAULT_FILE_NAME.tmp")
        val lockFile = File(context.filesDir, "$VAULT_FILE_NAME.lock")

        try {
            RandomAccessFile(lockFile, "rw").use { raf ->
                val channel: FileChannel = raf.channel
                val lock = channel.lock()
                try {
                    FileOutputStream(tmpFile).use { fos ->
                        fos.write(existingArray.toString(2).toByteArray(Charsets.UTF_8))
                        fos.fd.sync()
                    }
                    if (tmpFile.exists()) {
                        if (vaultFile.exists()) vaultFile.delete()
                        tmpFile.renameTo(vaultFile)
                    }
                    Log.i(TAG, "Crash vault written atomically. Total pending vault crashes: ${existingArray.length()}")
                } finally {
                    lock.release()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed atomic file lock write for crash vault", e)
            // Fallback direct write
            vaultFile.writeText(existingArray.toString())
        } finally {
            if (tmpFile.exists()) tmpFile.delete()
            if (lockFile.exists()) lockFile.delete()
        }
    }

    @Synchronized
    private fun performRoomDbBackupSnapshot() {
        try {
            val dbFile = context.getDatabasePath("safenest_database")
            if (dbFile.exists()) {
                FileInputStream(dbFile).use { input ->
                    FileOutputStream(dbBackupFile).use { output ->
                        input.copyTo(output)
                        output.fd.sync()
                    }
                }
                Log.i(TAG, "Room DB snapshot safely backed up to ${dbBackupFile.absolutePath}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed backing up Room database file during crash vaulting", e)
        }
    }

    suspend fun flushVaultToDatabase(db: SafeNestDatabase, childId: String) = withContext(Dispatchers.IO) {
        if (!vaultFile.exists()) return@withContext

        try {
            val content = vaultFile.readText()
            if (content.isBlank()) {
                vaultFile.delete()
                return@withContext
            }

            val array = JSONArray(content)
            Log.i(TAG, "Flushing ${array.length()} pending vault crash records into Room SQLite DB...")

            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val targetChildId = obj.optString("childId", childId).ifEmpty { childId }
                val stackTrace = obj.optString("stackTrace", "No stack trace available")
                val timestamp = obj.optLong("timestamp", System.currentTimeMillis())
                val detailString = "CRASH_VAULT_RECORD | ${obj.optString("exceptionClass")} | ${obj.optString("exceptionMessage")}\n" +
                        "Battery: ${obj.optInt("batteryPct")}% | PowerSaver: ${obj.optBoolean("isPowerSaveMode")}\n" +
                        "Heap Free: ${obj.optLong("freeMemoryBytes")} / Total: ${obj.optLong("totalMemoryBytes")}\n" +
                        "StackTrace:\n$stackTrace"

                db.eventDao().insert(
                    DeviceEventEntity(
                        childId = targetChildId,
                        type = "fatal_crash",
                        detail = detailString,
                        timestamp = timestamp
                    )
                )
            }

            vaultFile.delete()
            Log.i(TAG, "Crash vault records successfully flushed into Room DB and vault file purged.")
        } catch (e: Exception) {
            Log.e(TAG, "Failed flushing crash vault records into Room DB", e)
        }
    }

    companion object {
        private const val TAG = "CrashVaultManager"
        private const val VAULT_FILE_NAME = "safenest_crash_vault.json"
        private const val DB_BACKUP_NAME = "safenest_backup.db"
    }
}
