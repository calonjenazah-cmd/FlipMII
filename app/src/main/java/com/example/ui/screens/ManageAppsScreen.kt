package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.InstalledApp
import com.example.ui.components.AppIconImage
import com.example.viewmodel.LauncherUiState

/**
 * Curated Mini-App Manager screen directly inspired by ColorOS's "Aplikasi mini" UI:
 * - Pinned apps card with up/down reordering and red circular "-" unpin buttons
 * - Available apps card with green circular "+" pin buttons and visibility toggle
 */
@Composable
fun ManageAppsScreen(
    state: LauncherUiState,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    onSearchChange: (String) -> Unit,
    onTogglePin: (String) -> Unit,
    onMovePinned: (String, Int) -> Unit,
    onToggleHidden: (String) -> Unit,
    onToggleShowHidden: () -> Unit,
    onToggleOnlyPinnedOnCover: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = state.preferences
    val pinnedSet = remember(prefs.pinnedPackages) { prefs.pinnedPackages.toSet() }
    val query = state.manageSearchQuery.trim()

    val availableApps = remember(state.allApps, pinnedSet, prefs.hiddenPackages, state.showHiddenInManage, query) {
        val base = if (state.showHiddenInManage) {
            state.hiddenApps
        } else {
            state.allApps.filterNot {
                pinnedSet.contains(it.packageName) || prefs.hiddenPackages.contains(it.packageName)
            }
        }
        if (query.isEmpty()) base else base.filter {
            it.label.contains(query, ignoreCase = true) ||
                it.packageName.contains(query, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .padding(horizontal = 16.dp)
            .testTag("manage_apps_list"),
        contentPadding = PaddingValues(top = 10.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Kelola Aplikasi Mini",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${state.pinnedApps.size} disematkan · ${state.hiddenApps.size} disembunyikan",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Focus mode toggle card
        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleOnlyPinnedOnCover(!prefs.onlyShowPinnedOnCover) }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                        Text(
                            text = "Mode Fokus Layar Penutup",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Hanya tampilkan aplikasi yang disematkan saat dibuka di layar luar 3,26\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = prefs.onlyShowPinnedOnCover,
                        onCheckedChange = onToggleOnlyPinnedOnCover,
                        modifier = Modifier.testTag("switch_only_pinned_cover"),
                    )
                }
            }
        }

        // Section 1: Pinned Apps (mirrors ColorOS active mini apps section with red "-" button)
        item {
            Text(
                text = "DISEMATKAN DI ATAS (${state.pinnedApps.size})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp, top = 4.dp),
            )
        }

        if (state.pinnedApps.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = "Ketuk tombol + hijau di bawah untuk menyematkan aplikasi favorit ke posisi teratas layar penutup.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        } else {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        state.pinnedApps.forEachIndexed { index, app ->
                            PinnedAppRow(
                                app = app,
                                loadIcon = loadIcon,
                                iconShape = prefs.iconShape,
                                canMoveUp = index > 0,
                                canMoveDown = index < state.pinnedApps.lastIndex,
                                onMoveUp = { onMovePinned(app.packageName, -1) },
                                onMoveDown = { onMovePinned(app.packageName, 1) },
                                onUnpin = { onTogglePin(app.packageName) },
                            )
                            if (index < state.pinnedApps.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Search + Hidden filter
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                CompactSearchBar(
                    query = state.manageSearchQuery,
                    onQueryChange = onSearchChange,
                    placeholder = "Filter aplikasi terpasang…",
                    modifier = Modifier
                        .weight(1f)
                        .testTag("manage_search_input"),
                )
                FilterChip(
                    selected = state.showHiddenInManage,
                    onClick = onToggleShowHidden,
                    label = {
                        Text(
                            text = "Tersembunyi (${state.hiddenApps.size})",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    border = null,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("toggle_hidden_apps_chip"),
                )
            }
        }

        // Section 2: Available or Hidden Apps (mirrors ColorOS Lab/Available apps list with green "+")
        item {
            Text(
                text = if (state.showHiddenInManage) {
                    "APLIKASI TERSEMBUNYI (${availableApps.size})"
                } else {
                    "APLIKASI TERSEDIA (${availableApps.size})"
                },
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 6.dp),
            )
        }

        if (availableApps.isEmpty()) {
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = if (state.showHiddenInManage) {
                            "Tidak ada aplikasi yang disembunyikan."
                        } else {
                            "Tidak ada aplikasi yang cocok dengan pencarian."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp),
                    )
                }
            }
        } else {
            itemsIndexed(
                items = availableApps,
                key = { _, app -> "manage_${app.packageName}" },
            ) { index, app ->
                val shape = when {
                    availableApps.size == 1 -> RoundedCornerShape(22.dp)
                    index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                    index == availableApps.lastIndex -> RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                    else -> RoundedCornerShape(0.dp)
                }
                Surface(
                    shape = shape,
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        AvailableAppRow(
                            app = app,
                            loadIcon = loadIcon,
                            iconShape = prefs.iconShape,
                            isHiddenView = state.showHiddenInManage,
                            onPin = { onTogglePin(app.packageName) },
                            onToggleHidden = { onToggleHidden(app.packageName) },
                        )
                        if (index < availableApps.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(start = 74.dp, end = 16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PinnedAppRow(
    app: InstalledApp,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    iconShape: com.example.model.IconShapeStyle,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUnpin: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Reorder up/down compact controls
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            IconButton(
                onClick = onMoveUp,
                enabled = canMoveUp,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = stringResource(R.string.cd_move_up),
                    tint = if (canMoveUp) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    },
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onMoveDown,
                enabled = canMoveDown,
                modifier = Modifier.size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowDown,
                    contentDescription = stringResource(R.string.cd_move_down),
                    tint = if (canMoveDown) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    },
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        AppIconImage(
            app = app,
            loadIcon = loadIcon,
            size = 44.dp,
            iconShape = iconShape,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.label,
                style = MaterialTheme.typography.titleMedium,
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

        Spacer(modifier = Modifier.width(8.dp))

        // ColorOS-style circular red "-" button
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onUnpin)
                .testTag("unpin_${app.packageName}"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.error),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = stringResource(R.string.cd_unpin_app),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun AvailableAppRow(
    app: InstalledApp,
    loadIcon: suspend (InstalledApp) -> ImageBitmap?,
    iconShape: com.example.model.IconShapeStyle,
    isHiddenView: Boolean,
    onPin: () -> Unit,
    onToggleHidden: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconImage(
            app = app,
            loadIcon = loadIcon,
            size = 44.dp,
            iconShape = iconShape,
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                if (app.isSystemApp) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                    ) {
                        Text(
                            text = "Sistem",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Text(
                text = app.packageName,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        // Hide / Unhide icon button
        IconButton(
            onClick = onToggleHidden,
            modifier = Modifier
                .size(44.dp)
                .testTag("hide_${app.packageName}"),
        ) {
            Icon(
                imageVector = if (isHiddenView) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                contentDescription = if (isHiddenView) {
                    stringResource(R.string.action_unhide)
                } else {
                    stringResource(R.string.action_hide)
                },
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }

        // ColorOS-style circular emerald green "+" button
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable(onClick = onPin)
                .testTag("pin_${app.packageName}"),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.cd_pin_app),
                    tint = Color.White,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
