package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.InstalledApp
import com.example.model.LauncherFilter
import com.example.ui.components.AppGridTile
import com.example.ui.components.AppIconImage
import com.example.viewmodel.LauncherUiState
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MainLauncherScreen(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (LauncherFilter) -> Unit,
    onRefreshApps: () -> Unit,
    onToggleCoverPreview: () -> Unit,
    onNavigateToManage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    if (state.isCoverPreviewMode) {
        CoverScreenPreviewStage(
            state = state,
            loadIcon = loadIcon,
            onLaunchApp = onLaunchApp,
            onLongPressApp = onLongPressApp,
            onSearchChange = onSearchChange,
            onExitPreview = onToggleCoverPreview,
            onNavigateToManage = {
                onToggleCoverPreview()
                onNavigateToManage()
            },
            modifier = modifier,
        )
        return
    }

    val prefs = state.preferences
    val pinnedSet = remember(prefs.pinnedPackages) { prefs.pinnedPackages.toSet() }
    val showGroupedSections = state.activeFilter == LauncherFilter.ALL &&
        state.searchQuery.isBlank() &&
        state.pinnedApps.isNotEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .padding(horizontal = 16.dp),
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        // Top ColorOS-style header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                    )
                    Text(
                        text = "Android ${state.diagnostics.androidVersion} · ${state.allApps.size} aplikasi",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Surface(
                    onClick = onToggleCoverPreview,
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .height(40.dp)
                        .testTag("cover_preview_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = stringResource(R.string.cd_cover_preview),
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = stringResource(R.string.preview_cover_screen),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }

                IconButton(
                    onClick = onRefreshApps,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("refresh_apps_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = stringResource(R.string.cd_refresh_apps),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Search Pill
        CompactSearchBar(
            query = state.searchQuery,
            onQueryChange = onSearchChange,
            placeholder = stringResource(R.string.search_apps_hint),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("launcher_search_input"),
        )

        Spacer(modifier = Modifier.height(10.dp))

        // Filter Chips Row
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            items(LauncherFilter.entries) { filter ->
                val count = when (filter) {
                    LauncherFilter.ALL -> state.allApps.size - state.hiddenApps.size
                    LauncherFilter.PINNED -> state.pinnedApps.size
                    LauncherFilter.RECENT -> state.recentApps.size
                }
                val selected = state.activeFilter == filter
                FilterChip(
                    selected = selected,
                    onClick = { onFilterSelect(filter) },
                    label = {
                        Text(
                            text = "${filter.label} ($count)",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    border = null,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Memindai aplikasi terpasang…",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else if (state.visibleAppsInLauncher.isEmpty()) {
            LauncherEmptyState(
                isSearch = state.searchQuery.isNotBlank(),
                isPinnedFilter = state.activeFilter == LauncherFilter.PINNED,
                isRecentFilter = state.activeFilter == LauncherFilter.RECENT,
                onClearSearch = { onSearchChange("") },
                onNavigateToManage = onNavigateToManage,
            )
        } else {
            val columns = prefs.mainGridColumns
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(top = 6.dp, bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("main_launcher_grid"),
            ) {
                // Recent strip when viewing ALL and no search query
                if (prefs.showRecentStrip &&
                    state.activeFilter == LauncherFilter.ALL &&
                    state.searchQuery.isBlank() &&
                    state.recentApps.isNotEmpty()
                ) {
                    item(span = { GridItemSpan(columns) }) {
                        RecentAppsStripCard(
                            recentApps = state.recentApps,
                            loadIcon = loadIcon,
                            iconShape = prefs.iconShape,
                            isCompactCover = false,
                            onLaunchApp = onLaunchApp,
                            onLongPressApp = onLongPressApp,
                        )
                    }
                }

                if (showGroupedSections) {
                    item(span = { GridItemSpan(columns) }) {
                        SectionHeaderRow(
                            title = stringResource(R.string.pinned_section_title),
                            badgeText = "${state.pinnedApps.size}",
                            highlight = true,
                        )
                    }
                    items(
                        items = state.pinnedApps,
                        key = { "pinned_${it.packageName}" },
                    ) { app ->
                        AppGridTile(
                            app = app,
                            loadIcon = loadIcon,
                            iconSize = prefs.iconSize.sizeDp.dp,
                            iconShape = prefs.iconShape,
                            showLabel = prefs.showAppLabels,
                            isPinned = true,
                            isCompactCover = false,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                        )
                    }

                    if (state.unpinnedVisibleAppsInLauncher.isNotEmpty()) {
                        item(span = { GridItemSpan(columns) }) {
                            Spacer(modifier = Modifier.height(6.dp))
                            SectionHeaderRow(
                                title = stringResource(R.string.all_apps_section_title),
                                badgeText = "${state.unpinnedVisibleAppsInLauncher.size}",
                                highlight = false,
                            )
                        }
                        items(
                            items = state.unpinnedVisibleAppsInLauncher,
                            key = { "all_${it.packageName}" },
                        ) { app ->
                            AppGridTile(
                                app = app,
                                loadIcon = loadIcon,
                                iconSize = prefs.iconSize.sizeDp.dp,
                                iconShape = prefs.iconShape,
                                showLabel = prefs.showAppLabels,
                                isPinned = false,
                                isCompactCover = false,
                                onClick = { onLaunchApp(app) },
                                onLongClick = { onLongPressApp(app) },
                            )
                        }
                    }
                } else {
                    items(
                        items = state.visibleAppsInLauncher,
                        key = { "flat_${it.packageName}" },
                    ) { app ->
                        AppGridTile(
                            app = app,
                            loadIcon = loadIcon,
                            iconSize = prefs.iconSize.sizeDp.dp,
                            iconShape = prefs.iconShape,
                            showLabel = prefs.showAppLabels,
                            isPinned = pinnedSet.contains(app.packageName),
                            isCompactCover = false,
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * Interactive 3.26" (17:9) OPPO Find N3 Flip Cover Screen preview wrapper for the unfolded main display.
 */
@Composable
private fun CoverScreenPreviewStage(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onSearchChange: (String) -> Unit,
    onExitPreview: () -> Unit,
    onNavigateToManage: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = "Pratinjau Layar Penutup",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "Rasio 17:9 · OPPO Find N3 Flip (3,26\")",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Surface(
                onClick = onExitPreview,
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .height(40.dp)
                    .testTag("exit_cover_preview_button"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.exit_preview),
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(16.dp),
                    )
                    Text(
                        text = stringResource(R.string.exit_preview),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Realistic 17:9 Cover Screen Bezel Frame
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .aspectRatio(9f / 17f, matchHeightConstraintsFirst = true)
                .clip(RoundedCornerShape(30.dp))
                .background(MaterialTheme.colorScheme.background)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(
                        listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.7f),
                            MaterialTheme.colorScheme.outline,
                        )
                    ),
                    shape = RoundedCornerShape(30.dp),
                ),
        ) {
            CoverScreenLauncherContent(
                state = state,
                loadIcon = loadIcon,
                onLaunchApp = onLaunchApp,
                onLongPressApp = onLongPressApp,
                onSearchChange = onSearchChange,
                onOpenManage = onNavigateToManage,
                onOpenSettings = null,
                isPreviewFrame = true,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Ketuk ikon untuk meluncurkan · Tahan ikon untuk sematkan atau sembunyikan",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * Ultra-compact, thumb-first Cover Screen Launcher automatically shown on OPPO Find N3 Flip's
 * 3.26" vertical cover display (and inside the preview frame).
 */
@Composable
fun CoverScreenLauncherContent(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenManage: (() -> Unit)?,
    onOpenSettings: (() -> Unit)?,
    isPreviewFrame: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val prefs = state.preferences
    var searchExpanded by rememberSaveable { mutableStateOf(false) }
    var currentTime by remember { mutableStateOf(formatCurrentTime()) }

    LaunchedEffect(Unit) {
        while (true) {
            currentTime = formatCurrentTime()
            delay(15_000L)
        }
    }

    val pinnedSet = remember(prefs.pinnedPackages) { prefs.pinnedPackages.toSet() }
    val allVisible = remember(state.allApps, prefs.hiddenPackages, prefs.pinnedPackages, prefs.onlyShowPinnedOnCover, state.searchQuery) {
        val base = if (prefs.onlyShowPinnedOnCover && state.pinnedApps.isNotEmpty()) {
            state.pinnedApps
        } else {
            // Put pinned apps first, followed by remaining non-hidden apps alphabetically
            val remaining = state.allApps.filterNot {
                prefs.hiddenPackages.contains(it.packageName) || pinnedSet.contains(it.packageName)
            }
            state.pinnedApps + remaining
        }
        val q = state.searchQuery.trim()
        if (q.isEmpty()) base else base.filter { it.label.contains(q, ignoreCase = true) }
    }

    val coverColumns = prefs.coverGridColumns.coerceIn(2, 4)
    val coverIconSize = when {
        coverColumns >= 4 -> (prefs.iconSize.sizeDp - 8).coerceAtLeast(38).dp
        else -> (prefs.iconSize.sizeDp - 2).coerceAtLeast(44).dp
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 10.dp, vertical = if (isPreviewFrame) 10.dp else 6.dp),
    ) {
        // Minimal Cover Header: live clock + quick search + optional manage/settings buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = currentTime,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.3.sp,
                    ),
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        searchExpanded = !searchExpanded
                        if (!searchExpanded) onSearchChange("")
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .testTag("cover_search_toggle"),
                ) {
                    Icon(
                        imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                        contentDescription = stringResource(R.string.cd_search),
                        tint = if (searchExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }

                if (onOpenManage != null) {
                    IconButton(
                        onClick = onOpenManage,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("cover_manage_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = stringResource(R.string.tab_manage),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }

                if (onOpenSettings != null) {
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("cover_settings_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = stringResource(R.string.cd_settings),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = searchExpanded,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            CompactSearchBar(
                query = state.searchQuery,
                onQueryChange = onSearchChange,
                placeholder = stringResource(R.string.search_apps_hint),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp)
                    .testTag("cover_search_input"),
            )
        }

        if (state.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
        } else if (allVisible.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.empty_search_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(coverColumns),
                contentPadding = PaddingValues(top = 4.dp, bottom = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("cover_launcher_grid"),
            ) {
                if (prefs.showRecentStrip && state.searchQuery.isBlank() && state.recentApps.isNotEmpty()) {
                    item(span = { GridItemSpan(coverColumns) }) {
                        RecentAppsStripCard(
                            recentApps = state.recentApps.take(5),
                            loadIcon = loadIcon,
                            iconShape = prefs.iconShape,
                            isCompactCover = true,
                            onLaunchApp = onLaunchApp,
                            onLongPressApp = onLongPressApp,
                        )
                    }
                }

                items(
                    items = allVisible,
                    key = { "cover_${it.packageName}" },
                ) { app ->
                    AppGridTile(
                        app = app,
                        loadIcon = loadIcon,
                        iconSize = coverIconSize,
                        iconShape = prefs.iconShape,
                        showLabel = prefs.showAppLabels,
                        isPinned = pinnedSet.contains(app.packageName),
                        isCompactCover = true,
                        onClick = { onLaunchApp(app) },
                        onLongClick = { onLongPressApp(app) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentAppsStripCard(
    recentApps: List<InstalledApp>,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    iconShape: com.example.model.IconShapeStyle,
    isCompactCover: Boolean,
    onLaunchApp: (InstalledApp) -> Unit,
    onLongPressApp: (InstalledApp) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(if (isCompactCover) 18.dp else 22.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = if (isCompactCover) 4.dp else 6.dp),
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (isCompactCover) 10.dp else 14.dp,
                vertical = if (isCompactCover) 8.dp else 10.dp,
            ),
        ) {
            Text(
                text = stringResource(R.string.recent_section_title),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(if (isCompactCover) 10.dp else 14.dp),
            ) {
                items(recentApps, key = { "recent_${it.packageName}" }) { app ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onLaunchApp(app) }
                            .padding(2.dp)
                            .testTag("recent_tile_${app.packageName}"),
                    ) {
                        AppIconImage(
                            app = app,
                            loadIcon = loadIcon,
                            size = if (isCompactCover) 38.dp else 44.dp,
                            iconShape = iconShape,
                        )
                        if (!isCompactCover) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.width(56.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CompactSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface,
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_clear_search),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    badgeText: String,
    highlight: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (highlight) {
            Icon(
                imageVector = Icons.Rounded.PushPin,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(15.dp),
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            Text(
                text = badgeText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
    }
}

@Composable
private fun LauncherEmptyState(
    isSearch: Boolean,
    isPinnedFilter: Boolean,
    isRecentFilter: Boolean,
    onClearSearch: () -> Unit,
    onNavigateToManage: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.size(64.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPinnedFilter) Icons.Rounded.PushPin else Icons.Rounded.Apps,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }
            Text(
                text = when {
                    isSearch -> stringResource(R.string.empty_search_title)
                    isPinnedFilter -> stringResource(R.string.empty_selected_title)
                    isRecentFilter -> "Belum ada riwayat peluncuran"
                    else -> "Belum ada aplikasi terdeteksi"
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
            Text(
                text = when {
                    isSearch -> stringResource(R.string.empty_search_subtitle)
                    isPinnedFilter -> stringResource(R.string.empty_selected_subtitle)
                    isRecentFilter -> "Ketuk aplikasi apa saja di Peluncur untuk menampilkannya di sini."
                    else -> "Pastikan izin visibilitas aplikasi aktif atau ketuk muat ulang."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(4.dp))
            if (isSearch) {
                Button(onClick = onClearSearch) {
                    Text("Hapus Pencarian")
                }
            } else if (isPinnedFilter) {
                Button(onClick = onNavigateToManage) {
                    Text("Kelola Aplikasi")
                }
            }
        }
    }
}

private fun formatCurrentTime(): String {
    return runCatching {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }.getOrDefault("12:00")
}
