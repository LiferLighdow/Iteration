package com.liferlighdow.iteration.ui.widgets

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.styropyr0.prismal.PrismalBackdrop
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.WidgetDisplayMode
import com.liferlighdow.iteration.ui.glassFallbackColor
import com.liferlighdow.iteration.ui.liquidGlass
import com.liferlighdow.iteration.ui.withGlassShadow
import com.liferlighdow.iteration.viewmodel.MainViewModel
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun DigitalClockWidget(
    displayMode: WidgetDisplayMode,
    modifier: Modifier = Modifier,
    backdrop: PrismalBackdrop? = null,
    isMinusOnePage: Boolean = false,
    drawFrame: Boolean = true
) {
    var time by remember { mutableStateOf(Calendar.getInstance()) }

    val isGlass = displayMode == WidgetDisplayMode.GLASS
    val containerColor = if (isGlass) null else MaterialTheme.colorScheme.secondaryContainer
    val contentColor = when (displayMode) {
        WidgetDisplayMode.GLASS -> Color.White
        WidgetDisplayMode.COLOR -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    LaunchedEffect(Unit) {
        while (true) {
            time = Calendar.getInstance()
            delay(1000)
        }
    }

    val hour = time.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')
    val minute = time.get(Calendar.MINUTE).toString().padStart(2, '0')
    val dayOfWeek = when (time.get(Calendar.DAY_OF_WEEK)) {
        Calendar.SUNDAY -> "SUN"
        Calendar.MONDAY -> "MON"
        Calendar.TUESDAY -> "TUE"
        Calendar.WEDNESDAY -> "WED"
        Calendar.THURSDAY -> "THU"
        Calendar.FRIDAY -> "FRI"
        Calendar.SATURDAY -> "SAT"
        else -> ""
    }
    val month = (time.get(Calendar.MONTH) + 1).toString()
    val day = time.get(Calendar.DAY_OF_MONTH).toString()

    WidgetContainer(
        displayMode = displayMode,
        modifier = modifier,
        containerColor = containerColor,
        backdrop = backdrop,
        isMinusOnePage = isMinusOnePage,
        drawFrame = drawFrame
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$hour:$minute",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 40.sp
                ).withGlassShadow(isGlass),
                color = contentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "$dayOfWeek, $month/$day",
                style = MaterialTheme.typography.labelMedium.withGlassShadow(isGlass),
                color = contentColor.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
fun AnalogClockWidget(
    displayMode: WidgetDisplayMode,
    modifier: Modifier = Modifier,
    backdrop: PrismalBackdrop? = null,
    isMinusOnePage: Boolean = false,
    drawFrame: Boolean = true
) {
    var time by remember { mutableStateOf(Calendar.getInstance()) }

    val isGlass = displayMode == WidgetDisplayMode.GLASS
    val containerColor = if (isGlass) null else MaterialTheme.colorScheme.secondaryContainer
    val contentColor = when (displayMode) {
        WidgetDisplayMode.GLASS -> Color.White
        WidgetDisplayMode.COLOR -> MaterialTheme.colorScheme.onSecondaryContainer
    }
    val secondHandColor = if (displayMode == WidgetDisplayMode.COLOR) MaterialTheme.colorScheme.error else Color.Red

    var lastSecond by remember { mutableIntStateOf(time.get(Calendar.SECOND)) }
    var totalSeconds by remember { mutableIntStateOf(time.get(Calendar.SECOND)) }

    LaunchedEffect(Unit) {
        while (true) {
            val now = Calendar.getInstance()
            val sec = now.get(Calendar.SECOND)
            if (sec != lastSecond) {
                val delta = if (sec > lastSecond) sec - lastSecond else (60 - lastSecond) + sec
                totalSeconds += delta
                lastSecond = sec
            }
            time = now
            delay(1000)
        }
    }

    val animatedSecondAngle by animateFloatAsState(
        targetValue = totalSeconds * 6f,
        animationSpec = spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow),
        label = "SecondHandAngle"
    )

    WidgetContainer(
        displayMode = displayMode,
        modifier = modifier,
        containerColor = containerColor,
        backdrop = backdrop,
        isMinusOnePage = isMinusOnePage,
        drawFrame = drawFrame
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Canvas(modifier = Modifier.size(120.dp)) {
                val radius = size.width / 2f

                // Draw Dial
                drawCircle(
                    color = contentColor.copy(alpha = 0.1f),
                    radius = radius
                )

                // 12 Ticks (Skip where numbers are)
                for (i in 0 until 12) {
                    if (i % 3 == 0) continue
                    val angle = i * 30f
                    rotate(angle) {
                        val tickLength = 8.dp.toPx()
                        drawLine(
                            color = contentColor.copy(alpha = 0.6f),
                            start = Offset(center.x, 0f),
                            end = Offset(center.x, tickLength),
                            strokeWidth = 2.dp.toPx(),
                            cap = StrokeCap.Round
                        )
                    }
                }

                // Hands logic
                val hour = time.get(Calendar.HOUR)
                val minute = time.get(Calendar.MINUTE)

                // Hour Hand
                rotate(hour * 30f + minute * 0.5f) {
                    drawLine(
                        color = contentColor,
                        start = center,
                        end = Offset(center.x, center.y - (radius * 0.5f)),
                        strokeWidth = 4.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Minute Hand
                rotate(minute * 6f) {
                    drawLine(
                        color = contentColor,
                        start = center,
                        end = Offset(center.x, center.y - (radius * 0.75f)),
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Second Hand (帶機械阻尼彈性過場，跨分鐘不倒轉)
                rotate(animatedSecondAngle) {
                    drawLine(
                        color = secondHandColor,
                        start = center,
                        end = Offset(center.x, center.y - (radius * 0.85f)),
                        strokeWidth = 1.5.dp.toPx(),
                        cap = StrokeCap.Round
                    )
                }

                // Center Pin
                drawCircle(color = contentColor, radius = 4.dp.toPx())
            }

            // 4 Numbers (12, 3, 6, 9)
            Text(stringResource(R.string.clock_12), modifier = Modifier.align(Alignment.TopCenter).padding(top = 18.dp), color = contentColor, style = MaterialTheme.typography.labelSmall.withGlassShadow(isGlass))
            Text(stringResource(R.string.clock_6), modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 18.dp), color = contentColor, style = MaterialTheme.typography.labelSmall.withGlassShadow(isGlass))
            Text(stringResource(R.string.clock_3), modifier = Modifier.align(Alignment.CenterEnd).padding(end = 18.dp), color = contentColor, style = MaterialTheme.typography.labelSmall.withGlassShadow(isGlass))
            Text(stringResource(R.string.clock_9), modifier = Modifier.align(Alignment.CenterStart).padding(start = 18.dp), color = contentColor, style = MaterialTheme.typography.labelSmall.withGlassShadow(isGlass))
        }
    }
}
