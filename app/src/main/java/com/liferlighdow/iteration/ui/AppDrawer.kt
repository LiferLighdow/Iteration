package com.liferlighdow.iteration.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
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
import com.kyant.backdrop.Backdrop
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.data.DrawerSearchBarPosition
import com.liferlighdow.iteration.data.DrawerStyle
import com.liferlighdow.iteration.data.LiquidGlassComponent
import com.liferlighdow.iteration.viewmodel.MainViewModel
import com.liferlighdow.iteration.viewmodel.getIcon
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
    backdrop: Backdrop? = null,
    blurRadius: Float = 20f,
    refractionHeight: Float = 24f,
    refractionAmount: Float = 48f,
    chromaticAberration: Boolean = false,
    drawerBackgroundAlpha: Float = 0.78f,
    drawerVerticalSpacing: Float = 16f,
    drawerSearchBarPosition: DrawerSearchBarPosition = DrawerSearchBarPosition.TOP,
    drawerStyle: DrawerStyle = DrawerStyle.VERTICAL_SCROLL,
    userRows: Int = 6,
    viewModel: MainViewModel = viewModel()
) {
    BackHandler(enabled = isVisible) {
        onDismiss()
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

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(overlayColor)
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
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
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
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 6.dp)
                    ) {
                        val searchBarModifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(25.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))

                        Row(
                            modifier = searchBarModifier.liquidGlass(
                                enabled = isLiquidGlassEnabled,
                                backdrop = backdrop,
                                component = LiquidGlassComponent.SEARCH,
                                cornerRadius = 25.dp,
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
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))

                            TextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        text = stringResource(R.string.search_apps_hint),
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                    )
                                },
                                singleLine = true,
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
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(R.string.clear),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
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
                                    DrawerAppItem(
                                        app = app,
                                        iconSignal = iconSignal,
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

                            // --- 右側可拖曳滑動捲軸 (Vertical Scrollbar Thumb) ---
                            val totalItems = filteredApps.size
                            val totalRows = (totalItems + 3) / 4

                            if (totalRows > 1) {
                                var isInteractingWithScrollbar by remember { mutableStateOf(false) }
                                var scrollbarTrackHeightPx by remember { mutableFloatStateOf(1f) }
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

                                val scrollProgress = if (visibleItems.isEmpty() || totalItems <= visibleItems.size) {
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

                                var scrollJob by remember { mutableStateOf<kotlinx.coroutines.Job?>(null) }
                                val updateScrollToTouch = remember(totalItems, totalRows) {
                                    { touchY: Float ->
                                        val trackHeight = scrollbarTrackHeightPx.coerceAtLeast(1f)
                                        val fraction = (touchY / trackHeight).coerceIn(0f, 1f)
                                        val targetRow = (fraction * (totalRows - 1)).toInt().coerceIn(0, (totalRows - 1).coerceAtLeast(0))
                                        val targetIndex = (targetRow * 4).coerceIn(0, (totalItems - 1).coerceAtLeast(0))

                                        if (lazyGridState.firstVisibleItemIndex / 4 != targetRow) {
                                            scrollJob?.cancel()
                                            scrollJob = scope.launch {
                                                lazyGridState.scrollToItem(targetIndex)
                                            }
                                        }
                                    }
                                }

                                // 右側加大觸控熱區容器 (36.dp 寬，視覺膠囊 5.dp 寬)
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
                                                    updateScrollToTouch(offset.y)
                                                },
                                                onDragEnd = { isInteractingWithScrollbar = false },
                                                onDragCancel = { isInteractingWithScrollbar = false },
                                                onDrag = { change, _ ->
                                                    change.consume()
                                                    isInteractingWithScrollbar = true
                                                    updateScrollToTouch(change.position.y)
                                                }
                                            )
                                        },
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    val thumbHeightDp = 48.dp
                                    val density = LocalDensity.current
                                    val thumbHeightPx = with(density) { thumbHeightDp.toPx() }
                                    val maxOffsetPx = (scrollbarTrackHeightPx - thumbHeightPx).coerceAtLeast(0f)
                                    val thumbOffsetYDp = with(density) { (scrollProgress * maxOffsetPx).toDp() }

                                    // 視覺細長圓角膠囊（跟隨主題顏色與淡出動畫）
                                    Box(
                                        modifier = Modifier
                                            .offset(y = thumbOffsetYDp)
                                            .size(5.dp, thumbHeightDp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.85f * scrollbarAlpha))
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
                                        DrawerAppItem(
                                            app = app,
                                            iconSignal = iconSignal,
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
    iconCornerRadius: Float,
    viewModel: MainViewModel,
    onAppClick: (Offset) -> Unit,
    onAppLongClick: () -> Unit
) {
    val appIcon = remember(app.uniqueId, iconSignal) {
        viewModel.getIcon(app.uniqueId)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = { onAppClick(Offset.Zero) },
                onLongClick = onAppLongClick
            )
            .padding(vertical = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(54.dp * iconCornerRadius)),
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
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
    }
}
