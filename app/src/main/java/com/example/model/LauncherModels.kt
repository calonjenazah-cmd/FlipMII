package com.example.model

import android.os.Build

data class InstalledApp(
    val packageName: String,
    val activityName: String,
    val label: String,
    val isSystemApp: Boolean,
) {
    val uniqueKey: String get() = "$packageName/$activityName"
}

enum class LaunchStrategy(
    val title: String,
    val subtitle: String,
) {
    AUTO_SMART(
        title = "Otomatis Cerdas (Disarankan)",
        subtitle = "Menargetkan displayId layar penutup aktif dengan fallback otomatis anti force-close untuk ColorOS 17.",
    ),
    COLOROS_DIRECT(
        title = "Kelola ColorOS 17 (Direct Intent)",
        subtitle = "Biarkan ColorOS 17 mengarahkan layar penutup secara native tanpa memaksa displayId.",
    ),
    LAUNCHER_APPS_API(
        title = "Android 17 LauncherApps API",
        subtitle = "Memakai API LauncherApps resmi Android 17 yang aman terhadap pembatasan Background Activity Launch.",
    ),
}

enum class IconShapeStyle(val label: String) {
    SQUIRCLE("ColorOS"),
    CIRCLE("Bulat"),
    ROUNDED("Kotak"),
}

enum class IconSizeOption(val label: String, val sizeDp: Int) {
    COMPACT("Kecil", 44),
    MEDIUM("Sedang", 52),
    LARGE("Besar", 60),
}

enum class ThemePreference(val label: String) {
    DARK_AMOLED("Gelap AMOLED"),
    SYSTEM("Ikuti Sistem"),
    LIGHT("Terang"),
}

enum class LauncherFilter(val label: String) {
    ALL("Semua"),
    PINNED("Disematkan"),
    RECENT("Terbaru"),
}

enum class MainTab {
    LAUNCHER,
    MANAGE,
    SETTINGS,
}

data class LauncherPreferences(
    val pinnedPackages: List<String> = emptyList(),
    val hiddenPackages: Set<String> = emptySet(),
    val recentPackages: List<String> = emptyList(),
    val coverGridColumns: Int = 3,
    val mainGridColumns: Int = 4,
    val iconSize: IconSizeOption = IconSizeOption.MEDIUM,
    val iconShape: IconShapeStyle = IconShapeStyle.SQUIRCLE,
    val showAppLabels: Boolean = true,
    val showRecentStrip: Boolean = true,
    val onlyShowPinnedOnCover: Boolean = false,
    val launchStrategy: LaunchStrategy = LaunchStrategy.AUTO_SMART,
    val themePreference: ThemePreference = ThemePreference.DARK_AMOLED,
)

data class DisplayDiagnostics(
    val deviceModel: String = Build.MODEL.orEmpty().ifBlank { "Perangkat Android" },
    val manufacturer: String = Build.MANUFACTURER.orEmpty().ifBlank { "Android" },
    val androidVersion: String = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
    val sdkInt: Int = Build.VERSION.SDK_INT,
    val activeDisplayId: Int = 0,
    val isSecondaryDisplay: Boolean = false,
    val displayWidthPx: Int = 0,
    val displayHeightPx: Int = 0,
    val totalDisplays: Int = 1,
    val lastLaunchLog: String = "Belum ada peluncuran sesi ini",
)

sealed class LaunchResult {
    data class Success(
        val appLabel: String,
        val strategyUsed: String,
        val displayId: Int,
    ) : LaunchResult()

    data class Failure(
        val appLabel: String,
        val reason: String,
    ) : LaunchResult()
}
