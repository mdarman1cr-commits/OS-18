package com.example.os.ui.screens.apps

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.os.OsUiState
import com.example.os.model.InstalledAndroidApp
import com.example.os.ui.components.HomeAppTileItem
import com.example.os.ui.components.formatDuration
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun MessagesAppScreen(
    state: OsUiState,
    onSelectThread: (String?) -> Unit,
    onSendMessage: (threadId: String, text: String) -> Unit
) {
    val activeThread = state.chatThreads.firstOrNull { it.id == state.activeThreadId }

    if (activeThread != null) {
        var draft by remember { mutableStateOf("") }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 10.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { onSelectThread(null) }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IosBlue)
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(IosBlue.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(activeThread.senderName.take(1), fontWeight = FontWeight.Bold, color = IosBlue)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(activeThread.senderName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(activeThread.senderNumber, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                contentPadding = PaddingValues(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(activeThread.messages, key = { it.id }) { msg ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (msg.isFromMe) Arrangement.End else Arrangement.Start
                    ) {
                        Box(
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(
                                    if (msg.isFromMe) IosBlue else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = msg.text,
                                color = if (msg.isFromMe) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("iMessage") },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        onSendMessage(activeThread.id, draft)
                        draft = ""
                    }
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send", tint = IosBlue)
                }
            }
        }
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Messages",
                fontSize = 34.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        items(state.chatThreads, key = { it.id }) { thread ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { onSelectThread(thread.id) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (thread.unread) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(IosBlue)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF8E8E93)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(thread.senderName.take(1), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(thread.senderName, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(thread.lastTime, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Text(
                        text = thread.messages.lastOrNull()?.text.orEmpty(),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SafariAppScreen() {
    var urlInput by remember { mutableStateOf("https://www.google.com") }
    var activeUrl by remember { mutableStateOf("https://www.google.com") }
    var webViewRef by remember { mutableStateOf<WebView?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Real WebView
        AndroidView(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            factory = { ctx ->
                WebView(ctx).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, url: String?) {
                            url?.let { urlInput = it }
                        }
                    }
                    loadUrl(activeUrl)
                    webViewRef = this
                }
            },
            update = { view ->
                webViewRef = view
            }
        )

        // Bottom Safari Address Bar & Navigation Controls
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            OutlinedTextField(
                value = urlInput,
                onValueChange = { urlInput = it },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                trailingIcon = {
                    IconButton(onClick = { webViewRef?.reload() }) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh")
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
                keyboardActions = KeyboardActions(onGo = {
                    val formatted = if (urlInput.startsWith("http")) urlInput else "https://www.google.com/search?q=$urlInput"
                    activeUrl = formatted
                    webViewRef?.loadUrl(formatted)
                }),
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = { webViewRef?.goBack() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = IosBlue)
                }
                IconButton(onClick = { webViewRef?.goForward() }) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Forward", tint = IosBlue)
                }
                IconButton(onClick = {
                    urlInput = "https://www.google.com"
                    webViewRef?.loadUrl("https://www.google.com")
                }) {
                    Icon(Icons.Rounded.Home, contentDescription = "Google Home", tint = IosBlue)
                }
            }
        }
    }
}

@Composable
fun CalculatorAppScreen() {
    var display by remember { mutableStateOf("0") }
    var firstOperand by remember { mutableStateOf<Double?>(null) }
    var pendingOp by remember { mutableStateOf<String?>(null) }
    var resetOnNext by remember { mutableStateOf(false) }

    fun pressDigit(d: String) {
        if (resetOnNext || display == "0") {
            display = if (d == ".") "0." else d
            resetOnNext = false
        } else {
            if (d == "." && display.contains(".")) return
            display += d
        }
    }

    fun applyOp(op: String) {
        val current = display.toDoubleOrNull() ?: 0.0
        if (firstOperand != null && pendingOp != null && !resetOnNext) {
            val res = when (pendingOp) {
                "+" -> firstOperand!! + current
                "-" -> firstOperand!! - current
                "×" -> firstOperand!! * current
                "÷" -> if (current != 0.0) firstOperand!! / current else 0.0
                else -> current
            }
            display = if (res % 1.0 == 0.0) res.toLong().toString() else String.format(Locale.US, "%.4f", res).trimEnd('0').trimEnd('.')
            firstOperand = res
        } else {
            firstOperand = current
        }
        pendingOp = if (op == "=") null else op
        resetOnNext = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = display,
            color = Color.White,
            fontSize = 68.sp,
            fontWeight = FontWeight.Light,
            maxLines = 1,
            textAlign = TextAlign.End,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 18.dp)
        )

        val rows = listOf(
            listOf("AC", "+/-", "%", "÷"),
            listOf("7", "8", "9", "×"),
            listOf("4", "5", "6", "-"),
            listOf("1", "2", "3", "+"),
            listOf("0", ".", "=")
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key ->
                    val isOp = key in listOf("÷", "×", "-", "+", "=")
                    val isTop = key in listOf("AC", "+/-", "%")
                    val bg = when {
                        isOp -> IosOrange
                        isTop -> Color(0xFFA5A5A5)
                        else -> Color(0xFF333333)
                    }
                    val fg = if (isTop) Color.Black else Color.White
                    val weight = if (key == "0") 2f else 1f

                    Box(
                        modifier = Modifier
                            .weight(weight)
                            .height(74.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .clickable {
                                when (key) {
                                    "AC" -> {
                                        display = "0"
                                        firstOperand = null
                                        pendingOp = null
                                        resetOnNext = false
                                    }
                                    "+/-" -> {
                                        val v = display.toDoubleOrNull() ?: 0.0
                                        val inv = -v
                                        display = if (inv % 1.0 == 0.0) inv.toLong().toString() else inv.toString()
                                    }
                                    "%" -> {
                                        val v = (display.toDoubleOrNull() ?: 0.0) / 100.0
                                        display = v.toString()
                                    }
                                    "÷", "×", "-", "+", "=" -> applyOp(key)
                                    else -> pressDigit(key)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = key,
                            color = fg,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClockAppScreen(
    state: OsUiState,
    onStartTimer: (Int) -> Unit,
    onToggleTimerPause: () -> Unit,
    onResetTimer: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Clock & Timer",
            color = Color.White,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.Start)
        )
        Text(
            text = state.currentTimeText,
            color = Color.White,
            fontSize = 54.sp,
            fontWeight = FontWeight.Thin
        )
        Text(
            text = state.lockDateText,
            color = Color(0xFF98989F),
            fontSize = 15.sp
        )

        HorizontalDivider(color = Color.White.copy(alpha = 0.14f))

        Text(
            text = "Dynamic Island Timer",
            color = IosOrange,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = formatDuration(state.timerRemainingSeconds),
            color = Color.White,
            fontSize = 64.sp,
            fontWeight = FontWeight.Light
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf(60 to "1m", 180 to "3m", 300 to "5m", 600 to "10m").forEach { (sec, label) ->
                FilledTonalButton(onClick = { onStartTimer(sec) }) {
                    Text(label)
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Button(
                onClick = onResetTimer,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2E))
            ) {
                Text("Reset", color = Color.White)
            }
            Button(
                onClick = {
                    if (state.isTimerRunning) onToggleTimerPause()
                    else onStartTimer(state.timerRemainingSeconds.coerceAtLeast(60))
                },
                colors = ButtonDefaults.buttonColors(containerColor = IosOrange)
            ) {
                Text(if (state.isTimerRunning) "Pause" else "Start", color = Color.White)
            }
        }
    }
}

@Composable
fun MusicAppScreen(
    state: OsUiState,
    onSelectTrack: (Int) -> Unit,
    onTogglePlay: () -> Unit,
    onNext: () -> Unit,
    onPrev: () -> Unit
) {
    val activeTrack = state.musicTracks.getOrElse(state.currentTrackIndex) { state.musicTracks.first() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Music", fontSize = 34.sp, fontWeight = FontWeight.Bold)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.linearGradient(listOf(activeTrack.accentColor, Color(0xFF1C1C1E))))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Rounded.Album, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(activeTrack.title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("${activeTrack.artist} • ${activeTrack.album}", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
            Spacer(modifier = Modifier.height(14.dp))
            LinearProgressIndicator(
                progress = { (state.musicProgressSeconds.toFloat() / activeTrack.durationSeconds.coerceAtLeast(1)).coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.25f)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPrev) {
                    Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous", tint = Color.White, modifier = Modifier.size(32.dp))
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = onTogglePlay),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = "Play or Pause",
                        tint = Color.Black,
                        modifier = Modifier.size(32.dp)
                    )
                }
                IconButton(onClick = onNext) {
                    Icon(Icons.Rounded.SkipNext, contentDescription = "Next", tint = Color.White, modifier = Modifier.size(32.dp))
                }
            }
        }

        Text("Up Next", fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(state.musicTracks, key = { _, t -> t.id }) { idx, track ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onSelectTrack(idx) }
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(track.title, fontWeight = FontWeight.SemiBold)
                        Text(track.artist, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    if (idx == state.currentTrackIndex && state.isMusicPlaying) {
                        Icon(Icons.Rounded.GraphicEq, contentDescription = "Playing", tint = IosPink)
                    }
                }
            }
        }
    }
}

@Composable
fun NotesAppScreen(
    state: OsUiState,
    onAddNote: (String, String) -> Unit,
    onDeleteNote: (String) -> Unit
) {
    var showNewDialog by remember { mutableStateOf(false) }

    if (showNewDialog) {
        var title by remember { mutableStateOf("") }
        var body by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            title = { Text("New Note") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Note") }, minLines = 3)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onAddNote(title, body)
                    showNewDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showNewDialog = false }) { Text("Cancel") }
            }
        )
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewDialog = true },
                containerColor = IosYellow,
                contentColor = Color.Black
            ) {
                Icon(Icons.Rounded.EditNote, contentDescription = "New Note")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item { Text("Notes", fontSize = 34.sp, fontWeight = FontWeight.Bold) }
            items(state.notes, key = { it.id }) { note ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(note.title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(note.body, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                        Text(note.updatedAt, fontSize = 11.sp, color = IosOrange)
                    }
                    IconButton(onClick = { onDeleteNote(note.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete note")
                    }
                }
            }
        }
    }
}

@Composable
fun RemindersAppScreen(
    state: OsUiState,
    onAddReminder: (String) -> Unit,
    onToggleReminder: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Reminders", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = IosBlue)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                placeholder = { Text("New Reminder") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                onAddReminder(draft)
                draft = ""
            }) { Text("Add") }
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(state.reminders, key = { it.id }) { rem ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surface)
                        .clickable { onToggleReminder(rem.id) }
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = rem.isCompleted, onCheckedChange = { onToggleReminder(rem.id) })
                    Text(
                        text = rem.title,
                        textDecoration = if (rem.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun AppStoreDiscoveryScreen(
    installedApps: List<InstalledAndroidApp>,
    onLaunchAndroidApp: (InstalledAndroidApp) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("App Store", fontSize = 34.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(Brush.linearGradient(listOf(Color(0xFF0EA5E9), Color(0xFF2563EB))))
                    .padding(20.dp)
            ) {
                Column {
                    Text("INSTALLED ON YOUR PHONE", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("OS-Styled Android Apps", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Every app below launches natively while keeping your OS 18 icon style.",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 13.sp
                    )
                }
            }
        }
        items(installedApps, key = { it.packageName }) { app ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .clickable { onLaunchAndroidApp(app) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HomeAppTileItem(
                    label = "",
                    builtInAppId = null,
                    androidApp = app,
                    showLabel = false,
                    iconSize = 50.dp,
                    onClick = { onLaunchAndroidApp(app) }
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(app.category.label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(onClick = { onLaunchAndroidApp(app) }) {
                    Text("Open")
                }
            }
        }
    }
}

@Composable
fun WeatherAppScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E3A8A), Color(0xFF0EA5E9))))
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        Text("Darbhanga", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Medium)
        Text("24°", color = Color.White, fontSize = 84.sp, fontWeight = FontWeight.Thin)
        Text("Mostly Sunny • H:28° L:16°", color = Color.White.copy(alpha = 0.9f), fontSize = 16.sp)

        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White.copy(alpha = 0.16f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("5-DAY FORECAST", color = Color.White.copy(alpha = 0.75f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
            listOf(
                Triple("Today", "Sunny", "16° — 28°"),
                Triple("Tue", "Clear", "15° — 27°"),
                Triple("Wed", "Breezy", "16° — 26°"),
                Triple("Thu", "Partly Cloudy", "14° — 25°"),
                Triple("Fri", "Sunny", "15° — 28°")
            ).forEach { (day, cond, range) ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(day, color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(64.dp))
                    Text(cond, color = Color.White.copy(alpha = 0.85f))
                    Text(range, color = Color.White, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
