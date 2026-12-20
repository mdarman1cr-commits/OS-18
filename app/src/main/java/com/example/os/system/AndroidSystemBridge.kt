package com.example.os.system

import android.Manifest
import android.app.Activity
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.AlarmClock
import android.provider.ContactsContract
import android.provider.MediaStore
import android.provider.Settings
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.example.os.model.AppCategory
import com.example.os.model.BuiltInAppId
import com.example.os.model.ContactEntry
import com.example.os.model.DeviceTelemetry
import com.example.os.model.InstalledAndroidApp
import com.example.os.model.PermissionStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AndroidSystemBridge(private val context: Context) {

    private var toneGenerator: ToneGenerator? = null

    fun requiredRuntimePermissions(): List<String> {
        val list = mutableListOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            list.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        return list
    }

    fun checkPermissions(): List<PermissionStatus> {
        val defs = mutableListOf(
            Triple(
                Manifest.permission.CAMERA,
                "Camera & Flashlight",
                "Powers the iOS Camera app and Control Center torch."
            ),
            Triple(
                Manifest.permission.CALL_PHONE,
                "Phone & Calling",
                "Places real calls directly from the iOS Dialer & Contacts."
            ),
            Triple(
                Manifest.permission.READ_CONTACTS,
                "Contacts",
                "Displays your real contacts in Phone and Messages."
            ),
            Triple(
                Manifest.permission.RECORD_AUDIO,
                "Microphone",
                "Enables video audio recording and active call audio."
            ),
            Triple(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                "Location & Weather",
                "Personalizes the Weather widget and Maps experience."
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            defs.add(
                Triple(
                    Manifest.permission.POST_NOTIFICATIONS,
                    "Notifications & Dynamic Island",
                    "Shows live alerts on the Lock Screen and Dynamic Island."
                )
            )
        }
        return defs.map { (perm, title, desc) ->
            PermissionStatus(
                permission = perm,
                title = title,
                description = desc,
                isGranted = ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED
            )
        }
    }

    fun isPermissionGranted(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    fun isDefaultHomeLauncher(): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolveInfo = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return resolveInfo?.activityInfo?.packageName == context.packageName
    }

    fun buildDefaultLauncherIntent(): Intent {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME) && !roleManager.isRoleHeld(RoleManager.ROLE_HOME)) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return Intent(Settings.ACTION_HOME_SETTINGS)
    }

    suspend fun loadInstalledApps(): List<InstalledAndroidApp> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolved = pm.queryIntentActivities(mainIntent, 0)
        val selfPkg = context.packageName

        resolved
            .asSequence()
            .filter { it.activityInfo?.packageName != null && it.activityInfo.packageName != selfPkg }
            .distinctBy { it.activityInfo.packageName }
            .map { info ->
                val pkg = info.activityInfo.packageName
                val label = info.loadLabel(pm).toString().takeIf { it.isNotBlank() } ?: pkg
                val drawable = runCatching { info.loadIcon(pm) }.getOrNull()
                val appCategory = classifyPackage(pkg, label, info.activityInfo.applicationInfo)
                val mappedBuiltIn = mapPackageToIosStyle(pkg, label)
                InstalledAndroidApp(
                    packageName = pkg,
                    label = label,
                    iconDrawable = drawable,
                    category = appCategory,
                    mappedBuiltInId = mappedBuiltIn,
                    iosTintColor = colorForPackage(pkg)
                )
            }
            .sortedBy { it.label.lowercase() }
            .toList()
    }

    private fun classifyPackage(pkg: String, label: String, appInfo: ApplicationInfo?): AppCategory {
        val lower = "$pkg $label".lowercase()
        return when {
            lower.containsAny("whatsapp", "telegram", "instagram", "facebook", "snapchat", "twitter", "discord", "messenger", "signal") -> AppCategory.SOCIAL
            lower.containsAny("youtube", "netflix", "spotify", "prime", "music", "video", "hotstar", "jio", "twitch", "tv") -> AppCategory.ENTERTAINMENT
            lower.containsAny("gmail", "outlook", "docs", "sheets", "drive", "calendar", "notes", "pay", "bank", "wallet", "office", "slack") -> AppCategory.PRODUCTIVITY
            appInfo != null && (appInfo.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP != 0 || appInfo.flags and ApplicationInfo.FLAG_SYSTEM != 0) -> AppCategory.UTILITIES
            else -> AppCategory.RECENTLY_ADDED
        }
    }

    private fun mapPackageToIosStyle(pkg: String, label: String): BuiltInAppId? {
        val lower = "$pkg $label".lowercase()
        return when {
            lower.containsAny("dialer", "telecom", "contacts") && !lower.contains("google.android.apps.messaging") -> BuiltInAppId.PHONE
            lower.containsAny("messaging", "mms", "sms") -> BuiltInAppId.MESSAGES
            lower.containsAny("chrome", "browser") -> BuiltInAppId.SAFARI
            lower.containsAny("camera") -> BuiltInAppId.CAMERA
            lower.containsAny("gallery", "photos") -> BuiltInAppId.PHOTOS
            lower.contains("settings") -> BuiltInAppId.SETTINGS
            lower.contains("calculator") -> BuiltInAppId.CALCULATOR
            lower.contains("calendar") -> BuiltInAppId.CALENDAR
            lower.containsAny("deskclock", "clock") -> BuiltInAppId.CLOCK
            lower.contains("maps") -> BuiltInAppId.MAPS
            lower.contains("vending") -> BuiltInAppId.APP_STORE
            lower.containsAny("gmail", "gm", "email") -> BuiltInAppId.MAIL
            lower.containsAny("music", "spotify", "ytmusic") -> BuiltInAppId.MUSIC
            lower.containsAny("keep", "notes") -> BuiltInAppId.NOTES
            else -> null
        }
    }

    private fun colorForPackage(pkg: String): Color {
        val palette = listOf(
            Color(0xFF007AFF),
            Color(0xFF34C759),
            Color(0xFFFF9500),
            Color(0xFFFF2D55),
            Color(0xFF5856D6),
            Color(0xFF5AC8FA),
            Color(0xFFAF52DE)
        )
        return palette[kotlin.math.abs(pkg.hashCode()) % palette.size]
    }

    fun launchAndroidApp(packageName: String): Boolean {
        return runCatching {
            val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
                true
            } else {
                false
            }
        }.getOrDefault(false)
    }

    fun launchNativeEquivalent(appId: BuiltInAppId, installedApps: List<InstalledAndroidApp>): Boolean {
        // 1. Try matching an installed Android app package directly
        val matched = installedApps.firstOrNull { it.mappedBuiltInId == appId }
        if (matched != null && launchAndroidApp(matched.packageName)) {
            return true
        }

        // 2. Fallback to standard Android system category / action intents
        val intent = when (appId) {
            BuiltInAppId.CAMERA -> Intent(MediaStore.INTENT_ACTION_STILL_IMAGE_CAMERA)
            BuiltInAppId.PHOTOS -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_GALLERY)
            BuiltInAppId.SAFARI -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_BROWSER)
            BuiltInAppId.MESSAGES -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MESSAGING)
            BuiltInAppId.MUSIC -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MUSIC)
            BuiltInAppId.CALENDAR -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALENDAR)
            BuiltInAppId.MAIL -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_EMAIL)
            BuiltInAppId.CALCULATOR -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_CALCULATOR)
            BuiltInAppId.MAPS -> Intent.makeMainSelectorActivity(Intent.ACTION_MAIN, Intent.CATEGORY_APP_MAPS)
            BuiltInAppId.CLOCK -> Intent(AlarmClock.ACTION_SHOW_ALARMS)
            BuiltInAppId.APP_STORE -> return launchAndroidApp("com.android.vending")
            else -> return false
        }
        return runCatching {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    fun openAndroidSystemSettings(action: String = Settings.ACTION_SETTINGS) {
        runCatching {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
    }

    fun placeRealPhoneCall(number: String): Boolean {
        val sanitized = number.trim()
        if (sanitized.isEmpty()) return false
        return runCatching {
            val uri = Uri.parse("tel:${Uri.encode(sanitized)}")
            val hasPermission = isPermissionGranted(Manifest.permission.CALL_PHONE)
            val intent = Intent(if (hasPermission) Intent.ACTION_CALL else Intent.ACTION_DIAL, uri).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            true
        }.getOrDefault(false)
    }

    suspend fun loadDeviceContacts(): List<ContactEntry> = withContext(Dispatchers.IO) {
        if (!isPermissionGranted(Manifest.permission.READ_CONTACTS)) {
            return@withContext emptyList()
        }
        val list = mutableListOf<ContactEntry>()
        val seen = HashSet<String>()
        runCatching {
            context.contentResolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                arrayOf(
                    ContactsContract.CommonDataKinds.Phone.CONTACT_ID,
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                    ContactsContract.CommonDataKinds.Phone.NUMBER
                ),
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.CONTACT_ID)
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext() && list.size < 40) {
                    val name = cursor.getString(nameIdx) ?: continue
                    val number = cursor.getString(numIdx) ?: continue
                    val key = "$name:$number"
                    if (seen.add(key)) {
                        list.add(
                            ContactEntry(
                                id = cursor.getString(idIdx) ?: key,
                                name = name,
                                phoneNumber = number,
                                isFavorite = list.size < 3
                            )
                        )
                    }
                }
            }
        }
        list
    }

    fun readTelemetry(): DeviceTelemetry {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: 92
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 92
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val charging = status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL

        val stat = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalGb = stat?.let { ((it.blockCountLong * it.blockSizeLong) / (1024L * 1024L * 1024L)).toInt().coerceAtLeast(32) } ?: 128
        val freeGb = stat?.let { ((it.availableBlocksLong * it.blockSizeLong) / (1024L * 1024L * 1024L)).toInt().coerceAtLeast(8) } ?: 64

        val manufacturer = Build.MANUFACTURER.replaceFirstChar { it.uppercase() }
        val model = "$manufacturer ${Build.MODEL}"

        return DeviceTelemetry(
            batteryLevel = pct,
            isCharging = charging,
            deviceModel = model,
            osVersion = "OS 18.2 (Android ${Build.VERSION.RELEASE})",
            androidVersion = Build.VERSION.RELEASE,
            totalStorageGb = totalGb,
            freeStorageGb = freeGb,
            wifiName = "Wi-Fi 6",
            carrierName = "5G"
        )
    }

    fun setFlashlight(enabled: Boolean): Boolean {
        return runCatching {
            val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return false
            val backCameraId = cm.cameraIdList.firstOrNull { id ->
                val chars = cm.getCameraCharacteristics(id)
                val hasFlash = chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                val lensFacing = chars.get(CameraCharacteristics.LENS_FACING)
                hasFlash && lensFacing == CameraCharacteristics.LENS_FACING_BACK
            } ?: cm.cameraIdList.firstOrNull() ?: return false
            cm.setTorchMode(backCameraId, enabled)
            true
        }.getOrDefault(false)
    }

    fun getMusicVolumeFraction(): Float {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return 0.65f
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        return (cur.toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setMusicVolumeFraction(fraction: Float) {
        runCatching {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
            val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
            val target = (fraction.coerceIn(0f, 1f) * max).toInt()
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
    }

    fun applyWindowBrightness(activity: Activity?, fraction: Float) {
        activity ?: return
        runCatching {
            val lp = activity.window.attributes
            lp.screenBrightness = fraction.coerceIn(0.08f, 1.0f)
            activity.window.attributes = lp
        }
    }

    fun playDialTone(digit: Char) {
        runCatching {
            if (toneGenerator == null) {
                toneGenerator = ToneGenerator(AudioManager.STREAM_DTMF, 60)
            }
            val tone = when (digit) {
                '0' -> ToneGenerator.TONE_DTMF_0
                '1' -> ToneGenerator.TONE_DTMF_1
                '2' -> ToneGenerator.TONE_DTMF_2
                '3' -> ToneGenerator.TONE_DTMF_3
                '4' -> ToneGenerator.TONE_DTMF_4
                '5' -> ToneGenerator.TONE_DTMF_5
                '6' -> ToneGenerator.TONE_DTMF_6
                '7' -> ToneGenerator.TONE_DTMF_7
                '8' -> ToneGenerator.TONE_DTMF_8
                '9' -> ToneGenerator.TONE_DTMF_9
                '*' -> ToneGenerator.TONE_DTMF_S
                '#' -> ToneGenerator.TONE_DTMF_P
                else -> ToneGenerator.TONE_PROP_BEEP
            }
            toneGenerator?.startTone(tone, 130)
        }
    }

    fun vibrateTap(heavy: Boolean = false) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(
                        if (heavy) 35L else 14L,
                        if (heavy) 180 else 90
                    )
                )
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(if (heavy) 35L else 14L)
            }
        }
    }

    fun release() {
        runCatching { toneGenerator?.release() }
        toneGenerator = null
    }

    private fun String.containsAny(vararg tokens: String): Boolean {
        return tokens.any { this.contains(it) }
    }
}
