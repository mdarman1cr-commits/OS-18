package com.example.os.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.os.OsUiState
import com.example.os.OsViewModel
import com.example.os.model.BuiltInAppId
import com.example.os.model.CallOverlayState
import com.example.os.model.DynamicIslandActivity
import com.example.os.model.OsStage
import com.example.os.ui.components.OsStatusBarAndDynamicIsland
import com.example.os.ui.components.OsWallpaper
import com.example.os.ui.screens.apps.*
import com.example.ui.theme.IosBlue
import com.example.ui.theme.IosGreen
import com.example.ui.theme.IosRed

@Composable
fun OsRootContainer(viewModel: OsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val activity = context as? Activity

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        viewModel.refreshSystemState()
    }

    val defaultLauncherActivity = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) {
        viewModel.refreshSystemState()
    }

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            kotlinx.coroutines.delay(2200)
            viewModel.clearToast()
        }
    }

    val isDarkAppSurface = when (state.openApp) {
        BuiltInAppId.CAMERA, BuiltInAppId.CALCULATOR, BuiltInAppId.CLOCK, BuiltInAppId.WEATHER -> true
        null -> true
        else -> state.isDarkMode
    }
    val lightStatusBarContent = state.stage == OsStage.LOCK_SCREEN ||
        state.isControlCenterOpen ||
        state.callOverlay !is CallOverlayState.None ||
        state.openApp == null ||
        isDarkAppSurface

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.stage == OsStage.ONBOARDING) {
            OnboardingScreen(
                permissions = state.permissions,
                isDefaultLauncher = state.isDefaultHomeLauncher,
                onRequestPermissions = {
                    val perms = viewModel.systemBridge.requiredRuntimePermissions().toTypedArray()
                    permissionsLauncher.launch(perms)
                },
                onSetDefaultLauncher = {
                    val intent = viewModel.systemBridge.buildDefaultLauncherIntent()
                    runCatching { defaultLauncherActivity.launch(intent) }
                        .onFailure {
                            viewModel.systemBridge.openAndroidSystemSettings(Settings.ACTION_HOME_SETTINGS)
                        }
                },
                onStartOs = { viewModel.completeOnboarding() }
            )
            return@Box
        }

        // Wallpaper always forms the base of the OS
        OsWallpaper(style = state.wallpaperStyle)

        // Lock Screen or Home Screen
        AnimatedContent(
            targetState = state.stage,
            transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(200)) },
            label = "osStage"
        ) { stage ->
            when (stage) {
                OsStage.LOCK_SCREEN -> {
                    LockScreen(
                        timeText = state.currentTimeText,
                        dateText = state.lockDateText,
                        notifications = state.lockNotifications,
                        isFlashlightOn = state.isFlashlightOn,
                        onToggleFlashlight = { viewModel.toggleFlashlight() },
                        onOpenCamera = {
                            viewModel.unlockToHome()
                            viewModel.openBuiltInApp(BuiltInAppId.CAMERA)
                        },
                        onNotificationClick = { notif ->
                            viewModel.unlockToHome()
                            if (notif.targetApp == BuiltInAppId.PHONE) {
                                viewModel.triggerIncomingCallDemo()
                            } else {
                                viewModel.openBuiltInApp(notif.targetApp)
                            }
                        },
                        onDismissNotification = { viewModel.dismissNotification(it) },
                        onUnlock = { viewModel.unlockToHome() }
                    )
                }

                OsStage.HOME -> {
                    HomeScreen(
                        state = state,
                        onOpenBuiltInApp = { viewModel.openBuiltInApp(it) },
                        onLaunchAndroidApp = { viewModel.launchInstalledAndroidApp(it) },
                        onSetJiggleMode = { viewModel.setJiggleMode(it) },
                        onTriggerIncomingCallDemo = { viewModel.triggerIncomingCallDemo() },
                        onOpenControlCenter = { viewModel.setControlCenterOpen(true) }
                    )
                }

                OsStage.ONBOARDING -> Unit
            }
        }

        // Active Built-In OS App Layer
        AnimatedVisibility(
            visible = state.stage == OsStage.HOME && state.openApp != null,
            enter = scaleIn(initialScale = 0.88f, animationSpec = tween(220)) + fadeIn(tween(180)),
            exit = scaleOut(targetScale = 0.88f, animationSpec = tween(200)) + fadeOut(tween(160))
        ) {
            state.openApp?.let { activeApp ->
                OpenAppShell(
                    appId = activeApp,
                    state = state,
                    viewModel = viewModel,
                    onRequestPermissions = {
                        val perms = viewModel.systemBridge.requiredRuntimePermissions().toTypedArray()
                        permissionsLauncher.launch(perms)
                    },
                    onSetDefaultLauncher = {
                        val intent = viewModel.systemBridge.buildDefaultLauncherIntent()
                        runCatching { defaultLauncherActivity.launch(intent) }
                            .onFailure {
                                viewModel.systemBridge.openAndroidSystemSettings(Settings.ACTION_HOME_SETTINGS)
                            }
                    },
                    onBrightnessChange = { viewModel.updateBrightness(activity, it) },
                    onGoHome = { viewModel.goHome() }
                )
            }
        }

        var isCallMinimizedToIsland by remember { mutableStateOf(false) }
        LaunchedEffect(state.callOverlay) {
            if (state.callOverlay is CallOverlayState.None || state.callOverlay is CallOverlayState.Incoming) {
                isCallMinimizedToIsland = false
            }
        }

        if (state.callOverlay is CallOverlayState.Incoming ||
            (state.callOverlay is CallOverlayState.Active && !isCallMinimizedToIsland)
        ) {
            CallOverlayScreen(
                callState = state.callOverlay,
                onAnswerIncoming = { viewModel.answerIncomingCall() },
                onDeclineOrEnd = { viewModel.declineOrEndCall() },
                onMinimizeToIsland = {
                    isCallMinimizedToIsland = true
                    viewModel.minimizeCallToIsland()
                },
                onToggleMute = { viewModel.toggleCallMute() },
                onToggleSpeaker = { viewModel.toggleCallSpeaker() },
                onToggleKeypad = { viewModel.toggleCallKeypad() },
                onDialDigit = { viewModel.appendDialDigit(it) }
            )
        }

        // Control Center Overlay
        AnimatedVisibility(
            visible = state.isControlCenterOpen,
            enter = slideInVertically(initialOffsetY = { -it / 2 }) + fadeIn(tween(200)),
            exit = slideOutVertically(targetOffsetY = { -it / 2 }) + fadeOut(tween(180))
        ) {
            ControlCenterOverlay(
                state = state,
                onClose = { viewModel.setControlCenterOpen(false) },
                onToggleAirplane = { viewModel.toggleAirplaneMode() },
                onToggleCellular = { viewModel.toggleCellular() },
                onToggleWifi = { viewModel.toggleWifi() },
                onToggleBluetooth = { viewModel.toggleBluetooth() },
                onToggleOrientation = { viewModel.toggleOrientationLock() },
                onToggleFocus = { viewModel.toggleFocus() },
                onToggleFlashlight = { viewModel.toggleFlashlight() },
                onBrightnessChange = { viewModel.updateBrightness(activity, it) },
                onVolumeChange = { viewModel.updateVolume(it) },
                onMusicToggle = { viewModel.toggleMusicPlayPause() },
                onMusicPrev = { viewModel.previousMusicTrack() },
                onMusicNext = { viewModel.nextMusicTrack() },
                onOpenQuickApp = { app ->
                    viewModel.setControlCenterOpen(false)
                    if (state.stage == OsStage.LOCK_SCREEN) viewModel.unlockToHome()
                    viewModel.openBuiltInApp(app)
                },
                onLockDevice = { viewModel.lockDevice() }
            )
        }

        // Persistent Top Status Bar + Interactive Dynamic Island (always above apps/home/lock)
        if (!state.isControlCenterOpen && state.callOverlay !is CallOverlayState.Incoming) {
            OsStatusBarAndDynamicIsland(
                timeText = state.currentTimeText,
                batteryLevel = state.telemetry.batteryLevel,
                isCharging = state.telemetry.isCharging,
                isWifiEnabled = state.isWifiEnabled,
                isAirplaneMode = state.isAirplaneMode,
                lightContent = lightStatusBarContent,
                activity = state.activeDynamicIsland,
                isExpanded = state.isDynamicIslandExpanded,
                onToggleIslandExpand = { viewModel.toggleDynamicIslandExpanded() },
                onOpenControlCenter = { viewModel.setControlCenterOpen(true) },
                onIslandOpenCall = {
                    isCallMinimizedToIsland = false
                    viewModel.setDynamicIslandExpanded(false)
                },
                onIslandToggleCallMute = { viewModel.toggleCallMute() },
                onIslandEndCall = { viewModel.declineOrEndCall() },
                onIslandAnswerCall = { viewModel.answerIncomingCall() },
                onIslandMusicToggle = { viewModel.toggleMusicPlayPause() },
                onIslandMusicNext = { viewModel.nextMusicTrack() },
                onIslandTimerToggle = { viewModel.toggleTimerPause() },
                onIslandTimerReset = { viewModel.resetTimer() }
            )
        }

        // Toast Feedback
        state.toastMessage?.let { msg ->
            Surface(
                color = Color(0xE61C1C1E),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 96.dp)
            ) {
                Text(
                    text = msg,
                    color = Color.White,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun OpenAppShell(
    appId: BuiltInAppId,
    state: OsUiState,
    viewModel: OsViewModel,
    onRequestPermissions: () -> Unit,
    onSetDefaultLauncher: () -> Unit,
    onBrightnessChange: (Float) -> Unit,
    onGoHome: () -> Unit
) {
    BackHandler { onGoHome() }

    val context = LocalContext.current
    val isDarkApp = appId in listOf(BuiltInAppId.CAMERA, BuiltInAppId.CALCULATOR, BuiltInAppId.CLOCK, BuiltInAppId.WEATHER)
    val bgColor = if (isDarkApp) Color.Black else MaterialTheme.colorScheme.background

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .statusBarsPadding()
            .padding(top = 46.dp)
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.weight(1f)) {
            when (appId) {
                BuiltInAppId.PHONE -> PhoneAppScreen(
                    state = state,
                    onDialDigit = { viewModel.appendDialDigit(it) },
                    onBackspace = { viewModel.backspaceDialDigit() },
                    onPlaceCall = { name, num, systemDial ->
                        viewModel.startOutgoingCall(name, num, alsoDialAndroidSystem = systemDial)
                    },
                    onTriggerIncomingDemo = { viewModel.triggerIncomingCallDemo() }
                )

                BuiltInAppId.SETTINGS -> SettingsAppScreen(
                    state = state,
                    onToggleAirplane = { viewModel.toggleAirplaneMode() },
                    onToggleWifi = { viewModel.toggleWifi() },
                    onToggleBluetooth = { viewModel.toggleBluetooth() },
                    onToggleDarkMode = { viewModel.setDarkMode(it) },
                    onSelectWallpaper = { viewModel.setWallpaper(it) },
                    onBrightnessChange = onBrightnessChange,
                    onSetDefaultLauncher = onSetDefaultLauncher,
                    onRequestPermissions = onRequestPermissions,
                    onOpenAndroidSettings = { action -> viewModel.systemBridge.openAndroidSystemSettings(action) },
                    onToggleNativeDirectLaunch = { viewModel.setLaunchNativeDirectly(it) },
                    onUpdateOwnerName = { viewModel.setOwnerName(it) }
                )

                BuiltInAppId.CAMERA -> CameraAppScreen(
                    lastPhoto = state.photos.firstOrNull(),
                    onPhotoCaptured = { uri -> viewModel.addPickedPhoto(uri) },
                    onOpenPhotos = { viewModel.openBuiltInApp(BuiltInAppId.PHOTOS) }
                )

                BuiltInAppId.PHOTOS -> PhotosAppScreen(
                    photos = state.photos,
                    onPickDevicePhoto = { uri -> viewModel.addPickedPhoto(uri) }
                )

                BuiltInAppId.MESSAGES -> MessagesAppScreen(
                    state = state,
                    onSelectThread = { viewModel.selectChatThread(it) },
                    onSendMessage = { threadId, text -> viewModel.sendChatMessage(threadId, text) }
                )

                BuiltInAppId.SAFARI -> SafariAppScreen()

                BuiltInAppId.CALCULATOR -> CalculatorAppScreen()

                BuiltInAppId.CLOCK -> ClockAppScreen(
                    state = state,
                    onStartTimer = { viewModel.startTimer(it) },
                    onToggleTimerPause = { viewModel.toggleTimerPause() },
                    onResetTimer = { viewModel.resetTimer() }
                )

                BuiltInAppId.MUSIC -> MusicAppScreen(
                    state = state,
                    onSelectTrack = { viewModel.selectMusicTrack(it) },
                    onTogglePlay = { viewModel.toggleMusicPlayPause() },
                    onNext = { viewModel.nextMusicTrack() },
                    onPrev = { viewModel.previousMusicTrack() }
                )

                BuiltInAppId.NOTES -> NotesAppScreen(
                    state = state,
                    onAddNote = { title, body -> viewModel.addNote(title, body) },
                    onDeleteNote = { viewModel.deleteNote(it) }
                )

                BuiltInAppId.REMINDERS -> RemindersAppScreen(
                    state = state,
                    onAddReminder = { viewModel.addReminder(it) },
                    onToggleReminder = { viewModel.toggleReminder(it) }
                )

                BuiltInAppId.APP_STORE -> AppStoreDiscoveryScreen(
                    installedApps = state.installedAndroidApps,
                    onLaunchAndroidApp = { viewModel.launchInstalledAndroidApp(it) }
                )

                BuiltInAppId.WEATHER -> WeatherAppScreen()

                BuiltInAppId.CALENDAR -> SimpleMiniAppView(
                    title = "Calendar",
                    subtitle = state.lockDateText,
                    highlight = "No upcoming events today",
                    accent = IosRed
                )

                BuiltInAppId.MAIL -> SimpleMiniAppView(
                    title = "Mail",
                    subtitle = "Inbox (2 Unread)",
                    highlight = "Welcome to OS 18 Launcher — all system tools & Android apps are ready.",
                    accent = IosBlue
                )

                BuiltInAppId.FACETIME -> SimpleMiniAppView(
                    title = "FaceTime",
                    subtitle = "Audio & Video Calling",
                    highlight = "Tap below to start a call or test the Slide-to-Answer experience.",
                    accent = IosGreen,
                    actionLabel = "Start Call",
                    onAction = { viewModel.openBuiltInApp(BuiltInAppId.PHONE) }
                )

                BuiltInAppId.MAPS -> SimpleMiniAppView(
                    title = "Maps",
                    subtitle = "Darbhanga • Ready to Navigate",
                    highlight = "Open native Maps for turn-by-turn GPS navigation.",
                    accent = IosBlue,
                    actionLabel = "Open Device Maps",
                    onAction = {
                        runCatching {
                            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=Darbhanga"))
                                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            context.startActivity(mapIntent)
                        }
                    }
                )
            }
        }

        // Bottom iOS Home Indicator Bar (swipe up or tap to return Home)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(if (isDarkApp) Color.Black else MaterialTheme.colorScheme.surface)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount < -18f) onGoHome()
                    }
                }
                .clickable(onClick = onGoHome)
                .padding(vertical = 10.dp)
                .testTag("home_indicator_bar"),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(134.dp)
                    .height(5.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (isDarkApp) Color.White.copy(alpha = 0.85f) else Color.Black.copy(alpha = 0.72f))
            )
        }
    }
}

@Composable
private fun SimpleMiniAppView(
    title: String,
    subtitle: String,
    highlight: String,
    accent: Color,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(title, fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(MaterialTheme.colorScheme.surface)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(subtitle, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = accent)
            Text(highlight, fontSize = 15.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(actionLabel, color = Color.White)
                }
            }
        }
    }
}
