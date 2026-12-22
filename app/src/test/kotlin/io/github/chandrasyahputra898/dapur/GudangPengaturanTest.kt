package io.github.chandrasyahputra898.dapur

import android.util.Log
import androidx.work.Configuration
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.time.LocalTime

/** AT-1: perubahan Pengaturan dari layar berbeda yang berjalan bersamaan tidak saling menimpa. */
@RunWith(RobolectricTestRunner::class)
class GudangPengaturanTest {
    private val hari = LocalDate.of(2027, 2, 10)

    @Before
    fun siapkan() {
        val atur = Configuration.Builder().setExecutor(SynchronousExecutor()).setMinimumLoggingLevel(Log.DEBUG).build()
        WorkManagerTestInitHelper.initializeTestWorkManager(konteks, atur)
        sudahDijawab()
    }

    @Test
    fun `uang, anggota, jam, dan sakelar pengingat yang diubah bersamaan semuanya tersimpan`() = runBlocking {
        val gudang = GudangAndroid(konteks) { hari }
        val konten = gudang.muat().konten
        coroutineScope {
            repeat(15) { i ->
                launch(Dispatchers.IO) { gudang.aturPengingat(i % 2 == 0) }
                launch(Dispatchers.IO) { gudang.tutupTawaranPengingat() }
                launch(Dispatchers.IO) { gudang.ubahAnggota(7, hari, konten) }
                launch(Dispatchers.IO) { gudang.ubahJamPengingat(LocalTime.of(17, 0)) }
                launch(Dispatchers.IO) { gudang.ubahUangBelanja(30_000, hari, konten) }
            }
        }
        val akhir = pakaiPengguna { it.pengaturan()!! }
        assertEquals(7, akhir.anggota)
        assertEquals(30_000, akhir.uangBelanja)
        assertEquals(LocalTime.of(17, 0), akhir.jamPengingat)
        assertEquals(true, akhir.tawaranPengingatSelesai)
    }
}
