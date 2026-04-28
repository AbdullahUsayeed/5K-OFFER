package com.usayeedautomotives.carlauncher.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.usayeedautomotives.carlauncher.media.MediaSessionReader
import com.usayeedautomotives.carlauncher.ui.components.GlassCard
import com.usayeedautomotives.carlauncher.ui.theme.*
import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

/**
 * One-time setup screen shown on first launch (or whenever required permissions
 * are missing). Users can skip individual permissions — the app degrades gracefully:
 *   - Without Location: map stays at default coordinates, speed shows 0.
 *   - Without Notification access: media panel shows empty state.
 */
@Composable
fun PermissionOnboardingScreen(onComplete: () -> Unit) {
    val context = LocalContext.current

    var locationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED
        )
    }
    var notificationGranted by remember {
        mutableStateOf(MediaSessionReader.isPermissionGranted(context))
    }

    // Re-check notification access every time the user returns from Settings
    val refreshState = rememberUpdatedState(Unit)
    DisposableEffect(refreshState) {
        onDispose {
            notificationGranted = MediaSessionReader.isPermissionGranted(context)
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> locationGranted = granted }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxWidth(0.72f)
        ) {
            // ── Header ────────────────────────────────────────────────
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "SETUP REQUIRED",
                    color = TextMuted,
                    fontSize = 11.sp,
                    letterSpacing = 2.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Grant these permissions for full functionality",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Light
                )
            }

            // ── Permission cards ──────────────────────────────────────
            PermissionCard(
                icon = Icons.Default.LocationOn,
                title = "Location Access",
                description = "Used to show your real position on the map and measure GPS speed.",
                granted = locationGranted,
                onGrant = { locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
            )

            PermissionCard(
                icon = Icons.Default.MusicNote,
                title = "Notification Access",
                description = "Required to read playback state from Spotify and other music apps.",
                granted = notificationGranted,
                onGrant = {
                    val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(intent)
                }
            )

            // ── Continue button ───────────────────────────────────────
            Button(
                onClick = onComplete,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentBlue,
                    contentColor = androidx.compose.ui.graphics.Color.White
                )
            ) {
                Text(
                    text = if (locationGranted && notificationGranted) "Continue" else "Continue Anyway",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun PermissionCard(
    icon: ImageVector,
    title: String,
    description: String,
    granted: Boolean,
    onGrant: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (granted) StatusGreen else AccentBlue,
                modifier = Modifier.size(32.dp)
            )

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = title, color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(text = description, color = TextMuted, fontSize = 13.sp)
            }

            if (granted) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Granted",
                    tint = StatusGreen,
                    modifier = Modifier.size(28.dp)
                )
            } else {
                Button(
                    onClick = onGrant,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentBlue.copy(alpha = 0.15f),
                        contentColor = AccentBlue
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text("Grant", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
