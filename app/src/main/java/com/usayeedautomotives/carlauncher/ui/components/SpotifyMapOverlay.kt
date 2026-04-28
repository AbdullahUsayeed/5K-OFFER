package com.usayeedautomotives.carlauncher.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.settings.TouchModeManager
import com.usayeedautomotives.carlauncher.ui.theme.AccentBlue
import com.usayeedautomotives.carlauncher.ui.theme.AccentTeal
import com.usayeedautomotives.carlauncher.ui.theme.TextMuted
import com.usayeedautomotives.carlauncher.ui.theme.TextPrimary

@Composable
fun SpotifyMapOverlay(
    onOpenSpotify: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scale = if (TouchModeManager.isMaxTouchModeEnabled) 1.2f else 1f

    GlassCard(
        modifier = modifier.sizeIn(minHeight = (62f * scale).dp),
        cornerRadius = 14.dp,
        backgroundColor = Color(0xDD0E1522),
        borderColor = Color(0x2FFFFFFF),
        onClick = onOpenSpotify
    ) {
        Row(
            modifier = Modifier.padding(horizontal = (16f * scale).dp, vertical = (12f * scale).dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .background(AccentTeal.copy(alpha = 0.18f), CircleShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = AccentTeal,
                    modifier = Modifier.size((20f * scale).dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Spotify", color = AccentTeal, fontSize = (14f * scale).sp, fontWeight = FontWeight.SemiBold)
            }

            Column {
                Text("Now Playing", color = TextMuted, fontSize = (12f * scale).sp)
                Text("Open Spotify", color = TextPrimary, fontSize = (15f * scale).sp, fontWeight = FontWeight.Medium)
            }

            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.OpenInNew,
                contentDescription = null,
                tint = AccentBlue
            )
        }
    }
}
