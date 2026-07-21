import os

daos_path = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/core/data/local/dao/Daos.kt'

with open(daos_path, 'r') as f:
    daos_content = f.read()

# Add Flow import if not present
if 'import kotlinx.coroutines.flow.Flow' not in daos_content:
    daos_content = daos_content.replace('import androidx.room.Update', 'import androidx.room.Update\nimport kotlinx.coroutines.flow.Flow')

replacements = [
    ('MessageDao {', 'MessageDao {', 'messages', 'MessageEntity', 'timestamp DESC'),
    ('SessionDao {', 'SessionDao {', 'app_sessions', 'SessionEntity', 'startTime DESC'),
    ('LocationDao {', 'LocationDao {', 'locations', 'LocationEntity', 'timestamp DESC'),
    ('CallDao {', 'CallDao {', 'calls', 'CallEntity', 'startTime DESC'),
    ('WebHistoryDao {', 'WebHistoryDao {', 'web_history', 'WebHistoryEntity', 'timestamp DESC'),
    ('SearchDao {', 'SearchDao {', 'searches', 'SearchEntity', 'timestamp DESC'),
    ('DeviceEventDao {', 'DeviceEventDao {', 'device_events', 'DeviceEventEntity', 'timestamp DESC'),
    ('ClipboardDao {', 'ClipboardDao {', 'clipboard', 'ClipboardEntity', 'timestamp DESC'),
    ('MediaUploadQueueDao {', 'MediaUploadQueueDao {', 'media_upload_queue', 'MediaUploadQueueEntity', 'id DESC'),
    ('SosEventDao {', 'SosEventDao {', 'sos_events', 'SosEventEntity', 'timestamp DESC'),
    ('MonitoringRecordDao {', 'MonitoringRecordDao {', 'monitoring_records', 'MonitoringRecordEntity', 'id DESC'),
    ('AlertDao {', 'AlertDao {', 'alerts', 'AlertEntity', 'timestamp DESC'),
    ('KeywordHitDao {', 'KeywordHitDao {', 'keyword_hits', 'KeywordHitEntity', 'timestamp DESC'),
    ('GeofenceEventDao {', 'GeofenceEventDao {', 'geofence_events', 'GeofenceEventEntity', 'timestamp DESC')
]

for old, new, table, entity, order in replacements:
    flow_method = f"""
    @Query("SELECT * FROM {table} ORDER BY {order}")
    fun getAllFlow(): Flow<List<{entity}>>
"""
    # check if already added
    if f'fun getAllFlow(): Flow<List<{entity}>>' not in daos_content:
        # append right before the last closing brace of the DAO interface
        # Find the block for this interface
        parts = daos_content.split(f'interface {new.replace(" {", "")}')
        if len(parts) > 1:
            block = parts[1]
            end_idx = block.rfind('}')
            new_block = block[:end_idx] + flow_method + block[end_idx:]
            daos_content = parts[0] + f'interface {new.replace(" {", "")}' + new_block

with open(daos_path, 'w') as f:
    f.write(daos_content)

print("Daos updated!")
