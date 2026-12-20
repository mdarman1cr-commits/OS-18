package com.example.os.ui.screens.apps

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.PhoneCallback
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.OsUiState
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosRed

private enum class PhoneTab(val title: String) {
    FAVORITES("Favorites"),
    RECENTS("Recents"),
    CONTACTS("Contacts"),
    KEYPAD("Keypad")
}

@Composable
fun PhoneAppScreen(
    state: OsUiState,
    onDialDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onPlaceCall: (name: String, number: String, useAndroidSystemDialer: Boolean) -> Unit,
    onTriggerIncomingDemo: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(PhoneTab.KEYPAD) }
    var useCarrierDial by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (selectedTab) {
                PhoneTab.FAVORITES -> {
                    val favs = state.contacts.filter { it.isFavorite }
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "Favorites",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        items(favs, key = { it.id }) { contact ->
                            ContactPhoneRow(
                                name = contact.name,
                                subtitle = "${contact.label} • ${contact.phoneNumber}",
                                onCall = { onPlaceCall(contact.name, contact.phoneNumber, useCarrierDial) }
                            )
                        }
                    }
                }

                PhoneTab.RECENTS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "Recents",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        items(state.recentCalls, key = { it.id }) { recent ->
                            ContactPhoneRow(
                                name = recent.name,
                                subtitle = "${recent.type} • ${recent.timeText}",
                                nameColor = if (recent.type == "Missed") IosRed else MaterialTheme.colorScheme.onBackground,
                                onCall = { onPlaceCall(recent.name, recent.phoneNumber, useCarrierDial) }
                            )
                        }
                    }
                }

                PhoneTab.CONTACTS -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            Text(
                                text = "Contacts",
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                        items(state.contacts, key = { it.id }) { contact ->
                            ContactPhoneRow(
                                name = contact.name,
                                subtitle = contact.phoneNumber,
                                onCall = { onPlaceCall(contact.name, contact.phoneNumber, useCarrierDial) }
                            )
                        }
                    }
                }

                PhoneTab.KEYPAD -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top toggles: Demo Incoming Slide-to-Answer + Real Carrier toggle
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = onTriggerIncomingDemo,
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.testTag("phone_incoming_demo_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.PhoneCallback,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Test Incoming", fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "SIM Call",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Switch(
                                    checked = useCarrierDial,
                                    onCheckedChange = { useCarrierDial = it }
                                )
                            }
                        }

                        // Dialed number readout
                        Text(
                            text = state.dialerInput.ifEmpty { "Enter Number" },
                            fontSize = if (state.dialerInput.isEmpty()) 22.sp else 34.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (state.dialerInput.isEmpty()) {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            } else {
                                MaterialTheme.colorScheme.onBackground
                            },
                            maxLines = 1
                        )

                        // Classic iOS 3x4 Keypad Grid
                        Column(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            val pad = listOf(
                                listOf('1' to "", '2' to "ABC", '3' to "DEF"),
                                listOf('4' to "GHI", '5' to "JKL", '6' to "MNO"),
                                listOf('7' to "PQRS", '8' to "TUV", '9' to "WXYZ"),
                                listOf('*' to "", '0' to "+", '#' to "")
                            )
                            pad.forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                                    row.forEach { (digit, sub) ->
                                        Column(
                                            modifier = Modifier
                                                .size(72.dp)
                                                .clip(CircleShape)
                                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                                .clickable { onDialDigit(digit) },
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Text(
                                                text = digit.toString(),
                                                fontSize = 28.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            if (sub.isNotEmpty()) {
                                                Text(
                                                    text = sub,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 1.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Call + Backspace row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(64.dp))
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .background(IosGreen)
                                    .clickable {
                                        val targetNum = state.dialerInput.ifBlank { "+91 98765 43210" }
                                        onPlaceCall(targetNum, targetNum, useCarrierDial)
                                    }
                                    .testTag("phone_dial_call_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Call,
                                    contentDescription = "Call",
                                    tint = Color.White,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Box(
                                modifier = Modifier.width(64.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (state.dialerInput.isNotEmpty()) {
                                    IconButton(onClick = onBackspace) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                            contentDescription = "Delete digit",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom iOS Phone Tab Bar
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        ) {
            PhoneTab.entries.forEach { tab ->
                val icon = when (tab) {
                    PhoneTab.FAVORITES -> Icons.Rounded.Star
                    PhoneTab.RECENTS -> Icons.Rounded.Schedule
                    PhoneTab.CONTACTS -> Icons.Rounded.AccountCircle
                    PhoneTab.KEYPAD -> Icons.Rounded.Dialpad
                }
                NavigationBarItem(
                    selected = selectedTab == tab,
                    onClick = { selectedTab = tab },
                    icon = { Icon(icon, contentDescription = tab.title) },
                    label = { Text(tab.title, fontSize = 11.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = IosBlue,
                        selectedTextColor = IosBlue,
                        indicatorColor = IosBlue.copy(alpha = 0.12f)
                    )
                )
            }
        }
    }
}

@Composable
private fun ContactPhoneRow(
    name: String,
    subtitle: String,
    nameColor: Color = MaterialTheme.colorScheme.onBackground,
    onCall: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onCall)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = nameColor
            )
            Text(
                text = subtitle,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(IosGreen.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Call,
                contentDescription = "Call $name",
                tint = IosGreen,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
