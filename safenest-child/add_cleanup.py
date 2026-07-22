import re

# 1. Update Daos.kt
daos_path = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/core/data/local/dao/Daos.kt'
with open(daos_path, 'r') as f:
    daos_content = f.read()

# Map Dao name to table name and time field
dao_info = {
    'MessageDao': ('messages', 'timestamp'),
    'SessionDao': ('app_sessions', 'startTime'),
    'LocationDao': ('locations', 'timestamp'),
    'CallDao': ('calls', 'startTime'),
    'WebHistoryDao': ('web_history', 'timestamp'),
    'SearchDao': ('searches', 'timestamp'),
    'DeviceEventDao': ('device_events', 'timestamp'),
    'ClipboardDao': ('clipboard', 'timestamp'),
    'SosEventDao': ('sos_events', 'timestamp'),
    'MonitoringRecordDao': ('monitoring_records', 'scheduledAt'),
    'AlertDao': ('alerts', 'timestamp'),
    'KeywordHitDao': ('keyword_hits', 'timestamp'),
    'GeofenceEventDao': ('geofence_events', 'timestamp')
}

for dao, (table, time_field) in dao_info.items():
    query = f"""
    @Query("DELETE FROM {table} WHERE isUploaded = 1 AND {time_field} < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
"""
    # insert before the closing brace of the Dao
    pattern = re.compile(f'(interface {dao} {{.*?)(}})', re.DOTALL)
    daos_content = pattern.sub(rf'\1{query}\2', daos_content)

with open(daos_path, 'w') as f:
    f.write(daos_content)


# 2. Update SyncWorker.kt
sync_worker_path = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/workers/SyncWorker.kt'
with open(sync_worker_path, 'r') as f:
    sync_content = f.read()

cleanup_code = """
            // --- CLEANUP ---
            val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
            try {
                db.messageDao().deleteOldRecords(sevenDaysAgo)
                db.sessionDao().deleteOldRecords(sevenDaysAgo)
                db.locationDao().deleteOldRecords(sevenDaysAgo)
                db.callDao().deleteOldRecords(sevenDaysAgo)
                db.webHistoryDao().deleteOldRecords(sevenDaysAgo)
                db.searchDao().deleteOldRecords(sevenDaysAgo)
                db.eventDao().deleteOldRecords(sevenDaysAgo)
                db.clipboardDao().deleteOldRecords(sevenDaysAgo)
                db.sosEventDao().deleteOldRecords(sevenDaysAgo)
                Log.d("SyncWorker", "Cleanup completed successfully")
            } catch (e: Exception) {
                Log.e("SyncWorker", "Cleanup failed: ${e.message}")
            }
"""

sync_content = sync_content.replace('Log.d("SyncWorker", "Full sync completed successfully")', cleanup_code + '\n            Log.d("SyncWorker", "Full sync completed successfully")')

with open(sync_worker_path, 'w') as f:
    f.write(sync_content)
