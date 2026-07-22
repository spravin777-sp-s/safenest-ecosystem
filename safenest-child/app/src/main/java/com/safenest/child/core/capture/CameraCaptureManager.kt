package com.safenest.child.core.capture

import android.content.Context
import android.graphics.Bitmap
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CameraCaptureManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val optimizedCapture: OptimizedCameraCapture
) {
    suspend fun capturePhoto(useFront: Boolean): Bitmap? {
        return optimizedCapture.capturePhotoOptimized(useFront)
    }
}
