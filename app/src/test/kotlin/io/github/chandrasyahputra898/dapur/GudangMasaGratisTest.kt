package io.github.chandrasyahputra898.dapur

import android.util.Log
import androidx.work.Configuration
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import io.github.chandrasyahputra898.dapur.data.MasaGratis
import io.github.chandrasyahputra898.dapur.inti.masaGratisAktif
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

/** BY-1 dan BY-2 dengan pengguna.db sungguhan: tanggal terakhir dibuka dicatat setiap aplikasi dibuka. */
@RunWith(RobolectricTestRunner::class)
class GudangMasaGratisTest {
    private val mulai = LocalDate.of(2027, 2, 1)
    private var tanggal = mulai
    private val gudang = GudangAndroid(konteks) { tanggal }

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        sudahDijawab()
    }

    @Test
    fun `T-BY-2 dibuka 22 Februari lalu tanggal HP dimundurkan ke 5 Februari, masa gratis tetap habis`() = runBlocking {
        gudang.catatHariIniTampil()
        tanggal = LocalDate.of(2027, 2, 22)
        gudang.muat()
        tanggal = LocalDate.of(2027, 2, 5)
        gudang.muat()
        gudang.catatHariIniTampil()
        val gratis = pakaiPengguna { it.masaGratis() }!!
        assertEquals(MasaGratis(mulai, LocalDate.of(2027, 2, 22)), gratis)
        assertFalse(masaGratisAktif(gratis.tanggalMulai, gratis.tanggalTerakhirDibuka, tanggal))
    }

    @Test
    fun `BY-2 Hari Ini yang tampil juga mencatat tanggal dibuka, tanpa mengubah tanggal mulai`() = runBlocking {
        gudang.catatHariIniTampil()
        tanggal = LocalDate.of(2027, 2, 9)
        gudang.catatHariIniTampil()
        assertEquals(MasaGratis(mulai, LocalDate.of(2027, 2, 9)), pakaiPengguna { it.masaGratis() })
    }
}
