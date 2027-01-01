package com.liferlighdow.iteration.ui

import com.liferlighdow.iteration.utils.isDrawerRounded

import androidx.activity.compose.PredictiveBackHandler
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.styropyr0.prismal.PrismalBackdrop
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.data.DrawerSearchBarPosition
import com.liferlighdow.iteration.data.DrawerStyle
import com.liferlighdow.iteration.data.LiquidGlassComponent
import com.liferlighdow.iteration.utils.CjkStrokeHelper
import com.liferlighdow.iteration.viewmodel.MainViewModel
import com.liferlighdow.iteration.viewmodel.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun AppDrawerOverlay(
    isVisible: Boolean,
    onDismiss: () -> Unit,
    allApps: List<AppModel>,
    onAppClick: (AppModel, Offset) -> Unit,
    onAppLongClick: (AppModel) -> Unit = {},
    iconCornerRadius: Float = 0.25f,
    isLiquidGlassEnabled: Boolean = false,
    backdrop: PrismalBackdrop? = null,
    blurRadius: Float = 20f,
    refractionHeight: Float = 24f,
    refractionAmount: Float = 48f,
    chromaticAberration: Boolean = false,
    drawerBackgroundAlpha: Float = 0.78f,
    drawerVerticalSpacing: Float = 10f,
    drawerSearchBarPosition: DrawerSearchBarPosition = DrawerSearchBarPosition.TOP,
    drawerStyle: DrawerStyle = DrawerStyle.VERTICAL_SCROLL,
    userRows: Int = 6,
    iconSize: androidx.compose.ui.unit.Dp = 62.dp,
    viewModel: MainViewModel = viewModel()
) {
    var backProgress by remember { mutableFloatStateOf(0f) }
    PredictiveBackHandler(enabled = isVisible) { progressFlow ->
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

    var searchQuery by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val iconSignal by viewModel.iconUpdateSignal.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(isVisible) {
        if (!isVisible) {
            searchQuery = ""
            focusManager.clearFocus(force = true)
        }
    }

    val normalApps = remember(allApps) {
        allApps.filter { !it.isHidden && !it.isFrozen && !it.isPrivate }
            .sortedWith { app1, app2 ->
                val label1 = app1.label.trim()
                val label2 = app2.label.trim()
                if (label1.isEmpty() && label2.isEmpty()) return@sortedWith 0
                if (label1.isEmpty()) return@sortedWith -1
                if (label2.isEmpty()) return@sortedWith 1

                val char1 = label1.first()
                val char2 = label2.first()

                val isLatin1 = char1 in 'A'..'Z' || char1 in 'a'..'z'
                val isLatin2 = char2 in 'A'..'Z' || char2 in 'a'..'z'

                val isCjk1 = CjkStrokeHelper.isCjk(char1)
                val isCjk2 = CjkStrokeHelper.isCjk(char2)

                val group1 = when {
                    isLatin1 -> 1
                    isCjk1 -> 2
                    else -> 3
                }
                val group2 = when {
                    isLatin2 -> 1
                    isCjk2 -> 2
                    else -> 3
                }

                if (group1 != group2) {
                    group1.compareTo(group2)
                } else if (group1 == 2) {
                    val stroke1 = CjkStrokeHelper.getStrokeCount(char1)
                    val stroke2 = CjkStrokeHelper.getStrokeCount(char2)
                    if (stroke1 != stroke2) {
                        stroke1.compareTo(stroke2)
                    } else {
                        label1.compareTo(label2, ignoreCase = true)
                    }
                } else {
                    label1.compareTo(label2, ignoreCase = true)
                }
            }
    }

    val filteredApps = remember(normalApps, searchQuery) {
        if (searchQuery.isBlank()) {
            normalApps
        } else {
            val q = searchQuery.trim()
            normalApps.filter { app ->
                app.label.contains(q, ignoreCase = true) ||
                app.packageName.contains(q, ignoreCase = true)
            }
        }
    }

    // 計算橫向分頁模式的每頁數量（與桌面佈局行數連動）
    val configuration = LocalConfiguration.current
    val screenRatio = configuration.screenHeightDp.toFloat() / configuration.screenWidthDp.toFloat()
    val rowsToCheck = remember(userRows, screenRatio) {
        if (userRows == 0) {
            if (screenRatio < 1.8f) 5 else if (screenRatio >= 2.22f) 7 else 6
        } else if (userRows == -1) {
            6
        } else {
            userRows
        }
    }
    val itemsPerPage = (4 * rowsToCheck).coerceAtLeast(12)

    val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val baseOverlayColor = if (isDarkTheme) Color.Black else MaterialTheme.colorScheme.surface
    val overlayColor = baseOverlayColor.copy(alpha = drawerBackgroundAlpha.coerceIn(0f, 1f))

    AnimatedVisibility(
        visible = isVisible,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessLow)
        ) + fadeIn(animationSpec = tween(250)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ) + fadeOut(animationSpec = tween(200))
    ) {
        val interactionSource = remember { MutableInteractionSource() }
        var dragAccumulator by remember { mutableFloatStateOf(0f) }
        val lazyGridState = rememberLazyGridState()

        val context = androidx.compose.ui.platform.LocalContext.current
        val isTabletLandscape = com.liferlighdow.iteration.utils.isTabletDevice() &&
            com.liferlighdow.iteration.utils.isLandscapeOrientation()
        val usePhoneRoundedSheet = !isTabletLandscape && context.isDrawerRounded()

        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    if (backProgress > 0f) {
                        translationY = backProgress * size.height * 0.14f
                        val s = 1f - backProgress * 0.06f
                        scaleX = s
                        scaleY = s
                        alpha = (1f - backProgress * 0.35f).coerceIn(0f, 1f)
                    }
                }
                .background(
                    when {
                        isTabletLandscape -> Color.Black.copy(alpha = 0.20f)
                        usePhoneRoundedSheet -> Color.Black.copy(alpha = 0.15f)
                        else -> overlayColor
                    }
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = null
                ) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onDismiss()
                }
        ) {
            Column(
                modifier = when {
                    isTabletLandscape -> Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 20.dp)
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(overlayColor)
                    usePhoneRoundedSheet -> Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(top = 8.dp)
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                        .background(overlayColor)
                    else -> Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.statusBars)
                }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        // 防止點擊內部區塊關閉
                    }
            ) {
                // --- 1. 頂部小白條 (Drag Handle) 加大觸控熱區 ---
                var handleDragAccumulator by remember { mutableFloatStateOf(0f) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(36.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragEnd = {
                                    if (handleDragAccumulator > 60f) {
                                        onDismiss()
                                    }
                                    handleDragAccumulator = 0f
                                },
                                onDragCancel = { handleDragAccumulator = 0f },
                                onVerticalDrag = { change, dragAmount ->
                                    if (dragAmount > 0) {
                                        handleDragAccumulator += dragAmount
                                        change.consume()
                                    }
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    // 視覺細長條（跟隨主題顏色）
                    Box(
                        modifier = Modifier
                            .size(36.dp, 4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                    )
                }

                // --- 2. 搜尋列元件預備 ---
                val searchBarContent = @Composable {
                    val searchTextColor = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onSurface
                    val searchPlaceholderColor = (if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.6f)
                    val searchIconColor = if (isDarkTheme) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                    ) {
                        val searchBarModifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(26.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))

                        Row(
                            modifier = searchBarModifier.liquidGlass(
                                enabled = isLiquidGlassEnabled,
                                backdrop = backdrop,
                                component = LiquidGlassComponent.SEARCH,
                                cornerRadius = 26.dp,
                                blurRadius = blurRadius,
                                refractionHeight = refractionHeight,
                                refractionAmount = refractionAmount,
                                chromaticAberration = chromaticAberration
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Spacer(modifier = Modifier.width(16.dp))
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = searchIconColor
                            )
                            Spacer(modifier = Modifier.width(8.dp))

                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.search_apps_hint),
                                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                                        color = searchPlaceholderColor
                                    )
                                },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, color = searchTextColor),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }),
                                colors = TextFieldDefaults.colors(
                                    focusedContainerColor = Color.Transparent,
                                    unfocusedContainerColor = Color.Transparent,
                                    disabledContainerColor = Color.Transparent,
                                    focusedIndicatorColor = Color.Transparent,
                                    unfocusedIndicatorColor = Color.Transparent,
                                    disabledIndicatorColor = Color.Transparent,
                                    focusedTextColor = searchTextColor,
                                    unfocusedTextColor = searchTextColor
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.clear),
                                        tint = searchIconColor
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(16.dp))
                            }
                        }
                    }
                }

                if (drawerSearchBarPosition == DrawerSearchBarPosition.TOP) {
                    searchBarContent()
                }

                // --- 3. 內容區域 (雙風格：垂直捲動 vs 橫向分頁) ---
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (drawerStyle == DrawerStyle.VERTICAL_SCROLL) {
                        // --- 經典垂直捲動模式 ---
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyVerticalGrid(
                                columns = GridCells.Fixed(4),
                                state = lazyGridState,
                                contentPadding = PaddingValues(
                                    start = 16.dp,
                                    end = 24.dp, // 留空間給右側滑動條
                                    top = 8.dp,
                                    bottom = 24.dp
                                ),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(drawerVerticalSpacing.dp),
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectVerticalDragGestures(
                                            onDragEnd = {
                                                if (dragAccumulator > 120f) {
                                                    onDismiss()
                                                }
                                                dragAccumulator = 0f
                                            },
                                            onDragCancel = { dragAccumulator = 0f },
                                            onVerticalDrag = { change, dragAmount ->
                                                if (lazyGridState.firstVisibleItemIndex == 0 &&
                                                    lazyGridState.firstVisibleItemScrollOffset == 0 &&
                                                    dragAmount > 0
                                                ) {
                                                    dragAccumulator += dragAmount
                                                    change.consume()
                                                }
                                            }
                                        )
                                    }
                            ) {
                                items(filteredApps, key = { it.packageName }) { app ->
                                    Box(modifier = Modifier.animateItem()) {
                                        DrawerAppItem(
                                            app = app,
                                            iconSignal = iconSignal,
                                            iconSize = iconSize,
                                            iconCornerRadius = iconCornerRadius,
                                            viewModel = viewModel,
                                            onAppClick = { pos ->
                                                keyboardController?.hide()
                                                focusManager.clearFocus()
                                                onAppClick(app, pos)
                                                onDismiss()
                                            },
                                            onAppLongClick = { onAppLongClick(app) }
                                        )
                                    }
                                }
                            }

                            // --- 右側可拖曳滑動捲軸 (Launcher3 / Pixel FastScroller 風格) ---
                            val totalItems = filteredApps.size
                            val totalRows = (totalItems + 3) / 4

                            if (totalRows > 1) {
                                var isInteractingWithScrollbar by remember { mutableStateOf(false) }
                                var scrollbarTrackHeightPx by remember { mutableFloatStateOf(1f) }
                                var dragTouchYPx by remember { mutableFloatStateOf(0f) }
                                var activeTimer by remember { mutableLongStateOf(0L) }

                                LaunchedEffect(lazyGridState.isScrollInProgress, isInteractingWithScrollbar) {
                                    if (lazyGridState.isScrollInProgress || isInteractingWithScrollbar) {
                                        activeTimer = System.currentTimeMillis()
                                        delay(1800)
                                    }
                                }

                                val isScrollActive = lazyGridState.isScrollInProgress ||
                                        isInteractingWithScrollbar ||
                                        (System.currentTimeMillis() - activeTimer < 1800)

                                val scrollbarAlpha by animateFloatAsState(
                                    targetValue = if (isScrollActive) 1f else 0.35f,
                                    animationSpec = tween(400),
                                    label = "scrollbarAlpha"
                                )

                                val layoutInfo = lazyGridState.layoutInfo
                                val visibleItems = layoutInfo.visibleItemsInfo

                                val listScrollProgress = if (visibleItems.isEmpty() || totalItems <= visibleItems.size) {
                                    0f
                                } else {
                                    val lastItem = visibleItems.last()
                                    val firstItem = visibleItems.first()

                                    val isTrueBottom = (lastItem.index == totalItems - 1) &&
                                            (lastItem.offset.y + lastItem.size.height <= layoutInfo.viewportEndOffset + 12)
                                    val isTrueTop = (firstItem.index == 0) && (lazyGridState.firstVisibleItemScrollOffset == 0)

                                    when {
                                        isTrueBottom -> 1f
                                        isTrueTop -> 0f
                                        else -> {
                                            val maxScrollIndex = (totalItems - visibleItems.size).coerceAtLeast(1)
                                            val itemHeight = if (firstItem.size.height > 0) firstItem.size.height.toFloat() else 1f
                                            val fractionalIndex = lazyGridState.firstVisibleItemIndex.toFloat() +
                                                    (lazyGridState.firstVisibleItemScrollOffset.toFloat() / itemHeight)
                                            (fractionalIndex / maxScrollIndex.toFloat()).coerceIn(0f, 1f)
                                        }
                                    }
                                }

                                val density = LocalDensity.current
                                val thumbHeightDp = 48.dp
                                val thumbHeightPx = with(density) { thumbHeightDp.toPx() }
                                val maxOffsetPx = (scrollbarTrackHeightPx - thumbHeightPx).coerceAtLeast(1f)

                                var scrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
                                val updateScrollFromTouch = remember(totalItems, totalRows, maxOffsetPx) {
                                    { touchY: Float ->
                                        dragTouchYPx = touchY
                                        val clampedThumbY = (touchY - thumbHeightPx / 2f).coerceIn(0f, maxOffsetPx)
                                        val fraction = clampedThumbY / maxOffsetPx
                                        val targetRow = (fraction * (totalRows - 1)).toInt().coerceIn(0, totalRows - 1)
                                        val targetIndex = (targetRow * 4).coerceIn(0, (totalItems - 1).coerceAtLeast(0))

                                        if (lazyGridState.firstVisibleItemIndex / 4 != targetRow) {
                                            scrollJob?.cancel()
                                            scrollJob = scope.launch {
                                                lazyGridState.scrollToItem(targetIndex)
                                            }
                                        }
                                    }
                                }

                                val thumbWidth by animateDpAsState(
                                    targetValue = if (isInteractingWithScrollbar) 8.dp else 5.dp,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                                    label = "thumbWidth"
                                )

                                val currentApp = remember(isInteractingWithScrollbar, dragTouchYPx, maxOffsetPx, lazyGridState.firstVisibleItemIndex, filteredApps) {
                                    if (filteredApps.isEmpty()) null
                                    else if (isInteractingWithScrollbar) {
                                        val clampedThumbY = (dragTouchYPx - thumbHeightPx / 2f).coerceIn(0f, maxOffsetPx)
                                        val fraction = if (maxOffsetPx > 0) clampedThumbY / maxOffsetPx else 0f
                                        val dragIndex = (fraction * (filteredApps.size - 1)).toInt().coerceIn(0, filteredApps.size - 1)
                                        filteredApps.getOrNull(dragIndex)
                                    } else {
                                        filteredApps.getOrNull(lazyGridState.firstVisibleItemIndex)
                                    }
                                }
                                val indicatorText = remember(currentApp) {
                                    currentApp?.let { CjkStrokeHelper.getFastScrollIndicatorText(it.label) } ?: ""
                                }

                                // Launcher3 風格：拖曳時 Thumb 位置 100% 直連手指 Y，非拖曳時跟隨清單進度
                                val currentThumbY = if (isInteractingWithScrollbar) {
                                    (dragTouchYPx - thumbHeightPx / 2f).coerceIn(0f, maxOffsetPx)
                                } else {
                                    listScrollProgress * maxOffsetPx
                                }
                                val thumbOffsetYDp = with(density) { currentThumbY.toDp() }

                                // 右側加大觸控熱區容器 (36.dp 寬，視覺膠囊 5~8.dp 寬)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .fillMaxHeight()
                                        .width(36.dp)
                                        .padding(vertical = 12.dp)
                                        .onGloballyPositioned {
                                            scrollbarTrackHeightPx = it.size.height.toFloat().coerceAtLeast(1f)
                                        }
                                        .pointerInput(totalItems, totalRows) {
                                            detectDragGestures(
                                                onDragStart = { offset ->
                                                    isInteractingWithScrollbar = true
                                                    updateScrollFromTouch(offset.y)
                                                },
                                                onDragEnd = { isInteractingWithScrollbar = false },
                                                onDragCancel = { isInteractingWithScrollbar = false },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    isInteractingWithScrollbar = true
                                                    updateScrollFromTouch(change.position.y)
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    // 1. Launcher3 FastScroll 英文字母 / 中文筆畫數預覽氣泡
                                    androidx.compose.animation.AnimatedVisibility(
                                        visible = isInteractingWithScrollbar && indicatorText.isNotEmpty(),
                                        enter = fadeIn(tween(150)) + scaleIn(spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)),
                                        exit = fadeOut(tween(150)) + scaleOut(tween(150)),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .offset(x = (-46).dp, y = thumbOffsetYDp - 2.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            shadowElevation = 8.dp,
                                            modifier = Modifier.padding(end = 4.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = indicatorText,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                                                    textAlign = TextAlign.Center
                                                )
                                            }
                                        }
                                    }

                                    // 2. 視覺細長圓角膠囊（按壓變寬放大與主題色動畫）
                                    Box(
                                        modifier = Modifier
                                            .offset(y = thumbOffsetYDp)
                                            .size(thumbWidth, thumbHeightDp)
                                            .clip(CircleShape)
                                            .background(
                                                MaterialTheme.colorScheme.primary.copy(
                                                    alpha = if (isInteractingWithScrollbar) 1f else 0.85f * scrollbarAlpha
                                                )
                                            )
                                    )
                                }
                            }
                        }
                    } else {
                        // --- 橫向分頁模式 (OneUI 風格 4×N) ---
                        val pagedApps = remember(filteredApps, itemsPerPage) {
                            filteredApps.chunked(itemsPerPage)
                        }
                        val pageCount = pagedApps.size.coerceAtLeast(1)
                        val pagerState = rememberPagerState(pageCount = { pageCount })

                        Column(modifier = Modifier.fillMaxSize()) {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) { pageIndex ->
                                val appsForPage = pagedApps.getOrNull(pageIndex) ?: emptyList()
                                LazyVerticalGrid(
                                    columns = GridCells.Fixed(4),
                                    contentPadding = PaddingValues(
                                        start = 16.dp,
                                        end = 16.dp,
                                        top = 8.dp,
                                        bottom = 16.dp
                                    ),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(drawerVerticalSpacing.dp),
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    items(appsForPage, key = { it.packageName }) { app ->
                                        Box(modifier = Modifier.animateItem()) {
                                            DrawerAppItem(
                                                app = app,
                                                iconSignal = iconSignal,
                                                iconSize = iconSize,
                                                iconCornerRadius = iconCornerRadius,
                                                viewModel = viewModel,
                                                onAppClick = { pos ->
                                                    keyboardController?.hide()
                                                    focusManager.clearFocus()
                                                    onAppClick(app, pos)
                                                    onDismiss()
                                                },
                                                onAppLongClick = { onAppLongClick(app) }
                                            )
                                        }
                                    }
                                }
                            }

                            // 底部頁面小圓點指示器
                            if (pageCount > 1) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 8.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    repeat(pageCount) { index ->
                                        val isSelected = pagerState.currentPage == index
                                        val dotColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                        Box(
                                            modifier = Modifier
                                                .padding(horizontal = 4.dp)
                                                .size(if (isSelected) 8.dp else 6.dp)
                                                .clip(CircleShape)
                                                .background(dotColor)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (drawerSearchBarPosition == DrawerSearchBarPosition.BOTTOM) {
                    searchBarContent()
                    Spacer(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppItem(
    app: AppModel,
    iconSignal: Long,
    iconSize: androidx.compose.ui.unit.Dp = 62.dp,
    iconCornerRadius: Float,
    viewModel: MainViewModel,
    onAppClick: (Offset) -> Unit,
    onAppLongClick: () -> Unit
) {
    val mContext = androidx.compose.ui.platform.LocalContext.current
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    var showMenu by remember { mutableStateOf(false) }
    var itemPosition by remember { mutableStateOf(Offset.Zero) }

    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember { mutableStateOf(app.label) }

    val menuOptions by viewModel.homeMenuOptions.collectAsState()

    val shortcuts = remember(showMenu) {
        if (showMenu && menuOptions.contains("shortcuts") && android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.N_MR1) {
            viewModel.getAppShortcuts(app.packageName, app.userId)
        } else emptyList()
    }

    val appIcon = remember(app.uniqueId, iconSignal) {
        viewModel.getIcon(app.uniqueId)
    }

    val currentShape = com.liferlighdow.iteration.ui.components.getAppIconShape(iconCornerRadius, iconSize)

    Box(modifier = Modifier.onGloballyPositioned { itemPosition = it.positionInRoot() }) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .pointerInput(app.uniqueId) {
                    detectTapGestures(
                        onPress = {
                            viewModel.setPressedItemId(app.uniqueId)
                            try { awaitRelease() } finally { viewModel.setPressedItemId(null) }
                        },
                        onTap = { onAppClick(itemPosition) },
                        onLongPress = {
                            haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                            viewModel.setActiveContextMenuId(app.uniqueId)
                            showMenu = true
                            onAppLongClick()
                        }
                    )
                }
                .padding(vertical = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(iconSize)
                    .clip(currentShape),
                contentAlignment = Alignment.Center
            ) {
                if (appIcon != null) {
                    Image(
                        bitmap = appIcon,
                        contentDescription = app.label,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = app.label.take(1),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val isDarkTheme = MaterialTheme.colorScheme.surface.luminance() < 0.5f
            val textColor = if (isDarkTheme) Color.White else MaterialTheme.colorScheme.onSurface

            Text(
                text = app.label,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.sp),
                color = textColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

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
            if (menuOptions.contains("freeze") && (actionMode == com.liferlighdow.iteration.utils.ActionMode.SHIZUKU || actionMode == com.liferlighdow.iteration.utils.ActionMode.ROOT)) {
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
                onClick = {
                    val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                        data = android.net.Uri.parse("package:${app.packageName}")
                        flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    mContext.startActivity(intent)
                    dismissMenu()
                }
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
                        try {
                            val intent = android.content.Intent(android.content.Intent.ACTION_DELETE).apply {
                                data = android.net.Uri.fromParts("package", app.packageName, null)
                                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            mContext.startActivity(intent)
                        } catch (e: Exception) {
                            android.util.Log.e("Iteration", "Uninstall failed", e)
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
}
