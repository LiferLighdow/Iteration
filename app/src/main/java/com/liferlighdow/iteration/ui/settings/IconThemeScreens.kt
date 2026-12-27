package com.liferlighdow.iteration.ui.settings

import android.os.Build
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.AppModel
import com.liferlighdow.iteration.utils.IconPackInfo
import com.liferlighdow.iteration.utils.IconProcessor
import com.liferlighdow.iteration.utils.IconStyle
import com.liferlighdow.iteration.viewmodel.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconThemeScreen(onBack: () -> Unit, onNavigateToChangeIcon: () -> Unit) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val isLegacyIconUniformEnabled by viewModel.isLegacyIconUniformEnabled.collectAsState()
    val currentStyle by viewModel.iconStyle.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val currentIconPack by viewModel.iconPackPackage.collectAsState()
    val isDynamicCalendarEnabled by viewModel.isDynamicCalendarEnabled.collectAsState()
    val isDynamicClockEnabled by viewModel.isDynamicClockEnabled.collectAsState()

    val isSystemMonochrome = currentIconPack == "system_monochrome"

    var showIconPackPicker by remember { mutableStateOf(false) }
    var showStyleInfoDialog by remember { mutableStateOf(false) }
    var showClearCacheDialog by remember { mutableStateOf(false) }

    val styles = listOf(
        IconStyle.STANDARD to stringResource(R.string.style_standard),
        IconStyle.THEMED to stringResource(R.string.themed_icons_m3_title),
        IconStyle.BLACK to stringResource(R.string.style_black),
        IconStyle.WHITE to stringResource(R.string.style_white),
        IconStyle.GLASS to stringResource(R.string.style_glass),
        IconStyle.CUSTOM to stringResource(R.string.style_custom)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.icon_theme_title)) },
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

            // --- Customization ---
            item {
                SettingsSection(title = stringResource(R.string.customization)) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.settings_change_icon)) },
                        supportingContent = { Text(stringResource(R.string.settings_change_icon_desc)) },
                        leadingContent = { Icon(Icons.Default.Edit, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { onNavigateToChangeIcon() }
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            val previewIcons = listOf(Icons.Default.Call, Icons.AutoMirrored.Filled.Chat, Icons.Default.CameraAlt, Icons.Default.Settings)
                            previewIcons.forEach { icon ->
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(56.dp * iconCornerRadius))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                        .border(
                                            0.5.dp,
                                            MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                                            RoundedCornerShape(56.dp * iconCornerRadius)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                            }
                        }
                    }

                    SettingSliderItem(
                        label = stringResource(R.string.change_icon_shape) + ": ${(iconCornerRadius * 100).toInt()}%",
                        value = iconCornerRadius * 100f,
                        defaultValue = 25f,
                        onValueChange = { viewModel.setIconCornerRadius(it / 100f) },
                        valueRange = 0f..50f,
                        steps = 0,
                        onIncrement = { viewModel.setIconCornerRadius((iconCornerRadius + 0.01f).coerceAtMost(0.5f)) },
                        onDecrement = { viewModel.setIconCornerRadius((iconCornerRadius - 0.01f).coerceAtLeast(0f)) }
                    )
                }
            }

            // --- Icon Pack ---
            item {
                SettingsSection(title = stringResource(R.string.icon_pack)) {
                    val iconPacks by produceState<List<IconPackInfo>>(initialValue = emptyList()) {
                        value = withContext(Dispatchers.IO) {
                            viewModel.getInstalledIconPacks()
                        }
                    }

                    val defaultPackLabel = stringResource(R.string.shape_default)
                    val monochromeLabel = stringResource(R.string.icon_pack_system_monochrome)
                    val unknownLabel = stringResource(R.string.unknown)
                    val currentPackName = remember(currentIconPack, iconPacks) {
                        when (currentIconPack) {
                            "" -> defaultPackLabel
                            "system_monochrome" -> monochromeLabel
                            else -> iconPacks.find { it.packageName == currentIconPack }?.label ?: unknownLabel
                        }
                    }

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.current_pack)) },
                        supportingContent = { Text(currentPackName) },
                        leadingContent = { Icon(Icons.Default.Apps, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showIconPackPicker = true }
                    )

                    SettingSwitchItem(
                        icon = Icons.Default.CropSquare,
                        title = stringResource(R.string.legacy_icon_uniform_title),
                        supportingText = stringResource(R.string.legacy_icon_uniform_desc),
                        checked = isLegacyIconUniformEnabled,
                        onCheckedChange = { viewModel.setLegacyIconUniformEnabled(it) }
                    )

                    if (currentIconPack.isNotEmpty() && isSystemMonochrome && Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                        Text(
                            text = stringResource(R.string.icon_pack_disabled_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // --- Iteration Style ---
            item {
                SettingsSection(title = stringResource(R.string.iteration_style)) {
                    val excludedApps by viewModel.excludedThemedPackages.collectAsState()
                    var showExclusionPicker by remember { mutableStateOf(false) }

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.iteration_style)) },
                        supportingContent = { Text(stringResource(R.string.iteration_style_summary)) },
                        leadingContent = { Icon(Icons.Default.Style, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = {
                            IconButton(onClick = { showStyleInfoDialog = true }) {
                                Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                            }
                        },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                    )

                    ListItem(
                        headlineContent = { Text(stringResource(R.string.custom_exclusions)) },
                        supportingContent = { Text(stringResource(R.string.custom_exclusions_desc, excludedApps.size)) },
                        leadingContent = { Icon(Icons.Default.Settings, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showExclusionPicker = true }
                    )

                    if (showExclusionPicker) {
                        val allApps by viewModel.allApps.collectAsState()
                        MultiAppExclusionPickerDialog(
                            allApps = allApps,
                            excludedPackages = excludedApps,
                            viewModel = viewModel,
                            onDismiss = { showExclusionPicker = false },
                            onToggle = { pkg -> viewModel.toggleExcludedThemedApp(pkg) }
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    styles.forEach { (style, label) ->
                        var showCustomPicker by remember { mutableStateOf(false) }

                        ListItem(
                            headlineContent = { Text(label) },
                            trailingContent = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (style == IconStyle.CUSTOM && currentStyle == IconStyle.CUSTOM) {
                                        IconButton(onClick = { showCustomPicker = true }) {
                                            Icon(Icons.Default.ColorLens, null, tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                    RadioButton(
                                        selected = currentStyle == style,
                                        onClick = { viewModel.setIconStyle(style) }
                                    )
                                }
                            },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable {
                                viewModel.setIconStyle(style)
                                if (style == IconStyle.CUSTOM) showCustomPicker = true
                            }
                        )

                        if (showCustomPicker) {
                            CustomIconStylePickerDialog(
                                viewModel = viewModel,
                                onDismiss = { showCustomPicker = false }
                            )
                        }
                    }
                }
            }

            // --- Dynamic Icons ---
            item {
                SettingsSection(title = stringResource(R.string.dynamic_icons)) {
                    SettingSwitchItem(
                        icon = Icons.Default.CalendarToday,
                        title = stringResource(R.string.dynamic_calendar),
                        supportingText = stringResource(R.string.dynamic_calendar_desc),
                        checked = isDynamicCalendarEnabled,
                        onCheckedChange = { viewModel.setDynamicCalendarEnabled(it) }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.Schedule,
                        title = stringResource(R.string.dynamic_clock),
                        supportingText = stringResource(R.string.dynamic_clock_desc),
                        checked = isDynamicClockEnabled,
                        onCheckedChange = { viewModel.setDynamicClockEnabled(it) }
                    )
                }
            }

            // --- Maintenance ---
            item {
                SettingsSection(title = stringResource(R.string.maintenance)) {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.clear_icon_cache_title)) },
                        supportingContent = { Text(stringResource(R.string.clear_icon_cache_desc)) },
                        leadingContent = { Icon(Icons.Default.Refresh, null, tint = MaterialTheme.colorScheme.primary) },
                        trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                        modifier = Modifier.clickable { showClearCacheDialog = true }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }
        }
    }

    if (showClearCacheDialog) {
        AlertDialog(
            onDismissRequest = { showClearCacheDialog = false },
            title = { Text(stringResource(R.string.clear_icon_cache_confirm_title)) },
            text = { Text(stringResource(R.string.clear_icon_cache_confirm_msg)) },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.clearIconCache()
                        showClearCacheDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.clear))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearCacheDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showStyleInfoDialog) {
        AlertDialog(
            onDismissRequest = { showStyleInfoDialog = false },
            icon = { Icon(Icons.Default.Info, contentDescription = null) },
            title = { Text(stringResource(R.string.style_compatibility_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sdk = Build.VERSION.SDK_INT
                    Text(stringResource(R.string.android_version_precision), style = MaterialTheme.typography.bodyMedium)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                    CompatibilityRow(stringResource(R.string.android_13_plus), stringResource(R.string.precision_perfect), stringResource(R.string.precision_perfect_desc), sdk >= 33)
                    CompatibilityRow(stringResource(R.string.android_12), stringResource(R.string.precision_high), stringResource(R.string.precision_high_desc), sdk == 31 || sdk == 32)
                    CompatibilityRow(stringResource(R.string.android_8_11), stringResource(R.string.precision_good), stringResource(R.string.precision_good_desc), sdk in 26..30)
                    CompatibilityRow(stringResource(R.string.android_6_7), stringResource(R.string.precision_basic), stringResource(R.string.precision_basic_desc), sdk in 23..25)

                    Text(stringResource(R.string.iteration_presets_note), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
            },
            confirmButton = {
                TextButton(onClick = { showStyleInfoDialog = false }) { Text(stringResource(R.string.got_it)) }
            }
        )
    }

    if (showIconPackPicker) {
        IconPackPickerDialog(
            onDismiss = { showIconPackPicker = false },
            onPackSelected = { pkg: String ->
                viewModel.setIconPack(pkg)
                showIconPackPicker = false
            }
        )
    }
}

@Composable
fun IconPackPickerDialog(
    onlyLines: Boolean = false,
    onDismiss: () -> Unit,
    onPackSelected: (String) -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    val iconPacks by produceState<List<IconPackInfo>>(initialValue = emptyList()) {
        val all = withContext(Dispatchers.IO) {
            viewModel.getInstalledIconPacks()
        }
        value = if (onlyLines) {
            val keywords = listOf("line", "outline", "wire", "arcticon", "lawnicon", "snow", "mono", "glyph", "stencil", "white", "black", "thin", "border")
            all.filter { pack ->
                val lowerPkg = pack.packageName.lowercase()
                val lowerLabel = pack.label.lowercase()
                keywords.any { lowerPkg.contains(it) || lowerLabel.contains(it) }
            }
        } else {
            all
        }
    }
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val shape = RoundedCornerShape(40.dp * iconCornerRadius)

    var showBuiltinSetup by remember { mutableStateOf(false) }

    if (showBuiltinSetup) {
        val allApps by viewModel.allApps.collectAsState()
        val currentSelected by viewModel.builtinIconSelectedPackages.collectAsState()
        BuiltinIconPackSetupDialog(
            allApps = allApps,
            initialSelection = currentSelected,
            onDismiss = { showBuiltinSetup = false },
            onConfirm = { selectedPackages: Set<String> ->
                viewModel.setBuiltinIconSelectedPackages(selectedPackages)
                onPackSelected(com.liferlighdow.iteration.utils.IconPackManager.BUILTIN_PACKAGE_NAME)
                showBuiltinSetup = false
            }
        )
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.8f),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (onlyLines) stringResource(R.string.custom_icon_pack_select) else stringResource(R.string.select_icon_pack),
                    style = MaterialTheme.typography.headlineSmall
                )
                if (onlyLines) {
                    Text(
                        text = stringResource(R.string.icon_pack_lines_only_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn {
                    item {
                        ListItem(
                            headlineContent = { Text(if (onlyLines) stringResource(R.string.default_symbol) else stringResource(R.string.default_style_desc)) },
                            modifier = Modifier.clickable { onPackSelected("") }
                        )
                    }

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !onlyLines) {
                        item {
                            ListItem(
                                headlineContent = { Text(stringResource(R.string.icon_pack_system_monochrome)) },
                                supportingContent = { Text(stringResource(R.string.precision_perfect_desc)) },
                                leadingContent = { Icon(Icons.Default.FilterBAndW, null, tint = MaterialTheme.colorScheme.primary) },
                                modifier = Modifier.clickable { onPackSelected("system_monochrome") }
                            )
                        }
                    }
                    if (onlyLines && iconPacks.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.no_compatible_icon_packs), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                    items(iconPacks) { pack ->
                        ListItem(
                            headlineContent = { Text(pack.label) },
                            leadingContent = {
                                Image(
                                    bitmap = pack.icon.toBitmap().asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp).clip(shape)
                                )
                            },
                            modifier = Modifier.clickable {
                                if (pack.packageName == com.liferlighdow.iteration.utils.IconPackManager.BUILTIN_PACKAGE_NAME) {
                                    showBuiltinSetup = true
                                } else {
                                    onPackSelected(pack.packageName)
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun IconCropperDialog(uri: Uri, onDismiss: () -> Unit, onConfirm: (Bitmap) -> Unit) {
    val context = LocalContext.current
    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var containerWidthPx by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(uri) {
        withContext(Dispatchers.IO) {
            try {
                val options = BitmapFactory.Options().apply { inMutable = true }
                val bitmap = context.contentResolver.openInputStream(uri)?.use {
                    BitmapFactory.decodeStream(it, null, options)
                }
                originalBitmap = bitmap
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                isLoading = false
            }
        }
    }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(androidx.compose.ui.geometry.Offset.Zero) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.adjust_icon_position)) },
        text = {
            Box(
                modifier = Modifier.fillMaxWidth().height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator()
                } else if (originalBitmap != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(stringResource(R.string.crop_instruction), style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(16.dp))
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .onGloballyPositioned { layoutCoordinates -> containerWidthPx = layoutCoordinates.size.width.toFloat() }
                                .clip(RoundedCornerShape(44.dp))
                                .background(Color.Gray.copy(alpha = 0.1f))
                                .pointerInput(Unit) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scale = (scale * zoom).coerceIn(0.5f, 5f)
                                        offset += pan
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                bitmap = originalBitmap!!.asImageBitmap(),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer(
                                        scaleX = scale,
                                        scaleY = scale,
                                        translationX = offset.x,
                                        translationY = offset.y
                                    ),
                                contentScale = ContentScale.Fit
                            )

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawRect(
                                    color = Color.Black.copy(alpha = 0.1f),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }
                    }
                } else {
                    Text(stringResource(R.string.failed_to_load_image))
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isLoading && originalBitmap != null,
                onClick = {
                    originalBitmap?.let { bitmap ->
                        val outputSize = 512
                        val cropped = Bitmap.createBitmap(outputSize, outputSize, Bitmap.Config.ARGB_8888)
                        val canvas = android.graphics.Canvas(cropped)
                        val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                            isFilterBitmap = true
                            isDither = true
                        }
                        val matrix = Matrix()
                        val baseScale = containerWidthPx / Math.max(bitmap.width.toFloat(), bitmap.height.toFloat())
                        val totalScale = scale * baseScale * (outputSize / containerWidthPx)
                        matrix.postTranslate(-bitmap.width / 2f, -bitmap.height / 2f)
                        matrix.postScale(totalScale, totalScale)
                        val userOffsetX = offset.x * (outputSize / containerWidthPx)
                        val userOffsetY = offset.y * (outputSize / containerWidthPx)
                        matrix.postTranslate(outputSize / 2f + userOffsetX, outputSize / 2f + userOffsetY)
                        canvas.drawBitmap(bitmap, matrix, paint)
                        onConfirm(cropped)
                    }
                }
            ) {
                Text(stringResource(R.string.apply))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomIconStylePickerDialog(
    viewModel: MainViewModel,
    onDismiss: () -> Unit
) {
    val bgColor by viewModel.customIconBgColor.collectAsState()
    val fgColor by viewModel.customIconFgColor.collectAsState()
    val useOriginal by viewModel.customIconUseOriginal.collectAsState()
    val useOriginalBg by viewModel.customIconUseOriginalBg.collectAsState()
    val useDominantColor by viewModel.customIconUseDominantColor.collectAsState()
    val useDominantFgColor by viewModel.customIconUseDominantFgColor.collectAsState()
    val customIconPack by viewModel.customIconPackPackage.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()
    val globalIconPack by viewModel.iconPackPackage.collectAsState()
    val isSystemMonochrome = globalIconPack == "system_monochrome"

    val isLegacyIconUniformEnabled by viewModel.isLegacyIconUniformEnabled.collectAsState()

    val hue by viewModel.customIconHue.collectAsState()
    val saturation by viewModel.customIconSaturation.collectAsState()
    val brightness by viewModel.customIconBrightness.collectAsState()

    val fgHue by viewModel.customIconFgHue.collectAsState()
    val fgSaturation by viewModel.customIconFgSaturation.collectAsState()
    val fgBrightness by viewModel.customIconFgBrightness.collectAsState()

    val context = LocalContext.current
    val previewIcon = remember { context.packageManager.getApplicationIcon(context.packageName) }

    val previewBitmap by produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        bgColor, fgColor, useOriginal, useOriginalBg, useDominantColor, useDominantFgColor, iconCornerRadius, customIconPack, isSystemMonochrome, hue, saturation, brightness, fgHue, fgSaturation, fgBrightness, isLegacyIconUniformEnabled
    ) {
        value = withContext(Dispatchers.Default) {
            val processor = IconProcessor(context)
            val density = context.resources.displayMetrics.density

            val sourceIcon = if (customIconPack.isNotEmpty()) {
                viewModel.iconPackManager.loadIconPack(customIconPack)
                viewModel.iconPackManager.getIcon(context.packageName, "") ?: previewIcon
            } else previewIcon

            processor.processIcon(
                icon = sourceIcon,
                isThemed = false,
                themeColors = null,
                style = IconStyle.CUSTOM,
                cornerRadiusPercent = iconCornerRadius,
                sizePx = (64 * density).toInt(),
                isIconPack = customIconPack.isNotEmpty() && sourceIcon != previewIcon,
                customBgColor = bgColor,
                customFgColor = fgColor,
                customUseOriginal = useOriginal,
                customUseOriginalBg = useOriginalBg,
                customUseDominantColor = useDominantColor,
                useMonochrome = isSystemMonochrome,
                customHue = hue,
                customSaturation = saturation,
                customBrightness = brightness,
                originalIcon = previewIcon,
                useLegacyUniformSquare = isLegacyIconUniformEnabled,
                customFgHue = fgHue,
                customFgSaturation = fgSaturation,
                customFgBrightness = fgBrightness,
                customUseDominantFgColor = useDominantFgColor
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stringResource(R.string.custom_style_title), modifier = Modifier.weight(1f))
                if (previewBitmap != null) {
                    Image(
                        bitmap = previewBitmap!!,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(RoundedCornerShape(48.dp * iconCornerRadius)).background(Color.White.copy(alpha = 0.1f))
                    )
                } else {
                    Box(modifier = Modifier.size(48.dp).background(Color.Gray.copy(alpha = 0.1f), RoundedCornerShape(48.dp * iconCornerRadius)))
                }
            }
        },
        text = {
            LazyColumn {
                if (isSystemMonochrome) {
                    item {
                        Text(stringResource(R.string.foreground_settings), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(8.dp))

                        Text(stringResource(R.string.hue, fgHue.toInt()), style = MaterialTheme.typography.labelMedium)
                        Slider(value = fgHue, onValueChange = { viewModel.setCustomIconFgHue(it) }, valueRange = 0f..360f)

                        Text(stringResource(R.string.saturation, (fgSaturation * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                        Slider(value = fgSaturation, onValueChange = { viewModel.setCustomIconFgSaturation(it) }, valueRange = 0f..1f)

                        Text(stringResource(R.string.brightness, (fgBrightness * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                        Slider(value = fgBrightness, onValueChange = { viewModel.setCustomIconFgBrightness(it) }, valueRange = 0f..1f)

                        Spacer(modifier = Modifier.height(8.dp))

                        SettingSwitchItem(
                            title = stringResource(R.string.use_dominant_fg_color),
                            checked = useDominantFgColor,
                            onCheckedChange = { viewModel.setCustomIconUseDominantFgColor(it) }
                        )

                        SettingSwitchItem(
                            title = stringResource(R.string.use_original_icon),
                            checked = useOriginal,
                            onCheckedChange = { viewModel.setCustomIconUseOriginal(it) }
                        )

                        var showCustomIconPackPicker by remember { mutableStateOf(false) }
                        val iconPacks by produceState<List<IconPackInfo>>(initialValue = emptyList()) {
                            value = withContext(Dispatchers.IO) {
                                viewModel.getInstalledIconPacks()
                            }
                        }
                        val defaultSymbolLabel = stringResource(R.string.default_symbol)
                        val customPackLabel = remember(customIconPack, iconPacks) {
                            if (customIconPack.isEmpty()) defaultSymbolLabel
                            else iconPacks.find { it.packageName == customIconPack }?.label ?: customIconPack
                        }

                        ListItem(
                            headlineContent = { Text(stringResource(R.string.icon_pack)) },
                            supportingContent = { Text(customPackLabel) },
                            leadingContent = { Icon(Icons.Default.Apps, null, tint = MaterialTheme.colorScheme.primary) },
                            trailingContent = { Icon(Icons.Default.ChevronRight, null) },
                            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                            modifier = Modifier.clickable { showCustomIconPackPicker = true }
                        )

                        if (showCustomIconPackPicker) {
                            IconPackPickerDialog(
                                onlyLines = true,
                                onDismiss = { showCustomIconPackPicker = false },
                                onPackSelected = { pkg: String ->
                                    viewModel.setCustomIconPackPackage(pkg)
                                    showCustomIconPackPicker = false
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }

                item {
                    Text(
                        stringResource(if (isSystemMonochrome) R.string.background_settings else R.string.icon_color_settings),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(stringResource(R.string.hue, hue.toInt()), style = MaterialTheme.typography.labelMedium)
                    Slider(value = hue, onValueChange = { viewModel.setCustomIconHue(it) }, valueRange = 0f..360f)

                    Text(stringResource(R.string.saturation, (saturation * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                    Slider(value = saturation, onValueChange = { viewModel.setCustomIconSaturation(it) }, valueRange = 0f..1f)

                    Text(stringResource(R.string.brightness, (brightness * 100).toInt()), style = MaterialTheme.typography.labelMedium)
                    Slider(value = brightness, onValueChange = { viewModel.setCustomIconBrightness(it) }, valueRange = 0f..1f)

                    if (isSystemMonochrome) {
                        Spacer(modifier = Modifier.height(8.dp))

                        SettingSwitchItem(
                            title = stringResource(R.string.use_dominant_bg_color),
                            checked = useDominantColor,
                            onCheckedChange = { viewModel.setCustomIconUseDominantColor(it) }
                        )

                        SettingSwitchItem(
                            title = stringResource(R.string.use_original_bg),
                            checked = useOriginalBg,
                            onCheckedChange = { viewModel.setCustomIconUseOriginalBg(it) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.done)) }
        }
    )
}

@Composable
fun CompatibilityRow(version: String, level: String, desc: String, isCurrentDevice: Boolean = false) {
    val perfect = stringResource(R.string.precision_perfect)
    val high = stringResource(R.string.precision_high)
    val good = stringResource(R.string.precision_good)

    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(version, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, modifier = Modifier.width(90.dp))
            Surface(
                color = when(level) {
                    perfect, "Perfect" -> Color(0xFF4CAF50).copy(alpha = 0.2f)
                    high, "High" -> Color(0xFF2196F3).copy(alpha = 0.2f)
                    good, "Good" -> Color(0xFFFF9800).copy(alpha = 0.2f)
                    else -> Color.Gray.copy(alpha = 0.2f)
                },
                shape = RoundedCornerShape(4.dp)
            ) {
                Text(
                    text = level,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = when(level) {
                        perfect, "Perfect" -> Color(0xFF2E7D32)
                        high, "High" -> Color(0xFF1565C0)
                        good, "Good" -> Color(0xFFE65100)
                        else -> Color.Black
                    }
                )
            }

            if (isCurrentDevice) {
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = Color.White,
                    shape = CircleShape,
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Text(
                        stringResource(R.string.your_device),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Black,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold
                    )
                }
            }
        }
        Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChangeIconScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val viewModel: MainViewModel = viewModel()
    val allApps by viewModel.allApps.collectAsState()
    val iconCornerRadius by viewModel.iconCornerRadius.collectAsState()

    val shape = remember(iconCornerRadius) {
        RoundedCornerShape(40.dp * iconCornerRadius)
    }

    var searchQuery by remember { mutableStateOf("") }

    val filteredApps = remember(allApps, searchQuery) {
        val base = allApps.filter { !it.isFrozen && !it.isPrivate }
        if (searchQuery.isEmpty()) base
        else base.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    var selectedApp by remember { mutableStateOf<AppModel?>(null) }
    var pickedImageUri by remember { mutableStateOf<Uri?>(null) }
    var showSourceDialog by remember { mutableStateOf(false) }
    var showBuiltinPicker by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        pickedImageUri = uri
    }

    val iconSignal by viewModel.iconUpdateSignal.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_change_icon)) },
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
                    ListItem(
                        headlineContent = { Text(app.label) },
                        leadingContent = {
                            val appIcon = remember(app.uniqueId, iconSignal) { viewModel.getIcon(app.uniqueId) }
                            if (appIcon != null) {
                                Image(
                                    bitmap = appIcon,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(shape)
                                )
                            }
                        },
                        trailingContent = {
                            Row {
                                IconButton(onClick = { viewModel.resetCustomIcon(app.uniqueId) }) {
                                    Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.restore_default), tint = MaterialTheme.colorScheme.primary)
                                }
                                IconButton(onClick = {
                                    selectedApp = app
                                    showSourceDialog = true
                                }) {
                                    Icon(Icons.Default.Image, contentDescription = stringResource(R.string.change_icon), tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    )
                }
            }
        }

        if (showSourceDialog && selectedApp != null) {
            AlertDialog(
                onDismissRequest = { showSourceDialog = false },
                title = { Text(stringResource(R.string.select_icon_source)) },
                text = { Text(stringResource(R.string.select_icon_source_desc)) },
                confirmButton = {
                    Button(onClick = {
                        showSourceDialog = false
                        launcher.launch("image/*")
                    }) {
                        Text(stringResource(R.string.gallery_pick))
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showSourceDialog = false
                        showBuiltinPicker = true
                    }) {
                        Text(stringResource(R.string.builtin_icons))
                    }
                }
            )
        }

        if (showBuiltinPicker && selectedApp != null) {
            val builtinIcons = listOf(
                "ic_builtin_phone" to stringResource(R.string.builtin_phone),
                "ic_builtin_messages" to stringResource(R.string.builtin_messages),
                "ic_builtin_browser" to stringResource(R.string.builtin_browser),
                "ic_builtin_contacts" to stringResource(R.string.builtin_contacts),
                "ic_builtin_camera" to stringResource(R.string.builtin_camera),
                "ic_builtin_gallery" to stringResource(R.string.builtin_gallery),
                "ic_builtin_files" to stringResource(R.string.builtin_files),
                "ic_builtin_mail" to stringResource(R.string.builtin_mail),
                "ic_builtin_music" to stringResource(R.string.builtin_music),
                "ic_builtin_note" to stringResource(R.string.builtin_note),
                "ic_builtin_store" to stringResource(R.string.builtin_store),
                "ic_builtin_store2" to stringResource(R.string.builtin_store2),
                "ic_builtin_calculator" to stringResource(R.string.builtin_calculator),
                "ic_builtin_recorder" to stringResource(R.string.builtin_recorder),
                "ic_builtin_settings" to stringResource(R.string.builtin_settings)
            )

            AlertDialog(
                onDismissRequest = { showBuiltinPicker = false },
                title = { Text(stringResource(R.string.pick_builtin_icon)) },
                text = {
                    LazyColumn(modifier = Modifier.fillMaxWidth()) {
                        items(builtinIcons) { (resName, label) ->
                            val resId = context.resources.getIdentifier(resName, "drawable", context.packageName)
                            if (resId != 0) {
                                ListItem(
                                    headlineContent = { Text(label) },
                                    leadingContent = {
                                        Surface(
                                            modifier = Modifier.size(40.dp),
                                            shape = shape,
                                            color = Color.Transparent
                                        ) {
                                            Image(
                                                painter = androidx.compose.ui.res.painterResource(resId),
                                                contentDescription = null,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .graphicsLayer(scaleX = 1.15f, scaleY = 1.15f),
                                                contentScale = ContentScale.FillBounds
                                            )
                                        }
                                    },
                                    modifier = Modifier.clickable {
                                        val drawable = androidx.core.content.ContextCompat.getDrawable(context, resId)
                                        drawable?.let {
                                            val size = 512
                                            val iconScale = 1.15f
                                            val scaledSize = (size * iconScale).toInt()
                                            val offset = (size - scaledSize) / 2f

                                            val rawBitmap = it.toBitmap(scaledSize, scaledSize)
                                            val maskedBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                                            val canvas = android.graphics.Canvas(maskedBitmap)
                                            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)

                                            val cornerRadius = size * iconCornerRadius
                                            canvas.drawRoundRect(0f, 0f, size.toFloat(), size.toFloat(), cornerRadius, cornerRadius, paint)

                                            paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN)
                                            canvas.drawBitmap(rawBitmap, offset, offset, paint)

                                            viewModel.setCustomIcon(selectedApp!!.uniqueId, maskedBitmap)
                                        }
                                        showBuiltinPicker = false
                                        selectedApp = null
                                    }
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showBuiltinPicker = false }) { Text(stringResource(R.string.cancel)) }
                }
            )
        }

        if (pickedImageUri != null && selectedApp != null) {
            IconCropperDialog(
                uri = pickedImageUri!!,
                onDismiss = { pickedImageUri = null },
                onConfirm = { croppedBitmap ->
                    val size = croppedBitmap.width
                    val maskedBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
                    val canvas = android.graphics.Canvas(maskedBitmap)
                    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)

                    val cornerRadius = size * iconCornerRadius
                    canvas.drawRoundRect(0f, 0f, size.toFloat(), size.toFloat(), cornerRadius, cornerRadius, paint)

                    paint.xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN)
                    canvas.drawBitmap(croppedBitmap, 0f, 0f, paint)

                    viewModel.setCustomIcon(selectedApp!!.uniqueId, maskedBitmap)
                    pickedImageUri = null
                    selectedApp = null
                }
            )
        }
    }
}

@Composable
fun BuiltinIconPackSetupDialog(
    allApps: List<com.liferlighdow.iteration.data.AppModel>,
    initialSelection: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (Set<String>) -> Unit
) {
    val viewModel: MainViewModel = viewModel()
    val categories = remember(allApps) {
        val manager = viewModel.iconPackManager
        manager.loadIconPack(com.liferlighdow.iteration.utils.IconPackManager.BUILTIN_PACKAGE_NAME)

        listOf(
            Triple(
                "Music",
                manager.getMappedPackagesFor("ic_builtin_music"),
                R.string.cat_audio
            ),
            Triple(
                "Note",
                manager.getMappedPackagesFor("ic_builtin_note"),
                R.string.builtin_note
            ),
            Triple(
                "Store",
                manager.getMappedPackagesFor("ic_builtin_store"),
                R.string.builtin_store
            ),
            Triple(
                "Store2",
                manager.getMappedPackagesFor("ic_builtin_store2"),
                R.string.builtin_store2
            ),
            Triple(
                "Calculator",
                manager.getMappedPackagesFor("ic_builtin_calculator"),
                R.string.calculator
            ),
            Triple(
                "Files",
                manager.getMappedPackagesFor("ic_builtin_files"),
                R.string.files
            )
        ).map { (id, mappedPkgs, resId) ->
            val apps = allApps.filter { app ->
                mappedPkgs.contains(app.packageName)
            }.sortedBy { it.label }
            id to (resId to apps)
        }.filter { it.second.second.isNotEmpty() }
    }

    var selected by remember(initialSelection) {
        mutableStateOf(
            if (initialSelection.isEmpty()) {
                categories.flatMap { (catId, pair) ->
                    val (_, apps) = pair
                    val iconName = when(catId) {
                        "Music" -> "ic_builtin_music"
                        "Note" -> "ic_builtin_note"
                        "Store" -> "ic_builtin_store"
                        "Store2" -> "ic_builtin_store2"
                        "Calculator" -> "ic_builtin_calculator"
                        "Files" -> "ic_builtin_files"
                        else -> ""
                    }
                    if (catId == "Store2") emptyList()
                    else apps.map { "$iconName:${it.packageName}" }
                }.toSet().toMutableSet()
            } else {
                initialSelection.toMutableSet()
            }
        )
    }

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(0.85f),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(stringResource(R.string.builtin_pack_setup_title), style = MaterialTheme.typography.headlineSmall)
                Text(stringResource(R.string.builtin_pack_setup_desc), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)

                Spacer(modifier = Modifier.height(16.dp))

                if (categories.isEmpty()) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.no_apps_found), color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        categories.forEach { (catId, pair) ->
                            val (labelRes, apps) = pair
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(stringResource(labelRes), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    TextButton(onClick = {
                                        val iconName = when(catId) {
                                            "Music" -> "ic_builtin_music"
                                            "Note" -> "ic_builtin_note"
                                            "Store" -> "ic_builtin_store"
                                            "Store2" -> "ic_builtin_store2"
                                            "Calculator" -> "ic_builtin_calculator"
                                            "Files" -> "ic_builtin_files"
                                            else -> ""
                                        }
                                        val allWithIcon = apps.map { "$iconName:${it.packageName}" }
                                        val mutableSelected = selected.toMutableSet()

                                        if (allWithIcon.all { mutableSelected.contains(it) }) {
                                            mutableSelected.removeAll(allWithIcon.toSet())
                                            mutableSelected.removeAll(apps.map { it.packageName }.toSet())
                                        } else {
                                            allWithIcon.forEach { key ->
                                                mutableSelected.add(key)
                                                val pkg = key.substringAfter(":")
                                                if (catId == "Store") {
                                                    mutableSelected.remove("ic_builtin_store2:$pkg")
                                                } else if (catId == "Store2") {
                                                    mutableSelected.remove("ic_builtin_store:$pkg")
                                                    mutableSelected.remove(pkg)
                                                }
                                            }
                                        }
                                        selected = mutableSelected
                                    }) {
                                        Text(stringResource(R.string.all_label))
                                    }
                                }
                            }
                            items(apps) { app ->
                                val currentIconName = when(catId) {
                                    "Music" -> "ic_builtin_music"
                                    "Note" -> "ic_builtin_note"
                                    "Store" -> "ic_builtin_store"
                                    "Store2" -> "ic_builtin_store2"
                                    "Calculator" -> "ic_builtin_calculator"
                                    "Files" -> "ic_builtin_files"
                                    else -> ""
                                }
                                val currentKey = "$currentIconName:${app.packageName}"

                                val isChecked = selected.contains(currentKey) ||
                                              (selected.contains(app.packageName) && (catId != "Store2"))

                                ListItem(
                                    headlineContent = { Text(app.label) },
                                    supportingContent = { Text(app.packageName) },
                                    trailingContent = {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                val mutableSelected = selected.toMutableSet()
                                                if (checked) {
                                                    mutableSelected.add(currentKey)
                                                    if (catId == "Store") {
                                                        mutableSelected.remove("ic_builtin_store2:${app.packageName}")
                                                    } else if (catId == "Store2") {
                                                        mutableSelected.remove("ic_builtin_store:${app.packageName}")
                                                    }
                                                } else {
                                                    mutableSelected.remove(currentKey)
                                                    mutableSelected.remove(app.packageName)
                                                }
                                                selected = mutableSelected
                                            }
                                        )
                                    },
                                    modifier = Modifier.clickable {
                                        val checked = !isChecked
                                        val mutableSelected = selected.toMutableSet()
                                        if (checked) {
                                            mutableSelected.add(currentKey)
                                            if (catId == "Store") {
                                                mutableSelected.remove("ic_builtin_store2:${app.packageName}")
                                            } else if (catId == "Store2") {
                                                mutableSelected.remove("ic_builtin_store:${app.packageName}")
                                            }
                                        } else {
                                            mutableSelected.remove(currentKey)
                                            mutableSelected.remove(app.packageName)
                                        }
                                        selected = mutableSelected
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        onConfirm(selected)
                    }) {
                        Text(stringResource(R.string.confirm))
                    }
                }
            }
        }
    }
}
