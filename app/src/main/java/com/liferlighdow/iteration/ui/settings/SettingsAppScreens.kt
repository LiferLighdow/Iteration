package com.liferlighdow.iteration.ui.settings

import android.net.Uri
import androidx.compose.foundation.Image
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.ui.dialogs.AppInfoDialog
import android.widget.Toast
import com.liferlighdow.iteration.utils.ActionMode
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.viewmodel.*
import com.liferlighdow.iteration.ui.showNativeUninstallDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLibrarySettingsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val allApps by viewModel.allApps.collectAsState()
    val userCategories by viewModel.userCategories.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val libraryCornerRadius by viewModel.libraryCornerRadius.collectAsState()
    val shape = RoundedCornerShape(8.dp * iconCornerRadius / 0.25f) // Scale 8.dp according to corner radius
    var searchQuery by remember { mutableStateOf("") }

    // 動態計算所有當前存在但未排序的類別
    val unhandledCategories = remember(allApps, userCategories) {
        allApps.asSequence()
            .map { it.displayCategory }
            .distinct()
            .filter { it !in userCategories }
            .toList()
    }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }

    var categoryToRename by remember { mutableStateOf<String?>(null) }
    var renameInput by remember { mutableStateOf("") }

    var selectingAppForCategory by remember { mutableStateOf<AppModel?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_library)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                },
                actions = {
                    IconButton(onClick = { showAddCategoryDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = stringResource(R.string.desc_add))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            item {
                Text(
                    stringResource(R.string.appearance),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val folderSize = 80.dp
                    val iconSize = 24.dp
                    val shape = RoundedCornerShape(folderSize * libraryCornerRadius)
                    
                    Box(
                        modifier = Modifier
                            .size(folderSize)
                            .clip(shape)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), shape),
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
                    label = stringResource(R.string.folder_shape) + ": ${(libraryCornerRadius * 100).toInt()}%",
                    value = libraryCornerRadius * 100f,
                    defaultValue = 15f,
                    onValueChange = { viewModel.setLibraryCornerRadius(it / 100f) },
                    valueRange = 0f..50f,
                    steps = 0,
                    onIncrement = { viewModel.setLibraryCornerRadius((libraryCornerRadius + 0.01f).coerceAtMost(0.5f)) },
                    onDecrement = { viewModel.setLibraryCornerRadius((libraryCornerRadius - 0.01f).coerceAtLeast(0f)) }
                )
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    stringResource(R.string.managed_folders_ordered), 
                    style = MaterialTheme.typography.titleSmall, 
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            if (userCategories.isEmpty()) {
                item {
                    Text(
                        stringResource(R.string.no_folders_managed),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            
            itemsIndexed(userCategories) { index, category ->
                ListItem(
                    headlineContent = { Text(category) },
                    trailingContent = {
                        Row {
                            IconButton(onClick = { categoryToRename = category; renameInput = category }) {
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
                            IconButton(onClick = { viewModel.deleteUserCategory(category) }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.remove_from_list), tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                )
            }
            
            if (unhandledCategories.isNotEmpty()) {
                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        stringResource(R.string.default_existing_folders), 
                        style = MaterialTheme.typography.titleSmall, 
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                
                items(unhandledCategories) { category ->
                    ListItem(
                        headlineContent = { Text(category) },
                        supportingContent = { Text(stringResource(R.string.library_folder_detected)) },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { categoryToRename = category; renameInput = category }) {
                                    Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.rename), tint = MaterialTheme.colorScheme.primary)
                                }
                                Button(onClick = { viewModel.addUserCategory(category) }) {
                                    Text(stringResource(R.string.manage))
                                }
                            }
                        }
                    )
                }
            }
            
            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Text(
                    stringResource(R.string.assign_categories), 
                    style = MaterialTheme.typography.titleSmall, 
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                IterationSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
            }
            
            val filteredApps = if (searchQuery.isEmpty()) allApps.filter { !it.isFrozen && !it.isPrivate }
                              else allApps.filter { !it.isFrozen && !it.isPrivate && it.label.contains(searchQuery, ignoreCase = true) }

            items(filteredApps, key = { it.uniqueId }) { app ->
                ListItem(
                    headlineContent = { Text(app.label) },
                    supportingContent = { Text(stringResource(R.string.folder_label_format, app.displayCategory)) },
                    leadingContent = {
                        val appIcon = viewModel.getIcon(app.uniqueId)
                        if (appIcon != null) {
                            Image(
                                bitmap = appIcon,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(shape)
                                    .border(
                                        width = 0.5.dp,
                                        color = Color.Black.copy(alpha = 0.1f),
                                        shape = shape
                                    )
                            )
                        }
                    },
                    modifier = Modifier.clickable { selectingAppForCategory = app }
                )
            }
        }

        if (showAddCategoryDialog) {
            AlertDialog(
                onDismissRequest = { showAddCategoryDialog = false },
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
                    TextButton(onClick = {
                        if (newCategoryName.isNotBlank()) {
                            viewModel.addUserCategory(newCategoryName)
                            newCategoryName = ""
                            showAddCategoryDialog = false
                        }
                    }) { Text(stringResource(R.string.add)) }
                },
                dismissButton = { TextButton(onClick = { showAddCategoryDialog = false }) { Text(stringResource(R.string.cancel)) } }
            )
        }

        if (categoryToRename != null) {
            AlertDialog(
                onDismissRequest = { categoryToRename = null },
                title = { Text(stringResource(R.string.folder_delete_confirm_title)) },
                text = {
                    OutlinedTextField(
                        value = renameInput,
                        onValueChange = { renameInput = it },
                        label = { Text(stringResource(R.string.new_name_label)) },
                        singleLine = true
                    )
                },
                confirmButton = {
                    Button(onClick = {
                        viewModel.renameCategory(categoryToRename!!, renameInput)
                        categoryToRename = null
                    }) { Text(stringResource(R.string.save)) }
                },
                dismissButton = {
                    TextButton(onClick = { categoryToRename = null }) { Text(stringResource(R.string.cancel)) }
                }
            )
        }

        if (selectingAppForCategory != null) {
            // 合併所有可用的類別供選取
            val allAvailableCategories = (userCategories + unhandledCategories).distinct()

            AlertDialog(
                onDismissRequest = { selectingAppForCategory = null },
                title = { Text(stringResource(R.string.select_category_for, selectingAppForCategory?.label ?: "")) },
                text = {
                    LazyColumn {
                        item {
                            ListItem(
                                headlineContent = { Text(stringResource(R.string.default_system)) },
                                modifier = Modifier.clickable {
                                    viewModel.setAppCategory(selectingAppForCategory!!.packageName, "")
                                    selectingAppForCategory = null
                                }
                            )
                        }
                        items(allAvailableCategories) { category ->
                            ListItem(
                                headlineContent = { Text(category) },
                                modifier = Modifier.clickable {
                                    viewModel.setAppCategory(selectingAppForCategory!!.packageName, category)
                                    selectingAppForCategory = null
                                }
                            )
                        }
                    }
                },
                confirmButton = {},
                dismissButton = { TextButton(onClick = { selectingAppForCategory = null }) { Text(stringResource(R.string.close)) } }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RenameAppsScreen(
    onBack: () -> Unit,
    onNavigateToGreenify: () -> Unit = {},
    onNavigateToAppOps: () -> Unit = {},
    onNavigateToPwaManage: () -> Unit = {},
    onNavigateToPermissions: () -> Unit = {}
) {
    val viewModel: MainViewModel = viewModel()
    val actionMode by viewModel.actionMode.collectAsState()
    val isAdvancedMode = actionMode != ActionMode.ACCESSIBILITY
    val allApps by viewModel.allApps.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val shape = RoundedCornerShape(40.dp * iconCornerRadius)
    var searchQuery by remember { mutableStateOf("") }
    var showPermissionDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    val filteredApps = remember(allApps, searchQuery) {
        val base = allApps.filter { !it.isFrozen && !it.isPrivate }
        if (searchQuery.isEmpty()) base
        else base.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    var selectedAppForInfo by remember { mutableStateOf<AppModel?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_management_center_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            IterationSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                item {
                    SettingCategoryHeader(title = stringResource(R.string.settings_category_advanced_management))
                }
                item {
                    SettingsGroup {
                        SettingsItem(
                            headline = stringResource(R.string.settings_greenify_title),
                            supporting = stringResource(R.string.greenify_desc),
                            icon = Icons.Default.Eco,
                            iconColor = MaterialTheme.colorScheme.secondary,
                            onClick = {
                                if (isAdvancedMode) {
                                    onNavigateToGreenify()
                                } else {
                                    showPermissionDialog = true
                                }
                            }
                        )
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            thickness = 0.5.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                        )
                        SettingsItem(
                            headline = stringResource(R.string.settings_app_ops),
                            supporting = stringResource(R.string.settings_app_ops_desc),
                            icon = Icons.Default.AdminPanelSettings,
                            iconColor = MaterialTheme.colorScheme.tertiary,
                            onClick = {
                                if (isAdvancedMode) {
                                    onNavigateToAppOps()
                                } else {
                                    showPermissionDialog = true
                                }
                            }
                        )
                    }
                }
                item {
                    SettingCategoryHeader(title = stringResource(R.string.settings_category_web_apps))
                }
                item {
                    SettingsGroup {
                        SettingsItem(
                            headline = stringResource(R.string.pwa_manage_title),
                            supporting = stringResource(R.string.pwa_maker_desc),
                            icon = Icons.Default.Public,
                            iconColor = MaterialTheme.colorScheme.primary,
                            onClick = onNavigateToPwaManage
                        )
                    }
                }
                item {
                    SettingCategoryHeader(title = stringResource(R.string.settings_category_basic_management))
                }
                items(filteredApps, key = { it.uniqueId }) { app ->
                    ListItem(
                        headlineContent = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(app.label)
                                if (app.isPWA) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(4.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ) {
                                        Text(
                                            stringResource(R.string.pwa_badge),
                                            style = MaterialTheme.typography.labelSmall,
                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        },
                        supportingContent = { Text(if (app.isPWA) (app.shortcutId ?: stringResource(R.string.web_app_fallback)) else app.packageName, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                        leadingContent = {
                            val appIcon = viewModel.getIcon(app.uniqueId)
                            if (appIcon != null) {
                                Image(
                                    bitmap = appIcon,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(shape)
                                        .border(
                                            width = 0.5.dp,
                                            color = Color.Black.copy(alpha = 0.1f),
                                            shape = shape
                                        )
                                )
                            }
                        },
                        trailingContent = {
                            IconButton(onClick = { selectedAppForInfo = app }) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            }
                        },
                        modifier = Modifier.clickable { selectedAppForInfo = app }
                    )
                }
            }
        }
        if (selectedAppForInfo != null) {
            if (selectedAppForInfo!!.isPWA) {
                EditPwaDialog(
                    app = selectedAppForInfo!!,
                    onDismiss = { selectedAppForInfo = null },
                    onSave = { label, url, color ->
                        viewModel.updatePWA(selectedAppForInfo!!.uniqueId, label, url, color)
                        selectedAppForInfo = null
                    },
                    onDelete = {
                        showNativeUninstallDialog(context, selectedAppForInfo!!.label) {
                            viewModel.deletePWA(selectedAppForInfo!!)
                        }
                        selectedAppForInfo = null
                    }
                )
            } else {
                AppInfoDialog(
                    app = selectedAppForInfo!!,
                    viewModel = viewModel,
                    onDismiss = { selectedAppForInfo = null }
                )
            }
        }

        if (showPermissionDialog) {
            AlertDialog(
                onDismissRequest = { showPermissionDialog = false },
                title = { Text(stringResource(R.string.advanced_permission_required_title)) },
                text = { Text(stringResource(R.string.advanced_permission_required_desc)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            showPermissionDialog = false
                            onNavigateToPermissions()
                        }
                    ) {
                        Text(stringResource(R.string.go_to_permissions))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showPermissionDialog = false }) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    }
}

enum class AppFilter { ALL, HIDDEN, VISIBLE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HideAppsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val allApps by viewModel.allApps.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val shape = RoundedCornerShape(48.dp * iconCornerRadius)
    var searchQuery by remember { mutableStateOf("") }
    var appFilter by remember { mutableStateOf(AppFilter.ALL) }

    val filteredApps = remember(allApps, searchQuery, appFilter) {
        allApps.filter { app ->
            if (app.isFrozen || app.isPrivate) return@filter false
            val matchesSearch = if (searchQuery.isEmpty()) true else app.label.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (appFilter) {
                AppFilter.ALL -> true
                AppFilter.HIDDEN -> app.isHidden
                AppFilter.VISIBLE -> !app.isHidden
            }
            matchesSearch && matchesFilter
        }
    }

    var currentPassword by remember { mutableStateOf(viewModel.getPassword()) }
    var passwordVisible by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_hide_apps)) },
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

            // --- Security Section ---
            item {
                SettingsSection(title = stringResource(R.string.security_section)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        OutlinedTextField(
                            value = currentPassword ?: "",
                            onValueChange = {
                                currentPassword = it
                                viewModel.setPassword(it)
                            },
                            label = { Text(stringResource(R.string.password_label)) },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff
                                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                    Icon(imageVector = image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        )
                        Text(
                            text = stringResource(R.string.password_description),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp, start = 4.dp)
                        )
                    }
                }
            }

            // --- App Selection Section ---
            item {
                Text(
                    stringResource(R.string.hide_apps_instruction),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                )
            }

            item {
                Column {
                    IterationSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = appFilter == AppFilter.ALL,
                            onClick = { appFilter = AppFilter.ALL },
                            label = { Text(stringResource(R.string.all_label)) }
                        )
                        FilterChip(
                            selected = appFilter == AppFilter.HIDDEN,
                            onClick = { appFilter = AppFilter.HIDDEN },
                            label = { Text(stringResource(R.string.hidden_label)) },
                            leadingIcon = {
                                if (appFilter == AppFilter.HIDDEN) {
                                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                }
                            }
                        )
                        FilterChip(
                            selected = appFilter == AppFilter.VISIBLE,
                            onClick = { appFilter = AppFilter.VISIBLE },
                            label = { Text(stringResource(R.string.visible_label)) },
                            leadingIcon = {
                                if (appFilter == AppFilter.VISIBLE) {
                                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                }
                            }
                        )
                    }
                }
            }

            item {
                SettingsGroup {
                    if (filteredApps.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.no_apps_found), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        filteredApps.forEachIndexed { index, app ->
                            val appIcon = viewModel.getIcon(app.uniqueId)
                            SettingSwitchItem(
                                title = app.label,
                                supportingText = app.packageName,
                                leadingContent = {
                                    if (appIcon != null) {
                                        Image(
                                            bitmap = appIcon,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(shape)
                                                .background(Color.White.copy(alpha = 0.1f))
                                        )
                                    } else {
                                        Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceVariant, shape))
                                    }
                                },
                                checked = app.isHidden,
                                onCheckedChange = { viewModel.toggleHiddenApp(app.packageName) }
                            )
                            if (index < filteredApps.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GreenifyScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val allApps by viewModel.allApps.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val shape = RoundedCornerShape(48.dp * iconCornerRadius)
    var searchQuery by remember { mutableStateOf("") }
    var appFilter by remember { mutableStateOf(AppFilter.ALL) }

    val filteredApps = remember(allApps, searchQuery, appFilter) {
        allApps.filter { app ->
            if (app.isFrozen || app.isPrivate) return@filter false
            val matchesSearch = if (searchQuery.isEmpty()) true else app.label.contains(searchQuery, ignoreCase = true)
            val matchesFilter = when (appFilter) {
                AppFilter.ALL -> true
                AppFilter.HIDDEN -> app.isRestricted // "Blacklist"
                AppFilter.VISIBLE -> !app.isRestricted // "Whitelist"
            }
            matchesSearch && matchesFilter
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_greenify_title)) },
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

            item {
                Text(
                    stringResource(R.string.greenify_desc),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            item {
                Column {
                    IterationSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
                    
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = appFilter == AppFilter.ALL,
                            onClick = { appFilter = AppFilter.ALL },
                            label = { Text(stringResource(R.string.all_label)) }
                        )
                        FilterChip(
                            selected = appFilter == AppFilter.HIDDEN,
                            onClick = { appFilter = AppFilter.HIDDEN },
                            label = { Text(stringResource(R.string.blacklist_label)) },
                            leadingIcon = {
                                if (appFilter == AppFilter.HIDDEN) {
                                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                }
                            }
                        )
                        FilterChip(
                            selected = appFilter == AppFilter.VISIBLE,
                            onClick = { appFilter = AppFilter.VISIBLE },
                            label = { Text(stringResource(R.string.whitelist_label)) },
                            leadingIcon = {
                                if (appFilter == AppFilter.VISIBLE) {
                                    Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                                }
                            }
                        )
                    }
                }
            }

            item {
                SettingsGroup {
                    if (filteredApps.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.no_apps_found), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        filteredApps.forEachIndexed { index, app ->
                            val appIcon = viewModel.getIcon(app.uniqueId)
                            SettingSwitchItem(
                                title = app.label,
                                supportingText = app.packageName,
                                leadingContent = {
                                    if (appIcon != null) {
                                        Image(
                                            bitmap = appIcon,
                                            contentDescription = null,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(shape)
                                                .background(Color.White.copy(alpha = 0.1f))
                                        )
                                    } else {
                                        Box(Modifier.size(40.dp).background(MaterialTheme.colorScheme.surfaceVariant, shape))
                                    }
                                },
                                checked = app.isRestricted,
                                onCheckedChange = { viewModel.toggleRestrictedApp(app.packageName) }
                            )
                            if (index < filteredApps.size - 1) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    thickness = 0.5.dp,
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                }
            }
            
            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllAppsCategoryScreen(onBack: () -> Unit) {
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

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.all_apps_category_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding)) {
            IterationSearchBar(query = searchQuery, onQueryChange = { searchQuery = it })
            
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(filteredApps, key = { it.uniqueId }) { app ->
                    val pm = context.packageManager
                    val currentCat = if (app.displayCategory.isNotBlank() && app.displayCategory != "Other" && app.displayCategory != "其他" && app.displayCategory != "其他類別") {
                        app.displayCategory
                    } else {
                        val appInfo = try { pm.getApplicationInfo(app.packageName, 0) } catch (e: Exception) { null }
                        com.liferlighdow.iteration.utils.IosCategoryMapper.mapToIosCategory(appInfo, app.packageName, app.label)
                    }
                    val catDisplayName = com.liferlighdow.iteration.utils.IosCategoryMapper.getCategoryDisplayName(context, currentCat)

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
                                        .size(40.dp)
                                        .clip(shape)
                                        .border(
                                            width = 0.5.dp,
                                            color = Color.Black.copy(alpha = 0.1f),
                                            shape = shape
                                        )
                                )
                            }
                        },
                        trailingContent = {
                            TextButton(onClick = { appToChangeCategory = app }) {
                                Text(stringResource(R.string.manage))
                            }
                        },
                        modifier = Modifier.clickable { appToChangeCategory = app }
                    )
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
                    LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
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
                            val dispName = com.liferlighdow.iteration.utils.IosCategoryMapper.getCategoryDisplayName(context, cat)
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
}
