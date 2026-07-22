package com.safenest.child.core.capture

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageFormat
import android.hardware.camera2.CameraCaptureSession
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraDevice
import android.hardware.camera2.CameraManager
import android.hardware.camera2.CaptureRequest
import android.media.ImageReader
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import android.os.Handler
import android.os.HandlerThread
import android.os.PowerManager
import android.util.Log
import com.safenest.child.core.memory.BitmapPool
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.util.concurrent.Semaphore
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicLong
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

enum class ThermalState { NORMAL, MODERATE, SEVERE, CRITICAL }

data class CaptureConfig(
    val maxDimensionPx: Float,
    val jpegQuality: Int,
    val thermalState: ThermalState,
    val isMeteredNetwork: Boolean
)

@Singleton
class OptimizedCameraCapture @Inject constructor(
    @ApplicationContext private val context: Context,
    private val bitmapPool: BitmapPool
) {
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val cameraOpenLock = Semaphore(1, true)
    private val lastCaptureTimeMs = AtomicLong(0L)

    suspend fun capturePhotoOptimized(useFront: Boolean): Bitmap? = withContext(Dispatchers.IO) {
        // 1. Frame-rate throttling & rate limiting
        val now = System.currentTimeMillis()
        val elapsed = now - lastCaptureTimeMs.get()
        if (elapsed < MIN_CAPTURE_INTERVAL_MS) {
            Log.w(TAG, "Camera capture throttled. Too soon since last capture (${elapsed}ms < ${MIN_CAPTURE_INTERVAL_MS}ms)")
            return@withContext null
        }

        try {
            // 2. Assess thermal and network state to determine capture config
            val config = getAdaptiveCaptureConfig()
            Log.i(TAG, "Adaptive capture config: maxDim=${config.maxDimensionPx}px, quality=${config.jpegQuality}, thermal=${config.thermalState}, metered=${config.isMeteredNetwork}")

            val cameraId = getCameraId(useFront) ?: return@withContext null
            val characteristics = cameraManager.getCameraCharacteristics(cameraId)
            val map = characteristics.get(CameraCharacteristics.SCALER_STREAM_CONFIGURATION_MAP) ?: return@withContext null
            val outputSizes = map.getOutputSizes(ImageFormat.JPEG) ?: return@withContext null
            
            // Choose best target size closest to maxDimensionPx without excess memory overhead
            val selectedSize = outputSizes.filter { 
                Math.max(it.width, it.height) <= config.maxDimensionPx * 1.5f 
            }.minByOrNull { Math.abs(Math.max(it.width, it.height) - config.maxDimensionPx) }
                ?: outputSizes.minByOrNull { it.width * it.height }
                ?: return@withContext null

            val imageReader = ImageReader.newInstance(selectedSize.width, selectedSize.height, ImageFormat.JPEG, 1)
            val handlerThread = HandlerThread("OptimizedCameraThread").apply { start() }
            val handler = Handler(handlerThread.looper)

            var cameraDevice: CameraDevice? = null
            var cleanedUp = false

            fun cleanup() {
                synchronized(this) {
                    if (cleanedUp) return
                    cleanedUp = true
                }
                try {
                    imageReader.close()
                } catch (e: Exception) {
                    Log.e(TAG, "Error closing imageReader", e)
                }
                try {
                    cameraDevice?.close()
                } catch (e: Exception) {
                    Log.e(TAG, "Error closing cameraDevice", e)
                }
                try {
                    cameraOpenLock.release()
                } catch (e: Exception) {
                    Log.e(TAG, "Error releasing cameraOpenLock", e)
                }
                try {
                    handlerThread.quitSafely()
                } catch (e: Exception) {
                    Log.e(TAG, "Error quitting handlerThread", e)
                }
            }

            val capturedBitmap = suspendCancellableCoroutine<Bitmap?> { continuation ->
                continuation.invokeOnCancellation { cleanup() }

                imageReader.setOnImageAvailableListener({ reader ->
                    var rawImage: android.media.Image? = null
                    try {
                        rawImage = reader.acquireLatestImage()
                        if (rawImage != null) {
                            val buffer = rawImage.planes[0].buffer
                            val bytes = bitmapPool.getByteArray(buffer.remaining())
                            buffer.get(bytes, 0, buffer.remaining())
                            val imageLength = buffer.remaining()
                            
                            // 3. Hardware-accelerated JPEG compression & bitmap scale down
                            val opts = BitmapFactory.Options().apply {
                                inPreferredConfig = Bitmap.Config.ARGB_8888
                                inMutable = true
                            }
                            val decoded = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)
                            bitmapPool.putByteArray(bytes)

                            val scaled = if (decoded != null) {
                                scaleAndCompress(decoded, config.maxDimensionPx, config.jpegQuality)
                            } else null

                            // 4. Prompt memory cleanup
                            if (decoded != null && decoded != scaled) {
                                bitmapPool.putBitmap(decoded)
                            }

                            lastCaptureTimeMs.set(System.currentTimeMillis())
                            cleanup()
                            if (continuation.isActive) continuation.resume(scaled)
                        } else {
                            cleanup()
                            if (continuation.isActive) continuation.resume(null)
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error processing camera image frame", e)
                        cleanup()
                        if (continuation.isActive) continuation.resume(null)
                    } finally {
                        try {
                            rawImage?.close()
                        } catch (e: Exception) {
                            Log.e(TAG, "Error closing rawImage", e)
                        }
                    }
                }, handler)

                try {
                    if (!cameraOpenLock.tryAcquire(3, TimeUnit.SECONDS)) {
                        Log.w(TAG, "Camera open lock timed out")
                        cleanup()
                        if (continuation.isActive) continuation.resume(null)
                        return@suspendCancellableCoroutine
                    }

                    cameraManager.openCamera(cameraId, object : CameraDevice.StateCallback() {
                        override fun onOpened(camera: CameraDevice) {
                            cameraDevice = camera
                            try {
                                val captureRequest = camera.createCaptureRequest(CameraDevice.TEMPLATE_STILL_CAPTURE).apply {
                                    addTarget(imageReader.surface)
                                    set(CaptureRequest.CONTROL_MODE, CaptureRequest.CONTROL_MODE_AUTO)
                                }

                                camera.createCaptureSession(
                                    listOf(imageReader.surface),
                                    object : CameraCaptureSession.StateCallback() {
                                        override fun onConfigured(session: CameraCaptureSession) {
                                            try {
                                                session.capture(captureRequest.build(), object : CameraCaptureSession.CaptureCallback() {}, handler)
                                            } catch (e: Exception) {
                                                Log.e(TAG, "Capture session execution failed", e)
                                                cleanup()
                                                if (continuation.isActive) continuation.resume(null)
                                            }
                                        }

                                        override fun onConfigureFailed(session: CameraCaptureSession) {
                                            Log.e(TAG, "Capture session configuration failed")
                                            cleanup()
                                            if (continuation.isActive) continuation.resume(null)
                                        }
                                    },
                                    handler
                                )
                            } catch (e: Exception) {
                                Log.e(TAG, "Failed creating capture session", e)
                                cleanup()
                                if (continuation.isActive) continuation.resume(null)
                            }
                        }

                        override fun onDisconnected(camera: CameraDevice) {
                            cameraDevice = camera
                            cleanup()
                            if (continuation.isActive) continuation.resume(null)
                        }

                        override fun onError(camera: CameraDevice, error: Int) {
                            Log.e(TAG, "Camera device error: $error")
                            cameraDevice = camera
                            cleanup()
                            if (continuation.isActive) continuation.resume(null)
                        }
                    }, handler)
                } catch (e: Exception) {
                    Log.e(TAG, "Failed opening camera device", e)
                    cleanup()
                    if (continuation.isActive) continuation.resume(null)
                }
            }

            capturedBitmap
        } catch (e: Exception) {
            Log.e(TAG, "Optimized camera capture encountered critical error", e)
            null
        }
    }

    private fun getAdaptiveCaptureConfig(): CaptureConfig {
        val thermalState = getThermalState()
        val isMetered = isNetworkMetered()

        val maxDim = when (thermalState) {
            ThermalState.CRITICAL, ThermalState.SEVERE -> 480f
            ThermalState.MODERATE -> if (isMetered) 480f else 720f
            ThermalState.NORMAL -> if (isMetered) 720f else 1080f
        }

        val jpegQuality = when (thermalState) {
            ThermalState.CRITICAL, ThermalState.SEVERE -> 60
            ThermalState.MODERATE -> 75
            ThermalState.NORMAL -> if (isMetered) 75 else 85
        }

        return CaptureConfig(maxDim, jpegQuality, thermalState, isMetered)
    }

    private fun getThermalState(): ThermalState {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val powerManager = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
            val status = powerManager?.currentThermalStatus ?: PowerManager.THERMAL_STATUS_NONE
            return when (status) {
                PowerManager.THERMAL_STATUS_CRITICAL, PowerManager.THERMAL_STATUS_EMERGENCY, PowerManager.THERMAL_STATUS_SHUTDOWN -> ThermalState.CRITICAL
                PowerManager.THERMAL_STATUS_SEVERE -> ThermalState.SEVERE
                PowerManager.THERMAL_STATUS_MODERATE, PowerManager.THERMAL_STATUS_LIGHT -> ThermalState.MODERATE
                else -> ThermalState.NORMAL
            }
        }
        return ThermalState.NORMAL
    }

    private fun isNetworkMetered(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        return !caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_NOT_METERED)
    }

    private fun getCameraId(front: Boolean): String? {
        val facing = if (front) CameraCharacteristics.LENS_FACING_FRONT else CameraCharacteristics.LENS_FACING_BACK
        return try {
            cameraManager.cameraIdList.firstOrNull { id ->
                cameraManager.getCameraCharacteristics(id).get(CameraCharacteristics.LENS_FACING) == facing
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error listing camera IDs", e)
            null
        }
    }

    private fun scaleAndCompress(src: Bitmap, maxDimension: Float, quality: Int): Bitmap {
        val width = src.width
        val height = src.height
        val ratio = Math.min(maxDimension / width.toFloat(), maxDimension / height.toFloat())
        
        val targetWidth = if (ratio < 1.0f) Math.round(width * ratio) else width
        val targetHeight = if (ratio < 1.0f) Math.round(height * ratio) else height

        val scaled = if (ratio < 1.0f) {
            Bitmap.createScaledBitmap(src, targetWidth, targetHeight, true)
        } else {
            src
        }

        val os = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, os)
        val compressedBytes = os.toByteArray()
        
        return BitmapFactory.decodeByteArray(compressedBytes, 0, compressedBytes.size) ?: scaled
    }

    companion object {
        private const val TAG = "OptimizedCameraCapture"
        private const val MIN_CAPTURE_INTERVAL_MS = 2000L // 2 second throttle
    }
}
