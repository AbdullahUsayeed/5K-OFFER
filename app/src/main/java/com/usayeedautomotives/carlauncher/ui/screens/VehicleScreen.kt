package com.usayeedautomotives.carlauncher.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.usayeedautomotives.carlauncher.ui.components.GlassCard
import com.usayeedautomotives.carlauncher.ui.theme.*
import com.usayeedautomotives.carlauncher.viewmodel.CarLauncherViewModel
import kotlin.math.min
private data class StatRow(
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String,
    val value: String,
    val tint: Color
)

@Composable
fun VehicleScreen() {
    val viewModel: CarLauncherViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val speedKmh = uiState.speedKmh
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Speedometer (left) ──────────────────────────────────────────
        GlassCard(
            modifier = Modifier
                .weight(0.38f)
                .fillMaxHeight(),
            cornerRadius = 24.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "SPEED",
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(12.dp))
                    ArcGauge(
                        value = speedKmh.toFloat(),
                        maxValue = 240f,
                        primaryColor = AccentBlue,
                        modifier = Modifier.size(180.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (uiState.gpsActive) speedKmh.toString() else "--",
                                color = TextPrimary,
                                fontSize = 52.sp,
                                fontWeight = FontWeight.Thin,
                                lineHeight = 52.sp
                            )
                            Text(
                                text = "KM/H",
                                color = TextSecondary,
                                fontSize = 10.sp,
                                letterSpacing = 1.5.sp
                            )
                        }
                    }
                }
            }
        }

        // ── RPM gauge (middle) ───────────────────────────────────────────
        GlassCard(
            modifier = Modifier
                .weight(0.24f)
                .fillMaxHeight(),
            cornerRadius = 24.dp
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "RPM",
                        color = TextMuted,
                        fontSize = 10.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(12.dp))
                    ArcGauge(
                        value = 2400f,
                        maxValue = 8000f,
                        primaryColor = AccentTeal,
                        modifier = Modifier.size(140.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "2.4",
                                color = TextPrimary,
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Thin
                            )
                            Text(
                                text = "×1000",
                                color = TextSecondary,
                                fontSize = 9.sp
                            )
                        }
                    }
                }
            }
        }

        // ── Right stats column ───────────────────────────────────────────
        Column(
            modifier = Modifier
                .weight(0.38f)
                .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            listOf(
                StatRow(Icons.Default.Thermostat,      "ENGINE TEMP",  "87°C",     AccentTeal),
                StatRow(Icons.Default.LocalGasStation, "FUEL",         "74%",      StatusGreen),
                StatRow(Icons.Default.BatteryFull,     "BATTERY",      "14.1 V",   StatusGreen),
                StatRow(Icons.Default.Route,           "RANGE",        "312 km",   TextSecondary),
                StatRow(Icons.Default.AcUnit,          "CABIN TEMP",   "22°C",     AccentBlue),
                StatRow(Icons.Default.Speed,           "AVG SPEED",    "58 km/h",  TextSecondary)
            ).forEach { row ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    cornerRadius = 14.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(row.icon, null, tint = row.tint, modifier = Modifier.size(20.dp))
                        Column {
                            Text(text = row.label, color = TextMuted, fontSize = 9.sp, letterSpacing = 0.8.sp)
                            Text(text = row.value, color = TextPrimary, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Reusable arc (semicircle) gauge drawn with Canvas.
 * [centreContent] is centred inside the arc for displaying the value.
 */
@Composable
fun ArcGauge(
    value: Float,
    maxValue: Float,
    primaryColor: Color,
    modifier: Modifier = Modifier,
    trackColor: Color = CardBackground,
    sweepDegrees: Float = 240f,
    centreContent: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = min(size.width, size.height) * 0.07f
            val inset  = stroke / 2f
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val startAngle = 90f + (360f - sweepDegrees) / 2f

            // Track
            drawArc(
                color       = trackColor,
                startAngle  = startAngle,
                sweepAngle  = sweepDegrees,
                useCenter   = false,
                topLeft     = Offset(inset, inset),
                size        = arcSize,
                style       = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Value arc
            val progress = (value / maxValue).coerceIn(0f, 1f)
            drawArc(
                color       = primaryColor,
                startAngle  = startAngle,
                sweepAngle  = sweepDegrees * progress,
                useCenter   = false,
                topLeft     = Offset(inset, inset),
                size        = arcSize,
                style       = Stroke(width = stroke, cap = StrokeCap.Round)
            )
        }

        // Centre content
        centreContent()
    }
}
