package com.usayeedautomotives.carlauncher.integration

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build

data class LaunchableApp(
    val packageName: String,
    val appName: String
)

object InstalledAppsRepository {
    fun getLaunchableApps(context: Context): List<LaunchableApp> {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)

        val resolveInfos = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.queryIntentActivities(intent, PackageManager.ResolveInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.queryIntentActivities(intent, 0)
        }

        return resolveInfos
            .asSequence()
            .filter { it.activityInfo?.packageName != context.packageName }
            .map {
                val pkg = it.activityInfo.packageName
                val label = it.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                LaunchableApp(packageName = pkg, appName = label)
            }
            .distinctBy { it.packageName }
            .sortedBy { it.appName.lowercase() }
            .toList()
    }

    fun launchApp(context: Context, packageName: String): ExternalLaunchStatus {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            ?: return ExternalLaunchStatus(false, "Unable to open app.")

        return runCatching {
            context.startActivity(launchIntent)
            ExternalLaunchStatus(true, "Opening app...")
        }.getOrElse {
            ExternalLaunchStatus(false, "App launch blocked in current lock mode.")
        }
    }

    fun openPlayStore(context: Context): ExternalLaunchStatus {
        val pm = context.packageManager
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://store/apps"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        if (marketIntent.resolveActivity(pm) != null) {
            return runCatching {
                context.startActivity(marketIntent)
                ExternalLaunchStatus(true, "Opening Play Store...")
            }.getOrElse {
                ExternalLaunchStatus(false, "Play Store is blocked in current lock mode.")
            }
        }

        val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        return runCatching {
            context.startActivity(webIntent)
            ExternalLaunchStatus(true, "Opening Play Store web page...")
        }.getOrElse {
            ExternalLaunchStatus(false, "Unable to open Play Store.")
        }
    }
}
