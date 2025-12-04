package com.reeman.docent.data

data class MqttState(
    val broker: String = "joyinstech.iptime.org",
    val port: Int = 1883,
    val isConnected: Boolean = false,
    val debugLog: String = "",
    val statusData: String = "",
    val helpMessages: String = ""  // Messages from docentbot/help topic
)

data class HttpState(
    val ipAddress: String = "192.168.0.6",
    val isLoading: Boolean = false,
    val debugLog: String = "",
    val statusData: String = ""
)

data class MapInfo(
    val name: String,
    val alias: String = ""
)

data class MapDisplayData(
    val imageBytes: ByteArray? = null,
    val width: Int = 0,
    val height: Int = 0,
    val resolution: Double = 0.0,
    val originX: Double = 0.0,
    val originY: Double = 0.0,
    val isLoading: Boolean = false,
    val debugLog: String = "",
    val mapPoints: List<PointInfo> = emptyList(),
    val showMapsList: Boolean = true,
    val showPointsList: Boolean = false,
    val isLoadingPoints: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as MapDisplayData
        if (imageBytes != null) {
            if (other.imageBytes == null) return false
            if (!imageBytes.contentEquals(other.imageBytes)) return false
        } else if (other.imageBytes != null) return false
        return width == other.width && height == other.height &&
               isLoading == other.isLoading && debugLog == other.debugLog &&
               mapPoints == other.mapPoints && showMapsList == other.showMapsList &&
               showPointsList == other.showPointsList && isLoadingPoints == other.isLoadingPoints
    }
    override fun hashCode(): Int {
        var result = imageBytes?.contentHashCode() ?: 0
        result = 31 * result + width
        result = 31 * result + height
        result = 31 * result + isLoading.hashCode()
        result = 31 * result + debugLog.hashCode()
        result = 31 * result + mapPoints.hashCode()
        result = 31 * result + showMapsList.hashCode()
        result = 31 * result + showPointsList.hashCode()
        result = 31 * result + isLoadingPoints.hashCode()
        return result
    }
}

data class PointInfo(
    val name: String,
    val type: String,
    val x: Double,
    val y: Double,
    val theta: Double
)

data class ScanState(
    val isScanning: Boolean = false,
    val scanMapBytes: ByteArray? = null,
    val isLoadingMap: Boolean = false,
    val debugLog: String = "",
    val savedPoints: List<PointInfo> = emptyList(),
    val showPointsList: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as ScanState
        if (scanMapBytes != null) {
            if (other.scanMapBytes == null) return false
            if (!scanMapBytes.contentEquals(other.scanMapBytes)) return false
        } else if (other.scanMapBytes != null) return false
        return isScanning == other.isScanning && isLoadingMap == other.isLoadingMap &&
               debugLog == other.debugLog && savedPoints == other.savedPoints &&
               showPointsList == other.showPointsList
    }
    override fun hashCode(): Int {
        var result = isScanning.hashCode()
        result = 31 * result + (scanMapBytes?.contentHashCode() ?: 0)
        result = 31 * result + isLoadingMap.hashCode()
        result = 31 * result + debugLog.hashCode()
        result = 31 * result + savedPoints.hashCode()
        result = 31 * result + showPointsList.hashCode()
        return result
    }
}

data class MoveState(
    val mapBytes: ByteArray? = null,
    val mapWidth: Int = 0,
    val mapHeight: Int = 0,
    val resolution: Double = 0.05,
    val originX: Double = 0.0,
    val originY: Double = 0.0,
    val points: List<PointInfo> = emptyList(),
    val selectedPoint: PointInfo? = null,
    val isLoadingMap: Boolean = false,
    val isLoadingPoints: Boolean = false,
    val isNavigating: Boolean = false,
    val debugLog: String = "",
    val isTrackingPose: Boolean = false,
    val currentX: Double = 0.0,
    val currentY: Double = 0.0,
    val currentTheta: Double = 0.0
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as MoveState
        if (mapBytes != null) {
            if (other.mapBytes == null) return false
            if (!mapBytes.contentEquals(other.mapBytes)) return false
        } else if (other.mapBytes != null) return false
        return mapWidth == other.mapWidth && mapHeight == other.mapHeight &&
               resolution == other.resolution && originX == other.originX &&
               originY == other.originY && points == other.points &&
               selectedPoint == other.selectedPoint && isLoadingMap == other.isLoadingMap &&
               isLoadingPoints == other.isLoadingPoints && isNavigating == other.isNavigating &&
               debugLog == other.debugLog && isTrackingPose == other.isTrackingPose &&
               currentX == other.currentX && currentY == other.currentY &&
               currentTheta == other.currentTheta
    }
    override fun hashCode(): Int {
        var result = mapBytes?.contentHashCode() ?: 0
        result = 31 * result + mapWidth
        result = 31 * result + mapHeight
        result = 31 * result + resolution.hashCode()
        result = 31 * result + originX.hashCode()
        result = 31 * result + originY.hashCode()
        result = 31 * result + points.hashCode()
        result = 31 * result + (selectedPoint?.hashCode() ?: 0)
        result = 31 * result + isLoadingMap.hashCode()
        result = 31 * result + isLoadingPoints.hashCode()
        result = 31 * result + isNavigating.hashCode()
        result = 31 * result + debugLog.hashCode()
        result = 31 * result + isTrackingPose.hashCode()
        result = 31 * result + currentX.hashCode()
        result = 31 * result + currentY.hashCode()
        result = 31 * result + currentTheta.hashCode()
        return result
    }
}

data class ZoneInfo(
    val id: String,
    val name: String,
    val pointName: String = "",
    val speech: String = "",
    val videoUrl: String = "",
    val stayTime: Int = 10  // Stay time in seconds (min: 10, max: 1800 = 30min)
)

// Default zones with Korean speech text for docent tour
val defaultZones = listOf(
    ZoneInfo(
        id = "welcome",
        name = "welcome",
        pointName = "",
        speech = "이천 서희도서관 맘대로 에이 플러스에 온것을 환영해",
        videoUrl = "https://storage.iotok.org/download/23/semicon.mp4",
        stayTime = 30
    ),
    ZoneInfo(
        id = "media",
        name = "media",
        pointName = "",
        speech = "미디어존에서 인공지능과 반도체가 일상생활에서 어떻게 쓰이는지 알아볼까?",
        videoUrl = "https://storage.iotok.org/download/23/semicon.mp4",
        stayTime = 30
    ),
    ZoneInfo(
        id = "interactive",
        name = "interactive",
        pointName = "",
        speech = "인터랙티브존에서 인공지능과 반도체를 체험해볼까?",
        videoUrl = "https://storage.iotok.org/download/23/semicon.mp4",
        stayTime = 30
    ),
    ZoneInfo(
        id = "hologram",
        name = "hologram",
        pointName = "",
        speech = "홀로그램존에서 물고기 로봇을 인공지능과 반도체로 만들어 볼까?",
        videoUrl = "https://storage.iotok.org/download/23/semicon.mp4",
        stayTime = 30
    )
)

data class ZoneState(
    val zones: List<ZoneInfo> = emptyList(),  // Zones for current map (loaded from storage)
    val currentMapName: String = "",  // Map name for which zones are loaded
    val points: List<PointInfo> = emptyList(),
    val isLoadingPoints: Boolean = false,
    val editingZone: ZoneInfo? = null,
    val selectingPointForZoneId: String? = null,
    val isZoneListCollapsed: Boolean = false,
    val playingVideoUrl: String? = null  // If not null, show fullscreen video player
)

// Map-Zone storage: Associates zones with a specific map
// Key in SharedPreferences: "map_zones_<mapName>" -> JSON array of ZoneInfo

data class RouteInfo(
    val id: String,
    val name: String,
    val points: List<String> = emptyList(),  // List of point names in order
    val stayTimes: Map<String, Int> = emptyMap()  // Point name -> stay time in seconds
)

data class RouteState(
    val routes: List<RouteInfo> = emptyList(),
    val points: List<PointInfo> = emptyList(),
    val isLoadingPoints: Boolean = false,
    val selectedRoute: RouteInfo? = null,
    val isRunning: Boolean = false,
    val currentPointIndex: Int = 0,
    val editingRoute: RouteInfo? = null,
    // Navigation execution state
    val isNavigating: Boolean = false,
    val targetPointName: String = "",
    val pointProgress: Float = 0f,  // 0.0 to 1.0 for current point navigation
    val sequenceProgress: Float = 0f,  // 0.0 to 1.0 for entire sequence
    val debugLog: String = "",
    val isEditingCollapsed: Boolean = false,
    val isDebugCollapsed: Boolean = true,
    // Map display state
    val mapBytes: ByteArray? = null,
    val mapWidth: Int = 0,
    val mapHeight: Int = 0,
    val resolution: Double = 0.05,
    val originX: Double = 0.0,
    val originY: Double = 0.0,
    val isLoadingMap: Boolean = false,
    // Stay countdown state
    val isStaying: Boolean = false,
    val stayRemainingSeconds: Int = 0,
    val stayTotalSeconds: Int = 0
)

// TTS Provider options
enum class TtsProvider(val displayName: String) {
    ANDROID_TTS("Android TTS"),
    SAMSUNG_TTS("Samsung TTS"),
    GOOGLE_CLOUD_TTS("Google Cloud TTS")
}

// Google Cloud TTS voice options for Korean
enum class GoogleTtsVoice(val voiceId: String, val displayName: String, val gender: String) {
    KO_WAVENET_A("ko-KR-Wavenet-A", "Wavenet A (Female)", "FEMALE"),
    KO_WAVENET_B("ko-KR-Wavenet-B", "Wavenet B (Female)", "FEMALE"),
    KO_WAVENET_C("ko-KR-Wavenet-C", "Wavenet C (Male)", "MALE"),
    KO_WAVENET_D("ko-KR-Wavenet-D", "Wavenet D (Male)", "MALE"),
    KO_NEURAL2_A("ko-KR-Neural2-A", "Neural2 A (Female)", "FEMALE"),
    KO_NEURAL2_B("ko-KR-Neural2-B", "Neural2 B (Female)", "FEMALE"),
    KO_NEURAL2_C("ko-KR-Neural2-C", "Neural2 C (Male)", "MALE")
}

// Chatbot state for kids science/semiconductor education
data class ChatMessage(
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

data class ChatbotState(
    val isEnabled: Boolean = false,
    val groqApiKey: String = "",
    val isListening: Boolean = false,
    val isSpeaking: Boolean = false,
    val isProcessing: Boolean = false,
    val currentTranscript: String = "",
    val messages: List<ChatMessage> = emptyList(),
    val debugLog: String = "",
    // TTS settings
    val ttsProvider: TtsProvider = TtsProvider.ANDROID_TTS,
    val googleCloudApiKey: String = "",
    val selectedVoice: GoogleTtsVoice = GoogleTtsVoice.KO_WAVENET_A,
    val speakingSpeed: Float = 1.0f  // 0.25 to 4.0
)

// OTA Update state
data class UpdateState(
    val isChecking: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Int = 0,  // 0-100
    val hasUpdate: Boolean = false,
    val currentVersion: String = "",
    val latestVersion: String = "",
    val releaseNotes: String? = null,
    val downloadUrl: String? = null,
    val apkSize: Long = 0,
    val error: String? = null,
    val lastChecked: Long = 0  // Timestamp of last check
)

// Redline (Virtual Wall) data
data class RedlinePoint(
    val x: Double,
    val y: Double
)

data class RedlineInfo(
    val id: String,
    val point1: RedlinePoint,
    val point2: RedlinePoint
)

data class RedlineState(
    val mapBytes: ByteArray? = null,
    val mapWidth: Int = 0,
    val mapHeight: Int = 0,
    val resolution: Double = 0.05,
    val originX: Double = 0.0,
    val originY: Double = 0.0,
    val points: List<PointInfo> = emptyList(),
    val redlines: List<RedlineInfo> = emptyList(),
    val isLoadingMap: Boolean = false,
    val isLoadingPoints: Boolean = false,
    val isLoadingRedlines: Boolean = false,
    val isSavingRedline: Boolean = false,
    val debugLog: String = "",
    // AMR tracking
    val isTrackingPose: Boolean = false,
    val currentX: Double = 0.0,
    val currentY: Double = 0.0,
    val currentTheta: Double = 0.0,
    // Redline editor state
    val isEditing: Boolean = false,
    val editPoint1Name: String? = null,
    val editPoint2Name: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as RedlineState
        if (mapBytes != null) {
            if (other.mapBytes == null) return false
            if (!mapBytes.contentEquals(other.mapBytes)) return false
        } else if (other.mapBytes != null) return false
        return mapWidth == other.mapWidth && mapHeight == other.mapHeight &&
               resolution == other.resolution && originX == other.originX &&
               originY == other.originY && points == other.points &&
               redlines == other.redlines && isLoadingMap == other.isLoadingMap &&
               isLoadingPoints == other.isLoadingPoints && isLoadingRedlines == other.isLoadingRedlines &&
               isSavingRedline == other.isSavingRedline && debugLog == other.debugLog &&
               isTrackingPose == other.isTrackingPose && currentX == other.currentX &&
               currentY == other.currentY && currentTheta == other.currentTheta &&
               isEditing == other.isEditing && editPoint1Name == other.editPoint1Name &&
               editPoint2Name == other.editPoint2Name
    }
    override fun hashCode(): Int {
        var result = mapBytes?.contentHashCode() ?: 0
        result = 31 * result + mapWidth
        result = 31 * result + mapHeight
        result = 31 * result + resolution.hashCode()
        result = 31 * result + originX.hashCode()
        result = 31 * result + originY.hashCode()
        result = 31 * result + points.hashCode()
        result = 31 * result + redlines.hashCode()
        result = 31 * result + isLoadingMap.hashCode()
        result = 31 * result + isLoadingPoints.hashCode()
        result = 31 * result + isLoadingRedlines.hashCode()
        result = 31 * result + isSavingRedline.hashCode()
        result = 31 * result + debugLog.hashCode()
        result = 31 * result + isTrackingPose.hashCode()
        result = 31 * result + currentX.hashCode()
        result = 31 * result + currentY.hashCode()
        result = 31 * result + currentTheta.hashCode()
        result = 31 * result + isEditing.hashCode()
        result = 31 * result + (editPoint1Name?.hashCode() ?: 0)
        result = 31 * result + (editPoint2Name?.hashCode() ?: 0)
        return result
    }
}
