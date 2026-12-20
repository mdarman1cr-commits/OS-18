package com.example.os.model

import android.graphics.drawable.Drawable
import android.net.Uri
import androidx.compose.ui.graphics.Color

enum class OsStage {
    ONBOARDING,
    LOCK_SCREEN,
    HOME
}

enum class BuiltInAppId(val title: String) {
    PHONE("Phone"),
    SAFARI("Safari"),
    MESSAGES("Messages"),
    MUSIC("Music"),
    FACETIME("FaceTime"),
    CALENDAR("Calendar"),
    PHOTOS("Photos"),
    CAMERA("Camera"),
    MAIL("Mail"),
    NOTES("Notes"),
    REMINDERS("Reminders"),
    CLOCK("Clock"),
    WEATHER("Weather"),
    APP_STORE("App Store"),
    MAPS("Maps"),
    CALCULATOR("Calculator"),
    SETTINGS("Settings")
}

enum class AppCategory(val label: String) {
    SUGGESTIONS("Suggestions"),
    RECENTLY_ADDED("Recently Added"),
    SOCIAL("Social"),
    ENTERTAINMENT("Entertainment"),
    PRODUCTIVITY("Productivity & Finance"),
    UTILITIES("Utilities")
}

enum class WallpaperStyle(val displayName: String) {
    MOUNTAIN_SUNSET("Alpine Dusk"),
    OCEAN_AURORA("Ocean Aura"),
    COSMIC_NIGHT("Midnight Indigo"),
    SOLAR_FLARE("Sunset Horizon")
}

data class InstalledAndroidApp(
    val packageName: String,
    val label: String,
    val iconDrawable: Drawable?,
    val category: AppCategory,
    val mappedBuiltInId: BuiltInAppId? = null,
    val iosTintColor: Color = Color(0xFF007AFF)
)

data class HomeTile(
    val id: String,
    val title: String,
    val builtInAppId: BuiltInAppId? = null,
    val androidApp: InstalledAndroidApp? = null,
    val badgeCount: Int = 0
)

sealed class DynamicIslandActivity {
    data object Idle : DynamicIslandActivity()
    data class NowPlaying(
        val trackTitle: String,
        val artist: String,
        val isPlaying: Boolean,
        val progress: Float
    ) : DynamicIslandActivity()
    data class ActiveCall(
        val callerName: String,
        val phoneNumber: String,
        val durationSeconds: Int,
        val isMuted: Boolean,
        val isSpeaker: Boolean
    ) : DynamicIslandActivity()
    data class IncomingCall(
        val callerName: String,
        val phoneNumber: String
    ) : DynamicIslandActivity()
    data class TimerRunning(
        val remainingSeconds: Int,
        val totalSeconds: Int,
        val isPaused: Boolean
    ) : DynamicIslandActivity()
    data class StatusAlert(
        val title: String,
        val subtitle: String,
        val accent: Color
    ) : DynamicIslandActivity()
}

sealed class CallOverlayState {
    data object None : CallOverlayState()
    data class Incoming(
        val callerName: String,
        val phoneNumber: String,
        val callerLabel: String = "mobile"
    ) : CallOverlayState()
    data class Active(
        val callerName: String,
        val phoneNumber: String,
        val durationSeconds: Int,
        val isMuted: Boolean = false,
        val isSpeaker: Boolean = false,
        val isKeypadOpen: Boolean = false,
        val isOnHold: Boolean = false
    ) : CallOverlayState()
}

data class ContactEntry(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val label: String = "mobile",
    val isFavorite: Boolean = false
)

data class RecentCallEntry(
    val id: String,
    val name: String,
    val phoneNumber: String,
    val type: String, // "Outgoing", "Incoming", "Missed"
    val timeText: String
)

data class ChatMessage(
    val id: String,
    val text: String,
    val isFromMe: Boolean,
    val timestamp: String
)

data class ChatThread(
    val id: String,
    val senderName: String,
    val senderNumber: String,
    val unread: Boolean,
    val lastTime: String,
    val messages: List<ChatMessage>
)

data class NoteEntry(
    val id: String,
    val title: String,
    val body: String,
    val updatedAt: String
)

data class ReminderEntry(
    val id: String,
    val title: String,
    val dueText: String,
    val isCompleted: Boolean
)

data class PhotoEntry(
    val id: String,
    val title: String,
    val dateLabel: String,
    val album: String,
    val uri: Uri? = null,
    val paletteStart: Color,
    val paletteEnd: Color
)

data class MusicTrack(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val durationSeconds: Int,
    val accentColor: Color
)

data class PermissionStatus(
    val permission: String,
    val title: String,
    val description: String,
    val isGranted: Boolean
)

data class DeviceTelemetry(
    val batteryLevel: Int = 92,
    val isCharging: Boolean = false,
    val deviceModel: String = "Android Phone",
    val osVersion: String = "OS 18.2",
    val androidVersion: String = "15",
    val totalStorageGb: Int = 128,
    val freeStorageGb: Int = 64,
    val wifiName: String = "Arman_5G",
    val carrierName: String = "5G"
)

data class LockNotification(
    val id: String,
    val appTitle: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val targetApp: BuiltInAppId
)
