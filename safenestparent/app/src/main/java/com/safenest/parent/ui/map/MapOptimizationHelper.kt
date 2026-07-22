package com.safenest.parent.ui.map

import com.safenest.parent.data.models.LocationPoint
import org.osmdroid.util.BoundingBox
import org.osmdroid.util.GeoPoint
import kotlin.math.*

/**
 * Cluster item representing either a single point or an aggregated cluster of location points.
 */
sealed class MapMarkerItem {
    data class SinglePoint(val point: LocationPoint) : MapMarkerItem()
    data class Cluster(
        val center: GeoPoint,
        val points: List<LocationPoint>,
        val count: Int = points.size,
        val boundingBox: BoundingBox
    ) : MapMarkerItem()

    val position: GeoPoint
        get() = when (this) {
            is SinglePoint -> GeoPoint(point.latitude, point.longitude)
            is Cluster -> center
        }
}

/**
 * Spatial viewport bounding-box queries and marker clustering optimization helper for Parent App map.
 */
object MapOptimizationHelper {

    /**
     * Filters location points to only those falling within the current map viewport bounding box,
     * adding optional fractional padding to prevent sudden popping at viewport edges.
     */
    fun filterByViewport(
        points: List<LocationPoint>,
        minLat: Double,
        maxLat: Double,
        minLng: Double,
        maxLng: Double,
        paddingFraction: Double = 0.1
    ): List<LocationPoint> {
        val latSpan = abs(maxLat - minLat)
        val lngSpan = abs(maxLng - minLng)

        val paddedMinLat = minLat - (latSpan * paddingFraction)
        val paddedMaxLat = maxLat + (latSpan * paddingFraction)
        val paddedMinLng = minLng - (lngSpan * paddingFraction)
        val paddedMaxLng = maxLng + (lngSpan * paddingFraction)

        return points.filter { p ->
            p.latitude in paddedMinLat..paddedMaxLat && p.longitude in paddedMinLng..paddedMaxLng
        }
    }

    /**
     * Overload accepting osmdroid BoundingBox.
     */
    fun filterByViewport(
        points: List<LocationPoint>,
        boundingBox: BoundingBox,
        paddingFraction: Double = 0.1
    ): List<LocationPoint> {
        return filterByViewport(
            points,
            boundingBox.latSouth,
            boundingBox.latNorth,
            boundingBox.lonWest,
            boundingBox.lonEast,
            paddingFraction
        )
    }

    /**
     * Distance-based map marker clustering algorithm.
     * When zoom level is low (< 15.0), groups points closer than threshold into a Cluster item.
     * When zoom level is high (>= 15.0), returns points as individual markers.
     */
    fun clusterMarkers(
        points: List<LocationPoint>,
        zoomLevel: Double,
        clusterRadiusKm: Double = calculateClusterRadiusKm(zoomLevel)
    ): List<MapMarkerItem> {
        if (points.isEmpty()) return emptyList()

        // When zoomed in close, don't cluster
        if (zoomLevel >= 16.0 || clusterRadiusKm <= 0.0) {
            return points.map { MapMarkerItem.SinglePoint(it) }
        }

        val visited = BooleanArray(points.size) { false }
        val result = mutableListOf<MapMarkerItem>()

        for (i in points.indices) {
            if (visited[i]) continue

            val clusterGroup = mutableListOf<LocationPoint>()
            clusterGroup.add(points[i])
            visited[i] = true

            for (j in i + 1 until points.size) {
                if (visited[j]) continue
                val dist = distanceBetweenKm(
                    points[i].latitude, points[i].longitude,
                    points[j].latitude, points[j].longitude
                )
                if (dist <= clusterRadiusKm) {
                    clusterGroup.add(points[j])
                    visited[j] = true
                }
            }

            if (clusterGroup.size == 1) {
                result.add(MapMarkerItem.SinglePoint(clusterGroup.first()))
            } else {
                val avgLat = clusterGroup.map { it.latitude }.average()
                val avgLng = clusterGroup.map { it.longitude }.average()
                val minLat = clusterGroup.minOf { it.latitude }
                val maxLat = clusterGroup.maxOf { it.latitude }
                val minLng = clusterGroup.minOf { it.longitude }
                val maxLng = clusterGroup.maxOf { it.longitude }

                val box = BoundingBox(maxLat, maxLng, minLat, minLng)
                result.add(
                    MapMarkerItem.Cluster(
                        center = GeoPoint(avgLat, avgLng),
                        points = clusterGroup,
                        boundingBox = box
                    )
                )
            }
        }

        return result
    }

    /**
     * Calculates adaptive clustering radius in kilometers based on map zoom level.
     */
    private fun calculateClusterRadiusKm(zoomLevel: Double): Double {
        return when {
            zoomLevel < 5.0 -> 50.0
            zoomLevel < 8.0 -> 20.0
            zoomLevel < 11.0 -> 5.0
            zoomLevel < 14.0 -> 1.5
            zoomLevel < 16.0 -> 0.3
            else -> 0.0
        }
    }

    /**
     * Haversine formula to compute distance between two lat/lng coordinates in kilometers.
     */
    fun distanceBetweenKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371.0 // Earth radius in km
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
