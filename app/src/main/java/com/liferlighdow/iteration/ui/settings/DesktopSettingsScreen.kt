package com.liferlighdow.iteration.ui.settings

import com.liferlighdow.iteration.data.PageTransition

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.ui.DockStyle
import com.liferlighdow.iteration.ui.DockTheme
import com.liferlighdow.iteration.ui.ThemeMode
import com.liferlighdow.iteration.utils.isLandscapeOrientation
import com.liferlighdow.iteration.utils.isPhoneLandscapeAllowed
import com.liferlighdow.iteration.utils.isTabletDevice
import com.liferlighdow.iteration.viewmodel.*

@Composable
private fun DockSettingsAvailability(
    enabled: Boolean,
    onDisabledClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Box {
        Column(
            modifier = Modifier.alpha(if (enabled) 1f else 0.38f),
            content = content
        )
        if (!enabled) {
            Box(modifier = Modifier.matchParentSize().clickable(onClick = onDisabledClick))
        }
    }
}

@SuppressLint("LocalContextGetResourceValueCall")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopSettingsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val desktopRows by viewModel.desktopRows.collectAsState()
    val desktopColumns by viewModel.desktopColumns.collectAsState()
    val pageTransition by viewModel.pageTransition.collectAsState()
    val hideAppLabel by viewModel.hideAppLabel.collectAsState()
    val dockStyle by viewModel.dockStyle.collectAsState()
    val dockCornerRadius by viewModel.dockCornerRadius.collectAsState()
    val showMinusOnePage by viewModel.showMinusOnePage.collectAsState()
    val showMinusOneSearch by viewModel.showMinusOneSearch.collectAsState()
    val showAppLibrary by viewModel.showAppLibrary.collectAsState()
    val isDesktopLocked by viewModel.isDesktopLocked.collectAsState()
    val blankSpaceLongPressMode by viewModel.blankSpaceLongPressMode.collectAsState()
    val isFreeGridEnabled by viewModel.isFreeGridEnabled.collectAsState()
    val autoAddAppsToHome by viewModel.autoAddAppsToHome.collectAsState()
    val showStatusBar by viewModel.showStatusBar.collectAsState()
    val showNavigationBar by viewModel.showNavigationBar.collectAsState()
    val dockOffset by viewModel.dockOffset.collectAsState()
    val dockIconCount by viewModel.dockIconCount.collectAsState()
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
                    SettingSwitchItem(
                        icon = Icons.Default.Search,
                        title = stringResource(R.string.show_minus_one_search),
                        supportingText = stringResource(R.string.show_minus_one_search_desc),
                        checked = showMinusOneSearch,
                        onCheckedChange = { viewModel.setShowMinusOneSearch(it) }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.Lock,
                        title = stringResource(R.string.lock_desktop),
                        supportingText = stringResource(R.string.lock_desktop_desc),
                        checked = isDesktopLocked,
                        onCheckedChange = { viewModel.setDesktopLocked(it) }
                    )

                    var expandedMenuMode by remember { mutableStateOf(false) }
                    val currentMenuModeText = when (blankSpaceLongPressMode) {
                        com.liferlighdow.iteration.data.BlankSpaceLongPressMode.IOS_STYLE -> stringResource(R.string.blank_space_long_press_ios)
                        com.liferlighdow.iteration.data.BlankSpaceLongPressMode.CLASSIC_MENU -> stringResource(R.string.blank_space_long_press_classic)
                    }

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.blank_space_long_press_title)) },
                        supportingContent = { Text(currentMenuModeText) },
                        leadingContent = { Icon(Icons.Default.TouchApp, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { expandedMenuMode = true }
                    )

                    DropdownMenu(expanded = expandedMenuMode, onDismissRequest = { expandedMenuMode = false }) {
                        com.liferlighdow.iteration.data.BlankSpaceLongPressMode.entries.forEach { mode ->
                            val label = when (mode) {
                                com.liferlighdow.iteration.data.BlankSpaceLongPressMode.IOS_STYLE -> stringResource(R.string.blank_space_long_press_ios)
                                com.liferlighdow.iteration.data.BlankSpaceLongPressMode.CLASSIC_MENU -> stringResource(R.string.blank_space_long_press_classic)
                            }
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    viewModel.setBlankSpaceLongPressMode(mode)
                                    expandedMenuMode = false
                                }
                            )
                        }
                    }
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
                    var draftGridColumns by remember { mutableStateOf(desktopColumns.coerceIn(3, 5)) }
                    var draftGridRows by remember { mutableStateOf(if (desktopRows == -1) 6 else desktopRows) }
                    var draftDockIconCount by remember { mutableStateOf(dockIconCount.coerceIn(0, 5)) }
                    val configuration = LocalConfiguration.current
                    val isLongScreen = configuration.screenHeightDp.toFloat() / configuration.screenWidthDp.toFloat() >= 1.8f

                    val normalizedRows = if (desktopRows == -1) 6 else desktopRows
                    val normalizedCols = desktopColumns.coerceIn(3, 5)
                    val currentGridLabel = if (normalizedRows == 0) {
                        "$normalizedCols x ${stringResource(R.string.auto_adaptive)}"
                    } else {
                        "$normalizedCols x $normalizedRows"
                    }

                    if (!isTabletDevice()) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.layout_settings)) },
                        supportingContent = {
                            Column {
                                Text(stringResource(R.string.layout_rows_current, currentGridLabel))
                                Text(
                                    if (dockIconCount == 0) stringResource(R.string.dock_none)
                                    else stringResource(R.string.dock_icon_count_current, dockIconCount)
                                )
                            }
                        },
                        leadingContent = { Icon(Icons.Default.GridOn, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable {
                            draftGridColumns = normalizedCols
                            draftGridRows = normalizedRows
                            draftDockIconCount = dockIconCount.coerceIn(0, 5)
                            expandedGrid = true
                        }
                    )
                    if (expandedGrid) {
                        AlertDialog(
                            onDismissRequest = { expandedGrid = false },
                            title = { Text(stringResource(R.string.layout_settings)) },
                            text = {
                                Column(
                                    modifier = Modifier.verticalScroll(rememberScrollState()),
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    val isLandscape = isLandscapeOrientation()
                                    val allowPhoneLandscape = context.isPhoneLandscapeAllowed()
                                    Text(stringResource(R.string.layout_columns), style = MaterialTheme.typography.titleSmall)
                                    if (isLandscape || allowPhoneLandscape) {
                                        Text(
                                            text = stringResource(R.string.layout_landscape_fixed_rows_note),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            (3..5).forEach { columnCount ->
                                                FilterChip(
                                                    selected = draftGridColumns == columnCount,
                                                    onClick = { draftGridColumns = columnCount },
                                                    label = { Text(columnCount.toString()) },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                    Text(stringResource(R.string.layout_rows), style = MaterialTheme.typography.titleSmall)
                                    val rowOptions = listOf(0, 5, 6) + if (isLongScreen || draftGridRows == 7) listOf(7) else emptyList()
                                    rowOptions.chunked(2).forEach { rowOptionsRow ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            rowOptionsRow.forEach { rowCount ->
                                                FilterChip(
                                                    selected = draftGridRows == rowCount,
                                                    onClick = { draftGridRows = rowCount },
                                                    label = {
                                                        Text(if (rowCount == 0) stringResource(R.string.auto_adaptive) else rowCount.toString())
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (rowOptionsRow.size == 1) Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                    Text(stringResource(R.string.dock_icon_count_title), style = MaterialTheme.typography.titleSmall)
                                    val dockOptions = listOf(0, 3, 4, 5)
                                    dockOptions.chunked(2).forEach { dockCountRow ->
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            dockCountRow.forEach { count ->
                                                FilterChip(
                                                    selected = draftDockIconCount == count,
                                                    onClick = { draftDockIconCount = count },
                                                    label = {
                                                        Text(
                                                            if (count == 0) stringResource(R.string.dock_none)
                                                            else stringResource(R.string.dock_icon_count_current, count)
                                                        )
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                            if (dockCountRow.size == 1) Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    if (draftGridColumns != normalizedCols || draftGridRows != normalizedRows) {
                                        viewModel.setDesktopGrid(draftGridColumns, draftGridRows)
                                    }
                                    if (draftDockIconCount != dockIconCount) {
                                        viewModel.setDockIconCount(draftDockIconCount)
                                    }
                                    expandedGrid = false
                                }) {
                                    Text(stringResource(R.string.apply))
                                }
                            },
                            dismissButton = {
                                TextButton(onClick = { expandedGrid = false }) {
                                    Text(stringResource(R.string.cancel))
                                }
                            }
                        )
                    }
                    }

                    var expandedTransition by remember { mutableStateOf(false) }
                    val transitionOptions = listOf(
                        PageTransition.DEFAULT to stringResource(R.string.transition_default),
                        PageTransition.CLASSIC to stringResource(R.string.transition_classic),
                        PageTransition.FADE to stringResource(R.string.transition_fade),
                        PageTransition.DEPTH to stringResource(R.string.transition_depth),
                        PageTransition.CUBE to stringResource(R.string.transition_cube),
                        PageTransition.TILT to stringResource(R.string.transition_tilt),
                        PageTransition.ACCORDION to stringResource(R.string.transition_accordion),
                        PageTransition.OVERLAY to stringResource(R.string.transition_overlay)
                    )
                    val currentTransitionLabel = transitionOptions.find { it.first == pageTransition }?.second
                        ?: stringResource(R.string.transition_default)

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.page_transition_title)) },
                        supportingContent = { Text(currentTransitionLabel) },
                        leadingContent = { Icon(Icons.Default.Animation, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ArrowDropDown, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { expandedTransition = true }
                    )
                    DropdownMenu(expanded = expandedTransition, onDismissRequest = { expandedTransition = false }) {
                        transitionOptions.forEach { (transition, label) ->
                            DropdownMenuItem(
                                text = { Text(label) },
                                onClick = {
                                    viewModel.setPageTransition(transition)
                                    expandedTransition = false
                                }
                            )
                        }
                    }

                    val screenRatio = configuration.screenHeightDp.toFloat() / configuration.screenWidthDp.toFloat()
                    val rowsToCheck = if (normalizedRows == 0) (if (screenRatio < 1.8f) 5 else if (screenRatio >= 2.22f) 7 else 6) else normalizedRows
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

            // --- Background Overlay ---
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
                    DockSettingsAvailability(
                        enabled = dockIconCount > 0,
                        onDisabledClick = {
                            Toast.makeText(context, R.string.dock_not_enabled, Toast.LENGTH_SHORT).show()
                        }
                    ) {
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
            }

            item {
                val homeMenuOptions by viewModel.homeMenuOptions.collectAsState()
                val desktopMenuOptions by viewModel.desktopMenuOptions.collectAsState()
                var showHomeMenuDialog by remember { mutableStateOf(false) }
                var showDesktopMenuDialog by remember { mutableStateOf(false) }

                SettingsSection(title = stringResource(R.string.menu_customization_section)) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.home_menu_options_title)) },
                        supportingContent = { Text(stringResource(R.string.home_menu_options_desc)) },
                        leadingContent = { Icon(Icons.Default.Apps, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showHomeMenuDialog = true }
                    )
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.desktop_menu_options_title)) },
                        supportingContent = { Text(stringResource(R.string.desktop_menu_options_desc)) },
                        leadingContent = { Icon(Icons.Default.TouchApp, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showDesktopMenuDialog = true }
                    )
                }

                if (showHomeMenuDialog) {
                    val items = listOf(
                        "uninstall" to stringResource(R.string.menu_opt_uninstall),
                        "edit" to stringResource(R.string.menu_opt_edit),
                        "shortcuts" to stringResource(R.string.menu_opt_shortcuts),
                        "freeze" to stringResource(R.string.menu_opt_freeze),
                        "hide" to stringResource(R.string.menu_opt_hide),
                        "app_info" to stringResource(R.string.menu_opt_app_info),
                        "favorite" to stringResource(R.string.menu_opt_favorite)
                    )
                    var draft by remember(homeMenuOptions) { mutableStateOf(homeMenuOptions) }
                    val toggleOption: (String, Boolean) -> Unit = { key, checked ->
                        draft = if (key == "uninstall") {
                            if (checked) draft + "uninstall" + "delete_home"
                            else draft - "uninstall" - "delete_home"
                        } else {
                            if (checked) draft + key else draft - key
                        }
                    }
                    AlertDialog(
                        onDismissRequest = { showHomeMenuDialog = false },
                        title = { Text(stringResource(R.string.home_menu_options_title)) },
                        text = {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                items.forEach { (key, label) ->
                                    val isChecked = if (key == "uninstall") {
                                        draft.contains("uninstall") || draft.contains("delete_home")
                                    } else {
                                        draft.contains(key)
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { toggleOption(key, !isChecked) }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked -> toggleOption(key, checked) }
                                        )
                                        Text(label, modifier = Modifier.padding(start = 8.dp))
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.setHomeMenuOptions(draft)
                                showHomeMenuDialog = false
                            }) { Text(stringResource(R.string.apply)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showHomeMenuDialog = false }) { Text(stringResource(R.string.cancel)) }
                        }
                    )
                }

                if (showDesktopMenuDialog) {
                    val items = listOf(
                        "add_widget" to stringResource(R.string.menu_opt_add_widget),
                        "add_shortcut" to stringResource(R.string.menu_opt_add_shortcut),
                        "new_folder" to stringResource(R.string.menu_opt_new_folder),
                        "delete_page" to stringResource(R.string.menu_opt_delete_page),
                        "wallpaper" to stringResource(R.string.menu_opt_wallpaper),
                        "set_default" to stringResource(R.string.menu_opt_set_default),
                        "settings" to stringResource(R.string.menu_opt_settings)
                    )
                    var draft by remember(desktopMenuOptions) { mutableStateOf(desktopMenuOptions) }
                    AlertDialog(
                        onDismissRequest = { showDesktopMenuDialog = false },
                        title = { Text(stringResource(R.string.desktop_menu_options_title)) },
                        text = {
                            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                                items.forEach { (key, label) ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable {
                                                draft = if (draft.contains(key)) draft - key else draft + key
                                            }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = draft.contains(key),
                                            onCheckedChange = { checked ->
                                                draft = if (checked) draft + key else draft - key
                                            }
                                        )
                                        Text(label, modifier = Modifier.padding(start = 8.dp))
                                    }
                                }
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.setDesktopMenuOptions(draft)
                                showDesktopMenuDialog = false
                            }) { Text(stringResource(R.string.apply)) }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDesktopMenuDialog = false }) { Text(stringResource(R.string.cancel)) }
                        }
                    )
                }
            }
        }
    }
}
