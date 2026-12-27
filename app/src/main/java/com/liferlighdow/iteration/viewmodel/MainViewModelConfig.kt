package com.liferlighdow.iteration.viewmodel

import com.liferlighdow.iteration.data.AppCollectionMode
import com.liferlighdow.iteration.data.ConfigSerializer
import com.liferlighdow.iteration.data.CustomIconSettings
import com.liferlighdow.iteration.data.GestureSettings
import com.liferlighdow.iteration.data.GlassParams
import com.liferlighdow.iteration.data.LauncherConfig
import com.liferlighdow.iteration.data.LauncherSettings
import com.liferlighdow.iteration.utils.IconStyle
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import android.os.Environment
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun MainViewModel.exportConfigToFile(customName: String? = null, onResult: (Boolean, String?) -> Unit) {
    viewModelScope.launch(Dispatchers.IO) {
        try {
            val jsonString = exportConfig()
            val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val backupDir = File(documentsDir, "Iteration/Backup")
            if (!backupDir.exists()) backupDir.mkdirs()
            
            val baseName = if (customName.isNullOrBlank()) {
                "backup_${System.currentTimeMillis()}"
            } else {
                customName.substringBeforeLast(".")
            }
            val fileName = "$baseName.iteration"
            
            val file = File(backupDir, fileName)
            if (file.exists()) {
                withContext(Dispatchers.Main) {
                    onResult(false, "EXISTS")
                }
                return@launch
            }
            
            java.util.zip.ZipOutputStream(FileOutputStream(file)).use { zos ->
                // 1. config.json
                zos.putNextEntry(java.util.zip.ZipEntry("config.json"))
                zos.write(jsonString.toByteArray())
                zos.closeEntry()
                
                // 2. Wallpapers (Iteration/Wallpaper)
                val wallpaperDir = File(documentsDir, "Iteration/Wallpaper")
                if (wallpaperDir.exists() && wallpaperDir.isDirectory) {
                    zipDirectory(wallpaperDir, "Wallpaper", zos)
                }
                
                // 3. Processed Icons (cache/processed_icons)
                val iconsDir = File(getApplication<android.app.Application>().cacheDir, "processed_icons")
                if (iconsDir.exists() && iconsDir.isDirectory) {
                    zipDirectory(iconsDir, "icons", zos)
                }
            }
            
            withContext(Dispatchers.Main) {
                onResult(true, file.absolutePath)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            withContext(Dispatchers.Main) {
                onResult(false, e.message)
            }
        }
    }
}

private fun zipDirectory(dir: File, baseEntryName: String, zos: java.util.zip.ZipOutputStream) {
    val files = dir.listFiles() ?: return
    for (file in files) {
        if (file.isDirectory) {
            zipDirectory(file, "$baseEntryName/${file.name}", zos)
        } else {
            val entryName = "$baseEntryName/${file.name}"
            zos.putNextEntry(java.util.zip.ZipEntry(entryName))
            file.inputStream().use { it.copyTo(zos) }
            zos.closeEntry()
        }
    }
}

fun MainViewModel.deleteBackupFile(file: File, onResult: (Boolean) -> Unit) {
    viewModelScope.launch(Dispatchers.IO) {
        val deleted = try { file.delete() } catch (e: Exception) { false }
        withContext(Dispatchers.Main) { onResult(deleted) }
    }
}

fun MainViewModel.renameBackupFile(file: File, newName: String, onResult: (Boolean, String?) -> Unit) {
    viewModelScope.launch(Dispatchers.IO) {
        try {
            val ext = if (file.name.endsWith(".json", true)) ".json" else ".iteration"
            val name = if (newName.endsWith(".json", true) || newName.endsWith(".iteration", true) || newName.endsWith(".zip", true)) {
                newName
            } else {
                "$newName$ext"
            }
            val newFile = File(file.parentFile, name)
            if (newFile.exists()) {
                withContext(Dispatchers.Main) { onResult(false, "EXISTS") }
                return@launch
            }
            val renamed = file.renameTo(newFile)
            withContext(Dispatchers.Main) { onResult(renamed, if (renamed) null else "FAILED") }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) { onResult(false, e.message) }
        }
    }
}

fun MainViewModel.importConfigFromFile(file: File): Boolean {
    return try {
        if (file.name.endsWith(".json", ignoreCase = true)) {
            val jsonStr = file.readText()
            importConfig(jsonStr)
        } else {
            val documentsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS)
            val wallpaperDir = File(documentsDir, "Iteration/Wallpaper")
            val iconsDir = File(getApplication<android.app.Application>().cacheDir, "processed_icons")
            
            java.util.zip.ZipFile(file).use { zip ->
                val entries = zip.entries()
                var configJson: String? = null
                
                while (entries.hasMoreElements()) {
                    val entry = entries.nextElement()
                    if (entry.name == "config.json") {
                        configJson = zip.getInputStream(entry).bufferedReader().use { it.readText() }
                    } else if (entry.name.startsWith("Wallpaper/")) {
                        val outFile = File(documentsDir, "Iteration/${entry.name}")
                        if (entry.isDirectory) {
                            outFile.mkdirs()
                        } else {
                            outFile.parentFile?.mkdirs()
                            zip.getInputStream(entry).use { input ->
                                FileOutputStream(outFile).use { output ->
                                    input.copyTo(output)
                                }
                            }
                        }
                    } else if (entry.name.startsWith("icons/")) {
                        val relativePath = entry.name.removePrefix("icons/")
                        val outFile = File(iconsDir, relativePath)
                        if (entry.isDirectory) {
                            outFile.mkdirs()
                        } else {
                            outFile.parentFile?.mkdirs()
                            zip.getInputStream(entry).use { input ->
                                FileOutputStream(outFile).use { output ->
                                    input.copyTo(output)
                                }
                            }
                        }
                    }
                }
                
                if (configJson != null) {
                    val success = importConfig(configJson)
                    if (success) {
                        loadWallpaperPresets()
                    }
                    success
                } else {
                    false
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

fun MainViewModel.exportConfig(): String {
    val config = LauncherConfig(
        settings = LauncherSettings(
            themedIcons = _isThemedIconsEnabled.value,
            liquidGlassEnabled = _isLiquidGlassEnabled.value,
            liquidGlassDock = _isLiquidGlassDockEnabled.value,
            liquidGlassHomeFolder = _isLiquidGlassHomeFolderEnabled.value,
            liquidGlassAppLibraryFolder = _isLiquidGlassAppLibraryFolderEnabled.value,
            liquidGlassGlobalSearch = _isLiquidGlassGlobalSearchEnabled.value,
            liquidGlassAppLibrarySearch = _isLiquidGlassAppLibrarySearchEnabled.value,
            liquidGlassWidgets = _isLiquidGlassWidgetsEnabled.value,
            liquidGlassMinusOneWidget = _isLiquidGlassMinusOneWidgetEnabled.value,
            liquidGlassMinusOneSearch = _isLiquidGlassMinusOneSearchEnabled.value,
            liquidGlassMinusOneButton = _isLiquidGlassMinusOneButtonEnabled.value,
            networkAccessEnabled = _isNetworkAccessEnabled.value,
            showMinusOne = _showMinusOnePage.value,
            showMinusOneSearch = _showMinusOneSearch.value,
            showAppLibrary = _showAppLibrary.value,
            appCollectionMode = _appCollectionMode.value,
            smartLibrarySorting = _smartLibrarySorting.value,
            drawerBackgroundAlpha = _drawerBackgroundAlpha.value,
            drawerVerticalSpacing = _drawerVerticalSpacing.value,
            drawerSearchBarPosition = _drawerSearchBarPosition.value,
            drawerStyle = _drawerStyle.value,
            iconStyle = _iconStyle.value,
            iconShape = _iconShape.value,
            libraryShape = _libraryShape.value,
            iconCornerRadius = _iconCornerRadius.value,
            libraryCornerRadius = _libraryCornerRadius.value,
            searchEngineUrl = _searchEngineUrl.value,
            searchKeywordsEnabled = _searchKeywordsEnabled.value,
            searchCalculatorEnabled = _searchCalculatorEnabled.value,
            searchUnitConvEnabled = _searchUnitConvEnabled.value,
            searchCurrencyConvEnabled = _searchCurrencyConvEnabled.value,
            searchFilesEnabled = _searchFilesEnabled.value,
            searchQuickSettingsEnabled = _searchQuickSettingsEnabled.value,
            autoAddAppsToHome = _autoAddAppsToHome.value,
            showStatusBar = _showStatusBar.value,
            showNavigationBar = _showNavigationBar.value,
            pageSize = pageSize,
            actionMode = _actionMode.value,
            themeMode = _themeMode.value,
            appLanguage = _appLanguage.value,
            amoledBlack = _isAmoledBlack.value,
            iconPackPackage = _iconPackPackage.value,
            password = getPassword() ?: "",
            iconScale = _iconScale.value,
            dockIconScale = _dockIconScale.value,
            dockIconCount = _dockIconCount.value,
            iconSizePx = _iconSizePx.value,
            desktopRows = _desktopRows.value,
            desktopColumns = _desktopColumns.value,
            hideAppLabel = _hideAppLabel.value,
            dockStyle = _dockStyle.value,
            dockTheme = _dockTheme.value,
            dockCustomColor = _dockCustomColor.value,
            dockOpacity = _dockOpacity.value,

            dockCornerRadius = _dockCornerRadius.value,
            dockOffset = _dockOffset.value,
            iconCacheSize = _iconCacheSize.value,
            updateCheckInterval = _updateCheckInterval.value,
            isDesktopLocked = _isDesktopLocked.value,
            blankSpaceLongPressMode = _blankSpaceLongPressMode.value,
            isFreeGridEnabled = _isFreeGridEnabled.value,
            isMaterialYouEnabled = _isMaterialYouEnabled.value,
            dynamicCalendarEnabled = _isDynamicCalendarEnabled.value,
            dynamicClockEnabled = _isDynamicClockEnabled.value,
            legacyIconUniform = _isLegacyIconUniformEnabled.value,
            nightlyCleanupEnabled = _isNightlyCleanupEnabled.value,
            provisionedBlurEnabled = _isProvisionedBlurEnabled.value,
            provisionedBlurDock = _isProvisionedBlurDockEnabled.value,
            provisionedBlurFolder = _isProvisionedBlurFolderEnabled.value,
            provisionedBlurSearch = _isProvisionedBlurSearchEnabled.value,
            provisionedBlurWidgets = _isProvisionedBlurWidgetsEnabled.value,
            provisionedBlurButton = _isProvisionedBlurButtonEnabled.value,
            provisionedBlurAppIcon = _isProvisionedBlurAppIconEnabled.value,
            builtinIconSelectedPackages = _builtinIconSelectedPackages.value.filterNotNull().toSet(),
            liquidGlassComponentConfigs = _liquidGlassComponentConfigs.value,
            pagerSnapThreshold = _pagerSnapThreshold.value,
            pagerDampingRatio = _pagerDampingRatio.value,
            pageTransition = _pageTransition.value,
            useVNaviForPwa = _useVNaviForPwa.value,
            emojiWallpaperText = _emojiWallpaperText.value,
            customWallpaperColor = _customWallpaperColor.value,
            favoriteWallpaperColors = _favoriteWallpaperColors.value,
            homeMenuOptions = _homeMenuOptions.value.filterNotNull().toSet(),
            desktopMenuOptions = _desktopMenuOptions.value.filterNotNull().toSet(),
            currentWallpaperPresetName = _currentWallpaperPresetName.value,
            glassParams = GlassParams(
                blur = _liquidGlassBlur.value,
                refractionHeight = _liquidGlassRefractionHeight.value,
                refractionAmount = _liquidGlassRefractionAmount.value,
                chromaticAberration = _liquidGlassChromaticAberration.value,
                colorAdjustmentEnabled = _liquidGlassColorAdjustmentEnabled.value,
                hue = _liquidGlassHue.value,
                saturation = _liquidGlassSaturation.value,
                brightness = _liquidGlassBrightness.value,
                alpha = _liquidGlassAlpha.value
            ),
            gestures = GestureSettings(
                doubleTapAction = _doubleTapAction.value,
                doubleTapApp = _doubleTapApp.value,
                swipeUpAction = _swipeUpAction.value,
                swipeUpApp = _swipeUpApp.value,
                swipeDownAction = _swipeDownAction.value,
                swipeDownApp = _swipeDownApp.value,
                isSwipeDownSplit = _isSwipeDownSplit.value,
                swipeDownLeftAction = _swipeDownLeftAction.value,
                swipeDownLeftApp = _swipeDownLeftApp.value,
                swipeDownRightAction = _swipeDownRightAction.value,
                swipeDownRightApp = _swipeDownRightApp.value,
                longPressAction = _longPressAction.value,
                longPressApp = _longPressApp.value,
                twoFingerSwipeUpAction = _twoFingerSwipeUpAction.value,
                twoFingerSwipeUpApp = _twoFingerSwipeUpApp.value,
                twoFingerSwipeDownAction = _twoFingerSwipeDownAction.value,
                twoFingerSwipeDownApp = _twoFingerSwipeDownApp.value
            ),
            customIconSettings = CustomIconSettings(
                bgColor = _customIconBgColor.value,
                fgColor = _customIconFgColor.value,
                useOriginal = _customIconUseOriginal.value,
                useOriginalBg = _customIconUseOriginalBg.value,
                useDominantColor = _customIconUseDominantColor.value,
                useDominantFgColor = _customIconUseDominantFgColor.value,
                hue = _customIconHue.value,
                saturation = _customIconSaturation.value,
                brightness = _customIconBrightness.value,
                fgHue = _customIconFgHue.value,
                fgSaturation = _customIconFgSaturation.value,
                fgBrightness = _customIconFgBrightness.value,
                iconPackPackage = _customIconPackPackage.value
            )
        ),
        layout = _pages.value,
        dock = _dockPackageNames.value,
        dockItems = _dockItems.value,
        minusOneWidgets = _minusOneWidgets.value,
        favorites = _favoritePackages.value.filterNotNull().toSet(),
        hiddenApps = hiddenPackages,
        customLabels = customLabels,
        customCategories = customCategories,
        userCategories = _userCategories.value,
        categoryRenames = categoryRenames,
        excludedThemed = _excludedThemedPackages.value.filterNotNull().toSet(),
        pwaApps = _pwaApps.value,
        launchCounts = prefs.getString("launch_counts", "") ?: ""
    )

    return ConfigSerializer.exportConfig(config)
}

fun MainViewModel.importConfig(jsonString: String): Boolean {
    val config = ConfigSerializer.deserializeConfig(jsonString) ?: return false
    return try {
        applyConfig(config)
        loadWallpaperPresets()
        val presetName = config.settings.currentWallpaperPresetName
        if (presetName.isNotBlank()) {
            _currentWallpaperPresetName.value = presetName
            prefs.edit().putString("current_wallpaper_preset", presetName).apply()
            val targetPreset = _wallpaperPresets.value.find { it.name == presetName }
            if (targetPreset != null) {
                _activeWallpaperMediaType.value = targetPreset.mediaType
                _activeWallpaperMediaPath.value = targetPreset.mediaPath
                prefs.edit().putString("active_wallpaper_media_type", targetPreset.mediaType).apply()
                prefs.edit().putString("active_wallpaper_media_path", targetPreset.mediaPath ?: "").apply()
                updateBlurredWallpaper()
                _wallpaperUpdateSignal.value = System.currentTimeMillis()
            }
        }
        true
    } catch (e: Exception) {
        e.printStackTrace()
        false
    }
}

fun MainViewModel.applyConfig(config: LauncherConfig) {
    val settings = config.settings
    
    // 1. 恢復基礎設定 - 直接操作 State 與 Prefs，避免觸發多個 loadApps
    val resolvedStyle = if (settings.iconStyle == IconStyle.STANDARD && settings.themedIcons) IconStyle.THEMED else settings.iconStyle
    _isThemedIconsEnabled.value = (resolvedStyle == IconStyle.THEMED) || settings.themedIcons
    _isLiquidGlassEnabled.value = settings.liquidGlassEnabled
    _isLiquidGlassDockEnabled.value = settings.liquidGlassDock
    _isLiquidGlassHomeFolderEnabled.value = settings.liquidGlassHomeFolder
    _isLiquidGlassAppLibraryFolderEnabled.value = settings.liquidGlassAppLibraryFolder
    _isLiquidGlassGlobalSearchEnabled.value = settings.liquidGlassGlobalSearch
    _isLiquidGlassAppLibrarySearchEnabled.value = settings.liquidGlassAppLibrarySearch
    _isLiquidGlassWidgetsEnabled.value = settings.liquidGlassWidgets
    _isLiquidGlassMinusOneWidgetEnabled.value = settings.liquidGlassMinusOneWidget
    _isLiquidGlassMinusOneSearchEnabled.value = settings.liquidGlassMinusOneSearch
    _isLiquidGlassMinusOneButtonEnabled.value = settings.liquidGlassMinusOneButton
    _isNetworkAccessEnabled.value = settings.networkAccessEnabled
    _showMinusOnePage.value = settings.showMinusOne
    _showMinusOneSearch.value = settings.showMinusOneSearch
    _appCollectionMode.value = settings.appCollectionMode
    _smartLibrarySorting.value = settings.smartLibrarySorting
    _showAppLibrary.value = (settings.appCollectionMode == AppCollectionMode.APP_LIBRARY)
    _drawerBackgroundAlpha.value = settings.drawerBackgroundAlpha
    _drawerVerticalSpacing.value = settings.drawerVerticalSpacing
    _drawerSearchBarPosition.value = settings.drawerSearchBarPosition
    _drawerStyle.value = settings.drawerStyle
    _autoAddAppsToHome.value = settings.autoAddAppsToHome
    _showStatusBar.value = settings.showStatusBar
    _showNavigationBar.value = settings.showNavigationBar
    
    _searchKeywordsEnabled.value = settings.searchKeywordsEnabled
    _searchCalculatorEnabled.value = settings.searchCalculatorEnabled
    _searchUnitConvEnabled.value = settings.searchUnitConvEnabled
    _searchCurrencyConvEnabled.value = settings.searchCurrencyConvEnabled
    _searchFilesEnabled.value = settings.searchFilesEnabled
    _searchQuickSettingsEnabled.value = settings.searchQuickSettingsEnabled
    
    prefs.edit().apply {
        putBoolean("themed_icons", settings.themedIcons || resolvedStyle == IconStyle.THEMED)
        putBoolean("liquid_glass_enabled", settings.liquidGlassEnabled)
        putBoolean("liquid_glass_dock", settings.liquidGlassDock)
        putBoolean("liquid_glass_home_folder", settings.liquidGlassHomeFolder)
        putBoolean("liquid_glass_app_library_folder", settings.liquidGlassAppLibraryFolder)
        putBoolean("liquid_glass_global_search", settings.liquidGlassGlobalSearch)
        putBoolean("liquid_glass_app_library_search", settings.liquidGlassAppLibrarySearch)
        putBoolean("liquid_glass_widgets", settings.liquidGlassWidgets)
        putBoolean("liquid_glass_minus_one_widget", settings.liquidGlassMinusOneWidget)
        putBoolean("liquid_glass_minus_one_search", settings.liquidGlassMinusOneSearch)
        putBoolean("liquid_glass_minus_one_button", settings.liquidGlassMinusOneButton)
        putBoolean("network_access_enabled", settings.networkAccessEnabled)
        putBoolean("show_minus_one", settings.showMinusOne)
        putBoolean("show_minus_one_search", settings.showMinusOneSearch)
        putBoolean("show_app_library", settings.showAppLibrary)
        putString("app_collection_mode", settings.appCollectionMode.name)
        putBoolean("smart_library_sorting", settings.smartLibrarySorting)
        putFloat("drawer_background_alpha", settings.drawerBackgroundAlpha)
        putFloat("drawer_vertical_spacing", settings.drawerVerticalSpacing)
        putString("drawer_search_bar_position", settings.drawerSearchBarPosition.name)
        putString("drawer_style", settings.drawerStyle.name)
        putBoolean("auto_add_apps_to_home", settings.autoAddAppsToHome)
        putBoolean("show_status_bar", settings.showStatusBar)
        putBoolean("show_navigation_bar", settings.showNavigationBar)
        
        putBoolean("search_keywords_enabled", settings.searchKeywordsEnabled)
        putBoolean("search_calculator_enabled", settings.searchCalculatorEnabled)
        putBoolean("search_unit_conv_enabled", settings.searchUnitConvEnabled)
        putBoolean("search_currency_conv_enabled", settings.searchCurrencyConvEnabled)
        putBoolean("search_files_enabled", settings.searchFilesEnabled)
        putBoolean("search_quick_settings_enabled", settings.searchQuickSettingsEnabled)
        
        putInt("icon_size_px", settings.iconSizePx)
        putFloat("icon_scale", settings.iconScale)
        putFloat("dock_icon_scale", settings.dockIconScale.coerceIn(0.8f, 1.2f))
        putInt("dock_icon_count", settings.dockIconCount.let { if (it == 5) 5 else 4 })
        putInt("desktop_rows", settings.desktopRows)
        putInt("desktop_columns", settings.desktopColumns.let { if (it == 5) 5 else 4 })
        putBoolean("hide_app_label", settings.hideAppLabel)
        putString("dock_style", settings.dockStyle.name)
        putString("dock_theme", settings.dockTheme.name)
        putInt("dock_custom_color", settings.dockCustomColor)
        putFloat("dock_opacity", settings.dockOpacity)

        putFloat("dock_corner_radius", settings.dockCornerRadius)
        putFloat("dock_offset", settings.dockOffset)
        putInt("icon_cache_size", settings.iconCacheSize)
        putInt("update_check_interval", settings.updateCheckInterval)
        putBoolean("is_desktop_locked", settings.isDesktopLocked)
        putString("blank_space_long_press_mode", settings.blankSpaceLongPressMode.name)
        putBoolean("is_free_grid_enabled", settings.isFreeGridEnabled)
        putBoolean("material_you_enabled", settings.isMaterialYouEnabled)
        putBoolean("dynamic_calendar_enabled", settings.dynamicCalendarEnabled)
        putBoolean("dynamic_clock_enabled", settings.dynamicClockEnabled)
        putBoolean("legacy_icon_uniform", settings.legacyIconUniform)
        putBoolean("nightly_cleanup_enabled", settings.nightlyCleanupEnabled)
        putBoolean("provisioned_blur_enabled", settings.provisionedBlurEnabled)
        putBoolean("provisioned_blur_dock", settings.provisionedBlurDock)
        putBoolean("provisioned_blur_folder", settings.provisionedBlurFolder)
        putBoolean("provisioned_blur_search", settings.provisionedBlurSearch)
        putBoolean("provisioned_blur_widgets", settings.provisionedBlurWidgets)
        putBoolean("provisioned_blur_button", settings.provisionedBlurButton)
        putBoolean("provisioned_blur_app_icon", settings.provisionedBlurAppIcon)
        putStringSet("builtin_icon_selected_packages", settings.builtinIconSelectedPackages)
        putString("liquid_glass_component_configs", kotlinx.serialization.json.Json.encodeToString(kotlinx.serialization.serializer(), settings.liquidGlassComponentConfigs))
        putFloat("pager_snap_threshold", settings.pagerSnapThreshold)
        putFloat("pager_damping_ratio", settings.pagerDampingRatio)
        putString("page_transition", settings.pageTransition.name)
        putBoolean("use_vnavi_for_pwa", settings.useVNaviForPwa)

        putString("action_mode", settings.actionMode.name)
        putString("icon_style", settings.iconStyle.name)
        putString("icon_shape", settings.iconShape.name)
        putString("library_shape", settings.libraryShape.name)
        putFloat("icon_corner_radius", settings.iconCornerRadius)
        putFloat("library_corner_radius", settings.libraryCornerRadius)
        putString("search_engine_url", settings.searchEngineUrl)
        putInt("page_size", settings.pageSize)
        putString("password", settings.password)
        
        putFloat("liquid_glass_blur", settings.glassParams.blur)
        putFloat("liquid_glass_refraction_height", settings.glassParams.refractionHeight)
        putFloat("liquid_glass_refraction_amount", settings.glassParams.refractionAmount)
        putBoolean("liquid_glass_chromatic_aberration", settings.glassParams.chromaticAberration)
        putBoolean("liquid_glass_color_adjustment_enabled", settings.glassParams.colorAdjustmentEnabled)
        putFloat("liquid_glass_hue", settings.glassParams.hue)
        putFloat("liquid_glass_saturation", settings.glassParams.saturation)
        putFloat("liquid_glass_brightness", settings.glassParams.brightness)
        putFloat("liquid_glass_alpha", settings.glassParams.alpha)
        
        putString("double_tap_action", settings.gestures.doubleTapAction.name)
        putString("swipe_up_action", settings.gestures.swipeUpAction.name)
        putString("swipe_down_action", settings.gestures.swipeDownAction.name)
        putBoolean("is_swipe_down_split", settings.gestures.isSwipeDownSplit)
        putString("swipe_down_left_action", settings.gestures.swipeDownLeftAction.name)
        putString("swipe_down_right_action", settings.gestures.swipeDownRightAction.name)
        putString("long_press_action", settings.gestures.longPressAction.name)
        putString("two_finger_swipe_up_action", settings.gestures.twoFingerSwipeUpAction.name)
        putString("two_finger_swipe_down_action", settings.gestures.twoFingerSwipeDownAction.name)
        
        putString("double_tap_app", settings.gestures.doubleTapApp)
        putString("swipe_up_app", settings.gestures.swipeUpApp)
        putString("swipe_down_app", settings.gestures.swipeDownApp)
        putString("swipe_down_left_app", settings.gestures.swipeDownLeftApp)
        putString("swipe_down_right_app", settings.gestures.swipeDownRightApp)
        putString("long_press_app", settings.gestures.longPressApp)
        putString("two_finger_swipe_up_app", settings.gestures.twoFingerSwipeUpApp)
        putString("two_finger_swipe_down_app", settings.gestures.twoFingerSwipeDownApp)
        
        putString("icon_pack_package", settings.iconPackPackage)
        putString("theme_mode", settings.themeMode.name)
        putString("app_language", settings.appLanguage)
        putBoolean("amoled_black", settings.amoledBlack)
        
        putInt("custom_icon_bg_color", settings.customIconSettings.bgColor)
        putInt("custom_icon_fg_color", settings.customIconSettings.fgColor)
        putBoolean("custom_icon_use_original", settings.customIconSettings.useOriginal)
        putBoolean("custom_icon_use_original_bg", settings.customIconSettings.useOriginalBg)
        putBoolean("custom_icon_use_dominant_color", settings.customIconSettings.useDominantColor)
        putBoolean("custom_icon_use_dominant_fg_color", settings.customIconSettings.useDominantFgColor)
        putFloat("custom_icon_hue", settings.customIconSettings.hue)
        putFloat("custom_icon_saturation", settings.customIconSettings.saturation)
        putFloat("custom_icon_brightness", settings.customIconSettings.brightness)
        putFloat("custom_icon_fg_hue", settings.customIconSettings.fgHue)
        putFloat("custom_icon_fg_saturation", settings.customIconSettings.fgSaturation)
        putFloat("custom_icon_fg_brightness", settings.customIconSettings.fgBrightness)
        putString("custom_icon_pack_package", settings.customIconSettings.iconPackPackage)
        
        putString("emoji_wallpaper_text", settings.emojiWallpaperText)
        putInt("custom_wallpaper_color", settings.customWallpaperColor)
        putString("favorite_wallpaper_colors", settings.favoriteWallpaperColors.joinToString(","))
        putString("current_wallpaper_preset", settings.currentWallpaperPresetName)
        
        putStringSet("favorite_packages", config.favorites)
        putStringSet("excluded_themed_packages", config.excludedThemed)
        putStringSet("home_menu_options", settings.homeMenuOptions)
        putStringSet("desktop_menu_options", settings.desktopMenuOptions)
        putStringSet("hidden_apps", config.hiddenApps)
    }.apply()

    _currentWallpaperPresetName.value = settings.currentWallpaperPresetName

    _actionMode.value = settings.actionMode
    _iconStyle.value = resolvedStyle
    _iconShape.value = settings.iconShape
    _libraryShape.value = settings.libraryShape
    _iconCornerRadius.value = settings.iconCornerRadius
    _libraryCornerRadius.value = settings.libraryCornerRadius
    _searchEngineUrl.value = settings.searchEngineUrl
    pageSize = settings.pageSize
    _themeMode.value = settings.themeMode
    _appLanguage.value = settings.appLanguage
    _isAmoledBlack.value = settings.amoledBlack
    _iconPackPackage.value = settings.iconPackPackage
    
    _iconSizePx.value = settings.iconSizePx
    _iconScale.value = settings.iconScale
    _dockIconScale.value = settings.dockIconScale.coerceIn(0.8f, 1.2f)
    _dockIconCount.value = settings.dockIconCount.let { if (it == 5) 5 else 4 }
    _desktopRows.value = settings.desktopRows
    _desktopColumns.value = settings.desktopColumns.let { if (it == 5) 5 else 4 }
    _hideAppLabel.value = settings.hideAppLabel
    _dockStyle.value = settings.dockStyle
    _dockTheme.value = settings.dockTheme
    _dockCustomColor.value = settings.dockCustomColor
    _dockOpacity.value = settings.dockOpacity

    _dockCornerRadius.value = settings.dockCornerRadius
    _dockOffset.value = settings.dockOffset
    _iconCacheSize.value = settings.iconCacheSize
    _updateCheckInterval.value = settings.updateCheckInterval
    _isDesktopLocked.value = settings.isDesktopLocked
    _blankSpaceLongPressMode.value = settings.blankSpaceLongPressMode
    _isFreeGridEnabled.value = settings.isFreeGridEnabled
    _isMaterialYouEnabled.value = settings.isMaterialYouEnabled
    _isDynamicCalendarEnabled.value = settings.dynamicCalendarEnabled
    _isDynamicClockEnabled.value = settings.dynamicClockEnabled
    _isLegacyIconUniformEnabled.value = settings.legacyIconUniform
    _isNightlyCleanupEnabled.value = settings.nightlyCleanupEnabled
    _isProvisionedBlurEnabled.value = settings.provisionedBlurEnabled
    _isProvisionedBlurDockEnabled.value = settings.provisionedBlurDock
    _isProvisionedBlurFolderEnabled.value = settings.provisionedBlurFolder
    _isProvisionedBlurSearchEnabled.value = settings.provisionedBlurSearch
    _isProvisionedBlurWidgetsEnabled.value = settings.provisionedBlurWidgets
    _isProvisionedBlurButtonEnabled.value = settings.provisionedBlurButton
    _isProvisionedBlurAppIconEnabled.value = settings.provisionedBlurAppIcon
    _builtinIconSelectedPackages.value = settings.builtinIconSelectedPackages
    _liquidGlassComponentConfigs.value = settings.liquidGlassComponentConfigs
    _pagerSnapThreshold.value = settings.pagerSnapThreshold
    _pagerDampingRatio.value = settings.pagerDampingRatio
    _pageTransition.value = settings.pageTransition
    _useVNaviForPwa.value = settings.useVNaviForPwa

    _liquidGlassBlur.value = settings.glassParams.blur
    _liquidGlassRefractionHeight.value = settings.glassParams.refractionHeight
    _liquidGlassRefractionAmount.value = settings.glassParams.refractionAmount
    _liquidGlassChromaticAberration.value = settings.glassParams.chromaticAberration
    _liquidGlassColorAdjustmentEnabled.value = settings.glassParams.colorAdjustmentEnabled
    _liquidGlassHue.value = settings.glassParams.hue
    _liquidGlassSaturation.value = settings.glassParams.saturation
    _liquidGlassBrightness.value = settings.glassParams.brightness
    _liquidGlassAlpha.value = settings.glassParams.alpha

    _doubleTapAction.value = settings.gestures.doubleTapAction
    _swipeUpAction.value = settings.gestures.swipeUpAction
    _swipeDownAction.value = settings.gestures.swipeDownAction
    _isSwipeDownSplit.value = settings.gestures.isSwipeDownSplit
    _swipeDownLeftAction.value = settings.gestures.swipeDownLeftAction
    _swipeDownRightAction.value = settings.gestures.swipeDownRightAction
    _longPressAction.value = settings.gestures.longPressAction
    _twoFingerSwipeUpAction.value = settings.gestures.twoFingerSwipeUpAction
    _twoFingerSwipeDownAction.value = settings.gestures.twoFingerSwipeDownAction
    
    _doubleTapApp.value = settings.gestures.doubleTapApp
    _swipeUpApp.value = settings.gestures.swipeUpApp
    _swipeDownApp.value = settings.gestures.swipeDownApp
    _swipeDownLeftApp.value = settings.gestures.swipeDownLeftApp
    _swipeDownRightApp.value = settings.gestures.swipeDownRightApp
    _longPressApp.value = settings.gestures.longPressApp
    _twoFingerSwipeUpApp.value = settings.gestures.twoFingerSwipeUpApp
    _twoFingerSwipeDownApp.value = settings.gestures.twoFingerSwipeDownApp

    _customIconBgColor.value = settings.customIconSettings.bgColor
    _customIconFgColor.value = settings.customIconSettings.fgColor
    _customIconUseOriginal.value = settings.customIconSettings.useOriginal
    _customIconUseOriginalBg.value = settings.customIconSettings.useOriginalBg
    _customIconUseDominantColor.value = settings.customIconSettings.useDominantColor
    _customIconUseDominantFgColor.value = settings.customIconSettings.useDominantFgColor
    _customIconHue.value = settings.customIconSettings.hue
    _customIconSaturation.value = settings.customIconSettings.saturation
    _customIconBrightness.value = settings.customIconSettings.brightness
    _customIconFgHue.value = settings.customIconSettings.fgHue
    _customIconFgSaturation.value = settings.customIconSettings.fgSaturation
    _customIconFgBrightness.value = settings.customIconSettings.fgBrightness
    _customIconFgHue.value = settings.customIconSettings.fgHue
    _customIconFgSaturation.value = settings.customIconSettings.fgSaturation
    _customIconFgBrightness.value = settings.customIconSettings.fgBrightness
    _customIconPackPackage.value = settings.customIconSettings.iconPackPackage

    _emojiWallpaperText.value = settings.emojiWallpaperText
    _customWallpaperColor.value = settings.customWallpaperColor
    _favoriteWallpaperColors.value = settings.favoriteWallpaperColors

    _favoritePackages.value = config.favorites
    _excludedThemedPackages.value = config.excludedThemed
    _homeMenuOptions.value = settings.homeMenuOptions
    _desktopMenuOptions.value = settings.desktopMenuOptions
    
    hiddenPackages.clear()
    hiddenPackages.addAll(config.hiddenApps)

    customLabels.clear()
    customLabels.putAll(config.customLabels)
    val labelsJson = JSONObject()
    customLabels.forEach { (k, v) -> labelsJson.put(k, v) }
    prefs.edit().putString("custom_labels_json", labelsJson.toString()).apply()

    customCategories.clear()
    customCategories.putAll(config.customCategories)
    saveCustomCategories()

    _userCategories.value = config.userCategories
    saveUserCategories(config.userCategories)

    categoryRenames.clear()
    categoryRenames.putAll(config.categoryRenames)
    saveCategoryRenames()

    // 3. 恢復負一屏小工具
    _minusOneWidgets.value = config.minusOneWidgets
    saveWidgets(config.minusOneWidgets)

    // 4. 恢復佈局
    val layoutArray = JSONArray()
    config.layout.forEach { page ->
        val pageArray = JSONArray()
        page.forEach { item ->
            pageArray.put(ConfigSerializer.serializeAppModel(item))
        }
        layoutArray.put(pageArray)
    }
    prefs.edit().putString("launcher_layout_v3", layoutArray.toString()).apply()

    // 5. 恢復 Dock & Stats
    if (config.dockItems.isNotEmpty()) {
        _dockItems.value = config.dockItems
        saveDock()
    } else {
        _dockPackageNames.value = config.dock
        prefs.edit().putString("dock_packages", config.dock.joinToString(",")).apply()
    }
    
    // 5.1 恢復 PWA Apps
    if (config.pwaApps.isNotEmpty()) {
        _pwaApps.value = config.pwaApps
        savePwaApps()
    }

    prefs.edit().putString("launch_counts", config.launchCounts).apply()

    // 6. 恢復純色/Emoji 桌布 (如果有)
    if (settings.customWallpaperColor != 0) {
        val color = settings.customWallpaperColor
        val emoji = settings.emojiWallpaperText
        val bitmap = android.graphics.Bitmap.createBitmap(1, 1, android.graphics.Bitmap.Config.ARGB_8888).apply {
            eraseColor(color)
        }
        // 注意：這裡我們預設恢復為 Lite 模式或純色模式，因為 Full 模式的大圖不在備份中
        setEmojiWallpaperText(emoji)
        setCustomWallpaper(bitmap)
    }

    // 最後清空快取並統一加載一次
    iconCache.evictAll()
    loadApps()
}
