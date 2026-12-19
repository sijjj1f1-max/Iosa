package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveModalScreen
import com.example.model.AppCategory
import com.example.model.AppItem
import com.example.ui.components.AppIconTile
import com.example.ui.components.AppIconVisual
import com.example.ui.components.BatteryTelemetryWidget
import com.example.ui.components.ClockDateWidget
import com.example.ui.components.DeviceMetersWidget
import com.example.ui.components.DynamicIslandPill
import com.example.ui.components.GlassWidgetCard
import com.example.ui.components.QuickNoteWidget
import com.example.ui.util.DateTimeHelper
import com.example.viewmodel.IDroidUiState
import kotlinx.coroutines.delay
import java.util.Date

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    state: IDroidUiState,
    onAppClick: (AppItem) -> Unit,
    onToggleEditMode: (Boolean) -> Unit,
    onToggleIsland: () -> Unit,
    onCollapseIsland: () -> Unit,
    onStartOrToggleTimer: (Int) -> Unit,
    onResetTimer: () -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenModal: (ActiveModalScreen) -> Unit,
    onSaveQuickNote: (String) -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenSystemClock: () -> Unit,
) {
    val prefs = state.preferences
    val homeApps = state.visibleHomeApps
    // Page 0: Today View | Page 1..N: Home App Grids | Last Page: App Library
    val appsPerFirstPage = if (prefs.showHomeWidgets) 12 else 20
    val appsPerExtraPage = 20

    val appPages = remember(homeApps, appsPerFirstPage) {
        if (homeApps.isEmpty()) {
            listOf(emptyList())
        } else {
            val pages = mutableListOf<List<AppItem>>()
            pages.add(homeApps.take(appsPerFirstPage))
            val remaining = homeApps.drop(appsPerFirstPage)
            remaining.chunked(appsPerExtraPage).forEach { chunk ->
                pages.add(chunk)
            }
            pages
        }
    }

    val totalPages = 1 + appPages.size + 1 // Today + App Pages + App Library
    val pagerState = rememberPagerState(initialPage = 1, pageCount = { totalPages })

    var currentTimeText by remember { mutableStateOf(DateTimeHelper.formatTime12()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeText = DateTimeHelper.formatTime12()
            delay(15_000L)
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = {
                    if (state.isIslandExpanded) onCollapseIsland()
                },
            ),
    ) {
        val isWideScreen = maxWidth >= 600.dp
        val contentMaxWidth = if (isWideScreen) 600.dp else maxWidth
        val baseIconSize = (if (isWideScreen) 62.dp else 56.dp) * prefs.iconSizeScale
        val iconSize = baseIconSize.coerceIn(48.dp, 68.dp)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = contentMaxWidth)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top Status Strip + Dynamic Island + Accessible Control Center Button
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
            ) {
                // Start side: Live clock chip
                Row(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(top = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = currentTimeText,
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontFeatureSettings = "tnum",
                        ),
                    )
                }

                // End side: Control Center button (48dp touch target)
                IconButton(
                    onClick = onOpenControlCenter,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("home_control_center_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, Color.White.copy(alpha = 0.24f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "فتح مركز التحكم",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Center: Dynamic Island (compact when idle)
                if (prefs.showDynamicIsland && !state.isIslandExpanded) {
                    DynamicIslandPill(
                        isExpanded = false,
                        showBattery = prefs.showBatteryInIsland,
                        telemetry = state.telemetry,
                        timerState = state.timerState,
                        onToggleExpand = onToggleIsland,
                        onStartOrToggleTimer = onStartOrToggleTimer,
                        onResetTimer = onResetTimer,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenLockScreen = onOpenLockScreen,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }

            // Expanded Dynamic Island overlay directly beneath status strip
            AnimatedVisibility(
                visible = prefs.showDynamicIsland && state.isIslandExpanded,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    DynamicIslandPill(
                        isExpanded = true,
                        showBattery = prefs.showBatteryInIsland,
                        telemetry = state.telemetry,
                        timerState = state.timerState,
                        onToggleExpand = onToggleIsland,
                        onStartOrToggleTimer = onStartOrToggleTimer,
                        onResetTimer = onResetTimer,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenLockScreen = onOpenLockScreen,
                    )
                }
            }

            // Edit Mode floating banner
            AnimatedVisibility(visible = state.isEditMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "اضغط على أي تطبيق لتثبيته في الشريط السفلي",
                        color = Color.White.copy(alpha = 0.9f),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.weight(1f),
                    )
                    Surface(
                        onClick = { onToggleEditMode(false) },
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("edit_mode_done_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "تم",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = "تم",
                                color = Color.Black,
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }
                    }
                }
            }

            // Multi-page Pager: Today View | Home App Pages | App Library
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(horizontal = 14.dp),
            ) { page ->
                when {
                    page == 0 -> TodayViewPage(
                        state = state,
                        onSaveQuickNote = onSaveQuickNote,
                        onOpenControlCenter = onOpenControlCenter,
                        onOpenLockScreen = onOpenLockScreen,
                        onOpenModal = onOpenModal,
                        onOpenBatterySettings = onOpenBatterySettings,
                        onOpenSystemClock = onOpenSystemClock,
                    )
                    page == totalPages - 1 -> AppLibraryPage(
                        categorizedApps = state.categorizedApps,
                        iconShapeStyle = prefs.iconShape,
                        onAppClick = onAppClick,
                        onOpenSearch = { onOpenModal(ActiveModalScreen.SEARCH) },
                    )
                    else -> {
                        val pageIdx = page - 1
                        val appsOnPage = appPages.getOrElse(pageIdx) { emptyList() }
                        HomeGridPage(
                            apps = appsOnPage,
                            showWidgets = pageIdx == 0 && prefs.showHomeWidgets,
                            state = state,
                            iconSize = iconSize,
                            onAppClick = onAppClick,
                            onLongClick = { onToggleEditMode(!state.isEditMode) },
                            onOpenBatterySettings = onOpenBatterySettings,
                            onOpenSystemClock = onOpenSystemClock,
                        )
                    }
                }
            }

            // Page Dots + Spotlight Search Pill (hidden on Today / Library pages for cleaner look)
            val currentPage = pagerState.currentPage
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    repeat(totalPages) { idx ->
                        val active = idx == currentPage
                        Box(
                            modifier = Modifier
                                .size(if (active) 7.dp else 6.dp)
                                .clip(CircleShape)
                                .background(
                                    Color.White.copy(alpha = if (active) 0.95f else 0.35f)
                                ),
                        )
                    }
                }

                // Spotlight search pill
                Surface(
                    onClick = { onOpenModal(ActiveModalScreen.SEARCH) },
                    shape = RoundedCornerShape(999.dp),
                    color = Color(0x5A1C2434),
                    modifier = Modifier
                        .height(48.dp)
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(999.dp),
                        )
                        .testTag("spotlight_search_pill"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "بحث",
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "بحث",
                            color = Color.White.copy(alpha = 0.92f),
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }

            // Glassmorphic Bottom Dock (4 pinned favorite apps)
            val dockShape = RoundedCornerShape(32.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .padding(bottom = 12.dp)
                    .clip(dockShape)
                    .background(
                        if (prefs.showDockBlur) Color(0x70161D2B) else Color.Transparent
                    )
                    .border(
                        width = if (prefs.showDockBlur) 1.dp else 0.dp,
                        color = if (prefs.showDockBlur) Color.White.copy(alpha = 0.22f) else Color.Transparent,
                        shape = dockShape,
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .testTag("home_dock"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    state.dockApps.take(4).forEach { app ->
                        AppIconTile(
                            app = app,
                            iconShapeStyle = prefs.iconShape,
                            iconSize = iconSize.coerceAtMost(58.dp),
                            showLabel = false,
                            isEditMode = state.isEditMode,
                            isPinnedToDock = true,
                            onClick = { onAppClick(app) },
                            onLongClick = { onToggleEditMode(!state.isEditMode) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeGridPage(
    apps: List<AppItem>,
    showWidgets: Boolean,
    state: IDroidUiState,
    iconSize: Dp,
    onAppClick: (AppItem) -> Unit,
    onLongClick: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenSystemClock: () -> Unit,
) {
    val prefs = state.preferences
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 6.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showWidgets) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ClockDateWidget(
                    showHijriDate = prefs.showHijriDate,
                    onClick = onOpenSystemClock,
                    modifier = Modifier.weight(1f),
                )
                BatteryTelemetryWidget(
                    telemetry = state.telemetry,
                    onClick = onOpenBatterySettings,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 4.dp),
        ) {
            items(apps, key = { it.id }) { app ->
                AppIconTile(
                    app = app,
                    iconShapeStyle = prefs.iconShape,
                    iconSize = iconSize,
                    showLabel = prefs.showAppLabels,
                    isEditMode = state.isEditMode,
                    isPinnedToDock = app.id in prefs.pinnedDockIds,
                    onClick = { onAppClick(app) },
                    onLongClick = onLongClick,
                )
            }
        }
    }
}

@Composable
private fun TodayViewPage(
    state: IDroidUiState,
    onSaveQuickNote: (String) -> Unit,
    onOpenControlCenter: () -> Unit,
    onOpenLockScreen: () -> Unit,
    onOpenModal: (ActiveModalScreen) -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenSystemClock: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
    ) {
        item {
            Text(
                text = "اليوم",
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                ClockDateWidget(
                    showHijriDate = state.preferences.showHijriDate,
                    onClick = onOpenSystemClock,
                    modifier = Modifier.weight(1f),
                )
                BatteryTelemetryWidget(
                    telemetry = state.telemetry,
                    onClick = onOpenBatterySettings,
                    modifier = Modifier.weight(1f),
                )
            }
        }
        item {
            DeviceMetersWidget(
                telemetry = state.telemetry,
                onClick = onOpenBatterySettings,
            )
        }
        item {
            QuickNoteWidget(
                note = state.preferences.quickNote,
                onSaveNote = onSaveQuickNote,
            )
        }
        item {
            GlassWidgetCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "أدوات iDroid السريعة",
                        color = Color.White,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickShortcutChip(
                            icon = Icons.Rounded.Wallpaper,
                            label = "الخلفيات",
                            onClick = { onOpenModal(ActiveModalScreen.WALLPAPERS) },
                            modifier = Modifier.weight(1f),
                        )
                        QuickShortcutChip(
                            icon = Icons.Rounded.Tune,
                            label = "التحكم",
                            onClick = onOpenControlCenter,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        QuickShortcutChip(
                            icon = Icons.Rounded.Lock,
                            label = "شاشة القفل",
                            onClick = onOpenLockScreen,
                            modifier = Modifier.weight(1f),
                        )
                        QuickShortcutChip(
                            icon = Icons.Rounded.Settings,
                            label = "الإعدادات",
                            onClick = { onOpenModal(ActiveModalScreen.SETTINGS) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickShortcutChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.14f),
        modifier = modifier.height(50.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            modifier = Modifier.padding(horizontal = 10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                color = Color.White,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun AppLibraryPage(
    categorizedApps: Map<AppCategory, List<AppItem>>,
    iconShapeStyle: com.example.model.IconShapeStyle,
    onAppClick: (AppItem) -> Unit,
    onOpenSearch: () -> Unit,
) {
    val entries = categorizedApps.entries.toList()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(vertical = 10.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = "مكتبة التطبيقات",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp),
                    )
                    Text(
                        text = "مكتبة التطبيقات",
                        color = Color.White,
                        style = MaterialTheme.typography.headlineMedium,
                    )
                }
            }
        }
        item {
            Surface(
                onClick = onOpenSearch,
                shape = RoundedCornerShape(18.dp),
                color = Color(0x66161D2B),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(18.dp))
                    .testTag("library_search_bar"),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "بحث",
                        tint = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "ابحث في جميع التطبيقات المثبّتة",
                        color = Color.White.copy(alpha = 0.72f),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
        }

        items(entries.chunked(2)) { pair ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                pair.forEach { (category, apps) ->
                    AppCategoryFolderCard(
                        category = category,
                        apps = apps,
                        iconShapeStyle = iconShapeStyle,
                        onAppClick = onAppClick,
                        modifier = Modifier.weight(1f),
                    )
                }
                if (pair.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AppCategoryFolderCard(
    category: AppCategory,
    apps: List<AppItem>,
    iconShapeStyle: com.example.model.IconShapeStyle,
    onAppClick: (AppItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        GlassWidgetCard(modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val preview = apps.take(4)
                val rows = preview.chunked(2)
                rows.forEach { rowApps ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        rowApps.forEach { app ->
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onAppClick(app) },
                                contentAlignment = Alignment.Center,
                            ) {
                                AppIconVisual(
                                    app = app,
                                    iconShapeStyle = iconShapeStyle,
                                    size = 44.dp,
                                )
                            }
                        }
                        if (rowApps.size == 1) {
                            Spacer(modifier = Modifier.size(48.dp))
                        }
                    }
                }
            }
        }
        Text(
            text = "${category.titleAr} (${apps.size})",
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 12.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
