package com.liferlighdow.iteration.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.util.Log
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap
import com.liferlighdow.iteration.data.*
import com.liferlighdow.iteration.viewmodel.*
import androidx.compose.foundation.Image
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.geometry.Offset
import com.styropyr0.prismal.PrismalBackdrop
import com.liferlighdow.iteration.utils.ActionMode
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.viewmodel.MainViewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.viewmodel.removeAppFromFolderWithAnimation
import com.liferlighdow.iteration.viewmodel.updateFolderApps
import com.liferlighdow.iteration.viewmodel.updateFolderName

@Composable
fun FolderOverlay(
    isVisible: Boolean,
    folder: AppModel?,
    allAppsFlat: List<AppModel>,
    isEditMode: Boolean,
    viewModel: MainViewModel,
    backdrop: PrismalBackdrop?,
    iconCornerRadius: Float,
    blurRadius: Float,
    refractionHeight: Float,
    refractionAmount: Float,
    chromaticAberration: Boolean,
    isLiquidGlassEnabled: Boolean,
    isLiquidGlassHomeFolderEnabled: Boolean,
    folderIconPosition: Offset = Offset.Zero,
    onAppClick: (AppModel, Offset) -> Unit,
    onDismiss: () -> Unit,
    onDeleteFolderClick: () -> Unit,
    onEditApp: (AppModel) -> Unit
) {
    // 關鍵：記住最後一個非空的資料夾資料，確保在退出動畫期間不會因為 folder 變為 null 而閃退
    val lastNonNullFolder = remember { mutableStateOf<AppModel?>(null) }
    LaunchedEffect(folder) {
        if (folder != null) lastNonNullFolder.value = folder
    }

    AnimatedVisibility(
        visible = isVisible && folder != null,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val currentFolder = lastNonNullFolder.value ?: return@AnimatedVisibility
        val mContext = LocalContext.current
        val haptic = LocalHapticFeedback.current
        var isEditingName by remember { mutableStateOf(false) }
        var tempName by remember(currentFolder.label) { mutableStateOf(currentFolder.label) }
        var showMoreMenu by remember { mutableStateOf(false) }
        var showAppPicker by remember { mutableStateOf(false) }
        var pendingFolderReductionApp by remember { mutableStateOf<AppModel?>(null) }
        var showFolderReductionDialog by remember { mutableStateOf(false) }
        val iconScaleFactor by viewModel.iconScale.collectAsState()

        val handleDeleteAppFromFolder = { targetApp: AppModel ->
            if (targetApp.isPWA) {
                showNativeUninstallDialog(mContext, targetApp.label) {
                    viewModel.deletePWA(targetApp)
                }
            } else {
                if (currentFolder.folderItems.size == 2) {
                    pendingFolderReductionApp = targetApp
                    showFolderReductionDialog = true
                } else {
                    viewModel.removeAppFromFolderWithAnimation(currentFolder.uniqueId, targetApp.uniqueId)
                }
            }
        }

        val configuration = LocalConfiguration.current
        val density = LocalDensity.current
        val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }.coerceAtLeast(1f)
        val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }.coerceAtLeast(1f)
        val hasOrigin = folderIconPosition != Offset.Zero
        val originOffsetX = if (hasOrigin) folderIconPosition.x - screenWidthPx / 2f else 0f
        val originOffsetY = if (hasOrigin) folderIconPosition.y - screenHeightPx / 2f else 0f
        val pivotFractionX = if (hasOrigin) (folderIconPosition.x / screenWidthPx).coerceIn(0.05f, 0.95f) else 0.5f
        val pivotFractionY = if (hasOrigin) (folderIconPosition.y / screenHeightPx).coerceIn(0.05f, 0.95f) else 0.5f

        var backProgress by remember { mutableFloatStateOf(0f) }
        PredictiveBackHandler(enabled = isVisible && folder != null) { progressFlow ->
            try {
                progressFlow.collect { backEvent ->
                    backProgress = backEvent.progress
                }
                backProgress = 0f
                onDismiss()
            } catch (_: CancellationException) {
                backProgress = 0f
            }
        }

        // 使用自定義全螢幕 Overlay 取代 Dialog，以實現從原圖示位置展開與收起的 iOS 感
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    // Android 12 以下：如果沒有全域模糊，這裡手動加一點遮罩
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier
                    } else {
                        Modifier.background(Color.Black.copy(alpha = (0.2f * (1f - backProgress)).coerceAtLeast(0f)))
                    }
                )
                .background(Color.Black.copy(alpha = (0.2f * (1f - backProgress)).coerceAtLeast(0f)))
                .clickable { onDismiss() },
            contentAlignment = Alignment.Center
        ) {
            // 內層容器動畫：從點擊的資料夾圖示位置彈出並飛回原位
            Box(
                modifier = Modifier
                    .width(340.dp)
                    .animateEnterExit(
                        enter = scaleIn(
                            initialScale = 0.18f,
                            transformOrigin = TransformOrigin(pivotFractionX, pivotFractionY),
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + slideIn(
                            initialOffset = {
                                androidx.compose.ui.unit.IntOffset(
                                    x = (originOffsetX * 0.35f).toInt(),
                                    y = (originOffsetY * 0.35f).toInt()
                                )
                            },
                            animationSpec = spring(
                                dampingRatio = 0.78f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) + fadeIn(animationSpec = tween(180)),
                        exit = scaleOut(
                            targetScale = 0.18f,
                            transformOrigin = TransformOrigin(pivotFractionX, pivotFractionY),
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + slideOut(
                            targetOffset = {
                                androidx.compose.ui.unit.IntOffset(
                                    x = (originOffsetX * 0.35f).toInt(),
                                    y = (originOffsetY * 0.35f).toInt()
                                )
                            },
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeOut(animationSpec = tween(150))
                    )
                    .graphicsLayer {
                        if (backProgress > 0f) {
                            val s = 1f - backProgress * 0.18f
                            scaleX = s
                            scaleY = s
                            alpha = (1f - backProgress * 0.35f).coerceIn(0f, 1f)
                            translationX = originOffsetX * backProgress * 0.12f
                            translationY = originOffsetY * backProgress * 0.12f
                        }
                    }
                    .clickable(enabled = false) { } // 阻止點擊穿透
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isEditingName) {
                            OutlinedTextField(
                                value = tempName,
                                onValueChange = { tempName = it },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color.White,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f)
                                ),
                                trailingIcon = {
                                    IconButton(onClick = {
                                        viewModel.updateFolderName(currentFolder.uniqueId, tempName)
                                        isEditingName = false
                                    }) {
                                        Icon(Icons.Default.Check, null, tint = Color.White)
                                    }
                                }
                            )
                        } else {
                            Text(
                                text = currentFolder.label,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                modifier = Modifier.clickable { isEditingName = true },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                                IconButton(onClick = { showMoreMenu = true }) {
                                    Icon(Icons.Default.MoreVert, null, tint = Color.White)
                                }
                                DropdownMenu(
                                    expanded = showMoreMenu,
                                    onDismissRequest = { showMoreMenu = false },
                                    shape = RoundedCornerShape(20.dp)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.rename)) },
                                        leadingIcon = { Icon(Icons.Default.Edit, null) },
                                        onClick = { isEditingName = true; showMoreMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.menu_manage_apps)) },
                                        leadingIcon = { Icon(Icons.Default.Settings, null) },
                                        onClick = { showAppPicker = true; showMoreMenu = false }
                                    )
                                    DropdownMenuItem(
                                        text = { Text(stringResource(R.string.folder_delete)) },
                                        leadingIcon = { Icon(Icons.Default.Delete, null) },
                                        onClick = { onDeleteFolderClick(); showMoreMenu = false }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    val itemsPerPage = 9
                    val folderPages = remember(currentFolder.folderItems) { currentFolder.folderItems.chunked(itemsPerPage) }
                    val folderPagerState = rememberPagerState { folderPages.size }

                    Box(
                        modifier = Modifier
                            .width(340.dp)
                            .height(375.dp)
                            .liquidGlass(
                                enabled = isLiquidGlassEnabled && isLiquidGlassHomeFolderEnabled,
                                backdrop = backdrop,
                                cornerRadius = 32.dp,
                                blurRadius = blurRadius,
                                refractionHeight = refractionHeight,
                                refractionAmount = refractionAmount,
                                chromaticAberration = chromaticAberration,
                                component = LiquidGlassComponent.FOLDER
                            )
                            .padding(16.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        HorizontalPager(state = folderPagerState, modifier = Modifier.fillMaxSize()) { pageIdx ->
                            val pageItems = folderPages[pageIdx]
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(top = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                pageItems.chunked(3).forEach { rowItems ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                                    ) {
                                        rowItems.forEach { app ->
                                            val lastPos = remember { object { var pos = Offset.Zero } }
                                            var showItemMenu by remember { mutableStateOf(false) }
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .onGloballyPositioned { lastPos.pos = it.positionInRoot() },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                val infiniteTransition = rememberInfiniteTransition(label = "jiggle")
                                                val rotation by infiniteTransition.animateFloat(
                                                    initialValue = -2.5f, targetValue = 2.5f,
                                                    animationSpec = infiniteRepeatable(
                                                        animation = tween(120, easing = LinearEasing),
                                                        repeatMode = RepeatMode.Reverse
                                                    ),
                                                    label = "jiggle"
                                                )
                                                AppItem(
                                                    app = app,
                                                    onAppClick = null, // 設為 null，避免內部 clickable 攔截手勢
                                                    iconSize = 64.dp * iconScaleFactor,
                                                    isLiquidGlass = isLiquidGlassEnabled && isLiquidGlassHomeFolderEnabled,
                                                    backdrop = backdrop,
                                                    iconCornerRadius = iconCornerRadius,
                                                    libraryCornerRadius = iconCornerRadius,
                                                    blurRadius = blurRadius,
                                                    refractionHeight = refractionHeight,
                                                    refractionAmount = refractionAmount,
                                                    chromaticAberration = chromaticAberration,
                                                    isEditMode = isEditMode,
                                                    getIcon = { pkg -> viewModel.getIcon(pkg) },
                                                    onDeleteClick = {
                                                        handleDeleteAppFromFolder(app)
                                                    },
                                                    modifier = Modifier
                                                        .graphicsLayer {
                                                            if (isEditMode) rotationZ = rotation
                                                        }
                                                        .pointerInput(app.uniqueId) {
                                                            detectTapGestures(
                                                                onPress = {
                                                                    viewModel.setPressedItemId(app.uniqueId)
                                                                    try { awaitRelease() } finally { viewModel.setPressedItemId(null) }
                                                                },
                                                                onLongPress = {
                                                                    if (!isEditMode) {
                                                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                                        showItemMenu = true
                                                                        viewModel.setActiveContextMenuId(app.uniqueId)
                                                                    }
                                                                },
                                                                onTap = {
                                                                    onAppClick(app, lastPos.pos)
                                                                    onDismiss()
                                                                }
                                                            )
                                                        }
                                                )
                                                val menuOptions by viewModel.homeMenuOptions.collectAsState()
                                                val shortcuts = remember(showItemMenu) {
                                                    if (showItemMenu && menuOptions.contains("shortcuts") && !app.isFolder && !app.isShortcut && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N_MR1) {
                                                        viewModel.getAppShortcuts(app.packageName, app.userId)
                                                    } else emptyList()
                                                }

                                                val dismissMenu = {
                                                    showItemMenu = false
                                                    viewModel.clearFocusState()
                                                }

                                                DropdownMenu(
                                                    expanded = showItemMenu,
                                                    onDismissRequest = dismissMenu,
                                                    shape = RoundedCornerShape(20.dp)
                                                ) {
                                                    val actionMode by viewModel.actionMode.collectAsState()
                                                    if (!app.isFolder && menuOptions.contains("freeze") && (actionMode == ActionMode.SHIZUKU || actionMode == ActionMode.ROOT)) {
                                                        DropdownMenuItem(
                                                            text = { Text(stringResource(if (app.isFrozen) R.string.unfreeze else R.string.freeze)) },
                                                            leadingIcon = { Icon(Icons.Default.AcUnit, null) },
                                                            onClick = { viewModel.toggleFreezeApp(app, mContext); dismissMenu() }
                                                        )
                                                        HorizontalDivider()
                                                    }

                                                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N_MR1 && shortcuts.isNotEmpty()) {
                                                        shortcuts.forEach { shortcut ->
                                                            DropdownMenuItem(
                                                                text = { 
                                                                    @Suppress("NewApi")
                                                                    Text(shortcut.shortLabel?.toString() ?: shortcut.longLabel?.toString() ?: "") 
                                                                },
                                                                leadingIcon = {
                                                                    val icon = viewModel.getShortcutIcon(shortcut)
                                                                    if (icon != null) {
                                                                        Image(bitmap = icon, contentDescription = null, modifier = Modifier.size(24.dp))
                                                                    }
                                                                },
                                                                onClick = {
                                                                    @Suppress("NewApi")
                                                                    viewModel.launchShortcut(app.packageName, shortcut.id, app.userId)
                                                                    dismissMenu()
                                                                }
                                                            )
                                                        }
                                                        HorizontalDivider()
                                                    }

                                                    if (menuOptions.contains("delete_home")) {
                                                        DropdownMenuItem(
                                                            text = { Text(stringResource(R.string.menu_delete_home)) },
                                                            leadingIcon = { Icon(Icons.Default.Delete, null) },
                                                            onClick = {
                                                                handleDeleteAppFromFolder(app)
                                                                dismissMenu()
                                                            }
                                                        )
                                                    }
                                                    if (menuOptions.contains("edit")) {
                                                        DropdownMenuItem(
                                                            text = { Text(stringResource(R.string.menu_edit)) },
                                                            leadingIcon = { Icon(Icons.Default.Edit, null) },
                                                            onClick = {
                                                                onEditApp(app)
                                                                dismissMenu()
                                                            }
                                                        )
                                                    }
                                                    if (menuOptions.contains("uninstall") && !app.isSystem) {
                                                        DropdownMenuItem(
                                                            text = { Text(stringResource(R.string.menu_uninstall)) },
                                                            leadingIcon = { Icon(Icons.Default.DeleteForever, null) },
                                                            onClick = {
                                                                if (app.isPWA) {
                                                                    showNativeUninstallDialog(mContext, app.label) {
                                                                        viewModel.deletePWA(app)
                                                                    }
                                                                    dismissMenu()
                                                                    return@DropdownMenuItem
                                                                }
                                                                try {
                                                                    val intent = Intent(Intent.ACTION_DELETE).apply {
                                                                        data = Uri.fromParts("package", app.packageName, null)
                                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                                    }
                                                                    mContext.startActivity(intent)
                                                                } catch (e: Exception) {
                                                                    Log.e("Iteration", "Uninstall failed", e)
                                                                }
                                                                dismissMenu()
                                                            }
                                                        )
                                                    }
                                                    if (menuOptions.contains("hide")) {
                                                        DropdownMenuItem(
                                                            text = { Text(stringResource(R.string.menu_hide)) },
                                                            leadingIcon = { Icon(Icons.Default.VisibilityOff, null) },
                                                            onClick = {
                                                                viewModel.toggleHiddenApp(app.packageName)
                                                                dismissMenu()
                                                            }
                                                        )
                                                    }
                                                    if (menuOptions.contains("app_info")) {
                                                        DropdownMenuItem(
                                                            text = { Text(stringResource(R.string.menu_app_info)) },
                                                            leadingIcon = { Icon(Icons.Default.Info, null) },
                                                            onClick = {
                                                                try {
                                                                    val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                                        data = Uri.fromParts("package", app.packageName, null)
                                                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                                    }
                                                                    mContext.startActivity(intent)
                                                                } catch (e: Exception) {
                                                                    Log.e("Iteration", "Open App Info failed", e)
                                                                }
                                                                dismissMenu()
                                                            }
                                                        )
                                                    }
                                                    if (menuOptions.contains("favorite")) {
                                                        val favoritePackages by viewModel.favoritePackages.collectAsState()
                                                        val isFavorite = favoritePackages.contains(app.packageName)
                                                        DropdownMenuItem(
                                                            text = { Text(stringResource(if (isFavorite) R.string.menu_remove_favorite else R.string.menu_add_favorite)) },
                                                            leadingIcon = { Icon(if (isFavorite) Icons.Default.Star else Icons.Default.StarOutline, null) },
                                                            onClick = {
                                                                viewModel.toggleFavoriteApp(app.packageName)
                                                                dismissMenu()
                                                            }
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        repeat(3 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                                    }
                                }
                            }
                        }
                    }
                    if (folderPages.size > 1) {
                        Spacer(modifier = Modifier.height(8.dp))
                        PageIndicator(
                            pageCount = folderPages.size,
                            currentPage = folderPagerState.currentPage
                        )
                    }
                }
            }

            if (showAppPicker) {
                MultiAppPickerDialog(
                    allApps = allAppsFlat,
                    iconCornerRadius = iconCornerRadius,
                    viewModel = viewModel,
                    initialSelectedIds = currentFolder.folderItems.map { folderItem ->
                        val baseApp = allAppsFlat.find { it.uniqueId == folderItem.uniqueId }
                            ?: allAppsFlat.find { it.packageName == folderItem.packageName && it.userId == folderItem.userId }
                        baseApp?.uniqueId ?: folderItem.uniqueId
                    },
                    onDismiss = { showAppPicker = false },
                    onAppsSelected = {
                        viewModel.updateFolderApps(currentFolder.uniqueId, it)
                        showAppPicker = false
                    }
                )
            }
        }

        if (showFolderReductionDialog && pendingFolderReductionApp != null) {
            AlertDialog(
                onDismissRequest = { showFolderReductionDialog = false; pendingFolderReductionApp = null },
                title = { Text(stringResource(R.string.folder_delete_confirm_title)) },
                text = { Text(stringResource(R.string.folder_few_items_remaining)) },
                confirmButton = {
                    Button(onClick = {
                        viewModel.removeAppFromFolderWithAnimation(currentFolder.uniqueId, pendingFolderReductionApp!!.uniqueId, keepFolder = true)
                        showFolderReductionDialog = false
                        pendingFolderReductionApp = null
                    }) {
                        Text(stringResource(R.string.folder_delete_keep))
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        viewModel.removeAppFromFolderWithAnimation(currentFolder.uniqueId, pendingFolderReductionApp!!.uniqueId, keepFolder = false)
                        showFolderReductionDialog = false
                        pendingFolderReductionApp = null
                        onDismiss()
                    }) {
                        Text(stringResource(R.string.folder_delete_discard))
                    }
                }
            )
        }
    }
}

