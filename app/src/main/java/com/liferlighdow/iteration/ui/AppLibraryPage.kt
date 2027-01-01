package com.liferlighdow.iteration.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import com.liferlighdow.iteration.utils.IosCategoryMapper
import com.liferlighdow.iteration.utils.isLandscapeOrientation
import com.liferlighdow.iteration.utils.isTabletDevice
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.foundation.focusable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import com.liferlighdow.iteration.ui.components.getAppIconShape
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType.Companion.LongPress
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import kotlinx.coroutines.launch
import androidx.core.graphics.drawable.toBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.styropyr0.prismal.PrismalBackdrop
import com.liferlighdow.iteration.utils.IconShape
import com.liferlighdow.iteration.viewmodel.MainViewModel
import com.liferlighdow.iteration.data.*
import com.liferlighdow.iteration.viewmodel.*
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.viewmodel.addAppToHome
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.ui.dialogs.AppInfoDialog
import com.liferlighdow.iteration.ui.settings.EditPwaDialog
import com.liferlighdow.iteration.utils.ActionMode

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppLibraryPage(
    allApps: List<AppModel>,
    isLiquidGlass: Boolean = false,
    isSearchLiquidGlass: Boolean = false,
    backdrop: PrismalBackdrop? = null,
    iconCornerRadius: Float = 0.25f,
    libraryCornerRadius: Float = 0.25f,
    blurRadius: Float = 0f,
    refractionHeight: Float = 24f,
    refractionAmount: Float = 48f,
    chromaticAberration: Boolean = true,
    horizontalPadding: Dp = 16.dp,
    iconSize: Dp = 62.dp,
    labelFontSize: androidx.compose.ui.unit.TextUnit = 12.sp,
    onAppClick: (AppModel, Offset) -> Unit,
    onDragStart: (AppModel, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    isPageVisible: Boolean = true
) {
    val viewModel: MainViewModel = viewModel()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isSearchFocused by viewModel.isLibrarySearchFocused.collectAsState()
    val filteredApps by viewModel.filteredLibraryApps.collectAsState()
    val menuOptions by viewModel.homeMenuOptions.collectAsState()
    val password by viewModel.password.collectAsState()

    var isHiddenUnlocked by remember { mutableStateOf(false) }
    var showPasswordDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val dummyFocusRequester = remember { FocusRequester() }
    val searchFocusRequester = remember { FocusRequester() }
    var allowSearchFocus by remember { mutableStateOf(false) }
    val mContext = LocalContext.current

    val scope = rememberCoroutineScope()

    LaunchedEffect(isPageVisible) {
        if (!isPageVisible) {
            allowSearchFocus = false
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
            viewModel.setLibrarySearchFocused(false)
            viewModel.setSearchQuery("")
        }
    }

    LaunchedEffect(allowSearchFocus) {
        if (allowSearchFocus) {
            try {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {}
        }
    }

    val suggestedApps by viewModel.suggestedApps.collectAsState()
    val userCategories by viewModel.userCategories.collectAsState()

    val activeContextMenuId by viewModel.activeContextMenuId.collectAsState()
    val isAnyMenuVisible = activeContextMenuId != null
    val menuAlpha by animateFloatAsState(
        targetValue = if (isAnyMenuVisible) 0f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "MenuAlpha"
    )

    // 用於重新命名的狀態
    var appToRename by remember { mutableStateOf<AppModel?>(null) }
    var newLabelText by remember { mutableStateOf("") }
    var appToUnfreeze by remember { mutableStateOf<AppModel?>(null) }

    BackHandler(enabled = isSearchFocused || searchQuery.isNotEmpty() || (selectedCategory != null && selectedCategory != "All")) {
        if (selectedCategory != null && selectedCategory != "All") {
            viewModel.setSelectedCategory("All")
        } else {
            allowSearchFocus = false
            keyboardController?.hide()
            focusManager.clearFocus(force = true)
            viewModel.setSearchQuery("")
            viewModel.setLibrarySearchFocused(false)
        }
    }

    val smartLibrarySorting by viewModel.smartLibrarySorting.collectAsState()
    val appLaunchCounts by viewModel.appLaunchCounts.collectAsState()
    val context = LocalContext.current

    // 分類目錄邏輯
    val normalApps = remember(allApps) { allApps.filter { !it.isHidden && !it.isFrozen && !it.isPrivate } }
    val hiddenApps = remember(allApps) { allApps.filter { it.isHidden && !it.isFrozen && !it.isPrivate } }
    val categories = remember(normalApps, userCategories, smartLibrarySorting, appLaunchCounts) {
        val pm = context.packageManager
        val userCatSet = userCategories.toSet()

        val mappedApps = normalApps.map { app ->
            val mappedCategory = if (app.isPWA) {
                IosCategoryMapper.CAT_PWA_APPS
            } else if (app.displayCategory.isNotBlank() && app.displayCategory != "Other" && app.displayCategory != "其他") {
                app.displayCategory
            } else {
                val appInfo = try { pm.getApplicationInfo(app.packageName, 0) } catch (e: Exception) { null }
                IosCategoryMapper.mapToIosCategory(appInfo, app.packageName, app.label)
            }
            app to mappedCategory
        }

        val grouped = mappedApps.groupBy({ it.second }, { it.first })
        val result = mutableListOf<Pair<String, List<AppModel>>>()

        // 1. 若開關開啟，在最頂部加入「建議」與「最近加入」
        if (smartLibrarySorting) {
            val suggestedList = normalApps.sortedByDescending { appLaunchCounts[it.packageName] ?: 0 }.take(4)
            if (suggestedList.isNotEmpty()) {
                result.add(IosCategoryMapper.CAT_SUGGESTIONS to suggestedList)
            }

            val recentList = normalApps.take(4)
            if (recentList.isNotEmpty()) {
                result.add(IosCategoryMapper.CAT_RECENTLY_ADDED to recentList)
            }
        }

        // 2. 所有資料夾順序嚴格 100% 遵照使用者在設定中排好的 userCategories 順序！
        userCategories.forEach { name ->
            if (name != IosCategoryMapper.CAT_SUGGESTIONS && name != IosCategoryMapper.CAT_RECENTLY_ADDED) {
                grouped[name]?.let { result.add(name to it) }
            }
        }

        // 3. 補齊尚未列於 userCategories 的其他現有資料夾
        grouped.forEach { (name, apps) ->
            if (!userCatSet.contains(name) && name != IosCategoryMapper.CAT_SUGGESTIONS && name != IosCategoryMapper.CAT_RECENTLY_ADDED) {
                result.add(name to apps)
            }
        }

        result
    }
    
    val hiddenAppsCount = remember(allApps) { allApps.count { it.isHidden && !it.isFrozen && !it.isPrivate } }
    val showHiddenFolder = hiddenAppsCount > 0 && searchQuery.isBlank() && (selectedCategory == null || selectedCategory == "All") && !password.isNullOrEmpty()
    
    val isTablet = isTabletDevice()
    val isLandscape = isLandscapeOrientation()
    val useWideLibrary = isTablet || isLandscape

    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = horizontalPadding),
        horizontalAlignment = if (useWideLibrary) Alignment.CenterHorizontally else Alignment.Start
    ) {
        // Dummy focus collector to steal focus from TextField
        Box(Modifier.size(0.dp).focusRequester(dummyFocusRequester).focusable())

        // 搜尋欄：縮減垂直 padding 以平衡視覺（平板或橫向限寬置中）
        Row(
            modifier = Modifier
                .then(if (useWideLibrary) Modifier.widthIn(max = 420.dp) else Modifier)
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 12.dp)
                .graphicsLayer { alpha = menuAlpha },
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selectedCategory != null && selectedCategory != "All") {
                IconButton(onClick = { viewModel.setSelectedCategory("All") }) {
                    Icon(Icons.Default.ArrowBack, null, tint = Color.White)
                }
                Spacer(modifier = Modifier.width(4.dp))
            }

            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { viewModel.setSearchQuery(it) },
                    enabled = isPageVisible && allowSearchFocus,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(searchFocusRequester)
                        .onFocusChanged {
                            if (it.isFocused) {
                                if (allowSearchFocus) {
                                    viewModel.setLibrarySearchFocused(true)
                                } else {
                                    keyboardController?.hide()
                                    focusManager.clearFocus(force = true)
                                }
                            }
                        }
                        .liquidGlass(
                            enabled = isSearchLiquidGlass,
                            backdrop = backdrop,
                            cornerRadius = 28.dp,
                            blurRadius = blurRadius,
                            refractionHeight = refractionHeight,
                            refractionAmount = refractionAmount,
                            chromaticAberration = chromaticAberration,
                            component = LiquidGlassComponent.SEARCH
                        ),
                    placeholder = {
                        Text(
                            if (selectedCategory != null && selectedCategory != "All") stringResource(R.string.search_in_category, selectedCategory) else stringResource(
                                R.string.library_hint),
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.White) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) { Icon(Icons.Default.Close, null, tint = Color.White) }
                            }
                            if (isHiddenUnlocked && (selectedCategory == null || selectedCategory == "All")) {
                                IconButton(onClick = { isHiddenUnlocked = false }) {
                                    Icon(Icons.Default.Lock, contentDescription = stringResource(R.string.lock_hidden_apps), tint = Color.White)
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(28.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        disabledTextColor = Color.White,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        disabledContainerColor = Color.Transparent,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        disabledBorderColor = Color.Transparent,
                        disabledLeadingIconColor = Color.White,
                        disabledTrailingIconColor = Color.White,
                        disabledPlaceholderColor = Color.White.copy(alpha = 0.6f)
                    ),
                    singleLine = true
                )

                // 防止 Android 8 在滑入 App Library 時自動把焦點交給搜尋欄而誤觸發搜尋模式
                if (isPageVisible && !allowSearchFocus && !isSearchFocused) {
                    val trailingReserve = if (isHiddenUnlocked && (selectedCategory == null || selectedCategory == "All")) 48.dp else 0.dp
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .padding(end = trailingReserve)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                allowSearchFocus = true
                                viewModel.setLibrarySearchFocused(true)
                            }
                    )
                }
            }

            if (isSearchFocused || searchQuery.isNotEmpty()) {
                TextButton(onClick = {
                    allowSearchFocus = false
                    // 1. 先隱藏鍵盤
                    keyboardController?.hide()
                    // 2. 強制將焦點奪走到 dummy collector，徹底殺死 TextField 游標
                    try { dummyFocusRequester.requestFocus() } catch (e: Exception) { focusManager.clearFocus(force = true) }
                    
                    // 3. 同步重置狀態
                    viewModel.setSearchQuery("")
                    viewModel.setLibrarySearchFocused(false)
                }) {
                    Text(stringResource(R.string.cancel), color = Color.White)
                }
            }
        }

        val isLibraryView = isSearchFocused || searchQuery.isNotEmpty() || (selectedCategory != null && selectedCategory != "All")

        AnimatedContent(
            targetState = isLibraryView,
            transitionSpec = {
                if (targetState) {
                    (slideInHorizontally { it } + fadeIn()).togetherWith(fadeOut())
                } else {
                    fadeIn().togetherWith(slideOutHorizontally { it } + fadeOut())
                }
            },
            label = "LibraryTransition"
        ) { targetIsLibraryView ->
            // 當切換視圖（如從列表回退到目錄）時，確保清除全域聚焦狀態，防止 context menu 殘留導致手勢阻塞
            DisposableEffect(targetIsLibraryView) {
                onDispose {
                    viewModel.clearFocusState()
                }
            }

            if (targetIsLibraryView) {
                val appsToShow = if (selectedCategory == "Hidden Apps" && !isHiddenUnlocked) emptyList() else filteredApps

                val listState = rememberLazyListState()
                val coroutineScope = rememberCoroutineScope()
                val haptic = LocalHapticFeedback.current

                val groupedApps = remember(appsToShow) {
                    appsToShow.groupBy {
                        val firstChar = it.label.firstOrNull()?.uppercaseChar() ?: '#'
                        if (firstChar in 'A'..'Z') firstChar.toString() else "#"
                    }.toSortedMap { a, b ->
                        if (a == "#") 1 else if (b == "#") -1 else a.compareTo(b)
                    }
                }

                val alphabetMapping = remember(groupedApps) {
                    var currentIndex = 0
                    groupedApps.keys.associateWith { key ->
                        val pos = currentIndex
                        currentIndex += (groupedApps[key]?.size ?: 0) + 1
                        pos
                    }
                }

                val alphabet = remember { ('A'..'Z').map { it.toString() } + "#" }

                Box(
                    modifier = Modifier
                        .then(if (isTablet) Modifier.widthIn(max = 560.dp) else Modifier)
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTapGestures(onTap = { focusManager.clearFocus() })
                        }
                ) {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize().padding(end = 24.dp)
                    ) {
                        groupedApps.forEach { (initial, apps) ->
                            stickyHeader {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color.Transparent)
                                        .padding(vertical = 4.dp, horizontal = 16.dp)
                                ) {
                                    Text(
                                        text = initial,
                                        style = MaterialTheme.typography.titleSmall.withGlassShadow(),
                                        color = Color.White.copy(alpha = 0.7f)
                                    )
                                }
                            }

                            items(apps, key = { it.uniqueId }) { app ->
                                var showMenu by remember { mutableStateOf(false) }
                                val dismissMenu = {
                                    showMenu = false
                                    viewModel.clearFocusState()
                                }
                                var itemPosition by remember { mutableStateOf(Offset.Zero) }
                                val iconSignal by viewModel.iconUpdateSignal.collectAsState()
                                Box(modifier = Modifier.fillMaxWidth().onGloballyPositioned { itemPosition = it.positionInRoot() }) {
                                    ListItem(
                                        headlineContent = { Text(app.label, style = MaterialTheme.typography.bodyLarge.withGlassShadow(), color = Color.White) },
                                        leadingContent = {
                                            val appIcon = remember(app.uniqueId, iconSignal) { viewModel.getIcon(app.uniqueId) }
                                            if (appIcon != null) {
                                                val listIconSize = 40.dp
                                                val shape = RoundedCornerShape(listIconSize * iconCornerRadius)
                                                val colorFilter = remember(app.isFrozen) {
                                                    if (app.isFrozen) {
                                                        androidx.compose.ui.graphics.ColorFilter.colorMatrix(androidx.compose.ui.graphics.ColorMatrix().apply { setToSaturation(0f) })
                                                    } else null
                                                }
                                                Image(
                                                    bitmap = appIcon,
                                                    contentDescription = null,
                                                    colorFilter = colorFilter,
                                                    modifier = Modifier
                                                        .size(listIconSize)
                                                        .clip(shape)
                                                        .border(
                                                            width = 0.5.dp,
                                                            color = Color.White.copy(alpha = 0.3f),
                                                            shape = shape
                                                        )
                                                )
                                            }
                                        },
                                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                                        modifier = Modifier.combinedClickable(
                                            onClick = {
                                                if (app.isFrozen) appToUnfreeze = app
                                                else onAppClick(app, itemPosition)
                                            },
                                            onLongClick = {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                viewModel.setActiveContextMenuId(app.uniqueId)
                                                showMenu = true
                                            }
                                        )
                                    )
                                    DropdownMenu(
                                        expanded = showMenu,
                                        onDismissRequest = dismissMenu,
                                        shape = RoundedCornerShape(20.dp)
                                    ) {
                                        val actionMode by viewModel.actionMode.collectAsState()
                                        if (menuOptions.contains("freeze") && (actionMode == ActionMode.SHIZUKU || actionMode == ActionMode.ROOT)) {
                                            DropdownMenuItem(
                                                text = { Text(stringResource(if (app.isFrozen) R.string.unfreeze else R.string.freeze)) },
                                                leadingIcon = { Icon(Icons.Default.AcUnit, null, tint = MaterialTheme.colorScheme.primary) },
                                                onClick = { viewModel.toggleFreezeApp(app, mContext); dismissMenu() }
                                            )
                                            HorizontalDivider()
                                        }
                                        if (!app.isPrivate) {
                                            DropdownMenuItem(text = { Text(stringResource(R.string.menu_add_to_home)) }, leadingIcon = { Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary) }, onClick = { viewModel.addAppToHome(app.uniqueId); dismissMenu() })
                                        }
                                        DropdownMenuItem(text = { Text(stringResource(R.string.rename)) }, leadingIcon = { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) }, onClick = { appToRename = app; newLabelText = app.label; dismissMenu() })
                                        DropdownMenuItem(text = { Text(stringResource(if (app.isHidden) R.string.unhide else R.string.hide)) }, leadingIcon = { Icon(if (app.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, null, tint = MaterialTheme.colorScheme.primary) }, onClick = { viewModel.toggleHiddenApp(app.uniqueId); dismissMenu() })
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.menu_app_info)) },
                                            leadingIcon = { Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary) },
                                            onClick = {
                                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                                    data = Uri.parse("package:${app.packageName}")
                                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                                }
                                                mContext.startActivity(intent)
                                                dismissMenu()
                                            }
                                        )
                                        if (!app.isSystem) {
                                            HorizontalDivider()
                                            DropdownMenuItem(
                                                text = { Text(stringResource(R.string.menu_uninstall)) },
                                                leadingIcon = { Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error) },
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
                                    }
                                    HorizontalDivider(modifier = Modifier.padding(start = 64.dp).align(Alignment.BottomCenter), thickness = 0.5.dp, color = Color.White.copy(alpha = 0.2f))
                                }
                            }
                        }
                    }

                    // Alphabet Index
                    var lastHapticLetter by remember { mutableStateOf("") }
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .padding(vertical = 40.dp)
                            .pointerInput(Unit) {
                                detectVerticalDragGestures(
                                    onDragStart = { offset ->
                                        val index = (offset.y / size.height * alphabet.size).toInt().coerceIn(0, alphabet.size - 1)
                                        val letter = alphabet[index]
                                        alphabetMapping[letter]?.let { target ->
                                            coroutineScope.launch { listState.scrollToItem(target) }
                                            if (lastHapticLetter != letter) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                lastHapticLetter = letter
                                            }
                                        }
                                    },
                                    onVerticalDrag = { change, _ ->
                                        val index = (change.position.y / size.height * alphabet.size).toInt().coerceIn(0, alphabet.size - 1)
                                        val letter = alphabet[index]
                                        alphabetMapping[letter]?.let { target ->
                                            coroutineScope.launch { listState.scrollToItem(target) }
                                            if (lastHapticLetter != letter) {
                                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                                lastHapticLetter = letter
                                            }
                                        }
                                    }
                                )
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { offset ->
                                    val index = (offset.y / size.height * alphabet.size).toInt().coerceIn(0, alphabet.size - 1)
                                    val letter = alphabet[index]
                                    alphabetMapping[letter]?.let { target ->
                                        coroutineScope.launch { listState.scrollToItem(target) }
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    }
                                }
                            },
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        alphabet.forEach { letter ->
                            val isAvailable = alphabetMapping.containsKey(letter)
                            Text(
                                text = letter,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp).withGlassShadow(),
                                color = if (isAvailable) Color.White else Color.White.copy(alpha = 0.3f),
                                fontWeight = if (isAvailable) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }
                    }
                }
            } else {
                val haptic = LocalHapticFeedback.current
                val suggestionsText = stringResource(R.string.category_suggestions)
                val hiddenAppsText = stringResource(R.string.category_hidden_apps)
                val folderList = remember(categories, suggestedApps, showHiddenFolder, hiddenApps, smartLibrarySorting, suggestionsText, hiddenAppsText) {
                    val list = mutableListOf<Pair<String, List<AppModel>>>()
                    if (!smartLibrarySorting && suggestedApps.isNotEmpty()) {
                        list.add(suggestionsText to suggestedApps.take(4))
                    }
                    list.addAll(categories)
                    if (showHiddenFolder) {
                        list.add(hiddenAppsText to hiddenApps)
                    }
                    val seenKeys = mutableSetOf<String>()
                    list.filter { seenKeys.add(it.first) }
                }

                val libraryColumns = when {
                    isTablet -> 4
                    isLandscape -> if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 720) 4 else 3
                    else -> 2
                }
                LazyVerticalGrid(
                    columns = GridCells.Fixed(libraryColumns),
                    modifier = Modifier
                        .then(if (useWideLibrary) Modifier.widthIn(max = 920.dp) else Modifier)
                        .fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(if (useWideLibrary) 20.dp else 8.dp),
                    verticalArrangement = Arrangement.spacedBy(if (useWideLibrary) 20.dp else 8.dp),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {

                    // 優化點：加入穩定的 key 與 animateItem，提升列表重組效能與過場流暢度
                    items(folderList, key = { it.first }) { (name, apps) ->
                        AppLibraryFolder(
                            name = name,
                            apps = apps,
                            modifier = Modifier.animateItem(),
                            isLiquidGlass = isLiquidGlass,
                            backdrop = backdrop,
                            iconCornerRadius = iconCornerRadius,
                            libraryCornerRadius = libraryCornerRadius,
                            blurRadius = blurRadius,
                            refractionHeight = refractionHeight,
                            refractionAmount = refractionAmount,
                            chromaticAberration = chromaticAberration,
                            isLocked = (name == "Hidden Apps" && !isHiddenUnlocked),
                            onAppClick = { app, pos ->
                                if (name == "Hidden Apps" && !isHiddenUnlocked) showPasswordDialog = true
                                else if (app.isFrozen) appToUnfreeze = app
                                else onAppClick(app, pos)
                            },
                            onMoreClick = {
                                if (name == "Hidden Apps" && !isHiddenUnlocked) showPasswordDialog = true
                                else viewModel.setSelectedCategory(name)
                            },
                            onDragStart = onDragStart, onDrag = onDrag, onDragEnd = onDragEnd
                        )
                    }
                }
            }
        }
    }

    if (showPasswordDialog) {
        var passwordInput by remember { mutableStateOf("") }
        var passwordVisible by remember { mutableStateOf(false) }
        AlertDialog(onDismissRequest = { showPasswordDialog = false }, title = { Text(stringResource(
            R.string.hidden_apps_title)) }, text = { OutlinedTextField(value = passwordInput, onValueChange = { passwordInput = it }, label = { Text(stringResource(
            R.string.password_hint)) }, singleLine = true, visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(), trailingIcon = { val image = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff; IconButton(onClick = { passwordVisible = !passwordVisible }) { Icon(imageVector = image, contentDescription = null) } }) }, confirmButton = { Button(onClick = { if (passwordInput == viewModel.getPassword()) { isHiddenUnlocked = true; showPasswordDialog = false } }) { Text(stringResource(
            R.string.unlock)) } })
    }

    if (appToUnfreeze != null) {
        AlertDialog(
            onDismissRequest = { appToUnfreeze = null },
            title = { Text(stringResource(R.string.unfreeze_dialog_title)) },
            text = { Text(stringResource(R.string.unfreeze_dialog_msg)) },
            confirmButton = {
                Button(onClick = {
                    appToUnfreeze?.let { viewModel.toggleFreezeApp(it, mContext) }
                    appToUnfreeze = null
                }) { Text(stringResource(R.string.unfreeze)) }
            },
            dismissButton = {
                TextButton(onClick = { appToUnfreeze = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppLibraryFolder(
    name: String,
    apps: List<AppModel>,
    isLiquidGlass: Boolean = false,
    backdrop: PrismalBackdrop? = null,
    iconCornerRadius: Float = 0.25f,
    libraryCornerRadius: Float = 0.25f,
    blurRadius: Float = 0f,
    refractionHeight: Float = 24f,
    refractionAmount: Float = 48f,
    chromaticAberration: Boolean = true,
    iconSize: Dp = 72.dp,
    onAppClick: (AppModel, Offset) -> Unit,
    onMoreClick: () -> Unit,
    onDragStart: (AppModel, Offset) -> Unit,
    onDrag: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    modifier: Modifier = Modifier,
    isLocked: Boolean = false
) {
    val viewModel: MainViewModel = viewModel()

    // 根據形狀決定裁切方式：只有圓形才強制裁切（防止脫框），Default 則不裁切（確保圖示角角完整）
    val isCircle = libraryCornerRadius >= 0.49f
    val folderShape = if (isCircle) CircleShape else null
    val folderPadding = if (isCircle) (iconSize * 0.27f) else (iconSize * 0.16f)
    val internalIconSize = iconSize // 直接使用傳入的大小，或者是比例換算

    val showLock = isLocked

    val computedShape = if (isCircle) CircleShape else RoundedCornerShape(percent = (libraryCornerRadius * 100).toInt().coerceIn(0, 50))

    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .aspectRatio(1f)
                .then(if (folderShape != null) Modifier.clip(folderShape) else Modifier)
        ) {
            // 背景層
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .liquidGlass(
                        enabled = isLiquidGlass,
                        backdrop = backdrop,
                        shape = computedShape,
                        blurRadius = blurRadius,
                        refractionHeight = refractionHeight,
                        refractionAmount = refractionAmount,
                        chromaticAberration = chromaticAberration,
                        component = LiquidGlassComponent.FOLDER
                    )
            )
            
            // 內容層
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(folderPadding),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val lockShape = computedShape
                        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                        val lockColor = if (isDark) Color.Black.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.3f)
                        if (showLock) {
                            Box(
                                modifier = Modifier
                                    .size(internalIconSize)
                                    .background(lockColor, lockShape)
                                    .clickable { onMoreClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(internalIconSize * 0.5f))
                            }
                        }
                        else apps.getOrNull(0)?.let { app ->
                            LibraryItemWithMenu(app, name, iconCornerRadius, internalIconSize, onAppClick)
                        }
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val lockShape = computedShape
                        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                        val lockColor = if (isDark) Color.Black.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.3f)
                        if (showLock) {
                            Box(
                                modifier = Modifier
                                    .size(internalIconSize)
                                    .background(lockColor, lockShape)
                                    .clickable { onMoreClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(internalIconSize * 0.5f))
                            }
                        }
                        else apps.getOrNull(1)?.let { app ->
                            LibraryItemWithMenu(app, name, iconCornerRadius, internalIconSize, onAppClick)
                        }
                    }
                }
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val lockShape = computedShape
                        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                        val lockColor = if (isDark) Color.Black.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.3f)
                        if (showLock) {
                            Box(
                                modifier = Modifier
                                    .size(internalIconSize)
                                    .background(lockColor, lockShape)
                                    .clickable { onMoreClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(internalIconSize * 0.5f))
                            }
                        }
                        else apps.getOrNull(2)?.let { app ->
                            LibraryItemWithMenu(app, name, iconCornerRadius, internalIconSize, onAppClick)
                        }
                    }
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        val lockShape = computedShape
                        val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
                        val lockColor = if (isDark) Color.Black.copy(alpha = 0.3f) else Color.White.copy(alpha = 0.3f)
                        if (showLock) {
                            Box(
                                modifier = Modifier
                                    .size(internalIconSize)
                                    .background(lockColor, lockShape)
                                    .clickable { onMoreClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Lock, null, tint = Color.White, modifier = Modifier.size(internalIconSize * 0.5f))
                            }
                        }
                        else if (apps.size > 4) {
                            val plusShape = if (isCircle) CircleShape else getAppIconShape(iconCornerRadius, internalIconSize)
                            Box(
                                modifier = Modifier
                                    .size(internalIconSize)
                                    .clip(plusShape)
                                    .background(Color.Black.copy(alpha = 0.35f), plusShape)
                                    .clickable { onMoreClick() },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(R.string.plus_more, apps.size - 3),
                                    color = Color.White,
                                    style = MaterialTheme.typography.titleMedium.withGlassShadow(),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        else apps.getOrNull(3)?.let { app ->
                            LibraryItemWithMenu(app, name, iconCornerRadius, internalIconSize, onAppClick)
                        }
                    }
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val context = LocalContext.current
            val displayName = remember(name, context) {
                IosCategoryMapper.getCategoryDisplayName(context, name)
            }
            Text(
                text = displayName,
                style = MaterialTheme.typography.labelMedium.withGlassShadow(),
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LibraryItemWithMenu(
    app: AppModel,
    folderName: String,
    iconCornerRadius: Float = 0.25f,
    iconSize: Dp = 72.dp,
    onAppClick: (AppModel, Offset) -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    val mContext = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }
    var itemPosition by remember { mutableStateOf(Offset.Zero) }

    // 用於重新命名的狀態
    var showRenameDialog by remember { mutableStateOf(false) }
    var showAppInfoDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf(app.label) }

    val menuOptions by viewModel.homeMenuOptions.collectAsState()

    val shortcuts = remember(showMenu) {
        if (showMenu && menuOptions.contains("shortcuts") && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N_MR1) {
            viewModel.getAppShortcuts(app.packageName, app.userId)
        } else emptyList()
    }

    Box(modifier = Modifier.onGloballyPositioned { itemPosition = it.positionInRoot() }) {
        AppItem(
            app = app,
            showLabel = false,
            iconSize = iconSize,
            iconCornerRadius = iconCornerRadius,
            getIcon = { pkg -> viewModel.getIcon(pkg) },
            modifier = Modifier.pointerInput(app.uniqueId) {
                detectTapGestures(
                    onPress = {
                        viewModel.setPressedItemId(app.uniqueId)
                        try { awaitRelease() } finally { viewModel.setPressedItemId(null) }
                    },
                    onTap = { onAppClick(app, itemPosition) },
                    onLongPress = {
                        if (folderName != "Hidden Apps") {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            viewModel.setActiveContextMenuId(app.uniqueId)
                            showMenu = true
                        }
                    }
                )
            }
        )

        val dismissMenu = {
            showMenu = false
            viewModel.clearFocusState()
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = dismissMenu,
            shape = RoundedCornerShape(20.dp)
        ) {
            val actionMode by viewModel.actionMode.collectAsState()
            if (menuOptions.contains("freeze") && (actionMode == ActionMode.SHIZUKU || actionMode == ActionMode.ROOT)) {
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

            if (!app.isPrivate) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_add_to_home)) },
                    leadingIcon = { Icon(Icons.Default.Add, null) },
                    onClick = { viewModel.addAppToHome(app.uniqueId); dismissMenu() }
                )
            }
            DropdownMenuItem(
                text = { Text(stringResource(R.string.rename)) },
                leadingIcon = { Icon(Icons.Default.Edit, null) },
                onClick = { showRenameDialog = true; dismissMenu() }
            )
            DropdownMenuItem(
                text = { Text(stringResource(if (app.isHidden) R.string.unhide else R.string.hide)) },
                leadingIcon = { Icon(if (app.isHidden) Icons.Default.Visibility else Icons.Default.VisibilityOff, null) },
                onClick = { viewModel.toggleHiddenApp(app.packageName); dismissMenu() }
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.menu_app_info)) },
                leadingIcon = { Icon(Icons.Default.Info, null) },
                onClick = { showAppInfoDialog = true; dismissMenu() }
            )
            if (!app.isSystem) {
                HorizontalDivider()
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.menu_uninstall)) },
                    leadingIcon = { Icon(Icons.Default.Delete, null) },
                    onClick = {
                        if (app.isPWA) {
                            showNativeUninstallDialog(mContext, app.label) {
                                viewModel.deletePWA(app)
                            }
                            dismissMenu()
                            return@DropdownMenuItem
                        }
                        Log.d("Iteration", "Uninstalling: ${app.packageName}")
                        Toast.makeText(mContext, mContext.getString(R.string.uninstalling_app, app.label), Toast.LENGTH_SHORT).show()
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
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(stringResource(R.string.rename_app)) },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text(stringResource(R.string.new_label_hint)) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.setCustomLabel(if (app.isPWA) app.uniqueId else app.packageName, renameText)
                    showRenameDialog = false
                }) { Text(stringResource(R.string.save)) }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (showAppInfoDialog) {
        if (app.isPWA) {
            EditPwaDialog(
                app = app,
                onDismiss = { showAppInfoDialog = false },
                onSave = { label, url, color ->
                    viewModel.updatePWA(app.uniqueId, label, url, color)
                    showAppInfoDialog = false
                },
                onDelete = {
                    showNativeUninstallDialog(mContext, app.label) {
                        viewModel.deletePWA(app)
                    }
                    showAppInfoDialog = false
                }
            )
        } else {
            AppInfoDialog(
                app = app,
                viewModel = viewModel,
                onDismiss = { showAppInfoDialog = false }
            )
        }
    }
}
