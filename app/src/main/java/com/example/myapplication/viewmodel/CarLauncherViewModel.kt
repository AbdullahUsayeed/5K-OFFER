package com.example.myapplication.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.map.MapProvider
import com.example.myapplication.media.MediaPlaybackState
import com.example.myapplication.media.MediaSessionReader
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CarLauncherUiState(
    val speedKmh: Int = 72,
    val mapZoom: Double = 14.0,
    val mapProvider: MapProvider = MapProvider.OSM,
    val navigationMode: Boolean = false,
    val nextInstruction: String = "Head north on Main Street",
    val subInstruction: String = "Keep right in 380 m",
    val etaMinutes: Int = 12,
    val distanceKm: Float = 6.4f,
    val media: MediaPlaybackState = MediaPlaybackState()
)

class CarLauncherViewModel(app: Application) : AndroidViewModel(app) {
    private val _uiState = MutableStateFlow(CarLauncherUiState())
    val uiState: StateFlow<CarLauncherUiState> = _uiState

    init {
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

    fun mediaPlay()           { MediaSessionReader.play() }
    fun mediaPause()          { MediaSessionReader.pause() }
    fun mediaSkipNext()       { MediaSessionReader.skipToNext() }
    fun mediaSkipPrevious()   { MediaSessionReader.skipToPrevious() }
    fun mediaTogglePlayPause(){ MediaSessionReader.togglePlayPause() }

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

    fun updateSpeed(speedKmh: Int) {
        _uiState.value = _uiState.value.copy(speedKmh = speedKmh)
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
