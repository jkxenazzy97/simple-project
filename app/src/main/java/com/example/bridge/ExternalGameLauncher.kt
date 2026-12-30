package com.example.bridge

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import androidx.annotation.MainThread

/**
 * Only normal, exported MAIN/LAUNCHER activities in locally installed applications.
 * The user selects the exact target; no automatic guess based on a folder or app label.
 * No engine, file access, native commands, overlay permission, injection or game data writes.
 */
object ExternalGameLauncher {
    data class Target(val packageName: String, val activityClass: String, val label: String, val version: String?) {
        val id: String get() = ComponentName(packageName, activityClass).flattenToString()
        val baseline: Boolean get() = ExternalLaunchPolicy.supportedVersion(version)
        val preferred: Boolean get() = ExternalLaunchPolicy.preferred(packageName, version)
    }
    data class Discovery(val targets: List<Target>, val error: String? = null)
    data class Result(val handoffRequested: Boolean, val message: String)
    private const val PREFS = "simp_external_launcher"
    private const val KEY = "chosen_component"

    fun selectedId(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
    fun select(context: Context, target: Target) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, target.id).apply()
    }
    fun forget(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove(KEY).apply()
    }
    private fun launchIntent(packageName: String? = null) = Intent(Intent.ACTION_MAIN)
        .addCategory(Intent.CATEGORY_LAUNCHER).apply { if (packageName != null) setPackage(packageName) }

    private fun eligible(context: Context, info: ResolveInfo): Boolean {
        val a = info.activityInfo ?: return false
        return ExternalLaunchPolicy.eligibleActivity(context.packageName, a.packageName, a.name,
            a.exported, a.enabled, a.applicationInfo?.enabled == true, !a.permission.isNullOrEmpty())
    }

    @Suppress("DEPRECATION")
    fun discover(context: Context): Discovery = try {
        val pm = context.packageManager
        val versions = mutableMapOf<String, String?>()
        val targets = pm.queryIntentActivities(launchIntent(), 0)
            .filter { eligible(context, it) }
            .mapNotNull { info ->
                val a = info.activityInfo ?: return@mapNotNull null
                val version = if (versions.containsKey(a.packageName)) versions[a.packageName] else {
                    val v = runCatching { pm.getPackageInfo(a.packageName, 0).versionName }.getOrNull()
                    versions[a.packageName] = v
                    v
                }
                Target(a.packageName, a.name, runCatching { info.loadLabel(pm).toString() }
                    .getOrDefault(a.packageName).take(100), version)
            }.distinctBy { it.id }
            .sortedWith(compareByDescending<Target> { it.preferred }
                .thenByDescending { it.label.contains("gta", true) || it.label.contains("grand theft", true) }
                .thenBy { it.label.lowercase() })
        Discovery(targets)
    } catch (_: RuntimeException) {
        Discovery(emptyList(), "Android tidak dapat menampilkan daftar aplikasi. Coba muat ulang.")
    }

    @MainThread
    @Suppress("DEPRECATION")
    fun open(context: Context, target: Target): Result {
        if (selectedId(context) != target.id)
            return Result(false, "Pilih dan konfirmasi aplikasi game terlebih dahulu.")
        return try {
            val actual = context.packageManager.queryIntentActivities(launchIntent(target.packageName), 0)
                .firstOrNull { info ->
                    val a = info.activityInfo
                    eligible(context, info) && a != null &&
                        ExternalLaunchPolicy.matchesSelection(target.packageName, target.activityClass, a.packageName, a.name)
                } ?: return Result(false, "Aplikasi yang dipilih sudah tidak tersedia. Pilih ulang.")
            val a = actual.activityInfo ?: return Result(false, "Launcher publik tidak tersedia.")
            val intent = launchIntent().setComponent(ComponentName(a.packageName, a.name))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            Result(true, "Permintaan membuka ${target.label} dikirim. Runtime SIMP belum terhubung.")
        } catch (_: ActivityNotFoundException) {
            Result(false, "Aplikasi tidak dapat dibuka. Periksa instalasi lalu pilih ulang.")
        } catch (_: SecurityException) {
            Result(false, "Android menolak akses launcher publik aplikasi.")
        } catch (_: RuntimeException) {
            Result(false, "Gagal membuka aplikasi yang dipilih.")
        }
    }
}
