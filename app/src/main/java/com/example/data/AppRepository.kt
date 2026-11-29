package com.example.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.LauncherApps
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.os.Build
import android.os.Process
import android.os.UserHandle
import android.util.LruCache
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.example.model.InstalledApp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Android 17 / ColorOS 17 compliant installed app discovery & safe icon rendering repository.
 *
 * Avoids common Android 16/17 launcher crash causes:
 * 1. Uses LauncherApps API + API 33+ PackageManager.ResolveInfoFlags instead of deprecated flags.
 * 2. Renders all Drawables (AdaptiveIconDrawable, VectorDrawable, ColorOS themed icons) onto
 *    fixed-size software ARGB_8888 Bitmaps inside try-catch blocks—never casts to BitmapDrawable.
 * 3. Uses LauncherApps.Callback for package updates instead of unsafe runtime BroadcastReceivers.
 */
class AppRepository(private val context: Context) {

    private val iconCache = LruCache<String, ImageBitmap>(180)

    private val launcherApps: LauncherApps? = runCatching {
        context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
    }.getOrNull()

    suspend fun loadInstalledApps(): List<InstalledApp> = withContext(Dispatchers.IO) {
        val selfPackage = context.packageName
        val discovered = linkedMapOf<String, InstalledApp>()

        // Primary path: Android official LauncherApps API (safe across Android 11-17 & ColorOS 17)
        val launcherList = runCatching {
            launcherApps?.getActivityList(null, Process.myUserHandle()).orEmpty()
        }.getOrDefault(emptyList())

        for (info in launcherList) {
            val component = info.componentName ?: continue
            val pkg = component.packageName
            if (pkg.isBlank() || pkg == selfPackage) continue

            val label = runCatching { info.label?.toString()?.trim() }
                .getOrNull()
                ?.takeIf { it.isNotEmpty() }
                ?: pkg.substringAfterLast('.')

            val isSystem = runCatching {
                (info.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
            }.getOrDefault(false)

            val app = InstalledApp(
                packageName = pkg,
                activityName = component.className,
                label = label,
                isSystemApp = isSystem,
            )
            // Keep first launcher activity per package to avoid cluttered duplicates on the cover screen
            if (!discovered.containsKey(pkg)) {
                discovered[pkg] = app
            }
        }

        // Secondary fallback: PackageManager.queryIntentActivities with API 33+ ResolveInfoFlags
        if (discovered.isEmpty()) {
            val pm = context.packageManager
            val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
            }
            val resolveInfos = runCatching {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    pm.queryIntentActivities(
                        mainIntent,
                        PackageManager.ResolveInfoFlags.of(0L),
                    )
                } else {
                    @Suppress("DEPRECATION")
                    pm.queryIntentActivities(mainIntent, 0)
                }
            }.getOrDefault(emptyList())

            for (ri in resolveInfos) {
                val activityInfo = ri.activityInfo ?: continue
                val pkg = activityInfo.packageName ?: continue
                if (pkg == selfPackage || discovered.containsKey(pkg)) continue

                val label = runCatching { ri.loadLabel(pm)?.toString()?.trim() }
                    .getOrNull()
                    ?.takeIf { it.isNotEmpty() }
                    ?: pkg.substringAfterLast('.')

                val isSystem = runCatching {
                    (activityInfo.applicationInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
                }.getOrDefault(false)

                discovered[pkg] = InstalledApp(
                    packageName = pkg,
                    activityName = activityInfo.name.orEmpty(),
                    label = label,
                    isSystemApp = isSystem,
                )
            }
        }

        discovered.values.sortedWith(
            compareBy(String.CASE_INSENSITIVE_ORDER) { it.label }
        )
    }

    suspend fun loadAppIcon(app: InstalledApp): ImageBitmap? {
        iconCache.get(app.packageName)?.let { return it }

        return withContext(Dispatchers.IO) {
            iconCache.get(app.packageName)?.let { return@withContext it }

            val drawable: Drawable? = runCatching {
                val component = if (app.activityName.isNotBlank()) {
                    ComponentName(app.packageName, app.activityName)
                } else {
                    null
                }
                val fromLauncherApps = if (component != null) {
                    val intent = Intent(Intent.ACTION_MAIN).apply {
                        addCategory(Intent.CATEGORY_LAUNCHER)
                        setComponent(component)
                    }
                    launcherApps?.resolveActivity(intent, Process.myUserHandle())
                        ?.getBadgedIcon(0)
                } else {
                    null
                }
                fromLauncherApps ?: context.packageManager.getApplicationIcon(app.packageName)
            }.getOrNull()

            val bitmap = drawable?.toSafeImageBitmap(sizePx = 128)
            if (bitmap != null) {
                iconCache.put(app.packageName, bitmap)
            }
            bitmap
        }
    }

    fun clearIconCache() {
        iconCache.evictAll()
    }

    fun registerPackageChangeObserver(onPackagesChanged: () -> Unit): LauncherApps.Callback? {
        val service = launcherApps ?: return null
        val callback = object : LauncherApps.Callback() {
            override fun onPackageRemoved(packageName: String?, user: UserHandle?) {
                if (packageName != null) iconCache.remove(packageName)
                onPackagesChanged()
            }

            override fun onPackageAdded(packageName: String?, user: UserHandle?) {
                onPackagesChanged()
            }

            override fun onPackageChanged(packageName: String?, user: UserHandle?) {
                if (packageName != null) iconCache.remove(packageName)
                onPackagesChanged()
            }

            override fun onPackagesAvailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean,
            ) {
                onPackagesChanged()
            }

            override fun onPackagesUnavailable(
                packageNames: Array<out String>?,
                user: UserHandle?,
                replacing: Boolean,
            ) {
                onPackagesChanged()
            }
        }
        return runCatching {
            service.registerCallback(callback)
            callback
        }.getOrNull()
    }

    fun unregisterPackageChangeObserver(callback: LauncherApps.Callback?) {
        if (callback == null) return
        runCatching { launcherApps?.unregisterCallback(callback) }
    }

    private fun Drawable.toSafeImageBitmap(sizePx: Int): ImageBitmap? {
        return runCatching {
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bitmap)
            setBounds(0, 0, sizePx, sizePx)
            draw(canvas)
            bitmap.asImageBitmap()
        }.getOrNull()
    }
}
