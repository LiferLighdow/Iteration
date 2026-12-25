package com.liferlighdow.iteration.ui.settings

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.*
import com.liferlighdow.iteration.ui.widgets.*
import com.liferlighdow.iteration.viewmodel.*
import kotlin.math.roundToInt
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetMakerScreen(onBack: () -> Unit, onNavigateToWorkshop: (String) -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val customWidgets by viewModel.customWidgets.collectAsState()
    var showSizeDialog by remember { mutableStateOf(false) }
    var widgetToDelete by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.widget_maker_title)) },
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
                    stringResource(R.string.widget_maker_new),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 32.dp, top = 16.dp, bottom = 8.dp)
                )
            }
            item {
                SettingsGroup {
                    SettingsItem(
                        headline = stringResource(R.string.widget_maker_new),
                        supporting = stringResource(R.string.widget_maker_desc),
                        icon = Icons.Default.Add,
                        iconColor = MaterialTheme.colorScheme.primary,
                        onClick = { showSizeDialog = true }
                    )
                }
            }

            item {
                Text(
                    stringResource(R.string.widget_maker_list_title),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(start = 32.dp, top = 16.dp, bottom = 8.dp)
                )
            }

            if (customWidgets.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                        Text(stringResource(R.string.widget_maker_no_widgets), color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                item {
                    SettingsGroup {
                        customWidgets.forEachIndexed { index, widget ->
                            val size = (widget.type as? WidgetType.Custom)?.size ?: "Unknown"
                            SettingsItem(
                                headline = widget.label,
                                supporting = "Size: $size",
                                icon = Icons.Default.Widgets,
                                iconColor = MaterialTheme.colorScheme.primary,
                                onClick = { onNavigateToWorkshop(widget.id) },
                                trailing = {
                                    IconButton(onClick = { widgetToDelete = widget.id }) {
                                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            )
                            if (index < customWidgets.size - 1) {
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showSizeDialog) {
        AlertDialog(
            onDismissRequest = { showSizeDialog = false },
            title = { Text(stringResource(R.string.widget_maker_select_size)) },
            text = {
                Column {
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.widget_size_2x2)) },
                        leadingContent = { Icon(Icons.Default.Square, null) },
                        modifier = Modifier.clickable {
                            viewModel.createCustomWidget("2x2")
                            showSizeDialog = false
                        }
                    )
                    ListItem(
                        headlineContent = { Text(stringResource(R.string.widget_size_4x2)) },
                        leadingContent = { Icon(Icons.Default.Rectangle, null) },
                        modifier = Modifier.clickable {
                            viewModel.createCustomWidget("4x2")
                            showSizeDialog = false
                        }
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSizeDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (widgetToDelete != null) {
        AlertDialog(
            onDismissRequest = { widgetToDelete = null },
            title = { Text("Delete Widget") },
            text = { Text("Are you sure you want to delete this custom widget?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteCustomWidget(widgetToDelete!!)
                        widgetToDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { widgetToDelete = null }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WidgetWorkshopScreen(widgetId: String, onBack: () -> Unit) {
    val viewModel: MainViewModel = viewModel()
    val context = LocalContext.current
    val customWidgets by viewModel.customWidgets.collectAsState()
    val widget = remember(widgetId, customWidgets) { customWidgets.find { it.id == widgetId } }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingComponent by remember { mutableStateOf<CustomComponent?>(null) }
    var showAddComponentDialog by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showGrid by remember { mutableStateOf(false) }

    val canUndo = remember(widgetId, customWidgets) { viewModel.canUndoCustomWidget(widgetId) }
    val canRedo = remember(widgetId, customWidgets) { viewModel.canRedoCustomWidget(widgetId) }

    val imagePickerLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        uri?.let {
            if (editingComponent is CustomComponent.Image) {
                val updated = (editingComponent as CustomComponent.Image).copy(uri = it.toString())
                viewModel.updateComponentInCustomWidget(widgetId, updated)
                editingComponent = updated
            }
        }
    }

    val tabs = listOf(
        stringResource(R.string.workshop_tab_items),
        stringResource(R.string.workshop_tab_layer),
        stringResource(R.string.workshop_tab_touch)
    )

    if (widget == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        LaunchedEffect(Unit) { onBack() }
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { showRenameDialog = true }) {
                        Text(widget.label, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        if (editingComponent != null) editingComponent = null else onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    }
                },
                actions = {
                    if (editingComponent == null) {
                        IconButton(
                            onClick = { viewModel.undoCustomWidget(widgetId) },
                            enabled = canUndo
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo",
                                tint = if (canUndo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.redoCustomWidget(widgetId) },
                            enabled = canRedo
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Redo",
                                tint = if (canRedo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                            )
                        }
                        IconButton(onClick = { showGrid = !showGrid }) {
                            Icon(
                                imageVector = if (showGrid) Icons.Default.GridOff else Icons.Default.GridOn,
                                contentDescription = "Toggle Grid",
                                tint = if (showGrid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        IconButton(onClick = {
                            viewModel.saveCustomWidgets(customWidgets)
                            Toast.makeText(context, context.getString(R.string.done), Toast.LENGTH_SHORT).show()
                        }) {
                            Icon(Icons.Default.Save, contentDescription = "Save")
                        }
                        IconButton(onClick = { showAddComponentDialog = true }) {
                            Icon(Icons.Default.Add, contentDescription = "Add Component")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            val density = LocalDensity.current.density
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                val size = (widget.type as? WidgetType.Custom)?.size ?: "2x2"
                val aspectRatio = if (size == "4x2") 2f else 1f

                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .aspectRatio(aspectRatio)
                ) {
                    CustomWidget(
                        widget = widget,
                        selectedComponentId = editingComponent?.id,
                        showGrid = showGrid,
                        onSelectComponent = { comp ->
                            editingComponent = comp
                        },
                        workshopComponentModifier = { comp ->
                            var isDragging = false
                            Modifier.pointerInput(comp.id) {
                                detectDragGestures(
                                    onDragStart = {
                                        if (!isDragging) {
                                            isDragging = true
                                            viewModel.pushCustomWidgetHistory(widgetId)
                                        }
                                    },
                                    onDragEnd = { isDragging = false },
                                    onDragCancel = { isDragging = false },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        val updated = when(comp) {
                                            is CustomComponent.Text -> comp.copy(x = comp.x + dragAmount.x / density, y = comp.y + dragAmount.y / density)
                                            is CustomComponent.Shape -> comp.copy(x = comp.x + dragAmount.x / density, y = comp.y + dragAmount.y / density)
                                            is CustomComponent.Progress -> comp.copy(x = comp.x + dragAmount.x / density, y = comp.y + dragAmount.y / density)
                                            is CustomComponent.Image -> comp.copy(x = comp.x + dragAmount.x / density, y = comp.y + dragAmount.y / density)
                                            is CustomComponent.Icon -> comp.copy(x = comp.x + dragAmount.x / density, y = comp.y + dragAmount.y / density)
                                        }
                                        viewModel.updateComponentInCustomWidget(widgetId, updated, recordHistory = false)
                                        if (editingComponent?.id == comp.id) editingComponent = updated
                                    }
                                )
                            }
                        }
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                if (editingComponent == null) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        containerColor = Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.primary,
                        divider = {},
                        indicator = { tabPositions ->
                            TabRowDefaults.SecondaryIndicator(
                                Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    ) {
                        tabs.forEachIndexed { index, title ->
                            Tab(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                text = { Text(title) }
                            )
                        }
                    }

                    Box(modifier = Modifier.fillMaxSize()) {
                        when (selectedTab) {
                            0 -> WorkshopItemsTab(
                                widget = widget,
                                onEdit = { editingComponent = it },
                                onToggleVisible = { componentId ->
                                    val comp = (widget.type as? WidgetType.Custom)?.components?.find { it.id == componentId }
                                    if (comp != null) {
                                        viewModel.updateComponentInCustomWidget(widgetId, when(comp) {
                                            is CustomComponent.Text -> comp.copy(isVisible = !comp.isVisible)
                                            is CustomComponent.Shape -> comp.copy(isVisible = !comp.isVisible)
                                            is CustomComponent.Progress -> comp.copy(isVisible = !comp.isVisible)
                                            is CustomComponent.Image -> comp.copy(isVisible = !comp.isVisible)
                                            is CustomComponent.Icon -> comp.copy(isVisible = !comp.isVisible)
                                        })
                                    }
                                },
                                onMove = { id, up -> viewModel.moveComponentInCustomWidget(widgetId, id, up) }
                            )
                            1 -> WorkshopLayerTab(widget)
                            2 -> WorkshopTouchTab(widget)
                        }
                    }
                } else {
                    WorkshopComponentDetailEditor(
                        component = editingComponent!!,
                        onUpdate = { updated ->
                            viewModel.updateComponentInCustomWidget(widgetId, updated)
                            editingComponent = updated
                        },
                        onDelete = {
                            viewModel.removeComponentFromCustomWidget(widgetId, editingComponent!!.id)
                            editingComponent = null
                        },
                        onPickImage = {
                            imagePickerLauncher.launch("image/*")
                        }
                    )
                }
            }
        }
    }

    if (showAddComponentDialog) {
        AddComponentDialog(
            onDismiss = { showAddComponentDialog = false },
            onAdd = { type ->
                viewModel.addComponentToCustomWidget(widgetId, type)
                showAddComponentDialog = false
            }
        )
    }

    if (showRenameDialog) {
        var newLabel by remember { mutableStateOf(widget.label) }
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text(stringResource(R.string.rename)) },
            text = {
                OutlinedTextField(
                    value = newLabel,
                    onValueChange = { newLabel = it },
                    singleLine = true,
                    label = { Text("Widget Name") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newLabel.isNotBlank()) {
                        viewModel.updateCustomWidgetLabel(widgetId, newLabel)
                        showRenameDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
fun WorkshopItemsTab(
    widget: WidgetModel,
    onEdit: (CustomComponent) -> Unit,
    onToggleVisible: (String) -> Unit,
    onMove: (String, Boolean) -> Unit
) {
    val components = (widget.type as? WidgetType.Custom)?.components ?: emptyList()

    if (components.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(stringResource(R.string.widget_maker_no_widgets), style = MaterialTheme.typography.bodyMedium)
        }
    } else {
        LazyColumn(Modifier.fillMaxSize()) {
            itemsIndexed(components) { index, component ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEdit(component) }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val icon = when (component) {
                        is CustomComponent.Text -> Icons.Default.TextFields
                        is CustomComponent.Shape -> Icons.Default.Category
                        is CustomComponent.Progress -> Icons.Default.DonutLarge
                        is CustomComponent.Image -> Icons.Default.Image
                        is CustomComponent.Icon -> Icons.Default.Star
                    }
                    Icon(icon, null, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurface)

                    Spacer(Modifier.width(16.dp))

                    Text(
                        text = component.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )

                    Row {
                        IconButton(onClick = { onMove(component.id, true) }, enabled = index > 0, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.ArrowUpward, null, modifier = Modifier.size(20.dp), tint = if (index > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                        }
                        IconButton(onClick = { onMove(component.id, false) }, enabled = index < components.size - 1, modifier = Modifier.size(36.dp)) {
                            Icon(Icons.Default.ArrowDownward, null, modifier = Modifier.size(20.dp), tint = if (index < components.size - 1) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f))
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Checkbox(
                        checked = component.isVisible,
                        onCheckedChange = { onToggleVisible(component.id) },
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun AddComponentDialog(onDismiss: () -> Unit, onAdd: (String) -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.workshop_add_component)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ListItem(
                    headlineContent = { Text("Text") },
                    leadingContent = { Icon(Icons.Default.TextFormat, null) },
                    modifier = Modifier.clickable { onAdd("TEXT") }
                )
                ListItem(
                    headlineContent = { Text("Shape") },
                    leadingContent = { Icon(Icons.Default.Rectangle, null) },
                    modifier = Modifier.clickable { onAdd("SHAPE") }
                )
                ListItem(
                    headlineContent = { Text("Progress") },
                    leadingContent = { Icon(Icons.Default.DonutLarge, null) },
                    modifier = Modifier.clickable { onAdd("PROGRESS") }
                )
                ListItem(
                    headlineContent = { Text("Image") },
                    leadingContent = { Icon(Icons.Default.Image, null) },
                    modifier = Modifier.clickable { onAdd("IMAGE") }
                )
                ListItem(
                    headlineContent = { Text("Icon") },
                    leadingContent = { Icon(Icons.Default.Star, null) },
                    modifier = Modifier.clickable { onAdd("ICON") }
                )
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun WorkshopLayerTab(widget: WidgetModel) {
    val viewModel: MainViewModel = viewModel()
    val custom = widget.type as? WidgetType.Custom ?: return

    LazyColumn(Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Text(stringResource(R.string.workshop_tab_layer), style = MaterialTheme.typography.titleLarge, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
        }
        item {
            SettingSliderItem(
                label = "Global Scale",
                value = custom.globalScale,
                defaultValue = 1.0f,
                onValueChange = { viewModel.updateCustomWidgetGlobal(widget.id, scale = it) },
                valueRange = 0.5f..2.5f,
                onIncrement = { viewModel.updateCustomWidgetGlobal(widget.id, scale = (custom.globalScale + 0.1f).coerceAtMost(2.5f)) },
                onDecrement = { viewModel.updateCustomWidgetGlobal(widget.id, scale = (custom.globalScale - 0.1f).coerceAtLeast(0.5f)) }
            )
        }
        item {
            Text("Global Offset", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(top = 8.dp)) {
                CoordinateControl("X", custom.globalX, { viewModel.updateCustomWidgetGlobal(widget.id, x = it) }, Modifier.weight(1f))
                CoordinateControl("Y", custom.globalY, { viewModel.updateCustomWidgetGlobal(widget.id, y = it) }, Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun WorkshopTouchTab(widget: WidgetModel) {
    Column(Modifier.padding(16.dp).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(stringResource(R.string.workshop_tab_touch), style = MaterialTheme.typography.titleMedium)
        Text("Configure touch actions within each component's detail editor.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
fun CoordinateControl(
    label: String,
    value: Float,
    onUpdate: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(4.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            FilledTonalIconButton(
                onClick = { onUpdate(value - 1f) },
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Remove, null, modifier = Modifier.size(16.dp))
            }
            OutlinedTextField(
                value = "${value.roundToInt()}",
                onValueChange = { vStr -> vStr.toFloatOrNull()?.let { v -> onUpdate(v) } },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = LocalTextStyle.current.copy(textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            )
            FilledTonalIconButton(
                onClick = { onUpdate(value + 1f) },
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
fun WorkshopComponentDetailEditor(
    component: CustomComponent,
    onUpdate: (CustomComponent) -> Unit,
    onDelete: () -> Unit,
    onPickImage: () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = component.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, null, tint = MaterialTheme.colorScheme.error)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(top = 8.dp), thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            }
        }

        item {
            Text("Position", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                CoordinateControl(
                    label = "X Offset",
                    value = component.x,
                    onUpdate = { v ->
                        onUpdate(when(component) {
                            is CustomComponent.Text -> component.copy(x = v)
                            is CustomComponent.Shape -> component.copy(x = v)
                            is CustomComponent.Progress -> component.copy(x = v)
                            is CustomComponent.Image -> component.copy(x = v)
                            is CustomComponent.Icon -> component.copy(x = v)
                        })
                    },
                    modifier = Modifier.weight(1f)
                )
                CoordinateControl(
                    label = "Y Offset",
                    value = component.y,
                    onUpdate = { v ->
                        onUpdate(when(component) {
                            is CustomComponent.Text -> component.copy(y = v)
                            is CustomComponent.Shape -> component.copy(y = v)
                            is CustomComponent.Progress -> component.copy(y = v)
                            is CustomComponent.Image -> component.copy(y = v)
                            is CustomComponent.Icon -> component.copy(y = v)
                        })
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        if (component is CustomComponent.Text) {
            item {
                Text("Content", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text("Variables: [TIME], [DATE], [BATT], [GREET], [RAM], [WIFI], [TEMP], [WEATHER_DESC], [CITY], [MUSIC_TITLE], [MUSIC_ARTIST], [ALARM]", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = component.content,
                        onValueChange = { onUpdate(component.copy(content = it)) },
                        label = { Text("Formula") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            item {
                Text("Appearance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    SettingSliderItem(
                        label = "Font Size: ${component.fontSize}",
                        value = component.fontSize.toFloat(),
                        defaultValue = 16f,
                        onValueChange = { onUpdate(component.copy(fontSize = it.toInt())) },
                        valueRange = 8f..120f,
                        onIncrement = { onUpdate(component.copy(fontSize = (component.fontSize + 1).coerceAtMost(120))) },
                        onDecrement = { onUpdate(component.copy(fontSize = (component.fontSize - 1).coerceAtLeast(8))) }
                    )
                    Spacer(Modifier.height(8.dp))
                    Text("Color")
                    ColorPicker(initialColor = component.color, onColorChanged = { onUpdate(component.copy(color = it)) })
                }
            }
        }

        if (component is CustomComponent.Shape) {
            item {
                Text("Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomShapeType.entries.forEach { type ->
                        FilterChip(
                            selected = component.shapeType == type,
                            onClick = { onUpdate(component.copy(shapeType = type)) },
                            label = { Text(type.name.lowercase().replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
            }

            item {
                Text("Dimensions", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    CoordinateControl("Width", component.width, { onUpdate(component.copy(width = it)) }, Modifier.weight(1f))
                    CoordinateControl("Height", component.height, { onUpdate(component.copy(height = it)) }, Modifier.weight(1f))
                }
            }

            if (component.shapeType == CustomShapeType.RECTANGLE) {
                item {
                    SettingSliderItem(
                        label = "Corner Radius: ${component.cornerRadius.toInt()}",
                        value = component.cornerRadius,
                        defaultValue = 0f,
                        onValueChange = { onUpdate(component.copy(cornerRadius = it)) },
                        valueRange = 0f..200f,
                        onIncrement = { onUpdate(component.copy(cornerRadius = (component.cornerRadius + 1f).coerceAtMost(200f))) },
                        onDecrement = { onUpdate(component.copy(cornerRadius = (component.cornerRadius - 1f).coerceAtLeast(0f))) }
                    )
                }
            }

            item {
                Text("Appearance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                ColorPicker(initialColor = component.color, onColorChanged = { onUpdate(component.copy(color = it)) })
            }
        }

        if (component is CustomComponent.Progress) {
            item {
                Text("Data Binding", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text("Formula (e.g. [BATT] or 50)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Spacer(Modifier.height(4.dp))
                    OutlinedTextField(
                        value = component.valueFormula,
                        onValueChange = { onUpdate(component.copy(valueFormula = it)) },
                        label = { Text("Progress Formula") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
            item {
                Text("Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                SettingSwitchItem(
                    title = "Circular Style",
                    checked = component.isCircular,
                    onCheckedChange = { onUpdate(component.copy(isCircular = it)) }
                )
            }
            item {
                Text("Dimensions", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingSliderItem(
                        label = "Size: ${component.size.toInt()}",
                        value = component.size,
                        defaultValue = 100f,
                        onValueChange = { onUpdate(component.copy(size = it)) },
                        valueRange = 10f..400f,
                        onIncrement = { onUpdate(component.copy(size = (component.size + 5f).coerceAtMost(400f))) },
                        onDecrement = { onUpdate(component.copy(size = (component.size - 5f).coerceAtLeast(10f))) }
                    )

                    if (component.isCircular) {
                        SettingSliderItem(
                            label = "Stroke Width: ${component.strokeWidth.toInt()}",
                            value = component.strokeWidth,
                            defaultValue = 10f,
                            onValueChange = { onUpdate(component.copy(strokeWidth = it)) },
                            valueRange = 1f..60f,
                            onIncrement = { onUpdate(component.copy(strokeWidth = (component.strokeWidth + 1f).coerceAtMost(60f))) },
                            onDecrement = { onUpdate(component.copy(strokeWidth = (component.strokeWidth - 1f).coerceAtLeast(1f))) }
                        )
                    }
                }
            }
            item {
                Text("Appearance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    Text("Progress Color")
                    ColorPicker(initialColor = component.color, onColorChanged = { onUpdate(component.copy(color = it)) })
                    Spacer(Modifier.height(16.dp))
                    Text("Track Color")
                    ColorPicker(initialColor = component.trackColor, onColorChanged = { onUpdate(component.copy(trackColor = it)) })
                }
            }
        }

        if (component is CustomComponent.Image) {
            item {
                Text("Image Source", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Button(onClick = onPickImage, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Icon(Icons.Default.PhotoLibrary, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Pick from Gallery")
                }
            }
            item {
                Text("Dimensions", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
                    CoordinateControl("Width", component.width, { onUpdate(component.copy(width = it)) }, Modifier.weight(1f))
                    CoordinateControl("Height", component.height, { onUpdate(component.copy(height = it)) }, Modifier.weight(1f))
                }
            }
            item {
                Text("Appearance", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingSliderItem(
                        label = "Corner Radius: ${component.cornerRadius.toInt()}",
                        value = component.cornerRadius,
                        defaultValue = 0f,
                        onValueChange = { onUpdate(component.copy(cornerRadius = it)) },
                        valueRange = 0f..200f,
                        onIncrement = { onUpdate(component.copy(cornerRadius = (component.cornerRadius + 1f).coerceAtMost(200f))) },
                        onDecrement = { onUpdate(component.copy(cornerRadius = (component.cornerRadius - 1f).coerceAtLeast(0f))) }
                    )
                    SettingSliderItem(
                        label = "Opacity: ${(component.opacity * 100).toInt()}%",
                        value = component.opacity * 100f,
                        defaultValue = 100f,
                        onValueChange = { onUpdate(component.copy(opacity = it / 100f)) },
                        valueRange = 0f..100f,
                        onIncrement = { onUpdate(component.copy(opacity = ((component.opacity * 100f + 5f).coerceAtMost(100f)) / 100f)) },
                        onDecrement = { onUpdate(component.copy(opacity = ((component.opacity * 100f - 5f).coerceAtLeast(0f)) / 100f)) }
                    )
                }
            }
        }

        if (component is CustomComponent.Icon) {
            item {
                Text("Icon Type", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                val iconOptions = listOf("Star", "Music", "Weather", "Alarm", "Settings", "Heart", "Battery", "Play", "Pause", "Next", "Prev")
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(iconOptions.size) { index ->
                            val option = iconOptions[index]
                            FilterChip(
                                selected = component.iconName.equals(option, ignoreCase = true),
                                onClick = { onUpdate(component.copy(iconName = option)) },
                                label = { Text(option) }
                            )
                        }
                    }
                }
            }
            item {
                Text("Dimensions & Color", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SettingSliderItem(
                        label = "Size: ${component.size.toInt()}",
                        value = component.size,
                        defaultValue = 24f,
                        onValueChange = { onUpdate(component.copy(size = it)) },
                        valueRange = 8f..160f,
                        onIncrement = { onUpdate(component.copy(size = (component.size + 2f).coerceAtMost(160f))) },
                        onDecrement = { onUpdate(component.copy(size = (component.size - 2f).coerceAtLeast(8f))) }
                    )
                    Spacer(Modifier.height(4.dp))
                    Text("Color")
                    ColorPicker(initialColor = component.color, onColorChanged = { onUpdate(component.copy(color = it)) })
                }
            }
        }

        item {
            Text("Touch Click Action", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            val currentAction = component.clickAction?.type ?: WidgetActionType.NONE
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val actions = listOf(
                    WidgetActionType.NONE to "None",
                    WidgetActionType.PLAY_PAUSE to "Play / Pause",
                    WidgetActionType.NEXT_TRACK to "Next Track",
                    WidgetActionType.PREV_TRACK to "Prev Track",
                    WidgetActionType.OPEN_SEARCH to "Search",
                    WidgetActionType.OPEN_DRAWER to "App Drawer",
                    WidgetActionType.LAUNCHER_SETTINGS to "Settings"
                )
                androidx.compose.foundation.lazy.LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(actions.size) { index ->
                        val pair = actions[index]
                        FilterChip(
                            selected = currentAction == pair.first,
                            onClick = {
                                val newAction = WidgetClickAction(type = pair.first)
                                onUpdate(when(component) {
                                    is CustomComponent.Text -> component.copy(clickAction = newAction)
                                    is CustomComponent.Shape -> component.copy(clickAction = newAction)
                                    is CustomComponent.Progress -> component.copy(clickAction = newAction)
                                    is CustomComponent.Image -> component.copy(clickAction = newAction)
                                    is CustomComponent.Icon -> component.copy(clickAction = newAction)
                                })
                            },
                            label = { Text(pair.second) }
                        )
                    }
                }
            }
        }

        item {
            Text("Logic Binding", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Column(modifier = Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = component.visibilityFormula ?: "",
                    onValueChange = { onUpdate(when(component) {
                        is CustomComponent.Text -> component.copy(visibilityFormula = it.ifBlank { null })
                        is CustomComponent.Shape -> component.copy(visibilityFormula = it.ifBlank { null })
                        is CustomComponent.Progress -> component.copy(visibilityFormula = it.ifBlank { null })
                        is CustomComponent.Image -> component.copy(visibilityFormula = it.ifBlank { null })
                        is CustomComponent.Icon -> component.copy(visibilityFormula = it.ifBlank { null })
                    }) },
                    label = { Text("Visibility (e.g. HIDE_LOW_BATT)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                if (component !is CustomComponent.Image) {
                    OutlinedTextField(
                        value = when(component) {
                            is CustomComponent.Text -> component.colorFormula
                            is CustomComponent.Shape -> component.colorFormula
                            is CustomComponent.Progress -> component.colorFormula
                            is CustomComponent.Icon -> component.colorFormula
                            else -> null
                        } ?: "",
                        onValueChange = { onUpdate(when(component) {
                            is CustomComponent.Text -> component.copy(colorFormula = it.ifBlank { null })
                            is CustomComponent.Shape -> component.copy(colorFormula = it.ifBlank { null })
                            is CustomComponent.Progress -> component.copy(colorFormula = it.ifBlank { null })
                            is CustomComponent.Icon -> component.copy(colorFormula = it.ifBlank { null })
                            else -> component
                        }) },
                        label = { Text("Color Formula (e.g. BATT_COLOR)") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }

        item {
            Text("Interaction", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            val currentAction = component.clickAction ?: WidgetClickAction()

            var expanded by remember { mutableStateOf(false) }
            val options = WidgetActionType.entries.filter { it != WidgetActionType.NONE }

            Column(modifier = Modifier.padding(top = 8.dp)) {
                Box {
                    OutlinedButton(
                        onClick = { expanded = true },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Action: ${currentAction.type}")
                        Spacer(Modifier.weight(1f))
                        Icon(Icons.Default.ArrowDropDown, null)
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(text = { Text("NONE") }, onClick = {
                            onUpdate(when(component) {
                                is CustomComponent.Text -> component.copy(clickAction = null)
                                is CustomComponent.Shape -> component.copy(clickAction = null)
                                is CustomComponent.Progress -> component.copy(clickAction = null)
                                is CustomComponent.Image -> component.copy(clickAction = null)
                                is CustomComponent.Icon -> component.copy(clickAction = null)
                            })
                            expanded = false
                        })
                        options.forEach { type ->
                            DropdownMenuItem(text = { Text(type.name) }, onClick = {
                                onUpdate(when(component) {
                                    is CustomComponent.Text -> component.copy(clickAction = WidgetClickAction(type = type))
                                    is CustomComponent.Shape -> component.copy(clickAction = WidgetClickAction(type = type))
                                    is CustomComponent.Progress -> component.copy(clickAction = WidgetClickAction(type = type))
                                    is CustomComponent.Image -> component.copy(clickAction = WidgetClickAction(type = type))
                                    is CustomComponent.Icon -> component.copy(clickAction = WidgetClickAction(type = type))
                                })
                                expanded = false
                            })
                        }
                    }
                }

                if (currentAction.type == WidgetActionType.OPEN_APP) {
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = currentAction.value ?: "",
                        onValueChange = { v ->
                            onUpdate(when(component) {
                                is CustomComponent.Text -> component.copy(clickAction = currentAction.copy(value = v))
                                is CustomComponent.Shape -> component.copy(clickAction = currentAction.copy(value = v))
                                is CustomComponent.Progress -> component.copy(clickAction = currentAction.copy(value = v))
                                is CustomComponent.Image -> component.copy(clickAction = currentAction.copy(value = v))
                                is CustomComponent.Icon -> component.copy(clickAction = currentAction.copy(value = v))
                            })
                        },
                        label = { Text("App Package Name") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        }
    }
}
