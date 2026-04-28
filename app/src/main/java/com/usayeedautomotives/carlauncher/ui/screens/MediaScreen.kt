package com.usayeedautomotives.carlauncher.ui.screens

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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.usayeedautomotives.carlauncher.integration.openMusicApp
import com.usayeedautomotives.carlauncher.ui.components.GlassCard
import com.usayeedautomotives.carlauncher.ui.theme.*
import com.usayeedautomotives.carlauncher.viewmodel.CarLauncherViewModel

@Composable
fun MediaScreen(onStatus: (String) -> Unit = {}) {
    val context = LocalContext.current
    val viewModel: CarLauncherViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsState()
    val media = uiState.media

    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // ── Album art + playback controls (left) ───────────────────────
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
                LargeAlbumArt(isPlaying = media.isPlaying)
                Spacer(Modifier.height(28.dp))

                if (media.hasContent) {
                    Text(
                        text = media.title,
                        color = TextPrimary,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = media.artist,
                        color = TextSecondary,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    Text("Nothing playing", color = TextMuted, fontSize = 16.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Open a music app to begin", color = TextMuted, fontSize = 12.sp)
                }

                Spacer(Modifier.height(28.dp))

                // Progress bar
                if (media.hasContent && media.durationMs > 0L) {
                    LinearProgressIndicator(
                        progress = media.progressFraction,
                        modifier = Modifier.fillMaxWidth(),
                        color = AccentBlue,
                        trackColor = CardBackground
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
                        Text(media.positionFormatted, color = TextSecondary, fontSize = 11.sp)
                        Text(media.durationFormatted, color = TextMuted,      fontSize = 11.sp)
                    }
                }

                Spacer(Modifier.height(24.dp))

                // Playback controls
                Row(
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { viewModel.mediaSkipPrevious() }) {
                        Icon(Icons.Default.SkipPrevious, null, tint = TextSecondary, modifier = Modifier.size(32.dp))
                    }

                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(AccentBlue, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = { viewModel.mediaTogglePlayPause() }, modifier = Modifier.size(64.dp)) {
                            Icon(
                                imageVector = if (media.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    IconButton(onClick = { viewModel.mediaSkipNext() }) {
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
                    Text("Open Music App")
                }
            }
        }

        // ── Now playing details / source info (right) ───────────────────
        GlassCard(
            modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight(),
            cornerRadius = 24.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Text(
                    text = "NOW PLAYING",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 1.5.sp
                )

                if (media.hasContent) {
                    NowPlayingRow(label = "Track",  value = media.title)
                    NowPlayingRow(label = "Artist", value = media.artist.ifBlank { "Unknown" })
                    NowPlayingRow(label = "Source", value = appLabelFromPackage(media.packageName))
                    NowPlayingRow(label = "Status", value = if (media.isPlaying) "Playing" else "Paused")
                    if (media.durationMs > 0L) {
                        NowPlayingRow(label = "Duration", value = media.durationFormatted)
                    }
                } else {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(Modifier.height(16.dp))
                        Text("No active media session", color = TextMuted, fontSize = 14.sp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Open Spotify, YouTube Music, or any\nMediaSession-compatible app to see live controls.",
                            color = TextMuted,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NowPlayingRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextMuted,    fontSize = 13.sp)
        Text(
            text = value,
            color = TextPrimary,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.widthIn(max = 220.dp)
        )
    }
}

private fun appLabelFromPackage(pkg: String): String = when {
    pkg.contains("spotify")    -> "Spotify"
    pkg.contains("youtube")    -> "YouTube Music"
    pkg.contains("apple")      -> "Apple Music"
    pkg.contains("soundcloud") -> "SoundCloud"
    pkg.contains("deezer")     -> "Deezer"
    pkg.isNotBlank()           -> pkg.substringAfterLast(".")
    else                       -> "Unknown"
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