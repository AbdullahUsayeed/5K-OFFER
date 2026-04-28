package com.usayeedautomotives.carlauncher.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.integration.LaunchableApp
import com.usayeedautomotives.carlauncher.settings.TouchModeManager
import com.usayeedautomotives.carlauncher.ui.theme.AccentBlue
import com.usayeedautomotives.carlauncher.ui.theme.TextMuted
import com.usayeedautomotives.carlauncher.ui.theme.TextPrimary

@Composable
fun AppDrawerSheet(
    visible: Boolean,
    apps: List<LaunchableApp>,
    onDismiss: () -> Unit,
    onOpenPlayStore: () -> Unit,
    onLaunchApp: (LaunchableApp) -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = if (TouchModeManager.isMaxTouchModeEnabled) 1.2f else 1f

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + slideInVertically { it / 2 },
        exit = fadeOut() + slideOutVertically { it / 2 },
        modifier = modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x99000000))
                .clickable(onClick = onDismiss)
        ) {
            GlassCard(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
                    .fillMaxWidth(),
                cornerRadius = 18.dp,
                backgroundColor = Color(0xF0101320),
                borderColor = Color(0x33FFFFFF)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Apps Drawer",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 18.sp
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DrawerActionChip(
                                label = "Play Store",
                                onClick = onOpenPlayStore,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Download,
                                        contentDescription = null,
                                        tint = AccentBlue
                                    )
                                }
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            DrawerActionChip(
                                label = "Close",
                                onClick = onDismiss,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = null,
                                        tint = TextMuted
                                    )
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height((360f * scale).dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(apps) { app ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .sizeIn(minHeight = (88f * scale).dp)
                                    .clip(RoundedCornerShape(44.dp))
                                    .background(Color(0xFF242424))
                                    .clickable { onLaunchApp(app) }
                                    .padding(horizontal = (20f * scale).dp, vertical = (16f * scale).dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(AccentBlue)
                                        .padding(horizontal = (14f * scale).dp, vertical = (10f * scale).dp)
                                ) {
                                    Text(
                                        text = app.appName.take(1).uppercase(),
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = (18f * scale).sp
                                    )
                                }
                                Spacer(modifier = Modifier.width((10f * scale).dp))
                                Column {
                                    Text(app.appName, color = TextPrimary, fontSize = (18f * scale).sp, fontWeight = FontWeight.Bold)
                                    Text(app.packageName, color = TextMuted, fontSize = (14f * scale).sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerActionChip(
    label: String,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Row(
        modifier = Modifier
            .sizeIn(minWidth = 132.dp, minHeight = if (TouchModeManager.isMaxTouchModeEnabled) 92.dp else 80.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White)
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (TouchModeManager.isMaxTouchModeEnabled) 18.dp else 16.dp,
                vertical = if (TouchModeManager.isMaxTouchModeEnabled) 18.dp else 16.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()
        Spacer(modifier = Modifier.width(if (TouchModeManager.isMaxTouchModeEnabled) 10.dp else 8.dp))
        Text(
            text = label,
            color = Color.Black,
            fontSize = if (TouchModeManager.isMaxTouchModeEnabled) 18.sp else 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
