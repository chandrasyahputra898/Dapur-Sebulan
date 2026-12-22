package io.github.chandrasyahputra898.dapur

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.work.Configuration
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.chandrasyahputra898.dapur.inti.HakPakai
import io.github.chandrasyahputra898.dapur.inti.HasilKode
import io.github.chandrasyahputra898.dapur.inti.SidikKode
import io.github.chandrasyahputra898.dapur.inti.masaKode
import io.github.chandrasyahputra898.dapur.inti.sidikKode
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.YearMonth

/** BY-8, DT-4, dan MT-5 dengan pengguna.db sungguhan: kode yang diterima membuat aplikasi aktif selamanya. */
@RunWith(RobolectricTestRunner::class)
class GudangAktivasiTest {
    private val kode = "KPRT-7MXQ-4WNE"
    private val mulai = LocalDate.of(2027, 2, 1)
    private var tanggal = mulai
    private var daftarRilis: List<SidikKode> = listOf(masaKode(YearMonth.of(2027, 2), sidikKode(kode)))
    private fun gudang() = GudangAndroid(konteks, daftarKode = { daftarRilis }) { tanggal }

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        sudahDijawab()
        // Masa gratis dimulai 1 Februari 2027.
        runBlocking { gudang().catatHariIniTampil() }
    }

    @Test
    fun `T-BY-3 kode benar pada hari ke-5 langsung aktif dan baris sisa hari hilang`() = runBlocking {
        tanggal = mulai.plusDays(4)
        assertEquals(HakPakai.Gratis(17), gudang().hakPakai())
        assertEquals(HasilKode.Diterima(sidikKode(kode)), gudang().masukkanKode("kprt 7mxq 4wne"))
        assertEquals(HakPakai.Aktif, gudang().hakPakai())
        assertEquals(true, pakaiPengguna { it.sudahAktif() })
    }

    @Test
    fun `T-BY-8 diaktifkan dengan kode Februari, tetap aktif bulan Mei dan setelah pembaruan aplikasi`() = runBlocking {
        tanggal = LocalDate.of(2027, 2, 10)
        gudang().masukkanKode("Terima kasih, Bu! Kodenya KPRT-7MXQ-4WNE, disimpan ya.")
        tanggal = LocalDate.of(2027, 5, 15)
        // Rilis baru tidak lagi memuat kode Februari yang masanya sudah lewat.
        daftarRilis = listOf(masaKode(YearMonth.of(2027, 5), sidikKode("AAAA-BBBB-CCCC")))
        gudang().muat()
        assertEquals(HakPakai.Aktif, gudang().hakPakai())
    }

    @Test
    fun `T-BY-7 kode salah tidak mengubah masa gratis`() = runBlocking {
        tanggal = mulai.plusDays(4)
        val sebelum = pakaiPengguna { it.masaGratis() }
        assertEquals(HasilKode.Salah, gudang().masukkanKode("KPRT-7MXQ-4WNF"))
        assertEquals(sebelum, pakaiPengguna { it.masaGratis() })
        assertNotEquals(HakPakai.Aktif, gudang().hakPakai())
    }

    @Test
    fun `T-BY-13 dan BY-11 kode diperiksa dengan tanggal HP apa adanya`() = runBlocking {
        // Ibu pernah membuka aplikasi 10 Februari, lalu tanggal HP mundur ke Januari.
        tanggal = LocalDate.of(2027, 2, 10)
        gudang().muat()
        tanggal = LocalDate.of(2027, 1, 20)
        assertEquals(HasilKode.TanggalTerlaluAwal, gudang().masukkanKode(kode))
        assertNotEquals(HakPakai.Aktif, gudang().hakPakai())
    }

    @Test
    fun `T-BY-9 memasukkan kode tidak butuh internet - aplikasi tidak meminta izin internet`() {
        val info = konteks.packageManager.getPackageInfo(konteks.packageName, PackageManager.GET_PERMISSIONS)
        assertFalse(info.requestedPermissions.orEmpty().contains(Manifest.permission.INTERNET))
    }
}
