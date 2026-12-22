package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import java.time.Clock
import java.time.LocalTime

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
    fun atur(context: Context, aktif: Boolean, jam: LocalTime): Unit = TODO()

    /** Saat aplikasi dibuka: jadwal dibuat kalau pengingat aktif dan jadwalnya hilang; yang ada dibiarkan. */
    suspend fun pastikan(context: Context): Unit = TODO()
}

/**
 * Mengirim "Hari ini masak apa, Bu? Tiga pilihan sudah siap." kalau [bolehKirimPengingat] untuk
 * tanggal tujuannya, lalu menjadwalkan hari berikutnya selama pengingat masih aktif.
 */
class PengingatSore(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = TODO()
}
