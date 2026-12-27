package com.liferlighdow.iteration.ui.widgets

import android.content.Context
import android.content.Intent
import android.media.AudioManager
import android.view.KeyEvent
import android.widget.Toast
import com.liferlighdow.iteration.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.styropyr0.prismal.PrismalBackdrop
import com.liferlighdow.iteration.data.CustomComponent
import com.liferlighdow.iteration.data.CustomShapeType
import com.liferlighdow.iteration.data.WidgetActionType
import com.liferlighdow.iteration.data.WidgetClickAction
import com.liferlighdow.iteration.data.WidgetDisplayMode
import com.liferlighdow.iteration.data.WidgetModel
import com.liferlighdow.iteration.data.WidgetType
import com.liferlighdow.iteration.utils.WidgetParser
import com.liferlighdow.iteration.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.util.Locale

val TriangleShape = GenericShape { size, _ ->
    moveTo(size.width / 2f, 0f)
    lineTo(size.width, size.height)
    lineTo(0f, size.height)
    close()
}

@Composable
fun CustomWidget(
    widget: WidgetModel,
    modifier: Modifier = Modifier,
    backdrop: PrismalBackdrop? = null,
    isMinusOnePage: Boolean = false,
    onLongClick: (() -> Unit)? = null,
    drawFrame: Boolean = true,
    selectedComponentId: String? = null,
    showGrid: Boolean = false,
    onSelectComponent: ((CustomComponent) -> Unit)? = null,
    workshopComponentModifier: ((CustomComponent) -> Modifier)? = null
) {
    val type = widget.type as? WidgetType.Custom ?: return
    val context = LocalContext.current
    
    var tick by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while(true) {
            tick = System.currentTimeMillis()
            delay(1000 * 60)
        }
    }

    val displayMode = widget.displayMode
    val containerColor = if (displayMode == WidgetDisplayMode.GLASS) null else MaterialTheme.colorScheme.surfaceVariant

    val aspectRatio = if (type.size == "4x2") 2f else 1f
    val gridColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
    val isWorkshop = workshopComponentModifier != null

    val containerModifier = if (isWorkshop) {
        modifier
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(24.dp)
            )
    } else {
        modifier
    }

    WidgetContainer(
        displayMode = displayMode,
        modifier = containerModifier,
        aspectRatio = aspectRatio,
        containerColor = containerColor,
        backdrop = backdrop,
        isMinusOnePage = isMinusOnePage,
        drawFrame = drawFrame
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = type.globalScale
                    scaleY = type.globalScale
                    translationX = type.globalX.dp.toPx()
                    translationY = type.globalY.dp.toPx()
                },
            contentAlignment = Alignment.Center
        ) {
            if (showGrid) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val stepPx = 16.dp.toPx()
                    val strokeWidthPx = 1.dp.toPx()
                    val pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f)

                    var x = stepPx
                    while (x < size.width) {
                        drawLine(
                            color = gridColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = strokeWidthPx,
                            pathEffect = pathEffect
                        )
                        x += stepPx
                    }
                    var y = stepPx
                    while (y < size.height) {
                        drawLine(
                            color = gridColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = strokeWidthPx,
                            pathEffect = pathEffect
                        )
                        y += stepPx
                    }
                }
            }

            key(tick) {
                type.components.forEach { comp ->
                    val isVisible = remember(comp.isVisible, comp.visibilityFormula, tick) {
                        WidgetParser.parseVisibility(comp.visibilityFormula, comp.isVisible, context)
                    }
                    
                    if (isVisible) {
                        val isSelected = selectedComponentId == comp.id
                        CustomComponentRenderer(
                            component = comp,
                            isSelected = isSelected,
                            modifier = workshopComponentModifier?.invoke(comp) ?: Modifier,
                            onLongClick = onLongClick,
                            onSelect = { onSelectComponent?.invoke(comp) }
                        ) { action ->
                            handleWidgetClick(action, context)
                        }
                    }
                }
            }

            if (isWorkshop) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f),
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${type.size} Limit",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

fun handleWidgetClick(action: WidgetClickAction?, context: Context) {
    if (action == null || action.type == WidgetActionType.NONE) return
    
    when (action.type) {
        WidgetActionType.OPEN_APP -> {
            action.value?.let { pkg ->
                val intent = context.packageManager.getLaunchIntentForPackage(pkg)
                if (intent != null) {
                    context.startActivity(intent)
                } else {
                    Toast.makeText(context, context.getString(R.string.toast_app_not_found, pkg), Toast.LENGTH_SHORT).show()
                }
            }
        }
        WidgetActionType.OPEN_SEARCH -> {
            context.sendBroadcast(Intent("com.liferlighdow.iteration.ACTION_OPEN_SEARCH"))
        }
        WidgetActionType.OPEN_DRAWER -> {
            context.sendBroadcast(Intent("com.liferlighdow.iteration.ACTION_OPEN_DRAWER"))
        }
        WidgetActionType.LAUNCHER_SETTINGS -> {
            val intent = Intent(context, com.liferlighdow.iteration.SettingsActivity::class.java)
            context.startActivity(intent)
        }
        WidgetActionType.PLAY_PAUSE -> {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE))
        }
        WidgetActionType.NEXT_TRACK -> {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_NEXT))
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_NEXT))
        }
        WidgetActionType.PREV_TRACK -> {
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_MEDIA_PREVIOUS))
            audioManager?.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_MEDIA_PREVIOUS))
        }
        else -> {}
    }
}

@Composable
fun CustomComponentRenderer(
    component: CustomComponent,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    onSelect: (() -> Unit)? = null,
    onClick: (WidgetClickAction?) -> Unit
) {
    val context = LocalContext.current
    val color = remember(component, context) {
        val baseColor = when (component) {
            is CustomComponent.Text -> component.color
            is CustomComponent.Shape -> component.color
            is CustomComponent.Progress -> component.color
            is CustomComponent.Image -> 0
            is CustomComponent.Icon -> component.color
        }
        val formula = when (component) {
            is CustomComponent.Text -> component.colorFormula
            is CustomComponent.Shape -> component.colorFormula
            is CustomComponent.Progress -> component.colorFormula
            is CustomComponent.Image -> null
            is CustomComponent.Icon -> component.colorFormula
        }
        WidgetParser.parseColor(formula, baseColor, context)
    }

    val selectionBorderModifier = if (isSelected) {
        Modifier
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
            .padding(4.dp)
    } else {
        Modifier
    }

    val finalPointerModifier = if (modifier == Modifier) {
        Modifier.pointerInput(component.id, component.clickAction) {
            detectTapGestures(
                onTap = {
                    onSelect?.invoke()
                    if (component.clickAction != null && component.clickAction?.type != WidgetActionType.NONE) {
                        onClick(component.clickAction)
                    }
                },
                onLongPress = {
                    onLongClick?.invoke()
                }
            )
        }
    } else {
        modifier
    }

    Box(
        modifier = Modifier
            .offset(x = component.x.dp, y = component.y.dp)
            .then(selectionBorderModifier)
            .then(finalPointerModifier),
        contentAlignment = Alignment.Center
    ) {
        when (component) {
            is CustomComponent.Text -> {
                val parsedText = remember(component.content) {
                    WidgetParser.parseText(component.content, context)
                }
                Text(
                    text = parsedText,
                    fontSize = component.fontSize.sp,
                    color = Color(color)
                )
            }
            is CustomComponent.Shape -> {
                val shape = when (component.shapeType) {
                    CustomShapeType.RECTANGLE -> RoundedCornerShape(component.cornerRadius.dp)
                    CustomShapeType.CIRCLE -> androidx.compose.foundation.shape.CircleShape
                    CustomShapeType.TRIANGLE -> TriangleShape
                }
                Box(
                    modifier = Modifier
                        .size(component.width.dp, component.height.dp)
                        .background(Color(color), shape)
                )
            }
            is CustomComponent.Progress -> {
                val progressValue = remember(component.valueFormula) {
                    WidgetParser.parseValue(component.valueFormula, context)
                }
                if (component.isCircular) {
                    CircularProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier.size(component.size.dp),
                        color = Color(color),
                        trackColor = Color(component.trackColor),
                        strokeWidth = component.strokeWidth.dp
                    )
                } else {
                    LinearProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier.width(component.size.dp),
                        color = Color(color),
                        trackColor = Color(component.trackColor),
                        strokeCap = androidx.compose.ui.graphics.StrokeCap.Round
                    )
                }
            }
            is CustomComponent.Image -> {
                AsyncImage(
                    model = component.uri,
                    contentDescription = null,
                    modifier = Modifier
                        .size(component.width.dp, component.height.dp)
                        .clip(RoundedCornerShape(component.cornerRadius.dp))
                        .graphicsLayer { alpha = component.opacity },
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            }
            is CustomComponent.Icon -> {
                val vector = when (component.iconName.lowercase(Locale.ROOT)) {
                    "music" -> Icons.Default.MusicNote
                    "weather" -> Icons.Default.WbSunny
                    "alarm" -> Icons.Default.AccessTime
                    "settings" -> Icons.Default.Settings
                    "heart" -> Icons.Default.Favorite
                    "battery" -> Icons.Default.BatteryChargingFull
                    "play" -> Icons.Default.PlayArrow
                    "pause" -> Icons.Default.Pause
                    "next" -> Icons.Default.SkipNext
                    "prev" -> Icons.Default.SkipPrevious
                    else -> Icons.Default.Star
                }
                Icon(
                    imageVector = vector,
                    contentDescription = null,
                    tint = Color(color),
                    modifier = Modifier.size(component.size.dp)
                )
            }
        }
    }
}
