package com.safenest.parent.ui.map

import android.content.Context
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.ITileSource
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.MapTileIndex
import java.io.File

object MapTileManager {
    enum class MapMode { STREET, SATELLITE, HYBRID, TERRAIN }

    val STREET_TILE_SOURCE: ITileSource = TileSourceFactory.MAPNIK

    val GOOGLE_SATELLITE: ITileSource = object : OnlineTileSourceBase(
        "Google Satellite", 0, 20, 256, ".png",
        arrayOf(
            "https://mt0.google.com/vt/lyrs=s&",
            "https://mt1.google.com/vt/lyrs=s&",
            "https://mt2.google.com/vt/lyrs=s&",
            "https://mt3.google.com/vt/lyrs=s&"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val baseUrl = baseUrl
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "${baseUrl}x=$x&y=$y&z=$zoom"
        }
    }

    val GOOGLE_HYBRID: ITileSource = object : OnlineTileSourceBase(
        "Google Hybrid", 0, 20, 256, ".png",
        arrayOf(
            "https://mt0.google.com/vt/lyrs=y&",
            "https://mt1.google.com/vt/lyrs=y&",
            "https://mt2.google.com/vt/lyrs=y&",
            "https://mt3.google.com/vt/lyrs=y&"
        )
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val baseUrl = baseUrl
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "${baseUrl}x=$x&y=$y&z=$zoom"
        }
    }

    val ESRI_SATELLITE: ITileSource = object : OnlineTileSourceBase(
        "ESRI World Imagery", 0, 19, 256, ".jpg",
        arrayOf("https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/")
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "$baseUrl$zoom/$y/$x"
        }
    }

    val TERRAIN: ITileSource = object : OnlineTileSourceBase(
        "OpenTopoMap", 0, 17, 256, ".png",
        arrayOf("https://tile.opentopomap.org/")
    ) {
        override fun getTileURLString(pMapTileIndex: Long): String {
            val zoom = MapTileIndex.getZoom(pMapTileIndex)
            val x = MapTileIndex.getX(pMapTileIndex)
            val y = MapTileIndex.getY(pMapTileIndex)
            return "$baseUrl$zoom/$x/$y.png"
        }
    }

    fun getTileSource(mode: MapMode): ITileSource = when (mode) {
        MapMode.STREET -> STREET_TILE_SOURCE
        MapMode.SATELLITE -> GOOGLE_SATELLITE
        MapMode.HYBRID -> GOOGLE_HYBRID
        MapMode.TERRAIN -> TERRAIN
    }

    fun configureCache(context: Context) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = context.filesDir
            osmdroidTileCache = File(context.cacheDir, "map_tiles")
            tileFileSystemCacheMaxBytes = 500L * 1024 * 1024
            tileFileSystemCacheTrimBytes = 400L * 1024 * 1024
            tileDownloadThreads = 4
            tileDownloadMaxQueueSize = 40
            expirationOverrideDuration = 7 * 24 * 60 * 60 * 1000L
        }
    }
}
