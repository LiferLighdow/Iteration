package com.liferlighdow.iteration.ui.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.utils.applyOrientationPolicy
import com.liferlighdow.iteration.utils.isPhoneLandscapeAllowed
import com.liferlighdow.iteration.utils.isTabletDevice
import com.liferlighdow.iteration.utils.setPhoneLandscapeAllowed
import com.liferlighdow.iteration.viewmodel.*
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LanguageSettingsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val appLanguage by viewModel.appLanguage.collectAsState()

    val langOptions = listOf(
        "" to stringResource(R.string.language_system_default),
        "en" to stringResource(R.string.language_english),
        "zh-TW" to stringResource(R.string.language_chinese_tw),
        "zh-CN" to stringResource(R.string.language_chinese_cn),
        "de" to stringResource(R.string.language_german),
        "ru" to stringResource(R.string.language_russian),
        "pt-BR" to stringResource(R.string.language_portuguese),
        "es" to stringResource(R.string.language_spanish),
        "fr" to stringResource(R.string.language_french)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_language)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            item {
                PaddingRemaining(16.dp) {
                    Text(
                        stringResource(R.string.settings_language),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.language_system_default_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(langOptions) { (code, label) ->
                val isSelected = appLanguage == code
                ListItem(
                    headlineContent = { Text(label) },
                    leadingContent = {
                        RadioButton(selected = isSelected, onClick = { viewModel.setAppLanguage(code) })
                    },
                    modifier = Modifier.clickable { viewModel.setAppLanguage(code) }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvancedSettingsScreen(onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val cacheSize by viewModel.iconCacheSize.collectAsState()
    val iconSize by viewModel.iconSizePx.collectAsState()
    val updateInterval by viewModel.updateCheckInterval.collectAsState()
    val density = LocalContext.current.resources.displayMetrics.density

    // 預設值同樣套用 16px 階梯對齊邏輯，確保 UI 顯示一致
    val snappedDefault = (Math.round(48 * density / 16f) * 16).toInt().coerceIn(32, 256)
    val effectiveIconSize = if (iconSize > 0) iconSize else snappedDefault

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.settings_advanced)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            item {
                val isMaterialYouEnabled by viewModel.isMaterialYouEnabled.collectAsState()
                val isNightlyCleanupEnabled by viewModel.isNightlyCleanupEnabled.collectAsState()
                val context = LocalContext.current
                val isTablet = isTabletDevice()
                var allowPhoneLandscape by remember {
                    mutableStateOf(context.isPhoneLandscapeAllowed())
                }
                SettingsSection(title = stringResource(R.string.experimental_features)) {
                    SettingSwitchItem(
                        icon = Icons.Default.Palette,
                        title = stringResource(R.string.material_you_title),
                        supportingText = stringResource(R.string.material_you_desc),
                        checked = isMaterialYouEnabled,
                        onCheckedChange = { viewModel.setMaterialYouEnabled(it) }
                    )
                    SettingSwitchItem(
                        icon = Icons.Default.DeleteSweep,
                        title = stringResource(R.string.nightly_cleanup_title),
                        supportingText = stringResource(R.string.nightly_cleanup_desc),
                        checked = isNightlyCleanupEnabled,
                        onCheckedChange = { viewModel.setNightlyCleanupEnabled(it) }
                    )
                    if (!isTablet) {
                        SettingSwitchItem(
                            icon = Icons.Default.ScreenRotation,
                            title = stringResource(R.string.allow_phone_landscape_title),
                            supportingText = stringResource(R.string.allow_phone_landscape_desc),
                            checked = allowPhoneLandscape,
                            onCheckedChange = { enabled ->
                                allowPhoneLandscape = enabled
                                context.setPhoneLandscapeAllowed(enabled)
                                (context as? android.app.Activity)?.applyOrientationPolicy()
                            }
                        )
                    }
                }
            }

            item {
                PaddingRemaining(16.dp) {
                    Text(
                        stringResource(R.string.icon_size_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.icon_size_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingSliderItem(
                        label = stringResource(R.string.icon_size_current, effectiveIconSize),
                        value = effectiveIconSize.toFloat(),
                        defaultValue = snappedDefault.toFloat(),
                        onValueChange = {
                            if (it == snappedDefault.toFloat()) {
                                viewModel.setIconSizePx(-1)
                            } else {
                                val snapped = (Math.round(it / 16f) * 16).coerceIn(32, 256)
                                viewModel.setIconSizePx(snapped)
                            }
                        },
                        valueRange = 32f..256f,
                        onIncrement = {
                            val next = (effectiveIconSize + 16).coerceAtMost(256)
                            viewModel.setIconSizePx(next)
                        },
                        onDecrement = {
                            val prev = (effectiveIconSize - 16).coerceAtLeast(32)
                            viewModel.setIconSizePx(prev)
                        }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

                    // --- Icon Scale ---
                    val iconScale by viewModel.iconScale.collectAsState()
                    Text(
                        stringResource(R.string.icon_scale_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.icon_scale_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingSliderItem(
                        label = stringResource(R.string.icon_scale_current, (iconScale * 100).roundToInt()),
                        value = iconScale,
                        defaultValue = 1.0f,
                        onValueChange = { viewModel.setIconScale(it) },
                        valueRange = 0.8f..1.2f,
                        onIncrement = { viewModel.setIconScale((iconScale + 0.02f).coerceAtMost(1.2f)) },
                        onDecrement = { viewModel.setIconScale((iconScale - 0.02f).coerceAtLeast(0.8f)) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    val dockIconScale by viewModel.dockIconScale.collectAsState()
                    Text(
                        stringResource(R.string.dock_icon_scale_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.dock_icon_scale_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    SettingSliderItem(
                        label = stringResource(R.string.icon_scale_current, (dockIconScale * 100).roundToInt()),
                        value = dockIconScale,
                        defaultValue = 1.0f,
                        onValueChange = { viewModel.setDockIconScale(it) },
                        valueRange = 0.8f..1.2f,
                        onIncrement = { viewModel.setDockIconScale((dockIconScale + 0.02f).coerceAtMost(1.2f)) },
                        onDecrement = { viewModel.setDockIconScale((dockIconScale - 0.02f).coerceAtLeast(0.8f)) }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

                    // --- Icon Cache Size ---
                    Text(
                        stringResource(R.string.icon_cache_size_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.icon_cache_size_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    SettingSliderItem(
                        label = stringResource(R.string.icon_cache_current, cacheSize),
                        value = cacheSize.toFloat(),
                        defaultValue = 250f,
                        onValueChange = { viewModel.setIconCacheSize(it.roundToInt()) },
                        valueRange = 250f..1000f,
                        onIncrement = { viewModel.setIconCacheSize((cacheSize + 10).coerceAtMost(1000)) },
                        onDecrement = { viewModel.setIconCacheSize((cacheSize - 10).coerceAtLeast(250)) }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

                    // --- Pager Animation Settings ---
                    val pagerSnapThreshold by viewModel.pagerSnapThreshold.collectAsState()
                    val pagerDampingRatio by viewModel.pagerDampingRatio.collectAsState()

                    Text(
                        stringResource(R.string.pager_settings_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // Snap Threshold
                    Text(
                        stringResource(R.string.pager_snap_threshold_title),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.pager_snap_threshold_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSliderItem(
                        label = stringResource(R.string.pager_snap_threshold_current, pagerSnapThreshold),
                        value = pagerSnapThreshold,
                        defaultValue = 0.4f,
                        onValueChange = { viewModel.setPagerSnapThreshold(it) },
                        valueRange = 0.1f..0.4f,
                        onIncrement = { viewModel.setPagerSnapThreshold((pagerSnapThreshold + 0.05f).coerceAtMost(0.4f)) },
                        onDecrement = { viewModel.setPagerSnapThreshold((pagerSnapThreshold - 0.05f).coerceAtLeast(0.1f)) }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Damping Ratio
                    Text(
                        stringResource(R.string.pager_damping_ratio_title),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        stringResource(R.string.pager_damping_ratio_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSliderItem(
                        label = stringResource(R.string.pager_damping_ratio_current, pagerDampingRatio),
                        value = pagerDampingRatio,
                        defaultValue = 1.0f,
                        onValueChange = { viewModel.setPagerDampingRatio(it) },
                        valueRange = 0.8f..1.2f,
                        onIncrement = { viewModel.setPagerDampingRatio((pagerDampingRatio + 0.05f).coerceAtMost(1.2f)) },
                        onDecrement = { viewModel.setPagerDampingRatio((pagerDampingRatio - 0.05f).coerceAtLeast(0.8f)) }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

                    // --- Desktop Long Press Duration ---
                    val desktopLongPressTimeout by viewModel.desktopLongPressTimeout.collectAsState()

                    Text(
                        stringResource(R.string.desktop_long_press_duration_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.desktop_long_press_duration_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSliderItem(
                        label = stringResource(R.string.desktop_long_press_duration_current, desktopLongPressTimeout),
                        value = desktopLongPressTimeout.toFloat(),
                        defaultValue = 500f,
                        onValueChange = { viewModel.setDesktopLongPressTimeout(it.roundToInt().toLong()) },
                        valueRange = 100f..1000f,
                        onIncrement = { viewModel.setDesktopLongPressTimeout((desktopLongPressTimeout + 50L).coerceAtMost(1000L)) },
                        onDecrement = { viewModel.setDesktopLongPressTimeout((desktopLongPressTimeout - 50L).coerceAtLeast(100L)) }
                    )

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp))

                    // --- Update Check Interval ---
                    Text(
                        stringResource(R.string.settings_update_check_interval),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        stringResource(R.string.settings_update_check_interval_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    SettingSliderItem(
                        label = stringResource(R.string.settings_update_check_hours, updateInterval),
                        value = updateInterval.toFloat(),
                        defaultValue = 24f,
                        onValueChange = { viewModel.setUpdateCheckInterval(it.roundToInt()) },
                        valueRange = 0f..36f,
                        onIncrement = { viewModel.setUpdateCheckInterval((updateInterval + 1).coerceAtMost(36)) },
                        onDecrement = { viewModel.setUpdateCheckInterval((updateInterval - 1).coerceAtLeast(0)) }
                    )
                }
            }
        }
    }
}
