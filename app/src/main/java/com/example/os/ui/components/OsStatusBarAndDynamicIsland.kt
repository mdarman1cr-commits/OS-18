package com.example.os.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.model.DynamicIslandActivity
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun OsStatusBarAndDynamicIsland(
    timeText: String,
    batteryLevel: Int,
    isCharging: Boolean,
    isWifiEnabled: Boolean,
    isAirplaneMode: Boolean,
    lightContent: Boolean,
    activity: DynamicIslandActivity,
    isExpanded: Boolean,
    onToggleIslandExpand: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onIslandOpenCall: () -> Unit,
    onIslandToggleCallMute: () -> Unit,
    onIslandEndCall: () -> Unit,
    onIslandAnswerCall: () -> Unit,
    onIslandMusicToggle: () -> Unit,
    onIslandMusicNext: () -> Unit,
    onIslandTimerToggle: () -> Unit,
    onIslandTimerReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor = if (lightContent) Color.White else Color(0xFF111113)
    val hasActiveActivity = activity !is DynamicIslandActivity.Idle

    val islandWidth by animateDpAsState(
        targetValue = when {
            isExpanded && hasActiveActivity -> 348.dp
            isExpanded -> 240.dp
            activity is DynamicIslandActivity.ActiveCall -> 212.dp
            activity is DynamicIslandActivity.IncomingCall -> 236.dp
            activity is DynamicIslandActivity.NowPlaying -> 196.dp
            activity is DynamicIslandActivity.TimerRunning -> 186.dp
            activity is DynamicIslandActivity.StatusAlert -> 212.dp
            else -> 122.dp
        },
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow),
        label = "islandWidth"
    )

    val islandHeight by animateDpAsState(
        targetValue = when {
            isExpanded && activity is DynamicIslandActivity.ActiveCall -> 132.dp
            isExpanded && activity is DynamicIslandActivity.IncomingCall -> 128.dp
            isExpanded && activity is DynamicIslandActivity.NowPlaying -> 144.dp
            isExpanded && activity is DynamicIslandActivity.TimerRunning -> 112.dp
            isExpanded -> 78.dp
            else -> 34.dp
        },
        animationSpec = spring(dampingRatio = 0.74f, stiffness = Spring.StiffnessMediumLow),
        label = "islandHeight"
    )

    val islandRadius by animateDpAsState(
        targetValue = if (isExpanded) 34.dp else 20.dp,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessMediumLow),
        label = "islandRadius"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Status bar left & right clusters (aligned with collapsed island)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(34.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = timeText,
                color = contentColor,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(start = 6.dp)
            )

            // Right side status cluster — tapping opens Control Center
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onOpenControlCenter
                    )
                    .padding(horizontal = 6.dp, vertical = 6.dp)
            ) {
                if (isAirplaneMode) {
                    Icon(
                        imageVector = Icons.Rounded.AirplanemodeActive,
                        contentDescription = "Airplane mode",
                        tint = contentColor,
                        modifier = Modifier.size(15.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellularAlt,
                        contentDescription = "Cellular signal",
                        tint = contentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
                if (isWifiEnabled && !isAirplaneMode) {
                    Icon(
                        imageVector = Icons.Rounded.Wifi,
                        contentDescription = "Wi-Fi connected",
                        tint = contentColor,
                        modifier = Modifier.size(15.dp)
                    )
                }
                BatteryPillIndicator(
                    level = batteryLevel,
                    isCharging = isCharging,
                    tint = contentColor
                )
            }
        }

        // Centered Dynamic Island Pill / Expanded Card
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .widthIn(max = 360.dp)
                .width(islandWidth)
                .height(islandHeight)
                .clip(RoundedCornerShape(islandRadius))
                .background(DynamicIslandBlack)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggleIslandExpand
                )
                .padding(horizontal = if (isExpanded) 16.dp else 12.dp, vertical = if (isExpanded) 12.dp else 6.dp),
            contentAlignment = Alignment.Center
        ) {
            if (!isExpanded) {
                CollapsedDynamicIslandContent(activity = activity)
            } else {
                ExpandedDynamicIslandContent(
                    activity = activity,
                    onOpenCall = onIslandOpenCall,
                    onToggleMute = onIslandToggleCallMute,
                    onEndCall = onIslandEndCall,
                    onAnswerCall = onIslandAnswerCall,
                    onMusicToggle = onIslandMusicToggle,
                    onMusicNext = onIslandMusicNext,
                    onTimerToggle = onIslandTimerToggle,
                    onTimerReset = onIslandTimerReset,
                    onOpenControlCenter = onOpenControlCenter
                )
            }
        }
    }
}

@Composable
private fun CollapsedDynamicIslandContent(activity: DynamicIslandActivity) {
    AnimatedContent(
        targetState = activity,
        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
        label = "collapsedIsland"
    ) { state ->
        when (state) {
            is DynamicIslandActivity.Idle -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF141824))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .align(Alignment.Center)
                                .clip(CircleShape)
                                .background(Color(0xFF2B4C7E))
                        )
                    }
                }
            }

            is DynamicIslandActivity.ActiveCall -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = "Active Call",
                            tint = IosGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = formatDuration(state.durationSeconds),
                            color = IosGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    AnimatedWaveformBars(color = IosGreen)
                }
            }

            is DynamicIslandActivity.IncomingCall -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneInTalk,
                            contentDescription = "Incoming Call",
                            tint = IosGreen,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = state.callerName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 110.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(IosGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Call,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                    }
                }
            }

            is DynamicIslandActivity.NowPlaying -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(IosPink),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MusicNote,
                                contentDescription = "Now Playing",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = state.trackTitle,
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.widthIn(max = 90.dp)
                        )
                    }
                    AnimatedWaveformBars(color = IosPink)
                }
            }

            is DynamicIslandActivity.TimerRunning -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Timer,
                        contentDescription = "Timer",
                        tint = IosOrange,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = formatDuration(state.remainingSeconds),
                        color = IosOrange,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            is DynamicIslandActivity.StatusAlert -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(state.accent)
                    )
                    Text(
                        text = state.title,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpandedDynamicIslandContent(
    activity: DynamicIslandActivity,
    onOpenCall: () -> Unit,
    onToggleMute: () -> Unit,
    onEndCall: () -> Unit,
    onAnswerCall: () -> Unit,
    onMusicToggle: () -> Unit,
    onMusicNext: () -> Unit,
    onTimerToggle: () -> Unit,
    onTimerReset: () -> Unit,
    onOpenControlCenter: () -> Unit
) {
    when (activity) {
        is DynamicIslandActivity.ActiveCall -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenCall() },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(IosGreen.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = IosGreen,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = activity.callerName,
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = formatDuration(activity.durationSeconds),
                                color = IosGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    AnimatedWaveformBars(color = IosGreen)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onToggleMute) {
                        Icon(
                            imageVector = if (activity.isMuted) Icons.Rounded.MicOff else Icons.Rounded.Mic,
                            contentDescription = "Mute call",
                            tint = if (activity.isMuted) IosRed else Color.White
                        )
                    }
                    IconButton(onClick = onOpenCall) {
                        Icon(
                            imageVector = Icons.Rounded.OpenInFull,
                            contentDescription = "Open call screen",
                            tint = Color.White
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(IosRed)
                            .clickable(onClick = onEndCall),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CallEnd,
                            contentDescription = "End Call",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        is DynamicIslandActivity.IncomingCall -> {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Incoming Call",
                        color = Color(0xFF98989F),
                        fontSize = 12.sp
                    )
                    Text(
                        text = activity.callerName,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = activity.phoneNumber,
                        color = Color(0xFFD1D1D6),
                        fontSize = 12.sp
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(IosRed)
                            .clickable(onClick = onEndCall),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = "Decline", tint = Color.White)
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(IosGreen)
                            .clickable(onClick = onAnswerCall),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = "Answer", tint = Color.White)
                    }
                }
            }
        }

        is DynamicIslandActivity.NowPlaying -> {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(IosPink),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = Color.White)
                        }
                        Column {
                            Text(
                                text = activity.trackTitle,
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                            Text(
                                text = activity.artist,
                                color = Color(0xFF98989F),
                                fontSize = 12.sp
                            )
                        }
                    }
                    AnimatedWaveformBars(color = IosPink)
                }
                LinearProgressIndicator(
                    progress = { activity.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = 0.22f)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onMusicToggle) {
                        Icon(
                            imageVector = if (activity.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = "Play or pause",
                            tint = Color.White
                        )
                    }
                    IconButton(onClick = onMusicNext) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = "Next track",
                            tint = Color.White
                        )
                    }
                }
            }
        }

        is DynamicIslandActivity.TimerRunning -> {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(IosOrange.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = IosOrange)
                    }
                    Column {
                        Text("Timer", color = Color(0xFF98989F), fontSize = 12.sp)
                        Text(
                            text = formatDuration(activity.remainingSeconds),
                            color = IosOrange,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onTimerToggle) {
                        Icon(Icons.Rounded.Pause, contentDescription = "Pause Timer", tint = IosOrange)
                    }
                    IconButton(onClick = onTimerReset) {
                        Icon(Icons.Rounded.Close, contentDescription = "Stop Timer", tint = Color.White)
                    }
                }
            }
        }

        else -> {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Dynamic Island",
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "No active media or call",
                        color = Color(0xFF98989F),
                        fontSize = 11.sp
                    )
                }
                IconButton(onClick = onOpenControlCenter) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = "Open Control Center",
                        tint = IosBlueDark
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedWaveformBars(color: Color) {
    val transition = rememberInfiniteTransition(label = "wave")
    val bar1 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1"
    )
    val bar2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(510), RepeatMode.Reverse),
        label = "b2"
    )
    val bar3 by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(370), RepeatMode.Reverse),
        label = "b3"
    )
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.5.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.height(16.dp)
    ) {
        listOf(bar1, bar2, bar3).forEach { frac ->
            Box(
                modifier = Modifier
                    .width(2.5.dp)
                    .height((14 * frac).dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun BatteryPillIndicator(
    level: Int,
    isCharging: Boolean,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Text(
            text = "$level%",
            color = tint,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(12.dp)
                .clip(RoundedCornerShape(3.5.dp))
                .background(tint.copy(alpha = 0.25f))
                .padding(1.5.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((level.coerceIn(5, 100) / 100f))
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (isCharging) IosGreen else if (level <= 20) IosRed else tint)
            )
            if (isCharging) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = "Charging",
                    tint = Color.White,
                    modifier = Modifier
                        .size(9.dp)
                        .align(Alignment.Center)
                )
            }
        }
    }
}

fun formatDuration(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}
