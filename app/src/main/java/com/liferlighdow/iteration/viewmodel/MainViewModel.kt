package com.liferlighdow.iteration.viewmodel

import android.app.Application
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.content.pm.LauncherApps
import android.os.Build
import android.os.UserHandle
import android.os.UserManager
import android.util.LruCache
import androidx.compose.material3.ColorScheme
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.liferlighdow.iteration.utils.LocaleHelper
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.liferlighdow.iteration.utils.ActionMode
import com.liferlighdow.iteration.utils.GestureAction
import com.liferlighdow.iteration.utils.IconPackManager
import com.liferlighdow.iteration.utils.IconProcessor
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.utils.IconStyle
import com.liferlighdow.iteration.utils.WallpaperProcessor
import com.liferlighdow.iteration.data.*
import com.liferlighdow.iteration.ui.*
import com.liferlighdow.iteration.utils.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import org.json.JSONObject
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application), SharedPreferences.OnSharedPreferenceChangeListener {
    internal val repository = AppRepository(application)
    internal val weatherRepository = WeatherRepository(application)
    internal val currencyRepository = CurrencyRepository(application)
    val prefs = application.getSharedPreferences("launcher_prefs", Context.MODE_PRIVATE)
    val iconProcessor = IconProcessor(application)
    val iconPackManager = IconPackManager(application)
    val wallpaperProcessor = WallpaperProcessor(application)
    internal val updateManager = UpdateManager(application)
    internal val wallpaperFile = File(application.filesDir, "launcher_wallpaper.png")

    internal val _blurredWallpaper = MutableStateFlow<ImageBitmap?>(null)
    val blurredWallpaper = _blurredWallpaper.asStateFlow()

    internal val _rawWallpaper = MutableStateFlow<ImageBitmap?>(null)
    val rawWallpaper = _rawWallpaper.asStateFlow()

    internal val _activeWallpaperMediaType = MutableStateFlow(prefs.getString("active_wallpaper_media_type", "IMAGE") ?: "IMAGE")
    val activeWallpaperMediaType = _activeWallpaperMediaType.asStateFlow()

    internal val _activeWallpaperMediaPath = MutableStateFlow<String?>(prefs.getString("active_wallpaper_media_path", null)?.ifEmpty { null })
    val activeWallpaperMediaPath = _activeWallpaperMediaPath.asStateFlow()

    internal val _seedColor = MutableStateFlow<Int?>(null)
    val seedColor = _seedColor.asStateFlow()

    internal val _isLightWallpaper = MutableStateFlow(false)
    val isLightWallpaper = _isLightWallpaper.asStateFlow()

    // 用於強制更新 UI 的訊號
    internal val _wallpaperUpdateSignal = MutableStateFlow(0L)
    val wallpaperUpdateSignal = _wallpaperUpdateSignal.asStateFlow()

    internal val _iconUpdateSignal = MutableStateFlow(0L)
    val iconUpdateSignal = _iconUpdateSignal.asStateFlow()

    internal val _widgetUpdateSignal = MutableStateFlow(0L)
    val widgetUpdateSignal = _widgetUpdateSignal.asStateFlow()

    internal val _pages = MutableStateFlow<List<List<AppModel>>>(emptyList())
    val pages: StateFlow<List<List<AppModel>>> = _pages

    internal val _allApps = MutableStateFlow<List<AppModel>>(emptyList())
    val allApps: StateFlow<List<AppModel>> = _allApps

    internal val _dockItems = MutableStateFlow<List<AppModel>>(emptyList())
    val dockItems = _dockItems.asStateFlow()

    internal val _dockPackageNames = MutableStateFlow(listOf<String>())
    val dockPackageNames = _dockPackageNames.asStateFlow()

    internal val _minusOneWidgets = MutableStateFlow<List<WidgetModel>>(emptyList())
    val minusOneWidgets: StateFlow<List<WidgetModel>> = _minusOneWidgets.asStateFlow()

    internal val _isEditMode = MutableStateFlow(false)
    val isEditMode = _isEditMode.asStateFlow()

    internal val _isThemedIconsEnabled = MutableStateFlow(prefs.getBoolean("themed_icons", false) || (try { IconStyle.valueOf(prefs.getString("icon_style", "STANDARD") ?: "STANDARD") == IconStyle.THEMED } catch (_: Exception) { false }))
    val isThemedIconsEnabled = _isThemedIconsEnabled.asStateFlow()

    internal val _isLegacyIconUniformEnabled = MutableStateFlow(prefs.getBoolean("legacy_icon_uniform", false))
    val isLegacyIconUniformEnabled = _isLegacyIconUniformEnabled.asStateFlow()

    internal val _isLiquidGlassEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_enabled", false))
    val isLiquidGlassEnabled = _isLiquidGlassEnabled.asStateFlow()

    internal val _isProvisionedBlurEnabled =
        MutableStateFlow(prefs.getBoolean("provisioned_blur_enabled", true))
    val isProvisionedBlurEnabled = _isProvisionedBlurEnabled.asStateFlow()

    internal val _isProvisionedBlurDockEnabled =
        MutableStateFlow(prefs.getBoolean("provisioned_blur_dock", true))
    val isProvisionedBlurDockEnabled = _isProvisionedBlurDockEnabled.asStateFlow()

    internal val _isProvisionedBlurFolderEnabled =
        MutableStateFlow(prefs.getBoolean("provisioned_blur_folder", true))
    val isProvisionedBlurFolderEnabled = _isProvisionedBlurFolderEnabled.asStateFlow()

    internal val _isProvisionedBlurSearchEnabled =
        MutableStateFlow(prefs.getBoolean("provisioned_blur_search", true))
    val isProvisionedBlurSearchEnabled = _isProvisionedBlurSearchEnabled.asStateFlow()

    internal val _isProvisionedBlurWidgetsEnabled =
        MutableStateFlow(prefs.getBoolean("provisioned_blur_widgets", true))
    val isProvisionedBlurWidgetsEnabled = _isProvisionedBlurWidgetsEnabled.asStateFlow()

    internal val _isProvisionedBlurButtonEnabled =
        MutableStateFlow(prefs.getBoolean("provisioned_blur_button", true))
    val isProvisionedBlurButtonEnabled = _isProvisionedBlurButtonEnabled.asStateFlow()

    internal val _isProvisionedBlurAppIconEnabled =
        MutableStateFlow(prefs.getBoolean("provisioned_blur_app_icon", true))
    val isProvisionedBlurAppIconEnabled = _isProvisionedBlurAppIconEnabled.asStateFlow()

    internal val _isLiquidGlassDockEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_dock", false))
    val isLiquidGlassDockEnabled = _isLiquidGlassDockEnabled.asStateFlow()

    internal val _isLiquidGlassHomeFolderEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_home_folder", false))
    val isLiquidGlassHomeFolderEnabled = _isLiquidGlassHomeFolderEnabled.asStateFlow()

    internal val _isLiquidGlassAppLibraryFolderEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_app_library_folder", false))
    val isLiquidGlassAppLibraryFolderEnabled = _isLiquidGlassAppLibraryFolderEnabled.asStateFlow()

    internal val _isLiquidGlassGlobalSearchEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_global_search", false))
    val isLiquidGlassGlobalSearchEnabled = _isLiquidGlassGlobalSearchEnabled.asStateFlow()

    internal val _isLiquidGlassAppLibrarySearchEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_app_library_search", false))
    val isLiquidGlassAppLibrarySearchEnabled = _isLiquidGlassAppLibrarySearchEnabled.asStateFlow()

    internal val _isLiquidGlassWidgetsEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_widgets", false))
    val isLiquidGlassWidgetsEnabled = _isLiquidGlassWidgetsEnabled.asStateFlow()

    internal val _isLiquidGlassMinusOneWidgetEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_minus_one_widget", false))
    val isLiquidGlassMinusOneWidgetEnabled = _isLiquidGlassMinusOneWidgetEnabled.asStateFlow()

    internal val _isLiquidGlassMinusOneSearchEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_minus_one_search", false))
    val isLiquidGlassMinusOneSearchEnabled = _isLiquidGlassMinusOneSearchEnabled.asStateFlow()

    internal val _isLiquidGlassMinusOneButtonEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_minus_one_button", false))
    val isLiquidGlassMinusOneButtonEnabled = _isLiquidGlassMinusOneButtonEnabled.asStateFlow()

    internal val _isNetworkAccessEnabled =
        MutableStateFlow(prefs.getBoolean("network_access_enabled", true))
    val isNetworkAccessEnabled = _isNetworkAccessEnabled.asStateFlow()

    internal val _isSystemNetworkEnabled = MutableStateFlow(true)
    val isSystemNetworkEnabled = _isSystemNetworkEnabled.asStateFlow()

    val exchangeRates = currencyRepository.exchangeRates
    val weatherInfo = weatherRepository.weatherInfo
    val weatherError = weatherRepository.weatherError
    val weatherProvider = weatherRepository.weatherProvider

    internal val _autoAddAppsToHome = MutableStateFlow(prefs.getBoolean("auto_add_apps_to_home", true))
    val autoAddAppsToHome = _autoAddAppsToHome.asStateFlow()

    internal val _isOnboardingCompleted = MutableStateFlow(
        if (prefs.contains("is_onboarding_completed")) {
            prefs.getBoolean("is_onboarding_completed", false)
        } else {
            prefs.all.isNotEmpty()
        }
    )
    val isOnboardingCompleted = _isOnboardingCompleted.asStateFlow()

    internal val _hasShownDesktopLongPressTip = MutableStateFlow(prefs.getBoolean("has_shown_desktop_long_press_tip", false))
    val hasShownDesktopLongPressTip = _hasShownDesktopLongPressTip.asStateFlow()

    fun markDesktopLongPressTipShown() {
        _hasShownDesktopLongPressTip.value = true
        prefs.edit().putBoolean("has_shown_desktop_long_press_tip", true).apply()
    }

    internal val _themeMode = MutableStateFlow(
        try {
            ThemeMode.valueOf(prefs.getString("theme_mode", "FOLLOW_SYSTEM") ?: "FOLLOW_SYSTEM")
        } catch (e: Exception) {
            ThemeMode.FOLLOW_SYSTEM
        }
    )
    val themeMode = _themeMode.asStateFlow()

    internal val _isAmoledBlack = MutableStateFlow(prefs.getBoolean("amoled_black", false))
    val isAmoledBlack = _isAmoledBlack.asStateFlow()

    internal val _isMaterialYouEnabled = MutableStateFlow(prefs.getBoolean("material_you_enabled", true))
    val isMaterialYouEnabled = _isMaterialYouEnabled.asStateFlow()

    internal val _showStatusBar = MutableStateFlow(prefs.getBoolean("show_status_bar", true))
    val showStatusBar = _showStatusBar.asStateFlow()

    internal val _showNavigationBar = MutableStateFlow(prefs.getBoolean("show_navigation_bar", true))
    val showNavigationBar = _showNavigationBar.asStateFlow()

    internal val _iconCacheSize = MutableStateFlow(prefs.getInt("icon_cache_size", 250))
    val iconCacheSize = _iconCacheSize.asStateFlow()

    internal val _iconSizePx = MutableStateFlow(prefs.getInt("icon_size_px", -1)) // -1 means use default based on density
    val iconSizePx = _iconSizePx.asStateFlow()

    internal val _iconScale = MutableStateFlow(prefs.getFloat("icon_scale", 1.0f))
    val iconScale = _iconScale.asStateFlow()

    internal val _pagerSnapThreshold = MutableStateFlow(prefs.getFloat("pager_snap_threshold", 0.4f))
    val pagerSnapThreshold = _pagerSnapThreshold.asStateFlow()

    internal val _pagerDampingRatio = MutableStateFlow(prefs.getFloat("pager_damping_ratio", 1.0f))
    val pagerDampingRatio = _pagerDampingRatio.asStateFlow()

    internal val _showMinusOnePage = MutableStateFlow(prefs.getBoolean("show_minus_one", true))
    val showMinusOnePage = _showMinusOnePage.asStateFlow()

    internal val _updateCheckInterval = MutableStateFlow(prefs.getInt("update_check_interval", 0))
    val updateCheckInterval = _updateCheckInterval.asStateFlow()

    internal val _newVersionAvailable = MutableStateFlow(prefs.getString("new_version_available", null))
    val newVersionAvailable = _newVersionAvailable.asStateFlow()

    internal val _newVersionDownloadUrl = MutableStateFlow(prefs.getString("new_version_download_url", null))
    val newVersionDownloadUrl = _newVersionDownloadUrl.asStateFlow()

    internal val _appLanguage = MutableStateFlow(prefs.getString("app_language", "") ?: "")
    val appLanguage = _appLanguage.asStateFlow()

    internal val _isDesktopLocked = MutableStateFlow(prefs.getBoolean("is_desktop_locked", false))
    val isDesktopLocked = _isDesktopLocked.asStateFlow()

    internal val _blankSpaceLongPressMode = MutableStateFlow(
        try {
            BlankSpaceLongPressMode.valueOf(prefs.getString("blank_space_long_press_mode", "IOS_STYLE") ?: "IOS_STYLE")
        } catch (e: Exception) {
            BlankSpaceLongPressMode.IOS_STYLE
        }
    )
    val blankSpaceLongPressMode = _blankSpaceLongPressMode.asStateFlow()

    internal val _isFreeGridEnabled = MutableStateFlow(prefs.getBoolean("is_free_grid_enabled", false))
    val isFreeGridEnabled = _isFreeGridEnabled.asStateFlow()

    internal val _showMinusOneSearch = MutableStateFlow(prefs.getBoolean("show_minus_one_search", true))
    val showMinusOneSearch = _showMinusOneSearch.asStateFlow()

    internal val _password = MutableStateFlow(prefs.getString("password", null))
    val password = _password.asStateFlow()

    var shouldRefreshIconsOnReturn = false

    internal val _isDynamicCalendarEnabled = MutableStateFlow(prefs.getBoolean("dynamic_calendar_enabled", false))
    val isDynamicCalendarEnabled = _isDynamicCalendarEnabled.asStateFlow()

    internal val _isDynamicClockEnabled = MutableStateFlow(prefs.getBoolean("dynamic_clock_enabled", false))
    val isDynamicClockEnabled = _isDynamicClockEnabled.asStateFlow()

    val calendarPackages = setOf(
        "com.google.android.calendar", "com.android.calendar", "com.samsung.android.calendar",
        "com.miui.calendar", "com.huawei.calendar", "com.oppo.calendar", "com.bbk.calendar",
        "com.sonymobile.calendar", "com.htc.calendar", "com.google.android.calendar.AllInOneActivity",
        "org.lineageos.etar","ws.xsoh.etar","com.libremobileos.etar"
    )

    val clockPackages = setOf(
        "com.google.android.deskclock", "com.android.deskclock", "com.sec.android.app.clockpackage",
        "com.miui.clock", "com.huawei.deskclock", "com.coloros.alarmclock", "com.oppo.alarmclock",
        "com.sonyericsson.organizer", "com.sonymobile.email.SETTING", "com.htc.android.worldclock"
    )

    fun isCalendarApp(packageName: String): Boolean {
        return calendarPackages.contains(packageName) || packageName.lowercase().contains("calendar")
    }

    fun isClockApp(packageName: String): Boolean {
        return clockPackages.contains(packageName) || packageName.lowercase().contains("clock")
    }

    internal val _isPrivateSpaceLocked = _allApps.map { apps ->
        apps.any { it.isPrivate && it.isLocked }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, true)
    val isPrivateSpaceLocked = _isPrivateSpaceLocked

    internal val _isNightlyCleanupEnabled = MutableStateFlow(prefs.getBoolean("nightly_cleanup_enabled", false))
    val isNightlyCleanupEnabled = _isNightlyCleanupEnabled.asStateFlow()

    internal val _removingItemIds = MutableStateFlow<Set<String>>(emptySet())
    val removingItemIds = _removingItemIds.asStateFlow()

    /** 標記資源（圖標與桌布）是否已被釋放（用於背景優化） **/
    internal var isResourcesReleased = false

    fun onBackground() {
        // 不在每次進入背景時強制清除快取，避免回到桌面時觸發重新載入
    }

    fun onForeground() {
        refreshWallpaperFromPrefs()
        // 當 App 回到前景時，如果資源已被釋放，則恢復它們
        if (isResourcesReleased) {
            isResourcesReleased = false
            loadApps() // 這會觸發桌布與圖標的重新加載
        }
    }



    internal val _activeContextMenuId = MutableStateFlow<String?>(null)
    val activeContextMenuId = _activeContextMenuId.asStateFlow()

    internal val _pressedItemId = MutableStateFlow<String?>(null)
    val pressedItemId = _pressedItemId.asStateFlow()

    fun setActiveContextMenuId(id: String?) {
        _activeContextMenuId.value = id
    }

    fun setPressedItemId(id: String?) {
        _pressedItemId.value = id
    }

    fun clearFocusState() {
        _activeContextMenuId.value = null
        _pressedItemId.value = null
    }

    internal val _showVNaviInstallDialog = MutableStateFlow(false)
    val showVNaviInstallDialog = _showVNaviInstallDialog.asStateFlow()

    internal val _useVNaviForPwa = MutableStateFlow(prefs.getBoolean("use_vnavi_for_pwa", true))
    val useVNaviForPwa = _useVNaviForPwa.asStateFlow()

    init {
        prefs?.registerOnSharedPreferenceChangeListener(this)

        // 初始桌布與顏色提取
        updateBlurredWallpaper()

        // Initial setup for update check if interval is set
        if (_updateCheckInterval.value > 0) {
            setUpdateCheckInterval(_updateCheckInterval.value)
        }

        // Apply saved language on startup - move to non-blocking scope to avoid IllegalStateException in some contexts
        viewModelScope.launch(Dispatchers.Main) {
            val savedLang = _appLanguage.value
            
            if (savedLang.isNotEmpty()) {
                try {
                    LocaleHelper.setLocale(getApplication(), savedLang)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    internal var currentStyleSuffix = "default"
    internal var themeColorsCache: ColorScheme? = null

    internal val _appCollectionMode = MutableStateFlow<AppCollectionMode>(
        run {
            if (prefs.contains("app_collection_mode")) {
                try {
                    AppCollectionMode.valueOf(prefs.getString("app_collection_mode", "APP_LIBRARY") ?: "APP_LIBRARY")
                } catch (e: Exception) {
                    AppCollectionMode.APP_LIBRARY
                }
            } else {
                if (prefs.getBoolean("show_app_library", true)) AppCollectionMode.APP_LIBRARY else AppCollectionMode.NONE
            }
        }
    )
    val appCollectionMode = _appCollectionMode.asStateFlow()

    internal val _drawerBackgroundAlpha = MutableStateFlow(prefs.getFloat("drawer_background_alpha", 0.25f))
    val drawerBackgroundAlpha = _drawerBackgroundAlpha.asStateFlow()

    internal val _drawerVerticalSpacing = MutableStateFlow(prefs.getFloat("drawer_vertical_spacing", 10f))
    val drawerVerticalSpacing = _drawerVerticalSpacing.asStateFlow()

    internal val _drawerSearchBarPosition = MutableStateFlow<DrawerSearchBarPosition>(
        try {
            DrawerSearchBarPosition.valueOf(prefs.getString("drawer_search_bar_position", "TOP") ?: "TOP")
        } catch (e: Exception) {
            DrawerSearchBarPosition.TOP
        }
    )
    val drawerSearchBarPosition = _drawerSearchBarPosition.asStateFlow()

    internal val _drawerStyle = MutableStateFlow<DrawerStyle>(
        try {
            DrawerStyle.valueOf(prefs.getString("drawer_style", "VERTICAL_SCROLL") ?: "VERTICAL_SCROLL")
        } catch (e: Exception) {
            DrawerStyle.VERTICAL_SCROLL
        }
    )
    val drawerStyle = _drawerStyle.asStateFlow()

    internal val _smartLibrarySorting = MutableStateFlow(prefs.getBoolean("smart_library_sorting", false))
    val smartLibrarySorting = _smartLibrarySorting.asStateFlow()

    internal val _appLaunchCounts = MutableStateFlow<Map<String, Int>>(
        run {
            val jsonStr = prefs.getString("app_launch_counts_json", null)
            if (jsonStr != null) {
                try {
                    val json = JSONObject(jsonStr)
                    val map = mutableMapOf<String, Int>()
                    json.keys().forEach { k -> map[k] = json.getInt(k) }
                    map
                } catch (e: Exception) {
                    emptyMap()
                }
            } else {
                emptyMap()
            }
        }
    )
    val appLaunchCounts = _appLaunchCounts.asStateFlow()

    internal val _showAppLibrary = MutableStateFlow(_appCollectionMode.value == AppCollectionMode.APP_LIBRARY)
    val showAppLibrary = _showAppLibrary.asStateFlow()

    internal val _liquidGlassBlur = MutableStateFlow(prefs.getFloat("liquid_glass_blur", 0f))
    val liquidGlassBlur = _liquidGlassBlur.asStateFlow()

    internal val _liquidGlassRefractionHeight =
        MutableStateFlow(prefs.getFloat("liquid_glass_refraction_height", 24f))
    val liquidGlassRefractionHeight = _liquidGlassRefractionHeight.asStateFlow()

    internal val _liquidGlassRefractionAmount =
        MutableStateFlow(prefs.getFloat("liquid_glass_refraction_amount", 48f))
    val liquidGlassRefractionAmount = _liquidGlassRefractionAmount.asStateFlow()

    internal val _liquidGlassChromaticAberration =
        MutableStateFlow(prefs.getBoolean("liquid_glass_chromatic_aberration", false))
    val liquidGlassChromaticAberration = _liquidGlassChromaticAberration.asStateFlow()

    internal val _liquidGlassColorAdjustmentEnabled =
        MutableStateFlow(prefs.getBoolean("liquid_glass_color_adjustment_enabled", false))
    val liquidGlassColorAdjustmentEnabled = _liquidGlassColorAdjustmentEnabled.asStateFlow()

    internal val _liquidGlassHue = MutableStateFlow(prefs.getFloat("liquid_glass_hue", 0f))
    val liquidGlassHue = _liquidGlassHue.asStateFlow()

    internal val _liquidGlassSaturation = MutableStateFlow(prefs.getFloat("liquid_glass_saturation", 1f))
    val liquidGlassSaturation = _liquidGlassSaturation.asStateFlow()

    internal val _liquidGlassBrightness = MutableStateFlow(prefs.getFloat("liquid_glass_brightness", 1f))
    val liquidGlassBrightness = _liquidGlassBrightness.asStateFlow()

    internal val _liquidGlassAlpha = MutableStateFlow(prefs.getFloat("liquid_glass_alpha", 0.3f))
    val liquidGlassAlpha = _liquidGlassAlpha.asStateFlow()

    internal val _liquidGlassComponentConfigs = MutableStateFlow<Map<String, LiquidGlassColorConfig>>(
        try {
            val saved = prefs.getString("liquid_glass_component_configs", null)
            if (saved != null) Json.decodeFromString(saved) else emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    )
    val liquidGlassComponentConfigs = _liquidGlassComponentConfigs.asStateFlow()

    internal val _homeMenuOptions = MutableStateFlow(
        prefs.getStringSet("home_menu_options", setOf("uninstall", "edit", "shortcuts", "freeze", "hide", "favorite", "app_info"))
            ?: setOf("uninstall", "edit", "shortcuts", "freeze", "hide", "favorite", "app_info")
    )
    val homeMenuOptions = _homeMenuOptions.asStateFlow()

    internal val _desktopMenuOptions = MutableStateFlow(
        prefs.getStringSet("desktop_menu_options", setOf("add_widget", "add_shortcut", "new_folder", "delete_page", "wallpaper", "set_default", "settings"))
            ?: setOf("add_widget", "add_shortcut", "new_folder", "delete_page", "wallpaper", "set_default", "settings")
    )
    val desktopMenuOptions = _desktopMenuOptions.asStateFlow()

    fun setDesktopMenuOptions(options: Set<String>) {
        if (options.isNotEmpty()) {
            _desktopMenuOptions.value = options
            prefs.edit().putStringSet("desktop_menu_options", options).apply()
        }
    }

    internal val _favoritePackages =
        MutableStateFlow(prefs.getStringSet("favorite_packages", emptySet()) ?: emptySet())
    val favoritePackages = _favoritePackages.asStateFlow()

    internal val _customWidgets = MutableStateFlow<List<WidgetModel>>(emptyList())
    val customWidgets = _customWidgets.asStateFlow()

    internal val _pwaApps = MutableStateFlow<List<AppModel>>(emptyList())
    val pwaApps = _pwaApps.asStateFlow()

    internal val _doubleTapAction = MutableStateFlow(
        try {
            GestureAction.valueOf(prefs.getString("double_tap_action", "NONE") ?: "NONE")
        } catch (e: Exception) {
            GestureAction.NONE
        }
    )
    val doubleTapAction = _doubleTapAction.asStateFlow()

    internal val _actionMode = MutableStateFlow(
        try {
            val savedMode = ActionMode.valueOf(prefs.getString("action_mode", "ACCESSIBILITY") ?: "ACCESSIBILITY")
            if (android.os.Build.VERSION.SDK_INT < 24 && savedMode == ActionMode.SHIZUKU) {
                ActionMode.ACCESSIBILITY
            } else if (android.os.Build.VERSION.SDK_INT < 26 && savedMode == ActionMode.DHIZUKU) {
                ActionMode.ACCESSIBILITY
            } else {
                savedMode
            }
        } catch (e: Exception) {
            ActionMode.ACCESSIBILITY
        }
    )
    val actionMode = _actionMode.asStateFlow()

    internal val _swipeUpAction = MutableStateFlow(
        try {
            GestureAction.valueOf(prefs.getString("swipe_up_action", "NONE") ?: "NONE")
        } catch (e: Exception) {
            GestureAction.NONE
        }
    )
    val swipeUpAction = _swipeUpAction.asStateFlow()

    internal val _doubleTapApp = MutableStateFlow(prefs.getString("double_tap_app", "") ?: "")
    val doubleTapApp = _doubleTapApp.asStateFlow()

    internal val _swipeUpApp = MutableStateFlow(prefs.getString("swipe_up_app", "") ?: "")
    val swipeUpApp = _swipeUpApp.asStateFlow()

    internal val _swipeDownAction = MutableStateFlow(
        try {
            GestureAction.valueOf(
                prefs.getString("swipe_down_action", "OPEN_GLOBAL_SEARCH") ?: "OPEN_GLOBAL_SEARCH"
            )
        } catch (e: Exception) {
            GestureAction.OPEN_GLOBAL_SEARCH
        }
    )
    val swipeDownAction = _swipeDownAction.asStateFlow()

    internal val _isSwipeDownSplit = MutableStateFlow(prefs.getBoolean("is_swipe_down_split", false))
    val isSwipeDownSplit = _isSwipeDownSplit.asStateFlow()

    internal val _swipeDownLeftAction = MutableStateFlow(
        try {
            GestureAction.valueOf(prefs.getString("swipe_down_left_action", "NONE") ?: "NONE")
        } catch (e: Exception) {
            GestureAction.NONE
        }
    )
    val swipeDownLeftAction = _swipeDownLeftAction.asStateFlow()

    internal val _swipeDownRightAction = MutableStateFlow(
        try {
            GestureAction.valueOf(prefs.getString("swipe_down_right_action", "NONE") ?: "NONE")
        } catch (e: Exception) {
            GestureAction.NONE
        }
    )
    val swipeDownRightAction = _swipeDownRightAction.asStateFlow()

    internal val _swipeDownLeftApp = MutableStateFlow(prefs.getString("swipe_down_left_app", "") ?: "")
    val swipeDownLeftApp = _swipeDownLeftApp.asStateFlow()

    internal val _swipeDownRightApp = MutableStateFlow(prefs.getString("swipe_down_right_app", "") ?: "")
    val swipeDownRightApp = _swipeDownRightApp.asStateFlow()

    internal val _longPressAction = MutableStateFlow(
        try {
            GestureAction.valueOf(
                prefs.getString("long_press_action", "OPEN_DESKTOP_MENU") ?: "OPEN_DESKTOP_MENU"
            )
        } catch (e: Exception) {
            GestureAction.OPEN_DESKTOP_MENU
        }
    )
    val longPressAction = _longPressAction.asStateFlow()

    internal val _swipeDownApp = MutableStateFlow(prefs.getString("swipe_down_app", "") ?: "")
    val swipeDownApp = _swipeDownApp.asStateFlow()

    internal val _longPressApp = MutableStateFlow(prefs.getString("long_press_app", "") ?: "")
    val longPressApp = _longPressApp.asStateFlow()

    internal val _desktopLongPressTimeout = MutableStateFlow(prefs.getLong("desktop_long_press_timeout", 500L))
    val desktopLongPressTimeout = _desktopLongPressTimeout.asStateFlow()

    internal val _twoFingerSwipeUpAction = MutableStateFlow(
        try {
            GestureAction.valueOf(prefs.getString("two_finger_swipe_up_action", "NONE") ?: "NONE")
        } catch (e: Exception) {
            GestureAction.NONE
        }
    )
    val twoFingerSwipeUpAction = _twoFingerSwipeUpAction.asStateFlow()

    internal val _twoFingerSwipeDownAction = MutableStateFlow(
        try {
            GestureAction.valueOf(
                prefs.getString(
                    "two_finger_swipe_down_action",
                    "OPEN_NOTIFICATIONS"
                ) ?: "OPEN_NOTIFICATIONS"
            )
        } catch (e: Exception) {
            GestureAction.OPEN_NOTIFICATIONS
        }
    )
    val twoFingerSwipeDownAction = _twoFingerSwipeDownAction.asStateFlow()

    internal val _twoFingerSwipeUpApp =
        MutableStateFlow(prefs.getString("two_finger_swipe_up_app", "") ?: "")
    val twoFingerSwipeUpApp = _twoFingerSwipeUpApp.asStateFlow()

    internal val _twoFingerSwipeDownApp =
        MutableStateFlow(prefs.getString("two_finger_swipe_down_app", "") ?: "")
    val twoFingerSwipeDownApp = _twoFingerSwipeDownApp.asStateFlow()

    internal val _iconPackPackage = MutableStateFlow(prefs.getString("icon_pack_package", "") ?: "")
    val iconPackPackage = _iconPackPackage.asStateFlow()

    internal val _iconStyle = MutableStateFlow(
        try {
            val styleStr = prefs.getString("icon_style", "STANDARD") ?: "STANDARD"
            val style = IconStyle.valueOf(styleStr)
            if (style == IconStyle.STANDARD && prefs.getBoolean("themed_icons", false)) {
                IconStyle.THEMED
            } else {
                style
            }
        } catch (e: Exception) {
            if (prefs.getBoolean("themed_icons", false)) IconStyle.THEMED else IconStyle.STANDARD
        }
    )
    val iconStyle = _iconStyle.asStateFlow()

    internal val _customIconBgColor =
        MutableStateFlow(prefs.getInt("custom_icon_bg_color", 0xFF2196F3.toInt()))
    val customIconBgColor = _customIconBgColor.asStateFlow()

    internal val _customIconFgColor =
        MutableStateFlow(prefs.getInt("custom_icon_fg_color", 0xFFFFFFFF.toInt()))
    val customIconFgColor = _customIconFgColor.asStateFlow()

    internal val _customIconUseOriginal =
        MutableStateFlow(prefs.getBoolean("custom_icon_use_original", false))
    val customIconUseOriginal = _customIconUseOriginal.asStateFlow()

    internal val _customIconUseOriginalBg =
        MutableStateFlow(prefs.getBoolean("custom_icon_use_original_bg", false))
    val customIconUseOriginalBg = _customIconUseOriginalBg.asStateFlow()

    internal val _customIconHue =
        MutableStateFlow(prefs.getFloat("custom_icon_hue", 210f))
    val customIconHue = _customIconHue.asStateFlow()

    internal val _customIconSaturation =
        MutableStateFlow(prefs.getFloat("custom_icon_saturation", 0.5f))
    val customIconSaturation = _customIconSaturation.asStateFlow()

    internal val _customIconBrightness =
        MutableStateFlow(prefs.getFloat("custom_icon_brightness", 0.8f))
    val customIconBrightness = _customIconBrightness.asStateFlow()

    internal val _customIconUseDominantColor =
        MutableStateFlow(prefs.getBoolean("custom_icon_use_dominant_color", false))
    val customIconUseDominantColor = _customIconUseDominantColor.asStateFlow()

    internal val _customIconFgHue =
        MutableStateFlow(prefs.getFloat("custom_icon_fg_hue", 0f))
    val customIconFgHue = _customIconFgHue.asStateFlow()

    internal val _customIconFgSaturation =
        MutableStateFlow(prefs.getFloat("custom_icon_fg_saturation", 0f))
    val customIconFgSaturation = _customIconFgSaturation.asStateFlow()

    internal val _customIconFgBrightness =
        MutableStateFlow(prefs.getFloat("custom_icon_fg_brightness", 1f))
    val customIconFgBrightness = _customIconFgBrightness.asStateFlow()

    internal val _customIconUseDominantFgColor =
        MutableStateFlow(prefs.getBoolean("custom_icon_use_dominant_fg_color", false))
    val customIconUseDominantFgColor = _customIconUseDominantFgColor.asStateFlow()

    internal val _customIconPackPackage =
        MutableStateFlow(prefs.getString("custom_icon_pack_package", "") ?: "")
    val customIconPackPackage = _customIconPackPackage.asStateFlow()

    internal val _iconShape = MutableStateFlow(
        try {
            IconShape.valueOf(prefs.getString("icon_shape", "DEFAULT") ?: "DEFAULT")
        } catch (e: Exception) {
            IconShape.DEFAULT
        }
    )
    val iconShape = _iconShape.asStateFlow()

    internal val _iconCornerRadius = MutableStateFlow(
        if (prefs.contains("icon_corner_radius")) {
            prefs.getFloat("icon_corner_radius", 0.25f)
        } else {
            if (_iconShape.value == IconShape.CIRCLE) 0.5f else 0.25f
        }
    )
    val iconCornerRadius = _iconCornerRadius.asStateFlow()

    internal val _desktopRows = MutableStateFlow(prefs.getInt("desktop_rows", 0)) // 0 means auto
    val desktopRows = _desktopRows.asStateFlow()

    internal val _desktopColumns = MutableStateFlow(prefs.getInt("desktop_columns", 4).coerceIn(3, 5))
    val desktopColumns = _desktopColumns.asStateFlow()

    internal val _dockIconCount = MutableStateFlow(prefs.getInt("dock_icon_count", 4).coerceIn(0, 5))
    val dockIconCount = _dockIconCount.asStateFlow()

    internal val _dockIconScale = MutableStateFlow(prefs.getFloat("dock_icon_scale", 1.0f).coerceIn(0.8f, 1.2f))
    val dockIconScale = _dockIconScale.asStateFlow()

    internal val _pageTransition = MutableStateFlow(
        try {
            PageTransition.valueOf(prefs.getString("page_transition", PageTransition.DEFAULT.name) ?: PageTransition.DEFAULT.name)
        } catch (_: Exception) {
            PageTransition.DEFAULT
        }
    )
    val pageTransition = _pageTransition.asStateFlow()

    internal val _hideAppLabel = MutableStateFlow(prefs.getBoolean("hide_app_label", false))
    val hideAppLabel = _hideAppLabel.asStateFlow()

    internal val _dockStyle = MutableStateFlow(
        try {
            DockStyle.valueOf(prefs.getString("dock_style", "MODERN") ?: "MODERN")
        } catch (e: Exception) {
            DockStyle.MODERN
        }
    )
    val dockStyle = _dockStyle.asStateFlow()

    internal val _dockTheme = MutableStateFlow(
        try {
            DockTheme.valueOf(prefs.getString("dock_theme", "FOLLOW_SYSTEM") ?: "FOLLOW_SYSTEM")
        } catch (e: Exception) {
            DockTheme.FOLLOW_SYSTEM
        }
    )
    val dockTheme = _dockTheme.asStateFlow()

    internal val _dockCustomColor = MutableStateFlow(prefs.getInt("dock_custom_color", 0))
    val dockCustomColor = _dockCustomColor.asStateFlow()

    internal val _dockOpacity = MutableStateFlow(prefs.getFloat("dock_opacity", 0.3f))
    val dockOpacity = _dockOpacity.asStateFlow()



    internal val _dockCornerRadius = MutableStateFlow(prefs.getFloat("dock_corner_radius", 42f))
    val dockCornerRadius = _dockCornerRadius.asStateFlow()

    internal val _dockOffset = MutableStateFlow(prefs.getFloat("dock_offset", 0f))
    val dockOffset = _dockOffset.asStateFlow()

    internal val _searchEngineUrl = MutableStateFlow(
        prefs.getString("search_engine_url", "https://www.google.com/search?q=")
            ?: "https://www.google.com/search?q="
    )
    val searchEngineUrl = _searchEngineUrl.asStateFlow()

    internal val _searchKeywordsEnabled = MutableStateFlow(prefs.getBoolean("search_keywords_enabled", true))
    val searchKeywordsEnabled = _searchKeywordsEnabled.asStateFlow()

    internal val _searchCalculatorEnabled = MutableStateFlow(prefs.getBoolean("search_calculator_enabled", true))
    val searchCalculatorEnabled = _searchCalculatorEnabled.asStateFlow()

    internal val _searchUnitConvEnabled = MutableStateFlow(prefs.getBoolean("search_unit_conv_enabled", true))
    val searchUnitConvEnabled = _searchUnitConvEnabled.asStateFlow()

    internal val _searchCurrencyConvEnabled = MutableStateFlow(prefs.getBoolean("search_currency_conv_enabled", true))
    val searchCurrencyConvEnabled = _searchCurrencyConvEnabled.asStateFlow()

    internal val _searchFilesEnabled = MutableStateFlow(prefs.getBoolean("search_files_enabled", true))
    val searchFilesEnabled = _searchFilesEnabled.asStateFlow()

    internal val _searchQuickSettingsEnabled = MutableStateFlow(prefs.getBoolean("search_quick_settings_enabled", true))
    val searchQuickSettingsEnabled = _searchQuickSettingsEnabled.asStateFlow()

    internal val _builtinIconSelectedPackages = MutableStateFlow(
        prefs.getStringSet("builtin_icon_selected_packages", emptySet()) ?: emptySet()
    )
    val builtinIconSelectedPackages = _builtinIconSelectedPackages.asStateFlow()

    internal val _excludedThemedPackages =
        MutableStateFlow(prefs.getStringSet("excluded_themed_packages", emptySet()) ?: emptySet())
    val excludedThemedPackages = _excludedThemedPackages.asStateFlow()

    internal val _libraryShape = MutableStateFlow(
        try {
            IconShape.valueOf(prefs.getString("library_shape", "DEFAULT") ?: "DEFAULT")
        } catch (e: Exception) {
            IconShape.DEFAULT
        }
    )
    val libraryShape = _libraryShape.asStateFlow()

    internal val _libraryCornerRadius = MutableStateFlow(
        if (prefs?.contains("library_corner_radius") == true) {
            prefs?.getFloat("library_corner_radius", 0.15f) ?: 0.15f
        } else {
            if (_libraryShape.value == IconShape.CIRCLE) 0.5f else 0.15f
        }
    )
    val libraryCornerRadius = _libraryCornerRadius.asStateFlow()

    internal val frozenPackages = mutableSetOf<String>()
    internal val hiddenPackages = mutableSetOf<String>()
    internal val restrictedPackages = mutableSetOf<String>()
    internal val customLabels = mutableMapOf<String, String>()
    internal val customCategories = mutableMapOf<String, String>()
    internal val categoryRenames = mutableMapOf<String, String>()
    internal val _userCategories = MutableStateFlow<List<String>>(emptyList())
    val userCategories: StateFlow<List<String>> = _userCategories.asStateFlow()

    // --- 新增：響應式 UI 狀態 ---
    internal val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    internal val _isLibrarySearchFocused = MutableStateFlow(false)
    val isLibrarySearchFocused = _isLibrarySearchFocused.asStateFlow()

    internal val _isApplyingWallpaper = MutableStateFlow(false)
    val isApplyingWallpaper = _isApplyingWallpaper.asStateFlow()

    internal val _wallpaperPresets = MutableStateFlow<List<WallpaperPreset>>(emptyList())
    val wallpaperPresets = _wallpaperPresets.asStateFlow()

    internal val _currentWallpaperPresetName = MutableStateFlow(prefs.getString("current_wallpaper_preset", "") ?: "")
    val currentWallpaperPresetName = _currentWallpaperPresetName.asStateFlow()

    internal val _emojiWallpaperText = MutableStateFlow(prefs.getString("emoji_wallpaper_text", "") ?: "")
    val emojiWallpaperText = _emojiWallpaperText.asStateFlow()

    internal val _emojiPatternStyle = MutableStateFlow(
        try {
            EmojiPatternStyle.valueOf(prefs.getString("emoji_pattern_style", "MEDIUM_GRID") ?: "MEDIUM_GRID")
        } catch (e: Exception) {
            EmojiPatternStyle.MEDIUM_GRID
        }
    )
    val emojiPatternStyle = _emojiPatternStyle.asStateFlow()

    internal val _customWallpaperColor = MutableStateFlow(prefs.getInt("custom_wallpaper_color", 0))
    val customWallpaperColor = _customWallpaperColor.asStateFlow()

    internal val _wallpaperColorOverlay = MutableStateFlow(prefs.getInt("wallpaper_color_overlay", 0))
    val wallpaperColorOverlay = _wallpaperColorOverlay.asStateFlow()

    fun setWallpaperColorOverlay(color: Int) {
        _wallpaperColorOverlay.value = color
        prefs.edit().putInt("wallpaper_color_overlay", color).apply()
    }

    internal val _favoriteWallpaperColors = MutableStateFlow(
        prefs.getString("favorite_wallpaper_colors", "")?.split(",")?.filter { it.isNotEmpty() }?.map { it.toInt() } ?: emptyList()
    )
    val favoriteWallpaperColors = _favoriteWallpaperColors.asStateFlow()

    fun addFavoriteWallpaperColor(color: Int) {
        val current = _favoriteWallpaperColors.value.toMutableList()
        if (!current.contains(color)) {
            current.add(0, color) // Add to start
            if (current.size > 20) current.removeAt(current.size - 1) // Limit to 20
            _favoriteWallpaperColors.value = current
            prefs.edit().putString("favorite_wallpaper_colors", current.joinToString(",")).apply()
        }
    }

    fun removeFavoriteWallpaperColor(color: Int) {
        val current = _favoriteWallpaperColors.value.toMutableList()
        if (current.remove(color)) {
            _favoriteWallpaperColors.value = current
            prefs.edit().putString("favorite_wallpaper_colors", current.joinToString(",")).apply()
        }
    }

    fun setEmojiWallpaperText(text: String) {
        _emojiWallpaperText.value = text
        prefs.edit().putString("emoji_wallpaper_text", text).apply()
    }

    fun setEmojiPatternStyle(style: EmojiPatternStyle) {
        _emojiPatternStyle.value = style
        prefs.edit().putString("emoji_pattern_style", style.name).apply()
    }

    fun setCustomWallpaperColor(color: Int) {
        _customWallpaperColor.value = color
        prefs.edit().putInt("custom_wallpaper_color", color).apply()
    }

    fun setLibrarySearchFocused(focused: Boolean) {
        _isLibrarySearchFocused.value = focused
    }

    internal val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    /**
     * 優化：預先排序好的全 App 清單
     */
    private val sortedAllApps = _allApps.map { apps: List<AppModel> ->
        apps.sortedBy { it.label.lowercase() }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /**
     * 自動計算 App Library 的顯示清單 (高效過濾)
     */
    val filteredLibraryApps = combine(
        sortedAllApps,
        _searchQuery,
        _selectedCategory,
        _appLaunchCounts
    ) { apps: List<AppModel>, query: String, category: String, launchCounts: Map<String, Int> ->
        val activeApps = apps.filter { !it.isFrozen && !it.isPrivate }
        val pm = getApplication<Application>().packageManager

        activeApps.filter { app ->
            val matchesQuery =
                if (query.isEmpty()) true else app.label.contains(query, ignoreCase = true)

            val matchesCategory = when (category) {
                "Hidden Apps" -> app.isHidden
                "All" -> !app.isHidden
                IosCategoryMapper.CAT_SUGGESTIONS -> {
                    val suggestions = activeApps.filter { !it.isHidden }
                        .sortedByDescending { launchCounts[it.packageName] ?: 0 }
                        .take(4)
                        .map { it.uniqueId }
                    !app.isHidden && app.uniqueId in suggestions
                }
                IosCategoryMapper.CAT_RECENTLY_ADDED -> {
                    val recents = activeApps.filter { !it.isHidden }
                        .take(4)
                        .map { it.uniqueId }
                    !app.isHidden && app.uniqueId in recents
                }
                else -> {
                    if (app.isHidden) {
                        false
                    } else {
                        val mappedCategory = if (app.isPWA) {
                            IosCategoryMapper.CAT_PWA_APPS
                        } else if (app.displayCategory.isNotBlank() && app.displayCategory != "Other" && app.displayCategory != "其他") {
                            app.displayCategory
                        } else {
                            val appInfo = try { pm.getApplicationInfo(app.packageName, 0) } catch (e: Exception) { null }
                            IosCategoryMapper.mapToIosCategory(appInfo, app.packageName, app.label)
                        }
                        mappedCategory == category || app.displayCategory == category
                    }
                }
            }
            matchesQuery && matchesCategory
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun setSearchQuery(query: String) { 
        _searchQuery.value = query 
    }

    fun setSelectedCategory(category: String) { _selectedCategory.value = category }
    // --------------------------

    internal val _suggestedApps = MutableStateFlow<List<AppModel>>(emptyList())
    val suggestedApps = _suggestedApps.asStateFlow()

    internal val _contacts = MutableStateFlow<List<ContactModel>>(emptyList())
    val contacts = _contacts.asStateFlow()

    internal val _calendarEvents = MutableStateFlow<List<CalendarEventModel>>(emptyList())
    val calendarEvents = _calendarEvents.asStateFlow()

    internal val _files = MutableStateFlow<List<FileModel>>(emptyList())
    val files = _files.asStateFlow()

    internal val customIconDir = File(application.filesDir, "custom_icons").apply { mkdirs() }
    // 翻譯模型通常由 ML Kit 自行管理在 files/ 下，但圖標我們明確放在 cache
    internal val processedIconCacheDir = File(application.cacheDir, "processed_icons").apply { mkdirs() }
    internal var pageSize = 20
    internal var dragBackupPages: List<List<AppModel>>? = null

    // --- 新增：監聽 App 安裝/卸載/更新 ---
    private val launcherApps = application.getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
    private val packageReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent == null || intent.action != Intent.ACTION_PACKAGE_REMOVED) return
            
            val isReplacing = intent.getBooleanExtra(Intent.EXTRA_REPLACING, false)
            if (!isReplacing) {
                val packageName = intent.data?.schemeSpecificPart ?: return
                performFullPackageCleanup(packageName)
            }
        }
    }

    private fun performFullPackageCleanup(packageName: String) {
        // 1. 從 seen_apps 中移除
        val seenApps = (prefs.getStringSet("seen_apps", emptySet()) ?: emptySet()).toMutableSet()
        val toRemoveSeen = seenApps.filter { it.startsWith("$packageName/") || it == packageName }
        if (toRemoveSeen.isNotEmpty()) {
            seenApps.removeAll(toRemoveSeen.toSet())
            prefs.edit().putStringSet("seen_apps", seenApps).apply()
        }

        // 2. 從排除名單中移除
        val excluded = (prefs.getStringSet("excluded_themed_packages", emptySet()) ?: emptySet()).toMutableSet()
        if (excluded.remove(packageName)) {
            prefs.edit().putStringSet("excluded_themed_packages", excluded).apply()
            _excludedThemedPackages.value = excluded
        }

        // 3. 從隱藏名單中移除
        if (hiddenPackages.remove(packageName)) {
            prefs.edit().putStringSet("hidden_apps", hiddenPackages).apply()
        }

        // 4. 清除自定義標籤與類別
        val labelsUpdated = customLabels.remove(packageName) != null
        if (labelsUpdated) {
            val json = JSONObject()
            customLabels.forEach { (k, v) -> json.put(k, v) }
            prefs.edit().putString("custom_labels_json", json.toString()).apply()
        }
        if (customCategories.remove(packageName) != null) {
            saveCustomCategories()
        }
    }

    private val packageCallback = object : LauncherApps.Callback() {
        override fun onPackageAdded(packageName: String, user: UserHandle) {
            refreshApps()
        }
        override fun onPackageRemoved(packageName: String, user: UserHandle) {
            clearAppIconCache(packageName)
            val idsToAnimate = _pages.value.flatten().filter { it.packageName == packageName }.map { it.uniqueId }
            if (idsToAnimate.isNotEmpty()) {
                viewModelScope.launch {
                    _removingItemIds.value += idsToAnimate
                    delay(500)
                    refreshApps()
                    _removingItemIds.value -= idsToAnimate
                }
            } else {
                refreshApps()
            }
        }
        override fun onPackageChanged(packageName: String, user: UserHandle) {
            clearAppIconCache(packageName)
            refreshApps()
        }
        override fun onPackagesAvailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            refreshApps()
        }
        override fun onPackagesUnavailable(packageNames: Array<out String>, user: UserHandle, replacing: Boolean) {
            refreshApps()
        }

        override fun onShortcutsChanged(packageName: String, shortcuts: List<android.content.pm.ShortcutInfo>, user: UserHandle) {
            refreshApps()
        }
    }

    private fun refreshApps() {
        cachedRawApps = null // 1. 強制清空系統應用快取
        // 2. 加入延遲，確保系統層同步完成
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000)
            loadApps()
            // 這裡不再發送廣播，避免無窮遞迴導致當機
        }
    }

    private val refreshReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                "com.liferlighdow.iteration.ACTION_REFRESH_APPS",
                Intent.ACTION_MANAGED_PROFILE_UNLOCKED,
                Intent.ACTION_MANAGED_PROFILE_AVAILABLE,
                Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE,
                "android.intent.action.PROFILE_ACCESSIBLE",
                "android.intent.action.PROFILE_INACCESSIBLE" -> refreshApps()
                "com.liferlighdow.iteration.ACTION_REFRESH_WALLPAPER" -> refreshWallpaperFromPrefs()
                "com.liferlighdow.iteration.ACTION_CLEAR_CACHE_SILENT" -> {
                    iconCache.evictAll()
                    iconProcessor.clearCache()
                    themeColorsCache = null
                    isResourcesReleased = true
                    // 提示 JVM 進行垃圾回收與堆整理，儘快歸還記憶體給系統
                    System.gc()
                }
                Intent.ACTION_SCREEN_OFF -> performGreenifyCleanup()
                Intent.ACTION_TIME_TICK -> {
                    if (_isDynamicClockEnabled.value) {
                        loadApps() // 每分鐘重整
                    }
                }
                "com.liferlighdow.iteration.ACTION_PIN_SHORTCUT" -> {
                    val pkg = intent.getStringExtra("package_name") ?: return
                    val id = intent.getStringExtra("shortcut_id") ?: return
                    val label = intent.getStringExtra("label") ?: "Shortcut"
                    
                    // 關鍵：立刻獲取並保存圖標
                    viewModelScope.launch(Dispatchers.IO) {
                        val info = getShortcutInfoById(pkg, id, 0) // 假設主用戶
                        info?.let { si ->
                            getShortcutIcon(si)?.let { bitmap ->
                                // 將圖標存入自定義圖標目錄，檔名使用 shortcut 的 uniqueId
                                val fileSafeId = "shortcut_${pkg}_${id}".replace("/", "_").replace(":", "_").replace("@", "_")
                                saveIconToDisk(bitmap, java.io.File(processedIconCacheDir, "${fileSafeId}_${currentStyleSuffix}.png"))
                            }
                        }
                        withContext(Dispatchers.Main) {
                            addShortcutToHome(pkg, id, label)
                        }
                    }
                }
            }
        }
    }

    private val prefsListener = SharedPreferences.OnSharedPreferenceChangeListener { sharedPreferences, key ->
        when (key) {
            "is_desktop_locked" -> {
                val locked = sharedPreferences.getBoolean(key, false)
                _isDesktopLocked.value = locked
                if (locked) _isEditMode.value = false
            }
            "dynamic_calendar_enabled" -> {
                val enabled = sharedPreferences.getBoolean(key, false)
                _isDynamicCalendarEnabled.value = enabled
                // 強制清空快取並立即觸發圖示更新訊號
                iconCache.evictAll()
                viewModelScope.launch {
                    loadApps()
                    delay(500)
                    _iconUpdateSignal.value = System.currentTimeMillis()
                }
            }
            "dynamic_clock_enabled" -> {
                val enabled = sharedPreferences.getBoolean(key, false)
                _isDynamicClockEnabled.value = enabled
                iconCache.evictAll()
                viewModelScope.launch {
                    loadApps()
                    delay(500)
                    _iconUpdateSignal.value = System.currentTimeMillis()
                }
            }
            "liquid_glass_enabled" -> _isLiquidGlassEnabled.value = sharedPreferences.getBoolean(key, false)
            "provisioned_blur_enabled" -> _isProvisionedBlurEnabled.value = sharedPreferences.getBoolean(key, true)
            "provisioned_blur_dock" -> _isProvisionedBlurDockEnabled.value = sharedPreferences.getBoolean(key, true)
            "provisioned_blur_folder" -> _isProvisionedBlurFolderEnabled.value = sharedPreferences.getBoolean(key, true)
            "provisioned_blur_search" -> _isProvisionedBlurSearchEnabled.value = sharedPreferences.getBoolean(key, true)
            "provisioned_blur_widgets" -> _isProvisionedBlurWidgetsEnabled.value = sharedPreferences.getBoolean(key, true)
            "provisioned_blur_button" -> _isProvisionedBlurButtonEnabled.value = sharedPreferences.getBoolean(key, true)
            "provisioned_blur_app_icon" -> _isProvisionedBlurAppIconEnabled.value = sharedPreferences.getBoolean(key, true)
            "liquid_glass_dock" -> _isLiquidGlassDockEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_home_folder" -> _isLiquidGlassHomeFolderEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_app_library_folder" -> _isLiquidGlassAppLibraryFolderEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_global_search" -> _isLiquidGlassGlobalSearchEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_app_library_search" -> _isLiquidGlassAppLibrarySearchEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_widgets" -> _isLiquidGlassWidgetsEnabled.value = sharedPreferences.getBoolean(key, false)
            "dock_style" -> {
                try {
                    _dockStyle.value = DockStyle.valueOf(sharedPreferences.getString(key, "MODERN") ?: "MODERN")
                } catch (_: Exception) {}
            }
            "dock_theme" -> {
                try {
                    _dockTheme.value = DockTheme.valueOf(sharedPreferences.getString(key, "FOLLOW_SYSTEM") ?: "FOLLOW_SYSTEM")
                } catch (_: Exception) {}
            }
            "dock_custom_color" -> {
                _dockCustomColor.value = sharedPreferences.getInt(key, 0)
            }
            "dock_opacity" -> {
                _dockOpacity.value = sharedPreferences.getFloat(key, 0.3f)
            }

            "dock_corner_radius" -> {
                _dockCornerRadius.value = sharedPreferences.getFloat(key, 42f)
            }
            "dock_offset" -> {
                _dockOffset.value = sharedPreferences.getFloat(key, 0f)
            }
            "liquid_glass_blur" -> _liquidGlassBlur.value = sharedPreferences.getFloat(key, 0f)
            "smart_library_sorting" -> _smartLibrarySorting.value = sharedPreferences.getBoolean(key, false)
            "drawer_background_alpha" -> _drawerBackgroundAlpha.value = sharedPreferences.getFloat(key, 0.25f)
            "drawer_vertical_spacing" -> _drawerVerticalSpacing.value = sharedPreferences.getFloat(key, 16f)
            "drawer_search_bar_position" -> {
                _drawerSearchBarPosition.value = try {
                    DrawerSearchBarPosition.valueOf(sharedPreferences.getString(key, "TOP") ?: "TOP")
                } catch (e: Exception) {
                    DrawerSearchBarPosition.TOP
                }
            }
            "drawer_style" -> {
                _drawerStyle.value = try {
                    DrawerStyle.valueOf(sharedPreferences.getString(key, "VERTICAL_SCROLL") ?: "VERTICAL_SCROLL")
                } catch (e: Exception) {
                    DrawerStyle.VERTICAL_SCROLL
                }
            }
            "liquid_glass_refraction_height" -> _liquidGlassRefractionHeight.value = sharedPreferences.getFloat(key, 24f)
            "liquid_glass_refraction_amount" -> _liquidGlassRefractionAmount.value = sharedPreferences.getFloat(key, 48f)
            "liquid_glass_chromatic_aberration" -> _liquidGlassChromaticAberration.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_minus_one_widget" -> _isLiquidGlassMinusOneWidgetEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_minus_one_search" -> _isLiquidGlassMinusOneSearchEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_minus_one_button" -> _isLiquidGlassMinusOneButtonEnabled.value = sharedPreferences.getBoolean(key, false)
            "themed_icons" -> {
                val isThemed = sharedPreferences.getBoolean(key, false)
                _isThemedIconsEnabled.value = isThemed
                if (isThemed && _iconStyle.value != IconStyle.THEMED) {
                    _iconStyle.value = IconStyle.THEMED
                }
            }
            "legacy_icon_uniform" -> {
                _isLegacyIconUniformEnabled.value = sharedPreferences.getBoolean(key, false)
                iconCache.evictAll()
                loadApps()
            }
            "show_minus_one" -> _showMinusOnePage.value = sharedPreferences.getBoolean(key, true)
            "show_minus_one_search" -> _showMinusOneSearch.value = sharedPreferences.getBoolean(key, true)
            "app_collection_mode" -> {
                val modeStr = sharedPreferences.getString("app_collection_mode", "APP_LIBRARY") ?: "APP_LIBRARY"
                val mode = try { AppCollectionMode.valueOf(modeStr) } catch(e: Exception) { AppCollectionMode.APP_LIBRARY }
                _appCollectionMode.value = mode
                _showAppLibrary.value = (mode == AppCollectionMode.APP_LIBRARY)
            }
            "show_app_library" -> {
                val enabled = sharedPreferences.getBoolean(key, true)
                _showAppLibrary.value = enabled
                if (!sharedPreferences.contains("app_collection_mode")) {
                    _appCollectionMode.value = if (enabled) AppCollectionMode.APP_LIBRARY else AppCollectionMode.NONE
                }
            }
            "auto_add_apps_to_home" -> _autoAddAppsToHome.value = sharedPreferences.getBoolean(key, true)
            "show_status_bar" -> _showStatusBar.value = sharedPreferences.getBoolean(key, true)
            "show_navigation_bar", "show_nav_handle" -> _showNavigationBar.value = sharedPreferences.getBoolean("show_navigation_bar", sharedPreferences.getBoolean("show_nav_handle", true))
            "amoled_black" -> _isAmoledBlack.value = sharedPreferences.getBoolean(key, false)
            "material_you_enabled" -> _isMaterialYouEnabled.value = sharedPreferences.getBoolean(key, true)
            "is_free_grid_enabled" -> _isFreeGridEnabled.value = sharedPreferences.getBoolean(key, false)
            "blank_space_long_press_mode" -> _blankSpaceLongPressMode.value = try {
                BlankSpaceLongPressMode.valueOf(sharedPreferences.getString(key, "IOS_STYLE") ?: "IOS_STYLE")
            } catch (e: Exception) {
                BlankSpaceLongPressMode.IOS_STYLE
            }
            "library_shape" -> {
                try {
                    _libraryShape.value = IconShape.valueOf(sharedPreferences.getString(key, "DEFAULT") ?: "DEFAULT")
                } catch (_: Exception) {}
            }
            "icon_size_px" -> _iconSizePx.value = sharedPreferences.getInt(key, -1)
            "liquid_glass_color_adjustment_enabled" -> _liquidGlassColorAdjustmentEnabled.value = sharedPreferences.getBoolean(key, false)
            "liquid_glass_hue" -> _liquidGlassHue.value = sharedPreferences.getFloat(key, 0f)
            "liquid_glass_saturation" -> _liquidGlassSaturation.value = sharedPreferences.getFloat(key, 1f)
            "liquid_glass_brightness" -> _liquidGlassBrightness.value = sharedPreferences.getFloat(key, 1f)
            "liquid_glass_alpha" -> _liquidGlassAlpha.value = sharedPreferences.getFloat(key, 0.3f)
            "liquid_glass_component_configs" -> {
                val jsonStr = sharedPreferences.getString(key, null)
                if (jsonStr != null) {
                    try {
                        _liquidGlassComponentConfigs.value = kotlinx.serialization.json.Json.decodeFromString(jsonStr)
                    } catch (_: Exception) {}
                }
            }
            "custom_icon_hue" -> {
                _customIconHue.value = sharedPreferences.getFloat(key, 0f)
                loadApps()
            }
            "custom_icon_saturation" -> {
                _customIconSaturation.value = sharedPreferences.getFloat(key, 1f)
                loadApps()
            }
            "custom_icon_brightness" -> {
                _customIconBrightness.value = sharedPreferences.getFloat(key, 1f)
                loadApps()
            }
            "custom_icon_fg_hue" -> {
                _customIconFgHue.value = sharedPreferences.getFloat(key, 0f)
                loadApps()
            }
            "custom_icon_fg_saturation" -> {
                _customIconFgSaturation.value = sharedPreferences.getFloat(key, 1f)
                loadApps()
            }
            "custom_icon_fg_brightness" -> {
                _customIconFgBrightness.value = sharedPreferences.getFloat(key, 1f)
                loadApps()
            }
            "custom_icon_use_dominant_fg_color" -> {
                _customIconUseDominantFgColor.value = sharedPreferences.getBoolean(key, false)
                loadApps()
            }
            "builtin_icon_selected_packages" -> {
                _builtinIconSelectedPackages.value = sharedPreferences.getStringSet(key, emptySet()) ?: emptySet()
                iconCache.evictAll()
                loadApps()
            }
            "home_menu_options" -> {
                _homeMenuOptions.value = sharedPreferences.getStringSet(key, emptySet()) ?: emptySet()
            }
            "search_engine_url" -> _searchEngineUrl.value = sharedPreferences.getString(key, "https://www.google.com/search?q=") ?: "https://www.google.com/search?q="
            "search_keywords_enabled" -> _searchKeywordsEnabled.value = sharedPreferences.getBoolean(key, true)
            "search_calculator_enabled" -> _searchCalculatorEnabled.value = sharedPreferences.getBoolean(key, true)
            "search_unit_conv_enabled" -> _searchUnitConvEnabled.value = sharedPreferences.getBoolean(key, true)
            "search_currency_conv_enabled" -> _searchCurrencyConvEnabled.value = sharedPreferences.getBoolean(key, true)
            "search_files_enabled" -> _searchFilesEnabled.value = sharedPreferences.getBoolean(key, true)
            "search_quick_settings_enabled" -> _searchQuickSettingsEnabled.value = sharedPreferences.getBoolean(key, true)
            "use_vnavi_for_pwa" -> _useVNaviForPwa.value = sharedPreferences.getBoolean(key, true)
            "action_mode" -> {
                try {
                    _actionMode.value = ActionMode.valueOf(sharedPreferences.getString(key, ActionMode.ACCESSIBILITY.name) ?: ActionMode.ACCESSIBILITY.name)
                } catch (_: Exception) {}
            }
            "double_tap_action" -> {
                try {
                    _doubleTapAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "double_tap_app" -> _doubleTapApp.value = sharedPreferences.getString(key, "") ?: ""
            "swipe_up_action" -> {
                try {
                    _swipeUpAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "swipe_up_app" -> _swipeUpApp.value = sharedPreferences.getString(key, "") ?: ""
            "swipe_down_action" -> {
                try {
                    _swipeDownAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "swipe_down_app" -> _swipeDownApp.value = sharedPreferences.getString(key, "") ?: ""
            "swipe_down_left_action" -> {
                try {
                    _swipeDownLeftAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "swipe_down_left_app" -> _swipeDownLeftApp.value = sharedPreferences.getString(key, "") ?: ""
            "swipe_down_right_action" -> {
                try {
                    _swipeDownRightAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "swipe_down_right_app" -> _swipeDownRightApp.value = sharedPreferences.getString(key, "") ?: ""
            "long_press_action" -> {
                try {
                    _longPressAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "long_press_app" -> _longPressApp.value = sharedPreferences.getString(key, "") ?: ""
            "two_finger_swipe_up_action" -> {
                try {
                    _twoFingerSwipeUpAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "two_finger_swipe_up_app" -> _twoFingerSwipeUpApp.value = sharedPreferences.getString(key, "") ?: ""
            "two_finger_swipe_down_action" -> {
                try {
                    _twoFingerSwipeDownAction.value = GestureAction.valueOf(sharedPreferences.getString(key, GestureAction.NONE.name) ?: GestureAction.NONE.name)
                } catch (_: Exception) {}
            }
            "two_finger_swipe_down_app" -> _twoFingerSwipeDownApp.value = sharedPreferences.getString(key, "") ?: ""
            "theme_mode" -> {
                try {
                    _themeMode.value = ThemeMode.valueOf(sharedPreferences.getString(key, "FOLLOW_SYSTEM") ?: "FOLLOW_SYSTEM")
                } catch (_: Exception) {}
            }
            "icon_style" -> {
                try {
                    val style = IconStyle.valueOf(sharedPreferences.getString(key, "STANDARD") ?: "STANDARD")
                    _iconStyle.value = style
                    _isThemedIconsEnabled.value = (style == IconStyle.THEMED)
                    iconCache.evictAll()
                    loadApps()
                } catch (_: Exception) {}
            }
            "icon_shape" -> {
                try {
                    val shape = IconShape.valueOf(sharedPreferences.getString(key, "DEFAULT") ?: "DEFAULT")
                    _iconShape.value = shape
                    iconCache.evictAll()
                    loadApps()
                } catch (_: Exception) {}
            }
            "icon_pack_package" -> {
                _iconPackPackage.value = sharedPreferences.getString(key, "") ?: ""
                iconCache.evictAll()
                loadApps()
            }
            "custom_icon_bg_color" -> {
                _customIconBgColor.value = sharedPreferences.getInt(key, 0xFF2196F3.toInt())
                loadApps()
            }
            "custom_icon_fg_color" -> {
                _customIconFgColor.value = sharedPreferences.getInt(key, 0xFFFFFFFF.toInt())
                loadApps()
            }
            "custom_icon_use_original" -> {
                _customIconUseOriginal.value = sharedPreferences.getBoolean(key, false)
                loadApps()
            }
            "custom_icon_use_original_bg" -> {
                _customIconUseOriginalBg.value = sharedPreferences.getBoolean(key, false)
                loadApps()
            }
            "custom_icon_use_dominant_color" -> {
                _customIconUseDominantColor.value = sharedPreferences.getBoolean(key, false)
                loadApps()
            }
            "custom_icon_pack_package" -> {
                _customIconPackPackage.value = sharedPreferences.getString(key, "") ?: ""
                iconCache.evictAll()
                loadApps()
            }
            "excluded_themed_packages" -> {
                _excludedThemedPackages.value = sharedPreferences.getStringSet(key, emptySet()) ?: emptySet()
                loadApps()
            }
            "custom_labels_json" -> {
                loadCustomLabels()
                loadApps()
            }
            "icon_refresh_trigger" -> {
                iconCache.evictAll()
                loadApps()
            }
            "desktop_rows" -> {
                _desktopRows.value = sharedPreferences.getInt(key, 0)
                loadApps()
            }
            "desktop_columns" -> {
                _desktopColumns.value = sharedPreferences.getInt(key, 4).coerceIn(3, 5)
                loadApps()
            }
            "dock_icon_count" -> {
                _dockIconCount.value = sharedPreferences.getInt(key, 4).coerceIn(0, 5)
                loadDock()
            }
            "dock_icon_scale" -> {
                _dockIconScale.value = sharedPreferences.getFloat(key, 1.0f).coerceIn(0.8f, 1.2f)
            }
            "page_transition" -> {
                try {
                    _pageTransition.value = PageTransition.valueOf(
                        sharedPreferences.getString(key, PageTransition.DEFAULT.name) ?: PageTransition.DEFAULT.name
                    )
                } catch (_: Exception) {}
            }
            "hide_app_label" -> {
                _hideAppLabel.value = sharedPreferences.getBoolean(key, false)
                loadApps()
            }
            "hidden_apps" -> {
                loadHiddenPackages()
                loadApps()
            }
            "restricted_apps" -> {
                loadRestrictedPackages()
                loadApps()
            }
            "favorite_packages" -> {
                val current = sharedPreferences.getStringSet(key, emptySet()) ?: emptySet()
                _favoritePackages.value = current
            }
            "password" -> {
                _password.value = sharedPreferences.getString(key, null)
            }
            "new_version_available" -> _newVersionAvailable.value = sharedPreferences.getString(key, null)
            "new_version_download_url" -> _newVersionDownloadUrl.value = sharedPreferences.getString(key, null)
            "icon_cache_size" -> {
                val newCount = sharedPreferences.getInt(key, 250)
                _iconCacheSize.value = newCount
                // 將「數量」轉換為估算的記憶體佔用 (假設平均 160KB 一個，上限為 Heap 的 1/4)
                val estimatedSizeKb = (newCount * 160).coerceAtMost((Runtime.getRuntime().maxMemory() / 1024).toInt() / 4)
                iconCache.resize(estimatedSizeKb)
            }
            "icon_scale" -> {
                _iconScale.value = sharedPreferences.getFloat(key, 1.0f)
            }
            "pager_snap_threshold" -> {
                _pagerSnapThreshold.value = sharedPreferences.getFloat(key, 0.4f)
            }
            "pager_damping_ratio" -> {
                _pagerDampingRatio.value = sharedPreferences.getFloat(key, 1.0f)
            }
        }
    }

    init {
        prefs.registerOnSharedPreferenceChangeListener(prefsListener)
        
        viewModelScope.launch {
            // 延遲載入非核心任務，避免 init 阻塞主執行緒
            loadSettings()
            delay(100)
            loadApps()
            loadCustomWidgets()
            delay(500)
            updateBlurredWallpaper()
            fetchExchangeRates()
            fetchWeather()
            loadContacts()
            loadCalendarEvents()
            loadFiles()
            checkSystemNetworkStatus()
            ensureIterationDirectoryExists()
            
            // 啟動時根據權限狀態與設定，同步沉浸模式
            if (!_showNavigationBar.value) {
                syncNavigationBarHardHide(false)
            }
        }

        // 註冊監聽
        launcherApps.registerCallback(packageCallback)
        
        val filter = IntentFilter().apply {
            addAction("com.liferlighdow.iteration.ACTION_REFRESH_APPS")
            addAction("com.liferlighdow.iteration.ACTION_REFRESH_WALLPAPER")
            addAction("com.liferlighdow.iteration.ACTION_PIN_SHORTCUT")
            addAction("com.liferlighdow.iteration.ACTION_CLEAR_CACHE_SILENT")
            addAction(Intent.ACTION_MANAGED_PROFILE_UNLOCKED)
            addAction(Intent.ACTION_MANAGED_PROFILE_AVAILABLE)
            addAction(Intent.ACTION_MANAGED_PROFILE_UNAVAILABLE)
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_SCREEN_OFF)
            if (Build.VERSION.SDK_INT >= 35) {
                // Android 15 私密空間專用廣播
                addAction("android.intent.action.PROFILE_ACCESSIBLE")
                addAction("android.intent.action.PROFILE_INACCESSIBLE")
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getApplication<Application>().registerReceiver(refreshReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
        } else {
            @Suppress("UnspecifiedRegisterReceiverFlag")
            getApplication<Application>().registerReceiver(refreshReceiver, filter)
        }

        // 註冊套件移除監聽（用於區分卸載與更新）
        val pkgFilter = IntentFilter(Intent.ACTION_PACKAGE_REMOVED).apply {
            addDataScheme("package")
        }
        getApplication<Application>().registerReceiver(packageReceiver, pkgFilter)
    }

    override fun onCleared() {
        super.onCleared()
        prefs?.unregisterOnSharedPreferenceChangeListener(this)
        prefs.unregisterOnSharedPreferenceChangeListener(prefsListener)
        // 取消註冊，避免內存洩漏
        launcherApps.unregisterCallback(packageCallback)
        getApplication<Application>().unregisterReceiver(refreshReceiver)
        getApplication<Application>().unregisterReceiver(packageReceiver)
    }

    override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
        val p = sharedPreferences ?: return
        when (key) {
            "icon_corner_radius" -> _iconCornerRadius.value = p.getFloat(key, 0.25f)
            "library_corner_radius" -> _libraryCornerRadius.value = p.getFloat(key, 0.15f)
            "icon_shape" -> {
                _iconShape.value = try {
                    IconShape.valueOf(p.getString(key, "DEFAULT") ?: "DEFAULT")
                } catch (e: Exception) { IconShape.DEFAULT }
            }
            "library_shape" -> {
                _libraryShape.value = try {
                    IconShape.valueOf(p.getString(key, "DEFAULT") ?: "DEFAULT")
                } catch (e: Exception) { IconShape.DEFAULT }
            }
            "liquid_glass_blur" -> _liquidGlassBlur.value = p.getFloat(key, 0f)
            "liquid_glass_refraction_height" -> _liquidGlassRefractionHeight.value = p.getFloat(key, 24f)
            "liquid_glass_refraction_amount" -> _liquidGlassRefractionAmount.value = p.getFloat(key, 48f)
            "liquid_glass_chromatic_aberration" -> _liquidGlassChromaticAberration.value = p.getBoolean(key, false)
            "liquid_glass_color_adjustment_enabled" -> _liquidGlassColorAdjustmentEnabled.value = p.getBoolean(key, false)
            "liquid_glass_hue" -> _liquidGlassHue.value = p.getFloat(key, 0f)
            "liquid_glass_saturation" -> _liquidGlassSaturation.value = p.getFloat(key, 1f)
            "liquid_glass_brightness" -> _liquidGlassBrightness.value = p.getFloat(key, 1f)
            "liquid_glass_alpha" -> _liquidGlassAlpha.value = p.getFloat(key, 0.3f)
            "liquid_glass_component_configs" -> {
                val saved = p.getString(key, null)
                _liquidGlassComponentConfigs.value = if (saved != null) try { Json.decodeFromString(saved) } catch (e: Exception) { emptyMap() } else emptyMap()
            }
        }
    }

    internal var lastBlurredSignal = -1L

    private val initialCacheMemoryKb = (_iconCacheSize.value * 128).coerceAtLeast(8192)

    internal val iconCache = object : LruCache<String, ImageBitmap>(initialCacheMemoryKb) {
        override fun sizeOf(key: String, value: ImageBitmap): Int {
            return (value.asAndroidBitmap().byteCount / 1024).coerceAtLeast(1)
        }

        override fun entryRemoved(evicted: Boolean, key: String, oldValue: ImageBitmap, newValue: ImageBitmap?) {
            super.entryRemoved(evicted, key, oldValue, newValue)
        }
    }

    internal var loadAppsJob: Job? = null
    internal var cachedRawApps: List<AppModel>? = null

    internal val widgetPhotoDir = File(getApplication<Application>().filesDir, "widget_photos").apply { mkdirs() }

    enum class DropType { REORDER }

    // 具體邏輯已移至各個 MainViewModel*.kt 擴充檔案中
    fun saveLayout() {
        val layoutArray = JSONArray()
        _pages.value.forEach { page ->
            val pageArray = JSONArray()
            page.forEach { item ->
                pageArray.put(ConfigSerializer.serializeAppModel(item))
            }
            layoutArray.put(pageArray)
        }
        prefs.edit().putString("launcher_layout_v3", layoutArray.toString()).apply()
    }

    fun getPassword(): String? = _password.value

    fun setPassword(password: String?) {
        prefs.edit().putString("password", password).apply()
        _password.value = password
    }

    fun refreshPassword() {
        _password.value = prefs.getString("password", null)
    }

    fun refreshAllSettings() {
        refreshPassword()
        loadSettings()
        loadApps()
    }

    fun setIconScale(scale: Float) {
        prefs.edit().putFloat("icon_scale", scale).apply()
        _iconScale.value = scale
        _iconUpdateSignal.value = System.currentTimeMillis()
    }

    fun startDownload(url: String, version: String) {
        updateManager.startDownload(url, version)
    }

    fun installDownloadedUpdate() {
        updateManager.installDownloadedUpdate(_actionMode.value)
    }

    fun dismissUpdateDialog() {
        prefs.edit()
            .remove("new_version_available")
            .remove("new_version_download_url")
            .apply()
        _newVersionAvailable.value = null
        _newVersionDownloadUrl.value = null
    }

    fun unlockPrivateSpace(userId: Long) {
        viewModelScope.launch(Dispatchers.Default) {
            val userManager = getApplication<Application>().getSystemService(Context.USER_SERVICE) as UserManager
            val launcherApps = getApplication<Application>().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            val userHandle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                userManager.getUserForSerialNumber(userId)
            } else null

            if (userHandle != null) {
                withContext(Dispatchers.Main) {
                    try {
                        val clazz = LauncherApps::class.java
                        val method = try {
                            clazz.getMethod("requestQuietModeEnabled", Boolean::class.javaPrimitiveType, UserHandle::class.java, android.content.IntentSender::class.java)
                        } catch (e: Exception) {
                            try {
                                clazz.getMethod("requestQuietModeEnabled", Boolean::class.javaPrimitiveType, UserHandle::class.java)
                            } catch (e2: Exception) { null }
                        }

                        if (method != null) {
                            if (method.parameterTypes.size == 3) {
                                method.invoke(launcherApps, false, userHandle, null)
                            } else {
                                method.invoke(launcherApps, false, userHandle)
                            }
                        } else {
                            val intent = Intent("android.settings.PRIVATE_SPACE_SETTINGS")
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            getApplication<Application>().startActivity(intent)
                        }
                    } catch (e: Exception) {
                        try {
                            // 跳轉至「安全性與隱私權」設定頁面 (Android 13+ 統一入口)
                            val intent = Intent("android.settings.PRIVACY_SETTINGS")
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            getApplication<Application>().startActivity(intent)
                        } catch (e3: Exception) {
                            // 如果連隱私設定都打不開，再退回總設定
                            try {
                                val intent = Intent(android.provider.Settings.ACTION_SETTINGS)
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                getApplication<Application>().startActivity(intent)
                            } catch (e4: Exception) {
                                android.widget.Toast.makeText(getApplication(), getApplication<Application>().getString(com.liferlighdow.iteration.R.string.toast_unlock_in_system_settings), android.widget.Toast.LENGTH_LONG).show()
                            }
                        }
                    }
                }
            }
        }
    }

    fun lockPrivateSpace(userId: Long) {
        viewModelScope.launch(Dispatchers.Default) {
            val userManager = getApplication<Application>().getSystemService(Context.USER_SERVICE) as UserManager
            val launcherApps = getApplication<Application>().getSystemService(Context.LAUNCHER_APPS_SERVICE) as LauncherApps
            val userHandle = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                userManager.getUserForSerialNumber(userId)
            } else null

            if (userHandle != null) {
                withContext(Dispatchers.Main) {
                    try {
                        val clazz = LauncherApps::class.java
                        val method = clazz.methods.find { it.name == "requestQuietModeEnabled" }
                        if (method != null) {
                            if (method.parameterTypes.size == 3) {
                                method.invoke(launcherApps, true, userHandle, null)
                            } else {
                                method.invoke(launcherApps, true, userHandle)
                            }
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    /**
     * 在 Documents 目錄下確保 Iteration 資料夾及其子目錄 (Wallpaper, Backup) 存在
     */
    fun ensureIterationDirectoryExists() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 確保外部儲存已掛載
                if (android.os.Environment.getExternalStorageState() != android.os.Environment.MEDIA_MOUNTED) return@launch

                // 優先使用系統標準 API 取得 Documents 目錄
                var documentsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOCUMENTS)
                
                // 1. 確保 Documents 資料夾存在
                if (!documentsDir.exists()) {
                    val success = documentsDir.mkdirs()
                    // 如果標準路徑建立失敗，嘗試從外部儲存根目錄手動拼接
                    if (!success || !documentsDir.exists()) {
                        val root = android.os.Environment.getExternalStorageDirectory()
                        documentsDir = File(root, "Documents")
                        if (!documentsDir.exists()) {
                            documentsDir.mkdirs()
                        }
                    }
                }

                // 2. 在 Documents 下建立 Iteration 及其子目錄
                if (documentsDir.exists()) {
                    val iterationDir = File(documentsDir, "Iteration")
                    if (!iterationDir.exists()) {
                        iterationDir.mkdirs()
                    }
                    
                    if (iterationDir.exists()) {
                        val wallpaperDir = File(iterationDir, "Wallpaper")
                        if (!wallpaperDir.exists()) {
                            wallpaperDir.mkdirs()
                        }
                        
                        val backupDir = File(iterationDir, "Backup")
                        if (!backupDir.exists()) {
                            backupDir.mkdirs()
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}
