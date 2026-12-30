package com.example.bridge

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.annotation.MainThread

/**
 * Launch the installed application's normal public launcher. No native game activity,
 * extras, data URI, injection, game files, trainer commands or runtime-session acknowledgement.
 */
object ExternalGameLauncher {
    data class Result(val handoffRequested: Boolean, val message: String)

    @MainThread
    @Suppress("DEPRECATION")
    fun open(context: Context, selectedVersion: String): Result {
        if (!ExternalLaunchPolicy.supportedVersion(selectedVersion))
            return Result(false, "Pilih baseline 1.61.1 sebelum membuka game.")
        val target = ExternalLaunchPolicy.PACKAGE
        if (context.packageName == target)
            return Result(false, "Paket launcher SIMP tidak boleh sama dengan paket game.")
        val pm = context.packageManager
        return try {
            val installed = pm.getPackageInfo(target, 0)
            if (!ExternalLaunchPolicy.supportedVersion(installed.versionName))
                return Result(false, "Versi game terpasang: ${installed.versionName ?: "tidak diketahui"}. Baseline yang didukung: 1.61.1.")

            val publicLauncher = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setPackage(target)
            val components = pm.queryIntentActivities(publicLauncher, 0)
                .mapNotNull { it.activityInfo }
                .filter {
                    ExternalLaunchPolicy.eligibleActivity(
                        context.packageName, it.packageName, it.name,
                        it.exported, it.enabled, it.applicationInfo?.enabled == true,
                        !it.permission.isNullOrEmpty()
                    )
                }
                .map { ComponentName(it.packageName, it.name) }
                .distinct()

            if (!ExternalLaunchPolicy.unambiguous(components.size))
                return Result(false, "Launcher publik game tidak ditemukan atau tidak unik. Buka game secara manual.")

            val launch = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setComponent(components.single())
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launch)
            Result(true, "Permintaan membuka game 1.61.1 dikirim ke Android. Runtime dan trainer SIMP belum terverifikasi.")
        } catch (_: PackageManager.NameNotFoundException) {
            Result(false, "Game 1.61.1 belum terinstal atau tidak dapat ditemukan.")
        } catch (_: ActivityNotFoundException) {
            Result(false, "Launcher game tidak dapat dibuka. Periksa instalasi game.")
        } catch (_: SecurityException) {
            Result(false, "Android menolak akses launcher publik game.")
        } catch (_: RuntimeException) {
            Result(false, "Android gagal memulai launcher game.")
        }
    }
}
