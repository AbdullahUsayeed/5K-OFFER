package com.usayeedautomotives.carlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.integration.CallAndConnectivityBridge
import com.usayeedautomotives.carlauncher.integration.TopRailState
import com.usayeedautomotives.carlauncher.settings.TouchModeManager
import com.usayeedautomotives.carlauncher.ui.theme.AccentBlue
import com.usayeedautomotives.carlauncher.ui.theme.StatusGreen
import com.usayeedautomotives.carlauncher.ui.theme.StatusOrange
import com.usayeedautomotives.carlauncher.ui.theme.TextMuted
import com.usayeedautomotives.carlauncher.ui.theme.TextPrimary
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TopStatusRail(
    driveMode: String = "DRIVE",
    onStatus: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = if (TouchModeManager.isMaxTouchModeEnabled) 1.15f else 1f

    var nowText by remember { mutableStateOf(currentTimeText()) }
    var state by remember {
        mutableStateOf(
            TopRailState(
                networkConnected = false,
                bluetoothEnabled = false,
                isRinging = false
            )
        )
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(Unit) {
        while (true) {
            nowText = currentTimeText()
            state = CallAndConnectivityBridge.readTopRailState(context)
            delay(1000)
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = (14f * scale).dp, vertical = (12f * scale).dp)
            .background(Color.White.copy(alpha = 0.06f), RoundedCornerShape(24.dp))
            .padding(horizontal = (16f * scale).dp, vertical = (10f * scale).dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy((14f * scale).dp)) {
            if (state.networkConnected) {
                Icon(
                    imageVector = Icons.Default.CloudDone,
                    contentDescription = "Online",
                    tint = TextPrimary,
                    modifier = Modifier.size((20f * scale).dp)
                )
            }
            if (state.bluetoothEnabled) {
                Icon(
                    imageVector = Icons.Default.Bluetooth,
                    contentDescription = "Bluetooth active",
                    tint = TextPrimary,
                    modifier = Modifier.size((20f * scale).dp)
                )
            }
        }

        Text(
            text = nowText,
            color = Color.White,
            fontSize = (18f * scale).sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = (-0.02).em
        )
    }
}


private fun currentTimeText(): String {
    val formatter = SimpleDateFormat("EEE  HH:mm", Locale.getDefault())
    return formatter.format(Date())
}
