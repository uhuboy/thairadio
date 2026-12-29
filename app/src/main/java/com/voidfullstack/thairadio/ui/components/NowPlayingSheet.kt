package com.voidfullstack.thairadio.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.voidfullstack.thairadio.R
import com.voidfullstack.thairadio.model.PlaybackStatus
import com.voidfullstack.thairadio.model.Station
import com.voidfullstack.thairadio.ui.theme.DeepBroadcastTeal
import com.voidfullstack.thairadio.ui.theme.MintContainer
import com.voidfullstack.thairadio.ui.theme.OnAirCoral
import com.voidfullstack.thairadio.ui.theme.SoftSeafoam

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingSheet(
    station: Station,
    playbackStatus: PlaybackStatus,
    isFavorite: Boolean,
    sleepTimerRemainingSeconds: Int?,
    sleepTimerSelectedMinutes: Int?,
    onDismiss: () -> Unit,
    onPlayPause: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onToggleFavorite: () -> Unit,
    onSelectSleepTimer: (Int?) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isPlaying = playbackStatus is PlaybackStatus.Playing
    val isBuffering = playbackStatus is PlaybackStatus.Buffering
    val isError = playbackStatus is PlaybackStatus.Error

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = DeepBroadcastTeal,
        contentColor = Color.White,
        dragHandle = null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Sheet top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("sheet_close_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.action_close),
                        tint = SoftSeafoam,
                        modifier = Modifier.size(28.dp),
                    )
                }

                Surface(
                    color = Color.White.copy(alpha = 0.08f),
                    shape = RoundedCornerShape(50),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (isPlaying) {
                            PulsingLiveDot(size = 7.dp, color = OnAirCoral, isAnimating = true)
                        }
                        Text(
                            text = stringResource(R.string.now_playing_label),
                            style = MaterialTheme.typography.labelLarge,
                            color = SoftSeafoam,
                        )
                    }
                }

                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier.testTag("sheet_favorite_btn"),
                ) {
                    Icon(
                        imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(
                            if (isFavorite) R.string.action_favorite_remove else R.string.action_favorite_add
                        ),
                        tint = if (isFavorite) OnAirCoral else Color.White,
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Pulsing broadcast ring artwork
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center,
            ) {
                BroadcastPulseRings(
                    isPlaying = isPlaying,
                    color = MintContainer,
                    modifier = Modifier.size(240.dp),
                )
                StationArtwork(
                    station = station,
                    cornerRadius = 28.dp,
                    modifier = Modifier.size(180.dp),
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Station metadata
            Text(
                text = station.name,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MetadataPill(text = station.freq)
                MetadataPill(text = station.category.displayName)
                MetadataPill(text = station.type.label)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Equalizer + live status line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LiveEqualizerBars(
                    color = if (isError) OnAirCoral else MintContainer,
                    isPlaying = isPlaying,
                    modifier = Modifier
                        .width(22.dp)
                        .height(16.dp),
                )
                Text(
                    text = when (playbackStatus) {
                        PlaybackStatus.Buffering -> stringResource(R.string.status_buffering)
                        PlaybackStatus.Playing -> stringResource(R.string.status_playing)
                        PlaybackStatus.Paused -> stringResource(R.string.status_paused)
                        PlaybackStatus.Stopped -> stringResource(R.string.status_stopped)
                        PlaybackStatus.Ended -> stringResource(R.string.status_ended)
                        is PlaybackStatus.Error -> stringResource(R.string.status_error)
                        PlaybackStatus.Idle -> stringResource(R.string.status_idle)
                    },
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isError) Color(0xFFFFB4A8) else SoftSeafoam,
                )
            }

            if (isError) {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onRetry,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MintContainer,
                        contentColor = DeepBroadcastTeal,
                    ),
                    modifier = Modifier.testTag("sheet_retry_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.action_retry))
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Playback controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("sheet_prev_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = stringResource(R.string.action_previous),
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }

                Surface(
                    onClick = onPlayPause,
                    shape = CircleShape,
                    color = MintContainer,
                    contentColor = DeepBroadcastTeal,
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .size(72.dp)
                        .testTag("sheet_play_pause_btn"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        when {
                            isBuffering -> CircularProgressIndicator(
                                color = DeepBroadcastTeal,
                                strokeWidth = 3.dp,
                                modifier = Modifier.size(28.dp),
                            )
                            else -> Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(
                                    if (isPlaying) R.string.action_pause else R.string.action_play
                                ),
                                modifier = Modifier.size(38.dp),
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("sheet_next_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = stringResource(R.string.action_next),
                        tint = Color.White,
                        modifier = Modifier.size(34.dp),
                    )
                }

                IconButton(
                    onClick = onStop,
                    modifier = Modifier.testTag("sheet_stop_btn"),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center,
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

            Spacer(modifier = Modifier.height(24.dp))

            // Sleep timer section
            Surface(
                color = Color.White.copy(alpha = 0.06f),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MintContainer.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Bedtime,
                                contentDescription = null,
                                tint = MintContainer,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = stringResource(R.string.sleep_timer_title),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White,
                            )
                        }
                        if (sleepTimerRemainingSeconds != null) {
                            Text(
                                text = stringResource(
                                    R.string.sleep_timer_remaining,
                                    formatDuration(sleepTimerRemainingSeconds),
                                ),
                                style = MaterialTheme.typography.labelLarge,
                                color = MintContainer,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val timerOptions = listOf(null, 15, 30, 60)
                        timerOptions.forEach { mins ->
                            val selected = sleepTimerSelectedMinutes == mins
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectSleepTimer(mins) },
                                label = {
                                    Text(
                                        text = if (mins == null) {
                                            stringResource(R.string.sleep_timer_off)
                                        } else {
                                            stringResource(R.string.sleep_timer_minutes, mins)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        maxLines = 1,
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MintContainer,
                                    selectedLabelColor = DeepBroadcastTeal,
                                    containerColor = Color.Transparent,
                                    labelColor = SoftSeafoam,
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MintContainer.copy(alpha = 0.25f),
                                    selectedBorderColor = MintContainer,
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("sleep_timer_${mins ?: "off"}"),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun MetadataPill(text: String) {
    Surface(
        color = Color.White.copy(alpha = 0.10f),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, MintContainer.copy(alpha = 0.20f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = MintContainer,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

@Composable
private fun BroadcastPulseRings(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "rings")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring_pulse",
    )

    Canvas(modifier = modifier) {
        val baseRadius = size.minDimension * 0.37f
        val maxExtra = size.minDimension * 0.12f
        if (isPlaying) {
            for (i in 0..1) {
                val p = (pulse + i * 0.5f) % 1f
                val radius = baseRadius + maxExtra * p
                val alpha = (1f - p) * 0.35f
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = radius,
                    style = Stroke(width = 2.dp.toPx()),
                )
            }
        } else {
            drawCircle(
                color = color.copy(alpha = 0.16f),
                radius = baseRadius + 4.dp.toPx(),
                style = Stroke(width = 1.5.dp.toPx()),
            )
        }
    }
}

private fun formatDuration(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%02d:%02d".format(minutes, seconds)
}
