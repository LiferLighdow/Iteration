package com.liferlighdow.iteration.ui.settings

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppCollectionMode
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.ui.AppPickerDialog
import com.liferlighdow.iteration.utils.GestureAction
import com.liferlighdow.iteration.viewmodel.*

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
