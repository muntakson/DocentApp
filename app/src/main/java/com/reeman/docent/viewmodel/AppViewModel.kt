package com.reeman.docent.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.reeman.docent.AppMode
import com.reeman.docent.comm.MqttManager
import com.reeman.docent.comm.HttpApiManager
import com.reeman.docent.data.MqttState
import com.reeman.docent.data.HttpState
import com.reeman.docent.data.MapInfo
import com.reeman.docent.data.MapDisplayData
import com.reeman.docent.data.ScanState
import com.reeman.docent.data.MoveState
import com.reeman.docent.data.PointInfo
import com.reeman.docent.data.ZoneInfo
import com.reeman.docent.data.ZoneState
import com.reeman.docent.data.defaultZones
import com.reeman.docent.data.RouteInfo
import com.reeman.docent.data.RouteState
import com.reeman.docent.data.ChatbotState
import com.reeman.docent.data.ChatMessage
import com.reeman.docent.data.TtsProvider
import com.reeman.docent.data.GoogleTtsVoice
import com.reeman.docent.data.UpdateState
import com.reeman.docent.data.RedlineState
import com.reeman.docent.data.RedlineInfo
import com.reeman.docent.data.RedlinePoint
import com.reeman.docent.comm.GroqApiManager
import com.reeman.docent.comm.GoogleCloudTtsManager
import com.reeman.docent.comm.UpdateManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.media.MediaPlayer
import com.google.gson.Gson
import java.util.Locale
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AppUiState(
    val currentMode: AppMode = AppMode.DASHBOARD,
    val currentMessage: String = "이천 서희도서관",
    val bannerText: String = "맘대로 에이플러스 놀이터에 오신 것을 환영합니다",
    val showMessageBox: Boolean = false,  // Message box visibility, default hidden
    val showBanner: Boolean = false,  // Banner visibility, default hidden
    val usePassword: Boolean = false,
    val adminPassword: String = "q1",
    val showPasswordDialog: Boolean = false,
    val passwordError: Boolean = false,
    val mqttState: MqttState = MqttState(),
    val httpState: HttpState = HttpState(),
    val mapList: List<MapInfo> = emptyList(),
    val currentMapName: String = "",
    val mapDisplayData: MapDisplayData = MapDisplayData(),
    val scanState: ScanState = ScanState(),
    val moveState: MoveState = MoveState(),
    val zoneState: ZoneState = ZoneState(),
    val routeState: RouteState = RouteState(),
    val chatbotState: ChatbotState = ChatbotState(),
    val updateState: UpdateState = UpdateState(),
    val redlineState: RedlineState = RedlineState()
)

class AppViewModel(application: Application) : AndroidViewModel(application) {
    private val _uiState = MutableStateFlow(AppUiState())
    val uiState: StateFlow<AppUiState> = _uiState.asStateFlow()

    private val mqttManager = MqttManager(application.applicationContext)
    private val httpApiManager = HttpApiManager()
    private val groqApiManager = GroqApiManager()
    private val googleCloudTtsManager = GoogleCloudTtsManager()
    private val updateManager = UpdateManager(application.applicationContext)
    private val gson = Gson()

    // Speech recognition
    private var speechRecognizer: SpeechRecognizer? = null
    private val appContext = application.applicationContext

    private var scanRefreshJob: Job? = null
    private var poseTrackingJob: Job? = null
    private var redlinePoseTrackingJob: Job? = null
    private val prefs = application.getSharedPreferences("docent_prefs", Context.MODE_PRIVATE)

    // Text-to-Speech
    private var tts: TextToSpeech? = null
    private var samsungTts: TextToSpeech? = null
    private var isTtsReady = false
    private var isSamsungTtsReady = false
    private var isKoreanTtsAvailable = false

    // MediaPlayer for MP3 URL playback
    private var mediaPlayer: MediaPlayer? = null

    // TTS engine package names
    private val GOOGLE_TTS_ENGINE = "com.google.android.tts"
    private val SAMSUNG_TTS_ENGINES = listOf(
        "com.samsung.SMT",
        "com.samsung.android.stts"
    )
    private var activeSamsungEngine: String? = null

    // Google TTS instance (separate from default)
    private var googleTts: TextToSpeech? = null
    private var isGoogleTtsReady = false

    init {
        observeMqttMessages()
        // Zones are now map-specific and loaded when a map is applied
        loadRoutesFromStorage()
        loadHttpIpFromStorage()
        loadDocentTextFromStorage()
        loadChatbotSettings()
        loadTtsSettings()
        listAvailableTtsEngines(application.applicationContext)
        initTts(application.applicationContext)
        initGoogleTts(application.applicationContext)
        initSamsungTts(application.applicationContext)
        // Auto-check for updates on startup (with 3 second delay)
        checkForUpdateOnStartup()
    }

    private fun checkForUpdateOnStartup() {
        viewModelScope.launch {
            delay(3000) // Wait 3 seconds after app start
            val lastChecked = _uiState.value.updateState.lastChecked
            val hoursSinceLastCheck = (System.currentTimeMillis() - lastChecked) / (1000 * 60 * 60)
            // Only auto-check if last check was more than 1 hour ago
            if (hoursSinceLastCheck >= 1 || lastChecked == 0L) {
                checkForUpdate()
            }
        }
    }

    private fun listAvailableTtsEngines(context: Context) {
        var tempTts: TextToSpeech? = null
        tempTts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val engines = tempTts?.engines ?: emptyList()
                appendChatbotDebugLog("Available TTS engines (${engines.size}):")
                engines.forEach { engine: android.speech.tts.TextToSpeech.EngineInfo ->
                    appendChatbotDebugLog("  - ${engine.label}: ${engine.name}")
                }
                tempTts?.shutdown()
            }
        }
    }

    private fun initGoogleTts(context: Context) {
        try {
            appendChatbotDebugLog("Initializing Google TTS engine...")
            var tempTts: TextToSpeech? = null
            tempTts = TextToSpeech(context, { status ->
                if (status == TextToSpeech.SUCCESS && tempTts != null) {
                    val result = tempTts?.setLanguage(Locale.KOREAN)
                    val isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                                  result != TextToSpeech.LANG_NOT_SUPPORTED

                    if (isReady) {
                        googleTts = tempTts
                        isGoogleTtsReady = true
                        appendChatbotDebugLog("Google TTS initialized: ready=true, Korean supported")

                        // Log available Korean voices
                        try {
                            val voices = googleTts?.voices?.filter { it.locale.language == "ko" }
                            appendChatbotDebugLog("Google TTS Korean voices: ${voices?.size ?: 0}")
                            voices?.take(3)?.forEach { voice ->
                                appendChatbotDebugLog("  - ${voice.name}")
                            }
                        } catch (e: Exception) { }

                        // Add progress listener
                        googleTts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                if (utteranceId == "chatbot_response") {
                                    _uiState.update { state ->
                                        state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                                    }
                                }
                            }

                            override fun onDone(utteranceId: String?) {
                                if (utteranceId == "chatbot_response") {
                                    _uiState.update { state ->
                                        state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
                                    }
                                }
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                if (utteranceId == "chatbot_response") {
                                    _uiState.update { state ->
                                        state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
                                    }
                                }
                            }
                        })
                    } else {
                        appendChatbotDebugLog("Google TTS: Korean not supported (result=$result)")
                        tempTts?.shutdown()
                    }
                } else {
                    appendChatbotDebugLog("Google TTS initialization failed (status=$status)")
                }
            }, GOOGLE_TTS_ENGINE)
        } catch (e: Exception) {
            appendChatbotDebugLog("Google TTS not available: ${e.message}")
        }
    }

    private fun initTts(context: Context) {
        tts = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                // Log the default engine being used
                val defaultEngine = tts?.defaultEngine
                appendChatbotDebugLog("Default TTS engine: $defaultEngine")

                // Try Korean first, fallback to default if not available
                var result = tts?.setLanguage(Locale.KOREAN)
                if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                    isKoreanTtsAvailable = true
                    appendChatbotDebugLog("Korean TTS available (result=$result)")
                } else {
                    isKoreanTtsAvailable = false
                    appendChatbotDebugLog("Korean TTS not available (result=$result), trying default locale")
                    result = tts?.setLanguage(Locale.getDefault())
                }

                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                    appendChatbotDebugLog("TTS language not supported, trying US English")
                    result = tts?.setLanguage(Locale.US)
                }

                isTtsReady = result != TextToSpeech.LANG_MISSING_DATA &&
                             result != TextToSpeech.LANG_NOT_SUPPORTED

                // Log available voices for Korean
                try {
                    val voices = tts?.voices?.filter { it.locale.language == "ko" }
                    appendChatbotDebugLog("Available Korean voices: ${voices?.size ?: 0}")
                    voices?.take(5)?.forEach { voice ->
                        appendChatbotDebugLog("  - ${voice.name}")
                    }
                } catch (e: Exception) {
                    // Ignore voice listing errors
                }

                appendChatbotDebugLog("TTS initialized: ready=$isTtsReady, korean=$isKoreanTtsAvailable")

                // Add progress listener to track when speaking finishes
                tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                    override fun onStart(utteranceId: String?) {
                        appendChatbotDebugLog("TTS onStart: $utteranceId")
                        if (utteranceId == "chatbot_response") {
                            _uiState.update { state ->
                                state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                            }
                        }
                    }

                    override fun onDone(utteranceId: String?) {
                        appendChatbotDebugLog("TTS onDone: $utteranceId")
                        if (utteranceId == "chatbot_response") {
                            _uiState.update { state ->
                                state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
                            }
                        }
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onError(utteranceId: String?) {
                        appendChatbotDebugLog("TTS onError: $utteranceId")
                        if (utteranceId == "chatbot_response") {
                            _uiState.update { state ->
                                state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
                            }
                        }
                    }
                })
            } else {
                appendChatbotDebugLog("TTS initialization failed with status: $status")
            }
        }
    }

    private fun initSamsungTts(context: Context) {
        // Try each Samsung TTS engine until one works
        for (enginePackage in SAMSUNG_TTS_ENGINES) {
            if (isSamsungTtsReady) break  // Already found a working engine

            try {
                appendChatbotDebugLog("Trying Samsung TTS engine: $enginePackage")
                var tempTts: TextToSpeech? = null
                tempTts = TextToSpeech(context, { status ->
                    if (status == TextToSpeech.SUCCESS && tempTts != null) {
                        val result = tempTts?.setLanguage(Locale.KOREAN)
                        val isReady = result != TextToSpeech.LANG_MISSING_DATA &&
                                      result != TextToSpeech.LANG_NOT_SUPPORTED

                        if (isReady && !isSamsungTtsReady) {
                            samsungTts = tempTts
                            isSamsungTtsReady = true
                            activeSamsungEngine = enginePackage
                            appendChatbotDebugLog("Samsung TTS initialized with $enginePackage: ready=true, result=$result")

                            // Add progress listener
                            samsungTts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                                override fun onStart(utteranceId: String?) {
                                    if (utteranceId == "chatbot_response") {
                                        _uiState.update { state ->
                                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                                        }
                                    }
                                }

                                override fun onDone(utteranceId: String?) {
                                    if (utteranceId == "chatbot_response") {
                                        _uiState.update { state ->
                                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
                                        }
                                    }
                                }

                                @Deprecated("Deprecated in Java")
                                override fun onError(utteranceId: String?) {
                                    if (utteranceId == "chatbot_response") {
                                        _uiState.update { state ->
                                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
                                        }
                                    }
                                }
                            })
                        } else {
                            appendChatbotDebugLog("Samsung TTS $enginePackage: Korean not supported (result=$result)")
                            tempTts?.shutdown()
                        }
                    } else {
                        appendChatbotDebugLog("Samsung TTS $enginePackage: init failed (status=$status)")
                    }
                }, enginePackage)
            } catch (e: Exception) {
                appendChatbotDebugLog("Samsung TTS $enginePackage error: ${e.message}")
            }
        }

        if (!isSamsungTtsReady) {
            appendChatbotDebugLog("No Samsung TTS engine available with Korean support")
        }
    }

    fun speak(text: String) {
        if (text.isBlank()) return

        // Check if the text is a URL (MP3 or other audio URL)
        val trimmedText = text.trim()
        if (trimmedText.startsWith("http://") || trimmedText.startsWith("https://")) {
            // It's a URL - play as audio file
            playAudioUrl(trimmedText)
        } else {
            // It's text - use TTS
            if (isTtsReady) {
                stopMediaPlayer()
                tts?.stop()
                tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "zone_speech")
            }
        }
    }

    private fun playAudioUrl(url: String) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            try {
                // Stop any existing audio
                stopMediaPlayer()
                tts?.stop()

                mediaPlayer = MediaPlayer().apply {
                    setDataSource(url)
                    setOnPreparedListener { mp ->
                        mp.start()
                    }
                    setOnCompletionListener { mp ->
                        mp.release()
                        if (mediaPlayer == mp) {
                            mediaPlayer = null
                        }
                    }
                    setOnErrorListener { mp, what, extra ->
                        appendChatbotDebugLog("MediaPlayer error: what=$what, extra=$extra")
                        mp.release()
                        if (mediaPlayer == mp) {
                            mediaPlayer = null
                        }
                        true
                    }
                    prepareAsync()
                }
            } catch (e: Exception) {
                appendChatbotDebugLog("Failed to play audio URL: ${e.message}")
            }
        }
    }

    private fun stopMediaPlayer() {
        try {
            mediaPlayer?.let { mp ->
                if (mp.isPlaying) {
                    mp.stop()
                }
                mp.release()
            }
            mediaPlayer = null
        } catch (e: Exception) {
            // Ignore exceptions during cleanup
        }
    }

    fun stopSpeaking() {
        tts?.stop()
        stopMediaPlayer()
    }

    // Helper to truncate log to last N lines to prevent UI hang
    private fun truncateLog(log: String, maxLines: Int = 50): String {
        val lines = log.lines()
        return if (lines.size > maxLines) {
            lines.takeLast(maxLines).joinToString("\n")
        } else {
            log
        }
    }

    fun clearMqttLog() {
        _uiState.update { state ->
            state.copy(mqttState = state.mqttState.copy(debugLog = ""))
        }
    }

    fun clearHttpLog() {
        _uiState.update { state ->
            state.copy(httpState = state.httpState.copy(debugLog = ""))
        }
    }

    private fun appendHttpLog(message: String) {
        _uiState.update { state ->
            state.copy(
                httpState = state.httpState.copy(
                    debugLog = truncateLog(state.httpState.debugLog + message)
                )
            )
        }
    }

    private fun appendMapLog(message: String) {
        _uiState.update { state ->
            state.copy(
                mapDisplayData = state.mapDisplayData.copy(
                    debugLog = truncateLog(state.mapDisplayData.debugLog + message)
                )
            )
        }
    }

    fun clearMapLog() {
        _uiState.update { state ->
            state.copy(
                mapDisplayData = state.mapDisplayData.copy(debugLog = "")
            )
        }
    }

    fun toggleMapsList() {
        _uiState.update { state ->
            state.copy(
                mapDisplayData = state.mapDisplayData.copy(
                    showMapsList = !state.mapDisplayData.showMapsList
                )
            )
        }
    }

    fun toggleMapPointsList() {
        _uiState.update { state ->
            state.copy(
                mapDisplayData = state.mapDisplayData.copy(
                    showPointsList = !state.mapDisplayData.showPointsList
                )
            )
        }
    }

    fun getMapPoints() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            appendMapLog("\nFetching points from $ip...")

            _uiState.update { state ->
                state.copy(
                    mapDisplayData = state.mapDisplayData.copy(isLoadingPoints = true)
                )
            }

            val result = httpApiManager.getPositions(ip)
            result.fold(
                onSuccess = { json ->
                    val points = parsePointsFromJson(json)
                    _uiState.update { state ->
                        state.copy(
                            mapDisplayData = state.mapDisplayData.copy(
                                mapPoints = points,
                                isLoadingPoints = false,
                                showPointsList = true
                            )
                        )
                    }
                    appendMapLog("\nLoaded ${points.size} points.")
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            mapDisplayData = state.mapDisplayData.copy(isLoadingPoints = false)
                        )
                    }
                    appendMapLog("\nFailed to get points: ${e.message}")
                }
            )
        }
    }

    fun loadMapPoints() {
        val currentMap = _uiState.value.currentMapName
        if (currentMap.isEmpty()) {
            appendMapLog("\nNo map selected. Get map list first.")
            return
        }
        getMapPoints()
    }

    private fun observeMqttMessages() {
        viewModelScope.launch {
            mqttManager.messages.collect { message ->
                _uiState.update { state ->
                    state.copy(
                        mqttState = state.mqttState.copy(
                            debugLog = truncateLog(state.mqttState.debugLog + "\n" + message)
                        )
                    )
                }
            }
        }

        viewModelScope.launch {
            mqttManager.connectionState.collect { connected ->
                _uiState.update { state ->
                    state.copy(
                        mqttState = state.mqttState.copy(isConnected = connected)
                    )
                }
            }
        }

        // Collect help messages from docentbot/help topic
        viewModelScope.launch {
            mqttManager.helpMessages.collect { message ->
                _uiState.update { state ->
                    state.copy(
                        mqttState = state.mqttState.copy(
                            helpMessages = state.mqttState.helpMessages + "\n" + message
                        )
                    )
                }
            }
        }
    }

    // Publish debug message to MQTT docentbot/debug topic
    fun publishDebugToMqtt(message: String) {
        mqttManager.publishDebug(message)
    }

    fun showPasswordDialog() {
        _uiState.update { it.copy(showPasswordDialog = true, passwordError = false) }
    }

    fun hidePasswordDialog() {
        _uiState.update { it.copy(showPasswordDialog = false, passwordError = false) }
    }

    fun verifyPassword(password: String) {
        if (password == _uiState.value.adminPassword) {
            _uiState.update {
                it.copy(
                    currentMode = AppMode.DASHBOARD,
                    showPasswordDialog = false,
                    passwordError = false
                )
            }
        } else {
            _uiState.update { it.copy(passwordError = true) }
        }
    }

    fun requestAdminAccess() {
        if (_uiState.value.usePassword) {
            showPasswordDialog()
        } else {
            // Skip password, go directly to dashboard
            _uiState.update { it.copy(currentMode = AppMode.DASHBOARD) }
        }
    }

    fun switchToDocentMode() {
        _uiState.update { it.copy(currentMode = AppMode.DOCENT) }
    }

    fun connectMqtt(broker: String, port: Int) {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    mqttState = state.mqttState.copy(
                        broker = broker,
                        port = port,
                        debugLog = state.mqttState.debugLog + "\nConnecting to $broker:$port..."
                    )
                )
            }
            mqttManager.connect(broker, port)
        }
    }

    fun disconnectMqtt() {
        viewModelScope.launch {
            mqttManager.disconnect()
            _uiState.update { state ->
                state.copy(
                    mqttState = state.mqttState.copy(
                        debugLog = state.mqttState.debugLog + "\nDisconnected"
                    )
                )
            }
        }
    }

    fun getMqttStatus() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    mqttState = state.mqttState.copy(
                        debugLog = state.mqttState.debugLog + "\nRequesting AMR status via MQTT..."
                    )
                )
            }
            mqttManager.requestStatus()
        }
    }

    fun setHttpIp(ip: String) {
        _uiState.update { state ->
            state.copy(
                httpState = state.httpState.copy(ipAddress = ip)
            )
        }
    }

    fun saveHttpIp() {
        val ip = _uiState.value.httpState.ipAddress
        prefs.edit().putString("http_ip", ip).apply()
        _uiState.update { state ->
            state.copy(
                httpState = state.httpState.copy(
                    debugLog = state.httpState.debugLog + "\nIP address saved: $ip"
                )
            )
        }
    }

    private fun loadHttpIpFromStorage() {
        val savedIp = prefs.getString("http_ip", null)
        if (savedIp != null) {
            _uiState.update { state ->
                state.copy(
                    httpState = state.httpState.copy(ipAddress = savedIp)
                )
            }
        }
        // Also load saved map name and its zones
        val savedMapName = prefs.getString("current_map_name", null)
        if (!savedMapName.isNullOrBlank()) {
            _uiState.update { state ->
                state.copy(currentMapName = savedMapName)
            }
            loadZonesForMap(savedMapName)
        }
    }

    // Docent text management
    fun setDocentMessage(message: String) {
        _uiState.update { state ->
            state.copy(currentMessage = message)
        }
    }

    fun setDocentBanner(banner: String) {
        _uiState.update { state ->
            state.copy(bannerText = banner)
        }
    }

    fun setShowMessageBox(show: Boolean) {
        _uiState.update { state ->
            state.copy(showMessageBox = show)
        }
    }

    fun setShowBanner(show: Boolean) {
        _uiState.update { state ->
            state.copy(showBanner = show)
        }
    }

    fun setUsePassword(use: Boolean) {
        _uiState.update { state ->
            state.copy(usePassword = use)
        }
    }

    fun setAdminPassword(password: String) {
        _uiState.update { state ->
            state.copy(adminPassword = password)
        }
    }

    fun saveDocentText() {
        val state = _uiState.value
        prefs.edit()
            .putString("docent_message", state.currentMessage)
            .putString("docent_banner", state.bannerText)
            .putBoolean("docent_show_message_box", state.showMessageBox)
            .putBoolean("docent_show_banner", state.showBanner)
            .putBoolean("docent_use_password", state.usePassword)
            .putString("docent_admin_password", state.adminPassword)
            .apply()
    }

    private fun loadDocentTextFromStorage() {
        val savedMessage = prefs.getString("docent_message", null)
        val savedBanner = prefs.getString("docent_banner", null)
        val savedShowMessageBox = prefs.getBoolean("docent_show_message_box", false)
        val savedShowBanner = prefs.getBoolean("docent_show_banner", false)
        val savedUsePassword = prefs.getBoolean("docent_use_password", false)
        val savedAdminPassword = prefs.getString("docent_admin_password", "q1")
        _uiState.update { state ->
            state.copy(
                currentMessage = savedMessage ?: state.currentMessage,
                bannerText = savedBanner ?: state.bannerText,
                showMessageBox = savedShowMessageBox,
                showBanner = savedShowBanner,
                usePassword = savedUsePassword,
                adminPassword = savedAdminPassword ?: "q1"
            )
        }
    }

    fun getHttpStatus() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(
                    httpState = state.httpState.copy(
                        isLoading = true,
                        debugLog = state.httpState.debugLog + "\nFetching status from ${state.httpState.ipAddress}..."
                    )
                )
            }

            val result = httpApiManager.getStatus(_uiState.value.httpState.ipAddress)
            _uiState.update { state ->
                state.copy(
                    httpState = state.httpState.copy(
                        isLoading = false,
                        statusData = result.getOrNull() ?: "",
                        debugLog = state.httpState.debugLog + "\n" + (result.getOrNull() ?: result.exceptionOrNull()?.message ?: "Unknown error")
                    )
                )
            }
        }
    }

    // Jog commands
    fun sendJogCommand(command: String, speed: Float, distanceCm: Float, rotationDeg: Float) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            val distanceM = distanceCm / 100f
            val linearDurationMs = ((distanceM / speed) * 1000).toLong()

            // Calculate rotation duration: angle(deg) / angular_velocity(deg/s)
            // Note: REEMAN API uses degrees/s for vth, not rad/s
            val angularVelocityDegPerSec = speed * 100  // Scale speed to reasonable deg/s (0.3 m/s -> 30 deg/s)
            val rotationDurationMs = ((rotationDeg / angularVelocityDegPerSec) * 1000).toLong()

            val isRotation = command == "cw" || command == "ccw"
            val durationMs = if (isRotation) rotationDurationMs else linearDurationMs

            _uiState.update { state ->
                state.copy(
                    httpState = state.httpState.copy(
                        debugLog = state.httpState.debugLog +
                            if (isRotation) "\nJog $command: vth=${angularVelocityDegPerSec}deg/s, angle=${rotationDeg}°, duration=${durationMs}ms"
                            else "\nJog $command: vx=${speed}m/s, dist=${distanceCm}cm, duration=${durationMs}ms"
                    )
                )
            }

            val result = when (command) {
                "forward" -> {
                    val startResult = httpApiManager.sendSpeed(ip, speed.toDouble(), 0.0)
                    _uiState.update { state ->
                        state.copy(httpState = state.httpState.copy(
                            debugLog = state.httpState.debugLog + "\nSent vx=${speed}, waiting ${linearDurationMs}ms..."
                        ))
                    }
                    kotlinx.coroutines.delay(linearDurationMs)
                    httpApiManager.stopMovement(ip)
                }
                "backward" -> {
                    httpApiManager.sendSpeed(ip, -speed.toDouble(), 0.0)
                    _uiState.update { state ->
                        state.copy(httpState = state.httpState.copy(
                            debugLog = state.httpState.debugLog + "\nSent vx=${-speed}, waiting ${linearDurationMs}ms..."
                        ))
                    }
                    kotlinx.coroutines.delay(linearDurationMs)
                    httpApiManager.stopMovement(ip)
                }
                "cw" -> {
                    httpApiManager.sendSpeed(ip, 0.0, -angularVelocityDegPerSec.toDouble())
                    _uiState.update { state ->
                        state.copy(httpState = state.httpState.copy(
                            debugLog = state.httpState.debugLog + "\nSent vth=${-angularVelocityDegPerSec}deg/s, waiting ${rotationDurationMs}ms..."
                        ))
                    }
                    kotlinx.coroutines.delay(rotationDurationMs)
                    httpApiManager.stopMovement(ip)
                }
                "ccw" -> {
                    httpApiManager.sendSpeed(ip, 0.0, angularVelocityDegPerSec.toDouble())
                    _uiState.update { state ->
                        state.copy(httpState = state.httpState.copy(
                            debugLog = state.httpState.debugLog + "\nSent vth=${angularVelocityDegPerSec}deg/s, waiting ${rotationDurationMs}ms..."
                        ))
                    }
                    kotlinx.coroutines.delay(rotationDurationMs)
                    httpApiManager.stopMovement(ip)
                }
                "stop" -> httpApiManager.stopMovement(ip)
                else -> httpApiManager.stopMovement(ip)
            }

            _uiState.update { state ->
                state.copy(
                    httpState = state.httpState.copy(
                        debugLog = state.httpState.debugLog + "\nJog $command completed: ${result.getOrNull() ?: result.exceptionOrNull()?.message}"
                    )
                )
            }
        }
    }

    // Map functions
    fun getMapList() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            // Get current map
            val currentMapResult = httpApiManager.getCurrentMap(ip)
            var currentName = ""
            currentMapResult.getOrNull()?.let { json ->
                try {
                    val obj = gson.fromJson(json, JsonObject::class.java)
                    currentName = obj.get("name")?.asString ?: ""
                } catch (e: Exception) {
                    // ignore parse error
                }
            }

            // Get map list
            val mapListResult = httpApiManager.getMapList(ip)
            val maps = mutableListOf<MapInfo>()
            var rawResponse = ""

            mapListResult.getOrNull()?.let { json ->
                rawResponse = json
                try {
                    // The API returns {"maps": [...]} format
                    val obj = gson.fromJson(json, JsonObject::class.java)
                    val mapsArray = obj.getAsJsonArray("maps")
                    if (mapsArray != null) {
                        for (i in 0 until mapsArray.size()) {
                            val element = mapsArray.get(i)
                            if (element.isJsonObject) {
                                val mapObj = element.asJsonObject
                                val name = if (mapObj.has("name") && !mapObj.get("name").isJsonNull)
                                    mapObj.get("name").asString else ""
                                val alias = if (mapObj.has("alias") && !mapObj.get("alias").isJsonNull)
                                    mapObj.get("alias").asString else ""
                                if (name.isNotEmpty()) {
                                    maps.add(MapInfo(name, alias))
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    // Fallback: try as plain array
                    try {
                        val array = gson.fromJson(json, JsonArray::class.java)
                        for (i in 0 until array.size()) {
                            val element = array.get(i)
                            if (element.isJsonObject) {
                                val mapObj = element.asJsonObject
                                val name = if (mapObj.has("name") && !mapObj.get("name").isJsonNull)
                                    mapObj.get("name").asString else ""
                                val alias = if (mapObj.has("alias") && !mapObj.get("alias").isJsonNull)
                                    mapObj.get("alias").asString else ""
                                if (name.isNotEmpty()) {
                                    maps.add(MapInfo(name, alias))
                                }
                            } else if (element.isJsonPrimitive) {
                                val name = element.asString
                                if (name.isNotEmpty()) {
                                    maps.add(MapInfo(name, ""))
                                }
                            }
                        }
                    } catch (e2: Exception) {
                        // ignore
                    }
                }
            }

            // Truncate raw response for logging (first 500 chars)
            val truncatedRaw = if (rawResponse.length > 500) rawResponse.take(500) + "..." else rawResponse
            _uiState.update { state ->
                state.copy(
                    mapList = maps,
                    currentMapName = currentName,
                    mapDisplayData = state.mapDisplayData.copy(
                        debugLog = truncateLog(state.mapDisplayData.debugLog + "\nMap list raw: $truncatedRaw\nLoaded ${maps.size} maps. Current: $currentName")
                    )
                )
            }
        }
    }

    fun applyMap(mapName: String) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            appendMapLog("\nApplying map: $mapName...")

            val result = httpApiManager.applyMap(ip, mapName)

            _uiState.update { state ->
                state.copy(
                    currentMapName = if (result.isSuccess) mapName else state.currentMapName
                )
            }
            appendMapLog("\nApply map result: ${result.getOrNull() ?: result.exceptionOrNull()?.message}")

            // Refresh map list and load map image after applying
            if (result.isSuccess) {
                getMapList()
                loadMapImage()
                // Save current map name and load zones for this map
                prefs.edit().putString("current_map_name", mapName).apply()
                loadZonesForMap(mapName)
            }
        }
    }

    fun renameMap(mapName: String, newAlias: String) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            appendMapLog("\nRenaming map $mapName to '$newAlias'...")

            val result = httpApiManager.renameMap(ip, mapName, newAlias)
            appendMapLog("\nRename result: ${result.getOrNull() ?: result.exceptionOrNull()?.message}")

            // Refresh map list after renaming
            if (result.isSuccess) {
                getMapList()
            }
        }
    }

    fun deleteMap(mapName: String) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            appendMapLog("\nDeleting map: $mapName...")

            val result = httpApiManager.deleteMap(ip, mapName)
            appendMapLog("\nDelete result: ${result.getOrNull() ?: result.exceptionOrNull()?.message}")

            // Refresh map list after deleting
            if (result.isSuccess) {
                getMapList()
            }
        }
    }

    fun loadMapImage() {
        val currentMap = _uiState.value.currentMapName
        if (currentMap.isEmpty()) {
            appendMapLog("\nNo map selected. Get map list first.")
            return
        }
        exportMapImage(currentMap)
    }

    fun exportMapImage(mapName: String) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            _uiState.update { state ->
                state.copy(
                    mapDisplayData = state.mapDisplayData.copy(isLoading = true)
                )
            }
            appendMapLog("\nLoading map: $mapName...")

            try {
                // Use /reeman/map to get BOTH metadata AND image from the same source
                // This ensures coordinate consistency (unlike export_map which is a saved file)
                val mapDataResult = httpApiManager.getMapData(ip)
                mapDataResult.fold(
                    onSuccess = { json ->
                        try {
                            val obj = gson.fromJson(json, JsonObject::class.java)
                            val mapWidth = obj.get("width")?.asInt ?: 0
                            val mapHeight = obj.get("height")?.asInt ?: 0
                            val resolution = obj.get("resolution")?.asDouble ?: 0.05
                            val originX = obj.get("origin_x")?.asDouble ?: 0.0
                            val originY = obj.get("origin_y")?.asDouble ?: 0.0
                            val imageUrl = obj.get("image_url")?.asString ?: ""

                            appendMapLog("\nMap metadata: ${mapWidth}x${mapHeight}, res=$resolution")
                            appendMapLog("\nOrigin: ($originX, $originY)")

                            // Decode base64 image from data URL (same as Navi tab)
                            var mapBytes: ByteArray? = null
                            if (imageUrl.startsWith("data:image/png;base64,")) {
                                val base64Data = imageUrl.substring("data:image/png;base64,".length)
                                mapBytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                                appendMapLog("\nMap image from /reeman/map: ${mapBytes.size} bytes")
                            } else if (imageUrl.startsWith("data:image/jpeg;base64,")) {
                                val base64Data = imageUrl.substring("data:image/jpeg;base64,".length)
                                mapBytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                                appendMapLog("\nMap image from /reeman/map: ${mapBytes.size} bytes")
                            } else {
                                // Fallback to export_map if no image_url in /reeman/map response
                                appendMapLog("\nNo image_url in /reeman/map, falling back to export_map...")
                                val exportResult = httpApiManager.exportMap(ip, mapName)
                                exportResult.getOrNull()?.let { bytes ->
                                    mapBytes = bytes
                                    appendMapLog("\nMap exported: ${bytes.size} bytes")
                                }
                            }

                            _uiState.update { state ->
                                state.copy(
                                    mapDisplayData = state.mapDisplayData.copy(
                                        imageBytes = mapBytes,
                                        width = mapWidth,
                                        height = mapHeight,
                                        resolution = resolution,
                                        originX = originX,
                                        originY = originY,
                                        isLoading = false
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            appendMapLog("\nFailed to parse map data: ${e.message}")
                            _uiState.update { state ->
                                state.copy(
                                    mapDisplayData = state.mapDisplayData.copy(isLoading = false)
                                )
                            }
                        }
                    },
                    onFailure = { e ->
                        appendMapLog("\nFailed to get map data: ${e.message}")
                        _uiState.update { state ->
                            state.copy(
                                mapDisplayData = state.mapDisplayData.copy(isLoading = false)
                            )
                        }
                    }
                )
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        mapDisplayData = state.mapDisplayData.copy(isLoading = false)
                    )
                }
                appendMapLog("\nMap load error: ${e.message}")
            }
        }
    }

    // Scan functions
    fun startScanning() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            // Clear previous map and start fresh
            _uiState.update { state ->
                state.copy(
                    scanState = state.scanState.copy(
                        scanMapBytes = null,
                        debugLog = state.scanState.debugLog + "\n[${java.text.SimpleDateFormat("HH:mm:ss").format(java.util.Date())}] Starting mapping mode on $ip..."
                    )
                )
            }

            // Set mode to mapping (mode=1)
            val result = httpApiManager.setMode(ip, 1)

            result.fold(
                onSuccess = { response ->
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                isScanning = true,
                                debugLog = state.scanState.debugLog + "\nMode set response: $response\nMapping mode started. Push the robot to scan."
                            )
                        )
                    }
                    // Check current mode
                    val modeResult = httpApiManager.getMode(ip)
                    modeResult.getOrNull()?.let { modeJson ->
                        _uiState.update { state ->
                            state.copy(
                                scanState = state.scanState.copy(
                                    debugLog = state.scanState.debugLog + "\nCurrent mode: $modeJson"
                                )
                            )
                        }
                    }
                    // Start periodic map refresh
                    startMapRefresh()
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                debugLog = state.scanState.debugLog + "\nFailed to start mapping: ${e.message}"
                            )
                        )
                    }
                }
            )
        }
    }

    fun stopScanning() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            _uiState.update { state ->
                state.copy(
                    scanState = state.scanState.copy(
                        debugLog = state.scanState.debugLog + "\nStopping mapping mode..."
                    )
                )
            }

            // Stop periodic map refresh
            stopMapRefresh()

            // Set mode to navigation (mode=2)
            val result = httpApiManager.setMode(ip, 2)

            result.fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                isScanning = false,
                                debugLog = state.scanState.debugLog + "\nMapping mode stopped."
                            )
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                isScanning = false,
                                debugLog = state.scanState.debugLog + "\nFailed to stop mapping: ${e.message}"
                            )
                        )
                    }
                }
            )
        }
    }

    private fun startMapRefresh() {
        scanRefreshJob?.cancel()
        scanRefreshJob = viewModelScope.launch {
            while (true) {
                refreshScanMap()
                delay(2000) // Refresh every 2 seconds
            }
        }
    }

    private fun stopMapRefresh() {
        scanRefreshJob?.cancel()
        scanRefreshJob = null
    }

    private suspend fun refreshScanMap() {
        val ip = _uiState.value.httpState.ipAddress

        // Get the map image (no debug logging to avoid sluggishness)
        val result = httpApiManager.getRealtimeMap(ip)
        result.fold(
            onSuccess = { bytes ->
                _uiState.update { state ->
                    state.copy(
                        scanState = state.scanState.copy(
                            scanMapBytes = bytes,
                            isLoadingMap = false
                        )
                    )
                }
            },
            onFailure = { e ->
                // Only log errors, not every refresh
                _uiState.update { state ->
                    state.copy(
                        scanState = state.scanState.copy(
                            isLoadingMap = false
                        )
                    )
                }
            }
        )
    }

    fun savePoint(pointName: String, isCharging: Boolean) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            _uiState.update { state ->
                state.copy(
                    scanState = state.scanState.copy(
                        debugLog = state.scanState.debugLog + "\nSaving point '$pointName'..."
                    )
                )
            }

            // Get current pose first
            val poseResult = httpApiManager.getPose(ip)

            poseResult.fold(
                onSuccess = { poseJson ->
                    try {
                        val poseObj = gson.fromJson(poseJson, JsonObject::class.java)
                        val x = poseObj.get("x")?.asDouble ?: 0.0
                        val y = poseObj.get("y")?.asDouble ?: 0.0
                        val theta = poseObj.get("theta")?.asDouble ?: 0.0

                        val pointType = if (isCharging) "charge" else "delivery"
                        val saveResult = httpApiManager.savePoint(ip, pointName, pointType, x, y, theta)

                        saveResult.fold(
                            onSuccess = {
                                _uiState.update { state ->
                                    state.copy(
                                        scanState = state.scanState.copy(
                                            debugLog = state.scanState.debugLog + "\nPoint '$pointName' saved at ($x, $y, $theta)"
                                        )
                                    )
                                }
                            },
                            onFailure = { e ->
                                _uiState.update { state ->
                                    state.copy(
                                        scanState = state.scanState.copy(
                                            debugLog = state.scanState.debugLog + "\nFailed to save point: ${e.message}"
                                        )
                                    )
                                }
                            }
                        )
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(
                                scanState = state.scanState.copy(
                                    debugLog = state.scanState.debugLog + "\nFailed to parse pose: ${e.message}"
                                )
                            )
                        }
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                debugLog = state.scanState.debugLog + "\nFailed to get pose: ${e.message}"
                            )
                        )
                    }
                }
            )
        }
    }

    fun saveScannedMap(alias: String) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            _uiState.update { state ->
                state.copy(
                    scanState = state.scanState.copy(
                        debugLog = state.scanState.debugLog + "\nSaving map..."
                    )
                )
            }

            // Save the map first
            val saveResult = httpApiManager.saveMap(ip)

            saveResult.fold(
                onSuccess = {
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                debugLog = state.scanState.debugLog + "\nMap saved successfully."
                            )
                        )
                    }

                    // If alias is provided, rename the map
                    if (alias.isNotBlank()) {
                        // Get the current map name first
                        val currentMapResult = httpApiManager.getCurrentMap(ip)
                        currentMapResult.getOrNull()?.let { json ->
                            try {
                                val obj = gson.fromJson(json, JsonObject::class.java)
                                val mapName = obj.get("name")?.asString ?: ""
                                if (mapName.isNotEmpty()) {
                                    val renameResult = httpApiManager.renameMap(ip, mapName, alias)
                                    renameResult.fold(
                                        onSuccess = {
                                            _uiState.update { state ->
                                                state.copy(
                                                    scanState = state.scanState.copy(
                                                        debugLog = state.scanState.debugLog + "\nMap renamed to '$alias'."
                                                    )
                                                )
                                            }
                                        },
                                        onFailure = { e ->
                                            _uiState.update { state ->
                                                state.copy(
                                                    scanState = state.scanState.copy(
                                                        debugLog = state.scanState.debugLog + "\nFailed to rename map: ${e.message}"
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                            } catch (e: Exception) {
                                _uiState.update { state ->
                                    state.copy(
                                        scanState = state.scanState.copy(
                                            debugLog = state.scanState.debugLog + "\nFailed to get current map for renaming: ${e.message}"
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Switch back to navigation mode
                    httpApiManager.setMode(ip, 2)
                    stopMapRefresh()

                    // Fetch saved positions and show the list
                    fetchPositions()

                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                isScanning = false,
                                showPointsList = true,
                                debugLog = state.scanState.debugLog + "\nSwitched to navigation mode."
                            )
                        )
                    }

                    // Refresh map list
                    getMapList()
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                debugLog = state.scanState.debugLog + "\nFailed to save map: ${e.message}"
                            )
                        )
                    }
                }
            )
        }
    }

    fun fetchPositions() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            val result = httpApiManager.getPositions(ip)

            result.fold(
                onSuccess = { json ->
                    val points = mutableListOf<PointInfo>()
                    try {
                        val obj = gson.fromJson(json, JsonObject::class.java)
                        val waypoints = obj.getAsJsonArray("waypoints")
                        if (waypoints != null) {
                            for (i in 0 until waypoints.size()) {
                                val wp = waypoints.get(i).asJsonObject
                                val name = wp.get("name")?.asString ?: ""
                                val type = wp.get("type")?.asString ?: ""
                                val pose = wp.getAsJsonObject("pose")
                                val x = pose?.get("x")?.asDouble ?: 0.0
                                val y = pose?.get("y")?.asDouble ?: 0.0
                                val theta = pose?.get("theta")?.asDouble ?: 0.0
                                if (name.isNotEmpty()) {
                                    points.add(PointInfo(name, type, x, y, theta))
                                }
                            }
                        }
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(
                                scanState = state.scanState.copy(
                                    debugLog = state.scanState.debugLog + "\nFailed to parse positions: ${e.message}"
                                )
                            )
                        }
                    }

                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                savedPoints = points,
                                debugLog = state.scanState.debugLog + "\nLoaded ${points.size} points."
                            )
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            scanState = state.scanState.copy(
                                debugLog = state.scanState.debugLog + "\nFailed to fetch positions: ${e.message}"
                            )
                        )
                    }
                }
            )
        }
    }

    fun togglePointsList() {
        _uiState.update { state ->
            state.copy(
                scanState = state.scanState.copy(
                    showPointsList = !state.scanState.showPointsList
                )
            )
        }
    }

    // ==================== Move Tab Functions ====================

    private fun appendMoveDebugLog(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        _uiState.update { state ->
            state.copy(
                moveState = state.moveState.copy(
                    debugLog = state.moveState.debugLog + "\n[$timestamp] $message"
                )
            )
        }
    }

    fun loadMoveMapAndPoints() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            // Set loading states
            _uiState.update { state ->
                state.copy(
                    moveState = state.moveState.copy(
                        isLoadingMap = true,
                        isLoadingPoints = true
                    )
                )
            }
            appendMoveDebugLog("Loading map and points from $ip...")

            // Get current map name first
            val currentMapResult = httpApiManager.getCurrentMap(ip)
            var currentMapName = ""
            currentMapResult.getOrNull()?.let { json ->
                try {
                    val obj = gson.fromJson(json, JsonObject::class.java)
                    currentMapName = obj.get("name")?.asString ?: ""
                    appendMoveDebugLog("Current map: $currentMapName")
                } catch (e: Exception) {
                    appendMoveDebugLog("Failed to parse current map: ${e.message}")
                }
            }

            // Load map data with metadata (resolution, origin) using /reeman/map
            val mapDataResult = httpApiManager.getMapData(ip)
            mapDataResult.fold(
                onSuccess = { json ->
                    try {
                        val obj = gson.fromJson(json, JsonObject::class.java)
                        val width = obj.get("width")?.asInt ?: 0
                        val height = obj.get("height")?.asInt ?: 0
                        val resolution = obj.get("resolution")?.asDouble ?: 0.05
                        val originX = obj.get("origin_x")?.asDouble ?: 0.0
                        val originY = obj.get("origin_y")?.asDouble ?: 0.0
                        val imageUrl = obj.get("image_url")?.asString ?: ""

                        appendMoveDebugLog("Map metadata: ${width}x${height}, res=$resolution, origin=($originX, $originY)")

                        // Decode base64 image from data URL
                        var mapBytes: ByteArray? = null
                        if (imageUrl.startsWith("data:image/png;base64,")) {
                            val base64Data = imageUrl.substring("data:image/png;base64,".length)
                            mapBytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                            appendMoveDebugLog("Map image decoded: ${mapBytes.size} bytes")
                        } else {
                            appendMoveDebugLog("Invalid or missing image_url in map data")
                        }

                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(
                                    mapBytes = mapBytes,
                                    mapWidth = width,
                                    mapHeight = height,
                                    resolution = resolution,
                                    originX = originX,
                                    originY = originY,
                                    isLoadingMap = false
                                )
                            )
                        }
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(isLoadingMap = false)
                            )
                        }
                        appendMoveDebugLog("Failed to parse map data: ${e.message}")
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            moveState = state.moveState.copy(isLoadingMap = false)
                        )
                    }
                    appendMoveDebugLog("Failed to load map data: ${e.message}")
                }
            )

            // Load points
            val pointsResult = httpApiManager.getPositions(ip)
            pointsResult.fold(
                onSuccess = { json ->
                    val points = mutableListOf<PointInfo>()
                    try {
                        val obj = gson.fromJson(json, JsonObject::class.java)
                        val waypoints = obj.getAsJsonArray("waypoints")
                        if (waypoints != null) {
                            for (i in 0 until waypoints.size()) {
                                val wp = waypoints.get(i).asJsonObject
                                val name = wp.get("name")?.asString ?: ""
                                val type = wp.get("type")?.asString ?: ""
                                val pose = wp.getAsJsonObject("pose")
                                val x = pose?.get("x")?.asDouble ?: 0.0
                                val y = pose?.get("y")?.asDouble ?: 0.0
                                val theta = pose?.get("theta")?.asDouble ?: 0.0
                                if (name.isNotEmpty()) {
                                    points.add(PointInfo(name, type, x, y, theta))
                                }
                            }
                        }
                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(
                                    points = points,
                                    isLoadingPoints = false
                                )
                            )
                        }
                        appendMoveDebugLog("Loaded ${points.size} points")
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(isLoadingPoints = false)
                            )
                        }
                        appendMoveDebugLog("Failed to parse points: ${e.message}")
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            moveState = state.moveState.copy(isLoadingPoints = false)
                        )
                    }
                    appendMoveDebugLog("Failed to load points: ${e.message}")
                }
            )
        }
    }

    fun selectMovePoint(point: PointInfo?) {
        _uiState.update { state ->
            state.copy(
                moveState = state.moveState.copy(selectedPoint = point)
            )
        }
        if (point != null) {
            appendMoveDebugLog("Selected: ${point.name} (${point.type})")
        }
    }

    fun navigateToSelectedPoint() {
        val selectedPoint = _uiState.value.moveState.selectedPoint ?: return
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            _uiState.update { state ->
                state.copy(
                    moveState = state.moveState.copy(isNavigating = true)
                )
            }

            // Check if it's a charging point
            if (selectedPoint.type == "charge") {
                appendMoveDebugLog("Navigating to charging dock: ${selectedPoint.name}...")
                val result = httpApiManager.chargeAtPoint(ip, selectedPoint.name, 2)
                result.fold(
                    onSuccess = { response ->
                        appendMoveDebugLog("Charge command sent: $response")
                    },
                    onFailure = { e ->
                        appendMoveDebugLog("Charge command failed: ${e.message}")
                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(isNavigating = false)
                            )
                        }
                    }
                )
            } else {
                appendMoveDebugLog("Navigating to: ${selectedPoint.name}...")
                val result = httpApiManager.navigateToPointByName(ip, selectedPoint.name)
                result.fold(
                    onSuccess = { response ->
                        appendMoveDebugLog("Navigation started: $response")
                    },
                    onFailure = { e ->
                        appendMoveDebugLog("Navigation failed: ${e.message}")
                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(isNavigating = false)
                            )
                        }
                    }
                )
            }
        }
    }

    fun cancelMoveNavigation() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            appendMoveDebugLog("Canceling navigation...")

            val result = httpApiManager.cancelNavigation(ip)
            result.fold(
                onSuccess = { response ->
                    appendMoveDebugLog("Navigation cancelled: $response")
                    _uiState.update { state ->
                        state.copy(
                            moveState = state.moveState.copy(isNavigating = false)
                        )
                    }
                },
                onFailure = { e ->
                    appendMoveDebugLog("Cancel failed: ${e.message}")
                }
            )
        }
    }

    fun refreshMoveNavStatus() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            val result = httpApiManager.getNavStatus(ip)
            result.fold(
                onSuccess = { response ->
                    appendMoveDebugLog("Nav status: $response")
                    // Parse response to check if navigation is complete
                    try {
                        val obj = gson.fromJson(response, JsonObject::class.java)
                        val res = obj.get("res")?.asInt ?: 0
                        // res=3 with reason=0 means navigation successful
                        // res=4 means manual cancellation
                        if (res == 3 || res == 4) {
                            _uiState.update { state ->
                                state.copy(
                                    moveState = state.moveState.copy(isNavigating = false)
                                )
                            }
                        }
                    } catch (e: Exception) {
                        // ignore parse errors
                    }
                },
                onFailure = { e ->
                    appendMoveDebugLog("Nav status error: ${e.message}")
                }
            )
        }
    }

    fun clearMoveDebugLog() {
        _uiState.update { state ->
            state.copy(
                moveState = state.moveState.copy(debugLog = "")
            )
        }
    }

    fun saveMovePoint(pointName: String, isCharging: Boolean) {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            appendMoveDebugLog("Saving point '$pointName'...")

            // Get current pose first
            val poseResult = httpApiManager.getPose(ip)

            poseResult.fold(
                onSuccess = { poseJson ->
                    try {
                        val poseObj = gson.fromJson(poseJson, JsonObject::class.java)
                        val x = poseObj.get("x")?.asDouble ?: 0.0
                        val y = poseObj.get("y")?.asDouble ?: 0.0
                        val theta = poseObj.get("theta")?.asDouble ?: 0.0

                        val pointType = if (isCharging) "charge" else "delivery"
                        appendMoveDebugLog("Pose: ($x, $y, $theta) Type: $pointType")

                        val saveResult = httpApiManager.savePoint(ip, pointName, pointType, x, y, theta)

                        saveResult.fold(
                            onSuccess = { response ->
                                appendMoveDebugLog("Point '$pointName' saved successfully: $response")
                                // Refresh points list
                                refreshMovePoints()
                            },
                            onFailure = { e ->
                                appendMoveDebugLog("Failed to save point: ${e.message}")
                            }
                        )
                    } catch (e: Exception) {
                        appendMoveDebugLog("Failed to parse pose: ${e.message}")
                    }
                },
                onFailure = { e ->
                    appendMoveDebugLog("Failed to get pose: ${e.message}")
                }
            )
        }
    }

    fun refreshMovePoints() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            _uiState.update { state ->
                state.copy(
                    moveState = state.moveState.copy(isLoadingPoints = true)
                )
            }
            appendMoveDebugLog("Refreshing points...")

            val pointsResult = httpApiManager.getPositions(ip)
            pointsResult.fold(
                onSuccess = { json ->
                    val points = mutableListOf<PointInfo>()
                    try {
                        val obj = gson.fromJson(json, JsonObject::class.java)
                        val waypoints = obj.getAsJsonArray("waypoints")
                        if (waypoints != null) {
                            for (i in 0 until waypoints.size()) {
                                val wp = waypoints.get(i).asJsonObject
                                val name = wp.get("name")?.asString ?: ""
                                val type = wp.get("type")?.asString ?: ""
                                val pose = wp.getAsJsonObject("pose")
                                val x = pose?.get("x")?.asDouble ?: 0.0
                                val y = pose?.get("y")?.asDouble ?: 0.0
                                val theta = pose?.get("theta")?.asDouble ?: 0.0
                                if (name.isNotEmpty()) {
                                    points.add(PointInfo(name, type, x, y, theta))
                                }
                            }
                        }
                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(
                                    points = points,
                                    isLoadingPoints = false
                                )
                            )
                        }
                        appendMoveDebugLog("Loaded ${points.size} points")
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(
                                moveState = state.moveState.copy(isLoadingPoints = false)
                            )
                        }
                        appendMoveDebugLog("Failed to parse points: ${e.message}")
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            moveState = state.moveState.copy(isLoadingPoints = false)
                        )
                    }
                    appendMoveDebugLog("Failed to load points: ${e.message}")
                }
            )
        }
    }

    fun startPoseTracking() {
        if (poseTrackingJob?.isActive == true) return

        _uiState.update { state ->
            state.copy(
                moveState = state.moveState.copy(isTrackingPose = true)
            )
        }
        appendMoveDebugLog("Started pose tracking")

        poseTrackingJob = viewModelScope.launch {
            while (true) {
                fetchCurrentPose()
                delay(500) // Update every 500ms
            }
        }
    }

    fun stopPoseTracking() {
        poseTrackingJob?.cancel()
        poseTrackingJob = null
        _uiState.update { state ->
            state.copy(
                moveState = state.moveState.copy(isTrackingPose = false)
            )
        }
        appendMoveDebugLog("Stopped pose tracking")
    }

    private var poseLogCounter = 0

    private suspend fun fetchCurrentPose() {
        val ip = _uiState.value.httpState.ipAddress
        val result = httpApiManager.getPose(ip)
        result.fold(
            onSuccess = { json ->
                try {
                    val obj = gson.fromJson(json, JsonObject::class.java)
                    val x = obj.get("x")?.asDouble ?: 0.0
                    val y = obj.get("y")?.asDouble ?: 0.0
                    val theta = obj.get("theta")?.asDouble ?: 0.0
                    _uiState.update { state ->
                        state.copy(
                            moveState = state.moveState.copy(
                                currentX = x,
                                currentY = y,
                                currentTheta = theta
                            )
                        )
                    }
                    // Log every 10th update to avoid spam
                    poseLogCounter++
                    if (poseLogCounter % 10 == 0) {
                        val moveState = _uiState.value.moveState
                        val pixelX = (x - moveState.originX) / moveState.resolution
                        val pixelY = moveState.mapHeight - (y - moveState.originY) / moveState.resolution
                        appendMoveDebugLog("Pose: world=(${"%.2f".format(x)}, ${"%.2f".format(y)}), pixel=(${"%.0f".format(pixelX)}, ${"%.0f".format(pixelY)}), θ=${"%.2f".format(theta)}")
                    }
                } catch (e: Exception) {
                    appendMoveDebugLog("Pose parse error: ${e.message}")
                }
            },
            onFailure = { e ->
                appendMoveDebugLog("Pose fetch error: ${e.message}")
            }
        )
    }

    // ==================== Redline (Virtual Wall) Management ====================

    fun loadRedlineMapAndPoints() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            _uiState.update { state ->
                state.copy(
                    redlineState = state.redlineState.copy(
                        isLoadingMap = true,
                        isLoadingPoints = true
                    )
                )
            }
            appendRedlineDebugLog("Loading map and points...")

            // Load map image
            val mapResult = httpApiManager.getRealtimeMap(ip)
            mapResult.fold(
                onSuccess = { bytes ->
                    // Parse map metadata
                    val mapDataResult = httpApiManager.getMapData(ip)
                    var resolution = 0.05
                    var originX = 0.0
                    var originY = 0.0
                    var width = 0
                    var height = 0

                    mapDataResult.fold(
                        onSuccess = { json ->
                            try {
                                val obj = gson.fromJson(json, JsonObject::class.java)
                                resolution = obj.get("resolution")?.asDouble ?: 0.05
                                originX = obj.get("origin_x")?.asDouble ?: 0.0
                                originY = obj.get("origin_y")?.asDouble ?: 0.0
                                width = obj.get("width")?.asInt ?: 0
                                height = obj.get("height")?.asInt ?: 0
                                appendRedlineDebugLog("Map: ${width}x${height}, res=$resolution")
                            } catch (e: Exception) {
                                appendRedlineDebugLog("Map parse error: ${e.message}")
                            }
                        },
                        onFailure = { e ->
                            appendRedlineDebugLog("Map metadata error: ${e.message}")
                        }
                    )

                    _uiState.update { state ->
                        state.copy(
                            redlineState = state.redlineState.copy(
                                mapBytes = bytes,
                                mapWidth = width,
                                mapHeight = height,
                                resolution = resolution,
                                originX = originX,
                                originY = originY,
                                isLoadingMap = false
                            )
                        )
                    }
                    appendRedlineDebugLog("Map loaded: ${bytes.size} bytes")
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            redlineState = state.redlineState.copy(isLoadingMap = false)
                        )
                    }
                    appendRedlineDebugLog("Map load error: ${e.message}")
                }
            )

            // Load points
            val posResult = httpApiManager.getPositions(ip)
            posResult.fold(
                onSuccess = { json ->
                    try {
                        val obj = gson.fromJson(json, JsonObject::class.java)
                        val positionsArray = obj.getAsJsonArray("positions") ?: JsonArray()
                        val points = positionsArray.mapNotNull { elem ->
                            val posObj = elem.asJsonObject
                            val name = posObj.get("name")?.asString ?: return@mapNotNull null
                            val type = posObj.get("type")?.asString ?: "normal"
                            val pose = posObj.getAsJsonObject("pose") ?: return@mapNotNull null
                            val x = pose.get("x")?.asDouble ?: 0.0
                            val y = pose.get("y")?.asDouble ?: 0.0
                            val theta = pose.get("theta")?.asDouble ?: 0.0
                            PointInfo(name = name, type = type, x = x, y = y, theta = theta)
                        }
                        _uiState.update { state ->
                            state.copy(
                                redlineState = state.redlineState.copy(
                                    points = points,
                                    isLoadingPoints = false
                                )
                            )
                        }
                        appendRedlineDebugLog("Loaded ${points.size} points")
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(
                                redlineState = state.redlineState.copy(isLoadingPoints = false)
                            )
                        }
                        appendRedlineDebugLog("Points parse error: ${e.message}")
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            redlineState = state.redlineState.copy(isLoadingPoints = false)
                        )
                    }
                    appendRedlineDebugLog("Points load error: ${e.message}")
                }
            )
        }
    }

    fun loadRedlines() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            _uiState.update { state ->
                state.copy(
                    redlineState = state.redlineState.copy(isLoadingRedlines = true)
                )
            }
            appendRedlineDebugLog("Loading virtual walls...")

            val result = httpApiManager.getRestrictLayer(ip)
            result.fold(
                onSuccess = { json ->
                    try {
                        val arr = gson.fromJson(json, JsonArray::class.java)
                        val redlines = arr.mapIndexedNotNull { index, elem ->
                            val pointArr = elem.asJsonArray
                            if (pointArr.size() >= 2) {
                                val p1 = pointArr[0].asJsonArray
                                val p2 = pointArr[1].asJsonArray
                                if (p1.size() >= 2 && p2.size() >= 2) {
                                    RedlineInfo(
                                        id = "redline_$index",
                                        point1 = RedlinePoint(p1[0].asDouble, p1[1].asDouble),
                                        point2 = RedlinePoint(p2[0].asDouble, p2[1].asDouble)
                                    )
                                } else null
                            } else null
                        }
                        _uiState.update { state ->
                            state.copy(
                                redlineState = state.redlineState.copy(
                                    redlines = redlines,
                                    isLoadingRedlines = false
                                )
                            )
                        }
                        appendRedlineDebugLog("Loaded ${redlines.size} virtual walls")
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(
                                redlineState = state.redlineState.copy(isLoadingRedlines = false)
                            )
                        }
                        appendRedlineDebugLog("Parse error: ${e.message}")
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(
                            redlineState = state.redlineState.copy(isLoadingRedlines = false)
                        )
                    }
                    appendRedlineDebugLog("Load error: ${e.message}")
                }
            )
        }
    }

    fun startRedlinePoseTracking() {
        if (redlinePoseTrackingJob?.isActive == true) return

        _uiState.update { state ->
            state.copy(
                redlineState = state.redlineState.copy(isTrackingPose = true)
            )
        }
        appendRedlineDebugLog("Started pose tracking")

        redlinePoseTrackingJob = viewModelScope.launch {
            while (true) {
                fetchRedlineCurrentPose()
                delay(500) // Update every 500ms
            }
        }
    }

    fun stopRedlinePoseTracking() {
        redlinePoseTrackingJob?.cancel()
        redlinePoseTrackingJob = null
        _uiState.update { state ->
            state.copy(
                redlineState = state.redlineState.copy(isTrackingPose = false)
            )
        }
        appendRedlineDebugLog("Stopped pose tracking")
    }

    private var redlinePoseLogCounter = 0

    private suspend fun fetchRedlineCurrentPose() {
        val ip = _uiState.value.httpState.ipAddress
        val result = httpApiManager.getPose(ip)
        result.fold(
            onSuccess = { json ->
                try {
                    val obj = gson.fromJson(json, JsonObject::class.java)
                    val x = obj.get("x")?.asDouble ?: 0.0
                    val y = obj.get("y")?.asDouble ?: 0.0
                    val theta = obj.get("theta")?.asDouble ?: 0.0
                    _uiState.update { state ->
                        state.copy(
                            redlineState = state.redlineState.copy(
                                currentX = x,
                                currentY = y,
                                currentTheta = theta
                            )
                        )
                    }
                    redlinePoseLogCounter++
                    if (redlinePoseLogCounter % 20 == 0) {
                        appendRedlineDebugLog("Pose: (${"%.2f".format(x)}, ${"%.2f".format(y)}, θ=${"%.2f".format(theta)})")
                    }
                } catch (e: Exception) {
                    appendRedlineDebugLog("Pose parse error: ${e.message}")
                }
            },
            onFailure = { e ->
                appendRedlineDebugLog("Pose fetch error: ${e.message}")
            }
        )
    }

    fun setRedlineEditing(isEditing: Boolean) {
        _uiState.update { state ->
            state.copy(
                redlineState = state.redlineState.copy(
                    isEditing = isEditing,
                    editPoint1Name = if (isEditing) state.redlineState.editPoint1Name else null,
                    editPoint2Name = if (isEditing) state.redlineState.editPoint2Name else null
                )
            )
        }
    }

    fun setRedlinePoint1(pointName: String?) {
        _uiState.update { state ->
            state.copy(
                redlineState = state.redlineState.copy(editPoint1Name = pointName)
            )
        }
    }

    fun setRedlinePoint2(pointName: String?) {
        _uiState.update { state ->
            state.copy(
                redlineState = state.redlineState.copy(editPoint2Name = pointName)
            )
        }
    }

    fun saveRedline() {
        viewModelScope.launch {
            val state = _uiState.value.redlineState
            val point1Name = state.editPoint1Name ?: return@launch
            val point2Name = state.editPoint2Name ?: return@launch

            val point1 = state.points.find { it.name == point1Name } ?: return@launch
            val point2 = state.points.find { it.name == point2Name } ?: return@launch

            _uiState.update { s ->
                s.copy(
                    redlineState = s.redlineState.copy(isSavingRedline = true)
                )
            }
            appendRedlineDebugLog("Saving virtual wall: $point1Name -> $point2Name")

            // Get existing redlines and add new one
            val existingRedlines = state.redlines
            val newRedline = RedlineInfo(
                id = "redline_${System.currentTimeMillis()}",
                point1 = RedlinePoint(point1.x, point1.y),
                point2 = RedlinePoint(point2.x, point2.y)
            )
            val allRedlines = existingRedlines + newRedline

            // Convert to API format
            val waypoints = allRedlines.map { r ->
                Pair(Pair(r.point1.x, r.point1.y), Pair(r.point2.x, r.point2.y))
            }

            val ip = _uiState.value.httpState.ipAddress
            val result = httpApiManager.updateRestrictLayer(ip, waypoints)
            result.fold(
                onSuccess = { response ->
                    _uiState.update { s ->
                        s.copy(
                            redlineState = s.redlineState.copy(
                                redlines = allRedlines,
                                isSavingRedline = false,
                                isEditing = false,
                                editPoint1Name = null,
                                editPoint2Name = null
                            )
                        )
                    }
                    appendRedlineDebugLog("Virtual wall saved: $response")
                },
                onFailure = { e ->
                    _uiState.update { s ->
                        s.copy(
                            redlineState = s.redlineState.copy(isSavingRedline = false)
                        )
                    }
                    appendRedlineDebugLog("Save error: ${e.message}")
                }
            )
        }
    }

    fun deleteRedline(redlineId: String) {
        viewModelScope.launch {
            val state = _uiState.value.redlineState
            val remainingRedlines = state.redlines.filter { it.id != redlineId }

            _uiState.update { s ->
                s.copy(
                    redlineState = s.redlineState.copy(isSavingRedline = true)
                )
            }
            appendRedlineDebugLog("Deleting virtual wall: $redlineId")

            // Convert to API format
            val waypoints = remainingRedlines.map { r ->
                Pair(Pair(r.point1.x, r.point1.y), Pair(r.point2.x, r.point2.y))
            }

            val ip = _uiState.value.httpState.ipAddress
            val result = httpApiManager.updateRestrictLayer(ip, waypoints)
            result.fold(
                onSuccess = { response ->
                    _uiState.update { s ->
                        s.copy(
                            redlineState = s.redlineState.copy(
                                redlines = remainingRedlines,
                                isSavingRedline = false
                            )
                        )
                    }
                    appendRedlineDebugLog("Virtual wall deleted: $response")
                },
                onFailure = { e ->
                    _uiState.update { s ->
                        s.copy(
                            redlineState = s.redlineState.copy(isSavingRedline = false)
                        )
                    }
                    appendRedlineDebugLog("Delete error: ${e.message}")
                }
            )
        }
    }

    fun clearRedlineDebugLog() {
        _uiState.update { state ->
            state.copy(
                redlineState = state.redlineState.copy(debugLog = "")
            )
        }
    }

    private fun appendRedlineDebugLog(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
            .format(java.util.Date())
        _uiState.update { state ->
            val newLog = "[$timestamp] $message\n" + state.redlineState.debugLog
            state.copy(
                redlineState = state.redlineState.copy(
                    debugLog = newLog.take(5000) // Limit log size
                )
            )
        }
    }

    // ==================== Zone Management ====================

    fun loadZonePoints() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            _uiState.update { state ->
                state.copy(zoneState = state.zoneState.copy(isLoadingPoints = true))
            }

            val result = httpApiManager.getPositions(ip)
            result.fold(
                onSuccess = { json ->
                    val points = parsePointsFromJson(json)
                    _uiState.update { state ->
                        state.copy(
                            zoneState = state.zoneState.copy(
                                points = points,
                                isLoadingPoints = false
                            )
                        )
                    }
                },
                onFailure = {
                    _uiState.update { state ->
                        state.copy(zoneState = state.zoneState.copy(isLoadingPoints = false))
                    }
                }
            )
        }
    }

    fun addZone() {
        val newZone = ZoneInfo(
            id = "zone_${System.currentTimeMillis()}",
            name = "New Zone",
            pointName = "",
            speech = "",
            videoUrl = ""
        )
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(
                    zones = state.zoneState.zones + newZone
                )
            )
        }
        saveZonesToStorage()
    }

    fun updateZone(zone: ZoneInfo) {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(
                    zones = state.zoneState.zones.map {
                        if (it.id == zone.id) zone else it
                    }
                )
            )
        }
        saveZonesToStorage()
    }

    fun deleteZone(zoneId: String) {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(
                    zones = state.zoneState.zones.filter { it.id != zoneId }
                )
            )
        }
        saveZonesToStorage()
    }

    fun setSelectingPointForZone(zoneId: String?) {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(selectingPointForZoneId = zoneId)
            )
        }
    }

    fun assignPointToZone(zoneId: String, pointName: String) {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(
                    zones = state.zoneState.zones.map {
                        if (it.id == zoneId) it.copy(pointName = pointName) else it
                    },
                    selectingPointForZoneId = null
                )
            )
        }
        saveZonesToStorage()
    }

    private fun saveZonesToStorage() {
        val mapName = _uiState.value.currentMapName
        if (mapName.isBlank()) return  // Don't save if no map is selected

        val zones = _uiState.value.zoneState.zones
        val json = gson.toJson(zones)
        prefs.edit().putString("map_zones_$mapName", json).apply()
    }

    private fun loadZonesFromStorage() {
        val mapName = _uiState.value.currentMapName
        if (mapName.isBlank()) {
            // No map selected, clear zones
            _uiState.update { state ->
                state.copy(
                    zoneState = state.zoneState.copy(zones = emptyList(), currentMapName = "")
                )
            }
            return
        }

        val json = prefs.getString("map_zones_$mapName", null)
        if (json != null) {
            try {
                val zonesArray = gson.fromJson(json, Array<ZoneInfo>::class.java)
                val loadedZones = zonesArray.toList()
                _uiState.update { state ->
                    state.copy(
                        zoneState = state.zoneState.copy(
                            zones = loadedZones,
                            currentMapName = mapName
                        )
                    )
                }
            } catch (e: Exception) {
                // Parse error, start with default zones for this map
                _uiState.update { state ->
                    state.copy(
                        zoneState = state.zoneState.copy(
                            zones = defaultZones,
                            currentMapName = mapName
                        )
                    )
                }
            }
        } else {
            // No saved zones for this map, start with default zones
            _uiState.update { state ->
                state.copy(
                    zoneState = state.zoneState.copy(
                        zones = defaultZones,
                        currentMapName = mapName
                    )
                )
            }
        }
    }

    // Load zones for a specific map (called when map is applied)
    private fun loadZonesForMap(mapName: String) {
        if (mapName.isBlank()) {
            _uiState.update { state ->
                state.copy(
                    zoneState = state.zoneState.copy(zones = emptyList(), currentMapName = "")
                )
            }
            return
        }

        val json = prefs.getString("map_zones_$mapName", null)
        val zones = if (json != null) {
            try {
                gson.fromJson(json, Array<ZoneInfo>::class.java).toList()
            } catch (e: Exception) {
                defaultZones
            }
        } else {
            defaultZones
        }

        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(
                    zones = zones,
                    currentMapName = mapName
                )
            )
        }
    }

    // Public methods for explicit save/load from UI
    fun saveZones() {
        saveZonesToStorage()
    }

    fun loadZones() {
        loadZonesFromStorage()
    }

    fun resetZonesToDefaults() {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(zones = defaultZones)
            )
        }
        saveZonesToStorage()
    }

    fun toggleZoneListCollapsed() {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(
                    isZoneListCollapsed = !state.zoneState.isZoneListCollapsed
                )
            )
        }
    }

    fun playZoneVideo(videoUrl: String) {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(playingVideoUrl = videoUrl)
            )
        }
    }

    fun stopZoneVideo() {
        _uiState.update { state ->
            state.copy(
                zoneState = state.zoneState.copy(playingVideoUrl = null)
            )
        }
    }

    // ==================== Route Management ====================

    fun loadRoutePoints() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            _uiState.update { state ->
                state.copy(routeState = state.routeState.copy(isLoadingPoints = true))
            }

            val result = httpApiManager.getPositions(ip)
            result.fold(
                onSuccess = { json ->
                    val points = parsePointsFromJson(json)
                    _uiState.update { state ->
                        state.copy(
                            routeState = state.routeState.copy(
                                points = points,
                                isLoadingPoints = false
                            )
                        )
                    }
                },
                onFailure = {
                    _uiState.update { state ->
                        state.copy(routeState = state.routeState.copy(isLoadingPoints = false))
                    }
                }
            )
        }
    }

    fun loadRouteMap() {
        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress

            // Set loading state
            _uiState.update { state ->
                state.copy(
                    routeState = state.routeState.copy(
                        isLoadingMap = true,
                        isLoadingPoints = true
                    )
                )
            }
            appendRouteDebugLog("Loading map and points from $ip...")

            // Load map data with metadata using /reeman/map
            val mapDataResult = httpApiManager.getMapData(ip)
            mapDataResult.fold(
                onSuccess = { json ->
                    try {
                        val obj = gson.fromJson(json, JsonObject::class.java)
                        val width = obj.get("width")?.asInt ?: 0
                        val height = obj.get("height")?.asInt ?: 0
                        val resolution = obj.get("resolution")?.asDouble ?: 0.05
                        val originX = obj.get("origin_x")?.asDouble ?: 0.0
                        val originY = obj.get("origin_y")?.asDouble ?: 0.0
                        val imageUrl = obj.get("image_url")?.asString ?: ""

                        appendRouteDebugLog("Map metadata: ${width}x${height}, res=$resolution")

                        // Decode base64 image from data URL
                        var mapBytes: ByteArray? = null
                        if (imageUrl.startsWith("data:image/png;base64,")) {
                            val base64Data = imageUrl.substring("data:image/png;base64,".length)
                            mapBytes = android.util.Base64.decode(base64Data, android.util.Base64.DEFAULT)
                            appendRouteDebugLog("Map image decoded: ${mapBytes.size} bytes")
                        }

                        _uiState.update { state ->
                            state.copy(
                                routeState = state.routeState.copy(
                                    mapBytes = mapBytes,
                                    mapWidth = width,
                                    mapHeight = height,
                                    resolution = resolution,
                                    originX = originX,
                                    originY = originY,
                                    isLoadingMap = false
                                )
                            )
                        }
                    } catch (e: Exception) {
                        _uiState.update { state ->
                            state.copy(routeState = state.routeState.copy(isLoadingMap = false))
                        }
                        appendRouteDebugLog("Failed to parse map data: ${e.message}")
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(routeState = state.routeState.copy(isLoadingMap = false))
                    }
                    appendRouteDebugLog("Failed to load map data: ${e.message}")
                }
            )

            // Load points
            val pointsResult = httpApiManager.getPositions(ip)
            pointsResult.fold(
                onSuccess = { json ->
                    val points = parsePointsFromJson(json)
                    _uiState.update { state ->
                        state.copy(
                            routeState = state.routeState.copy(
                                points = points,
                                isLoadingPoints = false
                            )
                        )
                    }
                    appendRouteDebugLog("Loaded ${points.size} points")
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(routeState = state.routeState.copy(isLoadingPoints = false))
                    }
                    appendRouteDebugLog("Failed to load points: ${e.message}")
                }
            )
        }
    }

    fun addRoute(name: String) {
        val newRoute = RouteInfo(
            id = "route_${System.currentTimeMillis()}",
            name = name,
            points = emptyList(),
            stayTimes = emptyMap()
        )
        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    routes = state.routeState.routes + newRoute,
                    editingRoute = newRoute
                )
            )
        }
        saveRoutesToStorage()
    }

    fun selectRoute(route: RouteInfo?) {
        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    selectedRoute = route,
                    editingRoute = route
                )
            )
        }
    }

    fun updateRoute(route: RouteInfo) {
        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    routes = state.routeState.routes.map {
                        if (it.id == route.id) route else it
                    },
                    editingRoute = route,
                    selectedRoute = if (state.routeState.selectedRoute?.id == route.id) route else state.routeState.selectedRoute
                )
            )
        }
        saveRoutesToStorage()
    }

    fun deleteRoute(routeId: String) {
        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    routes = state.routeState.routes.filter { it.id != routeId },
                    editingRoute = if (state.routeState.editingRoute?.id == routeId) null else state.routeState.editingRoute,
                    selectedRoute = if (state.routeState.selectedRoute?.id == routeId) null else state.routeState.selectedRoute
                )
            )
        }
        saveRoutesToStorage()
    }

    fun addPointToRoute(pointName: String) {
        val editingRoute = _uiState.value.routeState.editingRoute ?: return
        val updatedRoute = editingRoute.copy(
            points = editingRoute.points + pointName
        )
        updateRoute(updatedRoute)
    }

    fun removePointFromRoute(index: Int) {
        val editingRoute = _uiState.value.routeState.editingRoute ?: return
        if (index < 0 || index >= editingRoute.points.size) return
        val updatedRoute = editingRoute.copy(
            points = editingRoute.points.filterIndexed { i, _ -> i != index }
        )
        updateRoute(updatedRoute)
    }

    fun movePointInRoute(fromIndex: Int, toIndex: Int) {
        val editingRoute = _uiState.value.routeState.editingRoute ?: return
        if (fromIndex < 0 || fromIndex >= editingRoute.points.size) return
        if (toIndex < 0 || toIndex >= editingRoute.points.size) return

        val points = editingRoute.points.toMutableList()
        val item = points.removeAt(fromIndex)
        points.add(toIndex, item)

        val updatedRoute = editingRoute.copy(points = points)
        updateRoute(updatedRoute)
    }

    // ==================== Route Execution ====================

    private var routeNavigationJob: Job? = null
    private var routeStatusJob: Job? = null

    private fun appendRouteDebugLog(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        _uiState.update { state ->
            val currentLog = state.routeState.debugLog
            val newLog = if (currentLog.isEmpty()) "[$timestamp] $message"
                         else "$currentLog\n[$timestamp] $message"
            // Keep only last 100 lines
            val lines = newLog.lines()
            val trimmedLog = if (lines.size > 100) lines.takeLast(100).joinToString("\n") else newLog
            state.copy(
                routeState = state.routeState.copy(debugLog = trimmedLog)
            )
        }
    }

    fun clearRouteDebugLog() {
        _uiState.update { state ->
            state.copy(routeState = state.routeState.copy(debugLog = ""))
        }
    }

    fun toggleRouteEditingCollapsed() {
        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    isEditingCollapsed = !state.routeState.isEditingCollapsed
                )
            )
        }
    }

    fun toggleRouteDebugCollapsed() {
        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    isDebugCollapsed = !state.routeState.isDebugCollapsed
                )
            )
        }
    }

    fun getZoneForPoint(pointName: String): ZoneInfo? {
        return _uiState.value.zoneState.zones.find { it.pointName == pointName }
    }

    fun isChargingPoint(pointName: String): Boolean {
        return _uiState.value.routeState.points.find { it.name == pointName }?.type == "charge"
    }

    fun startRouteExecution() {
        val editingRoute = _uiState.value.routeState.editingRoute ?: return
        if (editingRoute.points.isEmpty()) {
            appendRouteDebugLog("No points in route to execute")
            return
        }

        appendRouteDebugLog("Starting route: ${editingRoute.name} with ${editingRoute.points.size} points")

        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    isNavigating = true,
                    currentPointIndex = 0,
                    pointProgress = 0f,
                    sequenceProgress = 0f,
                    targetPointName = editingRoute.points[0]
                )
            )
        }

        routeNavigationJob = viewModelScope.launch {
            executeRouteSequence()
        }
    }

    private suspend fun executeRouteSequence() {
        val route = _uiState.value.routeState.editingRoute ?: return
        val ip = _uiState.value.httpState.ipAddress
        val totalPoints = route.points.size

        for ((index, pointName) in route.points.withIndex()) {
            if (!_uiState.value.routeState.isNavigating) {
                appendRouteDebugLog("Route execution cancelled")
                break
            }

            // Update current point
            _uiState.update { state ->
                state.copy(
                    routeState = state.routeState.copy(
                        currentPointIndex = index,
                        targetPointName = pointName,
                        pointProgress = 0f,
                        sequenceProgress = index.toFloat() / totalPoints
                    )
                )
            }

            appendRouteDebugLog("Navigating to point ${index + 1}/$totalPoints: $pointName")

            // Check if this is a charging point
            val pointInfo = _uiState.value.routeState.points.find { it.name == pointName }
            val isChargingPoint = pointInfo?.type == "charge"

            // Send navigation command
            val navResult = if (isChargingPoint) {
                appendRouteDebugLog(">> POST /cmd/charge {type:2, point:$pointName}")
                httpApiManager.chargeAtPoint(ip, pointName, 2)
            } else {
                appendRouteDebugLog(">> GET /cmd/nav?point=$pointName")
                httpApiManager.navigateToPointByName(ip, pointName)
            }

            navResult.fold(
                onSuccess = { response ->
                    appendRouteDebugLog("<< Response: $response")
                },
                onFailure = { e ->
                    appendRouteDebugLog("<< Error: ${e.message}")
                    // Continue to next point anyway
                }
            )

            // Wait for navigation to complete
            val success = waitForNavigationComplete(ip, index, totalPoints)

            if (!success && !_uiState.value.routeState.isNavigating) {
                break
            }

            // Check for zone to trigger speech/video and stay time
            val zone = _uiState.value.zoneState.zones.find { it.pointName == pointName }
            if (zone != null) {
                val staySeconds = zone.stayTime.coerceIn(10, 1800)
                appendRouteDebugLog("Zone arrived: ${zone.name} - Staying for ${staySeconds}s")

                // Start speaking/playing audio if speech text or URL is available
                if (zone.speech.isNotBlank()) {
                    val isUrl = zone.speech.trim().let { it.startsWith("http://") || it.startsWith("https://") }
                    if (isUrl) {
                        appendRouteDebugLog("Playing audio: ${zone.speech.take(80)}...")
                    } else {
                        appendRouteDebugLog("Speaking: ${zone.speech.take(50)}...")
                    }
                    speak(zone.speech)
                }

                // Play video if URL is available
                if (zone.videoUrl.isNotBlank()) {
                    appendRouteDebugLog("Playing video: ${zone.videoUrl}")
                    playZoneVideo(zone.videoUrl)
                }

                // Update state to show stay countdown
                _uiState.update { state ->
                    state.copy(
                        routeState = state.routeState.copy(
                            isStaying = true,
                            stayTotalSeconds = staySeconds,
                            stayRemainingSeconds = staySeconds
                        )
                    )
                }

                // Wait for the stay time with countdown
                for (remaining in staySeconds downTo 1) {
                    if (!_uiState.value.routeState.isNavigating) {
                        break
                    }
                    _uiState.update { state ->
                        state.copy(
                            routeState = state.routeState.copy(
                                stayRemainingSeconds = remaining
                            )
                        )
                    }
                    delay(1000)
                }

                // Stop video after stay time
                if (zone.videoUrl.isNotBlank()) {
                    stopZoneVideo()
                }

                // Clear stay state
                _uiState.update { state ->
                    state.copy(
                        routeState = state.routeState.copy(
                            isStaying = false,
                            stayRemainingSeconds = 0,
                            stayTotalSeconds = 0
                        )
                    )
                }
                appendRouteDebugLog("Finished stay at ${zone.name}")
            }

            // Small delay between points
            if (index < totalPoints - 1) {
                delay(1000)
            }
        }

        // Route complete
        _uiState.update { state ->
            state.copy(
                routeState = state.routeState.copy(
                    isNavigating = false,
                    pointProgress = 1f,
                    sequenceProgress = 1f
                )
            )
        }
        appendRouteDebugLog("Route execution completed!")
    }

    private suspend fun waitForNavigationComplete(ip: String, currentIndex: Int, totalPoints: Int): Boolean {
        var attempts = 0
        val maxAttempts = 300 // 5 minutes max (300 * 1 second)
        var lastX = 0.0
        var lastY = 0.0
        var stationaryCount = 0

        while (_uiState.value.routeState.isNavigating && attempts < maxAttempts) {
            delay(1000) // Check every second
            attempts++

            // Get navigation status
            val statusResult = httpApiManager.getNavStatus(ip)
            statusResult.fold(
                onSuccess = { response ->
                    try {
                        val obj = gson.fromJson(response, JsonObject::class.java)
                        val res = obj.get("res")?.asInt ?: 0
                        val reason = obj.get("reason")?.asInt ?: -1

                        // Update point progress based on navigation status
                        // res=0: navigating, res=3: arrived, res=4: cancelled
                        when (res) {
                            0 -> {
                                // Still navigating - estimate progress based on time or pose
                                val progress = minOf(0.95f, attempts.toFloat() / 60f) // Rough estimate
                                _uiState.update { state ->
                                    state.copy(
                                        routeState = state.routeState.copy(
                                            pointProgress = progress,
                                            sequenceProgress = (currentIndex + progress) / totalPoints
                                        )
                                    )
                                }
                            }
                            3 -> {
                                // Navigation completed
                                appendRouteDebugLog("<< Nav status: Arrived (res=$res, reason=$reason)")
                                _uiState.update { state ->
                                    state.copy(
                                        routeState = state.routeState.copy(
                                            pointProgress = 1f,
                                            sequenceProgress = (currentIndex + 1f) / totalPoints
                                        )
                                    )
                                }
                                return true
                            }
                            4 -> {
                                // Navigation cancelled
                                appendRouteDebugLog("<< Nav status: Cancelled (res=$res)")
                                return false
                            }
                        }

                        // Log status every 10 seconds
                        if (attempts % 10 == 0) {
                            appendRouteDebugLog("<< Nav status: res=$res, reason=$reason")
                        }
                    } catch (e: Exception) {
                        // Ignore parse errors
                    }
                },
                onFailure = { e ->
                    if (attempts % 10 == 0) {
                        appendRouteDebugLog("<< Nav status error: ${e.message}")
                    }
                }
            )

            // Also check pose to detect if robot has stopped moving
            val poseResult = httpApiManager.getPose(ip)
            poseResult.getOrNull()?.let { json ->
                try {
                    val obj = gson.fromJson(json, JsonObject::class.java)
                    val x = obj.get("x")?.asDouble ?: 0.0
                    val y = obj.get("y")?.asDouble ?: 0.0

                    val distance = kotlin.math.sqrt((x - lastX) * (x - lastX) + (y - lastY) * (y - lastY))
                    if (distance < 0.05) { // Less than 5cm movement
                        stationaryCount++
                        if (stationaryCount >= 5) { // Stationary for 5 seconds
                            appendRouteDebugLog("Robot stationary - assuming arrived")
                            return true
                        }
                    } else {
                        stationaryCount = 0
                    }
                    lastX = x
                    lastY = y
                } catch (e: Exception) {
                    // Ignore
                }
            }
        }

        if (attempts >= maxAttempts) {
            appendRouteDebugLog("Navigation timeout after 5 minutes")
        }
        return false
    }

    fun stopRouteExecution() {
        routeNavigationJob?.cancel()
        routeNavigationJob = null
        routeStatusJob?.cancel()
        routeStatusJob = null

        viewModelScope.launch {
            val ip = _uiState.value.httpState.ipAddress
            appendRouteDebugLog("Stopping route execution...")
            appendRouteDebugLog(">> POST /cmd/cancel_goal")

            val result = httpApiManager.cancelNavigation(ip)
            result.fold(
                onSuccess = { response ->
                    appendRouteDebugLog("<< Response: $response")
                },
                onFailure = { e ->
                    appendRouteDebugLog("<< Error: ${e.message}")
                }
            )

            _uiState.update { state ->
                state.copy(
                    routeState = state.routeState.copy(
                        isNavigating = false,
                        pointProgress = 0f
                    )
                )
            }
        }
    }

    private fun saveRoutesToStorage() {
        val routes = _uiState.value.routeState.routes
        val json = gson.toJson(routes)
        prefs.edit().putString("routes", json).apply()
    }

    private fun loadRoutesFromStorage() {
        val json = prefs.getString("routes", null)
        if (json != null) {
            try {
                val routesArray = gson.fromJson(json, Array<RouteInfo>::class.java)
                _uiState.update { state ->
                    state.copy(
                        routeState = state.routeState.copy(routes = routesArray.toList())
                    )
                }
            } catch (e: Exception) {
                // Ignore parse errors
            }
        }
    }

    private fun parsePointsFromJson(json: String): List<PointInfo> {
        val points = mutableListOf<PointInfo>()
        try {
            val obj = gson.fromJson(json, JsonObject::class.java)
            val waypoints = obj.getAsJsonArray("waypoints")
            if (waypoints != null) {
                for (i in 0 until waypoints.size()) {
                    val wp = waypoints.get(i).asJsonObject
                    val name = wp.get("name")?.asString ?: ""
                    val type = wp.get("type")?.asString ?: ""
                    val pose = wp.getAsJsonObject("pose")
                    val x = pose?.get("x")?.asDouble ?: 0.0
                    val y = pose?.get("y")?.asDouble ?: 0.0
                    val theta = pose?.get("theta")?.asDouble ?: 0.0
                    if (name.isNotEmpty()) {
                        points.add(PointInfo(name, type, x, y, theta))
                    }
                }
            }
        } catch (e: Exception) {
            // Ignore parse errors
        }
        return points
    }

    // ==================== Chatbot Functions ====================

    private fun appendChatbotDebugLog(message: String) {
        val timestamp = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date())
        _uiState.update { state ->
            val currentLog = state.chatbotState.debugLog
            val newLog = if (currentLog.isEmpty()) "[$timestamp] $message"
                         else "$currentLog\n[$timestamp] $message"
            val lines = newLog.lines()
            val trimmedLog = if (lines.size > 50) lines.takeLast(50).joinToString("\n") else newLog
            state.copy(
                chatbotState = state.chatbotState.copy(debugLog = trimmedLog)
            )
        }
    }

    fun setChatbotEnabled(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(isEnabled = enabled))
        }
        saveChatbotSettings()
        appendChatbotDebugLog("Chatbot ${if (enabled) "enabled" else "disabled"}")
    }

    fun enableChatbotWithGreeting() {
        // Enable chatbot
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(isEnabled = true))
        }
        saveChatbotSettings()
        appendChatbotDebugLog("Chatbot enabled with greeting (korean=$isKoreanTtsAvailable)")

        // Speak greeting based on available TTS language
        val greeting = if (isKoreanTtsAvailable) {
            "안녕! 나는 서희봇이야. 무엇이든 물어봐!"
        } else {
            "Hi! I'm Seohee Bot. Ask me anything!"
        }
        addChatMessage(greeting, isUser = false)
        speakChatbotResponse(greeting)
    }

    private fun addChatMessage(content: String, isUser: Boolean) {
        val message = ChatMessage(content = content, isUser = isUser)
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(
                messages = state.chatbotState.messages + message
            ))
        }
    }

    fun setGroqApiKey(apiKey: String) {
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(groqApiKey = apiKey))
        }
        saveChatbotSettings()
    }

    private fun saveChatbotSettings() {
        val state = _uiState.value.chatbotState
        prefs.edit()
            .putBoolean("chatbot_enabled", state.isEnabled)
            .putString("groq_api_key", state.groqApiKey)
            .apply()
    }

    fun loadChatbotSettings() {
        val enabled = prefs.getBoolean("chatbot_enabled", false)
        val apiKey = prefs.getString("groq_api_key", "") ?: ""
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(
                isEnabled = enabled,
                groqApiKey = apiKey
            ))
        }
    }

    fun clearChatHistory() {
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(messages = emptyList()))
        }
        appendChatbotDebugLog("Chat history cleared")
    }

    fun clearChatbotDebugLog() {
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(debugLog = ""))
        }
    }

    fun startListening() {
        if (_uiState.value.chatbotState.isListening) return
        if (!_uiState.value.chatbotState.isEnabled) {
            appendChatbotDebugLog("Chatbot not enabled")
            return
        }

        appendChatbotDebugLog("Starting speech recognition...")

        // Create SpeechRecognizer on main thread
        if (speechRecognizer == null) {
            if (!SpeechRecognizer.isRecognitionAvailable(appContext)) {
                appendChatbotDebugLog("Speech recognition not available")
                return
            }
            speechRecognizer = SpeechRecognizer.createSpeechRecognizer(appContext)
        }

        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {
                appendChatbotDebugLog("Ready for speech...")
                _uiState.update { state ->
                    state.copy(chatbotState = state.chatbotState.copy(
                        isListening = true,
                        currentTranscript = ""
                    ))
                }
            }

            override fun onBeginningOfSpeech() {
                appendChatbotDebugLog("Speech started")
            }

            override fun onRmsChanged(rmsdB: Float) {
                // Sound level changed - could update UI
            }

            override fun onBufferReceived(buffer: ByteArray?) {}

            override fun onEndOfSpeech() {
                appendChatbotDebugLog("Speech ended")
            }

            override fun onError(error: Int) {
                val errorMsg = when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> "Audio recording error"
                    SpeechRecognizer.ERROR_CLIENT -> "Client error"
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Insufficient permissions"
                    SpeechRecognizer.ERROR_NETWORK -> "Network error"
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> "Network timeout"
                    SpeechRecognizer.ERROR_NO_MATCH -> "No speech match"
                    SpeechRecognizer.ERROR_RECOGNIZER_BUSY -> "Recognizer busy"
                    SpeechRecognizer.ERROR_SERVER -> "Server error"
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> "Speech timeout"
                    else -> "Unknown error ($error)"
                }
                appendChatbotDebugLog("Recognition error: $errorMsg")
                _uiState.update { state ->
                    state.copy(chatbotState = state.chatbotState.copy(isListening = false))
                }
            }

            override fun onResults(results: Bundle?) {
                val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val transcript = matches?.firstOrNull() ?: ""

                appendChatbotDebugLog("Recognized: $transcript")

                _uiState.update { state ->
                    state.copy(chatbotState = state.chatbotState.copy(
                        isListening = false,
                        currentTranscript = transcript
                    ))
                }

                if (transcript.isNotBlank()) {
                    processUserMessage(transcript)
                }
            }

            override fun onPartialResults(partialResults: Bundle?) {
                val matches = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                val partial = matches?.firstOrNull() ?: ""
                if (partial.isNotBlank()) {
                    _uiState.update { state ->
                        state.copy(chatbotState = state.chatbotState.copy(currentTranscript = partial))
                    }
                }
            }

            override fun onEvent(eventType: Int, params: Bundle?) {}
        })

        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR") // Korean as primary
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ko-KR")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }

        speechRecognizer?.startListening(intent)
    }

    fun stopListening() {
        speechRecognizer?.stopListening()
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(isListening = false))
        }
        appendChatbotDebugLog("Stopped listening")
    }

    private fun processUserMessage(message: String) {
        viewModelScope.launch {
            // Add user message to chat
            val userMsg = ChatMessage(content = message, isUser = true)
            _uiState.update { state ->
                state.copy(chatbotState = state.chatbotState.copy(
                    messages = state.chatbotState.messages + userMsg,
                    isProcessing = true
                ))
            }

            appendChatbotDebugLog("Sending to Groq API...")

            val apiKey = _uiState.value.chatbotState.groqApiKey
            val history = _uiState.value.chatbotState.messages.map { it.content to it.isUser }

            val result = groqApiManager.sendMessage(apiKey, message, history)

            result.fold(
                onSuccess = { response ->
                    appendChatbotDebugLog("Response received: ${response.take(50)}...")

                    // Add assistant message to chat
                    val assistantMsg = ChatMessage(content = response, isUser = false)
                    _uiState.update { state ->
                        state.copy(chatbotState = state.chatbotState.copy(
                            messages = state.chatbotState.messages + assistantMsg,
                            isProcessing = false
                        ))
                    }

                    // Speak the response
                    speakChatbotResponse(response)
                },
                onFailure = { e ->
                    appendChatbotDebugLog("Error: ${e.message}")
                    _uiState.update { state ->
                        state.copy(chatbotState = state.chatbotState.copy(isProcessing = false))
                    }

                    // Speak error message
                    speakChatbotResponse("죄송해요, 잠시 문제가 생겼어요. 다시 말해줄래요?")
                }
            )
        }
    }

    private fun speakChatbotResponse(text: String) {
        if (text.isBlank()) {
            appendChatbotDebugLog("speakChatbotResponse: text is blank, skipping")
            return
        }

        val chatbotState = _uiState.value.chatbotState
        appendChatbotDebugLog("speakChatbotResponse: provider=${chatbotState.ttsProvider}, text=${text.take(30)}...")

        // Stop all TTS engines first
        tts?.stop()
        googleTts?.stop()
        samsungTts?.stop()
        googleCloudTtsManager.stopPlaying()

        when (chatbotState.ttsProvider) {
            TtsProvider.ANDROID_TTS -> {
                // Prefer Google TTS engine for better Korean support
                if (isGoogleTtsReady) {
                    _uiState.update { state ->
                        state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                    }
                    val result = googleTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chatbot_response")
                    appendChatbotDebugLog("Google TTS speak result: $result")
                } else if (isTtsReady) {
                    _uiState.update { state ->
                        state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                    }
                    val result = tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chatbot_response")
                    appendChatbotDebugLog("Default TTS speak result: $result")
                } else {
                    appendChatbotDebugLog("No TTS engine ready, cannot speak")
                }
            }
            TtsProvider.SAMSUNG_TTS -> {
                if (isSamsungTtsReady) {
                    _uiState.update { state ->
                        state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                    }
                    val result = samsungTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chatbot_response")
                    appendChatbotDebugLog("Samsung TTS speak result: $result")
                } else {
                    appendChatbotDebugLog("Samsung TTS not ready, falling back to Google TTS")
                    // Fallback to Google TTS
                    if (isGoogleTtsReady) {
                        _uiState.update { state ->
                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                        }
                        googleTts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chatbot_response")
                    } else if (isTtsReady) {
                        _uiState.update { state ->
                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                        }
                        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chatbot_response")
                    }
                }
            }
            TtsProvider.GOOGLE_CLOUD_TTS -> {
                if (chatbotState.googleCloudApiKey.isBlank()) {
                    appendChatbotDebugLog("Google Cloud API key not set, falling back to Android TTS")
                    // Fallback to Android TTS
                    if (isTtsReady) {
                        _uiState.update { state ->
                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                        }
                        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chatbot_response")
                    }
                    return
                }

                // Set up callbacks
                googleCloudTtsManager.setCallbacks(
                    onStart = {
                        _uiState.update { state ->
                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                        }
                        appendChatbotDebugLog("Google Cloud TTS started speaking")
                    },
                    onEnd = {
                        _uiState.update { state ->
                            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
                        }
                        appendChatbotDebugLog("Google Cloud TTS finished speaking")
                    },
                    onError = { error ->
                        appendChatbotDebugLog("Google Cloud TTS error: $error")
                    }
                )

                viewModelScope.launch {
                    val result = googleCloudTtsManager.synthesizeAndPlay(
                        text = text,
                        apiKey = chatbotState.googleCloudApiKey,
                        voice = chatbotState.selectedVoice,
                        speakingRate = chatbotState.speakingSpeed,
                        cacheDir = appContext.cacheDir
                    )
                    result.onFailure { e ->
                        appendChatbotDebugLog("Google Cloud TTS failed: ${e.message}")
                        // Fallback to Android TTS on error
                        if (isTtsReady) {
                            _uiState.update { state ->
                                state.copy(chatbotState = state.chatbotState.copy(isSpeaking = true))
                            }
                            tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chatbot_response")
                        }
                    }
                }
            }
        }
    }

    fun stopChatbotSpeaking() {
        tts?.stop()
        googleTts?.stop()
        samsungTts?.stop()
        googleCloudTtsManager.stopPlaying()
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(isSpeaking = false))
        }
    }

    // TTS Settings functions
    fun setTtsProvider(provider: TtsProvider) {
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(ttsProvider = provider))
        }
        saveTtsSettings()
        appendChatbotDebugLog("TTS provider set to: ${provider.displayName}")
    }

    fun setGoogleCloudApiKey(apiKey: String) {
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(googleCloudApiKey = apiKey))
        }
        saveTtsSettings()
        appendChatbotDebugLog("Google Cloud API key saved")
    }

    fun setTtsVoice(voice: GoogleTtsVoice) {
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(selectedVoice = voice))
        }
        saveTtsSettings()
        appendChatbotDebugLog("TTS voice set to: ${voice.displayName}")
    }

    fun setTtsSpeakingSpeed(speed: Float) {
        val clampedSpeed = speed.coerceIn(0.5f, 2.0f)
        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(speakingSpeed = clampedSpeed))
        }
        saveTtsSettings()
        appendChatbotDebugLog("TTS speaking speed set to: $clampedSpeed")
    }

    private fun saveTtsSettings() {
        val state = _uiState.value.chatbotState
        prefs.edit()
            .putString("tts_provider", state.ttsProvider.name)
            .putString("google_cloud_api_key", state.googleCloudApiKey)
            .putString("tts_voice", state.selectedVoice.name)
            .putFloat("tts_speaking_speed", state.speakingSpeed)
            .apply()
    }

    private fun loadTtsSettings() {
        val providerName = prefs.getString("tts_provider", TtsProvider.ANDROID_TTS.name)
        val provider = try {
            TtsProvider.valueOf(providerName ?: TtsProvider.ANDROID_TTS.name)
        } catch (e: Exception) {
            TtsProvider.ANDROID_TTS
        }

        val voiceName = prefs.getString("tts_voice", GoogleTtsVoice.KO_WAVENET_A.name)
        val voice = try {
            GoogleTtsVoice.valueOf(voiceName ?: GoogleTtsVoice.KO_WAVENET_A.name)
        } catch (e: Exception) {
            GoogleTtsVoice.KO_WAVENET_A
        }

        val apiKey = prefs.getString("google_cloud_api_key", "") ?: ""
        val speed = prefs.getFloat("tts_speaking_speed", 1.0f)

        _uiState.update { state ->
            state.copy(chatbotState = state.chatbotState.copy(
                ttsProvider = provider,
                googleCloudApiKey = apiKey,
                selectedVoice = voice,
                speakingSpeed = speed
            ))
        }
    }

    // Test TTS function for preview
    fun testTts(text: String = "안녕하세요, 저는 서희봇이에요. 음성 테스트입니다.") {
        speakChatbotResponse(text)
    }

    // Send a text message directly (for testing in dashboard)
    fun sendChatMessage(message: String) {
        if (message.isBlank()) return
        processUserMessage(message)
    }

    // ========== OTA Update Functions ==========

    // Get current app version from package info
    private fun getCurrentVersionName(): String {
        return try {
            appContext.packageManager.getPackageInfo(appContext.packageName, 0).versionName ?: "1.0"
        } catch (e: Exception) {
            "1.0"
        }
    }

    // GitHub PAT stored in prefs (set in Comm tab or from CLAUDE.md)
    private fun getGithubPat(): String? {
        return prefs.getString("github_pat", null)
    }

    fun setGithubPat(pat: String) {
        prefs.edit().putString("github_pat", pat).apply()
    }

    /**
     * Check for app updates from GitHub Releases
     */
    fun checkForUpdate() {
        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(updateState = state.updateState.copy(
                    isChecking = true,
                    error = null
                ))
            }

            val currentVersion = getCurrentVersionName()
            val result = updateManager.checkForUpdate(currentVersion, getGithubPat())

            result.fold(
                onSuccess = { info ->
                    _uiState.update { state ->
                        state.copy(updateState = UpdateState(
                            isChecking = false,
                            hasUpdate = info.hasUpdate,
                            currentVersion = info.currentVersion,
                            latestVersion = info.latestVersion,
                            releaseNotes = info.releaseNotes,
                            downloadUrl = info.downloadUrl,
                            apkSize = info.apkSize,
                            lastChecked = System.currentTimeMillis()
                        ))
                    }
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(updateState = state.updateState.copy(
                            isChecking = false,
                            error = e.message,
                            currentVersion = currentVersion,
                            lastChecked = System.currentTimeMillis()
                        ))
                    }
                }
            )
        }
    }

    /**
     * Download the update APK
     */
    fun downloadUpdate() {
        val downloadUrl = _uiState.value.updateState.downloadUrl ?: return

        viewModelScope.launch {
            _uiState.update { state ->
                state.copy(updateState = state.updateState.copy(
                    isDownloading = true,
                    downloadProgress = 0,
                    error = null
                ))
            }

            val result = updateManager.downloadApk(downloadUrl, getGithubPat()) { progress ->
                _uiState.update { state ->
                    state.copy(updateState = state.updateState.copy(downloadProgress = progress))
                }
            }

            result.fold(
                onSuccess = { apkFile ->
                    _uiState.update { state ->
                        state.copy(updateState = state.updateState.copy(
                            isDownloading = false,
                            downloadProgress = 100
                        ))
                    }
                    // Auto-trigger install
                    installUpdate(apkFile)
                },
                onFailure = { e ->
                    _uiState.update { state ->
                        state.copy(updateState = state.updateState.copy(
                            isDownloading = false,
                            error = "Download failed: ${e.message}"
                        ))
                    }
                }
            )
        }
    }

    /**
     * Install the downloaded APK
     */
    private fun installUpdate(apkFile: java.io.File) {
        val result = updateManager.installApk(apkFile)
        result.onFailure { e ->
            _uiState.update { state ->
                state.copy(updateState = state.updateState.copy(
                    error = "Install failed: ${e.message}"
                ))
            }
        }
    }

    /**
     * Clear update error state
     */
    fun clearUpdateError() {
        _uiState.update { state ->
            state.copy(updateState = state.updateState.copy(error = null))
        }
    }

    override fun onCleared() {
        super.onCleared()
        scanRefreshJob?.cancel()
        poseTrackingJob?.cancel()
        routeNavigationJob?.cancel()
        routeStatusJob?.cancel()
        mqttManager.disconnect()
        speechRecognizer?.destroy()
        speechRecognizer = null
        tts?.stop()
        tts?.shutdown()
        tts = null
        googleTts?.stop()
        googleTts?.shutdown()
        googleTts = null
        samsungTts?.stop()
        samsungTts?.shutdown()
        samsungTts = null
        googleCloudTtsManager.stopPlaying()
    }
}
