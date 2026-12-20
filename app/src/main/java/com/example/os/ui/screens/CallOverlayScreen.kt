package com.example.os.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.model.CallOverlayState
import com.example.os.ui.components.formatDuration
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosRed
import kotlin.math.roundToInt

@Composable
fun CallOverlayScreen(
    callState: CallOverlayState,
    onAnswerIncoming: () -> Unit,
    onDeclineOrEnd: () -> Unit,
    onMinimizeToIsland: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleKeypad: () -> Unit,
    onDialDigit: (Char) -> Unit
) {
    when (callState) {
        is CallOverlayState.None -> Unit

        is CallOverlayState.Incoming -> {
            BackHandler { onDeclineOrEnd() }
            IncomingSlideToAnswerScreen(
                callerName = callState.callerName,
                phoneNumber = callState.phoneNumber,
                callerLabel = callState.callerLabel,
                onAnswer = onAnswerIncoming,
                onDecline = onDeclineOrEnd
            )
        }

        is CallOverlayState.Active -> {
            BackHandler { onMinimizeToIsland() }
            ActiveCallScreen(
                state = callState,
                onToggleMute = onToggleMute,
                onToggleSpeaker = onToggleSpeaker,
                onToggleKeypad = onToggleKeypad,
                onDialDigit = onDialDigit,
                onMinimizeToIsland = onMinimizeToIsland,
                onEndCall = onDeclineOrEnd
            )
        }
    }
}

@Composable
private fun IncomingSlideToAnswerScreen(
    callerName: String,
    phoneNumber: String,
    callerLabel: String,
    onAnswer: () -> Unit,
    onDecline: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF141E30), Color(0xFF243B55), Color(0xFF0B111A))
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 28.dp, vertical = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Caller Header
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 48.dp)
            ) {
                Text(
                    text = callerLabel,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = callerName,
                    color = Color.White,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = phoneNumber,
                    color = Color.White.copy(alpha = 0.75f),
                    fontSize = 16.sp
                )
            }

            // Bottom Actions + Slide to Answer Track
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable(onClick = onDecline),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.Alarm, contentDescription = "Remind Me", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Remind Me", color = Color.White, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(IosRed.copy(alpha = 0.88f))
                                .clickable(onClick = onDecline)
                                .testTag("decline_call_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.CallEnd, contentDescription = "Decline", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Decline", color = Color.White, fontSize = 12.sp)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable(onClick = onDecline),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.ChatBubble, contentDescription = "Message", tint = Color.White)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Message", color = Color.White, fontSize = 12.sp)
                    }
                }

                // Authentic iOS Slide to Answer Slider
                SlideToAnswerBar(
                    onSlideComplete = onAnswer,
                    modifier = Modifier.testTag("slide_to_answer_bar")
                )
            }
        }
    }
}

@Composable
private fun SlideToAnswerBar(
    onSlideComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val thumbSize = 64.dp
    val density = LocalDensity.current
    val thumbPx = with(density) { thumbSize.toPx() }
    var trackWidthPx by remember { mutableFloatStateOf(1f) }
    var offsetX by remember { mutableFloatStateOf(0f) }
    val maxOffset = (trackWidthPx - thumbPx - with(density) { 12.dp.toPx() }).coerceAtLeast(1f)

    val animatedOffset by animateFloatAsState(
        targetValue = offsetX,
        animationSpec = spring(dampingRatio = 0.75f),
        label = "slideAnswer"
    )
    val labelAlpha = (1f - (offsetX / maxOffset) * 1.4f).coerceIn(0f, 1f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(76.dp)
            .clip(RoundedCornerShape(38.dp))
            .background(Color.White.copy(alpha = 0.18f))
            .onSizeChanged { trackWidthPx = it.width.toFloat() }
            .padding(6.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = "slide to answer",
            color = Color.White.copy(alpha = 0.88f),
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 34.dp)
                .alpha(labelAlpha)
        )

        Box(
            modifier = Modifier
                .offset { IntOffset(animatedOffset.roundToInt(), 0) }
                .size(thumbSize)
                .clip(CircleShape)
                .background(Color.White)
                .pointerInput(maxOffset) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (offsetX >= maxOffset * 0.72f) {
                                offsetX = maxOffset
                                onSlideComplete()
                            } else {
                                offsetX = 0f
                            }
                        },
                        onDragCancel = { offsetX = 0f },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            offsetX = (offsetX + dragAmount).coerceIn(0f, maxOffset)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "Slide to answer",
                tint = IosGreen,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
private fun ActiveCallScreen(
    state: CallOverlayState.Active,
    onToggleMute: () -> Unit,
    onToggleSpeaker: () -> Unit,
    onToggleKeypad: () -> Unit,
    onDialDigit: (Char) -> Unit,
    onMinimizeToIsland: () -> Unit,
    onEndCall: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A2232), Color(0xFF101521), Color(0xFF07090F))
                )
            )
            .safeDrawingPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top bar with Minimize to Dynamic Island pill + Info
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(Color.White.copy(alpha = 0.14f))
                            .clickable(onClick = onMinimizeToIsland)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("minimize_call_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CloseFullscreen,
                            contentDescription = "Minimize to Dynamic Island",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Dynamic Island",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = formatDuration(state.durationSeconds),
                        color = IosGreen,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))
                Text(
                    text = state.callerName,
                    color = Color.White,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = state.phoneNumber,
                    color = Color.White.copy(alpha = 0.65f),
                    fontSize = 15.sp
                )
            }

            // Middle: Either Active Call 6-button grid OR In-Call Keypad
            if (state.isKeypadOpen) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val rows = listOf(
                        listOf('1', '2', '3'),
                        listOf('4', '5', '6'),
                        listOf('7', '8', '9'),
                        listOf('*', '0', '#')
                    )
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(22.dp)) {
                            row.forEach { digit ->
                                Box(
                                    modifier = Modifier
                                        .size(68.dp)
                                        .clip(CircleShape)
                                        .background(Color.White.copy(alpha = 0.16f))
                                        .clickable { onDialDigit(digit) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = digit.toString(),
                                        color = Color.White,
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "Hide",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = onToggleKeypad)
                            .padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            } else {
                Column(
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallActionCircle(
                            icon = if (state.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            label = "mute",
                            active = state.isMuted,
                            onClick = onToggleMute
                        )
                        CallActionCircle(
                            icon = Icons.Rounded.Dialpad,
                            label = "keypad",
                            active = state.isKeypadOpen,
                            onClick = onToggleKeypad
                        )
                        CallActionCircle(
                            icon = Icons.AutoMirrored.Rounded.VolumeUp,
                            label = "audio",
                            active = state.isSpeaker,
                            onClick = onToggleSpeaker
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CallActionCircle(
                            icon = Icons.Rounded.Add,
                            label = "add call",
                            active = false,
                            onClick = {}
                        )
                        CallActionCircle(
                            icon = Icons.Rounded.Videocam,
                            label = "FaceTime",
                            active = false,
                            onClick = {}
                        )
                        CallActionCircle(
                            icon = Icons.Rounded.Person,
                            label = "contacts",
                            active = false,
                            onClick = onMinimizeToIsland
                        )
                    }
                }
            }

            // Bottom End Call + Home swipe bar
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(IosRed)
                        .clickable(onClick = onEndCall)
                        .testTag("end_call_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CallEnd,
                        contentDescription = "End Call",
                        tint = Color.White,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onMinimizeToIsland)
                        .padding(horizontal = 24.dp, vertical = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(120.dp)
                            .height(5.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color.White.copy(alpha = 0.7f))
                    )
                }
            }
        }
    }
}

@Composable
private fun CallActionCircle(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .background(if (active) Color.White else Color.White.copy(alpha = 0.16f))
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (active) Color(0xFF111113) else Color.White,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 13.sp
        )
    }
}
