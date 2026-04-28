package com.example.myapplication.integration

import android.content.Context

/**
 * Kiosk-locked profile: external navigation apps are intentionally disabled.
 */
fun openOsmAnd(context: Context, destinationQuery: String? = null): ExternalLaunchStatus {
    val suffix = if (destinationQuery.isNullOrBlank()) "" else " (destination requested)"
    return ExternalLaunchStatus(
        success = false,
        message = "Navigation handoff disabled in locked mode$suffix."
    )
}
