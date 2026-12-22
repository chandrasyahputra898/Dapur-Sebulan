package io.github.chandrasyahputra898.dapur.inti

import io.github.chandrasyahputra898.dapur.inti.LampiranUji.BAYAM
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.CABAI_MERAH
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.KANGKUNG
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L2
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.L4
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.MINYAK
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S1
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.S3
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.TELUR
import io.github.chandrasyahputra898.dapur.inti.LampiranUji.WORTEL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** T-BA-1 dan BA-5: centang Ada Bahan Apa di aturan pilihan. */
class BahanDiRumahTest {
    private fun susun(tersedia: BahanTersedia): HasilPilihan = susunPilihan(
        tanggal = LampiranUji.TANGGAL,
        uangBelanja = 40_000,
        anggota = LampiranUji.ANGGOTA,
        konten = LampiranUji.konten,
        harga = LampiranUji.harga,
        tersedia = tersedia,
        tidakDoyan = TidakDoyan(),
        riwayat = emptyList(),
        laukSudahTampil = emptySet(),
        urutan = LampiranUji.urutanMenurutKode,
    )

    private fun Pilihan.masakan() = listOfNotNull(lauk, sayur, pelengkap)

    private fun Pilihan.memakai(bahan: BahanId) =
        LampiranUji.konten.masakan.filter { it.id in masakan() }.any { m -> m.bahan.any { it.bahan == bahan } }

    @Test
    fun `T-BA-1 kangkung dicentang di kedua bagian, biayanya tidak dihitung dan nilainya 2 poin`() {
        val keduanya = BahanTersedia(diRumah = setOf(KANGKUNG), dijual = setOf(KANGKUNG))
        assertEquals(2, nilaiMenu(listOf(L2, S1), LampiranUji.konten, keduanya))
        val dengan = hitungBelanja(listOf(L2, S1), LampiranUji.ANGGOTA, LampiranUji.konten, LampiranUji.harga, keduanya.diRumah)
        val tanpa = hitungBelanja(listOf(L2, S1), LampiranUji.ANGGOTA, LampiranUji.konten, LampiranUji.harga, emptySet())
        assertEquals(tanpa.barang.filterNot { it.bahan == KANGKUNG }, dengan.barang)
        assertTrue(dengan.biaya.atas < tanpa.biaya.atas)
        // Kartu yang memakai kangkung menulis biaya tanpa kangkung.
        val kartu = (susun(keduanya) as HasilPilihan.Lengkap).pilihan.filter { it.memakai(KANGKUNG) }
        assertTrue(kartu.isNotEmpty())
        kartu.forEach {
            assertEquals(hitungBelanja(it.masakan(), LampiranUji.ANGGOTA, LampiranUji.konten, LampiranUji.harga, setOf(KANGKUNG)).biaya, it.biaya)
        }
    }

    @Test
    fun `BA-5 centang hanya mengubah urutan, menu tanpa bahan itu tetap tampil`() {
        val tanpa = susun(BahanTersedia()) as HasilPilihan.Lengkap
        listOf(BahanTersedia(diRumah = setOf(WORTEL)), BahanTersedia(dijual = setOf(WORTEL)), BahanTersedia(diRumah = setOf(KANGKUNG, TELUR))).forEach { t ->
            val dengan = susun(t)
            assertTrue("$t: $dengan", dengan is HasilPilihan.Lengkap)
            dengan as HasilPilihan.Lengkap
            assertEquals(3, dengan.pilihan.size)
            val bahan = t.diRumah + t.dijual
            assertTrue("$t: ada menu tanpa bahan yang dicentang", dengan.pilihan.any { p -> bahan.none { p.memakai(it) } })
            // Lauk yang tampil tetap lauk yang cukup; tidak ada yang dibuang hanya karena tidak memakai centang.
            assertEquals(tanpa.pilihan.map { it.lauk }.toSet(), dengan.pilihan.map { it.lauk }.toSet())
        }
    }

    @Test
    fun `BA-5 bahan di rumah yang dipakai menu urut lauk lalu sayur, sekali saja, tanpa bumbu dapur dan bahan dijual`() {
        val diRumah = setOf(KANGKUNG, TELUR, CABAI_MERAH, MINYAK, BAYAM)
        assertEquals(
            listOf("Telur", "Cabai merah", "Kangkung"),
            bahanDiRumahDipakai(listOf(L3, S1), LampiranUji.konten, diRumah).map { it.nama },
        )
        assertEquals(emptyList<Bahan>(), bahanDiRumahDipakai(listOf(L4, S3), LampiranUji.konten, diRumah))
    }
}
