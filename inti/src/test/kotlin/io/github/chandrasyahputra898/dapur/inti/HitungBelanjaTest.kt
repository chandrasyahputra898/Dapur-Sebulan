package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.CABAI_MERAH
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.P1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TAHU
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TEMPE
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TONGKOL
import org.junit.Assert.assertEquals
import org.junit.Test

/** Skenario hitungan PRD 4.6, tabel pertama. */
class HitungBelanjaTest {

    private fun hitung(
        vararg masakan: String,
        anggota: Int = LampiranUji.ANGGOTA,
        diRumah: Set<BahanId> = emptySet(),
    ): Belanja = hitungBelanja(
        masakan = masakan.map(::MasakanId),
        anggota = anggota,
        konten = LampiranUji.konten,
        harga = LampiranUji.harga,
        diRumah = diRumah,
    )

    private fun Belanja.jumlahBeli(): Map<BahanId, Int> = barang.associate { it.bahan to it.jumlahBeli }

    @Test
    fun `T-HI-A cabai dari dua masakan digabung sebelum dibulatkan`() {
        val belanja = hitung(L1.nilai, S1.nilai)

        assertEquals(mapOf(TONGKOL to 2, CABAI_MERAH to 2, KANGKUNG to 2), belanja.jumlahBeli())
        assertEquals(Biaya(31_000, 40_000), belanja.biaya)
    }

    @Test
    fun `T-HI-B lima orang membulatkan jumlah beli ke atas`() {
        val belanja = hitung(L1.nilai, S1.nilai, anggota = 5)

        assertEquals(mapOf(TONGKOL to 3, CABAI_MERAH to 2, KANGKUNG to 3), belanja.jumlahBeli())
        assertEquals(Biaya(42_500, 54_000), belanja.biaya)
    }

    @Test
    fun `T-HI-C bahan di rumah tidak dibeli`() {
        val belanja = hitung(L1.nilai, S1.nilai, diRumah = setOf(KANGKUNG))

        assertEquals(mapOf(TONGKOL to 2, CABAI_MERAH to 2), belanja.jumlahBeli())
        assertEquals(Biaya(26_000, 34_000), belanja.biaya)
    }

    @Test
    fun `T-HI-D dua kali 50 gram cabai cukup satu ons`() {
        val belanja = hitung(L2.nilai, S1.nilai)

        assertEquals(mapOf(TEMPE to 1, CABAI_MERAH to 1, KANGKUNG to 2), belanja.jumlahBeli())
        assertEquals(Biaya(14_000, 18_000), belanja.biaya)
    }

    @Test
    fun `T-HI-E pelengkap ikut dihitung`() {
        val belanja = hitung(L1.nilai, S1.nilai, P1.nilai)

        assertEquals(mapOf(TONGKOL to 2, CABAI_MERAH to 2, KANGKUNG to 2, TAHU to 1), belanja.jumlahBeli())
        assertEquals(Biaya(35_000, 45_000), belanja.biaya)
    }
}
