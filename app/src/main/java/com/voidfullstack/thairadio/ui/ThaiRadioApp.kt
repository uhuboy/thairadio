package com.voidfullstack.thairadio.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Radio
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Radio
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.voidfullstack.thairadio.R
import com.voidfullstack.thairadio.model.AppTab
import com.voidfullstack.thairadio.model.Station
import com.voidfullstack.thairadio.model.StationFilter
import com.voidfullstack.thairadio.ui.components.HeroStudioBanner
import com.voidfullstack.thairadio.ui.components.MiniPlayerBar
import com.voidfullstack.thairadio.ui.components.NowPlayingSheet
import com.voidfullstack.thairadio.ui.components.StationArtwork
import com.voidfullstack.thairadio.ui.components.StationCard

@Composable
fun ThaiRadioApp(
    viewModel: RadioViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var askedNotificationPermission by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { _ ->
        // Playback works with or without notification permission
    }

    val onPlayStationWithNotificationPrompt: (Station) -> Unit = { station ->
        if (
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !askedNotificationPermission &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            askedNotificationPermission = true
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        viewModel.playStation(station)
    }

    BackHandler(enabled = uiState.isNowPlayingSheetOpen) {
        viewModel.closeNowPlayingSheet()
    }
    BackHandler(enabled = !uiState.isNowPlayingSheetOpen && uiState.selectedTab == AppTab.FAVORITES) {
        viewModel.selectTab(AppTab.EXPLORE)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!useRail) {
                    ThaiRadioBottomNav(
                        selectedTab = uiState.selectedTab,
                        favoritesCount = uiState.favoriteIds.size,
                        onSelectTab = viewModel::selectTab,
                    )
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    ThaiRadioNavRail(
                        selectedTab = uiState.selectedTab,
                        onSelectTab = viewModel::selectTab,
                    )
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (uiState.selectedTab) {
                        AppTab.EXPLORE -> ExploreScreen(
                            uiState = uiState,
                            onSearchChange = viewModel::updateSearchQuery,
                            onFilterSelect = viewModel::selectFilter,
                            onStationClick = onPlayStationWithNotificationPrompt,
                            onToggleFavorite = viewModel::toggleFavorite,
                        )
                        AppTab.FAVORITES -> FavoritesScreen(
                            uiState = uiState,
                            onStationClick = onPlayStationWithNotificationPrompt,
                            onToggleFavorite = viewModel::toggleFavorite,
                            onBrowseClick = { viewModel.selectTab(AppTab.EXPLORE) },
                        )
                    }

                    // Docked floating MiniPlayerBar
                    androidx.compose.animation.AnimatedVisibility(
                        visible = uiState.currentStation != null,
                        enter = slideInVertically { it } + fadeIn(),
                        exit = slideOutVertically { it } + fadeOut(),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(horizontal = 12.dp, vertical = 10.dp)
                            .then(if (useRail) Modifier.navigationBarsPadding() else Modifier),
                    ) {
                        uiState.currentStation?.let { station ->
                            MiniPlayerBar(
                                station = station,
                                playbackStatus = uiState.playbackStatus,
                                onExpand = viewModel::openNowPlayingSheet,
                                onPlayPause = viewModel::togglePlayPause,
                                onNext = viewModel::playNextStation,
                                onStop = viewModel::stopPlayback,
                                modifier = Modifier.widthIn(max = 600.dp),
                            )
                        }
                    }
                }
            }
        }

        if (uiState.isNowPlayingSheetOpen && uiState.currentStation != null) {
            val activeStation = uiState.currentStation!!
            NowPlayingSheet(
                station = activeStation,
                playbackStatus = uiState.playbackStatus,
                isFavorite = activeStation.id in uiState.favoriteIds,
                sleepTimerRemainingSeconds = uiState.sleepTimerRemainingSeconds,
                sleepTimerSelectedMinutes = uiState.sleepTimerSelectedMinutes,
                onDismiss = viewModel::closeNowPlayingSheet,
                onPlayPause = viewModel::togglePlayPause,
                onPrevious = viewModel::playPreviousStation,
                onNext = viewModel::playNextStation,
                onStop = viewModel::stopPlayback,
                onRetry = viewModel::retryCurrentStation,
                onToggleFavorite = { viewModel.toggleFavorite(activeStation.id) },
                onSelectSleepTimer = viewModel::setSleepTimer,
            )
        }
    }
}

@Composable
private fun ExploreScreen(
    uiState: RadioUiState,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (StationFilter) -> Unit,
    onStationClick: (Station) -> Unit,
    onToggleFavorite: (String) -> Unit,
) {
    val bottomClearance = if (uiState.currentStation != null) 96.dp else 20.dp

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 156.dp),
        modifier = Modifier
            .fillMaxSize()
            .testTag("explore_station_grid"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomClearance,
        ),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            HeroStudioBanner(stationCount = uiState.allStations.size)
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("clear_search_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.clear_search),
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(18.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("search_input"),
            )
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                items(StationFilter.entries) { filter ->
                    val selected = filter == uiState.selectedFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onFilterSelect(filter) },
                        label = {
                            Text(
                                text = filter.label,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary,
                            containerColor = MaterialTheme.colorScheme.surface,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = MaterialTheme.colorScheme.secondary,
                        ),
                        modifier = Modifier.testTag("filter_chip_${filter.name.lowercase()}"),
                    )
                }
            }
        }

        if (uiState.recentStations.isNotEmpty() && uiState.searchQuery.isBlank() && uiState.selectedFilter == StationFilter.ALL) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.section_recent),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(uiState.recentStations, key = { "recent_${it.id}" }) { station ->
                            RecentStationChip(
                                station = station,
                                isActive = uiState.currentStation?.id == station.id,
                                onClick = { onStationClick(station) },
                            )
                        }
                    }
                }
            }
        }

        item(span = { GridItemSpan(maxLineSpan) }) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (uiState.selectedFilter == StationFilter.ALL) {
                        stringResource(R.string.section_all_stations)
                    } else {
                        uiState.selectedFilter.label
                    },
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = "${uiState.filteredStations.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        if (uiState.filteredStations.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EmptySearchState(
                    onReset = {
                        onSearchChange("")
                        onFilterSelect(StationFilter.ALL)
                    },
                )
            }
        } else {
            items(
                items = uiState.filteredStations,
                key = { it.id },
            ) { station ->
                val isSelected = uiState.currentStation?.id == station.id
                StationCard(
                    station = station,
                    isSelected = isSelected,
                    isPlaying = isSelected && uiState.isPlaying,
                    isBuffering = isSelected && uiState.isBuffering,
                    isFavorite = station.id in uiState.favoriteIds,
                    onClick = { onStationClick(station) },
                    onFavoriteClick = { onToggleFavorite(station.id) },
                )
            }
        }
    }
}

@Composable
private fun FavoritesScreen(
    uiState: RadioUiState,
    onStationClick: (Station) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onBrowseClick: () -> Unit,
) {
    val bottomClearance = if (uiState.currentStation != null) 96.dp else 20.dp

    if (uiState.favoriteStations.isEmpty()) {
        val previewPainter = if (LocalInspectionMode.current) {
            painterResource(R.drawable.img_empty_favorites_1798519455653)
        } else {
            null
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .padding(bottom = bottomClearance),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            AsyncImage(
                model = R.drawable.img_empty_favorites_1798519455653,
                contentDescription = stringResource(R.string.cd_empty_favorites),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 260.dp)
                    .height(190.dp)
                    .clip(RoundedCornerShape(24.dp)),
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.empty_favorites_title),
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.empty_favorites_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(20.dp))
            Button(
                onClick = onBrowseClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier.testTag("browse_stations_btn"),
            ) {
                Text(text = stringResource(R.string.browse_stations))
            }
        }
    } else {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            modifier = Modifier
                .fillMaxSize()
                .testTag("favorites_station_grid"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 18.dp,
                bottom = bottomClearance,
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = stringResource(R.string.tab_favorites),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "${uiState.favoriteStations.size} ${stringResource(R.string.section_saved_stations)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            items(
                items = uiState.favoriteStations,
                key = { "fav_${it.id}" },
            ) { station ->
                val isSelected = uiState.currentStation?.id == station.id
                StationCard(
                    station = station,
                    isSelected = isSelected,
                    isPlaying = isSelected && uiState.isPlaying,
                    isBuffering = isSelected && uiState.isBuffering,
                    isFavorite = true,
                    onClick = { onStationClick(station) },
                    onFavoriteClick = { onToggleFavorite(station.id) },
                )
            }
        }
    }
}

@Composable
private fun RecentStationChip(
    station: Station,
    isActive: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        tonalElevation = 1.dp,
    ) {
        Row(
            modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            StationArtwork(
                station = station,
                cornerRadius = 10.dp,
                modifier = Modifier.size(38.dp),
            )
            Column(modifier = Modifier.widthIn(max = 124.dp)) {
                Text(
                    text = station.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = station.freq,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun EmptySearchState(onReset: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            modifier = Modifier.size(48.dp),
        )
        Text(
            text = stringResource(R.string.empty_search_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.empty_search_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Button(
            onClick = onReset,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
            ),
            modifier = Modifier.testTag("reset_search_btn"),
        ) {
            Text(text = stringResource(R.string.browse_stations))
        }
    }
}

@Composable
private fun ThaiRadioBottomNav(
    selectedTab: AppTab,
    favoritesCount: Int,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp,
    ) {
        AppTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val icon = when (tab) {
                AppTab.EXPLORE -> if (selected) Icons.Rounded.Radio else Icons.Outlined.Radio
                AppTab.FAVORITES -> if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder
            }
            val labelText = if (tab == AppTab.FAVORITES && favoritesCount > 0) {
                "${tab.label} ($favoritesCount)"
            } else {
                tab.label
            }
            NavigationBarItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = labelText,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
            )
        }
    }
}

@Composable
private fun ThaiRadioNavRail(
    selectedTab: AppTab,
    onSelectTab: (AppTab) -> Unit,
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        AppTab.entries.forEach { tab ->
            val selected = tab == selectedTab
            val icon = when (tab) {
                AppTab.EXPLORE -> if (selected) Icons.Rounded.Radio else Icons.Outlined.Radio
                AppTab.FAVORITES -> if (selected) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder
            }
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(tab) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = tab.label,
                    )
                },
                label = {
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelMedium,
                    )
                },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                ),
                modifier = Modifier.testTag("rail_tab_${tab.name.lowercase()}"),
            )
        }
    }
}
