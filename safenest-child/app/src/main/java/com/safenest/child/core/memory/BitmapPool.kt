package com.safenest.child.core.memory

import android.content.ComponentCallbacks2
import android.graphics.Bitmap
import android.util.Log
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentLinkedQueue
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BitmapPool @Inject constructor() {
    private val bitmapPools = ConcurrentHashMap<String, ConcurrentLinkedQueue<Bitmap>>()
    private val byteArrayPools = ConcurrentHashMap<Int, ConcurrentLinkedQueue<ByteArray>>()

    private var hitCount = 0L
    private var missCount = 0L

    fun getBitmap(width: Int, height: Int, config: Bitmap.Config = Bitmap.Config.ARGB_8888): Bitmap {
        val key = getKey(width, height, config)
        val queue = bitmapPools[key]
        var bitmap: Bitmap? = null

        while (queue != null && queue.isNotEmpty()) {
            val candidate = queue.poll()
            if (candidate != null && !candidate.isRecycled && candidate.isMutable &&
                candidate.width == width && candidate.height == height && candidate.config == config) {
                bitmap = candidate
                break
            }
        }

        return if (bitmap != null) {
            hitCount++
            bitmap.eraseColor(0) // Reset bitmap pixel buffer
            bitmap
        } else {
            missCount++
            try {
                Bitmap.createBitmap(width, height, config)
            } catch (e: OutOfMemoryError) {
                Log.e(TAG, "OOM creating bitmap ($width x $height). Clearing pool...", e)
                clearPool()
                System.gc()
                Bitmap.createBitmap(width, height, config)
            }
        }
    }

    fun putBitmap(bitmap: Bitmap?) {
        if (bitmap == null || bitmap.isRecycled || !bitmap.isMutable) return
        val key = getKey(bitmap.width, bitmap.height, bitmap.config)
        val queue = bitmapPools.getOrPut(key) { ConcurrentLinkedQueue() }
        
        if (queue.size < MAX_POOL_SIZE_PER_DIMENSION) {
            queue.offer(bitmap)
        } else {
            try {
                bitmap.recycle()
            } catch (e: Exception) {
                Log.e(TAG, "Error recycling bitmap", e)
            }
        }
    }

    fun getByteArray(minSize: Int): ByteArray {
        val bucket = getBucketSize(minSize)
        val queue = byteArrayPools[bucket]
        val buffer = queue?.poll()
        return buffer ?: ByteArray(bucket)
    }

    fun putByteArray(array: ByteArray?) {
        if (array == null) return
        val bucket = getBucketSize(array.size)
        val queue = byteArrayPools.getOrPut(bucket) { ConcurrentLinkedQueue() }
        if (queue.size < MAX_BYTE_ARRAY_POOL_SIZE) {
            queue.offer(array)
        }
    }

    fun trimMemory(level: Int) {
        Log.w(TAG, "trimMemory invoked with level $level")
        when (level) {
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_CRITICAL,
            ComponentCallbacks2.TRIM_MEMORY_COMPLETE,
            ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW -> {
                Log.w(TAG, "Critical memory trim. Flushing entire BitmapPool...")
                clearPool()
            }
            ComponentCallbacks2.TRIM_MEMORY_BACKGROUND,
            ComponentCallbacks2.TRIM_MEMORY_MODERATE,
            ComponentCallbacks2.TRIM_MEMORY_UI_HIDDEN -> {
                Log.i(TAG, "Moderate memory trim. Evicting half of cached buffers...")
                trimHalf()
            }
        }
    }

    fun clearPool() {
        for ((_, queue) in bitmapPools) {
            while (queue.isNotEmpty()) {
                val bitmap = queue.poll()
                if (bitmap != null && !bitmap.isRecycled) {
                    try {
                        bitmap.recycle()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error recycling pooled bitmap", e)
                    }
                }
            }
        }
        bitmapPools.clear()

        for ((_, queue) in byteArrayPools) {
            queue.clear()
        }
        byteArrayPools.clear()
        Log.i(TAG, "BitmapPool and ByteArrayPool fully cleared")
    }

    private fun trimHalf() {
        for ((_, queue) in bitmapPools) {
            val targetEvict = queue.size / 2
            for (i in 0 until targetEvict) {
                val bitmap = queue.poll()
                if (bitmap != null && !bitmap.isRecycled) {
                    try {
                        bitmap.recycle()
                    } catch (e: Exception) {
                        Log.e(TAG, "Error recycling pooled bitmap during trimHalf", e)
                    }
                }
            }
        }
        for ((_, queue) in byteArrayPools) {
            val targetEvict = queue.size / 2
            for (i in 0 until targetEvict) {
                queue.poll()
            }
        }
    }

    private fun getKey(width: Int, height: Int, config: Bitmap.Config): String {
        return "${width}x${height}_${config.name}"
    }

    private fun getBucketSize(size: Int): Int {
        var bucket = 4096
        while (bucket < size && bucket < 4 * 1024 * 1024) {
            bucket *= 2
        }
        return Math.max(bucket, size)
    }

    companion object {
        private const val TAG = "BitmapPool"
        private const val MAX_POOL_SIZE_PER_DIMENSION = 8
        private const val MAX_BYTE_ARRAY_POOL_SIZE = 16
    }
}
