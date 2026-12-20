package com.example.os.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.OsUiState
import com.example.os.model.BuiltInAppId
import com.example.ui.theme.*

@Composable
fun ControlCenterOverlay(
    state: OsUiState,
    onClose: () -> Unit,
    onToggleAirplane: () -> Unit,
    onToggleCellular: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleOrientation: () -> Unit,
    onToggleFocus: () -> Unit,
    onToggleFlashlight: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onVolumeChange: (Float) -> Unit,
    onMusicToggle: () -> Unit,
    onMusicPrev: () -> Unit,
    onMusicNext: () -> Unit,
    onOpenQuickApp: (BuiltInAppId) -> Unit,
    onLockDevice: () -> Unit
) {
    BackHandler { onClose() }

    val activeTrack = state.musicTracks.getOrElse(state.currentTrackIndex) { state.musicTracks.first() }
    val cardColor = Color(0x991C2230)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD80A0F1A))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClose
            )
            .safeDrawingPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 460.dp)
                .align(Alignment.Center)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SignalCellularAlt,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (state.isAirplaneMode) "Airplane" else state.telemetry.carrierName,
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "${state.telemetry.batteryLevel}%",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    IconButton(onClick = onLockDevice) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Lock Screen",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("close_control_center")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowUp,
                            contentDescription = "Close Control Center",
                            tint = Color.White
                        )
                    }
                }
            }

            // Row 1: Connectivity Cluster + Media Player Card
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(158.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // 2x2 Connectivity tile
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .background(cardColor)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ControlCircleToggle(
                            icon = Icons.Rounded.AirplanemodeActive,
                            active = state.isAirplaneMode,
                            activeColor = IosOrange,
                            contentDescription = "Airplane Mode",
                            onClick = onToggleAirplane
                        )
                        ControlCircleToggle(
                            icon = Icons.Rounded.CellTower,
                            active = state.isCellularEnabled && !state.isAirplaneMode,
                            activeColor = IosGreen,
                            contentDescription = "Mobile Data",
                            onClick = onToggleCellular
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ControlCircleToggle(
                            icon = Icons.Rounded.Wifi,
                            active = state.isWifiEnabled && !state.isAirplaneMode,
                            activeColor = IosBlue,
                            contentDescription = "Wi-Fi",
                            onClick = onToggleWifi
                        )
                        ControlCircleToggle(
                            icon = Icons.Rounded.Bluetooth,
                            active = state.isBluetoothEnabled,
                            activeColor = IosBlue,
                            contentDescription = "Bluetooth",
                            onClick = onToggleBluetooth
                        )
                    }
                }

                // Now Playing Media Card
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(26.dp))
                        .background(cardColor)
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Podcasts,
                            contentDescription = "Audio output",
                            tint = Color.White.copy(alpha = 0.65f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (state.isMusicPlaying) activeTrack.title else "Not Playing",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (state.isMusicPlaying) activeTrack.artist else "Tap play",
                            color = Color.White.copy(alpha = 0.65f),
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onMusicPrev) {
                            Icon(Icons.Rounded.FastRewind, contentDescription = "Previous", tint = Color.White)
                        }
                        IconButton(onClick = onMusicToggle) {
                            Icon(
                                imageVector = if (state.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        IconButton(onClick = onMusicNext) {
                            Icon(Icons.Rounded.FastForward, contentDescription = "Next", tint = Color.White)
                        }
                    }
                }
            }

            // Row 2: Left toggles (Orientation, Mirroring, Focus) + Right Vertical Sliders (Brightness & Volume)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(166.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(22.dp))
                                .background(if (state.isOrientationLocked) Color.White else cardColor)
                                .clickable(onClick = onToggleOrientation),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ScreenLockRotation,
                                contentDescription = "Orientation Lock",
                                tint = if (state.isOrientationLocked) IosRed else Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(22.dp))
                                .background(cardColor)
                                .clickable { onOpenQuickApp(BuiltInAppId.SETTINGS) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cast,
                                contentDescription = "Display Mirroring",
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    // Focus Pill
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(if (state.isFocusEnabled) Color.White else cardColor)
                            .clickable(onClick = onToggleFocus)
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (state.isFocusEnabled) IosIndigo else Color.White.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Text(
                            text = if (state.isFocusEnabled) "Do Not Disturb" else "Focus",
                            color = if (state.isFocusEnabled) Color.Black else Color.White,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Vertical Brightness & Volume Sliders
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    VerticalGlassSlider(
                        value = state.brightness,
                        onValueChange = onBrightnessChange,
                        icon = Icons.Rounded.BrightnessHigh,
                        contentDescription = "Brightness Slider",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    VerticalGlassSlider(
                        value = state.volume,
                        onValueChange = onVolumeChange,
                        icon = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Volume Slider",
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }

            // Row 3: Quick utility tiles (Flashlight, Timer, Calculator, Camera)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(74.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                QuickUtilityTile(
                    icon = Icons.Rounded.FlashlightOn,
                    active = state.isFlashlightOn,
                    activeColor = IosBlue,
                    contentDescription = "Flashlight",
                    onClick = onToggleFlashlight,
                    modifier = Modifier.weight(1f)
                )
                QuickUtilityTile(
                    icon = Icons.Rounded.Timer,
                    active = state.isTimerRunning,
                    activeColor = IosOrange,
                    contentDescription = "Timer",
                    onClick = { onOpenQuickApp(BuiltInAppId.CLOCK) },
                    modifier = Modifier.weight(1f)
                )
                QuickUtilityTile(
                    icon = Icons.Rounded.Calculate,
                    active = false,
                    activeColor = IosOrange,
                    contentDescription = "Calculator",
                    onClick = { onOpenQuickApp(BuiltInAppId.CALCULATOR) },
                    modifier = Modifier.weight(1f)
                )
                QuickUtilityTile(
                    icon = Icons.Rounded.PhotoCamera,
                    active = false,
                    activeColor = IosBlue,
                    contentDescription = "Camera",
                    onClick = { onOpenQuickApp(BuiltInAppId.CAMERA) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Bottom indicator to swipe/tap closed
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color.White.copy(alpha = 0.85f))
                )
            }
        }
    }
}

@Composable
private fun ControlCircleToggle(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    contentDescription: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .clip(CircleShape)
            .background(if (active) activeColor else Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun QuickUtilityTile(
    icon: ImageVector,
    active: Boolean,
    activeColor: Color,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(22.dp))
            .background(if (active) Color.White else Color(0x991C2230))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) activeColor else Color.White,
            modifier = Modifier.size(26.dp)
        )
    }
}

@Composable
private fun VerticalGlassSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    icon: ImageVector,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    var heightPx by remember { mutableFloatStateOf(1f) }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(Color(0x991C2230))
            .onSizeChanged { heightPx = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(Unit) {
                detectVerticalDragGestures { change, dragAmount ->
                    change.consume()
                    val delta = -dragAmount / heightPx
                    onValueChange((value + delta).coerceIn(0.05f, 1f))
                }
            },
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(value.coerceIn(0.08f, 1f))
                .background(Color.White.copy(alpha = 0.92f))
        )
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (value > 0.25f) Color(0xFF1C1C1E) else Color.White,
            modifier = Modifier
                .padding(bottom = 16.dp)
                .size(24.dp)
        )
    }
}
