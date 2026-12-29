package com.voidfullstack.thairadio.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.voidfullstack.thairadio.R
import com.voidfullstack.thairadio.model.PlaybackStatus
import com.voidfullstack.thairadio.model.Station
import com.voidfullstack.thairadio.ui.theme.DeepBroadcastTeal
import com.voidfullstack.thairadio.ui.theme.MintContainer
import com.voidfullstack.thairadio.ui.theme.OnAirCoral
import com.voidfullstack.thairadio.ui.theme.SoftSeafoam

@Composable
fun HeroStudioBanner(
    stationCount: Int,
    modifier: Modifier = Modifier,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_studio_hero_1798519456608)
    } else {
        null
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(24.dp)),
    ) {
        AsyncImage(
            model = R.drawable.img_studio_hero_1798519456608,
            contentDescription = stringResource(R.string.cd_hero_banner),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            DeepBroadcastTeal.copy(alpha = 0.92f),
                            DeepBroadcastTeal.copy(alpha = 0.56f),
                            Color.Transparent,
                        ),
                    ),
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Surface(
                color = DeepBroadcastTeal.copy(alpha = 0.72f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, MintContainer.copy(alpha = 0.35f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    PulsingLiveDot(size = 7.dp, color = OnAirCoral, isAnimating = true)
                    Text(
                        text = stringResource(R.string.live_station_count, stationCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = MintContainer,
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.labelLarge,
                    color = SoftSeafoam,
                )
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.brand_title),
                        style = MaterialTheme.typography.displaySmall,
                        color = Color.White,
                    )
                    Text(
                        text = stringResource(R.string.brand_english),
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(bottom = 5.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun StationArtwork(
    station: Station,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 14.dp,
) {
    val context = LocalContext.current
    val placeholderPainter = painterResource(R.drawable.img_station_placeholder_1798519456376)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(DeepBroadcastTeal),
    ) {
        AsyncImage(
            model = ImageRequest.Builder(context)
                .data(station.localLogoUri)
                .crossfade(true)
                .build(),
            contentDescription = stringResource(R.string.cd_station_logo, station.name),
            placeholder = placeholderPainter,
            error = placeholderPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
fun PulsingLiveDot(
    size: Dp = 8.dp,
    color: Color = OnAirCoral,
    isAnimating: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "live_dot")
    val alpha by transition.animateFloat(
        initialValue = if (isAnimating) 0.45f else 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "live_dot_alpha",
    )
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha)),
    )
}

@Composable
fun LiveEqualizerBars(
    color: Color,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "eq")
    val b1 by transition.animateFloat(
        initialValue = 0.25f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(420), RepeatMode.Reverse),
        label = "b1",
    )
    val b2 by transition.animateFloat(
        initialValue = 0.9f,
        targetValue = 0.22f,
        animationSpec = infiniteRepeatable(tween(340), RepeatMode.Reverse),
        label = "b2",
    )
    val b3 by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.95f,
        animationSpec = infiniteRepeatable(tween(520), RepeatMode.Reverse),
        label = "b3",
    )
    val b4 by transition.animateFloat(
        initialValue = 0.7f,
        targetValue = 0.3f,
        animationSpec = infiniteRepeatable(tween(390), RepeatMode.Reverse),
        label = "b4",
    )

    val levels = if (isPlaying) listOf(b1, b2, b3, b4) else listOf(0.22f, 0.36f, 0.28f, 0.2f)

    Canvas(modifier = modifier) {
        val barCount = levels.size
        val gap = size.width * 0.11f
        val barWidth = (size.width - gap * (barCount - 1)) / barCount
        val radius = CornerRadius(barWidth / 2f, barWidth / 2f)
        levels.forEachIndexed { index, fraction ->
            val barHeight = (size.height * fraction).coerceAtLeast(barWidth)
            val left = index * (barWidth + gap)
            val top = size.height - barHeight
            drawRoundRect(
                color = color,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = radius,
            )
        }
    }
}

@Composable
fun StationCard(
    station: Station,
    isSelected: Boolean,
    isPlaying: Boolean,
    isBuffering: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onFavoriteClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        animationSpec = spring(),
        label = "card_bg",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
        },
        animationSpec = spring(),
        label = "card_border",
    )

    Surface(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("station_card_${station.id}"),
        shape = RoundedCornerShape(20.dp),
        color = containerColor,
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        tonalElevation = if (isSelected) 4.dp else 1.dp,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f),
            ) {
                StationArtwork(
                    station = station,
                    cornerRadius = 14.dp,
                    modifier = Modifier.fillMaxSize(),
                )

                // Format badge at top-left
                Surface(
                    color = DeepBroadcastTeal.copy(alpha = 0.80f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                ) {
                    Text(
                        text = station.type.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MintContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }

                // Favorite button at top-right (48dp touch target)
                IconButton(
                    onClick = onFavoriteClick,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .testTag("favorite_btn_${station.id}"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(DeepBroadcastTeal.copy(alpha = 0.65f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(
                                if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
                            ),
                            tint = if (isFavorite) OnAirCoral else Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }

                // Live indicator overlay when selected
                if (isSelected) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(DeepBroadcastTeal.copy(alpha = 0.88f))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        when {
                            isBuffering -> CircularProgressIndicator(
                                color = MintContainer,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(14.dp),
                            )
                            isPlaying -> LiveEqualizerBars(
                                color = MintContainer,
                                isPlaying = true,
                                modifier = Modifier
                                    .width(18.dp)
                                    .height(14.dp),
                            )
                            else -> PulsingLiveDot(
                                size = 8.dp,
                                color = MintContainer,
                                isAnimating = false,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = station.name,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (isSelected && isPlaying) {
                    PulsingLiveDot(size = 6.dp, color = OnAirCoral, isAnimating = true)
                }
                Text(
                    text = station.freq,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Text(
                    text = "• ${station.category.displayName}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun MiniPlayerBar(
    station: Station,
    playbackStatus: PlaybackStatus,
    onExpand: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPlaying = playbackStatus is PlaybackStatus.Playing
    val isBuffering = playbackStatus is PlaybackStatus.Buffering

    val statusText = when (playbackStatus) {
        PlaybackStatus.Buffering -> stringResource(R.string.status_buffering)
        PlaybackStatus.Playing -> "${station.freq} • ${stringResource(R.string.status_playing)}"
        PlaybackStatus.Paused -> "${station.freq} • ${stringResource(R.string.status_paused)}"
        PlaybackStatus.Stopped -> stringResource(R.string.status_stopped)
        PlaybackStatus.Ended -> stringResource(R.string.status_ended)
        is PlaybackStatus.Error -> stringResource(R.string.status_error)
        PlaybackStatus.Idle -> stringResource(R.string.status_idle)
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mini_player_bar")
            .clickable(onClick = onExpand),
        shape = RoundedCornerShape(22.dp),
        color = DeepBroadcastTeal,
        shadowElevation = 8.dp,
        border = BorderStroke(1.dp, MintContainer.copy(alpha = 0.22f)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 4.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.size(48.dp)) {
                StationArtwork(
                    station = station,
                    cornerRadius = 12.dp,
                    modifier = Modifier.fillMaxSize(),
                )
                if (isPlaying) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(3.dp)
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(DeepBroadcastTeal),
                        contentAlignment = Alignment.Center,
                    ) {
                        PulsingLiveDot(size = 6.dp, color = OnAirCoral, isAnimating = true)
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (playbackStatus is PlaybackStatus.Error) {
                        Color(0xFFFFB4A8)
                    } else {
                        SoftSeafoam
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            IconButton(
                onClick = onPlayPause,
                modifier = Modifier.testTag("mini_player_play_pause"),
            ) {
                when {
                    isBuffering -> CircularProgressIndicator(
                        color = MintContainer,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp),
                    )
                    else -> Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (isPlaying) R.string.action_pause else R.string.action_play
                        ),
                        tint = MintContainer,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            IconButton(
                onClick = onNext,
                modifier = Modifier.testTag("mini_player_next"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.SkipNext,
                    contentDescription = stringResource(R.string.action_next),
                    tint = Color.White,
                    modifier = Modifier.size(24.dp),
                )
            }

            IconButton(
                onClick = onStop,
                modifier = Modifier.testTag("mini_player_stop"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Stop,
                    contentDescription = stringResource(R.string.action_stop),
                    tint = SoftSeafoam,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}
