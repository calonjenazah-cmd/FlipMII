package com.example.data

import android.app.Activity
import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.LauncherApps
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Process
import android.provider.Settings
import android.view.Display
import com.example.model.DisplayDiagnostics
import com.example.model.InstalledApp
import com.example.model.LaunchResult
import com.example.model.LaunchStrategy

/**
 * Multi-display safe app launcher engine engineered specifically for OPPO Find N3 Flip
 * running Android 17 / ColorOS 17.
 *
 * Uses progressive fallback strategies so strict Android 17 display permissions,
 * Background Activity Launch (BAL) rules, or ColorOS sub-display container policies
 * never trigger a force close.
 */
object CoverAppLauncher {

    fun collectDiagnostics(
        activity: Activity?,
        context: Context,
        lastLaunchLog: String,
    ): DisplayDiagnostics {
        val displayManager = runCatching {
            context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        }.getOrNull()

        val activeDisplay = resolveActiveDisplay(activity, displayManager)
        val displayId = activeDisplay?.displayId ?: Display.DEFAULT_DISPLAY
        val displaysCount = runCatching { displayManager?.displays?.size ?: 1 }.getOrDefault(1)

        val metrics = context.resources.displayMetrics
        val widthPx = metrics.widthPixels
        val heightPx = metrics.heightPixels

        return DisplayDiagnostics(
            deviceModel = Build.MODEL.orEmpty().ifBlank { "Perangkat Android" },
            manufacturer = Build.MANUFACTURER.orEmpty().ifBlank { "Android" },
            androidVersion = Build.VERSION.RELEASE.orEmpty().ifBlank { "Unknown" },
            sdkInt = Build.VERSION.SDK_INT,
            activeDisplayId = displayId,
            isSecondaryDisplay = displayId != Display.DEFAULT_DISPLAY,
            displayWidthPx = widthPx,
            displayHeightPx = heightPx,
            totalDisplays = displaysCount,
            lastLaunchLog = lastLaunchLog,
        )
    }

    fun launchApp(
        activity: Activity?,
        context: Context,
        app: InstalledApp,
        preferredStrategy: LaunchStrategy,
    ): LaunchResult {
        val displayManager = runCatching {
            context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        }.getOrNull()
        val displayId = resolveActiveDisplay(activity, displayManager)?.displayId
            ?: Display.DEFAULT_DISPLAY

        val orderedAttempts: List<LaunchStrategy> = when (preferredStrategy) {
            LaunchStrategy.AUTO_SMART -> listOf(
                LaunchStrategy.AUTO_SMART,
                LaunchStrategy.LAUNCHER_APPS_API,
                LaunchStrategy.COLOROS_DIRECT,
            )
            LaunchStrategy.COLOROS_DIRECT -> listOf(
                LaunchStrategy.COLOROS_DIRECT,
                LaunchStrategy.LAUNCHER_APPS_API,
                LaunchStrategy.AUTO_SMART,
            )
            LaunchStrategy.LAUNCHER_APPS_API -> listOf(
                LaunchStrategy.LAUNCHER_APPS_API,
                LaunchStrategy.COLOROS_DIRECT,
                LaunchStrategy.AUTO_SMART,
            )
        }

        var lastError = "Tidak dapat memulai aktivitas aplikasi"

        for (attempt in orderedAttempts) {
            val result = when (attempt) {
                LaunchStrategy.AUTO_SMART -> tryTargetDisplayLaunch(activity, context, app, displayId)
                LaunchStrategy.LAUNCHER_APPS_API -> tryLauncherAppsLaunch(context, app, displayId)
                LaunchStrategy.COLOROS_DIRECT -> tryDirectIntentLaunch(activity, context, app)
            }
            if (result.isSuccess) {
                return LaunchResult.Success(
                    appLabel = app.label,
                    strategyUsed = attempt.title,
                    displayId = displayId,
                )
            } else {
                lastError = result.exceptionOrNull()?.let { e ->
                    "${e.javaClass.simpleName}: ${e.message ?: "dibatasi sistem"}"
                } ?: lastError
            }
        }

        // Final ultra-safe fallback using PackageManager.getLaunchIntentForPackage
        val finalAttempt = runCatching {
            val fallbackIntent = context.packageManager.getLaunchIntentForPackage(app.packageName)
                ?: throw IllegalStateException("Intent peluncur tidak tersedia")
            fallbackIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            (activity ?: context).startActivity(fallbackIntent)
        }
        return if (finalAttempt.isSuccess) {
            LaunchResult.Success(
                appLabel = app.label,
                strategyUsed = "Fallback PackageManager",
                displayId = displayId,
            )
        } else {
            LaunchResult.Failure(
                appLabel = app.label,
                reason = lastError,
            )
        }
    }

    fun openSystemAppInfo(activity: Activity?, context: Context, packageName: String): Boolean {
        return runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            (activity ?: context).startActivity(intent)
            true
        }.getOrDefault(false)
    }

    private fun tryTargetDisplayLaunch(
        activity: Activity?,
        context: Context,
        app: InstalledApp,
        displayId: Int,
    ): Result<Unit> = runCatching {
        val intent = buildComponentIntent(context, app)
        val optionsBundle = buildDisplayOptionsBundle(displayId, forceDisplayId = true)
        val launchContext = activity ?: context
        if (optionsBundle != null) {
            launchContext.startActivity(intent, optionsBundle)
        } else {
            launchContext.startActivity(intent)
        }
    }

    private fun tryLauncherAppsLaunch(
        context: Context,
        app: InstalledApp,
        displayId: Int,
    ): Result<Unit> = runCatching {
        val launcherApps = context.getSystemService(Context.LAUNCHER_APPS_SERVICE) as? LauncherApps
            ?: throw IllegalStateException("LauncherApps service tidak tersedia")
        val component = resolveComponentName(context, app)
            ?: throw IllegalStateException("Komponen aktivitas tidak ditemukan")
        val optionsBundle = buildDisplayOptionsBundle(displayId, forceDisplayId = displayId != Display.DEFAULT_DISPLAY)
        launcherApps.startMainActivity(
            component,
            Process.myUserHandle(),
            Rect(),
            optionsBundle,
        )
    }

    private fun tryDirectIntentLaunch(
        activity: Activity?,
        context: Context,
        app: InstalledApp,
    ): Result<Unit> = runCatching {
        val intent = buildComponentIntent(context, app)
        val launchContext = activity ?: context
        launchContext.startActivity(intent)
    }

    private fun buildComponentIntent(context: Context, app: InstalledApp): Intent {
        val component = resolveComponentName(context, app)
        return if (component != null) {
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_LAUNCHER)
                setComponent(component)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
            }
        } else {
            (context.packageManager.getLaunchIntentForPackage(app.packageName)
                ?: throw IllegalStateException("Aplikasi tidak memiliki aktivitas peluncur"))
                .apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
                }
        }
    }

    private fun resolveComponentName(context: Context, app: InstalledApp): ComponentName? {
        if (app.activityName.isNotBlank()) {
            return ComponentName(app.packageName, app.activityName)
        }
        return context.packageManager.getLaunchIntentForPackage(app.packageName)?.component
    }

    private fun buildDisplayOptionsBundle(displayId: Int, forceDisplayId: Boolean): Bundle? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return null
        return runCatching {
            val options = ActivityOptions.makeBasic()
            if (forceDisplayId && displayId >= 0) {
                options.setLaunchDisplayId(displayId)
            }
            options.toBundle()
        }.getOrNull()
    }

    private fun resolveActiveDisplay(
        activity: Activity?,
        displayManager: DisplayManager?,
    ): Display? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            runCatching { activity?.display }.getOrNull()?.let { return it }
        }
        return runCatching { displayManager?.getDisplay(Display.DEFAULT_DISPLAY) }.getOrNull()
    }
}
