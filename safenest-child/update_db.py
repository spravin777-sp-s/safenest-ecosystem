import re

# 1. Update Entities.kt
entities_path = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/core/data/local/entity/Entities.kt'
with open(entities_path, 'r') as f:
    content = f.read()

new_entity = """
@Entity(tableName = "livekit_metadata")
data class LiveKitMetadataEntity(
    @PrimaryKey val roomId: String,
    val token: String,
    val url: String,
    val timestamp: Long
)
"""

if "LiveKitMetadataEntity" not in content:
    with open(entities_path, 'a') as f:
        f.write(new_entity)

# 2. Update Daos.kt
daos_path = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/core/data/local/dao/Daos.kt'
with open(daos_path, 'r') as f:
    content = f.read()

new_dao = """
@Dao
interface LiveKitMetadataDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(metadata: com.safenest.child.core.data.local.entity.LiveKitMetadataEntity)

    @Query("SELECT * FROM livekit_metadata ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatest(): com.safenest.child.core.data.local.entity.LiveKitMetadataEntity?
    
    @Query("DELETE FROM livekit_metadata WHERE timestamp < :threshold")
    suspend fun deleteOldRecords(threshold: Long)
}
"""

if "LiveKitMetadataDao" not in content:
    with open(daos_path, 'a') as f:
        f.write(new_dao)

# 3. Update SafeNestDatabase.kt
db_path = '/data/data/com.termux/files/home/safenest-ecosystem-local/safenest-child/app/src/main/java/com/safenest/child/core/data/local/SafeNestDatabase.kt'
with open(db_path, 'r') as f:
    content = f.read()

# Add entity to @Database annotation
entities_regex = r'entities\s*=\s*\[(.*?)\]'
def repl(m):
    entities = m.group(1)
    if "LiveKitMetadataEntity" not in entities:
        entities += ",\n    com.safenest.child.core.data.local.entity.LiveKitMetadataEntity::class"
    return f"entities = [{entities}]"

content = re.sub(entities_regex, repl, content, flags=re.DOTALL)

# Add dao abstract function
if "liveKitMetadataDao()" not in content:
    dao_func = "\n    abstract fun liveKitMetadataDao(): com.safenest.child.core.data.local.dao.LiveKitMetadataDao\n"
    content = content.replace("abstract fun dailyReportDao(): com.safenest.child.core.data.local.dao.DailyReportDao", "abstract fun dailyReportDao(): com.safenest.child.core.data.local.dao.DailyReportDao" + dao_func)

with open(db_path, 'w') as f:
    f.write(content)

print("Done updating Database files")
