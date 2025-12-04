package com.reeman.docent.ui.dashboard

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.geometry.Offset
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import com.reeman.docent.data.MqttState
import com.reeman.docent.data.HttpState
import com.reeman.docent.data.MapInfo
import com.reeman.docent.data.MapDisplayData
import com.reeman.docent.data.ScanState
import com.reeman.docent.data.MoveState
import com.reeman.docent.data.PointInfo
import com.reeman.docent.data.ZoneState
import com.reeman.docent.data.ZoneInfo
import com.reeman.docent.data.RouteState
import com.reeman.docent.data.RouteInfo
import com.reeman.docent.data.ChatbotState
import com.reeman.docent.data.ChatMessage
import com.reeman.docent.data.TtsProvider
import com.reeman.docent.data.GoogleTtsVoice
import com.reeman.docent.data.UpdateState
import com.reeman.docent.data.RedlineState
import com.reeman.docent.data.RedlineInfo
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import android.app.Activity
import android.view.View
import android.view.WindowManager
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onStartDocent: () -> Unit,
    // Docent tab
    messageBoxText: String,
    bannerContents: String,
    showMessageBox: Boolean,
    showBanner: Boolean,
    usePassword: Boolean,
    adminPassword: String,
    onMessageBoxChange: (String) -> Unit,
    onBannerContentsChange: (String) -> Unit,
    onShowMessageBoxChange: (Boolean) -> Unit,
    onShowBannerChange: (Boolean) -> Unit,
    onUsePasswordChange: (Boolean) -> Unit,
    onAdminPasswordChange: (String) -> Unit,
    onSaveDocentText: () -> Unit,
    mqttState: MqttState,
    httpState: HttpState,
    onMqttConnect: (String, Int) -> Unit,
    onMqttDisconnect: () -> Unit,
    onMqttGetStatus: () -> Unit,
    onHttpGetStatus: () -> Unit,
    onHttpIpChange: (String) -> Unit,
    onHttpIpSave: () -> Unit,
    onClearMqttLog: () -> Unit,
    onClearHttpLog: () -> Unit,
    onJogCommand: (String, Float, Float, Float) -> Unit,
    onGetMapList: () -> Unit,
    onApplyMap: (String) -> Unit,
    onLoadMapImage: () -> Unit,
    onRenameMap: (String, String) -> Unit,
    onDeleteMap: (String) -> Unit,
    onClearMapLog: () -> Unit,
    onToggleMapsList: () -> Unit,
    onToggleMapPointsList: () -> Unit,
    onGetMapPoints: () -> Unit,
    onLoadMapPoints: () -> Unit,
    mapList: List<MapInfo>,
    currentMapName: String,
    mapDisplayData: MapDisplayData,
    scanState: ScanState,
    onStartScanning: () -> Unit,
    onStopScanning: () -> Unit,
    onSavePoint: (String, Boolean) -> Unit,
    onSaveScannedMap: (String) -> Unit,
    onFetchPositions: () -> Unit,
    onTogglePointsList: () -> Unit,
    moveState: MoveState,
    onLoadMoveMapAndPoints: () -> Unit,
    onSelectMovePoint: (PointInfo?) -> Unit,
    onNavigateToSelectedPoint: () -> Unit,
    onCancelMoveNavigation: () -> Unit,
    onRefreshMoveNavStatus: () -> Unit,
    onClearMoveDebugLog: () -> Unit,
    onSaveMovePoint: (String, Boolean) -> Unit,
    onRefreshMovePoints: () -> Unit,
    onStartPoseTracking: () -> Unit,
    onStopPoseTracking: () -> Unit,
    // Zone tab
    zoneState: ZoneState,
    onLoadZonePoints: () -> Unit,
    onAddZone: () -> Unit,
    onUpdateZone: (ZoneInfo) -> Unit,
    onDeleteZone: (String) -> Unit,
    onSetSelectingPointForZone: (String?) -> Unit,
    onAssignPointToZone: (String, String) -> Unit,
    onSpeak: (String) -> Unit,
    onSaveZones: () -> Unit,
    onLoadZones: () -> Unit,
    onResetZones: () -> Unit,
    onToggleZoneListCollapsed: () -> Unit,
    onPlayZoneVideo: (String) -> Unit,
    onStopZoneVideo: () -> Unit,
    // Route tab
    routeState: RouteState,
    onLoadRoutePoints: () -> Unit,
    onLoadRouteMap: () -> Unit,
    onAddRoute: (String) -> Unit,
    onSelectRoute: (RouteInfo?) -> Unit,
    onUpdateRoute: (RouteInfo) -> Unit,
    onDeleteRoute: (String) -> Unit,
    onAddPointToRoute: (String) -> Unit,
    onRemovePointFromRoute: (Int) -> Unit,
    onMovePointInRoute: (Int, Int) -> Unit,
    onStartRouteExecution: () -> Unit,
    onStopRouteExecution: () -> Unit,
    onToggleRouteEditingCollapsed: () -> Unit,
    onToggleRouteDebugCollapsed: () -> Unit,
    onClearRouteDebugLog: () -> Unit,
    onGetZoneForPoint: (String) -> ZoneInfo?,
    onIsChargingPoint: (String) -> Boolean,
    // Chatbot tab
    chatbotState: ChatbotState,
    onSetChatbotEnabled: (Boolean) -> Unit,
    onSetGroqApiKey: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSendChatMessage: (String) -> Unit,
    onClearChatHistory: () -> Unit,
    onClearChatbotDebugLog: () -> Unit,
    onStopChatbotSpeaking: () -> Unit,
    // TTS settings
    onSetTtsProvider: (TtsProvider) -> Unit,
    onSetGoogleCloudApiKey: (String) -> Unit,
    onSetTtsVoice: (GoogleTtsVoice) -> Unit,
    onSetTtsSpeakingSpeed: (Float) -> Unit,
    onTestTts: () -> Unit,
    // OTA Update
    updateState: UpdateState,
    onCheckForUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onClearUpdateError: () -> Unit,
    onSetGithubPat: (String) -> Unit,
    // Redline (Virtual Wall) tab
    redlineState: RedlineState,
    onLoadRedlineMapAndPoints: () -> Unit,
    onLoadRedlines: () -> Unit,
    onStartRedlinePoseTracking: () -> Unit,
    onStopRedlinePoseTracking: () -> Unit,
    onSetRedlineEditing: (Boolean) -> Unit,
    onSetRedlinePoint1: (String?) -> Unit,
    onSetRedlinePoint2: (String?) -> Unit,
    onSaveRedline: () -> Unit,
    onDeleteRedline: (String) -> Unit,
    onClearRedlineDebugLog: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Docent", "Comm", "Jog", "Map", "Scan", "Redline", "Navi", "Zone", "Route", "Chat")

    // Menu state
    var showMenu by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var isHelpExpanded by remember { mutableStateOf(true) }

    // Show fullscreen video player at the top level to overlay everything
    if (zoneState.playingVideoUrl != null) {
        FullscreenVideoPlayer(
            videoUrl = zoneState.playingVideoUrl,
            onDismiss = onStopZoneVideo
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Bar
        TopAppBar(
            title = { Text("Dashboard - 서희봇 관리자용 대시보드", fontWeight = FontWeight.Bold) },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = Color.White
            ),
            actions = {
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = "Menu",
                            tint = Color.White
                        )
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("About") },
                            onClick = {
                                showMenu = false
                                showAboutDialog = true
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Help") },
                            onClick = {
                                showMenu = false
                                showHelpDialog = true
                            }
                        )
                    }
                }
            }
        )

        // About Dialog
        if (showAboutDialog) {
            AlertDialog(
                onDismissRequest = { showAboutDialog = false },
                title = { Text("About", fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("App Name: Admin's Dashboard for Docent Bot", fontWeight = FontWeight.Medium)
                        Text("Version: 1.0")
                        Text("Release Date: 2025-12-05")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Hardware: Differential wheel with low profile Chassis")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("More Info: https://robot.aiedus.org")
                        Text("Email: dnaboylab@gmail.com")
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showAboutDialog = false }) {
                        Text("OK")
                    }
                }
            )
        }

        // Help Dialog
        if (showHelpDialog) {
            AlertDialog(
                onDismissRequest = { showHelpDialog = false },
                title = { Text("Help Messages", fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 400.dp)
                    ) {
                        // Collapsible header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isHelpExpanded = !isHelpExpanded }
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Messages from docentbot/help",
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (isHelpExpanded) "▼" else "▶",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Collapsible content
                        AnimatedVisibility(visible = isHelpExpanded) {
                            val helpText = mqttState.helpMessages.ifEmpty { "(No help messages received yet)" }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 300.dp)
                                    .border(1.dp, Color.LightGray, RoundedCornerShape(4.dp))
                                    .padding(8.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Text(
                                    text = helpText,
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHelpDialog = false }) {
                        Text("Close")
                    }
                }
            )
        }

        // Tab Row
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            edgePadding = 0.dp
        ) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    text = { Text(title, fontWeight = FontWeight.Medium) }
                )
            }
        }

        // Tab Content
        when (selectedTab) {
            0 -> DocentTab(
                messageBoxText = messageBoxText,
                bannerContents = bannerContents,
                showMessageBox = showMessageBox,
                showBanner = showBanner,
                usePassword = usePassword,
                adminPassword = adminPassword,
                onMessageBoxChange = onMessageBoxChange,
                onBannerContentsChange = onBannerContentsChange,
                onShowMessageBoxChange = onShowMessageBoxChange,
                onShowBannerChange = onShowBannerChange,
                onUsePasswordChange = onUsePasswordChange,
                onAdminPasswordChange = onAdminPasswordChange,
                onSaveDocentText = onSaveDocentText,
                onStartDocent = onStartDocent
            )
            1 -> CommTab(
                mqttState = mqttState,
                httpState = httpState,
                onMqttConnect = onMqttConnect,
                onMqttDisconnect = onMqttDisconnect,
                onMqttGetStatus = onMqttGetStatus,
                onHttpGetStatus = onHttpGetStatus,
                onHttpIpChange = onHttpIpChange,
                onHttpIpSave = onHttpIpSave,
                onClearMqttLog = onClearMqttLog,
                onClearHttpLog = onClearHttpLog,
                updateState = updateState,
                onCheckForUpdate = onCheckForUpdate,
                onDownloadUpdate = onDownloadUpdate,
                onClearUpdateError = onClearUpdateError,
                onSetGithubPat = onSetGithubPat
            )
            2 -> JogTab(onJogCommand = onJogCommand)
            3 -> MapTab(
                onGetMapList = onGetMapList,
                onApplyMap = onApplyMap,
                onLoadMapImage = onLoadMapImage,
                onRenameMap = onRenameMap,
                onDeleteMap = onDeleteMap,
                onClearMapLog = onClearMapLog,
                onToggleMapsList = onToggleMapsList,
                onToggleMapPointsList = onToggleMapPointsList,
                onGetMapPoints = onGetMapPoints,
                onLoadMapPoints = onLoadMapPoints,
                mapList = mapList,
                currentMapName = currentMapName,
                mapDisplayData = mapDisplayData
            )
            4 -> ScanTab(
                scanState = scanState,
                onStartScanning = onStartScanning,
                onStopScanning = onStopScanning,
                onSavePoint = onSavePoint,
                onSaveScannedMap = onSaveScannedMap,
                onFetchPositions = onFetchPositions,
                onTogglePointsList = onTogglePointsList
            )
            5 -> RedlineTab(
                redlineState = redlineState,
                onLoadMapAndPoints = onLoadRedlineMapAndPoints,
                onLoadRedlines = onLoadRedlines,
                onStartPoseTracking = onStartRedlinePoseTracking,
                onStopPoseTracking = onStopRedlinePoseTracking,
                onSetEditing = onSetRedlineEditing,
                onSetPoint1 = onSetRedlinePoint1,
                onSetPoint2 = onSetRedlinePoint2,
                onSaveRedline = onSaveRedline,
                onDeleteRedline = onDeleteRedline,
                onClearDebugLog = onClearRedlineDebugLog
            )
            6 -> MoveTab(
                moveState = moveState,
                onLoadMapAndPoints = onLoadMoveMapAndPoints,
                onSelectPoint = onSelectMovePoint,
                onNavigateToPoint = onNavigateToSelectedPoint,
                onCancelNavigation = onCancelMoveNavigation,
                onRefreshNavStatus = onRefreshMoveNavStatus,
                onClearDebugLog = onClearMoveDebugLog,
                onSavePoint = onSaveMovePoint,
                onRefreshPoints = onRefreshMovePoints,
                onStartPoseTracking = onStartPoseTracking,
                onStopPoseTracking = onStopPoseTracking
            )
            7 -> ZoneTab(
                zoneState = zoneState,
                onLoadPoints = onLoadZonePoints,
                onAddZone = onAddZone,
                onUpdateZone = onUpdateZone,
                onDeleteZone = onDeleteZone,
                onSetSelectingPoint = onSetSelectingPointForZone,
                onAssignPoint = onAssignPointToZone,
                onSpeak = onSpeak,
                onSaveZones = onSaveZones,
                onLoadZones = onLoadZones,
                onResetZones = onResetZones,
                onToggleCollapsed = onToggleZoneListCollapsed,
                onPlayVideo = onPlayZoneVideo,
                onStopVideo = onStopZoneVideo
            )
            8 -> RouteTab(
                routeState = routeState,
                onLoadPoints = onLoadRoutePoints,
                onLoadMap = onLoadRouteMap,
                onAddRoute = onAddRoute,
                onSelectRoute = onSelectRoute,
                onUpdateRoute = onUpdateRoute,
                onDeleteRoute = onDeleteRoute,
                onAddPointToRoute = onAddPointToRoute,
                onRemovePointFromRoute = onRemovePointFromRoute,
                onMovePointInRoute = onMovePointInRoute,
                onStartExecution = onStartRouteExecution,
                onStopExecution = onStopRouteExecution,
                onToggleEditingCollapsed = onToggleRouteEditingCollapsed,
                onToggleDebugCollapsed = onToggleRouteDebugCollapsed,
                onClearDebugLog = onClearRouteDebugLog,
                getZoneForPoint = onGetZoneForPoint,
                isChargingPoint = onIsChargingPoint
            )
            9 -> ChatbotTab(
                chatbotState = chatbotState,
                onSetEnabled = onSetChatbotEnabled,
                onSetApiKey = onSetGroqApiKey,
                onStartListening = onStartListening,
                onStopListening = onStopListening,
                onSendMessage = onSendChatMessage,
                onClearHistory = onClearChatHistory,
                onClearDebugLog = onClearChatbotDebugLog,
                onStopSpeaking = onStopChatbotSpeaking,
                onSetTtsProvider = onSetTtsProvider,
                onSetGoogleCloudApiKey = onSetGoogleCloudApiKey,
                onSetTtsVoice = onSetTtsVoice,
                onSetTtsSpeakingSpeed = onSetTtsSpeakingSpeed,
                onTestTts = onTestTts
            )
        }
    }
}

@Composable
fun DocentTab(
    messageBoxText: String,
    bannerContents: String,
    showMessageBox: Boolean,
    showBanner: Boolean,
    usePassword: Boolean,
    adminPassword: String,
    onMessageBoxChange: (String) -> Unit,
    onBannerContentsChange: (String) -> Unit,
    onShowMessageBoxChange: (Boolean) -> Unit,
    onShowBannerChange: (Boolean) -> Unit,
    onUsePasswordChange: (Boolean) -> Unit,
    onAdminPasswordChange: (String) -> Unit,
    onSaveDocentText: () -> Unit,
    onStartDocent: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Docent Settings",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Message Box TextField
        OutlinedTextField(
            value = messageBoxText,
            onValueChange = onMessageBoxChange,
            label = { Text("Message Box") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = showMessageBox
        )

        // Show Message Box Checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = showMessageBox,
                onCheckedChange = onShowMessageBoxChange
            )
            Text(
                text = "Show Message Box",
                modifier = Modifier.clickable { onShowMessageBoxChange(!showMessageBox) }
            )
        }

        // Banner Contents TextField
        OutlinedTextField(
            value = bannerContents,
            onValueChange = onBannerContentsChange,
            label = { Text("Banner Contents") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
            maxLines = 3,
            enabled = showBanner
        )

        // Show Banner Checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = showBanner,
                onCheckedChange = onShowBannerChange
            )
            Text(
                text = "Show Banner",
                modifier = Modifier.clickable { onShowBannerChange(!showBanner) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Password TextField
        OutlinedTextField(
            value = adminPassword,
            onValueChange = onAdminPasswordChange,
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            enabled = usePassword
        )

        // Use Password Checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = usePassword,
                onCheckedChange = onUsePasswordChange
            )
            Text(
                text = "Use Password",
                modifier = Modifier.clickable { onUsePasswordChange(!usePassword) }
            )
        }

        // Save Button
        Button(
            onClick = onSaveDocentText,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3)
            ),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(
                text = "Save Settings",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Start Docent Button
        Button(
            onClick = onStartDocent,
            modifier = Modifier
                .width(250.dp)
                .height(80.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF4CAF50)
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Start Docent",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun JogTab(onJogCommand: (String, Float, Float, Float) -> Unit) {
    var speed by remember { mutableStateOf(0.3f) }  // Robot min speed is 0.3 m/s
    var distance by remember { mutableStateOf(3f) }
    var rotationAngle by remember { mutableStateOf(15f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
            Text(
                text = "Robot Jog Control",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Forward button
            JogButton(
                text = "▲",
                label = "Forward",
                onClick = { onJogCommand("forward", speed, distance, rotationAngle) }
            )

            // CCW, Stop, CW row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { onJogCommand("ccw", speed, distance, rotationAngle) },
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Text(
                        text = "↺\nCCW",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }

                // Stop button (center)
                Button(
                    onClick = { onJogCommand("stop", speed, distance, rotationAngle) },
                    modifier = Modifier.size(80.dp),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Red
                    )
                ) {
                    Text(
                        text = "STOP",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { onJogCommand("cw", speed, distance, rotationAngle) },
                    modifier = Modifier.size(80.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Text(
                        text = "↻\nCW",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Backward button
            JogButton(
                text = "▼",
                label = "Backward",
                onClick = { onJogCommand("backward", speed, distance, rotationAngle) }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Speed slider
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Speed: %.2f m/s".format(speed),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = speed,
                        onValueChange = { speed = it },
                        valueRange = 0.3f..1.0f,  // Robot API: 0.3-1.0 m/s
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("0.3", fontSize = 12.sp, color = Color.Gray)
                        Text("1.0", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Distance slider
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Distance: %.0f cm".format(distance),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = distance,
                        onValueChange = { distance = it },
                        valueRange = 1f..50f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("1 cm", fontSize = 12.sp, color = Color.Gray)
                        Text("50 cm", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Rotation angle slider
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Rotation: %.0f°".format(rotationAngle),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Slider(
                        value = rotationAngle,
                        onValueChange = { rotationAngle = it },
                        valueRange = 5f..45f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("5°", fontSize = 12.sp, color = Color.Gray)
                        Text("45°", fontSize = 12.sp, color = Color.Gray)
                    }
                }
            }
    }
}

@Composable
fun JogButton(
    text: String,
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.size(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF4CAF50)
        )
    ) {
        Text(
            text = text,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun MapTab(
    onGetMapList: () -> Unit,
    onApplyMap: (String) -> Unit,
    onLoadMapImage: () -> Unit,
    onRenameMap: (String, String) -> Unit,
    onDeleteMap: (String) -> Unit,
    onClearMapLog: () -> Unit,
    onToggleMapsList: () -> Unit,
    onToggleMapPointsList: () -> Unit,
    onGetMapPoints: () -> Unit,
    onLoadMapPoints: () -> Unit,
    mapList: List<MapInfo>,
    currentMapName: String,
    mapDisplayData: MapDisplayData
) {
    var selectedMap by remember { mutableStateOf<String?>(null) }
    val scrollState = rememberScrollState()
    var showDebugConsole by remember { mutableStateOf(true) }

    // Dialog states
    var showRenameDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var mapToEdit by remember { mutableStateOf<MapInfo?>(null) }

    // Convert bytes to bitmap
    val bitmap = remember(mapDisplayData.imageBytes) {
        mapDisplayData.imageBytes?.let { bytes ->
            try {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Map Management",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Map Image Display with Points Overlay
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2C2C2C)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    mapDisplayData.isLoading -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Loading map...", color = Color.Gray)
                        }
                    }
                    bitmap != null -> {
                        BoxWithConstraints(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            val containerWidth = constraints.maxWidth.toFloat()
                            val containerHeight = constraints.maxHeight.toFloat()
                            val bitmapWidth = bitmap.width.toFloat()
                            val bitmapHeight = bitmap.height.toFloat()

                            // Calculate scale to fit
                            val scale = minOf(
                                containerWidth / bitmapWidth,
                                containerHeight / bitmapHeight
                            )
                            val scaledWidth = bitmapWidth * scale
                            val scaledHeight = bitmapHeight * scale
                            val offsetX = (containerWidth - scaledWidth) / 2
                            val offsetY = (containerHeight - scaledHeight) / 2

                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Map",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )

                            // Overlay points on map
                            if (mapDisplayData.mapPoints.isNotEmpty() && mapDisplayData.resolution > 0) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val resolution = mapDisplayData.resolution
                                    val originX = mapDisplayData.originX
                                    val originY = mapDisplayData.originY

                                    mapDisplayData.mapPoints.forEach { point ->
                                        // Convert world coordinates to pixel coordinates
                                        val pixelX = ((point.x - originX) / resolution).toFloat()
                                        val pixelY = (bitmapHeight - (point.y - originY) / resolution).toFloat()

                                        // Scale to display coordinates
                                        val displayX = offsetX + pixelX * scale
                                        val displayY = offsetY + pixelY * scale

                                        // Draw point marker
                                        val isCharging = point.type == "charge"
                                        val markerColor = if (isCharging) Color(0xFF4CAF50) else Color(0xFFFF5722)

                                        // Outer circle
                                        drawCircle(
                                            color = markerColor,
                                            radius = 8f,
                                            center = Offset(displayX, displayY)
                                        )
                                        // Inner circle
                                        drawCircle(
                                            color = Color.White,
                                            radius = 4f,
                                            center = Offset(displayX, displayY)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No map loaded",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Click 'Load map' after selecting a map",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

    // Rename Dialog
    if (showRenameDialog && mapToEdit != null) {
        RenameMapDialog(
            currentName = mapToEdit!!.name,
            currentAlias = mapToEdit!!.alias,
            onDismiss = { showRenameDialog = false },
            onConfirm = { newAlias ->
                onRenameMap(mapToEdit!!.name, newAlias)
                showRenameDialog = false
            }
        )
    }

    // Delete Dialog
    if (showDeleteDialog && mapToEdit != null) {
        DeleteMapDialog(
            mapName = mapToEdit!!.alias.ifEmpty { mapToEdit!!.name },
            onDismiss = { showDeleteDialog = false },
            onConfirm = {
                onDeleteMap(mapToEdit!!.name)
                showDeleteDialog = false
            }
        )
    }

        // Current map info
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFE3F2FD)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Current Map: ",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = currentMapName.ifEmpty { "None" },
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1976D2)
                    )
                }
                if (mapDisplayData.width > 0) {
                    Text(
                        text = "Size: ${mapDisplayData.width} x ${mapDisplayData.height}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }
        }

        // Map buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onGetMapList,
                modifier = Modifier.weight(1f)
            ) {
                Text("Get lists")
            }
            Button(
                onClick = onLoadMapImage,
                modifier = Modifier.weight(1f),
                enabled = currentMapName.isNotEmpty() && !mapDisplayData.isLoading
            ) {
                Text("Load map")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Points buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onGetMapPoints,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0))
            ) {
                Text("Get points")
            }
            Button(
                onClick = onLoadMapPoints,
                modifier = Modifier.weight(1f),
                enabled = currentMapName.isNotEmpty() && !mapDisplayData.isLoadingPoints,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0))
            ) {
                Text("Load points")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Collapsible Map list header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleMapsList() }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (mapDisplayData.showMapsList) "▼" else "►",
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "Available Maps (${mapList.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium
            )
        }

        // Collapsible map list content
        AnimatedVisibility(visible = mapDisplayData.showMapsList) {
            Column {
                if (mapList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF5F5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No maps loaded.\nTap 'Get lists' to fetch maps.",
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    ) {
                        mapList.forEachIndexed { index, map ->
                            val mapName = map.name
                            val mapAlias = map.alias
                            val isSelected = selectedMap == mapName
                            val isCurrent = mapName == currentMapName

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedMap = mapName }
                                    .background(
                                        when {
                                            isSelected -> Color(0xFFBBDEFB)
                                            isCurrent -> Color(0xFFE8F5E9)
                                            else -> Color.White
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    // Show alias as primary name if available
                                    Text(
                                        text = if (mapAlias.isNotEmpty()) mapAlias else mapName.take(20),
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                    // Always show the map ID (name) below
                                    Text(
                                        text = "ID: ${mapName.take(20)}${if (mapName.length > 20) "..." else ""}",
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        maxLines = 1
                                    )
                                }

                                // Apply button (hidden for current map)
                                if (!isCurrent) {
                                    Button(
                                        onClick = { onApplyMap(mapName) },
                                        modifier = Modifier.height(28.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFF2196F3)
                                        )
                                    ) {
                                        Text("Apply", fontSize = 11.sp)
                                    }
                                } else {
                                    Text(
                                        text = "Active",
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                }

                                // Rename button
                                IconButton(
                                    onClick = {
                                        mapToEdit = map
                                        showRenameDialog = true
                                    },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Text("✏", fontSize = 14.sp)
                                }

                                // Delete button (disabled for current map)
                                IconButton(
                                    onClick = {
                                        mapToEdit = map
                                        showDeleteDialog = true
                                    },
                                    modifier = Modifier.size(28.dp),
                                    enabled = !isCurrent
                                ) {
                                    Text(
                                        "🗑",
                                        fontSize = 14.sp,
                                        color = if (isCurrent) Color.LightGray else Color.Red
                                    )
                                }
                            }
                            if (index < mapList.size - 1) {
                                Divider()
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Apply map button
                Button(
                    onClick = {
                        selectedMap?.let { onApplyMap(it) }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = selectedMap != null && selectedMap != currentMapName,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4CAF50)
                    )
                ) {
                    Text(
                        text = if (selectedMap != null) "Apply Map" else "Select a Map",
                        fontSize = 16.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Collapsible Points list header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleMapPointsList() }
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (mapDisplayData.showPointsList) "▼" else "►",
                fontSize = 14.sp,
                modifier = Modifier.padding(end = 8.dp)
            )
            Text(
                text = "Available Points (${mapDisplayData.mapPoints.size})",
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF9C27B0)
            )
            if (mapDisplayData.isLoadingPoints) {
                Spacer(modifier = Modifier.width(8.dp))
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    strokeWidth = 2.dp,
                    color = Color(0xFF9C27B0)
                )
            }
        }

        // Collapsible points list content
        AnimatedVisibility(visible = mapDisplayData.showPointsList) {
            Column {
                if (mapDisplayData.mapPoints.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF3E5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No points loaded.\nTap 'Get points' to fetch points.",
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color(0xFF9C27B0), RoundedCornerShape(8.dp))
                    ) {
                        mapDisplayData.mapPoints.forEachIndexed { index, point ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = point.name,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 14.sp,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "Type: ${point.type.ifEmpty { "normal" }} | (${String.format("%.2f", point.x)}, ${String.format("%.2f", point.y)})",
                                        fontSize = 10.sp,
                                        color = Color.Gray,
                                        maxLines = 1
                                    )
                                }
                                // Show charging icon for charge points
                                if (point.type == "charge") {
                                    Text(
                                        text = "🔌",
                                        fontSize = 16.sp,
                                        modifier = Modifier.padding(start = 8.dp)
                                    )
                                }
                            }
                            if (index < mapDisplayData.mapPoints.size - 1) {
                                Divider(color = Color(0xFFE1BEE7))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Debug Console
        val context = LocalContext.current
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (showDebugConsole) "▼ Debug Console" else "► Debug Console",
                fontWeight = FontWeight.Medium,
                modifier = Modifier.clickable { showDebugConsole = !showDebugConsole }
            )
            if (showDebugConsole) {
                Row {
                    TextButton(onClick = {
                        val clipboard = context.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                        val clip = android.content.ClipData.newPlainText("Map Debug Log", mapDisplayData.debugLog)
                        clipboard.setPrimaryClip(clip)
                        android.widget.Toast.makeText(context, "Copied to clipboard", android.widget.Toast.LENGTH_SHORT).show()
                    }) {
                        Text("Copy", color = Color(0xFF2196F3), fontSize = 12.sp)
                    }
                    TextButton(onClick = onClearMapLog) {
                        Text("Clear", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }
        }

        AnimatedVisibility(visible = showDebugConsole) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1E1E1E))
                    .padding(8.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = mapDisplayData.debugLog.ifEmpty { "No log messages yet..." },
                    color = Color(0xFF00FF00),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
fun CommTab(
    mqttState: MqttState,
    httpState: HttpState,
    onMqttConnect: (String, Int) -> Unit,
    onMqttDisconnect: () -> Unit,
    onMqttGetStatus: () -> Unit,
    onHttpGetStatus: () -> Unit,
    onHttpIpChange: (String) -> Unit,
    onHttpIpSave: () -> Unit,
    onClearMqttLog: () -> Unit,
    onClearHttpLog: () -> Unit,
    updateState: UpdateState,
    onCheckForUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onClearUpdateError: () -> Unit,
    onSetGithubPat: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // MQTT Section
        MqttSection(
            mqttState = mqttState,
            onConnect = onMqttConnect,
            onDisconnect = onMqttDisconnect,
            onGetStatus = onMqttGetStatus,
            onClearLog = onClearMqttLog
        )

        Spacer(modifier = Modifier.height(24.dp))

        // HTTP API Section
        HttpApiSection(
            httpState = httpState,
            onGetStatus = onHttpGetStatus,
            onIpChange = onHttpIpChange,
            onIpSave = onHttpIpSave,
            onClearLog = onClearHttpLog
        )

        Spacer(modifier = Modifier.height(24.dp))

        // OTA Update Section
        UpdateSection(
            updateState = updateState,
            onCheckForUpdate = onCheckForUpdate,
            onDownloadUpdate = onDownloadUpdate,
            onClearError = onClearUpdateError,
            onSetGithubPat = onSetGithubPat
        )
    }
}

@Composable
fun MqttSection(
    mqttState: MqttState,
    onConnect: (String, Int) -> Unit,
    onDisconnect: () -> Unit,
    onGetStatus: () -> Unit,
    onClearLog: () -> Unit
) {
    var broker by remember { mutableStateOf(mqttState.broker) }
    var port by remember { mutableStateOf(mqttState.port.toString()) }
    var showDebugConsole by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "MQTT Settings",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (mqttState.isConnected) Color.Green else Color.Red)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (mqttState.isConnected) "Connected" else "Disconnected",
                    fontSize = 14.sp,
                    color = if (mqttState.isConnected) Color.Green else Color.Red
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = broker,
                onValueChange = { broker = it },
                label = { Text("Broker") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = port,
                onValueChange = { port = it },
                label = { Text("Port") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        if (!mqttState.isConnected) {
                            onConnect(broker, port.toIntOrNull() ?: 1883)
                        } else {
                            onDisconnect()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (mqttState.isConnected) Color.Red else Color(0xFF4CAF50)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (mqttState.isConnected) "Disconnect" else "Connect")
                }

                Button(
                    onClick = onGetStatus,
                    enabled = mqttState.isConnected,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Get Status")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (showDebugConsole) "▼ Debug Console" else "► Debug Console",
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { showDebugConsole = !showDebugConsole }
                )
                if (showDebugConsole) {
                    TextButton(onClick = onClearLog) {
                        Text("Clear", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }

            AnimatedVisibility(visible = showDebugConsole) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E1E1E))
                        .padding(8.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = mqttState.debugLog.ifEmpty { "No messages yet..." },
                        color = Color(0xFF00FF00),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun HttpApiSection(
    httpState: HttpState,
    onGetStatus: () -> Unit,
    onIpChange: (String) -> Unit,
    onIpSave: () -> Unit,
    onClearLog: () -> Unit
) {
    val context = LocalContext.current
    var ipAddress by remember { mutableStateOf(httpState.ipAddress) }
    var showDebugConsole by remember { mutableStateOf(true) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "HTTP API Settings",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = ipAddress,
                onValueChange = {
                    ipAddress = it
                    onIpChange(it)
                },
                label = { Text("IP Address") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onIpSave()
                        Toast.makeText(context, "IP address saved", Toast.LENGTH_SHORT).show()
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Save")
                }

                Button(
                    onClick = onGetStatus,
                    modifier = Modifier.weight(1f),
                    enabled = !httpState.isLoading
                ) {
                    if (httpState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = Color.White
                        )
                    } else {
                        Text("Get Status")
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (showDebugConsole) "▼ Debug Console" else "► Debug Console",
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.clickable { showDebugConsole = !showDebugConsole }
                )
                if (showDebugConsole) {
                    TextButton(onClick = onClearLog) {
                        Text("Clear", color = Color.Red, fontSize = 12.sp)
                    }
                }
            }

            AnimatedVisibility(visible = showDebugConsole) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF1E1E1E))
                        .padding(8.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = httpState.debugLog.ifEmpty { "No requests yet..." },
                        color = Color(0xFF00FF00),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
fun UpdateSection(
    updateState: UpdateState,
    onCheckForUpdate: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onClearError: () -> Unit,
    onSetGithubPat: (String) -> Unit
) {
    var showPatInput by remember { mutableStateOf(false) }
    var patInput by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "OTA Update",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (updateState.hasUpdate) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF4CAF50), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Update Available",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Version info
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Current Version", fontSize = 12.sp, color = Color.Gray)
                    Text(
                        updateState.currentVersion.ifEmpty { "Unknown" },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
                if (updateState.latestVersion.isNotEmpty() && updateState.latestVersion != updateState.currentVersion) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Latest Version", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            updateState.latestVersion,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF4CAF50)
                        )
                    }
                }
            }

            // Last checked
            if (updateState.lastChecked > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Last checked: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date(updateState.lastChecked))}",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Error message
            if (updateState.error != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = updateState.error,
                            color = Color(0xFFB71C1C),
                            fontSize = 12.sp,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = onClearError) {
                            Text("Dismiss", fontSize = 12.sp)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Release notes
            if (updateState.hasUpdate && !updateState.releaseNotes.isNullOrBlank()) {
                Text("Release Notes:", fontSize = 14.sp, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFF5F5F5), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = updateState.releaseNotes,
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Download progress
            if (updateState.isDownloading) {
                Column {
                    Text(
                        "Downloading... ${updateState.downloadProgress}%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = updateState.downloadProgress / 100f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (updateState.apkSize > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${(updateState.apkSize * updateState.downloadProgress / 100 / 1024 / 1024)} / ${updateState.apkSize / 1024 / 1024} MB",
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Action buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onCheckForUpdate,
                    enabled = !updateState.isChecking && !updateState.isDownloading,
                    modifier = Modifier.weight(1f)
                ) {
                    if (updateState.isChecking) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(if (updateState.isChecking) "Checking..." else "Check Update")
                }

                if (updateState.hasUpdate && updateState.downloadUrl != null) {
                    Button(
                        onClick = onDownloadUpdate,
                        enabled = !updateState.isDownloading,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Download & Install")
                    }
                }
            }

            // GitHub PAT configuration (collapsed by default)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPatInput = !showPatInput },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (showPatInput) "▼ GitHub Settings" else "► GitHub Settings",
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }

            AnimatedVisibility(visible = showPatInput) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text(
                        "Personal Access Token (for private repos):",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = patInput,
                            onValueChange = { patInput = it },
                            label = { Text("GitHub PAT") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Button(
                            onClick = {
                                onSetGithubPat(patInput)
                                patInput = ""
                            },
                            enabled = patInput.isNotBlank()
                        ) {
                            Text("Save")
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Repo: muntakson/DocentApp",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
fun RenameMapDialog(
    currentName: String,
    currentAlias: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var newAlias by remember { mutableStateOf(currentAlias) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Rename Map") },
        text = {
            Column {
                Text(
                    text = "Map ID: ${currentName.take(30)}${if (currentName.length > 30) "..." else ""}",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
                OutlinedTextField(
                    value = newAlias,
                    onValueChange = { newAlias = it },
                    label = { Text("Alias") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(newAlias) },
                enabled = newAlias.isNotBlank()
            ) {
                Text("Rename")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DeleteMapDialog(
    mapName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Map") },
        text = {
            Column {
                Text("Are you sure you want to delete this map?")
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = mapName,
                    fontWeight = FontWeight.Bold,
                    color = Color.Red
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "This action cannot be undone!",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = onConfirm,
                colors = ButtonDefaults.textButtonColors(contentColor = Color.Red)
            ) {
                Text("Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ScanTab(
    scanState: ScanState,
    onStartScanning: () -> Unit,
    onStopScanning: () -> Unit,
    onSavePoint: (String, Boolean) -> Unit,
    onSaveScannedMap: (String) -> Unit,
    onFetchPositions: () -> Unit,
    onTogglePointsList: () -> Unit
) {
    val scrollState = rememberScrollState()
    var pointName by remember { mutableStateOf("") }
    var isChargingPoint by remember { mutableStateOf(false) }
    var mapAlias by remember { mutableStateOf("") }
    var showDebugConsole by remember { mutableStateOf(true) }

    // Convert bytes to bitmap for map display
    val bitmap = remember(scanState.scanMapBytes) {
        scanState.scanMapBytes?.let { bytes ->
            try {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Map Scanning",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Map Display Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(250.dp)
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2C2C2C)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    scanState.isLoadingMap && bitmap == null -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Loading map...", color = Color.Gray)
                        }
                    }
                    bitmap != null -> {
                        Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Scan Map",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = androidx.compose.ui.layout.ContentScale.Fit
                        )
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No map data",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Start scanning to generate map",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Notice Text Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFFFF3E0)
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "⚠️",
                    fontSize = 24.sp,
                    modifier = Modifier.padding(end = 12.dp)
                )
                Text(
                    text = "비상스톱 버튼을 누르고 로봇을 밀고 다니며 공간을 스캔하세요",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF795548)
                )
            }
        }

        // Start/Stop Button Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Scan Control",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onStartScanning,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = !scanState.isScanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF4CAF50)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Start",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Button(
                        onClick = onStopScanning,
                        modifier = Modifier
                            .weight(1f)
                            .height(56.dp),
                        enabled = scanState.isScanning,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF666666)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Cancel",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (scanState.isScanning) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF4CAF50)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Scanning... Save points/map before Cancel",
                            color = Color(0xFF4CAF50),
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Point Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Add Point",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = pointName,
                    onValueChange = { pointName = it },
                    label = { Text("Point Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChargingPoint,
                        onCheckedChange = { isChargingPoint = it }
                    )
                    Text(
                        text = "Charging Dock",
                        modifier = Modifier.clickable { isChargingPoint = !isChargingPoint }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (pointName.isNotBlank()) {
                            onSavePoint(pointName, isChargingPoint)
                            pointName = ""
                            isChargingPoint = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = pointName.isNotBlank() && scanState.isScanning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF2196F3)
                    )
                ) {
                    Text("Add Point")
                }

                // Saved Points List (collapsible)
                if (scanState.savedPoints.isNotEmpty() || scanState.showPointsList) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Divider()
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onTogglePointsList() }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (scanState.showPointsList) "▼ Saved Points (${scanState.savedPoints.size})"
                                   else "► Saved Points (${scanState.savedPoints.size})",
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = onFetchPositions,
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text("Refresh", fontSize = 12.sp)
                        }
                    }

                    AnimatedVisibility(visible = scanState.showPointsList) {
                        if (scanState.savedPoints.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No points saved yet",
                                    color = Color.Gray
                                )
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            ) {
                                scanState.savedPoints.forEachIndexed { index, point ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                if (point.type == "charge") Color(0xFFE8F5E9) else Color.White
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = point.name,
                                                fontWeight = FontWeight.Medium,
                                                fontSize = 14.sp
                                            )
                                            Text(
                                                text = "(${String.format("%.2f", point.x)}, ${String.format("%.2f", point.y)})",
                                                fontSize = 11.sp,
                                                color = Color.Gray
                                            )
                                        }
                                        Text(
                                            text = when (point.type) {
                                                "charge" -> "⚡ Charging"
                                                "delivery" -> "📍 Delivery"
                                                "normal" -> "📍 Normal"
                                                "production" -> "🏭 Production"
                                                else -> point.type
                                            },
                                            fontSize = 12.sp,
                                            color = if (point.type == "charge") Color(0xFF4CAF50) else Color(0xFF666666),
                                            fontWeight = if (point.type == "charge") FontWeight.Bold else FontWeight.Normal
                                        )
                                    }
                                    if (index < scanState.savedPoints.size - 1) {
                                        Divider()
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Map Save Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Save Map",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = mapAlias,
                    onValueChange = { mapAlias = it },
                    label = { Text("Map Alias (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        onSaveScannedMap(mapAlias)
                        mapAlias = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = scanState.isScanning,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9C27B0)
                    )
                ) {
                    Text("Save Map")
                }
            }
        }

        // Debug Console Section
        val context = LocalContext.current
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.clickable { showDebugConsole = !showDebugConsole },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showDebugConsole) "▼ Debug Console" else "► Debug Console",
                            fontWeight = FontWeight.Medium
                        )
                    }

                    if (showDebugConsole && scanState.debugLog.isNotEmpty()) {
                        Button(
                            onClick = {
                                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val clip = ClipData.newPlainText("Debug Log", scanState.debugLog)
                                clipboard.setPrimaryClip(clip)
                                Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                            },
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text("Copy", fontSize = 12.sp)
                        }
                    }
                }

                AnimatedVisibility(visible = showDebugConsole) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E1E))
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = scanState.debugLog.ifEmpty { "No log messages yet..." },
                            color = Color(0xFF00FF00),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MoveTab(
    moveState: MoveState,
    onLoadMapAndPoints: () -> Unit,
    onSelectPoint: (PointInfo?) -> Unit,
    onNavigateToPoint: () -> Unit,
    onCancelNavigation: () -> Unit,
    onRefreshNavStatus: () -> Unit,
    onClearDebugLog: () -> Unit,
    onSavePoint: (String, Boolean) -> Unit,
    onRefreshPoints: () -> Unit,
    onStartPoseTracking: () -> Unit,
    onStopPoseTracking: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showDebugConsole by remember { mutableStateOf(true) }
    var pointName by remember { mutableStateOf("") }
    var isChargingPoint by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Convert bytes to bitmap for map display
    val bitmap = remember(moveState.mapBytes) {
        moveState.mapBytes?.let { bytes ->
            try {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Navigation",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Map Display with Points Overlay
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2C2C2C)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    moveState.isLoadingMap -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Loading map...", color = Color.Gray)
                        }
                    }
                    bitmap != null -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Map",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                            // Saved Points Overlay
                            if (moveState.points.isNotEmpty()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val mapW = bitmap.width.toFloat()
                                    val mapH = bitmap.height.toFloat()
                                    val canvasW = size.width
                                    val canvasH = size.height

                                    // Calculate scale to fit map in canvas
                                    val scale = minOf(canvasW / mapW, canvasH / mapH)
                                    val imgW = mapW * scale
                                    val imgH = mapH * scale
                                    val imgX = (canvasW - imgW) / 2
                                    val imgY = (canvasH - imgH) / 2

                                    val resolution = moveState.resolution.toFloat()
                                    val originX = moveState.originX.toFloat()
                                    val originY = moveState.originY.toFloat()

                                    // Draw each saved point
                                    moveState.points.forEach { point ->
                                        // Convert world coordinates to pixel coordinates
                                        val pixelX = (point.x.toFloat() - originX) / resolution
                                        val pixelY = mapH - (point.y.toFloat() - originY) / resolution

                                        // Convert to screen coordinates
                                        val screenX = imgX + pixelX * scale
                                        val screenY = imgY + pixelY * scale

                                        // Determine point type
                                        val isCharging = point.type.contains("charge", ignoreCase = true)
                                        val isDelivery = point.type.contains("delivery", ignoreCase = true)
                                        val isSelected = moveState.selectedPoint?.name == point.name

                                        // Draw based on point type
                                        when {
                                            isCharging -> {
                                                // Charging point: thick red circle
                                                drawCircle(
                                                    color = Color.Red,
                                                    radius = 12f,
                                                    center = Offset(screenX, screenY),
                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                                                )
                                                // Inner dot
                                                drawCircle(
                                                    color = Color.Red,
                                                    radius = 4f,
                                                    center = Offset(screenX, screenY)
                                                )
                                            }
                                            isDelivery -> {
                                                // Delivery point: thick yellow circle
                                                drawCircle(
                                                    color = Color.Yellow,
                                                    radius = 12f,
                                                    center = Offset(screenX, screenY),
                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                                                )
                                                // Inner dot
                                                drawCircle(
                                                    color = Color.Yellow,
                                                    radius = 4f,
                                                    center = Offset(screenX, screenY)
                                                )
                                            }
                                            else -> {
                                                // Ordinary point: green filled circle
                                                drawCircle(
                                                    color = Color.Green,
                                                    radius = 8f,
                                                    center = Offset(screenX, screenY)
                                                )
                                            }
                                        }

                                        // Highlight selected point with white border
                                        if (isSelected) {
                                            drawCircle(
                                                color = Color.White,
                                                radius = 15f,
                                                center = Offset(screenX, screenY),
                                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                                            )
                                        }
                                    }
                                }
                            }
                            // AMR Position Arrow Overlay
                            if (moveState.isTrackingPose) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val mapW = bitmap.width.toFloat()
                                    val mapH = bitmap.height.toFloat()
                                    val canvasW = size.width
                                    val canvasH = size.height

                                    // Calculate scale to fit map in canvas (same as Image ContentScale.Fit)
                                    val scale = minOf(canvasW / mapW, canvasH / mapH)
                                    val imgW = mapW * scale
                                    val imgH = mapH * scale
                                    val imgX = (canvasW - imgW) / 2
                                    val imgY = (canvasH - imgH) / 2

                                    // Robot pose from API is in WORLD coordinates (meters)
                                    // Must convert to pixel coordinates using origin and resolution
                                    val resolution = moveState.resolution.toFloat()
                                    val originX = moveState.originX.toFloat()
                                    val originY = moveState.originY.toFloat()

                                    // Convert world coordinates to pixel coordinates in map image
                                    // Same formula as standalone.html
                                    val pixelX = (moveState.currentX.toFloat() - originX) / resolution
                                    val pixelY = mapH - (moveState.currentY.toFloat() - originY) / resolution

                                    // Convert to screen/canvas coordinates
                                    val screenX = imgX + pixelX * scale
                                    val screenY = imgY + pixelY * scale

                                    // Draw arrow pointing in direction of theta
                                    val arrowSize = 25f
                                    // theta is in radians, convert to angle for rotation
                                    // Subtract 90 degrees (PI/2) to align arrow direction
                                    val theta = moveState.currentTheta.toFloat()

                                    // Draw robot position - outer circle (red border)
                                    drawCircle(
                                        color = Color.Red,
                                        radius = 15f,
                                        center = Offset(screenX, screenY)
                                    )
                                    // Inner circle (yellow)
                                    drawCircle(
                                        color = Color.Yellow,
                                        radius = 10f,
                                        center = Offset(screenX, screenY)
                                    )

                                    // Draw direction arrow from center
                                    // In map coordinates, theta=0 points right (east), increases counter-clockwise
                                    // But canvas Y is inverted, so we negate Y component
                                    val arrowTipX = screenX + arrowSize * cos(theta)
                                    val arrowTipY = screenY - arrowSize * sin(theta)

                                    // Arrow line
                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(screenX, screenY),
                                        end = Offset(arrowTipX, arrowTipY),
                                        strokeWidth = 5f
                                    )

                                    // Arrow head
                                    val headLen = 12f
                                    val head1X = arrowTipX - headLen * cos(theta - 0.5f)
                                    val head1Y = arrowTipY + headLen * sin(theta - 0.5f)
                                    val head2X = arrowTipX - headLen * cos(theta + 0.5f)
                                    val head2Y = arrowTipY + headLen * sin(theta + 0.5f)

                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(arrowTipX, arrowTipY),
                                        end = Offset(head1X, head1Y),
                                        strokeWidth = 4f
                                    )
                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(arrowTipX, arrowTipY),
                                        end = Offset(head2X, head2Y),
                                        strokeWidth = 4f
                                    )
                                }
                            }
                            // Click detection overlay for points
                            if (moveState.points.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .pointerInput(moveState.points, moveState.resolution, moveState.originX, moveState.originY) {
                                            detectTapGestures { tapOffset ->
                                                val mapW = bitmap.width.toFloat()
                                                val mapH = bitmap.height.toFloat()
                                                val canvasW = size.width.toFloat()
                                                val canvasH = size.height.toFloat()

                                                val scale = minOf(canvasW / mapW, canvasH / mapH)
                                                val imgX = (canvasW - mapW * scale) / 2
                                                val imgY = (canvasH - mapH * scale) / 2

                                                val resolution = moveState.resolution.toFloat()
                                                val originX = moveState.originX.toFloat()
                                                val originY = moveState.originY.toFloat()

                                                // Find the closest point to the tap
                                                var closestPoint: PointInfo? = null
                                                var minDistance = Float.MAX_VALUE
                                                val tapRadius = 30f // Touch tolerance in pixels

                                                moveState.points.forEach { point ->
                                                    val pixelX = (point.x.toFloat() - originX) / resolution
                                                    val pixelY = mapH - (point.y.toFloat() - originY) / resolution
                                                    val screenX = imgX + pixelX * scale
                                                    val screenY = imgY + pixelY * scale

                                                    val distance = sqrt(
                                                        (tapOffset.x - screenX) * (tapOffset.x - screenX) +
                                                        (tapOffset.y - screenY) * (tapOffset.y - screenY)
                                                    )

                                                    if (distance < tapRadius && distance < minDistance) {
                                                        minDistance = distance
                                                        closestPoint = point
                                                    }
                                                }

                                                // If a point was clicked, select it and navigate
                                                closestPoint?.let { point ->
                                                    onSelectPoint(point)
                                                    onNavigateToPoint()
                                                }
                                            }
                                        }
                                )
                            }
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No map loaded",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Click 'Load Map & Points' to fetch data",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Control Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLoadMapAndPoints,
                modifier = Modifier.weight(1f),
                enabled = !moveState.isLoadingMap && !moveState.isLoadingPoints
            ) {
                Text("Load Map", fontSize = 12.sp)
            }
            Button(
                onClick = {
                    if (moveState.isTrackingPose) {
                        onStopPoseTracking()
                    } else {
                        onStartPoseTracking()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (moveState.isTrackingPose) Color(0xFFFF5722) else Color(0xFF4CAF50)
                )
            ) {
                Text(
                    if (moveState.isTrackingPose) "Stop Track" else "Track AMR",
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onRefreshNavStatus,
                modifier = Modifier.weight(1f),
                enabled = moveState.isNavigating
            ) {
                Text("Status", fontSize = 12.sp)
            }
        }

        // Current Position Display
        if (moveState.isTrackingPose) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AMR Position",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = "X: ${String.format("%.2f", moveState.currentX)}  Y: ${String.format("%.2f", moveState.currentY)}  θ: ${String.format("%.2f", moveState.currentTheta)}",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF1B5E20)
                    )
                }
            }
        }

        // Navigation Status
        if (moveState.isNavigating) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Color(0xFF2196F3)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Navigating...",
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1976D2)
                            )
                            moveState.selectedPoint?.let { point ->
                                Text(
                                    text = "To: ${point.name}",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                        }
                    }
                    Button(
                        onClick = onCancelNavigation,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Red
                        )
                    ) {
                        Text("Cancel")
                    }
                }
            }
        }

        // Selected Point Info
        moveState.selectedPoint?.let { point ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (point.type == "charge") Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Selected: ${point.name}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "(${String.format("%.2f", point.x)}, ${String.format("%.2f", point.y)})",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                            Text(
                                text = if (point.type == "charge") "Charging Dock" else "Type: ${point.type}",
                                fontSize = 12.sp,
                                color = if (point.type == "charge") Color(0xFF4CAF50) else Color(0xFF795548),
                                fontWeight = if (point.type == "charge") FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        Button(
                            onClick = onNavigateToPoint,
                            enabled = !moveState.isNavigating,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (point.type == "charge") Color(0xFF4CAF50) else Color(0xFF2196F3)
                            )
                        ) {
                            Text(if (point.type == "charge") "Go Charge" else "Navigate")
                        }
                    }
                }
            }
        }

        // Add Point Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Add Point",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Text(
                    text = "Push AMR to desired location, then save the point",
                    fontSize = 12.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = pointName,
                    onValueChange = { pointName = it },
                    label = { Text("Point Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = isChargingPoint,
                        onCheckedChange = { isChargingPoint = it }
                    )
                    Text(
                        text = "Charging Dock",
                        modifier = Modifier.clickable { isChargingPoint = !isChargingPoint }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (pointName.isNotBlank()) {
                            onSavePoint(pointName, isChargingPoint)
                            pointName = ""
                            isChargingPoint = false
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = pointName.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF9C27B0)
                    )
                ) {
                    Text("Save Point")
                }
            }
        }

        // Points List
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Points (${moveState.points.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (moveState.isLoadingPoints) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp
                            )
                        }
                        Button(
                            onClick = onRefreshPoints,
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            enabled = !moveState.isLoadingPoints
                        ) {
                            Text("Update", fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (moveState.points.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF5F5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No points loaded.\nClick 'Update' to fetch points.",
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    ) {
                        moveState.points.forEachIndexed { index, point ->
                            val isSelected = moveState.selectedPoint?.name == point.name
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        // Select the point and navigate to it
                                        onSelectPoint(point)
                                        onNavigateToPoint()
                                    }
                                    .background(
                                        when {
                                            isSelected -> Color(0xFFBBDEFB)
                                            point.type == "charge" -> Color(0xFFE8F5E9)
                                            else -> Color.White
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // Point indicator circle
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    isSelected -> Color.Yellow
                                                    point.type == "charge" -> Color(0xFF4CAF50)
                                                    else -> Color(0xFF2196F3)
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = point.name,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "(${String.format("%.2f", point.x)}, ${String.format("%.2f", point.y)})",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = when (point.type) {
                                            "charge" -> "Charging"
                                            "delivery" -> "Delivery"
                                            "normal" -> "Normal"
                                            "production" -> "Production"
                                            else -> point.type
                                        },
                                        fontSize = 12.sp,
                                        color = if (point.type == "charge") Color(0xFF4CAF50) else Color(0xFF666666),
                                        fontWeight = if (point.type == "charge") FontWeight.Bold else FontWeight.Normal
                                    )
                                    if (isSelected) {
                                        Text(
                                            text = "Selected",
                                            fontSize = 10.sp,
                                            color = Color(0xFF2196F3),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            if (index < moveState.points.size - 1) {
                                Divider()
                            }
                        }
                    }
                }
            }
        }

        // Debug Console Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.clickable { showDebugConsole = !showDebugConsole },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showDebugConsole) "▼ Debug Console" else "► Debug Console",
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (showDebugConsole && moveState.debugLog.isNotEmpty()) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Debug Log", moveState.debugLog)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                            ) {
                                Text("Copy", fontSize = 12.sp)
                            }
                            Button(
                                onClick = onClearDebugLog,
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                            ) {
                                Text("Clear", fontSize = 12.sp)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showDebugConsole) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E1E))
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = moveState.debugLog.ifEmpty { "No log messages yet..." },
                            color = Color(0xFF00FF00),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RedlineTab(
    redlineState: RedlineState,
    onLoadMapAndPoints: () -> Unit,
    onLoadRedlines: () -> Unit,
    onStartPoseTracking: () -> Unit,
    onStopPoseTracking: () -> Unit,
    onSetEditing: (Boolean) -> Unit,
    onSetPoint1: (String?) -> Unit,
    onSetPoint2: (String?) -> Unit,
    onSaveRedline: () -> Unit,
    onDeleteRedline: (String) -> Unit,
    onClearDebugLog: () -> Unit
) {
    val scrollState = rememberScrollState()
    var showDebugConsole by remember { mutableStateOf(true) }
    val context = LocalContext.current

    // Convert bytes to bitmap for map display
    val bitmap = remember(redlineState.mapBytes) {
        redlineState.mapBytes?.let { bytes ->
            try {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            } catch (e: Exception) {
                null
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Virtual Walls (Redline)",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Map Display with Points, Redlines, and AMR Overlay
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF2C2C2C)),
                contentAlignment = Alignment.Center
            ) {
                when {
                    redlineState.isLoadingMap -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = Color.White)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Loading map...", color = Color.Gray)
                        }
                    }
                    bitmap != null -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Map",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = androidx.compose.ui.layout.ContentScale.Fit
                            )
                            // Redlines Overlay (draw first so points appear on top)
                            if (redlineState.redlines.isNotEmpty()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val mapW = bitmap.width.toFloat()
                                    val mapH = bitmap.height.toFloat()
                                    val canvasW = size.width
                                    val canvasH = size.height

                                    val scale = minOf(canvasW / mapW, canvasH / mapH)
                                    val imgW = mapW * scale
                                    val imgH = mapH * scale
                                    val imgX = (canvasW - imgW) / 2
                                    val imgY = (canvasH - imgH) / 2

                                    val resolution = redlineState.resolution.toFloat()
                                    val originX = redlineState.originX.toFloat()
                                    val originY = redlineState.originY.toFloat()

                                    // Draw each redline as a thick red line
                                    redlineState.redlines.forEach { redline ->
                                        val p1PixelX = (redline.point1.x.toFloat() - originX) / resolution
                                        val p1PixelY = mapH - (redline.point1.y.toFloat() - originY) / resolution
                                        val p1ScreenX = imgX + p1PixelX * scale
                                        val p1ScreenY = imgY + p1PixelY * scale

                                        val p2PixelX = (redline.point2.x.toFloat() - originX) / resolution
                                        val p2PixelY = mapH - (redline.point2.y.toFloat() - originY) / resolution
                                        val p2ScreenX = imgX + p2PixelX * scale
                                        val p2ScreenY = imgY + p2PixelY * scale

                                        // Draw thick red line
                                        drawLine(
                                            color = Color.Red,
                                            start = Offset(p1ScreenX, p1ScreenY),
                                            end = Offset(p2ScreenX, p2ScreenY),
                                            strokeWidth = 6f
                                        )

                                        // Draw endpoints as small red circles
                                        drawCircle(
                                            color = Color.Red,
                                            radius = 8f,
                                            center = Offset(p1ScreenX, p1ScreenY)
                                        )
                                        drawCircle(
                                            color = Color.Red,
                                            radius = 8f,
                                            center = Offset(p2ScreenX, p2ScreenY)
                                        )
                                    }
                                }
                            }
                            // Points Overlay
                            if (redlineState.points.isNotEmpty()) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val mapW = bitmap.width.toFloat()
                                    val mapH = bitmap.height.toFloat()
                                    val canvasW = size.width
                                    val canvasH = size.height

                                    val scale = minOf(canvasW / mapW, canvasH / mapH)
                                    val imgW = mapW * scale
                                    val imgH = mapH * scale
                                    val imgX = (canvasW - imgW) / 2
                                    val imgY = (canvasH - imgH) / 2

                                    val resolution = redlineState.resolution.toFloat()
                                    val originX = redlineState.originX.toFloat()
                                    val originY = redlineState.originY.toFloat()

                                    // Draw each saved point
                                    redlineState.points.forEach { point ->
                                        val pixelX = (point.x.toFloat() - originX) / resolution
                                        val pixelY = mapH - (point.y.toFloat() - originY) / resolution
                                        val screenX = imgX + pixelX * scale
                                        val screenY = imgY + pixelY * scale

                                        val isCharging = point.type.contains("charge", ignoreCase = true)
                                        val isSelected = point.name == redlineState.editPoint1Name ||
                                                        point.name == redlineState.editPoint2Name

                                        // Draw point based on type
                                        when {
                                            isCharging -> {
                                                drawCircle(
                                                    color = Color.Red,
                                                    radius = 10f,
                                                    center = Offset(screenX, screenY),
                                                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                                                )
                                                drawCircle(
                                                    color = Color.Red,
                                                    radius = 3f,
                                                    center = Offset(screenX, screenY)
                                                )
                                            }
                                            else -> {
                                                drawCircle(
                                                    color = Color.Green,
                                                    radius = 6f,
                                                    center = Offset(screenX, screenY)
                                                )
                                            }
                                        }

                                        // Highlight selected points with white border
                                        if (isSelected) {
                                            drawCircle(
                                                color = Color.White,
                                                radius = 12f,
                                                center = Offset(screenX, screenY),
                                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
                                            )
                                        }
                                    }
                                }
                            }
                            // AMR Position Arrow Overlay
                            if (redlineState.isTrackingPose) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val mapW = bitmap.width.toFloat()
                                    val mapH = bitmap.height.toFloat()
                                    val canvasW = size.width
                                    val canvasH = size.height

                                    val scale = minOf(canvasW / mapW, canvasH / mapH)
                                    val imgW = mapW * scale
                                    val imgH = mapH * scale
                                    val imgX = (canvasW - imgW) / 2
                                    val imgY = (canvasH - imgH) / 2

                                    val resolution = redlineState.resolution.toFloat()
                                    val originX = redlineState.originX.toFloat()
                                    val originY = redlineState.originY.toFloat()

                                    val pixelX = (redlineState.currentX.toFloat() - originX) / resolution
                                    val pixelY = mapH - (redlineState.currentY.toFloat() - originY) / resolution
                                    val screenX = imgX + pixelX * scale
                                    val screenY = imgY + pixelY * scale

                                    val arrowSize = 25f
                                    val theta = redlineState.currentTheta.toFloat()

                                    // Draw robot position
                                    drawCircle(
                                        color = Color.Red,
                                        radius = 15f,
                                        center = Offset(screenX, screenY)
                                    )
                                    drawCircle(
                                        color = Color.Yellow,
                                        radius = 10f,
                                        center = Offset(screenX, screenY)
                                    )

                                    // Draw direction arrow
                                    val arrowTipX = screenX + arrowSize * cos(theta)
                                    val arrowTipY = screenY - arrowSize * sin(theta)

                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(screenX, screenY),
                                        end = Offset(arrowTipX, arrowTipY),
                                        strokeWidth = 5f
                                    )

                                    val headLen = 12f
                                    val head1X = arrowTipX - headLen * cos(theta - 0.5f)
                                    val head1Y = arrowTipY + headLen * sin(theta - 0.5f)
                                    val head2X = arrowTipX - headLen * cos(theta + 0.5f)
                                    val head2Y = arrowTipY + headLen * sin(theta + 0.5f)

                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(arrowTipX, arrowTipY),
                                        end = Offset(head1X, head1Y),
                                        strokeWidth = 4f
                                    )
                                    drawLine(
                                        color = Color.Red,
                                        start = Offset(arrowTipX, arrowTipY),
                                        end = Offset(head2X, head2Y),
                                        strokeWidth = 4f
                                    )
                                }
                            }
                        }
                    }
                    else -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "No map loaded",
                                color = Color.Gray,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Click 'Load Map' to fetch data",
                                color = Color.Gray,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Control Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLoadMapAndPoints,
                modifier = Modifier.weight(1f),
                enabled = !redlineState.isLoadingMap && !redlineState.isLoadingPoints
            ) {
                Text("Load Map", fontSize = 12.sp)
            }
            Button(
                onClick = {
                    if (redlineState.isTrackingPose) {
                        onStopPoseTracking()
                    } else {
                        onStartPoseTracking()
                    }
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (redlineState.isTrackingPose) Color(0xFFFF5722) else Color(0xFF4CAF50)
                )
            ) {
                Text(
                    if (redlineState.isTrackingPose) "Stop Track" else "Track AMR",
                    fontSize = 12.sp
                )
            }
            Button(
                onClick = onLoadRedlines,
                modifier = Modifier.weight(1f),
                enabled = !redlineState.isLoadingRedlines
            ) {
                Text("Load Redlines", fontSize = 11.sp)
            }
        }

        // Current Position Display
        if (redlineState.isTrackingPose) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF4CAF50))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AMR Position",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Text(
                        text = "X: ${String.format("%.2f", redlineState.currentX)}  Y: ${String.format("%.2f", redlineState.currentY)}  θ: ${String.format("%.2f", redlineState.currentTheta)}",
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF1B5E20)
                    )
                }
            }
        }

        // Redlines List
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Redlines (${redlineState.redlines.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (redlineState.isLoadingRedlines) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (redlineState.redlines.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF5F5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No virtual walls set.\nClick 'Add Redline' to create one.",
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    ) {
                        redlineState.redlines.forEachIndexed { index, redline ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .background(Color.Red, RoundedCornerShape(2.dp))
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = "Wall #${index + 1}",
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "(${String.format("%.1f", redline.point1.x)}, ${String.format("%.1f", redline.point1.y)}) → (${String.format("%.1f", redline.point2.x)}, ${String.format("%.1f", redline.point2.y)})",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                Button(
                                    onClick = { onDeleteRedline(redline.id) },
                                    modifier = Modifier.height(32.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                                ) {
                                    Text("Delete", fontSize = 11.sp)
                                }
                            }
                            if (index < redlineState.redlines.size - 1) {
                                Divider()
                            }
                        }
                    }
                }
            }
        }

        // Add Redline Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Add Redline",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { onSetEditing(!redlineState.isEditing) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (redlineState.isEditing) Color.Gray else Color(0xFFFF5722)
                        )
                    ) {
                        Text(if (redlineState.isEditing) "Cancel" else "Add Redline")
                    }
                }

                AnimatedVisibility(visible = redlineState.isEditing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 16.dp)
                    ) {
                        Text(
                            text = "Select two points to create a virtual wall:",
                            fontSize = 12.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        // Point 1 Selection
                        Text(
                            text = "Point 1: ${redlineState.editPoint1Name ?: "Not selected"}",
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        ) {
                            items(redlineState.points) { point ->
                                val isSelected = point.name == redlineState.editPoint1Name
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSetPoint1(point.name) }
                                        .background(if (isSelected) Color(0xFFFFCDD2) else Color.White)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(point.name, fontSize = 14.sp)
                                    Text(
                                        "(${String.format("%.1f", point.x)}, ${String.format("%.1f", point.y)})",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Point 2 Selection
                        Text(
                            text = "Point 2: ${redlineState.editPoint2Name ?: "Not selected"}",
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                        ) {
                            items(redlineState.points) { point ->
                                val isSelected = point.name == redlineState.editPoint2Name
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSetPoint2(point.name) }
                                        .background(if (isSelected) Color(0xFFFFCDD2) else Color.White)
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(point.name, fontSize = 14.sp)
                                    Text(
                                        "(${String.format("%.1f", point.x)}, ${String.format("%.1f", point.y)})",
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = onSaveRedline,
                            modifier = Modifier.fillMaxWidth(),
                            enabled = redlineState.editPoint1Name != null &&
                                     redlineState.editPoint2Name != null &&
                                     !redlineState.isSavingRedline,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Red
                            )
                        ) {
                            if (redlineState.isSavingRedline) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Text("Save Virtual Wall")
                            }
                        }
                    }
                }
            }
        }

        // Points List
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Points (${redlineState.points.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (redlineState.isLoadingPoints) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (redlineState.points.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF5F5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No points loaded.\nClick 'Load Map' to fetch points.",
                            textAlign = TextAlign.Center,
                            color = Color.Gray
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                    ) {
                        redlineState.points.take(10).forEachIndexed { index, point ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(Color.White)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    point.type == "charge" -> Color(0xFF4CAF50)
                                                    else -> Color(0xFF2196F3)
                                                }
                                            )
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = point.name,
                                        fontSize = 14.sp
                                    )
                                }
                                Text(
                                    text = "(${String.format("%.1f", point.x)}, ${String.format("%.1f", point.y)})",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }
                            if (index < minOf(9, redlineState.points.size - 1)) {
                                Divider()
                            }
                        }
                        if (redlineState.points.size > 10) {
                            Text(
                                text = "...and ${redlineState.points.size - 10} more points",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                color = Color.Gray
                            )
                        }
                    }
                }
            }
        }

        // Debug Console Section
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.clickable { showDebugConsole = !showDebugConsole },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (showDebugConsole) "▼ Debug Console" else "► Debug Console",
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (showDebugConsole && redlineState.debugLog.isNotEmpty()) {
                            Button(
                                onClick = {
                                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    val clip = ClipData.newPlainText("Debug Log", redlineState.debugLog)
                                    clipboard.setPrimaryClip(clip)
                                    Toast.makeText(context, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                            ) {
                                Text("Copy", fontSize = 12.sp)
                            }
                            Button(
                                onClick = onClearDebugLog,
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                            ) {
                                Text("Clear", fontSize = 12.sp)
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = showDebugConsole) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1E1E1E))
                            .padding(8.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Text(
                            text = redlineState.debugLog.ifEmpty { "No log messages yet..." },
                            color = Color(0xFF00FF00),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ZoneTab(
    zoneState: ZoneState,
    onLoadPoints: () -> Unit,
    onAddZone: () -> Unit,
    onUpdateZone: (ZoneInfo) -> Unit,
    onDeleteZone: (String) -> Unit,
    onSetSelectingPoint: (String?) -> Unit,
    onAssignPoint: (String, String) -> Unit,
    onSpeak: (String) -> Unit,
    onSaveZones: () -> Unit,
    onLoadZones: () -> Unit,
    onResetZones: () -> Unit,
    onToggleCollapsed: () -> Unit,
    onPlayVideo: (String) -> Unit,
    onStopVideo: () -> Unit
) {
    val scrollState = rememberScrollState()

    // Get points that are assigned to zones for highlighting
    val assignedPointNames = zoneState.zones.mapNotNull {
        it.pointName.takeIf { name -> name.isNotEmpty() }
    }.toSet()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        // Title and Save/Load buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Zone Management",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onSaveZones,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50))
                ) {
                    Text("Save")
                }
                Button(
                    onClick = onLoadZones,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3))
                ) {
                    Text("Load")
                }
                Button(
                    onClick = onResetZones,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800))
                ) {
                    Text("Reset")
                }
            }
        }

        // Points List Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Points (${zoneState.points.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onLoadPoints,
                        enabled = !zoneState.isLoadingPoints
                    ) {
                        if (zoneState.isLoadingPoints) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Update")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (zoneState.points.isEmpty()) {
                    Text(
                        text = "No points loaded. Click 'Update' to fetch.",
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 200.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            .verticalScroll(rememberScrollState())
                    ) {
                        zoneState.points.forEachIndexed { index, point ->
                            val isAssignedToZone = assignedPointNames.contains(point.name)
                            val isSelecting = zoneState.selectingPointForZoneId != null

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = isSelecting) {
                                        zoneState.selectingPointForZoneId?.let { zoneId ->
                                            onAssignPoint(zoneId, point.name)
                                        }
                                    }
                                    .background(
                                        when {
                                            isSelecting -> Color(0xFFE3F2FD)
                                            isAssignedToZone -> Color(0xFFE8F5E9)
                                            else -> Color.White
                                        }
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Zone indicator
                                if (isAssignedToZone) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF4CAF50))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                }

                                Text(
                                    text = point.name,
                                    fontWeight = if (isAssignedToZone) FontWeight.Bold else FontWeight.Normal,
                                    modifier = Modifier.weight(1f)
                                )

                                if (isAssignedToZone) {
                                    Text(
                                        text = "Zone",
                                        fontSize = 12.sp,
                                        color = Color(0xFF4CAF50),
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            if (index < zoneState.points.size - 1) {
                                Divider()
                            }
                        }
                    }
                }
            }
        }

        // Zones List Section (Collapsible)
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header row with collapse toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleCollapsed() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (zoneState.isZoneListCollapsed) "+" else "-",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Zones (${zoneState.zones.size})",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(onClick = onAddZone) {
                        Text("+ Add Zone")
                    }
                }

                // Collapsible content
                if (!zoneState.isZoneListCollapsed) {
                    Spacer(modifier = Modifier.height(12.dp))

                    if (zoneState.zones.isEmpty()) {
                        Text(
                            text = "No zones created. Click '+ Add Zone' to create one.",
                            color = Color.Gray,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    } else {
                        zoneState.zones.forEach { zone ->
                            ZoneEditCard(
                                zone = zone,
                                isSelectingPoint = zoneState.selectingPointForZoneId == zone.id,
                                onUpdateZone = onUpdateZone,
                                onDeleteZone = { onDeleteZone(zone.id) },
                                onSelectPoint = { onSetSelectingPoint(zone.id) },
                                onCancelSelectPoint = { onSetSelectingPoint(null) },
                                onSpeak = onSpeak,
                                onPlayVideo = onPlayVideo
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ZoneEditCard(
    zone: ZoneInfo,
    isSelectingPoint: Boolean,
    onUpdateZone: (ZoneInfo) -> Unit,
    onDeleteZone: () -> Unit,
    onSelectPoint: () -> Unit,
    onCancelSelectPoint: () -> Unit,
    onSpeak: (String) -> Unit,
    onPlayVideo: (String) -> Unit
) {
    var name by remember(zone.id) { mutableStateOf(zone.name) }
    var speech by remember(zone.id) { mutableStateOf(zone.speech) }
    var videoUrl by remember(zone.id) { mutableStateOf(zone.videoUrl) }
    var stayTimeText by remember(zone.id) { mutableStateOf(zone.stayTime.toString()) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelectingPoint) Color(0xFFE3F2FD) else Color(0xFFF5F5F5)
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            // Zone Name
            OutlinedTextField(
                value = name,
                onValueChange = {
                    name = it
                    onUpdateZone(zone.copy(name = it))
                },
                label = { Text("Zone Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Point Assignment
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Point: ",
                    fontWeight = FontWeight.Medium
                )
                if (zone.pointName.isNotEmpty()) {
                    Text(
                        text = zone.pointName,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    Text(
                        text = "(Not assigned)",
                        color = Color.Gray,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isSelectingPoint) {
                    Button(
                        onClick = onCancelSelectPoint,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Gray)
                    ) {
                        Text("Cancel", fontSize = 12.sp)
                    }
                } else {
                    Button(onClick = onSelectPoint) {
                        Text("Select", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Speech Text or MP3 URL
            OutlinedTextField(
                value = speech,
                onValueChange = {
                    speech = it
                    onUpdateZone(zone.copy(speech = it))
                },
                label = { Text("Speech Text or MP3 URL") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                maxLines = 4,
                placeholder = { Text("Enter text for TTS or https://...mp3 URL") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Play Audio and Play Video buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSpeak(speech) },
                    enabled = speech.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2196F3)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (speech.trim().startsWith("http")) "Play MP3" else "Speak")
                }
                Button(
                    onClick = { onPlayVideo(videoUrl) },
                    enabled = videoUrl.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0)),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Play Video")
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Video URL
            OutlinedTextField(
                value = videoUrl,
                onValueChange = {
                    videoUrl = it
                    onUpdateZone(zone.copy(videoUrl = it))
                },
                label = { Text("Video URL") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("https://example.com/video.mp4") }
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Stay Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = stayTimeText,
                    onValueChange = { newValue ->
                        // Only allow digits
                        val filtered = newValue.filter { it.isDigit() }
                        stayTimeText = filtered
                        val seconds = filtered.toIntOrNull() ?: 10
                        // Clamp between 10 and 1800 (30 minutes)
                        val clamped = seconds.coerceIn(10, 1800)
                        onUpdateZone(zone.copy(stayTime = clamped))
                    },
                    label = { Text("Stay Time (s)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    supportingText = { Text("10s - 30min (1800s)") }
                )
                Spacer(modifier = Modifier.width(8.dp))
                // Display formatted time
                val seconds = stayTimeText.toIntOrNull() ?: 10
                val minutes = seconds / 60
                val secs = seconds % 60
                Text(
                    text = if (minutes > 0) "${minutes}m ${secs}s" else "${secs}s",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.width(60.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Delete button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(
                    onClick = onDeleteZone,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Delete Zone")
                }
            }
        }
    }
}

@Composable
fun RouteTab(
    routeState: RouteState,
    onLoadPoints: () -> Unit,
    onLoadMap: () -> Unit,
    onAddRoute: (String) -> Unit,
    onSelectRoute: (RouteInfo?) -> Unit,
    onUpdateRoute: (RouteInfo) -> Unit,
    onDeleteRoute: (String) -> Unit,
    onAddPointToRoute: (String) -> Unit,
    onRemovePointFromRoute: (Int) -> Unit,
    onMovePointInRoute: (Int, Int) -> Unit,
    onStartExecution: () -> Unit,
    onStopExecution: () -> Unit,
    onToggleEditingCollapsed: () -> Unit,
    onToggleDebugCollapsed: () -> Unit,
    onClearDebugLog: () -> Unit,
    getZoneForPoint: (String) -> ZoneInfo?,
    isChargingPoint: (String) -> Boolean
) {
    val scrollState = rememberScrollState()
    var newRouteName by remember { mutableStateOf("") }
    val debugScrollState = rememberScrollState()

    // Auto-scroll debug log to bottom
    LaunchedEffect(routeState.debugLog) {
        debugScrollState.animateScrollTo(debugScrollState.maxValue)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(scrollState)
    ) {
        Text(
            text = "Route Management",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Progress Bars Section (shown when navigating)
        if (routeState.isNavigating) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Navigation in Progress",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100)
                        )
                        Button(
                            onClick = onStopExecution,
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Stop")
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Current point info
                    Text(
                        text = "Target: ${routeState.targetPointName}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Point ${routeState.currentPointIndex + 1} of ${routeState.editingRoute?.points?.size ?: 0}",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Point-to-point progress
                    Text(
                        text = "Point Progress: ${(routeState.pointProgress * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    LinearProgressIndicator(
                        progress = routeState.pointProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF4CAF50),
                        trackColor = Color(0xFFE0E0E0)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Sequence progress
                    Text(
                        text = "Route Progress: ${(routeState.sequenceProgress * 100).toInt()}%",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    LinearProgressIndicator(
                        progress = routeState.sequenceProgress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = Color(0xFF2196F3),
                        trackColor = Color(0xFFE0E0E0)
                    )

                    // Stay countdown (shown when at a zone)
                    if (routeState.isStaying && routeState.stayTotalSeconds > 0) {
                        Spacer(modifier = Modifier.height(12.dp))

                        val minutes = routeState.stayRemainingSeconds / 60
                        val seconds = routeState.stayRemainingSeconds % 60
                        val timeText = if (minutes > 0) "${minutes}m ${seconds}s" else "${seconds}s"
                        val stayProgress = 1f - (routeState.stayRemainingSeconds.toFloat() / routeState.stayTotalSeconds.toFloat())

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Staying at Zone",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9C27B0)
                            )
                            Text(
                                text = timeText,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF9C27B0)
                            )
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        LinearProgressIndicator(
                            progress = stayProgress,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(5.dp)),
                            color = Color(0xFF9C27B0),
                            trackColor = Color(0xFFE1BEE7)
                        )
                    }
                }
            }
        }

        // Map Display Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Map",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onLoadMap,
                        enabled = !routeState.isLoadingMap && !routeState.isNavigating
                    ) {
                        if (routeState.isLoadingMap) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Load Map")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Map image display
                if (routeState.mapBytes != null) {
                    val bitmap = remember(routeState.mapBytes) {
                        BitmapFactory.decodeByteArray(routeState.mapBytes, 0, routeState.mapBytes.size)
                    }
                    if (bitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                                .background(Color(0xFFF0F0F0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Active Map",
                                modifier = Modifier.fillMaxSize()
                            )
                            // Overlay points on map
                            if (routeState.points.isNotEmpty() && routeState.mapWidth > 0) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val scaleX = size.width / routeState.mapWidth
                                    val scaleY = size.height / routeState.mapHeight
                                    val scale = minOf(scaleX, scaleY)
                                    val offsetX = (size.width - routeState.mapWidth * scale) / 2
                                    val offsetY = (size.height - routeState.mapHeight * scale) / 2

                                    routeState.points.forEach { point ->
                                        // Convert world coords to pixel coords
                                        val pixelX = ((point.x - routeState.originX) / routeState.resolution).toFloat()
                                        val pixelY = ((routeState.mapHeight - (point.y - routeState.originY) / routeState.resolution)).toFloat()
                                        val screenX = offsetX + pixelX * scale
                                        val screenY = offsetY + pixelY * scale

                                        // Check if point is in route
                                        val isInRoute = routeState.editingRoute?.points?.contains(point.name) == true
                                        val pointColor = if (isInRoute) Color(0xFF4CAF50) else Color(0xFF2196F3)

                                        drawCircle(
                                            color = pointColor,
                                            radius = if (isInRoute) 8f else 5f,
                                            center = Offset(screenX, screenY)
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = "${routeState.mapWidth}x${routeState.mapHeight} | Points shown: ${routeState.points.size}",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF5F5F5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Click 'Load Map' to display the active map",
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        // Points List Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Available Points (${routeState.points.size})",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = onLoadPoints,
                        enabled = !routeState.isLoadingPoints && !routeState.isNavigating
                    ) {
                        if (routeState.isLoadingPoints) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Update")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (routeState.points.isEmpty()) {
                    Text(
                        text = "No points loaded. Click 'Update' to fetch.",
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 16.dp)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 150.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                            .verticalScroll(rememberScrollState())
                    ) {
                        routeState.points.forEachIndexed { index, point ->
                            val isInRoute = routeState.editingRoute?.points?.contains(point.name) == true
                            val zone = getZoneForPoint(point.name)
                            val isCharging = point.type == "charge"

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = routeState.editingRoute != null && !routeState.isNavigating) {
                                        if (!isInRoute) {
                                            onAddPointToRoute(point.name)
                                        }
                                    }
                                    .background(
                                        if (isInRoute) Color(0xFFE8F5E9) else Color.White
                                    )
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Point name and attributes
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = point.name,
                                            fontWeight = if (isInRoute) FontWeight.Bold else FontWeight.Normal
                                        )
                                        // Attribute badges
                                        if (zone != null) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Zone",
                                                fontSize = 10.sp,
                                                color = Color.White,
                                                modifier = Modifier
                                                    .background(Color(0xFF9C27B0), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (isCharging) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Charge",
                                                fontSize = 10.sp,
                                                color = Color.White,
                                                modifier = Modifier
                                                    .background(Color(0xFFFF9800), RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    // Zone attribute icons
                                    if (zone != null) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Text(
                                                text = zone.name,
                                                fontSize = 10.sp,
                                                color = Color(0xFF7B1FA2)
                                            )
                                            // Speech icon
                                            if (zone.speech.isNotBlank()) {
                                                Text(
                                                    text = "\uD83D\uDDE3",  // Speaking head emoji
                                                    fontSize = 12.sp
                                                )
                                            }
                                            // Video icon
                                            if (zone.videoUrl.isNotBlank()) {
                                                Text(
                                                    text = "\uD83C\uDFA5",  // Movie camera emoji
                                                    fontSize = 12.sp
                                                )
                                            }
                                            // Time icon with stay time
                                            if (zone.stayTime > 0) {
                                                val stayMinutes = zone.stayTime / 60
                                                val staySeconds = zone.stayTime % 60
                                                val stayText = if (stayMinutes > 0) "${stayMinutes}m${staySeconds}s" else "${staySeconds}s"
                                                Text(
                                                    text = "\u23F1$stayText",  // Stopwatch emoji
                                                    fontSize = 10.sp,
                                                    color = Color(0xFF7B1FA2)
                                                )
                                            }
                                        }
                                    }
                                }

                                // Status indicator
                                if (isInRoute) {
                                    Text(
                                        text = "In Route",
                                        fontSize = 12.sp,
                                        color = Color(0xFF4CAF50)
                                    )
                                } else if (routeState.editingRoute != null && !routeState.isNavigating) {
                                    Text(
                                        text = "+ Add",
                                        fontSize = 12.sp,
                                        color = Color(0xFF2196F3)
                                    )
                                }
                            }

                            if (index < routeState.points.size - 1) {
                                Divider()
                            }
                        }
                    }
                }
            }
        }

        // Routes Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Routes (${routeState.routes.size})",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Add new route
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = newRouteName,
                        onValueChange = { newRouteName = it },
                        label = { Text("New Route Name") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        enabled = !routeState.isNavigating
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (newRouteName.isNotBlank()) {
                                onAddRoute(newRouteName)
                                newRouteName = ""
                            }
                        },
                        enabled = newRouteName.isNotBlank() && !routeState.isNavigating
                    ) {
                        Text("Add")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Route list
                if (routeState.routes.isEmpty()) {
                    Text(
                        text = "No routes created yet.",
                        color = Color.Gray,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                } else {
                    routeState.routes.forEach { route ->
                        val isEditing = routeState.editingRoute?.id == route.id

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !routeState.isNavigating) { onSelectRoute(route) }
                                .background(
                                    if (isEditing) Color(0xFFBBDEFB) else Color(0xFFF5F5F5)
                                )
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = route.name,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${route.points.size} points",
                                    fontSize = 12.sp,
                                    color = Color.Gray
                                )
                            }

                            if (isEditing) {
                                Text(
                                    text = "Editing",
                                    color = Color(0xFF2196F3),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }

                            IconButton(
                                onClick = { onDeleteRoute(route.id) },
                                enabled = !routeState.isNavigating
                            ) {
                                Text("X", color = if (routeState.isNavigating) Color.Gray else Color.Red, fontSize = 18.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // Route Editor Section (Collapsible)
        if (routeState.editingRoute != null) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header with collapse toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleEditingCollapsed() },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (routeState.isEditingCollapsed) "+" else "-",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = "Editing: ${routeState.editingRoute.name}",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${routeState.editingRoute.points.size} points",
                            fontSize = 14.sp,
                            color = Color.Gray
                        )
                    }

                    // Expanded content
                    AnimatedVisibility(visible = !routeState.isEditingCollapsed) {
                        Column {
                            Spacer(modifier = Modifier.height(8.dp))

                            // Action buttons: Save and Start
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onUpdateRoute(routeState.editingRoute) },
                                    modifier = Modifier.weight(1f),
                                    enabled = !routeState.isNavigating
                                ) {
                                    Text("Save Route")
                                }
                                Button(
                                    onClick = onStartExecution,
                                    modifier = Modifier.weight(1f),
                                    enabled = routeState.editingRoute.points.isNotEmpty() && !routeState.isNavigating,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4CAF50)
                                    )
                                ) {
                                    Text("Start")
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Click points above to add. Reorder below:",
                                fontSize = 12.sp,
                                color = Color.Gray
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            if (routeState.editingRoute.points.isEmpty()) {
                                Text(
                                    text = "No points in this route. Click points above to add.",
                                    color = Color.Gray,
                                    modifier = Modifier.padding(vertical = 16.dp)
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, Color.LightGray, RoundedCornerShape(8.dp))
                                ) {
                                    routeState.editingRoute.points.forEachIndexed { index, pointName ->
                                        val zone = getZoneForPoint(pointName)
                                        val isCharging = isChargingPoint(pointName)
                                        val isCurrentTarget = routeState.isNavigating &&
                                                routeState.currentPointIndex == index

                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    when {
                                                        isCurrentTarget -> Color(0xFFFFF9C4)
                                                        else -> Color.White
                                                    }
                                                )
                                                .padding(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            // Order number with progress indicator
                                            Box(
                                                modifier = Modifier.width(30.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (isCurrentTarget) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(20.dp),
                                                        strokeWidth = 2.dp,
                                                        color = Color(0xFFFF9800)
                                                    )
                                                } else {
                                                    Text(
                                                        text = "${index + 1}",
                                                        fontWeight = FontWeight.Bold,
                                                        textAlign = TextAlign.Center
                                                    )
                                                }
                                            }

                                            // Point name and attributes
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text(
                                                        text = pointName,
                                                        fontWeight = if (isCurrentTarget) FontWeight.Bold else FontWeight.Normal
                                                    )
                                                    if (zone != null) {
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text(
                                                            text = "Zone",
                                                            fontSize = 10.sp,
                                                            color = Color.White,
                                                            modifier = Modifier
                                                                .background(Color(0xFF9C27B0), RoundedCornerShape(4.dp))
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    if (isCharging) {
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text(
                                                            text = "Charge",
                                                            fontSize = 10.sp,
                                                            color = Color.White,
                                                            modifier = Modifier
                                                                .background(Color(0xFFFF9800), RoundedCornerShape(4.dp))
                                                                .padding(horizontal = 4.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                // Zone attribute icons
                                                if (zone != null) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Text(
                                                            text = zone.name,
                                                            fontSize = 10.sp,
                                                            color = Color(0xFF7B1FA2)
                                                        )
                                                        // Speech icon
                                                        if (zone.speech.isNotBlank()) {
                                                            Text(
                                                                text = "\uD83D\uDDE3",  // Speaking head emoji
                                                                fontSize = 12.sp
                                                            )
                                                        }
                                                        // Video icon
                                                        if (zone.videoUrl.isNotBlank()) {
                                                            Text(
                                                                text = "\uD83C\uDFA5",  // Movie camera emoji
                                                                fontSize = 12.sp
                                                            )
                                                        }
                                                        // Time icon with stay time
                                                        if (zone.stayTime > 0) {
                                                            val stayMinutes = zone.stayTime / 60
                                                            val staySeconds = zone.stayTime % 60
                                                            val stayText = if (stayMinutes > 0) "${stayMinutes}m${staySeconds}s" else "${staySeconds}s"
                                                            Text(
                                                                text = "\u23F1$stayText",  // Stopwatch emoji
                                                                fontSize = 10.sp,
                                                                color = Color(0xFF7B1FA2)
                                                            )
                                                        }
                                                    }
                                                }
                                            }

                                            // Move up button
                                            IconButton(
                                                onClick = {
                                                    if (index > 0) onMovePointInRoute(index, index - 1)
                                                },
                                                enabled = index > 0 && !routeState.isNavigating
                                            ) {
                                                Text(
                                                    "^",
                                                    color = if (index > 0 && !routeState.isNavigating) Color.Blue else Color.Gray
                                                )
                                            }

                                            // Move down button
                                            IconButton(
                                                onClick = {
                                                    if (index < routeState.editingRoute.points.size - 1)
                                                        onMovePointInRoute(index, index + 1)
                                                },
                                                enabled = index < routeState.editingRoute.points.size - 1 && !routeState.isNavigating
                                            ) {
                                                Text(
                                                    "v",
                                                    color = if (index < routeState.editingRoute.points.size - 1 && !routeState.isNavigating) Color.Blue else Color.Gray
                                                )
                                            }

                                            // Remove button
                                            IconButton(
                                                onClick = { onRemovePointFromRoute(index) },
                                                enabled = !routeState.isNavigating
                                            ) {
                                                Text("X", color = if (routeState.isNavigating) Color.Gray else Color.Red)
                                            }
                                        }

                                        if (index < routeState.editingRoute.points.size - 1) {
                                            Divider()
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Debug Console (Collapsible)
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF263238))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                // Header with collapse toggle
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleDebugCollapsed() },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (routeState.isDebugCollapsed) "+" else "-",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.width(24.dp)
                        )
                        Text(
                            text = "Debug Console",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    if (!routeState.isDebugCollapsed) {
                        Button(
                            onClick = onClearDebugLog,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF455A64)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text("Clear", fontSize = 12.sp)
                        }
                    }
                }

                // Expanded content
                AnimatedVisibility(visible = !routeState.isDebugCollapsed) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .background(Color(0xFF1E1E1E), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            if (routeState.debugLog.isEmpty()) {
                                Text(
                                    text = "No debug messages yet.\nStart a route to see communication logs.",
                                    color = Color(0xFF757575),
                                    fontSize = 12.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            } else {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .verticalScroll(debugScrollState)
                                ) {
                                    Text(
                                        text = routeState.debugLog,
                                        color = Color(0xFF4FC3F7),
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 16.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun FullscreenVideoPlayer(
    videoUrl: String,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(videoUrl))
            prepare()
            playWhenReady = true
        }
    }

    // Enter immersive fullscreen mode
    DisposableEffect(Unit) {
        activity?.let { act ->
            val window = act.window
            val decorView = window.decorView
            val insetsController = WindowInsetsControllerCompat(window, decorView)

            // Hide system bars
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

            // Keep screen on during video playback
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }

        onDispose {
            exoPlayer.release()
            // Restore system bars when leaving
            activity?.let { act ->
                val window = act.window
                val decorView = window.decorView
                val insetsController = WindowInsetsControllerCompat(window, decorView)
                insetsController.show(WindowInsetsCompat.Type.systemBars())
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(Unit) {
                detectTapGestures(
                    onTap = { onDismiss() }
                )
            }
    ) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ==================== Chatbot Tab ====================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatbotTab(
    chatbotState: ChatbotState,
    onSetEnabled: (Boolean) -> Unit,
    onSetApiKey: (String) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onSendMessage: (String) -> Unit,
    onClearHistory: () -> Unit,
    onClearDebugLog: () -> Unit,
    onStopSpeaking: () -> Unit,
    // TTS settings
    onSetTtsProvider: (TtsProvider) -> Unit,
    onSetGoogleCloudApiKey: (String) -> Unit,
    onSetTtsVoice: (GoogleTtsVoice) -> Unit,
    onSetTtsSpeakingSpeed: (Float) -> Unit,
    onTestTts: () -> Unit
) {
    var apiKeyInput by remember { mutableStateOf(chatbotState.groqApiKey) }
    var googleCloudApiKeyInput by remember { mutableStateOf(chatbotState.googleCloudApiKey) }
    var testMessageInput by remember { mutableStateOf("") }
    var showDebugLog by remember { mutableStateOf(false) }
    var showTtsSettings by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Settings Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Chatbot Settings",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Enable checkbox
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Enable Chatbot")
                        Switch(
                            checked = chatbotState.isEnabled,
                            onCheckedChange = onSetEnabled
                        )
                    }

                    // API Key input
                    OutlinedTextField(
                        value = apiKeyInput,
                        onValueChange = { apiKeyInput = it },
                        label = { Text("Groq API Key") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Button(
                        onClick = { onSetApiKey(apiKeyInput) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save API Key")
                    }

                    // Status indicators
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        StatusChip(
                            label = "Enabled",
                            isActive = chatbotState.isEnabled,
                            activeColor = Color(0xFF4CAF50)
                        )
                        StatusChip(
                            label = "Listening",
                            isActive = chatbotState.isListening,
                            activeColor = Color(0xFFF44336)
                        )
                        StatusChip(
                            label = "Speaking",
                            isActive = chatbotState.isSpeaking,
                            activeColor = Color(0xFF2196F3)
                        )
                        StatusChip(
                            label = "Processing",
                            isActive = chatbotState.isProcessing,
                            activeColor = Color(0xFFFF9800)
                        )
                    }
                }
            }
        }

        // TTS Settings Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header with collapse toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTtsSettings = !showTtsSettings },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (showTtsSettings) "-" else "+",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "TTS Settings",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = chatbotState.ttsProvider.displayName,
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }

                    if (showTtsSettings) {
                        // TTS Provider selection
                        Text(
                            text = "Voice Provider",
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            TtsProvider.entries.forEach { provider ->
                                FilterChip(
                                    selected = chatbotState.ttsProvider == provider,
                                    onClick = { onSetTtsProvider(provider) },
                                    label = { Text(provider.displayName, fontSize = 11.sp) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Google Cloud TTS settings (only show when Google Cloud is selected)
                        if (chatbotState.ttsProvider == TtsProvider.GOOGLE_CLOUD_TTS) {
                            Divider(modifier = Modifier.padding(vertical = 8.dp))

                            // Google Cloud API Key
                            OutlinedTextField(
                                value = googleCloudApiKeyInput,
                                onValueChange = { googleCloudApiKeyInput = it },
                                label = { Text("Google Cloud API Key") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Button(
                                onClick = { onSetGoogleCloudApiKey(googleCloudApiKeyInput) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Save Google API Key")
                            }

                            // Voice selection
                            Text(
                                text = "Voice: ${chatbotState.selectedVoice.displayName}",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )

                            // Voice chips - Female voices
                            Text(text = "Female Voices", fontSize = 12.sp, color = Color.Gray)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                GoogleTtsVoice.entries.filter { it.gender == "FEMALE" }.forEach { voice ->
                                    FilterChip(
                                        selected = chatbotState.selectedVoice == voice,
                                        onClick = { onSetTtsVoice(voice) },
                                        label = { Text(voice.displayName.substringBefore(" ("), fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Voice chips - Male voices
                            Text(text = "Male Voices", fontSize = 12.sp, color = Color.Gray)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                GoogleTtsVoice.entries.filter { it.gender == "MALE" }.forEach { voice ->
                                    FilterChip(
                                        selected = chatbotState.selectedVoice == voice,
                                        onClick = { onSetTtsVoice(voice) },
                                        label = { Text(voice.displayName.substringBefore(" ("), fontSize = 10.sp) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            // Speaking speed slider
                            Text(
                                text = "Speaking Speed: ${String.format("%.1f", chatbotState.speakingSpeed)}x",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                            Slider(
                                value = chatbotState.speakingSpeed,
                                onValueChange = { onSetTtsSpeakingSpeed(it) },
                                valueRange = 0.5f..2.0f,
                                steps = 5
                            )
                        }

                        // Test button
                        Button(
                            onClick = onTestTts,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9C27B0))
                        ) {
                            Text("Test Voice: 안녕하세요")
                        }
                    }
                }
            }
        }

        // Test Controls Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Test Controls",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Voice control buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onStartListening,
                            enabled = chatbotState.isEnabled && !chatbotState.isListening && !chatbotState.isProcessing,
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (chatbotState.isListening) Color(0xFFF44336) else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (chatbotState.isListening) "Listening..." else "Start Voice")
                        }

                        Button(
                            onClick = onStopListening,
                            enabled = chatbotState.isListening,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Stop")
                        }
                    }

                    // Current transcript
                    if (chatbotState.currentTranscript.isNotBlank()) {
                        Text(
                            text = "Heard: ${chatbotState.currentTranscript}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    // Text input for testing
                    OutlinedTextField(
                        value = testMessageInput,
                        onValueChange = { testMessageInput = it },
                        label = { Text("Type message (for testing)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (testMessageInput.isNotBlank()) {
                                    onSendMessage(testMessageInput)
                                    testMessageInput = ""
                                }
                            },
                            enabled = chatbotState.isEnabled && testMessageInput.isNotBlank() && !chatbotState.isProcessing,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Send")
                        }

                        Button(
                            onClick = onStopSpeaking,
                            enabled = chatbotState.isSpeaking,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Stop Speaking")
                        }
                    }

                    Button(
                        onClick = onClearHistory,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                    ) {
                        Text("Clear Chat History")
                    }
                }
            }
        }

        // Chat History Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Chat History (${chatbotState.messages.size} messages)",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (chatbotState.messages.isEmpty()) {
                        Text(
                            text = "No messages yet. Start a conversation!",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        chatbotState.messages.takeLast(10).forEach { message ->
                            ChatMessageBubble(message = message)
                        }
                    }
                }
            }
        }

        // Debug Log Card
        item {
            val clipboardManager = LocalContext.current.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val localContext = LocalContext.current

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDebugLog = !showDebugLog },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Debug Log ${if (showDebugLog) "[-]" else "[+]"}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        if (showDebugLog) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Copy button
                                Button(
                                    onClick = {
                                        val clip = ClipData.newPlainText("Debug Log", chatbotState.debugLog)
                                        clipboardManager.setPrimaryClip(clip)
                                        Toast.makeText(localContext, "Copied to clipboard", Toast.LENGTH_SHORT).show()
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                                ) {
                                    Text("Copy", fontSize = 12.sp)
                                }
                                // Clear button
                                Button(
                                    onClick = onClearDebugLog,
                                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Text("Clear", fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    AnimatedVisibility(visible = showDebugLog) {
                        Text(
                            text = chatbotState.debugLog.ifEmpty { "No debug logs yet." },
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 200.dp)
                                .verticalScroll(rememberScrollState())
                        )
                    }
                }
            }
        }

        // Info Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "About Chatbot",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1565C0)
                    )
                    Text(
                        text = "This chatbot is designed for children visiting the science museum. " +
                               "It only discusses science, semiconductors, and technology topics. " +
                               "When enabled, a mic icon appears between the robot's eyes on the Docent screen.",
                        fontSize = 14.sp,
                        color = Color(0xFF1565C0)
                    )
                }
            }
        }
    }
}

@Composable
fun StatusChip(
    label: String,
    isActive: Boolean,
    activeColor: Color
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) activeColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = if (isActive) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage) {
    val backgroundColor = if (message.isUser) Color(0xFFE3F2FD) else Color(0xFFE8F5E9)
    val alignment = if (message.isUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Text(
            text = if (message.isUser) "You" else "Robot",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = backgroundColor,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.content,
                fontSize = 14.sp,
                color = Color.Black,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}
