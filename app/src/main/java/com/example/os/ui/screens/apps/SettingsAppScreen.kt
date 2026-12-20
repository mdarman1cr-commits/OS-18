package com.example.os.ui.screens.apps

import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.OsUiState
import com.example.os.model.WallpaperStyle
import com.example.ui.theme.*

@Composable
fun SettingsAppScreen(
    state: OsUiState,
    onToggleAirplane: () -> Unit,
    onToggleWifi: () -> Unit,
    onToggleBluetooth: () -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onSelectWallpaper: (WallpaperStyle) -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onRequestPermissions: () -> Unit,
    onOpenAndroidSettings: (String) -> Unit,
    onToggleNativeDirectLaunch: (Boolean) -> Unit,
    onUpdateOwnerName: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var showEditNameDialog by remember { mutableStateOf(false) }

    if (showEditNameDialog) {
        var tempName by remember { mutableStateOf(state.ownerName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Profile Name") },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    singleLine = true,
                    label = { Text("Name") }
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onUpdateOwnerName(tempName)
                    showEditNameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) { Text("Cancel") }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Settings",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Apple ID / Profile Card
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { showEditNameDialog = true }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(IosBlue),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = state.ownerName.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = state.ownerName,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "OS ID, Cloud, Media & Device",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // OS Activation & Permissions Card
        item {
            SettingsGroupCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Home,
                    iconBg = IosBlue,
                    title = "Default Home Launcher",
                    trailingText = if (state.isDefaultHomeLauncher) "Active" else "Set Now",
                    onClick = onSetDefaultLauncher
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                val granted = state.permissions.count { it.isGranted }
                SettingsActionRow(
                    icon = Icons.Rounded.VerifiedUser,
                    iconBg = IosGreen,
                    title = "System Permissions",
                    trailingText = "$granted/${state.permissions.size}",
                    onClick = onRequestPermissions
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                SettingsSwitchRow(
                    icon = Icons.Rounded.SettingsApplications,
                    iconBg = Color(0xFF636366),
                    title = "Open Native Android Settings",
                    checked = state.launchNativeAppsDirectly,
                    onCheckedChange = onToggleNativeDirectLaunch
                )
            }
        }

        // Connectivity Card
        item {
            SettingsGroupCard {
                SettingsSwitchRow(
                    icon = Icons.Rounded.AirplanemodeActive,
                    iconBg = IosOrange,
                    title = "Airplane Mode",
                    checked = state.isAirplaneMode,
                    onCheckedChange = { onToggleAirplane() }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                SettingsActionRow(
                    icon = Icons.Rounded.Wifi,
                    iconBg = IosBlue,
                    title = "Wi-Fi",
                    trailingText = if (state.isWifiEnabled && !state.isAirplaneMode) state.telemetry.wifiName else "Off",
                    onClick = { onOpenAndroidSettings(Settings.ACTION_WIFI_SETTINGS) }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                SettingsActionRow(
                    icon = Icons.Rounded.Bluetooth,
                    iconBg = IosBlue,
                    title = "Bluetooth",
                    trailingText = if (state.isBluetoothEnabled) "On" else "Off",
                    onClick = {
                        onToggleBluetooth()
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                SettingsActionRow(
                    icon = Icons.Rounded.BatteryChargingFull,
                    iconBg = IosGreen,
                    title = "Battery",
                    trailingText = "${state.telemetry.batteryLevel}%",
                    onClick = { onOpenAndroidSettings(Settings.ACTION_BATTERY_SAVER_SETTINGS) }
                )
            }
        }

        // Display, Brightness & Wallpaper Card
        item {
            SettingsGroupCard {
                SettingsSwitchRow(
                    icon = Icons.Rounded.DarkMode,
                    iconBg = IosIndigo,
                    title = "Dark Appearance",
                    checked = state.isDarkMode,
                    onCheckedChange = onToggleDarkMode
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Brightness", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("${(state.brightness * 100).toInt()}%", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Slider(
                        value = state.brightness,
                        onValueChange = onBrightnessChange,
                        valueRange = 0.08f..1f
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(start = 16.dp), thickness = 0.5.dp)
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Wallpaper",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WallpaperStyle.entries.forEach { style ->
                            val selected = state.wallpaperStyle == style
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectWallpaper(style) },
                                label = { Text(style.displayName, fontSize = 11.sp) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // About Device Card
        item {
            SettingsGroupCard {
                SettingsActionRow(
                    icon = Icons.Rounded.Smartphone,
                    iconBg = Color(0xFF8E8E93),
                    title = "Device Model",
                    trailingText = state.telemetry.deviceModel,
                    onClick = {}
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                SettingsActionRow(
                    icon = Icons.Rounded.Info,
                    iconBg = Color(0xFF8E8E93),
                    title = "OS Version",
                    trailingText = state.telemetry.osVersion,
                    onClick = {}
                )
                HorizontalDivider(modifier = Modifier.padding(start = 56.dp), thickness = 0.5.dp)
                SettingsActionRow(
                    icon = Icons.Rounded.Storage,
                    iconBg = Color(0xFF8E8E93),
                    title = "Storage Available",
                    trailingText = "${state.telemetry.freeStorageGb} / ${state.telemetry.totalStorageGb} GB",
                    onClick = { onOpenAndroidSettings(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }
                )
            }
        }
    }
}

@Composable
private fun SettingsGroupCard(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface),
        content = content
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    trailingText: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = title,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = trailingText,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Icon(
            imageVector = Icons.Rounded.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    iconBg: Color,
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
        }
        Text(
            text = title,
            fontSize = 15.sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
