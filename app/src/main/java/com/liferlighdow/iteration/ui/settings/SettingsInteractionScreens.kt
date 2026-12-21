package com.liferlighdow.iteration.ui.settings

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppCollectionMode
import com.liferlighdow.iteration.data.DrawerSearchBarPosition
import com.liferlighdow.iteration.data.DrawerStyle
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.ui.AppPickerDialog
import com.liferlighdow.iteration.ui.DockStyle
import com.liferlighdow.iteration.ui.DockTheme
import com.liferlighdow.iteration.ui.ThemeMode
import com.liferlighdow.iteration.utils.GestureAction
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.viewmodel.*

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopSettingsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val desktopRows by viewModel.desktopRows.collectAsState()
    val hideAppLabel by viewModel.hideAppLabel.collectAsState()
    val dockStyle by viewModel.dockStyle.collectAsState()
    val dockCornerRadius by viewModel.dockCornerRadius.collectAsState()
    val showMinusOnePage by viewModel.showMinusOnePage.collectAsState()
    val showAppLibrary by viewModel.showAppLibrary.collectAsState()
    val isDesktopLocked by viewModel.isDesktopLocked.collectAsState()
    val isFreeGridEnabled by viewModel.isFreeGridEnabled.collectAsState()
    val autoAddAppsToHome by viewModel.autoAddAppsToHome.collectAsState()
    val showStatusBar by viewModel.showStatusBar.collectAsState()
    val showNavigationBar by viewModel.showNavigationBar.collectAsState()
    val dockOffset by viewModel.dockOffset.collectAsState()
    val themeMode by viewModel.themeMode.collectAsState()
    val isAmoledBlack by viewModel.isAmoledBlack.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.desktop_settings_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }

            // --- Layout & Behavior ---
            item {
                SettingsSection(title = stringResource(R.string.layout_settings)) {
                    SettingSwitchItem(
                        icon = Icons.Default.AutoAwesomeMotion,
                        title = stringResource(R.string.show_minus_one),
                        supportingText = stringResource(R.string.show_minus_one_desc),
                        checked = showMinusOnePage,
                        onCheckedChange = { viewModel.setShowMinusOnePage(it) }
                    )

                    val appCollectionMode by viewModel.appCollectionMode.collectAsState()
                    var expandedAppCollectionMode by remember { mutableStateOf(false) }
                    val appCollectionModeOptions = remember {
                        listOf(
                            AppCollectionMode.NONE,
                            AppCollectionMode.APP_LIBRARY,
                            AppCollectionMode.APP_DRAWER
                        )
                    }
                    val currentAppCollectionModeLabel = when (appCollectionMode) {
                        AppCollectionMode.NONE -> stringResource(R.string.app_collection_mode_none)
                        AppCollectionMode.APP_LIBRARY -> stringResource(R.string.app_collection_mode_library)
                        AppCollectionMode.APP_DRAWER -> stringResource(R.string.app_collection_mode_drawer)
                    }

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.app_collection_mode_title)) },
                        supportingContent = { Text(stringResource(R.string.app_collection_mode_current, currentAppCollectionModeLabel)) },
                        leadingContent = { Icon(Icons.Default.Apps, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { expandedAppCollectionMode = true }
                    )
                    DropdownMenu(
                        expanded = expandedAppCollectionMode,
                        onDismissRequest = { expandedAppCollectionMode = false }
                    ) {
                        appCollectionModeOptions.forEach { mode ->
                            val label = when (mode) {
                                AppCollectionMode.NONE -> stringResource(R.string.app_collection_mode_none)
                                AppCollectionMode.APP_LIBRARY -> stringResource(R.string.app_collection_mode_library)
                                AppCollectionMode.APP_DRAWER -> stringResource(R.string.app_collection_mode_drawer)
                            }
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    viewModel.setAppCollectionMode(mode)
                                    expandedAppCollectionMode = false
                                }
                            )
                        }
                    }

                    AnimatedVisibility(visible = appCollectionMode == AppCollectionMode.APP_DRAWER) {
                        Column {
                            val drawerBackgroundAlpha by viewModel.drawerBackgroundAlpha.collectAsState()
                            val drawerVerticalSpacing by viewModel.drawerVerticalSpacing.collectAsState()
                            val drawerSearchBarPosition by viewModel.drawerSearchBarPosition.collectAsState()
                            val drawerStyle by viewModel.drawerStyle.collectAsState()

                            var expandedDrawerPosition by remember { mutableStateOf(false) }
                            var expandedDrawerStyle by remember { mutableStateOf(false) }

                            SettingSliderItem(
                                label = stringResource(R.string.drawer_background_alpha_label, (drawerBackgroundAlpha * 100).toInt()),
                                value = drawerBackgroundAlpha,
                                defaultValue = 0.78f,
                                onValueChange = { viewModel.setDrawerBackgroundAlpha(it) },
                                valueRange = 0.0f..1.0f,
                                onIncrement = { viewModel.setDrawerBackgroundAlpha((drawerBackgroundAlpha + 0.05f).coerceAtMost(1f)) },
                                onDecrement = { viewModel.setDrawerBackgroundAlpha((drawerBackgroundAlpha - 0.05f).coerceAtLeast(0f)) }
                            )

                            SettingSliderItem(
                                label = stringResource(R.string.drawer_vertical_spacing_label, drawerVerticalSpacing.toInt()),
                                value = drawerVerticalSpacing,
                                defaultValue = 16f,
                                onValueChange = { viewModel.setDrawerVerticalSpacing(it) },
                                valueRange = 4.0f..32.0f,
                                onIncrement = { viewModel.setDrawerVerticalSpacing((drawerVerticalSpacing + 1f).coerceAtMost(32f)) },
                                onDecrement = { viewModel.setDrawerVerticalSpacing((drawerVerticalSpacing - 1f).coerceAtLeast(4f)) }
                            )

                            val currentPositionLabel = when (drawerSearchBarPosition) {
                                DrawerSearchBarPosition.TOP -> stringResource(R.string.drawer_search_bar_position_top)
                                DrawerSearchBarPosition.BOTTOM -> stringResource(R.string.drawer_search_bar_position_bottom)
                            }
                            ListItem(
                                headlineContent = { Text(stringResource(R.string.drawer_search_bar_position_title)) },
                                supportingContent = { Text(stringResource(R.string.drawer_search_bar_position_current, currentPositionLabel)) },
                                leadingContent = { Icon(Icons.Default.Search, null, tint = MaterialTheme.colorScheme.primary) },
                                trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { expandedDrawerPosition = true }
                            )
                            DropdownMenu(
                                expanded = expandedDrawerPosition,
                                onDismissRequest = { expandedDrawerPosition = false }
                            ) {
                                DrawerSearchBarPosition.entries.forEach { pos ->
                                    val label = when (pos) {
                                        DrawerSearchBarPosition.TOP -> stringResource(R.string.drawer_search_bar_position_top)
                                        DrawerSearchBarPosition.BOTTOM -> stringResource(R.string.drawer_search_bar_position_bottom)
                                    }
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            viewModel.setDrawerSearchBarPosition(pos)
                                            expandedDrawerPosition = false
                                        }
                                    )
                                }
                            }

                            val currentStyleLabel = when (drawerStyle) {
                                DrawerStyle.VERTICAL_SCROLL -> stringResource(R.string.drawer_style_vertical)
                                DrawerStyle.HORIZONTAL_PAGED -> stringResource(R.string.drawer_style_paged)
                            }
                            ListItem(
                                headlineContent = { Text(stringResource(R.string.drawer_style_title)) },
                                supportingContent = { Text(stringResource(R.string.drawer_style_current, currentStyleLabel)) },
                                leadingContent = { Icon(Icons.Default.ViewCarousel, null, tint = MaterialTheme.colorScheme.primary) },
                                trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                modifier = Modifier.clickable { expandedDrawerStyle = true }
                            )
                            DropdownMenu(
                                expanded = expandedDrawerStyle,
                                onDismissRequest = { expandedDrawerStyle = false }
                            ) {
                                DrawerStyle.entries.forEach { style ->
                                    val label = when (style) {
                                        DrawerStyle.VERTICAL_SCROLL -> stringResource(R.string.drawer_style_vertical)
                                        DrawerStyle.HORIZONTAL_PAGED -> stringResource(R.string.drawer_style_paged)
                                    }
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            viewModel.setDrawerStyle(style)
                                            expandedDrawerStyle = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    SettingSwitchItem(
                        icon = Icons.Default.Lock,
                        title = stringResource(R.string.lock_desktop),
                        supportingText = stringResource(R.string.lock_desktop_desc),
                        checked = isDesktopLocked,
                        onCheckedChange = { viewModel.setDesktopLocked(it) }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.GridOn,
                        title = stringResource(R.string.free_grid_title),
                        supportingText = stringResource(R.string.free_grid_desc),
                        checked = isFreeGridEnabled,
                        onCheckedChange = { viewModel.setFreeGridEnabled(it) }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.AddBox,
                        title = stringResource(R.string.settings_auto_add_apps),
                        supportingText = stringResource(R.string.settings_auto_add_apps_desc),
                        checked = autoAddAppsToHome,
                        onCheckedChange = { viewModel.setAutoAddAppsToHome(it) }
                    )

                    var expandedGrid by remember { mutableStateOf(false) }
                    val configuration = LocalConfiguration.current
                    val isLongScreen = configuration.screenHeightDp.toFloat() / configuration.screenWidthDp.toFloat() >= 1.8f

                    val gridOptions = remember(isLongScreen) {
                        val list = mutableListOf(0 to 0, 5 to 5, 6 to 6)
                        if (isLongScreen) {
                            list.add(7 to 7)
                            list.add(-1 to -1)
                        }
                        list
                    }.map { (value, _) ->
                        value to when(value) {
                            0 -> stringResource(R.string.auto_adaptive)
                            5 -> stringResource(R.string.layout_4x5)
                            6 -> stringResource(R.string.layout_4x6)
                            7 -> stringResource(R.string.layout_4x7)
                            else -> stringResource(R.string.layout_4x6_balanced)
                        }
                    }
                    val currentGridLabel = gridOptions.find { it.first == desktopRows }?.second ?: stringResource(R.string.auto_adaptive)

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.layout_rows)) },
                        supportingContent = { Text(stringResource(R.string.layout_rows_current, currentGridLabel)) },
                        leadingContent = { Icon(Icons.Default.GridOn, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { expandedGrid = true }
                    )
                    DropdownMenu(expanded = expandedGrid, onDismissRequest = { expandedGrid = false }) {
                        gridOptions.forEach { (value, label) ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { viewModel.setDesktopRows(value); expandedGrid = false })
                        }
                    }

                    val screenRatio = configuration.screenHeightDp.toFloat() / configuration.screenWidthDp.toFloat()
                    val rowsToCheck = if (desktopRows == 0) (if (screenRatio < 1.8f) 5 else if (screenRatio >= 2.22f) 7 else 6) else desktopRows
                    val isLayoutForcingHideLabel = if (rowsToCheck >= 7) screenRatio < 2.22f else false
                    SettingSwitchItem(
                        icon = Icons.Default.VisibilityOff,
                        title = stringResource(R.string.hide_app_labels_title),
                        supportingText = if (isLayoutForcingHideLabel) stringResource(R.string.hide_app_labels_forced_desc) else stringResource(R.string.hide_app_labels_desc),
                        checked = if (isLayoutForcingHideLabel) true else hideAppLabel,
                        enabled = !isLayoutForcingHideLabel,
                        onCheckedChange = { viewModel.setHideAppLabel(it) }
                    )
                }
            }

            // --- System UI ---
            item {
                SettingsSection(title = stringResource(R.string.settings_system_ui)) {
                    SettingSwitchItem(
                        icon = Icons.Default.Expand,
                        title = stringResource(R.string.show_status_bar),
                        supportingText = stringResource(R.string.show_status_bar_desc),
                        checked = showStatusBar,
                        onCheckedChange = { viewModel.setShowStatusBar(it) }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.HorizontalRule,
                        title = stringResource(R.string.show_nav_handle),
                        supportingText = stringResource(R.string.show_nav_handle_desc),
                        checked = showNavigationBar,
                        onCheckedChange = { viewModel.setShowNavigationBar(it) }
                    )

                    if (!showNavigationBar) {
                        SettingSliderItem(
                            label = stringResource(R.string.dock_offset_label, dockOffset.toInt()),
                            value = dockOffset,
                            defaultValue = 0f,
                            onValueChange = { viewModel.setDockOffset(it) },
                            valueRange = 0f..20f,
                            onIncrement = { viewModel.setDockOffset((dockOffset + 1f).coerceAtMost(20f)) },
                            onDecrement = { viewModel.setDockOffset((dockOffset - 1f).coerceAtLeast(0f)) }
                        )
                    }
                }
            }

            // --- Theme ---
            item {
                SettingsSection(title = stringResource(R.string.settings_theme_mode)) {
                    var expanded by remember { mutableStateOf(false) }
                    val options = listOf(
                        ThemeMode.LIGHT to stringResource(R.string.theme_light),
                        ThemeMode.DARK to stringResource(R.string.theme_dark),
                        ThemeMode.FOLLOW_SYSTEM to stringResource(R.string.theme_follow_system)
                    )
                    val currentLabel = options.find { it.first == themeMode }?.second ?: stringResource(R.string.theme_follow_system)

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_theme_mode)) },
                        supportingContent = { Text(currentLabel) },
                        leadingContent = { Icon(Icons.Default.Palette, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = {
                            Box {
                                IconButton(onClick = { expanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    options.forEach { (mode, label) ->
                                        DropdownMenuItem(
                                            text = { Text(label) },
                                            onClick = {
                                                viewModel.setThemeMode(mode)
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { expanded = true }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.Contrast,
                        title = stringResource(R.string.amoled_black),
                        supportingText = stringResource(R.string.amoled_black_desc),
                        checked = isAmoledBlack,
                        onCheckedChange = { viewModel.setAmoledBlack(it) }
                    )

                    val isProvisionedBlurEnabled by viewModel.isProvisionedBlurEnabled.collectAsState()
                    var showProvisionedBlurDialog by remember { mutableStateOf(false) }

                    SettingSwitchItem(
                        icon = Icons.Default.BlurOn,
                        title = stringResource(R.string.provisioned_blur),
                        supportingText = stringResource(R.string.provisioned_blur_desc),
                        checked = isProvisionedBlurEnabled,
                        onCheckedChange = { viewModel.setProvisionedBlurEnabled(it) }
                    )
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.provisioned_blur_dialog_title)) },
                        supportingContent = { Text(stringResource(R.string.component_configs_title)) },
                        leadingContent = { Icon(Icons.Default.Tune, null, tint = MaterialTheme.colorScheme.primary) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showProvisionedBlurDialog = true }
                    )

                    if (showProvisionedBlurDialog) {
                        val dockBlur by viewModel.isProvisionedBlurDockEnabled.collectAsState()
                        val folderBlur by viewModel.isProvisionedBlurFolderEnabled.collectAsState()
                        val searchBlur by viewModel.isProvisionedBlurSearchEnabled.collectAsState()
                        val widgetBlur by viewModel.isProvisionedBlurWidgetsEnabled.collectAsState()
                        val buttonBlur by viewModel.isProvisionedBlurButtonEnabled.collectAsState()
                        val iconBlur by viewModel.isProvisionedBlurAppIconEnabled.collectAsState()

                        AlertDialog(
                            onDismissRequest = { showProvisionedBlurDialog = false },
                            title = { Text(stringResource(R.string.provisioned_blur_dialog_title)) },
                            text = {
                                Column {
                                    class ComponentItem(val label: String, val checked: Boolean, val onCheckedChange: (Boolean) -> Unit)
                                    val components = listOf(
                                        ComponentItem(stringResource(R.string.component_dock), dockBlur) { viewModel.setProvisionedBlurDockEnabled(it) },
                                        ComponentItem(stringResource(R.string.component_folder), folderBlur) { viewModel.setProvisionedBlurFolderEnabled(it) },
                                        ComponentItem(stringResource(R.string.component_search), searchBlur) { viewModel.setProvisionedBlurSearchEnabled(it) },
                                        ComponentItem(stringResource(R.string.component_widget), widgetBlur) { viewModel.setProvisionedBlurWidgetsEnabled(it) },
                                        ComponentItem(stringResource(R.string.component_button), buttonBlur) { viewModel.setProvisionedBlurButtonEnabled(it) },
                                        ComponentItem(stringResource(R.string.component_icon), iconBlur) { viewModel.setProvisionedBlurAppIconEnabled(it) }
                                    )
                                    components.forEach { item ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { item.onCheckedChange(!item.checked) }
                                                .padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Checkbox(checked = item.checked, onCheckedChange = item.onCheckedChange)
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(item.label, style = MaterialTheme.typography.bodyLarge)
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                Button(onClick = { showProvisionedBlurDialog = false }) {
                                    Text(stringResource(R.string.apply))
                                }
                            }
                        )
                    }
                }
            }

            // --- Background Overlay (全域背景遮罩) ---
            item {
                SettingsSection(title = stringResource(R.string.wallpaper_color_overlay)) {
                    val globalColorOverlay by viewModel.wallpaperColorOverlay.collectAsState()
                    var showGlobalColorOverlayDialog by remember { mutableStateOf(false) }

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.wallpaper_color_overlay)) },
                        supportingContent = { Text(if (globalColorOverlay != 0) stringResource(R.string.customized) else stringResource(R.string.unknown)) },
                        leadingContent = { Icon(Icons.Default.FormatColorFill, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showGlobalColorOverlayDialog = true }
                    )

                    if (globalColorOverlay != 0) {
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.wallpaper_delete_color_overlay), color = MaterialTheme.colorScheme.error) },
                            leadingContent = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                viewModel.setWallpaperColorOverlay(0)
                            }
                        )
                    }

                    if (showGlobalColorOverlayDialog) {
                        var tempOverlayColor by remember(globalColorOverlay) { mutableIntStateOf(if (globalColorOverlay != 0) globalColorOverlay else 0x50000000) }

                        AlertDialog(
                            onDismissRequest = { showGlobalColorOverlayDialog = false },
                            title = { Text(stringResource(R.string.wallpaper_color_overlay)) },
                            text = {
                                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                    ColorPicker(
                                        initialColor = tempOverlayColor,
                                        onColorChanged = { tempOverlayColor = it },
                                        showAlpha = true
                                    )
                                }
                            },
                            confirmButton = {
                                Button(onClick = {
                                    viewModel.setWallpaperColorOverlay(tempOverlayColor)
                                    showGlobalColorOverlayDialog = false
                                }) { Text(stringResource(R.string.save)) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showGlobalColorOverlayDialog = false }) { Text(stringResource(R.string.cancel)) }
                            }
                        )
                    }
                }
            }

            // --- Bottom Bar ---
            item {
                SettingsSection(title = stringResource(R.string.settings_bottom_bar)) {
                    var expandedStyle by remember { mutableStateOf(false) }
                    val styleOptions = listOf(
                        DockStyle.MODERN to stringResource(R.string.dock_style_modern),
                        DockStyle.CLASSIC to stringResource(R.string.dock_style_classic),
                        DockStyle.PLATFORM to stringResource(R.string.dock_style_platform),
                        DockStyle.LITE to stringResource(R.string.dock_style_lite)
                    )
                    val currentStyleLabel = styleOptions.find { it.first == dockStyle }?.second ?: stringResource(R.string.dock_style_modern)

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.dock_style)) },
                        supportingContent = { Text(stringResource(R.string.dock_style_current, currentStyleLabel)) },
                        leadingContent = { Icon(Icons.Default.ViewStream, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { expandedStyle = true }
                    )
                    DropdownMenu(expanded = expandedStyle, onDismissRequest = { expandedStyle = false }) {
                        styleOptions.forEach { (style, label) ->
                            DropdownMenuItem(text = { Text(label) }, onClick = { viewModel.setDockStyle(style); expandedStyle = false })
                        }
                    }

                    if (dockStyle != DockStyle.LITE) {
                        val dockTheme by viewModel.dockTheme.collectAsState()
                        val dockCustomColor by viewModel.dockCustomColor.collectAsState()
                        var expandedTheme by remember { mutableStateOf(false) }
                        var showCustomColorPicker by remember { mutableStateOf(false) }

                        val themeOptions = listOf(
                            DockTheme.FOLLOW_SYSTEM to stringResource(R.string.dock_theme_follow_system),
                            DockTheme.WHITE to stringResource(R.string.dock_theme_white),
                            DockTheme.DARK to stringResource(R.string.dock_theme_dark),
                            DockTheme.CUSTOM to stringResource(R.string.dock_theme_custom)
                        )
                        val currentThemeLabel = themeOptions.find { it.first == dockTheme }?.second ?: stringResource(R.string.dock_theme_follow_system)

                        ListItem(
                            headlineContent = { Text(stringResource(R.string.dock_theme)) },
                            supportingContent = { Text(stringResource(R.string.dock_theme_current, currentThemeLabel)) },
                            leadingContent = { Icon(Icons.Default.Palette, null, tint = MaterialTheme.colorScheme.primary) },
                            trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable { expandedTheme = true }
                        )
                        DropdownMenu(expanded = expandedTheme, onDismissRequest = { expandedTheme = false }) {
                            themeOptions.forEach { (theme, label) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        expandedTheme = false
                                        if (theme == DockTheme.CUSTOM) {
                                            showCustomColorPicker = true
                                        } else {
                                            viewModel.setDockTheme(theme)
                                        }
                                    }
                                )
                            }
                        }

                        if (showCustomColorPicker) {
                            var tempColor by remember(dockCustomColor) { mutableIntStateOf(if (dockCustomColor != 0) dockCustomColor else android.graphics.Color.WHITE) }
                            AlertDialog(
                                onDismissRequest = { showCustomColorPicker = false },
                                title = { Text(stringResource(R.string.dock_theme_custom)) },
                                text = {
                                    ColorPicker(
                                        initialColor = tempColor,
                                        onColorChanged = { tempColor = it },
                                        showAlpha = false
                                    )
                                },
                                confirmButton = {
                                    Button(onClick = {
                                        viewModel.setDockTheme(DockTheme.CUSTOM)
                                        viewModel.setDockCustomColor(tempColor)
                                        showCustomColorPicker = false
                                    }) { Text(stringResource(R.string.apply)) }
                                },
                                dismissButton = {
                                    TextButton(onClick = { showCustomColorPicker = false }) { Text(stringResource(R.string.cancel)) }
                                }
                            )
                        }

                        if (dockTheme != DockTheme.FOLLOW_SYSTEM) {
                            val dockOpacity by viewModel.dockOpacity.collectAsState()
                            SettingSliderItem(
                                label = stringResource(R.string.dock_opacity_label, (dockOpacity * 100).toInt()),
                                value = dockOpacity * 100f,
                                defaultValue = 30f,
                                onValueChange = { viewModel.setDockOpacity(it / 100f) },
                                valueRange = 0f..100f,
                                onIncrement = { viewModel.setDockOpacity(((dockOpacity * 100f + 5f).coerceAtMost(100f)) / 100f) },
                                onDecrement = { viewModel.setDockOpacity(((dockOpacity * 100f - 5f).coerceAtLeast(0f)) / 100f) }
                            )
                        }


                    }

                    if (dockStyle == DockStyle.MODERN) {
                        SettingSliderItem(
                            label = stringResource(R.string.dock_radius_label, dockCornerRadius.toInt()),
                            value = dockCornerRadius,
                            defaultValue = 42f,
                            onValueChange = { viewModel.setDockCornerRadius(it) },
                            valueRange = 0f..50f,
                            onIncrement = { viewModel.setDockCornerRadius((dockCornerRadius + 1f).coerceAtMost(50f)) },
                            onDecrement = { viewModel.setDockCornerRadius((dockCornerRadius - 1f).coerceAtLeast(0f)) }
                        )
                    }
                }
            }

            // --- Home Menu Options ---
            item {
                SettingsSection(title = stringResource(R.string.home_menu_options)) {
                    val menuOptions by viewModel.homeMenuOptions.collectAsState()
                    var showAppMenuDialog by remember { mutableStateOf(false) }
                    val desktopMenuOptions by viewModel.desktopMenuOptions.collectAsState()
                    var showDesktopMenuDialog by remember { mutableStateOf(false) }

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.app_menu_title)) },
                        supportingContent = { Text(stringResource(R.string.app_menu_desc)) },
                        leadingContent = { Icon(Icons.Default.Menu, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showAppMenuDialog = true }
                    )

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.desktop_menu_title)) },
                        supportingContent = { Text(stringResource(R.string.desktop_menu_desc)) },
                        leadingContent = { Icon(Icons.Default.Menu, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showDesktopMenuDialog = true }
                    )

                    if (showDesktopMenuDialog) {
                        var tempSelected by remember(desktopMenuOptions) { mutableStateOf(desktopMenuOptions.toMutableSet()) }
                        val availableDesktopOptions = listOf(
                            "add_widget" to R.string.menu_add_widget,
                            "add_shortcut" to R.string.menu_add_shortcut,
                            "new_folder" to R.string.menu_new_folder,
                            "delete_page" to R.string.menu_delete_page,
                            "wallpaper" to R.string.menu_wallpaper,
                            "set_default" to R.string.menu_set_default,
                            "settings" to R.string.menu_launcher_settings
                        )

                        AlertDialog(
                            onDismissRequest = { showDesktopMenuDialog = false },
                            title = { Text(stringResource(R.string.desktop_menu_title)) },
                            text = {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    availableDesktopOptions.forEach { (key, resId) ->
                                        val isChecked = tempSelected.contains(key)
                                        val isLockedOption = isDesktopLocked && key != "wallpaper" && key != "settings"

                                        ListItem(
                                            headlineContent = { 
                                                Text(
                                                    stringResource(resId),
                                                    color = if (isLockedOption) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                                                ) 
                                            },
                                            supportingContent = if (isLockedOption) {
                                                { Text("鎖定桌面時停用", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error) }
                                            } else null,
                                            trailingContent = {
                                                Checkbox(
                                                    checked = isChecked && !isLockedOption,
                                                    enabled = !isLockedOption,
                                                    onCheckedChange = null
                                                )
                                            },
                                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable(enabled = !isLockedOption) {
                                                    val newSet = tempSelected.toMutableSet()
                                                    if (isChecked) {
                                                        if (newSet.size > 1) {
                                                            newSet.remove(key)
                                                            tempSelected = newSet
                                                        } else {
                                                            Toast.makeText(context, context.getString(R.string.app_menu_at_least_one), Toast.LENGTH_SHORT).show()
                                                        }
                                                    } else {
                                                        newSet.add(key)
                                                        tempSelected = newSet
                                                    }
                                                }
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                Button(onClick = {
                                    if (tempSelected.isNotEmpty()) {
                                        viewModel.setDesktopMenuOptions(tempSelected)
                                        showDesktopMenuDialog = false
                                    } else {
                                        Toast.makeText(context, context.getString(R.string.app_menu_at_least_one), Toast.LENGTH_SHORT).show()
                                    }
                                }) { Text(stringResource(R.string.save)) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDesktopMenuDialog = false }) { Text(stringResource(R.string.cancel)) }
                            }
                        )
                    }

                    if (showAppMenuDialog) {
                        var tempSelected by remember(menuOptions) { mutableStateOf(menuOptions.toMutableSet()) }
                        val availableOptions = listOf(
                            "delete_home" to R.string.menu_delete_home,
                            "edit" to R.string.menu_edit,
                            "uninstall" to R.string.menu_uninstall,
                            "shortcuts" to R.string.menu_shortcuts,
                            "freeze" to R.string.menu_freeze,
                            "hide" to R.string.menu_hide,
                            "favorite" to R.string.menu_add_favorite,
                            "app_info" to R.string.menu_app_info
                        )

                        AlertDialog(
                            onDismissRequest = { showAppMenuDialog = false },
                            title = { Text(stringResource(R.string.app_menu_title)) },
                            text = {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                ) {
                                    availableOptions.forEach { (key, resId) ->
                                        val isChecked = tempSelected.contains(key)
                                        ListItem(
                                            headlineContent = { Text(stringResource(resId)) },
                                            trailingContent = {
                                                Checkbox(
                                                    checked = isChecked,
                                                    onCheckedChange = null
                                                )
                                            },
                                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    val newSet = tempSelected.toMutableSet()
                                                    if (isChecked) {
                                                        if (newSet.size > 1) {
                                                            newSet.remove(key)
                                                            tempSelected = newSet
                                                        } else {
                                                            Toast.makeText(context, context.getString(R.string.app_menu_at_least_one), Toast.LENGTH_SHORT).show()
                                                        }
                                                    } else {
                                                        newSet.add(key)
                                                        tempSelected = newSet
                                                    }
                                                }
                                        )
                                    }
                                }
                            },
                            confirmButton = {
                                Button(onClick = {
                                    if (tempSelected.isNotEmpty()) {
                                        viewModel.setHomeMenuOptions(tempSelected)
                                        showAppMenuDialog = false
                                    } else {
                                        Toast.makeText(context, context.getString(R.string.app_menu_at_least_one), Toast.LENGTH_SHORT).show()
                                    }
                                }) { Text(stringResource(R.string.save)) }
                            },
                            dismissButton = {
                                TextButton(onClick = { showAppMenuDialog = false }) { Text(stringResource(R.string.cancel)) }
                            }
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}



@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GesturesSettingsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val doubleTapAction by viewModel.doubleTapAction.collectAsState()
    val swipeUpAction by viewModel.swipeUpAction.collectAsState()
    val swipeDownAction by viewModel.swipeDownAction.collectAsState()
    val isSwipeDownSplit by viewModel.isSwipeDownSplit.collectAsState()
    val swipeDownLeftAction by viewModel.swipeDownLeftAction.collectAsState()
    val swipeDownRightAction by viewModel.swipeDownRightAction.collectAsState()
    val longPressAction by viewModel.longPressAction.collectAsState()
    val twoFingerSwipeUpAction by viewModel.twoFingerSwipeUpAction.collectAsState()
    val twoFingerSwipeDownAction by viewModel.twoFingerSwipeDownAction.collectAsState()
    val doubleTapApp by viewModel.doubleTapApp.collectAsState()
    val swipeUpApp by viewModel.swipeUpApp.collectAsState()
    val swipeDownApp by viewModel.swipeDownApp.collectAsState()
    val swipeDownLeftApp by viewModel.swipeDownLeftApp.collectAsState()
    val swipeDownRightApp by viewModel.swipeDownRightApp.collectAsState()
    val longPressApp by viewModel.longPressApp.collectAsState()
    val twoFingerSwipeUpApp by viewModel.twoFingerSwipeUpApp.collectAsState()
    val twoFingerSwipeDownApp by viewModel.twoFingerSwipeDownApp.collectAsState()
    val allApps by viewModel.allApps.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()

    var showDoubleTapDialog by remember { mutableStateOf(false) }
    var showSwipeUpDialog by remember { mutableStateOf(false) }
    var showSwipeDownDialog by remember { mutableStateOf(false) }
    var showSwipeDownLeftDialog by remember { mutableStateOf(false) }
    var showSwipeDownRightDialog by remember { mutableStateOf(false) }
    var showLongPressDialog by remember { mutableStateOf(false) }
    var showTwoFingerSwipeUpDialog by remember { mutableStateOf(false) }
    var showTwoFingerSwipeDownDialog by remember { mutableStateOf(false) }

    var showAppPickerForDoubleTap by remember { mutableStateOf(false) }
    var showAppPickerForSwipeUp by remember { mutableStateOf(false) }
    var showAppPickerForSwipeDown by remember { mutableStateOf(false) }
    var showAppPickerForSwipeDownLeft by remember { mutableStateOf(false) }
    var showAppPickerForSwipeDownRight by remember { mutableStateOf(false) }
    var showAppPickerForLongPress by remember { mutableStateOf(false) }
    var showAppPickerForTwoFingerSwipeUp by remember { mutableStateOf(false) }
    var showAppPickerForTwoFingerSwipeDown by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_gestures)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.resetGestures() }) {
                        Text(stringResource(R.string.gesture_reset))
                    }
                    TextButton(onClick = { viewModel.applySuggestedGestures() }) {
                        Text(stringResource(R.string.gesture_suggestions))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                val appCollectionMode by viewModel.appCollectionMode.collectAsState()
                val isSwipeUpDisabled = appCollectionMode == AppCollectionMode.APP_DRAWER

                SettingsSection(title = stringResource(R.string.settings_gestures)) {
                    GestureItem(
                        icon = Icons.Default.TouchApp,
                        title = stringResource(R.string.gesture_double_tap),
                        action = doubleTapAction,
                        packageName = doubleTapApp,
                        allApps = allApps,
                        onClick = { showDoubleTapDialog = true }
                    )
                    GestureItem(
                        icon = Icons.Default.VerticalAlignTop,
                        title = stringResource(R.string.gesture_swipe_up),
                        action = swipeUpAction,
                        packageName = swipeUpApp,
                        allApps = allApps,
                        enabled = !isSwipeUpDisabled,
                        supportingTextOverride = if (isSwipeUpDisabled) stringResource(R.string.gesture_swipe_up_disabled_drawer) else null,
                        onClick = { if (!isSwipeUpDisabled) showSwipeUpDialog = true }
                    )

                    SettingSwitchItem(
                        title = stringResource(R.string.gesture_swipe_down_split_title),
                        supportingText = stringResource(R.string.gesture_swipe_down_split_desc),
                        checked = isSwipeDownSplit,
                        onCheckedChange = { viewModel.setIsSwipeDownSplit(it) }
                    )

                    if (isSwipeDownSplit) {
                        GestureItem(
                            icon = Icons.Default.VerticalAlignBottom,
                            title = stringResource(R.string.gesture_swipe_down_left_title),
                            action = swipeDownLeftAction,
                            packageName = swipeDownLeftApp,
                            allApps = allApps,
                            onClick = { showSwipeDownLeftDialog = true }
                        )
                        GestureItem(
                            icon = Icons.Default.VerticalAlignBottom,
                            title = stringResource(R.string.gesture_swipe_down_right_title),
                            action = swipeDownRightAction,
                            packageName = swipeDownRightApp,
                            allApps = allApps,
                            onClick = { showSwipeDownRightDialog = true }
                        )
                    } else {
                        GestureItem(
                            icon = Icons.Default.VerticalAlignBottom,
                            title = stringResource(R.string.gesture_swipe_down),
                            action = swipeDownAction,
                            packageName = swipeDownApp,
                            allApps = allApps,
                            onClick = { showSwipeDownDialog = true }
                        )
                    }

                    GestureItem(
                        icon = Icons.Default.Fingerprint,
                        title = stringResource(R.string.gesture_long_press),
                        action = longPressAction,
                        packageName = longPressApp,
                        allApps = allApps,
                        onClick = { showLongPressDialog = true }
                    )
                }
            }

            item {
                SettingsSection(title = stringResource(R.string.gesture_two_finger_swipe_up)) {
                    GestureItem(
                        icon = Icons.Default.KeyboardDoubleArrowUp,
                        title = stringResource(R.string.gesture_two_finger_swipe_up),
                        action = twoFingerSwipeUpAction,
                        packageName = twoFingerSwipeUpApp,
                        allApps = allApps,
                        onClick = { showTwoFingerSwipeUpDialog = true }
                    )
                    GestureItem(
                        icon = Icons.Default.KeyboardDoubleArrowDown,
                        title = stringResource(R.string.gesture_two_finger_swipe_down),
                        action = twoFingerSwipeDownAction,
                        packageName = twoFingerSwipeDownApp,
                        allApps = allApps,
                        onClick = { showTwoFingerSwipeDownDialog = true }
                    )
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
    
    if (showDoubleTapDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_double_tap_dialog_title),
            currentAction = doubleTapAction,
            onDismiss = { showDoubleTapDialog = false },
            onActionSelected = { action ->
                viewModel.setDoubleTapAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForDoubleTap = true
                showDoubleTapDialog = false
            }
        )
    }

    if (showSwipeUpDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_swipe_up_dialog_title),
            currentAction = swipeUpAction,
            onDismiss = { showSwipeUpDialog = false },
            onActionSelected = { action ->
                viewModel.setSwipeUpAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForSwipeUp = true
                showSwipeUpDialog = false
            }
        )
    }

    if (showSwipeDownDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_swipe_down_dialog_title),
            currentAction = swipeDownAction,
            onDismiss = { showSwipeDownDialog = false },
            onActionSelected = { action ->
                viewModel.setSwipeDownAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForSwipeDown = true
                showSwipeDownDialog = false
            }
        )
    }

    if (showSwipeDownLeftDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_swipe_down_left_dialog_title),
            currentAction = swipeDownLeftAction,
            onDismiss = { showSwipeDownLeftDialog = false },
            onActionSelected = { action ->
                viewModel.setSwipeDownLeftAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForSwipeDownLeft = true
                showSwipeDownLeftDialog = false
            }
        )
    }

    if (showSwipeDownRightDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_swipe_down_right_dialog_title),
            currentAction = swipeDownRightAction,
            onDismiss = { showSwipeDownRightDialog = false },
            onActionSelected = { action ->
                viewModel.setSwipeDownRightAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForSwipeDownRight = true
                showSwipeDownRightDialog = false
            }
        )
    }

    if (showLongPressDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_long_press_dialog_title),
            currentAction = longPressAction,
            onDismiss = { showLongPressDialog = false },
            onActionSelected = { action ->
                viewModel.setLongPressAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForLongPress = true
                showLongPressDialog = false
            }
        )
    }

    if (showTwoFingerSwipeUpDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_two_finger_swipe_up_dialog_title),
            currentAction = twoFingerSwipeUpAction,
            onDismiss = { showTwoFingerSwipeUpDialog = false },
            onActionSelected = { action ->
                viewModel.setTwoFingerSwipeUpAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForTwoFingerSwipeUp = true
                showTwoFingerSwipeUpDialog = false
            }
        )
    }

    if (showTwoFingerSwipeDownDialog) {
        GestureActionPicker(
            title = stringResource(R.string.gesture_two_finger_swipe_down_dialog_title),
            currentAction = twoFingerSwipeDownAction,
            onDismiss = { showTwoFingerSwipeDownDialog = false },
            onActionSelected = { action ->
                viewModel.setTwoFingerSwipeDownAction(action)
                if (action == GestureAction.LAUNCH_APP) showAppPickerForTwoFingerSwipeDown = true
                showTwoFingerSwipeDownDialog = false
            }
        )
    }

    if (showAppPickerForDoubleTap) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForDoubleTap = false },
            onAppSelected = { viewModel.setDoubleTapApp(it.packageName); showAppPickerForDoubleTap = false })
    }
    if (showAppPickerForSwipeUp) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForSwipeUp = false },
            onAppSelected = { viewModel.setSwipeUpApp(it.packageName); showAppPickerForSwipeUp = false })
    }
    if (showAppPickerForSwipeDown) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForSwipeDown = false },
            onAppSelected = { viewModel.setSwipeDownApp(it.packageName); showAppPickerForSwipeDown = false })
    }
    if (showAppPickerForSwipeDownLeft) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForSwipeDownLeft = false },
            onAppSelected = { viewModel.setSwipeDownLeftApp(it.packageName); showAppPickerForSwipeDownLeft = false })
    }
    if (showAppPickerForSwipeDownRight) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForSwipeDownRight = false },
            onAppSelected = { viewModel.setSwipeDownRightApp(it.packageName); showAppPickerForSwipeDownRight = false })
    }
    if (showAppPickerForLongPress) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForLongPress = false },
            onAppSelected = { viewModel.setLongPressApp(it.packageName); showAppPickerForLongPress = false })
    }
    if (showAppPickerForTwoFingerSwipeUp) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForTwoFingerSwipeUp = false },
            onAppSelected = {
                viewModel.setTwoFingerSwipeUpApp(it.packageName); showAppPickerForTwoFingerSwipeUp = false
            })
    }
    if (showAppPickerForTwoFingerSwipeDown) {
        AppPickerDialog(
            allApps.filter { !it.isHidden },
            iconCornerRadius,
            viewModel,
            onDismiss = { showAppPickerForTwoFingerSwipeDown = false },
            onAppSelected = {
                viewModel.setTwoFingerSwipeDownApp(it.packageName); showAppPickerForTwoFingerSwipeDown = false
            })
    }
}

@Composable
fun GestureItem(
    icon: ImageVector,
    title: String,
    action: GestureAction,
    packageName: String,
    allApps: List<AppModel>,
    enabled: Boolean = true,
    supportingTextOverride: String? = null,
    onClick: () -> Unit
) {
    val alpha = if (enabled) 1f else 0.4f
    ListItem(
        headlineContent = {
            Text(
                title,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.5f)
            )
        },
        supportingContent = {
            val actionText = supportingTextOverride ?: when (action) {
                GestureAction.NONE -> stringResource(R.string.gesture_action_none)
                GestureAction.LOCK_SCREEN -> stringResource(R.string.gesture_action_lock)
                GestureAction.LAUNCHER_SETTINGS -> stringResource(R.string.gesture_action_settings)
                GestureAction.OPEN_SYSTEM_SETTINGS -> stringResource(R.string.gesture_action_open_settings)
                GestureAction.OPEN_GLOBAL_SEARCH -> stringResource(R.string.gesture_action_open_global_search)
                GestureAction.OPEN_DESKTOP_MENU -> stringResource(R.string.gesture_action_open_desktop_menu)
                GestureAction.OPEN_NOTIFICATIONS -> stringResource(R.string.gesture_action_open_notifications)
                GestureAction.LAUNCH_APP -> {
                    val app = allApps.find { it.packageName == packageName }
                    val appName = app?.label ?: packageName
                    if (packageName.isNotEmpty()) "${stringResource(R.string.gesture_action_launch_app)}: $appName"
                    else stringResource(R.string.gesture_action_launch_app)
                }
            }
            Text(
                actionText,
                color = if (supportingTextOverride != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha)
            )
        },
        leadingContent = { Icon(icon, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = alpha)) },
        trailingContent = { Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = alpha * 0.5f)) },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = if (enabled) Modifier.clickable { onClick() } else Modifier
    )
}

@Composable
fun MultiAppExclusionPickerDialog(
    allApps: List<AppModel>,
    excludedPackages: Set<String>,
    viewModel: MainViewModel,
    onDismiss: () -> Unit,
    onToggle: (String) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.style_exclusions),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) }
                }
                Text(
                    stringResource(R.string.style_exclusions_desc),
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                var searchQuery by remember { mutableStateOf("") }
                IterationSearchBar(
                    query = searchQuery,
                    placeholder = stringResource(R.string.search_apps_hint),
                    onQueryChange = { searchQuery = it },
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                val filteredApps = remember(allApps, searchQuery) {
                    allApps.filter { !it.isFrozen && !it.isPrivate && it.label.contains(searchQuery, ignoreCase = true) }
                        .sortedBy { it.label.lowercase() }
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filteredApps, key = { it.uniqueId }) { app ->
                        val appIcon = viewModel.getIcon(app.uniqueId)
                        SettingSwitchItem(
                            title = app.label,
                            leadingContent = appIcon?.let {
                                {
                                    Image(
                                        bitmap = it,
                                        contentDescription = null,
                                        modifier = Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.1f))
                                    )
                                }
                            },
                            checked = excludedPackages.contains(app.packageName),
                            onCheckedChange = { onToggle(app.packageName) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GestureActionPicker(title: String, currentAction: GestureAction, onDismiss: () -> Unit, onActionSelected: (GestureAction) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                GestureAction.entries.forEach { action ->
                    val label = when (action) {
                        GestureAction.NONE -> stringResource(R.string.gesture_action_none)
                        GestureAction.LOCK_SCREEN -> stringResource(R.string.gesture_action_lock)
                        GestureAction.LAUNCHER_SETTINGS -> stringResource(R.string.gesture_action_settings)
                        GestureAction.OPEN_SYSTEM_SETTINGS -> stringResource(R.string.gesture_action_open_settings)
                        GestureAction.OPEN_GLOBAL_SEARCH -> stringResource(R.string.gesture_action_open_global_search)
                        GestureAction.OPEN_DESKTOP_MENU -> stringResource(R.string.gesture_action_open_desktop_menu)
                        GestureAction.OPEN_NOTIFICATIONS -> stringResource(R.string.gesture_action_open_notifications)
                        GestureAction.LAUNCH_APP -> stringResource(R.string.gesture_action_launch_app)
                    }
                    ListItem(
                        headlineContent = { Text(label) },
                        leadingContent = { RadioButton(selected = (action == currentAction), onClick = null) },
                        modifier = Modifier.clickable { onActionSelected(action) }
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) } }
    )
}
