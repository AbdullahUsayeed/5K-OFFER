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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.ui.theme.AccentBlue
import com.usayeedautomotives.carlauncher.ui.theme.BackgroundDeep
import com.usayeedautomotives.carlauncher.ui.theme.CardBackground
import com.usayeedautomotives.carlauncher.ui.theme.CardBorder
import com.usayeedautomotives.carlauncher.ui.theme.ControlBackground
import com.usayeedautomotives.carlauncher.ui.theme.StatusGreen
import com.usayeedautomotives.carlauncher.ui.theme.TextMuted
import com.usayeedautomotives.carlauncher.ui.theme.TextPrimary
import com.usayeedautomotives.carlauncher.media.MediaPlaybackState

@Composable
fun MediaPanel(
    mediaState: MediaPlaybackState = MediaPlaybackState(),
    onOpenSpotify: (() -> Unit)? = null,
    onTogglePlay: () -> Unit = {},
    onSkipNext: () -> Unit = {},
    onSkipPrevious: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Local fallback state for manual control when no session is active
    var localIsPlaying by remember { mutableStateOf(true) }
    var localProgress by remember { mutableStateOf(0.38f) }

    val title = if (mediaState.hasContent) mediaState.title else "Redbone"
    val artist = if (mediaState.hasContent) mediaState.artist else "Childish Gambino  ·  Spotify"
    val isPlaying = if (mediaState.hasContent) mediaState.isPlaying else localIsPlaying
    val progress = if (mediaState.hasContent) mediaState.progressFraction else localProgress
    val positionText = if (mediaState.hasContent) mediaState.positionFormatted else "2:18"
    val durationText = if (mediaState.hasContent) mediaState.durationFormatted else "5:26"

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.MusicNote,
                    contentDescription = null,
                    tint = Color(0xFF1DB954),
                    modifier = Modifier.size(22.dp)
                )
                Column {
                    Text(
                        text = "Spotify",
                        color = Color(0xFF1DB954),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "Now Playing",
                        color = TextMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = TextPrimary,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = artist,
                        color = TextMuted,
                        fontSize = 18.sp,
                        maxLines = 1
                    )
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .background(Color(0xFF1DB954), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.MusicNote,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Text(
                text = "Pause, forward or open Spotify from here.",
                color = TextMuted,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(18.dp),
                    color = StatusGreen,
                    trackColor = ControlBackground
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = positionText, color = TextPrimary, fontSize = 18.sp)
                    Text(text = durationText, color = TextMuted, fontSize = 18.sp)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MediaControlButton(
                    icon = Icons.Default.SkipPrevious,
                    label = "Back",
                    background = AccentBlue,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (mediaState.hasContent) onSkipPrevious()
                        else localProgress = maxOf(0f, localProgress - 0.1f)
                    }
                )
                MediaControlButton(
                    icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    label = if (isPlaying) "Pause" else "Play",
                    background = StatusGreen,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (mediaState.hasContent) onTogglePlay()
                        else localIsPlaying = !localIsPlaying
                    }
                )
                MediaControlButton(
                    icon = Icons.Default.SkipNext,
                    label = "Next",
                    background = AccentBlue,
                    modifier = Modifier.weight(1f),
                    onClick = {
                        if (mediaState.hasContent) onSkipNext()
                        else localProgress = minOf(1f, localProgress + 0.1f)
                    }
                )
            }

            if (onOpenSpotify != null) {
                Button(
                    onClick = onOpenSpotify,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 96.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = BackgroundDeep
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Open Spotify",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    background: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 96.dp),
        shape = RoundedCornerShape(50),
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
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
