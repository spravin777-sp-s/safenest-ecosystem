package com.safenest.child.core.capture

import android.content.Context
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.media.MediaRecorder
import android.util.Log
import com.safenest.child.core.battery.BatteryOptimizationManager
import com.safenest.child.core.battery.PowerTier
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.concurrent.ConcurrentLinkedQueue
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.log10
import kotlin.math.sqrt

data class AudioChunkInfo(
    val chunkIndex: Int,
    val file: File,
    val durationMs: Long,
    val isSilence: Boolean,
    val rmsDbfs: Double,
    val bitrateBps: Int
)

class ByteArrayPool(private val defaultBufferSize: Int) {
    private val pool = ConcurrentLinkedQueue<ByteArray>()

    fun acquire(size: Int): ByteArray {
        val targetSize = if (size <= defaultBufferSize) defaultBufferSize else size
        var buf = pool.poll()
        if (buf == null || buf.size < targetSize) {
            buf = ByteArray(targetSize)
        }
        return buf
    }

    fun release(buffer: ByteArray) {
        if (buffer.size >= defaultBufferSize && pool.size < MAX_POOL_CAPACITY) {
            pool.offer(buffer)
        }
    }

    fun clear() {
        pool.clear()
    }

    companion object {
        private const val MAX_POOL_CAPACITY = 16
    }
}

@Singleton
class OptimizedAudioCapture @Inject constructor(
    @ApplicationContext private val context: Context,
    private val batteryOptimizationManager: BatteryOptimizationManager
) {

    private val sampleRate = 44100
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioEncoding = AudioFormat.ENCODING_PCM_16BIT
    private val minBufferSize = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioEncoding)
    private val bufferPool = ByteArrayPool(minBufferSize.coerceAtLeast(4096))

    fun recordAudioChunks(
        totalDurationSeconds: Int,
        chunkDurationMs: Long = CHUNK_DURATION_MS,
        keepSilence: Boolean = false
    ): Flow<AudioChunkInfo> = flow {
        val adaptiveBitrate = selectAdaptiveBitrate()
        Log.i(TAG, "Starting streamable AAC chunking pipeline: totalDuration=${totalDurationSeconds}s, chunkMs=${chunkDurationMs}ms, bitrate=${adaptiveBitrate}bps")

        var audioRecord: AudioRecord? = null
        try {
            audioRecord = AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate, channelConfig, audioEncoding, minBufferSize.coerceAtLeast(4096)
            )

            if (audioRecord.state != AudioRecord.STATE_INITIALIZED) {
                Log.e(TAG, "AudioRecord failed to initialize")
                return@flow
            }

            audioRecord.startRecording()

            val endTimestamp = System.currentTimeMillis() + totalDurationSeconds * 1000L
            var chunkIndex = 0

            while (System.currentTimeMillis() < endTimestamp) {
                chunkIndex++
                val chunkFile = File.createTempFile("audio_chunk_${chunkIndex}_", ".aac", context.cacheDir)
                
                val chunkResult = recordSingleChunk(
                    audioRecord = audioRecord,
                    outputFile = chunkFile,
                    durationMs = chunkDurationMs,
                    bitrate = adaptiveBitrate
                )

                if (chunkResult != null) {
                    if (chunkResult.isSilence && !keepSilence) {
                        Log.d(TAG, "Chunk #$chunkIndex suppressed due to VAD silence detection (RMS: ${chunkResult.rmsDbfs} dBFS)")
                        if (chunkFile.exists()) chunkFile.delete()
                    } else {
                        Log.i(TAG, "Emitting AudioChunk #$chunkIndex (file size: ${chunkFile.length()} bytes, silence: ${chunkResult.isSilence}, RMS: ${chunkResult.rmsDbfs} dBFS)")
                        emit(chunkResult)
                    }
                } else {
                    if (chunkFile.exists()) chunkFile.delete()
                }
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error during optimized audio capture pipeline", e)
        } finally {
            try {
                audioRecord?.stop()
                audioRecord?.release()
            } catch (e: Exception) { /* ignore */ }
            bufferPool.clear()
        }
    }.flowOn(Dispatchers.IO)

    private fun recordSingleChunk(
        audioRecord: AudioRecord,
        outputFile: File,
        durationMs: Long,
        bitrate: Int
    ): AudioChunkInfo? {
        var mediaCodec: MediaCodec? = null
        var muxer: MediaMuxer? = null
        val pcmBuffer = bufferPool.acquire(minBufferSize)

        try {
            val mediaFormat = MediaFormat.createAudioFormat(MediaFormat.MIMETYPE_AUDIO_AAC, sampleRate, 1).apply {
                setInteger(MediaFormat.KEY_BIT_RATE, bitrate)
                setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, minBufferSize.coerceAtLeast(4096))
                setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
            }

            mediaCodec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC)
            mediaCodec.configure(mediaFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            mediaCodec.start()

            muxer = MediaMuxer(outputFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)

            var audioTrackIndex = -1
            val chunkEndTime = System.currentTimeMillis() + durationMs

            var totalFramesRead = 0
            var silentFramesCount = 0
            var sumRmsSq = 0.0

            while (System.currentTimeMillis() < chunkEndTime) {
                val bytesRead = audioRecord.read(pcmBuffer, 0, pcmBuffer.size)
                if (bytesRead > 0) {
                    val frameRms = computeRms(pcmBuffer, bytesRead)
                    sumRmsSq += frameRms * frameRms
                    totalFramesRead++

                    if (frameRms < SILENCE_RMS_THRESHOLD) {
                        silentFramesCount++
                    }

                    val inputIndex = mediaCodec.dequeueInputBuffer(10000)
                    if (inputIndex >= 0) {
                        val inputBuffer = mediaCodec.getInputBuffer(inputIndex)!!
                        inputBuffer.clear()
                        inputBuffer.put(pcmBuffer, 0, bytesRead)
                        mediaCodec.queueInputBuffer(
                            inputIndex, 0, bytesRead,
                            System.nanoTime() / 1000, 0
                        )
                    }

                    val bufferInfo = MediaCodec.BufferInfo()
                    var outputIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 10000)
                    while (outputIndex >= 0) {
                        if (bufferInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG != 0) {
                            bufferInfo.size = 0
                        }
                        if (bufferInfo.size > 0) {
                            val outputBuffer = mediaCodec.getOutputBuffer(outputIndex)!!
                            if (audioTrackIndex == -1) {
                                audioTrackIndex = muxer.addTrack(mediaCodec.outputFormat)
                                muxer.start()
                            }
                            outputBuffer.position(bufferInfo.offset)
                            outputBuffer.limit(bufferInfo.offset + bufferInfo.size)
                            muxer.writeSampleData(audioTrackIndex, outputBuffer, bufferInfo)
                        }
                        mediaCodec.releaseOutputBuffer(outputIndex, false)
                        outputIndex = mediaCodec.dequeueOutputBuffer(bufferInfo, 0)
                    }
                }
            }

            val avgRms = if (totalFramesRead > 0) sqrt(sumRmsSq / totalFramesRead) else 0.0
            val rmsDbfs = if (avgRms > 0) 20 * log10(avgRms / 32768.0) else -96.0
            val isSilence = if (totalFramesRead > 0) (silentFramesCount.toDouble() / totalFramesRead) >= SILENCE_RATIO_THRESHOLD else true

            return AudioChunkInfo(
                chunkIndex = 0,
                file = outputFile,
                durationMs = durationMs,
                isSilence = isSilence,
                rmsDbfs = rmsDbfs,
                bitrateBps = bitrate
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed encoding audio chunk", e)
            return null
        } finally {
            bufferPool.release(pcmBuffer)
            try {
                mediaCodec?.stop()
                mediaCodec?.release()
            } catch (e: Exception) { /* ignore */ }
            try {
                muxer?.stop()
                muxer?.release()
            } catch (e: Exception) { /* ignore */ }
        }
    }

    private fun computeRms(buffer: ByteArray, bytesRead: Int): Double {
        val shortBuf = ShortArray(bytesRead / 2)
        ByteBuffer.wrap(buffer, 0, bytesRead).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(shortBuf)
        
        var sum = 0.0
        for (s in shortBuf) {
            sum += s.toDouble() * s.toDouble()
        }
        return if (shortBuf.isNotEmpty()) sqrt(sum / shortBuf.size) else 0.0
    }

    private fun selectAdaptiveBitrate(): Int {
        val policy = batteryOptimizationManager.getCurrentPolicy()
        return when (policy.tier) {
            PowerTier.PERFORMANCE -> 96_000
            PowerTier.NORMAL -> 64_000
            PowerTier.SAVER -> 48_000
            PowerTier.CRITICAL_SAVER -> 32_000
        }
    }

    companion object {
        private const val TAG = "OptimizedAudioCapture"
        private const val CHUNK_DURATION_MS = 5_000L
        private const val SILENCE_RMS_THRESHOLD = 250.0 // RMS threshold (~-42 dBFS)
        private const val SILENCE_RATIO_THRESHOLD = 0.90 // 90% of frames silent
    }
}
