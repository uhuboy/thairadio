package com.voidfullstack.thairadio.ui

import android.app.Application
import android.content.ComponentName
import android.net.Uri
import android.os.Bundle
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.voidfullstack.thairadio.data.RadioPreferencesRepository
import com.voidfullstack.thairadio.data.ThaiRadioCatalog
import com.voidfullstack.thairadio.model.AppTab
import com.voidfullstack.thairadio.model.PlaybackStatus
import com.voidfullstack.thairadio.model.Station
import com.voidfullstack.thairadio.model.StationCategory
import com.voidfullstack.thairadio.model.StationFilter
import com.voidfullstack.thairadio.model.StreamType
import com.voidfullstack.thairadio.service.RadioService
import com.google.common.util.concurrent.ListenableFuture
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RadioUiState(
    val selectedTab: AppTab = AppTab.EXPLORE,
    val searchQuery: String = "",
    val selectedFilter: StationFilter = StationFilter.ALL,
    val allStations: List<Station> = ThaiRadioCatalog.stations,
    val filteredStations: List<Station> = ThaiRadioCatalog.stations,
    val favoriteIds: Set<String> = emptySet(),
    val favoriteStations: List<Station> = emptyList(),
    val recentStations: List<Station> = emptyList(),
    val currentStation: Station? = null,
    val playbackStatus: PlaybackStatus = PlaybackStatus.Idle,
    val isNowPlayingSheetOpen: Boolean = false,
    val sleepTimerRemainingSeconds: Int? = null,
    val sleepTimerSelectedMinutes: Int? = null,
) {
    val isPlaying: Boolean
        get() = playbackStatus is PlaybackStatus.Playing

    val isBuffering: Boolean
        get() = playbackStatus is PlaybackStatus.Buffering
}

private data class LocalUiSlice(
    val selectedTab: AppTab = AppTab.EXPLORE,
    val searchQuery: String = "",
    val selectedFilter: StationFilter = StationFilter.ALL,
    val currentStation: Station? = null,
    val playbackStatus: PlaybackStatus = PlaybackStatus.Idle,
    val isNowPlayingSheetOpen: Boolean = false,
    val sleepTimerRemainingSeconds: Int? = null,
    val sleepTimerSelectedMinutes: Int? = null,
)

class RadioViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = RadioPreferencesRepository(application)
    private val localState = MutableStateFlow(LocalUiSlice())
    private val stationById = ThaiRadioCatalog.stations.associateBy { it.id }

    private var controllerFuture: ListenableFuture<MediaController>? = null
    private var mediaController: MediaController? = null
    private var sleepTimerJob: Job? = null
    private var userRequestedStop = false

    val uiState: StateFlow<RadioUiState> = combine(
        localState,
        prefsRepo.favoriteIds,
        prefsRepo.recentIds,
    ) { local, favIds, recentIds ->
        val filtered = filterStations(
            stations = ThaiRadioCatalog.stations,
            query = local.searchQuery,
            filter = local.selectedFilter,
        )
        val favStations = ThaiRadioCatalog.stations.filter { it.id in favIds }
        val recents = recentIds.mapNotNull { stationById[it] }

        RadioUiState(
            selectedTab = local.selectedTab,
            searchQuery = local.searchQuery,
            selectedFilter = local.selectedFilter,
            allStations = ThaiRadioCatalog.stations,
            filteredStations = filtered,
            favoriteIds = favIds,
            favoriteStations = favStations,
            recentStations = recents,
            currentStation = local.currentStation,
            playbackStatus = local.playbackStatus,
            isNowPlayingSheetOpen = local.isNowPlayingSheetOpen,
            sleepTimerRemainingSeconds = local.sleepTimerRemainingSeconds,
            sleepTimerSelectedMinutes = local.sleepTimerSelectedMinutes,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = RadioUiState(),
    )

    private val playerListener = object : Player.Listener {
        override fun onPlaybackStateChanged(playbackState: Int) {
            syncPlaybackState()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            syncPlaybackState()
        }

        override fun onPlayerError(error: PlaybackException) {
            localState.update {
                it.copy(playbackStatus = PlaybackStatus.Error(error.localizedMessage))
            }
        }
    }

    init {
        connectToService()
    }

    private fun connectToService() {
        val context = getApplication<Application>()
        val token = SessionToken(context, ComponentName(context, RadioService::class.java))
        controllerFuture = MediaController.Builder(context, token).buildAsync().also { future ->
            future.addListener(
                {
                    try {
                        val controller = future.get()
                        mediaController = controller
                        controller.addListener(playerListener)
                        restoreActiveStationFromController(controller)
                        syncPlaybackState()
                    } catch (_: Exception) {
                        localState.update { it.copy(playbackStatus = PlaybackStatus.Error()) }
                    }
                },
                MoreExecutors.directExecutor(),
            )
        }
    }

    private fun restoreActiveStationFromController(controller: MediaController) {
        val stationId = controller.currentMediaItem?.mediaMetadata?.extras?.getString(EXTRA_STATION_ID)
        val matched = stationId?.let { stationById[it] }
        if (matched != null) {
            localState.update { it.copy(currentStation = matched) }
        }
    }

    private fun syncPlaybackState() {
        val controller = mediaController ?: return
        val newStatus = when (controller.playbackState) {
            Player.STATE_BUFFERING -> PlaybackStatus.Buffering
            Player.STATE_READY -> if (controller.isPlaying) {
                userRequestedStop = false
                PlaybackStatus.Playing
            } else {
                PlaybackStatus.Paused
            }
            Player.STATE_ENDED -> PlaybackStatus.Ended
            Player.STATE_IDLE -> if (userRequestedStop) PlaybackStatus.Stopped else PlaybackStatus.Idle
            else -> PlaybackStatus.Idle
        }
        localState.update { it.copy(playbackStatus = newStatus) }
    }

    fun selectTab(tab: AppTab) {
        localState.update { it.copy(selectedTab = tab) }
    }

    fun updateSearchQuery(query: String) {
        localState.update { it.copy(searchQuery = query) }
    }

    fun selectFilter(filter: StationFilter) {
        localState.update { it.copy(selectedFilter = filter) }
    }

    fun openNowPlayingSheet() {
        if (localState.value.currentStation != null) {
            localState.update { it.copy(isNowPlayingSheetOpen = true) }
        }
    }

    fun closeNowPlayingSheet() {
        localState.update { it.copy(isNowPlayingSheetOpen = false) }
    }

    fun toggleFavorite(stationId: String) {
        viewModelScope.launch {
            prefsRepo.toggleFavorite(stationId)
        }
    }

    fun playStation(station: Station) {
        userRequestedStop = false
        localState.update {
            it.copy(
                currentStation = station,
                playbackStatus = PlaybackStatus.Buffering,
            )
        }
        viewModelScope.launch {
            prefsRepo.recordRecent(station.id)
        }

        val controller = mediaController
        if (controller == null) {
            connectToService()
            return
        }

        val extras = Bundle().apply {
            putString(EXTRA_STATION_ID, station.id)
        }
        val artworkBytes = runCatching {
            getApplication<Application>().assets.open(station.localLogoAssetPath).use { it.readBytes() }
        }.getOrNull()

        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(station.name)
            .setArtist(station.freq)
            .setExtras(extras)

        if (artworkBytes != null) {
            metadataBuilder.setArtworkData(artworkBytes, MediaMetadata.PICTURE_TYPE_FRONT_COVER)
        } else {
            metadataBuilder.setArtworkUri(Uri.parse(station.logoUrl))
        }

        val metadata = metadataBuilder.build()

        val mediaItem = MediaItem.Builder()
            .setMediaId(station.id)
            .setUri(station.streamUrl)
            .setMediaMetadata(metadata)
            .build()

        controller.setMediaItem(mediaItem)
        controller.prepare()
        controller.play()
    }

    fun togglePlayPause() {
        val current = localState.value.currentStation ?: return
        val controller = mediaController ?: run {
            playStation(current)
            return
        }
        when {
            controller.isPlaying -> controller.pause()
            controller.playbackState == Player.STATE_READY -> controller.play()
            else -> playStation(current)
        }
    }

    fun retryCurrentStation() {
        localState.value.currentStation?.let { playStation(it) }
    }

    fun stopPlayback() {
        userRequestedStop = true
        mediaController?.let {
            it.stop()
            it.clearMediaItems()
        }
        cancelSleepTimer()
        localState.update {
            it.copy(
                playbackStatus = PlaybackStatus.Stopped,
                isNowPlayingSheetOpen = false,
            )
        }
    }

    fun playNextStation() {
        val list = activePlaylist()
        if (list.isEmpty()) return
        val currentIndex = list.indexOfFirst { it.id == localState.value.currentStation?.id }
        val nextIndex = if (currentIndex < 0) 0 else (currentIndex + 1) % list.size
        playStation(list[nextIndex])
    }

    fun playPreviousStation() {
        val list = activePlaylist()
        if (list.isEmpty()) return
        val currentIndex = list.indexOfFirst { it.id == localState.value.currentStation?.id }
        val prevIndex = when {
            currentIndex < 0 -> 0
            currentIndex == 0 -> list.lastIndex
            else -> currentIndex - 1
        }
        playStation(list[prevIndex])
    }

    private fun activePlaylist(): List<Station> {
        val state = uiState.value
        return when {
            state.selectedTab == AppTab.FAVORITES && state.favoriteStations.isNotEmpty() ->
                state.favoriteStations
            state.filteredStations.isNotEmpty() -> state.filteredStations
            else -> state.allStations
        }
    }

    fun setSleepTimer(minutes: Int?) {
        sleepTimerJob?.cancel()
        if (minutes == null || minutes <= 0) {
            localState.update {
                it.copy(
                    sleepTimerRemainingSeconds = null,
                    sleepTimerSelectedMinutes = null,
                )
            }
            return
        }
        val totalSeconds = minutes * 60
        localState.update {
            it.copy(
                sleepTimerRemainingSeconds = totalSeconds,
                sleepTimerSelectedMinutes = minutes,
            )
        }
        sleepTimerJob = viewModelScope.launch {
            var remaining = totalSeconds
            while (remaining > 0) {
                delay(1_000L)
                remaining -= 1
                localState.update { it.copy(sleepTimerRemainingSeconds = remaining) }
            }
            stopPlayback()
        }
    }

    private fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        sleepTimerJob = null
        localState.update {
            it.copy(
                sleepTimerRemainingSeconds = null,
                sleepTimerSelectedMinutes = null,
            )
        }
    }

    private fun filterStations(
        stations: List<Station>,
        query: String,
        filter: StationFilter,
    ): List<Station> {
        val trimmed = query.trim().lowercase()
        return stations.filter { station ->
            val matchesFilter = when (filter) {
                StationFilter.ALL -> true
                StationFilter.POPULAR -> station.category == StationCategory.POPULAR
                StationFilter.LUKTHUNG -> station.category == StationCategory.LUKTHUNG
                StationFilter.NEWS_TALK -> station.category == StationCategory.NEWS_TALK
                StationFilter.REGIONAL -> station.category == StationCategory.REGIONAL
                StationFilter.ONLINE -> station.category == StationCategory.ONLINE
                StationFilter.HLS -> station.type == StreamType.HLS
            }
            val matchesQuery = trimmed.isEmpty() ||
                station.name.lowercase().contains(trimmed) ||
                station.freq.lowercase().contains(trimmed) ||
                station.category.displayName.lowercase().contains(trimmed) ||
                station.type.label.lowercase().contains(trimmed)
            matchesFilter && matchesQuery
        }
    }

    override fun onCleared() {
        sleepTimerJob?.cancel()
        mediaController?.removeListener(playerListener)
        controllerFuture?.let { MediaController.releaseFuture(it) }
        mediaController = null
        super.onCleared()
    }

    companion object {
        private const val EXTRA_STATION_ID = "extra_station_id"
    }
}
