package com.usayeedautomotives.carlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.ui.theme.CardBackground
import com.usayeedautomotives.carlauncher.ui.theme.CardBorder
import com.usayeedautomotives.carlauncher.ui.theme.ControlBackground
import com.usayeedautomotives.carlauncher.ui.theme.StatusGreen
import com.usayeedautomotives.carlauncher.ui.theme.StatusOrange
import com.usayeedautomotives.carlauncher.ui.theme.StatusRed
import com.usayeedautomotives.carlauncher.ui.theme.TextMuted
import com.usayeedautomotives.carlauncher.ui.theme.TextPrimary

@Composable
fun VehicleStatsRow(
    fuelPercent: Int = 74,
    coolantCelsius: Int = 87,
    batteryVolts: Float = 14.1f,
    rangeKm: Int = 312,
    modifier: Modifier = Modifier
) {
    val batteryProgress = ((batteryVolts - 11.5f) / 3.0f).coerceIn(0f, 1f)
    val fuelColor = when {
        fuelPercent < 15 -> StatusRed
        fuelPercent < 35 -> StatusOrange
        else -> StatusGreen
    }
    val warningColor = if (coolantCelsius >= 95) StatusOrange else StatusGreen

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "VEHICLE VITALS",
                color = TextMuted,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )

            VitalsProgressBar(
                label = "Fuel",
                value = "$fuelPercent%",
                progress = fuelPercent / 100f,
                color = fuelColor
            )

            VitalsProgressBar(
                label = "Battery",
                value = "${"%.1f".format(batteryVolts)}V",
                progress = batteryProgress,
                color = if (batteryProgress < 0.25f) StatusOrange else StatusGreen
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SummaryBadge(
                    label = "Range",
                    value = "$rangeKm km",
                    color = Color(0xFF2A2A2A),
                    modifier = Modifier.weight(1f)
                )
                SummaryBadge(
                    label = if (coolantCelsius >= 95) "Warning" else "Coolant",
                    value = if (coolantCelsius >= 95) "HOT ${coolantCelsius}°C" else "${coolantCelsius}°C",
                    color = if (coolantCelsius >= 95) StatusOrange else warningColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun VitalsProgressBar(
    label: String,
    value: String,
    progress: Float,
    color: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = label, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(text = value, color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(ControlBackground, RoundedCornerShape(16.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress)
                    .height(28.dp)
                    .background(color, RoundedCornerShape(16.dp))
            )
        }
    }
}

@Composable
private fun SummaryBadge(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(color, RoundedCornerShape(22.dp))
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(text = label, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text(text = value, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
