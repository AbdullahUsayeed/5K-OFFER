package com.example.myapplication.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.integration.openMusicApp
import com.example.myapplication.ui.components.GlassCard
import com.example.myapplication.ui.theme.*

private data class Track(val title: String, val artist: String, val duration: String)

private val playlist = listOf(
    Track("Redbone",             "Childish Gambino",    "5:26"),
    Track("Do I Wanna Know?",    "Arctic Monkeys",       "4:32"),
    Track("Blinding Lights",     "The Weeknd",           "3:20"),
    Track("Levitating",          "Dua Lipa",             "3:23"),
    Track("Heat Waves",          "Glass Animals",        "3:59"),
    Track("Starboy",             "The Weeknd",           "3:51")
)

@Composable
fun MediaScreen(onStatus: (String) -> Unit = {}) {
    val context = LocalContext.current
    var currentIndex by remember { mutableStateOf(0) }
    var isPlaying by remember { mutableStateOf(true) }
    var progress by remember { mutableStateOf(0.38f) }

    val track = playlist[currentIndex]

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Large album art + controls (left) ──────────────────────────
        GlassCard(
            modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight(),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Album art
                LargeAlbumArt(isPlaying = isPlaying)
                Spacer(Modifier.height(28.dp))

                // Track info
                Text(
                    text = track.title,
                    color = TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = track.artist,
                    color = TextSecondary,
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(28.dp))

                // Progress
                Slider(
                    value = progress,
                    onValueChange = { progress = it },
                    modifier = Modifier.fillMaxWidth(),
                    colors = SliderDefaults.colors(
                        thumbColor        = AccentBlue,
                        activeTrackColor  = AccentBlue,
                        inactiveTrackColor = CardBackground
                    )
                )
                Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                    val elapsed = formatProgress(progress, track.duration)
                    Text(elapsed,       color = TextSecondary, fontSize = 11.sp)
                    Text(track.duration, color = TextMuted,     fontSize = 11.sp)
                }

                Spacer(Modifier.height(24.dp))

                // Playback controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        currentIndex = (currentIndex - 1 + playlist.size) % playlist.size
                        progress = 0f
                    }) {
                        Icon(Icons.Default.SkipPrevious, null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(AccentBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = { isPlaying = !isPlaying }, modifier = Modifier.size(64.dp)) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    IconButton(onClick = {
                        currentIndex = (currentIndex + 1) % playlist.size
                        progress = 0f
                    }) {
                        Icon(Icons.Default.SkipNext, null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                    }
                }

                Spacer(Modifier.height(18.dp))

                FilledTonalButton(
                    onClick = {
                        val result = openMusicApp(context)
                        onStatus(result.message)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.OpenInNew, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Open Spotify")
                }
            }
        }

        // ── Playlist (right) ────────────────────────────────────────────
        GlassCard(
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    text = "SPOTIFY QUEUE",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.5.sp
                )
                Spacer(Modifier.height(16.dp))

                playlist.forEachIndexed { index, item ->
                    PlaylistItem(
                        track      = item,
                        isActive   = index == currentIndex,
                        isPlaying  = isPlaying && index == currentIndex,
                        onClick    = { currentIndex = index; progress = 0f }
                    )
                    if (index < playlist.lastIndex) {
                        Divider(
                            modifier = Modifier.padding(vertical = 4.dp),
                            color = CardBorder,
                            thickness = 0.5.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LargeAlbumArt(isPlaying: Boolean) {
    val pulse by rememberInfiniteTransition(label = "art").animateFloat(
        initialValue = 1f,
        targetValue  = if (isPlaying) 1.03f else 1f,
        animationSpec = infiniteRepeatable(tween(2000), RepeatMode.Reverse),
        label = "artPulse"
    )
    Box(
        modifier = Modifier
            .size(160.dp * pulse)
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.linearGradient(
                    listOf(AccentPurple.copy(alpha = 0.85f), AccentBlue, AccentTeal.copy(alpha = 0.85f))
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(Modifier.size(50.dp).background(BackgroundDeep.copy(0.55f), CircleShape))
    }
}

@Composable
private fun PlaylistItem(
    track: Track,
    isActive: Boolean,
    isPlaying: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        cornerRadius = 10.dp,
        backgroundColor = if (isActive) AccentBlue.copy(alpha = 0.12f) else Color.Transparent,
        borderColor = if (isActive) AccentBlue.copy(0.25f) else Color.Transparent,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Playing indicator or index
            if (isActive) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.VolumeUp else Icons.Default.PlayArrow,
                    contentDescription = null,
                    tint = AccentBlue,
                    modifier = Modifier.size(18.dp)
                )
            } else {
                Icon(Icons.Default.MusicNote, null, tint = TextMuted, modifier = Modifier.size(16.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    color = if (isActive) AccentBlue else TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = track.artist,
                    color = TextSecondary,
                    fontSize = 11.sp,
                    maxLines = 1
                )
            }

            Text(text = track.duration, color = TextMuted, fontSize = 11.sp)
        }
    }
}

private fun formatProgress(progress: Float, duration: String): String {
    val parts = duration.split(":").map { it.toIntOrNull() ?: 0 }
    val totalSeconds = parts[0] * 60 + (parts.getOrNull(1) ?: 0)
    val elapsed = (totalSeconds * progress).toInt()
    return "${elapsed / 60}:${"%02d".format(elapsed % 60)}"
}
