package com.plant.lightlogger.core

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import com.plant.lightlogger.BuildConfig

/**
 * Single central flags home for Lite vs Pro edition capabilities.
 * Edition is fixed at compile time via BuildConfig.EDITION.
 */
object EditionFlags {
    val isPro: Boolean = BuildConfig.EDITION == "pro"
    val maxSpots: Int = if (isPro) Int.MAX_VALUE else 1

    /** How many logged sessions are shown on the History screen. */
    val historyLimit: Int = if (isPro) 20 else 2

    /** How many sessions are kept on disk. Pro keeps the full archive. */
    val storedSessionLimit: Int? = if (isPro) null else historyLimit

    val canExportCsv: Boolean = isPro

    const val PRO_PACKAGE_ID: String = "com.rutambh.lux.pro"
    const val PRO_STORE_URL: String =
        "https://play.google.com/store/apps/details?id=com.rutambh.lux.pro"

    fun isProInstalled(context: Context): Boolean {
        if (isPro) return true
        return try {
            context.packageManager.getPackageInfo(PRO_PACKAGE_ID, PackageManager.PackageInfoFlags.of(0))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun openProOrStore(context: Context) {
        if (isProInstalled(context)) {
            val launch = context.packageManager.getLaunchIntentForPackage(PRO_PACKAGE_ID)
            if (launch != null) {
                context.startActivity(launch)
                return
            }
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(PRO_STORE_URL))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Exception) {
            // Graceful no-op when offline or Play Store is unavailable
        }
    }
}
