package com.safenest.parent.data.model.schedule

data class MonitoringRecord(
    val recordId: String = "",          // UUID
    val childId: String = "",
    val type: MonitoringType = MonitoringType.AMBIENT_SOUND,
    val scheduledAt: Long = 0L,         // when it was supposed to run
    val startedAt: Long = 0L,           // actual start time
    val endedAt: Long = 0L,             // actual end time
    val durationMs: Long = 0L,
    val fileUrl: String = "",           // Cloudinary/Storage URL
    val fileSize: Long = 0L,            // bytes
    val status: RecordStatus = RecordStatus.PENDING,
    val errorMessage: String = "",
    // Ambient sound extra
    val peakDecibels: Float = 0f,
    val avgDecibels: Float = 0f,
    // Video extra
    val cameraMode: String = "",        // "FRONT", "BACK", "DUAL"
    val resolution: String = "",        // "720p", "1080p"
    // Screen recording extra
    val frameCount: Int = 0,
    val fps: Int = 0
)

enum class RecordStatus { PENDING, RECORDING, UPLOADING, COMPLETED, FAILED, SKIPPED }
