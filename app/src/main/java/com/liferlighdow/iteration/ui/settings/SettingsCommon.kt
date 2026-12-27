package com.liferlighdow.iteration.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liferlighdow.iteration.R

data class SettingsMetadata(
    val label: String,
    val supporting: String,
    val icon: ImageVector,
    val iconColor: Color,
    val action: () -> Unit,
    val isLiquidGlass: Boolean = false,
    val isHideApps: Boolean = false,
    val isExport: Boolean = false,
    val isImport: Boolean = false,
    val isRestart: Boolean = false
)

enum class SettingsPage {
    MAIN, HIDE_APPS, RENAME_APPS, CHANGE_ICON, APP_LIBRARY, APP_COLLECTION, ICON_THEME, DOCK, LIQUID_GLASS, GESTURES, SEARCH, SEARCH_ENGINE, PERMISSIONS, APP_OPS_LIST, APP_OPS_DETAIL, MANUALS, GLOBAL_SEARCH_MANUAL, ICON_ENGINE_MANUAL, DOCK_MANUAL, GESTURES_MANUAL, WIDGETS_PWA_MANUAL, LANGUAGE, ADVANCED, PWA_MAKER, PWA_MANAGE, WIDGET_MAKER, WIDGET_WORKSHOP, GREENIFY, WALLPAPER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IterationSearchBar(
    query: String,
    placeholder: String = stringResource(R.string.search_hint),
    onQueryChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isGlass: Boolean = false,
    enabled: Boolean = true,
    backdrop: com.styropyr0.prismal.PrismalBackdrop? = null,
    focusRequester: FocusRequester? = null
) {
    val content = @Composable {
        val primaryTint = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurface
        val hintTint = (if (isGlass) Color.White else MaterialTheme.colorScheme.onSurfaceVariant).copy(alpha = 0.6f)
        val iconTint = if (isGlass) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        TextField(
            value = query,
            onValueChange = onQueryChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth().then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier),
            placeholder = { Text(placeholder, color = hintTint) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = iconTint) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, contentDescription = stringResource(R.string.clear), tint = iconTint)
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(28.dp),
            colors = TextFieldDefaults.colors(
                focusedTextColor = primaryTint,
                unfocusedTextColor = primaryTint,
                disabledTextColor = primaryTint,
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                disabledIndicatorColor = Color.Transparent,
                disabledLeadingIconColor = iconTint,
                disabledTrailingIconColor = iconTint,
                disabledPlaceholderColor = hintTint,
            )
        )
    }

    if (isGlass) {
        com.liferlighdow.iteration.ui.components.GlassBox(
            modifier = modifier.height(56.dp),
            backdrop = backdrop,
            cornerRadius = 28.dp,
            fallbackAlpha = 0.2f,
            component = com.liferlighdow.iteration.data.LiquidGlassComponent.SEARCH
        ) {
            content()
        }
    } else {
        Surface(
            modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp).height(56.dp),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ) {
            content()
        }
    }
}

@Composable
fun SettingSwitchItem(
    title: String,
    supportingText: String? = null,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    leadingContent: @Composable (() -> Unit)? = null,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val effectiveIconColor = (iconColor ?: MaterialTheme.colorScheme.primary).let {
        if (enabled) it else it.copy(alpha = 0.38f)
    }
    val iconContainerColor = effectiveIconColor.copy(alpha = 0.12f)

    ListItem(
        headlineContent = {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
            )
        },
        supportingContent = supportingText?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (enabled) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                )
            }
        },
        leadingContent = leadingContent ?: icon?.let {
            {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iconContainerColor, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = effectiveIconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        trailingContent = {
            val switchScale by animateFloatAsState(
                targetValue = if (checked) 1.05f else 1.0f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                label = "SwitchScale"
            )
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                enabled = enabled,
                modifier = Modifier.graphicsLayer {
                    scaleX = switchScale
                    scaleY = switchScale
                }
            )
        },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent),
        modifier = if (enabled) Modifier.clickable { onCheckedChange(!checked) } else Modifier
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SettingSliderItem(
    label: String,
    value: Float,
    defaultValue: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float> = 0f..100f,
    steps: Int = 0,
    onIncrement: () -> Unit = { onValueChange((value + 1f).coerceAtMost(valueRange.endInclusive)) },
    onDecrement: () -> Unit = { onValueChange((value - 1f).coerceAtLeast(valueRange.start)) }
) {
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val isDefault = kotlin.math.abs(value - defaultValue) < 0.001f

    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Spacer(modifier = Modifier.width(8.dp))
            if (isDefault) {
                Text(
                    text = "(Default)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .combinedClickable(
                            onClick = {},
                            onLongClick = {
                                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
                                onValueChange(defaultValue)
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Restore,
                        contentDescription = stringResource(R.string.reset_to_default),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onDecrement) {
                Icon(Icons.Default.Remove, contentDescription = stringResource(R.string.decrease))
            }
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                steps = steps,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onIncrement) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.increase))
            }
        }
    }
}

@Composable
fun SettingCategoryHeader(
    title: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(start = 24.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
fun SettingsItem(
    headline: String,
    supporting: String? = null,
    icon: ImageVector? = null,
    iconColor: Color? = null,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = { Icon(Icons.Default.ChevronRight, null, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)) }
) {
    val effectiveIconColor = iconColor ?: MaterialTheme.colorScheme.primary
    val iconContainerColor = effectiveIconColor.copy(alpha = 0.12f)

    ListItem(
        headlineContent = {
            Text(
                text = headline,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = androidx.compose.ui.text.font.FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        supportingContent = supporting?.let {
            {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        leadingContent = icon?.let {
            {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(iconContainerColor, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = it,
                        contentDescription = null,
                        tint = effectiveIconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        },
        trailingContent = trailing,
        modifier = Modifier.clickable { onClick() },
        colors = ListItemDefaults.colors(containerColor = Color.Transparent)
    )
}

@Composable
fun SettingsSection(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = modifier.padding(vertical = 8.dp)) {
        SettingCategoryHeader(title = title)
        SettingsGroup(content = content)
    }
}

@Composable
fun SettingsGroup(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(
            width = 0.5.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
        )
    ) {
        Column(content = content)
    }
}

@Composable
fun PaddingRemaining(padding: androidx.compose.ui.unit.Dp, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier = Modifier.padding(padding)) {
        content()
    }
}

@Composable
fun ColorPicker(
    initialColor: Int,
    onColorChanged: (Int) -> Unit,
    showAlpha: Boolean = true
) {
    var hexText by remember(initialColor) { mutableStateOf(String.format(if (showAlpha) "%08X" else "%06X", if (showAlpha) initialColor else initialColor and 0xFFFFFF)) }
    val hsv = remember(initialColor) {
        val res = FloatArray(3)
        android.graphics.Color.colorToHSV(initialColor, res)
        res
    }
    var h by remember(initialColor) { mutableFloatStateOf(hsv[0]) }
    var s by remember(initialColor) { mutableFloatStateOf(hsv[1]) }
    var v by remember(initialColor) { mutableFloatStateOf(hsv[2]) }
    var a by remember(initialColor) { mutableFloatStateOf(if (showAlpha) android.graphics.Color.alpha(initialColor) / 255f else 1f) }

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp)
                .background(Color(initialColor), RoundedCornerShape(8.dp))
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(8.dp))
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        OutlinedTextField(
            value = hexText,
            onValueChange = {
                hexText = it
                if (it.length == 8) {
                    try {
                        val color = android.graphics.Color.parseColor("#$it")
                        onColorChanged(color)
                    } catch (e: Exception) {}
                }
            },
            label = { Text(stringResource(R.string.hex_color_label)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(stringResource(R.string.hue, h.toInt()), style = MaterialTheme.typography.labelSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { h = (h - 1f).coerceAtLeast(0f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                Icon(Icons.Default.Remove, null, tint = MaterialTheme.colorScheme.primary)
            }
            Slider(value = h, onValueChange = { h = it; onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }, valueRange = 0f..360f, modifier = Modifier.weight(1f))
            IconButton(onClick = { h = (h + 1f).coerceAtMost(360f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        
        Text(stringResource(R.string.saturation, (s * 100).toInt()), style = MaterialTheme.typography.labelSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { s = (s - 0.01f).coerceAtLeast(0f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                Icon(Icons.Default.Remove, null, tint = MaterialTheme.colorScheme.primary)
            }
            Slider(value = s, onValueChange = { s = it; onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }, valueRange = 0f..1f, modifier = Modifier.weight(1f))
            IconButton(onClick = { s = (s + 0.01f).coerceAtMost(1f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        
        Text(stringResource(R.string.brightness, (v * 100).toInt()), style = MaterialTheme.typography.labelSmall)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { v = (v - 0.01f).coerceAtLeast(0f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                Icon(Icons.Default.Remove, null, tint = MaterialTheme.colorScheme.primary)
            }
            Slider(value = v, onValueChange = { v = it; onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }, valueRange = 0f..1f, modifier = Modifier.weight(1f))
            IconButton(onClick = { v = (v + 0.01f).coerceAtMost(1f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
            }
        }
        
        if (showAlpha) {
            Text(stringResource(R.string.alpha, (a * 100).toInt()), style = MaterialTheme.typography.labelSmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { a = (a - 0.01f).coerceAtLeast(0f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                    Icon(Icons.Default.Remove, null, tint = MaterialTheme.colorScheme.primary)
                }
                Slider(value = a, onValueChange = { a = it; onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }, valueRange = 0f..1f, modifier = Modifier.weight(1f))
                IconButton(onClick = { a = (a + 0.01f).coerceAtMost(1f); onColorChanged(android.graphics.Color.HSVToColor((a * 255).toInt(), floatArrayOf(h, s, v))) }) {
                    Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
fun IterationLoadingDialog(
    message: String = stringResource(R.string.processing)
) {
    androidx.compose.ui.window.Dialog(
        onDismissRequest = {},
        properties = androidx.compose.ui.window.DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = message,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun IterationTextInputDialog(
    title: String,
    initialValue: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
    placeholder: String? = null,
    isError: Boolean = false,
    errorMessage: String? = null,
    isLoading: Boolean = false
) {
    var textValue by remember { mutableStateOf(initialValue) }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (isLoading) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(modifier = Modifier.size(36.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = stringResource(R.string.processing),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = textValue,
                        onValueChange = { textValue = it },
                        placeholder = placeholder?.let { { Text(it) } },
                        singleLine = true,
                        isError = isError,
                        enabled = !isLoading,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    if (isError && errorMessage != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (!isLoading) onConfirm(textValue) },
                enabled = !isLoading
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(
                onClick = { if (!isLoading) onDismiss() },
                enabled = !isLoading
            ) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
