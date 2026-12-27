package com.liferlighdow.iteration.ui.widgets

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import android.content.Intent
import androidx.lifecycle.viewmodel.compose.viewModel
import com.styropyr0.prismal.PrismalBackdrop
import com.liferlighdow.iteration.R
import com.liferlighdow.iteration.data.WidgetDisplayMode
import com.liferlighdow.iteration.data.WidgetModel
import com.liferlighdow.iteration.data.WidgetType
import com.liferlighdow.iteration.service.NotificationService
import com.liferlighdow.iteration.ui.glassFallbackColor
import com.liferlighdow.iteration.ui.liquidGlass
import com.liferlighdow.iteration.ui.withGlassShadow
import com.liferlighdow.iteration.viewmodel.MainViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MusicWidget(
    widget: WidgetModel,
    displayMode: WidgetDisplayMode,
    modifier: Modifier = Modifier,
    backdrop: PrismalBackdrop? = null,
    isMinusOnePage: Boolean = false,
    drawFrame: Boolean = true,
    onLongClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val mediaInfo by NotificationService.currentMedia.collectAsState()
    val musicType = widget.type as? WidgetType.Music
    val isWide = musicType?.isWide ?: false

    val clickModifier = modifier.combinedClickable(
        onClick = {
            val targetPkg = musicType?.targetPackage ?: mediaInfo?.packageName
            if (!targetPkg.isNullOrEmpty()) {
                try {
                    val intent = context.packageManager.getLaunchIntentForPackage(targetPkg)?.apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    if (intent != null) {
                        context.startActivity(intent)
                    }
                } catch (e: Exception) {}
            }
        },
        onLongClick = onLongClick
    )

    if (isWide) {
        WideMusicWidget(displayMode, clickModifier, backdrop, isMinusOnePage, drawFrame)
    } else {
        StandardMusicWidget(displayMode, clickModifier, backdrop, isMinusOnePage, drawFrame)
    }
}

@Composable
fun StandardMusicWidget(
    displayMode: WidgetDisplayMode,
    modifier: Modifier = Modifier,
    backdrop: PrismalBackdrop? = null,
    isMinusOnePage: Boolean = false,
    drawFrame: Boolean = true
) {
    val mediaInfo by NotificationService.currentMedia.collectAsState()

    val isGlass = displayMode == WidgetDisplayMode.GLASS
    val containerColor = if (isGlass) null else MaterialTheme.colorScheme.secondaryContainer
    val contentColor = when (displayMode) {
        WidgetDisplayMode.GLASS -> Color.White
        WidgetDisplayMode.COLOR -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    WidgetContainer(
        displayMode = displayMode,
        modifier = modifier,
        containerColor = containerColor,
        backdrop = backdrop,
        isMinusOnePage = isMinusOnePage,
        drawFrame = drawFrame
    ) {
        // Background Album Art
        mediaInfo?.albumArt?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(if (displayMode == WidgetDisplayMode.GLASS) 20.dp else 40.dp)
                    .graphicsLayer(alpha = 0.3f),
                contentScale = ContentScale.Crop
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = mediaInfo?.title ?: stringResource(R.string.no_music_playing),
                    style = MaterialTheme.typography.titleSmall.withGlassShadow(isGlass),
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = mediaInfo?.artist ?: stringResource(R.string.unknown_artist),
                    style = MaterialTheme.typography.labelSmall.withGlassShadow(isGlass),
                    color = contentColor.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(contentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = mediaInfo?.albumArt,
                    animationSpec = tween(300),
                    label = "StdAlbumArt"
                ) { art ->
                    if (art != null) {
                        Image(
                            bitmap = art.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, tint = contentColor.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { NotificationService.sendMediaCommand("previous") }) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = stringResource(R.string.previous), tint = contentColor)
                }
                FilledTonalIconButton(
                    onClick = { NotificationService.sendMediaCommand("play_pause") },
                    modifier = Modifier.size(44.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (displayMode == WidgetDisplayMode.GLASS) glassFallbackColor(
                            0.3f
                        ) else MaterialTheme.colorScheme.primary
                    )
                ) {
                    AnimatedContent(
                        targetState = mediaInfo?.isPlaying == true,
                        transitionSpec = {
                            (scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(120)))
                                .togetherWith(scaleOut(targetScale = 0.6f) + fadeOut(tween(100)))
                        },
                        label = "StdPlayPause"
                    ) { isPlaying ->
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = stringResource(R.string.play_pause),
                            tint = if (displayMode == WidgetDisplayMode.GLASS) Color.White else MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                IconButton(onClick = { NotificationService.sendMediaCommand("next") }) {
                    Icon(Icons.Default.SkipNext, contentDescription = stringResource(R.string.next), tint = contentColor)
                }
            }
        }
    }
}

@Composable
fun WideMusicWidget(
    displayMode: WidgetDisplayMode,
    modifier: Modifier = Modifier,
    backdrop: PrismalBackdrop? = null,
    isMinusOnePage: Boolean = false,
    drawFrame: Boolean = true
) {
    val mediaInfo by NotificationService.currentMedia.collectAsState()

    val isGlass = displayMode == WidgetDisplayMode.GLASS
    val containerColor = if (isGlass) null else MaterialTheme.colorScheme.secondaryContainer
    val contentColor = when (displayMode) {
        WidgetDisplayMode.GLASS -> Color.White
        WidgetDisplayMode.COLOR -> MaterialTheme.colorScheme.onSecondaryContainer
    }

    WidgetContainer(
        displayMode = displayMode,
        modifier = modifier,
        aspectRatio = 2f,
        containerColor = containerColor,
        backdrop = backdrop,
        isMinusOnePage = isMinusOnePage,
        drawFrame = drawFrame
    ) {
        // Background Album Art
        mediaInfo?.albumArt?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxSize()
                    .blur(if (displayMode == WidgetDisplayMode.GLASS) 20.dp else 40.dp)
                    .graphicsLayer(alpha = 0.3f),
                contentScale = ContentScale.Crop
            )
        }

        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Album Art on the left
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(contentColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Crossfade(
                    targetState = mediaInfo?.albumArt,
                    animationSpec = tween(300),
                    label = "WideAlbumArt"
                ) { art ->
                    if (art != null) {
                        Image(
                            bitmap = art.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.MusicNote, contentDescription = null, modifier = Modifier.size(48.dp), tint = contentColor.copy(alpha = 0.5f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Info and Controls on the right
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = mediaInfo?.title ?: stringResource(R.string.no_music_playing),
                        style = MaterialTheme.typography.titleMedium.withGlassShadow(isGlass),
                        color = contentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = mediaInfo?.artist ?: stringResource(R.string.unknown_artist),
                        style = MaterialTheme.typography.bodyMedium.withGlassShadow(isGlass),
                        color = contentColor.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { NotificationService.sendMediaCommand("previous") }) {
                        Icon(Icons.Default.SkipPrevious, contentDescription = stringResource(R.string.previous), tint = contentColor, modifier = Modifier.size(32.dp))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    FilledTonalIconButton(
                        onClick = { NotificationService.sendMediaCommand("play_pause") },
                        modifier = Modifier.size(56.dp),
                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                            containerColor = if (displayMode == WidgetDisplayMode.GLASS) glassFallbackColor(
                                0.3f
                            ) else MaterialTheme.colorScheme.primary
                        )
                    ) {
                        AnimatedContent(
                            targetState = mediaInfo?.isPlaying == true,
                            transitionSpec = {
                                (scaleIn(initialScale = 0.6f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)) + fadeIn(tween(120)))
                                    .togetherWith(scaleOut(targetScale = 0.6f) + fadeOut(tween(100)))
                            },
                            label = "WidePlayPause"
                        ) { isPlaying ->
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = stringResource(R.string.play_pause),
                                modifier = Modifier.size(32.dp),
                                tint = if (displayMode == WidgetDisplayMode.GLASS) Color.White else MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = { NotificationService.sendMediaCommand("next") }) {
                        Icon(Icons.Default.SkipNext, contentDescription = stringResource(R.string.next), tint = contentColor, modifier = Modifier.size(32.dp))
                    }
                }
            }
        }
    }
}
