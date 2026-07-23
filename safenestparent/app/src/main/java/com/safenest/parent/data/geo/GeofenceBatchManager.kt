package com.safenest.parent.data.geo

import android.location.Location
import com.safenest.parent.data.models.GeofenceData
import com.safenest.parent.data.models.LocationPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

data class BoundingBox(
    val minLat: Double,
    val maxLat: Double,
    val minLng: Double,
    val maxLng: Double
) {
    fun contains(lat: Double, lng: Double): Boolean {
        return lat in minLat..maxLat && lng in minLng..maxLng
    }
}

data class GeofenceBatchResult(
    val childId: String,
    val zoneId: String,
    val zoneName: String,
    val eventType: String, // "ENTER" or "EXIT"
    val timestamp: Long
)

@Singleton
class GeofenceBatchManager @Inject constructor() {

    private val boundingBoxCache = mutableMapOf<String, BoundingBox>()
    private val lastZoneState = mutableMapOf<String, String>() // "childId_zoneId" -> "INSIDE" / "OUTSIDE"

    /**
     * Pre-computes minimum bounding rectangle for a geofence with safety buffer.
     */
    fun getOrCreateBoundingBox(zone: GeofenceData): BoundingBox {
        return boundingBoxCache.getOrPut(zone.id) {
            val latDelta = (zone.radiusMeters / 111000.0) * 1.1 // 10% safety margin
            val radLat = Math.toRadians(zone.latitude)
            val cosLat = Math.cos(radLat).let { if (it == 0.0) 0.00001 else it }
            val lngDelta = (zone.radiusMeters / (111000.0 * cosLat)) * 1.1
            BoundingBox(
                minLat = zone.latitude - latDelta,
                maxLat = zone.latitude + latDelta,
                minLng = zone.longitude - lngDelta,
                maxLng = zone.longitude + lngDelta
            )
        }
    }

    /**
     * Evaluates a batch of location points for multi-child monitoring with fast spatial rejection.
     */
    suspend fun evaluateBatch(
        childLocations: Map<String, LocationPoint>,
        activeGeofences: List<GeofenceData>
    ): List<GeofenceBatchResult> = withContext(Dispatchers.Default) {
        val results = mutableListOf<GeofenceBatchResult>()

        for ((childId, location) in childLocations) {
            for (zone in activeGeofences) {
                if (!zone.isActive) continue

                // 1. Fast Spatial Rejection (Bounding Box Test)
                val bbox = getOrCreateBoundingBox(zone)
                if (!bbox.contains(location.latitude, location.longitude)) {
                    updateStateAndCheckExit(childId, zone, isInside = false, location.timestamp, results)
                    continue
                }

                // 2. Exact Geodesic Calculation (only run if point inside bounding box)
                val dist = FloatArray(1)
                Location.distanceBetween(
                    location.latitude, location.longitude,
                    zone.latitude, zone.longitude,
                    dist
                )
                val isInside = dist[0] <= zone.radiusMeters

                if (isInside) {
                    updateStateAndCheckEnter(childId, zone, location.timestamp, results)
                } else {
                    updateStateAndCheckExit(childId, zone, isInside = false, location.timestamp, results)
                }
            }
        }
        results
    }

    private fun updateStateAndCheckEnter(
        childId: String,
        zone: GeofenceData,
        timestamp: Long,
        results: MutableList<GeofenceBatchResult>
    ) {
        val key = "${childId}_${zone.id}"
        val prevState = lastZoneState[key]
        if (prevState != "INSIDE") {
            lastZoneState[key] = "INSIDE"
            results.add(
                GeofenceBatchResult(
                    childId = childId,
                    zoneId = zone.id,
                    zoneName = zone.name,
                    eventType = "ENTER",
                    timestamp = timestamp
                )
            )
        }
    }

    private fun updateStateAndCheckExit(
        childId: String,
        zone: GeofenceData,
        isInside: Boolean,
        timestamp: Long,
        results: MutableList<GeofenceBatchResult>
    ) {
        val key = "${childId}_${zone.id}"
        val prevState = lastZoneState[key]
        if (prevState == "INSIDE" && !isInside) {
            lastZoneState[key] = "OUTSIDE"
            results.add(
                GeofenceBatchResult(
                    childId = childId,
                    zoneId = zone.id,
                    zoneName = zone.name,
                    eventType = "EXIT",
                    timestamp = timestamp
                )
            )
        }
    }

    fun clearCache() {
        boundingBoxCache.clear()
        lastZoneState.clear()
    }
}
