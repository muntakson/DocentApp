package com.reeman.docent.ui.docent

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.res.Configuration
import kotlinx.coroutines.delay

@Composable
fun DocentScreen(
    message: String,
    bannerText: String,
    showMessageBox: Boolean,
    showBanner: Boolean = false,
    onAdminAccess: () -> Unit,
    // Chatbot parameters
    chatbotEnabled: Boolean = false,
    isListening: Boolean = false,
    isSpeaking: Boolean = false,
    isProcessing: Boolean = false,
    onMicClick: () -> Unit = {},
    onEnableChatbot: () -> Unit = {},
    // Route parameters
    onStartRoute: () -> Unit = {},
    onStopRoute: () -> Unit = {},
    isRouteRunning: Boolean = false
) {
    var lastClickTime by remember { mutableStateOf(0L) }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    // Adjust sizes based on orientation
    val eyeSize = if (isLandscape) 90.dp else 180.dp
    val micSize = if (isLandscape) 50.dp else 100.dp
    val eyeSpacing = if (isLandscape) 40.dp else 40.dp
    val topSpacing = if (isLandscape) 20.dp else 60.dp
    val micSpacing = if (isLandscape) 16.dp else 40.dp
    val startButtonSize = if (isLandscape) 40.dp else 56.dp

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF1A1A2E))
    ) {
        // Start/Stop Route Button at top right
        StartRouteButton(
            onStart = onStartRoute,
            onStop = onStopRoute,
            isRunning = isRouteRunning,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(startButtonSize)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(topSpacing))

            // Eyes Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AnimatedEye(
                    modifier = Modifier
                        .size(eyeSize)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onDoubleTap = {
                                    onAdminAccess()
                                }
                            )
                        }
                )

                Spacer(modifier = Modifier.width(eyeSpacing))

                AnimatedEye(
                    modifier = Modifier.size(eyeSize)
                )
            }

            Spacer(modifier = Modifier.height(micSpacing))

            // Mic Icon below the eyes (always visible)
            MicrophoneButton(
                isActive = chatbotEnabled,
                isListening = isListening,
                isSpeaking = isSpeaking,
                isProcessing = isProcessing,
                onClick = {
                    if (chatbotEnabled) {
                        onMicClick()
                    } else {
                        onEnableChatbot()
                    }
                },
                modifier = Modifier.size(micSize)
            )

            Spacer(modifier = Modifier.weight(1f))

            // Message Box (conditionally shown)
            if (showMessageBox) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFE3F2FD))
                        .padding(24.dp)
                ) {
                    Text(
                        text = message,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF1565C0),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))
            }

            // Scrolling Banner (conditionally shown)
            if (showBanner) {
                ScrollingBanner(
                    text = bannerText,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun MicrophoneButton(
    isActive: Boolean = true,
    isListening: Boolean,
    isSpeaking: Boolean,
    isProcessing: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Pulsing animation when listening
    val infiniteTransition = rememberInfiniteTransition(label = "mic_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    val backgroundColor = when {
        !isActive -> Color(0xFF616161) // Gray when inactive
        isListening -> Color(0xFFF44336) // Red when listening
        isSpeaking -> Color(0xFF2196F3) // Blue when speaking
        isProcessing -> Color(0xFFFF9800) // Orange when processing
        else -> Color(0xFF4CAF50) // Green when idle/ready
    }

    val scale = if (isListening && isActive) pulseScale else 1f

    Box(
        modifier = modifier
            .scale(scale)
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable(enabled = !isProcessing) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (isProcessing) {
            CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 3.dp,
                modifier = Modifier.size(40.dp)
            )
        } else {
            // Microphone icon using Canvas
            Canvas(modifier = Modifier.size(40.dp)) {
                val centerX = size.width / 2
                val centerY = size.height / 2

                // Mic body
                val micWidth = size.width * 0.35f
                val micHeight = size.height * 0.45f
                val cornerRadius = micWidth / 2

                // Draw microphone body (rounded rectangle)
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(centerX - micWidth / 2, centerY - micHeight / 2 - size.height * 0.08f),
                    size = androidx.compose.ui.geometry.Size(micWidth, micHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius, cornerRadius)
                )

                // Draw microphone stand (arc and line)
                val arcTop = centerY - micHeight / 2 + size.height * 0.05f
                val arcRadius = micWidth * 0.8f

                // Stand arc (U shape)
                drawArc(
                    color = Color.White,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(centerX - arcRadius, centerY),
                    size = androidx.compose.ui.geometry.Size(arcRadius * 2, arcRadius * 1.2f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                )

                // Stand stem
                drawLine(
                    color = Color.White,
                    start = Offset(centerX, centerY + arcRadius * 0.6f),
                    end = Offset(centerX, centerY + arcRadius * 1.1f),
                    strokeWidth = 4f
                )

                // Stand base
                drawLine(
                    color = Color.White,
                    start = Offset(centerX - arcRadius * 0.5f, centerY + arcRadius * 1.1f),
                    end = Offset(centerX + arcRadius * 0.5f, centerY + arcRadius * 1.1f),
                    strokeWidth = 4f
                )
            }
        }
    }
}

@Composable
fun StartRouteButton(
    onStart: () -> Unit,
    onStop: () -> Unit,
    isRunning: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isRunning) Color(0xFFF44336) else Color(0xFF2196F3)  // Red when running, Blue when stopped

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .clickable { if (isRunning) onStop() else onStart() },
        contentAlignment = Alignment.Center
    ) {
        // Play icon using Canvas
        Canvas(modifier = Modifier.fillMaxSize(0.5f)) {
            if (isRunning) {
                // Stop icon (square) when running
                val squareSize = size.minDimension * 0.6f
                val squareOffset = (size.minDimension - squareSize) / 2
                drawRect(
                    color = Color.White,
                    topLeft = Offset(squareOffset, squareOffset),
                    size = androidx.compose.ui.geometry.Size(squareSize, squareSize)
                )
            } else {
                // Play icon (triangle)
                val path = Path().apply {
                    moveTo(size.width * 0.2f, size.height * 0.1f)
                    lineTo(size.width * 0.9f, size.height * 0.5f)
                    lineTo(size.width * 0.2f, size.height * 0.9f)
                    close()
                }
                drawPath(path, color = Color.White, style = Fill)
            }
        }
    }
}

@Composable
fun AnimatedEye(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "eye")

    // Blink animation
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        while (true) {
            delay((3000..6000).random().toLong())
            isBlinking = true
            delay(150)
            isBlinking = false
        }
    }

    // Pupil movement animation
    val pupilOffsetX by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pupilX"
    )

    val pupilOffsetY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pupilY"
    )

    val blinkScale by animateFloatAsState(
        targetValue = if (isBlinking) 0.1f else 1f,
        animationSpec = tween(75),
        label = "blink"
    )

    Canvas(modifier = modifier) {
        val centerX = size.width / 2
        val centerY = size.height / 2
        val eyeRadius = size.minDimension / 2 - 10f
        val irisRadius = eyeRadius * 0.6f
        val pupilRadius = irisRadius * 0.5f

        // Eye white (sclera)
        drawOval(
            color = Color.White,
            topLeft = Offset(centerX - eyeRadius, centerY - eyeRadius * blinkScale),
            size = androidx.compose.ui.geometry.Size(
                eyeRadius * 2,
                eyeRadius * 2 * blinkScale
            )
        )

        if (!isBlinking) {
            // Iris
            drawCircle(
                color = Color(0xFF2196F3),
                radius = irisRadius,
                center = Offset(centerX + pupilOffsetX, centerY + pupilOffsetY)
            )

            // Pupil
            drawCircle(
                color = Color.Black,
                radius = pupilRadius,
                center = Offset(centerX + pupilOffsetX, centerY + pupilOffsetY)
            )

            // Highlight
            drawCircle(
                color = Color.White.copy(alpha = 0.7f),
                radius = pupilRadius * 0.3f,
                center = Offset(
                    centerX + pupilOffsetX - irisRadius * 0.25f,
                    centerY + pupilOffsetY - irisRadius * 0.25f
                )
            )
        }
    }
}

@Composable
fun ScrollingBanner(
    text: String,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "banner")
    val scrollOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -1f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scroll"
    )

    Box(
        modifier = modifier
            .height(60.dp)
            .background(Color(0xFF1976D2))
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth(unbounded = true)
                .offset(x = (scrollOffset * 1000).dp)
        ) {
            repeat(3) {
                Text(
                    text = text,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}
