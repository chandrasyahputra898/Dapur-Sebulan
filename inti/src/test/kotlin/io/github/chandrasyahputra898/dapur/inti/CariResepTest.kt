package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TEMPE
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Pencarian Resep (RS-1) dan tanda tidak doyan di daftar Resep (T-SK-3). */
class CariResepTest {
    private val semua = LampiranUji.konten.masakan

    private fun nama(hasil: List<Masakan>) = hasil.map { it.nama }

    @Test
    fun `T-RS-1 mencari TEMPE menemukan Tempe orek`() {
        val hasil = cariMasakan(semua, "TEMPE")
        assertTrue(nama(hasil).toString(), "Tempe orek" in nama(hasil))
        assertEquals(semua.filter { it.nama.contains("tempe", ignoreCase = true) }, hasil)
    }

    @Test
    fun `RS-1 spasi di tepi diabaikan, kosong menampilkan semua, urutan tetap`() {
        assertEquals(cariMasakan(semua, "tempe"), cariMasakan(semua, "  tEmPe "))
        assertEquals(semua, cariMasakan(semua, ""))
        assertEquals(semua, cariMasakan(semua, "   "))
        assertEquals(emptyList<Masakan>(), cariMasakan(semua, "rendang"))
    }

    @Test
    fun `T-SK-3 masakan ditolak kalau ditandai, atau memuat bahan yang ditandai`() {
        val tempeOrek = semua.single { it.id == L2 }
        assertTrue(TidakDoyan(masakan = setOf(L2)).menolak(tempeOrek))
        assertTrue(TidakDoyan(bahan = setOf(TEMPE)).menolak(tempeOrek))
        assertFalse(TidakDoyan().menolak(tempeOrek))
        assertEquals(semua.filter { !TidakDoyan(bahan = setOf(TEMPE)).menolak(it) }, saringTidakDoyan(LampiranUji.konten, TidakDoyan(bahan = setOf(TEMPE))))
    }
}
