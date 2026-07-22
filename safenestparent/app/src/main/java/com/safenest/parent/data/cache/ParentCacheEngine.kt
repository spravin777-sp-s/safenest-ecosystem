package com.safenest.parent.data.cache

import android.util.LruCache
import com.safenest.parent.data.local.dao.CachedAlertDao
import com.safenest.parent.data.local.dao.CachedGeofenceDao
import com.safenest.parent.data.local.dao.CachedLocationDao
import com.safenest.parent.data.local.entities.toDomainModel
import com.safenest.parent.data.local.entities.toEntity
import com.safenest.parent.data.models.Alert
import com.safenest.parent.data.models.GeofenceData
import com.safenest.parent.data.models.LocationPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Multi-Tier Caching Engine for Parent App.
 * Level 1 (L1): Fast in-memory LruCache.
 * Level 2 (L2): Room disk caching for persistent offline storage of child locations, geofences, and alerts.
 */
@Singleton
class ParentCacheEngine @Inject constructor(
    private val locationDao: CachedLocationDao,
    private val geofenceDao: CachedGeofenceDao,
    private val alertDao: CachedAlertDao
) {

    // L1 Memory Cache (Capacity: 100 entries)
    private val memoryCache = LruCache<String, Any>(100)

    companion object {
        private const val KEY_LOCATIONS_PREFIX = "locations_"
        private const val KEY_GEOFENCES_PREFIX = "geofences_"
        private const val KEY_ALERTS_PREFIX = "alerts_"
    }

    // ==================== CHILD LOCATIONS ====================

    suspend fun getLocations(childId: String): List<LocationPoint> = withContext(Dispatchers.IO) {
        val cacheKey = KEY_LOCATIONS_PREFIX + childId
        // L1 Check
        @Suppress("UNCHECKED_CAST")
        val memCached = memoryCache.get(cacheKey) as? List<LocationPoint>
        if (memCached != null && memCached.isNotEmpty()) {
            return@withContext memCached
        }

        // L2 Check (Room DB)
        val diskEntities = locationDao.getAll().filter { it.childId == childId || it.childId.isEmpty() }
        val diskModels = diskEntities.map { it.toDomainModel() }
        if (diskModels.isNotEmpty()) {
            memoryCache.put(cacheKey, diskModels)
        }
        diskModels
    }

    suspend fun putLocations(childId: String, locations: List<LocationPoint>) = withContext(Dispatchers.IO) {
        if (locations.isEmpty()) return@withContext
        val cacheKey = KEY_LOCATIONS_PREFIX + childId
        // Update L1 Memory Cache
        memoryCache.put(cacheKey, locations)
        // Update L2 Room Disk Cache
        locationDao.insertAll(locations.map { it.toEntity(childId) })
    }

    // ==================== GEOFENCE RULES ====================

    suspend fun getGeofences(childId: String): List<GeofenceData> = withContext(Dispatchers.IO) {
        val cacheKey = KEY_GEOFENCES_PREFIX + childId
        // L1 Check
        @Suppress("UNCHECKED_CAST")
        val memCached = memoryCache.get(cacheKey) as? List<GeofenceData>
        if (memCached != null && memCached.isNotEmpty()) {
            return@withContext memCached
        }

        // L2 Check (Room DB)
        val diskEntities = geofenceDao.getGeofencesForChild(childId)
        val diskModels = diskEntities.map { it.toDomainModel() }
        if (diskModels.isNotEmpty()) {
            memoryCache.put(cacheKey, diskModels)
        }
        diskModels
    }

    suspend fun putGeofences(childId: String, geofences: List<GeofenceData>) = withContext(Dispatchers.IO) {
        if (geofences.isEmpty()) return@withContext
        val cacheKey = KEY_GEOFENCES_PREFIX + childId
        // Update L1 Memory Cache
        memoryCache.put(cacheKey, geofences)
        // Update L2 Room Disk Cache
        geofenceDao.insertAll(geofences.map { it.toEntity(childId) })
    }

    // ==================== ALERT HISTORY ====================

    suspend fun getAlerts(childId: String): List<Alert> = withContext(Dispatchers.IO) {
        val cacheKey = KEY_ALERTS_PREFIX + childId
        // L1 Check
        @Suppress("UNCHECKED_CAST")
        val memCached = memoryCache.get(cacheKey) as? List<Alert>
        if (memCached != null && memCached.isNotEmpty()) {
            return@withContext memCached
        }

        // L2 Check (Room DB)
        val diskEntities = alertDao.getAll().filter { it.childId == childId || it.childId.isEmpty() }
        val diskModels = diskEntities.map { it.toDomainModel() }
        if (diskModels.isNotEmpty()) {
            memoryCache.put(cacheKey, diskModels)
        }
        diskModels
    }

    suspend fun putAlerts(childId: String, alerts: List<Alert>) = withContext(Dispatchers.IO) {
        if (alerts.isEmpty()) return@withContext
        val cacheKey = KEY_ALERTS_PREFIX + childId
        // Update L1 Memory Cache
        memoryCache.put(cacheKey, alerts)
        // Update L2 Room Disk Cache
        alertDao.insertAll(alerts.map { it.toEntity(childId) })
    }

    // ==================== INVALIDATION ====================

    fun invalidateChildCache(childId: String) {
        memoryCache.remove(KEY_LOCATIONS_PREFIX + childId)
        memoryCache.remove(KEY_GEOFENCES_PREFIX + childId)
        memoryCache.remove(KEY_ALERTS_PREFIX + childId)
    }

    fun clearMemoryCache() {
        memoryCache.evictAll()
    }
}
