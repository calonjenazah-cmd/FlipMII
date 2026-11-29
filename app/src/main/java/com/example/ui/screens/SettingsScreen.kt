package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.LaunchStrategy
import com.example.model.ThemePreference
import com.example.viewmodel.LauncherUiState

@Composable
fun SettingsScreen(
    state: LauncherUiState,
    onSelectLaunchStrategy: (LaunchStrategy) -> Unit,
    onCoverColumnsChange: (Int) -> Unit,
    onMainColumnsChange: (Int) -> Unit,
    onIconSizeChange: (IconSizeOption) -> Unit,
    onIconShapeChange: (IconShapeStyle) -> Unit,
    onThemeChange: (ThemePreference) -> Unit,
    onShowLabelsChange: (Boolean) -> Unit,
    onShowRecentsChange: (Boolean) -> Unit,
    onOnlyPinnedCoverChange: (Boolean) -> Unit,
    onClearRecents: () -> Unit,
    onRefreshDiagnostics: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val prefs = state.preferences
    val diag = state.diagnostics

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .widthIn(max = 760.dp)
            .padding(horizontal = 16.dp)
            .testTag("settings_list"),
        contentPadding = PaddingValues(top = 10.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.tab_settings),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Dioptimalkan untuk OPPO Find N3 Flip · Android 17 & ColorOS 17",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Section 1: Android 17 & ColorOS 17 Anti-Force-Close Compatibility Engine
        item {
            SettingsSectionLabel(text = stringResource(R.string.settings_compatibility_section))
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Shield,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "Proteksi Anti Force-Close Android 17",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Menggunakan Android LauncherApps API resmi, rendering ikon software anti-OOM, tanpa hidden reflection API, serta fallback otomatis jika ColorOS 17 membatasi routing layar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(vertical = 4.dp)) {
                    Text(
                        text = "Metode Peluncuran Layar Penutup",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    )
                    LaunchStrategy.entries.forEachIndexed { idx, strategy ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectLaunchStrategy(strategy) }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("strategy_${strategy.name.lowercase()}"),
                            verticalAlignment = Alignment.Top,
                        ) {
                            RadioButton(
                                selected = prefs.launchStrategy == strategy,
                                onClick = { onSelectLaunchStrategy(strategy) },
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f).padding(top = 6.dp, end = 8.dp)) {
                                Text(
                                    text = strategy.title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = strategy.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        if (idx < LaunchStrategy.entries.lastIndex) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant,
                                modifier = Modifier.padding(horizontal = 16.dp),
                            )
                        }
                    }
                }
            }
        }

        // Section 2: Cover Screen & Visual Customization
        item {
            SettingsSectionLabel(text = stringResource(R.string.settings_display_section))
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    SegmentedChoiceRow(
                        title = "Kolom Layar Penutup (3,26\")",
                        options = listOf(2, 3, 4),
                        selected = prefs.coverGridColumns,
                        labelOf = { "$it Kolom" },
                        onSelect = onCoverColumnsChange,
                        tagPrefix = "cover_cols",
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SegmentedChoiceRow(
                        title = "Kolom Layar Utama",
                        options = listOf(3, 4, 5),
                        selected = prefs.mainGridColumns,
                        labelOf = { "$it Kolom" },
                        onSelect = onMainColumnsChange,
                        tagPrefix = "main_cols",
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SegmentedChoiceRow(
                        title = "Ukuran Ikon",
                        options = IconSizeOption.entries,
                        selected = prefs.iconSize,
                        labelOf = { it.label },
                        onSelect = onIconSizeChange,
                        tagPrefix = "icon_size",
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SegmentedChoiceRow(
                        title = "Bentuk Ikon",
                        options = IconShapeStyle.entries,
                        selected = prefs.iconShape,
                        labelOf = { it.label },
                        onSelect = onIconShapeChange,
                        tagPrefix = "icon_shape",
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    SegmentedChoiceRow(
                        title = "Tema Tampilan",
                        options = ThemePreference.entries,
                        selected = prefs.themePreference,
                        labelOf = { it.label },
                        onSelect = onThemeChange,
                        tagPrefix = "theme_pref",
                    )
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column {
                    SettingsSwitchRow(
                        title = "Tampilkan Nama Aplikasi",
                        subtitle = "Matikan untuk tampilan ikon minimalis di layar penutup",
                        checked = prefs.showAppLabels,
                        onCheckedChange = onShowLabelsChange,
                        testTag = "switch_show_labels",
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    SettingsSwitchRow(
                        title = "Tampilkan Bilah Baru Dibuka",
                        subtitle = "Akses cepat 1 ketuk untuk aplikasi yang terakhir dipakai",
                        checked = prefs.showRecentStrip,
                        onCheckedChange = onShowRecentsChange,
                        testTag = "switch_show_recents",
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    SettingsSwitchRow(
                        title = "Mode Fokus Layar Penutup",
                        subtitle = "Hanya tampilkan aplikasi yang disematkan saat ponsel dilipat",
                        checked = prefs.onlyShowPinnedOnCover,
                        onCheckedChange = onOnlyPinnedCoverChange,
                        testTag = "switch_settings_only_pinned",
                    )
                    if (state.recentApps.isNotEmpty()) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.padding(horizontal = 16.dp),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            TextButton(
                                onClick = onClearRecents,
                                modifier = Modifier.testTag("clear_recents_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.DeleteOutline,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Bersihkan Riwayat Terbaru")
                            }
                        }
                    }
                }
            }
        }

        // Section 3: Setup Guide for OPPO Find N3 Flip Cover Screen
        item {
            SettingsSectionLabel(text = stringResource(R.string.settings_guide_section))
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GuideStepItem(
                        number = "1",
                        text = "Buka Pengaturan HP → Fitur lipat → Layar penutup → Aplikasi mini.",
                    )
                    GuideStepItem(
                        number = "2",
                        text = "Cari \"Peluncur Aplikasi\" di daftar Lab atau Aplikasi yang didukung, lalu ketuk tombol + hijau.",
                    )
                    GuideStepItem(
                        number = "3",
                        text = "Lipat ponsel Anda dan geser layar penutup ke halaman Peluncur Aplikasi.",
                    )
                    GuideStepItem(
                        number = "4",
                        text = "Bila ada aplikasi tertentu sulit terbuka di ColorOS 17, ubah Metode Peluncuran di atas ke \"Kelola ColorOS 17\" atau \"LauncherApps API\".",
                    )
                }
            }
        }

        // Section 4: Live Device & Display Diagnostics
        item {
            SettingsSectionLabel(text = stringResource(R.string.settings_diagnostics_section))
        }

        item {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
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
                                imageVector = Icons.Rounded.Memory,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "${diag.manufacturer} ${diag.deviceModel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = "API ${diag.sdkInt}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    DiagnosticMetricRow("Versi Android", "Android ${diag.androidVersion} (SDK ${diag.sdkInt})")
                    DiagnosticMetricRow(
                        "Display Aktif",
                        "ID #${diag.activeDisplayId} (${if (diag.isSecondaryDisplay) "Layar Penutup" else "Layar Utama"})",
                    )
                    DiagnosticMetricRow("Resolusi Aktif", "${diag.displayWidthPx} × ${diag.displayHeightPx} px")
                    DiagnosticMetricRow("Total Layar Terdeteksi", "${diag.totalDisplays} layar")
                    DiagnosticMetricRow("Aplikasi Terdeteksi", "${state.allApps.size} aplikasi peluncur")

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "Log Peluncuran Terakhir",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = diag.lastLaunchLog,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onRefreshDiagnostics,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("refresh_diagnostics_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Segarkan Info Layar & Perangkat")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 6.dp, top = 4.dp),
    )
}

@Composable
private fun <T> SegmentedChoiceRow(
    title: String,
    options: List<T>,
    selected: T,
    labelOf: (T) -> String,
    onSelect: (T) -> Unit,
    tagPrefix: String,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            options.forEachIndexed { index, option ->
                val isSelected = option == selected
                Surface(
                    onClick = { onSelect(option) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("${tagPrefix}_$index"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = labelOf(option),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}

@Composable
private fun GuideStepItem(number: String, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DiagnosticMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
