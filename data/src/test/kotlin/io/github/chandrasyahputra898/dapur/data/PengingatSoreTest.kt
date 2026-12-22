package io.github.chandrasyahputra898.dapur.data

import android.Manifest
import android.app.Application
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import io.github.chandrasyahputra898.dapur.inti.MasakanId
import io.github.chandrasyahputra898.dapur.inti.MenuDimasak
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

/** Pengingat sore dengan WorkManager testing (PG-3 sampai PG-5, T-PG-1, T-PG-2, T-PG-4). */
@RunWith(RobolectricTestRunner::class)
class PengingatSoreTest {
    private val konteks: Context = ApplicationProvider.getApplicationContext()
    private val hari = LocalDate.of(2027, 2, 10)
    private val jam15 = LocalTime.of(15, 0)

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        shadowOf(konteks as Application).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        aturJam(hari.atTime(15, 0))
    }

    @After
    fun pulihkan() {
        JamPengingat.jam = Clock.systemDefaultZone()
    }

    private fun aturJam(waktu: LocalDateTime) {
        JamPengingat.jam = Clock.fixed(waktu.atZone(ZoneId.systemDefault()).toInstant(), ZoneId.systemDefault())
    }

    private fun <T> pakai(blok: suspend SumberPengguna.() -> T): T = runBlocking { SumberPengguna.buka(konteks).use { it.blok() } }

    private fun pengaturan(aktif: Boolean) = pakai { simpanPengaturan(Pengaturan(40_000, 4, pengingatAktif = aktif, jamPengingat = jam15)) }

    private fun gratisMulai(mulai: LocalDate) = pakai { simpanMasaGratis(MasaGratis(mulai, hari)) }

    private fun aktifkan() = runBlocking {
        val db = Room.databaseBuilder(konteks, PenggunaDb::class.java, BERKAS_PENGGUNA).build()
        try {
            db.dao().simpanAktivasi(AktivasiEntitas(sidik = "sidik-uji", tanggalAktif = hari))
        } finally {
            db.close()
        }
    }

    private fun jalankan(tujuan: LocalDate = hari) = runBlocking {
        TestListenableWorkerBuilder<PengingatSore>(konteks)
            .setInputData(workDataOf(JadwalPengingat.DATA_TANGGAL to tujuan.toString()))
            .build()
            .doWork()
    }

    private fun notifikasi() = shadowOf(konteks.getSystemService(NotificationManager::class.java)).allNotifications

    private fun kerja(): List<WorkInfo> =
        WorkManager.getInstance(konteks).getWorkInfosForUniqueWork(JadwalPengingat.NAMA_KERJA).get()

    private fun menunggu(): List<WorkInfo> = kerja().filter { it.state == WorkInfo.State.ENQUEUED || it.state == WorkInfo.State.BLOCKED }

    /** CoroutineWorker berjalan di utasnya sendiri, jadi tes menunggu kerjanya selesai. */
    private fun tungguSelesai(kerja: WorkInfo) {
        val batas = System.currentTimeMillis() + 10_000
        while (!WorkManager.getInstance(konteks).getWorkInfoById(kerja.id).get()!!.state.isFinished) {
            check(System.currentTimeMillis() < batas) { "kerja pengingat tidak selesai" }
            shadowOf(android.os.Looper.getMainLooper()).idle()
            Thread.sleep(20)
        }
    }

    @Test
    fun `PG-3 pengingat dikirim sekali dengan isi yang ditentukan`() {
        pengaturan(aktif = true)
        gratisMulai(hari.minusDays(3))
        jalankan()
        jalankan()
        val semua = notifikasi()
        assertEquals(1, semua.size)
        assertEquals(konteks.getString(R.string.pengingat_isi), shadowOf(semua.single()).contentText)
    }

    @Test
    fun `T-PG-1 menu sudah dipilih pukul 14, tidak ada notifikasi`() {
        pengaturan(aktif = true)
        pakai { catatMasak(MenuDimasak(hari, MasakanId("L1"), MasakanId("S1"), null)) }
        jalankan()
        assertEquals(0, notifikasi().size)
    }

    @Test
    fun `T-PG-4 masa gratis habis dan belum membeli, tidak ada notifikasi, setelah membeli jalan lagi`() {
        pengaturan(aktif = true)
        gratisMulai(hari.minusDays(21))
        jalankan()
        assertEquals(0, notifikasi().size)
        aktifkan()
        jalankan()
        assertEquals(1, notifikasi().size)
    }

    @Test
    fun `PG-1 pengingat mati, tidak ada notifikasi dan tidak ada jadwal berikutnya`() {
        pengaturan(aktif = false)
        jalankan()
        assertEquals(0, notifikasi().size)
        assertEquals(emptyList<WorkInfo>(), menunggu())
    }

    @Test
    fun `PG-3 pengingat yang terlambat sampai besok dilewati, jadwal berikutnya tetap dibuat`() {
        pengaturan(aktif = true)
        jalankan(tujuan = hari.minusDays(1))
        assertEquals(0, notifikasi().size)
        assertEquals(1, menunggu().size)
    }

    @Test
    fun `PG-3 kerja yang jalan sebelum jamnya menjadwalkan besok, bukan hari itu lagi`() {
        // Jam HP dimundurkan setelah dijadwalkan: kerja jalan pukul 14 menurut jam dinding.
        pengaturan(aktif = true)
        aturJam(hari.atTime(14, 0))
        jalankan()
        assertEquals(Duration.ofHours(25).toMillis(), menunggu().single().initialDelayMillis)
    }

    @Test
    fun `PG-3 menyalakan pukul 9 menjadwalkan pukul 15 hari itu, mematikan membatalkannya`() {
        aturJam(hari.atTime(9, 0))
        JadwalPengingat.atur(konteks, aktif = true, jam = jam15)
        val satu = menunggu().single()
        assertEquals(Duration.ofHours(6).toMillis(), satu.initialDelayMillis)
        JadwalPengingat.atur(konteks, aktif = false, jam = jam15)
        assertEquals(emptyList<WorkInfo>(), menunggu())
    }

    @Test
    fun `T-PG-2 jadwal besok tetap ada dan dibuat lagi saat aplikasi dibuka`() {
        pengaturan(aktif = true)
        aturJam(hari.atTime(9, 0))
        JadwalPengingat.atur(konteks, aktif = true, jam = jam15)
        val pertama = menunggu().single()

        // WorkManager menjalankannya pukul 15.
        aturJam(hari.atTime(15, 2))
        WorkManagerTestInitHelper.getTestDriver(konteks)!!.setInitialDelayMet(pertama.id)
        tungguSelesai(pertama)
        assertEquals(1, notifikasi().size)
        val besok = menunggu().single()
        assertTrue(besok.id != pertama.id)

        // Jadwal yang masih ada tidak diganti saat aplikasi dibuka.
        runBlocking { JadwalPengingat.pastikan(konteks) }
        assertEquals(besok.id, menunggu().single().id)

        // Kalau jadwalnya hilang, aplikasi membuatnya lagi.
        WorkManager.getInstance(konteks).cancelAllWork().result.get()
        runBlocking { JadwalPengingat.pastikan(konteks) }
        assertEquals(1, menunggu().size)
    }
}
