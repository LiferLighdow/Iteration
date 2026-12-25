package com.liferlighdow.iteration.ui.settings

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.viewmodel.MainViewModel
import com.liferlighdow.iteration.data.AppCollectionMode
import com.liferlighdow.iteration.utils.ActionMode
import com.liferlighdow.iteration.viewmodel.exportConfigToFile
import com.liferlighdow.iteration.viewmodel.importConfigFromFile
import com.liferlighdow.iteration.viewmodel.hasStoragePermission
import com.liferlighdow.iteration.viewmodel.requestStoragePermission
import com.liferlighdow.iteration.viewmodel.importConfig
import com.liferlighdow.iteration.viewmodel.deleteBackupFile
import com.liferlighdow.iteration.viewmodel.renameBackupFile
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.core.os.ConfigurationCompat
import androidx.compose.ui.platform.LocalConfiguration

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SettingsMainScreen(
    listState: androidx.compose.foundation.lazy.LazyListState = androidx.compose.foundation.lazy.rememberLazyListState(),
    onBack: () -> Unit,
    onNavigateToHideApps: () -> Unit,
    onNavigateToRenameApps: () -> Unit,
    onNavigateToAppLibrary: () -> Unit,
    onNavigateToAppCollection: () -> Unit = onNavigateToAppLibrary,
    onNavigateToIconTheme: () -> Unit,
    onNavigateToWallpaper: () -> Unit,
    onNavigateToDock: () -> Unit,
    onNavigateToLiquidGlass: () -> Unit,
    onNavigateToGestures: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToPermissions: () -> Unit,
    onNavigateToAppOps: () -> Unit,
    onNavigateToManuals: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToAdvanced: () -> Unit,
    onNavigateToPwaMaker: () -> Unit,
    onNavigateToWidgetMaker: () -> Unit,
    onNavigateToGreenify: () -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val actionMode by viewModel.actionMode.collectAsState()
    val isAdvancedMode = actionMode != ActionMode.ACCESSIBILITY
    var searchQuery by remember { mutableStateOf("") }

    var showRestartDialog by remember { mutableStateOf(false) }
    var showPasswordGate by remember { mutableStateOf(false) }
    var showApiWarningDialog by remember { mutableStateOf(false) }
    var showBackupFilesDialog by remember { mutableStateOf(false) }
    var showExportNameDialog by remember { mutableStateOf(false) }
    
    var backupToManage by remember { mutableStateOf<File?>(null) }
    var showDeleteBackupConfirm by remember { mutableStateOf<File?>(null) }
    var showRenameBackupDialog by remember { mutableStateOf<File?>(null) }
    var showBackupNameConflict by remember { mutableStateOf<String?>(null) }
    
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    
    val mediaPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.all { it }
        if (granted) {
            pendingAction?.invoke()
        }
        pendingAction = null
    }

    fun runWithStoragePermission(action: () -> Unit) {
        if (viewModel.hasStoragePermission(context)) {
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                val hasImages = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_MEDIA_IMAGES
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                val hasVideos = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_MEDIA_VIDEO
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                
                if (hasImages && hasVideos) {
                    action()
                } else {
                    pendingAction = action
                    mediaPermissionLauncher.launch(
                        arrayOf(
                            android.Manifest.permission.READ_MEDIA_IMAGES,
                            android.Manifest.permission.READ_MEDIA_VIDEO
                        )
                    )
                }
            } else {
                val hasStorage = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                
                if (hasStorage) {
                    action()
                } else {
                    pendingAction = action
                    mediaPermissionLauncher.launch(
                        arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                    )
                }
            }
        } else {
            viewModel.requestStoragePermission(context)
        }
    }

    // 定義所有設定項的元數據，以便進行搜尋
    val primaryColor = MaterialTheme.colorScheme.primary
    val secondaryColor = MaterialTheme.colorScheme.secondary
    val tertiaryColor = MaterialTheme.colorScheme.tertiary
    val errorColor = MaterialTheme.colorScheme.error

    val appCollectionMode by viewModel.appCollectionMode.collectAsState()
    val currentCollectionModeLabel = when (appCollectionMode) {
        AppCollectionMode.NONE -> stringResource(R.string.app_collection_mode_none)
        AppCollectionMode.APP_LIBRARY -> stringResource(R.string.app_collection_mode_library)
        AppCollectionMode.APP_DRAWER -> stringResource(R.string.app_collection_mode_drawer)
    }

    val allSettingsItems = remember(primaryColor, secondaryColor, tertiaryColor, errorColor, currentCollectionModeLabel) {
        listOf(
            // --- 核心類別 ---
            SettingsMetadata(context.getString(R.string.icon_theme_title), context.getString(R.string.settings_icon_theme_desc), Icons.Default.Palette, primaryColor, onNavigateToIconTheme),
            SettingsMetadata(context.getString(R.string.menu_wallpaper), context.getString(R.string.settings_wallpaper_desc), Icons.Default.Image, secondaryColor, onNavigateToWallpaper),
            SettingsMetadata(context.getString(R.string.pwa_manage_title), context.getString(R.string.pwa_manage_desc), Icons.Default.Public, tertiaryColor, onNavigateToPwaMaker),
            SettingsMetadata(context.getString(R.string.widget_maker_title), context.getString(R.string.widget_maker_desc), Icons.Default.Widgets, primaryColor, onNavigateToWidgetMaker),
            SettingsMetadata(context.getString(R.string.liquid_glass_title), context.getString(R.string.settings_liquid_glass_desc), Icons.Default.BlurOn, secondaryColor, onNavigateToLiquidGlass, isLiquidGlass = true),
            SettingsMetadata(context.getString(R.string.settings_home_screen), context.getString(R.string.settings_home_screen_desc), Icons.Default.Dashboard, primaryColor, onNavigateToDock),
            SettingsMetadata(context.getString(R.string.settings_app_collection_title), context.getString(R.string.app_collection_mode_current, currentCollectionModeLabel), Icons.Default.Apps, secondaryColor, onNavigateToAppCollection),
            SettingsMetadata(context.getString(R.string.settings_gestures), context.getString(R.string.settings_gestures_desc), Icons.Default.TouchApp, tertiaryColor, onNavigateToGestures),
            SettingsMetadata(context.getString(R.string.settings_search), context.getString(R.string.settings_search_desc), Icons.Default.Search, primaryColor, onNavigateToSearch),
            SettingsMetadata(context.getString(R.string.settings_permissions), context.getString(R.string.settings_permissions_desc), Icons.Default.Security, secondaryColor, onNavigateToPermissions),
            SettingsMetadata(context.getString(R.string.settings_language), context.getString(R.string.language_system_default), Icons.Default.Language, tertiaryColor, onNavigateToLanguage),
            SettingsMetadata(context.getString(R.string.settings_advanced), context.getString(R.string.settings_advanced_desc), Icons.Default.Settings, primaryColor, onNavigateToAdvanced),
            
            // --- 圖示與風格子項 ---
            SettingsMetadata(context.getString(R.string.settings_change_icon), context.getString(R.string.settings_change_icon_desc), Icons.Default.Edit, primaryColor, onNavigateToIconTheme),
            SettingsMetadata(context.getString(R.string.change_icon_shape), "", Icons.Default.Category, primaryColor, onNavigateToIconTheme),
            SettingsMetadata(context.getString(R.string.icon_pack), "", Icons.Default.AutoFixHigh, primaryColor, onNavigateToIconTheme),
            SettingsMetadata(context.getString(R.string.settings_themed_icons), context.getString(R.string.settings_themed_icons_desc), Icons.Default.InvertColors, primaryColor, onNavigateToIconTheme),
            SettingsMetadata(context.getString(R.string.app_management_center_title), context.getString(R.string.app_management_center_desc), Icons.Default.Edit, secondaryColor, onNavigateToRenameApps),
            
            // --- 桌面與 Dock 子項 ---
            SettingsMetadata(context.getString(R.string.show_minus_one), context.getString(R.string.show_minus_one_desc), Icons.Default.AutoAwesomeMotion, primaryColor, onNavigateToDock),
            SettingsMetadata(context.getString(R.string.lock_desktop), context.getString(R.string.lock_desktop_desc), Icons.Default.Lock, primaryColor, onNavigateToDock),
            SettingsMetadata(context.getString(R.string.show_status_bar), context.getString(R.string.show_status_bar_desc), Icons.Default.Expand, primaryColor, onNavigateToDock),
            SettingsMetadata(context.getString(R.string.show_nav_handle), context.getString(R.string.show_nav_handle_desc), Icons.Default.HorizontalRule, primaryColor, onNavigateToDock),
            SettingsMetadata(context.getString(R.string.settings_theme_mode), context.getString(R.string.theme_follow_system), Icons.Default.Brightness4, primaryColor, onNavigateToDock),
            SettingsMetadata(context.getString(R.string.amoled_black), context.getString(R.string.amoled_black_desc), Icons.Default.Contrast, primaryColor, onNavigateToDock),
            
            // --- Liquid Glass 子項 ---
            SettingsMetadata(context.getString(R.string.glass_dock), context.getString(R.string.glass_dock_desc), Icons.Default.BlurCircular, secondaryColor, onNavigateToLiquidGlass, isLiquidGlass = true),
            SettingsMetadata(context.getString(R.string.glass_folders_home), context.getString(R.string.glass_folders_home_desc), Icons.Default.FolderCopy, secondaryColor, onNavigateToLiquidGlass, isLiquidGlass = true),
            SettingsMetadata(context.getString(R.string.glass_search_global), context.getString(R.string.glass_search_global_desc), Icons.Default.Search, secondaryColor, onNavigateToLiquidGlass, isLiquidGlass = true),
            SettingsMetadata(context.getString(R.string.glass_widgets), context.getString(R.string.glass_widgets_desc), Icons.Default.Widgets, secondaryColor, onNavigateToLiquidGlass, isLiquidGlass = true),
            SettingsMetadata(context.getString(R.string.chromatic_aberration), "", Icons.Default.ColorLens, secondaryColor, onNavigateToLiquidGlass, isLiquidGlass = true),

            // --- 搜尋子項 ---
            SettingsMetadata(context.getString(R.string.search_func_keywords), "", Icons.Default.Key, primaryColor, onNavigateToSearch),
            SettingsMetadata(context.getString(R.string.search_func_calculator), "", Icons.Default.Calculate, primaryColor, onNavigateToSearch),
            SettingsMetadata(context.getString(R.string.search_func_unit_conv), "", Icons.Default.Straighten, primaryColor, onNavigateToSearch),
            SettingsMetadata(context.getString(R.string.search_func_currency_conv), "", Icons.Default.CurrencyExchange, primaryColor, onNavigateToSearch),
            SettingsMetadata(context.getString(R.string.search_func_files), "", Icons.Default.Folder, primaryColor, onNavigateToSearch),
            SettingsMetadata(context.getString(R.string.search_func_quick_settings), "", Icons.Default.SettingsInputComponent, primaryColor, onNavigateToSearch),

            // --- 手勢子項 ---
            SettingsMetadata(context.getString(R.string.gesture_double_tap), "", Icons.Default.TouchApp, tertiaryColor, onNavigateToGestures),
            SettingsMetadata(context.getString(R.string.gesture_swipe_up), "", Icons.Default.VerticalAlignTop, tertiaryColor, onNavigateToGestures),
            SettingsMetadata(context.getString(R.string.gesture_swipe_down), "", Icons.Default.VerticalAlignBottom, tertiaryColor, onNavigateToGestures),
            SettingsMetadata(context.getString(R.string.gesture_long_press), "", Icons.Default.Fingerprint, tertiaryColor, onNavigateToGestures),

            // --- 進階設定子項 ---
            SettingsMetadata(context.getString(R.string.material_you_title), context.getString(R.string.material_you_desc), Icons.Default.Palette, primaryColor, onNavigateToAdvanced),
            SettingsMetadata(context.getString(R.string.icon_size_title), context.getString(R.string.icon_size_desc), Icons.Default.PhotoSizeSelectLarge, primaryColor, onNavigateToAdvanced),
            SettingsMetadata(context.getString(R.string.icon_scale_title), context.getString(R.string.icon_scale_desc), Icons.Default.AspectRatio, primaryColor, onNavigateToAdvanced),
            SettingsMetadata(context.getString(R.string.nightly_cleanup_title), context.getString(R.string.nightly_cleanup_desc), Icons.Default.DeleteSweep, primaryColor, onNavigateToAdvanced),
            SettingsMetadata(context.getString(R.string.icon_cache_size_title), context.getString(R.string.icon_cache_size_desc), Icons.Default.Storage, primaryColor, onNavigateToAdvanced),
            SettingsMetadata(context.getString(R.string.pager_settings_title), "", Icons.Default.ViewCarousel, primaryColor, onNavigateToAdvanced),
            SettingsMetadata(context.getString(R.string.settings_update_check_interval), context.getString(R.string.settings_update_check_interval_desc), Icons.Default.Update, primaryColor, onNavigateToAdvanced),
            
            // --- 安全與備份 ---
            SettingsMetadata(context.getString(R.string.settings_hide_apps), context.getString(R.string.settings_hide_apps_desc), Icons.Default.VisibilityOff, tertiaryColor, {
                if (viewModel.getPassword().isNullOrEmpty()) onNavigateToHideApps() else {} 
            }, isHideApps = true),
            SettingsMetadata(context.getString(R.string.settings_greenify_title), context.getString(R.string.greenify_desc), Icons.Default.Eco, secondaryColor, onNavigateToGreenify),
            SettingsMetadata(context.getString(R.string.settings_app_ops), context.getString(R.string.settings_app_ops_desc), Icons.Default.AdminPanelSettings, tertiaryColor, onNavigateToAppOps),
            SettingsMetadata(context.getString(R.string.settings_export), context.getString(R.string.settings_backup_restore_desc), Icons.Default.Backup, secondaryColor, { }, isExport = true),
            SettingsMetadata(context.getString(R.string.settings_import), context.getString(R.string.import_from_backup), Icons.Default.Restore, primaryColor, { }, isImport = true),
            SettingsMetadata(context.getString(R.string.settings_restart_launcher), context.getString(R.string.settings_restart_desc), Icons.Default.RestartAlt, errorColor, { }, isRestart = true),
            
            // --- 其他 ---
            SettingsMetadata(context.getString(R.string.user_manual_title), context.getString(R.string.user_manual_desc), Icons.AutoMirrored.Filled.MenuBook, tertiaryColor, onNavigateToManuals)
        )
    }

    val filteredItems = remember(searchQuery, isAdvancedMode, allSettingsItems) {
        if (searchQuery.isBlank()) emptyList()
        else allSettingsItems.filter { 
            (it.label.contains(searchQuery, ignoreCase = true) || 
            it.supporting.contains(searchQuery, ignoreCase = true)) &&
            (if (it.label == context.getString(R.string.settings_greenify_title) || it.label == context.getString(R.string.settings_app_ops)) isAdvancedMode else true)
        }
    }

    Scaffold(
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                    Text(
                        text = stringResource(R.string.settings_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
                IterationSearchBar(
                    query = searchQuery,
                    placeholder = stringResource(R.string.search_settings_hint),
                    onQueryChange = { searchQuery = it }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 32.dp)
        ) {
            if (searchQuery.isNotBlank()) {
                // --- 搜尋模式 ---
                if (filteredItems.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.no_results_found, searchQuery),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    item {
                        SettingsGroup {
                            filteredItems.forEachIndexed { index, item ->
                                SettingsItem(
                                    headline = item.label,
                                    supporting = item.supporting,
                                    icon = item.icon,
                                    iconColor = item.iconColor,
                                    onClick = {
                                        when {
                                            item.isLiquidGlass -> {
                                                if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) {
                                                    showApiWarningDialog = true
                                                } else {
                                                    onNavigateToLiquidGlass()
                                                }
                                            }
                                            item.isHideApps -> {
                                                if (viewModel.getPassword().isNullOrEmpty()) onNavigateToHideApps()
                                                else showPasswordGate = true
                                            }
                                            item.isExport -> runWithStoragePermission { showExportNameDialog = true }
                                            item.isImport -> runWithStoragePermission { showBackupFilesDialog = true }
                                            item.isRestart -> showRestartDialog = true
                                            item.label == context.getString(R.string.menu_wallpaper) -> {
                                                runWithStoragePermission { item.action() }
                                            }
                                            else -> item.action()
                                        }
                                    }
                                )
                                if (index < filteredItems.size - 1) {
                                    HorizontalDivider(
                                        modifier = Modifier.padding(horizontal = 16.dp),
                                        thickness = 0.5.dp,
                                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // --- 標準模式 ---
                item {
                    SettingCategoryHeader(title = stringResource(R.string.customization))
                }
                item {
                    SettingsGroup {
                        SettingsItem(
                            headline = stringResource(R.string.settings_icon_theme),
                            supporting = stringResource(R.string.settings_icon_theme_desc),
                            icon = Icons.Default.Palette,
                            iconColor = primaryColor,
                            onClick = onNavigateToIconTheme
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.settings_rename_apps),
                            supporting = stringResource(R.string.settings_rename_apps_desc),
                            icon = Icons.Default.Edit,
                            iconColor = secondaryColor,
                            onClick = onNavigateToRenameApps
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.menu_wallpaper),
                            supporting = stringResource(R.string.settings_wallpaper_desc),
                            icon = Icons.Default.Image,
                            iconColor = tertiaryColor,
                            onClick = { runWithStoragePermission { onNavigateToWallpaper() } }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.liquid_glass_title),
                            supporting = stringResource(R.string.settings_liquid_glass_desc),
                            icon = Icons.Default.BlurOn,
                            iconColor = primaryColor,
                            onClick = {
                                if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.S) {
                                    showApiWarningDialog = true
                                } else {
                                    onNavigateToLiquidGlass()
                                }
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.pwa_manage_title),
                            supporting = stringResource(R.string.pwa_manage_desc),
                            icon = Icons.Default.Public,
                            iconColor = secondaryColor,
                            onClick = onNavigateToPwaMaker
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.widget_maker_title),
                            supporting = stringResource(R.string.widget_maker_desc),
                            icon = Icons.Default.Widgets,
                            iconColor = tertiaryColor,
                            onClick = onNavigateToWidgetMaker
                        )
                    }
                }

                item {
                    SettingCategoryHeader(title = stringResource(R.string.settings_home_screen))
                }
                item {
                    SettingsGroup {
                        SettingsItem(
                            headline = stringResource(R.string.settings_home_screen),
                            supporting = stringResource(R.string.settings_home_screen_desc),
                            icon = Icons.Default.Dashboard,
                            iconColor = primaryColor,
                            onClick = onNavigateToDock
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.settings_library),
                            supporting = stringResource(R.string.settings_library_desc),
                            icon = Icons.Default.Apps,
                            iconColor = secondaryColor,
                            onClick = onNavigateToAppLibrary
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.settings_gestures),
                            supporting = stringResource(R.string.settings_gestures_desc),
                            icon = Icons.Default.TouchApp,
                            iconColor = tertiaryColor,
                            onClick = onNavigateToGestures
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.settings_search),
                            supporting = stringResource(R.string.settings_search_desc),
                            icon = Icons.Default.Search,
                            iconColor = primaryColor,
                            onClick = onNavigateToSearch
                        )
                    }
                }

                val isAdvancedModeLocal = viewModel.actionMode.value != ActionMode.ACCESSIBILITY

                item {
                    SettingCategoryHeader(title = stringResource(R.string.settings_advanced))
                }
                item {
                    SettingsGroup {
                        SettingsItem(
                            headline = stringResource(R.string.settings_advanced),
                            supporting = stringResource(R.string.settings_advanced_desc),
                            icon = Icons.Default.Settings,
                            iconColor = primaryColor,
                            onClick = onNavigateToAdvanced
                        )
                        if (isAdvancedModeLocal) {
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            SettingsItem(
                                headline = stringResource(R.string.settings_greenify_title),
                                supporting = stringResource(R.string.greenify_desc),
                                icon = Icons.Default.Eco,
                                iconColor = secondaryColor,
                                onClick = onNavigateToGreenify
                            )
                            HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                            SettingsItem(
                                headline = stringResource(R.string.settings_app_ops),
                                supporting = stringResource(R.string.settings_app_ops_desc),
                                icon = Icons.Default.AdminPanelSettings,
                                iconColor = tertiaryColor,
                                onClick = onNavigateToAppOps
                            )
                        }
                    }
                }

                item {
                    SettingCategoryHeader(title = stringResource(R.string.security_section))
                }
                item {
                    SettingsGroup {
                        SettingsItem(
                            headline = stringResource(R.string.settings_hide_apps),
                            supporting = stringResource(R.string.settings_hide_apps_desc),
                            icon = Icons.Default.VisibilityOff,
                            iconColor = tertiaryColor,
                            onClick = {
                                if (viewModel.getPassword().isNullOrEmpty()) onNavigateToHideApps()
                                else showPasswordGate = true
                            }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.settings_permissions),
                            supporting = stringResource(R.string.settings_permissions_desc),
                            icon = Icons.Default.Security,
                            iconColor = primaryColor,
                            onClick = onNavigateToPermissions
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        
                        val appLanguage by viewModel.appLanguage.collectAsState()
                        val langOptions = listOf(
                            "" to stringResource(R.string.language_system_default),
                            "en" to stringResource(R.string.language_english),
                            "zh-TW" to stringResource(R.string.language_chinese_tw),
                            "zh-CN" to stringResource(R.string.language_chinese_cn),
                            "de" to stringResource(R.string.language_german),
                            "ru" to stringResource(R.string.language_russian),
                            "pt-BR" to stringResource(R.string.language_portuguese),
                            "es" to stringResource(R.string.language_spanish),
                            "fr" to stringResource(R.string.language_french)
                        )
                        val currentLangLabel = langOptions.find { it.first == appLanguage }?.second ?: stringResource(R.string.language_system_default)

                        SettingsItem(
                            headline = stringResource(R.string.settings_language),
                            supporting = if (appLanguage == "") stringResource(R.string.language_system_default_desc) else currentLangLabel,
                            icon = Icons.Default.Language,
                            iconColor = secondaryColor,
                            onClick = onNavigateToLanguage
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.user_manual_title),
                            supporting = stringResource(R.string.user_manual_desc),
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            iconColor = tertiaryColor,
                            onClick = onNavigateToManuals
                        )
                    }
                }

                item {
                    SettingCategoryHeader(title = stringResource(R.string.settings_backup_restore))
                }
                item {
                    SettingsGroup {
                        SettingsItem(
                            headline = stringResource(R.string.settings_export),
                            supporting = stringResource(R.string.settings_backup_restore_desc),
                            icon = Icons.Default.Backup,
                            iconColor = primaryColor,
                            onClick = { runWithStoragePermission { showExportNameDialog = true } }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.settings_import),
                            supporting = stringResource(R.string.import_from_backup),
                            icon = Icons.Default.Restore,
                            iconColor = secondaryColor,
                            onClick = { runWithStoragePermission { showBackupFilesDialog = true } }
                        )
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f))
                        SettingsItem(
                            headline = stringResource(R.string.settings_restart_launcher),
                            supporting = stringResource(R.string.settings_restart_desc),
                            icon = Icons.Default.RestartAlt,
                            iconColor = errorColor,
                            onClick = { showRestartDialog = true }
                        )
                    }
                }
            }
        }
    }

    if (showApiWarningDialog) {
        AlertDialog(
            onDismissRequest = { showApiWarningDialog = false },
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text(stringResource(R.string.compat_warning_title)) },
            text = { Text(stringResource(R.string.compat_warning_msg, android.os.Build.VERSION.SDK_INT)) },
            confirmButton = { TextButton(onClick = { showApiWarningDialog = false }) { Text(stringResource(R.string.got_it)) } }
        )
    }

    if (showRestartDialog) {
        AlertDialog(
            onDismissRequest = { showRestartDialog = false },
            title = { Text(stringResource(R.string.restart_confirm_title)) },
            text = { Text(stringResource(R.string.restart_confirm_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
                        val mainIntent = Intent.makeRestartActivityTask(intent?.component)
                        context.startActivity(mainIntent); Runtime.getRuntime().exit(0)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text(stringResource(R.string.restart)) }
            },
            dismissButton = { TextButton(onClick = { showRestartDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (showPasswordGate) {
        var input by remember { mutableStateOf("") }; var isError by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showPasswordGate = false },
            title = { Text(stringResource(R.string.security_section)) },
            text = {
                Column {
                    Text(stringResource(R.string.password_label))
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(value = input, onValueChange = { input = it; isError = false }, isError = isError, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth())
                    if (isError) Text(stringResource(R.string.incorrect_password), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = { if (input == viewModel.getPassword()) { showPasswordGate = false; onNavigateToHideApps() } else isError = true }) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = { TextButton(onClick = { showPasswordGate = false }) { Text(stringResource(R.string.cancel)) } }
        )
    }

    if (showExportNameDialog) {
        var isExporting by remember { mutableStateOf(false) }
        IterationTextInputDialog(
            title = stringResource(R.string.export_name_title),
            initialValue = "",
            placeholder = stringResource(R.string.export_name_hint),
            isLoading = isExporting,
            onDismiss = { if (!isExporting) showExportNameDialog = false },
            onConfirm = { name ->
                if (!isExporting) {
                    isExporting = true
                    viewModel.exportConfigToFile(name) { success, path ->
                        isExporting = false
                        if (success) {
                            showExportNameDialog = false
                            Toast.makeText(context, context.getString(R.string.export_success) + "\n" + path, Toast.LENGTH_LONG).show()
                        } else if (path == "EXISTS") {
                            showBackupNameConflict = if (name.isBlank()) "Default" else name
                            showExportNameDialog = false
                        } else {
                            Toast.makeText(context, context.getString(R.string.export_failed, path), Toast.LENGTH_SHORT).show()
                        }
                    }
                }
            }
        )
    }

    if (showBackupNameConflict != null) {
        AlertDialog(
            onDismissRequest = { showBackupNameConflict = null },
            title = { Text(stringResource(R.string.error_format, "")) },
            text = { Text(stringResource(R.string.backup_name_exists)) },
            confirmButton = { TextButton(onClick = { showBackupNameConflict = null }) { Text(stringResource(R.string.got_it)) } }
        )
    }

    if (showBackupFilesDialog) {
        val documentsDir = android.os.Environment.getExternalStoragePublicDirectory(android.os.Environment.DIRECTORY_DOCUMENTS)
        val backupDir = File(documentsDir, "Iteration/Backup")
        val configLayout = LocalConfiguration.current
        var files by remember { mutableStateOf(backupDir.listFiles { f -> f.extension.equals("json", true) || f.extension.equals("iteration", true) || f.extension.equals("zip", true) }?.sortedByDescending { it.lastModified() } ?: emptyList()) }

        fun refreshFiles() {
            files = backupDir.listFiles { f -> f.extension.equals("json", true) || f.extension.equals("iteration", true) || f.extension.equals("zip", true) }?.sortedByDescending { it.lastModified() } ?: emptyList()
        }

        AlertDialog(
            onDismissRequest = { showBackupFilesDialog = false },
            title = { Text(stringResource(R.string.settings_import)) },
            text = {
                if (files.isEmpty()) Text(stringResource(R.string.no_backups_found))
                else LazyColumn(Modifier.heightIn(max = 400.dp)) {
                    items(files.size) { index ->
                        val file = files[index]
                        ListItem(
                            headlineContent = { Text(file.name) },
                            supportingContent = { 
                                val locale = ConfigurationCompat.getLocales(configLayout).get(0) ?: Locale.US
                                val date = SimpleDateFormat("yyyy-MM-dd HH:mm", locale).format(Date(file.lastModified()))
                                Text(date) 
                            },
                            modifier = Modifier.combinedClickable(
                                onClick = {
                                    showBackupFilesDialog = false
                                    try {
                                        if (viewModel.importConfigFromFile(file)) Toast.makeText(context, context.getString(R.string.import_success), Toast.LENGTH_LONG).show()
                                        else Toast.makeText(context, context.getString(R.string.import_failed), Toast.LENGTH_SHORT).show()
                                    } catch (e: Exception) { Toast.makeText(context, context.getString(R.string.import_failed_msg, e.message), Toast.LENGTH_SHORT).show() }
                                },
                                onLongClick = { backupToManage = file }
                            )
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showBackupFilesDialog = false }) { Text(stringResource(R.string.cancel)) } }
        )
        
        if (backupToManage != null) {
            AlertDialog(
                onDismissRequest = { backupToManage = null },
                title = { Text(backupToManage!!.name) },
                text = {
                    Column {
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.rename)) }, 
                            leadingContent = { Icon(Icons.Default.Edit, null) }, 
                            modifier = Modifier.clickable { showRenameBackupDialog = backupToManage; backupToManage = null }
                        )
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }, 
                            leadingContent = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) }, 
                            modifier = Modifier.clickable { showDeleteBackupConfirm = backupToManage; backupToManage = null }
                        )
                    }
                },
                confirmButton = { }
            )
        }

        if (showDeleteBackupConfirm != null) {
            AlertDialog(
                onDismissRequest = { showDeleteBackupConfirm = null },
                title = { Text(stringResource(R.string.delete)) },
                text = { Text(stringResource(R.string.delete_backup_confirm)) },
                confirmButton = {
                    Button(onClick = {
                        viewModel.deleteBackupFile(showDeleteBackupConfirm!!) { success ->
                            if (success) {
                                Toast.makeText(context, context.getString(R.string.done), Toast.LENGTH_SHORT).show()
                                refreshFiles()
                            }
                            showDeleteBackupConfirm = null
                        }
                    }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text(stringResource(R.string.delete)) }
                },
                dismissButton = { TextButton(onClick = { showDeleteBackupConfirm = null }) { Text(stringResource(R.string.cancel)) } }
            )
        }

        if (showRenameBackupDialog != null) {
            val fileToRename = showRenameBackupDialog!!
            IterationTextInputDialog(
                title = stringResource(R.string.rename_backup_title),
                initialValue = fileToRename.name.substringBeforeLast("."),
                onDismiss = { showRenameBackupDialog = null },
                onConfirm = { newName ->
                    viewModel.renameBackupFile(fileToRename, newName) { success, msg ->
                        if (success) { 
                            showRenameBackupDialog = null
                            Toast.makeText(context, context.getString(R.string.done), Toast.LENGTH_SHORT).show()
                            refreshFiles()
                        }
                        else if (msg == "EXISTS") {
                            showBackupNameConflict = newName
                            showRenameBackupDialog = null
                        }
                        else Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            )
        }
    }
}
