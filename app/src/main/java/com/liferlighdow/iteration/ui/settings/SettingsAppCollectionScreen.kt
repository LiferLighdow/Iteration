package com.liferlighdow.iteration.ui.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppCollectionMode
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.data.DrawerSearchBarPosition
import com.liferlighdow.iteration.data.DrawerStyle
import com.liferlighdow.iteration.utils.IosCategoryMapper
import com.liferlighdow.iteration.viewmodel.MainViewModel
import com.liferlighdow.iteration.viewmodel.addUserCategory
import com.liferlighdow.iteration.viewmodel.deleteUserCategory
import com.liferlighdow.iteration.viewmodel.setAppCategory
import com.liferlighdow.iteration.viewmodel.getIcon
import com.liferlighdow.iteration.viewmodel.moveUserCategory
import com.liferlighdow.iteration.viewmodel.renameCategory
import com.liferlighdow.iteration.viewmodel.setAppCollectionMode
import com.liferlighdow.iteration.viewmodel.setDrawerBackgroundAlpha
import com.liferlighdow.iteration.viewmodel.setDrawerSearchBarPosition
import com.liferlighdow.iteration.utils.isDrawerRounded
import com.liferlighdow.iteration.utils.setDrawerRounded
import com.liferlighdow.iteration.viewmodel.setDrawerStyle
import com.liferlighdow.iteration.viewmodel.setDrawerVerticalSpacing
import com.liferlighdow.iteration.viewmodel.setLibraryCornerRadius
import com.liferlighdow.iteration.viewmodel.setSmartLibrarySorting

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsAppCollectionScreen(
    onBack: () -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    val appCollectionMode by viewModel.appCollectionMode.collectAsState()
    val drawerBackgroundAlpha by viewModel.drawerBackgroundAlpha.collectAsState()
    val drawerVerticalSpacing by viewModel.drawerVerticalSpacing.collectAsState()
    val drawerSearchBarPosition by viewModel.drawerSearchBarPosition.collectAsState()
    val drawerStyle by viewModel.drawerStyle.collectAsState()
    val libraryCornerRadius by viewModel.libraryCornerRadius.collectAsState()

    val allApps by viewModel.allApps.collectAsState()
    val userCategories by viewModel.userCategories.collectAsState()

    var expandedAppCollectionMode by remember { mutableStateOf(false) }
    var expandedDrawerPosition by remember { mutableStateOf(false) }
    var expandedDrawerStyle by remember { mutableStateOf(false) }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var showAllAppsDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var categoryToManage by remember { mutableStateOf<String?>(null) }
    var appToMoveCategory by remember { mutableStateOf<AppModel?>(null) }
    var renameInput by remember { mutableStateOf("") }

    val appCollectionModeOptions = remember {
        listOf(
            AppCollectionMode.NONE,
            AppCollectionMode.APP_LIBRARY,
            AppCollectionMode.APP_DRAWER
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_app_collection_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    if (appCollectionMode == AppCollectionMode.APP_LIBRARY) {
                        IconButton(onClick = { showAddCategoryDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.desc_add))
                        }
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

            // --- 頂部模式選擇 ---
            item {
                SettingsSection(title = stringResource(R.string.app_collection_mode_title)) {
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
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // --- 模式 A: 無 (標準模式) ---
            item {
                AnimatedVisibility(
                    visible = appCollectionMode == AppCollectionMode.NONE,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(16.dp))
                            Text(
                                text = stringResource(R.string.app_collection_none_desc),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // --- 模式 B: 應用程式抽屜 (App Drawer) 細部設定 ---
            item {
                AnimatedVisibility(
                    visible = appCollectionMode == AppCollectionMode.APP_DRAWER,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    SettingsSection(title = stringResource(R.string.app_drawer_title)) {
                        SettingSliderItem(
                            label = stringResource(R.string.drawer_background_alpha_label, (drawerBackgroundAlpha * 100).toInt()),
                            value = drawerBackgroundAlpha,
                            defaultValue = 0.25f,
                            onValueChange = { viewModel.setDrawerBackgroundAlpha(it) },
                            valueRange = 0.0f..1.0f,
                            onIncrement = { viewModel.setDrawerBackgroundAlpha((drawerBackgroundAlpha + 0.05f).coerceAtMost(1f)) },
                            onDecrement = { viewModel.setDrawerBackgroundAlpha((drawerBackgroundAlpha - 0.05f).coerceAtLeast(0f)) }
                        )

                        SettingSliderItem(
                            label = stringResource(R.string.drawer_vertical_spacing_label, drawerVerticalSpacing.toInt()),
                            value = drawerVerticalSpacing,
                            defaultValue = 10f,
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
                            val isPhoneLandscape = !com.liferlighdow.iteration.utils.isTabletDevice() &&
                                com.liferlighdow.iteration.utils.isLandscapeOrientation()
                            val availableStyles = if (isPhoneLandscape) {
                                DrawerStyle.entries.filter { it != DrawerStyle.HORIZONTAL_PAGED }
                            } else {
                                DrawerStyle.entries
                            }
                            availableStyles.forEach { style ->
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
                        if (!com.liferlighdow.iteration.utils.isTabletDevice() &&
                            !com.liferlighdow.iteration.utils.isLandscapeOrientation()
                        ) {
                            val context = LocalContext.current
                            var isRounded by remember {
                                mutableStateOf(context.isDrawerRounded())
                            }
                            SettingSwitchItem(
                                icon = Icons.Default.RoundedCorner,
                                title = stringResource(R.string.drawer_rounded_card_title),
                                supportingText = stringResource(R.string.drawer_rounded_card_desc),
                                checked = isRounded,
                                onCheckedChange = { enabled ->
                                    isRounded = enabled
                                    context.setDrawerRounded(enabled)
                                }
                            )
                        }
                    }
                }
            }

            // --- 模式 C: 應用程式庫 (App Library) 細部設定 (單頁整合) ---
            item {
                AnimatedVisibility(
                    visible = appCollectionMode == AppCollectionMode.APP_LIBRARY,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column {
                        val smartLibrarySorting by viewModel.smartLibrarySorting.collectAsState()

                        SettingsSection(title = stringResource(R.string.settings_library)) {
                            SettingSwitchItem(
                                icon = Icons.Default.AutoAwesome,
                                title = stringResource(R.string.smart_library_sorting_title),
                                supportingText = stringResource(R.string.smart_library_sorting_desc),
                                checked = smartLibrarySorting,
                                onCheckedChange = { viewModel.setSmartLibrarySorting(it) }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        SettingsSection(title = stringResource(R.string.appearance)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                val folderSize = 72.dp
                                val iconSize = 22.dp
                                val folderShape = RoundedCornerShape(folderSize * libraryCornerRadius)

                                Box(
                                    modifier = Modifier
                                        .size(folderSize)
                                        .clip(folderShape)
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), folderShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            repeat(2) {
                                                Box(modifier = Modifier.size(iconSize).background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f), CircleShape))
                                            }
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            repeat(2) {
                                                Box(modifier = Modifier.size(iconSize).background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f), CircleShape))
                                            }
                                        }
                                    }
                                }
                            }

                            SettingSliderItem(
                                label = stringResource(R.string.library_corner_radius, (libraryCornerRadius * 100).toInt()),
                                value = libraryCornerRadius,
                                defaultValue = 0.15f,
                                onValueChange = { viewModel.setLibraryCornerRadius(it) },
                                valueRange = 0.0f..0.5f,
                                onIncrement = { viewModel.setLibraryCornerRadius((libraryCornerRadius + 0.05f).coerceAtMost(0.5f)) },
                                onDecrement = { viewModel.setLibraryCornerRadius((libraryCornerRadius - 0.05f).coerceAtLeast(0.0f)) }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        ListItem(
                            headlineContent = { Text(stringResource(R.string.all_apps_category_title)) },
                            supportingContent = { Text(stringResource(R.string.all_apps_category_desc)) },
                            leadingContent = { Icon(Icons.Default.Apps, null, tint = MaterialTheme.colorScheme.primary) },
                            trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable { showAllAppsDialog = true }
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        val context = LocalContext.current

                        SettingsSection(title = stringResource(R.string.managed_folders_ordered)) {
                            if (userCategories.isEmpty()) {
                                Text(
                                    stringResource(R.string.no_folders_managed),
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.padding(16.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                userCategories.forEachIndexed { index, category ->
                                    val displayName = IosCategoryMapper.getCategoryDisplayName(context, category)
                                    val pm = context.packageManager
                                    val normalApps = remember(allApps) { allApps.filter { !it.isHidden && !it.isFrozen && !it.isPrivate } }
                                    val categoryAppsCount = remember(normalApps, category) {
                                        normalApps.count { app ->
                                            if (app.displayCategory == category) return@count true
                                            val mapped = if (app.displayCategory.isNotBlank() && app.displayCategory != "Other" && app.displayCategory != "其他" && app.displayCategory != "其他類別") {
                                                app.displayCategory
                                            } else {
                                                val appInfo = try { pm.getApplicationInfo(app.packageName, 0) } catch (e: Exception) { null }
                                                IosCategoryMapper.mapToIosCategory(appInfo, app.packageName, app.label)
                                            }
                                            mapped == category
                                        }
                                    }
                                    val hasApps = categoryAppsCount > 0
                                    val textColor = if (hasApps) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)

                                    val isBuiltIn = category in listOf(
                                        IosCategoryMapper.CAT_SOCIAL,
                                        IosCategoryMapper.CAT_ENTERTAINMENT,
                                        IosCategoryMapper.CAT_PRODUCTIVITY,
                                        IosCategoryMapper.CAT_UTILITIES,
                                        IosCategoryMapper.CAT_GAMES,
                                        IosCategoryMapper.CAT_CREATIVITY,
                                        IosCategoryMapper.CAT_INFO_READING,
                                        IosCategoryMapper.CAT_HEALTH,
                                        IosCategoryMapper.CAT_SHOPPING,
                                        IosCategoryMapper.CAT_TRAVEL,
                                        IosCategoryMapper.CAT_EDUCATION,
                                        IosCategoryMapper.CAT_OTHER
                                    )
                                    ListItem(
                                        headlineContent = {
                                            Text(
                                                text = displayName,
                                                color = textColor,
                                                fontWeight = if (hasApps) androidx.compose.ui.text.font.FontWeight.SemiBold else androidx.compose.ui.text.font.FontWeight.Normal
                                            )
                                        },
                                        supportingContent = {
                                            Text(
                                                text = if (hasApps) "$categoryAppsCount apps" else stringResource(R.string.empty_category),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (hasApps) MaterialTheme.colorScheme.primary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                            )
                                        },
                                        trailingContent = {
                                            Row {
                                                IconButton(onClick = { categoryToManage = category; renameInput = category }) {
                                                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.rename), tint = MaterialTheme.colorScheme.primary)
                                                }
                                                IconButton(
                                                    enabled = index > 0,
                                                    onClick = { viewModel.moveUserCategory(index, index - 1) }
                                                ) {
                                                    Icon(Icons.Default.ArrowUpward, contentDescription = stringResource(R.string.move_up), tint = if (index > 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                                }
                                                IconButton(
                                                    enabled = index < userCategories.size - 1,
                                                    onClick = { viewModel.moveUserCategory(index, index + 1) }
                                                ) {
                                                    Icon(Icons.Default.ArrowDownward, contentDescription = stringResource(R.string.move_down), tint = if (index < userCategories.size - 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                                                }
                                                if (!isBuiltIn) {
                                                    IconButton(onClick = { viewModel.deleteUserCategory(category) }) {
                                                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.remove_from_list), tint = MaterialTheme.colorScheme.error)
                                                    }
                                                }
                                            }
                                        },
                                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // --- 新增類別 Dialog ---
        if (showAddCategoryDialog) {
            AlertDialog(
                onDismissRequest = { showAddCategoryDialog = false; newCategoryName = "" },
                title = { Text(stringResource(R.string.add_category_title)) },
                text = {
                    OutlinedTextField(
                        value = newCategoryName,
                        onValueChange = { newCategoryName = it },
                        label = { Text(stringResource(R.string.category_name_label)) },
                        singleLine = true
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (newCategoryName.isNotBlank()) {
                                viewModel.addUserCategory(newCategoryName.trim())
                                newCategoryName = ""
                                showAddCategoryDialog = false
                            }
                        }
                    ) {
                        Text(stringResource(R.string.confirm))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddCategoryDialog = false; newCategoryName = "" }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        // --- 管理分類與成員 App Dialog ---
        val currentCategory = categoryToManage
        if (currentCategory != null) {
            val context = LocalContext.current
            val categoryApps = remember(allApps, currentCategory) {
                val pm = context.packageManager
                val normalApps = allApps.filter { !it.isHidden && !it.isFrozen && !it.isPrivate }
                normalApps.filter { app ->
                    val mappedCategory = if (app.displayCategory.isNotBlank() && app.displayCategory != "Other" && app.displayCategory != "其他" && app.displayCategory != "其他類別") {
                        app.displayCategory
                    } else {
                        val appInfo = try { pm.getApplicationInfo(app.packageName, 0) } catch (e: Exception) { null }
                        IosCategoryMapper.mapToIosCategory(appInfo, app.packageName, app.label)
                    }
                    mappedCategory == currentCategory || app.displayCategory == currentCategory
                }
            }
            val iconSignal by viewModel.iconUpdateSignal.collectAsState()

            AlertDialog(
                onDismissRequest = { categoryToManage = null },
                title = { Text(stringResource(R.string.manage_category_dialog_title)) },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                    ) {
                        val isBuiltIn = currentCategory in listOf(
                            IosCategoryMapper.CAT_SOCIAL,
                            IosCategoryMapper.CAT_ENTERTAINMENT,
                            IosCategoryMapper.CAT_PRODUCTIVITY,
                            IosCategoryMapper.CAT_UTILITIES,
                            IosCategoryMapper.CAT_GAMES,
                            IosCategoryMapper.CAT_CREATIVITY,
                            IosCategoryMapper.CAT_INFO_READING,
                            IosCategoryMapper.CAT_HEALTH,
                            IosCategoryMapper.CAT_SHOPPING,
                            IosCategoryMapper.CAT_TRAVEL,
                            IosCategoryMapper.CAT_EDUCATION,
                            IosCategoryMapper.CAT_OTHER
                        )

                        if (isBuiltIn) {
                            Text(
                                text = IosCategoryMapper.getCategoryDisplayName(context, currentCategory),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                        } else {
                            OutlinedTextField(
                                value = renameInput,
                                onValueChange = { renameInput = it },
                                label = { Text(stringResource(R.string.category_name_label)) },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(
                                        onClick = {
                                            if (renameInput.isNotBlank() && renameInput != currentCategory) {
                                                viewModel.renameCategory(currentCategory, renameInput.trim())
                                                categoryToManage = renameInput.trim()
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Check, contentDescription = stringResource(R.string.confirm), tint = MaterialTheme.colorScheme.primary)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = stringResource(R.string.apps_in_category_title, categoryApps.size),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        if (categoryApps.isEmpty()) {
                            Text(
                                text = stringResource(R.string.no_apps_in_category),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                items(categoryApps, key = { it.packageName }) { app ->
                                    val icon = remember(app.uniqueId, iconSignal) { viewModel.getIcon(app.uniqueId) }
                                    ListItem(
                                        headlineContent = { Text(app.label, maxLines = 1) },
                                        leadingContent = {
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(RoundedCornerShape(8.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (icon != null) {
                                                    Image(bitmap = icon, contentDescription = null, modifier = Modifier.fillMaxSize())
                                                } else {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .background(MaterialTheme.colorScheme.primaryContainer),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(app.label.take(1), style = MaterialTheme.typography.labelSmall)
                                                    }
                                                }
                                            }
                                        },
                                        trailingContent = {
                                            TextButton(onClick = { appToMoveCategory = app }) {
                                                Text(stringResource(R.string.move_to_category))
                                            }
                                        },
                                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { categoryToManage = null }) {
                        Text(stringResource(R.string.done))
                    }
                }
            )
        }

        // --- 移動 App 至其他分類 Dialog ---
        val targetApp = appToMoveCategory
        if (targetApp != null) {
            val availableCategories = remember(userCategories, targetApp.displayCategory) {
                userCategories.filter { it != targetApp.displayCategory }
            }

            AlertDialog(
                onDismissRequest = { appToMoveCategory = null },
                title = { Text("${stringResource(R.string.move_to_category)}: ${targetApp.label}") },
                text = {
                    if (availableCategories.isEmpty()) {
                        Text(stringResource(R.string.no_other_categories))
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                            items(availableCategories) { targetCategory ->
                                ListItem(
                                    headlineContent = { Text(targetCategory) },
                                    leadingContent = { Icon(Icons.Default.Folder, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    modifier = Modifier.clickable {
                                        viewModel.setAppCategory(targetApp.uniqueId, targetCategory)
                                        appToMoveCategory = null
                                    }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { appToMoveCategory = null }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }

        if (showAllAppsDialog) {
            AllAppsCategoryDialog(onDismiss = { showAllAppsDialog = false })
        }
    }
}

@Composable
fun AllAppsCategoryDialog(
    onDismiss: () -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    val allApps by viewModel.allApps.collectAsState()
    val userCategories by viewModel.userCategories.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val shape = RoundedCornerShape(40.dp * iconCornerRadius)
    var searchQuery by remember { mutableStateOf("") }
    val context = LocalContext.current

    val filteredApps = remember(allApps, searchQuery) {
        val base = allApps.filter { !it.isFrozen && !it.isPrivate }
        if (searchQuery.isEmpty()) base
        else base.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    var appToChangeCategory by remember { mutableStateOf<AppModel?>(null) }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                Text(
                    text = stringResource(R.string.all_apps_category_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(filteredApps, key = { it.uniqueId }) { app ->
                        val pm = context.packageManager
                        val currentCat = if (app.displayCategory.isNotBlank() && app.displayCategory != "Other" && app.displayCategory != "其他" && app.displayCategory != "其他類別") {
                            app.displayCategory
                        } else {
                            val appInfo = try { pm.getApplicationInfo(app.packageName, 0) } catch (e: Exception) { null }
                            IosCategoryMapper.mapToIosCategory(appInfo, app.packageName, app.label)
                        }
                        val catDisplayName = IosCategoryMapper.getCategoryDisplayName(context, currentCat)

                        ListItem(
                            headlineContent = { Text(app.label) },
                            supportingContent = { Text(catDisplayName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary) },
                            leadingContent = {
                                val appIcon = viewModel.getIcon(app.uniqueId)
                                if (appIcon != null) {
                                    Image(
                                        bitmap = appIcon,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(shape)
                                            .border(0.5.dp, Color.Black.copy(alpha = 0.1f), shape)
                                    )
                                }
                            },
                            trailingContent = {
                                TextButton(onClick = { appToChangeCategory = app }) {
                                    Text(stringResource(R.string.manage))
                                }
                            },
                            modifier = Modifier.clickable { appToChangeCategory = app },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(stringResource(R.string.done))
                }
            }
        }
    }

    val targetApp = appToChangeCategory
    if (targetApp != null) {
        val categoriesList = remember(userCategories) {
            userCategories.distinct()
        }

        AlertDialog(
            onDismissRequest = { appToChangeCategory = null },
            title = { Text(stringResource(R.string.select_category_for, targetApp.label)) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 280.dp)) {
                    item {
                        ListItem(
                            headlineContent = { Text(stringResource(R.string.auto_category)) },
                            leadingContent = { Icon(Icons.Default.AutoAwesome, null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable {
                                viewModel.setAppCategory(targetApp.uniqueId, "")
                                appToChangeCategory = null
                            }
                        )
                        HorizontalDivider()
                    }
                    items(categoriesList) { cat ->
                        val dispName = IosCategoryMapper.getCategoryDisplayName(context, cat)
                        ListItem(
                            headlineContent = { Text(dispName) },
                            leadingContent = { Icon(Icons.Default.Folder, null, tint = MaterialTheme.colorScheme.primary) },
                            modifier = Modifier.clickable {
                                viewModel.setAppCategory(targetApp.uniqueId, cat)
                                appToChangeCategory = null
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { appToChangeCategory = null }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}
