package io.github.chandrasyahputra898.dapur.data

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import io.github.chandrasyahputra898.dapur.inti.bolehKirimPengingat
import io.github.chandrasyahputra898.dapur.inti.masaGratisAktif
import io.github.chandrasyahputra898.dapur.inti.waktuPengingatBerikut
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

/** Jam yang dipakai pengingat sore; tes menggantinya dengan jam tiruan. */
object JamPengingat {
    @Volatile
    var jam: Clock = Clock.systemDefaultZone()
}

/**
 * Jadwal pengingat sore lewat WorkManager (PG-3, PG-5): satu kerja sekali jalan menuju jam
 * pengingat berikutnya, yang menjadwalkan hari berikutnya sendiri. WorkManager menyimpan jadwal ini
 * dan memasangnya lagi setelah HP dinyalakan ulang (T-PG-2). Tanpa izin alarm tepat waktu.
 */
object JadwalPengingat {
    internal const val NAMA_KERJA = "pengingat_sore"
    internal const val DATA_TANGGAL = "tanggal"

    /** Ibu menyalakan atau mengubah pengingat: jadwal lama diganti. [aktif] false membatalkannya. */
    fun atur(context: Context, aktif: Boolean, jam: LocalTime) {
        if (aktif) {
            jadwalkan(context, jam, ExistingWorkPolicy.REPLACE)
        } else {
            WorkManager.getInstance(context).cancelUniqueWork(NAMA_KERJA)
        }
    }

    /** Saat aplikasi dibuka: jadwal dibuat kalau pengingat aktif dan jadwalnya hilang; yang ada dibiarkan. */
    suspend fun pastikan(context: Context) {
        val pengaturan = SumberPengguna.buka(context).use { it.pengaturan() } ?: return
        if (pengaturan.pengingatAktif) jadwalkan(context, pengaturan.jamPengingat, ExistingWorkPolicy.KEEP)
    }

    /**
     * Kerja menuju jam pengingat berikutnya, sesudah [setelah] kalau ada. Dari dalam [PengingatSore]
     * dipakai APPEND_OR_REPLACE, karena REPLACE akan membatalkan kerja yang sedang berjalan itu sendiri.
     */
    internal fun jadwalkan(context: Context, jam: LocalTime, kebijakan: ExistingWorkPolicy, setelah: LocalDateTime? = null) {
        val sekarang = LocalDateTime.now(JamPengingat.jam)
        val tujuan = waktuPengingatBerikut(maxOf(sekarang, setelah ?: sekarang), jam)
        val kerja = OneTimeWorkRequestBuilder<PengingatSore>()
            .setInitialDelay(Duration.between(sekarang, tujuan).toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(DATA_TANGGAL to tujuan.toLocalDate().toString()))
            .build()
        WorkManager.getInstance(context).enqueueUniqueWork(NAMA_KERJA, kebijakan, kerja)
    }
}

/**
 * Mengirim "Hari ini masak apa, Bu? Tiga pilihan sudah siap." kalau [bolehKirimPengingat] untuk
 * tanggal tujuannya, lalu menjadwalkan hari berikutnya selama pengingat masih aktif.
 */
class PengingatSore(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val hariIni = LocalDate.now(JamPengingat.jam)
        val tujuan = inputData.getString(JadwalPengingat.DATA_TANGGAL)?.let(LocalDate::parse)
        val pengaturan = SumberPengguna.buka(applicationContext).use { p ->
            val pengaturan = p.pengaturan() ?: return Result.success()
            val gratis = p.masaGratis()
            val kirim = tujuan != null && bolehKirimPengingat(
                aktif = pengaturan.pengingatAktif,
                tanggalTujuan = tujuan,
                hariIni = hariIni,
                menuSudahDipilih = p.menuSudahDipilih(hariIni),
                // Masa gratis yang belum tercatat berarti aplikasi baru dipakai.
                gratisAktif = gratis == null || masaGratisAktif(gratis.tanggalMulai, gratis.tanggalTerakhirDibuka, hariIni),
                sudahBeli = p.sudahAktif(),
            )
            if (kirim) tampilkan(applicationContext)
            pengaturan
        }
        if (pengaturan.pengingatAktif) {
            // Kerja yang jalan sebelum jamnya (jam HP dimundurkan) tetap menjadwalkan hari sesudah
            // tujuannya, supaya tanggal itu tidak mendapat pengingat kedua.
            JadwalPengingat.jadwalkan(
                applicationContext,
                pengaturan.jamPengingat,
                ExistingWorkPolicy.APPEND_OR_REPLACE,
                setelah = tujuan?.atTime(pengaturan.jamPengingat),
            )
        }
        return Result.success()
    }
}

private const val SALURAN = "pengingat_sore"

/** Satu id untuk semua pengingat, jadi yang baru mengganti yang lama dan paling banyak satu tampil. */
private const val ID_PENGINGAT = 1

private fun tampilkan(context: Context) {
    val manajer = NotificationManagerCompat.from(context)
    // PG-2: tanpa izin (ditolak atau belum diminta), tidak ada yang dikirim dan aplikasi tetap jalan.
    if (!manajer.areNotificationsEnabled()) return
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
    ) {
        return
    }
    manajer.createNotificationChannel(
        NotificationChannelCompat.Builder(SALURAN, NotificationManagerCompat.IMPORTANCE_DEFAULT)
            .setName(context.getString(R.string.pengingat_saluran))
            .build(),
    )
    val isi = context.getString(R.string.pengingat_isi)
    val buka = context.packageManager.getLaunchIntentForPackage(context.packageName)?.let {
        PendingIntent.getActivity(context, 0, it, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
    }
    val notifikasi = NotificationCompat.Builder(context, SALURAN)
        .setSmallIcon(R.drawable.ikon_notifikasi)
        .setContentTitle(context.applicationInfo.loadLabel(context.packageManager))
        .setContentText(isi)
        .setStyle(NotificationCompat.BigTextStyle().bigText(isi))
        .setContentIntent(buka)
        .setAutoCancel(true)
        .build()
    manajer.notify(ID_PENGINGAT, notifikasi)
}
