package com.liferlighdow.iteration

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.ComponentActivity
import com.liferlighdow.iteration.utils.LocaleHelper
import com.liferlighdow.iteration.utils.applyOrientationPolicy
import com.liferlighdow.iteration.utils.isLandscapeOrientation
import com.liferlighdow.iteration.utils.isTabletDevice
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.liferlighdow.iteration.ui.*
import com.liferlighdow.iteration.ui.settings.*
import com.liferlighdow.iteration.viewmodel.MainViewModel

class SettingsActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: android.content.Context) {
        super.attachBaseContext(LocaleHelper.wrapContext(newBase))
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyOrientationPolicy()
        
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val themeMode by viewModel.themeMode.collectAsState()
            val isAmoledBlack by viewModel.isAmoledBlack.collectAsState()
            val isMaterialYouEnabled by viewModel.isMaterialYouEnabled.collectAsState()
            val seedColor by viewModel.seedColor.collectAsState()
            val showStatusBar by viewModel.showStatusBar.collectAsState()
            val showNavigationBar by viewModel.showNavigationBar.collectAsState()
            val isLightWallpaper by viewModel.isLightWallpaper.collectAsState()
            val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
            val lifecycleState by lifecycleOwner.lifecycle.currentStateFlow.collectAsStateWithLifecycle()

            LaunchedEffect(showStatusBar, showNavigationBar, isLightWallpaper, lifecycleState) {
                if (lifecycleState != Lifecycle.State.RESUMED) return@LaunchedEffect

                val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
                
                // 根據桌布明暗設置狀態欄與導覽列圖示顏色
                windowInsetsController.isAppearanceLightStatusBars = isLightWallpaper
                windowInsetsController.isAppearanceLightNavigationBars = isLightWallpaper

                if (showStatusBar) {
                    windowInsetsController.show(WindowInsetsCompat.Type.statusBars())
                } else {
                    windowInsetsController.hide(WindowInsetsCompat.Type.statusBars())
                }

                if (showNavigationBar) {
                    windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_DEFAULT
                    windowInsetsController.show(WindowInsetsCompat.Type.navigationBars())
                } else {
                    windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                    windowInsetsController.hide(WindowInsetsCompat.Type.navigationBars())
                }
            }

            IterationTheme(
                themeMode = themeMode,
                isAmoledBlack = isAmoledBlack,
                isMaterialYouEnabled = isMaterialYouEnabled,
                seedColor = seedColor
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SettingsNavigation()
                }
            }
        }
    }
}

@Composable
fun SettingsNavigation() {
    val context = LocalContext.current
    val intent = (context as? android.app.Activity)?.intent
    val startPage = intent?.getStringExtra("start_page")
    val isDualPane = isTabletDevice() && isLandscapeOrientation()
    val startDestination = if (startPage == "WALLPAPER") {
        SettingsPage.WALLPAPER.name
    } else if (isDualPane) {
        SettingsPage.DOCK.name
    } else {
        SettingsPage.MAIN.name
    }

    val navController = rememberNavController()
    var workshopWidgetId by remember { mutableStateOf<String?>(null) }
    var selectedAppPackage by remember { mutableStateOf<String?>(null) }
    
    val mainListState = androidx.compose.foundation.lazy.rememberLazyListState()

    val navigateDetail: (String) -> Unit = { route ->
        if (isDualPane) {
            navController.navigate(route) {
                popUpTo(navController.graph.startDestinationId) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route)
        }
    }

    androidx.compose.foundation.layout.Row(modifier = Modifier.fillMaxSize()) {
        if (isDualPane) {
            androidx.compose.foundation.layout.Box(modifier = Modifier.weight(0.36f).fillMaxSize()) {
                SettingsMainScreen(
                    listState = mainListState,
                    onBack = { (context as? android.app.Activity)?.finish() },
                    onNavigateToHideApps = { navigateDetail(SettingsPage.HIDE_APPS.name) },
                    onNavigateToRenameApps = { navigateDetail(SettingsPage.RENAME_APPS.name) },
                    onNavigateToAppLibrary = { navigateDetail(SettingsPage.APP_COLLECTION.name) },
                    onNavigateToAppCollection = { navigateDetail(SettingsPage.APP_COLLECTION.name) },
                    onNavigateToIconTheme = { navigateDetail(SettingsPage.ICON_THEME.name) },
                    onNavigateToWallpaper = { navigateDetail(SettingsPage.WALLPAPER.name) },
                    onNavigateToDock = { navigateDetail(SettingsPage.DOCK.name) },
                    onNavigateToLiquidGlass = { navigateDetail(SettingsPage.LIQUID_GLASS.name) },
                    onNavigateToGestures = { navigateDetail(SettingsPage.GESTURES.name) },
                    onNavigateToSearch = { navigateDetail(SettingsPage.SEARCH.name) },
                    onNavigateToPermissions = { navigateDetail(SettingsPage.PERMISSIONS.name) },
                    onNavigateToAppOps = { navigateDetail(SettingsPage.APP_OPS_LIST.name) },
                    onNavigateToManuals = { navigateDetail(SettingsPage.MANUALS.name) },
                    onNavigateToLanguage = { navigateDetail(SettingsPage.LANGUAGE.name) },
                    onNavigateToAdvanced = { navigateDetail(SettingsPage.ADVANCED.name) },
                    onNavigateToWidgetMaker = { navigateDetail(SettingsPage.WIDGET_MAKER.name) },
                    onNavigateToGreenify = { navigateDetail(SettingsPage.GREENIFY.name) }
                )
            }
            androidx.compose.material3.VerticalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
        }
        androidx.compose.foundation.layout.Box(modifier = Modifier.weight(if (isDualPane) 0.64f else 1f).fillMaxSize()) {
    NavHost(
        navController = navController,
        startDestination = startDestination,
        enterTransition = {
            slideInHorizontally(initialOffsetX = { it / 5 }, animationSpec = tween(260, easing = FastOutSlowInEasing)) +
                fadeIn(animationSpec = tween(220))
        },
        exitTransition = {
            slideOutHorizontally(targetOffsetX = { -it / 8 }, animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                fadeOut(animationSpec = tween(180))
        },
        popEnterTransition = {
            slideInHorizontally(initialOffsetX = { -it / 8 }, animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                fadeIn(animationSpec = tween(200))
        },
        popExitTransition = {
            slideOutHorizontally(targetOffsetX = { it / 5 }, animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                fadeOut(animationSpec = tween(180))
        }
    ) {
        composable(SettingsPage.MAIN.name) {
            SettingsMainScreen(
                listState = mainListState,
                onBack = { (context as? android.app.Activity)?.finish() },
                onNavigateToHideApps = { navController.navigate(SettingsPage.HIDE_APPS.name) },
                onNavigateToRenameApps = { navController.navigate(SettingsPage.RENAME_APPS.name) },
                onNavigateToAppLibrary = { navController.navigate(SettingsPage.APP_COLLECTION.name) },
                onNavigateToAppCollection = { navController.navigate(SettingsPage.APP_COLLECTION.name) },
                onNavigateToIconTheme = { navController.navigate(SettingsPage.ICON_THEME.name) },
                onNavigateToWallpaper = { navController.navigate(SettingsPage.WALLPAPER.name) },
                onNavigateToDock = { navController.navigate(SettingsPage.DOCK.name) },
                onNavigateToLiquidGlass = { navController.navigate(SettingsPage.LIQUID_GLASS.name) },
                onNavigateToGestures = { navController.navigate(SettingsPage.GESTURES.name) },
                onNavigateToSearch = { navController.navigate(SettingsPage.SEARCH.name) },
                onNavigateToPermissions = { navController.navigate(SettingsPage.PERMISSIONS.name) },
                onNavigateToAppOps = { navController.navigate(SettingsPage.APP_OPS_LIST.name) },
                onNavigateToManuals = { navController.navigate(SettingsPage.MANUALS.name) },
                onNavigateToLanguage = { navController.navigate(SettingsPage.LANGUAGE.name) },
                onNavigateToAdvanced = { navController.navigate(SettingsPage.ADVANCED.name) },
                onNavigateToWidgetMaker = { navController.navigate(SettingsPage.WIDGET_MAKER.name) },
                onNavigateToGreenify = { navController.navigate(SettingsPage.GREENIFY.name) }
            )
        }
        composable(SettingsPage.WALLPAPER.name) { SettingsWallpaperScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.HIDE_APPS.name) { HideAppsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.GREENIFY.name) { GreenifyScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.RENAME_APPS.name) {
            RenameAppsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToGreenify = { navController.navigate(SettingsPage.GREENIFY.name) },
                onNavigateToAppOps = { navController.navigate(SettingsPage.APP_OPS_LIST.name) },
                onNavigateToPwaManage = { navController.navigate(SettingsPage.PWA_MANAGE.name) },
                onNavigateToPermissions = { navController.navigate(SettingsPage.PERMISSIONS.name) }
            )
        }
        composable(SettingsPage.CHANGE_ICON.name) { ChangeIconScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.APP_COLLECTION.name) { SettingsAppCollectionScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.APP_LIBRARY.name) { AppLibrarySettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.ICON_THEME.name) {
            IconThemeScreen(
                onBack = { navController.popBackStack() },
                onNavigateToChangeIcon = { navController.navigate(SettingsPage.CHANGE_ICON.name) }
            )
        }
        composable(SettingsPage.DOCK.name) { DesktopSettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.LIQUID_GLASS.name) { LiquidGlassSettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.GESTURES.name) { GesturesSettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.SEARCH.name) {
            SearchSettingsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToSearchEngine = { navController.navigate(SettingsPage.SEARCH_ENGINE.name) }
            )
        }
        composable(SettingsPage.SEARCH_ENGINE.name) { SearchEngineSettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.PERMISSIONS.name) { PermissionsSettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.APP_OPS_LIST.name) {
            AppOpsListScreen(
                onBack = { navController.popBackStack() },
                onSelectApp = { pkg ->
                    selectedAppPackage = pkg
                    navController.navigate(SettingsPage.APP_OPS_DETAIL.name)
                }
            )
        }
        composable(SettingsPage.APP_OPS_DETAIL.name) {
            AppOpsDetailScreen(
                packageName = selectedAppPackage ?: "",
                onBack = { navController.popBackStack() }
            )
        }
        composable(SettingsPage.MANUALS.name) {
            ManualsScreen(
                onBack = { navController.popBackStack() },
                onNavigateToGlobalSearchManual = { navController.navigate(SettingsPage.GLOBAL_SEARCH_MANUAL.name) },
                onNavigateToIconEngineManual = { navController.navigate(SettingsPage.ICON_ENGINE_MANUAL.name) },
                onNavigateToDockManual = { navController.navigate(SettingsPage.DOCK_MANUAL.name) },
                onNavigateToDesktopGesturesManual = { navController.navigate(SettingsPage.GESTURES_MANUAL.name) },
                onNavigateToWidgetsPwaManual = { navController.navigate(SettingsPage.WIDGETS_PWA_MANUAL.name) }
            )
        }
        composable(SettingsPage.GLOBAL_SEARCH_MANUAL.name) { GlobalSearchManualScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.ICON_ENGINE_MANUAL.name) { com.liferlighdow.iteration.ui.IconEngineManualScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.DOCK_MANUAL.name) { com.liferlighdow.iteration.ui.DockStyleManualScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.GESTURES_MANUAL.name) { DesktopGesturesManualScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.WIDGETS_PWA_MANUAL.name) { WidgetsPwaManualScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.LANGUAGE.name) { LanguageSettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.ADVANCED.name) { AdvancedSettingsScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.PWA_MANAGE.name) {
            PwaManageScreen(
                onBack = { navController.popBackStack() },
                onNavigateToPwaMaker = { navController.navigate(SettingsPage.PWA_MAKER.name) }
            )
        }
        composable(SettingsPage.PWA_MAKER.name) { PwaMakerScreen(onBack = { navController.popBackStack() }) }
        composable(SettingsPage.WIDGET_MAKER.name) {
            WidgetMakerScreen(
                onBack = { navController.popBackStack() },
                onNavigateToWorkshop = { id: String ->
                    workshopWidgetId = id
                    navController.navigate(SettingsPage.WIDGET_WORKSHOP.name)
                }
            )
        }
        composable(SettingsPage.WIDGET_WORKSHOP.name) {
            WidgetWorkshopScreen(
                widgetId = workshopWidgetId ?: "",
                onBack = { navController.popBackStack() }
            )
        }
    }
    }
    }
}
