package com.example.os

import android.app.Activity
import android.app.Application
import android.net.Uri
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.os.data.OsPreferencesRepository
import com.example.os.model.*
import com.example.os.system.AndroidSystemBridge
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class OsUiState(
    val stage: OsStage = OsStage.ONBOARDING,
    val openApp: BuiltInAppId? = null,
    val isControlCenterOpen: Boolean = false,
    val isDynamicIslandExpanded: Boolean = false,
    val isJiggleMode: Boolean = false,
    val currentTimeText: String = "9:41",
    val lockDateText: String = "Monday, Dec 22",
    val calendarDayShort: String = "MON",
    val calendarDayNum: String = "22",
    val isDarkMode: Boolean = false,
    val wallpaperStyle: WallpaperStyle = WallpaperStyle.MOUNTAIN_SUNSET,
    val ownerName: String = "OS User",
    val launchNativeAppsDirectly: Boolean = false,
    val isDefaultHomeLauncher: Boolean = false,
    val permissions: List<PermissionStatus> = emptyList(),
    val telemetry: DeviceTelemetry = DeviceTelemetry(),
    // Connectivity & Hardware states
    val isWifiEnabled: Boolean = true,
    val isBluetoothEnabled: Boolean = true,
    val isAirplaneMode: Boolean = false,
    val isCellularEnabled: Boolean = true,
    val isFocusEnabled: Boolean = false,
    val isOrientationLocked: Boolean = false,
    val isFlashlightOn: Boolean = false,
    val brightness: Float = 0.82f,
    val volume: Float = 0.65f,
    // Installed Android apps & Home layout
    val installedAndroidApps: List<InstalledAndroidApp> = emptyList(),
    val homePageApps: List<HomeTile> = defaultHomeTiles(),
    val dockApps: List<HomeTile> = defaultDockTiles(),
    val lockNotifications: List<LockNotification> = defaultNotifications(),
    // Dynamic Island & Call overlay
    val dynamicIslandAlert: DynamicIslandActivity.StatusAlert? = null,
    val callOverlay: CallOverlayState = CallOverlayState.None,
    // Music
    val musicTracks: List<MusicTrack> = defaultMusicTracks(),
    val currentTrackIndex: Int = 0,
    val isMusicPlaying: Boolean = false,
    val musicProgressSeconds: Int = 42,
    // Timer
    val timerTotalSeconds: Int = 300,
    val timerRemainingSeconds: Int = 300,
    val isTimerRunning: Boolean = false,
    // Phone & Contacts
    val contacts: List<ContactEntry> = defaultContacts(),
    val recentCalls: List<RecentCallEntry> = defaultRecentCalls(),
    val dialerInput: String = "",
    // Messages
    val chatThreads: List<ChatThread> = defaultChatThreads(),
    val activeThreadId: String? = null,
    // Notes & Reminders
    val notes: List<NoteEntry> = defaultNotes(),
    val reminders: List<ReminderEntry> = defaultReminders(),
    // Photos
    val photos: List<PhotoEntry> = defaultPhotos(),
    val toastMessage: String? = null
) {
    val activeDynamicIsland: DynamicIslandActivity
        get() = when {
            callOverlay is CallOverlayState.Incoming -> DynamicIslandActivity.IncomingCall(
                callerName = callOverlay.callerName,
                phoneNumber = callOverlay.phoneNumber
            )
            callOverlay is CallOverlayState.Active -> DynamicIslandActivity.ActiveCall(
                callerName = callOverlay.callerName,
                phoneNumber = callOverlay.phoneNumber,
                durationSeconds = callOverlay.durationSeconds,
                isMuted = callOverlay.isMuted,
                isSpeaker = callOverlay.isSpeaker
            )
            dynamicIslandAlert != null -> dynamicIslandAlert
            isTimerRunning -> DynamicIslandActivity.TimerRunning(
                remainingSeconds = timerRemainingSeconds,
                totalSeconds = timerTotalSeconds,
                isPaused = false
            )
            isMusicPlaying -> {
                val track = musicTracks.getOrElse(currentTrackIndex) { musicTracks.first() }
                DynamicIslandActivity.NowPlaying(
                    trackTitle = track.title,
                    artist = track.artist,
                    isPlaying = true,
                    progress = (musicProgressSeconds.toFloat() / track.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
                )
            }
            else -> DynamicIslandActivity.Idle
        }
}

class OsViewModel(application: Application) : AndroidViewModel(application) {

    val systemBridge = AndroidSystemBridge(application)
    private val prefsRepo = OsPreferencesRepository(application)

    private val _uiState = MutableStateFlow(OsUiState())
    val uiState: StateFlow<OsUiState> = _uiState.asStateFlow()

    init {
        refreshSystemState()
        observePreferences()
        startLiveTickers()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            prefsRepo.settingsFlow.collect { saved ->
                _uiState.update { state ->
                    val targetStage = if (saved.onboardingCompleted && state.stage == OsStage.ONBOARDING) {
                        OsStage.LOCK_SCREEN
                    } else if (!saved.onboardingCompleted) {
                        OsStage.ONBOARDING
                    } else {
                        state.stage
                    }
                    state.copy(
                        stage = targetStage,
                        isDarkMode = saved.isDarkMode,
                        wallpaperStyle = saved.wallpaperStyle,
                        ownerName = saved.ownerName,
                        launchNativeAppsDirectly = saved.launchNativeAppsDirectly
                    )
                }
            }
        }
    }

    fun refreshSystemState() {
        viewModelScope.launch {
            val perms = systemBridge.checkPermissions()
            val telemetry = systemBridge.readTelemetry()
            val isDefaultHome = systemBridge.isDefaultHomeLauncher()
            val volume = systemBridge.getMusicVolumeFraction()
            val installedApps = systemBridge.loadInstalledApps()
            val deviceContacts = systemBridge.loadDeviceContacts()

            _uiState.update { state ->
                val mergedContacts = if (deviceContacts.isNotEmpty()) {
                    (deviceContacts + defaultContacts()).distinctBy { it.phoneNumber }
                } else {
                    state.contacts
                }
                state.copy(
                    permissions = perms,
                    telemetry = telemetry,
                    isDefaultHomeLauncher = isDefaultHome,
                    volume = volume,
                    installedAndroidApps = installedApps,
                    contacts = mergedContacts
                )
            }
        }
    }

    private fun startLiveTickers() {
        viewModelScope.launch {
            val timeFmt = SimpleDateFormat("h:mm", Locale.getDefault())
            val dateFmt = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
            val dayShortFmt = SimpleDateFormat("EEE", Locale.getDefault())
            val dayNumFmt = SimpleDateFormat("d", Locale.getDefault())

            while (true) {
                val now = Date()
                _uiState.update { state ->
                    val nextCall = when (val c = state.callOverlay) {
                        is CallOverlayState.Active -> c.copy(durationSeconds = c.durationSeconds + 1)
                        else -> c
                    }
                    val nextTimer = if (state.isTimerRunning && state.timerRemainingSeconds > 0) {
                        state.timerRemainingSeconds - 1
                    } else {
                        state.timerRemainingSeconds
                    }
                    val timerStillRunning = state.isTimerRunning && nextTimer > 0

                    val track = state.musicTracks.getOrElse(state.currentTrackIndex) { state.musicTracks.first() }
                    val nextMusicSec = if (state.isMusicPlaying) {
                        if (state.musicProgressSeconds + 1 >= track.durationSeconds) 0 else state.musicProgressSeconds + 1
                    } else {
                        state.musicProgressSeconds
                    }

                    state.copy(
                        currentTimeText = timeFmt.format(now),
                        lockDateText = dateFmt.format(now),
                        calendarDayShort = dayShortFmt.format(now).uppercase(),
                        calendarDayNum = dayNumFmt.format(now),
                        callOverlay = nextCall,
                        timerRemainingSeconds = nextTimer,
                        isTimerRunning = timerStillRunning,
                        musicProgressSeconds = nextMusicSec
                    )
                }
                delay(1000L)
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            prefsRepo.setOnboardingCompleted(true)
            refreshSystemState()
            _uiState.update { it.copy(stage = OsStage.LOCK_SCREEN) }
        }
    }

    fun unlockToHome() {
        systemBridge.vibrateTap(heavy = false)
        _uiState.update { it.copy(stage = OsStage.HOME, isControlCenterOpen = false) }
    }

    fun lockDevice() {
        systemBridge.vibrateTap(heavy = false)
        _uiState.update {
            it.copy(
                stage = OsStage.LOCK_SCREEN,
                openApp = null,
                isControlCenterOpen = false,
                isDynamicIslandExpanded = false,
                isJiggleMode = false
            )
        }
    }

    fun openBuiltInApp(appId: BuiltInAppId) {
        systemBridge.vibrateTap(heavy = false)
        if (_uiState.value.isJiggleMode) {
            _uiState.update { it.copy(isJiggleMode = false) }
            return
        }
        if (appId == BuiltInAppId.SETTINGS && _uiState.value.launchNativeAppsDirectly) {
            systemBridge.openAndroidSystemSettings(Settings.ACTION_SETTINGS)
            return
        }
        val nativeMappedApps = setOf(
            BuiltInAppId.CAMERA,
            BuiltInAppId.PHOTOS,
            BuiltInAppId.SAFARI,
            BuiltInAppId.MESSAGES,
            BuiltInAppId.MUSIC,
            BuiltInAppId.CALENDAR,
            BuiltInAppId.MAIL,
            BuiltInAppId.CALCULATOR,
            BuiltInAppId.CLOCK,
            BuiltInAppId.MAPS,
            BuiltInAppId.APP_STORE
        )
        if (appId in nativeMappedApps) {
            val launched = systemBridge.launchNativeEquivalent(appId, _uiState.value.installedAndroidApps)
            if (launched) return
        }
        _uiState.update {
            it.copy(
                stage = OsStage.HOME,
                openApp = appId,
                isControlCenterOpen = false,
                isDynamicIslandExpanded = false
            )
        }
    }

    fun launchInstalledAndroidApp(app: InstalledAndroidApp) {
        systemBridge.vibrateTap(heavy = false)
        if (_uiState.value.isJiggleMode) {
            _uiState.update { it.copy(isJiggleMode = false) }
            return
        }
        val launched = systemBridge.launchAndroidApp(app.packageName)
        if (!launched) {
            app.mappedBuiltInId?.let { openBuiltInApp(it) }
                ?: showToast("Unable to launch ${app.label}")
        }
    }

    fun goHome() {
        systemBridge.vibrateTap(heavy = false)
        _uiState.update {
            it.copy(
                openApp = null,
                isControlCenterOpen = false,
                isDynamicIslandExpanded = false,
                isJiggleMode = false
            )
        }
    }

    fun setControlCenterOpen(open: Boolean) {
        _uiState.update { it.copy(isControlCenterOpen = open, isDynamicIslandExpanded = false) }
    }

    fun toggleDynamicIslandExpanded() {
        systemBridge.vibrateTap(heavy = false)
        _uiState.update { it.copy(isDynamicIslandExpanded = !it.isDynamicIslandExpanded) }
    }

    fun setDynamicIslandExpanded(expanded: Boolean) {
        _uiState.update { it.copy(isDynamicIslandExpanded = expanded) }
    }

    fun setJiggleMode(enabled: Boolean) {
        if (enabled) systemBridge.vibrateTap(heavy = true)
        _uiState.update { it.copy(isJiggleMode = enabled) }
    }

    // --- Control Center & Hardware Toggles ---

    fun toggleWifi() {
        _uiState.update { it.copy(isWifiEnabled = !it.isWifiEnabled) }
        showIslandAlert(
            title = if (_uiState.value.isWifiEnabled) "Wi-Fi On" else "Wi-Fi Off",
            subtitle = _uiState.value.telemetry.wifiName,
            accent = Color(0xFF007AFF)
        )
    }

    fun toggleBluetooth() {
        _uiState.update { it.copy(isBluetoothEnabled = !it.isBluetoothEnabled) }
        showIslandAlert(
            title = if (_uiState.value.isBluetoothEnabled) "Bluetooth On" else "Bluetooth Off",
            subtitle = "Accessories",
            accent = Color(0xFF007AFF)
        )
    }

    fun toggleAirplaneMode() {
        val next = !_uiState.value.isAirplaneMode
        _uiState.update {
            it.copy(
                isAirplaneMode = next,
                isCellularEnabled = !next,
                isWifiEnabled = if (next) false else it.isWifiEnabled
            )
        }
        showIslandAlert(
            title = if (next) "Airplane Mode On" else "Airplane Mode Off",
            subtitle = if (next) "Wireless Off" else "Network Ready",
            accent = Color(0xFFFF9500)
        )
    }

    fun toggleCellular() {
        _uiState.update { it.copy(isCellularEnabled = !it.isCellularEnabled) }
    }

    fun toggleFocus() {
        val next = !_uiState.value.isFocusEnabled
        _uiState.update { it.copy(isFocusEnabled = next) }
        showIslandAlert(
            title = if (next) "Do Not Disturb On" else "Focus Off",
            subtitle = if (next) "Alerts silenced" else "All notifications active",
            accent = Color(0xFF5856D6)
        )
    }

    fun toggleOrientationLock() {
        _uiState.update { it.copy(isOrientationLocked = !it.isOrientationLocked) }
    }

    fun toggleFlashlight() {
        val desired = !_uiState.value.isFlashlightOn
        systemBridge.setFlashlight(desired)
        _uiState.update { it.copy(isFlashlightOn = desired) }
        showIslandAlert(
            title = if (desired) "Flashlight On" else "Flashlight Off",
            subtitle = "Rear LED Torch",
            accent = Color(0xFFFFCC00)
        )
    }

    fun updateBrightness(activity: Activity?, value: Float) {
        val clamped = value.coerceIn(0.08f, 1f)
        systemBridge.applyWindowBrightness(activity, clamped)
        _uiState.update { it.copy(brightness = clamped) }
    }

    fun updateVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        systemBridge.setMusicVolumeFraction(clamped)
        _uiState.update { it.copy(volume = clamped) }
    }

    private fun showIslandAlert(title: String, subtitle: String, accent: Color) {
        viewModelScope.launch {
            val alert = DynamicIslandActivity.StatusAlert(title, subtitle, accent)
            _uiState.update { it.copy(dynamicIslandAlert = alert) }
            delay(2200L)
            _uiState.update { state ->
                if (state.dynamicIslandAlert == alert) state.copy(dynamicIslandAlert = null) else state
            }
        }
    }

    // --- Phone & Slide-to-Answer Call System ---

    fun appendDialDigit(digit: Char) {
        systemBridge.playDialTone(digit)
        systemBridge.vibrateTap(false)
        _uiState.update { it.copy(dialerInput = (it.dialerInput + digit).take(18)) }
    }

    fun backspaceDialDigit() {
        _uiState.update { it.copy(dialerInput = it.dialerInput.dropLast(1)) }
    }

    fun startOutgoingCall(name: String, number: String, alsoDialAndroidSystem: Boolean = false) {
        if (number.isBlank()) return
        systemBridge.vibrateTap(true)
        val displayName = name.ifBlank { number }
        val newRecent = RecentCallEntry(
            id = UUID.randomUUID().toString(),
            name = displayName,
            phoneNumber = number,
            type = "Outgoing",
            timeText = "Just now"
        )
        _uiState.update {
            it.copy(
                callOverlay = CallOverlayState.Active(
                    callerName = displayName,
                    phoneNumber = number,
                    durationSeconds = 0
                ),
                recentCalls = listOf(newRecent) + it.recentCalls
            )
        }
        if (alsoDialAndroidSystem) {
            systemBridge.placeRealPhoneCall(number)
        }
    }

    fun triggerIncomingCallDemo(callerName: String = "Arman Bhai", number: String = "+91 98765 43210") {
        systemBridge.vibrateTap(true)
        _uiState.update {
            it.copy(
                isControlCenterOpen = false,
                isDynamicIslandExpanded = false,
                callOverlay = CallOverlayState.Incoming(
                    callerName = callerName,
                    phoneNumber = number,
                    callerLabel = "OS Audio"
                )
            )
        }
    }

    fun answerIncomingCall() {
        val current = _uiState.value.callOverlay as? CallOverlayState.Incoming ?: return
        systemBridge.vibrateTap(true)
        val recent = RecentCallEntry(
            id = UUID.randomUUID().toString(),
            name = current.callerName,
            phoneNumber = current.phoneNumber,
            type = "Incoming",
            timeText = "Just now"
        )
        _uiState.update {
            it.copy(
                callOverlay = CallOverlayState.Active(
                    callerName = current.callerName,
                    phoneNumber = current.phoneNumber,
                    durationSeconds = 0
                ),
                recentCalls = listOf(recent) + it.recentCalls
            )
        }
    }

    fun declineOrEndCall() {
        systemBridge.vibrateTap(true)
        _uiState.update { it.copy(callOverlay = CallOverlayState.None, isDynamicIslandExpanded = false) }
    }

    fun minimizeCallToIsland() {
        // Keeps active call state alive in Dynamic Island while returning to Home/App
        val active = _uiState.value.callOverlay as? CallOverlayState.Active ?: return
        _uiState.update {
            it.copy(
                callOverlay = active,
                openApp = null,
                isDynamicIslandExpanded = false
            )
        }
    }

    fun toggleCallMute() {
        _uiState.update { state ->
            val active = state.callOverlay as? CallOverlayState.Active ?: return@update state
            state.copy(callOverlay = active.copy(isMuted = !active.isMuted))
        }
    }

    fun toggleCallSpeaker() {
        _uiState.update { state ->
            val active = state.callOverlay as? CallOverlayState.Active ?: return@update state
            state.copy(callOverlay = active.copy(isSpeaker = !active.isSpeaker))
        }
    }

    fun toggleCallKeypad() {
        _uiState.update { state ->
            val active = state.callOverlay as? CallOverlayState.Active ?: return@update state
            state.copy(callOverlay = active.copy(isKeypadOpen = !active.isKeypadOpen))
        }
    }

    // --- Music & Timer ---

    fun toggleMusicPlayPause() {
        _uiState.update { it.copy(isMusicPlaying = !it.isMusicPlaying) }
    }

    fun nextMusicTrack() {
        _uiState.update { state ->
            val nextIdx = (state.currentTrackIndex + 1) % state.musicTracks.size
            state.copy(currentTrackIndex = nextIdx, musicProgressSeconds = 0, isMusicPlaying = true)
        }
    }

    fun previousMusicTrack() {
        _uiState.update { state ->
            val prevIdx = if (state.currentTrackIndex == 0) state.musicTracks.lastIndex else state.currentTrackIndex - 1
            state.copy(currentTrackIndex = prevIdx, musicProgressSeconds = 0, isMusicPlaying = true)
        }
    }

    fun selectMusicTrack(index: Int) {
        _uiState.update {
            it.copy(
                currentTrackIndex = index.coerceIn(0, it.musicTracks.lastIndex),
                musicProgressSeconds = 0,
                isMusicPlaying = true
            )
        }
    }

    fun startTimer(seconds: Int) {
        _uiState.update {
            it.copy(
                timerTotalSeconds = seconds.coerceAtLeast(10),
                timerRemainingSeconds = seconds.coerceAtLeast(10),
                isTimerRunning = true
            )
        }
    }

    fun toggleTimerPause() {
        _uiState.update { it.copy(isTimerRunning = !it.isTimerRunning) }
    }

    fun resetTimer() {
        _uiState.update { it.copy(isTimerRunning = false, timerRemainingSeconds = it.timerTotalSeconds) }
    }

    // --- Messages, Notes, Reminders, Photos ---

    fun selectChatThread(threadId: String?) {
        _uiState.update { state ->
            val updated = state.chatThreads.map {
                if (it.id == threadId) it.copy(unread = false) else it
            }
            state.copy(activeThreadId = threadId, chatThreads = updated)
        }
    }

    fun sendChatMessage(threadId: String, text: String) {
        val clean = text.trim()
        if (clean.isEmpty()) return
        val newMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            text = clean,
            isFromMe = true,
            timestamp = _uiState.value.currentTimeText
        )
        _uiState.update { state ->
            state.copy(
                chatThreads = state.chatThreads.map { thread ->
                    if (thread.id == threadId) {
                        thread.copy(
                            lastTime = "Now",
                            messages = thread.messages + newMsg
                        )
                    } else thread
                }
            )
        }
    }

    fun addNote(title: String, body: String) {
        if (title.isBlank() && body.isBlank()) return
        val note = NoteEntry(
            id = UUID.randomUUID().toString(),
            title = title.ifBlank { "New Note" },
            body = body,
            updatedAt = _uiState.value.currentTimeText
        )
        _uiState.update { it.copy(notes = listOf(note) + it.notes) }
    }

    fun deleteNote(id: String) {
        _uiState.update { it.copy(notes = it.notes.filterNot { n -> n.id == id }) }
    }

    fun addReminder(title: String) {
        if (title.isBlank()) return
        val item = ReminderEntry(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            dueText = "Today",
            isCompleted = false
        )
        _uiState.update { it.copy(reminders = listOf(item) + it.reminders) }
    }

    fun toggleReminder(id: String) {
        _uiState.update { state ->
            state.copy(
                reminders = state.reminders.map {
                    if (it.id == id) it.copy(isCompleted = !it.isCompleted) else it
                }
            )
        }
    }

    fun addPickedPhoto(uri: Uri) {
        val entry = PhotoEntry(
            id = UUID.randomUUID().toString(),
            title = "Camera Roll",
            dateLabel = "Today",
            album = "Recents",
            uri = uri,
            paletteStart = Color(0xFF0A84FF),
            paletteEnd = Color(0xFF5E5CE6)
        )
        _uiState.update { it.copy(photos = listOf(entry) + it.photos) }
    }

    fun dismissNotification(id: String) {
        _uiState.update { state ->
            state.copy(lockNotifications = state.lockNotifications.filterNot { it.id == id })
        }
    }

    // --- Settings Persistence ---

    fun setDarkMode(dark: Boolean) {
        viewModelScope.launch { prefsRepo.setDarkMode(dark) }
    }

    fun setWallpaper(style: WallpaperStyle) {
        viewModelScope.launch { prefsRepo.setWallpaper(style) }
    }

    fun setOwnerName(name: String) {
        viewModelScope.launch { prefsRepo.setOwnerName(name) }
    }

    fun setLaunchNativeDirectly(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setLaunchNativeDirectly(enabled) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(toastMessage = msg) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        systemBridge.release()
    }
}

private fun defaultHomeTiles(): List<HomeTile> = listOf(
    HomeTile("facetime", "FaceTime", builtInAppId = BuiltInAppId.FACETIME),
    HomeTile("calendar", "Calendar", builtInAppId = BuiltInAppId.CALENDAR),
    HomeTile("photos", "Photos", builtInAppId = BuiltInAppId.PHOTOS),
    HomeTile("camera", "Camera", builtInAppId = BuiltInAppId.CAMERA),
    HomeTile("mail", "Mail", builtInAppId = BuiltInAppId.MAIL, badgeCount = 2),
    HomeTile("notes", "Notes", builtInAppId = BuiltInAppId.NOTES),
    HomeTile("reminders", "Reminders", builtInAppId = BuiltInAppId.REMINDERS, badgeCount = 3),
    HomeTile("clock", "Clock", builtInAppId = BuiltInAppId.CLOCK),
    HomeTile("weather", "Weather", builtInAppId = BuiltInAppId.WEATHER),
    HomeTile("maps", "Maps", builtInAppId = BuiltInAppId.MAPS),
    HomeTile("app_store", "App Store", builtInAppId = BuiltInAppId.APP_STORE),
    HomeTile("calculator", "Calculator", builtInAppId = BuiltInAppId.CALCULATOR),
    HomeTile("settings", "Settings", builtInAppId = BuiltInAppId.SETTINGS)
)

private fun defaultDockTiles(): List<HomeTile> = listOf(
    HomeTile("dock_phone", "Phone", builtInAppId = BuiltInAppId.PHONE),
    HomeTile("dock_safari", "Safari", builtInAppId = BuiltInAppId.SAFARI),
    HomeTile("dock_messages", "Messages", builtInAppId = BuiltInAppId.MESSAGES, badgeCount = 2),
    HomeTile("dock_music", "Music", builtInAppId = BuiltInAppId.MUSIC)
)

private fun defaultNotifications(): List<LockNotification> = listOf(
    LockNotification(
        id = "n1",
        appTitle = "MESSAGES",
        title = "Arman Bhai",
        body = "Good morning! New OS 18 setup looks clean.",
        timeAgo = "2m ago",
        targetApp = BuiltInAppId.MESSAGES
    ),
    LockNotification(
        id = "n2",
        appTitle = "PHONE",
        title = "Tap to test Slide to Answer",
        body = "Try incoming call screen & Dynamic Island live timer.",
        timeAgo = "now",
        targetApp = BuiltInAppId.PHONE
    )
)

private fun defaultMusicTracks(): List<MusicTrack> = listOf(
    MusicTrack("t1", "Midnight Horizons", "Luna Echo", "Alpine Sessions", 214, Color(0xFFFA2D48)),
    MusicTrack("t2", "Golden Hour Drive", "Kieran Vale", "Coastal Lights", 198, Color(0xFF5856D6)),
    MusicTrack("t3", "Electric Rain", "Aria Sol", "Neon Bloom", 242, Color(0xFF0A84FF))
)

private fun defaultContacts(): List<ContactEntry> = listOf(
    ContactEntry("c1", "Arman Bhai", "+91 98765 43210", "mobile", isFavorite = true),
    ContactEntry("c2", "Family Group", "+91 98111 22334", "home", isFavorite = true),
    ContactEntry("c3", "Priya Sharma", "+91 99001 44556", "mobile", isFavorite = true),
    ContactEntry("c4", "Rohan Tech", "+91 97123 77889", "work", isFavorite = false),
    ContactEntry("c5", "Customer Care", "198", "carrier", isFavorite = false)
)

private fun defaultRecentCalls(): List<RecentCallEntry> = listOf(
    RecentCallEntry("r1", "Arman Bhai", "+91 98765 43210", "Incoming", "9:12 AM"),
    RecentCallEntry("r2", "Priya Sharma", "+91 99001 44556", "Outgoing", "Yesterday"),
    RecentCallEntry("r3", "Rohan Tech", "+91 97123 77889", "Missed", "Yesterday")
)

private fun defaultChatThreads(): List<ChatThread> = listOf(
    ChatThread(
        id = "m1",
        senderName = "Arman Bhai",
        senderNumber = "+91 98765 43210",
        unread = true,
        lastTime = "9:12 AM",
        messages = listOf(
            ChatMessage("cm1", "Good morning! How is the new OS looking?", false, "9:10 AM"),
            ChatMessage("cm2", "Super smooth! Dynamic Island & Control Center are live.", true, "9:12 AM")
        )
    ),
    ChatThread(
        id = "m2",
        senderName = "Family Group",
        senderNumber = "+91 98111 22334",
        unread = true,
        lastTime = "Yesterday",
        messages = listOf(
            ChatMessage("cm3", "Dinner at 8 PM tonight!", false, "Yesterday")
        )
    ),
    ChatThread(
        id = "m3",
        senderName = "Priya Sharma",
        senderNumber = "+91 99001 44556",
        unread = false,
        lastTime = "Sat",
        messages = listOf(
            ChatMessage("cm4", "Send the photos from the trip whenever free.", false, "Sat")
        )
    )
)

private fun defaultNotes(): List<NoteEntry> = listOf(
    NoteEntry("note1", "OS 18 Setup Checklist", "Set default Home launcher, test Slide to Answer call, try Control Center brightness & flashlight.", "9:30 AM"),
    NoteEntry("note2", "Weekend Plans", "Morning coffee, mountain drive, capture sunset portraits in Camera.", "Yesterday")
)

private fun defaultReminders(): List<ReminderEntry> = listOf(
    ReminderEntry("rem1", "Set OS 18 as Default Launcher", "Today", false),
    ReminderEntry("rem2", "Try Dynamic Island live timer", "Today", false),
    ReminderEntry("rem3", "Customize wallpaper in Settings", "Tomorrow", false)
)

private fun defaultPhotos(): List<PhotoEntry> = listOf(
    PhotoEntry("p1", "Alpine Sunrise", "Dec 2026", "Memories", null, Color(0xFF1E3A8A), Color(0xFFF59E0B)),
    PhotoEntry("p2", "Ocean Horizon", "Yesterday", "Recent Days", null, Color(0xFF0284C7), Color(0xFF38BDF8)),
    PhotoEntry("p3", "Emerald Valley", "Dec 20", "Recent Days", null, Color(0xFF065F46), Color(0xFF34D399)),
    PhotoEntry("p4", "Twilight Ridge", "Dec 18", "Favourites", null, Color(0xFF4C1D95), Color(0xFFEC4899)),
    PhotoEntry("p5", "Golden Coast", "Dec 14", "Albums", null, Color(0xFFB45309), Color(0xFFFBBF24)),
    PhotoEntry("p6", "Midnight Sky", "Dec 10", "Albums", null, Color(0xFF0F172A), Color(0xFF3B82F6))
)
