package com.example.os.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.os.OsUiState
import com.example.os.model.AppCategory
import com.example.os.model.BuiltInAppId
import com.example.os.model.HomeTile
import com.example.os.model.InstalledAndroidApp
import com.example.os.ui.components.HomeAppTileItem
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    state: OsUiState,
    onOpenBuiltInApp: (BuiltInAppId) -> Unit,
    onLaunchAndroidApp: (InstalledAndroidApp) -> Unit,
    onSetJiggleMode: (Boolean) -> Unit,
    onTriggerIncomingCallDemo: () -> Unit,
    onOpenControlCenter: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState(pageCount = { 3 })
    val scope = rememberCoroutineScope()
    var selectedLibraryCategory by remember { mutableStateOf<AppCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(top = 48.dp)
            .navigationBarsPadding()
            .combinedClickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { if (state.isJiggleMode) onSetJiggleMode(false) },
                onLongClick = { onSetJiggleMode(!state.isJiggleMode) }
            )
    ) {
        if (state.isJiggleMode) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.End
            ) {
                Surface(
                    onClick = { onSetJiggleMode(false) },
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White.copy(alpha = 0.25f)
                ) {
                    Text(
                        text = "Done",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }

        // Swipable OS Pages: Page 0 = Main Home + Widgets, Page 1 = Android Apps (iOS Icons), Page 2 = App Library
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) { page ->
            when (page) {
                0 -> PrimaryHomePage(
                    state = state,
                    onOpenBuiltInApp = onOpenBuiltInApp,
                    onSetJiggleMode = onSetJiggleMode,
                    onTriggerIncomingCallDemo = onTriggerIncomingCallDemo
                )

                1 -> InstalledAndroidAppsPage(
                    state = state,
                    onLaunchAndroidApp = onLaunchAndroidApp,
                    onOpenBuiltInApp = onOpenBuiltInApp,
                    onSetJiggleMode = onSetJiggleMode
                )

                else -> AppLibraryPage(
                    state = state,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    selectedCategory = selectedLibraryCategory,
                    onSelectCategory = { selectedLibraryCategory = it },
                    onLaunchAndroidApp = onLaunchAndroidApp,
                    onOpenBuiltInApp = onOpenBuiltInApp
                )
            }
        }

        // Page Dots + Quick Switcher
        Row(
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.22f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                val selected = pagerState.currentPage == index
                Box(
                    modifier = Modifier
                        .size(if (selected) 8.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (selected) Color.White else Color.White.copy(alpha = 0.45f))
                        .clickable {
                            scope.launch { pagerState.animateScrollToPage(index) }
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Translucent iOS Glass Dock
        Box(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .align(Alignment.CenterHorizontally)
                .clip(RoundedCornerShape(30.dp))
                .background(GlassDock)
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                state.dockApps.forEach { tile ->
                    HomeAppTileItem(
                        label = tile.title,
                        builtInAppId = tile.builtInAppId,
                        badgeCount = tile.badgeCount,
                        calendarDayShort = state.calendarDayShort,
                        calendarDayNum = state.calendarDayNum,
                        isJiggleMode = state.isJiggleMode,
                        showLabel = false,
                        iconSize = 58.dp,
                        onClick = {
                            tile.builtInAppId?.let(onOpenBuiltInApp)
                        },
                        onLongClick = { onSetJiggleMode(true) }
                    )
                }
            }
        }
    }
}

@Composable
private fun PrimaryHomePage(
    state: OsUiState,
    onOpenBuiltInApp: (BuiltInAppId) -> Unit,
    onSetJiggleMode: (Boolean) -> Unit,
    onTriggerIncomingCallDemo: () -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 520.dp)
            .padding(horizontal = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 14.dp)
    ) {
        // Top Row: Weather Widget (2 cols) + Calendar Widget (2 cols)
        item(span = { GridItemSpan(2) }) {
            WeatherHomeWidget(
                onClick = { onOpenBuiltInApp(BuiltInAppId.WEATHER) }
            )
        }
        item(span = { GridItemSpan(2) }) {
            CalendarHomeWidget(
                dayShort = state.calendarDayShort,
                dayNum = state.calendarDayNum,
                onClick = { onOpenBuiltInApp(BuiltInAppId.CALENDAR) }
            )
        }

        // Core OS 18 Apps Grid
        items(state.homePageApps, key = { it.id }) { tile ->
            HomeAppTileItem(
                label = tile.title,
                builtInAppId = tile.builtInAppId,
                badgeCount = tile.badgeCount,
                calendarDayShort = state.calendarDayShort,
                calendarDayNum = state.calendarDayNum,
                isJiggleMode = state.isJiggleMode,
                onClick = { tile.builtInAppId?.let(onOpenBuiltInApp) },
                onLongClick = { onSetJiggleMode(true) }
            )
        }

        // Quick Test Call & Android Apps Hint Tile
        item(span = { GridItemSpan(4) }) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.28f))
                    .clickable(onClick = onTriggerIncomingCallDemo)
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .testTag("test_incoming_call_banner"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(IosGreen),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneInTalk,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Simulate Incoming iPhone Call",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Try Slide to Answer & Dynamic Island live call",
                            color = Color.White.copy(alpha = 0.78f),
                            fontSize = 11.sp
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.8f)
                )
            }
        }
    }
}

@Composable
private fun InstalledAndroidAppsPage(
    state: OsUiState,
    onLaunchAndroidApp: (InstalledAndroidApp) -> Unit,
    onOpenBuiltInApp: (BuiltInAppId) -> Unit,
    onSetJiggleMode: (Boolean) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Phone Apps (OS Icons)",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${state.installedAndroidApps.size} installed Android apps restyled as OS icons",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 12.sp
                )
            }
        }

        if (state.installedAndroidApps.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Loading installed Android apps...",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 14.dp)
            ) {
                items(state.installedAndroidApps, key = { it.packageName }) { app ->
                    HomeAppTileItem(
                        label = app.label,
                        builtInAppId = null,
                        androidApp = app,
                        calendarDayShort = state.calendarDayShort,
                        calendarDayNum = state.calendarDayNum,
                        isJiggleMode = state.isJiggleMode,
                        onClick = { onLaunchAndroidApp(app) },
                        onLongClick = { onSetJiggleMode(true) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppLibraryPage(
    state: OsUiState,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: AppCategory?,
    onSelectCategory: (AppCategory?) -> Unit,
    onLaunchAndroidApp: (InstalledAndroidApp) -> Unit,
    onOpenBuiltInApp: (BuiltInAppId) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 18.dp, vertical = 6.dp)
    ) {
        // iOS App Library Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text("App Library", color = Color.White.copy(alpha = 0.72f), fontSize = 15.sp)
            },
            leadingIcon = {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.8f))
            },
            trailingIcon = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = Color.White)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.Black.copy(alpha = 0.35f),
                unfocusedContainerColor = Color.Black.copy(alpha = 0.30f),
                focusedBorderColor = Color.White.copy(alpha = 0.35f),
                unfocusedBorderColor = Color.Transparent,
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (searchQuery.isNotBlank()) {
            val filteredBuiltIn = BuiltInAppId.entries.filter {
                it.title.contains(searchQuery, ignoreCase = true)
            }
            val filteredAndroid = state.installedAndroidApps.filter {
                it.label.contains(searchQuery, ignoreCase = true)
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(filteredBuiltIn, key = { it.name }) { app ->
                    HomeAppTileItem(
                        label = app.title,
                        builtInAppId = app,
                        onClick = { onOpenBuiltInApp(app) }
                    )
                }
                items(filteredAndroid, key = { it.packageName }) { app ->
                    HomeAppTileItem(
                        label = app.label,
                        builtInAppId = null,
                        androidApp = app,
                        onClick = { onLaunchAndroidApp(app) }
                    )
                }
            }
        } else if (selectedCategory != null) {
            val categoryApps = state.installedAndroidApps.filter { it.category == selectedCategory }
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedCategory.label,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
                TextButton(onClick = { onSelectCategory(null) }) {
                    Text("Back", color = Color.White)
                }
            }
            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(categoryApps, key = { it.packageName }) { app ->
                    HomeAppTileItem(
                        label = app.label,
                        builtInAppId = null,
                        androidApp = app,
                        onClick = { onLaunchAndroidApp(app) }
                    )
                }
            }
        } else {
            // Grouped 2x2 iOS App Library Category Folders
            val categories = listOf(
                AppCategory.SUGGESTIONS,
                AppCategory.RECENTLY_ADDED,
                AppCategory.SOCIAL,
                AppCategory.ENTERTAINMENT,
                AppCategory.PRODUCTIVITY,
                AppCategory.UTILITIES
            )
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(categories, key = { it.name }) { cat ->
                    val builtInSample = when (cat) {
                        AppCategory.SUGGESTIONS -> listOf(BuiltInAppId.SETTINGS, BuiltInAppId.APP_STORE, BuiltInAppId.PHOTOS, BuiltInAppId.CAMERA)
                        AppCategory.SOCIAL -> listOf(BuiltInAppId.PHONE, BuiltInAppId.MESSAGES, BuiltInAppId.FACETIME, BuiltInAppId.MAIL)
                        AppCategory.ENTERTAINMENT -> listOf(BuiltInAppId.MUSIC, BuiltInAppId.SAFARI, BuiltInAppId.PHOTOS, BuiltInAppId.APP_STORE)
                        AppCategory.PRODUCTIVITY -> listOf(BuiltInAppId.NOTES, BuiltInAppId.REMINDERS, BuiltInAppId.CALENDAR, BuiltInAppId.CALCULATOR)
                        else -> listOf(BuiltInAppId.WEATHER, BuiltInAppId.CLOCK, BuiltInAppId.MAPS, BuiltInAppId.SETTINGS)
                    }
                    val androidSample = state.installedAndroidApps.filter { it.category == cat }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(1f)
                                .clip(RoundedCornerShape(28.dp))
                                .background(Color.Black.copy(alpha = 0.28f))
                                .clickable {
                                    if (androidSample.isNotEmpty()) onSelectCategory(cat)
                                    else onOpenBuiltInApp(builtInSample.first())
                                }
                                .padding(14.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FolderPreviewTile(
                                    androidApp = androidSample.getOrNull(0),
                                    builtInAppId = builtInSample[0],
                                    onClick = {
                                        androidSample.getOrNull(0)?.let(onLaunchAndroidApp)
                                            ?: onOpenBuiltInApp(builtInSample[0])
                                    }
                                )
                                FolderPreviewTile(
                                    androidApp = androidSample.getOrNull(1),
                                    builtInAppId = builtInSample[1],
                                    onClick = {
                                        androidSample.getOrNull(1)?.let(onLaunchAndroidApp)
                                            ?: onOpenBuiltInApp(builtInSample[1])
                                    }
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                FolderPreviewTile(
                                    androidApp = androidSample.getOrNull(2),
                                    builtInAppId = builtInSample[2],
                                    onClick = {
                                        androidSample.getOrNull(2)?.let(onLaunchAndroidApp)
                                            ?: onOpenBuiltInApp(builtInSample[2])
                                    }
                                )
                                FolderPreviewTile(
                                    androidApp = androidSample.getOrNull(3),
                                    builtInAppId = builtInSample[3],
                                    onClick = {
                                        androidSample.getOrNull(3)?.let(onLaunchAndroidApp)
                                            ?: onOpenBuiltInApp(builtInSample[3])
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = cat.label,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FolderPreviewTile(
    androidApp: InstalledAndroidApp?,
    builtInAppId: BuiltInAppId,
    onClick: () -> Unit
) {
    HomeAppTileItem(
        label = "",
        builtInAppId = if (androidApp == null) builtInAppId else null,
        androidApp = androidApp,
        showLabel = false,
        iconSize = 54.dp,
        onClick = onClick
    )
}

@Composable
private fun WeatherHomeWidget(onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(listOf(Color(0xFF2B6CB0), Color(0xFF1A4B8C)))
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "Darbhanga",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = "24°",
                color = Color.White,
                fontSize = 40.sp,
                fontWeight = FontWeight.Light,
                lineHeight = 42.sp
            )
        }
        Column {
            Icon(
                imageVector = Icons.Rounded.WbSunny,
                contentDescription = "Sunny",
                tint = Color(0xFFFFD60A),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = "Mostly Sunny",
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "H:28°  L:16°",
                color = Color.White.copy(alpha = 0.85f),
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun CalendarHomeWidget(
    dayShort: String,
    dayNum: String,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = dayShort,
                color = IosRed,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = dayNum,
                color = Color(0xFF111113),
                fontSize = 36.sp,
                fontWeight = FontWeight.Light,
                lineHeight = 38.sp
            )
        }
        Text(
            text = "No more events\ntoday",
            color = Color(0xFF6C6C70),
            fontSize = 12.sp,
            lineHeight = 16.sp
        )
    }
}
