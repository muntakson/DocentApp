package com.reeman.docent

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.reeman.docent.ui.theme.DocentAppTheme
import com.reeman.docent.ui.docent.DocentScreen
import com.reeman.docent.ui.dashboard.DashboardScreen
import com.reeman.docent.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DocentAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    DocentApp()
                }
            }
        }
    }
}

@Composable
fun DocentApp() {
    val viewModel: AppViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val view = LocalView.current

    // Handle immersive fullscreen mode for Docent screen
    val window = (context as? ComponentActivity)?.window
    LaunchedEffect(uiState.currentMode) {
        window?.let { win ->
            val insetsController = WindowInsetsControllerCompat(win, view)
            if (uiState.currentMode == AppMode.DOCENT) {
                // Enter immersive fullscreen mode
                WindowCompat.setDecorFitsSystemWindows(win, false)
                insetsController.hide(WindowInsetsCompat.Type.systemBars())
                insetsController.systemBarsBehavior =
                    WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            } else {
                // Exit fullscreen mode
                WindowCompat.setDecorFitsSystemWindows(win, true)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }

    // Permission launcher for microphone
    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            viewModel.startListening()
        }
    }

    // Function to request permission and start listening
    val requestMicPermissionAndListen: () -> Unit = {
        when {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED -> {
                viewModel.startListening()
            }
            else -> {
                micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }
    }

    when (uiState.currentMode) {
        AppMode.DOCENT -> {
            DocentScreen(
                message = uiState.currentMessage,
                bannerText = uiState.bannerText,
                showMessageBox = uiState.showMessageBox,
                showBanner = uiState.showBanner,
                onAdminAccess = { viewModel.requestAdminAccess() },
                // Chatbot parameters
                chatbotEnabled = uiState.chatbotState.isEnabled,
                isListening = uiState.chatbotState.isListening,
                isSpeaking = uiState.chatbotState.isSpeaking,
                isProcessing = uiState.chatbotState.isProcessing,
                onMicClick = requestMicPermissionAndListen,
                onEnableChatbot = { viewModel.enableChatbotWithGreeting() },
                // Route parameters
                onStartRoute = { viewModel.startRouteExecution() },
                onStopRoute = { viewModel.stopRouteExecution() },
                isRouteRunning = uiState.routeState.isNavigating
            )
        }
        AppMode.DASHBOARD -> {
            DashboardScreen(
                onStartDocent = { viewModel.switchToDocentMode() },
                // Docent tab
                messageBoxText = uiState.currentMessage,
                bannerContents = uiState.bannerText,
                showMessageBox = uiState.showMessageBox,
                showBanner = uiState.showBanner,
                usePassword = uiState.usePassword,
                adminPassword = uiState.adminPassword,
                onMessageBoxChange = { viewModel.setDocentMessage(it) },
                onBannerContentsChange = { viewModel.setDocentBanner(it) },
                onShowMessageBoxChange = { viewModel.setShowMessageBox(it) },
                onShowBannerChange = { viewModel.setShowBanner(it) },
                onUsePasswordChange = { viewModel.setUsePassword(it) },
                onAdminPasswordChange = { viewModel.setAdminPassword(it) },
                onSaveDocentText = { viewModel.saveDocentText() },
                mqttState = uiState.mqttState,
                httpState = uiState.httpState,
                onMqttConnect = { broker, port -> viewModel.connectMqtt(broker, port) },
                onMqttDisconnect = { viewModel.disconnectMqtt() },
                onMqttGetStatus = { viewModel.getMqttStatus() },
                onHttpGetStatus = { viewModel.getHttpStatus() },
                onHttpIpChange = { ip -> viewModel.setHttpIp(ip) },
                onHttpIpSave = { viewModel.saveHttpIp() },
                onClearMqttLog = { viewModel.clearMqttLog() },
                onClearHttpLog = { viewModel.clearHttpLog() },
                onJogCommand = { command, speed, distance, rotation -> viewModel.sendJogCommand(command, speed, distance, rotation) },
                onGetMapList = { viewModel.getMapList() },
                onApplyMap = { mapName -> viewModel.applyMap(mapName) },
                onLoadMapImage = { viewModel.loadMapImage() },
                onRenameMap = { mapName, alias -> viewModel.renameMap(mapName, alias) },
                onDeleteMap = { mapName -> viewModel.deleteMap(mapName) },
                onClearMapLog = { viewModel.clearMapLog() },
                onToggleMapsList = { viewModel.toggleMapsList() },
                onToggleMapPointsList = { viewModel.toggleMapPointsList() },
                onGetMapPoints = { viewModel.getMapPoints() },
                onLoadMapPoints = { viewModel.loadMapPoints() },
                mapList = uiState.mapList,
                currentMapName = uiState.currentMapName,
                mapDisplayData = uiState.mapDisplayData,
                scanState = uiState.scanState,
                onStartScanning = { viewModel.startScanning() },
                onStopScanning = { viewModel.stopScanning() },
                onSavePoint = { name, isCharging -> viewModel.savePoint(name, isCharging) },
                onSaveScannedMap = { alias -> viewModel.saveScannedMap(alias) },
                onFetchPositions = { viewModel.fetchPositions() },
                onTogglePointsList = { viewModel.togglePointsList() },
                moveState = uiState.moveState,
                onLoadMoveMapAndPoints = { viewModel.loadMoveMapAndPoints() },
                onSelectMovePoint = { point -> viewModel.selectMovePoint(point) },
                onNavigateToSelectedPoint = { viewModel.navigateToSelectedPoint() },
                onCancelMoveNavigation = { viewModel.cancelMoveNavigation() },
                onRefreshMoveNavStatus = { viewModel.refreshMoveNavStatus() },
                onClearMoveDebugLog = { viewModel.clearMoveDebugLog() },
                onSaveMovePoint = { name, isCharging -> viewModel.saveMovePoint(name, isCharging) },
                onRefreshMovePoints = { viewModel.refreshMovePoints() },
                onStartPoseTracking = { viewModel.startPoseTracking() },
                onStopPoseTracking = { viewModel.stopPoseTracking() },
                // Zone tab
                zoneState = uiState.zoneState,
                onLoadZonePoints = { viewModel.loadZonePoints() },
                onAddZone = { viewModel.addZone() },
                onUpdateZone = { zone -> viewModel.updateZone(zone) },
                onDeleteZone = { zoneId -> viewModel.deleteZone(zoneId) },
                onSetSelectingPointForZone = { zoneId -> viewModel.setSelectingPointForZone(zoneId) },
                onAssignPointToZone = { zoneId, pointName -> viewModel.assignPointToZone(zoneId, pointName) },
                onSpeak = { text -> viewModel.speak(text) },
                onSaveZones = { viewModel.saveZones() },
                onLoadZones = { viewModel.loadZones() },
                onResetZones = { viewModel.resetZonesToDefaults() },
                onToggleZoneListCollapsed = { viewModel.toggleZoneListCollapsed() },
                onPlayZoneVideo = { url -> viewModel.playZoneVideo(url) },
                onStopZoneVideo = { viewModel.stopZoneVideo() },
                // Route tab
                routeState = uiState.routeState,
                onLoadRoutePoints = { viewModel.loadRoutePoints() },
                onLoadRouteMap = { viewModel.loadRouteMap() },
                onAddRoute = { name -> viewModel.addRoute(name) },
                onSelectRoute = { route -> viewModel.selectRoute(route) },
                onUpdateRoute = { route -> viewModel.updateRoute(route) },
                onDeleteRoute = { routeId -> viewModel.deleteRoute(routeId) },
                onAddPointToRoute = { pointName -> viewModel.addPointToRoute(pointName) },
                onRemovePointFromRoute = { index -> viewModel.removePointFromRoute(index) },
                onMovePointInRoute = { from, to -> viewModel.movePointInRoute(from, to) },
                onStartRouteExecution = { viewModel.startRouteExecution() },
                onStopRouteExecution = { viewModel.stopRouteExecution() },
                onToggleRouteEditingCollapsed = { viewModel.toggleRouteEditingCollapsed() },
                onToggleRouteDebugCollapsed = { viewModel.toggleRouteDebugCollapsed() },
                onClearRouteDebugLog = { viewModel.clearRouteDebugLog() },
                onGetZoneForPoint = { pointName -> viewModel.getZoneForPoint(pointName) },
                onIsChargingPoint = { pointName -> viewModel.isChargingPoint(pointName) },
                // Chatbot tab
                chatbotState = uiState.chatbotState,
                onSetChatbotEnabled = { enabled -> viewModel.setChatbotEnabled(enabled) },
                onSetGroqApiKey = { apiKey -> viewModel.setGroqApiKey(apiKey) },
                onStartListening = requestMicPermissionAndListen,
                onStopListening = { viewModel.stopListening() },
                onSendChatMessage = { message -> viewModel.sendChatMessage(message) },
                onClearChatHistory = { viewModel.clearChatHistory() },
                onClearChatbotDebugLog = { viewModel.clearChatbotDebugLog() },
                onStopChatbotSpeaking = { viewModel.stopChatbotSpeaking() },
                // TTS settings
                onSetTtsProvider = { provider -> viewModel.setTtsProvider(provider) },
                onSetGoogleCloudApiKey = { apiKey -> viewModel.setGoogleCloudApiKey(apiKey) },
                onSetTtsVoice = { voice -> viewModel.setTtsVoice(voice) },
                onSetTtsSpeakingSpeed = { speed -> viewModel.setTtsSpeakingSpeed(speed) },
                onTestTts = { viewModel.testTts() },
                // OTA Update
                updateState = uiState.updateState,
                onCheckForUpdate = { viewModel.checkForUpdate() },
                onDownloadUpdate = { viewModel.downloadUpdate() },
                onClearUpdateError = { viewModel.clearUpdateError() },
                onSetGithubPat = { pat -> viewModel.setGithubPat(pat) },
                // Redline (Virtual Wall) tab
                redlineState = uiState.redlineState,
                onLoadRedlineMapAndPoints = { viewModel.loadRedlineMapAndPoints() },
                onLoadRedlines = { viewModel.loadRedlines() },
                onStartRedlinePoseTracking = { viewModel.startRedlinePoseTracking() },
                onStopRedlinePoseTracking = { viewModel.stopRedlinePoseTracking() },
                onSetRedlineEditing = { isEditing -> viewModel.setRedlineEditing(isEditing) },
                onSetRedlinePoint1 = { pointName -> viewModel.setRedlinePoint1(pointName) },
                onSetRedlinePoint2 = { pointName -> viewModel.setRedlinePoint2(pointName) },
                onSaveRedline = { viewModel.saveRedline() },
                onDeleteRedline = { redlineId -> viewModel.deleteRedline(redlineId) },
                onClearRedlineDebugLog = { viewModel.clearRedlineDebugLog() }
            )
        }
    }

    if (uiState.showPasswordDialog) {
        PasswordDialog(
            onDismiss = { viewModel.hidePasswordDialog() },
            onConfirm = { password -> viewModel.verifyPassword(password) },
            showError = uiState.passwordError
        )
    }
}

@Composable
fun PasswordDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    showError: Boolean
) {
    var password by remember { mutableStateOf("") }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { androidx.compose.material3.Text("Enter Admin Password") },
        text = {
            androidx.compose.foundation.layout.Column {
                androidx.compose.material3.OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { androidx.compose.material3.Text("Password") },
                    singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation()
                )
                if (showError) {
                    androidx.compose.material3.Text(
                        text = "Wrong password",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                    )
                }
            }
        },
        confirmButton = {
            androidx.compose.material3.TextButton(onClick = { onConfirm(password) }) {
                androidx.compose.material3.Text("OK")
            }
        },
        dismissButton = {
            androidx.compose.material3.TextButton(onClick = onDismiss) {
                androidx.compose.material3.Text("Cancel")
            }
        }
    )
}

enum class AppMode {
    DOCENT,
    DASHBOARD
}
