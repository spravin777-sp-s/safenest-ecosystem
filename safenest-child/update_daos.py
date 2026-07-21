import os
import re

daos_path = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/core/data/local/dao/Daos.kt'

with open(daos_path, 'r') as f:
    daos_content = f.read()

if 'import kotlinx.coroutines.flow.Flow' not in daos_content:
    daos_content = daos_content.replace('import androidx.room.Update', 'import androidx.room.Update\nimport kotlinx.coroutines.flow.Flow')

replacements = [
    ('MessageDao', 'messages', 'MessageEntity', 'timestamp DESC'),
    ('SessionDao', 'app_sessions', 'SessionEntity', 'startTime DESC'),
    ('LocationDao', 'locations', 'LocationEntity', 'timestamp DESC'),
    ('CallDao', 'calls', 'CallEntity', 'startTime DESC'),
    ('WebHistoryDao', 'web_history', 'WebHistoryEntity', 'timestamp DESC'),
    ('SearchDao', 'searches', 'SearchEntity', 'timestamp DESC'),
    ('DeviceEventDao', 'device_events', 'DeviceEventEntity', 'timestamp DESC'),
    ('ClipboardDao', 'clipboard', 'ClipboardEntity', 'timestamp DESC'),
    ('MediaUploadQueueDao', 'media_upload_queue', 'MediaUploadQueueEntity', 'id DESC'),
    ('SosEventDao', 'sos_events', 'SosEventEntity', 'timestamp DESC'),
    ('MonitoringRecordDao', 'monitoring_records', 'MonitoringRecordEntity', 'id DESC'),
    ('AlertDao', 'alerts', 'AlertEntity', 'timestamp DESC'),
    ('KeywordHitDao', 'keyword_hits', 'KeywordHitEntity', 'timestamp DESC'),
    ('GeofenceEventDao', 'geofence_events', 'GeofenceEventEntity', 'timestamp DESC')
]

for dao, table, entity, order in replacements:
    flow_method = f"""
    @Query("SELECT * FROM {table} ORDER BY {order}")
    fun getAllFlow(): Flow<List<{entity}>>
"""
    # Regex to find the closing brace of the specific interface
    pattern = rf"(interface\s+{dao}\s*{{)(.*?)(}})"
    match = re.search(pattern, daos_content, re.DOTALL)
    if match:
        body = match.group(2)
        if 'fun getAllFlow()' not in body:
            new_body = body + flow_method
            daos_content = daos_content[:match.start(2)] + new_body + daos_content[match.end(2):]

with open(daos_path, 'w') as f:
    f.write(daos_content)

print("Daos updated successfully.")
