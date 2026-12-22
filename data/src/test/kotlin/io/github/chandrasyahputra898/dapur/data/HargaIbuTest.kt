package io.github.chandrasyahputra898.dapur.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.test.core.app.ApplicationProvider
import io.github.chandrasyahputra898.dapur.inti.BahanId
import io.github.chandrasyahputra898.dapur.inti.Harga
import io.github.chandrasyahputra898.dapur.inti.denganHargaIbu
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate

/** Harga yang dibetulkan ibu di pengguna.db (HG-2 sampai HG-4) dengan konten.db dan Room sungguhan. */
@RunWith(RobolectricTestRunner::class)
class HargaIbuTest {
    private val context: Context = ApplicationProvider.getApplicationContext()

    private val hari = LocalDate.of(2027, 2, 1)

    private val tempe = BahanId("tempe")

    private fun muat(versiPasang: Long): KontenBawaan = SumberKonten.buka(context, versiPasang).use { runBlocking { it.muat() } }

    private fun <T> pakai(blok: suspend SumberPengguna.() -> T): T = SumberPengguna.buka(context).use { runBlocking { it.blok() } }

    /** Harga yang dipakai susun pilihan: harga awal konten ditimpa harga ibu. */
    private fun dipakai(konten: KontenBawaan): Harga? =
        konten.harga.denganHargaIbu(pakai { hargaIbu(konten.konten) }).harga[tempe]

    @Test
    fun `HG-2 satu angka disimpan dan diganti, di luar batas HG-3 ditolak`() {
        val konten = muat(1)
        pakai { simpanHargaIbu(tempe, 6_500, hari) }
        pakai { simpanHargaIbu(tempe, 7_000, hari.plusDays(1)) }
        assertEquals(mapOf(tempe to 7_000), pakai { hargaIbu(konten.konten) })

        assertThrows(IllegalArgumentException::class.java) { pakai { simpanHargaIbu(tempe, 99, hari) } }
        assertThrows(IllegalArgumentException::class.java) { pakai { simpanHargaIbu(tempe, 1_000_001, hari) } }
        assertEquals(mapOf(tempe to 7_000), pakai { hargaIbu(konten.konten) })
    }

    @Test
    fun `T-HG-2 konten diganti versi dengan harga tempe baru, yang dipakai tetap 7000`() {
        assertEquals(Harga(5_000, 6_000), muat(1).harga.harga[tempe])
        pakai { simpanHargaIbu(tempe, 7_000, hari) }

        // Pembaruan aplikasi: konten.db versi baru disalin, lalu harga tempenya diubah.
        muat(2)
        SQLiteDatabase.openDatabase(context.getDatabasePath(berkasKonten(2)).path, null, SQLiteDatabase.OPEN_READWRITE)
            .use { it.execSQL("UPDATE harga_awal SET bawah = 8000, atas = 9000 WHERE bahan_id = 'tempe'") }
        val baru = muat(2)

        assertEquals(Harga(8_000, 9_000), baru.harga.harga[tempe])
        assertEquals(Harga(7_000, 7_000), dipakai(baru))
    }

    @Test
    fun `T-HG-3 Kembali ke harga awal, harga survei dipakai lagi`() {
        val konten = muat(1)
        pakai { simpanHargaIbu(tempe, 7_000, hari) }
        assertEquals(Harga(7_000, 7_000), dipakai(konten))

        pakai { hapusHargaIbu(tempe) }
        assertEquals(Harga(5_000, 6_000), dipakai(konten))
        assertEquals(emptyMap<BahanId, Int>(), pakai { hargaIbu(konten.konten) })
    }
}
