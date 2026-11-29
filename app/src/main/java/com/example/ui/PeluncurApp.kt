package com.example.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Launch
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.model.InstalledApp
import com.example.model.MainTab
import com.example.ui.components.AppIconImage
import com.example.ui.screens.CoverScreenLauncherContent
import com.example.ui.screens.MainLauncherScreen
import com.example.ui.screens.ManageAppsScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.PeluncurTheme
import com.example.viewmodel.LauncherViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PeluncurApp(
    activity: Activity?,
    viewModel: LauncherViewModel,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.statusBannerMessage) {
        val msg = state.statusBannerMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.dismissStatusBanner()
        }
    }

    PeluncurTheme(themePreference = state.preferences.themePreference) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isGenuineCoverScreen = maxWidth < 340.dp || state.diagnostics.isSecondaryDisplay
            val isExpandedScreen = maxWidth >= 840.dp

            // Track secondary page when opened directly on the compact cover screen
            var coverSubPage by rememberSaveable { mutableStateOf<MainTab>(MainTab.LAUNCHER) }

            BackHandler(
                enabled = state.selectedAppForSheet != null ||
                    state.isCoverPreviewMode ||
                    (isGenuineCoverScreen && coverSubPage != MainTab.LAUNCHER) ||
                    (!isGenuineCoverScreen && state.selectedTab != MainTab.LAUNCHER),
            ) {
                when {
                    state.selectedAppForSheet != null -> viewModel.openAppActionSheet(null)
                    state.isCoverPreviewMode -> viewModel.setCoverPreviewMode(false)
                    isGenuineCoverScreen && coverSubPage != MainTab.LAUNCHER -> coverSubPage = MainTab.LAUNCHER
                    !isGenuineCoverScreen && state.selectedTab != MainTab.LAUNCHER -> viewModel.selectTab(MainTab.LAUNCHER)
                }
            }

            if (isGenuineCoverScreen) {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        when (coverSubPage) {
                            MainTab.LAUNCHER -> {
                                CoverScreenLauncherContent(
                                    state = state,
                                    loadIcon = viewModel::loadIcon,
                                    onLaunchApp = { viewModel.launchApp(activity, it) },
                                    onLongPressApp = { viewModel.openAppActionSheet(it) },
                                    onSearchChange = viewModel::updateSearchQuery,
                                    onOpenManage = { coverSubPage = MainTab.MANAGE },
                                    onOpenSettings = { coverSubPage = MainTab.SETTINGS },
                                )
                            }
                            MainTab.MANAGE -> {
                                CoverSubPageHeader(
                                    title = stringResource(R.string.tab_manage),
                                    onBack = { coverSubPage = MainTab.LAUNCHER },
                                )
                                ManageAppsScreen(
                                    state = state,
                                    loadIcon = viewModel::loadIcon,
                                    onSearchChange = viewModel::updateManageSearchQuery,
                                    onTogglePin = viewModel::togglePin,
                                    onMovePinned = viewModel::movePinned,
                                    onToggleHidden = viewModel::toggleHidden,
                                    onToggleShowHidden = viewModel::toggleShowHiddenInManage,
                                    onToggleOnlyPinnedOnCover = viewModel::setOnlyShowPinnedOnCover,
                                )
                            }
                            MainTab.SETTINGS -> {
                                CoverSubPageHeader(
                                    title = stringResource(R.string.tab_settings),
                                    onBack = { coverSubPage = MainTab.LAUNCHER },
                                )
                                SettingsScreen(
                                    state = state,
                                    onSelectLaunchStrategy = viewModel::setLaunchStrategy,
                                    onCoverColumnsChange = viewModel::setCoverGridColumns,
                                    onMainColumnsChange = viewModel::setMainGridColumns,
                                    onIconSizeChange = viewModel::setIconSize,
                                    onIconShapeChange = viewModel::setIconShape,
                                    onThemeChange = viewModel::setThemePreference,
                                    onShowLabelsChange = viewModel::setShowAppLabels,
                                    onShowRecentsChange = viewModel::setShowRecentStrip,
                                    onOnlyPinnedCoverChange = viewModel::setOnlyShowPinnedOnCover,
                                    onClearRecents = viewModel::clearRecents,
                                    onRefreshDiagnostics = { viewModel.refreshDisplayDiagnostics(activity) },
                                )
                            }
                        }
                    }
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    bottomBar = {
                        if (!isExpandedScreen && !state.isCoverPreviewMode) {
                            PeluncurBottomBar(
                                selectedTab = state.selectedTab,
                                onSelectTab = viewModel::selectTab,
                            )
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (isExpandedScreen && !state.isCoverPreviewMode) {
                            PeluncurNavigationRail(
                                selectedTab = state.selectedTab,
                                onSelectTab = viewModel::selectTab,
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            contentAlignment = Alignment.TopCenter,
                        ) {
                            when (state.selectedTab) {
                                MainTab.LAUNCHER -> {
                                    MainLauncherScreen(
                                        state = state,
                                        loadIcon = viewModel::loadIcon,
                                        onLaunchApp = { viewModel.launchApp(activity, it) },
                                        onLongPressApp = { viewModel.openAppActionSheet(it) },
                                        onSearchChange = viewModel::updateSearchQuery,
                                        onFilterSelect = viewModel::selectFilter,
                                        onRefreshApps = viewModel::refreshApps,
                                        onToggleCoverPreview = viewModel::toggleCoverPreviewMode,
                                        onNavigateToManage = { viewModel.selectTab(MainTab.MANAGE) },
                                    )
                                }
                                MainTab.MANAGE -> {
                                    ManageAppsScreen(
                                        state = state,
                                        loadIcon = viewModel::loadIcon,
                                        onSearchChange = viewModel::updateManageSearchQuery,
                                        onTogglePin = viewModel::togglePin,
                                        onMovePinned = viewModel::movePinned,
                                        onToggleHidden = viewModel::toggleHidden,
                                        onToggleShowHidden = viewModel::toggleShowHiddenInManage,
                                        onToggleOnlyPinnedOnCover = viewModel::setOnlyShowPinnedOnCover,
                                    )
                                }
                                MainTab.SETTINGS -> {
                                    SettingsScreen(
                                        state = state,
                                        onSelectLaunchStrategy = viewModel::setLaunchStrategy,
                                        onCoverColumnsChange = viewModel::setCoverGridColumns,
                                        onMainColumnsChange = viewModel::setMainGridColumns,
                                        onIconSizeChange = viewModel::setIconSize,
                                        onIconShapeChange = viewModel::setIconShape,
                                        onThemeChange = viewModel::setThemePreference,
                                        onShowLabelsChange = viewModel::setShowAppLabels,
                                        onShowRecentsChange = viewModel::setShowRecentStrip,
                                        onOnlyPinnedCoverChange = viewModel::setOnlyShowPinnedOnCover,
                                        onClearRecents = viewModel::clearRecents,
                                        onRefreshDiagnostics = { viewModel.refreshDisplayDiagnostics(activity) },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Long-press quick action bottom sheet
            val sheetApp = state.selectedAppForSheet
            if (sheetApp != null) {
                val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
                val isPinned = state.preferences.pinnedPackages.contains(sheetApp.packageName)
                val isHidden = state.preferences.hiddenPackages.contains(sheetApp.packageName)

                ModalBottomSheet(
                    onDismissRequest = { viewModel.openAppActionSheet(null) },
                    sheetState = sheetState,
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                ) {
                    AppQuickActionSheetContent(
                        app = sheetApp,
                        loadIcon = viewModel::loadIcon,
                        iconShape = state.preferences.iconShape,
                        isPinned = isPinned,
                        isHidden = isHidden,
                        onLaunch = {
                            viewModel.openAppActionSheet(null)
                            viewModel.launchApp(activity, sheetApp)
                        },
                        onTogglePin = {
                            viewModel.togglePin(sheetApp.packageName)
                            viewModel.openAppActionSheet(null)
                        },
                        onToggleHidden = {
                            viewModel.toggleHidden(sheetApp.packageName)
                            viewModel.openAppActionSheet(null)
                        },
                        onAppInfo = {
                            viewModel.openAppActionSheet(null)
                            viewModel.openAppInfo(activity, sheetApp)
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun CoverSubPageHeader(
    title: String,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(48.dp)
                .testTag("cover_subpage_back"),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Kembali",
                tint = MaterialTheme.colorScheme.onBackground,
            )
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
        )
    }
}

@Composable
private fun PeluncurBottomBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        val items = listOf(
            Triple(MainTab.LAUNCHER, stringResource(R.string.tab_launcher), Pair(Icons.Rounded.Apps, Icons.Outlined.Apps)),
            Triple(MainTab.MANAGE, stringResource(R.string.tab_manage), Pair(Icons.Rounded.Tune, Icons.Outlined.Tune)),
            Triple(MainTab.SETTINGS, stringResource(R.string.tab_settings), Pair(Icons.Rounded.Settings, Icons.Outlined.Settings)),
        )
        items.forEach { (tab, label, icons) ->
            val selected = selectedTab == tab
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label,
                    )
                },
                label = {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun PeluncurNavigationRail(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        val items = listOf(
            Triple(MainTab.LAUNCHER, stringResource(R.string.tab_launcher), Pair(Icons.Rounded.Apps, Icons.Outlined.Apps)),
            Triple(MainTab.MANAGE, stringResource(R.string.tab_manage), Pair(Icons.Rounded.Tune, Icons.Outlined.Tune)),
            Triple(MainTab.SETTINGS, stringResource(R.string.tab_settings), Pair(Icons.Rounded.Settings, Icons.Outlined.Settings)),
        )
        items.forEach { (tab, label, icons) ->
            val selected = selectedTab == tab
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = if (selected) icons.first else icons.second,
                        contentDescription = label,
                    )
                },
                label = { Text(label) },
                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun AppQuickActionSheetContent(
    app: InstalledApp,
    loadIcon: suspend (InstalledApp) -> androidx.compose.ui.graphics.ImageBitmap?,
    iconShape: com.example.model.IconShapeStyle,
    isPinned: Boolean,
    isHidden: Boolean,
    onLaunch: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleHidden: () -> Unit,
    onAppInfo: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 8.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.padding(bottom = 16.dp),
        ) {
            AppIconImage(
                app = app,
                loadIcon = loadIcon,
                size = 52.dp,
                iconShape = iconShape,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = app.packageName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(6.dp))

        SheetActionItem(
            icon = Icons.AutoMirrored.Rounded.Launch,
            label = stringResource(R.string.action_launch),
            tint = MaterialTheme.colorScheme.primary,
            onClick = onLaunch,
            testTag = "sheet_action_launch",
        )
        SheetActionItem(
            icon = Icons.Rounded.PushPin,
            label = if (isPinned) stringResource(R.string.action_unpin) else stringResource(R.string.action_pin),
            tint = MaterialTheme.colorScheme.secondary,
            onClick = onTogglePin,
            testTag = "sheet_action_pin",
        )
        SheetActionItem(
            icon = if (isHidden) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
            label = if (isHidden) stringResource(R.string.action_unhide) else stringResource(R.string.action_hide),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onToggleHidden,
            testTag = "sheet_action_hide",
        )
        SheetActionItem(
            icon = Icons.Rounded.Info,
            label = stringResource(R.string.action_app_info),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            onClick = onAppInfo,
            testTag = "sheet_action_info",
        )
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SheetActionItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
