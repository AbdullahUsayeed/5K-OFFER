package com.usayeedautomotives.carlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TurnRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.map.GoogleMapHost
import com.usayeedautomotives.carlauncher.map.MapProvider
import com.usayeedautomotives.carlauncher.map.OsmMapHost
import com.usayeedautomotives.carlauncher.settings.TouchModeManager
import com.usayeedautomotives.carlauncher.ui.theme.*

/**
 * Map surface with provider-backed rendering (OSM or Google Maps)
 * and accessible automotive overlays (route, provider switch, and zoom controls).
 */
@Composable
fun MapPanel(
    speedKmh: Int = 0,
    centerLat: Double = 24.8607,
    centerLon: Double = 67.0011,
    nextInstruction: String = "",
    subInstruction: String = "",
    etaMinutes: Int = 0,
    distanceKm: Float = 0f,
    mapProvider: MapProvider = MapProvider.OSM,
    mapZoom: Double = 14.0,
    onZoomChange: (Double) -> Unit = {},
    onSwitchMapProvider: (() -> Unit)? = null,
    onOpenNavigation: (() -> Unit)? = null,
    onExpandMap: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val controlScale by remember {
        derivedStateOf { if (TouchModeManager.isMaxTouchModeEnabled) 1.15f else 1f }
    }

    GlassCard(
        modifier = modifier,
        cornerRadius = 28.dp,
        backgroundColor = MapBackground,
        borderColor = Color(0x40FFFFFF),
        onClick = onOpenNavigation
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val gradientHeight = minOf(188.dp, maxHeight * 0.25f)

            when (mapProvider) {
                MapProvider.OSM -> OsmMapHost(
                    modifier = Modifier.fillMaxSize(),
                    centerLat = centerLat,
                    centerLon = centerLon,
                    zoom = mapZoom
                )
                MapProvider.GOOGLE -> GoogleMapHost(
                    modifier = Modifier.fillMaxSize(),
                    centerLat = centerLat,
                    centerLon = centerLon,
                    zoom = mapZoom.toFloat()
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(gradientHeight)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(Color(0xD9000000), Color.Transparent)
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                RouteInstructionBadge(
                    instruction = nextInstruction,
                    subInstruction = subInstruction,
                    speedKmh = speedKmh,
                    etaMinutes = etaMinutes,
                    distanceKm = distanceKm,
                    modifier = Modifier.weight(1f)
                )

                if (onSwitchMapProvider != null) {
                    Spacer(modifier = Modifier.width(16.dp))
                    ProviderSwitchButton(
                        provider = mapProvider,
                        scale = controlScale,
                        onClick = onSwitchMapProvider
                    )
                }
            }

            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 18.dp, bottom = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MapZoomButton(
                    icon = Icons.Default.Add,
                    label = "Zoom In",
                    onClick = { onZoomChange((mapZoom + 1.0).coerceAtMost(20.0)) }
                )
                MapZoomButton(
                    icon = Icons.Default.Remove,
                    label = "Zoom Out",
                    onClick = { onZoomChange((mapZoom - 1.0).coerceAtLeast(4.0)) }
                )
                if (onExpandMap != null) {
                    MapZoomButton(
                        icon = Icons.Default.OpenInFull,
                        label = "Expand",
                        onClick = onExpandMap
                    )
                }
            }
        }
    }
}

@Composable
private fun ProviderSwitchButton(
    provider: MapProvider,
    scale: Float,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val label = if (provider == MapProvider.OSM) "Switch to Google" else "Switch to OSM"

    Row(
        modifier = modifier
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .sizeIn(minWidth = 196.dp, minHeight = 80.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.SwapHoriz,
            contentDescription = null,
            tint = MapBackground,
            modifier = Modifier.size(28.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            color = MapBackground,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun RouteInstructionBadge(
    instruction: String,
    subInstruction: String,
    speedKmh: Int,
    etaMinutes: Int,
    distanceKm: Float,
    modifier: Modifier
) {
    Column(
        modifier = modifier
            .background(Color(0xE3121212), RoundedCornerShape(28.dp))
            .border(1.dp, Color(0x40FFFFFF), RoundedCornerShape(28.dp))
            .padding(horizontal = 22.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(AccentBlue, RoundedCornerShape(18.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TurnRight,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = instruction,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subInstruction,
                    color = TextSecondary,
                    fontSize = 18.sp
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "$speedKmh km/h",
                color = Color.White,
                fontSize = 34.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "$etaMinutes min  ·  ${"%.1f".format(distanceKm)} km",
                color = TextSecondary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun MapZoomButton(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.sizeIn(minWidth = 140.dp, minHeight = 96.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = AccentBlue,
            contentColor = Color.White
        )
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(imageVector = icon, contentDescription = label, modifier = Modifier.size(30.dp))
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = label, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF121212)
@Composable
private fun MapPanelPreviewDark() {
    MapPanel(
        speedKmh = 88,
        nextInstruction = "Take the next exit",
        subInstruction = "Merge left in 250 m",
        etaMinutes = 9,
        distanceKm = 5.4f,
        mapProvider = MapProvider.OSM,
        mapZoom = 12.0
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun MapPanelPreviewLight() {
    MapPanel(
        speedKmh = 64,
        nextInstruction = "Continue straight",
        subInstruction = "Approaching destination",
        etaMinutes = 5,
        distanceKm = 2.1f,
        mapProvider = MapProvider.GOOGLE,
        mapZoom = 14.0
    )
}
