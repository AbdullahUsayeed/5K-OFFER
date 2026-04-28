package com.usayeedautomotives.carlauncher.integration

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri

/**
 * Opens a navigation app with an optional destination query.
 *
 * Priority order:
 *  1. geo: intent with destination text (any installed nav app responds — OsmAnd, Google Maps, Waze)
 *  2. OsmAnd+ / OsmAnd package directly (no destination)
 *  3. Google Maps web fallback via browser
 *
 * Kiosk note: stopLockTask() is called before launching so Android does not block
 * the external activity. MainActivity.onResume() re-enters LockTask on return.
 */
fun openOsmAnd(context: Context, destinationQuery: String? = null): ExternalLaunchStatus {
    // Exit kiosk/screen-pin mode so the external app launch is not blocked
    runCatching { (context as? Activity)?.stopLockTask() }

    val pm = context.packageManager

    // ── 1. geo: intent with destination ────────────────────────────────
    if (!destinationQuery.isNullOrBlank()) {
        val geoUri = Uri.parse("geo:0,0?q=${Uri.encode(destinationQuery)}")
        val geoIntent = Intent(Intent.ACTION_VIEW, geoUri)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (geoIntent.resolveActivity(pm) != null) {
            return runCatching {
                context.startActivity(geoIntent)
                ExternalLaunchStatus(true, "Navigating to $destinationQuery…")
            }.getOrElse {
                ExternalLaunchStatus(false, "Navigation failed: ${it.message}")
            }
        }
    }

    // ── 2. Launch OsmAnd directly (free or plus) ───────────────────────
    for (pkg in listOf("net.osmand.plus", "net.osmand")) {
        val intent = pm.getLaunchIntentForPackage(pkg)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) ?: continue
        val result = runCatching {
            context.startActivity(intent)
            ExternalLaunchStatus(true, "Opening OsmAnd…")
        }.getOrNull()
        if (result != null) return result
    }

    // ── 3. Google Maps web fallback ────────────────────────────────────
    val mapsUri = if (!destinationQuery.isNullOrBlank())
        Uri.parse("https://maps.google.com/maps?q=${Uri.encode(destinationQuery)}")
    else
        Uri.parse("https://maps.google.com/maps")

    // Try native Google Maps app first, then browser
    val nativeIntent = Intent(Intent.ACTION_VIEW, mapsUri)
        .setPackage("com.google.android.apps.maps")
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    val browserIntent = Intent(Intent.ACTION_VIEW, mapsUri)
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

    return runCatching {
        if (nativeIntent.resolveActivity(pm) != null) {
            context.startActivity(nativeIntent)
        } else {
            context.startActivity(browserIntent)
        }
        ExternalLaunchStatus(true, "Opening Google Maps…")
    }.getOrElse {
        ExternalLaunchStatus(false, "No navigation app found on this device.")
    }
}

