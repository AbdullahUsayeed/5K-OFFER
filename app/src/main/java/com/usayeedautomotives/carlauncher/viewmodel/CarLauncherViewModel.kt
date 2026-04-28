package com.usayeedautomotives.carlauncher.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.usayeedautomotives.carlauncher.location.LocationTracker
import com.usayeedautomotives.carlauncher.map.MapProvider
import com.usayeedautomotives.carlauncher.media.MediaPlaybackState
import com.usayeedautomotives.carlauncher.media.MediaSessionReader
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Fallback coordinates (Karachi) used until the first GPS fix arrives. */
private const val DEFAULT_LAT = 24.8607
private const val DEFAULT_LON = 67.0011

data class CarLauncherUiState(
    // ── GPS / vehicle ────────────────────────────────────────────────────
    val speedKmh: Int = 0,
    val userLat: Double = DEFAULT_LAT,
    val userLon: Double = DEFAULT_LON,
    val gpsActive: Boolean = false,
    // ── Map ──────────────────────────────────────────────────────────────
    val mapZoom: Double = 14.0,
    val mapProvider: MapProvider = MapProvider.OSM,
    val navigationMode: Boolean = false,
    // ── Route (empty until a real nav session provides data) ─────────────
    val nextInstruction: String = "",
    val subInstruction: String = "",
    val etaMinutes: Int = 0,
    val distanceKm: Float = 0f,
    // ── Media ────────────────────────────────────────────────────────────
    val media: MediaPlaybackState = MediaPlaybackState()
)

class CarLauncherViewModel(app: Application) : AndroidViewModel(app) {
    private val _uiState = MutableStateFlow(CarLauncherUiState())
    val uiState: StateFlow<CarLauncherUiState> = _uiState

    init {
        // Collect live GPS position from LocationTracker
        viewModelScope.launch {
            LocationTracker.position.collect { pos ->
                if (pos != null) {
                    _uiState.value = _uiState.value.copy(
                        userLat = pos.lat,
                        userLon = pos.lon,
                        speedKmh = pos.speedKmh,
                        gpsActive = true
                    )
                }
            }
        }

        // Poll MediaSession every second for live playback updates
        viewModelScope.launch {
            while (true) {
                MediaSessionReader.refresh(app.applicationContext)
                _uiState.value = _uiState.value.copy(
                    media = MediaSessionReader.state.value
                )
                delay(1000L)
            }
        }
    }

    fun mediaPlay()            { MediaSessionReader.play() }
    fun mediaPause()           { MediaSessionReader.pause() }
    fun mediaSkipNext()        { MediaSessionReader.skipToNext() }
    fun mediaSkipPrevious()    { MediaSessionReader.skipToPrevious() }
    fun mediaTogglePlayPause() { MediaSessionReader.togglePlayPause() }

    fun setMapZoom(zoom: Double) {
        _uiState.value = _uiState.value.copy(mapZoom = zoom)
    }

    fun switchMapProvider() {
        _uiState.value = _uiState.value.copy(
            mapProvider = if (_uiState.value.mapProvider == MapProvider.OSM) MapProvider.GOOGLE else MapProvider.OSM
        )
    }

    fun toggleNavigationMode() {
        _uiState.value = _uiState.value.copy(navigationMode = !_uiState.value.navigationMode)
    }

    fun updateRoute(
        nextInstruction: String,
        subInstruction: String,
        etaMinutes: Int,
        distanceKm: Float
    ) {
        _uiState.value = _uiState.value.copy(
            nextInstruction = nextInstruction,
            subInstruction = subInstruction,
            etaMinutes = etaMinutes,
            distanceKm = distanceKm
        )
    }
}

