package com.liferlighdow.iteration.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.core.graphics.drawable.toBitmap
import com.styropyr0.prismal.sources.PrismalGlassLayer
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.viewmodel.*
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.ui.dialogs.*
import com.liferlighdow.iteration.viewmodel.deleteFolder
import com.liferlighdow.iteration.viewmodel.deletePage

@Composable
fun LauncherOverlays(
    viewModel: MainViewModel,
    // 狀態控制
    showDesktopMenu: Boolean,
    onDismissDesktopMenu: () -> Unit,
    showShortcutPicker: Boolean,
    onDismissShortcutPicker: () -> Unit,
    showCreateFolderDialog: Boolean,
    onShowCreateFolder: () -> Unit,
    onDismissCreateFolder: () -> Unit,
    showDeleteFolderConfirm: Boolean,
    onShowDeleteFolderConfirm: () -> Unit,
    onDismissDeleteFolder: () -> Unit,
    showDeletePageConfirm: Boolean,
    onDismissDeletePage: () -> Unit,
    onShowDeletePageConfirm: () -> Unit,
    onDeletePage: (Int) -> Unit,
    showWidgetPicker: Boolean,
    onDismissWidgetPicker: () -> Unit,
    onWidgetAdded: ((Int) -> Unit)? = null,
    showDockPicker: Int?,
    onDismissDockPicker: () -> Unit,
    showDockAddTypePicker: Int?,
    onDismissDockAddTypePicker: () -> Unit,
    onSelectDockApp: (Int) -> Unit,
    appToEdit: AppModel?,
    onDismissAppEdit: () -> Unit,
    folderToOpenId: String?,
    folderIconPosition: Offset = Offset.Zero,
    onDismissFolder: () -> Unit,
    // 數據與環境
    currentPage: Int,
    pages: List<List<AppModel>>,
    allAppsFlat: List<AppModel>,
    isDefaultLauncher: Boolean,
    isEditMode: Boolean,
    iconCornerRadius: Float,
    backdrop: PrismalGlassLayer,
    blurRadius: Float,
    refractionHeight: Float,
    refractionAmount: Float,
    chromaticAberration: Boolean,
    isLiquidGlassEnabled: Boolean,
    isLiquidGlassHomeFolderEnabled: Boolean,
    // 回調動作
    onAddWidgetClick: (Int) -> Unit,
    onAddShortcutClick: () -> Unit,
    onWallpaperClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAppClick: (AppModel, Offset) -> Unit
) {
    val mContext = LocalContext.current
    val dockApps by viewModel.dockItems.collectAsState()
    val openFolder = remember(folderToOpenId, pages, dockApps) {
        pages.flatten().find { it.uniqueId == folderToOpenId }
            ?: dockApps.find { it.uniqueId == folderToOpenId }
    }

    LauncherMenu(
        isVisible = showDesktopMenu,
        onDismiss = onDismissDesktopMenu,
        viewModel = viewModel,
        isMultiplePages = pages.size > 1,
        isDefaultLauncher = isDefaultLauncher,
        onAddWidgetClick = { onAddWidgetClick(currentPage) },
        onAddShortcutClick = {
            onDismissDesktopMenu()
            onAddShortcutClick()
        },
        onCreateFolderClick = {
            onDismissDesktopMenu()
            onShowCreateFolder()
        },
        onWallpaperClick = onWallpaperClick,
        onSetDefaultClick = {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            mContext.startActivity(intent)
        },
        onSettingsClick = onSettingsClick,
        onDeletePageClick = {
            val isEmpty = pages.getOrNull(currentPage)?.isEmpty() ?: false
            if (isEmpty) {
                onDeletePage(currentPage)
            } else {
                onShowDeletePageConfirm()
            }
        }
    )

    // 2. 建立資料夾對話框
    if (showCreateFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = onDismissCreateFolder,
            title = { Text(stringResource(R.string.folder_create_title)) },
            text = { 
                OutlinedTextField(
                    value = folderName, 
                    onValueChange = { folderName = it }, 
                    label = { Text(stringResource(R.string.folder_name_hint)) },
                    singleLine = true
                ) 
            },
            confirmButton = { 
                Button(onClick = { 
                    viewModel.createFolder(currentPage, folderName)
                    onDismissCreateFolder() 
                }) { Text(stringResource(R.string.create)) }
            },
            dismissButton = { 
                TextButton(onClick = onDismissCreateFolder) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    // 3. 刪除資料夾確認
    if (showDeleteFolderConfirm && openFolder != null) {
        AlertDialog(
            onDismissRequest = onDismissDeleteFolder,
            title = { Text(stringResource(R.string.folder_delete_confirm_title)) },
            text = { Text(stringResource(R.string.folder_delete_confirm_msg)) },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteFolder(openFolder.uniqueId, keepIcons = true)
                    onDismissFolder()
                    onDismissDeleteFolder()
                }) { Text(stringResource(R.string.folder_delete_keep)) }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.deleteFolder(openFolder.uniqueId, keepIcons = false)
                    onDismissFolder()
                    onDismissDeleteFolder()
                }) { Text(stringResource(R.string.folder_delete_discard)) }
            }
        )
    }

    // 新增：刪除頁面確認 (當頁面非空時)
    if (showDeletePageConfirm) {
        AlertDialog(
            onDismissRequest = onDismissDeletePage,
            title = { Text(stringResource(R.string.menu_delete_page)) },
            text = { Text(stringResource(R.string.delete_page_warning_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePage(currentPage)
                        onDismissDeletePage()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeletePage) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showShortcutPicker) {
        ShortcutPickerDialog(
            viewModel = viewModel,
            onDismiss = onDismissShortcutPicker
        )
    }

    // 4. Dock 新增類型選擇
    if (showDockAddTypePicker != null) {
        AlertDialog(
            onDismissRequest = onDismissDockAddTypePicker,
            title = { Text(stringResource(R.string.dock_add_title)) },
            text = { Text(stringResource(R.string.dock_add_desc)) },
            confirmButton = {
                Button(onClick = {
                    onSelectDockApp(showDockAddTypePicker)
                    onDismissDockAddTypePicker()
                }) {
                    Text(stringResource(R.string.apps))
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    viewModel.convertDockAppToFolder(showDockAddTypePicker)
                    onDismissDockAddTypePicker()
                }) {
                    Text(stringResource(R.string.folder_default_name))
                }
            }
        )
    }

    // 5. Dock App 選擇器
    if (showDockPicker != null) {
        AppPickerDialog(
            allApps = allAppsFlat.filter { !it.isHidden },
            iconCornerRadius = iconCornerRadius,
            viewModel = viewModel,
            onDismiss = onDismissDockPicker,
            onAppSelected = { app: AppModel -> 
                viewModel.replaceDockApp(showDockPicker, app)
                onDismissDockPicker()
            }
        )
    }

    // 5. Widget 選擇器
    if (showWidgetPicker) {
        WidgetPickerDialog(
            viewModel = viewModel,
            isDesktop = currentPage >= 0,
            onDismiss = onDismissWidgetPicker,
            onWidgetSelected = {
                val addedPage = viewModel.addWidget(it, currentPage)
                if (addedPage >= 0) {
                    onWidgetAdded?.invoke(addedPage)
                }
                onDismissWidgetPicker()
            }
        )
    }

    // 6. 快速編輯 App
    if (appToEdit != null) {
        QuickEditDialog(
            app = appToEdit,
            viewModel = viewModel,
            onDismiss = onDismissAppEdit
        )
    }

    // 7. 資料夾展開層
    FolderOverlay(
        isVisible = openFolder != null,
        folder = openFolder,
        allAppsFlat = allAppsFlat,
        isEditMode = isEditMode,
        viewModel = viewModel,
        backdrop = backdrop,
        iconCornerRadius = iconCornerRadius,
        blurRadius = blurRadius,
        refractionHeight = refractionHeight,
        refractionAmount = refractionAmount,
        chromaticAberration = chromaticAberration,
        isLiquidGlassEnabled = isLiquidGlassEnabled,
        isLiquidGlassHomeFolderEnabled = isLiquidGlassHomeFolderEnabled,
        folderIconPosition = folderIconPosition,
        onAppClick = onAppClick,
        onDismiss = onDismissFolder,
        onDeleteFolderClick = { onShowDeleteFolderConfirm() },
        onEditApp = { onDismissAppEdit() }
    )

    // 8. 多選 App (資料夾管理)
    // 注意：這裡假設 MultiAppPickerDialog 也需要 viewModel
}

@Composable
fun AppPickerDialog(
    allApps: List<AppModel>,
    iconCornerRadius: Float = 0.25f,
    viewModel: MainViewModel,
    isMusicPicker: Boolean = false,
    onDismiss: () -> Unit,
    onAppSelected: (AppModel) -> Unit
) {
    var onlyMusicApps by remember { mutableStateOf(isMusicPicker) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = stringResource(R.string.select_app),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.padding(8.dp)
                )
                
                var query by remember { mutableStateOf("") }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                if (isMusicPicker) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onlyMusicApps = !onlyMusicApps }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = onlyMusicApps,
                            onCheckedChange = { onlyMusicApps = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = stringResource(R.string.only_show_music_apps),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                val musicKeywords = remember {
                    setOf(
                        "music", "audio", "player", "spotify", "kugou", "netease", "cloudmusic", 
                        "qqmusic", "pandora", "deezer", "tidal", "soundcloud", "qobuz", "kuwo", 
                        "viper", "neutron", "poweramp", "musicolet", "foobar2000", "retro", 
                        "auxio", "gramophone", "hiby", "fiio", "podcast", "radio", "tunein", 
                        "audible", "siriusxm", "apple", "youtube.music", "163", "qq",
                        "音樂", "音乐", "播放器", "電台", "电台", "播客"
                    )
                }

                val filtered = remember(query, allApps, onlyMusicApps) {
                    allApps.filter { app ->
                        if (app.isFrozen || app.isPrivate) return@filter false
                        if (!app.label.contains(query, ignoreCase = true) && !app.packageName.contains(query, ignoreCase = true)) {
                            return@filter false
                        }
                        if (onlyMusicApps) {
                            val pkg = app.packageName.lowercase()
                            val label = app.label.lowercase()
                            musicKeywords.any { pkg.contains(it) || label.contains(it) }
                        } else {
                            true
                        }
                    }.sortedBy { it.label.lowercase() }
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filtered) { app ->
                        ListItem(
                            headlineContent = { Text(app.label) },
                            leadingContent = {
                                val appIcon = viewModel.getIcon(app.uniqueId)
                                if (appIcon != null) {
                                    val shape = RoundedCornerShape(40.dp * iconCornerRadius)
                                    Image(bitmap = appIcon, contentDescription = null, modifier = Modifier.size(40.dp).clip(shape))
                                }
                            },
                            modifier = Modifier.clickable { onAppSelected(app) }
                        )
                    }
                }
                
                TextButton(onClick = onDismiss, modifier = Modifier.align(Alignment.End)) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    }
}

@Composable
fun QuickEditDialog(
    app: AppModel,
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    var newLabel by remember { mutableStateOf(app.label) }
    
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.menu_edit)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = newLabel,
                    onValueChange = { newLabel = it },
                    label = { Text(stringResource(R.string.folder_name_hint)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                val favoritePackages by viewModel.favoritePackages.collectAsState()
                val isFavorite = favoritePackages.contains(app.packageName)
                
                ListItem(
                    headlineContent = { Text(stringResource(if (isFavorite) R.string.menu_remove_favorite else R.string.menu_add_favorite)) },
                    leadingContent = { Icon(if (isFavorite) Icons.Default.Star else Icons.Default.StarOutline, null) },
                    modifier = Modifier.clickable { 
                        viewModel.toggleFavoriteApp(app.packageName)
                    }
                )

                ListItem(
                    headlineContent = { Text(stringResource(if (app.isHidden) R.string.unhide else R.string.hide)) },
                    leadingContent = { Icon(if (app.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, null) },
                    modifier = Modifier.clickable { 
                        viewModel.toggleHiddenApp(app.packageName)
                    }
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                viewModel.setCustomLabel(if (app.isPWA) app.uniqueId else app.packageName, newLabel)
                onDismiss()
            }) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
fun MultiAppPickerDialog(
    allApps: List<AppModel>,
    iconCornerRadius: Float = 0.25f,
    viewModel: MainViewModel,
    initialSelectedIds: List<String>,
    onDismiss: () -> Unit,
    onAppsSelected: (List<String>) -> Unit
) {
    val selected = remember { mutableStateListOf<String>().apply { addAll(initialSelectedIds) } }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
            shape = RoundedCornerShape(28.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = stringResource(R.string.menu_manage_apps), style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(8.dp))
                
                var query by remember { mutableStateOf("") }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    placeholder = { Text(stringResource(R.string.search_hint_general)) },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                val filtered = remember(query, allApps) {
                    allApps.filter { !it.isFrozen && !it.isPrivate && it.label.contains(query, ignoreCase = true) }
                        .sortedBy { it.label.lowercase() }
                }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filtered) { app ->
                        ListItem(
                            headlineContent = { Text(app.label) },
                            leadingContent = {
                                val appIcon = viewModel.getIcon(app.uniqueId)
                                if (appIcon != null) {
                                    val shape = RoundedCornerShape(40.dp * iconCornerRadius)
                                    Image(bitmap = appIcon, contentDescription = null, modifier = Modifier.size(40.dp).clip(shape))
                                }
                            },
                            trailingContent = {
                                Checkbox(
                                    checked = selected.contains(app.uniqueId),
                                    onCheckedChange = { checked ->
                                        if (checked) selected.add(app.uniqueId)
                                        else selected.remove(app.uniqueId)
                                    }
                                )
                            },
                            modifier = Modifier.clickable {
                                if (selected.contains(app.uniqueId)) selected.remove(app.uniqueId)
                                else selected.add(app.uniqueId)
                            }
                        )
                    }
                }
                
                Row(modifier = Modifier.align(Alignment.End)) {
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    Button(onClick = { onAppsSelected(selected.toList()) }) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
}
