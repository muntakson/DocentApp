package com.reeman.docent.data

data class MqttState(
    val broker: String = "mqtt.rmbot.cn",
    val port: Int = 1883,
    val isConnected: Boolean = false,
    val debugLog: String = "",
    val statusData: String = ""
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
        id = "zone1",
        name = "웰컴 존",
        pointName = "",
        speech = "안녕 나는 서희봇이야! 이천 서희도서관 맘대로 에이플러스 놀이터에 온걸을 환영해! 미래에서 가장 중요한 에이아이와 반도체에 대해서 즐겁게 알아보는 시간을 가져볼까?",
        videoUrl = "https://storage.iotok.org/download/23/docentbot.mp4",
        stayTime = 30
    ),
    ZoneInfo(
        id = "zone2",
        name = "미디어 존",
        pointName = "",
        speech = "앞으로 우리가 살아갈 미래에 가장 중요한 것이 인공지능과 반도체야! 우리 생활속에서 어떻게 사용되는지 함께 알아보고 우리가 만들어갈 미래에 대해서도 함께 이야기해볼까?",
        videoUrl = "https://storage.iotok.org/download/23/docentbot.mp4",
        stayTime = 30
    ),
    ZoneInfo(
        id = "zone3",
        name = "인터렉티브 존",
        pointName = "",
        speech = "인공지능과 반도체가 어떻게 작동되는지 우리 체험놀이를 통해서 알아볼까?",
        videoUrl = "https://storage.iotok.org/download/23/docentbot.mp4",
        stayTime = 20
    ),
    ZoneInfo(
        id = "zone4",
        name = "홀로그램 존",
        pointName = "",
        speech = "우와! 다양한 물고기 로봇을 만들고 있네? 이런 로봇에 들어가는 인공지능 반도체는 어떤 모습일까? 반도체가 어떻게 생겼는지 함께 알아볼까? 렛츠고!",
        videoUrl = "https://storage.iotok.org/download/23/docentbot.mp4",
        stayTime = 30
    ),
    ZoneInfo(
        id = "zone5",
        name = "미래역량체험 존",
        pointName = "",
        speech = "여기는 마음껏 뛰어놀고 함께 미래역량 체험놀이터야! 놀다보면 나도모르게 미래 창의역량, 협동역량, 비판적사고역량, 의사소통능력이 생기는 곳이지!",
        videoUrl = "https://storage.iotok.org/download/23/docentbot.mp4",
        stayTime = 30
    ),
    ZoneInfo(
        id = "zone6",
        name = "메모리 존",
        pointName = "",
        speech = "오늘 체험은 즐거웠니? 헤어지는게 너무 아쉬워서 사진을 찍었어! 우리 소중한 추억을 함께 기억할께! 다음에 보자!",
        videoUrl = "https://storage.iotok.org/download/23/docentbot.mp4",
        stayTime = 20
    )
)

data class ZoneState(
    val zones: List<ZoneInfo> = defaultZones,
    val points: List<PointInfo> = emptyList(),
    val isLoadingPoints: Boolean = false,
    val editingZone: ZoneInfo? = null,
    val selectingPointForZoneId: String? = null,
    val isZoneListCollapsed: Boolean = false,
    val playingVideoUrl: String? = null  // If not null, show fullscreen video player
)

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
    val debugLog: String = ""
)
