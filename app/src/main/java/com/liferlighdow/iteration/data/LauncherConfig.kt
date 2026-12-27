package com.liferlighdow.iteration.data

import com.liferlighdow.iteration.ui.DockStyle
import com.liferlighdow.iteration.ui.DockTheme
import com.liferlighdow.iteration.ui.ThemeMode
import com.liferlighdow.iteration.utils.ActionMode
import com.liferlighdow.iteration.utils.GestureAction
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.utils.IconStyle
import kotlinx.serialization.Serializable

@Serializable
enum class PageTransition {
    DEFAULT,
    CLASSIC,
    FADE,
    DEPTH,
    CUBE,
    TILT,
    ACCORDION,
    OVERLAY
}

@Serializable
data class LauncherConfig(
    val settings: LauncherSettings = LauncherSettings(),
    val layout: List<List<AppModel>> = emptyList(),
    val dock: List<String> = emptyList(),
    val dockItems: List<AppModel> = emptyList(),
    val minusOneWidgets: List<WidgetModel> = emptyList(),
    val favorites: Set<String> = emptySet(),
    val hiddenApps: Set<String> = emptySet(),
    val customLabels: Map<String, String> = emptyMap(),
    val customCategories: Map<String, String> = emptyMap(),
    val userCategories: List<String> = emptyList(),
    val categoryRenames: Map<String, String> = emptyMap(),
    val excludedThemed: Set<String> = emptySet(),
    val pwaApps: List<AppModel> = emptyList(),
    val launchCounts: String = "",
    val version: Int = 4,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class LauncherSettings(
    val themedIcons: Boolean = false,
    val liquidGlassEnabled: Boolean = false,
    val liquidGlassDock: Boolean = false,
    val liquidGlassHomeFolder: Boolean = false,
    val liquidGlassAppLibraryFolder: Boolean = false,
    val liquidGlassGlobalSearch: Boolean = false,
    val liquidGlassAppLibrarySearch: Boolean = false,
    val liquidGlassWidgets: Boolean = false,
    val liquidGlassMinusOneWidget: Boolean = false,
    val liquidGlassMinusOneSearch: Boolean = false,
    val liquidGlassMinusOneButton: Boolean = false,
    val networkAccessEnabled: Boolean = true,
    val showMinusOne: Boolean = true,
    val showMinusOneSearch: Boolean = true,
    val showAppLibrary: Boolean = true,
    val appCollectionMode: AppCollectionMode = AppCollectionMode.APP_LIBRARY,
    val smartLibrarySorting: Boolean = false,
    val drawerBackgroundAlpha: Float = 0.25f,
    val drawerVerticalSpacing: Float = 10f,
    val drawerSearchBarPosition: DrawerSearchBarPosition = DrawerSearchBarPosition.TOP,
    val drawerStyle: DrawerStyle = DrawerStyle.VERTICAL_SCROLL,
    val iconStyle: IconStyle = IconStyle.STANDARD,
    val iconShape: IconShape = IconShape.DEFAULT,
    val libraryShape: IconShape = IconShape.DEFAULT,
    val iconCornerRadius: Float = 0.25f,
    val libraryCornerRadius: Float = 0.15f,
    val searchEngineUrl: String = "https://www.google.com/search?q=",
    val searchKeywordsEnabled: Boolean = true,
    val searchCalculatorEnabled: Boolean = true,
    val searchUnitConvEnabled: Boolean = true,
    val searchCurrencyConvEnabled: Boolean = true,
    val searchFilesEnabled: Boolean = true,
    val searchQuickSettingsEnabled: Boolean = true,
    val autoAddAppsToHome: Boolean = true,
    val showStatusBar: Boolean = true,
    val showNavigationBar: Boolean = true,
    val pageSize: Int = 20,
    val actionMode: ActionMode = ActionMode.ACCESSIBILITY,
    val themeMode: ThemeMode = ThemeMode.FOLLOW_SYSTEM,
    val appLanguage: String = "default",
    val amoledBlack: Boolean = false,
    val iconPackPackage: String = "",
    val password: String = "",
    val iconScale: Float = 1.0f,
    val dockIconScale: Float = 1.0f,
    val dockIconCount: Int = 4,
    val iconSizePx: Int = -1,
    val desktopRows: Int = 0,
    val desktopColumns: Int = 4,
    val hideAppLabel: Boolean = false,
    val dockStyle: DockStyle = DockStyle.MODERN,
    val dockTheme: DockTheme = DockTheme.FOLLOW_SYSTEM,
    val dockCustomColor: Int = 0,
    val dockOpacity: Float = 0.3f,
    val dockCornerRadius: Float = 42f,
    val dockOffset: Float = 0f,
    val iconCacheSize: Int = 250,
    val updateCheckInterval: Int = 24,
    val isDesktopLocked: Boolean = false,
    val blankSpaceLongPressMode: BlankSpaceLongPressMode = BlankSpaceLongPressMode.IOS_STYLE,
    val isFreeGridEnabled: Boolean = false,
    val isMaterialYouEnabled: Boolean = true,
    val dynamicCalendarEnabled: Boolean = false,
    val dynamicClockEnabled: Boolean = false,
    val legacyIconUniform: Boolean = false,
    val nightlyCleanupEnabled: Boolean = false,
    val provisionedBlurEnabled: Boolean = true,
    val provisionedBlurDock: Boolean = true,
    val provisionedBlurFolder: Boolean = true,
    val provisionedBlurSearch: Boolean = true,
    val provisionedBlurWidgets: Boolean = true,
    val provisionedBlurButton: Boolean = true,
    val provisionedBlurAppIcon: Boolean = true,
    val builtinIconSelectedPackages: Set<String> = emptySet(),
    val liquidGlassComponentConfigs: Map<String, LiquidGlassColorConfig> = emptyMap(),
    val pagerSnapThreshold: Float = 0.4f,
    val pagerDampingRatio: Float = 1.0f,
    val pageTransition: PageTransition = PageTransition.DEFAULT,
    val useVNaviForPwa: Boolean = true,
    val emojiWallpaperText: String = "",
    val customWallpaperColor: Int = 0,
    val favoriteWallpaperColors: List<Int> = emptyList(),
    val homeMenuOptions: Set<String> = setOf("delete_home", "edit", "uninstall", "shortcuts", "freeze", "hide", "app_info", "favorite"),
    val desktopMenuOptions: Set<String> = setOf("add_widget", "add_shortcut", "new_folder", "delete_page", "wallpaper", "set_default", "settings"),
    val currentWallpaperPresetName: String = "",
    val glassParams: GlassParams = GlassParams(),
    val gestures: GestureSettings = GestureSettings(),
    val customIconSettings: CustomIconSettings = CustomIconSettings()
)

@Serializable
data class GlassParams(
    val blur: Float = 0f,
    val refractionHeight: Float = 24f,
    val refractionAmount: Float = 48f,
    val chromaticAberration: Boolean = false,
    val colorAdjustmentEnabled: Boolean = false,
    val hue: Float = 0f,
    val saturation: Float = 1f,
    val brightness: Float = 1f,
    val alpha: Float = 0.3f
)

@Serializable
data class GestureSettings(
    val doubleTapAction: GestureAction = GestureAction.NONE,
    val doubleTapApp: String = "",
    val swipeUpAction: GestureAction = GestureAction.NONE,
    val swipeUpApp: String = "",
    val swipeDownAction: GestureAction = GestureAction.NONE,
    val swipeDownApp: String = "",
    val isSwipeDownSplit: Boolean = false,
    val swipeDownLeftAction: GestureAction = GestureAction.NONE,
    val swipeDownLeftApp: String = "",
    val swipeDownRightAction: GestureAction = GestureAction.NONE,
    val swipeDownRightApp: String = "",
    val longPressAction: GestureAction = GestureAction.OPEN_DESKTOP_MENU,
    val longPressApp: String = "",
    val twoFingerSwipeUpAction: GestureAction = GestureAction.NONE,
    val twoFingerSwipeUpApp: String = "",
    val twoFingerSwipeDownAction: GestureAction = GestureAction.NONE,
    val twoFingerSwipeDownApp: String = ""
)

@Serializable
data class CustomIconSettings(
    val bgColor: Int = 0,
    val fgColor: Int = 0,
    val useOriginal: Boolean = true,
    val useOriginalBg: Boolean = true,
    val useDominantColor: Boolean = false,
    val useDominantFgColor: Boolean = false,
    val hue: Float = 0f,
    val saturation: Float = 1f,
    val brightness: Float = 1f,
    val fgHue: Float = 0f,
    val fgSaturation: Float = 0f,
    val fgBrightness: Float = 1f,
    val iconPackPackage: String = ""
)
