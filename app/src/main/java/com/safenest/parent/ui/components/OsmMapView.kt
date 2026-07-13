package com.safenest.parent.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.safenest.parent.R
import com.safenest.parent.data.models.GeofenceData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.Polygon
import org.osmdroid.views.overlay.Polyline
import java.io.File

data class LatLng(val latitude: Double, val longitude: Double)

@Composable
fun OsmMapView(
  modifier: Modifier = Modifier,
  childLocation: LatLng?,
  locationHistory: List<LatLng> = emptyList(),
  geofences: List<GeofenceData> = emptyList(),
  onMapReady: (MapView) -> Unit = {}
) {
  val context = LocalContext.current
  val mapView = remember {
    MapView(context).apply {
      setTileSource(TileSourceFactory.MAPNIK)
      setMultiTouchControls(true)
      zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
    }
  }

  LaunchedEffect(Unit) {
    Configuration.getInstance().apply {
      userAgentValue = context.packageName
      osmdroidBasePath = context.filesDir
      osmdroidTileCache = File(context.cacheDir, "osmdroid")
    }
    onMapReady(mapView)
  }

  AndroidView(
    factory = { mapView },
    modifier = modifier,
    update = { map ->
      map.overlays.clear()

      // Add child location marker
      childLocation?.let { location ->
        val marker = Marker(map).apply {
          position = GeoPoint(location.latitude, location.longitude)
          setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
          title = "Child Location"
          // We need a fallback icon if R.drawable.ic_child_pin doesn't exist
          icon = ContextCompat.getDrawable(context, android.R.drawable.ic_menu_mylocation)
        }
        map.overlays.add(marker)

        map.controller.animateTo(
          GeoPoint(location.latitude, location.longitude), 16.0, 1000L
        )
      }

      // Add location trail polyline
      if (locationHistory.size > 1) {
        val polyline = Polyline(map).apply {
          setPoints(locationHistory.map { GeoPoint(it.latitude, it.longitude) })
          color = 0xFF64D2FF.toInt()  // Teal color
          width = 4f
        }
        map.overlays.add(polyline)
      }

      // Add geofence circles
      geofences.forEach { zone ->
        val circle = Polygon(map).apply {
          points = Polygon.pointsAsCircle(
            GeoPoint(zone.latitude, zone.longitude),
            zone.radiusMeters
          )
          fillColor = when (zone.type) {
            "home" -> 0x3030D158.toInt()   // Green transparent
            "school" -> 0x300A84FF.toInt() // Blue transparent
            "danger" -> 0x30FF453A.toInt() // Red transparent
            else -> 0x30BF5AF2.toInt()     // Purple transparent
          }
          strokeColor = when (zone.type) {
            "home" -> 0xFF30D158.toInt()
            "school" -> 0xFF0A84FF.toInt()
            "danger" -> 0xFFFF453A.toInt()
            else -> 0xFFBF5AF2.toInt()
          }
          strokeWidth = 2f
          title = zone.name
        }
        map.overlays.add(circle)
      }

      map.invalidate()
    }
  )

  DisposableEffect(Unit) {
    onDispose { mapView.onDetach() }
  }
}

suspend fun generateStaticMapBitmap(
  context: Context,
  lat: Double,
  lng: Double,
  widthPx: Int,
  heightPx: Int
): Bitmap = withContext(Dispatchers.IO) {
  val mapView = MapView(context)
  mapView.setTileSource(TileSourceFactory.MAPNIK)
  mapView.controller.setCenter(GeoPoint(lat, lng))
  mapView.controller.setZoom(15.0)
  mapView.measure(
    View.MeasureSpec.makeMeasureSpec(widthPx, View.MeasureSpec.EXACTLY),
    View.MeasureSpec.makeMeasureSpec(heightPx, View.MeasureSpec.EXACTLY)
  )
  mapView.layout(0, 0, widthPx, heightPx)
  val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
  val canvas = Canvas(bitmap)
  mapView.draw(canvas)
  mapView.onDetach()
  bitmap
}