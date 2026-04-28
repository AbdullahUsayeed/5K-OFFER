package com.usayeedautomotives.carlauncher.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.gesture.onTwoFingerSwipeUp
import com.usayeedautomotives.carlauncher.integration.InstalledAppsRepository
import com.usayeedautomotives.carlauncher.integration.openMusicApp
import com.usayeedautomotives.carlauncher.integration.openOsmAnd
import com.usayeedautomotives.carlauncher.map.MapProvider
import com.usayeedautomotives.carlauncher.settings.TouchModeManager
import com.usayeedautomotives.carlauncher.ui.components.AppDrawerSheet
import com.usayeedautomotives.carlauncher.ui.components.BottomNavBar
import com.usayeedautomotives.carlauncher.ui.components.GlassCard
import com.usayeedautomotives.carlauncher.ui.components.MapPanel
import com.usayeedautomotives.carlauncher.ui.components.MediaPanel
import com.usayeedautomotives.carlauncher.ui.components.TopStatusRail
import com.usayeedautomotives.carlauncher.ui.theme.AccentBlue
import com.usayeedautomotives.carlauncher.ui.theme.BackgroundDeep
import com.usayeedautomotives.carlauncher.ui.theme.CardBackground
import com.usayeedautomotives.carlauncher.ui.theme.CardBorder
import com.usayeedautomotives.carlauncher.ui.theme.ControlBackground
import com.usayeedautomotives.carlauncher.ui.theme.SurfaceOverlay
import com.usayeedautomotives.carlauncher.ui.theme.StatusGreen
import com.usayeedautomotives.carlauncher.ui.theme.StatusRed
import com.usayeedautomotives.carlauncher.ui.theme.TextMuted
import com.usayeedautomotives.carlauncher.ui.theme.TextPrimary
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.usayeedautomotives.carlauncher.viewmodel.CarLauncherViewModel
import com.usayeedautomotives.carlauncher.media.MediaPlaybackState

enum class CarScreen { Dashboard, Media, Vehicle, Settings }

@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun CarLauncher() {
    val context = LocalContext.current
    val viewModel: CarLauncherViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val snackbars = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var currentScreen by remember { mutableStateOf(CarScreen.Dashboard) }
    var navigationMode by remember { mutableStateOf(false) }
    var mapProvider by remember { mutableStateOf(MapProvider.OSM) }
    var appDrawerVisible by remember { mutableStateOf(false) }
    val launchableApps = remember {
        InstalledAppsRepository.getLaunchableApps(context).take(120)
    }

    fun showStatus(message: String) {
        scope.launch { snackbars.showSnackbar(message) }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onTwoFingerSwipeUp(enabled = currentScreen == CarScreen.Dashboard && !appDrawerVisible) {
                appDrawerVisible = true
            }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BackgroundDeep,
            topBar = {
                TopStatusRail(onStatus = ::showStatus)
            },
            snackbarHost = { SnackbarHost(hostState = snackbars) },
            bottomBar = {
                if (!navigationMode) {
                    BottomNavBar(
                        currentScreen = currentScreen,
                        onNavigate = { currentScreen = it },
                        onNavPressed = {
                            currentScreen = CarScreen.Dashboard
                            val result = openOsmAnd(context)
                            showStatus(result.message)
                        }
                    )
                }
            }
        ) { innerPadding ->
            Crossfade(
                targetState = currentScreen,
                animationSpec = tween(280),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "screenTransition"
            ) { screen ->
                when (screen) {
                    CarScreen.Dashboard -> DashboardContent(
                        onOpenNavigation = { destination ->
                            val result = openOsmAnd(context, destination)
                            showStatus(result.message)
                        },
                        onMapTap = {
                            showStatus("Map interaction is disabled in locked mode.")
                        },
                        onOpenSpotify = {
                            val result = openMusicApp(context)
                            showStatus(result.message)
                        },
                        mapProvider = mapProvider,
                        onSwitchMapProvider = {
                            mapProvider = if (mapProvider == MapProvider.OSM) MapProvider.GOOGLE else MapProvider.OSM
                            val label = if (mapProvider == MapProvider.OSM) "OSM" else "Google Maps"
                            showStatus("Map switched to $label")
                        },
                        navigationMode = navigationMode,
                        onToggleNavigationMode = { navigationMode = !navigationMode },
                        speedKmh = uiState.speedKmh,
                        centerLat = uiState.userLat,
                        centerLon = uiState.userLon,
                        nextInstruction = uiState.nextInstruction,
                        subInstruction = uiState.subInstruction,
                        etaMinutes = uiState.etaMinutes,
                        distanceKm = uiState.distanceKm,
                        mediaState = uiState.media,
                        onMediaTogglePlay = { viewModel.mediaTogglePlayPause() },
                        onMediaSkipNext = { viewModel.mediaSkipNext() },
                        onMediaSkipPrevious = { viewModel.mediaSkipPrevious() }
                    )
                    CarScreen.Media -> MediaScreen(onStatus = ::showStatus)
                    CarScreen.Vehicle -> VehicleScreen()
                    CarScreen.Settings -> SettingsScreen(onStatus = ::showStatus)
                }
            }
        }

        AppDrawerSheet(
            visible = appDrawerVisible,
            apps = launchableApps,
            onDismiss = { appDrawerVisible = false },
            onOpenPlayStore = {
                appDrawerVisible = false
                val result = InstalledAppsRepository.openPlayStore(context)
                showStatus(result.message)
            },
            onLaunchApp = { app ->
                appDrawerVisible = false
                val result = InstalledAppsRepository.launchApp(context, app.packageName)
                showStatus(result.message)
            }
        )
    }
}

@Composable
fun DashboardContent(
    onOpenNavigation: (String?) -> Unit,
    onMapTap: () -> Unit,
    onOpenSpotify: () -> Unit,
    mapProvider: MapProvider,
    onSwitchMapProvider: () -> Unit,
    navigationMode: Boolean = false,
    onToggleNavigationMode: () -> Unit = {},
    speedKmh: Int = 0,
    centerLat: Double = 24.8607,
    centerLon: Double = 67.0011,
    nextInstruction: String = "",
    subInstruction: String = "",
    etaMinutes: Int = 0,
    distanceKm: Float = 0f,
    mediaState: MediaPlaybackState = MediaPlaybackState(),
    onMediaTogglePlay: () -> Unit = {},
    onMediaSkipNext: () -> Unit = {},
    onMediaSkipPrevious: () -> Unit = {}
) {
    val contentSpacing = if (TouchModeManager.isMaxTouchModeEnabled) 16.dp else 12.dp
    var mapZoom by remember { mutableStateOf(14.0) }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentSpacing)
    ) {
        val compactLayout = maxWidth < 1180.dp || maxHeight < 640.dp

        if (navigationMode) {
            Box(modifier = Modifier.fillMaxSize()) {
                MapPanel(
                    speedKmh = speedKmh,
                    centerLat = centerLat,
                    centerLon = centerLon,
                    nextInstruction = nextInstruction,
                    etaMinutes = etaMinutes,
                    distanceKm = distanceKm,
                    mapProvider = mapProvider,
                    mapZoom = mapZoom,
                    onZoomChange = { mapZoom = it },
                    onSwitchMapProvider = onSwitchMapProvider,
                    onOpenNavigation = onMapTap,
                    modifier = Modifier
                        .fillMaxSize()
                )

                DashboardPrimaryButton(
                    label = "Exit Map",
                    background = StatusRed,
                    contentColor = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(20.dp),
                    onClick = onToggleNavigationMode
                )
            }
        } else {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(contentSpacing)
            ) {
                Column(
                    modifier = Modifier
                        .weight(if (compactLayout) 0.42f else 0.38f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(contentSpacing)
                ) {
                    SpeedHeroCard(
                        speedKmh = speedKmh,
                        modifier = Modifier
                            .weight(if (compactLayout) 0.24f else 0.26f)
                            .fillMaxWidth()
                    )

                    MediaPanel(
                        mediaState = mediaState,
                        onOpenSpotify = onOpenSpotify,
                        onTogglePlay = onMediaTogglePlay,
                        onSkipNext = onMediaSkipNext,
                        onSkipPrevious = onMediaSkipPrevious,
                        modifier = Modifier
                            .weight(if (compactLayout) 0.36f else 0.36f)
                            .fillMaxWidth()
                    )

                    NavigationQuickLaunchCard(
                        onOpenNavigation = onOpenNavigation,
                        onExpandMap = onToggleNavigationMode,
                        modifier = Modifier
                            .weight(if (compactLayout) 0.28f else 0.28f)
                            .fillMaxWidth()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(if (compactLayout) 0.58f else 0.62f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(contentSpacing)
                ) {
                    MapPanel(
                        speedKmh = speedKmh,
                        centerLat = centerLat,
                        centerLon = centerLon,
                        nextInstruction = nextInstruction,
                        etaMinutes = etaMinutes,
                        distanceKm = distanceKm,
                        mapProvider = mapProvider,
                        mapZoom = mapZoom,
                        onZoomChange = { mapZoom = it },
                        onSwitchMapProvider = onSwitchMapProvider,
                        onOpenNavigation = onMapTap,
                        onExpandMap = onToggleNavigationMode,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun NavigationQuickLaunchCard(
    onOpenNavigation: (String?) -> Unit,
    onExpandMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var destination by remember { mutableStateOf("") }
    val quickDestinations = listOf("Home", "Work", "Fuel Station")
    val minTouchHeight = if (TouchModeManager.isMaxTouchModeEnabled) 92.dp else 80.dp
    val recentDestinations = remember { mutableStateListOf<String>() }

    fun saveRecent(value: String?) {
        val normalized = value?.trim().orEmpty()
        if (normalized.isBlank()) return
        recentDestinations.remove(normalized)
        recentDestinations.add(0, normalized)
        if (recentDestinations.size > 5) {
            recentDestinations.removeRange(5, recentDestinations.size)
        }
    }

    GlassCard(
        modifier = modifier,
        cornerRadius = 28.dp,
        backgroundColor = CardBackground,
        borderColor = CardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "NAVIGATION",
                color = TextMuted,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            OutlinedTextField(
                value = destination,
                onValueChange = { destination = it },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = minTouchHeight),
                placeholder = { Text("Type place", fontSize = 18.sp) },
                textStyle = androidx.compose.ui.text.TextStyle(
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                quickDestinations.forEach { label ->
                    Button(
                        onClick = {
                            destination = label
                            saveRecent(label)
                            onOpenNavigation(label)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = minTouchHeight),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text(text = label, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (recentDestinations.isNotEmpty()) {
                Text(text = "Recent", color = TextMuted, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    recentDestinations.forEach { item ->
                        Text(
                            text = item,
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardPrimaryButton(
                    label = "Start",
                    background = Color.White,
                    contentColor = BackgroundDeep,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        val query = destination.takeIf { it.isNotBlank() }
                        saveRecent(query)
                        onOpenNavigation(query)
                    }
                )
                DashboardPrimaryButton(
                    label = "Expand Map",
                    background = StatusGreen,
                    contentColor = Color.Black,
                    modifier = Modifier.weight(1f),
                    onClick = onExpandMap
                )
            }
        }
    }
}

@Composable
private fun SpeedHeroCard(
    speedKmh: Int,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier,
        cornerRadius = 28.dp,
        backgroundColor = CardBackground,
        borderColor = CardBorder
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "SPEED",
                    color = TextMuted,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = speedKmh.toString(),
                    color = TextPrimary,
                    fontSize = 92.sp,
                    fontWeight = FontWeight.Black,
                    lineHeight = 90.sp
                )
                Text(
                    text = "KM/H",
                    color = TextPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SpotifyLockCard(modifier = Modifier.fillMaxWidth())
                DriveModeBadges(modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Composable
private fun SpotifyLockCard(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .background(SurfaceOverlay, RoundedCornerShape(24.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ControlBackground),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "♫",
                    color = AccentBlue,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Song Title",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Text(
                    text = "Artist Name",
                    color = TextMuted,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(40.dp)
                        .background(ControlBackground, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipPrevious,
                        contentDescription = "Rewind",
                        tint = AccentBlue
                    )
                }
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(40.dp)
                        .background(ControlBackground, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Play/Pause",
                        tint = AccentBlue
                    )
                }
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(40.dp)
                        .background(ControlBackground, RoundedCornerShape(12.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.SkipNext,
                        contentDescription = "Fast Forward",
                        tint = AccentBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun DriveModeBadges(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "DRIVE",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .background(ControlBackground, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
        Text(
            text = "AUTO",
            color = TextPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier
                .background(ControlBackground, RoundedCornerShape(20.dp))
                .padding(horizontal = 16.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun DashboardPrimaryButton(
    label: String,
    background: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            contentColor = contentColor
        )
    ) {
        Text(text = label, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
