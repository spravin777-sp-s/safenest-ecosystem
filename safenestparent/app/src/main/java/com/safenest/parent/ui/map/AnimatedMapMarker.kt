package com.safenest.parent.ui.map

import android.animation.ValueAnimator
import android.view.animation.AccelerateDecelerateInterpolator
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

/**
 * Animated Map Marker Helper for Parent App.
 * Performs smooth marker interpolation (position, rotation, scale) between source and target
 * coordinates without layout jumping or flickering.
 */
class AnimatedMapMarker(
    val marker: Marker,
    val mapView: MapView
) {

    private var currentAnimator: ValueAnimator? = null

    /**
     * Interpolates marker position smoothly from start to target GeoPoint over the specified duration.
     * @param target The target GeoPoint to animate to.
     * @param durationMs Animation duration in milliseconds (default 1000ms).
     * @param onUpdate Optional callback on each animation frame update.
     */
    fun animateTo(
        target: GeoPoint,
        durationMs: Long = 1000L,
        onUpdate: ((GeoPoint) -> Unit)? = null
    ) {
        currentAnimator?.cancel()

        val startLat = marker.position.latitude
        val startLng = marker.position.longitude
        val targetLat = target.latitude
        val targetLng = target.longitude

        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = durationMs
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                val fraction = anim.animatedFraction
                val lat = startLat + (targetLat - startLat) * fraction
                val lng = startLng + (targetLng - startLng) * fraction
                val interpolatedPos = GeoPoint(lat, lng)

                marker.position = interpolatedPos
                onUpdate?.invoke(interpolatedPos)
                mapView.postInvalidate()
            }
        }

        currentAnimator = animator
        animator.start()
    }

    /**
     * Interpolates marker rotation angle smoothly.
     */
    fun animateRotation(
        targetRotation: Float,
        durationMs: Long = 500L
    ) {
        val startRotation = marker.rotation

        ValueAnimator.ofFloat(startRotation, targetRotation).apply {
            duration = durationMs
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                marker.rotation = anim.animatedValue as Float
                mapView.postInvalidate()
            }
            start()
        }
    }

    /**
     * Interpolate location coordinate position directly given raw latitude and longitude.
     */
    fun animateTo(
        targetLat: Double,
        targetLng: Double,
        durationMs: Long = 1000L
    ) {
        animateTo(GeoPoint(targetLat, targetLng), durationMs)
    }

    /**
     * Cancels any active position animation.
     */
    fun stopAnimation() {
        currentAnimator?.cancel()
        currentAnimator = null
    }

    companion object {
        /**
         * Linear interpolation between start and end coordinate values.
         */
        fun interpolate(start: Double, end: Double, fraction: Float): Double {
            return start + (end - start) * fraction
        }
    }
}
