package net.aucutt.brick.utils

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import net.aucutt.brick.data.BrickDetails
import kotlin.jvm.java

fun isAccessibilityServiceEnabled(context: Context): Boolean {
    val expectedService = "${context.packageName}/${AppBlockerAccessibilityService::class.java.canonicalName}"
    val enabledServices = Settings.Secure.getString(
        context.contentResolver,
        Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
    ) ?: return false

    return enabledServices.contains(expectedService)
}

fun getInstalledApps(context: Context): List<BrickDetails> {
    val pm = context.packageManager

    // Create an intent to find apps that appear in the Launcher
    val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
        addCategory(Intent.CATEGORY_LAUNCHER)
    }

    val resolveInfoList = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        pm.queryIntentActivities(mainIntent, PackageManager.ResolveInfoFlags.of(0))
    } else {
        @Suppress("DEPRECATION")
        pm.queryIntentActivities(mainIntent, 0)
    }

    return resolveInfoList.mapNotNull { resolveInfo ->
        val packageName = resolveInfo.activityInfo.packageName

        if (packageName == context.packageName) return@mapNotNull null

        val appName = resolveInfo.loadLabel(pm).toString()

        BrickDetails(
            name = appName,
            thePackage = packageName,
            enabled = false
        )
    }
        .distinctBy { it.thePackage } // Remove duplicate launcher activities
        .sortedBy { it.name.lowercase() } // Sort alphabetically A-Z
}

const val INTENT_TAG = "Blocker"
const val LOG_TAG = "Brick"

const val BLOCKED_APP = "blocked_app"