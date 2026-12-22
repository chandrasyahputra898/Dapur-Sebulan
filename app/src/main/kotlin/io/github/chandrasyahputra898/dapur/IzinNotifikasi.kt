package io.github.chandrasyahputra898.dapur

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri

/** Notifikasi aplikasi ini boleh tampil: izin Android 13 ke atas ada dan notifikasinya tidak dimatikan. */
internal fun izinNotifikasiAda(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled() &&
        (
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
            )

/**
 * PG-2: izin notifikasi baru diminta saat ibu menyalakan pengingat. Fungsi yang dikembalikan meminta
 * izin kalau perlu, lalu memanggil [onHasil] dengan true kalau notifikasi kini boleh tampil.
 */
@Composable
internal fun ingatMintaIzinNotifikasi(onHasil: (Boolean) -> Unit): () -> Unit {
    val konteks = LocalContext.current
    val hasil by rememberUpdatedState(onHasil)
    // Ketukan kedua saat jendela izin masih terbuka diabaikan: Android membatalkan permintaan kedua
    // dan jawabannya akan terbaca seperti ditolak.
    var menunggu by rememberSaveable { mutableStateOf(false) }
    val minta = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        menunggu = false
        hasil(izinNotifikasiAda(konteks))
    }
    return remember(minta, konteks) {
        {
            when {
                menunggu -> Unit
                izinNotifikasiAda(konteks) -> hasil(true)
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(konteks, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED -> {
                    menunggu = true
                    minta.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
                // Izinnya ada tetapi notifikasi aplikasi dimatikan di pengaturan HP.
                else -> hasil(false)
            }
        }
    }
}

/** PG-2: Buka pengaturan HP membuka pengaturan notifikasi aplikasi ini, atau info aplikasinya. */
internal fun bukaPengaturanNotifikasi(context: Context) {
    val infoAplikasi = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, "package:${context.packageName}".toUri())
    val tujuan = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
    } else {
        infoAplikasi
    }
    try {
        context.startActivity(tujuan)
    } catch (_: ActivityNotFoundException) {
        try {
            context.startActivity(infoAplikasi)
        } catch (_: ActivityNotFoundException) {
            // HP tanpa layar pengaturan aplikasi: petunjuknya tetap tertulis di layar.
        }
    }
}
