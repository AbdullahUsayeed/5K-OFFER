package com.usayeedautomotives.carlauncher.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.settings.TouchModeManager
import com.usayeedautomotives.carlauncher.ui.screens.CarScreen
import com.usayeedautomotives.carlauncher.ui.theme.*

private data class NavItem(
    val screen: CarScreen,
    val icon: ImageVector,
    val label: String
)

private val navItems = listOf(
    NavItem(CarScreen.Dashboard, Icons.Default.Map,           "NAV"),
    NavItem(CarScreen.Media,     Icons.Default.MusicNote,     "SPOTIFY"),
    NavItem(CarScreen.Vehicle,   Icons.Default.Speed,         "CAR"),
    NavItem(CarScreen.Settings,  Icons.Default.Settings,      "SETTINGS")
)

/**
 * Fixed-height bottom tab bar.  Active tab is marked with an accent-blue
 * indicator pill beneath the icon; no system ripple (automotive HMI standard).
 */
@Composable
fun BottomNavBar(
    currentScreen: CarScreen,
    onNavigate: (CarScreen) -> Unit,
    onNavPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = if (TouchModeManager.isMaxTouchModeEnabled) 1.2f else 1f

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height((130f * scale).dp)
            .background(Color(0xFF181818))
            .padding(horizontal = (18f * scale).dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        navItems.forEach { item ->
            NavTab(
                item = item,
                isSelected = currentScreen == item.screen,
                scale = scale,
                onClick = {
                    if (item.screen == CarScreen.Dashboard) {
                        onNavPressed()
                    } else {
                        onNavigate(item.screen)
                    }
                }
            )
        }
    }
}

@Composable
private fun NavTab(
    item: NavItem,
    isSelected: Boolean,
    scale: Float,
    onClick: () -> Unit
) {
    val iconTint by animateColorAsState(
        targetValue = if (isSelected) AccentBlue else TextMuted,
        animationSpec = tween(250),
        label = "navIconTint"
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) AccentBlue else TextMuted,
        animationSpec = tween(250),
        label = "navLabelColor"
    )

    Column(
        modifier = Modifier
            .sizeIn(minWidth = (160f * scale).dp, minHeight = (96f * scale).dp)
            .clip(RoundedCornerShape(50))
            .background(if (isSelected) AccentBlue.copy(alpha = 0.18f) else Color(0xFF2B2B2B))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = (18f * scale).dp, vertical = (12f * scale).dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.label,
            tint = iconTint,
            modifier = Modifier.size((32f * scale).dp)
        )
        Spacer(Modifier.height((6f * scale).dp))
        Text(
            text = item.label,
            color = labelColor,
            fontSize = (16f * scale).sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.4.sp
        )
        Spacer(Modifier.height((6f * scale).dp))
        Box(
            modifier = Modifier
                .size((8f * scale).dp)
                .clip(CircleShape)
                .background(if (isSelected) AccentBlue else Color.Transparent)
        )
    }
}
