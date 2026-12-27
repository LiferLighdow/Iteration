package com.liferlighdow.iteration.viewmodel

import android.content.pm.PackageManager
import android.widget.Toast
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.utils.LocaleHelper
import androidx.lifecycle.viewModelScope
import com.liferlighdow.iteration.utils.ActionMode
import com.liferlighdow.iteration.utils.GestureAction
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.utils.IconStyle
import com.liferlighdow.iteration.ui.DockStyle
import com.liferlighdow.iteration.ui.DockTheme
import com.liferlighdow.iteration.ui.ThemeMode
import com.liferlighdow.iteration.data.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import com.liferlighdow.iteration.service.UpdateCheckWorker
import com.liferlighdow.iteration.service.NightlyCleanupWorker
import androidx.work.*
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import rikka.shizuku.Shizuku


fun MainViewModel.setEditMode(enabled: Boolean) {
    _isEditMode.value = enabled
}

fun MainViewModel.setDoubleTapAction(action: GestureAction) {
    _doubleTapAction.value = action
    prefs.edit().putString("double_tap_action", action.name).apply()
}

fun MainViewModel.setActionMode(mode: ActionMode) {
    var finalMode = mode
    if (android.os.Build.VERSION.SDK_INT < 24 && mode == ActionMode.SHIZUKU) {
        finalMode = ActionMode.ACCESSIBILITY
    } else if (android.os.Build.VERSION.SDK_INT < 26 && mode == ActionMode.DHIZUKU) {
        finalMode = ActionMode.ACCESSIBILITY
    }
    _actionMode.value = finalMode
    prefs.edit().putString("action_mode", finalMode.name).apply()
}

fun MainViewModel.requestRootAccess(onResult: (Boolean) -> Unit) {
    viewModelScope.launch(Dispatchers.IO) {
        val success = try {
            val process = Runtime.getRuntime().exec("su")
            process.outputStream.write("exit\n".toByteArray())
            process.outputStream.flush()
            process.waitFor() == 0
        } catch (e: Exception) {
            false
        }
        withContext(Dispatchers.Main) {
            onResult(success)
        }
    }
}

fun MainViewModel.checkShizukuPermission(): Boolean {
    if (android.os.Build.VERSION.SDK_INT < 24) return false
    return try {
        if (Shizuku.pingBinder()) {
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED
        } else false
    } catch (e: Exception) { false }
}

fun MainViewModel.setSwipeUpAction(action: GestureAction) {
    _swipeUpAction.value = action
    prefs.edit().putString("swipe_up_action", action.name).apply()
}

fun MainViewModel.setDoubleTapApp(packageName: String) {
    _doubleTapApp.value = packageName
    prefs.edit().putString("double_tap_app", packageName).apply()
}

fun MainViewModel.setSwipeUpApp(packageName: String) {
    _swipeUpApp.value = packageName
    prefs.edit().putString("swipe_up_app", packageName).apply()
}

fun MainViewModel.setSwipeDownAction(action: GestureAction) {
    _swipeDownAction.value = action
    prefs.edit().putString("swipe_down_action", action.name).apply()
}

fun MainViewModel.setLongPressAction(action: GestureAction) {
    _longPressAction.value = action
    prefs.edit().putString("long_press_action", action.name).apply()
}

fun MainViewModel.setSwipeDownApp(packageName: String) {
    _swipeDownApp.value = packageName
    prefs.edit().putString("swipe_down_app", packageName).apply()
}

fun MainViewModel.setIsSwipeDownSplit(split: Boolean) {
    _isSwipeDownSplit.value = split
    val editor = prefs.edit().putBoolean("is_swipe_down_split", split)
    if (split) {
        _swipeDownAction.value = GestureAction.NONE
        editor.putString("swipe_down_action", GestureAction.NONE.name)
    }
    editor.apply()
}

fun MainViewModel.setSwipeDownLeftAction(action: GestureAction) {
    _swipeDownLeftAction.value = action
    prefs.edit().putString("swipe_down_left_action", action.name).apply()
}

fun MainViewModel.setSwipeDownRightAction(action: GestureAction) {
    _swipeDownRightAction.value = action
    prefs.edit().putString("swipe_down_right_action", action.name).apply()
}

fun MainViewModel.setSwipeDownLeftApp(packageName: String) {
    _swipeDownLeftApp.value = packageName
    prefs.edit().putString("swipe_down_left_app", packageName).apply()
}

fun MainViewModel.setSwipeDownRightApp(packageName: String) {
    _swipeDownRightApp.value = packageName
    prefs.edit().putString("swipe_down_right_app", packageName).apply()
}

fun MainViewModel.setLongPressApp(packageName: String) {
    _longPressApp.value = packageName
    prefs.edit().putString("long_press_app", packageName).apply()
}

fun MainViewModel.setDesktopLongPressTimeout(millis: Long) {
    _desktopLongPressTimeout.value = millis
    prefs.edit().putLong("desktop_long_press_timeout", millis).apply()
}

fun MainViewModel.setTwoFingerSwipeUpAction(action: GestureAction) {
    _twoFingerSwipeUpAction.value = action
    prefs.edit().putString("two_finger_swipe_up_action", action.name).apply()
}

fun MainViewModel.setTwoFingerSwipeDownAction(action: GestureAction) {
    _twoFingerSwipeDownAction.value = action
    prefs.edit().putString("two_finger_swipe_down_action", action.name).apply()
}

fun MainViewModel.resetGestures() {
    setDoubleTapAction(GestureAction.NONE)
    setSwipeUpAction(GestureAction.NONE)
    setIsSwipeDownSplit(false)
    setSwipeDownAction(GestureAction.OPEN_GLOBAL_SEARCH)
    setLongPressAction(GestureAction.OPEN_DESKTOP_MENU)
    setTwoFingerSwipeUpAction(GestureAction.NONE)
    setTwoFingerSwipeDownAction(GestureAction.NONE)
}

fun MainViewModel.applySuggestedGestures() {
    setDoubleTapAction(GestureAction.LOCK_SCREEN)
    setSwipeUpAction(GestureAction.LAUNCHER_SETTINGS)
    setIsSwipeDownSplit(true)
    setSwipeDownLeftAction(GestureAction.OPEN_GLOBAL_SEARCH)
    setSwipeDownRightAction(GestureAction.OPEN_NOTIFICATIONS)
    setLongPressAction(GestureAction.OPEN_DESKTOP_MENU)
    setTwoFingerSwipeUpAction(GestureAction.OPEN_SYSTEM_SETTINGS)
    setTwoFingerSwipeDownAction(GestureAction.NONE)
}

fun MainViewModel.setTwoFingerSwipeUpApp(packageName: String) {
    _twoFingerSwipeUpApp.value = packageName
    prefs.edit().putString("two_finger_swipe_up_app", packageName).apply()
}

fun MainViewModel.setTwoFingerSwipeDownApp(packageName: String) {
    _twoFingerSwipeDownApp.value = packageName
    prefs.edit().putString("two_finger_swipe_down_app", packageName).apply()
}

fun MainViewModel.setThemedIconsEnabled(enabled: Boolean) {
    val style = if (enabled) IconStyle.THEMED else IconStyle.STANDARD
    setIconStyle(style)
}

fun MainViewModel.setLegacyIconUniformEnabled(enabled: Boolean) {
    _isLegacyIconUniformEnabled.value = enabled
    prefs.edit().putBoolean("legacy_icon_uniform", enabled).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setIconStyle(style: IconStyle) {
    _iconStyle.value = style
    val isThemed = (style == IconStyle.THEMED)
    _isThemedIconsEnabled.value = isThemed
    prefs.edit()
        .putString("icon_style", style.name)
        .putBoolean("themed_icons", isThemed)
        .apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconBgColor(color: Int) {
    _customIconBgColor.value = color
    prefs.edit().putInt("custom_icon_bg_color", color).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconFgColor(color: Int) {
    _customIconFgColor.value = color
    prefs.edit().putInt("custom_icon_fg_color", color).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconUseOriginal(useOriginal: Boolean) {
    _customIconUseOriginal.value = useOriginal
    prefs.edit().putBoolean("custom_icon_use_original", useOriginal).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconUseOriginalBg(useOriginalBg: Boolean) {
    _customIconUseOriginalBg.value = useOriginalBg
    prefs.edit().putBoolean("custom_icon_use_original_bg", useOriginalBg).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconHue(hue: Float) {
    _customIconHue.value = hue
    prefs.edit().putFloat("custom_icon_hue", hue).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconSaturation(saturation: Float) {
    _customIconSaturation.value = saturation
    prefs.edit().putFloat("custom_icon_saturation", saturation).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconBrightness(brightness: Float) {
    _customIconBrightness.value = brightness
    prefs.edit().putFloat("custom_icon_brightness", brightness).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconUseDominantColor(enabled: Boolean) {
    _customIconUseDominantColor.value = enabled
    prefs.edit().putBoolean("custom_icon_use_dominant_color", enabled).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconFgHue(hue: Float) {
    _customIconFgHue.value = hue
    prefs.edit().putFloat("custom_icon_fg_hue", hue).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconFgSaturation(saturation: Float) {
    _customIconFgSaturation.value = saturation
    prefs.edit().putFloat("custom_icon_fg_saturation", saturation).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconFgBrightness(brightness: Float) {
    _customIconFgBrightness.value = brightness
    prefs.edit().putFloat("custom_icon_fg_brightness", brightness).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconUseDominantFgColor(enabled: Boolean) {
    _customIconUseDominantFgColor.value = enabled
    prefs.edit().putBoolean("custom_icon_use_dominant_fg_color", enabled).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setCustomIconPackPackage(packageName: String) {
    _customIconPackPackage.value = packageName
    prefs.edit().putString("custom_icon_pack_package", packageName).apply()
    shouldRefreshIconsOnReturn = true
    iconCache.evictAll()
    loadApps()
}

fun MainViewModel.setIconShape(shape: IconShape) {
    _iconShape.value = shape
    prefs.edit().putString("icon_shape", shape.name).apply()
    val radius = if (shape == IconShape.CIRCLE) 0.5f else 0.25f
    _iconCornerRadius.value = radius
    prefs.edit().putFloat("icon_corner_radius", radius).apply()
    shouldRefreshIconsOnReturn = true
    loadApps()
}

fun MainViewModel.setIconCornerRadius(value: Float) {
    _iconCornerRadius.value = value
    prefs.edit().putFloat("icon_corner_radius", value).apply()
    _iconShape.value = if (value >= 0.49f) IconShape.CIRCLE else IconShape.DEFAULT
}

fun MainViewModel.setLibraryShape(shape: IconShape) {
    _libraryShape.value = shape
    prefs.edit().putString("library_shape", shape.name).apply()
    val radius = if (shape == IconShape.CIRCLE) 0.5f else 0.25f
    _libraryCornerRadius.value = radius
    prefs.edit().putFloat("library_corner_radius", radius).apply()
}

fun MainViewModel.setLibraryCornerRadius(value: Float) {
    _libraryCornerRadius.value = value
    prefs.edit().putFloat("library_corner_radius", value).apply()
    _libraryShape.value = if (value >= 0.49f) IconShape.CIRCLE else IconShape.DEFAULT
}

fun MainViewModel.setIconPack(packageName: String) {
    if (packageName.isNotEmpty()) {
        _isThemedIconsEnabled.value = false
        prefs.edit().putBoolean("themed_icons", false).apply()
    }
    _iconPackPackage.value = packageName
    prefs.edit().putString("icon_pack_package", packageName).apply()
    shouldRefreshIconsOnReturn = true
    iconCache.evictAll()
    loadApps()
}

fun MainViewModel.toggleExcludedThemedApp(packageName: String) {
    val current = _excludedThemedPackages.value.toMutableSet()
    if (current.contains(packageName)) {
        current.remove(packageName)
    } else {
        current.add(packageName)
    }
    _excludedThemedPackages.value = current
    prefs.edit().putStringSet("excluded_themed_packages", current).apply()

    clearAppIconCache(packageName)
    loadApps()
}

fun MainViewModel.getInstalledIconPacks() = iconPackManager.getInstalledIconPacks()

fun MainViewModel.setLiquidGlassEnabled(enabled: Boolean) {
    _isLiquidGlassEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_enabled", enabled).apply()
    if (enabled) {
        _isProvisionedBlurEnabled.value = false
        prefs.edit().putBoolean("provisioned_blur_enabled", false).apply()
        updateBlurredWallpaper()
    }
}

fun MainViewModel.setLiquidGlassDockEnabled(enabled: Boolean) {
    _isLiquidGlassDockEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_dock", enabled).apply()
    if (enabled) {
        updateBlurredWallpaper()
    }
}

fun MainViewModel.setLiquidGlassHomeFolderEnabled(enabled: Boolean) {
    _isLiquidGlassHomeFolderEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_home_folder", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setLiquidGlassAppLibraryFolderEnabled(enabled: Boolean) {
    _isLiquidGlassAppLibraryFolderEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_app_library_folder", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setLiquidGlassGlobalSearchEnabled(enabled: Boolean) {
    _isLiquidGlassGlobalSearchEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_global_search", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setLiquidGlassAppLibrarySearchEnabled(enabled: Boolean) {
    _isLiquidGlassAppLibrarySearchEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_app_library_search", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setLiquidGlassWidgetsEnabled(enabled: Boolean) {
    _isLiquidGlassWidgetsEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_widgets", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setLiquidGlassMinusOneWidgetEnabled(enabled: Boolean) {
    _isLiquidGlassMinusOneWidgetEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_minus_one_widget", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setLiquidGlassMinusOneSearchEnabled(enabled: Boolean) {
    _isLiquidGlassMinusOneSearchEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_minus_one_search", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setLiquidGlassMinusOneButtonEnabled(enabled: Boolean) {
    _isLiquidGlassMinusOneButtonEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_minus_one_button", enabled).apply()
    if (enabled) updateBlurredWallpaper()
}

fun MainViewModel.setHomeMenuOption(option: String, enabled: Boolean) {
    val current = _homeMenuOptions.value.toMutableSet()
    if (enabled) current.add(option) else current.remove(option)
    _homeMenuOptions.value = current
    prefs.edit().putStringSet("home_menu_options", current).apply()
}

fun MainViewModel.setHomeMenuOptions(options: Set<String>) {
    if (options.isNotEmpty()) {
        _homeMenuOptions.value = options
        prefs.edit().putStringSet("home_menu_options", options).apply()
    }
}

fun MainViewModel.toggleFavoriteApp(packageName: String) {
    val current = _favoritePackages.value.toMutableSet()
    if (current.contains(packageName)) current.remove(packageName)
    else current.add(packageName)
    _favoritePackages.value = current
    prefs.edit().putStringSet("favorite_packages", current).apply()
}

fun MainViewModel.setShowMinusOnePage(enabled: Boolean) {
    _showMinusOnePage.value = enabled
    prefs.edit().putBoolean("show_minus_one", enabled).apply()
}

fun MainViewModel.setAppCollectionMode(mode: AppCollectionMode) {
    _appCollectionMode.value = mode
    _showAppLibrary.value = (mode == AppCollectionMode.APP_LIBRARY)
    prefs.edit()
        .putString("app_collection_mode", mode.name)
        .putBoolean("show_app_library", mode == AppCollectionMode.APP_LIBRARY)
        .apply()
}

fun MainViewModel.setDrawerBackgroundAlpha(alpha: Float) {
    val clamped = alpha.coerceIn(0f, 1f)
    _drawerBackgroundAlpha.value = clamped
    prefs.edit().putFloat("drawer_background_alpha", clamped).apply()
}

fun MainViewModel.setDrawerVerticalSpacing(spacing: Float) {
    val clamped = spacing.coerceIn(4f, 32f)
    _drawerVerticalSpacing.value = clamped
    prefs.edit().putFloat("drawer_vertical_spacing", clamped).apply()
}

fun MainViewModel.setDrawerSearchBarPosition(position: DrawerSearchBarPosition) {
    _drawerSearchBarPosition.value = position
    prefs.edit().putString("drawer_search_bar_position", position.name).apply()
}

fun MainViewModel.setDrawerStyle(style: DrawerStyle) {
    _drawerStyle.value = style
    prefs.edit().putString("drawer_style", style.name).apply()
}

fun MainViewModel.setSmartLibrarySorting(enabled: Boolean) {
    _smartLibrarySorting.value = enabled
    prefs.edit().putBoolean("smart_library_sorting", enabled).apply()
}

fun MainViewModel.setShowAppLibrary(enabled: Boolean) {
    val mode = if (enabled) AppCollectionMode.APP_LIBRARY else AppCollectionMode.NONE
    setAppCollectionMode(mode)
}

fun MainViewModel.setDesktopLocked(locked: Boolean) {
    _isDesktopLocked.value = locked
    prefs.edit().putBoolean("is_desktop_locked", locked).apply()
}

fun MainViewModel.setFreeGridEnabled(enabled: Boolean) {
    _isFreeGridEnabled.value = enabled
    prefs.edit().putBoolean("is_free_grid_enabled", enabled).apply()

    val currentPages = _pages.value.map { it.toMutableList() }.toMutableList()
    if (enabled) {
        // 轉為自由網格模式：補滿固定插槽 (Placeholder)
        val totalSlots = freeGridTotalSlots()
        
        val freeGridPages = currentPages.map { page ->
            val realItems = page.filter { !it.isEmptySlot() }
            val fixedPage = MutableList(totalSlots) { idx ->
                createEmptySlot(idx)
            }
            realItems.forEachIndexed { idx, item ->
                if (idx < totalSlots) fixedPage[idx] = item
                else fixedPage.add(item)
            }
            fixedPage
        }.toMutableList()
        _pages.value = freeGridPages
    } else {
        // 轉為自動補位模式：移除空白插槽並重新排版
        val compactPages = currentPages.map { page ->
            page.filter { !it.isEmptySlot() }.toMutableList()
        }.toMutableList()
        reorganizeAllPages(compactPages)
    }
    saveLayout()
}

fun MainViewModel.setDynamicCalendarEnabled(enabled: Boolean) {
    _isDynamicCalendarEnabled.value = enabled
    prefs.edit().putBoolean("dynamic_calendar_enabled", enabled).apply()
}

fun MainViewModel.setDynamicClockEnabled(enabled: Boolean) {
    _isDynamicClockEnabled.value = enabled
    prefs.edit().putBoolean("dynamic_clock_enabled", enabled).apply()
}

fun MainViewModel.setLiquidGlassBlur(value: Float) {
    _liquidGlassBlur.value = value
    prefs.edit().putFloat("liquid_glass_blur", value).apply()
}

fun MainViewModel.setLiquidGlassRefractionHeight(value: Float) {
    _liquidGlassRefractionHeight.value = value
    prefs.edit().putFloat("liquid_glass_refraction_height", value).apply()
}

fun MainViewModel.setLiquidGlassRefractionAmount(value: Float) {
    _liquidGlassRefractionAmount.value = value
    prefs.edit().putFloat("liquid_glass_refraction_amount", value).apply()
}

fun MainViewModel.setLiquidGlassChromaticAberration(enabled: Boolean) {
    _liquidGlassChromaticAberration.value = enabled
    prefs.edit().putBoolean("liquid_glass_chromatic_aberration", enabled).apply()
}

fun MainViewModel.setLiquidGlassColorAdjustmentEnabled(enabled: Boolean) {
    _liquidGlassColorAdjustmentEnabled.value = enabled
    prefs.edit().putBoolean("liquid_glass_color_adjustment_enabled", enabled).apply()
}

fun MainViewModel.setLiquidGlassHue(hue: Float) {
    _liquidGlassHue.value = hue
    prefs.edit().putFloat("liquid_glass_hue", hue).apply()
}

fun MainViewModel.setLiquidGlassSaturation(saturation: Float) {
    _liquidGlassSaturation.value = saturation
    prefs.edit().putFloat("liquid_glass_saturation", saturation).apply()
}

fun MainViewModel.setLiquidGlassBrightness(brightness: Float) {
    _liquidGlassBrightness.value = brightness
    prefs.edit().putFloat("liquid_glass_brightness", brightness).apply()
}

fun MainViewModel.setLiquidGlassAlpha(alpha: Float) {
    _liquidGlassAlpha.value = alpha
    prefs.edit().putFloat("liquid_glass_alpha", alpha).apply()
}

fun MainViewModel.setLiquidGlassComponentConfig(component: LiquidGlassComponent, config: LiquidGlassColorConfig) {
    val current = _liquidGlassComponentConfigs.value.toMutableMap()
    current[component.key] = config
    _liquidGlassComponentConfigs.value = current
    prefs.edit().putString("liquid_glass_component_configs", Json.encodeToString(current)).apply()
}

fun MainViewModel.setDesktopRows(rows: Int) {
    val normalizedRows = if (rows == -1) 6 else rows
    _desktopRows.value = normalizedRows
    prefs.edit().putInt("desktop_rows", normalizedRows).apply()
    loadApps()
}

fun MainViewModel.setDesktopGrid(columns: Int, rows: Int) {
    val normalizedCols = if (columns == 5) 5 else 4
    val normalizedRows = if (rows == -1) 6 else rows
    _desktopColumns.value = normalizedCols
    _desktopRows.value = normalizedRows
    prefs.edit()
        .putInt("desktop_columns", normalizedCols)
        .putInt("desktop_rows", normalizedRows)
        .apply()
    loadApps()
}

fun MainViewModel.setPageTransition(transition: PageTransition) {
    _pageTransition.value = transition
    prefs.edit().putString("page_transition", transition.name).apply()
}

fun MainViewModel.setDockIconCount(count: Int) {
    val normalized = if (count == 5) 5 else 4
    _dockIconCount.value = normalized
    prefs.edit().putInt("dock_icon_count", normalized).apply()
    loadDock()
}

fun MainViewModel.setDockIconScale(scale: Float) {
    val clamped = scale.coerceIn(0.8f, 1.2f)
    _dockIconScale.value = clamped
    prefs.edit().putFloat("dock_icon_scale", clamped).apply()
}

fun MainViewModel.setHideAppLabel(hide: Boolean) {
    _hideAppLabel.value = hide
    prefs.edit().putBoolean("hide_app_label", hide).apply()
    loadApps()
}

fun MainViewModel.setDockStyle(style: DockStyle) {
    _dockStyle.value = style
    prefs.edit().putString("dock_style", style.name).apply()
}

fun MainViewModel.setDockTheme(theme: DockTheme) {
    _dockTheme.value = theme
    prefs.edit().putString("dock_theme", theme.name).apply()
}

fun MainViewModel.setDockCustomColor(color: Int) {
    _dockCustomColor.value = color
    prefs.edit().putInt("dock_custom_color", color).apply()
}

fun MainViewModel.setDockOpacity(opacity: Float) {
    val clamped = opacity.coerceIn(0f, 1f)
    _dockOpacity.value = clamped
    prefs.edit().putFloat("dock_opacity", clamped).apply()
}



fun MainViewModel.setDockCornerRadius(radius: Float) {
    val clamped = radius.coerceIn(0f, 50f)
    _dockCornerRadius.value = clamped
    prefs.edit().putFloat("dock_corner_radius", clamped).apply()
}

fun MainViewModel.setDockOffset(offset: Float) {
    _dockOffset.value = offset
    prefs.edit().putFloat("dock_offset", offset).apply()
}

fun MainViewModel.setSearchEngineUrl(url: String) {
    _searchEngineUrl.value = url
    prefs.edit().putString("search_engine_url", url).apply()
}

private fun MainViewModel.countEnabledSearchFunctions(): Int {
    var count = 0
    if (_searchKeywordsEnabled.value) count++
    if (_searchCalculatorEnabled.value) count++
    if (_searchUnitConvEnabled.value) count++
    if (_searchCurrencyConvEnabled.value) count++
    if (_searchFilesEnabled.value) count++
    if (_searchQuickSettingsEnabled.value) count++
    return count
}

fun MainViewModel.setSearchKeywordsEnabled(enabled: Boolean) {
    if (!enabled && countEnabledSearchFunctions() <= 1) return
    _searchKeywordsEnabled.value = enabled
    prefs.edit().putBoolean("search_keywords_enabled", enabled).apply()
}

fun MainViewModel.setSearchCalculatorEnabled(enabled: Boolean) {
    if (!enabled && countEnabledSearchFunctions() <= 1) return
    _searchCalculatorEnabled.value = enabled
    prefs.edit().putBoolean("search_calculator_enabled", enabled).apply()
}

fun MainViewModel.setSearchUnitConvEnabled(enabled: Boolean) {
    if (!enabled && countEnabledSearchFunctions() <= 1) return
    _searchUnitConvEnabled.value = enabled
    prefs.edit().putBoolean("search_unit_conv_enabled", enabled).apply()
}

fun MainViewModel.setSearchCurrencyConvEnabled(enabled: Boolean) {
    if (!enabled && countEnabledSearchFunctions() <= 1) return
    _searchCurrencyConvEnabled.value = enabled
    prefs.edit().putBoolean("search_currency_conv_enabled", enabled).apply()
}

fun MainViewModel.setSearchFilesEnabled(enabled: Boolean) {
    if (!enabled && countEnabledSearchFunctions() <= 1) return
    _searchFilesEnabled.value = enabled
    prefs.edit().putBoolean("search_files_enabled", enabled).apply()
}

fun MainViewModel.setSearchQuickSettingsEnabled(enabled: Boolean) {
    if (!enabled && countEnabledSearchFunctions() <= 1) return
    _searchQuickSettingsEnabled.value = enabled
    prefs.edit().putBoolean("search_quick_settings_enabled", enabled).apply()
}

fun MainViewModel.setPageSize(size: Int) {
    pageSize = size
    repaginate(allApps.value)
}

fun MainViewModel.setNetworkAccessEnabled(enabled: Boolean) {
    _isNetworkAccessEnabled.value = enabled
    prefs.edit().putBoolean("network_access_enabled", enabled).apply()
    if (enabled) {
        fetchExchangeRates()
        fetchWeather()
    }
}

fun MainViewModel.setAutoAddAppsToHome(enabled: Boolean) {
    _autoAddAppsToHome.value = enabled
    prefs.edit().putBoolean("auto_add_apps_to_home", enabled).apply()
}

fun MainViewModel.setThemeMode(mode: ThemeMode) {
    _themeMode.value = mode
    prefs.edit().putString("theme_mode", mode.name).apply()
}

fun MainViewModel.setAmoledBlack(enabled: Boolean) {
    _isAmoledBlack.value = enabled
    prefs.edit().putBoolean("amoled_black", enabled).apply()
}

fun MainViewModel.setShowStatusBar(enabled: Boolean) {
    _showStatusBar.value = enabled
    prefs.edit().putBoolean("show_status_bar", enabled).apply()
}

fun MainViewModel.setShowNavigationBar(enabled: Boolean) {
    _showNavigationBar.value = enabled
    prefs.edit().putBoolean("show_navigation_bar", enabled).apply()
    if (enabled) {
        setDockOffset(0f)
    }
    syncNavigationBarHardHide(enabled)
}

fun MainViewModel.syncNavigationBarHardHide(enabled: Boolean) {
    // 針對進階模式 (Shizuku/Dhizuku/ROOT)，使用指令強制執行沉浸模式
    val mode = _actionMode.value
    if (mode == ActionMode.SHIZUKU || mode == ActionMode.DHIZUKU || mode == ActionMode.ROOT) {
        viewModelScope.launch(Dispatchers.IO) {
            val command = if (!enabled) {
                // 強制全局隱藏導覽列 (沉浸模式)
                "settings put global policy_control immersive.navigation=*"
            } else {
                // 恢復預設
                "settings put global policy_control null"
            }
            
            when (mode) {
                ActionMode.SHIZUKU -> executeShizukuCommandSilent(command.split(" ").toTypedArray())
                ActionMode.DHIZUKU -> executeDhizukuCommandSilent(command.split(" ").toTypedArray())
                ActionMode.ROOT -> executeCommandSilent(arrayOf("su", "-c", command))
                else -> {}
            }
        }
    }
}

fun MainViewModel.setIconCacheSize(size: Int) {
    _iconCacheSize.value = size
    prefs.edit().putInt("icon_cache_size", size).apply()
    iconCache.resize((size * 128).coerceAtLeast(8192))
}

fun MainViewModel.setIconSizePx(size: Int) {
    _iconSizePx.value = size
    prefs.edit().putInt("icon_size_px", size).apply()
    iconCache.evictAll()
    _iconUpdateSignal.value = System.currentTimeMillis()
    loadApps() // 重新載入以觸發解析度切換
}

fun MainViewModel.applyRecommendedIconSize() {
    val density = getApplication<android.app.Application>().resources.displayMetrics.density
    val rawRecommended = 48 * density
    
    // 階梯式 Guard 邏輯：
    // 1. 將建議像素對齊到 16 的倍數，這對 GPU 紋理上傳與內存對齊最友好。
    // 2. 使用四捨五入確保最接近物理像素。
    val snapped = (Math.round(rawRecommended / 16f) * 16).toInt().coerceIn(32, 256)
    
    setIconSizePx(snapped)
}

fun MainViewModel.setUpdateCheckInterval(hours: Int) {
    _updateCheckInterval.value = hours
    prefs.edit().putInt("update_check_interval", hours).apply()
    
    val workManager = WorkManager.getInstance(getApplication())
    if (hours > 0) {
        val request = PeriodicWorkRequestBuilder<UpdateCheckWorker>(
            hours.toLong(), TimeUnit.HOURS
        ).setConstraints(
            Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
        ).build()
        
        workManager.enqueueUniquePeriodicWork(
            "update_check",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    } else {
        workManager.cancelUniqueWork("update_check")
    }
}

fun MainViewModel.dismissUpdateDialog() {
    _newVersionAvailable.value = null
    prefs.edit().remove("new_version_available").apply()
}

fun MainViewModel.setAppLanguage(languageCode: String) {
    _appLanguage.value = languageCode
    prefs.edit().putString("app_language", languageCode).apply()
    LocaleHelper.setLocale(getApplication(), languageCode)
}

fun MainViewModel.dismissVNaviInstallDialog() {
    _showVNaviInstallDialog.value = false
}

fun MainViewModel.setUseVNaviForPwa(enabled: Boolean) {
    _useVNaviForPwa.value = enabled
    prefs.edit().putBoolean("use_vnavi_for_pwa", enabled).apply()
}

fun MainViewModel.setProvisionedBlurEnabled(enabled: Boolean) {
    if (enabled && _isLiquidGlassEnabled.value) {
        _isProvisionedBlurEnabled.value = false
        prefs.edit().putBoolean("provisioned_blur_enabled", false).apply()
        android.widget.Toast.makeText(getApplication<android.app.Application>(), R.string.provisioned_blur_disabled_by_liquid_glass, android.widget.Toast.LENGTH_SHORT).show()
        return
    }
    _isProvisionedBlurEnabled.value = enabled
    prefs.edit().putBoolean("provisioned_blur_enabled", enabled).apply()
}

fun MainViewModel.setProvisionedBlurDockEnabled(enabled: Boolean) {
    _isProvisionedBlurDockEnabled.value = enabled
    prefs.edit().putBoolean("provisioned_blur_dock", enabled).apply()
}

fun MainViewModel.setProvisionedBlurFolderEnabled(enabled: Boolean) {
    _isProvisionedBlurFolderEnabled.value = enabled
    prefs.edit().putBoolean("provisioned_blur_folder", enabled).apply()
}

fun MainViewModel.setProvisionedBlurSearchEnabled(enabled: Boolean) {
    _isProvisionedBlurSearchEnabled.value = enabled
    prefs.edit().putBoolean("provisioned_blur_search", enabled).apply()
}

fun MainViewModel.setProvisionedBlurWidgetsEnabled(enabled: Boolean) {
    _isProvisionedBlurWidgetsEnabled.value = enabled
    prefs.edit().putBoolean("provisioned_blur_widgets", enabled).apply()
}

fun MainViewModel.setProvisionedBlurButtonEnabled(enabled: Boolean) {
    _isProvisionedBlurButtonEnabled.value = enabled
    prefs.edit().putBoolean("provisioned_blur_button", enabled).apply()
}

fun MainViewModel.setProvisionedBlurAppIconEnabled(enabled: Boolean) {
    _isProvisionedBlurAppIconEnabled.value = enabled
    prefs.edit().putBoolean("provisioned_blur_app_icon", enabled).apply()
}

fun MainViewModel.resetLiquidGlassParams() {
    setLiquidGlassBlur(0f)
    setLiquidGlassRefractionHeight(24f)
    setLiquidGlassRefractionAmount(48f)
    setLiquidGlassChromaticAberration(false)
    setLiquidGlassColorAdjustmentEnabled(false)
    setLiquidGlassHue(0f)
    setLiquidGlassSaturation(1f)
    setLiquidGlassBrightness(1f)
    setLiquidGlassAlpha(0.3f)
}

fun MainViewModel.resetLiquidGlassComponentConfig(component: LiquidGlassComponent) {
    val current = _liquidGlassComponentConfigs.value.toMutableMap()
    current.remove(component.key)
    _liquidGlassComponentConfigs.value = current
    prefs.edit().putString("liquid_glass_component_configs", Json.encodeToString(current)).apply()
}

fun MainViewModel.setMaterialYouEnabled(enabled: Boolean) {
    _isMaterialYouEnabled.value = enabled
    prefs.edit().putBoolean("material_you_enabled", enabled).apply()
    
    // 如果開啟 Material You 且目前沒有種子顏色，主動觸發一次提取
    if (enabled && _seedColor.value == null) {
        updateBlurredWallpaper()
    }
}

fun MainViewModel.setOnboardingCompleted(completed: Boolean) {
    _isOnboardingCompleted.value = completed
    prefs.edit().putBoolean("is_onboarding_completed", completed).apply()
}

fun MainViewModel.setPagerSnapThreshold(value: Float) {
    _pagerSnapThreshold.value = value
    prefs.edit().putFloat("pager_snap_threshold", value).apply()
}

fun MainViewModel.setPagerDampingRatio(value: Float) {
    _pagerDampingRatio.value = value
    prefs.edit().putFloat("pager_damping_ratio", value).apply()
}

fun MainViewModel.resetPagerAnimationSettings() {
    setPagerSnapThreshold(0.4f)
    setPagerDampingRatio(1.0f)
}

fun MainViewModel.setBuiltinIconSelectedPackages(packages: Set<String>) {
    _builtinIconSelectedPackages.value = packages
    prefs.edit().putStringSet("builtin_icon_selected_packages", packages).apply()
    shouldRefreshIconsOnReturn = true
    iconCache.evictAll()
    loadApps()
}

fun MainViewModel.setNightlyCleanupEnabled(enabled: Boolean) {
    _isNightlyCleanupEnabled.value = enabled
    prefs.edit().putBoolean("nightly_cleanup_enabled", enabled).apply()
    
    val workManager = WorkManager.getInstance(getApplication())
    if (enabled) {
        val calendar = java.util.Calendar.getInstance()
        val now = calendar.timeInMillis
        
        // 設定為明天的 00:00
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        
        if (calendar.timeInMillis <= now) {
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
        }
        
        val initialDelay = calendar.timeInMillis - now
        
        val request = PeriodicWorkRequestBuilder<NightlyCleanupWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .setConstraints(
                Constraints.Builder()
                    .setRequiresDeviceIdle(true)
                    .setRequiresCharging(true)
                    .build()
            )
            .build()
            
        workManager.enqueueUniquePeriodicWork(
            "nightly_cleanup",
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    } else {
        workManager.cancelUniqueWork("nightly_cleanup")
    }
}

fun MainViewModel.setBlankSpaceLongPressMode(mode: com.liferlighdow.iteration.data.BlankSpaceLongPressMode) {
    _blankSpaceLongPressMode.value = mode
    prefs.edit().putString("blank_space_long_press_mode", mode.name).apply()
}

fun MainViewModel.setShowMinusOneSearch(enabled: Boolean) {
    _showMinusOneSearch.value = enabled
    prefs.edit().putBoolean("show_minus_one_search", enabled).apply()
}
