package com.usayeedautomotives.carlauncher.integration

import android.app.Activity
import android.content.Intent
import android.content.Context
import android.net.Uri

/**
 * Tries to open Spotify first, then falls back to Play Store listing.
 * Stops lock-task (kiosk) mode before launching so the OS doesn't block it.
 * MainActivity.onResume() will re-enter kiosk mode when the user returns.
 */
fun openMusicApp(context: Context): ExternalLaunchStatus {
    // Exit kiosk/screen-pin mode so external app launch is not blocked
    runCatching { (context as? Activity)?.stopLockTask() }

    val pm = context.packageManager
    val spotifyPackage = "com.spotify.music"

    val spotifyIntent = pm.getLaunchIntentForPackage(spotifyPackage)
        ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    if (spotifyIntent != null) {
        return runCatching {
            context.startActivity(spotifyIntent)
            ExternalLaunchStatus(true, "Opening Spotify...")
        }.getOrElse {
            ExternalLaunchStatus(false, "Could not open Spotify: ${it.message}")
        }
    }

    val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$spotifyPackage"))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    if (marketIntent.resolveActivity(pm) != null) {
        return runCatching {
            context.startActivity(marketIntent)
            ExternalLaunchStatus(true, "Spotify not installed. Opening Play Store...")
        }.getOrElse {
            ExternalLaunchStatus(false, "Play Store blocked: ${it.message}")
        }
    }

    val webIntent = Intent(
        Intent.ACTION_VIEW,
        Uri.parse("https://play.google.com/store/apps/details?id=$spotifyPackage")
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    return runCatching {
        context.startActivity(webIntent)
        ExternalLaunchStatus(true, "Opening Spotify page...")
    }.getOrElse {
        ExternalLaunchStatus(false, "Unable to open Spotify.")
    }
}
