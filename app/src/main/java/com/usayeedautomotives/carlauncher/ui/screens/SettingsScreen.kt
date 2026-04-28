package com.usayeedautomotives.carlauncher.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.integration.CallAndConnectivityBridge
import com.usayeedautomotives.carlauncher.integration.PairedBluetoothDevice
import com.usayeedautomotives.carlauncher.settings.ThemeMode
import com.usayeedautomotives.carlauncher.settings.ThemeModeManager
import com.usayeedautomotives.carlauncher.settings.TouchModeManager
import com.usayeedautomotives.carlauncher.ui.components.GlassCard
import com.usayeedautomotives.carlauncher.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SettingsScreen(onStatus: (String) -> Unit = {}) {
    val touchScale = if (TouchModeManager.isMaxTouchModeEnabled) 1.15f else 1f
    var activeCategory by remember { mutableStateOf(0) }
    val categories = listOf("Display", "Audio", "Navigation", "Connectivity", "About")

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Left: category list ─────────────────────────────────────────
        GlassCard(
            modifier = Modifier
                .weight(0.28f)
                .fillMaxHeight(),
            cornerRadius = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 20.dp, horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "SETTINGS",
                    color = TextMuted,
                    fontSize = 10.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                )

                categories.forEachIndexed { index, label ->
                    val isSelected = index == activeCategory
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .sizeIn(minHeight = (56f * touchScale).dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) AccentBlue.copy(0.14f) else Color.Transparent)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { activeCategory = index }
                            .padding(horizontal = (14f * touchScale).dp, vertical = (14f * touchScale).dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) AccentBlue else TextSecondary,
                            fontSize = (16f * touchScale).sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // ── Right: settings panel ───────────────────────────────────────
        GlassCard(
            modifier = Modifier
                .weight(0.72f)
                .fillMaxHeight(),
            cornerRadius = 20.dp
        ) {
            when (categories[activeCategory]) {
                "Display" -> DisplaySection(onStatus = onStatus)
                "Audio" -> PlaceholderSection(
                    title = "Audio",
                    message = "Spotify playback and route prompts can be tuned here next."
                )
                "Navigation" -> PlaceholderSection(
                    title = "Navigation",
                    message = "Map provider, route voice, and lane guidance tuning can live here."
                )
                "Connectivity" -> ConnectivitySection(onStatus = onStatus)
                "About" -> PlaceholderSection(
                    title = "About",
                    message = "CarLauncher v1.0.0  ·  Raspberry Pi 5  ·  Android 14"
                )
            }
        }
    }
}

@Composable
private fun DisplaySection(onStatus: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val maxTouchModeEnabled = TouchModeManager.isMaxTouchModeEnabled
    val themeMode = ThemeModeManager.themeMode

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = "Display",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Light
        )

        Divider(color = CardBorder, thickness = 0.5.dp)

        SettingsSliderRow(
            icon       = Icons.Default.Brightness6,
            label      = "Brightness",
            value      = 0.75f,
            onValueChange = {}
        )

        ThemeModeSelector(
            selectedMode = themeMode,
            onModeSelected = { selected ->
                ThemeModeManager.setThemeMode(context, selected)
                val message = when (selected) {
                    ThemeMode.SYSTEM -> "Theme mode: Follow System"
                    ThemeMode.LIGHT -> "Theme mode: Light"
                    ThemeMode.DARK -> "Theme mode: Dark"
                }
                onStatus(message)
            }
        )

        SettingsSliderRow(
            icon       = Icons.Default.TouchApp,
            label      = "Touch Sensitivity",
            value      = 0.85f,
            onValueChange = {}
        )

        SettingsToggleRow(
            icon    = Icons.Default.AutoAwesome,
            label   = "Auto Dim while Parked",
            checked = false,
            onCheckedChange = {}
        )

        SettingsToggleRow(
            icon    = Icons.Default.TouchApp,
            label   = "Max Touch Mode",
            checked = maxTouchModeEnabled,
            onCheckedChange = {
                TouchModeManager.setEnabled(context, it)
                onStatus(if (it) "Max Touch Mode enabled" else "Max Touch Mode disabled")
            }
        )
    }
}

@Composable
private fun ThemeModeSelector(
    selectedMode: ThemeMode,
    onModeSelected: (ThemeMode) -> Unit
) {
    val touchScale = if (TouchModeManager.isMaxTouchModeEnabled) 1.15f else 1f

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                Icons.Default.NightlightRound,
                null,
                tint = TextSecondary,
                modifier = Modifier.size((24f * touchScale).dp)
            )
            Text(
                text = "Theme Mode",
                color = TextPrimary,
                fontSize = (16f * touchScale).sp,
                modifier = Modifier.width((190f * touchScale).dp)
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    ThemeMode.SYSTEM to "System",
                    ThemeMode.LIGHT to "Light",
                    ThemeMode.DARK to "Dark"
                ).forEach { (mode, label) ->
                    val isSelected = selectedMode == mode
                    OutlinedButton(
                        onClick = { onModeSelected(mode) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = (44f * touchScale).dp),
                        border = BorderStroke(1.dp, if (isSelected) AccentBlue else CardBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) AccentBlue.copy(alpha = 0.14f) else Color.Transparent,
                            contentColor = if (isSelected) AccentBlue else TextSecondary
                        )
                    ) {
                        Text(label, fontSize = (14f * touchScale).sp)
                    }
                }
            }
        }

        Text(
            text = when (selectedMode) {
                ThemeMode.SYSTEM -> "Follows Android Day/Night"
                ThemeMode.LIGHT -> "Always Light theme"
                ThemeMode.DARK -> "Always Dark theme"
            },
            color = TextMuted,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun ConnectivitySection(onStatus: (String) -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var pairedDevices by remember { mutableStateOf(CallAndConnectivityBridge.getPairedDevices(context)) }
    var railState by remember { mutableStateOf(CallAndConnectivityBridge.readTopRailState(context)) }

    LaunchedEffect(Unit) {
        while (true) {
            railState = CallAndConnectivityBridge.readTopRailState(context)
            delay(1200)
        }
    }

    fun refreshDevices() {
        pairedDevices = CallAndConnectivityBridge.getPairedDevices(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Connectivity",
                color = TextPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Light
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    val result = CallAndConnectivityBridge.openBluetoothSettings(context)
                    onStatus(result.message)
                }, modifier = Modifier.heightIn(min = 52.dp)) {
                    Icon(Icons.Default.Bluetooth, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Pair Phone", fontSize = 15.sp)
                }
                OutlinedButton(onClick = ::refreshDevices, modifier = Modifier.heightIn(min = 52.dp)) {
                    Icon(Icons.Default.Refresh, contentDescription = null)
                    Spacer(Modifier.width(6.dp))
                    Text("Refresh", fontSize = 15.sp)
                }
            }
        }

        Divider(color = CardBorder, thickness = 0.5.dp)

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.6f),
            cornerRadius = 16.dp,
            backgroundColor = Color(0x66203142)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Bluetooth Calls", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Text(
                    "Paired devices with one-tap reconnect",
                    color = TextMuted,
                    fontSize = 13.sp
                )

                if (pairedDevices.isEmpty()) {
                    Text("No paired devices found.", color = TextSecondary, fontSize = 13.sp)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(pairedDevices) { device ->
                            PairedDeviceRow(device = device, onReconnect = {
                                val result = CallAndConnectivityBridge.reconnectToDevice(context, device.address)
                                onStatus(result.message)
                            })
                        }
                    }
                }
            }
        }

        GlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.4f),
            cornerRadius = 16.dp,
            backgroundColor = Color(0x6619232F)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Live Incoming Call Test", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = if (railState.isRinging) "Status: Ringing" else "Status: Waiting for incoming call",
                    color = if (railState.isRinging) StatusGreen else TextSecondary,
                    fontSize = 13.sp
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            val result = CallAndConnectivityBridge.acceptIncomingCall(context)
                            onStatus(result.message)
                        },
                        enabled = railState.isRinging,
                        modifier = Modifier.heightIn(min = 54.dp)
                    ) {
                        Icon(Icons.Default.Call, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Accept", fontSize = 15.sp)
                    }

                    Button(
                        onClick = {
                            val result = CallAndConnectivityBridge.declineIncomingCall(context)
                            onStatus(result.message)
                        },
                        enabled = railState.isRinging,
                        modifier = Modifier.heightIn(min = 54.dp)
                    ) {
                        Icon(Icons.Default.CallEnd, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Decline", fontSize = 15.sp)
                    }
                }

                Text(
                    text = "Tip: call this Pi phone number from another phone to test live behavior.",
                    color = TextMuted,
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
private fun PairedDeviceRow(
    device: PairedBluetoothDevice,
    onReconnect: () -> Unit
) {
    val touchScale = if (TouchModeManager.isMaxTouchModeEnabled) 1.15f else 1f

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .sizeIn(minHeight = (66f * touchScale).dp)
            .background(Color(0x44263B52), RoundedCornerShape(12.dp))
            .padding(horizontal = (14f * touchScale).dp, vertical = (12f * touchScale).dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(device.name, color = TextPrimary, fontSize = (16f * touchScale).sp, fontWeight = FontWeight.Medium)
            Text(device.address, color = TextMuted, fontSize = (12f * touchScale).sp)
        }

        OutlinedButton(onClick = onReconnect, modifier = Modifier.heightIn(min = (50f * touchScale).dp)) {
            Icon(Icons.Default.BluetoothConnected, contentDescription = null)
            Spacer(Modifier.width((6f * touchScale).dp))
            Text("Reconnect", fontSize = (14f * touchScale).sp)
        }
    }
}

@Composable
private fun PlaceholderSection(
    title: String,
    message: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Text(
            text = title,
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Light
        )
        Divider(color = CardBorder, thickness = 0.5.dp)
        Text(
            text = message,
            color = TextSecondary,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun SettingsSliderRow(
    icon: ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    val touchScale = if (TouchModeManager.isMaxTouchModeEnabled) 1.15f else 1f
    var current by remember { mutableStateOf(value) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size((24f * touchScale).dp))
        Text(label, color = TextPrimary, fontSize = (16f * touchScale).sp, modifier = Modifier.width((190f * touchScale).dp))
        Slider(
            value = current,
            onValueChange = { current = it; onValueChange(it) },
            modifier = Modifier
                .weight(1f)
            .heightIn(min = (44f * touchScale).dp),
            colors = SliderDefaults.colors(
                thumbColor        = AccentBlue,
                activeTrackColor  = AccentBlue,
                inactiveTrackColor = CardBackground
            )
        )
        Text(
            text = "${(current * 100).toInt()}%",
            color = TextSecondary,
            fontSize = (14f * touchScale).sp,
            modifier = Modifier.width((44f * touchScale).dp)
        )
    }
}

@Composable
private fun SettingsToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    enabled: Boolean = true,
    onCheckedChange: (Boolean) -> Unit
) {
    val touchScale = if (TouchModeManager.isMaxTouchModeEnabled) 1.15f else 1f
    var current by remember(checked) { mutableStateOf(checked) }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(icon, null, tint = TextSecondary, modifier = Modifier.size((24f * touchScale).dp))
        Text(label, color = TextPrimary, fontSize = (16f * touchScale).sp, modifier = Modifier.weight(1f))
        Switch(
            checked = current,
            enabled = enabled,
            onCheckedChange = { current = it; onCheckedChange(it) },
            modifier = Modifier.heightIn(min = (44f * touchScale).dp),
            colors = SwitchDefaults.colors(
                checkedThumbColor  = Color.White,
                checkedTrackColor  = AccentBlue,
                uncheckedThumbColor = TextMuted,
                uncheckedTrackColor = CardBackground
            )
        )
    }
}
