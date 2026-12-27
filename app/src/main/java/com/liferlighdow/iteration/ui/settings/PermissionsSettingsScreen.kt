package com.liferlighdow.iteration.ui.settings

import android.content.ComponentName
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.service.IterationAccessibilityService
import com.liferlighdow.iteration.utils.ActionMode
import com.liferlighdow.iteration.viewmodel.*
import rikka.shizuku.Shizuku

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PermissionsSettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val isNetworkEnabled by viewModel.isNetworkAccessEnabled.collectAsState()
    val isSystemNetworkEnabled by viewModel.isSystemNetworkEnabled.collectAsState()
    val actionMode by viewModel.actionMode.collectAsState()

    // 聯絡人權限狀態
    var hasContactsPermission by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.READ_CONTACTS
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    // 日曆權限狀態
    var hasCalendarPermission by remember {
        mutableStateOf(
            androidx.core.content.ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.READ_CALENDAR
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
        )
    }

    var hasAllFilesPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.os.Environment.isExternalStorageManager()
            } else {
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
        )
    }

    var hasMediaPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_MEDIA_IMAGES
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED &&
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_MEDIA_VIDEO
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            } else {
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_EXTERNAL_STORAGE
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            }
        )
    }

    // 通知權限狀態
    var isNotificationEnabled by remember {
        mutableStateOf(
            NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        )
    }

    // 無障礙服務狀態
    val isAccessibilityEnabled = {
        val expectedComponentName = ComponentName(context, IterationAccessibilityService::class.java).flattenToString()
        val enabledServices = Settings.Secure.getString(context.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
        enabledServices?.contains(expectedComponentName) == true
    }
    var isServiceActive by remember { mutableStateOf(isAccessibilityEnabled()) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasContactsPermission = isGranted
    }

    val calendarLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCalendarPermission = isGranted
    }

    val mediaLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        hasMediaPermission = result.values.all { it }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_permissions)) },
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

            // --- 網路權限 ---
            item {
                Text(
                    stringResource(R.string.network_access_usage),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, bottom = 8.dp)
                )
                SettingsGroup {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.network_access_usage)) },
                        supportingContent = {
                            Text(if (isSystemNetworkEnabled) stringResource(R.string.network_connected) else stringResource(R.string.network_restricted))
                        },
                        leadingContent = { Icon(Icons.Default.Language, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable {
                            try {
                                val intent = Intent("android.settings.APP_DATA_USAGE")
                                intent.putExtra("package", context.packageName)
                                intent.putExtra("uid", context.applicationInfo.uid)
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            }
                        }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.Security,
                        title = stringResource(R.string.internal_network_toggle),
                        supportingText = stringResource(R.string.internal_network_desc),
                        checked = isNetworkEnabled,
                        onCheckedChange = { viewModel.setNetworkAccessEnabled(it) }
                    )
                }
            }

            // --- 基礎權限 ---
            item {
                Text(
                    stringResource(R.string.basic_permissions),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                )
                SettingsGroup {
                    SettingSwitchItem(
                        icon = Icons.Default.Contacts,
                        title = stringResource(R.string.permission_contacts),
                        supportingText = stringResource(R.string.permission_contacts_desc),
                        checked = hasContactsPermission,
                        onCheckedChange = {
                            if (!hasContactsPermission) {
                                launcher.launch(android.Manifest.permission.READ_CONTACTS)
                            }
                        }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.Event,
                        title = stringResource(R.string.permission_calendar),
                        supportingText = stringResource(R.string.permission_calendar_desc),
                        checked = hasCalendarPermission,
                        onCheckedChange = {
                            if (!hasCalendarPermission) {
                                calendarLauncher.launch(android.Manifest.permission.READ_CALENDAR)
                            }
                        }
                    )
                }
            }

            // --- 進階權限 ---
            item {
                Text(
                    stringResource(R.string.advanced_permissions),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                )
                SettingsGroup {
                    SettingSwitchItem(
                        icon = Icons.Default.Folder,
                        title = stringResource(R.string.permission_files_manage),
                        supportingText = stringResource(R.string.permission_files_manage_desc),
                        checked = hasAllFilesPermission,
                        onCheckedChange = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION).apply {
                                    data = Uri.fromParts("package", context.packageName, null)
                                }
                                context.startActivity(intent)
                            } else {
                                launcher.launch(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
                            }
                        }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.Image,
                        title = stringResource(R.string.permission_media_photos_videos),
                        supportingText = stringResource(R.string.permission_media_photos_videos_desc),
                        checked = hasMediaPermission,
                        onCheckedChange = {
                            if (!hasMediaPermission) {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    mediaLauncher.launch(
                                        arrayOf(
                                            android.Manifest.permission.READ_MEDIA_IMAGES,
                                            android.Manifest.permission.READ_MEDIA_VIDEO
                                        )
                                    )
                                } else {
                                    mediaLauncher.launch(
                                        arrayOf(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                                    )
                                }
                            }
                        }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.Notifications,
                        title = stringResource(R.string.permission_notifications),
                        supportingText = stringResource(R.string.permission_notifications_desc),
                        checked = isNotificationEnabled,
                        onCheckedChange = {
                            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
                        }
                    )
                    if (actionMode == ActionMode.ACCESSIBILITY) {
                        SettingSwitchItem(
                            icon = Icons.Default.Accessibility,
                            title = stringResource(R.string.permission_accessibility),
                            supportingText = stringResource(R.string.permission_accessibility_desc),
                            checked = isServiceActive,
                            onCheckedChange = {
                                context.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                            }
                        )
                    }

                    var expanded by remember { mutableStateOf(false) }
                    val options = remember(context) {
                        buildList {
                            add(ActionMode.ACCESSIBILITY to context.getString(R.string.action_mode_accessibility))
                            if (android.os.Build.VERSION.SDK_INT >= 24) {
                                add(ActionMode.SHIZUKU to context.getString(R.string.action_mode_shizuku))
                            }
                            if (android.os.Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                add(ActionMode.DHIZUKU to context.getString(R.string.action_mode_dhizuku))
                            }
                            add(ActionMode.ROOT to context.getString(R.string.action_mode_root))
                        }
                    }
                    val currentLabel = options.find { it.first == actionMode }?.second ?: stringResource(R.string.action_mode_accessibility)

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_action_mode)) },
                        supportingContent = {
                            Column {
                                Text(stringResource(R.string.action_mode_desc))
                                Text(
                                    stringResource(R.string.current_mode_label, currentLabel),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        },
                        leadingContent = { Icon(Icons.Default.Build, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = {
                            Box {
                                TextButton(onClick = { expanded = true }) {
                                    Text(stringResource(R.string.switch_button))
                                    Icon(Icons.Default.ArrowDropDown, null)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    options.forEach { (mode, label) ->
                                        DropdownMenuItem(
                                            text = {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    RadioButton(selected = (mode == actionMode), onClick = null)
                                                    Spacer(Modifier.width(8.dp))
                                                    Text(label)
                                                }
                                            },
                                            onClick = {
                                                when (mode) {
                                                    ActionMode.ROOT -> {
                                                        viewModel.requestRootAccess { success ->
                                                            if (success) {
                                                                viewModel.setActionMode(mode)
                                                                Toast.makeText(context, context.getString(R.string.root_permission_granted), Toast.LENGTH_SHORT).show()
                                                            } else {
                                                                Toast.makeText(context, context.getString(R.string.root_permission_failed), Toast.LENGTH_LONG).show()
                                                            }
                                                        }
                                                    }
                                                    ActionMode.SHIZUKU -> {
                                                        if (Shizuku.pingBinder()) {
                                                            if (viewModel.checkShizukuPermission()) {
                                                                viewModel.setActionMode(mode)
                                                            } else {
                                                                Toast.makeText(context, context.getString(R.string.shizuku_permission_request), Toast.LENGTH_SHORT).show()
                                                                Shizuku.requestPermission(0)
                                                            }
                                                        } else {
                                                            Toast.makeText(context, context.getString(R.string.shizuku_not_running), Toast.LENGTH_LONG).show()
                                                        }
                                                    }
                                                    ActionMode.DHIZUKU -> {
                                                        try {
                                                            if (com.rosan.dhizuku.api.Dhizuku.isPermissionGranted()) {
                                                                viewModel.setActionMode(mode)
                                                            } else {
                                                                com.rosan.dhizuku.api.Dhizuku.requestPermission(object : com.rosan.dhizuku.api.DhizukuRequestPermissionListener() {
                                                                    override fun onRequestPermission(grantResult: Int) {
                                                                        if (grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                                                            viewModel.setActionMode(ActionMode.DHIZUKU)
                                                                        }
                                                                    }
                                                                })
                                                            }
                                                        } catch (e: Exception) {
                                                            Toast.makeText(context, context.getString(R.string.toast_dhizuku_error, e.message), Toast.LENGTH_LONG).show()
                                                        }
                                                    }
                                                    else -> {
                                                        viewModel.setActionMode(mode)
                                                    }
                                                }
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
                }
            }

            // --- 隱私說明 ---
            item {
                Text(
                    stringResource(R.string.privacy_note),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
                )
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            stringResource(R.string.privacy_note_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }

    // 生命週期監聽，用於從系統設定回來後更新狀態
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val shizukuListener = Shizuku.OnRequestPermissionResultListener { _, grantResult ->
            if (grantResult == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                viewModel.setActionMode(ActionMode.SHIZUKU)
                Toast.makeText(context, context.getString(R.string.toast_shizuku_permission_granted), Toast.LENGTH_SHORT).show()
            }
        }

        try {
            Shizuku.addRequestPermissionResultListener(shizukuListener)
        } catch (e: Exception) {}

        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                hasContactsPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_CONTACTS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                hasCalendarPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                    context, android.Manifest.permission.READ_CALENDAR
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                hasAllFilesPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    android.os.Environment.isExternalStorageManager()
                } else {
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                }
                hasMediaPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context, android.Manifest.permission.READ_MEDIA_IMAGES
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED &&
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context, android.Manifest.permission.READ_MEDIA_VIDEO
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                } else {
                    androidx.core.content.ContextCompat.checkSelfPermission(
                        context, android.Manifest.permission.READ_EXTERNAL_STORAGE
                    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
                }
                isNotificationEnabled = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
                isServiceActive = isAccessibilityEnabled()
                viewModel.checkSystemNetworkStatus()
                viewModel.loadContacts()
                viewModel.loadCalendarEvents()
                viewModel.loadFiles()
                viewModel.ensureIterationDirectoryExists()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            try {
                Shizuku.removeRequestPermissionResultListener(shizukuListener)
            } catch (e: Exception) {}
        }
    }
}
