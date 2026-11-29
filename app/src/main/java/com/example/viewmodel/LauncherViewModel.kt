package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.content.pm.LauncherApps
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.CoverAppLauncher
import com.example.data.PreferencesRepository
import com.example.model.DisplayDiagnostics
import com.example.model.IconShapeStyle
import com.example.model.IconSizeOption
import com.example.model.InstalledApp
import com.example.model.LaunchResult
import com.example.model.LaunchStrategy
import com.example.model.LauncherFilter
import com.example.model.LauncherPreferences
import com.example.model.MainTab
import com.example.model.ThemePreference
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LauncherUiState(
    val isLoading: Boolean = true,
    val allApps: List<InstalledApp> = emptyList(),
    val preferences: LauncherPreferences = LauncherPreferences(),
    val searchQuery: String = "",
    val manageSearchQuery: String = "",
    val activeFilter: LauncherFilter = LauncherFilter.ALL,
    val selectedTab: MainTab = MainTab.LAUNCHER,
    val isCoverPreviewMode: Boolean = false,
    val showHiddenInManage: Boolean = false,
    val selectedAppForSheet: InstalledApp? = null,
    val diagnostics: DisplayDiagnostics = DisplayDiagnostics(),
    val statusBannerMessage: String? = null,
) {
    val pinnedApps: List<InstalledApp>
        get() {
            val map = allApps.associateBy { it.packageName }
            return preferences.pinnedPackages.mapNotNull { map[it] }
        }

    val recentApps: List<InstalledApp>
        get() {
            val map = allApps.associateBy { it.packageName }
            return preferences.recentPackages
                .filterNot { preferences.hiddenPackages.contains(it) }
                .mapNotNull { map[it] }
        }

    val hiddenApps: List<InstalledApp>
        get() = allApps.filter { preferences.hiddenPackages.contains(it.packageName) }

    val visibleAppsInLauncher: List<InstalledApp>
        get() {
            val query = searchQuery.trim()
            val base = allApps.filterNot { preferences.hiddenPackages.contains(it.packageName) }
            val filteredByTab = when (activeFilter) {
                LauncherFilter.ALL -> base
                LauncherFilter.PINNED -> pinnedApps
                LauncherFilter.RECENT -> recentApps
            }
            return if (query.isEmpty()) {
                filteredByTab
            } else {
                filteredByTab.filter {
                    it.label.contains(query, ignoreCase = true) ||
                        it.packageName.contains(query, ignoreCase = true)
                }
            }
        }

    val unpinnedVisibleAppsInLauncher: List<InstalledApp>
        get() {
            val pinnedSet = preferences.pinnedPackages.toSet()
            return visibleAppsInLauncher.filterNot { pinnedSet.contains(it.packageName) }
        }
}

class LauncherViewModel(application: Application) : AndroidViewModel(application) {

    private val appRepository = AppRepository(application.applicationContext)
    private val prefsRepository = PreferencesRepository(application.applicationContext)

    private val installedAppsFlow = MutableStateFlow<List<InstalledApp>>(emptyList())
    private val isLoadingFlow = MutableStateFlow(true)
    private val searchQueryFlow = MutableStateFlow("")
    private val manageSearchQueryFlow = MutableStateFlow("")
    private val activeFilterFlow = MutableStateFlow(LauncherFilter.ALL)
    private val selectedTabFlow = MutableStateFlow(MainTab.LAUNCHER)
    private val coverPreviewFlow = MutableStateFlow(false)
    private val showHiddenFlow = MutableStateFlow(false)
    private val selectedAppForSheetFlow = MutableStateFlow<InstalledApp?>(null)
    private val diagnosticsFlow = MutableStateFlow(
        CoverAppLauncher.collectDiagnostics(
            activity = null,
            context = application.applicationContext,
            lastLaunchLog = "Siap meluncurkan aplikasi (Android 17 / ColorOS 17 Ready)",
        )
    )
    private val statusBannerFlow = MutableStateFlow<String?>(null)

    private var packageObserver: LauncherApps.Callback? = null

    private data class NavigationAndFilterState(
        val searchQuery: String,
        val manageSearchQuery: String,
        val activeFilter: LauncherFilter,
        val selectedTab: MainTab,
        val isCoverPreviewMode: Boolean,
        val showHiddenInManage: Boolean,
    )

    private val navFilterFlow = combine(
        searchQueryFlow,
        manageSearchQueryFlow,
        activeFilterFlow,
        selectedTabFlow,
        coverPreviewFlow,
    ) { search, manageSearch, filter, tab, preview ->
        NavigationAndFilterState(
            searchQuery = search,
            manageSearchQuery = manageSearch,
            activeFilter = filter,
            selectedTab = tab,
            isCoverPreviewMode = preview,
            showHiddenInManage = showHiddenFlow.value,
        )
    }.combine(showHiddenFlow) { navState, showHidden ->
        navState.copy(showHiddenInManage = showHidden)
    }

    val uiState: StateFlow<LauncherUiState> = combine(
        isLoadingFlow,
        installedAppsFlow,
        prefsRepository.preferencesFlow,
        navFilterFlow,
        combine(selectedAppForSheetFlow, diagnosticsFlow, statusBannerFlow) { sheet, diag, banner ->
            Triple(sheet, diag, banner)
        },
    ) { isLoading, apps, prefs, nav, overlay ->
        LauncherUiState(
            isLoading = isLoading,
            allApps = apps,
            preferences = prefs,
            searchQuery = nav.searchQuery,
            manageSearchQuery = nav.manageSearchQuery,
            activeFilter = nav.activeFilter,
            selectedTab = nav.selectedTab,
            isCoverPreviewMode = nav.isCoverPreviewMode,
            showHiddenInManage = nav.showHiddenInManage,
            selectedAppForSheet = overlay.first,
            diagnostics = overlay.second,
            statusBannerMessage = overlay.third,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = LauncherUiState(),
    )

    init {
        refreshApps()
        packageObserver = appRepository.registerPackageChangeObserver {
            refreshApps()
        }
    }

    override fun onCleared() {
        super.onCleared()
        appRepository.unregisterPackageChangeObserver(packageObserver)
    }

    fun refreshApps() {
        viewModelScope.launch {
            isLoadingFlow.value = true
            val apps = appRepository.loadInstalledApps()
            installedAppsFlow.value = apps
            isLoadingFlow.value = false
        }
    }

    suspend fun loadIcon(app: InstalledApp): ImageBitmap? = appRepository.loadAppIcon(app)

    fun refreshDisplayDiagnostics(activity: Activity?) {
        val currentLog = diagnosticsFlow.value.lastLaunchLog
        diagnosticsFlow.value = CoverAppLauncher.collectDiagnostics(
            activity = activity,
            context = getApplication<Application>().applicationContext,
            lastLaunchLog = currentLog,
        )
    }

    fun launchApp(activity: Activity?, app: InstalledApp) {
        val strategy = uiState.value.preferences.launchStrategy
        val result = CoverAppLauncher.launchApp(
            activity = activity,
            context = getApplication<Application>().applicationContext,
            app = app,
            preferredStrategy = strategy,
        )

        when (result) {
            is LaunchResult.Success -> {
                val logMsg = "Sukses: ${result.appLabel} via ${result.strategyUsed} (Display #${result.displayId})"
                diagnosticsFlow.value = CoverAppLauncher.collectDiagnostics(
                    activity = activity,
                    context = getApplication<Application>().applicationContext,
                    lastLaunchLog = logMsg,
                )
                viewModelScope.launch {
                    prefsRepository.recordRecentLaunch(app.packageName)
                }
            }
            is LaunchResult.Failure -> {
                val logMsg = "Gagal membuka ${result.appLabel}: ${result.reason}"
                diagnosticsFlow.value = CoverAppLauncher.collectDiagnostics(
                    activity = activity,
                    context = getApplication<Application>().applicationContext,
                    lastLaunchLog = logMsg,
                )
                statusBannerFlow.value = "Tidak dapat membuka ${result.appLabel}. Coba ganti Metode Peluncuran di Pengaturan."
            }
        }
    }

    fun openAppInfo(activity: Activity?, app: InstalledApp) {
        val opened = CoverAppLauncher.openSystemAppInfo(
            activity = activity,
            context = getApplication<Application>().applicationContext,
            packageName = app.packageName,
        )
        if (!opened) {
            statusBannerFlow.value = "Info sistem untuk ${app.label} tidak tersedia di mode ini."
        }
    }

    fun selectTab(tab: MainTab) {
        selectedTabFlow.value = tab
    }

    fun updateSearchQuery(query: String) {
        searchQueryFlow.value = query
    }

    fun updateManageSearchQuery(query: String) {
        manageSearchQueryFlow.value = query
    }

    fun selectFilter(filter: LauncherFilter) {
        activeFilterFlow.value = filter
    }

    fun toggleCoverPreviewMode() {
        coverPreviewFlow.value = !coverPreviewFlow.value
    }

    fun setCoverPreviewMode(enabled: Boolean) {
        coverPreviewFlow.value = enabled
    }

    fun toggleShowHiddenInManage() {
        showHiddenFlow.value = !showHiddenFlow.value
    }

    fun openAppActionSheet(app: InstalledApp?) {
        selectedAppForSheetFlow.value = app
    }

    fun dismissStatusBanner() {
        statusBannerFlow.value = null
    }

    fun togglePin(packageName: String) {
        viewModelScope.launch { prefsRepository.togglePin(packageName) }
    }

    fun movePinned(packageName: String, direction: Int) {
        viewModelScope.launch { prefsRepository.movePinned(packageName, direction) }
    }

    fun toggleHidden(packageName: String) {
        viewModelScope.launch { prefsRepository.toggleHidden(packageName) }
    }

    fun clearRecents() {
        viewModelScope.launch { prefsRepository.clearRecents() }
    }

    fun setCoverGridColumns(columns: Int) {
        viewModelScope.launch { prefsRepository.setCoverGridColumns(columns) }
    }

    fun setMainGridColumns(columns: Int) {
        viewModelScope.launch { prefsRepository.setMainGridColumns(columns) }
    }

    fun setIconSize(size: IconSizeOption) {
        viewModelScope.launch { prefsRepository.setIconSize(size) }
    }

    fun setIconShape(shape: IconShapeStyle) {
        viewModelScope.launch { prefsRepository.setIconShape(shape) }
    }

    fun setShowAppLabels(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowAppLabels(show) }
    }

    fun setShowRecentStrip(show: Boolean) {
        viewModelScope.launch { prefsRepository.setShowRecentStrip(show) }
    }

    fun setOnlyShowPinnedOnCover(onlyPinned: Boolean) {
        viewModelScope.launch { prefsRepository.setOnlyShowPinnedOnCover(onlyPinned) }
    }

    fun setLaunchStrategy(strategy: LaunchStrategy) {
        viewModelScope.launch { prefsRepository.setLaunchStrategy(strategy) }
    }

    fun setThemePreference(theme: ThemePreference) {
        viewModelScope.launch { prefsRepository.setThemePreference(theme) }
    }
}
