package com.example

import android.content.Context
import android.content.res.Configuration
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.PeluncurApp
import com.example.viewmodel.LauncherViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: LauncherViewModel by viewModels()

    private var displayManager: DisplayManager? = null
    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) {
            viewModel.refreshDisplayDiagnostics(this@MainActivity)
        }

        override fun onDisplayRemoved(displayId: Int) {
            viewModel.refreshDisplayDiagnostics(this@MainActivity)
        }

        override fun onDisplayChanged(displayId: Int) {
            viewModel.refreshDisplayDiagnostics(this@MainActivity)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
            navigationBarStyle = SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT,
            ),
        )

        viewModel.refreshDisplayDiagnostics(this)

        displayManager = runCatching {
            getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
        }.getOrNull()
        runCatching {
            displayManager?.registerDisplayListener(
                displayListener,
                Handler(Looper.getMainLooper()),
            )
        }

        setContent {
            PeluncurApp(
                activity = this,
                viewModel = viewModel,
            )
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDisplayDiagnostics(this)
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Smoothly refresh display metrics when folding/unfolding the OPPO Find N3 Flip without restarting
        viewModel.refreshDisplayDiagnostics(this)
    }

    override fun onDestroy() {
        runCatching { displayManager?.unregisterDisplayListener(displayListener) }
        super.onDestroy()
    }
}
