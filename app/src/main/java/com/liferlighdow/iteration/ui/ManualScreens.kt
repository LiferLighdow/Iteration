package com.liferlighdow.iteration.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.liferlighdow.iteration.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualsScreen(
    onBack: () -> Unit,
    onNavigateToGlobalSearchManual: () -> Unit,
    onNavigateToIconEngineManual: () -> Unit,
    onNavigateToDockManual: () -> Unit,
    onNavigateToDesktopGesturesManual: () -> Unit,
    onNavigateToWidgetsPwaManual: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.user_manual_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToGlobalSearchManual),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(56.dp).background(Color(0xFF00ACC1).copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Search, null, tint = Color(0xFF00ACC1), modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.manual_global_search), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.manual_global_search_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToDockManual),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(56.dp).background(Color(0xFF43A047).copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Dashboard, null, tint = Color(0xFF43A047), modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.manual_dock_style), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.manual_dock_style_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }
            
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToIconEngineManual),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(56.dp).background(Color(0xFF8E24AA).copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Memory, null, tint = Color(0xFF8E24AA), modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.manual_icon_cache_engine), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.manual_icon_cache_engine_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToDesktopGesturesManual),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(56.dp).background(Color(0xFFEF6C00).copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.TouchApp, null, tint = Color(0xFFEF6C00), modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.manual_desktop_gestures), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.settings_gestures_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onNavigateToWidgetsPwaManual),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(56.dp).background(Color(0xFF0288D1).copy(alpha = 0.1f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Widgets, null, tint = Color(0xFF0288D1), modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.width(16.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stringResource(R.string.widgets_pwa_manual_title), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(stringResource(R.string.manual_widgets_pwa_desc), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalSearchManualScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.global_search_manual_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ManualHeaderCard(
                    title = stringResource(R.string.manual_global_search),
                    subtitle = stringResource(R.string.manual_global_search_desc),
                    icon = Icons.Default.Search,
                    accentColor = Color(0xFF00ACC1)
                )
                Spacer(Modifier.height(4.dp))
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_basic_title),
                    content = stringResource(R.string.manual_search_basic_content),
                    icon = Icons.Default.Search,
                    accentColor = Color(0xFF00ACC1)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_system_title),
                    content = stringResource(R.string.manual_search_system_content),
                    icon = Icons.Default.Settings,
                    accentColor = Color(0xFF0288D1)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_expanded_title),
                    content = stringResource(R.string.manual_search_expanded_content),
                    icon = Icons.Default.Menu,
                    accentColor = Color(0xFF3949AB)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_calc_title),
                    content = stringResource(R.string.manual_search_calc_content),
                    icon = Icons.Default.Calculate,
                    accentColor = Color(0xFF7B1FA2)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_translator_title),
                    content = stringResource(R.string.manual_search_translator_content),
                    icon = Icons.Default.Translate,
                    accentColor = Color(0xFFC2185B)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_matrix_title),
                    content = stringResource(R.string.manual_search_matrix_content),
                    icon = Icons.Default.GridOn,
                    accentColor = Color(0xFFE64A19)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_suggestions_title),
                    content = stringResource(R.string.manual_search_suggestions_content),
                    icon = Icons.Default.Lightbulb,
                    accentColor = Color(0xFFF57F17)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_solver_title),
                    content = stringResource(R.string.manual_search_solver_content),
                    icon = Icons.Default.Functions,
                    accentColor = Color(0xFF388E3C)
                )
            }
            
            item {
                ManualSection(
                    title = stringResource(R.string.manual_search_clipboard_title),
                    content = stringResource(R.string.manual_search_clipboard_content),
                    icon = Icons.Default.ContentPaste,
                    accentColor = Color(0xFF00796B)
                )
            }
            
            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DockStyleManualScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.manual_dock_style)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ManualHeaderCard(
                    title = stringResource(R.string.manual_dock_style),
                    subtitle = stringResource(R.string.manual_dock_style_desc),
                    icon = Icons.Default.Dashboard,
                    accentColor = Color(0xFF43A047)
                )
                Spacer(Modifier.height(4.dp))
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_dock_modern_title),
                    content = stringResource(R.string.manual_dock_modern_content),
                    icon = Icons.Default.Window,
                    accentColor = Color(0xFF43A047)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_dock_classic_title),
                    content = stringResource(R.string.manual_dock_classic_content),
                    icon = Icons.Default.ViewStream,
                    accentColor = Color(0xFF2E7D32)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_dock_platform_title),
                    content = stringResource(R.string.manual_dock_platform_content),
                    icon = Icons.Default.Layers,
                    accentColor = Color(0xFF1B5E20)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_dock_lite_title),
                    content = stringResource(R.string.manual_dock_lite_content),
                    icon = Icons.Default.Speed,
                    accentColor = Color(0xFF689F38)
                )
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconEngineManualScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.icon_cache_engine_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ManualHeaderCard(
                    title = stringResource(R.string.icon_cache_engine_title),
                    subtitle = stringResource(R.string.manual_icon_cache_engine_desc),
                    icon = Icons.Default.Memory,
                    accentColor = Color(0xFF8E24AA)
                )
                Spacer(Modifier.height(4.dp))
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_engine_q1_title),
                    content = stringResource(R.string.manual_engine_q1_content),
                    icon = Icons.Default.Storage,
                    accentColor = Color(0xFF8E24AA)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_engine_q2_title),
                    content = stringResource(R.string.manual_engine_q2_content),
                    icon = Icons.Default.Cached,
                    accentColor = Color(0xFF7B1FA2)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_engine_q3_title),
                    content = stringResource(R.string.manual_engine_q3_content),
                    icon = Icons.Default.Healing,
                    accentColor = Color(0xFF6A1B9A)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_engine_q4_title),
                    content = stringResource(R.string.manual_engine_q4_content),
                    icon = Icons.Default.Speed,
                    accentColor = Color(0xFF4A148C)
                )
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DesktopGesturesManualScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.desktop_gestures_manual_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ManualHeaderCard(
                    title = stringResource(R.string.manual_desktop_gestures),
                    subtitle = stringResource(R.string.settings_gestures_desc),
                    icon = Icons.Default.TouchApp,
                    accentColor = Color(0xFFEF6C00)
                )
                Spacer(Modifier.height(4.dp))
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_gesture_paging_title),
                    content = stringResource(R.string.manual_gesture_paging_content),
                    icon = Icons.Default.Swipe,
                    accentColor = Color(0xFFEF6C00)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_gesture_custom_title),
                    content = stringResource(R.string.manual_gesture_custom_content),
                    icon = Icons.Default.TouchApp,
                    accentColor = Color(0xFFE65100)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_gesture_jiggle_title),
                    content = stringResource(R.string.manual_gesture_jiggle_content),
                    icon = Icons.Default.GridView,
                    accentColor = Color(0xFFD84315)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_gesture_accessibility_title),
                    content = stringResource(R.string.manual_gesture_accessibility_content),
                    icon = Icons.Default.Accessibility,
                    accentColor = Color(0xFFAD1457)
                )
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetsPwaManualScreen(onBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.widgets_pwa_manual_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                ManualHeaderCard(
                    title = stringResource(R.string.widgets_pwa_manual_title),
                    subtitle = stringResource(R.string.manual_widgets_pwa_desc),
                    icon = Icons.Default.Widgets,
                    accentColor = Color(0xFF0288D1)
                )
                Spacer(Modifier.height(4.dp))
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_widgets_workshop_title),
                    content = stringResource(R.string.manual_widgets_workshop_content),
                    icon = Icons.Default.Edit,
                    accentColor = Color(0xFF0288D1)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_widgets_hub_title),
                    content = stringResource(R.string.manual_widgets_hub_content),
                    icon = Icons.Default.Dashboard,
                    accentColor = Color(0xFF009688)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_widgets_weather_title),
                    content = stringResource(R.string.manual_widgets_weather_content),
                    icon = Icons.Default.WbSunny,
                    accentColor = Color(0xFFFFA000)
                )
            }

            item {
                ManualSection(
                    title = stringResource(R.string.manual_pwa_maker_title),
                    content = stringResource(R.string.manual_pwa_maker_content),
                    icon = Icons.Default.Web,
                    accentColor = Color(0xFF3F51B5)
                )
            }

            item { Spacer(Modifier.height(40.dp)) }
        }
    }
}

@Composable
fun ManualHeaderCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = accentColor.copy(alpha = 0.12f)
        )
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(accentColor.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun ManualSection(
    title: String,
    content: String,
    icon: ImageVector = Icons.Default.Info,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(accentColor.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 22.sp
                )
            }
        }
    }
}
