package com.liferlighdow.iteration.ui.settings

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.*
import com.liferlighdow.iteration.viewmodel.*
import com.liferlighdow.iteration.ui.showNativeUninstallDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PwaMakerScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current

    var label by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }
    var bgColor by remember { mutableIntStateOf(0xFF2196F3.toInt()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pwa_maker_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text(stringResource(R.string.pwa_maker_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            item {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(stringResource(R.string.pwa_label_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }

            item {
                OutlinedTextField(
                    value = url,
                    onValueChange = { url = it },
                    label = { Text(stringResource(R.string.pwa_url_hint)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text(stringResource(R.string.pwa_url_placeholder)) }
                )
            }

            item {
                Text(stringResource(R.string.background_color), style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(8.dp))
                ColorPicker(
                    initialColor = bgColor,
                    onColorChanged = { bgColor = it }
                )
            }

            item {
                val useVNavi by viewModel.useVNaviForPwa.collectAsState()
                SettingSwitchItem(
                    title = stringResource(R.string.vnavi_use_vnavi_headline),
                    supportingText = stringResource(R.string.vnavi_use_vnavi_supporting),
                    icon = Icons.Default.Web,
                    checked = useVNavi,
                    onCheckedChange = {
                        val next = it
                        viewModel.setUseVNaviForPwa(next)
                        if (next) {
                            val vNaviPackage = "com.liferlighdow.vnavi"
                            try {
                                context.packageManager.getPackageInfo(vNaviPackage, 0)
                            } catch (e: Exception) {
                                viewModel._showVNaviInstallDialog.value = true
                            }
                        }
                    }
                )
            }

            item {
                Button(
                    onClick = {
                        if (label.isNotBlank() && url.isNotBlank()) {
                            viewModel.createPWA(label, url, bgColor)
                            Toast.makeText(context, context.getString(R.string.pwa_created), Toast.LENGTH_SHORT).show()
                            onBack()
                        } else {
                            Toast.makeText(context, context.getString(R.string.pwa_invalid_input), Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.create))
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PwaManageScreen(onBack: () -> Unit, onNavigateToPwaMaker: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val pwaApps by viewModel.pwaApps.collectAsState()
    var editingApp by remember { mutableStateOf<AppModel?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.pwa_manage_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Text(
                    stringResource(R.string.vnavi_pwa_engine),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 32.dp, top = 16.dp, bottom = 8.dp)
                )
            }
            item {
                val useVNavi by viewModel.useVNaviForPwa.collectAsState()
                SettingsGroup {
                    SettingSwitchItem(
                        title = stringResource(R.string.vnavi_use_vnavi_headline),
                        supportingText = stringResource(R.string.vnavi_use_vnavi_supporting),
                        icon = Icons.Default.Web,
                        checked = useVNavi,
                        onCheckedChange = {
                            val next = it
                            viewModel.setUseVNaviForPwa(next)
                            if (next) {
                                val vNaviPackage = "com.liferlighdow.vnavi"
                                try {
                                    context.packageManager.getPackageInfo(vNaviPackage, 0)
                                } catch (e: Exception) {
                                    viewModel._showVNaviInstallDialog.value = true
                                }
                            }
                        }
                    )
                }
            }

            item {
                Text(
                    stringResource(R.string.pwa_maker_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 32.dp, top = 16.dp, bottom = 8.dp)
                )
            }
            item {
                SettingsGroup {
                    SettingsItem(
                        headline = stringResource(R.string.pwa_maker_title),
                        supporting = stringResource(R.string.pwa_maker_desc),
                        icon = Icons.Default.Add,
                        iconColor = MaterialTheme.colorScheme.primary,
                        onClick = onNavigateToPwaMaker
                    )
                }
            }

            item {
                Text(
                    stringResource(R.string.pwa_manage_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 32.dp, top = 16.dp, bottom = 8.dp)
                )
            }

            if (pwaApps.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.pwa_list_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                item {
                    SettingsGroup {
                        pwaApps.forEachIndexed { index, app ->
                            SettingsItem(
                                headline = app.label,
                                supporting = app.shortcutId,
                                icon = Icons.Default.Public,
                                iconColor = Color(app.pwaBgColor),
                                onClick = { editingApp = app }
                            )
                            if (index < pwaApps.size - 1) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (editingApp != null) {
        EditPwaDialog(
            app = editingApp!!,
            onDismiss = { editingApp = null },
            onSave = { label, url, color ->
                viewModel.updatePWA(editingApp!!.uniqueId, label, url, color)
                editingApp = null
            },
            onDelete = {
                showNativeUninstallDialog(context, editingApp!!.label) {
                    viewModel.deletePWA(editingApp!!)
                }
                editingApp = null
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPwaDialog(
    app: AppModel,
    onDismiss: () -> Unit,
    onSave: (String, String, Int) -> Unit,
    onDelete: () -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    var label by remember { mutableStateOf(app.label) }
    var url by remember { mutableStateOf(app.shortcutId ?: "") }
    var bgColor by remember { mutableIntStateOf(app.pwaBgColor) }

    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        pickedImageUri = uri
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.edit_pwa)) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = label,
                        onValueChange = { label = it },
                        label = { Text(stringResource(R.string.pwa_label_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    OutlinedTextField(
                        value = url,
                        onValueChange = { url = it },
                        label = { Text(stringResource(R.string.pwa_url_hint)) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().clickable { launcher.launch("image/*") }
                    ) {
                        Text(stringResource(R.string.settings_change_icon), style = MaterialTheme.typography.titleSmall)
                        Spacer(modifier = Modifier.weight(1f))
                        val appIcon = viewModel.getIcon(app.uniqueId)
                        if (appIcon != null) {
                            Image(
                                bitmap = appIcon,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp).clip(RoundedCornerShape(4.dp))
                            )
                        } else {
                            Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                item {
                    Text(stringResource(R.string.background_color), style = MaterialTheme.typography.titleSmall)
                    ColorPicker(initialColor = bgColor, onColorChanged = { bgColor = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(label, url, bgColor) }) {
                Text(stringResource(R.string.save_changes))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { showDeleteConfirm = true },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Text(stringResource(R.string.delete))
            }
        }
    )

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text(stringResource(R.string.delete)) },
            text = { Text(stringResource(R.string.pwa_delete_confirm_msg)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (pickedImageUri != null) {
        IconCropperDialog(
            uri = pickedImageUri!!,
            onDismiss = { pickedImageUri = null },
            onConfirm = { croppedBitmap ->
                viewModel.setCustomIcon(app.uniqueId, croppedBitmap)
                pickedImageUri = null
            }
        )
    }
}
